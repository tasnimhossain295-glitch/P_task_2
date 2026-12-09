import java.sql.*;
import java.util.Scanner;

public class Main {
    private static final String URL = "jdbc:mysql://localhost:3306/shop_db";
    private static final String USER = "root";
    private static final String PASSWORD = "your_mysql_password"; // <-- তোমার MySQL পাসওয়ার্ড বসাও

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Connected to MySQL successfully!");

            while (true) {
                System.out.println("\n=== Products Menu ===");
                System.out.println("1. Display all records");
                System.out.println("2. Add a new record");
                System.out.println("3. Update an existing record");
                System.out.println("4. Delete an existing record");
                System.out.println("0. Exit");
                System.out.print("Enter choice: ");

                String input = scanner.nextLine().trim();
                int choice;
                try {
                    choice = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                    continue;
                }

                switch (choice) {
                    case 1:
                        displayAll(conn);
                        break;
                    case 2:
                        addRecord(conn, scanner);
                        break;
                    case 3:
                        updateRecord(conn, scanner);
                        break;
                    case 4:
                        deleteRecord(conn, scanner);
                        break;
                    case 0:
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid option! Choose 0 to 4.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // 1. Display all records
    private static void displayAll(Connection conn) throws SQLException {
        String sql = "SELECT id, name, price, count FROM products";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-5s %-20s %-10s %-8s%n", "ID", "Name", "Price", "Count");
            System.out.println("---------------------------------------------");
            boolean hasRows = false;
            while (rs.next()) {
                hasRows = true;
                System.out.printf("%-5d %-20s %-10.2f %-8d%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("count"));
            }
            if (!hasRows) {
                System.out.println("No products found.");
            }
        }
    }

    // 2. Add a new record
    private static void addRecord(Connection conn, Scanner scanner) throws SQLException {
        try {
            System.out.print("Enter name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter price: ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter count: ");
            int count = Integer.parseInt(scanner.nextLine().trim());

            String sql = "INSERT INTO products (name, price, count) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, name);
                pstmt.setDouble(2, price);
                pstmt.setInt(3, count);
                int rows = pstmt.executeUpdate();
                System.out.println(rows + " record inserted.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid price or count format.");
        }
    }

    // 3. Update an existing record
    private static void updateRecord(Connection conn, Scanner scanner) throws SQLException {
        try {
            System.out.print("Enter product ID to update: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter new name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter new price: ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter new count: ");
            int count = Integer.parseInt(scanner.nextLine().trim());

            String sql = "UPDATE products SET name = ?, price = ?, count = ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, name);
                pstmt.setDouble(2, price);
                pstmt.setInt(3, count);
                pstmt.setInt(4, id);
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    System.out.println("Record updated successfully.");
                } else {
                    System.out.println("No record found with ID " + id);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric input.");
        }
    }

    // 4. Delete an existing record
    private static void deleteRecord(Connection conn, Scanner scanner) throws SQLException {
        try {
            System.out.print("Enter product ID to delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            String sql = "DELETE FROM products WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    System.out.println("Record deleted successfully.");
                } else {
                    System.out.println("No record found with ID " + id);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format.");
        }
    }
}