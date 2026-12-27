ALTER TABLE reservations
    DROP FOREIGN KEY fk_reservation_created_by,
    DROP FOREIGN KEY fk_reservation_updated_by,
    DROP COLUMN created_by,
    DROP COLUMN updated_by;