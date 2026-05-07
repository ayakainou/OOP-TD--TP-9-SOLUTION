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
}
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
public class Main {
    public static void main(String[] args) {
        HospitalManagement.main(args);
    }
}