package app.gabiporelnorte.gabiporelnorte.webapi.controller.reservas;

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

import app.gabiporelnorte.gabiporelnorte.business.reservas.service.ReservasService;
import app.gabiporelnorte.gabiporelnorte.business.shared.anotations.Operation;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.service.UsuariosService;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.reservas.mapper.ReservasControllerMapper;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.reservas.request.ReservasCreateRequest;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.reservas.request.ReservasFilterRequest;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.reservas.request.ReservasUpdateRequest;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.reservas.response.ReservasResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/webapi/reservas")
public class ReservasController {

    private final ReservasService service;

    private final ReservasControllerMapper mapper;

    private final UsuariosService usuariosService;

    @GetMapping 
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Obtener todas las reservas", description = "Obtiene todas las reservas", entity = "Reservas")
    public Page<ReservasResponse> getAllReservas(ReservasFilterRequest filter, Pageable pageable) {
        return service.getAllReservas(mapper.toDto(filter), pageable).map(mapper::toResponse);
    }

    @GetMapping ("/me")
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Obtener mis reservas", description = "Obtiene las reservas del usuario autenticado", entity = "Reservas")
    public Page<ReservasResponse> getMisReservas(@AuthenticationPrincipal UserDetails user, ReservasFilterRequest filter, Pageable pageable) {
        filter.setUsuarioIdEq(usuariosService.getUsuarioByUsername(user.getUsername()).getId());
        return service.getAllReservas(mapper.toDto(filter), pageable).map(mapper::toResponse);
    }

    @GetMapping ("/{id}")
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Obtener una reserva por ID", description = "Obtiene una reserva por su ID", entity = "Reservas")
    public ReservasResponse getReservaById(@PathVariable UUID id) {
        return mapper.toResponse(service.getReservaById(id));
    }

    @PostMapping 
    @ResponseStatus (HttpStatus.CREATED)
    @Operation(name = "Crear una reserva", description = "Crea una reserva", entity = "Reservas")
    public ReservasResponse createReserva(@Valid @RequestBody ReservasCreateRequest request) {
        return mapper.toResponse(service.createReserva(mapper.toDto(request)));
    }

    @PutMapping ("/{id}")
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Actualizar una reserva existente", description = "Actualiza una reserva existente", entity = "Reservas")
    public ReservasResponse updateReserva(@PathVariable UUID id, @Valid @RequestBody ReservasUpdateRequest request) {
        return mapper.toResponse(service.updateReserva(id, mapper.toDto(id, request)));
    }

    @PutMapping ("/{id}/confirmar")
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Confirmar una reserva", description = "Saca la reserva de espera: la experiencia se realiza", entity = "Reservas")
    public ReservasResponse confirmarReserva(@PathVariable UUID id) {
        return mapper.toResponse(service.confirmarReserva(id));
    }

    @DeleteMapping ("/{id}")
    @ResponseStatus (HttpStatus.NO_CONTENT)
    @Operation(name = "Eliminar una reserva existente", description = "Elimina una reserva existente", entity = "Reservas")
    public void deleteReserva(@PathVariable UUID id) {
        service.deleteReserva(id);
    }

}
