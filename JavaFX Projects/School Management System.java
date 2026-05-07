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
}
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
public class Main {
    public static void main(String[] args) {
        SchoolManagement.main(args);
    }
}