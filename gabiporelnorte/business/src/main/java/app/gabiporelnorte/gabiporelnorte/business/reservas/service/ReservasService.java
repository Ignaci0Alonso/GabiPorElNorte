package app.gabiporelnorte.gabiporelnorte.business.reservas.service;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.gabiporelnorte.gabiporelnorte.business.reservas.dto.ReservasCreateDto;
import app.gabiporelnorte.gabiporelnorte.business.reservas.dto.ReservasDto;
import app.gabiporelnorte.gabiporelnorte.business.reservas.dto.ReservasUpdateDto;
import app.gabiporelnorte.gabiporelnorte.business.reservas.mapper.ReservasDtoMapper;
import app.gabiporelnorte.gabiporelnorte.business.reservas.persistence.Reservas;
import app.gabiporelnorte.gabiporelnorte.business.reservas.persistence.ReservasFilterSpecification;
import app.gabiporelnorte.gabiporelnorte.business.reservas.persistence.repository.ReservasRepository;
import app.gabiporelnorte.gabiporelnorte.business.shared.anotations.Operation;
import app.gabiporelnorte.gabiporelnorte.business.shared.exception.NotFoundException;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@RequiredArgsConstructor
@Service 
public class ReservasService {
    private final ReservasRepository repository;

    private final ReservasDtoMapper mapper;

    @Operation(name = "Obtener reserva por id", description = "Obtiene una reserva por su id", entity = "Reservas")
    @Transactional(readOnly = true)
    public ReservasDto getReservaById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new NotFoundException("La reserva no fue encontrada con id: " + id));
    }

    @Operation(name = "Obtener todas las reservas", description = "Obtiene todas las reservas", entity = "Reservas")
    @Transactional(readOnly = true)
    public Page<ReservasDto> getAllReservas(ReservasFilterSpecification filter, Pageable pageable) {
        return repository.findAll(filter, pageable)
                .map(mapper::toDto);
    }

    // La carga el admin; por defecto queda en espera hasta que confirme que se realiza
    @Transactional
    public ReservasDto createReserva(ReservasCreateDto reservasCreateDto) {
        validarDisponibilidad(null, reservasCreateDto.getCodigoReserva(), reservasCreateDto.getFechaReserva());
        Reservas reserva = mapper.toEntity(reservasCreateDto);
        reserva.setEnEspera(Objects.requireNonNullElse(reserva.getEnEspera(), true));
        return mapper.toDto(repository.save(reserva));
    }

    @Transactional
    public ReservasDto updateReserva(UUID id, ReservasUpdateDto reservasUpdateDto) {
        validarDisponibilidad(id, reservasUpdateDto.getCodigoReserva(), reservasUpdateDto.getFechaReserva());
        return repository.findById(id)
                .map(reserva -> {
                    mapper.updateEntity(reserva, reservasUpdateDto);
                    return mapper.toDto(repository.save(reserva));
                })
                .orElseThrow(() -> new NotFoundException("La reserva no fue encontrada con id: " + id));
    }

    @Transactional
    public ReservasDto confirmarReserva(UUID id) {
        Reservas reserva = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("La reserva no fue encontrada con id: " + id));
        reserva.setEnEspera(false);
        return mapper.toDto(reserva);
    }

    @Transactional
    public void deleteReserva(UUID id) {
        repository.deleteById(id);
    }

    public long countAll() {
        return repository.count();
    }

    // id: reserva que se edita (null al crear), para no chocar consigo misma
    private void validarDisponibilidad(UUID id, String codigoReserva, LocalDate fechaReserva) {
        if (repository.findByCodigoReserva(codigoReserva).filter(reserva -> !reserva.getId().equals(id)).isPresent()) {
            throw new ValidationException("Ya existe una reserva con el codigo " + codigoReserva);
        }
        if (repository.findByFechaReserva(fechaReserva).filter(reserva -> !reserva.getId().equals(id)).isPresent()) {
            throw new ValidationException("Ya existe una reserva para el " + fechaReserva);
        }
    }

}
