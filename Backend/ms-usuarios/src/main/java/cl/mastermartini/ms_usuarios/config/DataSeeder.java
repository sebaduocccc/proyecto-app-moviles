package cl.mastermartini.ms_usuarios.config;

import cl.mastermartini.ms_usuarios.model.Rol;
import cl.mastermartini.ms_usuarios.model.Usuario;
import cl.mastermartini.ms_usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                crear("admin", "garcia", "admin", "admin@mastermartini.cl", "admin", "01/01/2001", Rol.ADMIN),
                crear("vicentito", "garcia", "vixo01", "vicentito@gmail.com", "vicenteDios", "17/07/2000", Rol.USUARIO),
                crear("rodri", "baes", "rodri", "srbaes@gmail.com", "rodri", "30/09/1999", Rol.USUARIO)
        ));
    }

    private Usuario crear(String nombre, String apellido, String username, String email,
                          String password, String fechaNacimiento, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setApellido(apellido);
        usuario.setUsername(username);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setFechaNacimiento(fechaNacimiento);
        usuario.setRole(rol);
        return usuario;
    }
}
