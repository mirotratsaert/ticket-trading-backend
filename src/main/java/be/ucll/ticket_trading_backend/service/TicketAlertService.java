package be.ucll.ticket_trading_backend.service;

import be.ucll.ticket_trading_backend.dto.TicketAlertDto;
import be.ucll.ticket_trading_backend.model.TicketAlert;
import be.ucll.ticket_trading_backend.repository.EventRepository;
import be.ucll.ticket_trading_backend.repository.TicketAlertRepository;
import be.ucll.ticket_trading_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class TicketAlertService {
    private final TicketAlertRepository ticketAlertRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public TicketAlertService(TicketAlertRepository ticketAlertRepository, EventRepository eventRepository,
                              UserRepository userRepository) {
        this.ticketAlertRepository = ticketAlertRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }
    //user linken aan ticket allert, kan meerdere keren want verrandert niks doordat het idempotent is
    public TicketAlertDto subscribe(Long eventId, Long userId) {
        final var event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NoSuchElementException("Event not found: " + eventId));
        final var user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + userId));

        final var existing = ticketAlertRepository.findByEventIdAndUserId(eventId, userId);
        if (existing.isPresent()) {
            return toDto(existing.get());
        }

        final var alert = new TicketAlert(event, user);
        return toDto(ticketAlertRepository.save(alert));
    }

    private TicketAlertDto toDto(TicketAlert alert) {
        return new TicketAlertDto(alert.getId(), alert.getEvent().getId());
    }
}