-- ERASM Database Creation Script (MySQL 8+)
-- Matches the JPA entity model 1:1 (Hibernate can also auto-create this via ddl-auto,
-- but a versioned script is required for the "SQL Script" deliverable).

CREATE DATABASE IF NOT EXISTS erasm_db;
USE erasm_db;

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    role_id BIGINT NOT NULL,
    created_by VARCHAR(100),
    modified_by VARCHAR(100),
    created_date DATETIME,
    modified_date DATETIME,
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    department VARCHAR(50),
    designation VARCHAR(50),
    user_id BIGINT NOT NULL UNIQUE,
    created_by VARCHAR(100),
    modified_by VARCHAR(100),
    created_date DATETIME,
    modified_date DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    created_by VARCHAR(100),
    modified_by VARCHAR(100),
    created_date DATETIME,
    modified_date DATETIME
);

CREATE TABLE employee_skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    level VARCHAR(20) NOT NULL,
    years_of_experience DOUBLE,
    created_by VARCHAR(100),
    modified_by VARCHAR(100),
    created_date DATETIME,
    modified_date DATETIME,
    UNIQUE KEY uq_employee_skill (employee_id, skill_id),
    FOREIGN KEY (employee_id) REFERENCES employees(id),
    FOREIGN KEY (skill_id) REFERENCES skills(id)
);

CREATE TABLE certifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    issued_by VARCHAR(150),
    issued_date DATE,
    created_by VARCHAR(100),
    modified_by VARCHAR(100),
    created_date DATETIME,
    modified_date DATETIME,
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE projects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_name VARCHAR(150) NOT NULL,
    client_name VARCHAR(150) NOT NULL,
    start_date DATE,
    end_date DATE,
    technology_stack VARCHAR(255),
    budget DECIMAL(15,2),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_by VARCHAR(100),
    modified_by VARCHAR(100),
    created_date DATETIME,
    modified_date DATETIME
);

CREATE TABLE resource_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    required_count INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_by VARCHAR(100),
    modified_by VARCHAR(100),
    created_date DATETIME,
    modified_date DATETIME,
    FOREIGN KEY (project_id) REFERENCES projects(id),
    FOREIGN KEY (skill_id) REFERENCES skills(id)
);

CREATE TABLE allocations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    project_id BIGINT NOT NULL,
    allocation_percentage INT NOT NULL,
    start_date DATE,
    end_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_by VARCHAR(100),
    modified_by VARCHAR(100),
    created_date DATETIME,
    modified_date DATETIME,
    FOREIGN KEY (employee_id) REFERENCES employees(id),
    FOREIGN KEY (project_id) REFERENCES projects(id)
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id BIGINT,
    performed_by VARCHAR(100) NOT NULL,
    performed_at DATETIME NOT NULL,
    details VARCHAR(500)
);

-- Seed roles
INSERT INTO roles (name) VALUES
    ('ADMIN'), ('DELIVERY_MANAGER'), ('RESOURCE_MANAGER'), ('EMPLOYEE'), ('AUDITOR');

-- Seed a few common skills
INSERT INTO skills (name) VALUES
    ('Java'), ('Spring Boot'), ('React'), ('Angular'), ('AWS'), ('Azure');

-- NOTE: when running locally against H2 (the default profile), this file is NOT
-- auto-executed - only src/main/resources/data.sql is. This schema.sql is kept
-- here as the reference DDL for when you point the app at real MySQL.
