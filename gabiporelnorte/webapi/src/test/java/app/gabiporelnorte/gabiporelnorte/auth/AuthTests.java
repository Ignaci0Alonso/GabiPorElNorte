package app.gabiporelnorte.gabiporelnorte.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.MethodMode;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import app.gabiporelnorte.gabiporelnorte.IntegrationTest;
import app.gabiporelnorte.gabiporelnorte.business.shared.enums.RoleEnum;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.persistence.Usuarios;

class AuthTests extends IntegrationTest {

    private ResultActions registrar(String username, String email, String password) throws Exception {
        return mvc.perform(post("/webapi/auth/registro").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "%s", "email": "%s", "password": "%s", "nombre": "Nombre"}
                        """.formatted(username, email, password)));
    }

    private ResultActions login(String login, String password) throws Exception {
        return mvc.perform(formLogin("/webapi/auth/login").userParameter("login").user(login).password(password));
    }

    // Contexto limpio: with(csrf()) de otros tests sustituye el repositorio de cookies del CsrfFilter compartido
    @Test
    @DirtiesContext(methodMode = MethodMode.BEFORE_METHOD)
    void csrfGeneraCookie() throws Exception {
        mvc.perform(get("/webapi/auth/csrf"))
                .andExpect(status().isNoContent())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void registroCreaUsuarioInactivoConRolUserYEnviaMail() throws Exception {
        registrar("nuevo", "nuevo@test.local", PASSWORD).andExpect(status().isCreated());

        Usuarios usuario = usuariosRepository.findByUsername("nuevo").orElseThrow();
        assertThat(usuario.getRol()).isEqualTo(RoleEnum.USER);
        assertThat(usuario.getActivo()).isFalse();
        assertThat(usuario.getPassword()).startsWith("{bcrypt}");
        assertThat(usuario.getTokenConfirmacion()).isNotNull();

        SimpleMailMessage mail = mailEnviado();
        assertThat(mail.getTo()).containsExactly("nuevo@test.local");
        assertThat(mail.getText()).contains("/confirmar?token=" + usuario.getTokenConfirmacion());
    }

    @Test
    void registroIgnoraRolEnviadoPorElCliente() throws Exception {
        mvc.perform(post("/webapi/auth/registro").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "colado", "email": "colado@test.local", "password": "%s", "rol": "ADMIN"}
                        """.formatted(PASSWORD)))
                .andExpect(status().isCreated());

        assertThat(usuariosRepository.findByUsername("colado").orElseThrow().getRol()).isEqualTo(RoleEnum.USER);
    }

    @Test
    void registroDuplicadoDevuelve400() throws Exception {
        crearUsuario("existente", RoleEnum.USER, true);

        registrar("existente", "otro@test.local", PASSWORD)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El usuario o el email ya estan registrados"));
        registrar("otro", "existente@test.local", PASSWORD).andExpect(status().isBadRequest());
    }

    @Test
    void registroInvalidoDevuelve400() throws Exception {
        registrar("corto", "no-es-email", "1234").andExpect(status().isBadRequest());
    }

    @Test
    void registroSinCsrfDevuelve403() throws Exception {
        mvc.perform(post("/webapi/auth/registro").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    // Sin transaccion del test: comprueba el rollback real del registro
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void registroSiFallaElMailNoGuardaUsuario() throws Exception {
        doThrow(new MailSendException("SMTP caido")).when(mailSender).send(any(SimpleMailMessage.class));

        registrar("sinmail", "sinmail@test.local", PASSWORD).andExpect(status().isServiceUnavailable());

        assertThat(usuariosRepository.findByUsername("sinmail")).isEmpty();
    }

    @Test
    void confirmarActivaLaCuentaUnaSolaVez() throws Exception {
        registrar("confirma", "confirma@test.local", PASSWORD);
        String token = usuariosRepository.findByUsername("confirma").orElseThrow().getTokenConfirmacion();

        mvc.perform(post("/webapi/auth/confirmar").with(csrf()).param("token", token))
                .andExpect(status().isNoContent());

        Usuarios usuario = usuariosRepository.findByUsername("confirma").orElseThrow();
        assertThat(usuario.getActivo()).isTrue();
        assertThat(usuario.getTokenConfirmacion()).isNull();

        mvc.perform(post("/webapi/auth/confirmar").with(csrf()).param("token", token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void confirmarConTokenCaducadoDevuelve400() throws Exception {
        Usuarios usuario = crearUsuario("caducado", RoleEnum.USER, false);
        usuario.setTokenConfirmacion("00000000-0000-0000-0000-000000000000");
        usuario.setTokenExpira(LocalDateTime.now().minusMinutes(1));
        usuariosRepository.saveAndFlush(usuario);

        mvc.perform(post("/webapi/auth/confirmar").with(csrf()).param("token", usuario.getTokenConfirmacion()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginPorUsernameYPorEmail() throws Exception {
        crearUsuario("login", RoleEnum.USER, true);

        login("login", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername("login").withRoles("USER"));

        // Con email el principal sigue siendo el username
        login("login@test.local", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername("login"));
    }

    @Test
    void loginConCredencialesIncorrectasDevuelve401() throws Exception {
        crearUsuario("login", RoleEnum.USER, true);

        login("login", "incorrecta").andExpect(status().isUnauthorized()).andExpect(unauthenticated());
        login("noexiste", PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void loginSinConfirmarEmailDevuelve403() throws Exception {
        crearUsuario("inactivo", RoleEnum.USER, false);

        login("inactivo", PASSWORD).andExpect(status().isForbidden()).andExpect(unauthenticated());
    }

    @Test
    void logoutDevuelve200() throws Exception {
        mvc.perform(logout("/webapi/auth/logout")).andExpect(status().isOk());
    }
}
