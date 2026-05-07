import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
# TD-TP 9: Graphical Programming in Java

## Complete Solutions (Swing + JavaFX)

# Part 1 — Swing Projects

---

# 1. Simple Drawing Board

## Project Structure

```text
DrawingBoard/
│── Main.java
│── DrawingBoard.java
```

## Main.java

```java
public class Main {
    public static void main(String[] args) {
        DrawingBoard.main(args);
    }
}
```

## Project Structure

```text
DrawingBoard/
│── DrawingBoard.java
```

---

## Complete Code: DrawingBoard.java

```java
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

public class DrawingBoard extends JFrame {

    private DrawPanel canvas;
    private JButton colorButton, clearButton;
    private JSlider sizeSlider;

    public DrawingBoard() {
        setTitle("Simple Drawing Board");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        canvas = new DrawPanel();

        JPanel topPanel = new JPanel();

        colorButton = new JButton("Choose Color");
        clearButton = new JButton("Clear");
        sizeSlider = new JSlider(1, 20, 5);

        topPanel.add(colorButton);
        topPanel.add(new JLabel("Brush Size:"));
        topPanel.add(sizeSlider);
        topPanel.add(clearButton);

        add(topPanel, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);

        colorButton.addActionListener(e -> {
            Color selected = JColorChooser.showDialog(null, "Select Color", Color.BLACK);
            if (selected != null) {
                canvas.setCurrentColor(selected);
            }
        });

        sizeSlider.addChangeListener(e -> {
            canvas.setBrushSize(sizeSlider.getValue());
        });

        clearButton.addActionListener(e -> {
            canvas.clearCanvas();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new DrawingBoard().setVisible(true);
        });
    }
}

class DrawPanel extends JPanel implements MouseMotionListener {

    private BufferedImage image;
    private Graphics2D g2;
    private int prevX, prevY;

    private Color currentColor = Color.BLACK;
    private int brushSize = 5;

    public DrawPanel() {
        setBackground(Color.WHITE);
        addMouseMotionListener(this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (image == null) {
            image = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            g2 = image.createGraphics();
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        g.drawImage(image, 0, 0, null);
    }

    public void setCurrentColor(Color color) {
        currentColor = color;
    }

    public void setBrushSize(int size) {
        brushSize = size;
    }

    public void clearCanvas() {
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());
        repaint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();

        g2.setColor(currentColor);
        g2.setStroke(new BasicStroke(brushSize));
        g2.drawLine(prevX, prevY, x, y);

        repaint();

        prevX = x;
        prevY = y;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        prevX = e.getX();
        prevY = e.getY();
    }
}
```

---

# 2. Interactive Calculator with Custom Design

## Project Structure

```text
Calculator/
│── Main.java
│── Calculator.java
```

## Main.java

```java
public class Main {
    public static void main(String[] args) {
        Calculator.main(args);
    }
}
```

## Complete Code: Calculator.java

