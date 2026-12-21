package com.barberflow.fileservice.enums;

/**
 * Cycle de vie d'un ticket :
 * EN_ATTENTE -> APPELE -> EN_COURS -> TERMINE
 *                     \-> ABSENT (client non présenté)
 * EN_ATTENTE -> ANNULE (le client quitte la file)
 */
public enum StatutTicket {
    EN_ATTENTE, APPELE, EN_COURS, TERMINE, ABSENT, ANNULE
}
