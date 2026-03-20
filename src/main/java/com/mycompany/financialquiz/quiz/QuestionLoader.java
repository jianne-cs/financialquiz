/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.financialquiz.quiz;

import com.mycompany.financialquiz.auth.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class QuestionLoader {
    private static final Logger LOGGER = Logger.getLogger(QuestionLoader.class.getName());
    
    public static List<Question> loadQuestions() {
        return loadQuestions(10, "RAND()"); // Default: 10 random questions
    }
    
    public static List<Question> loadQuestions(int limit) {
        return loadQuestions(limit, "RAND()");
    }
    
    public static List<Question> loadQuestions(int limit, String orderBy) {
        List<Question> questions = new ArrayList<>();
        
        String sql = "SELECT * FROM questions ORDER BY " + orderBy + " LIMIT ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question(
                            rs.getInt("id"),
                            rs.getString("level"),
                            rs.getString("category"),
                            rs.getString("question_text"),
                            rs.getString("option_a"),
                            rs.getString("option_b"),
                            rs.getString("option_c"),
                            rs.getString("option_d"),
                            rs.getString("correct_answer").charAt(0),
                            rs.getString("feedback")
                    );
                    questions.add(question);
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error loading questions from database", ex);
            // Fallback to empty list or handle differently
        }
        
        return questions;
    }
    
    // Additional method to load questions by difficulty level
    public static List<Question> loadQuestionsByLevel(String level, int limit) {
        List<Question> questions = new ArrayList<>();
        
        String sql = "SELECT * FROM questions WHERE level = ? ORDER BY RAND() LIMIT ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, level);
            stmt.setInt(2, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question(
                            rs.getInt("id"),
                            rs.getString("level"),
                            rs.getString("category"),
                            rs.getString("question_text"),
                            rs.getString("option_a"),
                            rs.getString("option_b"),
                            rs.getString("option_c"),
                            rs.getString("option_d"),
                            rs.getString("correct_answer").charAt(0),
                            rs.getString("feedback")
                    );
                    questions.add(question);
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error loading questions by level", ex);
        }
        
        return questions;
    }
}