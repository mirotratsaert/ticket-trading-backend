package be.ucll.ticket_trading_backend.controller;

import be.ucll.ticket_trading_backend.dto.CreateSessionDto;
import be.ucll.ticket_trading_backend.dto.SessionDto;
import be.ucll.ticket_trading_backend.security.AdminDetails;
import be.ucll.ticket_trading_backend.security.MemberDetails;
import be.ucll.ticket_trading_backend.security.OrganizerDetails;
import be.ucll.ticket_trading_backend.security.TokenService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sessions")
public class SessionController {
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public SessionController(AuthenticationManager authenticationManager, TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }
//inloggen en na gaan of password klopt en dan jwt token maken en terug geven
    @PostMapping
    public SessionDto login(@Valid @RequestBody CreateSessionDto dto) {
        final var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.email(), dto.password()));

        final var token = switch (authentication.getPrincipal()) {
            case AdminDetails admin -> tokenService.generateToken(admin.id(), admin.admin().getEmail(), "ADMIN");
            case OrganizerDetails organizer ->
                    tokenService.generateToken(organizer.id(), organizer.organizer().getEmail(), "ORGANIZER");
            case MemberDetails member -> tokenService.generateToken(member.id(), member.user().getEmail(), "MEMBER");
            default -> throw new IllegalStateException("Unknown principal type");
        };

        return new SessionDto(token);
    }
}