package app.gabiporelnorte.gabiporelnorte.business.usuarios.persistence;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.Nationalized;

import app.gabiporelnorte.gabiporelnorte.business.shared.enums.RoleEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@Entity 
@NoArgsConstructor 
@AllArgsConstructor 
@EqualsAndHashCode (callSuper = false)
@Table (name = "USUARIOS")
public class Usuarios {

    @Id 
    @GeneratedValue (generator = "UUID")
    @Column(name = "ID", nullable = false)
    private UUID id;
    
    @Size (max = 20)
    @Column (name = "USERNAME", nullable = false, unique = true)
    @Nationalized 
    private String username;

    // Hash (bcrypt): la longitud minima se valida en el request
    @Size(max = 100)
    @Column (name = "PASSWORD", nullable = false)
    private String password;

    @Size (max = 100)
    @Column (name = "EMAIL", nullable = false, unique = true)
    @Nationalized 
    private String email;

    @Enumerated (EnumType.STRING)
    @Column (name = "ROL", nullable = false)
    private RoleEnum rol;

    @Size (max = 50)
    @Column (name = "NOMBRE")
    @Nationalized
    private String nombre;

    @Size (max = 100)
    @Column (name = "APELLIDOS")
    @Nationalized
    private String apellidos;

    @Size (max = 20)
    @Column (name = "TELEFONO")
    private String telefono;

    @Column (name = "ACTIVO", nullable = false)
    private Boolean activo;

    @Column (name = "TOKEN_CONFIRMACION", unique = true)
    private String tokenConfirmacion;

    @Column (name = "TOKEN_EXPIRA")
    private LocalDateTime tokenExpira;

}
