package app.gabiporelnorte.gabiporelnorte.business.personalizar.dto;

import java.util.Set;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class PersonalizarDto {

    private String nombre;
    private String apellidos;
    private String telefono;
    private String email;
    private String descripcion;
    private Set<UUID> experienciasSimilares;

}
