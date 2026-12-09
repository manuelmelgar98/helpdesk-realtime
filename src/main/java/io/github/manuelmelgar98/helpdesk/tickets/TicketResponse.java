package io.github.manuelmelgar98.helpdesk.tickets;

import io.github.manuelmelgar98.helpdesk.users.User;
import java.time.Instant;

public record TicketResponse(
        Long id,
        String title,
        String description,
        TicketStatus status,
        TicketPriority priority,
        CategorySummary category,
        UserSummary requester,
        UserSummary assignedTo,
        Instant createdAt,
        Instant updatedAt
) {
    public record CategorySummary(Long id, String name, String icon) {}

    public record UserSummary(Long id, String name) {}

    public static TicketResponse from(Ticket ticket) {
        User assigned = ticket.getAssignedTo();

        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getStatus(),
                ticket.getPriority(),
                new CategorySummary(
                        ticket.getCategory().getId(),
                        ticket.getCategory().getName(),
                        ticket.getCategory().getIcon()
                ),
                new UserSummary(
                        ticket.getRequester().getId(),
                        ticket.getRequester().getName()
                ),
                assigned != null
                        ? new UserSummary(assigned.getId(), assigned.getName())
                        : null,
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}
