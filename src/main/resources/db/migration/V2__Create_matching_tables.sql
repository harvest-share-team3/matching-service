CREATE TABLE food_category (
    category    VARCHAR(50) PRIMARY KEY,
    storage     VARCHAR(20) NOT NULL CHECK (storage IN ('AMBIENT', 'CHILLED', 'FROZEN'))
);

CREATE TABLE shelter (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    account     VARCHAR(255) NOT NULL,
    opens_at    TIME NOT NULL,
    closes_at   TIME NOT NULL,
    capacity    INTEGER NOT NULL CHECK (capacity > 0),
    storage     VARCHAR(20) NOT NULL CHECK (storage IN ('AMBIENT', 'CHILLED', 'FROZEN'))
);

CREATE TABLE shelter_restriction (
    shelter_id  BIGINT NOT NULL REFERENCES shelter (id),
    category    VARCHAR(50) NOT NULL,
    PRIMARY KEY (shelter_id, category)
);

CREATE TABLE offer (
    offer_id    BIGINT PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    quantity    INTEGER NOT NULL,
    category    VARCHAR(50) NOT NULL,
    good_until  TIMESTAMPTZ NOT NULL,
    donor       VARCHAR(255) NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE offer_match (
    id          BIGSERIAL PRIMARY KEY,
    offer_id    BIGINT NOT NULL REFERENCES offer (offer_id),
    shelter_id  BIGINT NOT NULL REFERENCES shelter (id),
    matched_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (offer_id, shelter_id)
);
