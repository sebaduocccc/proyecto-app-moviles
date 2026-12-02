package cl.mastermartini.ms_suscripciones.dto;

import cl.mastermartini.ms_suscripciones.model.EstadoSuscripcion;
import cl.mastermartini.ms_suscripciones.model.Plan;
import cl.mastermartini.ms_suscripciones.model.Suscripcion;

import java.time.LocalDate;

public record SuscripcionResponse(
        Long id,
        Long usuarioId,
        Plan plan,
        Integer precio,
        EstadoSuscripcion estado,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        boolean activa
) {

    public static SuscripcionResponse desde(Suscripcion suscripcion) {
        return new SuscripcionResponse(
                suscripcion.getId(),
                suscripcion.getUsuarioId(),
                suscripcion.getPlan(),
                suscripcion.getPrecio(),
                suscripcion.getEstado(),
                suscripcion.getFechaInicio(),
                suscripcion.getFechaFin(),
                suscripcion.estaActiva()
        );
    }
}
