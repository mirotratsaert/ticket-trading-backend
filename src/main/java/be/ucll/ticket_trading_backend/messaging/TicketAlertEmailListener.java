package be.ucll.ticket_trading_backend.messaging;

import be.ucll.ticket_trading_backend.config.RabbitMqConfig;
import be.ucll.ticket_trading_backend.model.TicketAlertNotification;
import be.ucll.ticket_trading_backend.repository.TicketAlertNotificationRepository;
import be.ucll.ticket_trading_backend.repository.TicketAlertRepository;
import be.ucll.ticket_trading_backend.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class TicketAlertEmailListener {

    private static final Logger logger = LoggerFactory.getLogger(TicketAlertEmailListener.class);

    private final TicketRepository ticketRepository;
    private final TicketAlertRepository ticketAlertRepository;
    private final TicketAlertNotificationRepository notificationRepository;
    private final JavaMailSender mailSender;

    public TicketAlertEmailListener(TicketRepository ticketRepository, TicketAlertRepository ticketAlertRepository,
                                    TicketAlertNotificationRepository notificationRepository,
                                    JavaMailSender mailSender) {
        this.ticketRepository = ticketRepository;
        this.ticketAlertRepository = ticketAlertRepository;
        this.notificationRepository = notificationRepository;
        this.mailSender = mailSender;
    }
    //Krijgt de ticket alert, krijgt een id binnen, gaat hiervoor al de aangmelde mensen nagaan
    //Voor elke user nagaan of ze al gemaild zijn voor dit, alles oplsaan in een que zodat er niks dubbel wordt gestuurd
    @RabbitListener(queues = RabbitMqConfig.TICKET_ALERT_QUEUE)
    public void handle(TicketAlertJob job) {
        final var ticket = ticketRepository.findById(job.ticketId()).orElse(null);
        if (ticket == null) {
            return;
        }

        final var event = ticket.getEvent();
        final var subscribers = ticketAlertRepository.findByEventId(event.getId());

        for (var alert : subscribers) {
            final var user = alert.getUser();

            if (notificationRepository.existsByTicketIdAndUserId(ticket.getId(), user.getId())) {
                continue;
            }
            notificationRepository.save(new TicketAlertNotification(ticket, user));

            try {
                final var message = new SimpleMailMessage();
                message.setTo(user.getEmail());
                message.setSubject("New ticket available for " + event.getName());
                message.setText("""
                        A new ticket is available for %s.
                        Ticket ID: %d
                        Price: %s
                        """.formatted(event.getName(), ticket.getId(), ticket.getAskingPrice()));
                mailSender.send(message);
            } catch (Exception e) {
                logger.error("Failed to send ticket alert email to {}: {}", user.getEmail(), e.getMessage());
            }
        }
    }
}