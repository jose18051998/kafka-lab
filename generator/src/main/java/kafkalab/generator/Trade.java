package kafkalab.generator;

import java.time.Instant;

/** One trade. It travels as the event's value, in JSON. */
public record Trade(
        String id,
        String account,
        Side side,
        int quantity,
        String symbol,
        Instant createdAt) {

    public enum Side { BUY, SELL }
}
