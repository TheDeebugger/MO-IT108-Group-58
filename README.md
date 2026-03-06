MotorPH Payroll Processing System

**System Overview**
The MotorPH Payroll Processing System is a Java-based payroll computation program developed to automate the calculation of employee salaries using attendance data and predefined government deduction rules.

The system reads employee records and attendance logs from CSV datasets, calculates the total hours worked for each payroll cutoff period, computes gross salary based on hourly rates, applies mandatory government deductions, and generates structured payroll summaries for employees.

The implementation follows the MotorPH Payroll System Phase 1 specifications, focusing on accurate payroll computation, modular program design, and traceable payroll processing logic.

The primary objective of the project is to demonstrate the correct implementation of payroll algorithms using procedural Java programming while maintaining readable code structure, modular methods, and reliable data processing.

**Project Planning and Monitoring**
The planning, scheduling, and effort estimation for this system are documented in the project planning spreadsheet.

**Project Plan and Effort Estimate**
https://docs.google.com/spreadsheets/d/17h8lHv4pN2PZas2g5JwrTs8MQHHjm6edvUmWkcePEto/edit?gid=2134013708#gid=2134013708

The project plan organizes the development process according to milestone requirements and ensures systematic implementation of the payroll system components.

Week	Development Task
Week 4	Visualization of system requirements and interface planning
Week 5	Implementation of employee information retrieval
Week 6	Development of attendance data processing
Week 7	Implementation of working hours computation
Week 8	Gross salary computation and deduction logic
Week 9–10	System testing, debugging, and validation
Week 11	Final system validation and project submission

This structured development approach ensures that each feature is implemented progressively while maintaining alignment with the milestone deliverables.

**System Architecture Overview**
The payroll system is implemented as a procedural Java application composed of multiple reusable methods that handle specific program responsibilities.

The architecture separates the program into the following logical components:

**Input Processing**
Handles reading and parsing of employee and attendance datasets stored in CSV format.

**Payroll Computation Engine**
Processes attendance records, calculates hours worked, and performs salary calculations.

**Deduction Processing Module**
Applies government-mandated deductions including SSS, PhilHealth, Pag-IBIG, and withholding tax.

**Output Generation**
Displays structured payroll summaries for each employee and payroll cutoff period.

This modular design improves maintainability, readability, and debugging efficiency while minimizing code duplication.

**Project Directory Structure**
MS2 Computer Programming 1
│
├─ src
│  └─ MotorPHPayroll.java
│
├─ resources
│  ├─ MotorPH_Employee_Data.csv
│  └─ MotorPH_Attendance_Record.csv
│
└─ README.md

**Directory Description**

MotorPHPayroll.java
Contains the complete payroll system implementation including authentication, data processing, payroll computation, and result display.

**resources**
Stores the CSV datasets used by the payroll system.

**README.md**
Provides technical documentation, project description, and system usage instructions.

Separating program code from input data improves project organization and simplifies file management.

**Authentication System**

The system implements a simple authentication mechanism that controls access to payroll functions.

Two user roles are supported:
Employee Access
Username: employee
Password: 12345

Employees can:
Enter their employee number
View their payroll information

Payroll Staff Access
Username: payroll staff
Password: 12345

Payroll staff can:
Process payroll for a single employee
Process payroll for all employees

If invalid credentials are entered, the system displays:
Incorrect username and/or password.

**Data Input Processing**

**Employee Dataset**

Employee information is retrieved from the file:
MotorPH_Employee Data - Employee Details.csv

Important data fields include:
Employee Number
Last Name
First Name
Birthday
Hourly Rate

Each row in the dataset represents a unique employee record. The program reads the file sequentially using a BufferedReader and parses each row using comma delimiters.

The program also supports CSV records that contain quoted fields by using a regex-based CSV splitting method.

**Attendance Dataset**

Attendance records are retrieved from:
MotorPH_Employee Data - Attendance Record.csv

Each attendance record contains:
Employee Number
Date of attendance
Login time
Logout time

The system filters attendance records by:
Employee number
Payroll month
Payroll cutoff period

