package cl.mastermartini.ms_catalogo.service;

import cl.mastermartini.ms_catalogo.dto.RecetaRequest;
import cl.mastermartini.ms_catalogo.dto.RecetaResponse;
import cl.mastermartini.ms_catalogo.exception.RecursoNoEncontradoException;
import cl.mastermartini.ms_catalogo.model.Producto;
import cl.mastermartini.ms_catalogo.model.Receta;
import cl.mastermartini.ms_catalogo.repository.ProductoRepository;
import cl.mastermartini.ms_catalogo.repository.RecetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecetaService {

    private final RecetaRepository recetaRepository;
    private final ProductoRepository productoRepository;

    public RecetaService(RecetaRepository recetaRepository, ProductoRepository productoRepository) {
        this.recetaRepository = recetaRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<RecetaResponse> listar(List<Long> ids) {
        List<Receta> recetas = (ids == null || ids.isEmpty())
                ? recetaRepository.findAll()
                : recetaRepository.findAllById(ids);
        return recetas.stream().map(RecetaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public RecetaResponse obtener(Long id) {
        return RecetaResponse.desde(buscar(id));
    }

    @Transactional
    public RecetaResponse crear(RecetaRequest request) {
        Receta receta = new Receta();
        copiarDatos(request, receta);
        return RecetaResponse.desde(recetaRepository.save(receta));
    }

    @Transactional
    public RecetaResponse actualizar(Long id, RecetaRequest request) {
        Receta receta = buscar(id);
        copiarDatos(request, receta);
        return RecetaResponse.desde(recetaRepository.save(receta));
    }

    @Transactional
    public void eliminar(Long id) {
        Receta receta = buscar(id);
        for (Producto producto : productoRepository.findByRecetaId(id)) {
            producto.getRecetaIds().remove(id);
        }
        recetaRepository.delete(receta);
    }

    Receta buscar(Long id) {
        return recetaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + id));
    }

    private void copiarDatos(RecetaRequest request, Receta receta) {
        receta.setTitle(request.title().trim());
        receta.setAuthor(request.author().trim());
        receta.setImageUri(request.imageUri());
        receta.setTiempoMin(request.tiempoMin());
        receta.setVideoUrl(request.videoUrl() == null || request.videoUrl().isBlank() ? null : request.videoUrl().trim());
        if (request.esPro() != null) {
            receta.setEsPro(request.esPro());
        }

        receta.getIngredientes().clear();
        request.ingredientes().forEach(ingrediente -> receta.getIngredientes().add(ingrediente.trim()));

        receta.getPasos().clear();
        request.pasos().forEach(paso -> receta.getPasos().add(paso.aModelo()));
    }
}
