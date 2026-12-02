package cl.mastermartini.ms_usuarios.dto;

import cl.mastermartini.ms_usuarios.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
        String apellido,

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9_.]{3,20}$", message = "Entre 3 y 20 caracteres: letras, números, punto o guion bajo")
        String username,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        String email,

        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String password,

        @NotBlank(message = "La fecha de nacimiento es obligatoria")
        @Pattern(regexp = "^\\d{2}/\\d{2}/\\d{4}$", message = "La fecha debe tener formato dd/MM/yyyy")
        String fechaNacimiento,

        Rol role,

        String imageUri
) {
}
