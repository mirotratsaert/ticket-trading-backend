package be.ucll.ticket_trading_backend.streaming;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
//geschreven door claud
@Component
public class TicketStreamService {

    private static final long TIMEOUT = 30 * 60 * 1000L;

    private final Map<Long, List<SseEmitter>> emittersByEvent = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long eventId) {
        final var emitter = new SseEmitter(TIMEOUT);
        final var emitters = emittersByEvent.computeIfAbsent(eventId, id -> new CopyOnWriteArrayList<>());
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));

        return emitter;
    }

    public void publishNewTicket(Long eventId, Object payload) {
        final var emitters = emittersByEvent.get(eventId);
        if (emitters == null) {
            return;
        }
        for (var emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name("new-ticket").data(payload));
            } catch (IOException e) {
                emitters.remove(emitter);
            }
        }
    }
}