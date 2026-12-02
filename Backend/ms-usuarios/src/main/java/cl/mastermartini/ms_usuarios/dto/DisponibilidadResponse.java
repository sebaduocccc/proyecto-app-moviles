package cl.mastermartini.ms_usuarios.dto;

public record DisponibilidadResponse(
        boolean emailDisponible,
        boolean usernameDisponible
) {
}