```java
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Calculator extends JFrame implements ActionListener {

    JTextField textField;
    JButton[] numberButtons = new JButton[10];
    JButton addButton, subButton, mulButton, divButton;
    JButton decButton, equButton, delButton, clrButton;
    JPanel panel;

    Font font = new Font("Arial", Font.BOLD, 25);

    double num1 = 0, num2 = 0, result = 0;
    char operator;

    Calculator() {

        setTitle("Calculator");
        setSize(420, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        textField = new JTextField();
        textField.setBounds(50, 25, 300, 50);
        textField.setFont(font);
        textField.setEditable(false);

        addButton = new JButton("+");
        subButton = new JButton("-");
        mulButton = new JButton("*");
        divButton = new JButton("/");
        decButton = new JButton(".");
        equButton = new JButton("=");
        delButton = new JButton("Delete");
        clrButton = new JButton("Clear");

        JButton[] functionButtons = {
                addButton, subButton, mulButton, divButton,
                decButton, equButton, delButton, clrButton
        };

        for (JButton button : functionButtons) {
            button.addActionListener(this);
            button.setFont(font);
            button.setFocusable(false);
        }

        for (int i = 0; i < 10; i++) {
            numberButtons[i] = new JButton(String.valueOf(i));
            numberButtons[i].addActionListener(this);
            numberButtons[i].setFont(font);
            numberButtons[i].setFocusable(false);
        }

        delButton.setBounds(50, 430, 145, 50);
        clrButton.setBounds(205, 430, 145, 50);

        panel = new JPanel();
        panel.setBounds(50, 100, 300, 300);
        panel.setLayout(new GridLayout(4, 4, 10, 10));

        panel.add(numberButtons[1]);
        panel.add(numberButtons[2]);
        panel.add(numberButtons[3]);
        panel.add(addButton);

        panel.add(numberButtons[4]);
        panel.add(numberButtons[5]);
        panel.add(numberButtons[6]);
        panel.add(subButton);

        panel.add(numberButtons[7]);
        panel.add(numberButtons[8]);
        panel.add(numberButtons[9]);
        panel.add(mulButton);

        panel.add(decButton);
        panel.add(numberButtons[0]);
        panel.add(equButton);
        panel.add(divButton);

        add(panel);
        add(delButton);
        add(clrButton);
        add(textField);

        setVisible(true);
    }

    public static void main(String[] args) {
        new Calculator();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        for (int i = 0; i < 10; i++) {
            if (e.getSource() == numberButtons[i]) {
                textField.setText(textField.getText().concat(String.valueOf(i)));
            }
        }

        if (e.getSource() == decButton) {
            textField.setText(textField.getText().concat("."));
        }

        if (e.getSource() == addButton) {
            num1 = Double.parseDouble(textField.getText());
            operator = '+';
            textField.setText("");
        }

        if (e.getSource() == subButton) {
            num1 = Double.parseDouble(textField.getText());
            operator = '-';
            textField.setText("");
        }

        if (e.getSource() == mulButton) {
            num1 = Double.parseDouble(textField.getText());
            operator = '*';
            textField.setText("");
        }

        if (e.getSource() == divButton) {
            num1 = Double.parseDouble(textField.getText());
            operator = '/';
            textField.setText("");
        }

        if (e.getSource() == equButton) {
            num2 = Double.parseDouble(textField.getText());

            switch (operator) {
                case '+':
                    result = num1 + num2;
                    break;
                case '-':
                    result = num1 - num2;
                    break;
                case '*':
                    result = num1 * num2;
                    break;
                case '/':
                    result = num1 / num2;
                    break;
            }

            textField.setText(String.valueOf(result));
            num1 = result;
        }

        if (e.getSource() == clrButton) {
            textField.setText("");
        }

        if (e.getSource() == delButton) {
            String str = textField.getText();
            textField.setText("");
            for (int i = 0; i < str.length() - 1; i++) {
                textField.setText(textField.getText() + str.charAt(i));
            }
        }
    }
}
```

---

# 3. Snake Game

## Project Structure

```text
SnakeGame/
│── Main.java
│── SnakeGame.java
```

## Main.java

```java
public class Main {
    public static void main(String[] args) {
        SnakeGame.main(args);
    }
}
```

## Complete Code: SnakeGame.java

