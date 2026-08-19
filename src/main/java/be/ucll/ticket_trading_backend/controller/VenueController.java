package be.ucll.ticket_trading_backend.controller;

import be.ucll.ticket_trading_backend.dto.CreateVenueDto;
import be.ucll.ticket_trading_backend.dto.EventDto;
import be.ucll.ticket_trading_backend.model.Venue;
import be.ucll.ticket_trading_backend.service.EventService;
import be.ucll.ticket_trading_backend.service.VenueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/venues")
public class VenueController {
    private final VenueService venueService;
    private final EventService eventService;

    public VenueController(VenueService venueService, EventService eventService) {
        this.venueService = venueService;
        this.eventService = eventService;
    }
//venue toevoegen als user rol admin heeft
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Venue create(@Valid @RequestBody CreateVenueDto dto) {
        return venueService.create(dto);
    }
//all de venues opvragen
    @GetMapping
    public List<Venue> getAll() {
        return venueService.getAll();
    }
//all de events op een bepaalde venue opvragen
    @GetMapping("/{venueId}/events")
    public List<EventDto> getEvents(@PathVariable Long venueId) {
        return eventService.getByVenue(venueId);
    }
}