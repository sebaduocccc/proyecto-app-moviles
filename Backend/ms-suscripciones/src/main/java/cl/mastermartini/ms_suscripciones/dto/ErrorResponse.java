package cl.mastermartini.ms_suscripciones.dto;

import java.util.Map;

public record ErrorResponse(
        int status,
        String mensaje,
        Map<String, String> errores
) {
}
