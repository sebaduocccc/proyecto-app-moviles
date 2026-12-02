package cl.mastermartini.ms_catalogo.service;

import cl.mastermartini.ms_catalogo.dto.ProductoRequest;
import cl.mastermartini.ms_catalogo.dto.ProductoResponse;
import cl.mastermartini.ms_catalogo.dto.RecetaResponse;
import cl.mastermartini.ms_catalogo.exception.DatoInvalidoException;
import cl.mastermartini.ms_catalogo.exception.RecursoNoEncontradoException;
import cl.mastermartini.ms_catalogo.model.Producto;
import cl.mastermartini.ms_catalogo.repository.ProductoRepository;
import cl.mastermartini.ms_catalogo.repository.RecetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final RecetaRepository recetaRepository;

    public ProductoService(ProductoRepository productoRepository, RecetaRepository recetaRepository) {
        this.productoRepository = productoRepository;
        this.recetaRepository = recetaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAll().stream().map(ProductoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<RecetaResponse> recetasDelProducto(Long id) {
        Producto producto = buscar(id);
        return recetaRepository.findAllById(producto.getRecetaIds()).stream()
                .map(RecetaResponse::desde)
                .toList();
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        Producto producto = new Producto();
        copiarDatos(request, producto);
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscar(id);
        copiarDatos(request, producto);
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        productoRepository.delete(buscar(id));
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + id));
    }

    private void copiarDatos(ProductoRequest request, Producto producto) {
        List<Long> recetaIds = request.recetaIds() == null
                ? List.of()
                : request.recetaIds().stream().distinct().toList();

        for (Long recetaId : recetaIds) {
            if (!recetaRepository.existsById(recetaId)) {
                throw new DatoInvalidoException("recetaIds", "No existe la receta con id " + recetaId);
            }
        }

        producto.setName(request.name().trim());
        producto.setPrice(request.price());
        producto.setImageUri(request.imageUri());
        producto.getRecetaIds().clear();
        producto.getRecetaIds().addAll(recetaIds);
    }
}
