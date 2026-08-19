package be.ucll.ticket_trading_backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ticket_alerts")
public class TicketAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    protected TicketAlert() {
    }

    public TicketAlert(Event event, User user) {
        this.event = event;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public Event getEvent() {
        return event;
    }

    public User getUser() {
        return user;
    }
}