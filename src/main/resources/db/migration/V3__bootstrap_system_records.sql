
-- Preserve existing SQL mode
SET @prev_sql_mode := @@SESSION.sql_mode;

-- Allow explicit AUTO_INCREMENT ID = 0
SET SESSION sql_mode = IF(
    FIND_IN_SET('NO_AUTO_VALUE_ON_ZERO', @@SESSION.sql_mode),
    @@SESSION.sql_mode,
    CONCAT_WS(',', @@SESSION.sql_mode, 'NO_AUTO_VALUE_ON_ZERO')
);

-- Temporarily disable FK checks for circular bootstrap records
SET FOREIGN_KEY_CHECKS = 0;

-- Create SYSTEM organization
INSERT INTO organization
    (id, name, email, is_active, created_by, updated_by)
VALUES
    (0, 'System', 'system@internal.local', TRUE, 0, 0);

-- Create SYSTEM user
INSERT INTO users
    (id, name, email, password, organization_id, role,
     is_active, created_by, updated_by)
VALUES
    (0, 'System User',
     'system-user@internal.local',
     '!disabled-system-account',
     0, 'SYSTEM', FALSE, 0, 0);

-- Re-enable FK checks
SET FOREIGN_KEY_CHECKS = 1;

-- Restore original SQL mode
SET SESSION sql_mode = @prev_sql_mode;