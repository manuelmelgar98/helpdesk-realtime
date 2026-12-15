package io.github.manuelmelgar98.helpdesk.tickets;

import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(
        @NotNull(message = "El estatus es obligatorio")
        TicketStatus status
) {
}
