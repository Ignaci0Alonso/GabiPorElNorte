package app.gabiporelnorte.gabiporelnorte.webapi.controller.experiencias;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import app.gabiporelnorte.gabiporelnorte.business.experiencias.service.ExperienciasService;
import app.gabiporelnorte.gabiporelnorte.business.shared.anotations.Operation;
import app.gabiporelnorte.gabiporelnorte.business.shared.enums.RoleEnum;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.experiencias.mapper.ExperienciasControllerMapper;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.experiencias.request.ExperienciasCreateRequest;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.experiencias.request.ExperienciasFilterRequest;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.experiencias.request.ExperienciasUpdateRequest;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.experiencias.response.ExperienciasResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/webapi/experiencias")
public class ExperienciasController {

    private final ExperienciasService service;

    private final ExperienciasControllerMapper mapper;

    @GetMapping 
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Obtener todas las experiencias", description = "Obtiene todas las experiencias", entity = "Experiencias")
    public Page<ExperienciasResponse> getAllExperiencias(ExperienciasFilterRequest filter, Pageable pageable, Authentication authentication) {
        // Solo el administrador ve las experiencias desactivadas
        boolean admin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + RoleEnum.ADMIN.name()));
        if (!admin) {
            filter.setIsActiva(true);
        }
        return service.getAllExperiencias(mapper.toDto(filter), pageable).map(mapper::toResponse);
    }

    @GetMapping ("/{id}")
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Obtener una experiencia por ID", description = "Obtiene una experiencia por su ID", entity = "Experiencias")
    public ExperienciasResponse getExperienciaById(@PathVariable UUID id) {
        return mapper.toResponse(service.getExperienciaById(id));
    }

    @PostMapping 
    @ResponseStatus (HttpStatus.CREATED)
    @Operation(name = "Crear una experiencia", description = "Crea una experiencia", entity = "Experiencias")
    public ExperienciasResponse createExperiencia(@Valid @RequestBody ExperienciasCreateRequest request) {
        return mapper.toResponse(service.createExperiencia(mapper.toDto(request)));
    }

    @PutMapping ("/{id}")
    @ResponseStatus (HttpStatus.OK)
    @Operation(name = "Actualizar una experiencia existente", description = "Actualiza una experiencia existente", entity = "Experiencias")
    public ExperienciasResponse updateExperiencia(@PathVariable UUID id, @Valid @RequestBody ExperienciasUpdateRequest request) {
        return mapper.toResponse(service.updateExperiencia(id, mapper.toDto(id, request)));
    }

    @DeleteMapping ("/{id}")
    @ResponseStatus (HttpStatus.NO_CONTENT)
    @Operation(name = "Eliminar una experiencia existente", description = "Elimina una experiencia existente", entity = "Experiencias")
    public void deleteExperiencia(@PathVariable UUID id) {
        service.deleteExperiencia(id);
    }

}
