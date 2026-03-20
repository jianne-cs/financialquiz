/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.financialquiz.quiz;

/*
 * 
 *
 * @author ADMIN
 */


import java.util.List;

public class QuizEngine {

    private List<Question> questions;
    private int currentQuestionIndex;
    private int score;

    public QuizEngine(List<Question> questions) {
        this.questions = questions;
        this.currentQuestionIndex = 0;
        this.score = 0;
    }

    public boolean hasNextQuestion() {
        return currentQuestionIndex < questions.size();
    }

    public Question getCurrentQuestion() {
        return questions.get(currentQuestionIndex);
    }

    public boolean checkAnswer(int selectedOption) {
        if (selectedOption < 0 || selectedOption >= 4) {
            return false;
        }

        char selectedAnswer = (char) ('A' + selectedOption);
        boolean isCorrect = selectedAnswer == getCurrentQuestion().getCorrectAnswer();
        if (isCorrect) {
            score++;
        }
        return isCorrect;
    }

    public void nextQuestion() {
        currentQuestionIndex++;
    }

    public int getScore() {
        return score;
    }

    public String getTotalQuestions() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public int getCurrentQuestionIndex() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
