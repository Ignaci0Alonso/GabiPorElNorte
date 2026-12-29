package app.gabiporelnorte.gabiporelnorte;

import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.List;

import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import app.gabiporelnorte.gabiporelnorte.business.experiencias.persistence.Experiencias;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.persistence.repository.ExperienciasRepository;
import app.gabiporelnorte.gabiporelnorte.business.shared.enums.RoleEnum;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.persistence.Usuarios;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.persistence.repository.UsuariosRepository;

/**
 * Base de los tests de integracion: Oracle y Redis de compose.yaml (perfil dev).
 * Cada test hace rollback (@Transactional) y el envio de mails esta simulado.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public abstract class IntegrationTest {

    protected static final String PASSWORD = "password1";

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected UsuariosRepository usuariosRepository;

    @Autowired
    protected ExperienciasRepository experienciasRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @MockitoBean
    protected JavaMailSender mailSender;

    protected Usuarios crearUsuario(String username, RoleEnum rol, boolean activo) {
        Usuarios usuario = new Usuarios();
        usuario.setUsername(username);
        usuario.setEmail(username + "@test.local");
        usuario.setPassword(passwordEncoder.encode(PASSWORD));
        usuario.setRol(rol);
        usuario.setActivo(activo);
        return usuariosRepository.saveAndFlush(usuario);
    }

    protected Experiencias crearExperiencia(String titulo, boolean activa) {
        Experiencias experiencia = new Experiencias();
        experiencia.setTitulo(titulo);
        experiencia.setResumen("Resumen");
        experiencia.setDescripcion("Descripcion");
        experiencia.setLocalizacion("Bilbao");
        experiencia.setImagen("https://test.local/imagen.jpg");
        experiencia.setPrecio(10.0);
        experiencia.setDuracion(2);
        experiencia.setEtiquetas(new ArrayList<>(List.of("test")));
        experiencia.setUrl("https://airbnb.test/" + titulo);
        experiencia.setActiva(activa);
        return experienciasRepository.saveAndFlush(experiencia);
    }

    protected SimpleMailMessage mailEnviado() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        return captor.getValue();
    }
}
