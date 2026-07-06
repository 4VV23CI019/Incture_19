-- Auto-run by Spring Boot on startup (must live directly in src/main/resources).
-- Seeds roles + starter skills. Uses IF NOT EXISTS-style guards via a MERGE-like
-- pattern for H2; safe to re-run since ddl-auto=update recreates schema fresh
-- each time the app starts against the in-memory DB.

INSERT INTO roles (name) SELECT * FROM (SELECT 'ADMIN') AS tmp WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ADMIN');
INSERT INTO roles (name) SELECT * FROM (SELECT 'DELIVERY_MANAGER') AS tmp WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'DELIVERY_MANAGER');
INSERT INTO roles (name) SELECT * FROM (SELECT 'RESOURCE_MANAGER') AS tmp WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'RESOURCE_MANAGER');
INSERT INTO roles (name) SELECT * FROM (SELECT 'EMPLOYEE') AS tmp WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'EMPLOYEE');
INSERT INTO roles (name) SELECT * FROM (SELECT 'AUDITOR') AS tmp WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'AUDITOR');

INSERT INTO skills (name) SELECT * FROM (SELECT 'Java') AS tmp WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Java');
INSERT INTO skills (name) SELECT * FROM (SELECT 'Spring Boot') AS tmp WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Spring Boot');
INSERT INTO skills (name) SELECT * FROM (SELECT 'React') AS tmp WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'React');
INSERT INTO skills (name) SELECT * FROM (SELECT 'Angular') AS tmp WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Angular');
INSERT INTO skills (name) SELECT * FROM (SELECT 'AWS') AS tmp WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'AWS');
INSERT INTO skills (name) SELECT * FROM (SELECT 'Azure') AS tmp WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Azure');
