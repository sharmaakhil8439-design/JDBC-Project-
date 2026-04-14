import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentManagementSystem extends JFrame {
    private JTextField nameField, ageField, classField, searchField;
    private JTable table;
    private DefaultTableModel model;

    public StudentManagementSystem() {
        setTitle("Student Management System");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ---------- Top panel (Form + Buttons) ----------
        JPanel inputPanel = new JPanel(new GridLayout(2, 5, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Student Details"));

        nameField = new JTextField();
        ageField = new JTextField();
        classField = new JTextField();

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");

        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Age:"));
        inputPanel.add(ageField);
        inputPanel.add(new JLabel("Class:"));
        inputPanel.add(classField);
        inputPanel.add(addButton);
        inputPanel.add(updateButton);
        inputPanel.add(deleteButton);

        // ---------- Search Panel ----------
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchField = new JTextField(15);
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Show All");
        searchPanel.add(new JLabel("Search by Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        // ---------- Table ----------
        model = new DefaultTableModel(new String[]{"ID", "Name", "Age", "Class"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        add(inputPanel, BorderLayout.NORTH);
        add(searchPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);

        // ---------- Button Actions ----------
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        searchButton.addActionListener(e -> searchStudent());
        refreshButton.addActionListener(e -> loadStudents());

        // ---------- Table Click Action ----------
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int i = table.getSelectedRow();
                if (i >= 0) {
                    nameField.setText(model.getValueAt(i, 1).toString());
                    ageField.setText(model.getValueAt(i, 2).toString());
                    classField.setText(model.getValueAt(i, 3).toString());
                }
            }
        });

        loadStudents();
        setVisible(true);
    }

    // ---------- CRUD Operations ----------

    private void loadStudents() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM students")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("class")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading data!");
            e.printStackTrace();
        }
    }

    private void addStudent() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String className = classField.getText().trim();

        if (name.isEmpty() || ageText.isEmpty() || className.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database not connected!");
                return;
            }

            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO students (name, age, class) VALUES (?, ?, ?)");
            stmt.setString(1, name);
            stmt.setInt(2, Integer.parseInt(ageText));
            stmt.setString(3, className);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Student added!");
            clearFields();
            loadStudents();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding student!\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateStudent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to update!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String className = classField.getText().trim();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE students SET name=?, age=?, class=? WHERE id=?")) {

            stmt.setString(1, name);
            stmt.setInt(2, Integer.parseInt(ageText));
            stmt.setString(3, className);
            stmt.setInt(4, id);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student updated!");
            clearFields();
            loadStudents();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating student!");
            e.printStackTrace();
        }
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to delete!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this student?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM students WHERE id=?")) {

                stmt.setInt(1, id);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student deleted!");
                clearFields();
                loadStudents();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting student!");
                e.printStackTrace();
            }
        }
    }

    private void searchStudent() {
        String keyword = searchField.getText().trim();
        model.setRowCount(0);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM students WHERE name LIKE ?")) {

            stmt.setString(1, "%" + keyword + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("class")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching student!");
            e.printStackTrace();
        }
    }

    private void clearFields() {
        nameField.setText("");
        ageField.setText("");
        classField.setText("");
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentManagementSystem::new);
    }
}