package kafkalab.positions;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Reads the trades from the topic, and applies each one to its position. */
@Component
class TradeListener {

    private static final Logger log = LoggerFactory.getLogger(TradeListener.class);

    private final PositionRepository positions;

    TradeListener(PositionRepository positions) {
        this.positions = positions;
    }

    @KafkaListener(topics = "trades")
    void onTrade(ConsumerRecord<String, Trade> event) {
        Trade trade = event.value();
        int quantity = positions.apply(trade);

        log.info("partition {}, offset {}: {} {} {} {} -> position {}",
                event.partition(), event.offset(),
                trade.account(), trade.side(), trade.quantity(), trade.symbol(), quantity);
    }
}
