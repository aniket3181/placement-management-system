CREATE TABLE companies (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    contact_person VARCHAR(100),
    contact_email VARCHAR(100),
    contact_phone VARCHAR(15),
    status VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE students (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    branch VARCHAR(50),
    cgpa DOUBLE,
    resume_summary VARCHAR(1000),
    active BIT NOT NULL,
    created_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_students_email UNIQUE (email)
);

CREATE TABLE skills (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_skills_name UNIQUE (name)
);

CREATE TABLE jobs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(2000),
    eligible_branches VARCHAR(255),
    min_cgpa DOUBLE,
    package_offered DOUBLE,
    application_deadline DATE,
    active BIT NOT NULL,
    company_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_jobs_company FOREIGN KEY (company_id) REFERENCES companies (id)
);

CREATE TABLE applications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    status VARCHAR(255) NOT NULL,
    applied_date DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_application_student_job UNIQUE (student_id, job_id),
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_applications_job FOREIGN KEY (job_id) REFERENCES jobs (id)
);

CREATE TABLE interviews (
    id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    round_number INT NOT NULL,
    scheduled_date DATETIME(6),
    result VARCHAR(255) NOT NULL,
    feedback VARCHAR(1000),
    PRIMARY KEY (id),
    CONSTRAINT fk_interviews_application FOREIGN KEY (application_id) REFERENCES applications (id)
);

CREATE TABLE placements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    package_offered DOUBLE,
    joining_date DATE,
    status VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_placements_student UNIQUE (student_id),
    CONSTRAINT fk_placements_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_placements_company FOREIGN KEY (company_id) REFERENCES companies (id),
    CONSTRAINT fk_placements_job FOREIGN KEY (job_id) REFERENCES jobs (id)
);

CREATE TABLE student_skills (
    student_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    PRIMARY KEY (student_id, skill_id),
    CONSTRAINT fk_student_skills_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_student_skills_skill FOREIGN KEY (skill_id) REFERENCES skills (id)
);

CREATE TABLE job_skills (
    job_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    PRIMARY KEY (job_id, skill_id),
    CONSTRAINT fk_job_skills_job FOREIGN KEY (job_id) REFERENCES jobs (id),
    CONSTRAINT fk_job_skills_skill FOREIGN KEY (skill_id) REFERENCES skills (id)
);
