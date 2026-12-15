-- Run once in the lab database after the first application startup.
INSERT INTO skills (name, category)
VALUES ('Java', 'Language'), ('PostgreSQL', 'Database'), ('Spring Boot', 'Framework')
ON CONFLICT (name) DO NOTHING;

SELECT id, name FROM skills ORDER BY name;
