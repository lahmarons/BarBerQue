package com.barberflow.fileservice.scheduling;

import com.barberflow.fileservice.services.IServiceTicket;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Tâche planifiée : toutes les minutes, les clients appelés qui ne se sont pas présentés
 * depuis plus de N minutes passent en ABSENT, et leur barbier redevient DISPONIBLE.
 * Le délai est réglable dans config-repo (barberflow.file.delai-absence-minutes).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AbsenceScheduler {

    private final IServiceTicket serviceTicket;

    @Value("${barberflow.file.delai-absence-minutes:5}")
    private int delaiAbsenceMinutes;

    @Scheduled(fixedDelayString = "${barberflow.file.verification-absence-ms:60000}")
    public void verifierAbsences() {
        int nb = serviceTicket.marquerAbsentsAutomatiquement(delaiAbsenceMinutes);
        if (nb > 0) {
            log.info("{} client(s) marqué(s) absent(s)", nb);
        }
    }
}
