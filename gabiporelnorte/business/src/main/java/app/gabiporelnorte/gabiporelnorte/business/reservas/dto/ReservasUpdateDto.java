package app.gabiporelnorte.gabiporelnorte.business.reservas.dto;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class ReservasUpdateDto {

    private UUID id;

    private String codigoReserva;

    private String nombreCliente;

    private String apellidoCliente;

    private String emailCliente;

    private String telefonoCliente;

    private UUID experienciaId;

    private UUID usuarioId;

    private Long numeroPersonas;

    private LocalDate fechaReserva;

    private Long precioReserva;

    private Boolean enEspera;

}
