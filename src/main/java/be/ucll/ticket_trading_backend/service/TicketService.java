package be.ucll.ticket_trading_backend.service;

import be.ucll.ticket_trading_backend.config.RabbitMqConfig;
import be.ucll.ticket_trading_backend.dto.*;
import be.ucll.ticket_trading_backend.messaging.TicketAlertJob;
import be.ucll.ticket_trading_backend.messaging.TicketVerificationJob;
import be.ucll.ticket_trading_backend.model.*;
import be.ucll.ticket_trading_backend.repository.*;
import be.ucll.ticket_trading_backend.streaming.TicketStreamUpdate;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final RabbitTemplate rabbitTemplate;

    public TicketService(TicketRepository ticketRepository, EventRepository eventRepository,
                         UserRepository userRepository, RabbitTemplate rabbitTemplate) {
        this.ticketRepository = ticketRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.rabbitTemplate = rabbitTemplate;
    }
    //lijst al de tickets voor een event op als je admin bent of de organisator van het event
    public List<TicketDto> listForEvent(Long eventId, Long currentUserId, boolean isAdmin) {
        final var event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NoSuchElementException("Event not found: " + eventId));

        if (!isAdmin && !event.getOrganizer().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You are not the organizer of this event");
        }

        return ticketRepository.findByEventId(eventId).stream().map(this::toDto).toList();
    }
    //geeft goedkoopste 10 tickets die geverifierd zijn en nog beschikbaar zijn voor een event
    public List<PublicTicketDto> listAvailableForEvent(Long eventId) {
        return ticketRepository
                .findByEventIdAndVerifiedTrueAndStatusOrderByAskingPriceAsc(eventId, TicketStatus.AVAILABLE)
                .stream()
                .limit(10)
                .map(ticket -> new PublicTicketDto(ticket.getId(), ticket.getAskingPrice()))
                .toList();
    }

    //ticket controleren en aanmaken
    public TicketDto create(Long eventId, Long sellerId, CreateTicketDto dto) {
        final var event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NoSuchElementException("Event not found: " + eventId));
        final var seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new NoSuchElementException("Seller not found: " + sellerId));

        if (ticketRepository.findByEventIdAndCode(eventId, dto.code()).isPresent()) {
            throw new IllegalStateException("Code already in use for this event: " + dto.code());
        }
        if (dto.askingPrice().compareTo(event.getOriginalPrice()) > 0) {
            throw new IllegalStateException("Asking price cannot exceed the original ticket price");
        }

        final var ticket = new Ticket(event, seller, dto.code(), dto.askingPrice());
        final var savedTicket = ticketRepository.save(ticket);

        //ticket assyncroon verifieren
        if (event.getOrganizer().getVerificationUrl() != null) {
            rabbitTemplate.convertAndSend(RabbitMqConfig.TICKET_VERIFICATION_QUEUE,
                    new TicketVerificationJob(savedTicket.getId()));
        }

        return toDto(savedTicket);
    }
    //ticketprijd updaten als er aan bepâalde voorwaarden is voldaan
    public TicketDto updateAskingPrice(Long ticketId, UpdateAskingPriceDto dto, Long currentUserId, boolean isAdmin) {
        final var ticket = getTicketOrThrow(ticketId);

        if (!isAdmin && !ticket.getSeller().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You did not list this ticket for sale");
        }
        if (ticket.getStatus() == TicketStatus.SOLD) {
            throw new IllegalStateException("Cannot update a sold ticket");
        }
        if (ticket.getStatus() == TicketStatus.REMOVED) {
            throw new IllegalStateException("Cannot update a removed ticket");
        }
        if (dto.askingPrice().compareTo(ticket.getEvent().getOriginalPrice()) >= 0) {
            throw new IllegalStateException("New asking price must be lower than the original ticket price");
        }

        ticket.setAskingPrice(dto.askingPrice());
        return toDto(ticketRepository.save(ticket));
    }
    //ticket verwijderen als er aan bepaalde voorwaarden is voldaan (niet echt uit database vewijderen maar status aanpassen)
    public void remove(Long ticketId, Long currentUserId, boolean isAdmin) {
        final var ticket = getTicketOrThrow(ticketId);

        if (!isAdmin && !ticket.getSeller().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You did not list this ticket for sale");
        }
        if (ticket.getStatus() == TicketStatus.SOLD) {
            throw new IllegalStateException("Cannot remove a sold ticket");
        }
        ticket.setStatus(TicketStatus.REMOVED);
        ticketRepository.save(ticket);
    }
//ticket handmatig op varified zetten en als dat gebeurd dan wordt een allert gestuurd
    public TicketDto verify(Long ticketId, UpdateVerificationDto dto, Long currentUserId, boolean isAdmin) {
        final var ticket = getTicketOrThrow(ticketId);

        if (!isAdmin && !ticket.getEvent().getOrganizer().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You are not the organizer of this ticket's event");
        }

        final var wasVerified = ticket.isVerified();
        ticket.setVerified(dto.verified());
        final var savedTicket = ticketRepository.save(ticket);

        if (!wasVerified && savedTicket.isVerified()) {
            rabbitTemplate.convertAndSend(RabbitMqConfig.TICKET_UPDATES_EXCHANGE, "",
                    new TicketStreamUpdate(savedTicket.getEvent().getId(), savedTicket.getId(), savedTicket.getAskingPrice()));
            rabbitTemplate.convertAndSend(RabbitMqConfig.TICKET_ALERT_QUEUE, new TicketAlertJob(savedTicket.getId()));
        }

        return toDto(savedTicket);
    }
//ticket kopen als het aan bepaalde voorwaarden voldoet
    public TicketDto purchase(Long ticketId, Long buyerId) {
        final var ticket = getTicketOrThrow(ticketId);
        final var buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new NoSuchElementException("Buyer not found: " + buyerId));

        if (ticket.getSeller().getId().equals(buyerId)) {
            throw new IllegalStateException("Cannot purchase your own ticket");
        }
        if (ticket.getStatus() != TicketStatus.AVAILABLE) {
            throw new IllegalStateException("Ticket is not available for purchase");
        }
        if (!ticket.isVerified()) {
            throw new IllegalStateException("Ticket has not been verified by the organizer");
        }

        ticket.setBuyer(buyer);
        ticket.setStatus(TicketStatus.SOLD);
        return toDto(ticketRepository.save(ticket));
    }

    public TicketDto getById(Long ticketId) {
        return toDto(getTicketOrThrow(ticketId));
    }

    private Ticket getTicketOrThrow(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NoSuchElementException("Ticket not found: " + ticketId));
    }

    private TicketDto toDto(Ticket ticket) {
        return new TicketDto(ticket.getId(), ticket.getEvent().getId(), ticket.getSeller().getId(),
                ticket.getBuyer() != null ? ticket.getBuyer().getId() : null, ticket.getCode(),
                ticket.getAskingPrice(), ticket.isVerified(), ticket.getStatus());
    }
}