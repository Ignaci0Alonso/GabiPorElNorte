package app.gabiporelnorte.gabiporelnorte.business.usuarios.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.gabiporelnorte.gabiporelnorte.business.shared.anotations.Operation;
import app.gabiporelnorte.gabiporelnorte.business.shared.enums.RoleEnum;
import app.gabiporelnorte.gabiporelnorte.business.shared.exception.NotFoundException;
import app.gabiporelnorte.gabiporelnorte.business.shared.mail.MailService;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.dto.UsuariosCreateDto;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.dto.UsuariosDto;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.dto.UsuariosUpdateDto;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.mapper.UsuariosDtoMapper;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.persistence.Usuarios;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.persistence.repository.UsuariosRepository;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@RequiredArgsConstructor
@Service 
public class UsuariosService {

    private static final int HORAS_CONFIRMACION = 24;

    private final UsuariosRepository repository;

    private final UsuariosDtoMapper mapper;

    private final PasswordEncoder passwordEncoder;

    private final MailService mailService;

    @Value("${app.front-url}")
    private String frontUrl;

    @Operation(name = "Obtener usuario por id", description = "Obtiene una usuario por su id", entity = "Usuarios")
    @Transactional(readOnly = true)
    public UsuariosDto getUsuarioById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new NotFoundException("La usuario no fue encontrada con id: " + id));
    }

    @Operation(name = "Obtener usuario por username", description = "Obtiene un usuario por su username", entity = "Usuarios")
    @Transactional(readOnly = true)
    public UsuariosDto getUsuarioByUsername(String username) {
        return repository.findByUsername(username)
                .map(mapper::toDto)
                .orElseThrow(() -> new NotFoundException("El usuario no fue encontrado: " + username));
    }

    @Operation(name = "Obtener usuario por login", description = "Obtiene un usuario por username o email", entity = "Usuarios")
    @Transactional(readOnly = true)
    public UsuariosDto getUsuarioByLogin(String login) {
        return repository.findByUsernameOrEmail(login, login)
                .map(mapper::toDto)
                .orElseThrow(() -> new NotFoundException("El usuario no fue encontrado: " + login));
    }

    @Operation(name = "Obtener todas las usuarios", description = "Obtiene todas las usuarios", entity = "Usuarios")
    @Transactional(readOnly = true)
    public Page<UsuariosDto> getAllUsuarios(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toDto);
    }

    // Alta por el administrador: activo sin confirmacion
    @Transactional
    public UsuariosDto createUsuario(UsuariosCreateDto usuariosCreateDto) {
        Usuarios usuario = toNuevoUsuario(usuariosCreateDto);
        usuario.setActivo(true);
        return mapper.toDto(repository.save(usuario));
    }

    // Registro publico: rol USER e inactivo hasta confirmar el email
    @Transactional
    public void registrar(UsuariosCreateDto usuariosCreateDto) {
        usuariosCreateDto.setRol(RoleEnum.USER);
        Usuarios usuario = toNuevoUsuario(usuariosCreateDto);
        usuario.setActivo(false);
        usuario.setTokenConfirmacion(UUID.randomUUID().toString());
        usuario.setTokenExpira(LocalDateTime.now().plusHours(HORAS_CONFIRMACION));
        repository.save(usuario);

        mailService.enviar(usuario.getEmail(), "Confirma tu cuenta en Gabi por el Norte",
                "Hola " + usuario.getUsername() + ",\n\nConfirma tu cuenta en las proximas " + HORAS_CONFIRMACION + " horas:\n"
                        + frontUrl + "/confirmar?token=" + usuario.getTokenConfirmacion(),
                null);
    }

    @Transactional
    public void confirmar(String token) {
        Usuarios usuario = repository.findByTokenConfirmacion(token)
                .filter(u -> u.getTokenExpira().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new ValidationException("El enlace de confirmacion no es valido o ha caducado"));
        usuario.setActivo(true);
        usuario.setTokenConfirmacion(null);
        usuario.setTokenExpira(null);
    }

    @Transactional
    public UsuariosDto updateUsuario(UUID id, UsuariosUpdateDto usuariosUpdateDto) {
        return repository.findById(id)
                .map(usuario -> {
                    mapper.updateEntity(usuario, usuariosUpdateDto);
                    return mapper.toDto(repository.save(usuario));
                })
                .orElseThrow(() -> new NotFoundException("La usuario no fue encontrada con id: " + id));
    }

    @Transactional
    public void cambiarPassword(String username, String actual, String nueva) {
        Usuarios usuario = repository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("El usuario no fue encontrado: " + username));
        if (!passwordEncoder.matches(actual, usuario.getPassword())) {
            throw new ValidationException("La password actual no es correcta");
        }
        usuario.setPassword(passwordEncoder.encode(nueva));
    }

    @Transactional
    public void deleteUsuario(UUID id) {
        repository.deleteById(id);
    }

    public long countAll() {
        return repository.count();
    }

    private Usuarios toNuevoUsuario(UsuariosCreateDto usuariosCreateDto) {
        if (repository.existsByUsernameOrEmail(usuariosCreateDto.getUsername(), usuariosCreateDto.getEmail())) {
            throw new ValidationException("El usuario o el email ya estan registrados");
        }
        Usuarios usuario = mapper.toEntity(usuariosCreateDto);
        usuario.setPassword(passwordEncoder.encode(usuariosCreateDto.getPassword()));
        return usuario;
    }

}
