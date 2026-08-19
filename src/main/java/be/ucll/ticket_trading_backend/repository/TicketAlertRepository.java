package be.ucll.ticket_trading_backend.repository;

import be.ucll.ticket_trading_backend.model.TicketAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketAlertRepository extends JpaRepository<TicketAlert, Long> {
    Optional<TicketAlert> findByEventIdAndUserId(Long eventId, Long userId);
    List<TicketAlert> findByEventId(Long eventId);
}