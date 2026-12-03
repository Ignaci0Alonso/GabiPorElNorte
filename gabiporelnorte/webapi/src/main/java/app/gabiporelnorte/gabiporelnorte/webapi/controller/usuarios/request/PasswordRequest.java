package app.gabiporelnorte.gabiporelnorte.webapi.controller.usuarios.request;

import io.swagger.v3.oas.annotations.media.Schema;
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
public class PasswordRequest {

    @NotBlank 
    @Schema (description = "Password actual", example = "password")
    private String actual;

    @NotBlank 
    @Size (min = 8, max = 72)
    @Schema (description = "Password nueva", example = "password2")
    private String nueva;

}
