package cl.mastermartini.ms_catalogo.dto;

import cl.mastermartini.ms_catalogo.model.Paso;
import jakarta.validation.constraints.NotBlank;

public record PasoDto(

        @NotBlank(message = "Cada paso debe tener texto")
        String texto,

        String imageUri
) {

    public static PasoDto desde(Paso paso) {
        return new PasoDto(paso.getTexto(), paso.getImageUri());
    }

    public Paso aModelo() {
        return new Paso(texto.trim(), imageUri);
    }
}
