import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * Exercise 3 (JavaFX): School Management System.
 *
 * Modules: Login, Student Registration, Teacher Management and Grade Management,
 * with CRUD operations, TableViews and in-memory ObservableList storage.
 *
 * Default login: admin / admin
 */
public class SchoolManagementSystem extends Application {

    // ---------- Inline theme ----------
    private static final String PAGE_TITLE =
            "-fx-font-size:25px; -fx-font-weight:bold; -fx-text-fill:#0f172a;";
    private static final String PAGE_SUBTITLE =
            "-fx-font-size:13px; -fx-text-fill:#64748b;";
    private static final String CARD =
            "-fx-background-color:white; -fx-background-radius:12; -fx-border-color:#e2e8f0;"
                    + " -fx-border-radius:12; -fx-padding:16;"
                    + " -fx-effect: dropshadow(gaussian, rgba(15,23,42,0.08), 12, 0, 0, 4);";
    private static final String FIELD =
            "-fx-background-color:white; -fx-border-color:#cbd5e1; -fx-border-radius:7;"
                    + " -fx-background-radius:7; -fx-padding:8 10 8 10; -fx-font-size:13px;";
    private static final String FORM_LABEL =
            "-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#334155;";
    private static final String PRIMARY_BTN =
            "-fx-background-color:#2563eb; -fx-text-fill:white; -fx-font-weight:bold;"
                    + " -fx-background-radius:8; -fx-padding:9 16 9 16; -fx-cursor:hand;";
    private static final String SUCCESS_BTN =
            "-fx-background-color:#059669; -fx-text-fill:white; -fx-font-weight:bold;"
                    + " -fx-background-radius:8; -fx-padding:9 16 9 16; -fx-cursor:hand;";
    private static final String DANGER_BTN =
            "-fx-background-color:#dc2626; -fx-text-fill:white; -fx-font-weight:bold;"
                    + " -fx-background-radius:8; -fx-padding:9 16 9 16; -fx-cursor:hand;";
    private static final String NEUTRAL_BTN =
            "-fx-background-color:#e2e8f0; -fx-text-fill:#0f172a; -fx-font-weight:bold;"
                    + " -fx-background-radius:8; -fx-padding:9 16 9 16; -fx-cursor:hand;";
    private static final String NAV_BTN =
            "-fx-background-color:transparent; -fx-text-fill:#334155; -fx-font-size:14px;"
                    + " -fx-background-radius:8; -fx-padding:11 14 11 14; -fx-cursor:hand;";
    private static final String NAV_ACTIVE =
            "-fx-background-color:#dbeafe; -fx-text-fill:#1d4ed8; -fx-font-size:14px;"
                    + " -fx-font-weight:bold; -fx-background-radius:8; -fx-padding:11 14 11 14; -fx-cursor:hand;";
    private static final String TABLE =
            "-fx-background-color:white; -fx-border-color:#e2e8f0; -fx-border-radius:10;"
                    + " -fx-background-radius:10; -fx-font-size:13px;";
    private static final String STATUS_OK = "-fx-text-fill:#059669; -fx-font-size:12px;";
    private static final String STATUS_ERROR = "-fx-text-fill:#dc2626; -fx-font-size:12px;";

    // ---------- Data ----------
    private final ObservableList<Student> students = FXCollections.observableArrayList();
    private final ObservableList<Teacher> teachers = FXCollections.observableArrayList();
    private final ObservableList<Grade> grades = FXCollections.observableArrayList();

    private int studentCounter = 1;
    private int teacherCounter = 1;
    private int gradeCounter = 1;

    // ---------- Application state ----------
    private Stage stage;
    private Scene scene;
    private StackPane contentArea;
    private Button studentsNav;
    private Button teachersNav;
    private Button gradesNav;
    private Button activeNav;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        seedData();

