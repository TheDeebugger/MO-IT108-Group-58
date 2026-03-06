package com.mycompany.motorphpayroll;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.time.Duration;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class MotorPHPayroll {

    // File locations for employee and attendance datasets
    static String empFile = "resources/MotorPH_Employee Data - Employee Details.csv";
    static String attFile = "resources/MotorPH_Employee Data - Attendance Record.csv";   

    // Employee menu
    // Allows an employee to enter their employee number      and view their payroll details.
    static void employeeMenu(Scanner sc) {

        System.out.println("\n1. Enter your employee number");
        System.out.println("2. Exit\n");

        int choice = Integer.parseInt(sc.nextLine());

        if (choice == 1) {

            System.out.print("\nEnter employee number: ");
            String empNum = sc.nextLine().trim();

            processEmployeePayroll(empNum);
        }
        else {
            System.out.print("\nIncorrect Input!");
        }
    }

    // Payroll staff menu.
    // Payroll staff can choose to compute payroll for:
    //  - One employee
    //  - All employees in the dataset
    static void payrollMenu(Scanner sc) {

        System.out.println("\n1. Process Payroll");
        System.out.println("2. Exit\n");

        int choice = Integer.parseInt(sc.nextLine());

        if (choice == 1) {

            System.out.println("\n1. One employee");
            System.out.println("2. All employees");
            System.out.println("3. Exit");

            int sub = Integer.parseInt(sc.nextLine());

            if (sub == 1) {

                System.out.print("\nEnter employee number: ");
                String empNum = sc.nextLine().trim();

                processEmployeePayroll(empNum);

            } else if (sub == 2) {

                processAllEmployees();
            }
        }
        else {
            System.out.print("\nIncorrect Input! ");
        }
    }

    // Retrieves employee information from the employee dataset and triggers payroll computation for that employee.
    static void processEmployeePayroll(String empNum) {

        try (BufferedReader br = new BufferedReader(new FileReader(empFile))) {

            br.readLine(); // Skip CSV header

            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                if (!data[0].trim().equals(empNum)) continue;

                String firstName = data[2];
                String lastName = data[1];
                String birthday = data[3];

                double hourlyRate = Double.parseDouble(data[18].trim());

                System.out.println("\n--------------------------------");
                System.out.println("Employee #: " + empNum);
                System.out.println("Employee Name: " + lastName + ", " + firstName);
                System.out.println("Birthday: " + birthday);
                System.out.printf("Hourly Rate: %.2f\n", hourlyRate);

                computePayroll(empNum, hourlyRate);
                return;
            }

            System.out.println("Employee number does not exist.");

        } catch (Exception e) {
            System.out.println("Error processing payroll.");
        }
    }

    //Processes payroll for every employee listed in the employee dataset.
    static void processAllEmployees() {

        try (BufferedReader br = new BufferedReader(new FileReader(empFile))) {

            br.readLine();
            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                String empNum = data[0].trim();

                processEmployeePayroll(empNum);
            }

        } catch (Exception e) {
            System.out.println("Error reading employee data.");
        }
    }

    // Core payroll computation method.
    //  For each month (June–December):
    //  - Reads attendance records
    //  - Computes total hours worked
    //  - Calculates gross salary
    //  - Applies deductions
    //  - Displays payroll results
    static void computePayroll(String empNum, double rate) {

        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("H:mm");

        for (int month = 6; month <= 12; month++) {

            double firstHalfHours = 0;
            double secondHalfHours = 0;

            int daysInMonth = YearMonth.of(2024, month).lengthOfMonth();

            try (BufferedReader br = new BufferedReader(new FileReader(attFile))) {

                br.readLine();
                String line;

                while ((line = br.readLine()) != null) {

                    if (line.trim().isEmpty()) continue;

                    String[] data = line.split(",");

                    if (!data[0].trim().equals(empNum)) continue;

                    String[] dateParts = data[3].split("/");

                    int recordMonth = Integer.parseInt(dateParts[0]);
                    int day = Integer.parseInt(dateParts[1]);
                    int year = Integer.parseInt(dateParts[2]);

                    if (year != 2024 || recordMonth != month) continue;

                    LocalTime login = LocalTime.parse(data[4].trim(), timeFormat);
                    LocalTime logout = LocalTime.parse(data[5].trim(), timeFormat);

                    double hours = computeHours(login, logout);

                    if (day <= 15)
                        firstHalfHours += hours;
                    else
                        secondHalfHours += hours;
                }

            } catch (Exception e) {
                System.out.println("Error reading attendance file.");
            }

            double firstGross = firstHalfHours * rate;
            double secondGross = secondHalfHours * rate;

            double sss = computeSSS(firstGross + secondGross);
            double philhealth = computePhilHealth(firstGross + secondGross);
            double pagibig = computePagIbig(firstGross + secondGross);

            double taxableIncome = (firstGross + secondGross) - (sss + philhealth + pagibig);
            double tax = computeTax(taxableIncome);

            double totalDeductions = sss + philhealth + pagibig + tax;
            double secondNet = secondGross - totalDeductions;

            String monthName = YearMonth.of(2024, month).getMonth().toString();

            System.out.println("\nCutoff Date: " + monthName + " 1 to 15");
            System.out.printf("Total Hours Worked: %.2f\n", firstHalfHours);
            System.out.printf("Gross Salary: %.2f\n", firstGross);
            System.out.printf("Net Salary: %.2f\n", firstGross);

            System.out.println("\nCutoff Date: " + monthName + " 16 to " + daysInMonth);
            System.out.printf("Total Hours Worked: %.2f\n", secondHalfHours);
            System.out.printf("Gross Salary: %.2f\n", secondGross);

            System.out.printf("SSS: %.2f\n", sss);
            System.out.printf("PhilHealth: %.2f\n", philhealth);
            System.out.printf("Pag-IBIG: %.2f\n", pagibig);
            System.out.printf("Income Tax: %.2f\n", tax);

            System.out.printf("Total Deductions: %.2f\n", totalDeductions);
            System.out.printf("Net Salary: %.2f\n", secondNet);
        }
    }

    //Computes valid work hours between login and logout.
    //Only hours between 8:00 AM and 5:00 PM are counted.
    static double computeHours(LocalTime login, LocalTime logout) {
        LocalTime start = LocalTime.of(8, 0);
        LocalTime grace = LocalTime.of(8, 10);
        LocalTime end = LocalTime.of(17, 0);

        if (logout.isAfter(end))
            logout = end;

        long minutesWorked = Duration.between(login, logout).toMinutes();

        if (minutesWorked <= 0)
            return 0;

        if (minutesWorked > 60)
            minutesWorked -= 60;

        double hours = minutesWorked / 60.0;

        if (!login.isAfter(grace))
            return 8.0;

        return Math.min(hours, 8.0);
    }

    //Computes SSS Contribution
    static double computeSSS(double salary) {
        if (salary <= 3250)
            return 135;
        else if (salary <= 3750)
            return 157.5;
        else
            return 1125;
    }

    //Computes PhilHealth Contribution
    static double computePhilHealth(double salary) {
        double premium = salary * 0.03;
        return premium / 2;
    }

    //Computes Pag-Ibig Contribution
    static double computePagIbig(double salary) {
        if (salary <= 1500)
            return salary * 0.01;
        else
            return Math.min(salary * 0.02, 100);
    }

    //Computes withholding tax
    static double computeTax(double taxableIncome) {
        if (taxableIncome <= 20832)
            return 0;
        else if (taxableIncome < 33333)
            return (taxableIncome - 20833) * 0.20;
        else if (taxableIncome < 66667)
            return 2500 + (taxableIncome - 33333) * 0.25;
        else
            return 10833 + (taxableIncome - 66667) * 0.30;
    }

    // Main entry point of the program
    // Handles user authentication and redirects to the correct access menu
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter username: ");
        String username = sc.nextLine().toLowerCase().trim();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        boolean validUser = username.equals("employee") || username.equals("payroll staff");
        boolean validPassword = password.equals("12345");

        if (!validUser || !validPassword) {
            System.out.println("Incorrect username and/or password.");
            return;
        }

        // Redirect user to the correct access role
        if (username.equals("employee")) {
            employeeMenu(sc);
        } else {
            payrollMenu(sc);
        }
    }
}
