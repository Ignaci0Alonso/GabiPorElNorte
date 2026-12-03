package app.gabiporelnorte.gabiporelnorte.webapi.controller.usuarios.request;

import app.gabiporelnorte.gabiporelnorte.business.shared.enums.RoleEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Alta por el administrador
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuariosCreateRequest {
    
    @NotBlank 
    @Size (max = 20)
    @Schema (description = "Nombre del usuario", example = "username")
    private String username;
    
    @NotBlank 
    @Size (min = 8, max = 72)
    @Schema (description = "Password del usuario", example = "password")
    private String password;

    @NotBlank 
    @Email 
    @Size (max = 100)
    @Schema (description = "Email del usuario", example = "email@example.com")
    private String email;

    @NotNull 
    @Schema (description = "Rol del usuario", example = "USER")
    private RoleEnum rol;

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
