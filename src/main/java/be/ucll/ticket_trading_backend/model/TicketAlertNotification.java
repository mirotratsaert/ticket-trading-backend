package be.ucll.ticket_trading_backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ticket_alert_notifications")
public class TicketAlertNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    protected TicketAlertNotification() {
    }

    public TicketAlertNotification(Ticket ticket, User user) {
        this.ticket = ticket;
        this.user = user;
    }

    public Long getId() {
        return id;
    }
}