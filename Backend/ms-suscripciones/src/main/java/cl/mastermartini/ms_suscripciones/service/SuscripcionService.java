package cl.mastermartini.ms_suscripciones.service;

import cl.mastermartini.ms_suscripciones.dto.SuscripcionRequest;
import cl.mastermartini.ms_suscripciones.dto.SuscripcionResponse;
import cl.mastermartini.ms_suscripciones.exception.ConflictoException;
import cl.mastermartini.ms_suscripciones.exception.RecursoNoEncontradoException;
import cl.mastermartini.ms_suscripciones.model.EstadoSuscripcion;
import cl.mastermartini.ms_suscripciones.model.Suscripcion;
import cl.mastermartini.ms_suscripciones.repository.SuscripcionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class SuscripcionService {

    private final SuscripcionRepository repository;

    public SuscripcionService(SuscripcionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<SuscripcionResponse> listar() {
        return repository.findAll().stream().map(SuscripcionResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public SuscripcionResponse obtener(Long id) {
        return SuscripcionResponse.desde(buscar(id));
    }

    @Transactional(readOnly = true)
    public SuscripcionResponse obtenerPorUsuario(Long usuarioId) {
        return repository.findByUsuarioId(usuarioId)
                .map(SuscripcionResponse::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("El usuario " + usuarioId + " no tiene suscripción"));
    }

    @Transactional
    public SuscripcionResponse suscribir(SuscripcionRequest request) {
        Suscripcion suscripcion = repository.findByUsuarioId(request.usuarioId()).orElseGet(Suscripcion::new);
        if (suscripcion.getId() != null && suscripcion.estaActiva()) {
            throw new ConflictoException("usuarioId", "El usuario ya tiene una suscripción PRO activa");
        }

        LocalDate hoy = LocalDate.now();
        suscripcion.setUsuarioId(request.usuarioId());
        suscripcion.setPlan(request.plan());
        suscripcion.setPrecio(request.plan().getPrecio());
        suscripcion.setEstado(EstadoSuscripcion.ACTIVA);
        suscripcion.setFechaInicio(hoy);
        suscripcion.setFechaFin(hoy.plusMonths(request.plan().getMeses()));
        return SuscripcionResponse.desde(repository.save(suscripcion));
    }

    @Transactional
    public SuscripcionResponse cancelar(Long id) {
        Suscripcion suscripcion = buscar(id);
        if (!suscripcion.estaActiva()) {
            throw new ConflictoException("estado", "La suscripción no está activa");
        }
        suscripcion.setEstado(EstadoSuscripcion.CANCELADA);
        return SuscripcionResponse.desde(repository.save(suscripcion));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Suscripcion buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la suscripción con id " + id));
    }
}
