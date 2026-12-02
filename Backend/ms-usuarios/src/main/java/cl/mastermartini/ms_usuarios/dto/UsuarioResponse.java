package cl.mastermartini.ms_usuarios.dto;

import cl.mastermartini.ms_usuarios.model.Rol;
import cl.mastermartini.ms_usuarios.model.Usuario;

public record UsuarioResponse(
        Long id,
        String nombre,
        String apellido,
        String username,
        String email,
        String fechaNacimiento,
        Rol role,
        String imageUri
) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getUsername(),
                usuario.getEmail(),
                usuario.getFechaNacimiento(),
                usuario.getRole(),
                usuario.getImageUri()
        );
    }
}
