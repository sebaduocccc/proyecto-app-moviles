package cl.mastermartini.ms_usuarios.dto;

import java.util.Map;

public record ErrorResponse(
        int status,
        String mensaje,
        Map<String, String> errores
) {
}
