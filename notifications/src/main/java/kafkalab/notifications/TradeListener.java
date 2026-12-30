package kafkalab.notifications;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Tells each client that their trade went through. Here, that's a line in the log. */
@Component
class TradeListener {

    private static final Logger log = LoggerFactory.getLogger(TradeListener.class);

    @KafkaListener(topics = "trades")
    void onTrade(ConsumerRecord<String, Trade> event) {
        Trade trade = event.value();

        log.info("partition {}, offset {}: to {}: your {} of {} {} went through",
                event.partition(), event.offset(),
                trade.account(), trade.side(), trade.quantity(), trade.symbol());
    }
}
