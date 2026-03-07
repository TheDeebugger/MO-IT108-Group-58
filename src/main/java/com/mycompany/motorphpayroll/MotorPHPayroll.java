package com.mycompany.motorphpayroll;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.Duration;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 * MotorPH Payroll Processing System
 *
 * This program processes payroll using employee and attendance datasets.
 * It reads CSV records, computes working hours, calculates salaries,
 * applies government deductions, and displays payroll summaries.
 *
 * The program follows a modular procedural design where each method
 * handles a specific payroll processing responsibility.
 */
public class MotorPHPayroll {

    // File locations of employee and attendance datasets
    static String empFile = "resources/MotorPH_Employee Data - Employee Details.csv";
    static String attFile = "resources/MotorPH_Employee Data - Attendance Record.csv";

    /**
     * Displays the employee access menu.
     * Employees can enter their employee number
     * to view their payroll details.
     */
    static void employeeMenu(Scanner sc) {
        
        while (true) {

            System.out.println("\n1. Enter your employee number");
            System.out.println("2. Exit\n");

            String input = sc.nextLine();

            try {
                
                int choice = Integer.parseInt(input);

                if (choice == 1) {
                    System.out.print("\nEnter employee number: ");
                    String empNum = sc.nextLine().trim();

                    processEmployeePayroll(empNum);
                    break;

                } else if (choice == 2) {
                    break;

                } else {
                    System.out.println("\nInput error. Choose between 1 and 2.");
                }

            } catch (NumberFormatException e) {
                System.out.println("\nInput Error: " + e.getMessage());
            }
        }
    }

