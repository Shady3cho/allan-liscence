-- Create licenses table with single table inheritance
CREATE TABLE licenses (
    id BIGSERIAL PRIMARY KEY,
    license_type VARCHAR(10) NOT NULL,
    company_name VARCHAR(255) NOT NULL,
    issue_date DATE NOT NULL,
    gps_coordinates VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    application_fee DECIMAL(15, 2) NOT NULL,
    license_fee DECIMAL(15, 2) NOT NULL,
    validity_period_years INTEGER NOT NULL,
    annual_frequency_fee DECIMAL(15, 2),
    annual_contribution DECIMAL(15, 2)
);

-- Create users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

-- Create user_roles table
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role)
);

-- Create indexes for better query performance
CREATE INDEX idx_licenses_type ON licenses(license_type);
CREATE INDEX idx_licenses_company ON licenses(company_name);
CREATE INDEX idx_licenses_issue_date ON licenses(issue_date);
CREATE INDEX idx_users_username ON users(username);
