package app.gabiporelnorte.gabiporelnorte.business.reservas.persistence;

import java.time.LocalDate;
import java.util.UUID;

import org.hibernate.annotations.Nationalized;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor 
@AllArgsConstructor 
@EqualsAndHashCode (callSuper = false)
@Table (name = "RESERVAS")
public class Reservas {

    @Id 
    @GeneratedValue(generator = "UUID")
    @Column(name = "ID", nullable = false)
    private UUID id;

    // Codigo de confirmacion de Airbnb (alfanumerico)
    @Size(max = 20)
    @Column(name = "CODIGO_RESERVA", nullable = false, unique = true)
    private String codigoReserva;

    @Size(max = 20)
    @Column(name = "NOMBRE_CLIENTE", nullable = false)
    @Nationalized 
    private String nombreCliente;

    @Size(max = 20)
    @Column (name = "APELLIDO_CLIENTE", nullable = false)
    @Nationalized
    private String apellidoCliente;

    @Size(max = 50)
    @Column (name = "EMAIL_CLIENTE", nullable = false)
    @Nationalized
    private String emailCliente;

    @Size(max = 20)
    @Column(name = "TELEFONO_CLIENTE")
    private String telefonoCliente;

    @Column (name = "EXPERIENCIA_ID", nullable = false)
    private UUID experienciaId;

    // Usuario propietario: lo asigna el administrador
    @Column (name = "USUARIO_ID")
    private UUID usuarioId;

    @Column(name = "NUMERO_PERSONAS", nullable = false)
    private Long numeroPersonas;

    @Column(name = "FECHA_RESERVA", nullable = false)
    private LocalDate fechaReserva;

    @Column(name = "PRECIO")
    private Long precioReserva;

    @Column (name = "EN_ESPERA", nullable = false)
    private Boolean enEspera;
    
}
