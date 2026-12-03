package app.gabiporelnorte.gabiporelnorte.personalizar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;

import app.gabiporelnorte.gabiporelnorte.IntegrationTest;
import app.gabiporelnorte.gabiporelnorte.business.experiencias.persistence.Experiencias;

class PersonalizarTests extends IntegrationTest {

    @Value("${app.mail.admin}")
    private String admin;

    @Test
    void anonimoEnviaSolicitudAlAdminConExperienciasSimilares() throws Exception {
        Experiencias similar = crearExperiencia("TestSimilar", true);

        mvc.perform(post("/webapi/personalizar").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombre": "Nombre", "apellidos": "Apellido", "email": "cliente@test.local",
                         "telefono": "+34600000000", "descripcion": "Ruta por la costa",
                         "experienciasSimilares": ["%s"]}
                        """.formatted(similar.getId())))
                .andExpect(status().isAccepted());

        SimpleMailMessage mail = mailEnviado();
        assertThat(mail.getTo()).containsExactly(admin);
        assertThat(mail.getReplyTo()).isEqualTo("cliente@test.local");
        assertThat(mail.getSubject()).contains("Nombre Apellido");
        assertThat(mail.getText()).contains("Ruta por la costa", "+34600000000", "TestSimilar", similar.getUrl());
    }

    @Test
    void sinExperienciasSimilaresNiTelefono() throws Exception {
        mvc.perform(post("/webapi/personalizar").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombre": "Nombre", "apellidos": "Apellido", "email": "cliente@test.local", "descripcion": "Algo"}
                        """))
                .andExpect(status().isAccepted());

        assertThat(mailEnviado().getText()).contains("Telefono: -");
    }

    @Test
    void camposObligatoriosDevuelve400SinEnviarMail() throws Exception {
        mvc.perform(post("/webapi/personalizar").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombre": "Nombre", "email": "no-es-email"}
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(mailSender);
    }

    @Test
    void sinCsrfDevuelve403() throws Exception {
        mvc.perform(post("/webapi/personalizar").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }
}
