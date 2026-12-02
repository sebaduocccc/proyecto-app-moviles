package cl.mastermartini.ms_catalogo.config;

import cl.mastermartini.ms_catalogo.dto.PasoDto;
import cl.mastermartini.ms_catalogo.model.Producto;
import cl.mastermartini.ms_catalogo.model.Receta;
import cl.mastermartini.ms_catalogo.repository.ProductoRepository;
import cl.mastermartini.ms_catalogo.repository.RecetaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RecetaRepository recetaRepository;
    private final ProductoRepository productoRepository;
    private final JsonMapper jsonMapper;

    public DataSeeder(RecetaRepository recetaRepository, ProductoRepository productoRepository, JsonMapper jsonMapper) {
        this.recetaRepository = recetaRepository;
        this.productoRepository = productoRepository;
        this.jsonMapper = jsonMapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (recetaRepository.count() > 0 || productoRepository.count() > 0) {
            return;
        }

        Map<Long, Long> idsNuevos = new HashMap<>();
        for (RecetaSeed seed : leer("data/recetas.json", new TypeReference<List<RecetaSeed>>() {})) {
            Receta receta = new Receta();
            receta.setTitle(seed.title());
            receta.setAuthor(seed.author());
            receta.setImageUri(seed.imageUri());
            receta.setTiempoMin(seed.tiempoMin());
            receta.setVideoId(seed.videoId());
            receta.setEsPro(Boolean.TRUE.equals(seed.esPro()));
            receta.getIngredientes().addAll(seed.ingredientes());
            seed.pasos().forEach(paso -> receta.getPasos().add(paso.aModelo()));
            idsNuevos.put(seed.id(), recetaRepository.save(receta).getId());
        }

        for (ProductoSeed seed : leer("data/productos.json", new TypeReference<List<ProductoSeed>>() {})) {
            Producto producto = new Producto();
            producto.setName(seed.name());
            producto.setPrice(seed.price());
            producto.setImageUri(seed.imageUri());
            seed.recetaIds().stream()
                    .map(idsNuevos::get)
                    .filter(id -> id != null)
                    .forEach(producto.getRecetaIds()::add);
            productoRepository.save(producto);
        }
    }

    private <T> T leer(String ruta, TypeReference<T> tipo) throws IOException {
        try (InputStream entrada = new ClassPathResource(ruta).getInputStream()) {
            return jsonMapper.readValue(entrada, tipo);
        }
    }

    private record RecetaSeed(Long id, String title, String author, String imageUri, Integer tiempoMin,
                              List<String> ingredientes, List<PasoDto> pasos, String videoId,
                              Boolean esPro) {
    }

    private record ProductoSeed(Long id, String name, Integer price, String imageUri, List<Long> recetaIds) {
    }
}
