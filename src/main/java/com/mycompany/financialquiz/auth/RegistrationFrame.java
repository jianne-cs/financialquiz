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

public class RegistrationFrame extends JFrame implements ActionListener {

    private JTextField usernameField, ageField, occupationField, incomeField;
    private JPasswordField passwordField;
    private JButton registerButton;

    public RegistrationFrame() {
        setTitle("Financial Literacy Quiz - Register");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        panel.add(new JLabel("Age:"));
        ageField = new JTextField();
        panel.add(ageField);

        panel.add(new JLabel("Occupation:"));
        occupationField = new JTextField();
        panel.add(occupationField);

        panel.add(new JLabel("Monthly Income:"));
        incomeField = new JTextField();
        panel.add(incomeField);

        registerButton = new JButton("Register");
        registerButton.addActionListener(this);
        panel.add(registerButton);

        add(panel);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            Connection conn = DBConnection.getConnection();
            String query = "INSERT INTO users (username, password, age, occupation, income, is_admin) VALUES (?, ?, ?, ?, ?, false)";
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, usernameField.getText());
            stmt.setString(2, new String(passwordField.getPassword()));
            stmt.setInt(3, Integer.parseInt(ageField.getText()));
            stmt.setString(4, occupationField.getText());
            stmt.setDouble(5, Double.parseDouble(incomeField.getText()));

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Registration successful!");
                new LoginFrame().setVisible(true);
                this.dispose();
            }

            conn.close();
        } catch (SQLException | NumberFormatException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Registration failed");
        }
    }
}
