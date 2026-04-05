CREATE DATABASE IF NOT EXISTS nextbus;
USE nextbus;

-- USERS
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(50) NOT NULL,
    role VARCHAR(10) NOT NULL
);

-- BUSES (with total_seats)
CREATE TABLE buses (
    id INT PRIMARY KEY AUTO_INCREMENT,
    bus_number VARCHAR(20) UNIQUE NOT NULL,
    source VARCHAR(50),
    destination VARCHAR(50),
    route VARCHAR(100),
    timing VARCHAR(50),
    total_seats INT DEFAULT 40
);

-- BOOKINGS (each seat = one row)
CREATE TABLE bookings (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50),
    bus_number VARCHAR(20),
    seat_number INT,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample Data
INSERT INTO buses VALUES (2, '377', 'kakinad', 'vizag', 'Tuni', '9:00AM', 40);
INSERT INTO buses VALUES (3, '229', 'Surampalem', 'vijayawada', 'rajamundry', '10:30AM', 40);
INSERT INTO buses VALUES (12, '145', 'vijayawada', 'hyderabad', 'guntur', '6:30AM', 40);
INSERT INTO buses VALUES (13, '512', 'vizag', 'kakinada', 'anakapalle', '8:15AM', 40);
INSERT INTO buses VALUES (14, '678', 'guntur', 'tirupati', 'nellore', '7:45AM', 40);
INSERT INTO buses VALUES (15, '234', 'rajahmundry', 'vizag', 'tuni', '11:00AM', 40);
INSERT INTO buses VALUES (16, '890', 'hyderabad', 'vijayawada', 'suryapet', '5:30AM', 40);
INSERT INTO buses VALUES (17, '321', 'tirupati', 'chennai', 'nellore', '9:45AM', 40);
INSERT INTO buses VALUES (18, '456', 'kakinada', 'rajahmundry', 'samalkot', '2:00PM', 40);
INSERT INTO buses VALUES (19, '777', 'vizag', 'hyderabad', 'vijayawada', '4:15PM', 40);
