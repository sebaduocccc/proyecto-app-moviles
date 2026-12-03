package cl.mastermartini.ms_catalogo.dto;

import cl.mastermartini.ms_catalogo.model.Receta;

import java.util.List;

public record RecetaResponse(
        Long id,
        String title,
        String author,
        String imageUri,
        Integer tiempoMin,
        List<String> ingredientes,
        List<PasoDto> pasos,
        String videoUrl,
        boolean esPro
) {

    public static RecetaResponse desde(Receta receta) {
        return new RecetaResponse(
                receta.getId(),
                receta.getTitle(),
                receta.getAuthor(),
                receta.getImageUri(),
                receta.getTiempoMin(),
                List.copyOf(receta.getIngredientes()),
                receta.getPasos().stream().map(PasoDto::desde).toList(),
                receta.getVideoUrl(),
                receta.isEsPro()
        );
    }
}
