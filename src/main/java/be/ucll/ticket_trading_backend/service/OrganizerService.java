package be.ucll.ticket_trading_backend.service;

import be.ucll.ticket_trading_backend.dto.CreateOrganizerDto;
import be.ucll.ticket_trading_backend.dto.OrganizerDto;
import be.ucll.ticket_trading_backend.model.Organizer;
import be.ucll.ticket_trading_backend.repository.OrganizerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Locale;

@Service
public class OrganizerService {
    private final OrganizerRepository organizerRepository;
    private final PasswordEncoder passwordEncoder;

    public OrganizerService(OrganizerRepository organizerRepository, PasswordEncoder passwordEncoder) {
        this.organizerRepository = organizerRepository;
        this.passwordEncoder = passwordEncoder;
    }
    //organisator aanmaken als email uniek is en gehashed password geven
    public OrganizerDto create(CreateOrganizerDto dto) {
        final var email = dto.email().toLowerCase(Locale.ROOT);

        if (organizerRepository.findByEmail(email).isPresent()) {
            throw new IllegalStateException("Email already in use: " + email);
        }

        final var hashedPassword = passwordEncoder.encode(dto.password());
        final var organizer = new Organizer(dto.name(), email, hashedPassword);
        organizer.setVerificationUrl(dto.verificationUrl());
        return toDto(organizerRepository.save(organizer));
    }

    public List<OrganizerDto> getAll() {
        return organizerRepository.findAll().stream().map(this::toDto).toList();
    }

    private OrganizerDto toDto(Organizer organizer) {
        return new OrganizerDto(organizer.getId(), organizer.getName(), organizer.getEmail(), organizer.getVerificationUrl());
    }
}