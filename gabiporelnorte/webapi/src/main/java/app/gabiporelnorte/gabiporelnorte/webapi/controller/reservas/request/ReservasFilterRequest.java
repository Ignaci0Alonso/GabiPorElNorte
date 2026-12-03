package app.gabiporelnorte.gabiporelnorte.webapi.controller.reservas.request;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservasFilterRequest {

    @Schema (description = "Identificador de las resevas", example = "123")
    private Set<UUID> idIn;

    @Schema (description = "Codigo de la reserva", example = "HMABCD1234")
    private String codigoReservaEq;

    @Schema (description = "Que contenga en el nombre del cliente", example = "Nombre")
    private String nombreClienteLike;

    @Schema (description = "Que contenga en el apellido del cliente", example = "Apellido")
    private String apellidoClienteLike;

    @Schema (description = "Identificador de la experiencia", example = "123")
    private UUID experienciaIdIn;

    @Schema (description = "Identificador del usuario propietario", example = "123")
    private UUID usuarioIdEq;

    @Schema (description = "Fecha de la reserva", example = "2002-01-10")
    private LocalDate fechaReservaEq;

    @Schema (description = "Pendiente de confirmar por el administrador", example = "true")
    private Boolean enEsperaEq;
}
