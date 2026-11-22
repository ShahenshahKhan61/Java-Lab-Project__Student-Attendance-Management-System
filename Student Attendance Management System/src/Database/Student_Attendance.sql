CREATE DATABASE student_attendance;
USE student_attendance;

CREATE TABLE attendance (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Not Marked',
    attendance_date DATE NOT NULL
);

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);


// Insert
INSERT INTO attendance(name, status, attendance_date) VALUES
('Raja', 'Present', CURDATE()),
('Rahim', 'Absent', CURDATE()),
('Grandson', 'Late', CURDATE());

// Insert default users
INSERT INTO users (username, password)
VALUES ('admin', 'admin123');

// Login Query
SELECT * FROM users
WHERE username = 'admin'
  AND password = 'admin123';

// Track Last Login
ALTER TABLE users
ADD COLUMN last_login DATETIME NULL;

-- On login
UPDATE users
SET last_login = NOW()
WHERE username = 'admin';


CREATE INDEX idx_name ON attendance(name);
CREATE INDEX idx_status_date ON attendance(status, attendance_date);

// Update
UPDATE attendance
SET status = 'present'
WHERE name = 'Grandson';

UPDATE attendance
SET status = 'Absent'
WHERE id = 2;

// Delete
DELETE FROM attendance WHERE id = 3;
DELETE FROM attendance WHERE name = 'gg';

-- Renumber all IDs sequentially
UPDATE attendance SET id = (@count := @count + 1) ORDER BY id;

// Create CSV file
SELECT 'name' AS name, 'status' AS status, 'attendance_date' AS attendance_date, 0 AS sort_order
UNION ALL
SELECT name, status, attendance_date, 1
FROM attendance
ORDER BY sort_order, name
INTO OUTFILE 'E:\MySQL\Creation.csv'
FIELDS TERMINATED BY ','
ENCLOSED BY '"'
LINES TERMINATED BY '\n';


SET @count = 0;
ALTER TABLE attendance AUTO_INCREMENT = 1;

select * from attendance

select * from users