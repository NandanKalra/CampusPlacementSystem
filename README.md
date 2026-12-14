# Campus Placement Management System 2.0

## Project Overview

Campus Placement Management System is a console-based Java
application designed to manage college placement activities.

The system connects students, recruiters and administrators
through a centralized MySQL database.

## Project Objectives

- Simplify campus placement management.
- Manage student and recruiter accounts.
- Maintain student profiles and resumes.
- Provide job opportunities based on eligibility.
- Manage job applications and recruitment decisions.
- Generate placement statistics and reports.
- Maintain data accuracy through validation and exception handling.

## Technologies Used

- Java
- MySQL
- JDBC
- Java Collections Framework
- Stream API
- Lambda Expressions
- Java File Handling

## User Roles

### Student

- Register and log in.
- View and update profile.
- Manage skills and projects.
- Create, edit and export resumes.
- Browse approved companies.
- Search and sort available jobs.
- Check placement eligibility.
- Apply for jobs.
- Track application status.
- Change password.

### Recruiter

- Register and log in.
- Manage recruiter profile.
- Register or join a company.
- Manage company details.
- Create and manage job postings.
- View job applicants.
- Access submitted resumes.
- Shortlist, reject and select applicants.
- Change password.

### Administrator

- Log in securely using administrator credentials.
- Manage student and recruiter accounts.
- Approve or reject recruiters.
- Approve or reject companies.
- Approve or reject job postings.
- Suspend and reactivate accounts.
- View applications.
- Generate placement statistics.
- Export placement reports.
- Create additional administrator accounts.

## Project Structure

```text
CampusPlacementSystem2/
|
|-- src/com/campusplacement/
|   |-- main/
|   |-- controller/
|   |-- model/
|   |-- repository/
|   |-- service/
|   |-- database/
|   |-- validation/
|   |-- utility/
|   |-- exceptions/
|
|-- sql/
|   |-- schema.sql
|
|-- lib/
|   |-- mysql-connector-j.jar
|
|-- docs/
|   |-- TEST_CASES.md
|
|-- README.md
|-- .gitignore
```

## Project File Count

| Package | Java Files |
|---------|------------|
| Main | 3 |
| Controller | 4 |
| Model | 10 |
| Repository | 9 |
| Service | 9 |
| Database | 2 |
| Validation | 4 |
| Utility | 2 |
| Exceptions | 2 |
| Total Java Files | 45 |
| Supporting Files | 5 |
| Grand Total | 50 |

## Application Architecture

```text
User
  |
Controller
  |
Service
  |
Validation
  |
Repository
  |
JDBC
  |
MySQL Database
```

## Database Structure

Database Name: campus_placement_system_v2

| Table | Purpose |
|-------|---------|
| users | Common user account information |
| students | Student academic details |
| recruiters | Recruiter and company association |
| companies | Company information |
| jobs | Job postings and eligibility requirements |
| applications | Job applications and resume snapshots |
| resumes | Student resume information |
| skills | Student skills |
| projects | Student projects |

## Java Concepts Implemented

- Classes and Objects
- Constructors
- Encapsulation
- Inheritance
- Abstraction
- Polymorphism
- Interfaces
- Static Members
- Arrays
- String Manipulation
- StringBuilder
- Wrapper Classes
- Custom Exceptions
- Exception Handling
- ArrayList
- HashSet
- LinkedHashMap
- TreeMap
- Comparator
- Generics
- Lambda Expressions
- Stream API
- JDBC
- PreparedStatement
- ResultSet
- CRUD Operations
- Database Transactions
- Synchronization
- File Handling
- Try-with-resources

## System Requirements

- JDK 17 or later
- MySQL Server 8.0.16 or later
- MySQL Connector/J
- Visual Studio Code or another Java IDE

## Installation and Setup

### Step 1: Configure MySQL

Start MySQL Server.

Execute the following SQL file in MySQL Workbench:

```text
sql/schema.sql
```

### Step 2: Configure Database Credentials

Open:

```text
src/com/campusplacement/database/DatabaseConnection.java
```

Configure the MySQL URL, username and password according
to your local installation.

Do not commit real database credentials to GitHub.

### Step 3: Add JDBC Driver

Place the actual MySQL Connector/J JAR file inside:

```text
lib/mysql-connector-j.jar
```

### Step 4: Compile the Project

Open PowerShell in the project root directory.

```powershell
$build = Join-Path $env:TEMP "CampusPlacementSystem2-out"

New-Item -ItemType Directory -Path $build -Force

$files = (Get-ChildItem -Path src -Recurse -Filter *.java).FullName

javac -cp "lib/mysql-connector-j.jar" -d "$build" $files
```

Compiled files are stored outside the project directory
to preserve the 50-file project structure.

### Step 5: Create the First Administrator

Run this command once from the project root:

```powershell
java -cp "$build;lib/mysql-connector-j.jar" com.campusplacement.main.Main --setup-admin
```

Enter the administrator details when prompted.

Administrator creation is not available through the
public registration menu.

Initial setup must be performed by the project owner.

### Step 6: Run the Application

```powershell
java -cp "$build;lib/mysql-connector-j.jar" com.campusplacement.main.Main
```

## Application Workflow

1. Administrator completes initial account setup.
2. Students and recruiters register.
3. Recruiters register or join companies.
4. Administrator approves companies and recruiters.
5. Approved recruiters create job postings.
6. Administrator approves job postings.
7. Students create resumes and manage skills.
8. Students browse jobs and check eligibility.
9. Eligible students submit applications.
10. Recruiters review applications.
11. Recruiters shortlist, reject or select candidates.
12. Administrator generates placement reports.

## Application Status Workflow

```text
APPLIED
   |
UNDER_REVIEW
   |
SHORTLISTED
   |
SELECTED / REJECTED
```

Applications may also be shortlisted or rejected directly
from the APPLIED status.

Selected and rejected applications are finalized.

## Validation and Exception Handling

The application validates:

- Names
- Email addresses
- Passwords
- Contact numbers
- Academic details
- Company information
- Job requirements
- Salary ranges
- Application deadlines
- Resume information
- Project dates
- User roles
- Account status
- Resource ownership
- Duplicate registrations
- Duplicate applications
- Available vacancies

Custom exceptions:

- ProjectException
- ValidationException

## Data Integrity

The database maintains data integrity using:

- Primary keys
- Foreign keys
- Unique constraints
- NOT NULL constraints
- CHECK constraints
- Prepared statements
- Transactions
- Commit and rollback

Submitted resumes are stored as independent snapshots.

Updating or deleting a student's current resume does not
modify previously submitted resumes.

## File Export

The application supports:

- Resume export in TXT format.
- Placement report export in TXT format.
- Statistics export in CSV format.
- Student records export in CSV format.

Generated files are stored in:

```text
<user.home>/CampusPlacementExports/
```

## Project Limitations

- Console-based user interface.
- Requires a running MySQL server.
- No external recruitment platform integration.
- No automated email notifications.
- Passwords are stored without hashing in this academic version.
- Demonstration credentials should be used instead of real passwords.

## Testing

Test cases and expected results are documented in:

```text
docs/TEST_CASES.md
```

Actual results must be recorded after compilation and
functional testing against the MySQL database.

## Conclusion

The Campus Placement Management System demonstrates the
practical application of Java programming concepts,
object-oriented programming, collections, exception
handling, JDBC, Stream API and file handling through
an integrated campus recruitment management application.