    /**
     * Displays the payroll staff menu.
     * Payroll staff can compute payroll for a single employee
     * or for all employees in the dataset.
     */
    static void payrollMenu(Scanner sc) {  
        
        while (true) {
            
            System.out.println("\n1. Process Payroll");
            System.out.println("2. Exit\n");

            String input = sc.nextLine();

            try {
                
                int choice = Integer.parseInt(input);

                if (choice == 1) {
                    
                    while (true) {

                        System.out.println("\n1. One employee");
                        System.out.println("2. All employees");
                        System.out.println("3. Exit\n");

                        String subInput = sc.nextLine();

                        try {
                            int sub = Integer.parseInt(subInput);

                            if (sub == 1) {
                                System.out.print("\nEnter employee number: ");
                                String empNum = sc.nextLine().trim();

                                processEmployeePayroll(empNum);
                                return;
                                
                            } else if (sub == 2) {

                                processAllEmployees();
                                return;

                            } else if (sub == 3) {
                                return;

                            } else {
                                System.out.println("\nInput error. Choose between 1 and 3.");
                            }

                        } catch (NumberFormatException e) {
                            System.out.println("\nInput Error: " + e.getMessage());
                        }
                    }

                } else if (choice == 2) {
                    return;

                } else {
                    System.out.println("\nInput error. Choose between 1 and 2.");
                }

            } catch (NumberFormatException e) {
                System.out.println("\nInput Error: " + e.getMessage());
            }
        }
    }
    /**
     * Retrieves employee information from the employee dataset
     * and triggers payroll computation for that employee.
     */
    static void processEmployeePayroll(String empNum) {

        try (BufferedReader br = new BufferedReader(new FileReader(empFile))) {

            br.readLine(); // Skip CSV header

            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                // Split CSV row while preserving quoted fields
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
                
                //Computes the Payroll
                computePayroll(empNum, hourlyRate);
                return;
            }

            System.out.println("Employee number does not exist.");

        } catch (Exception e) {
            System.out.println("Error reading employee data: " + e.getMessage());
        }
    }

    /**
     * Processes payroll for every employee listed
     * in the employee dataset.
     */
    static void processAllEmployees() {

        try (BufferedReader br = new BufferedReader(new FileReader(empFile))) {

            br.readLine(); // Skip CSV header

            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                String empNum = data[0].trim();

                // Compute payroll for each employee
                processEmployeePayroll(empNum);
            }

        } catch (Exception e) {
            System.out.println("Error reading employee data. Error: " + e.getMessage());
        }
    }

    /**
     * Core payroll computation method.
     *
     * For each month (June–December 2024), the system:
     * - Reads attendance records
     * - Computes hours worked
     * - Splits hours into payroll cutoffs
     * - Calculates gross salary
     * - Applies government deductions
     * - Displays payroll results
     */
    static void computePayroll(String empNum, double rate) {

        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("H:mm");

        // index 6–12 used for months
        double[] firstHalfHours = new double[13];
        double[] secondHalfHours = new double[13];

        try (BufferedReader br = new BufferedReader(new FileReader(attFile))) {

            br.readLine(); // skip header
            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] data = line.split(",");

                if (!data[0].trim().equals(empNum)) continue;

                String[] dateParts = data[3].split("/");

                int month = Integer.parseInt(dateParts[0]);
                int day = Integer.parseInt(dateParts[1]);
                int year = Integer.parseInt(dateParts[2]);

                if (year != 2024 || month < 6 || month > 12) continue;

                LocalTime login = LocalTime.parse(data[4].trim(), timeFormat);
                LocalTime logout = LocalTime.parse(data[5].trim(), timeFormat);

                double hours = computeHours(login, logout);

                if (day <= 15)
                    firstHalfHours[month] += hours;
                else
                    secondHalfHours[month] += hours;
            }

        } catch (Exception e) {
            System.out.println("Error reading attendance file: " + e.getMessage());
            return;
        }

        // Process payroll per month using stored data
        for (int month = 6; month <= 12; month++) {

            int daysInMonth = YearMonth.of(2024, month).lengthOfMonth();

            double firstGross = firstHalfHours[month] * rate;
            double secondGross = secondHalfHours[month] * rate;

            double sss = computeSSS(firstGross + secondGross);
            double philhealth = computePhilHealth(firstGross + secondGross);
            double pagibig = computePagIbig(firstGross + secondGross);

            double taxableIncome = (firstGross + secondGross) - (sss + philhealth + pagibig);
            double tax = computeTax(taxableIncome);

            double totalDeductions = sss + philhealth + pagibig + tax;
            double secondNet = secondGross - totalDeductions;

            String monthName = YearMonth.of(2024, month).getMonth().toString();

            System.out.println("\nCutoff Date: " + monthName + " 1 to 15");
            System.out.printf("\nTotal Hours Worked: " + firstHalfHours[month]);
            System.out.printf("\nGross Salary: " + firstGross);
            System.out.printf("\nNet Salary: " + firstGross);

            System.out.println("\nCutoff Date: " + monthName + " 16 to " + daysInMonth);
            System.out.printf("\nTotal Hours Worked: " + secondHalfHours[month]);
            System.out.printf("\nGross Salary: " + secondGross);

            System.out.printf("\nSSS: " + sss);
            System.out.printf("\nPhilHealth: " + philhealth);
            System.out.printf("\nPag-IBIG: " + pagibig);
            System.out.printf("\nIncome Tax: " + tax);

            System.out.printf("\nTotal Deductions: " + totalDeductions);
            System.out.printf("\nNet Salary: " + secondNet);
        }
    }

    /**
     * Computes valid working hours between login and logout.
     * Business rules:
     * - Official work schedule: 8:00 AM – 5:00 PM
     * - Maximum payable hours: 8 hours
     * - Grace period for late login: 10 minutes
     */
    static double computeHours(LocalTime login, LocalTime logout) {

        LocalTime grace = LocalTime.of(8, 10);
        LocalTime end = LocalTime.of(17, 0);

        // Cap logout at official end time
        if (logout.isAfter(end))
            logout = end;

        long minutesWorked = Duration.between(login, logout).toMinutes();

        if (minutesWorked <= 0)
            return 0;

        // Deduct lunch break if employee worked long enough
        if (minutesWorked > 60)
            minutesWorked -= 60;

        double hours = minutesWorked / 60.0;

        // Grace period rule
        if (!login.isAfter(grace))
            return 8.0;

        return Math.min(hours, 8.0);
    }

    // Computes SSS contribution based on salary brackets
    static double computeSSS(double salary) {

        if (salary <= 3250)
            return 135;
        else if (salary <= 3750)
            return 157.5;
        else
            return 1125;
    }

    // Computes employee share of PhilHealth contribution
    static double computePhilHealth(double salary) {

        double premium = salary * 0.03;
        return premium / 2;
    }

    // Computes Pag-IBIG contribution with salary cap
    static double computePagIbig(double salary) {

        if (salary <= 1500)
            return salary * 0.01;
        else
            return Math.min(salary * 0.02, 100);
    }

    // Computes withholding tax based on tax brackets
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

    /**
     * Program entry point.
     * Handles user authentication and redirects
     * the user to the appropriate menu.
     */
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {
            
            System.out.print("Enter username: ");
            String username = sc.nextLine().toLowerCase().trim();

            System.out.print("Enter password: ");
            String password = sc.nextLine();

            boolean validUser = username.equals("employee") || username.equals("payroll_staff");
            boolean validPassword = password.equals("12345");

            if (!validUser || !validPassword) {
                System.out.println("Incorrect username and/or password.\n");
                continue;
            }

            // Redirect user to appropriate menu
            if (username.equals("employee")) {
                employeeMenu(sc);
            } else {
                payrollMenu(sc);
            }

            break; // exit login loop after successful access
        }
    }
}