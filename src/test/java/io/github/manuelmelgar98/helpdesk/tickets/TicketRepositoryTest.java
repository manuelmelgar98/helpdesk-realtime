package io.github.manuelmelgar98.helpdesk.tickets;

import io.github.manuelmelgar98.helpdesk.users.User;
import io.github.manuelmelgar98.helpdesk.users.UserRole;
import io.github.manuelmelgar98.helpdesk.users.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import io.github.manuelmelgar98.helpdesk.TestcontainersConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class TicketRepositoryTest {

    @Autowired
    TicketRepository ticketRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    TestEntityManager entityManager;

    @Test
    void savesTicketAndReadsItBackWithCategoryAndRequester() {
        // Arrange
        User requester = userRepository.save(
                new User("Ana López", "ana@example.com", UserRole.USER));
        Category category = categoryRepository.findAll().getFirst();

        // Act
        Ticket saved = ticketRepository.save(new Ticket(
                "No enciende la impresora",
                "La impresora del área de ventas no enciende desde esta mañana.",
                TicketPriority.HIGH,
                category,
                requester));

        entityManager.flush();  // manda el INSERT a la base ahora
        entityManager.clear();  // vacía la caché: lo siguiente se lee de la base

        // Assert
        Ticket found = ticketRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getStatus()).isEqualTo(TicketStatus.OPEN);
        assertThat(found.getPriority()).isEqualTo(TicketPriority.HIGH);
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getAssignedTo()).isNull();
        assertThat(found.getCategory().getName()).isEqualTo(category.getName());
        assertThat(found.getRequester().getEmail()).isEqualTo("ana@example.com");
    }
}