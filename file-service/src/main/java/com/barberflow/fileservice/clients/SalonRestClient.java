package com.barberflow.fileservice.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Communication SYNCHRONE avec salon-service via OpenFeign.
 * name = "salon-service" : Feign demande à Eureka l'adresse du service (aucune URL en dur)
 * et répartit la charge entre les instances (Spring Cloud LoadBalancer).
 * Spring génère l'implémentation de cette interface au démarrage.
 */
@FeignClient(name = "salon-service")
public interface SalonRestClient {

    // Vérification d'existence + compétences + statut du barbier choisi
    @GetMapping("/api/barbiers/{id}")
    BarbierClientDTO getBarbier(@PathVariable("id") Long id);

    // Nom, prix et durée de la prestation (copiés dans le ticket)
    @GetMapping("/api/prestations/{id}")
    PrestationClientDTO getPrestation(@PathVariable("id") Long id);

    // Barbiers capables de réaliser la prestation (choix « premier disponible »)
    @GetMapping("/api/barbiers/eligibles")
    List<BarbierClientDTO> getBarbiersEligibles(@RequestParam("salonId") Long salonId,
                                                @RequestParam("prestationId") Long prestationId);

    // Référencement pendant l'affichage : équipe du salon pour l'écran TV / la borne
    @GetMapping("/api/salons/{id}/barbiers")
    List<BarbierClientDTO> getBarbiersDuSalon(@PathVariable("id") Long salonId);

    // Le barbier passe OCCUPE quand il appelle un client, DISPONIBLE quand il a fini
    @PutMapping("/api/barbiers/{id}/statut")
    BarbierClientDTO changerStatut(@PathVariable("id") Long id, @RequestBody StatutBarbierRequest request);
}
