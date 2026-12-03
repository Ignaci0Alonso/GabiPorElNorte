package app.gabiporelnorte.gabiporelnorte.business.usuarios.dto;

import java.util.UUID;

import lombok.Builder;
import lombok.Data;

// Sin password, email ni rol: tienen su propio flujo
@Data 
@Builder 
public class UsuariosUpdateDto {
    private UUID id;
    private String nombre;
    private String apellidos;
    private String telefono;
}
