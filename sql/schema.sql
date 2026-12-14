CREATE DATABASE IF NOT EXISTS campus_placement_system_v2;

USE campus_placement_system_v2;

-- 1. USERS

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    contact VARCHAR(20) NOT NULL,

    role ENUM(
        'STUDENT',
        'RECRUITER',
        'ADMIN'
    ) NOT NULL,

    account_status ENUM(
        'ACTIVE',
        'SUSPENDED'
    ) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
);


-- 2. STUDENTS

CREATE TABLE students (
    student_id INT PRIMARY KEY,
    branch VARCHAR(100) NOT NULL,
    semester INT NOT NULL,
    cgpa DECIMAL(4,2) NOT NULL,

    FOREIGN KEY (student_id)
        REFERENCES users(user_id),

    CHECK (semester BETWEEN 1 AND 12),
    CHECK (cgpa BETWEEN 0 AND 10)
);


-- 3. COMPANIES

CREATE TABLE companies (
    company_id INT PRIMARY KEY AUTO_INCREMENT,
    company_name VARCHAR(150) NOT NULL UNIQUE,
    industry VARCHAR(100) NOT NULL,
    website VARCHAR(255),
    description TEXT,
    location VARCHAR(150) NOT NULL,
    contact_email VARCHAR(150) NOT NULL,
    contact_number VARCHAR(20) NOT NULL,

    approval_status ENUM(
        'PENDING',
        'APPROVED',
        'REJECTED'
    ) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- 4. RECRUITERS

CREATE TABLE recruiters (
    recruiter_id INT PRIMARY KEY,
    designation VARCHAR(100) NOT NULL,
    company_id INT,

    approval_status ENUM(
        'PENDING',
        'APPROVED',
        'REJECTED'
    ) NOT NULL DEFAULT 'PENDING',

    FOREIGN KEY (recruiter_id)
        REFERENCES users(user_id),

    FOREIGN KEY (company_id)
        REFERENCES companies(company_id)
);


-- 5. RESUMES

CREATE TABLE resumes (
    resume_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL UNIQUE,
    resume_title VARCHAR(150) NOT NULL,
    professional_summary TEXT,
    linkedin_url VARCHAR(500),
    github_url VARCHAR(500),
    achievements TEXT,
    additional_education TEXT,
    certifications TEXT,
    experience TEXT,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (student_id)
        REFERENCES students(student_id)
);


-- 6. SKILLS

CREATE TABLE skills (
    skill_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    skill_name VARCHAR(100) NOT NULL,

    proficiency_level ENUM(
        'BEGINNER',
        'INTERMEDIATE',
        'ADVANCED',
        'EXPERT'
    ) NOT NULL,

    FOREIGN KEY (student_id)
        REFERENCES students(student_id),

    UNIQUE (student_id, skill_name)
);


-- 7. PROJECTS

CREATE TABLE projects (
    project_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    project_title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    technologies_used VARCHAR(500) NOT NULL,
    project_url VARCHAR(500),
    start_date DATE NOT NULL,
    end_date DATE,

    FOREIGN KEY (student_id)
        REFERENCES students(student_id),

    CHECK (
        end_date IS NULL
        OR end_date >= start_date
    )
);


-- 8. JOBS

CREATE TABLE jobs (
    job_id INT PRIMARY KEY AUTO_INCREMENT,
    company_id INT NOT NULL,
    recruiter_id INT NOT NULL,

    job_title VARCHAR(150) NOT NULL,
    job_description TEXT NOT NULL,
    location VARCHAR(150) NOT NULL,

    employment_type ENUM(
        'FULL_TIME',
        'PART_TIME',
        'INTERNSHIP',
        'CONTRACT'
    ) NOT NULL,

    required_skills TEXT,
    minimum_cgpa DECIMAL(4,2) NOT NULL,
    minimum_semester INT NOT NULL,
    maximum_semester INT NOT NULL,
    vacancies INT NOT NULL,

    minimum_salary DECIMAL(12,2) NOT NULL,
    maximum_salary DECIMAL(12,2) NOT NULL,

    application_deadline DATE NOT NULL,

    approval_status ENUM(
        'PENDING',
        'APPROVED',
        'REJECTED'
    ) NOT NULL DEFAULT 'PENDING',

    job_status ENUM(
        'OPEN',
        'CLOSED'
    ) NOT NULL DEFAULT 'OPEN',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (company_id)
        REFERENCES companies(company_id),

    FOREIGN KEY (recruiter_id)
        REFERENCES recruiters(recruiter_id),

    CHECK (minimum_cgpa BETWEEN 0 AND 10),

    CHECK (
        minimum_semester BETWEEN 1 AND 12
        AND maximum_semester BETWEEN minimum_semester AND 12
    ),

    CHECK (vacancies > 0),

    CHECK (
        minimum_salary >= 0
        AND maximum_salary >= minimum_salary
    )
);


-- 9. APPLICATIONS

CREATE TABLE applications (
    application_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    job_id INT NOT NULL,

    resume_snapshot TEXT NOT NULL,
    cover_letter TEXT,

    application_status ENUM(
        'APPLIED',
        'UNDER_REVIEW',
        'SHORTLISTED',
        'REJECTED',
        'SELECTED'
    ) NOT NULL DEFAULT 'APPLIED',

    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (student_id)
        REFERENCES students(student_id),

    FOREIGN KEY (job_id)
        REFERENCES jobs(job_id),

    UNIQUE (student_id, job_id)
);


-- INDEXES

CREATE INDEX idx_users_role
    ON users(role);

CREATE INDEX idx_students_branch
    ON students(branch);

CREATE INDEX idx_companies_approval
    ON companies(approval_status);

CREATE INDEX idx_jobs_status
    ON jobs(job_status, approval_status);

CREATE INDEX idx_jobs_deadline
    ON jobs(application_deadline);

CREATE INDEX idx_applications_status
    ON applications(application_status);