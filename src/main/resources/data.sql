-- Sample data for AttendMind application
-- This file will be executed on application startup

-- Clean up existing data to avoid conflicts
DELETE FROM attendance_records;

DELETE FROM students;

DELETE FROM users;

-- Insert sample users
INSERT INTO
    users (id, username, password, role)
VALUES (
        1,
        'john.doe',
        '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM0sUOeGS5.jbwtLQ6l.',
        'STUDENT'
    ),
    (
        2,
        'jane.smith',
        '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM0sUOeGS5.jbwtLQ6l.',
        'STUDENT'
    ),
    (
        3,
        'mike.johnson',
        '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM0sUOeGS5.jbwtLQ6l.',
        'STUDENT'
    ),
    (
        4,
        'sarah.wilson',
        '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM0sUOeGS5.jbwtLQ6l.',
        'STUDENT'
    ),
    (
        5,
        'admin',
        '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM0sUOeGS5.jbwtLQ6l.',
        'ADMIN'
    );

-- Insert sample students
INSERT INTO
    students (
        id,
        name,
        roll_number,
        department,
        semester,
        user_id
    )
VALUES (
        1,
        'John Doe',
        'CS2021001',
        'Computer Science',
        6,
        1
    ),
    (
        2,
        'Jane Smith',
        'CS2021002',
        'Computer Science',
        6,
        2
    ),
    (
        3,
        'Mike Johnson',
        'IT2021001',
        'Information Technology',
        4,
        3
    ),
    (
        4,
        'Sarah Wilson',
        'EC2021001',
        'Electronics',
        4,
        4
    );

-- Insert sample attendance records
INSERT INTO
    attendance_records (
        id,
        student_id,
        date,
        status,
        marked_at
    )
VALUES (
        1,
        1,
        '2024-12-01',
        'PRESENT',
        '2024-12-01 09:00:00'
    ),
    (
        2,
        1,
        '2024-12-02',
        'PRESENT',
        '2024-12-02 09:15:00'
    ),
    (
        3,
        1,
        '2024-12-03',
        'ABSENT',
        '2024-12-03 09:30:00'
    ),
    (
        4,
        1,
        '2024-12-04',
        'PRESENT',
        '2024-12-04 09:05:00'
    ),
    (
        5,
        1,
        '2024-12-05',
        'PRESENT',
        '2024-12-05 09:10:00'
    ),
    (
        6,
        2,
        '2024-12-01',
        'PRESENT',
        '2024-12-01 09:02:00'
    ),
    (
        7,
        2,
        '2024-12-02',
        'ABSENT',
        '2024-12-02 09:45:00'
    ),
    (
        8,
        2,
        '2024-12-03',
        'PRESENT',
        '2024-12-03 09:08:00'
    ),
    (
        9,
        2,
        '2024-12-04',
        'PRESENT',
        '2024-12-04 09:12:00'
    ),
    (
        10,
        2,
        '2024-12-05',
        'ABSENT',
        '2024-12-05 09:50:00'
    ),
    (
        11,
        3,
        '2024-12-01',
        'PRESENT',
        '2024-12-01 09:03:00'
    ),
    (
        12,
        3,
        '2024-12-02',
        'PRESENT',
        '2024-12-02 09:07:00'
    ),
    (
        13,
        3,
        '2024-12-03',
        'PRESENT',
        '2024-12-03 09:11:00'
    ),
    (
        14,
        3,
        '2024-12-04',
        'ABSENT',
        '2024-12-04 09:40:00'
    ),
    (
        15,
        3,
        '2024-12-05',
        'PRESENT',
        '2024-12-05 09:06:00'
    ),
    (
        16,
        4,
        '2024-12-01',
        'ABSENT',
        '2024-12-01 09:35:00'
    ),
    (
        17,
        4,
        '2024-12-02',
        'PRESENT',
        '2024-12-02 09:04:00'
    ),
    (
        18,
        4,
        '2024-12-03',
        'PRESENT',
        '2024-12-03 09:09:00'
    ),
    (
        19,
        4,
        '2024-12-04',
        'PRESENT',
        '2024-12-04 09:13:00'
    ),
    (
        20,
        4,
        '2024-12-05',
        'PRESENT',
        '2024-12-05 09:07:00'
    );