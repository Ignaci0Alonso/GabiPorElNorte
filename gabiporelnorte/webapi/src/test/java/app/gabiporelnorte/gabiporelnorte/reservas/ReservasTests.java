package app.gabiporelnorte.gabiporelnorte.reservas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.contains;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import app.gabiporelnorte.gabiporelnorte.IntegrationTest;
import app.gabiporelnorte.gabiporelnorte.business.reservas.persistence.Reservas;
import app.gabiporelnorte.gabiporelnorte.business.reservas.persistence.repository.ReservasRepository;
import app.gabiporelnorte.gabiporelnorte.business.shared.enums.RoleEnum;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.persistence.Usuarios;

class ReservasTests extends IntegrationTest {

    // Fechas lejanas para no chocar con reservas reales de la BD de dev
    private static final String FECHA = "2099-01-10";
    private static final String OTRA_FECHA = "2099-01-11";

    private static final String JSON = """
            {"codigoReserva": "%s", "nombreCliente": "Nombre", "apellidoCliente": "Apellido",
             "emailCliente": "cliente@test.local", "telefonoCliente": "+34600000000",
             "experienciaId": "%s", "usuarioId": %s, "numeroPersonas": 2, "fechaReserva": "%s", "enEspera": %s}
            """;

    @Autowired
    private ReservasRepository reservasRepository;

    private UUID experienciaId;

    @BeforeEach
    void setUp() {
        experienciaId = crearExperiencia("TestReservas", true).getId();
    }

    private String json(String codigo, String fecha, UUID usuarioId, Boolean enEspera) {
        return JSON.formatted(codigo, experienciaId, usuarioId == null ? "null" : "\"" + usuarioId + "\"", fecha, enEspera);
    }

