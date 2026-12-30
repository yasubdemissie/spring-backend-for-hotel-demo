CREATE TABLE restaurant_tables (
    id BIGSERIAL PRIMARY KEY,
    table_number VARCHAR(50) NOT NULL UNIQUE,
    seating_capacity INTEGER NOT NULL CHECK (seating_capacity > 0),
    row_position INTEGER NOT NULL CHECK (row_position >= 0),
    column_position INTEGER NOT NULL CHECK (column_position >= 0),
    status VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_restaurant_tables_status
    ON restaurant_tables(status);

ALTER TABLE orders
    ADD COLUMN table_id BIGINT,
    ADD COLUMN party_size INTEGER;

UPDATE orders
SET party_size = 1
WHERE party_size IS NULL;

ALTER TABLE orders
    ALTER COLUMN party_size SET NOT NULL,
    ALTER COLUMN party_size SET DEFAULT 1,
    ADD CONSTRAINT chk_orders_party_size
        CHECK (party_size > 0);

ALTER TABLE orders
    DROP COLUMN table_number;

INSERT INTO restaurant_tables (
    table_number,
    seating_capacity,
    row_position,
    column_position,
    status
)
VALUES ('T-01', 4, 0, 0, 'AVAILABLE')
ON CONFLICT (table_number) DO NOTHING;

UPDATE orders
SET table_id = (
    SELECT id
    FROM restaurant_tables
    WHERE table_number = 'T-01'
)
WHERE table_id IS NULL;

ALTER TABLE orders
    ALTER COLUMN table_id SET NOT NULL,
    ADD CONSTRAINT fk_orders_table
        FOREIGN KEY (table_id)
        REFERENCES restaurant_tables(id);
