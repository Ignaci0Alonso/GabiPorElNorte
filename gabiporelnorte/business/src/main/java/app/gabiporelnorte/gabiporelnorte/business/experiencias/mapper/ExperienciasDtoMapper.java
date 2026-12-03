package app.gabiporelnorte.gabiporelnorte.business.experiencias.mapper;

import java.util.UUID;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import app.gabiporelnorte.gabiporelnorte.business.experiencias.dto.ExperienciasCreateDto;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.dto.ExperienciasDto;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.dto.ExperienciasUpdateDto;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.persistence.Experiencias;

@Mapper
public interface ExperienciasDtoMapper {

    @Mapping (target = "id", source = "id")
    Experiencias toEntity(UUID id);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.ERROR)
    ExperienciasDto toDto(Experiencias experiencias);

    @BeanMapping(unmappedSourcePolicy = ReportingPolicy.ERROR)
    Experiencias toEntity(ExperienciasCreateDto experienciasCreateDto);

    @BeanMapping (unmappedSourcePolicy = ReportingPolicy.ERROR)
    void updateEntity( @MappingTarget Experiencias experiencias, ExperienciasUpdateDto experienciasUpdateDto);

}
