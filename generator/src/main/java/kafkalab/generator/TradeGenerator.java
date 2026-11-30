package kafkalab.generator;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Sends one trade per second to the topic. */
@Component
class TradeGenerator {

    private static final Logger log = LoggerFactory.getLogger(TradeGenerator.class);
    private static final String TOPIC = "trades";

    private final KafkaTemplate<String, Trade> kafka;
    private final TradeFactory trades;

    TradeGenerator(KafkaTemplate<String, Trade> kafka, TradeFactory trades) {
        this.kafka = kafka;
        this.trades = trades;
    }

    @Scheduled(fixedRate = 1000)
    void sendTrade() {
        Trade trade = trades.next();
        log.info("sending   {} {}", trade.id(), trade.account());

        kafka.send(TOPIC, trade.account(), trade).whenComplete((result, error) -> {
            if (error != null) {
                log.error("failed    {} {}: {}", trade.id(), trade.account(), error.toString());
                return;
            }
            RecordMetadata sent = result.getRecordMetadata();
            log.info("confirmed {} {}: partition {}, offset {}",
                    trade.id(), trade.account(), sent.partition(), sent.offset());
        });
    }
}
