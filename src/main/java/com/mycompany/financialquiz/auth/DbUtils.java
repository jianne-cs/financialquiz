/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.financialquiz.auth;

/**
 *
 * @author ADMIN
 */




import javax.swing.table.*;
import java.sql.*;

public class DbUtils {
    public static TableModel resultSetToTableModel(ResultSet rs) {
        try {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            // Get column names
            String[] columnNames = new String[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                columnNames[i-1] = metaData.getColumnName(i);
            }

            // Get all data
            Object[][] data = {};
            if (rs.last()) {
                int rowCount = rs.getRow();
                data = new Object[rowCount][columnCount];
                rs.beforeFirst();
                
                int row = 0;
                while (rs.next()) {
                    for (int col = 0; col < columnCount; col++) {
                        data[row][col] = rs.getObject(col + 1);
                    }
                    row++;
                }
            }

            return new DefaultTableModel(data, columnNames) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false; // Make table cells non-editable
                }
            };
        } catch (SQLException e) {
            e.printStackTrace();
            return new DefaultTableModel();
        }
    }
}