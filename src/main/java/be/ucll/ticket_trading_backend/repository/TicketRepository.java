package be.ucll.ticket_trading_backend.repository;

import be.ucll.ticket_trading_backend.model.Ticket;
import be.ucll.ticket_trading_backend.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByEventId(Long eventId);

    Optional<Ticket> findByEventIdAndCode(Long eventId, String code);

    List<Ticket> findByEventIdAndVerifiedTrueAndStatusOrderByAskingPriceAsc(
            Long eventId, TicketStatus status);
}