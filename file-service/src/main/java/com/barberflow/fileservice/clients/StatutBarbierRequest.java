package com.barberflow.fileservice.clients;

/** Corps envoyé à salon-service pour changer le statut d'un barbier. */
public record StatutBarbierRequest(String statut) {}