```java
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {

    final int WIDTH = 600;
    final int HEIGHT = 600;
    final int UNIT_SIZE = 25;
    final int GAME_UNITS = (WIDTH * HEIGHT) / UNIT_SIZE;
    final int DELAY = 100;

    final int x[] = new int[GAME_UNITS];
    final int y[] = new int[GAME_UNITS];

    int bodyParts = 6;
    int applesEaten;
    int appleX;
    int appleY;
    char direction = 'R';
    boolean running = false;
    Timer timer;
    Random random;

    SnakeGame() {
        random = new Random();
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        startGame();
    }

    public void startGame() {
        newApple();
        running = true;
        timer = new Timer(DELAY, this);
        timer.start();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (running) {
            g.setColor(Color.RED);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    g.setColor(Color.GREEN);
                } else {
                    g.setColor(new Color(45, 180, 0));
                }
                g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
            }

            g.setColor(Color.WHITE);
            g.setFont(new Font("Ink Free", Font.BOLD, 30));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Score: " + applesEaten,
                    (WIDTH - metrics.stringWidth("Score: " + applesEaten)) / 2,
                    g.getFont().getSize());
        } else {
            gameOver(g);
        }
    }

    public void newApple() {
        appleX = random.nextInt((int)(WIDTH / UNIT_SIZE)) * UNIT_SIZE;
        appleY = random.nextInt((int)(HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
    }

    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direction) {
            case 'U':
                y[0] -= UNIT_SIZE;
                break;
            case 'D':
                y[0] += UNIT_SIZE;
                break;
            case 'L':
                x[0] -= UNIT_SIZE;
                break;
            case 'R':
                x[0] += UNIT_SIZE;
                break;
        }
    }

    public void checkApple() {
        if ((x[0] == appleX) && (y[0] == appleY)) {
            bodyParts++;
            applesEaten++;
            newApple();
        }
    }

    public void checkCollisions() {
        for (int i = bodyParts; i > 0; i--) {
            if ((x[0] == x[i]) && (y[0] == y[i])) {
                running = false;
            }
        }

        if (x[0] < 0 || x[0] >= WIDTH || y[0] < 0 || y[0] >= HEIGHT) {
            running = false;
        }

        if (!running) {
            timer.stop();
        }
    }

    public void gameOver(Graphics g) {
        g.setColor(Color.RED);
        g.setFont(new Font("Ink Free", Font.BOLD, 50));
        FontMetrics metrics = getFontMetrics(g.getFont());

        g.drawString("Game Over",
                (WIDTH - metrics.stringWidth("Game Over")) / 2,
                HEIGHT / 2);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                if (direction != 'R') direction = 'L';
                break;
            case KeyEvent.VK_RIGHT:
                if (direction != 'L') direction = 'R';
                break;
            case KeyEvent.VK_UP:
                if (direction != 'D') direction = 'U';
                break;
            case KeyEvent.VK_DOWN:
                if (direction != 'U') direction = 'D';
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake Game");
        SnakeGame gamePanel = new SnakeGame();

        frame.add(gamePanel);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
```

---

# 4. Quiz Application

## Project Structure

```text
QuizApplication/
│── Main.java
│── QuizApp.java
```

## Main.java

```java
public class Main {
    public static void main(String[] args) {
        QuizApp.main(args);
    }
}
```

## Complete Code: QuizApp.java

```java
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
        questionLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel centerPanel = new JPanel(new GridLayout(4, 1));

        group = new ButtonGroup();

        for (int i = 0; i < 4; i++) {
            choices[i] = new JRadioButton();
            choices[i].setFont(new Font("Arial", Font.PLAIN, 18));
            group.add(choices[i]);
            centerPanel.add(choices[i]);
        }

        nextButton = new JButton("Next");
        nextButton.addActionListener(this);

        add(questionLabel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(nextButton, BorderLayout.SOUTH);

        loadQuestion();

        setVisible(true);
    }

    void loadQuestion() {
        questionLabel.setText(questions[currentQuestion]);

        for (int i = 0; i < 4; i++) {
            choices[i].setText(options[currentQuestion][i]);
        }

        group.clearSelection();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        for (int i = 0; i < 4; i++) {
            if (choices[i].isSelected()) {
                if (i == answers[currentQuestion]) {
                    score++;
                }
            }
        }

        currentQuestion++;

        if (currentQuestion < questions.length) {
            loadQuestion();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Quiz Finished! Your score: " + score + "/" + questions.length);
        }
    }

    public static void main(String[] args) {
        new QuizApp();
    }
}
```

