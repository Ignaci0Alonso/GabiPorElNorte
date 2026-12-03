package app.gabiporelnorte.gabiporelnorte.business.reservas.persistence.repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import app.gabiporelnorte.gabiporelnorte.business.reservas.persistence.Reservas;
import app.gabiporelnorte.gabiporelnorte.business.shared.repository.BaseRepository;

public interface ReservasRepository extends BaseRepository<Reservas, UUID> {

    Optional<Reservas> findByCodigoReserva(String codigoReserva);

    Optional<Reservas> findByFechaReserva(LocalDate fechaReserva);

}
