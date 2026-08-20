-- Cosmic Story runtime balance overlay for official Cosmic v1.1.3.
-- Apply only to the canonical cosmic database after the official Liquibase schema.
-- 4031865 = 100 NX, 4031866 = 250 NX.
UPDATE drop_data_global
SET chance = CASE itemid
    WHEN 4031865 THEN 50000
    WHEN 4031866 THEN 10000
    ELSE chance
END
WHERE continent = -1 AND itemid IN (4031865, 4031866);

INSERT INTO drop_data (dropperid, itemid, minimum_quantity, maximum_quantity, questid, chance)
VALUES
    (8500001, 4031866, 20, 20, 0, 1000000),
    (8510000, 4031866, 20, 20, 0, 1000000),
    (8800000, 4031866, 20, 20, 0, 1000000),
    (8810018, 4031866, 20, 20, 0, 1000000),
    (8820001, 4031866, 20, 20, 0, 1000000);
