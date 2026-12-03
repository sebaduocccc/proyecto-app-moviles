package cl.mastermartini.ms_catalogo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RecetaRequest(

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 100, message = "El título no puede superar los 100 caracteres")
        String title,

        @NotBlank(message = "El autor es obligatorio")
        @Size(max = 100, message = "El autor no puede superar los 100 caracteres")
        String author,

        String imageUri,

        @NotNull(message = "El tiempo es obligatorio")
        @Min(value = 1, message = "El tiempo debe ser de al menos 1 minuto")
        Integer tiempoMin,

        @NotEmpty(message = "Agrega al menos un ingrediente")
        List<@NotBlank(message = "Los ingredientes no pueden estar vacíos") String> ingredientes,

        @NotEmpty(message = "Agrega al menos un paso")
        List<@Valid PasoDto> pasos,

        @Size(max = 500, message = "La dirección del video no puede superar los 500 caracteres")
        String videoUrl,

        Boolean esPro
) {
}