---

# Part 2 — JavaFX Projects

# IMPORTANT

To run JavaFX projects:

1. Install JavaFX SDK
2. Add JavaFX library to IntelliJ or VS Code
3. VM Options:

```text
--module-path "PATH_TO_FX" --add-modules javafx.controls,javafx.fxml
```

---

# 1. Hospital Management System

## Project Structure

```text
HospitalManagement/
│── Main.java
│── HospitalManagement.java
│── Patient.java
```

## Main.java

```java
public class Main {
    public static void main(String[] args) {
        HospitalManagement.main(args);
    }
}
```

## Features

* Login Interface
* Patient Registration
* CRUD Operations
* TableView
* Alert Messages

---

## Complete Code: HospitalManagement.java

```java
import javafx.application.Application;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class HospitalManagement extends Application {

    TableView<Patient> table;
    ObservableList<Patient> patients;

    TextField idField, nameField, ageField;

    @Override
    public void start(Stage primaryStage) {

        // LOGIN
        Label loginLabel = new Label("Hospital Login");
        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Button loginButton = new Button("Login");

        VBox loginLayout = new VBox(10, loginLabel, username, password, loginButton);
        loginLayout.setAlignment(Pos.CENTER);

        Scene loginScene = new Scene(loginLayout, 300, 250);

        loginButton.setOnAction(e -> {
            if (username.getText().equals("admin") && password.getText().equals("1234")) {
                primaryStage.setScene(createMainScene());
            } else {
                showAlert("Invalid Login!");
            }
        });

        primaryStage.setScene(loginScene);
        primaryStage.setTitle("Hospital Management System");
        primaryStage.show();
    }

    public Scene createMainScene() {

        idField = new TextField();
        idField.setPromptText("ID");

        nameField = new TextField();
        nameField.setPromptText("Name");

        ageField = new TextField();
        ageField.setPromptText("Age");

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");

        HBox form = new HBox(10, idField, nameField, ageField,
                addBtn, updateBtn, deleteBtn);

        patients = FXCollections.observableArrayList();

        table = new TableView<>();

        TableColumn<Patient, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Patient, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Patient, Integer> ageCol = new TableColumn<>("Age");
        ageCol.setCellValueFactory(new PropertyValueFactory<>("age"));

        table.getColumns().addAll(idCol, nameCol, ageCol);
        table.setItems(patients);

        addBtn.setOnAction(e -> addPatient());
        updateBtn.setOnAction(e -> updatePatient());
        deleteBtn.setOnAction(e -> deletePatient());

        VBox root = new VBox(20, form, table);
        root.setPadding(new Insets(20));

        return new Scene(root, 700, 400);
    }

    void addPatient() {
        Patient patient = new Patient(
                Integer.parseInt(idField.getText()),
                nameField.getText(),
                Integer.parseInt(ageField.getText())
        );

        patients.add(patient);
        showAlert("Patient Added!");
    }

    void updatePatient() {
        Patient selected = table.getSelectionModel().getSelectedItem();

        if (selected != null) {
            selected.setId(Integer.parseInt(idField.getText()));
            selected.setName(nameField.getText());
            selected.setAge(Integer.parseInt(ageField.getText()));

            table.refresh();
            showAlert("Patient Updated!");
        }
    }

    void deletePatient() {
        Patient selected = table.getSelectionModel().getSelectedItem();

        if (selected != null) {
            patients.remove(selected);
            showAlert("Patient Deleted!");
        }
    }

    void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
```

---

## Patient.java

```java
public class Patient {

    private int id;
    private String name;
    private int age;

    public Patient(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }
}
```

---

# 2. School Management System

## Project Structure

```text
SchoolManagement/
│── Main.java
│── SchoolManagement.java
│── Student.java
```

## Main.java

```java
public class Main {
    public static void main(String[] args) {
        SchoolManagement.main(args);
    }
}
```

