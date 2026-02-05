-- MySQL database initialization script

-- Admin table
CREATE TABLE IF NOT EXISTS admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    role VARCHAR(20) DEFAULT 'ADMIN',
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Building table
CREATE TABLE IF NOT EXISTS building (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    building_name VARCHAR(50) NOT NULL UNIQUE,
    building_type VARCHAR(20) DEFAULT 'MALE',
    total_floors INT NOT NULL,
    total_rooms INT NOT NULL,
    description TEXT,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Room table
CREATE TABLE IF NOT EXISTS room (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    building_id BIGINT NOT NULL,
    room_number VARCHAR(20) NOT NULL,
    floor INT NOT NULL,
    room_type VARCHAR(20) DEFAULT 'STANDARD',
    capacity INT NOT NULL,
    current_occupancy INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    description TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (building_id) REFERENCES building(id) ON DELETE CASCADE,
    UNIQUE KEY uk_building_room (building_id, room_number)
);

-- Student table
CREATE TABLE IF NOT EXISTS student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    gender VARCHAR(10) DEFAULT 'MALE',
    phone VARCHAR(20),
    email VARCHAR(100),
    class_name VARCHAR(100),
    major VARCHAR(100),
    room_id BIGINT,
    check_in_date DATE,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES room(id) ON DELETE SET NULL
);

-- Repair table
CREATE TABLE IF NOT EXISTS repair (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    repair_type VARCHAR(50),
    status VARCHAR(20) DEFAULT 'PENDING',
    priority VARCHAR(10) DEFAULT 'MEDIUM',
    reported_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    processed_time DATETIME,
    processor_id BIGINT,
    process_notes TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES student(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES room(id) ON DELETE CASCADE,
    FOREIGN KEY (processor_id) REFERENCES admin(id) ON DELETE SET NULL
);



-- Insert initial admin data
INSERT IGNORE INTO admin (username, password, real_name, phone, email, role) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTV2Ui.', 'System Admin', '13800138000', 'admin@dormitory.com', 'SUPER_ADMIN');

-- Insert sample building data
INSERT IGNORE INTO building (building_name, building_type, total_floors, total_rooms, description) VALUES 
('Building 1', 'MALE', 6, 120, 'Male dormitory building'),
('Building 2', 'FEMALE', 6, 120, 'Female dormitory building'),
('Building 3', 'MALE', 8, 160, 'New male dormitory building');

-- Insert sample room data
INSERT IGNORE INTO room (building_id, room_number, floor, room_type, capacity, description) VALUES 
(1, '101', 1, 'STANDARD', 4, 'First floor standard room'),
(1, '102', 1, 'STANDARD', 4, 'First floor standard room'),
(2, '201', 2, 'DELUXE', 2, 'Second floor deluxe room'),
(2, '202', 2, 'STANDARD', 4, 'Second floor standard room');

-- Insert sample student data (password encrypted with BCrypt, default password is 123456)
INSERT IGNORE INTO student (student_id, name, password, gender, phone, email, class_name, major, room_id, check_in_date) VALUES 
('20210001', 'Zhang San', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTV2Ui.', 'MALE', '13800138001', 'zhangsan@example.com', 'Computer Science Class 1', 'Computer Science', 1, '2023-09-01'),
('20210002', 'Li Si', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTV2Ui.', 'MALE', '13800138002', 'lisi@example.com', 'Software Engineering Class 2', 'Software Engineering', 1, '2023-09-01'),
('20210003', 'Wang Wu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTV2Ui.', 'MALE', '13800138003', 'wangwu@example.com', 'Network Engineering Class 1', 'Network Engineering', 2, '2023-09-01'),
('20210004', 'Zhao Liu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTV2Ui.', 'FEMALE', '13800138004', 'zhaoliu@example.com', 'Information Security Class 2', 'Information Security', 3, '2023-09-01'),
('20210005', 'Qian Qi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTV2Ui.', 'FEMALE', '13800138005', 'qianqi@example.com', 'Artificial Intelligence Class 1', 'Artificial Intelligence', 4, '2023-09-01');