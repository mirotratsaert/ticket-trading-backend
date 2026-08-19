package be.ucll.ticket_trading_backend.service;

import be.ucll.ticket_trading_backend.dto.CreateEventDto;
import be.ucll.ticket_trading_backend.dto.EventDto;
import be.ucll.ticket_trading_backend.dto.VenueDto;
import be.ucll.ticket_trading_backend.model.Event;
import be.ucll.ticket_trading_backend.repository.EventRepository;
import be.ucll.ticket_trading_backend.repository.OrganizerRepository;
import be.ucll.ticket_trading_backend.repository.VenueRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class EventService {
    private final EventRepository eventRepository;
    private final OrganizerRepository organizerRepository;
    private final VenueRepository venueRepository;

    public EventService(EventRepository eventRepository, OrganizerRepository organizerRepository,
                        VenueRepository venueRepository) {
        this.eventRepository = eventRepository;
        this.organizerRepository = organizerRepository;
        this.venueRepository = venueRepository;
    }

    //event aanmaken als aan bepaalde voorwaarden is voldaan

    public Event create(Long organizerId, CreateEventDto dto) {
        final var organizer = organizerRepository.findById(organizerId)
                .orElseThrow(() -> new NoSuchElementException("Organizer not found: " + organizerId));
        final var venue = venueRepository.findById(dto.venueId())
                .orElseThrow(() -> new NoSuchElementException("Venue not found: " + dto.venueId()));

        final var event = new Event(dto.name(), dto.description(), organizer, venue,
                dto.originalPrice(), dto.eventDate());
        return eventRepository.save(event);
    }
    //events in een stad zoeken tussen 2 data
    public List<EventDto> search(String city, LocalDate startDate, LocalDate endDate) {
        return eventRepository.findByVenueCityIgnoreCaseAndEventDateBetween(city, startDate, endDate)
                .stream().map(this::toDto).toList();
    }
    //events met bepaalde naam zoeken
    public List<EventDto> searchByName(String name) {
        return eventRepository.findByNameContainingIgnoreCase(name)
                .stream().map(this::toDto).toList();
    }

    //events met bepaalde venue zoeken
    public List<EventDto> getByVenue(Long venueId) {
        return eventRepository.findByVenueId(venueId).stream().map(this::toDto).toList();
    }

    private EventDto toDto(Event event) {
        final var venue = event.getVenue();
        final var venueDto = new VenueDto(venue.getId(), venue.getName(), venue.getStreet(),
                venue.getHouseNumber(), venue.getPostalCode(), venue.getCity());
        return new EventDto(event.getId(), event.getName(), event.getDescription(),
                event.getOrganizer().getName(), venueDto, event.getOriginalPrice(), event.getEventDate());
    }
}