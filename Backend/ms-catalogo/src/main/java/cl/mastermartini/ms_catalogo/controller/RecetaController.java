package cl.mastermartini.ms_catalogo.controller;

import cl.mastermartini.ms_catalogo.dto.RecetaRequest;
import cl.mastermartini.ms_catalogo.dto.RecetaResponse;
import cl.mastermartini.ms_catalogo.service.RecetaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recetas")
public class RecetaController {

    private final RecetaService service;

    public RecetaController(RecetaService service) {
        this.service = service;
    }

    @GetMapping
    public List<RecetaResponse> listar(@RequestParam(required = false) List<Long> ids) {
        return service.listar(ids);
    }

    @GetMapping("/{id}")
    public RecetaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecetaResponse crear(@Valid @RequestBody RecetaRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    public RecetaResponse actualizar(@PathVariable Long id, @Valid @RequestBody RecetaRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
