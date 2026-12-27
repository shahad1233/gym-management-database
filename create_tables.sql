-- ICS 321 - Gym Management Application
-- Create tables with integrity constraints
-- Order matters: a table is created after the tables it references.

-- Drop old tables first (children before parents) so the script can be re-run
DROP TABLE IF EXISTS Payment;
DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Subscription;
DROP TABLE IF EXISTS Class;
DROP TABLE IF EXISTS MembershipPlan;
DROP TABLE IF EXISTS Member;
DROP TABLE IF EXISTS Trainer;

CREATE TABLE Trainer (
    TrainerID  INT AUTO_INCREMENT PRIMARY KEY,
    Name       VARCHAR(50)  NOT NULL,
    Specialty  VARCHAR(50)  NOT NULL,
    Contact    VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE Member (
    MemberID  INT AUTO_INCREMENT PRIMARY KEY,
    Name      VARCHAR(50)  NOT NULL,
    Email     VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE MembershipPlan (
    PlanID    INT AUTO_INCREMENT PRIMARY KEY,
    PlanName  VARCHAR(30)  NOT NULL UNIQUE,
    Duration  VARCHAR(20)  NOT NULL,
    Price     DECIMAL(8,2) NOT NULL,
    Benefits  VARCHAR(100) NOT NULL,
    CHECK (Price > 0)
);

CREATE TABLE Class (
    ClassID    INT AUTO_INCREMENT PRIMARY KEY,
    ClassName  VARCHAR(50) NOT NULL,
    Schedule   VARCHAR(30) NOT NULL,
    Capacity   INT         NOT NULL,
    TrainerID  INT         NOT NULL,
    CHECK (Capacity > 0),
    FOREIGN KEY (TrainerID) REFERENCES Trainer(TrainerID)
);

CREATE TABLE Subscription (
    SubscriptionID  INT AUTO_INCREMENT PRIMARY KEY,
    MemberID        INT         NOT NULL,
    PlanID          INT         NOT NULL,
    StartDate       DATE        NOT NULL,
    EndDate         DATE        NOT NULL,
    Status          VARCHAR(10) NOT NULL,
    CHECK (EndDate > StartDate),
    CHECK (Status IN ('Active', 'Expired')),
    FOREIGN KEY (MemberID) REFERENCES Member(MemberID),
    FOREIGN KEY (PlanID)   REFERENCES MembershipPlan(PlanID)
);

CREATE TABLE Enrollment (
    EnrollmentID    INT AUTO_INCREMENT PRIMARY KEY,
    MemberID        INT         NOT NULL,
    ClassID         INT         NOT NULL,
    EnrollmentDate  DATE        NOT NULL,
    Status          VARCHAR(10) NOT NULL,
    CHECK (Status IN ('Confirmed', 'Cancelled')),
    FOREIGN KEY (MemberID) REFERENCES Member(MemberID),
    FOREIGN KEY (ClassID)  REFERENCES Class(ClassID)
);

CREATE TABLE Payment (
    PaymentID       INT AUTO_INCREMENT PRIMARY KEY,
    SubscriptionID  INT          NOT NULL,
    Amount          DECIMAL(8,2) NOT NULL,
    PaymentDate     DATE         NOT NULL,
    Method          VARCHAR(10)  NOT NULL,
    CHECK (Amount > 0),
    CHECK (Method IN ('Card', 'Cash')),
    FOREIGN KEY (SubscriptionID) REFERENCES Subscription(SubscriptionID)
);
