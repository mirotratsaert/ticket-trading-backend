package be.ucll.ticket_trading_backend.repository;

import be.ucll.ticket_trading_backend.model.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VenueRepository extends JpaRepository<Venue, Long> {
}