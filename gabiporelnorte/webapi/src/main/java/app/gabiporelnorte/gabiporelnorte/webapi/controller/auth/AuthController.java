package app.gabiporelnorte.gabiporelnorte.webapi.controller.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import app.gabiporelnorte.gabiporelnorte.business.shared.anotations.Operation;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.service.UsuariosService;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.auth.request.RegistroRequest;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.usuarios.mapper.UsuariosControllerMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// Login y logout los atiende Spring Security (ver SecurityConfig)
@RestController
@RequiredArgsConstructor
@RequestMapping("/webapi/auth")
public class AuthController {

    private final UsuariosService service;

    private final UsuariosControllerMapper mapper;

    @GetMapping ("/csrf")
    @ResponseStatus (HttpStatus.NO_CONTENT)
    @Operation(name = "Obtener token CSRF", description = "Genera la cookie XSRF-TOKEN", entity = "Auth")
    public void csrf(CsrfToken token) {
        token.getToken();
    }

    @PostMapping ("/registro")
    @ResponseStatus (HttpStatus.CREATED)
    @Operation(name = "Registrar un usuario", description = "Registra un usuario y envia el mail de confirmacion", entity = "Auth")
    public void registro(@Valid @RequestBody RegistroRequest request) {
        service.registrar(mapper.toDto(request));
    }

    @PostMapping ("/confirmar")
    @ResponseStatus (HttpStatus.NO_CONTENT)
    @Operation(name = "Confirmar email", description = "Activa la cuenta con el token del mail", entity = "Auth")
    public void confirmar(@RequestParam String token) {
        service.confirmar(token);
    }
}
