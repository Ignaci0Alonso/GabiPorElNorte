package app.gabiporelnorte.gabiporelnorte.business.personalizar.service;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.gabiporelnorte.gabiporelnorte.business.experiencias.persistence.repository.ExperienciasRepository;
import app.gabiporelnorte.gabiporelnorte.business.personalizar.dto.PersonalizarDto;
import app.gabiporelnorte.gabiporelnorte.business.shared.anotations.Operation;
import app.gabiporelnorte.gabiporelnorte.business.shared.mail.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@RequiredArgsConstructor
@Service 
public class PersonalizarService {

    private final ExperienciasRepository experienciasRepository;

    private final MailService mailService;

    @Value("${app.mail.admin}")
    private String admin;

    @Operation(name = "Personalizar experiencia", description = "Envia la solicitud al administrador", entity = "Personalizar")
    @Transactional(readOnly = true)
    public void enviar(PersonalizarDto dto) {
        mailService.enviar(admin, "Experiencia personalizada: " + dto.getNombre() + " " + dto.getApellidos(), """
                Nombre: %s %s
                Email: %s
                Telefono: %s

                %s

                Experiencias similares:
                %s
                """.formatted(dto.getNombre(), dto.getApellidos(), dto.getEmail(),
                        Objects.requireNonNullElse(dto.getTelefono(), "-"), dto.getDescripcion(),
                        similares(dto.getExperienciasSimilares())),
                dto.getEmail());
    }

    private String similares(Set<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return "-";
        }
        return experienciasRepository.findAllById(ids).stream()
                .map(experiencia -> "- " + experiencia.getTitulo() + " (" + experiencia.getUrl() + ")")
                .collect(Collectors.joining("\n"));
    }
}
