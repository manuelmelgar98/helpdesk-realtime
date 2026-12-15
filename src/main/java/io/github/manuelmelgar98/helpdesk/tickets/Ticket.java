package io.github.manuelmelgar98.helpdesk.tickets;

import io.github.manuelmelgar98.helpdesk.shared.BusinessRuleException;
import io.github.manuelmelgar98.helpdesk.users.User;
import io.github.manuelmelgar98.helpdesk.users.UserRole;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.FetchType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "tickets")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private TicketPriority priority;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id")
    private User assignedTo;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Ticket(String title,
                  String description,
                  TicketPriority priority,
                  Category category,
                  User requester) {
        this.title = Objects.requireNonNull(title, "title es obligatorio");
        this.description = Objects.requireNonNull(description, "description es obligatorio");
        this.priority = Objects.requireNonNullElse(priority, TicketPriority.MEDIUM);
        this.category = Objects.requireNonNull(category, "category es obligatorio");
        this.requester = Objects.requireNonNull(requester, "requester es obligatorio");
        this.status = TicketStatus.OPEN;
    }

    public void assignTo(User technician) {
        Objects.requireNonNull(technician, "technician es obligatorio");

        if (this.status == TicketStatus.CLOSED) {
            throw new BusinessRuleException("Un ticket cerrado no se puede reasignar");
        }

        if (technician.getRole() != UserRole.TECHNICIAN) {
            throw new BusinessRuleException("Solo se puede asignar el ticket a un usuario con rol TECHNICIAN");
        }

        this.assignedTo = technician;
    }

    public void changeStatus(TicketStatus newStatus) {
        Objects.requireNonNull(newStatus, "newStatus es obligatorio");

        if (!this.status.canTransitionTo(newStatus)) {
            throw new BusinessRuleException("No se puede cambiar el estado de " + this.status + " a " + newStatus);
        }

        if (newStatus == TicketStatus.IN_PROGRESS && this.assignedTo == null) {
            throw new BusinessRuleException("No se puede pasar a IN_PROGRESS sin un técnico asignado");
        }

        this.status = newStatus;
    }
}
