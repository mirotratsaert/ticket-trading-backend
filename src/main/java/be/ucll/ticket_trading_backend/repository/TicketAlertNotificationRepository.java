package be.ucll.ticket_trading_backend.repository;

import be.ucll.ticket_trading_backend.model.TicketAlertNotification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketAlertNotificationRepository extends JpaRepository<TicketAlertNotification, Long> {
    boolean existsByTicketIdAndUserId(Long ticketId, Long userId);
}