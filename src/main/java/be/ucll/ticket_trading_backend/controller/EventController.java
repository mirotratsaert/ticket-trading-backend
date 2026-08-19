package be.ucll.ticket_trading_backend.controller;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import be.ucll.ticket_trading_backend.dto.CreateEventDto;
import be.ucll.ticket_trading_backend.dto.EventDto;
import be.ucll.ticket_trading_backend.model.Event;
import be.ucll.ticket_trading_backend.service.EventService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }
    //event creeeren, alleen door organizer
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ORGANIZER')")
    public Event create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateEventDto dto) {
        final var organizerId = Long.parseLong(jwt.getSubject());
        return eventService.create(organizerId, dto);
    }
    //zoeken op naam of op stad en start en eind datum
    @GetMapping
    public List<EventDto> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (name != null) {
            return eventService.searchByName(name);
        }
        return eventService.search(city, startDate, endDate);
    }
}