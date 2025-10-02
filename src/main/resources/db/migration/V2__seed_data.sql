-- Insert sample users with encrypted passwords
-- Password for all users is: password123
-- BCrypt hash generated for: password123
INSERT INTO users (username, password, enabled) VALUES
('admin', '$2b$10$dE3zxxDFM9WQssnQYN2T0ut/MaiGxjkZhOcTZUCVWrwFRnvUz72o.', true),
('analyst', '$2b$10$dE3zxxDFM9WQssnQYN2T0ut/MaiGxjkZhOcTZUCVWrwFRnvUz72o.', true),
('viewer', '$2b$10$dE3zxxDFM9WQssnQYN2T0ut/MaiGxjkZhOcTZUCVWrwFRnvUz72o.', true);

-- Insert user roles
INSERT INTO user_roles (user_id, role) VALUES
(1, 'ADMIN'),
(1, 'ANALYST'),
(1, 'VIEWER'),
(2, 'ANALYST'),
(2, 'VIEWER'),
(3, 'VIEWER');

-- Insert sample CTL (Cellular Telecommunications License)
INSERT INTO licenses (
    license_type,
    company_name,
    issue_date,
    gps_coordinates,
    email,
    application_fee,
    license_fee,
    validity_period_years,
    annual_frequency_fee,
    annual_contribution
) VALUES (
    'CTL',
    'TelecomGlobal Inc.',
    '2020-01-15',
    '40.7128,-74.0060',
    'licensing@telecomglobal.com',
    800.00,
    100000000.00,
    15,
    0.00,
    3000.00
);

-- Insert sample PRSL (Public Radio Station License)
INSERT INTO licenses (
    license_type,
    company_name,
    issue_date,
    gps_coordinates,
    email,
    application_fee,
    license_fee,
    validity_period_years,
    annual_frequency_fee,
    annual_contribution
) VALUES (
    'PRSL',
    'Radio Waves FM',
    '2022-06-10',
    '34.0522,-118.2437',
    'info@radiowavesfm.com',
    350.00,
    2000000.00,
    10,
    2000.00,
    0.00
);

-- Insert additional sample licenses for testing
INSERT INTO licenses (
    license_type,
    company_name,
    issue_date,
    gps_coordinates,
    email,
    application_fee,
    license_fee,
    validity_period_years,
    annual_frequency_fee,
    annual_contribution
) VALUES
(
    'CTL',
    'MobileConnect Corp',
    '2018-03-22',
    '51.5074,-0.1278',
    'compliance@mobileconnect.com',
    800.00,
    100000000.00,
    15,
    0.00,
    3000.00
),
(
    'PRSL',
    'City Sound Broadcasting',
    '2021-09-05',
    '48.8566,2.3522',
    'legal@citysound.com',
    350.00,
    2000000.00,
    5,
    2000.00,
    0.00
),
(
    'CTL',
    'NextGen Wireless Ltd',
    '2023-11-18',
    '35.6762,139.6503',
    'licensing@nextgenwireless.jp',
    800.00,
    100000000.00,
    15,
    0.00,
    3000.00
);
