/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.financialquiz.auth;

/*
 * 
 *
 * @author ADMIN
 */



import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;


public class AdminDashboard extends JFrame {

    private static final long serialVersionUID = 1L;
    private JTabbedPane tabbedPane;
    private JTable userTable;
    private JTable scoreTable;
    private JButton refreshButton;
    private JButton deleteUserButton;
    private JButton deleteScoreButton;
    private JButton saveButton;

    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        
        // User management tab
        JPanel userPanel = createUserPanel();
        tabbedPane.addTab("User Management", userPanel);
        
        // Score management tab
        JPanel scorePanel = createScorePanel();
        tabbedPane.addTab("Quiz Records", scorePanel);
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Bottom button panel with Refresh All and Logout
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        // Refresh All button on the left
        JPanel refreshPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        refreshButton = new JButton("Refresh All");
        refreshButton.addActionListener(e -> refreshTables());
        refreshPanel.add(refreshButton);
        bottomPanel.add(refreshPanel, BorderLayout.WEST);
        
        // Logout button on the right
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("Log Out");
        logoutButton.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });
        logoutPanel.add(logoutButton);
        bottomPanel.add(logoutPanel, BorderLayout.EAST);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        loadUserData();
        loadScoreData();
    }

    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] userColumns = {"ID", "Username", "Age", "Occupation", "Income", "Is Admin"};
        DefaultTableModel userModel = new DefaultTableModel(userColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column != 0; // Only ID is not editable
            }
        };
        userTable = new JTable(userModel);
        
        // Add delete button for users
        deleteUserButton = new JButton("Delete Selected User");
        deleteUserButton.addActionListener(e -> deleteSelectedUser());
        
        JPanel userButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        userButtonPanel.add(deleteUserButton);
        
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);
        panel.add(userButtonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JPanel createScorePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] scoreColumns = {"Score ID", "Username", "Score", "Date"};
        DefaultTableModel scoreModel = new DefaultTableModel(scoreColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Allow editing only for Score column (column index 2)
                return column == 2;
            }
        };
        scoreTable = new JTable(scoreModel);
        
        // Create button panel for score operations
        JPanel scoreButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // Delete Selected Record button
        deleteScoreButton = new JButton("Delete Selected Record");
        deleteScoreButton.addActionListener(e -> deleteSelectedScore());
        scoreButtonPanel.add(deleteScoreButton);
        
        // Save button
        saveButton = new JButton("Save Changes");
        saveButton.addActionListener(e -> saveScoreChanges());
        scoreButtonPanel.add(saveButton);
        
        panel.add(new JScrollPane(scoreTable), BorderLayout.CENTER);
        panel.add(scoreButtonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private void saveScoreChanges() {
        DefaultTableModel model = (DefaultTableModel) scoreTable.getModel();
        try (Connection conn = DBConnection.getConnection()) {
            for (int row = 0; row < model.getRowCount(); row++) {
                int scoreId = (Integer) model.getValueAt(row, 0);
                int newScore = Integer.parseInt(model.getValueAt(row, 2).toString());
                
                String query = "UPDATE scores SET score = ? WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, newScore);
                stmt.setInt(2, scoreId);
                stmt.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Changes saved successfully");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error saving changes: " + ex.getMessage());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid score value. Please enter a valid number.");
        }
        
    }
    
    private void loadUserData() {
        DefaultTableModel model = (DefaultTableModel) userTable.getModel();
        model.setRowCount(0); // Clear existing data
        
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT u.id, u.username, u.age, u.occupation, u.income, u.is_admin " +
                          "FROM users u ORDER BY u.id";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getObject("age"),
                    rs.getString("occupation"),
                    rs.getObject("income"),
                    rs.getBoolean("is_admin") ? "Yes" : "No"
                };
                model.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading user data: " + ex.getMessage());
        }
    }

    private void loadScoreData() {
        DefaultTableModel model = (DefaultTableModel) scoreTable.getModel();
        model.setRowCount(0); // Clear existing data
        
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT s.id as score_id, u.username, s.score, " +
                         "DATE_FORMAT(s.timestamp, '%Y-%m-%d %H:%i') as date " +
                         "FROM scores s JOIN users u ON s.user_id = u.id " +
                         "ORDER BY s.timestamp DESC";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("score_id"),
                    rs.getString("username"),
                    rs.getInt("score"),
                    rs.getString("date")
                };
                model.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading score data: " + ex.getMessage());
        }
    }

    private void deleteSelectedUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete");
            return;
        }

        int userId = (Integer) userTable.getValueAt(selectedRow, 0);
        String username = (String) userTable.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete user '" + username + "'?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                // First delete related scores to maintain referential integrity
                String deleteScores = "DELETE FROM scores WHERE user_id = ?";
                PreparedStatement stmt1 = conn.prepareStatement(deleteScores);
                stmt1.setInt(1, userId);
                stmt1.executeUpdate();
                
                // Then delete the user
                String deleteUser = "DELETE FROM users WHERE id = ?";
                PreparedStatement stmt2 = conn.prepareStatement(deleteUser);
                stmt2.setInt(1, userId);
                stmt2.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "User deleted successfully");
                loadUserData();
                loadScoreData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting user: " + ex.getMessage());
            }
        }
    }

    private void deleteSelectedScore() {
        int selectedRow = scoreTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record to delete");
            return;
        }

        int scoreId = (Integer) scoreTable.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this score record?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                String query = "DELETE FROM scores WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, scoreId);
                stmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Score record deleted successfully");
                loadScoreData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting score record: " + ex.getMessage());
            }
        }
    }

    private void refreshTables() {
        loadUserData();
        loadScoreData();
        JOptionPane.showMessageDialog(this, "Data refreshed successfully");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AdminDashboard dashboard = new AdminDashboard();
            dashboard.setVisible(true);
        });
    }
}