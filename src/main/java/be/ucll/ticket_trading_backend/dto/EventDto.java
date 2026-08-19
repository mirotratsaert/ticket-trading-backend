package be.ucll.ticket_trading_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EventDto(Long id, String name, String description, String organizerName,
                       VenueDto venue, BigDecimal originalPrice, LocalDate eventDate) {
}