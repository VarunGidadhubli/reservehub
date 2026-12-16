
-- Remove the existing uniqueness constraint
ALTER TABLE rooms
    DROP INDEX uk_room_org_name;

-- Add location-specific room name uniqueness
ALTER TABLE rooms
    ADD CONSTRAINT uk_room_org_location_name
        UNIQUE (organization_id, organization_location_id, name);