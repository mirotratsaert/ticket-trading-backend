package be.ucll.ticket_trading_backend.streaming;

import be.ucll.ticket_trading_backend.dto.PublicTicketDto;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
//geschreven door claud
@Component
public class TicketStreamBroadcastListener {

    private final TicketStreamService ticketStreamService;

    public TicketStreamBroadcastListener(TicketStreamService ticketStreamService) {
        this.ticketStreamService = ticketStreamService;
    }

    @RabbitListener(queues = "#{ticketUpdatesQueue.name}")
    public void handle(TicketStreamUpdate update) {
        ticketStreamService.publishNewTicket(update.eventId(),
                new PublicTicketDto(update.ticketId(), update.askingPrice()));
    }
}