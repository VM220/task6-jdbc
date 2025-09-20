package com.example;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DatabaseManager {

    public static void main(String[] args) {
        try (Connection conn = createConnection()) {
            if (conn == null) {
                return; // Stop if connection failed
            }
            System.out.println("✅ Connection Successful!");

            // Insert a new user to test
            insertUser(conn, "Hannah", "hannah@example.com");

            // Fetch and display all users
            getAllUsers(conn);

        } catch (SQLException e) {
            System.err.println("❌ Database operation failed!");
            e.printStackTrace();
        }
    }

    public static Connection createConnection() throws SQLException {
        Properties props = loadProperties();
        if (props == null) {
            throw new SQLException("Could not load database properties.");
        }
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");
        return DriverManager.getConnection(url, user, password);
    }

    public static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = DatabaseManager.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                System.out.println("Error: db.properties file not found in resources folder.");
                return null;
            }
            props.load(input);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
        return props;
    }

    public static void insertUser(Connection conn, String name, String email) throws SQLException {
        System.out.println("\nInserting a new user...");
        String sql = "INSERT INTO users (name, email) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            if (pstmt.executeUpdate() > 0) {
                System.out.printf("User '%s' was inserted successfully.%n", name);
            }
        }
    }

    public static void getAllUsers(Connection conn) throws SQLException {
        System.out.println("\n--- Current Users in Database ---");
        String sql = "SELECT id, name, email FROM users";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("ID: %d, Name: %s, Email: %s%n",
                        rs.getInt("id"), rs.getString("name"), rs.getString("email"));
            }
        }
    }
}