package be.ucll.ticket_trading_backend.messaging;

import be.ucll.ticket_trading_backend.config.RabbitMqConfig;
import be.ucll.ticket_trading_backend.repository.TicketRepository;
import be.ucll.ticket_trading_backend.streaming.TicketStreamUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class TicketVerificationListener {

    private static final Logger logger = LoggerFactory.getLogger(TicketVerificationListener.class);

    private final TicketRepository ticketRepository;
    private final RabbitTemplate rabbitTemplate;
    private final RestClient restClient = RestClient.create();

    public TicketVerificationListener(TicketRepository ticketRepository, RabbitTemplate rabbitTemplate) {
        this.ticketRepository = ticketRepository;
        this.rabbitTemplate = rabbitTemplate;
    }
//ticket verificatie door eerst kijken of ticket bestaat dan kijken of het een verificationUrl heeft
// EEn verificatie met de externe api uitvoeren en als de verificatie lukt dit opslaan en een ticket allert uitsturen
    @RabbitListener(queues = RabbitMqConfig.TICKET_VERIFICATION_QUEUE)
    public void handle(TicketVerificationJob job) {
        final var ticket = ticketRepository.findById(job.ticketId()).orElse(null);
        if (ticket == null) {
            return;
        }

        final var verificationUrl = ticket.getEvent().getOrganizer().getVerificationUrl();
        if (verificationUrl == null) {
            return;
        }

        try {
            final var response = restClient.post()
                    .uri(verificationUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ValidationRequest(ticket.getEvent().getId(), ticket.getCode()))
                    .retrieve()
                    .body(ValidationResponse.class);

            if (response != null && response.valid()) {
                ticket.setVerified(true);
                ticketRepository.save(ticket);
                rabbitTemplate.convertAndSend(RabbitMqConfig.TICKET_ALERT_QUEUE, new TicketAlertJob(ticket.getId()));
                rabbitTemplate.convertAndSend(RabbitMqConfig.TICKET_UPDATES_EXCHANGE, "",
                        new TicketStreamUpdate(ticket.getEvent().getId(), ticket.getId(), ticket.getAskingPrice()));
            } else {
                ticketRepository.delete(ticket);
            }
        } catch (Exception e) {
            logger.error("Ticket verification failed for ticket {}: {}", ticket.getId(), e.getMessage());
        }
    }

    private record ValidationRequest(Long eventId, String ticketCode) {
    }

    private record ValidationResponse(boolean valid) {
    }
}