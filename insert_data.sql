-- ICS 321 - Gym Management Application
-- Sample data (run after create_tables.sql)
-- Insert order follows the foreign keys: parents first, then children.
-- IDs are written explicitly so the foreign keys below are easy to follow.

-- Trainers
INSERT INTO Trainer (TrainerID, Name, Specialty, Contact) VALUES
(1, 'Sara',  'Yoga',    'sara@gym.example'),
(2, 'Nora',  'Pilates', 'nora@gym.example'),
(3, 'Ahmed', 'Boxing',  'ahmed@gym.example');

-- Members
INSERT INTO Member (MemberID, Name, Email) VALUES
(1, 'Ali Hassan',  'ali@example.com'),
(2, 'Reem Saleh',  'reem@example.com'),
(3, 'Omar Fahad',  'omar@example.com'),
(4, 'Lina Ahmed',  'lina@example.com'),
(5, 'Huda Nasser', 'huda@example.com');

-- Membership plans
INSERT INTO MembershipPlan (PlanID, PlanName, Duration, Price, Benefits) VALUES
(1, 'Basic',   '1 month', 150.00, 'Gym access'),
(2, 'Premium', '1 month', 260.00, 'Gym + classes'),
(3, 'Student', '1 month', 110.00, 'Discounted access');

-- Classes (TrainerID -> Trainer)
INSERT INTO Class (ClassID, ClassName, Schedule, Capacity, TrainerID) VALUES
(1, 'Yoga',            'Mon 17:00', 20, 1),
(2, 'Pilates',         'Tue 18:00', 15, 2),
(3, 'Boxing',          'Wed 19:00', 12, 3),
(4, 'Morning Yoga',    'Thu 08:00', 18, 1),
(5, 'Advanced Boxing', 'Fri 17:00', 10, 3),
(6, 'Kickboxing',      'Sat 18:00',  2, 3);   -- small class, already full (to test "class is full")

-- Subscriptions (MemberID -> Member, PlanID -> MembershipPlan)
INSERT INTO Subscription (SubscriptionID, MemberID, PlanID, StartDate, EndDate, Status) VALUES
(1, 1, 1, '2026-09-01', '2026-09-30', 'Expired'),  -- Ali,   Basic
(2, 1, 2, '2026-10-01', '2026-10-31', 'Active'),   -- Ali,   Premium
(3, 2, 1, '2026-10-02', '2026-11-01', 'Active'),   -- Reem,  Basic
(4, 3, 3, '2026-09-01', '2026-09-30', 'Expired'),  -- Omar,  Student
(5, 4, 2, '2026-10-03', '2026-11-02', 'Active'),   -- Lina,  Premium
(6, 5, 2, '2026-10-05', '2026-11-04', 'Active');   -- Huda,  Premium

-- Enrollments (MemberID -> Member, ClassID -> Class)
INSERT INTO Enrollment (EnrollmentID, MemberID, ClassID, EnrollmentDate, Status) VALUES
(1, 1, 1, '2026-10-12', 'Confirmed'),  -- Ali   in Yoga
(2, 1, 3, '2026-10-15', 'Confirmed'),  -- Ali   in Boxing
(3, 2, 1, '2026-10-13', 'Confirmed'),  -- Reem  in Yoga
(4, 4, 2, '2026-10-17', 'Confirmed'),  -- Lina  in Pilates
(5, 2, 4, '2026-10-19', 'Confirmed'),  -- Reem  in Morning Yoga
(6, 3, 2, '2026-10-20', 'Cancelled'),  -- Omar  in Pilates (cancelled: history is kept)
(7, 1, 6, '2026-10-21', 'Confirmed'),  -- Ali   in Kickboxing
(8, 4, 6, '2026-10-22', 'Confirmed');  -- Lina  in Kickboxing (class now full: 2 of 2)

-- Payments (SubscriptionID -> Subscription)
INSERT INTO Payment (PaymentID, SubscriptionID, Amount, PaymentDate, Method) VALUES
(1, 2, 260.00, '2026-10-01', 'Card'),  -- Ali,  Premium
(2, 3, 150.00, '2026-10-02', 'Cash'),  -- Reem, Basic
(3, 5, 260.00, '2026-10-03', 'Card'),  -- Lina, Premium
(4, 6, 130.00, '2026-10-05', 'Card'),  -- Huda, Premium, installment 1 of 2
(5, 6, 130.00, '2026-10-20', 'Cash');  -- Huda, Premium, installment 2 of 2
