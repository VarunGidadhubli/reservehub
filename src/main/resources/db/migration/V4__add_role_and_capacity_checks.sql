
-- Restrict user roles
ALTER TABLE users
    ADD CONSTRAINT chk_user_role
        CHECK (role IN (
            'SYSTEM',
            'PLATFORM_ADMIN',
            'ORG_ADMIN',
            'EMPLOYEE'
        ));

-- Room capacity must be positive
ALTER TABLE rooms
    ADD CONSTRAINT chk_room_capacity_positive
        CHECK (capacity > 0);