CREATE TABLE courts (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    surface VARCHAR(30) NOT NULL,
    indoor BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE bookings (
    id UUID PRIMARY KEY,
    court_id UUID NOT NULL REFERENCES courts(id),
    member_name VARCHAR(120) NOT NULL,
    date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status VARCHAR(20) NOT NULL
);

-- Prevents double-booking at the database level (race-condition safe).
-- Only one CONFIRMED booking is allowed per court/date/start_time.
CREATE UNIQUE INDEX uk_booking_confirmed_slot
    ON bookings (court_id, date, start_time)
    WHERE status = 'CONFIRMED';

CREATE INDEX idx_bookings_date_status ON bookings(date, status);
CREATE INDEX idx_bookings_court_date ON bookings(court_id, date);

-- Seed data for local development
INSERT INTO courts (id, name, surface, indoor, active) VALUES
    ('11111111-1111-1111-1111-111111111111', 'Court 1', 'CLAY', FALSE, TRUE),
    ('22222222-2222-2222-2222-222222222222', 'Court 2', 'CLAY', FALSE, TRUE),
    ('33333333-3333-3333-3333-333333333333', 'Center Court', 'HARD', FALSE, TRUE),
    ('44444444-4444-4444-4444-444444444444', 'Indoor Court', 'CARPET', TRUE, TRUE);
