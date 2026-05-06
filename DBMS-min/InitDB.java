import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class InitDB {
    public static void main(String[] args) {
        // Connect to MySQL server WITHOUT specifying a database
        String URL = "jdbc:mysql://localhost:3306/";
        String USER = "root";
        String PASSWORD = "root"; // The password you set in DBConnection.java
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            Statement stmt = connection.createStatement();
            
            System.out.println("Creating database 'quiz_management'...");
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS quiz_management;");
            
            System.out.println("Using database 'quiz_management'...");
            stmt.executeUpdate("USE quiz_management;");
            
            System.out.println("Creating 'questions' table...");
            String createTableSQL = "CREATE TABLE IF NOT EXISTS questions (" +
                                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                                    "subject VARCHAR(255) NOT NULL," +
                                    "question_text TEXT NOT NULL," +
                                    "option_a VARCHAR(255) NOT NULL," +
                                    "option_b VARCHAR(255) NOT NULL," +
                                    "option_c VARCHAR(255) NOT NULL," +
                                    "option_d VARCHAR(255) NOT NULL," +
                                    "correct_answer CHAR(1) NOT NULL," +
                                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                                    ");";
            stmt.executeUpdate(createTableSQL);
            
            System.out.println("Database initialization completed successfully!");
            
            stmt.close();
            connection.close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
