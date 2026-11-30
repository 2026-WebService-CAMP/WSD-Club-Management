CREATE TABLE IF NOT EXISTS camp_members (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    student_number VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    department VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone_number VARCHAR(255),
    CONSTRAINT uk_camp_member_student_number UNIQUE (student_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS camp_activities (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    activity_date DATE,
    location VARCHAR(255),
    report_content VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS camp_attendances (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    activity_id BIGINT NOT NULL,
    status VARCHAR(255) NOT NULL,
    CONSTRAINT uk_camp_attendance_member_activity UNIQUE (member_id, activity_id),
    CONSTRAINT fk_camp_attendance_member FOREIGN KEY (member_id) REFERENCES camp_members(id),
    CONSTRAINT fk_camp_attendance_activity FOREIGN KEY (activity_id) REFERENCES camp_activities(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS camp_attachments (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    stored_filename VARCHAR(255) NOT NULL,
    file_path VARCHAR(255) NOT NULL,
    file_size VARCHAR(255) NOT NULL,
    CONSTRAINT uk_camp_attachment_stored_filename UNIQUE (stored_filename),
    CONSTRAINT fk_camp_attachment_activity FOREIGN KEY (activity_id) REFERENCES camp_activities(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
