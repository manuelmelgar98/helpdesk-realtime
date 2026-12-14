package io.github.manuelmelgar98.helpdesk.tickets;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignTechnicianRequest(
        @NotNull(message = "El técnico es obligatorio")
        @Positive(message = "El id del técnico debe ser positivo")
        Long technicianId
) {
}
