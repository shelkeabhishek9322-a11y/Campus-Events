-- ============================================================
-- Campus Event Planning System — Database Setup Script
-- MySQL 8.0+
-- Run this ONCE before starting the application.
-- ============================================================

-- 1. Create database (if not exists)
CREATE DATABASE IF NOT EXISTS campus_events
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE campus_events;

-- ============================================================
-- 2. TABLES
-- (Spring Boot / Hibernate will auto-create these via
--  spring.jpa.hibernate.ddl-auto=update, but running this
--  script gives you full control and seed data.)
-- ============================================================

-- Admin table
CREATE TABLE IF NOT EXISTS admin (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(50)  NOT NULL DEFAULT 'ROLE_ADMIN'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Events table
CREATE TABLE IF NOT EXISTS events (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(150) NOT NULL,
    description   TEXT         NOT NULL,
    date          DATE         NOT NULL,
    time          TIME         NOT NULL,
    venue         VARCHAR(200) NOT NULL,
    category      VARCHAR(50)  NOT NULL,
    max_attendees INT          NOT NULL,
    INDEX idx_event_date     (date),
    INDEX idx_event_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Registrations table
CREATE TABLE IF NOT EXISTS registrations (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id       BIGINT       NOT NULL,
    student_name   VARCHAR(100) NOT NULL,
    student_email  VARCHAR(150) NOT NULL,
    student_id     VARCHAR(20)  NOT NULL,
    registered_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_registration_event
        FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    CONSTRAINT uk_event_student
        UNIQUE (event_id, student_email),
    INDEX idx_reg_event (event_id),
    INDEX idx_reg_email (student_email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- 3. SEED DATA
-- ============================================================

-- Default admin user
-- Password = "admin123" (BCrypt-hashed, strength 12)
-- To generate a new hash: use BCryptPasswordEncoder.encode("yourpassword")
INSERT IGNORE INTO admin (username, password, role) VALUES
(
  'admin',
  '$2a$12$LJG1jREWjU8yDwpWKBXHIeoAPB.Lg62O60fL4q5mY7JJ6GIJWT2OO',
  'ROLE_ADMIN'
);

-- NOTE: The DataInitializer.java will also seed these events automatically
-- if the events table is empty. This SQL is provided for direct DB setup.
INSERT IGNORE INTO events (title, description, date, time, venue, category, max_attendees) VALUES
(
  'Annual Tech Symposium 2025',
  'Join us for a day of cutting-edge talks on AI, cloud computing, and cybersecurity. Industry leaders and faculty present the latest research and trends.',
  DATE_ADD(CURDATE(), INTERVAL 7 DAY),
  '09:00:00',
  'Engineering Auditorium, Block A',
  'TECH',
  300
),
(
  'Inter-College Basketball Championship',
  'Root for your college team in the annual inter-college basketball championship. Eight teams, two days of intense matches, and a grand finale.',
  DATE_ADD(CURDATE(), INTERVAL 14 DAY),
  '14:00:00',
  'Main Sports Complex, Court 1',
  'SPORTS',
  500
),
(
  'Career Fair — Spring Edition',
  'Meet 50+ top employers from tech, finance, and consulting. Bring your resume! On-the-spot interviews available for pre-registered students.',
  DATE_ADD(CURDATE(), INTERVAL 21 DAY),
  '10:00:00',
  'Student Activity Center',
  'CAREER',
  800
),
(
  'Cultural Fest: Harmony 2025',
  'Three days of music, dance, drama, and art celebrating the diverse cultures of our campus community. Open performances, competitions, and food stalls.',
  DATE_ADD(CURDATE(), INTERVAL 30 DAY),
  '17:00:00',
  'Open Air Amphitheatre',
  'CULTURAL',
  2000
),
(
  'Machine Learning Workshop',
  'A hands-on beginner-to-intermediate workshop on machine learning using Python and scikit-learn. Bring your laptop! Prerequisites: basic Python knowledge.',
  DATE_ADD(CURDATE(), INTERVAL 5 DAY),
  '10:00:00',
  'Computer Science Lab 3, Block B',
  'WORKSHOP',
  60
),
(
  'Research Colloquium: Climate & Sustainability',
  'Faculty and PhD scholars present their latest research on climate change, renewable energy, and sustainable campus initiatives. Q&A session follows.',
  DATE_ADD(CURDATE(), INTERVAL 10 DAY),
  '15:30:00',
  'Seminar Hall 2, Administration Block',
  'SEMINAR',
  150
),
(
  'Freshers Welcome Party',
  'Welcome our newest batch of students with a fun evening of games, performances, and food. All students welcome!',
  DATE_ADD(CURDATE(), INTERVAL 3 DAY),
  '18:00:00',
  'Student Lounge & Courtyard',
  'SOCIAL',
  400
),
(
  'Linear Algebra for Machine Learning',
  'An academic deep dive into the mathematical foundations behind ML models. Covers matrix operations, eigenvectors, and SVD with practical examples.',
  DATE_ADD(CURDATE(), INTERVAL 12 DAY),
  '11:00:00',
  'Lecture Hall 101, Mathematics Department',
  'ACADEMIC',
  100
);

-- Sample registrations (for testing the admin view)
-- Assumes the events inserted above got IDs 1-8 (adjust if needed)
INSERT IGNORE INTO registrations (event_id, student_name, student_email, student_id, registered_at) VALUES
(1, 'Arjun Mehta',    'arjun.mehta@uni.edu',   'STU20240001', NOW()),
(1, 'Priya Sharma',   'priya.s@uni.edu',        'STU20240002', NOW()),
(1, 'Rohan Verma',    'rohan.v@uni.edu',         'STU20240003', NOW()),
(2, 'Kavya Nair',     'kavya.n@uni.edu',         'STU20240004', NOW()),
(2, 'Siddharth Roy',  'sid.roy@uni.edu',          'STU20240005', NOW()),
(3, 'Neha Joshi',     'neha.j@uni.edu',           'STU20240006', NOW()),
(3, 'Amit Patel',     'amit.p@uni.edu',            'STU20240007', NOW()),
(5, 'Deepika Rao',    'deepika.r@uni.edu',        'STU20240008', NOW()),
(5, 'Vikram Singh',   'vikram.s@uni.edu',         'STU20240009', NOW()),
(7, 'Sneha Gupta',    'sneha.g@uni.edu',           'STU20240010', NOW());

-- ============================================================
-- 4. USEFUL QUERIES (for reference / debugging)
-- ============================================================

-- View all events with registration counts:
-- SELECT e.id, e.title, e.date, e.category, e.max_attendees,
--        COUNT(r.id) AS registered
-- FROM events e
-- LEFT JOIN registrations r ON r.event_id = e.id
-- GROUP BY e.id
-- ORDER BY e.date;

-- View upcoming events:
-- SELECT * FROM events WHERE date >= CURDATE() ORDER BY date;

-- View all registrations with event names:
-- SELECT r.id, r.student_name, r.student_email, r.student_id,
--        e.title AS event_title, r.registered_at
-- FROM registrations r
-- JOIN events e ON r.event_id = e.id
-- ORDER BY r.registered_at DESC;