## Features

* Login Interface
* Student Registration
* Teacher Management
* Grade Management
* CRUD Operations
* TableView

---

## Complete Code: SchoolManagement.java

```java
import javafx.application.Application;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SchoolManagement extends Application {

    TableView<Student> table;
    ObservableList<Student> students;

    TextField idField, nameField, gradeField;

    @Override
    public void start(Stage stage) {

        // LOGIN
        Label title = new Label("School Login");

        TextField user = new TextField();
        user.setPromptText("Username");

        PasswordField pass = new PasswordField();
        pass.setPromptText("Password");

        Button loginBtn = new Button("Login");

        VBox loginLayout = new VBox(10, title, user, pass, loginBtn);
        loginLayout.setAlignment(Pos.CENTER);

        Scene loginScene = new Scene(loginLayout, 300, 250);

        loginBtn.setOnAction(e -> {
            if (user.getText().equals("admin") && pass.getText().equals("1234")) {
                stage.setScene(createMainScene());
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText("Wrong Credentials");
                alert.show();
            }
        });

        stage.setTitle("School Management System");
        stage.setScene(loginScene);
        stage.show();
    }

    Scene createMainScene() {

        idField = new TextField();
        idField.setPromptText("ID");

        nameField = new TextField();
        nameField.setPromptText("Name");

        gradeField = new TextField();
        gradeField.setPromptText("Grade");

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");

        HBox form = new HBox(10,
                idField,
                nameField,
                gradeField,
                addBtn,
                updateBtn,
                deleteBtn);

        students = FXCollections.observableArrayList();

        table = new TableView<>();

        TableColumn<Student, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Student, String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(new PropertyValueFactory<>("grade"));

        table.getColumns().addAll(idCol, nameCol, gradeCol);
        table.setItems(students);

        addBtn.setOnAction(e -> addStudent());
        updateBtn.setOnAction(e -> updateStudent());
        deleteBtn.setOnAction(e -> deleteStudent());

        VBox root = new VBox(20, form, table);
        root.setPadding(new Insets(20));

        return new Scene(root, 700, 400);
    }

    void addStudent() {
        students.add(new Student(
                Integer.parseInt(idField.getText()),
                nameField.getText(),
                gradeField.getText()
        ));
    }

    void updateStudent() {
        Student selected = table.getSelectionModel().getSelectedItem();

        if (selected != null) {
            selected.setId(Integer.parseInt(idField.getText()));
            selected.setName(nameField.getText());
            selected.setGrade(gradeField.getText());

            table.refresh();
        }
    }

    void deleteStudent() {
        Student selected = table.getSelectionModel().getSelectedItem();

        if (selected != null) {
            students.remove(selected);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
```

---

## Student.java

```java
public class Student {

    private int id;
    private String name;
    private String grade;

    public Student(int id, String name, String grade) {
        this.id = id;
        this.name = name;
        this.grade = grade;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }
}
```

---

# Important Compilation Commands

## Swing

```bash
javac FileName.java
java FileName
```

Example:

```bash
javac Calculator.java
java Calculator
```

---

## JavaFX

```bash
javac --module-path "PATH_TO_FX" --add-modules javafx.controls FileName.java

java --module-path "PATH_TO_FX" --add-modules javafx.controls FileName
```

---

# Important OOP Concepts Used

## Encapsulation

Used in:

* Patient class
* Student class

Private attributes + getters/setters.

---

## Inheritance

Used in:

```java
extends JFrame
extends Application
```

---

## Event Handling

Used with:

```java
ActionListener
KeyListener
MouseMotionListener
```

---

## GUI Components

### Swing

* JFrame
* JPanel
* JButton
* JTextField
* JLabel
* JRadioButton

### JavaFX

* Stage
* Scene
* Button
* TableView
* TextField
* Alert

---

# END

public class Main {

    public static void main(String[] args) {

        new Calculator();
    }
}