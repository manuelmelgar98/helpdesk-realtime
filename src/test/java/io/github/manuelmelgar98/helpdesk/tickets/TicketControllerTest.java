package io.github.manuelmelgar98.helpdesk.tickets;

import io.github.manuelmelgar98.helpdesk.TestcontainersConfiguration;
import io.github.manuelmelgar98.helpdesk.users.User;
import io.github.manuelmelgar98.helpdesk.users.UserRepository;
import io.github.manuelmelgar98.helpdesk.users.UserRole;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class TicketControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserRepository userRepository;
    @Autowired
    TicketRepository ticketRepository;
    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    JdbcTemplate jdbcTemplate;
    @Autowired
    EntityManager entityManager;

    @Test
    void createsTicketWithDefaultPriority() throws Exception {
        User requester = userRepository.save(new User("Ana López", "ana@example.com", UserRole.USER));

        String body = """
                {"title": "No enciende la impresora",
                 "description": "Desde esta mañana",
                 "categoryId": 1,
                 "requesterId": %d}
                """.formatted(requester.getId());

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"))
                .andExpect(jsonPath("$.requester.name").value("Ana López"));
    }

    @Test
    void rejectsTicketWithBlankTitle() throws Exception {
        String body = """
                {"title": "",
                 "description": "Desde esta mañana",
                 "categoryId": 1,
                 "requesterId": 1}
                """;

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].message", containsInAnyOrder(
                        "El título es obligatorio",
                        "El tamaño del título es de 5 a 120 caracteres")))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"No enciende"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El cuerpo de la solicitud no es un JSON válido."));
    }

    @Test
    void returnsNotFoundWhenCategoryDoesNotExist() throws Exception {
        User requester = userRepository.save(new User("Ana López", "ana@example.com", UserRole.USER));

        String body = """
                {"title": "No enciende la impresora",
                 "description": "Desde esta mañana",
                 "categoryId": 999,
                 "requesterId": %d}
                """.formatted(requester.getId());

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(containsString("999")));
    }

    @Test
    void findsTicketByLocationUrl() throws Exception {
        User requester = userRepository.save(new User("Ana López", "ana@example.com", UserRole.USER));

        String body = """
                {"title": "No enciende la impresora",
                 "description": "Desde esta mañana",
                 "categoryId": 1,
                 "requesterId": %d}
                """.formatted(requester.getId());

        MvcResult result = mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        String location = result.getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("No enciende la impresora"))
                .andExpect(jsonPath("$.category.name").value("Hardware y Equipos"))
                .andExpect(jsonPath("$.requester.name").value("Ana López"))
                .andExpect(jsonPath("$.assignedTo").value(nullValue()));
        ;
    }

    @Test
    void returnsNotFoundWhenTicketDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/tickets/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(containsString("999")));
    }

    @Test
    void assignsTechnicianToOpenTicket() throws Exception {
        User technician = userRepository.save(
                new User("Carlos Ruiz", "carlos@example.com", UserRole.TECHNICIAN));
        Ticket ticket = saveOpenTicket();

        String body = """
                {"technicianId": %d}
                """.formatted(technician.getId());

        mockMvc.perform(patch("/api/tickets/{id}/assignee", ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedTo.id").value(technician.getId()))
                .andExpect(jsonPath("$.assignedTo.name").value("Carlos Ruiz"));
    }

    @Test
    void rejectsAssignmentToNonTechnician() throws Exception {
        Ticket ticket = saveOpenTicket();

        String body = """
                {"technicianId": %d}
                """.formatted(ticket.getRequester().getId());

        mockMvc.perform(patch("/api/tickets/{id}/assignee", ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("TECHNICIAN")));
    }

    @Test
    void rejectsAssignmentWhenTicketIsClosed() throws Exception {
        User technician = userRepository.save(
                new User("Carlos Ruiz", "carlos@example.com", UserRole.TECHNICIAN));

        Ticket ticket = saveOpenTicket();

        jdbcTemplate.update("UPDATE tickets SET status = 'CLOSED' WHERE id = ?", ticket.getId());
        entityManager.clear();

        String body = """
                {"technicianId": %d}
                """.formatted(technician.getId());

        mockMvc.perform(patch("/api/tickets/{id}/assignee", ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("cerrado")));
    }

    @Test
    void changesStatusToInProgress() throws Exception {
        User technician = userRepository.save(
                new User("Carlos Ruiz", "carlos@example.com", UserRole.TECHNICIAN));
        Ticket ticket = saveOpenTicket();
        ticket.assignTo(technician);

        String body = """
                {"status": "IN_PROGRESS"}
                """;

        mockMvc.perform(patch("/api/tickets/{id}/status", ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void listsTicketsNewestFirstAndFiltersByStatus() throws Exception {
        User requester = userRepository.save(
                new User("Ana López", "ana@example.com", UserRole.USER));
        User technician = userRepository.save(
                new User("Carlos Ruiz", "carlos@example.com", UserRole.TECHNICIAN));
        Category category = categoryRepository.findById(1L).orElseThrow();

        ticketRepository.save(new Ticket("Primer ticket", "Desc", null, category, requester));
        Ticket second = ticketRepository.save(new Ticket("Segundo ticket", "Desc", null, category, requester));
        ticketRepository.save(new Ticket("Tercer ticket", "Desc", null, category, requester));

        second.assignTo(technician);
        second.changeStatus(TicketStatus.IN_PROGRESS);

        mockMvc.perform(get("/api/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].title").value("Tercer ticket"));

        mockMvc.perform(get("/api/tickets?status=IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Segundo ticket"));
    }

    private Ticket saveOpenTicket() {
        User requester = userRepository.save(
                new User("Ana López", "ana@example.com", UserRole.USER));
        Category category = categoryRepository.findById(1L).orElseThrow();

        return ticketRepository.save(new Ticket(
                "No enciende la impresora",
                "Desde esta mañana",
                null,
                category,
                requester));
    }

    @Test
    void rejectsInvalidTransition() throws Exception {
        Ticket ticket = saveOpenTicket();

        String body = """
            {"status": "CLOSED"}
            """;

        mockMvc.perform(patch("/api/tickets/{id}/status", ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("OPEN a CLOSED")));
    }

    @Test
    void rejectsInProgressWithoutTechnician() throws Exception {
        Ticket ticket = saveOpenTicket();

        String body = """
            {"status": "IN_PROGRESS"}
            """;

        mockMvc.perform(patch("/api/tickets/{id}/status", ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("técnico")));
    }
}
