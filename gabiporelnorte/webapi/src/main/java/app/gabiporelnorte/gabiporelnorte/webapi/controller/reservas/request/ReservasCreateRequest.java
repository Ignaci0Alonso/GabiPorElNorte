package app.gabiporelnorte.gabiporelnorte.webapi.controller.reservas.request;

import java.time.LocalDate;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservasCreateRequest {

    @NotBlank 
    @Size (max = 20)
    @Schema (description = "Codigo de confirmacion de Airbnb", example = "HMABCD1234")
    private String codigoReserva;

    @NotBlank 
    @Size (max = 20)
    @Schema (description = "Nombre del cliente", example = "Nombre")
    private String nombreCliente;

    @NotBlank 
    @Size (max = 20)
    @Schema (description = "Apellido del cliente", example = "Apellido")
    private String apellidoCliente;

    @NotBlank 
    @Email 
    @Size (max = 50)
    @Schema (description = "Email del cliente", example = "emailcliente@example.com")
    private String emailCliente;

    @Size (max = 20)
    @Schema (description = "Telefono del cliente", example = "+34600000000")
    private String telefonoCliente;

    @NotNull 
    @Schema (description = "Identificador de la experiencia", example = "123")
    private UUID experienciaId;

    @Schema (description = "Identificador del usuario propietario", example = "123")
    private UUID usuarioId;

    @NotNull 
    @Schema (description = "Numero de personas", example = "1")
    private Long numeroPersonas;

    @NotNull 
    @Schema (description = "Fecha de la reserva", example = "2002-01-10")
    private LocalDate fechaReserva;

    @Schema (description = "Precio de la reserva", example = "100")
    private Long precioReserva;

    @Schema (description = "Pendiente de confirmar por el administrador (por defecto true)", example = "true")
    private Boolean enEspera;

}
