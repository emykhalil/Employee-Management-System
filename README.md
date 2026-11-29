# Employee Management System (Java)

A desktop-based Employee Management System built in Java using Swing for the graphical user interface and CSV files for local data persistence. The project demonstrates core Object-Oriented Programming (OOP) principles, clean separation between business logic and UI, and relational data integrity between employees and departments.

---

## 1. Overview

The application allows HR and system administrators to manage employee records and company departments. It supports both full-time and part-time employee models with distinct salary calculation formulas, real-time search and filter capabilities, and persistent storage without requiring an external database server.

---

## 2. Key Features

- Authentication System: Secure login gate before accessing the administrative dashboard.
- Employee Management:
  - Add new full-time and part-time employees with dynamic form inputs based on employee type.
  - View all employee records in a structured, read-only table with live salary computation.
  - Search employees by ID, full name (case-insensitive substring match), or department.
  - Update existing employee details with ID collision checks.
  - Remove employee records with real-time table synchronization.
- Department Management:
  - Create departments with unique IDs and names.
  - View all active departments.
  - Delete departments safely (restricted if employees are currently assigned to that department).
- CSV Data Persistence: Custom CSV reader and writer supporting quoted fields and embedded commas to prevent data corruption.

---

## 3. OOP Concepts Applied

- Inheritance & Polymorphism:
  - Employee is an abstract base class containing common attributes (id, fullName, age, department, position) and an abstract calculateSalary() method.
  - FullTimeEmployee inherits from Employee and calculates salary as: basicSalary + bonus.
  - PartTimeEmployee inherits from Employee and calculates salary as: hourlyRate * hoursWorked.
- Encapsulation:
  - All model attributes are private and accessed/mutated via getters and setters with validation (e.g., non-negative salary and hours).
  - Defensive copying is used in EmployeeManager when returning employee and department lists to protect internal state.
- Layered Architecture:
  - Model: Employee, FullTimeEmployee, PartTimeEmployee, Department
  - Data Access: FileHandler
  - Service / Controller: EmployeeManager
  - View / Presentation: lab7.gui.* (Swing components using BorderLayout, CardLayout, and GridBagLayout)

---

## 4. Project Structure

lab7/
│
├── Department.java              # Department data model
├── Employee.java                # Abstract base employee model
├── FullTimeEmployee.java        # Full-time employee subclass
├── PartTimeEmployee.java        # Part-time employee subclass
├── EmployeeManager.java         # Business logic and operations manager
├── FileHandler.java             # CSV reading/writing utility
├── employees.csv                # Persistent employee storage
├── departments.csv              # Persistent department storage
│
└── gui/
    ├── Main.java                # Application entry point
    ├── LoginFrame.java          # Authentication window
    ├── MainDashboardFrame.java  # Main layout container with sidebar navigation
    ├── AddEmployeePanel.java    # Form for adding employees
    ├── ViewEmployeesFrame.java  # Tabular view of all employees
    ├── SearchUpdatePanel.java   # Search and update interface
    ├── DeleteEmployeePanel.java # Employee removal interface
    └── DepartmentPanel.java     # Department management panel

---

## 5. Data Storage (CSV Schema)

### employees.csv
type,id,fullName,age,departmentId,departmentName,position,basicSalary,bonus,hourlyRate,hoursWorked

- type: FULL_TIME or PART_TIME
- For full-time employees, hourlyRate and hoursWorked default to 0.
- For part-time employees, basicSalary and bonus default to 0.

### departments.csv
departmentId,departmentName

---

## 6. Default Credentials

- Username: admin
- Password: admin123

---

## 7. How to Compile and Run

### Prerequisites
- Java Development Kit (JDK 17 or higher recommended).
- An IDE (NetBeans, IntelliJ IDEA, Eclipse) or command line tools.

### Option A: From NetBeans / IntelliJ IDEA
1. Open the project folder in your IDE.
2. Locate lab7/gui/Main.java.
3. Right-click and choose Run File (or press Shift + F6).

### Option B: From the Command Line
Make sure your terminal is opened in the parent directory that contains the lab7 folder:

# Compile all source files
javac lab7/*.java lab7/gui/*.java

# Run the application
java lab7.gui.Main
