# Kafka lab

A small trade pipeline in Spring Boot, built to learn Kafka.

## The generator

A Spring Boot app with no web server. It connects to the broker at `localhost:9092`.

**Every second** it makes one random trade and sends it to the topic `trades`.

**A trade** has:
- `id`: the run's id (8 characters, new each time the app starts), a dash, and the trade's number in that run, counting from 1: `3f2a91bc-17`
- `account`: one of `acc-1` to `acc-5`
- `side`: `BUY` or `SELL`
- `quantity`: 1 to 10
- `symbol`: `AAPL`, `MSFT`, `NVDA` or `TSLA`
- `createdAt`: when it was made

**The event:**
- Key: the trade's account, as a string
- Value: the trade in JSON, with no type headers
- `acks=all`

**The log**, for each trade:
- `sending   <id> <account>` before sending it
- `confirmed <id> <account>: partition <p>, offset <o>` when the broker answers: where the broker stored it
- `failed    <id> <account>: <error>` if sending fails

## The positions consumer

A Spring Boot app with no web server, in the consumer group `positions`. It reads the topic `trades` and keeps each account's position in PostgreSQL, at `localhost:5433`.

**A position** is how many shares of one symbol an account holds. The table `positions` has one row per account and symbol:
- A `BUY` adds its quantity, and a `SELL` subtracts it
- A position can be negative: the trades are random, so an account can sell shares it doesn't have
- The app creates the table when it starts, if it doesn't exist

**A new group** starts at the oldest trade still in the topic.

**The log**, one line for each trade: `partition <p>, offset <o>: <account> <side> <quantity> <symbol> -> position <new quantity>`
