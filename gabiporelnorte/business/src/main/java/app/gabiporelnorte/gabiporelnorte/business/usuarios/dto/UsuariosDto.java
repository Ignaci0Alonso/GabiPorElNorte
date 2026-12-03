package app.gabiporelnorte.gabiporelnorte.business.usuarios.dto;

import java.util.UUID;

import app.gabiporelnorte.gabiporelnorte.business.shared.enums.RoleEnum;
import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class UsuariosDto {

    private UUID id;
    private String username;
    private String password;
    private String email;
    private RoleEnum rol;
    private String nombre;
    private String apellidos;
    private String telefono;
    private Boolean activo;

}
