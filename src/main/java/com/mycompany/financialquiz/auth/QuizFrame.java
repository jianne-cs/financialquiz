/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.financialquiz.auth;

import com.mycompany.financialquiz.quiz.Question;
import com.mycompany.financialquiz.quiz.QuestionLoader;
import com.mycompany.financialquiz.quiz.QuizEngine;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class QuizFrame extends JFrame implements ActionListener {
    private QuizEngine quizEngine;
    private int userId;
    private String username;
    private JLabel questionLabel;
    private JButton[] optionButtons;
    private JLabel feedbackLabel;
    private JLabel scoreLabel;
    private JLabel timerLabel;
    private Timer timer;
    private int timeLeft = 20;

    public QuizFrame(int userId, String username1) {
        this.userId = userId;
        this.username = username;
        setTitle("Financial Literacy Quiz");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        showWelcomeMessage();
        List<Question> questions = QuestionLoader.loadQuestions();
        this.quizEngine = new QuizEngine(questions);
        initializeUI();
        displayNextQuestion();
    }

    private void showWelcomeMessage() {
        ImageIcon icon = new ImageIcon("src/main/resources/FLT.png");
        Image image = icon.getImage().getScaledInstance(700, 900, Image.SCALE_SMOOTH);
        icon = new ImageIcon(image);

        String welcomeMessage = "<html><div style='width: 350px; padding: 10px;'>" +
                "<h2 style='text-align: center;'>Financial Literacy Quiz</h2>" +
                "<p>This quiz will test your knowledge of personal finance concepts.</p>" +
                "<p><b>Quiz Structure:</b></p>" +
                "<ul>" +
                "<li><b>21 questions</b> total</li>" +
                "<li><font color='green'>7 EASY</font> questions</li>" +
                "<li><font color='orange'>7 MEDIUM</font> questions</li>" +
                "<li><font color='red'>7 HARD</font> questions</li>" +
                "</ul>" +
                "<p>You'll have <b>20 seconds</b> per question.</p>" +
                "<p style='text-align: center;'><b>Good luck!</b></p>" +
                "</div></html>";

        JOptionPane.showMessageDialog(
            null,
            welcomeMessage,
            "Welcome to the Quiz",
            JOptionPane.PLAIN_MESSAGE,
            icon
        );
    }

    private void initializeUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new GridLayout(1, 2));
        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        timerLabel = new JLabel("Time: 20", SwingConstants.CENTER);
        topPanel.add(scoreLabel);
        topPanel.add(timerLabel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel centerContainer = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        
        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setMaximumSize(new Dimension(600, 100));
        questionPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        questionLabel = new JLabel("", SwingConstants.CENTER);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        questionPanel.add(questionLabel, BorderLayout.CENTER);
        contentPanel.add(questionPanel);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setMaximumSize(new Dimension(400, 250));
        
        optionButtons = new JButton[4];
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JButton();
            optionButtons[i].setAlignmentX(Component.CENTER_ALIGNMENT);
            optionButtons[i].setMaximumSize(new Dimension(380, 50));
            optionButtons[i].setPreferredSize(new Dimension(380, 50));
            optionButtons[i].addActionListener(this);
            buttonPanel.add(optionButtons[i]);
            if (i < 3) {
                buttonPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        
        contentPanel.add(buttonPanel);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        centerContainer.add(contentPanel, gbc);
        
        mainPanel.add(centerContainer, BorderLayout.CENTER);

        feedbackLabel = new JLabel("", SwingConstants.CENTER);
        feedbackLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        mainPanel.add(feedbackLabel, BorderLayout.SOUTH);

        add(mainPanel);

        timer = new Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("Time: " + timeLeft);
            if (timeLeft <= 0) {
                timer.stop();
                processAnswer(-1);
            }
        });
    }

    private void displayNextQuestion() {
        if (quizEngine.hasNextQuestion()) {
            Question current = quizEngine.getCurrentQuestion();
            questionLabel.setText(current.getQuestionText());

            String[] options = current.getOptions();
            for (int i = 0; i < 4; i++) {
                optionButtons[i].setText(options[i]);
                optionButtons[i].setEnabled(true);
            }

            feedbackLabel.setText("");
            timeLeft = 20;
            timerLabel.setText("Time: " + timeLeft);
            timer.start();
        } else {
            int score = quizEngine.getScore();
            saveScore(score);
            showResultsScreen(score);
        }
    }

    private void saveScore(int score) {
        try {
            Connection conn = DBConnection.getConnection();
            String query = "INSERT INTO scores (user_id, score) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setInt(2, score);
            stmt.executeUpdate();
            conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void showResultsScreen(int finalScore) {
    getContentPane().removeAll();
    
    JPanel mainPanel = new JPanel(new BorderLayout());
    mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    
    // Results title
    JLabel titleLabel = new JLabel("Quiz Results", SwingConstants.CENTER);
    titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
    mainPanel.add(titleLabel, BorderLayout.NORTH);
    
    // Center panel with score and records
    JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
    
    // Score display
    JPanel scorePanel = new JPanel();
    scorePanel.setLayout(new BoxLayout(scorePanel, BoxLayout.Y_AXIS));
    scorePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
    
    JLabel scoreText = new JLabel("Your Score: " + finalScore + " / 21");
    scoreText.setFont(new Font("Arial", Font.BOLD, 20));
    scoreText.setAlignmentX(Component.CENTER_ALIGNMENT);
    scorePanel.add(scoreText);
    
    JLabel congratsText = new JLabel(getCongratsMessage(finalScore));
    congratsText.setFont(new Font("Arial", Font.PLAIN, 16));
    congratsText.setAlignmentX(Component.CENTER_ALIGNMENT);
    scorePanel.add(Box.createRigidArea(new Dimension(0, 10)));
    scorePanel.add(congratsText);
    
    centerPanel.add(scorePanel, BorderLayout.NORTH);
    
    // Records table
    JPanel recordsPanel = new JPanel(new BorderLayout());
    recordsPanel.setBorder(BorderFactory.createTitledBorder("Your Quiz History"));
    
    String[] columnNames = {"Username", "Date", "Score"};
    Object[][] data = getScoreHistory();
    
    JTable recordsTable = new JTable(data, columnNames);
    JScrollPane scrollPane = new JScrollPane(recordsTable);
    recordsPanel.add(scrollPane, BorderLayout.CENTER);
    
    centerPanel.add(recordsPanel, BorderLayout.CENTER);
    mainPanel.add(centerPanel, BorderLayout.CENTER);
    
    // Button panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
    
    // Try Again Button
    JButton tryAgainButton = new JButton("Try Again");
    tryAgainButton.addActionListener(e -> {
        this.dispose();
        new QuizFrame(userId, username).setVisible(true);
    });
    
    // Log Out Button
    JButton logoutButton = new JButton("Log Out");
    logoutButton.addActionListener(e -> {
        this.dispose();
        new LoginFrame().setVisible(true);
    });
    
    // Exit Button
    JButton exitButton = new JButton("Exit");
    exitButton.addActionListener(e -> {
        System.exit(0);
    });
    
    buttonPanel.add(tryAgainButton);
    buttonPanel.add(logoutButton);
    buttonPanel.add(exitButton);
    mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    
    add(mainPanel);
    revalidate();
    repaint();
}

private Object[][] getScoreHistory() {
    try {
        Connection conn = DBConnection.getConnection();
        String query = "SELECT u.username, date_format(s.timestamp, '%Y-%m-%d %H:%i') as date, s.score " +
                      "FROM scores s JOIN users u ON s.user_id = u.id " +
                      "WHERE s.user_id = ? ORDER BY s.timestamp DESC";
        PreparedStatement stmt = conn.prepareStatement(query, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        stmt.setInt(1, userId);
        
        ResultSet rs = stmt.executeQuery();
        
        // Get row count
        rs.last();
        int rowCount = rs.getRow();
        rs.beforeFirst();
        
        Object[][] data = new Object[rowCount][3];
        int i = 0;
        while (rs.next()) {
            data[i][0] = rs.getString("username");
            data[i][1] = rs.getString("date");
            data[i][2] = rs.getInt("score");
            i++;
        }
        
        conn.close();
        return data;
    } catch (SQLException ex) {
        ex.printStackTrace();
        return new Object[][] {{"Error loading history", "", ""}};
    }
}
    
    private String getCongratsMessage(int score) {
        double percentage = (double) score / 21 * 100;
        if (percentage >= 21) return "Excellent! You're a financial expert!";
        if (percentage >= 10) return "Great job! You have good financial knowledge.";
        if (percentage >= 5) return "Good effort! Keep learning about personal finance.";
        return "Keep practicing! Financial literacy is important.";
    }
    

    @Override
    public void actionPerformed(ActionEvent e) {
        timer.stop();
        for (int i = 0; i < 4; i++) {
            if (e.getSource() == optionButtons[i]) {
                processAnswer(i);
                break;
            }
        }
    }

    private void processAnswer(int selectedOption) {
        boolean isCorrect = quizEngine.checkAnswer(selectedOption);
        Question currentQuestion = quizEngine.getCurrentQuestion();
        
        String message = "<html><body><p style='width: 300px;'>" +
                       "<b>" + (isCorrect ? "Correct!" : "Wrong!") + "</b><br><br>" +
                       currentQuestion.getFeedback() + "</p></body></html>";
        
        Object[] options = {"Next Question"};
        
        JOptionPane.showOptionDialog(
            this,
            message,
            isCorrect ? "Good Job!" : "Incorrect Answer",
            JOptionPane.DEFAULT_OPTION,
            isCorrect ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE,
            null,
            options,
            options[0]
        );
        
        feedbackLabel.setText(isCorrect ? "Correct!" : "Wrong!");
        scoreLabel.setText("Score: " + quizEngine.getScore());

        for (JButton button : optionButtons) {
            button.setEnabled(false);
        }
        
        quizEngine.nextQuestion();
        displayNextQuestion();
    }
}