# Kafka lab

A small trade pipeline in Java 21 and Spring Boot, built to learn Kafka by running experiments on it. It's a work in progress.

```
generator ──> topic "trades" (3 partitions, key = account) ──┬──> positions ──> PostgreSQL
                                                             ├──> notifications
                                                             └──> analytics
```

- **`generator`** sends one random trade per second, with the account as the event's key.
- **`positions`** is a consumer group that keeps how many shares of each symbol every account holds. An account's trades share a key, so they share a partition and arrive in order.
- **`notifications`** tells each client that their trade went through, with a line in the log.
- **`analytics`** counts the trades of each symbol, in memory.

The trades are random, so an account can sell shares it doesn't have and a position can be negative.

## Run it

You need Docker and Java 21.

```sh
docker compose up -d

# Create the topic first: otherwise the broker creates it with a single partition
docker exec kafka-lab /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 \
  --create --topic trades --partitions 3 --replication-factor 1

./gradlew build
```

Then each app in its own terminal:

```sh
java -jar generator/build/libs/generator.jar
java -jar positions/build/libs/positions.jar
java -jar notifications/build/libs/notifications.jar
java -jar analytics/build/libs/analytics.jar
```

Start a second copy of `positions` to see the group share out the partitions.

## What the experiments showed

| Experiment | Result |
|---|---|
| Stop the broker for 30 seconds while the generator runs with `acks=all` | Sending paused, then caught up. Every trade reached the topic, once each |
| Send with `acks=0` | The producer doesn't wait for the broker, so it never learns the event's offset: it reports -1 |
| Send with `acks=1` | The producer turns idempotence off: it needs `acks=all` |
| Ask for two copies of a partition with one broker | The broker refuses: each copy must be on a different broker |
| Add up one account's trades in the topic | The sum matches its position in PostgreSQL |
| Start a second copy of `positions`, then stop it | The partitions are split 2 + 1. When it stops, the first copy takes its partition back and carries on at the next trade. Each trade was read once |
| Start two new groups on a topic with old trades | With `latest`, `notifications` reads only new trades. With `earliest`, `analytics` reads them all |
| Slow `analytics` down to 2 seconds per trade | Its lag reaches about 40 trades in a minute. The other groups stay at 0, and the generator doesn't notice |

Known limitation: the position and the consumer's offset are saved separately. If `positions` crashes between the two, it applies that trade again when it restarts. Making it idempotent is one of the next steps.

## How it was built

This is a learning project, and Claude Code wrote the code. For each step I predicted what would happen, ran the experiments, and asked about the code until I could explain it.

Then comes a bug hunt: Claude plants bugs in the code, and I find and fix them without any AI. I work from the symptoms and the logs, with the documentation (mostly Spring Kafka's), the occasional Stack Overflow post, and trial and error. Those are the "bug hunt" commits.
