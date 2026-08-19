package be.ucll.ticket_trading_backend.controller;

import be.ucll.ticket_trading_backend.dto.CreateOrganizerDto;
import be.ucll.ticket_trading_backend.dto.OrganizerDto;
import be.ucll.ticket_trading_backend.model.Organizer;
import be.ucll.ticket_trading_backend.service.OrganizerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/organizers")
public class OrganizerController {
    private final OrganizerService organizerService;

    public OrganizerController(OrganizerService organizerService) {
        this.organizerService = organizerService;
    }
    //organizer aanmaken, kan enkel door admin
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public OrganizerDto create(@Valid @RequestBody CreateOrganizerDto dto) {
        return organizerService.create(dto);
    }

    @GetMapping
    public List<OrganizerDto> getAll() {
        return organizerService.getAll();
    }
}