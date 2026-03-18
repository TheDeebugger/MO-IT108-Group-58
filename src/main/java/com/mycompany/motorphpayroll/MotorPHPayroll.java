package com.mycompany.motorphpayroll;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.Duration;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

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

    static final String EMP_FILE = "resources/MotorPH_Employee Data - Employee Details.csv";
    static final String ATT_FILE = "resources/MotorPH_Employee Data - Attendance Record.csv";
    static final String CSV_SPLIT_REGEX = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";

    static ArrayList<String[]> attendanceData = new ArrayList<>();
    static ArrayList<String[]> employeeData = new ArrayList<>();

    /**
     * Reads the attendance dataset once and stores all records.
     * This prevents repeated file reading during payroll processing.
     */
    static void loadAttendanceData() {

        attendanceData.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(ATT_FILE))) {

            br.readLine();
            String line;

            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    attendanceData.add(line.split(CSV_SPLIT_REGEX));
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading attendance data: " + e.getMessage());
        }
    }

    /**
     * Reads the employee dataset once and stores all records.
     * This prevents repeated file reading during employee lookup.
     */
    static void loadEmployeeData() {

        employeeData.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(EMP_FILE))) {

            br.readLine();
            String line;

            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    employeeData.add(line.split(CSV_SPLIT_REGEX));
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading employee data: " + e.getMessage());
        }
    }

    /**
     * Displays the employee menu.
     * Employees can enter their employee number
     * to view their personal information.
     */
    static void employeeMenu(Scanner sc) {

        while (true) {

            System.out.println("\n1. Enter your employee number");
            System.out.println("2. Exit\n");

            int choice = readMenuChoice(sc);

            if (choice == 1) {
                System.out.print("\nEnter employee number: ");
                String empNum = sc.nextLine().trim();
                processEmployeeInfo(empNum, sc);
                break;
            } else if (choice == 2) {
                break;
            } else {
                System.out.println("\nInput error: Please input 1 or 2 and try again.");
            }
        }
    }

    /**
     * Displays the payroll staff menu.
     * Payroll staff can compute payroll for
     * one employee or all employees.
     */
    static void payrollMenu(Scanner sc) {

        while (true) {

            System.out.println("\n1. Process Payroll");
            System.out.println("2. Exit\n");

            int choice = readMenuChoice(sc);

            if (choice == 1) {

                while (true) {

                    System.out.println("\n1. One employee");
                    System.out.println("2. All employees");
                    System.out.println("3. Exit\n");

                    int subChoice = readMenuChoice(sc);

                    if (subChoice == 1) {

                        System.out.print("\nEnter employee number: ");
                        String empNum = sc.nextLine().trim();

                        double rate = processEmployeeInfo(empNum, sc);

                        if (rate != -1) {
                            computePayroll(empNum, rate);
                        }
                        return;

                    } else if (subChoice == 2) {
                        processAllEmployees();
                        return;
                    } else if (subChoice == 3) {
                        return;
                    } else {
                        System.out.println("\nInput error: Please input 1, 2, or 3 and try again.");
                    }
                }

            } else if (choice == 2) {
                return;
            } else {
                System.out.println("\nInput error: Please input 1 or 2 and try again.");
            }
        }
    }

    /**
     * Reads and validates numeric menu input.
     */
    static int readMenuChoice(Scanner sc) {

        String input = sc.nextLine().trim();

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("\nInput error: Please enter a valid number.");
            return -1;
        }
    }

    /**
     * Retrieves employee information from the preloaded employee dataset.
     *
     * If the employee number cannot be found,
     * the user can choose to enter another number or exit.
     */
    static double processEmployeeInfo(String empNum, Scanner sc) {

        while (true) {

            String[] employee = findEmployeeByNumber(empNum);

            if (employee != null) {
                String firstName = employee[2].trim();
                String lastName = employee[1].trim();
                String birthday = employee[3].trim();
                double hourlyRate = Double.parseDouble(employee[18].trim());

                System.out.println("\n--------------------------------");
                System.out.println("Employee #: " + empNum);
                System.out.println("Employee Name: " + lastName + ", " + firstName);
                System.out.println("Birthday: " + birthday);

                return hourlyRate;
            }

            System.out.println("\nEmployee number not found.");
            System.out.println("1. Enter again");
            System.out.println("2. Exit\n");

            int choice = readMenuChoice(sc);

            if (choice == 1) {
                System.out.print("\nEnter employee number: ");
                empNum = sc.nextLine().trim();
            } else if (choice == 2) {
                return -1;
            } else {
                System.out.println("\nInput error: Please input 1 or 2 and try again.");
            }
        }
    }

    /**
     * Returns the employee record that matches the given employee number.
     */
    static String[] findEmployeeByNumber(String empNum) {

        for (String[] employee : employeeData) {
            if (employee[0].trim().equals(empNum)) {
                return employee;
            }
        }

        return null;
    }

    /**
     * Processes payroll for every employee in the dataset.
     */
    static void processAllEmployees() {

        for (String[] employee : employeeData) {
            String empNum = employee[0].trim();
            double hourlyRate = Double.parseDouble(employee[18].trim());
            computePayroll(empNum, hourlyRate);
        }
    }

    /**
     * Computes payroll dynamically based on available attendance records.
     *
     * The program groups attendance by actual year and month found in the data,
     * then applies two cutoffs:
     * 1 to 15 and 16 to end of month.
     *
     * This allows future expansion when new months, years,
     * employees, or attendance records are added.
     */
    static void computePayroll(String empNum, double rate) {

        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("H:mm");
        TreeMap<YearMonth, double[]> payrollPeriods = new TreeMap<>();

        for (String[] data : attendanceData) {

            if (!data[0].trim().equals(empNum)) {
                continue;
            }

            String[] dateParts = data[3].trim().split("/");

            int month = Integer.parseInt(dateParts[0]);
            int day = Integer.parseInt(dateParts[1]);
            int year = Integer.parseInt(dateParts[2]);

            YearMonth period = YearMonth.of(year, month);
            payrollPeriods.putIfAbsent(period, new double[2]);

            LocalTime login = LocalTime.parse(data[4].trim(), timeFormat);
            LocalTime logout = LocalTime.parse(data[5].trim(), timeFormat);

            double hours = computeHours(login, logout);

            if (day <= 15) {
                payrollPeriods.get(period)[0] += hours;
            } else {
                payrollPeriods.get(period)[1] += hours;
            }
        }

        if (payrollPeriods.isEmpty()) {
            System.out.println("\nNo attendance records found for employee #: " + empNum);
            return;
        }

        for (Map.Entry<YearMonth, double[]> entry : payrollPeriods.entrySet()) {

            YearMonth period = entry.getKey();
            double firstHalfHours = roundToSix(entry.getValue()[0]);
            double secondHalfHours = roundToSix(entry.getValue()[1]);

            double firstGross = roundToTwo(firstHalfHours * rate);
            double secondGross = roundToTwo(secondHalfHours * rate);
            double monthlyGross = roundToTwo(firstGross + secondGross);

            double sss = roundToTwo(computeSSS(monthlyGross));
            double philhealth = roundToTwo(computePhilHealth(monthlyGross));
            double pagibig = roundToTwo(computePagIbig(monthlyGross));

            double taxableIncome = roundToTwo(monthlyGross - (sss + philhealth + pagibig));
            double tax = roundToTwo(computeTax(taxableIncome));

            double totalDeductions = roundToTwo(sss + philhealth + pagibig + tax);
            double secondNet = roundToTwo(secondGross - totalDeductions);

            int daysInMonth = period.lengthOfMonth();
            String monthYear = formatMonthYear(period);

            System.out.println("\n================================");
            System.out.println("Employee #: " + empNum);
            System.out.println("Payroll Period: " + monthYear);

            System.out.println("\nCutoff Date: " + monthYear + " 1 to 15");
            System.out.printf("Total Hours Worked: %.6f%n", firstHalfHours);
            System.out.printf("Gross Salary: %.2f%n", firstGross);
            System.out.printf("Net Salary: %.2f%n", firstGross);

            System.out.println("\nCutoff Date: " + monthYear + " 16 to " + daysInMonth);
            System.out.printf("Total Hours Worked: %.6f%n", secondHalfHours);
            System.out.printf("Gross Salary: %.2f%n", secondGross);
            System.out.printf("SSS: %.2f%n", sss);
            System.out.printf("PhilHealth: %.2f%n", philhealth);
            System.out.printf("Pag-IBIG: %.2f%n", pagibig);
            System.out.printf("Income Tax: %.2f%n", tax);
            System.out.printf("Total Deductions: %.2f%n", totalDeductions);
            System.out.printf("Net Salary: %.2f%n", secondNet);
        }
    }

    /**
     * Converts login and logout times into valid payable hours.
     *
     * Business rules:
     * - Work schedule is 8:00 AM to 5:00 PM
     * - Grace period is until 8:10 AM
     * - Maximum payable hours is 8
     * - A one-hour break is deducted when applicable
     */
    static double computeHours(LocalTime login, LocalTime logout) {

        LocalTime grace = LocalTime.of(8, 10);
        LocalTime officialStart = LocalTime.of(8, 0);
        LocalTime officialEnd = LocalTime.of(17, 0);

        if (login.isBefore(officialStart)) {
            login = officialStart;
        }

        if (logout.isAfter(officialEnd)) {
            logout = officialEnd;
        }

        long minutesWorked = Duration.between(login, logout).toMinutes();

        if (minutesWorked <= 0) {
            return 0;
        }

        if (minutesWorked > 60) {
            minutesWorked -= 60;
        }

        double hours = minutesWorked / 60.0;
        hours = roundToSix(hours);

        if (!login.isAfter(grace) && !logout.isBefore(officialEnd)) {
            return 8.0;
        }

        return Math.min(hours, 8.0);
    }

    /**
     * Computes SSS contribution based on compensation range.
     */
    static double computeSSS(double salary) {

        if (salary < 3250) return 135.00;
        else if (salary <= 3750) return 157.50;
        else if (salary <= 4250) return 180.00;
        else if (salary <= 4750) return 202.50;
        else if (salary <= 5250) return 225.00;
        else if (salary <= 5750) return 247.50;
        else if (salary <= 6250) return 270.00;
        else if (salary <= 6750) return 292.50;
        else if (salary <= 7250) return 315.00;
        else if (salary <= 7750) return 337.50;
        else if (salary <= 8250) return 360.00;
        else if (salary <= 8750) return 382.50;
        else if (salary <= 9250) return 405.00;
        else if (salary <= 9750) return 427.50;
        else if (salary <= 10250) return 450.00;
        else if (salary <= 10750) return 472.50;
        else if (salary <= 11250) return 495.00;
        else if (salary <= 11750) return 517.50;
        else if (salary <= 12250) return 540.00;
        else if (salary <= 12750) return 562.50;
        else if (salary <= 13250) return 585.00;
        else if (salary <= 13750) return 607.50;
        else if (salary <= 14250) return 630.00;
        else if (salary <= 14750) return 652.50;
        else if (salary <= 15250) return 675.00;
        else if (salary <= 15750) return 697.50;
        else if (salary <= 16250) return 720.00;
        else if (salary <= 16750) return 742.50;
        else if (salary <= 17250) return 765.00;
        else if (salary <= 17750) return 787.50;
        else if (salary <= 18250) return 810.00;
        else if (salary <= 18750) return 832.50;
        else if (salary <= 19250) return 855.00;
        else if (salary <= 19750) return 877.50;
        else if (salary <= 20250) return 900.00;
        else if (salary <= 20750) return 922.50;
        else if (salary <= 21250) return 945.00;
        else if (salary <= 21750) return 967.50;
        else if (salary <= 22250) return 990.00;
        else if (salary <= 22750) return 1012.50;
        else if (salary <= 23250) return 1035.00;
        else if (salary <= 23750) return 1057.50;
        else if (salary <= 24250) return 1080.00;
        else if (salary <= 24750) return 1102.50;
        else return 1125.00;
    }

    /**
     * Computes PhilHealth employee share.
     */
    static double computePhilHealth(double salary) {

        double premium;

        if (salary <= 10000) {
            premium = 300.00;
        } else if (salary >= 60000) {
            premium = 1800.00;
        } else {
            premium = salary * 0.03;
        }

        return premium / 2;
    }

    /**
     * Computes Pag-IBIG employee contribution.
     */
    static double computePagIbig(double salary) {

        double contribution;

        if (salary <= 1500) {
            contribution = salary * 0.01;
        } else {
            contribution = salary * 0.02;
        }

        return Math.min(contribution, 100.00);
    }

    /**
     * Computes withholding tax based on taxable income.
     */
    static double computeTax(double taxableIncome) {

        if (taxableIncome <= 20832) {
            return 0;
        } else if (taxableIncome < 33333) {
            return (taxableIncome - 20833) * 0.20;
        } else if (taxableIncome < 66667) {
            return 2500 + (taxableIncome - 33333) * 0.25;
        } else if (taxableIncome < 166667) {
            return 10833 + (taxableIncome - 66667) * 0.30;
        } else if (taxableIncome < 666667) {
            return 40833.33 + (taxableIncome - 166667) * 0.32;
        } else {
            return 200833.33 + (taxableIncome - 666667) * 0.35;
        }
    }

    /**
     * Formats a YearMonth value into a readable month-year label.
     */
    static String formatMonthYear(YearMonth period) {
        String month = period.getMonth().toString().charAt(0) +
                period.getMonth().toString().substring(1).toLowerCase();
        return month + " " + period.getYear();
    }

    /**
     * Rounds a value to two decimal places.
     */
    static double roundToTwo(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /**
     * Rounds a value to six decimal places.
     */
    static double roundToSix(double value) {
        return Math.round(value * 1_000_000.0) / 1_000_000.0;
    }

    /**
     * Program entry point.
     * Handles user authentication
     * and redirects the user to the correct menu.
     */
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        loadAttendanceData();
        loadEmployeeData();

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

            if (username.equals("employee")) {
                employeeMenu(sc);
            } else {
                payrollMenu(sc);
            }

            break;
        }

        sc.close();
    }
}