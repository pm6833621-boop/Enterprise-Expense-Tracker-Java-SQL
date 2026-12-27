import java.sql.*;
import java.util.Scanner;

public class ExpenseApp {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== ENTERPRISE EXPENSE & REIMBURSEMENT TRACKER ===");

        while (true) {
            System.out.println("\n1. Submit New Expense (Employee)");
            System.out.println("2. View All Expenses (JOIN Query)");
            System.out.println("3. Approve / Reject Expense (Manager)");
            System.out.println("4. Department Spend Summary (GROUP BY Report)");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number (1-5).");
                continue;
            }

            switch (choice) {
                case 1 -> submitExpense();
                case 2 -> viewAllExpenses();
                case 3 -> updateExpenseStatus();
                case 4 -> viewDepartmentReport();
                case 5 -> {
                    System.out.println("Exiting system. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void submitExpense() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Enter Employee User ID (e.g., 1): ");
            int userId = Integer.parseInt(sc.nextLine());

            String budgetSql = "SELECT monthly_budget FROM users WHERE user_id = ?";
            double budget = 0;
            try (PreparedStatement ps = conn.prepareStatement(budgetSql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    budget = rs.getDouble("monthly_budget");
                } else {
                    System.out.println("User ID not found!");
                    return;
                }
            }

            System.out.print("Enter Category (Travel/Meals/Software/Office): ");
            String category = sc.nextLine();

            System.out.print("Enter Amount (INR): ");
            double amount = Double.parseDouble(sc.nextLine());

            if (amount > budget) {
                throw new BudgetExceededException(
                    "Expense amount (" + amount + ") exceeds monthly budget limit (" + budget + ")!"
                );
            }

            System.out.print("Enter Description: ");
            String desc = sc.nextLine();

            String insertSql = "INSERT INTO expenses (user_id, category, amount, description, expense_date) VALUES (?, ?, ?, ?, CURDATE())";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, userId);
                ps.setString(2, category);
                ps.setDouble(3, amount);
                ps.setString(4, desc);
                ps.executeUpdate();
                System.out.println("SUCCESS: Expense submitted with status PENDING!");
            }

        } catch (BudgetExceededException e) {
            System.out.println("BUDGET ALERT: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewAllExpenses() {
        String sql = "SELECT e.expense_id, u.name, u.department, e.category, e.amount, e.status, e.expense_date " +
                     "FROM expenses e INNER JOIN users u ON e.user_id = u.user_id ORDER BY e.expense_id";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\nID | Employee | Department | Category | Amount | Status | Date");
            System.out.println("-----------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s | %.2f | %s | %s%n",
                        rs.getInt("expense_id"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getString("category"),
                        rs.getDouble("amount"),
                        rs.getString("status"),
                        rs.getDate("expense_date"));
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    private static void updateExpenseStatus() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Enter Expense ID to review: ");
            int expId = Integer.parseInt(sc.nextLine());

            System.out.print("Enter Action (APPROVED / REJECTED): ");
            String status = sc.nextLine().trim().toUpperCase();

            if (!status.equals("APPROVED") && !status.equals("REJECTED")) {
                System.out.println("Invalid status! Use APPROVED or REJECTED.");
                return;
            }

            String sql = "UPDATE expenses SET status = ? WHERE expense_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setInt(2, expId);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("SUCCESS: Expense ID " + expId + " marked as " + status + ".");
                } else {
                    System.out.println("Expense ID not found.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewDepartmentReport() {
        String sql = "SELECT u.department, e.status, COUNT(e.expense_id) AS total_claims, SUM(e.amount) AS total_amount " +
                     "FROM expenses e INNER JOIN users u ON e.user_id = u.user_id " +
                     "GROUP BY u.department, e.status";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\nDepartment | Status | Claims | Total Amount (INR)");
            System.out.println("---------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%s | %s | %d | %.2f%n",
                        rs.getString("department"),
                        rs.getString("status"),
                        rs.getInt("total_claims"),
                        rs.getDouble("total_amount"));
            }
        } catch (SQLException e) {
            System.out.println("Report Error: " + e.getMessage());
        }
    }
}