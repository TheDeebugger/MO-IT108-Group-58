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
 * This program reads employee and attendance data from CSV files,
 * displays employee information, and computes payroll based on
 * attendance records and government deductions.
 *
 * The program follows a procedural design using one Java file only.
 */
public class MotorPHPayroll {

    static final String EMP_FILE = "resources/MotorPH_Employee Data - Employee Details.csv";
    static final String ATT_FILE = "resources/MotorPH_Employee Data - Attendance Record.csv";
    static final String CSV_SPLIT_REGEX = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";

    static ArrayList<String[]> employeeData = new ArrayList<>();
    static ArrayList<String[]> attendanceData = new ArrayList<>();

    /**
     * Loads all employee records from the employee CSV file.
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
     * Loads all attendance records from the attendance CSV file.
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
     * Displays the employee menu.
     */
    static void employeeMenu(Scanner sc) {

        while (true) {
            System.out.println("\n1. Enter your employee number");
            System.out.println("2. Exit\n");

            int choice = readMenuChoice(sc);

            if (choice == 1) {
                System.out.print("\nEnter employee number: ");
                String empNum = sc.nextLine().trim();
                processEmployeeInfo(empNum, sc, true);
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

                        double rate = processEmployeeInfo(empNum, sc, false);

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
     * Reads numeric menu input safely.
     */
    static int readMenuChoice(Scanner sc) {

        while (true) {
            String input = sc.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("\nInput error: " + e.getMessage());
                System.out.print("\nPlease enter a valid number: ");
                return -1;
            }
        }
    }

    /**
     * Finds employee information based on employee number.
     * Returns the hourly rate if found.
     * The employee details are displayed only when requested.
     */
    static double processEmployeeInfo(String empNum, Scanner sc, boolean showDetails) {

        while (true) {
            String[] employee = findEmployeeByNumber(empNum);

            if (employee != null) {
                String firstName = employee[2].trim();
                String lastName = employee[1].trim();
                String birthday = employee[3].trim();
                double hourlyRate = Double.parseDouble(employee[18].trim());

                if (showDetails) {
                    System.out.println("\n--------------------------------");
                    System.out.println("Employee #: " + empNum);
                    System.out.println("Employee Name: " + lastName + ", " + firstName);
                    System.out.println("Birthday: " + birthday);
                }

                return hourlyRate;
            }

            System.out.println("\nEmployee number not found.");
            System.out.println("\n1. Enter again");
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
     * Displays the employee header before payroll computation.
     */
    static void displayEmployeeHeader(String empNum) {

        String[] employee = findEmployeeByNumber(empNum);

        if (employee != null) {
            String firstName = employee[2].trim();
            String lastName = employee[1].trim();
            String birthday = employee[3].trim();

            System.out.println("\n==================================================");
            System.out.println("Employee #: " + empNum);
            System.out.println("Employee Name: " + lastName + ", " + firstName);
            System.out.println("Birthday: " + birthday);
            System.out.println("==================================================");
        }
    }

    /**
     * Processes payroll for all employees in the employee dataset.
     */
    static void processAllEmployees() {

        for (String[] employee : employeeData) {
            String empNum = employee[0].trim();
            double hourlyRate = Double.parseDouble(employee[18].trim());
            computePayroll(empNum, hourlyRate);
        }
    }

    /**
     * Computes payroll for one employee.
     *
     * June to December 2024 are always shown for each employee.
     * Additional future months found in attendance records are also shown.
     * Deductions are computed using the combined first and second cutoff gross pay.
     */
    static void computePayroll(String empNum, double rate) {

        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("H:mm");
        TreeMap<YearMonth, double[]> payrollPeriods = new TreeMap<>();

        int baseYear = 2024;

        for (int month = 6; month <= 12; month++) {
            YearMonth period = YearMonth.of(baseYear, month);
            payrollPeriods.put(period, new double[2]);
        }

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

            double hoursWorked = computeHours(login, logout);

            if (day <= 15) {
                payrollPeriods.get(period)[0] += hoursWorked;
            } else {
                payrollPeriods.get(period)[1] += hoursWorked;
            }
        }

        displayEmployeeHeader(empNum);

        for (Map.Entry<YearMonth, double[]> entry : payrollPeriods.entrySet()) {

            YearMonth period = entry.getKey();
            double firstHalfHours = entry.getValue()[0];
            double secondHalfHours = entry.getValue()[1];

            double firstGross = firstHalfHours * rate;
            double secondGross = secondHalfHours * rate;

            double monthlyGross = firstGross + secondGross;

            double sss = computeSSS(monthlyGross);
            double philHealth = computePhilHealth(monthlyGross);
            double pagIbig = computePagIbig(monthlyGross);

            double totalGovernmentDeductions = sss + philHealth + pagIbig;
            double taxableIncome = monthlyGross - totalGovernmentDeductions;
            double withholdingTax = computeTax(taxableIncome);

            double totalDeductions = totalGovernmentDeductions + withholdingTax;

            double firstNet = firstGross;
            double secondNet = secondGross - totalDeductions;

            int daysInMonth = period.lengthOfMonth();
            String monthYear = formatMonthYear(period);

            System.out.println("\nPayroll Period: " + monthYear);

            System.out.println("\nCutoff Date: " + monthYear + " 1 to 15");
            System.out.println("Total Hours Worked: " + firstHalfHours);
            System.out.println("Gross Salary: " + firstGross);
            System.out.println("Net Salary: " + firstNet);

            System.out.println("\nCutoff Date: " + monthYear + " 16 to " + daysInMonth);
            System.out.println("Total Hours Worked: " + secondHalfHours);
            System.out.println("Gross Salary: " + secondGross);
            System.out.println("SSS: " + sss);
            System.out.println("PhilHealth: " + philHealth);
            System.out.println("Pag-IBIG: " + pagIbig);
            System.out.println("Income Tax: " + withholdingTax);
            System.out.println("Total Deductions: " + totalDeductions);
            System.out.println("Net Salary: " + secondNet);
        }
    }

    /**
     * Computes payable work hours between 8:00 AM and 5:00 PM.
     *
     * If the employee logs in within the 10-minute grace period,
     * the login time is treated as 8:00 AM.
     * If the employee logs in beyond the grace period,
     * the actual login time is used.
     * Time beyond 5:00 PM is not counted.
     * A one-hour lunch break is deducted.
     */
    static double computeHours(LocalTime login, LocalTime logout) {

        LocalTime officialStart = LocalTime.of(8, 0);
        LocalTime graceLimit = LocalTime.of(8, 10);
        LocalTime officialEnd = LocalTime.of(17, 0);

        if (login.isBefore(officialStart)) {
            login = officialStart;
        }

        if (!login.isAfter(graceLimit)) {
            login = officialStart;
        }

        if (logout.isAfter(officialEnd)) {
            logout = officialEnd;
        }

        if (!logout.isAfter(login)) {
            return 0;
        }

        double hoursWorked = Duration.between(login, logout).toMinutes() / 60.0;

        if (hoursWorked > 1) {
            hoursWorked -= 1;
        }

        if (hoursWorked < 0) {
            return 0;
        }

        return hoursWorked;
    }

    /**
     * Computes SSS contribution based on monthly gross salary.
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
     * Computes PhilHealth employee share based on monthly gross salary.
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
     * Computes Pag-IBIG employee contribution based on monthly gross salary.
     */
    static double computePagIbig(double salary) {

        double contribution;

        if (salary <= 1500) {
            contribution = salary * 0.01;
        } else {
            contribution = salary * 0.02;
        }

        if (contribution > 100) {
            return 100;
        }

        return contribution;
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
     * Formats a YearMonth into a readable month-year label.
     */
    static String formatMonthYear(YearMonth period) {

        String month = period.getMonth().toString();
        String formattedMonth = month.substring(0, 1) + month.substring(1).toLowerCase();

        return formattedMonth + " " + period.getYear();
    }

    /**
     * Program entry point.
     */
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        loadEmployeeData();
        loadAttendanceData();

        while (true) {

            System.out.print("Enter username: ");
            String username = sc.nextLine().trim().toLowerCase();

            System.out.print("Enter password: ");
            String password = sc.nextLine().trim();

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