package app.gabiporelnorte.gabiporelnorte.webapi.controller.personalizar;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import app.gabiporelnorte.gabiporelnorte.business.personalizar.service.PersonalizarService;
import app.gabiporelnorte.gabiporelnorte.business.shared.anotations.Operation;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.personalizar.mapper.PersonalizarControllerMapper;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.personalizar.request.PersonalizarRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/webapi/personalizar")
public class PersonalizarController {

    private final PersonalizarService service;

    private final PersonalizarControllerMapper mapper;

    @PostMapping 
    @ResponseStatus (HttpStatus.ACCEPTED)
    @Operation(name = "Personalizar experiencia", description = "Envia la solicitud al mail del administrador", entity = "Personalizar")
    public void enviar(@Valid @RequestBody PersonalizarRequest request) {
        service.enviar(mapper.toDto(request));
    }
}
