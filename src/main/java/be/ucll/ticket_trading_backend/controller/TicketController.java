package be.ucll.ticket_trading_backend.controller;

import be.ucll.ticket_trading_backend.dto.*;
import be.ucll.ticket_trading_backend.service.TicketService;
import be.ucll.ticket_trading_backend.streaming.TicketStreamService;
import jakarta.validation.Valid;
import org.springframework.amqp.utils.MonoHandler;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
public class TicketController {
    private final TicketService ticketService;
    private final TicketStreamService ticketStreamService;


    public TicketController(TicketService ticketService, TicketStreamService ticketStreamService) {
        this.ticketService = ticketService;
        this.ticketStreamService = ticketStreamService;
    }
    //token controleren en ticket aanmaken om te verkopen
    @PostMapping("/api/v1/events/{eventId}/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketDto create(@AuthenticationPrincipal Jwt jwt, @PathVariable Long eventId,
                            @Valid @RequestBody CreateTicketDto dto) {
        final var sellerId = Long.parseLong(jwt.getSubject());
        return ticketService.create(eventId, sellerId, dto);
    }
    @GetMapping("/api/v1/events/{eventId}/tickets/stream")
    public SseEmitter stream(@PathVariable Long eventId) {
        return ticketStreamService.subscribe(eventId);
    }

    //al de tickets voor een event opvragen, kan alleen als organizer of admin
    @PreAuthorize("hasRole('ORGANIZER') or hasRole('ADMIN')")
    @GetMapping("/api/v1/events/{eventId}/tickets")
    public List<TicketDto> listForEvent(@AuthenticationPrincipal Jwt jwt, @PathVariable Long eventId) {
        final var currentUserId = Long.parseLong(jwt.getSubject());
        final var isAdmin = "ADMIN".equals(jwt.getClaimAsString("role"));
        return ticketService.listForEvent(eventId, currentUserId, isAdmin);
    }
    //all de beschikbare tickets voor een event opvragen
    @GetMapping(value = "/api/v1/events/{eventId}/tickets", params = "status=available")
    public List<PublicTicketDto> listAvailableForEvent(@PathVariable Long eventId) {
        return ticketService.listAvailableForEvent(eventId);
    }
    // Een ticket handmatig op verifyd zetten als admin of organizer
    @PreAuthorize("hasRole('ORGANIZER') or hasRole('ADMIN')")
    @PutMapping("/api/v1/tickets/{ticketId}/verified")
    public TicketDto verify(@AuthenticationPrincipal Jwt jwt, @PathVariable Long ticketId,
                            @Valid @RequestBody UpdateVerificationDto dto) {
        final var currentUserId = Long.parseLong(jwt.getSubject());
        final var isAdmin = "ADMIN".equals(jwt.getClaimAsString("role"));
        return ticketService.verify(ticketId, dto, currentUserId, isAdmin);
    }

    @GetMapping("/api/v1/tickets/{ticketId}")
    public TicketDto getById(@PathVariable Long ticketId) {
        return ticketService.getById(ticketId);
    }

    //token nakijken en prijs aanpassen
    @PutMapping("/api/v1/tickets/{ticketId}")
    public TicketDto updateAskingPrice(@AuthenticationPrincipal Jwt jwt, @PathVariable Long ticketId,
                                       @Valid @RequestBody UpdateAskingPriceDto dto) {
        final var currentUserId = Long.parseLong(jwt.getSubject());
        final var isAdmin = "ADMIN".equals(jwt.getClaimAsString("role"));
        return ticketService.updateAskingPrice(ticketId, dto, currentUserId, isAdmin);
    }

    //token nakijken en ticket op niet meer beschikbaar zetten
    @DeleteMapping("/api/v1/tickets/{ticketId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Jwt jwt, @PathVariable Long ticketId) {
        final var currentUserId = Long.parseLong(jwt.getSubject());
        final var isAdmin = "ADMIN".equals(jwt.getClaimAsString("role"));
        ticketService.remove(ticketId, currentUserId, isAdmin);
    }

    //token nakijken en ticket kopen

    @PostMapping("/api/v1/purchases")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketDto purchase(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreatePurchaseDto dto) {
        final var buyerId = Long.parseLong(jwt.getSubject());
        return ticketService.purchase(dto.ticketId(), buyerId);
    }
}