package be.ucll.ticket_trading_backend.service;

import be.ucll.ticket_trading_backend.dto.CreateVenueDto;
import be.ucll.ticket_trading_backend.model.Venue;
import be.ucll.ticket_trading_backend.repository.VenueRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class VenueService {
    private final VenueRepository venueRepository;

    public VenueService(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    //venue aanmaken
    public Venue create(CreateVenueDto dto) {
        final var venue = new Venue(dto.name(), dto.street(), dto.houseNumber(),
                dto.postalCode(), dto.city());
        return venueRepository.save(venue);
    }

    public List<Venue> getAll() {
        return venueRepository.findAll();
    }
}