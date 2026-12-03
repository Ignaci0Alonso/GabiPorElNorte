package app.gabiporelnorte.gabiporelnorte.runner.jobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import app.gabiporelnorte.gabiporelnorte.business.experiencias.service.ExperienciasService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Component 
@RequiredArgsConstructor 
public class ExperienciasJobs {
    private final ExperienciasService experienciasService;

    @Scheduled(fixedRateString = "60000")
    public void test() {
        log.info("Existen {} experiencias", experienciasService.countAll());
    }

}
