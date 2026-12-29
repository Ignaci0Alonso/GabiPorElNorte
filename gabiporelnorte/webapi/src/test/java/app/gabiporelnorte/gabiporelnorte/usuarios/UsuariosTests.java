package app.gabiporelnorte.gabiporelnorte.usuarios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import app.gabiporelnorte.gabiporelnorte.IntegrationTest;
import app.gabiporelnorte.gabiporelnorte.business.shared.enums.RoleEnum;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.persistence.Usuarios;

class UsuariosTests extends IntegrationTest {

    @Test
    void perfilSinSesionDevuelve401() throws Exception {
        mvc.perform(get("/webapi/usuarios/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void perfilDevuelveUsuarioSinPassword() throws Exception {
        crearUsuario("perfil", RoleEnum.USER, true);

        mvc.perform(get("/webapi/usuarios/me").with(user("perfil").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("perfil"))
                .andExpect(jsonPath("$.rol").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void editarPerfilSoloCambiaDatosPersonales() throws Exception {
        Usuarios usuario = crearUsuario("perfil", RoleEnum.USER, true);
        String password = usuario.getPassword();

        mvc.perform(put("/webapi/usuarios/me").with(user("perfil").roles("USER")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombre": "Nuevo", "apellidos": "Apellido", "telefono": "+34600000000", "rol": "ADMIN", "password": "hack"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Nuevo"))
                .andExpect(jsonPath("$.telefono").value("+34600000000"))
                .andExpect(jsonPath("$.rol").value("USER"));

        assertThat(usuariosRepository.findByUsername("perfil").orElseThrow().getPassword()).isEqualTo(password);
    }

    @Test
    void cambiarPasswordConActualCorrecta() throws Exception {
        crearUsuario("perfil", RoleEnum.USER, true);

        mvc.perform(put("/webapi/usuarios/me/password").with(user("perfil").roles("USER")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"actual": "%s", "nueva": "password2"}
                        """.formatted(PASSWORD)))
                .andExpect(status().isNoContent());

        String hash = usuariosRepository.findByUsername("perfil").orElseThrow().getPassword();
        assertThat(passwordEncoder.matches("password2", hash)).isTrue();
    }

    @Test
    void cambiarPasswordConActualIncorrectaDevuelve400() throws Exception {
        crearUsuario("perfil", RoleEnum.USER, true);

        mvc.perform(put("/webapi/usuarios/me/password").with(user("perfil").roles("USER")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"actual": "incorrecta", "nueva": "password2"}
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void gestionDeUsuariosSoloAdmin() throws Exception {
        Usuarios usuario = crearUsuario("perfil", RoleEnum.USER, true);

        mvc.perform(get("/webapi/usuarios").with(user("perfil").roles("USER"))).andExpect(status().isForbidden());
        mvc.perform(delete("/webapi/usuarios/" + usuario.getId()).with(user("perfil").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());

        mvc.perform(get("/webapi/usuarios").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mvc.perform(get("/webapi/usuarios/" + usuario.getId()).with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("perfil"));
    }

    @Test
    void adminCreaUsuarioActivoConPasswordCifrada() throws Exception {
        mvc.perform(post("/webapi/usuarios").with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "creado", "email": "creado@test.local", "password": "%s", "rol": "ADMIN"}
                        """.formatted(PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("ADMIN"));

        Usuarios creado = usuariosRepository.findByUsername("creado").orElseThrow();
        assertThat(creado.getActivo()).isTrue();
        assertThat(passwordEncoder.matches(PASSWORD, creado.getPassword())).isTrue();
    }
}
