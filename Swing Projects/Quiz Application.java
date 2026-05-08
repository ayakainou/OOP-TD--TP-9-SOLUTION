import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Collections;

public class QuizApp extends JFrame {

    // ---- Data ----
    static class Question {
        String text;
        String[] options;
        int correct; // index of correct option

        Question(String text, String[] options, int correct) {
            this.text = text;
            this.options = options;
            this.correct = correct;
        }
    }

    private final ArrayList<Question> allQuestions = new ArrayList<>();
    private ArrayList<Question> questions;
    private int current = 0;
    private int score = 0;
    private int timeLeft = 20;
    private Timer questionTimer;

    // UI components
    private JLabel questionNumberLabel;
    private JLabel questionLabel;
    private JRadioButton[] options;
    private ButtonGroup btnGroup;
    private JButton nextBtn;
    private JLabel timerLabel;
    private JProgressBar progressBar;
    private JPanel optionsPanel;
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JPanel cards;
    private JTextArea resultArea;

    // Colors
    private final Color BG = new Color(18, 22, 36);
    private final Color CARD_BG = new Color(28, 33, 52);
    private final Color ACCENT = new Color(100, 149, 237);
    private final Color CORRECT = new Color(52, 199, 89);
    private final Color WRONG = new Color(255, 69, 58);
    private final Color TEXT = Color.WHITE;
    private final Color SUBTEXT = new Color(170, 180, 210);

    public QuizApp() {
        loadQuestions();
        setTitle("Java Quiz");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 530);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setBackground(BG);

        cards.add(buildStartScreen(), "START");
        cards.add(buildQuizScreen(), "QUIZ");
        cards.add(buildResultScreen(), "RESULT");

