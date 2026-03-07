MotorPH Payroll Processing System
System Overview

The MotorPH Payroll Processing System is a Java based payroll computation program designed to automate employee salary calculation using attendance records and predefined government deduction rules.

The system reads employee information and attendance logs from CSV datasets, computes the total working hours for each payroll cutoff period, calculates gross salary using hourly rates, applies government mandated deductions, and generates structured payroll summaries.

The implementation follows the MotorPH Payroll System Phase 1 specifications, emphasizing:

Correct payroll computation

Modular program structure

Clear algorithm implementation

Readable and maintainable code

The primary objective of the project is to demonstrate the correct implementation of payroll algorithms using procedural Java programming while maintaining clear documentation and modular design.

System Features

Role based system authentication

Employee payroll lookup

Payroll computation for all employees

Attendance based work hour calculation

Automatic government deduction computation

Payroll cutoff processing

Structured payroll output display

Project Planning and Monitoring

Project planning and development progress were tracked through a structured timeline aligned with milestone requirements.

Project plan and effort estimation are documented in the following spreadsheet:

Project Plan and Effort Estimate
https://docs.google.com/spreadsheets/d/17h8lHv4pN2PZas2g5JwrTs8MQHHjm6edvUmWkcePEto/edit?gid=2134013708#gid=2134013708

Development Timeline
Week	Development Task
Week 4	System requirement analysis and interface planning
Week 5	Implementation of employee information retrieval
Week 6	Attendance dataset processing
Week 7	Working hours computation algorithm
Week 8	Salary and deduction computation
Week 9–10	System testing and debugging
Week 11	Final system validation and submission

This structured development process ensured that each major component was implemented, validated, and tested before moving to the next stage.

System Architecture Overview

The payroll system follows a modular procedural architecture, where different methods handle specific program responsibilities.

Input Processing

Handles reading and parsing of employee and attendance datasets stored in CSV format.

Payroll Computation Engine

Processes attendance records, computes total hours worked, and calculates gross salary.

Deduction Processing Module

Applies government mandated deductions including:

SSS

PhilHealth

Pag IBIG

Withholding Tax

Output Generation

Displays payroll summaries for each employee and payroll cutoff period.

This modular structure improves maintainability, debugging efficiency, and program readability.

Project Directory Structure
MS2 Computer Programming 1
│
├─ src
│   └─ MotorPHPayroll.java
│
├─ resources
│   ├─ MotorPH_Employee Data - Employee Details.csv
│   └─ MotorPH_Employee Data - Attendance Record.csv
│
└─ README.md
Directory Description

MotorPHPayroll.java

Contains the complete payroll system implementation including authentication, data processing, payroll computation, and result display.

resources

Stores the CSV datasets used for payroll processing.

README.md

Contains project documentation, system description, and execution instructions.

Separating source code from data resources improves project organization and maintainability.

Authentication System

The system implements a simple authentication mechanism that controls access to payroll functions.

Supported User Roles
Employee Access

Username

employee

Password

12345

Employees can:

Enter their employee number

View their payroll details

Payroll Staff Access

Username

payroll staff

Password

12345

Payroll staff can:

Process payroll for a single employee

Process payroll for all employees

If invalid credentials are entered, the system displays:

Incorrect username and/or password.
Data Input Processing
Employee Dataset

Employee information is retrieved from:

MotorPH_Employee Data - Employee Details.csv

Important data fields include:

Employee Number

Last Name

First Name

Birthday

Hourly Rate

Each row represents a unique employee record.

The system reads the dataset sequentially using a BufferedReader and parses rows using comma delimiters.

To properly handle CSV records containing quoted fields, the program uses a regex based CSV splitting technique.

Attendance Dataset

Attendance records are retrieved from:

MotorPH_Employee Data - Attendance Record.csv

Each record contains:

Employee Number

Attendance Date

Login Time

Logout Time

The system filters attendance records based on:

Employee number

Payroll month

Payroll cutoff period

Only relevant attendance records are processed during payroll computation.

Payroll Processing Algorithm

The payroll system follows a structured algorithm to ensure accurate salary computation.

Payroll Algorithm

Authenticate system user.

Accept employee number input.

Retrieve employee information from the dataset.

Read attendance records.

Filter attendance records by employee number and payroll month.

Convert login and logout timestamps into working hours.

Apply working hour validation rules.

Accumulate hours worked for each payroll cutoff period.

Compute gross salary using hourly rate.

Apply government deduction formulas.

Calculate taxable income.

Compute withholding tax using tax brackets.

Determine total deductions.

Compute net salary.

Display payroll results.

Working Hours Computation

Working hours are calculated using login and logout timestamps.

Working Schedule Rules

Official working schedule

8:00 AM – 5:00 PM

Rules applied:

Login before 8:00 AM is adjusted to 8:00 AM

Logout after 5:00 PM is capped at 5:00 PM

Overtime hours are not included

Grace Period Rule

The system implements a 10 minute grace period policy.

If an employee logs in within 10 minutes after 8:00 AM, they are not considered late.

If login occurs beyond the grace period, the entire delay is counted as lost working time.

Example
Login Time	Result
8:05	Not late
8:09	Not late
8:10	Not late
8:11	Late
Payroll Cutoff Structure

Each month is divided into two payroll periods.

First Cutoff
Day 1 – Day 15
Second Cutoff
Day 16 – End of Month

Payroll values are calculated independently for each cutoff period.

The system processes payroll for:

June – December 2024
Salary Computation
Gross Salary

Gross salary is computed using:

Gross Salary = Total Hours Worked × Hourly Rate

This represents employee earnings before deductions.

Government Deduction Processing

The system calculates mandatory Philippine payroll deductions.

SSS

Based on salary contribution brackets.

PhilHealth
3% of monthly salary

The employee contributes half of the premium.

Pag IBIG
1% for salary ≤ 1500
2% for salary > 1500
Maximum contribution capped at 100
Withholding Tax

Taxable income is calculated as:

Taxable Income = Gross Salary − (SSS + PhilHealth + Pag IBIG)

The system then applies the Philippine withholding tax bracket table.

Net Salary Computation

Net salary represents the employee's take home pay.

Net Salary = Gross Salary − Total Deductions

Where deductions include:

SSS

PhilHealth

Pag IBIG

Withholding Tax

Program Execution Instructions

Open a terminal inside the project directory.

Compile the program
javac MotorPHPayroll.java
Run the program
java MotorPHPayroll

The system will then prompt the user to enter authentication credentials.

Testing and Validation

The payroll system was tested using several scenarios to verify computational accuracy.

Test scenarios include:

Early login before official start time

Login within grace period

Late login beyond grace period

Logout after official work hours

Payroll calculations across multiple cutoff periods

Employees with different hourly rates

Deduction computation across salary brackets

Results confirmed that the system consistently produces accurate payroll calculations across different test conditions.

Design Constraints

The system follows assignment constraints:

The system uses one Java source file

Object oriented programming is not applied

All datasets are read from CSV files

Payroll computation is limited to June to December 2024

These constraints demonstrate the implementation of a complete payroll system using structured procedural programming.

Conclusion

The MotorPH Payroll Processing System demonstrates the implementation of a structured payroll computation algorithm using Java.

The system integrates:

CSV data processing

Attendance based time computation

Salary calculation

Government deduction processing

The project highlights the importance of algorithm design, modular programming, and accurate financial computation while satisfying the development requirements defined in the milestone specifications.