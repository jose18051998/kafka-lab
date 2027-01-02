package kafkalab.analytics;

import java.time.Duration;
import java.util.Map;
import java.util.TreeMap;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Counts the trades of each symbol, in memory. */
@Component
class TradeListener {

    private static final Logger log = LoggerFactory.getLogger(TradeListener.class);

    private final Map<String, Integer> tradesBySymbol = new TreeMap<>();
    private final Duration delay;

    /** The delay makes each trade slower to process, to see what a slow service does. */
    TradeListener(@Value("${analytics.delay}") Duration delay) {
        this.delay = delay;
    }

    @KafkaListener(topics = "trades")
    void onTrade(ConsumerRecord<String, Trade> event) throws InterruptedException {
        Thread.sleep(delay);
        tradesBySymbol.merge(event.value().symbol(), event.value().quantity(), Integer::sum);

        log.info("partition {}, offset {}: {}", event.partition(), event.offset(), tradesBySymbol);
    }
}
