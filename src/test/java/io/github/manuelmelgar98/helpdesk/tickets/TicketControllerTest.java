package io.github.manuelmelgar98.helpdesk.tickets;

import io.github.manuelmelgar98.helpdesk.TestcontainersConfiguration;
import io.github.manuelmelgar98.helpdesk.users.User;
import io.github.manuelmelgar98.helpdesk.users.UserRepository;
import io.github.manuelmelgar98.helpdesk.users.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class TicketControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;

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
}
