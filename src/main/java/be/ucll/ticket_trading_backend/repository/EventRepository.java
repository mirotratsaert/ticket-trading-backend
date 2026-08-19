package be.ucll.ticket_trading_backend.repository;

import be.ucll.ticket_trading_backend.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByVenueId(Long venueId);

    List<Event> findByNameContainingIgnoreCase(String name);

    List<Event> findByVenueCityIgnoreCaseAndEventDateBetween(
            String city, LocalDate startDate, LocalDate endDate);
}