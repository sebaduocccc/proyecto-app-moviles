package cl.mastermartini.ms_catalogo.dto;

import cl.mastermartini.ms_catalogo.model.Producto;

import java.util.List;

public record ProductoResponse(
        Long id,
        String name,
        Integer price,
        String imageUri,
        List<Long> recetaIds
) {

    public static ProductoResponse desde(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getName(),
                producto.getPrice(),
                producto.getImageUri(),
                List.copyOf(producto.getRecetaIds())
        );
    }
}