        scene = new Scene(buildLoginView(), 1100, 720);
        stage.setTitle("School Management System");
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(650);
        stage.show();
    }

    private void seedData() {
        students.addAll(
                new Student("S001", "Amine Benali", "amine.benali@ensta.dz", "MI 2"),
                new Student("S002", "Yasmine Haddad", "yasmine.haddad@ensta.dz", "MI 2"),
                new Student("S003", "Lina Mansouri", "lina.mansouri@ensta.dz", "MI 2")
        );
        teachers.addAll(
                new Teacher("T001", "Dr. Karim Bensaid", "k.bensaid@ensta.dz", "OOP & Java"),
                new Teacher("T002", "Dr. Nadia Cherif", "n.cherif@ensta.dz", "Databases")
        );
        grades.addAll(
                new Grade("G001", students.get(0), "Object Oriented Programming", 16.5),
                new Grade("G002", students.get(1), "Object Oriented Programming", 13.0),
                new Grade("G003", students.get(2), "Databases", 18.0)
        );

        studentCounter = students.size() + 1;
        teacherCounter = teachers.size() + 1;
        gradeCounter = grades.size() + 1;
    }

    // =====================================================================
    // LOGIN MODULE
    // =====================================================================
    private Parent buildLoginView() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e3a8a);");

        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(400);
        card.setMaxWidth(400);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setPadding(new Insets(34, 38, 34, 38));
        card.setStyle("-fx-background-color:white; -fx-background-radius:16;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 25, 0, 0, 8);");

        Label title = new Label("School Management System");
        title.setStyle("-fx-font-size:23px; -fx-font-weight:bold; -fx-text-fill:#0f172a;");
        title.setWrapText(true);

        Label subtitle = new Label("Sign in to manage students, teachers and grades.");
        subtitle.setStyle(PAGE_SUBTITLE);
        subtitle.setWrapText(true);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setStyle(FIELD);
        usernameField.setPrefHeight(38);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setStyle(FIELD);
        passwordField.setPrefHeight(38);

        Label errorLabel = new Label();
        errorLabel.setStyle(STATUS_ERROR);
        errorLabel.setMinHeight(18);

        Button loginButton = new Button("Sign in");
        loginButton.setStyle(PRIMARY_BTN);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(40);
        VBox.setMargin(loginButton, new Insets(4, 0, 0, 0));

        Label hintLabel = new Label("Default credentials: admin / admin");
        hintLabel.setStyle("-fx-font-size:12px; -fx-text-fill:#94a3b8;");
        hintLabel.setMaxWidth(Double.MAX_VALUE);
        hintLabel.setAlignment(Pos.CENTER);

        Runnable attemptLogin = () -> {
            if (usernameField.getText().trim().equals("admin")
                    && passwordField.getText().equals("admin")) {
                showMainView();
            } else {
                errorLabel.setText("Invalid username or password.");
                passwordField.clear();
                passwordField.requestFocus();
            }
        };

        loginButton.setOnAction(e -> attemptLogin.run());
        passwordField.setOnAction(e -> attemptLogin.run());
        usernameField.setOnAction(e -> passwordField.requestFocus());

        card.getChildren().addAll(
                title, subtitle,
                new Region(),
                fieldLabel("Username"), usernameField,
                fieldLabel("Password"), passwordField,
                errorLabel, loginButton, hintLabel
        );
        VBox.setVgrow(card.getChildren().get(2), Priority.NEVER);

        root.getChildren().add(card);
        return root;
    }

    // =====================================================================
    // MAIN SHELL
    // =====================================================================
    private void showMainView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:#f1f5f9;");

        // ---- Header ----
        HBox header = new HBox(14);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 24, 16, 24));
        header.setStyle("-fx-background-color:#0f172a;");

        Label brand = new Label("School Management System");
        brand.setStyle("-fx-font-size:19px; -fx-font-weight:bold; -fx-text-fill:white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label("Signed in as admin");
        userLabel.setStyle("-fx-font-size:13px; -fx-text-fill:#cbd5e1;");

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-background-color:#334155; -fx-text-fill:white; -fx-font-weight:bold;"
                + " -fx-background-radius:8; -fx-padding:8 14 8 14; -fx-cursor:hand;");
        logoutButton.setOnAction(e -> {
            contentArea = null;
            activeNav = null;
            scene.setRoot(buildLoginView());
        });

        header.getChildren().addAll(brand, spacer, userLabel, logoutButton);
        root.setTop(header);

        // ---- Sidebar ----
        studentsNav = createNavButton("Students", this::showStudentsView);
        teachersNav = createNavButton("Teachers", this::showTeachersView);
        gradesNav = createNavButton("Grades", this::showGradesView);

        Label menuLabel = new Label("MENU");
        menuLabel.setStyle("-fx-font-size:11px; -fx-font-weight:bold; -fx-text-fill:#94a3b8;");

        VBox sidebar = new VBox(8, menuLabel, studentsNav, teachersNav, gradesNav);
        sidebar.setPrefWidth(200);
        sidebar.setPadding(new Insets(20, 14, 20, 14));
        sidebar.setStyle("-fx-background-color:white; -fx-border-color:#e2e8f0; -fx-border-width:0 1 0 0;");
        root.setLeft(sidebar);

        // ---- Content ----
        contentArea = new StackPane();
        contentArea.setPadding(new Insets(22, 26, 26, 26));
        root.setCenter(contentArea);

        scene.setRoot(root);
        showStudentsView();
    }

    private Button createNavButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle(NAV_BTN);
        button.setOnAction(e -> action.run());
        return button;
    }

    private void selectNav(Button button) {
        if (activeNav != null) {
            activeNav.setStyle(NAV_BTN);
        }
        activeNav = button;
        if (activeNav != null) {
            activeNav.setStyle(NAV_ACTIVE);
        }
    }

    private void showStudentsView() {
        selectNav(studentsNav);
        contentArea.getChildren().setAll(buildStudentsView());
    }

    private void showTeachersView() {
        selectNav(teachersNav);
        contentArea.getChildren().setAll(buildTeachersView());
    }

    private void showGradesView() {
        selectNav(gradesNav);
        contentArea.getChildren().setAll(buildGradesView());
    }

    // =====================================================================
    // STUDENT REGISTRATION MODULE
    // =====================================================================
    private Node buildStudentsView() {
        VBox view = new VBox(8);

        Label title = new Label("Student Management");
        title.setStyle(PAGE_TITLE);
        Label subtitle = new Label("Register new students and manage the existing records (CRUD).");
        subtitle.setStyle(PAGE_SUBTITLE);
        VBox.setMargin(subtitle, new Insets(0, 0, 8, 0));

        // ---- Form ----
        VBox formCard = new VBox(12);
        formCard.setStyle(CARD);

        TextField nameField = textField("Full name");
        TextField emailField = textField("name@ensta.dz");
        TextField classField = textField("e.g. MI 2");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.add(fieldLabel("Full name"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(fieldLabel("Email"), 2, 0);
        grid.add(emailField, 3, 0);
        grid.add(fieldLabel("Class"), 0, 1);
        grid.add(classField, 1, 1, 3, 1);

        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(78);
        ColumnConstraints fieldColumn1 = new ColumnConstraints();
        fieldColumn1.setPrefWidth(235);
        ColumnConstraints fieldColumn2 = new ColumnConstraints();
        fieldColumn2.setMinWidth(78);
        ColumnConstraints fieldColumn3 = new ColumnConstraints();
        fieldColumn3.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labelColumn, fieldColumn1, fieldColumn2, fieldColumn3);

        Button addButton = actionButton("Add", PRIMARY_BTN);
        Button updateButton = actionButton("Update", SUCCESS_BTN);
        Button deleteButton = actionButton("Delete", DANGER_BTN);
        Button clearButton = actionButton("Clear", NEUTRAL_BTN);
        Label statusLabel = new Label();
        statusLabel.setStyle(STATUS_OK);
        statusLabel.setWrapText(true);
        HBox.setHgrow(statusLabel, Priority.ALWAYS);

        HBox buttonBar = new HBox(10, addButton, updateButton, deleteButton, clearButton, statusLabel);
        buttonBar.setAlignment(Pos.CENTER_LEFT);

        formCard.getChildren().addAll(grid, buttonBar);

        // ---- Table ----
        TableView<Student> table = new TableView<>(students);
        table.setStyle(TABLE);
        table.setPlaceholder(new Label("No students yet. Add the first one using the form above."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Student, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> c.getValue().idProperty());
        idCol.setPrefWidth(85);

        TableColumn<Student, String> nameCol = new TableColumn<>("Full name");
        nameCol.setCellValueFactory(c -> c.getValue().nameProperty());
        nameCol.setPrefWidth(190);

        TableColumn<Student, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> c.getValue().emailProperty());
        emailCol.setPrefWidth(235);

        TableColumn<Student, String> classCol = new TableColumn<>("Class");
        classCol.setCellValueFactory(c -> c.getValue().classNameProperty());
        classCol.setPrefWidth(110);

        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(emailCol);
        table.getColumns().add(classCol);

        Runnable clearForm = () -> {
            table.getSelectionModel().clearSelection();
            nameField.clear();
            emailField.clear();
            classField.clear();
            statusLabel.setText("");
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                nameField.setText(selected.getName());
                emailField.setText(selected.getEmail());
                classField.setText(selected.getClassName());
                setStatus(statusLabel, "Editing " + selected.getId() + ". Modify the fields and click Update.", false);
            }
        });

        addButton.setOnAction(e -> {
            String error = validateStudent(nameField.getText(), emailField.getText(), classField.getText());
            if (error != null) {
                setStatus(statusLabel, error, true);
                return;
            }
            Student student = new Student(
                    String.format("S%03d", studentCounter++),
                    nameField.getText().trim(),
                    emailField.getText().trim(),
                    classField.getText().trim()
            );
            students.add(student);
            table.getSelectionModel().clearSelection();
            nameField.clear();
            emailField.clear();
            classField.clear();
            setStatus(statusLabel, "Student " + student.getId() + " added successfully.", false);
        });

        updateButton.setOnAction(e -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus(statusLabel, "Select a student row to update.", true);
                return;
            }
            String error = validateStudent(nameField.getText(), emailField.getText(), classField.getText());
            if (error != null) {
                setStatus(statusLabel, error, true);
                return;
            }
            selected.setName(nameField.getText().trim());
            selected.setEmail(emailField.getText().trim());
            selected.setClassName(classField.getText().trim());
            table.refresh();
            setStatus(statusLabel, "Student " + selected.getId() + " updated successfully.", false);
        });

        deleteButton.setOnAction(e -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus(statusLabel, "Select a student row to delete.", true);
                return;
            }
            boolean confirmed = confirm(
                    "Delete student",
                    "Delete \"" + selected.getName() + "\" and all of their grades?"
            );
            if (!confirmed) {
                return;
            }
            grades.removeIf(g -> g.getStudent() != null
                    && g.getStudent().getId().equals(selected.getId()));
            students.remove(selected);
            clearForm.run();
            setStatus(statusLabel, "Student " + selected.getId() + " and related grades deleted.", false);
        });

        clearButton.setOnAction(e -> clearForm.run());

        view.getChildren().addAll(title, subtitle, formCard, table);
        return view;
    }

    private String validateStudent(String name, String email, String className) {
        if (name == null || name.isBlank()) {
            return "Full name is required.";
        }
        if (email == null || !email.trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            return "Please enter a valid email address.";
        }
        if (className == null || className.isBlank()) {
            return "Class is required.";
        }
        return null;
    }

    // =====================================================================
    // TEACHER MANAGEMENT MODULE
    // =====================================================================
    private Node buildTeachersView() {
        VBox view = new VBox(8);

        Label title = new Label("Teacher Management");
        title.setStyle(PAGE_TITLE);
        Label subtitle = new Label("Add, update and remove teachers and their subjects (CRUD).");
        subtitle.setStyle(PAGE_SUBTITLE);
        VBox.setMargin(subtitle, new Insets(0, 0, 8, 0));

        VBox formCard = new VBox(12);
        formCard.setStyle(CARD);

        TextField nameField = textField("Full name");
        TextField emailField = textField("name@ensta.dz");
        TextField subjectField = textField("e.g. Object Oriented Programming");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.add(fieldLabel("Full name"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(fieldLabel("Email"), 2, 0);
        grid.add(emailField, 3, 0);
        grid.add(fieldLabel("Subject"), 0, 1);
        grid.add(subjectField, 1, 1, 3, 1);

        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(78);
        ColumnConstraints fieldColumn1 = new ColumnConstraints();
        fieldColumn1.setPrefWidth(235);
        ColumnConstraints fieldColumn2 = new ColumnConstraints();
        fieldColumn2.setMinWidth(78);
        ColumnConstraints fieldColumn3 = new ColumnConstraints();
        fieldColumn3.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labelColumn, fieldColumn1, fieldColumn2, fieldColumn3);

        Button addButton = actionButton("Add", PRIMARY_BTN);
        Button updateButton = actionButton("Update", SUCCESS_BTN);
        Button deleteButton = actionButton("Delete", DANGER_BTN);
        Button clearButton = actionButton("Clear", NEUTRAL_BTN);
        Label statusLabel = new Label();
        statusLabel.setStyle(STATUS_OK);
        statusLabel.setWrapText(true);
        HBox.setHgrow(statusLabel, Priority.ALWAYS);

        HBox buttonBar = new HBox(10, addButton, updateButton, deleteButton, clearButton, statusLabel);
        buttonBar.setAlignment(Pos.CENTER_LEFT);

        formCard.getChildren().addAll(grid, buttonBar);

        TableView<Teacher> table = new TableView<>(teachers);
        table.setStyle(TABLE);
        table.setPlaceholder(new Label("No teachers yet. Add the first one using the form above."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Teacher, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> c.getValue().idProperty());
        idCol.setPrefWidth(85);

        TableColumn<Teacher, String> nameCol = new TableColumn<>("Full name");
        nameCol.setCellValueFactory(c -> c.getValue().nameProperty());
        nameCol.setPrefWidth(190);

        TableColumn<Teacher, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> c.getValue().emailProperty());
        emailCol.setPrefWidth(235);

        TableColumn<Teacher, String> subjectCol = new TableColumn<>("Subject");
        subjectCol.setCellValueFactory(c -> c.getValue().subjectProperty());
        subjectCol.setPrefWidth(220);

        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(emailCol);
        table.getColumns().add(subjectCol);

        Runnable clearForm = () -> {
            table.getSelectionModel().clearSelection();
            nameField.clear();
            emailField.clear();
            subjectField.clear();
            statusLabel.setText("");
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                nameField.setText(selected.getName());
                emailField.setText(selected.getEmail());
                subjectField.setText(selected.getSubject());
                setStatus(statusLabel, "Editing " + selected.getId() + ". Modify the fields and click Update.", false);
            }
        });

        addButton.setOnAction(e -> {
            String error = validateTeacher(nameField.getText(), emailField.getText(), subjectField.getText());
            if (error != null) {
                setStatus(statusLabel, error, true);
                return;
            }
            Teacher teacher = new Teacher(
                    String.format("T%03d", teacherCounter++),
                    nameField.getText().trim(),
                    emailField.getText().trim(),
                    subjectField.getText().trim()
            );
            teachers.add(teacher);
            table.getSelectionModel().clearSelection();
            nameField.clear();
            emailField.clear();
            subjectField.clear();
            setStatus(statusLabel, "Teacher " + teacher.getId() + " added successfully.", false);
        });

        updateButton.setOnAction(e -> {
            Teacher selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus(statusLabel, "Select a teacher row to update.", true);
                return;
            }
            String error = validateTeacher(nameField.getText(), emailField.getText(), subjectField.getText());
            if (error != null) {
                setStatus(statusLabel, error, true);
                return;
            }
            selected.setName(nameField.getText().trim());
            selected.setEmail(emailField.getText().trim());
            selected.setSubject(subjectField.getText().trim());
            table.refresh();
            setStatus(statusLabel, "Teacher " + selected.getId() + " updated successfully.", false);
        });

        deleteButton.setOnAction(e -> {
            Teacher selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus(statusLabel, "Select a teacher row to delete.", true);
                return;
            }
            boolean confirmed = confirm("Delete teacher", "Delete \"" + selected.getName() + "\"?");
            if (!confirmed) {
                return;
            }
            teachers.remove(selected);
            clearForm.run();
            setStatus(statusLabel, "Teacher " + selected.getId() + " deleted.", false);
        });

        clearButton.setOnAction(e -> clearForm.run());

        view.getChildren().addAll(title, subtitle, formCard, table);
        return view;
    }

    private String validateTeacher(String name, String email, String subject) {
        if (name == null || name.isBlank()) {
            return "Full name is required.";
        }
        if (email == null || !email.trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            return "Please enter a valid email address.";
        }
        if (subject == null || subject.isBlank()) {
            return "Subject is required.";
        }
        return null;
    }

    // =====================================================================
    // GRADE MANAGEMENT MODULE
    // =====================================================================
    private Node buildGradesView() {
        VBox view = new VBox(8);

        Label title = new Label("Grade Management");
        title.setStyle(PAGE_TITLE);
        Label subtitle = new Label("Record grades for students and keep them up to date (scale: /20).");
        subtitle.setStyle(PAGE_SUBTITLE);
        VBox.setMargin(subtitle, new Insets(0, 0, 8, 0));

        VBox formCard = new VBox(12);
        formCard.setStyle(CARD);

        ComboBox<Student> studentBox = new ComboBox<>(students);
        studentBox.setPromptText("Select a student");
        studentBox.setStyle(FIELD);
        studentBox.setPrefWidth(235);
        studentBox.setMaxWidth(Double.MAX_VALUE);

        TextField courseField = textField("e.g. Object Oriented Programming");
        TextField scoreField = textField("0 to 20");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.add(fieldLabel("Student"), 0, 0);
        grid.add(studentBox, 1, 0);
        grid.add(fieldLabel("Course"), 2, 0);
        grid.add(courseField, 3, 0);
        grid.add(fieldLabel("Score /20"), 0, 1);
        grid.add(scoreField, 1, 1);

        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(78);
        ColumnConstraints fieldColumn1 = new ColumnConstraints();
        fieldColumn1.setPrefWidth(235);
        ColumnConstraints fieldColumn2 = new ColumnConstraints();
        fieldColumn2.setMinWidth(78);
        ColumnConstraints fieldColumn3 = new ColumnConstraints();
        fieldColumn3.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labelColumn, fieldColumn1, fieldColumn2, fieldColumn3);

        Button addButton = actionButton("Add", PRIMARY_BTN);
        Button updateButton = actionButton("Update", SUCCESS_BTN);
        Button deleteButton = actionButton("Delete", DANGER_BTN);
        Button clearButton = actionButton("Clear", NEUTRAL_BTN);
        Label statusLabel = new Label();
        statusLabel.setStyle(STATUS_OK);
        statusLabel.setWrapText(true);
        HBox.setHgrow(statusLabel, Priority.ALWAYS);

        HBox buttonBar = new HBox(10, addButton, updateButton, deleteButton, clearButton, statusLabel);
        buttonBar.setAlignment(Pos.CENTER_LEFT);

        formCard.getChildren().addAll(grid, buttonBar);

        TableView<Grade> table = new TableView<>(grades);
        table.setStyle(TABLE);
        table.setPlaceholder(new Label("No grades yet. Add the first one using the form above."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Grade, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> c.getValue().idProperty());
        idCol.setPrefWidth(80);

        TableColumn<Grade, Student> studentCol = new TableColumn<>("Student");
        studentCol.setCellValueFactory(c -> c.getValue().studentProperty());
        studentCol.setPrefWidth(170);

        TableColumn<Grade, String> courseCol = new TableColumn<>("Course");
        courseCol.setCellValueFactory(c -> c.getValue().courseProperty());
        courseCol.setPrefWidth(210);

        TableColumn<Grade, String> scoreCol = new TableColumn<>("Score /20");
        scoreCol.setCellValueFactory(c -> Bindings.createStringBinding(
                () -> formatScore(c.getValue().getScore()),
                c.getValue().scoreProperty()));
        scoreCol.setPrefWidth(90);

        TableColumn<Grade, String> remarkCol = new TableColumn<>("Remark");
        remarkCol.setCellValueFactory(c -> Bindings.createStringBinding(
                () -> remarkFor(c.getValue().getScore()),
                c.getValue().scoreProperty()));
        remarkCol.setPrefWidth(100);

        table.getColumns().add(idCol);
        table.getColumns().add(studentCol);
        table.getColumns().add(courseCol);
        table.getColumns().add(scoreCol);
        table.getColumns().add(remarkCol);

        Runnable clearForm = () -> {
            table.getSelectionModel().clearSelection();
            studentBox.setValue(null);
            courseField.clear();
            scoreField.clear();
            statusLabel.setText("");
        };

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                studentBox.setValue(selected.getStudent());
                courseField.setText(selected.getCourse());
                scoreField.setText(formatScore(selected.getScore()));
                setStatus(statusLabel, "Editing " + selected.getId() + ". Modify the fields and click Update.", false);
            }
        });

        addButton.setOnAction(e -> {
            Student student = studentBox.getValue();
            String error = validateGrade(student, courseField.getText(), scoreField.getText());
            if (error != null) {
                setStatus(statusLabel, error, true);
                return;
            }
            Grade grade = new Grade(
                    String.format("G%03d", gradeCounter++),
                    student,
                    courseField.getText().trim(),
                    parseScore(scoreField.getText())
            );
            grades.add(grade);
            table.getSelectionModel().clearSelection();
            studentBox.setValue(null);
            courseField.clear();
            scoreField.clear();
            setStatus(statusLabel, "Grade " + grade.getId() + " added successfully.", false);
        });

        updateButton.setOnAction(e -> {
            Grade selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus(statusLabel, "Select a grade row to update.", true);
                return;
            }
            Student student = studentBox.getValue();
            String error = validateGrade(student, courseField.getText(), scoreField.getText());
            if (error != null) {
                setStatus(statusLabel, error, true);
                return;
            }
            selected.setStudent(student);
            selected.setCourse(courseField.getText().trim());
            selected.setScore(parseScore(scoreField.getText()));
            table.refresh();
            setStatus(statusLabel, "Grade " + selected.getId() + " updated successfully.", false);
        });

        deleteButton.setOnAction(e -> {
            Grade selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus(statusLabel, "Select a grade row to delete.", true);
                return;
            }
            boolean confirmed = confirm(
                    "Delete grade",
                    "Delete grade " + selected.getId() + " (" + selected.getCourse() + ")?"
            );
            if (!confirmed) {
                return;
            }
            grades.remove(selected);
            clearForm.run();
            setStatus(statusLabel, "Grade " + selected.getId() + " deleted.", false);
        });

        clearButton.setOnAction(e -> clearForm.run());

        view.getChildren().addAll(title, subtitle, formCard, table);
        return view;
    }

    private String validateGrade(Student student, String course, String scoreText) {
        if (student == null) {
            return "Please select a student.";
        }
        if (course == null || course.isBlank()) {
            return "Course is required.";
        }
        if (scoreText == null || scoreText.isBlank()) {
            return "Score is required.";
        }
        Double score = parseScore(scoreText);
        if (score == null || score.isNaN()) {
            return "Score must be a number between 0 and 20.";
        }
        if (score < 0 || score > 20) {
            return "Score must be between 0 and 20.";
        }
        return null;
    }

    private static Double parseScore(String text) {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static String formatScore(double score) {
        if (score == Math.rint(score)) {
            return String.valueOf((int) score);
        }
        return String.valueOf(score);
    }

    private static String remarkFor(double score) {
        if (score >= 16) {
            return "Excellent";
        }
        if (score >= 14) {
            return "Very good";
        }
        if (score >= 12) {
            return "Good";
        }
        if (score >= 10) {
            return "Pass";
        }
        return "Fail";
    }

    // =====================================================================
    // UI HELPERS
    // =====================================================================
    private static Label fieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle(FORM_LABEL);
        return label;
    }

    private static TextField textField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(FIELD);
        field.setPrefWidth(235);
        field.setMaxWidth(Double.MAX_VALUE);
        return field;
    }

    private static Button actionButton(String text, String style) {
        Button button = new Button(text);
        button.setStyle(style);
        return button;
    }

    private static void setStatus(Label label, String message, boolean error) {
        label.setText(message);
        label.setStyle(error ? STATUS_ERROR : STATUS_OK);
    }

    private boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle(title);
        alert.setHeaderText(null);
        if (stage != null) {
            alert.initOwner(stage);
        }
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    // =====================================================================
    // MODEL CLASSES
    // =====================================================================
    public static class Student {
        private final StringProperty id = new SimpleStringProperty(this, "id", "");
        private final StringProperty name = new SimpleStringProperty(this, "name", "");
        private final StringProperty email = new SimpleStringProperty(this, "email", "");
        private final StringProperty className = new SimpleStringProperty(this, "className", "");

        public Student(String id, String name, String email, String className) {
            setId(id);
            setName(name);
            setEmail(email);
            setClassName(className);
        }

        public String getId() {
            return id.get();
        }

        public void setId(String value) {
            id.set(value);
        }

        public StringProperty idProperty() {
            return id;
        }

        public String getName() {
            return name.get();
        }

        public void setName(String value) {
            name.set(value);
        }

        public StringProperty nameProperty() {
            return name;
        }

        public String getEmail() {
            return email.get();
        }

        public void setEmail(String value) {
            email.set(value);
        }

        public StringProperty emailProperty() {
            return email;
        }

        public String getClassName() {
            return className.get();
        }

        public void setClassName(String value) {
            className.set(value);
        }

        public StringProperty classNameProperty() {
            return className;
        }

        @Override
        public String toString() {
            return getName() + " (" + getId() + ")";
        }
    }

    public static class Teacher {
        private final StringProperty id = new SimpleStringProperty(this, "id", "");
        private final StringProperty name = new SimpleStringProperty(this, "name", "");
        private final StringProperty email = new SimpleStringProperty(this, "email", "");
        private final StringProperty subject = new SimpleStringProperty(this, "subject", "");

        public Teacher(String id, String name, String email, String subject) {
            setId(id);
            setName(name);
            setEmail(email);
            setSubject(subject);
        }

        public String getId() {
            return id.get();
        }

        public void setId(String value) {
            id.set(value);
        }

        public StringProperty idProperty() {
            return id;
        }

        public String getName() {
            return name.get();
        }

        public void setName(String value) {
            name.set(value);
        }

        public StringProperty nameProperty() {
            return name;
        }

        public String getEmail() {
            return email.get();
        }

        public void setEmail(String value) {
            email.set(value);
        }

        public StringProperty emailProperty() {
            return email;
        }

        public String getSubject() {
            return subject.get();
        }

        public void setSubject(String value) {
            subject.set(value);
        }

        public StringProperty subjectProperty() {
            return subject;
        }

        @Override
        public String toString() {
            return getName() + " (" + getId() + ")";
        }
    }

    public static class Grade {
        private final StringProperty id = new SimpleStringProperty(this, "id", "");
        private final ObjectProperty<Student> student = new SimpleObjectProperty<>(this, "student", null);
        private final StringProperty course = new SimpleStringProperty(this, "course", "");
        private final DoubleProperty score = new SimpleDoubleProperty(this, "score", 0);

        public Grade(String id, Student student, String course, double score) {
            setId(id);
            setStudent(student);
            setCourse(course);
            setScore(score);
        }

        public String getId() {
            return id.get();
        }

        public void setId(String value) {
            id.set(value);
        }

        public StringProperty idProperty() {
            return id;
        }

        public Student getStudent() {
            return student.get();
        }

        public void setStudent(Student value) {
            student.set(value);
        }

        public ObjectProperty<Student> studentProperty() {
            return student;
        }

        public String getCourse() {
            return course.get();
        }

        public void setCourse(String value) {
            course.set(value);
        }

        public StringProperty courseProperty() {
            return course;
        }

        public double getScore() {
            return score.get();
        }

        public void setScore(double value) {
            score.set(value);
        }

        public DoubleProperty scoreProperty() {
            return score;
        }

        @Override
        public String toString() {
            return getId() + " - " + getCourse();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