Only the relevant records are processed during payroll computation.

Payroll Processing Algorithm

The payroll system follows a structured step-by-step algorithm.

**Payroll Algorithm**
Authenticate the user.
Accept employee number input.
Read employee information from the employee dataset.
Retrieve attendance records from the attendance dataset.
Filter attendance data based on employee number and payroll period.
Convert login and logout timestamps into working hours.
Apply working hour validation rules.
Accumulate hours worked for each payroll cutoff.
Compute gross salary using hourly rate.
Apply government deduction formulas.
Calculate taxable income.
Compute withholding tax using the tax bracket system.
Determine total deductions.
Compute final net salary.
Display payroll results for each payroll cutoff period.

This algorithm ensures consistent and traceable payroll computations.

Working Hours Computation
Working hours are calculated using login and logout timestamps from the attendance dataset.

Working Schedule Rules
Official work schedule: 8:00 AM – 5:00 PM
Any login before 8:00 AM is adjusted to 8:00 AM
Any logout after 5:00 PM is adjusted to 5:00 PM
Overtime hours are not included in payroll computation

Grace Period Rule
The system implements a 10-minute grace period policy.
If an employee logs in within 10 minutes after 8:00 AM, they are not considered late.
If login occurs beyond the grace period, the entire delay including the first 10 minutes is counted as lost working time.

Example:
Login Time	Result
8:05	Not late
8:09	Not late
8:10	Not late
8:11	Late

This rule ensures fairness while enforcing punctuality.

**Payroll Cutoff Structure**
Each month is divided into two payroll periods.
First Cutoff
Day 1 – Day 15
Second Cutoff
Day 16 – End of Month

Payroll values are calculated independently for each cutoff.

The program processes payroll for the months:
June – December 2024
Salary Computation
Gross Salary

Gross salary is calculated using the formula:
Gross Salary = Total Hours Worked × Hourly Rate
This represents the employee's total earnings before deductions.

Government Deduction Processing
The system calculates mandatory Philippine payroll deductions.

SSS
Based on salary brackets.

PhilHealth
3% of monthly salary divided equally between employer and employee
Pag-IBIG
1% for salary ≤ 1500
2% for salary > 1500 (capped at 100)

Withholding Tax
Taxable income is calculated as:
Taxable Income = Gross Salary − (SSS + PhilHealth + Pag-IBIG)
The system then applies the Philippine withholding tax bracket table.

Net Salary Computation
Net salary represents the final take-home pay.
Net Salary = Gross Salary − Total Deductions

Where total deductions include:
SSS
PhilHealth
Pag-IBIG
Withholding Tax

Program Execution Instructions

Open a terminal in the project directory.

Compile the program
javac MotorPHPayroll.java
Run the program
java MotorPHPayroll

The system will then prompt the user for authentication credentials.

Testing and Validation

The payroll system was tested using multiple scenarios to ensure computational accuracy.

Test scenarios included:
Early login before official start time
Late login beyond grace period
Logout after official work hours
Multiple payroll cutoff calculations
Employees with different hourly rates
Deduction computation across salary brackets

The results confirm that the payroll calculations remain consistent and accurate across different conditions.

**Design Constraints**

The system was developed according to the assignment constraints:
The system uses only one Java source file
Object-oriented programming is not applied
All employee and attendance data are read from CSV datasets
Payroll records are generated only for June to December

These constraints demonstrate the ability to implement a complete payroll system using structured procedural programming.

**XML Configuration File**

The system includes a configuration file:
payroll_config.xml

This file stores system parameters such as:
* Work schedule
* Grace period
* Payroll deduction rates

Separating configuration from program logic improves maintainability and system flexibility.

Conclusion

The MotorPH Payroll Processing System demonstrates the implementation of a structured payroll computation algorithm using Java. The system integrates CSV data processing, time-based attendance computation, salary calculation, and government deduction handling into a single modular application.

The project highlights the importance of algorithm design, modular code organization, and accurate financial computations while complying with the development constraints defined in the project requirements.