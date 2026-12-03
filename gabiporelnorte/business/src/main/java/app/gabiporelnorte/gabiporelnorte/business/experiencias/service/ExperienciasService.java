package app.gabiporelnorte.gabiporelnorte.business.experiencias.service;

import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.gabiporelnorte.gabiporelnorte.business.experiencias.dto.ExperienciasCreateDto;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.dto.ExperienciasDto;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.dto.ExperienciasUpdateDto;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.mapper.ExperienciasDtoMapper;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.persistence.Experiencias;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.persistence.ExperienciasFilterSpecification;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.persistence.repository.ExperienciasRepository;
import app.gabiporelnorte.gabiporelnorte.business.shared.anotations.Operation;
import app.gabiporelnorte.gabiporelnorte.business.shared.exception.NotFoundException;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class ExperienciasService {

    private final ExperienciasRepository repository;

    private final ExperienciasDtoMapper mapper;

    @Operation(name = "Obtener experiencia por id", description = "Obtiene una experiencia por su id", entity = "Experiencias")
    @Transactional(readOnly = true)
    public ExperienciasDto getExperienciaById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new NotFoundException("La experiencia no fue encontrada con id: " + id));
    }

    @Operation(name = "Obtener todas las experiencias", description = "Obtiene todas las experiencias", entity = "Experiencias")
    @Transactional(readOnly = true)
    public Page<ExperienciasDto> getAllExperiencias(ExperienciasFilterSpecification filter, Pageable pageable) {
        return repository.findAll(filter, pageable)
                .map(mapper::toDto);
    }

    @Transactional
    public ExperienciasDto createExperiencia(ExperienciasCreateDto experienciasCreateDto) {
        Experiencias experiencia = mapper.toEntity(experienciasCreateDto);
        
        if(experiencia == null) {
            throw new ValidationException("Los datos de la ficha no se han cargado");
        }

        experiencia.setActiva(true);

        return mapper.toDto(repository.save(Objects.requireNonNull(experiencia)));
    }

    @Transactional
    public ExperienciasDto updateExperiencia(UUID id, ExperienciasUpdateDto experienciasUpdateDto) {
        return repository.findById(id)
                .map(experiencia -> {
                    mapper.updateEntity(experiencia, experienciasUpdateDto);
                    return mapper.toDto(repository.save(experiencia));
                })
                .orElseThrow(() -> new NotFoundException("La experiencia no fue encontrada con id: " + id));
    }

    @Transactional
    // Borrado logico: las reservas mantienen la FK a la experiencia
    public void deleteExperiencia(UUID id) {
        repository.findById(id)
                .orElseThrow(() -> new NotFoundException("La experiencia no fue encontrada con id: " + id))
                .setActiva(false);
    }

    public long countAll() {
        return repository.count();
    }


}
