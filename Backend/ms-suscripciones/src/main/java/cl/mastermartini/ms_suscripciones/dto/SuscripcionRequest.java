package cl.mastermartini.ms_suscripciones.dto;

import cl.mastermartini.ms_suscripciones.model.Plan;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SuscripcionRequest(

        @NotNull(message = "El usuario es obligatorio")
        @Positive(message = "El usuario no es válido")
        Long usuarioId,

        @NotNull(message = "El plan es obligatorio")
        Plan plan
) {
}
