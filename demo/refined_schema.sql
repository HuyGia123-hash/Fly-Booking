CREATE DATABASE IF NOT EXISTS quan_ly_chuyen_bay 
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE quan_ly_chuyen_bay;

-- ========================
-- 1. ROLES
-- ========================
CREATE TABLE roles (
    role_id INT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL UNIQUE
);

INSERT INTO roles (role_name) VALUES ('ADMIN'), ('PASSENGER'), ('STAFF');

-- ========================
-- 2. USERS (Đã thêm dữ liệu)
-- ========================
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20),
    role_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE SET NULL
);

INSERT INTO users (username, password, full_name, email, phone, role_id) VALUES
('admin', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.TVuHOn2', 'System Admin', 'admin@gmail.com', '0900000001', 1),
('user1', '$2a$10$ByIrvpgyn6H7L7S9vTNxou.By.99UId.HODHiaApx0QvV.rZ9vE.y', 'Nguyen Van A', 'user1@gmail.com', '0900000002', 2),
('user2', '$2a$10$u/KqM9J2rI5k5bL8S3eP6eGqJ1I6U6y9A8A8A8A8A8A8A8A8A8A8A', 'Tran Thi B', 'user2@gmail.com', '0900000003', 2),
('user3', '$2a$10$u/KqM9J2rI5k5bL8S3eP6eGqJ1I6U6y9A8A8A8A8A8A8A8A8A8A8A', 'Le Van C', 'user3@gmail.com', '0900000004', 2),
('user4', '$2a$10$u/KqM9J2rI5k5bL8S3eP6eGqJ1I6U6y9A8A8A8A8A8A8A8A8A8A8A', 'Pham Thi D', 'user4@gmail.com', '0900000005', 2),
('user5', '$2a$10$u/KqM9J2rI5k5bL8S3eP6eGqJ1I6U6y9A8A8A8A8A8A8A8A8A8A8A', 'Hoang Van E', 'user5@gmail.com', '0900000006', 2),
('user6', '$2a$10$u/KqM9J2rI5k5bL8S3eP6eGqJ1I6U6y9A8A8A8A8A8A8A8A8A8A8A', 'Alice Johnson', 'alice@gmail.com', '0900000007', 2),
('user7', '$2a$10$u/KqM9J2rI5k5bL8S3eP6eGqJ1I6U6y9A8A8A8A8A8A8A8A8A8A8A', 'David Kim', 'david@gmail.com', '0900000008', 2),
('staff1', '$2a$10$u/KqM9J2rI5k5bL8S3eP6eGqJ1I6U6y9A8A8A8A8A8A8A8A8A8A8A', 'Nguyen Van Staff', 'staff1@gmail.com', '0900000009', 3),
('user8', '$2a$10$u/KqM9J2rI5k5bL8S3eP6eGqJ1I6U6y9A8A8A8A8A8A8A8A8A8A8A', 'Elena Rodriguez', 'elena@gmail.com', '0900000010', 2);

-- ========================
-- 3. AIRPORTS (Đã thêm sân bay quốc tế)
-- ========================
CREATE TABLE airports (
    airport_code VARCHAR(10) PRIMARY KEY,
    airport_name VARCHAR(100) NOT NULL,
    city VARCHAR(50) NOT NULL,
    country VARCHAR(50) DEFAULT 'Vietnam'
);

INSERT INTO airports VALUES
('SGN', 'Tan Son Nhat', 'Ho Chi Minh', 'Vietnam'),
('HAN', 'Noi Bai', 'Ha Noi', 'Vietnam'),
('DAD', 'Da Nang', 'Da Nang', 'Vietnam'),
('CXR', 'Cam Ranh', 'Nha Trang', 'Vietnam'),
('PQC', 'Phu Quoc', 'Phu Quoc', 'Vietnam'),
('ICN', 'Incheon', 'Seoul', 'South Korea'),
('SIN', 'Changi', 'Singapore', 'Singapore'),
('BKK', 'Suvarnabhumi', 'Bangkok', 'Thailand'),
('NRT', 'Narita', 'Tokyo', 'Japan'),
('CDG', 'Charles de Gaulle', 'Paris', 'France');

-- ========================
-- 4. AIRPLANES (Đã thêm máy bay lớn)
-- ========================
CREATE TABLE airplanes (
    airplane_id INT PRIMARY KEY AUTO_INCREMENT,
    model VARCHAR(50) NOT NULL,
    total_seats INT NOT NULL,
    manufacturer VARCHAR(50)
);

INSERT INTO airplanes (model, total_seats, manufacturer) VALUES
('Airbus A321neo', 230, 'Airbus'),
('Boeing 737', 180, 'Boeing'),
('Boeing 787 Dreamliner', 300, 'Boeing'),
('Airbus A350-900', 350, 'Airbus'),
('Airbus A380', 500, 'Airbus');

-- ========================
-- 5. ROUTES (Đã thêm tuyến quốc tế)
-- ========================
CREATE TABLE routes (
    route_id INT PRIMARY KEY AUTO_INCREMENT,
    departure_airport_code VARCHAR(10),
    arrival_airport_code VARCHAR(10),
    estimated_duration TIME,
    distance_km INT,
    flight_type ENUM('Domestic', 'International'),
    FOREIGN KEY (departure_airport_code) REFERENCES airports(airport_code),
    FOREIGN KEY (arrival_airport_code) REFERENCES airports(airport_code)
);

INSERT INTO routes 
(departure_airport_code, arrival_airport_code, estimated_duration, distance_km, flight_type) VALUES
('SGN', 'HAN', '02:10:00', 1150, 'Domestic'),
('HAN', 'SGN', '02:15:00', 1150, 'Domestic'),
('SGN', 'DAD', '01:30:00', 600, 'Domestic'),
('SGN', 'PQC', '01:00:00', 300, 'Domestic'),
('SGN', 'ICN', '05:30:00', 3500, 'International'),
('SGN', 'SIN', '02:00:00', 1085, 'International'),
('HAN', 'BKK', '01:50:00', 990, 'International'),
('SGN', 'NRT', '05:45:00', 4300, 'International'),
('SGN', 'CDG', '13:00:00', 10100, 'International'),
('HAN', 'SIN', '03:15:00', 2200, 'International');

-- ========================
-- 6. FLIGHTS (Đã thêm chuyến bay mới)
-- ========================
CREATE TABLE flights (
    flight_id INT PRIMARY KEY AUTO_INCREMENT,
    flight_number VARCHAR(20) UNIQUE NOT NULL,
    route_id INT,
    airplane_id INT,
    departure_time DATETIME NOT NULL,
    arrival_time DATETIME NOT NULL,
    base_price DECIMAL(15, 2) NOT NULL,
    status ENUM('Scheduled', 'Delayed', 'Departed', 'Arrived', 'Cancelled') DEFAULT 'Scheduled',
    FOREIGN KEY (route_id) REFERENCES routes(route_id),
    FOREIGN KEY (airplane_id) REFERENCES airplanes(airplane_id)
);

INSERT INTO flights 
(flight_number, route_id, airplane_id, departure_time, arrival_time, base_price) VALUES
('VJ120', 1, 1, '2026-04-01 08:00:00', '2026-04-01 10:10:00', 1200000),
('VJ121', 2, 1, '2026-04-02 09:00:00', '2026-04-02 11:15:00', 1250000),
('VJ122', 3, 2, '2026-04-03 07:30:00', '2026-04-03 09:00:00', 900000),
('VJ123', 4, 1, '2026-04-04 10:00:00', '2026-04-04 11:00:00', 850000),
('VN862', 5, 3, '2026-04-05 23:00:00', '2026-04-06 04:30:00', 4500000),
('SQ650', 6, 1, '2026-05-10 09:00:00', '2026-05-10 12:00:00', 2800000),
('TG561', 7, 2, '2026-05-11 14:00:00', '2026-05-11 15:50:00', 1900000),
('VN302', 8, 4, '2026-05-12 00:10:00', '2026-05-12 07:45:00', 7500000),
('AF258', 9, 5, '2026-05-15 22:30:00', '2026-05-16 06:30:00', 16000000),
('VN661', 10, 4, '2026-05-16 10:30:00', '2026-05-16 14:45:00', 3200000);

-- ========================
-- 7. BOOKINGS (Trips)
-- ========================
CREATE TABLE bookings (
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(15, 2),
    status ENUM('Pending', 'Confirmed', 'Cancelled') DEFAULT 'Pending',
    payment_status ENUM('Unpaid', 'Paid') DEFAULT 'Unpaid',
    trip_type ENUM('One-Way', 'Round-Trip') DEFAULT 'One-Way',
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

INSERT INTO bookings (user_id, total_amount, status, payment_status, trip_type) VALUES
(2, 1500000, 'Confirmed', 'Paid', 'One-Way'),
(3, 900000, 'Pending', 'Unpaid', 'One-Way'),
(4, 5500000, 'Confirmed', 'Paid', 'Round-Trip'),
(5, 850000, 'Cancelled', 'Unpaid', 'One-Way'),
(6, 2800000, 'Confirmed', 'Paid', 'One-Way'),
(7, 7500000, 'Confirmed', 'Paid', 'One-Way'),
(8, 16000000, 'Pending', 'Unpaid', 'One-Way'),
(2, 3200000, 'Confirmed', 'Paid', 'One-Way'),
(3, 1900000, 'Confirmed', 'Paid', 'One-Way'),
(4, 4500000, 'Confirmed', 'Paid', 'One-Way');

-- ========================
-- 8. TICKETS
-- ========================
CREATE TABLE tickets (
    ticket_id INT PRIMARY KEY AUTO_INCREMENT,
    booking_id INT,
    flight_id INT,
    passenger_name VARCHAR(100) NOT NULL,
    passport_number VARCHAR(20),
    nationality VARCHAR(50),
    seat_number VARCHAR(10),
    seat_preference ENUM('Window', 'Aisle', 'Middle'),
    ticket_class ENUM('Eco', 'Deluxe', 'SkyBoss') DEFAULT 'Eco',
    extra_baggage INT DEFAULT 0,
    meal_service BOOLEAN DEFAULT FALSE,
    price DECIMAL(15,2),
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
    FOREIGN KEY (flight_id) REFERENCES flights(flight_id)
);

INSERT INTO tickets 
(booking_id, flight_id, passenger_name, passport_number, nationality, seat_number, seat_preference, extra_baggage, meal_service, price) VALUES
(1, 1, 'Nguyen Van A', 'P123456', 'Vietnam', '12A', 'Window', 20, TRUE, 1500000),
(2, 3, 'Tran Thi B', 'P654321', 'Vietnam', '10B', 'Aisle', 15, FALSE, 900000),
(3, 5, 'Le Van C', 'P987654', 'USA', '14C', 'Middle', 30, TRUE, 5500000),
(4, 4, 'Pham Thi D', 'P456789', 'France', '8A', 'Window', 0, FALSE, 850000),
(5, 6, 'Hoang Van E', 'B778899', 'Vietnam', '05C', 'Aisle', 20, TRUE, 2800000),
(6, 8, 'Alice Johnson', 'A112233', 'USA', '10F', 'Window', 30, TRUE, 7500000),
(7, 9, 'Elena Rodriguez', 'E556677', 'Spain', '02A', 'Window', 40, TRUE, 16000000),
(8, 10, 'Nguyen Van A', 'P123456', 'Vietnam', '15D', 'Aisle', 20, TRUE, 3200000),
(9, 7, 'David Kim', 'K990011', 'Korea', '08B', 'Middle', 15, FALSE, 1900000),
(10, 5, 'Le Van C', 'P987654', 'USA', '12A', 'Window', 30, TRUE, 4500000);

-- ========================
-- 9. SYSTEM LOGS
-- ========================
CREATE TABLE system_logs (
    log_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    action VARCHAR(255),
    details TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

INSERT INTO system_logs (user_id, action, details) VALUES
(1, 'LOGIN', 'Admin logged in'),
(2, 'BOOK_FLIGHT', 'Booked flight VJ120'),
(6, 'SEARCH_FLIGHT', 'Searched SGN to SIN'),
(7, 'PAYMENT', 'Payment success for Booking 6'),
(8, 'CANCEL_BOOKING', 'Cancelled booking ID 4'),
(1, 'UPDATE_FLIGHT', 'Updated status for VN862 to Arrived'),
(3, 'LOGIN', 'User3 logged in via Web'),
(5, 'BOOK_FLIGHT', 'Booked international flight AF258'),
(4, 'LOGIN', 'User4 logged in via Mobile'),
(1, 'SYSTEM_MAINTENANCE', 'Ran database backup');

-- Chèn thêm 30 chuyến bay mẫu từ ngày 26/03 đến cuối tháng 04/2026
INSERT INTO flights 
(flight_number, route_id, airplane_id, departure_time, arrival_time, base_price, status) VALUES
-- Tuyến nội địa (Domestic)
('VJ130', 1, 1, '2026-03-26 06:00:00', '2026-03-26 08:10:00', 1100000, 'Scheduled'),
('VJ131', 2, 2, '2026-03-26 13:00:00', '2026-03-26 15:15:00', 1150000, 'Scheduled'),
('VJ132', 3, 1, '2026-03-27 05:30:00', '2026-03-27 07:00:00', 850000, 'Scheduled'),
('VJ133', 4, 1, '2026-03-27 20:00:00', '2026-03-27 21:00:00', 950000, 'Scheduled'),
('VJ134', 1, 2, '2026-03-28 09:15:00', '2026-03-28 11:25:00', 1400000, 'Scheduled'),
('VJ135', 2, 1, '2026-03-28 16:45:00', '2026-03-28 19:00:00', 1300000, 'Scheduled'),

-- Tuyến quốc tế (International)
('VN863', 5, 3, '2026-03-29 22:30:00', '2026-03-30 04:00:00', 4800000, 'Scheduled'),
('SQ651', 6, 4, '2026-03-30 10:00:00', '2026-03-30 13:00:00', 2900000, 'Scheduled'),
('TG562', 7, 3, '2026-03-31 15:30:00', '2026-03-31 17:20:00', 2100000, 'Scheduled'),
('VN303', 8, 4, '2026-04-01 01:00:00', '2026-04-01 08:35:00', 7800000, 'Scheduled'),
('AF259', 9, 5, '2026-04-02 21:00:00', '2026-04-03 05:00:00', 17500000, 'Scheduled'),
('VN662', 10, 4, '2026-04-03 11:15:00', '2026-04-03 15:30:00', 3500000, 'Scheduled'),

-- Các chuyến bay trong tháng 04/2026
('VJ140', 1, 1, '2026-04-10 07:00:00', '2026-04-10 09:10:00', 1200000, 'Scheduled'),
('VJ141', 2, 2, '2026-04-10 14:00:00', '2026-04-10 16:15:00', 1250000, 'Scheduled'),
('VN870', 5, 3, '2026-04-12 23:00:00', '2026-04-13 04:30:00', 4500000, 'Scheduled'),
('SQ660', 6, 4, '2026-04-15 08:30:00', '2026-04-15 11:30:00', 3100000, 'Scheduled'),
('AF260', 9, 5, '2026-04-18 22:00:00', '2026-04-19 06:00:00', 16500000, 'Scheduled'),
('VN310', 8, 4, '2026-04-20 00:30:00', '2026-04-20 08:05:00', 7600000, 'Scheduled'),
('VJ150', 3, 1, '2026-04-22 06:15:00', '2026-04-22 07:45:00', 880000, 'Scheduled'),
('VJ151', 4, 1, '2026-04-22 19:30:00', '2026-04-22 20:30:00', 920000, 'Scheduled'),
('VN670', 10, 4, '2026-04-25 09:00:00', '2026-04-25 13:15:00', 3300000, 'Scheduled'),
('VJ160', 1, 2, '2026-04-28 08:00:00', '2026-04-28 10:10:00', 1500000, 'Scheduled'),
('VN880', 5, 3, '2026-04-29 23:30:00', '2026-04-30 05:00:00', 4900000, 'Scheduled'),
('SQ670', 6, 4, '2026-04-30 11:00:00', '2026-04-30 14:00:00', 3200000, 'Scheduled');

DELIMITER $$

CREATE PROCEDURE GenerateFlightData()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE day_offset INT DEFAULT 0;
    DECLARE base_date DATE DEFAULT '2026-03-26';
    
    -- Lặp qua từng ngày từ 26/03 đến 06/04 (12 ngày)
    WHILE day_offset < 12 DO
        SET i = 1;
        
        -- Mỗi ngày tạo 10 chuyến mỗi chiều
        WHILE i <= 10 DO
            -- Chiều 1: SGN -> HAN (route_id = 1)
            INSERT INTO flights (flight_number, route_id, airplane_id, departure_time, arrival_time, base_price, status)
            VALUES (
                CONCAT('VJ-SGN-', day_offset, '-', i), 
                1, 
                (i % 5) + 1,
                -- Điểm khởi hành: base_date + day_offset + (6+i) giờ
                DATE_ADD(DATE_ADD(base_date, INTERVAL day_offset DAY), INTERVAL (6 + i) HOUR), 
                -- Điểm hạ cánh: Khởi hành + 2 giờ 10 phút
                DATE_ADD(DATE_ADD(DATE_ADD(base_date, INTERVAL day_offset DAY), INTERVAL (6 + i) HOUR), INTERVAL '02:10' HOUR_MINUTE),
                1200000 + (i * 50000), 
                'Scheduled'
            );

            -- Chiều 2: HAN -> SGN (route_id = 2)
            INSERT INTO flights (flight_number, route_id, airplane_id, departure_time, arrival_time, base_price, status)
            VALUES (
                CONCAT('VN-HAN-', day_offset, '-', i), 
                2, 
                ((i + 2) % 5) + 1,
                -- Điểm khởi hành: Cách chuyến kia 30 phút
                DATE_ADD(DATE_ADD(DATE_ADD(base_date, INTERVAL day_offset DAY), INTERVAL (6 + i) HOUR), INTERVAL 30 MINUTE),
                -- Điểm hạ cánh: Khởi hành + 2 giờ 15 phút
                DATE_ADD(DATE_ADD(DATE_ADD(base_date, INTERVAL day_offset DAY), INTERVAL (6 + i) HOUR), INTERVAL '02:45' HOUR_MINUTE),
                1250000 + (i * 30000), 
                'Scheduled'
            );
            
            SET i = i + 1;
        END WHILE;
        
        SET day_offset = day_offset + 1;
    END WHILE;
END$$

DELIMITER ;

-- Gọi Procedure để thực thi
CALL GenerateFlightData();

-- Xóa Procedure
DROP PROCEDURE IF EXISTS GenerateFlightData;

-- ==========================================
-- 10. BAGGAGE OPTIONS (Các gói hành lý ký gửi)
-- ==========================================
CREATE TABLE baggage_options (
    baggage_id INT PRIMARY KEY AUTO_INCREMENT,
    weight_kg INT NOT NULL UNIQUE,
    price DECIMAL(15, 2) NOT NULL,
    description VARCHAR(255)
);

INSERT INTO baggage_options (weight_kg, price, description) VALUES
(15, 180000, 'Gói hành lý ký gửi 15kg'),
(20, 250000, 'Gói hành lý ký gửi 20kg'),
(25, 320000, 'Gói hành lý ký gửi 25kg'),
(30, 400000, 'Gói hành lý ký gửi 30kg'),
(40, 600000, 'Gói hành lý ký gửi 40kg');

-- ==========================================
-- 11. MEAL OPTIONS (Thực đơn suất ăn)
-- ==========================================
CREATE TABLE meal_options (
    meal_id INT PRIMARY KEY AUTO_INCREMENT,
    meal_name VARCHAR(100) NOT NULL,
    category ENUM('Asian', 'Western', 'Vegetarian', 'Kid'),
    price DECIMAL(15, 2) NOT NULL,
    description TEXT
);

INSERT INTO meal_options (meal_name, category, price, description) VALUES
('Cơm gà Hội An', 'Asian', 85000, 'Cơm ta kèm gà xé, rau thơm và nước mắm đặc trưng'),
('Mì Ý sốt bò bằm', 'Western', 95000, 'Mì Spaghetti kèm sốt Bolognese và phô mai'),
('Miến xào rau củ', 'Vegetarian', 75000, 'Miến dong xào cùng nấm và rau củ tươi'),
('Bánh mì kẹp thịt xông khói', 'Western', 65000, 'Bánh mì sandwich kèm trứng và thịt xông khói'),
('Cơm thịt kho trứng', 'Asian', 85000, 'Món ăn truyền thống Việt Nam phục vụ nóng'),
('Suất ăn trẻ em (Pasta & Xúc xích)', 'Kid', 70000, 'Khẩu phần nhỏ, trang trí bắt mắt cho bé');
