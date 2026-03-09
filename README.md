MotorPH Payroll Processing System

**Team Details**

Dether Dacuma
BSIT – Networks and Cybersecurity

**Project Plan and Effort Estimate**
https://docs.google.com/spreadsheets/d/17h8lHv4pN2PZas2g5JwrTs8MQHHjm6edvUmWkcePEto/edit?gid=2134013708#gid=2134013708

**System Overview**

The MotorPH Payroll Processing System is a Java based program that automates employee salary computation using attendance records and predefined government deduction rules.

The system reads employee and attendance datasets from CSV files, computes total hours worked per payroll cutoff, calculates gross salary using hourly rates, applies government mandated deductions, and displays payroll summaries.

The implementation follows the MotorPH Payroll Phase 1 specifications with emphasis on:
* Accurate payroll computation
* Modular procedural program structure
* Clear algorithm implementation
* Readable and maintainable code

The project demonstrates how payroll algorithms can be implemented using procedural Java programming with structured documentation and modular design.

**System Features**

* Role based authentication
* Employee payroll lookup
* Payroll computation for individual employees
* Payroll computation for all employees
* Attendance based working hour calculation
* Automatic government deduction computation
* Payroll cutoff processing
* Structured payroll summary display

**Authentication**

The system supports two user roles.

*Employee*

Username
employee

Password
12345

Employees can enter their employee number to view their payroll information.

*Payroll Staff*

Username
payroll_staff

Password
12345

Payroll staff can:
* Process payroll for a single employee
* Process payroll for all employees

If invalid credentials are entered, the system displays:
Incorrect username and/or password.

**Payroll Processing**

The system processes payroll using the following steps:
1. Authenticate system user
2. Retrieve employee information from the dataset
3. Read attendance records
4. Compute total working hours using login and logout timestamps
5. Separate hours by payroll cutoff period
6. Compute gross salary using hourly rate
7. Apply government deductions (SSS, PhilHealth, Pag-IBIG)
8. Calculate taxable income and withholding tax
9. Compute net salary
10. Display payroll results

Payroll periods follow two cutoff schedules per month:
* 1–15
* 16–End of month

The system processes payroll for June to December 2024.

**Working Hours Rules**

Official work schedule:
8:00 AM – 5:00 PM

Rules applied:
* Login before 8:00 AM is adjusted to 8:00 AM
* Logout after 5:00 PM is capped at 5:00 PM
* Maximum payable work hours is 8 hours
* A 10 minute grace period is applied for late login

**Salary and Deduction Computation**

Gross Salary:
Gross Salary = Total Hours Worked × Hourly Rate

Government deductions applied:
* SSS
* PhilHealth (3% of salary, employee pays half)
* Pag-IBIG
* Withholding Tax

Net Salary:
Net Salary = Gross Salary − Total Deductions