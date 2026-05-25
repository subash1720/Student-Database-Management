import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class StudentDatabaseApp {
    private JTextField nameField, usnField, emailField;
    private JButton addButton, showButton, clearButton;
    private Connection conn;

    public StudentDatabaseApp() {
        JFrame frame = new JFrame("Student Details");
        frame.setSize(400, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(5, 2, 10, 10));
        frame.getContentPane().setBackground(new Color(230, 240, 255)); // Light blue background

        // Labels with color
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setForeground(new Color(0, 70, 130));  // Dark Blue
        frame.add(nameLabel);
        nameField = new JTextField(10);
        frame.add(nameField);

        JLabel usnLabel = new JLabel("USN:");
        usnLabel.setForeground(new Color(0, 70, 130));
        frame.add(usnLabel);
        usnField = new JTextField(10);
        frame.add(usnField);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setForeground(new Color(0, 70, 130));
        frame.add(emailLabel);
        emailField = new JTextField(10);
        frame.add(emailField);

        // Buttons panel to hold buttons with spacing
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(230, 240, 255)); // match background
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 5));

        addButton = new JButton("Add Details");
        addButton.setBackground(new Color(0, 120, 215));
        addButton.setForeground(Color.WHITE);
        buttonPanel.add(addButton);

        showButton = new JButton("Show All Details");
        showButton.setBackground(new Color(0, 120, 215));
        showButton.setForeground(Color.WHITE);
        buttonPanel.add(showButton);

        clearButton = new JButton("Clear Table");
        clearButton.setBackground(new Color(220, 53, 69)); // Red color
        clearButton.setForeground(Color.WHITE);
        buttonPanel.add(clearButton);

        frame.add(new JLabel(""));  // Empty label for grid alignment
        frame.add(buttonPanel);

        connectDatabase();

        addButton.addActionListener(e -> addStudentDetails());
        showButton.addActionListener(e -> openDetailsWindow());
        clearButton.addActionListener(e -> clearTable());

        frame.setVisible(true);
    }

    private void connectDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // load driver explicitly
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/students", "root", "subbu@123");
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS student_data (name VARCHAR(50), usn VARCHAR(20) PRIMARY KEY, email VARCHAR(50))");
            System.out.println("Connected to database.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addStudentDetails() {
        try {
            String sql = "INSERT INTO student_data (name, usn, email) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, nameField.getText());
            stmt.setString(2, usnField.getText());
            stmt.setString(3, emailField.getText());
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Details Added!");
            // Clear inputs after adding
            nameField.setText("");
            usnField.setText("");
            emailField.setText("");
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(null, "USN already exists. Please use a unique USN.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openDetailsWindow() {
        JFrame detailsFrame = new JFrame("All Student Records");
        detailsFrame.setSize(500, 300);

        String[] columnNames = {"Name", "USN", "Email"};
        String[][] data = fetchStudentData();

        JTable table = new JTable(data, columnNames);
        table.setFillsViewportHeight(true);
        table.setBackground(new Color(240, 248, 255)); // Alice Blue for table
        JScrollPane scrollPane = new JScrollPane(table);

        detailsFrame.add(scrollPane);
        detailsFrame.setLocationRelativeTo(null);
        detailsFrame.setVisible(true);
    }

    private String[][] fetchStudentData() {
        try {
            String sql = "SELECT * FROM student_data";
            PreparedStatement stmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            ResultSet rs = stmt.executeQuery();

            rs.last();
            int rowCount = rs.getRow();
            rs.beforeFirst();

            if (rowCount == 0) {
                return new String[][]{{"No data available", "", ""}};
            }

            String[][] data = new String[rowCount][3];
            int i = 0;

            while (rs.next()) {
                data[i][0] = rs.getString("name");
                data[i][1] = rs.getString("usn");
                data[i][2] = rs.getString("email");
                i++;
            }
            return data;
        } catch (Exception e) {
            e.printStackTrace();
            return new String[][]{{"Error fetching data", "", ""}};
        }
    }

    private void clearTable() {
        int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to clear all records?", "Confirm Clear", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String sql = "DELETE FROM student_data";
                PreparedStatement stmt = conn.prepareStatement(sql);
                int deletedRows = stmt.executeUpdate();
                JOptionPane.showMessageDialog(null, deletedRows + " records deleted.");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Failed to clear table.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentDatabaseApp::new);
    }
}
