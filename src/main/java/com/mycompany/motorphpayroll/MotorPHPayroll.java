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
    
    static final double[] SSS_RANGES = {
        3250, 3750, 4250, 4750, 5250, 5750, 6250, 6750, 7250, 7750,
        8250, 8750, 9250, 9750, 10250, 10750, 11250, 11750, 12250, 12750,
        13250, 13750, 14250, 14750, 15250, 15750, 16250, 16750, 17250, 17750,
        18250, 18750, 19250, 19750, 20250, 20750, 21250, 21750, 22250, 22750,
        23250, 23750, 24250, 24750
    };

    static final double[] SSS_VALUES = {
        135.00, 157.50, 180.00, 202.50, 225.00, 247.50, 270.00, 292.50, 315.00, 337.50,
        360.00, 382.50, 405.00, 427.50, 450.00, 472.50, 495.00, 517.50, 540.00, 562.50,
        585.00, 607.50, 630.00, 652.50, 675.00, 697.50, 720.00, 742.50, 765.00, 787.50,
        810.00, 832.50, 855.00, 877.50, 900.00, 922.50, 945.00, 967.50, 990.00, 1012.50,
        1035.00, 1057.50, 1080.00, 1102.50
    };

    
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

        String input = sc.nextLine().trim();

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("\nInput error: " + e.getMessage());
            return -1;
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

        for (int i = 0; i < SSS_RANGES.length; i++) {
            if (salary <= SSS_RANGES[i]) {
                return SSS_VALUES[i];
            }
        }

        return 1125.00;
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