package com.campuscart.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Background scheduler that enforces 48-hour reservation expiry and pre-expiry reminders
 * even when no browser or frontend client is connected.
 */
@Component
public class ReservationExpiryScheduler {

    private final ReservationExpiryService expiryService;

    public ReservationExpiryScheduler(ReservationExpiryService expiryService) {
        this.expiryService = expiryService;
    }

    @Scheduled(fixedDelayString = "${app.reservation.expiry-check-interval-ms:60000}")
    public void runExpiryCycle() {
        expiryService.processExpiredReservations();
        expiryService.sendExpiryWarnings();
    }
}
