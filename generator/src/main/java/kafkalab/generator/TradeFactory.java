package kafkalab.generator;

import java.time.Instant;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import org.springframework.stereotype.Component;

import kafkalab.generator.Trade.Side;

/** Makes random trades. */
@Component
class TradeFactory {

    private static final List<String> ACCOUNTS = List.of("acc-1", "acc-2", "acc-3", "acc-4", "acc-5");
    private static final List<String> SYMBOLS = List.of("AAPL", "MSFT", "NVDA", "TSLA");

    private final Random random = new Random();

    // Each run gets its own id, so "3f2a91bc-17" is the 17th trade of that run.
    private final String runId = UUID.randomUUID().toString().substring(0, 8);
    private int count = 0;

    Trade next() {
        count++;
        return new Trade(
                runId + "-" + count,
                pick(ACCOUNTS),
                random.nextBoolean() ? Side.BUY : Side.SELL,
                1 + random.nextInt(10),
                pick(SYMBOLS),
                Instant.now());
    }

    private String pick(List<String> options) {
        return options.get(random.nextInt(options.size()));
    }
}
