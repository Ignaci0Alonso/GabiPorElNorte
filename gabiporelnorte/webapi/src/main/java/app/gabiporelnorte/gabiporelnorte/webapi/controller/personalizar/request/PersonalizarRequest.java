package app.gabiporelnorte.gabiporelnorte.webapi.controller.personalizar.request;

import java.util.Set;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalizarRequest {

    @NotBlank 
    @Size (max = 50)
    @Schema (description = "Nombre", example = "Nombre")
    private String nombre;

    @NotBlank 
    @Size (max = 100)
    @Schema (description = "Apellidos", example = "Apellido Apellido")
    private String apellidos;

    @Size (max = 20)
    @Schema (description = "Telefono", example = "+34600000000")
    private String telefono;

    @NotBlank 
    @Email 
    @Size (max = 100)
    @Schema (description = "Email de contacto", example = "email@example.com")
    private String email;

    @NotBlank 
    @Size (max = 2000)
    @Schema (description = "Descripcion de la experiencia deseada", example = "Ruta de 3 dias por la costa")
    private String descripcion;

    @Size (max = 5)
    @Schema (description = "Experiencias similares de ejemplo")
    private Set<UUID> experienciasSimilares;
}
