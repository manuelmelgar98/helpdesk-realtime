package io.github.manuelmelgar98.helpdesk.tickets;

import java.time.Instant;

public record TicketSummaryResponse(
        Long id,
        String title,
        TicketStatus status,
        TicketPriority priority,
        TicketResponse.CategorySummary category,
        Instant createdAt
) {

    public record CategorySummary(Long id, String name, String icon) {}

    public static TicketSummaryResponse from(Ticket ticket) {
        return new TicketSummaryResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getStatus(),
                ticket.getPriority(),
                new TicketResponse.CategorySummary(
                        ticket.getCategory().getId(),
                        ticket.getCategory().getName(),
                        ticket.getCategory().getIcon()
                ),
                ticket.getCreatedAt()
        );
    }
}
