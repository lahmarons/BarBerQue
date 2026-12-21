package com.barberflow.notificationservice.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Envoi d'emails via SMTP (Gmail, Mailtrap...). Les identifiants SMTP viennent de variables
 * d'environnement (jamais écrits dans config-repo, qui est public).
 */
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${barberflow.mail.expediteur:no-reply@barberflow.tn}")
    private String expediteur;

    public void envoyer(String destinataire, String sujet, String contenu) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(expediteur);
        mail.setTo(destinataire);
        mail.setSubject(sujet);
        mail.setText(contenu);
        mailSender.send(mail);
    }
}
