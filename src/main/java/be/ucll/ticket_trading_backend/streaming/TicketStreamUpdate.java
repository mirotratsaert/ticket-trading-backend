package be.ucll.ticket_trading_backend.streaming;

import java.math.BigDecimal;
//geschreven door claud
public record TicketStreamUpdate(Long eventId, Long ticketId, BigDecimal askingPrice) {
}