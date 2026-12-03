package app.gabiporelnorte.gabiporelnorte.webapi.controller.usuarios.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuariosUpdateRequest {

    @Size (max = 50)
    @Schema (description = "Nombre", example = "Nombre")
    private String nombre;

    @Size (max = 100)
    @Schema (description = "Apellidos", example = "Apellido Apellido")
    private String apellidos;

    @Size (max = 20)
    @Schema (description = "Telefono", example = "+34600000000")
    private String telefono;

}
