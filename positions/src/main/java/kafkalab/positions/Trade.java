package kafkalab.positions;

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

    /** How much this trade changes the position: up for a buy, down for a sell. */
    int change() {
        return side == Side.BUY ? quantity : -quantity;
    }
}
