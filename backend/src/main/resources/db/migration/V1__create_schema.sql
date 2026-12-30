CREATE TABLE round (
    round_date DATE PRIMARY KEY
);

-- The cards of a day, in the order players first see them.
CREATE TABLE round_card (
    round_date       DATE     NOT NULL REFERENCES round,
    shown_position   SMALLINT NOT NULL CHECK (shown_position BETWEEN 0 AND 4),
    event_id         TEXT     NOT NULL,
    correct_position SMALLINT NOT NULL CHECK (correct_position BETWEEN 0 AND 4),
    PRIMARY KEY (round_date, shown_position),
    UNIQUE (round_date, correct_position),
    UNIQUE (round_date, event_id)
);

CREATE TABLE game (
    id         UUID        PRIMARY KEY,
    round_date DATE        NOT NULL REFERENCES round,
    started_at TIMESTAMPTZ NOT NULL,
    nickname   TEXT
);

CREATE UNIQUE INDEX game_nickname_per_day_index ON game (round_date, LOWER(nickname)) WHERE nickname IS NOT NULL;

-- card_order lists shown positions in the order the player put them.
CREATE TABLE game_try (
    game_id    UUID        NOT NULL REFERENCES game,
    number     SMALLINT    NOT NULL,
    card_order SMALLINT[]  NOT NULL,
    tried_at   TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (game_id, number)
);
