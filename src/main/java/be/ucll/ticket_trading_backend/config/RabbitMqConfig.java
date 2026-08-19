package be.ucll.ticket_trading_backend.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String TICKET_VERIFICATION_QUEUE = "ticket.verification";
    public static final String TICKET_ALERT_QUEUE = "ticket.alert";
    public static final String TICKET_UPDATES_EXCHANGE = "ticket.updates";

    @Bean
    public Queue ticketVerificationQueue() {
        return new Queue(TICKET_VERIFICATION_QUEUE, true);
    }

    @Bean
    public Queue ticketAlertQueue() {
        return new Queue(TICKET_ALERT_QUEUE, true);
    }

    @Bean
    public FanoutExchange ticketUpdatesExchange() {
        return new FanoutExchange(TICKET_UPDATES_EXCHANGE);
    }

    @Bean
    public Queue ticketUpdatesQueue() {
        return new AnonymousQueue();
    }

    @Bean
    public Binding ticketUpdatesBinding(Queue ticketUpdatesQueue, FanoutExchange ticketUpdatesExchange) {
        return BindingBuilder.bind(ticketUpdatesQueue).to(ticketUpdatesExchange);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}