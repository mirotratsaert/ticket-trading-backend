package be.ucll.ticket_trading_backend.dto;

import java.math.BigDecimal;

public record PublicTicketDto(Long id, BigDecimal askingPrice) {
}