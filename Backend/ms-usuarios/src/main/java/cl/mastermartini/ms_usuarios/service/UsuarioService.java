package cl.mastermartini.ms_usuarios.service;

import cl.mastermartini.ms_usuarios.dto.DisponibilidadResponse;
import cl.mastermartini.ms_usuarios.dto.LoginRequest;
import cl.mastermartini.ms_usuarios.dto.UsuarioRequest;
import cl.mastermartini.ms_usuarios.dto.UsuarioResponse;
import cl.mastermartini.ms_usuarios.exception.ConflictoException;
import cl.mastermartini.ms_usuarios.exception.CredencialesInvalidasException;
import cl.mastermartini.ms_usuarios.exception.DatoInvalidoException;
import cl.mastermartini.ms_usuarios.exception.RecursoNoEncontradoException;
import cl.mastermartini.ms_usuarios.model.Rol;
import cl.mastermartini.ms_usuarios.model.Usuario;
import cl.mastermartini.ms_usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse login(LoginRequest request) {
        Usuario usuario = repository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(CredencialesInvalidasException::new);

        if (!passwordEncoder.matches(request.password(), usuario.getPassword())) {
            throw new CredencialesInvalidasException();
        }
        return UsuarioResponse.desde(usuario);
    }

    public List<UsuarioResponse> listar() {
        return repository.findAll().stream()
                .map(UsuarioResponse::desde)
                .toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        if (request.password() == null || request.password().isBlank()) {
            throw new DatoInvalidoException("password", "La contraseña es obligatoria");
        }
        validarDisponibilidad(request.email(), request.username(), null);

        Usuario usuario = new Usuario();
        copiarDatos(request, usuario);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRole(request.role() != null ? request.role() : Rol.USUARIO);

        return UsuarioResponse.desde(repository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscar(id);
        validarDisponibilidad(request.email(), request.username(), id);

        copiarDatos(request, usuario);
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        if (request.role() != null) {
            usuario.setRole(request.role());
        }

        return UsuarioResponse.desde(repository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    public DisponibilidadResponse disponibilidad(String email, String username, Long excluirId) {
        boolean emailDisponible = email == null || email.isBlank() || !estaEnUso(repository.findByEmailIgnoreCase(email.trim()).orElse(null), excluirId);
        boolean usernameDisponible = username == null || username.isBlank() || !estaEnUso(repository.findByUsernameIgnoreCase(username.trim()).orElse(null), excluirId);
        return new DisponibilidadResponse(emailDisponible, usernameDisponible);
    }

    private void validarDisponibilidad(String email, String username, Long excluirId) {
        DisponibilidadResponse disponibilidad = disponibilidad(email, username, excluirId);
        if (!disponibilidad.emailDisponible()) {
            throw new ConflictoException("email", "Este correo ya está registrado");
        }
        if (!disponibilidad.usernameDisponible()) {
            throw new ConflictoException("username", "Este nombre de usuario ya existe");
        }
    }

    private boolean estaEnUso(Usuario encontrado, Long excluirId) {
        return encontrado != null && !encontrado.getId().equals(excluirId);
    }

    private Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
    }

    private void copiarDatos(UsuarioRequest request, Usuario usuario) {
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setUsername(request.username().trim());
        usuario.setEmail(request.email().trim().toLowerCase());
        usuario.setFechaNacimiento(request.fechaNacimiento());
        usuario.setImageUri(request.imageUri());
    }
}
