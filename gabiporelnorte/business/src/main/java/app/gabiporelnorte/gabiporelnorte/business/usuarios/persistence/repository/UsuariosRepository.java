package app.gabiporelnorte.gabiporelnorte.business.usuarios.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import app.gabiporelnorte.gabiporelnorte.business.shared.repository.BaseRepository;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.persistence.Usuarios;

public interface UsuariosRepository extends BaseRepository<Usuarios, UUID>{

    Optional<Usuarios> findByUsername(String username);

    Optional<Usuarios> findByUsernameOrEmail(String username, String email);

    Optional<Usuarios> findByTokenConfirmacion(String tokenConfirmacion);

    boolean existsByUsernameOrEmail(String username, String email);

}
