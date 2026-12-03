package app.gabiporelnorte.gabiporelnorte.webapi.controller.usuarios.response;

import java.util.UUID;

import app.gabiporelnorte.gabiporelnorte.business.shared.enums.RoleEnum;
import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class UsuariosResponse {
    private UUID id;
    private String username;
    private String email;
    private RoleEnum rol;
    private String nombre;
    private String apellidos;
    private String telefono;
}
