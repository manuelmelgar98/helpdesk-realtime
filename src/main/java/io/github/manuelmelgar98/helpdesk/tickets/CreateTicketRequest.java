package io.github.manuelmelgar98.helpdesk.tickets;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(min = 5, max = 120, message = "El tamaño del título es de 5 a 120 caracteres")
        String title,
        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 2000, message = "La descripción debe tener un máximo de 2000 caracteres")
        String description,
        TicketPriority priority,
        @NotNull(message = "La categoría es obligatoria")
        @Positive(message = "El id de la categoría debe ser positivo")
        Long categoryId,
        @NotNull(message = "El solicitante es obligatorio")
        @Positive(message = "El id del usuario debe ser positivo")
        Long requesterId
) {
}
