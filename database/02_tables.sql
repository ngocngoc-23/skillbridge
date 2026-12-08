USE SkillBridge;
GO
CREATE TABLE ACCOUNT (
    account_id    INT IDENTITY(1,1) PRIMARY KEY,
    email         NVARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100)  NOT NULL,
    role          VARCHAR(20)   NOT NULL DEFAULT 'CANDIDATE' CHECK (role IN ('CANDIDATE','COMPANY','ADMIN')),
    status        VARCHAR(10)   NOT NULL DEFAULT 'PENDING'   CHECK (status IN ('PENDING','ACTIVE','LOCKED')),
    created_at    DATETIME2     NOT NULL DEFAULT SYSDATETIME()
);
CREATE TABLE ACCOUNT_TOKEN (
    token_id   INT IDENTITY(1,1) PRIMARY KEY,
    account_id INT NOT NULL REFERENCES ACCOUNT(account_id) ON DELETE CASCADE,
    token_hash VARCHAR(100) NOT NULL,
    expires_at DATETIME2 NOT NULL,
    used_at    DATETIME2 NULL,
    attempts   INT NOT NULL DEFAULT 0,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
CREATE TABLE CANDIDATE (
    candidate_id INT IDENTITY(1,1) PRIMARY KEY,
    account_id   INT NOT NULL UNIQUE REFERENCES ACCOUNT(account_id) ON DELETE CASCADE,
    full_name    NVARCHAR(100) NOT NULL,
    phone        VARCHAR(20) NULL,
    avatar_url   NVARCHAR(300) NULL,
    major        NVARCHAR(100) NULL
);
CREATE TABLE COMPANY (
    company_id  INT IDENTITY(1,1) PRIMARY KEY,
    account_id  INT NULL REFERENCES ACCOUNT(account_id),
    name        NVARCHAR(150) NOT NULL,
    logo_url    NVARCHAR(300) NULL,
    is_verified BIT NOT NULL DEFAULT 0
);
CREATE TABLE INDUSTRY (id INT IDENTITY(1,1) PRIMARY KEY, name NVARCHAR(100) NOT NULL UNIQUE);
CREATE TABLE LOCATION (id INT IDENTITY(1,1) PRIMARY KEY, name NVARCHAR(100) NOT NULL UNIQUE);
CREATE TABLE SKILL    (skill_id INT IDENTITY(1,1) PRIMARY KEY, name NVARCHAR(100) NOT NULL UNIQUE);
CREATE TABLE CAND_SKILL (
    candidate_id INT NOT NULL REFERENCES CANDIDATE(candidate_id) ON DELETE CASCADE,
    skill_id     INT NOT NULL REFERENCES SKILL(skill_id),
    skill_level  INT NOT NULL CHECK (skill_level BETWEEN 0 AND 5),
    PRIMARY KEY (candidate_id, skill_id)
);
CREATE TABLE JOB (
    job_id           INT IDENTITY(1,1) PRIMARY KEY,
    company_id       INT NOT NULL REFERENCES COMPANY(company_id),
    industry_id      INT NOT NULL REFERENCES INDUSTRY(id),
    location_id      INT NOT NULL REFERENCES LOCATION(id),
    title            NVARCHAR(200) NOT NULL,
    description      NVARCHAR(MAX) NULL,
    requirements     NVARCHAR(MAX) NULL,
    benefits         NVARCHAR(MAX) NULL,
    work_address     NVARCHAR(300) NULL,
    work_type        NVARCHAR(50)  NULL,
    salary_min       INT NULL,                -- don vi: trieu VND
    salary_max       INT NULL,
    is_negotiable    BIT NOT NULL DEFAULT 0,
    deadline         DATE NOT NULL,
    status           VARCHAR(10) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','CLOSED')),
    criteria_version INT NOT NULL DEFAULT 1,
    created_at       DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CHECK (salary_min IS NULL OR salary_max IS NULL OR salary_min <= salary_max)
);
CREATE TABLE CRITERION (
    criterion_id   INT IDENTITY(1,1) PRIMARY KEY,
    job_id         INT NOT NULL REFERENCES JOB(job_id) ON DELETE CASCADE,
    skill_id       INT NOT NULL REFERENCES SKILL(skill_id),
    version_no     INT NOT NULL DEFAULT 1,
    required_level INT NOT NULL CHECK (required_level BETWEEN 1 AND 5),
    weight         DECIMAL(5,2) NOT NULL CHECK (weight > 0 AND weight <= 100),
    CONSTRAINT UQ_CRITERION UNIQUE (job_id, version_no, skill_id)
);
CREATE TABLE MATCH_RESULT (
    match_id         INT IDENTITY(1,1) PRIMARY KEY,
    candidate_id     INT NOT NULL REFERENCES CANDIDATE(candidate_id) ON DELETE CASCADE,
    job_id           INT NOT NULL REFERENCES JOB(job_id) ON DELETE CASCADE,
    criteria_version INT NOT NULL,
    total_score      DECIMAL(5,2) NOT NULL,
    detail_json      NVARCHAR(MAX) NULL,
    computed_at      DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT UQ_MATCH UNIQUE (candidate_id, job_id)
);
GO
CREATE VIEW VW_JOB_WEIGHT_CHECK AS
SELECT j.job_id, j.criteria_version,
       ISNULL(SUM(c.weight),0) AS total_weight,
       CASE WHEN ISNULL(SUM(c.weight),0) = 100 THEN 1 ELSE 0 END AS is_valid
FROM JOB j LEFT JOIN CRITERION c ON c.job_id = j.job_id AND c.version_no = j.criteria_version
GROUP BY j.job_id, j.criteria_version;
GO
CREATE INDEX IX_JOB_search ON JOB(status, deadline) INCLUDE (industry_id, location_id);
GO
