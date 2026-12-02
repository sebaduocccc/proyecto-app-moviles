package cl.mastermartini.ms_catalogo.dto;

import java.util.Map;

public record ErrorResponse(
        int status,
        String mensaje,
        Map<String, String> errores
) {
}
