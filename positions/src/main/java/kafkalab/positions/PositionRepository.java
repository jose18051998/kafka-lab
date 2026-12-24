package kafkalab.positions;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Keeps the positions in PostgreSQL: one row per account and symbol. */
@Repository
class PositionRepository {

    private final JdbcClient jdbc;

    PositionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Adds the trade to its position, and returns the new quantity. */
    int apply(Trade trade) {
        return jdbc.sql("""
                INSERT INTO positions (account, symbol, quantity)
                VALUES (:account, :symbol, :change)
                ON CONFLICT (account, symbol)
                DO UPDATE SET quantity = positions.quantity + excluded.quantity
                RETURNING quantity
                """)
                .param("account", trade.account())
                .param("symbol", trade.symbol())
                .param("change", trade.change())
                .query(Integer.class)
                .single();
    }
}
