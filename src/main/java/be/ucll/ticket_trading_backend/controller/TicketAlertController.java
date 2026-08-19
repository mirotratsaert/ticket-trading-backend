package be.ucll.ticket_trading_backend.controller;

import be.ucll.ticket_trading_backend.dto.TicketAlertDto;
import be.ucll.ticket_trading_backend.service.TicketAlertService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TicketAlertController {

    private final TicketAlertService ticketAlertService;

    public TicketAlertController(TicketAlertService ticketAlertService) {
        this.ticketAlertService = ticketAlertService;
    }
    //token wordt gecontroleerd en een user kan subscriben voor een event
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/api/v1/events/{eventId}/alerts")
    public TicketAlertDto subscribe(@AuthenticationPrincipal Jwt jwt, @PathVariable Long eventId) {
        final var userId = Long.parseLong(jwt.getSubject());
        return ticketAlertService.subscribe(eventId, userId);
    }
}