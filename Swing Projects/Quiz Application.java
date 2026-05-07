import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class QuizApp extends JFrame implements ActionListener {

    String[] questions = {
            "What is Java?",
            "Which company developed Java?",
            "Which keyword creates object?"
    };

    String[][] options = {
            {"Programming Language", "Database", "Browser", "OS"},
            {"Microsoft", "Apple", "Sun Microsystems", "Google"},
            {"make", "new", "class", "void"}
    };

    int[] answers = {0, 2, 1};

    int currentQuestion = 0;
    int score = 0;

    JLabel questionLabel;
    JRadioButton[] choices = new JRadioButton[4];
    ButtonGroup group;
    JButton nextButton;

    QuizApp() {
        setTitle("Quiz Application");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        questionLabel = new JLabel();
}

public class Main {
    public static void main(String[] args) {
        QuizApp.main(args);
    }
}