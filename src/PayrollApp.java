import java.sql.*;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class PayrollApp {

    // Database connection
    static final String DB_URL = "jdbc:mysql://localhost:3306/company";
    static final String DB_USER = "root";
    static final String DB_PASS = "";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            System.out.println("Connected to Database.");

            // Take input from user
            System.out.print("Enter Employee ID: ");
            int empId = sc.nextInt();
            sc.nextLine(); // consume newline
            System.out.print("Enter Employee Name: ");
            String empName = sc.nextLine();

            System.out.print("Enter Base Salary: ");
            double baseSalary = sc.nextDouble();

            System.out.print("Enter Attendance Days: ");
            int attendanceDays = sc.nextInt();

            System.out.print("Enter Overtime Hours: ");
            int overtimeHours = sc.nextInt();

            System.out.print("Enter Bonus Amount: ");
            double bonus = sc.nextDouble();

            System.out.print("Enter Deductions: ");
            double deductions = sc.nextDouble();

            // Simple tax calculation: 10% of base salary
            double tax = baseSalary * 0.1;

            // Salary calculation
            double netSalary = (baseSalary / 30 * attendanceDays) + (overtimeHours * 200) + bonus - deductions - tax;

            System.out.println("Net Salary for " + empName + " is: " + netSalary);

            // Insert into database
            String sql = "INSERT INTO Payroll (EmployeeID, EmployeeName, BaseSalary, AttendanceDays, OvertimeHours, Bonus, Deductions, Tax, NetSalary) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, empId);
            pst.setString(2, empName);
            pst.setDouble(3, baseSalary);
            pst.setInt(4, attendanceDays);
            pst.setInt(5, overtimeHours);
            pst.setDouble(6, bonus);
            pst.setDouble(7, deductions);
            pst.setDouble(8, tax);
            pst.setDouble(9, netSalary);
            pst.executeUpdate();

            System.out.println("Payroll details saved to database.");

            // Generate CSV payslip
            String fileName = "Payslip_" + empId + ".csv";
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
                writer.println("EmployeeID,EmployeeName,BaseSalary,AttendanceDays,OvertimeHours,Bonus,Deductions,Tax,NetSalary");
                writer.println(empId + "," + empName + "," + baseSalary + "," + attendanceDays + "," + overtimeHours + "," + bonus + "," + deductions + "," + tax + "," + netSalary);
                System.out.println("Payslip generated: " + fileName);
            } catch (IOException e) {
                System.out.println("Error generating payslip: " + e.getMessage());
            }

            // Print payroll bill to console
            System.out.println("\n--------------------------------------");
            System.out.println("            PAYROLL BILL");
            System.out.println("--------------------------------------");
            System.out.println("Employee ID   : " + empId);
            System.out.println("Employee Name : " + empName);
            System.out.println("Base Salary   : " + baseSalary);
            System.out.println("Attendance    : " + attendanceDays + " days");
            System.out.println("Overtime Pay  : " + (overtimeHours * 200));
            System.out.println("Bonus         : " + bonus);
            System.out.println("Deductions    : " + deductions);
            System.out.println("Tax           : " + tax);
            System.out.println("--------------------------------------");
            System.out.println("NET SALARY    : " + netSalary);
            System.out.println("--------------------------------------");

        } catch (SQLException e) {
            e.printStackTrace();
        }

        sc.close();
    }
}