# Gym Management Database

A gym management system that connects a JavaFX application to a MySQL database. Built as the course project for **ICS 321: Database Systems**.

The application started with mock data and no database. We analyzed its six pages, designed the database, and connected every page and button to MySQL, so records are saved and enrollment changes are kept.

## Features

- Six pages: **Classes, Members, Trainers, Enrollments, Memberships, Payments**
- View the registered members of a class, a member's subscription history, and a trainer's classes
- Enroll a member in a class, with checks for duplicate enrollments and full classes
- Cancel an enrollment without deleting it, so the history is kept
- The **Enrolled** count of each class is calculated from confirmed enrollments, so it is always correct

## Database Design

![ER Diagram](docs/ER_diagram.png)

Seven tables in Boyce-Codd Normal Form (BCNF):

| Table | Purpose |
|---|---|
| `Trainer` | Trainers and their specialty |
| `Member` | Gym members |
| `MembershipPlan` | Plans the gym sells (Basic, Premium, Student) |
| `Class` | Classes, their schedule, capacity and trainer |
| `Subscription` | Links a member to a plan for a period of time |
| `Enrollment` | Links a member to a class, with status Confirmed or Cancelled |
| `Payment` | Payments for a subscription (installments allowed) |

Integrity constraints include primary and foreign keys, `NOT NULL`, `UNIQUE` (emails, trainer contacts, plan names) and `CHECK` (positive prices and capacities, valid dates, and allowed status and payment values).

The full design, assumptions and queries are explained in the [project report](docs/Project_Report.pdf).

## Tech Stack

Java · JavaFX · MySQL · JDBC · SQL

## Project Structure

```
app/
├── MySqlGymData.java        # Database layer: all SQL queries (our implementation)
├── GymManagementApp.java    # JavaFX interface (provided by the course, updated to send IDs)
├── GymData.java             # Interface between the UI and the data layer (provided)
├── DatabaseConnection.java  # Database connection settings (provided)
├── MockGymData.java         # Mock data used by the original preview (provided)
├── gym.css                  # Interface styles (provided)
├── create_tables.sql        # Creates the 7 tables with constraints
├── insert_data.sql          # Sample data
└── run.sh                   # Builds the database and starts the app
docs/
├── ER_diagram.png
├── Project_Report.pdf
└── screenshots/
```

## How to Run

Requirements: Java 21 with JavaFX, MySQL, and MySQL Connector/J.

1. Create a MySQL database named `zybooksdb` (or change the name in `DatabaseConnection.java`).
2. From the `app` folder, build the tables and add the sample data:
   ```
   mysql -u root zybooksdb < create_tables.sql
   mysql -u root zybooksdb < insert_data.sql
   ```
3. Compile and run with the connector on the classpath:
   ```
   javac *.java
   java -cp .:path/to/mysql-connector-j.jar GymManagementApp
   ```

In the zyBooks environment, `bash run.sh` does all of these steps.

## My Contributions (Shahad Alsaleh)

- Analyzed the application's six pages and buttons to identify the entities, relationships and business rules, separating observed facts from assumptions
- Designed the **ER diagram**, including the hidden `Subscription` entity between Member and MembershipPlan
- Wrote **`create_tables.sql`** with all keys and integrity constraints
- Wrote **`insert_data.sql`**, with extra records to demonstrate a cancelled enrollment, a full class and installment payments
- Implemented **`enroll`** and **`cancel`** in `MySqlGymData.java`
- Set up running the app in MySQL mode (`run.sh`) and tested every page and button

## Team

- **Shahad Alsaleh**: analysis, ER diagram, schema and constraints, sample data, `enroll` and `cancel`
- **Elham Moafa**: logical model, page queries (`rows`, `registeredMembers`, `subscriptionHistory`, `trainerClasses`)
- Together: testing, report and presentation

## Acknowledgment

The JavaFX interface (`GymManagementApp`, `GymData`, `MockGymData`, `DatabaseConnection` and `gym.css`) was provided as part of the ICS 321 course. The database design, SQL scripts and `MySqlGymData` implementation are our work. We changed the interface so the buttons send record IDs instead of names, after feedback from our instructor.
