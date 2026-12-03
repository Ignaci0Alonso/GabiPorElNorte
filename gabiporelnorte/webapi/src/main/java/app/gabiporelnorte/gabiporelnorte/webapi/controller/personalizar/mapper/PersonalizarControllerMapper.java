package app.gabiporelnorte.gabiporelnorte.webapi.controller.personalizar.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import app.gabiporelnorte.gabiporelnorte.business.personalizar.dto.PersonalizarDto;
import app.gabiporelnorte.gabiporelnorte.webapi.controller.personalizar.request.PersonalizarRequest;

@Mapper
public interface PersonalizarControllerMapper {

    @BeanMapping(unmappedSourcePolicy = ReportingPolicy.ERROR)
    PersonalizarDto toDto(PersonalizarRequest request);

}
