CREATE TABLE IF NOT EXISTS positions (
    account  text    NOT NULL,
    symbol   text    NOT NULL,
    quantity integer NOT NULL,
    PRIMARY KEY (account, symbol)
);
