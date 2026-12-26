ALTER TABLE reservations
    ALTER COLUMN status SET DEFAULT 'PENDING';

ALTER TABLE reservations
    DROP CHECK chk_reservation_status;

ALTER TABLE reservations
    ADD CONSTRAINT chk_reservation_status
    CHECK (status IN (
        'PENDING',
        'CONFIRMED',
        'REJECTED',
        'EXPIRED',
        'CANCELLED'
    ));