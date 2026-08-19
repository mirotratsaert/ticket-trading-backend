package be.ucll.ticket_trading_backend.dto;

import be.ucll.ticket_trading_backend.model.TicketStatus;

import java.math.BigDecimal;

public record TicketDto(Long id, Long eventId, Long sellerId, Long buyerId, String code,
                        BigDecimal askingPrice, boolean verified, TicketStatus status) {
}