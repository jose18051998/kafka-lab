package kafkalab.notifications;

import java.time.Instant;

/** One trade, as this service reads it from the event's JSON. */
public record Trade(
        String id,
        String account,
        Side side,
        int quantity,
        String symbol,
        Instant createdAt) {

    public enum Side { BUY, SELL }
}
