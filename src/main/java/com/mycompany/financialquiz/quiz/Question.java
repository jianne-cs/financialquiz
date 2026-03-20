/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.financialquiz.quiz;

/**
 *
 * @author ADMIN
 */


public class Question {
    private final int id;
    private final String level;
    private final String category;
    private final String questionText;
    private final String[] options;
    private final char correctAnswer;
    private final String feedback;
    
    public Question(int id, String level, String category, String questionText, 
                   String optionA, String optionB, String optionC, String optionD, 
                   char correctAnswer, String feedback) {
        this.id = id;
        this.level = level;
        this.category = category;
        this.questionText = questionText;
        this.options = new String[]{optionA, optionB, optionC, optionD};
        this.correctAnswer = correctAnswer;
        this.feedback = feedback;
    }

    public Question(String easy, String savings, String with_a_P10000_monthly_allowance_how_much_, String[] string, int i, String always_pay_yourself_first_Save_at_least_2) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
    // Getters
    public int getId() { return id; }
    public String getLevel() { return level; }
    public String getCategory() { return category; }
    public String getQuestionText() { return questionText; }
    public String[] getOptions() { return options; }
    public char getCorrectAnswer() { return correctAnswer; }
    public String getFeedback() { return feedback; }

    public int getDifficulty() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}