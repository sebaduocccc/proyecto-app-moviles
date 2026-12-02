package cl.mastermartini.ms_suscripciones.config;

import cl.mastermartini.ms_suscripciones.model.EstadoSuscripcion;
import cl.mastermartini.ms_suscripciones.model.Plan;
import cl.mastermartini.ms_suscripciones.model.Suscripcion;
import cl.mastermartini.ms_suscripciones.repository.SuscripcionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {

    // id de "vixo01" en ms-usuarios (el segundo usuario de prueba)
    private static final long USUARIO_PRO = 2L;

    private final SuscripcionRepository repository;

    public DataSeeder(SuscripcionRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        LocalDate hoy = LocalDate.now();
        Suscripcion suscripcion = new Suscripcion();
        suscripcion.setUsuarioId(USUARIO_PRO);
        suscripcion.setPlan(Plan.ANUAL);
        suscripcion.setPrecio(Plan.ANUAL.getPrecio());
        suscripcion.setEstado(EstadoSuscripcion.ACTIVA);
        suscripcion.setFechaInicio(hoy);
        suscripcion.setFechaFin(hoy.plusMonths(Plan.ANUAL.getMeses()));
        repository.save(suscripcion);
    }
}
