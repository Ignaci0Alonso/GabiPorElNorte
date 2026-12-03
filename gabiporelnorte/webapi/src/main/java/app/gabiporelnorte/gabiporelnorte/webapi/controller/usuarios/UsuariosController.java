package app.gabiporelnorte.gabiporelnorte.webapi.controller.usuarios;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import app.gabiporelnorte.gabiporelnorte.business.usuarios.service.UsuariosService;
import app.gabiporelnorte.gabiporelnorte.business.shared.anotations.Operation;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.usuarios.mapper.UsuariosControllerMapper;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.usuarios.request.PasswordRequest;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.usuarios.request.UsuariosCreateRequest;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.usuarios.request.UsuariosUpdateRequest;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.usuarios.response.UsuariosResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/webapi/usuarios")
public class UsuariosController {

    private final UsuariosService service;

    private final UsuariosControllerMapper mapper;

    @GetMapping ("/me")
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Obtener el perfil", description = "Obtiene el usuario autenticado", entity = "Usuarios")
    public UsuariosResponse getPerfil(@AuthenticationPrincipal UserDetails user) {
        return mapper.toResponse(service.getUsuarioByUsername(user.getUsername()));
    }

    @PutMapping ("/me")
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Actualizar el perfil", description = "Actualiza el usuario autenticado", entity = "Usuarios")
    public UsuariosResponse updatePerfil(@AuthenticationPrincipal UserDetails user, @Valid @RequestBody UsuariosUpdateRequest request) {
        UUID id = service.getUsuarioByUsername(user.getUsername()).getId();
        return mapper.toResponse(service.updateUsuario(id, mapper.toDto(id, request)));
    }

    @PutMapping ("/me/password")
    @ResponseStatus (HttpStatus.NO_CONTENT)
    @Operation(name = "Cambiar la password", description = "Cambia la password del usuario autenticado", entity = "Usuarios")
    public void cambiarPassword(@AuthenticationPrincipal UserDetails user, @Valid @RequestBody PasswordRequest request) {
        service.cambiarPassword(user.getUsername(), request.getActual(), request.getNueva());
    }

    @GetMapping 
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Obtener todos los usuarios", description = "Obtiene todos los usuarios", entity = "Usuarios")
    public Page<UsuariosResponse> getAllUsuarios(Pageable pageable) {
        return service.getAllUsuarios(pageable).map(mapper::toResponse);
    }

    @GetMapping ("/{id}")
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Obtener un usuario por ID", description = "Obtiene un usuario por su ID", entity = "Usuarios")
    public UsuariosResponse getUsuarioById(@PathVariable UUID id) {
        return mapper.toResponse(service.getUsuarioById(id));
    }

    @PostMapping 
    @ResponseStatus (HttpStatus.CREATED)
    @Operation(name = "Crear un usuario", description = "Crea un usuario", entity = "Usuarios")
    public UsuariosResponse createUsuario(@Valid @RequestBody UsuariosCreateRequest request) {
        return mapper.toResponse(service.createUsuario(mapper.toDto(request)));
    }

    @PutMapping ("/{id}")
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Actualizar un usuario existente", description = "Actualiza un usuario existente", entity = "Usuarios")
    public UsuariosResponse updateUsuario(@PathVariable UUID id, @Valid @RequestBody UsuariosUpdateRequest request) {
        return mapper.toResponse(service.updateUsuario(id, mapper.toDto(id, request)));
    }

    @DeleteMapping ("/{id}")
    @ResponseStatus (HttpStatus.NO_CONTENT)
    @Operation(name = "Eliminar un usuario existente", description = "Elimina un usuario existente", entity = "Usuarios")
    public void deleteUsuario(@PathVariable UUID id) {
        service.deleteUsuario(id);
    }

}
