/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.financialquiz.auth;

/*
 *
 * @author ADMIN
 */


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.sql.*;




public class LoginFrame extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JButton loginButton;
    private final JButton registerButton;

    public LoginFrame() {
        setTitle("Financial Literacy Quiz - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        loginButton = new JButton("Login");
        loginButton.addActionListener(this);
        panel.add(loginButton);

        registerButton = new JButton("Register");
        registerButton.addActionListener(this);
        panel.add(registerButton);

        add(panel);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            try {
                try (Connection conn = DBConnection.getConnection()) {
                    String query = "SELECT * FROM users WHERE username = ? AND password = ?";
                    PreparedStatement stmt = conn.prepareStatement(query);
                    stmt.setString(1, usernameField.getText());
                    stmt.setString(2, new String(passwordField.getPassword()));
                    
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        // Successful login
                        if (rs.getBoolean("is_admin")) {
                            new AdminDashboard().setVisible(true);
                        } else {
                            String username = null;
                            new QuizFrame(rs.getInt("id"), username).setVisible(true);
                        }
                        this.dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Invalid username or password");
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error");
            }
        } else if (e.getSource() == registerButton) {
            new RegistrationFrame().setVisible(true);
            this.dispose();
        }
    }
}
