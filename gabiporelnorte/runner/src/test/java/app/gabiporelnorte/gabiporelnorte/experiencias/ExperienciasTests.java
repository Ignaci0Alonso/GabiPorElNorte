package app.gabiporelnorte.gabiporelnorte.experiencias;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import app.gabiporelnorte.gabiporelnorte.IntegrationTest;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.persistence.Experiencias;

class ExperienciasTests extends IntegrationTest {

    private static final String JSON = """
            {"titulo": "%s", "resumen": "Resumen", "descripcion": "Descripcion", "localizacion": "Bilbao",
             "imagen": "https://test.local/i.jpg", "url": "https://airbnb.test/x", "precio": 10, "duracion": 2,
             "etiquetas": ["test"], "activa": true}
            """;

    @Test
    void listadoPublicoSoloMuestraActivas() throws Exception {
        Experiencias activa = crearExperiencia("TestActiva", true);
        Experiencias inactiva = crearExperiencia("TestInactiva", false);

        mvc.perform(get("/webapi/experiencias").param("tituloLike", "TestActiva"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id", hasItem(activa.getId().toString())));

        // isActiva=false en la query no salta el filtro
        mvc.perform(get("/webapi/experiencias").param("tituloLike", "TestInactiva").param("isActiva", "false"))
                .andExpect(jsonPath("$.content[*].id", not(hasItem(inactiva.getId().toString()))));

        mvc.perform(get("/webapi/experiencias").param("tituloLike", "TestInactiva").with(user("usuario").roles("USER")))
                .andExpect(jsonPath("$.content[*].id", not(hasItem(inactiva.getId().toString()))));
    }

    @Test
    void adminVeTambienInactivas() throws Exception {
        Experiencias inactiva = crearExperiencia("TestInactiva", false);

        mvc.perform(get("/webapi/experiencias").param("tituloLike", "TestInactiva").with(user("admin").roles("ADMIN")))
                .andExpect(jsonPath("$.content[*].id", hasItem(inactiva.getId().toString())));
    }

    @Test
    void detalleEsPublico() throws Exception {
        Experiencias experiencia = crearExperiencia("TestDetalle", true);

        mvc.perform(get("/webapi/experiencias/" + experiencia.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("TestDetalle"))
                .andExpect(jsonPath("$.imagen").exists());
    }

    @Test
    void detalleInexistenteDevuelve404() throws Exception {
        mvc.perform(get("/webapi/experiencias/" + UUID.randomUUID())).andExpect(status().isNotFound());
    }

    @Test
    void crearEditarYBorrarSoloAdmin() throws Exception {
        Experiencias experiencia = crearExperiencia("TestPermisos", true);

        mvc.perform(post("/webapi/experiencias").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(JSON.formatted("X")))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/webapi/experiencias").with(user("usuario").roles("USER")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(JSON.formatted("X")))
                .andExpect(status().isForbidden());
        mvc.perform(put("/webapi/experiencias/" + experiencia.getId()).with(user("usuario").roles("USER")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(JSON.formatted("X")))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/webapi/experiencias/" + experiencia.getId()).with(user("usuario").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCreaExperienciaActiva() throws Exception {
        mvc.perform(post("/webapi/experiencias").with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(JSON.formatted("TestCreada")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.activa").value(true));
    }

    @Test
    void urlDeAirbnbDebeSerHttps() throws Exception {
        mvc.perform(post("/webapi/experiencias").with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.formatted("TestUrl").replace("https://airbnb.test/x", "airbnb.test/x")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminEditaExperiencia() throws Exception {
        Experiencias experiencia = crearExperiencia("TestEditar", true);

        mvc.perform(put("/webapi/experiencias/" + experiencia.getId()).with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(JSON.formatted("TestEditada")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("TestEditada"));
    }

    @Test
    void borrarEsLogico() throws Exception {
        Experiencias experiencia = crearExperiencia("TestBorrar", true);

        mvc.perform(delete("/webapi/experiencias/" + experiencia.getId()).with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().isNoContent());

        assertThat(experienciasRepository.findById(experiencia.getId()).orElseThrow().getActiva()).isFalse();
    }

    @Test
    void borrarInexistenteDevuelve404() throws Exception {
        mvc.perform(delete("/webapi/experiencias/" + UUID.randomUUID()).with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().isNotFound());
    }
}