    private ResultActions crearReserva(String codigo, String fecha, UUID usuarioId) throws Exception {
        return mvc.perform(post("/webapi/reservas").with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(codigo, fecha, usuarioId, null)));
    }

    private Reservas reserva(String codigo) {
        return reservasRepository.findByCodigoReserva(codigo).orElseThrow();
    }

    @Test
    void adminCreaReservaEnEsperaPorDefecto() throws Exception {
        crearReserva("HMTEST0001", FECHA, null)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigoReserva").value("HMTEST0001"))
                .andExpect(jsonPath("$.telefonoCliente").value("+34600000000"))
                .andExpect(jsonPath("$.enEspera").value(true));
    }

    @Test
    void adminPuedeCrearlaYaConfirmada() throws Exception {
        mvc.perform(post("/webapi/reservas").with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("HMTEST0002", FECHA, null, false)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.enEspera").value(false));
    }

    @Test
    void reservaSinExperienciaDevuelve400() throws Exception {
        mvc.perform(post("/webapi/reservas").with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"codigoReserva": "HMTEST0003", "nombreCliente": "N", "apellidoCliente": "A",
                         "emailCliente": "cliente@test.local", "numeroPersonas": 1, "fechaReserva": "%s"}
                        """.formatted(FECHA)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void mismaFechaDevuelve400() throws Exception {
        crearReserva("HMTEST0004", FECHA, null).andExpect(status().isCreated());

        crearReserva("HMTEST0005", FECHA, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Ya existe una reserva para el " + FECHA));
    }

    @Test
    void mismoCodigoDevuelve400() throws Exception {
        crearReserva("HMTEST0006", FECHA, null).andExpect(status().isCreated());

        crearReserva("HMTEST0006", OTRA_FECHA, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Ya existe una reserva con el codigo HMTEST0006"));
    }

    @Test
    void editarConservandoSuFechaPeroNoAUnaOcupada() throws Exception {
        crearReserva("HMTEST0007", FECHA, null);
        crearReserva("HMTEST0008", OTRA_FECHA, null);
        UUID id = reserva("HMTEST0007").getId();

        // Su propia fecha no cuenta como ocupada
        mvc.perform(put("/webapi/reservas/" + id).with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("HMTEST0007", FECHA, null, true)))
                .andExpect(status().isOk());

        mvc.perform(put("/webapi/reservas/" + id).with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("HMTEST0007", OTRA_FECHA, null, true)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void constraintDeBdImpideDosReservasElMismoDia() {
        Reservas existente = new Reservas();
        existente.setCodigoReserva("HMTEST0009");
        existente.setNombreCliente("Nombre");
        existente.setApellidoCliente("Apellido");
        existente.setEmailCliente("cliente@test.local");
        existente.setExperienciaId(experienciaId);
        existente.setNumeroPersonas(1L);
        existente.setFechaReserva(LocalDate.parse(FECHA));
        existente.setEnEspera(true);
        reservasRepository.saveAndFlush(existente);

        Reservas duplicada = new Reservas();
        duplicada.setCodigoReserva("HMTEST0010");
        duplicada.setNombreCliente("Nombre");
        duplicada.setApellidoCliente("Apellido");
        duplicada.setEmailCliente("cliente@test.local");
        duplicada.setExperienciaId(experienciaId);
        duplicada.setNumeroPersonas(1L);
        duplicada.setFechaReserva(LocalDate.parse(FECHA));
        duplicada.setEnEspera(true);

        assertThatThrownBy(() -> reservasRepository.saveAndFlush(duplicada))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void adminConfirmaReserva() throws Exception {
        crearReserva("HMTEST0011", FECHA, null);
        UUID id = reserva("HMTEST0011").getId();

        mvc.perform(put("/webapi/reservas/" + id + "/confirmar").with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enEspera").value(false));

        assertThat(reserva("HMTEST0011").getEnEspera()).isFalse();
    }

    @Test
    void confirmarSoloAdmin() throws Exception {
        crearReserva("HMTEST0012", FECHA, null);
        UUID id = reserva("HMTEST0012").getId();

        mvc.perform(put("/webapi/reservas/" + id + "/confirmar").with(user("usuario").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(put("/webapi/reservas/" + UUID.randomUUID() + "/confirmar").with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void filtroPendientesDeConfirmar() throws Exception {
        crearReserva("HMTEST0013", FECHA, null);
        crearReserva("HMTEST0014", OTRA_FECHA, null);
        mvc.perform(put("/webapi/reservas/" + reserva("HMTEST0014").getId() + "/confirmar")
                .with(user("admin").roles("ADMIN")).with(csrf()));

        mvc.perform(get("/webapi/reservas").param("enEsperaEq", "true").param("codigoReservaEq", "HMTEST0013")
                .with(user("admin").roles("ADMIN")))
                .andExpect(jsonPath("$.content[*].codigoReserva", contains("HMTEST0013")));
        mvc.perform(get("/webapi/reservas").param("enEsperaEq", "true").param("codigoReservaEq", "HMTEST0014")
                .with(user("admin").roles("ADMIN")))
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void reservasGeneralesSoloAdmin() throws Exception {
        mvc.perform(get("/webapi/reservas")).andExpect(status().isUnauthorized());
        mvc.perform(get("/webapi/reservas").with(user("usuario").roles("USER"))).andExpect(status().isForbidden());
        mvc.perform(get("/webapi/reservas").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());

        mvc.perform(post("/webapi/reservas").with(user("usuario").roles("USER")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void misReservasSinSesionDevuelve401() throws Exception {
        mvc.perform(get("/webapi/reservas/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void misReservasSoloDevuelveLasDelUsuario() throws Exception {
        Usuarios propietario = crearUsuario("propietario", RoleEnum.USER, true);
        Usuarios otro = crearUsuario("otro", RoleEnum.USER, true);
        crearReserva("HMTEST0015", FECHA, propietario.getId());
        crearReserva("HMTEST0016", OTRA_FECHA, otro.getId());
        crearReserva("HMTEST0017", "2099-01-12", null);

        // usuarioIdEq en la query no permite ver reservas ajenas
        mvc.perform(get("/webapi/reservas/me").param("usuarioIdEq", otro.getId().toString())
                .with(user("propietario").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].codigoReserva", contains("HMTEST0015")));
    }
}