        add(cards);
        cardLayout.show(cards, "START");
        setVisible(true);
    }

    private void loadQuestions() {
        allQuestions.add(new Question("What is the default value of an int in Java?",
            new String[]{"0", "null", "-1", "undefined"}, 0));
        allQuestions.add(new Question("Which keyword is used to inherit a class in Java?",
            new String[]{"implements", "extends", "inherits", "super"}, 1));
        allQuestions.add(new Question("What does JVM stand for?",
            new String[]{"Java Virtual Machine", "Java Variable Method", "Java Visual Manager", "Java Value Module"}, 0));
        allQuestions.add(new Question("Which of these is NOT a Java primitive type?",
            new String[]{"int", "boolean", "String", "char"}, 2));
        allQuestions.add(new Question("What is the parent class of all classes in Java?",
            new String[]{"Class", "Base", "Object", "Root"}, 2));
        allQuestions.add(new Question("Which symbol is used for single-line comments in Java?",
            new String[]{"#", "//", "/*", "--"}, 1));
        allQuestions.add(new Question("Which interface must a class implement to be a thread?",
            new String[]{"Runnable", "Threadable", "Executable", "Concurrent"}, 0));
        allQuestions.add(new Question("What is the size of a 'long' in Java?",
            new String[]{"32 bits", "16 bits", "64 bits", "128 bits"}, 2));
        allQuestions.add(new Question("Which collection does NOT allow duplicates?",
            new String[]{"ArrayList", "LinkedList", "HashSet", "Vector"}, 2));
        allQuestions.add(new Question("What does 'final' keyword mean when applied to a variable?",
            new String[]{"It is static", "It cannot be reassigned", "It is private", "It is abstract"}, 1));
    }

    // ---- Start Screen ----
    private JPanel buildStartScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));

        JLabel title = new JLabel("Java OOP Quiz");
        title.setFont(new Font("SansSerif", Font.BOLD, 38));
        title.setForeground(ACCENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("10 questions · 20 seconds each");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 15));
        sub.setForeground(SUBTEXT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton startBtn = createStyledButton("Start Quiz →", ACCENT);
        startBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        startBtn.addActionListener(e -> startQuiz());

        card.add(title);
        card.add(Box.createVerticalStrut(12));
        card.add(sub);
        card.add(Box.createVerticalStrut(40));
        card.add(startBtn);

        panel.add(card);
        return panel;
    }

    // ---- Quiz Screen ----
    private JPanel buildQuizScreen() {
        mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        // Top row: question number + timer
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(BG);
        topRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        questionNumberLabel = new JLabel("Question 1 / 10");
        questionNumberLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        questionNumberLabel.setForeground(SUBTEXT);

        timerLabel = new JLabel("⏱ 20s");
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        timerLabel.setForeground(ACCENT);

        progressBar = new JProgressBar(0, 10);
        progressBar.setValue(0);
        progressBar.setStringPainted(false);
        progressBar.setBackground(new Color(40, 45, 65));
        progressBar.setForeground(ACCENT);
        progressBar.setPreferredSize(new Dimension(0, 6));

        JPanel topLeft = new JPanel(new BorderLayout(0, 6));
        topLeft.setBackground(BG);
        topLeft.add(questionNumberLabel, BorderLayout.NORTH);
        topLeft.add(progressBar, BorderLayout.SOUTH);

        topRow.add(topLeft, BorderLayout.CENTER);
        topRow.add(timerLabel, BorderLayout.EAST);

        // Question card
        JPanel qCard = new JPanel(new BorderLayout());
        qCard.setBackground(CARD_BG);
        qCard.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        questionLabel = new JLabel("<html><body style='width:500px'>Question text</body></html>");
        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        questionLabel.setForeground(TEXT);

        qCard.add(questionLabel, BorderLayout.CENTER);

        // Options panel
        optionsPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        optionsPanel.setBackground(BG);
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(18, 0, 18, 0));

        options = new JRadioButton[4];
        btnGroup = new ButtonGroup();
        String[] letters = {"A", "B", "C", "D"};

        for (int i = 0; i < 4; i++) {
            final int idx = i;
            options[i] = new JRadioButton();
            styleOption(options[i], letters[i]);
            btnGroup.add(options[i]);
            optionsPanel.add(options[i]);
        }

        // Next button
        nextBtn = createStyledButton("Next →", ACCENT);
        nextBtn.addActionListener(e -> checkAnswer());

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomRow.setBackground(BG);
        bottomRow.add(nextBtn);

        mainPanel.add(topRow, BorderLayout.NORTH);
        mainPanel.add(qCard, BorderLayout.CENTER);
        mainPanel.add(optionsPanel, BorderLayout.CENTER);

        JPanel centerGroup = new JPanel(new BorderLayout());
        centerGroup.setBackground(BG);
        centerGroup.add(qCard, BorderLayout.NORTH);
        centerGroup.add(optionsPanel, BorderLayout.CENTER);
        centerGroup.add(bottomRow, BorderLayout.SOUTH);

        mainPanel.add(topRow, BorderLayout.NORTH);
        mainPanel.add(centerGroup, BorderLayout.CENTER);

        return mainPanel;
    }

    private void styleOption(JRadioButton rb, String letter) {
        rb.setFont(new Font("SansSerif", Font.PLAIN, 15));
        rb.setForeground(TEXT);
        rb.setBackground(new Color(35, 40, 62));
        rb.setOpaque(true);
        rb.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 65, 95), 1),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ---- Result Screen ----
    private JPanel buildResultScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JLabel resultTitle = new JLabel("Quiz Complete!");
        resultTitle.setFont(new Font("SansSerif", Font.BOLD, 32));
        resultTitle.setForeground(CORRECT);
        resultTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultArea.setForeground(SUBTEXT);
        resultArea.setBackground(CARD_BG);
        resultArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        resultArea.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton restartBtn = createStyledButton("↺ Restart Quiz", ACCENT);
        restartBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        restartBtn.addActionListener(e -> startQuiz());

        card.add(resultTitle);
        card.add(Box.createVerticalStrut(20));
        card.add(resultArea);
        card.add(Box.createVerticalStrut(25));
        card.add(restartBtn);

        panel.add(card);
        return panel;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 45));
        return btn;
    }

    // ---- Game Logic ----
    private void startQuiz() {
        questions = new ArrayList<>(allQuestions);
        Collections.shuffle(questions);
        current = 0;
        score = 0;
        loadQuestion();
        cardLayout.show(cards, "QUIZ");
    }

    private void loadQuestion() {
        if (current >= questions.size()) { showResults(); return; }

        Question q = questions.get(current);
        questionNumberLabel.setText("Question " + (current + 1) + " / " + questions.size());
        progressBar.setValue(current);
        questionLabel.setText("<html><body style='width:500px'>" + q.text + "</body></html>");

        // Shuffle option indices for display
        btnGroup.clearSelection();
        ArrayList<Integer> indices = new ArrayList<>();
        for (int i = 0; i < q.options.length; i++) indices.add(i);
        Collections.shuffle(indices);

        String[] letters = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            int origIdx = indices.get(i);
            options[i].setText(letters[i] + ".  " + q.options[origIdx]);
            options[i].putClientProperty("origIdx", origIdx);
            options[i].setBackground(new Color(35, 40, 62));
            options[i].setEnabled(true);
        }
        nextBtn.setEnabled(true);
        startTimer();
    }

    private void startTimer() {
        if (questionTimer != null) questionTimer.stop();
        timeLeft = 20;
        timerLabel.setForeground(ACCENT);
        timerLabel.setText("⏱ 20s");
        questionTimer = new Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("⏱ " + timeLeft + "s");
            if (timeLeft <= 5) timerLabel.setForeground(WRONG);
            if (timeLeft <= 0) {
                questionTimer.stop();
                highlightAnswer(null);
            }
        });
        questionTimer.start();
    }

    private void checkAnswer() {
        if (questionTimer != null) questionTimer.stop();
        JRadioButton selected = null;
        for (JRadioButton rb : options) {
            if (rb.isSelected()) { selected = rb; break; }
        }
        if (selected == null && timeLeft > 0) {
            JOptionPane.showMessageDialog(this, "Please select an answer!", "No Selection", JOptionPane.WARNING_MESSAGE);
            if (questionTimer != null) questionTimer.start();
            return;
        }
        highlightAnswer(selected);
    }

    private void highlightAnswer(JRadioButton selected) {
        Question q = questions.get(current);
        for (JRadioButton rb : options) {
            rb.setEnabled(false);
            int origIdx = (int) rb.getClientProperty("origIdx");
            if (origIdx == q.correct) {
                rb.setBackground(new Color(30, 80, 50));
                rb.setForeground(CORRECT);
            } else if (rb == selected) {
                rb.setBackground(new Color(80, 30, 30));
                rb.setForeground(WRONG);
            }
        }
        if (selected != null) {
            int selIdx = (int) selected.getClientProperty("origIdx");
            if (selIdx == q.correct) score++;
        }
        nextBtn.setEnabled(true);
        nextBtn.setText(current + 1 < questions.size() ? "Next →" : "Finish");

        // Auto-advance after 1.5s
        Timer advanceTimer = new Timer(1500, ev -> {
            current++;
            nextBtn.setText("Next →");
            loadQuestion();
        });
        advanceTimer.setRepeats(false);
        advanceTimer.start();
        nextBtn.setEnabled(false);
    }

    private void showResults() {
        if (questionTimer != null) questionTimer.stop();
        progressBar.setValue(questions.size());
        double pct = (score * 100.0) / questions.size();
        String grade = pct >= 90 ? "Excellent! 🏆" : pct >= 70 ? "Good Job! 👍" : pct >= 50 ? "Keep Practicing 📚" : "Try Again 💪";

        resultArea.setText(
            "  Score:  " + score + " / " + questions.size() + "\n" +
            "  Percentage:  " + String.format("%.0f", pct) + "%\n\n" +
            "  " + grade
        );
        cardLayout.show(cards, "RESULT");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(QuizApp::new);
    }
}