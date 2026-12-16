package io.github.manuelmelgar98.helpdesk.tickets;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query(value = """
            SELECT t FROM Ticket t
            JOIN FETCH t.category
            WHERE (:status IS NULL OR t.status = :status)
            """,
            countQuery = """
            SELECT COUNT(t) FROM Ticket t
            WHERE (:status IS NULL OR t.status = :status)
            """)
    Page<Ticket> findAllWithCategory(@Param("status") TicketStatus status, Pageable pageable);
}
