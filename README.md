# OOP TD-TP 5 - Graphical Programming in Java

Solutions to the **OOP TD-TP 5** assignment (ENSTA, MI 2 - First Semester 2026):
graphical user interface programming with **Java Swing** and **JavaFX**.

Each exercise is implemented in its own self-contained `.java` file.

## Repository Structure

```text
OOP_project/
├── OOP_TP_TD_05.pdf                  # Original assignment sheet
├── README.md
├── .gitignore
├── docs/
│   └── screenshots/                  # Execution screenshots used in this README
│       ├── calculator.png
│       ├── snake-start.png
│       ├── snake-running.png
│       ├── school-login.png
│       ├── school-students.png
│       ├── school-teachers.png
│       └── school-grades.png
└── src/
    ├── Calculator.java               # Exercise 1 (Swing): themed calculator
    ├── SnakeGame.java                # Exercise 2 (Swing): Snake game
    └── SchoolManagementSystem.java   # Exercise 3 (JavaFX): school management
```

## Requirements

- **JDK 17 or newer** (tested with JDK 27)
- **OpenJFX 21 or newer** for the JavaFX exercise (tested with OpenJFX 21.0.5).
  Swing exercises need no external libraries.

## 1. Interactive Calculator (Swing)

**File:** `src/Calculator.java`

A desktop calculator with a custom dark theme, animated buttons and a history panel.

### Features

- Basic arithmetic: addition, subtraction, multiplication, division
- Decimal point, percentage, sign toggle, backspace and clear
- Division-by-zero protection with a clear error message
- Custom painted buttons (`Graphics2D`) with a glow animation on press
- History panel (`JTextArea` inside a `JScrollPane`) logging every completed calculation
- Full keyboard support (digits, operators, `Enter`, `Backspace`, `Esc`, `Delete`)

### Concepts used

- Swing components: `JFrame`, `JPanel`, `JTextField`, `JButton`, `JLabel`, `JTextArea`, `JScrollPane`
- Layout managers: `BorderLayout`, `GridLayout`
- Event handling: `ActionListener`, `KeyStroke`/`InputMap`/`ActionMap`
- Custom painting and animation with `Graphics2D` and `javax.swing.Timer`
- Encapsulation and separation between calculator logic and UI

### Screenshot

![Calculator after performing calculations, with the history panel populated](docs/screenshots/calculator.png)

### Build and run

```bash
mkdir -p out
javac -d out src/Calculator.java
java -cp out Calculator
```

### Keyboard shortcuts

| Key | Action |
| --- | --- |
| `0`-`9`, `.` | Enter a number |
| `+`, `-`, `*`, `/` | Operators (`Shift` + `=` / `8` also work) |
| `Enter` or `=` | Evaluate |
| `Backspace` | Delete last digit |
| `Esc` or `Delete` | Clear all |
| Numpad keys | Digits and operators |

## 2. Snake Game (Swing)

**File:** `src/SnakeGame.java`

A complete Snake game rendered with `Graphics2D` and driven by a Swing `Timer`.

### Features

- Grid-based Snake with keyboard controls
- Collision detection: walls, self, and obstacles
- Scoring system (`10 x level` points per food item)
- Level progression every 5 foods: faster game loop and new obstacles
- Pause/resume and instant restart
- Local **top-5 high scores** persisted in `~/.snake_highscores.txt`
- Procedurally generated sound effects using `javax.sound.sampled` (fails silently if no audio device is available)
- Animated food, gradient board, HUD and game-state overlays

### Concepts used

- Game loop with `javax.swing.Timer` and `ActionListener`
- Keyboard input with `KeyListener`
- Collision detection and grid-based game state
- Custom rendering with `Graphics2D`
- `JFrame` / `JPanel` organization
- Top-level/encapsulated helper classes (`GamePanel`, `Sound`)

### Screenshots

| Start screen | Gameplay |
| --- | --- |
| ![Snake start screen with instructions](docs/screenshots/snake-start.png) | ![Snake gameplay with score 10, food and the snake on the board](docs/screenshots/snake-running.png) |

### Build and run

```bash
mkdir -p out
javac -d out src/SnakeGame.java
java -cp out SnakeGame
```

### Controls

| Key | Action |
| --- | --- |
| Arrow keys or `W`, `A`, `S`, `D` | Change direction |
| `Space` | Start / pause / resume / play again |
| `P` | Pause or resume |
| `Enter` | Start or restart after game over |
| `R` | Reset the game |

## 3. School Management System (JavaFX)

**File:** `src/SchoolManagementSystem.java`

A JavaFX application managing students, teachers and grades with a login screen,
sidebar navigation, forms and `TableView` lists.

### Modules

1. **Login Interface** - credentials: **`admin` / `admin`** (press `Enter` in the password field to sign in)
2. **Student Registration Form** - add, update, delete and clear students (name, email, class)
3. **Teacher Management** - add, update, delete and clear teachers (name, email, subject)
4. **Grade Management** - assign grades (`/20`) to students for a course, with automatic remark:
   `Excellent` (>= 16), `Very good` (>= 14), `Good` (>= 12), `Pass` (>= 10), `Fail` (< 10)

### Features

- CRUD operations for all three modules (Create, Read, Update, Delete)
- `TableView` views with live updates through JavaFX properties and `ObservableList`
- Input validation (required fields, email format, score between 0 and 20)
- Confirmation dialogs before deletion
- Deleting a student also deletes their related grades
- Seeded sample data so the interface is populated on first launch
- Logout returns to the login screen
- All data is stored in memory (no database required)

### Concepts used

- JavaFX `Application`, `Stage`, `Scene`, layouts (`BorderPane`, `VBox`, `HBox`, `GridPane`, `StackPane`)
- Controls: `TextField`, `PasswordField`, `ComboBox`, `TableView`, `TableColumn`, `Alert`, `Button`, `Label`
- JavaFX properties: `StringProperty`, `DoubleProperty`, `ObjectProperty`
- `ObservableList` and observable bindings
- MVC-like separation: model classes (`Student`, `Teacher`, `Grade`) and view builders
- Event handling with lambdas and method references

### Screenshots

| Login | Student Management |
| --- | --- |
| ![Login screen with admin credentials entered](docs/screenshots/school-login.png) | ![Student management view with the registration form and student table](docs/screenshots/school-students.png) |
| **Teacher Management** | **Grade Management** |
| ![Teacher management view with the teacher form and table](docs/screenshots/school-teachers.png) | ![Grade management view with the grade form, score and remark columns](docs/screenshots/school-grades.png) |

### JavaFX setup

The JavaFX SDK is not bundled with standard JDK distributions. Download **OpenJFX 21+**
from <https://gluonhq.com/products/javafx/> and extract it, or download the
`javafx-base`, `javafx-graphics` and `javafx-controls` jars (with your platform
classifier) from Maven Central.

### Build and run (JavaFX SDK)

Assuming the SDK is extracted to `/path/to/javafx-sdk-21`:

```bash
mkdir -p out
javac --module-path /path/to/javafx-sdk-21/lib --add-modules javafx.controls \
      -d out src/SchoolManagementSystem.java

java --module-path /path/to/javafx-sdk-21/lib --add-modules javafx.controls \
     -cp out SchoolManagementSystem
```

On Windows use `;` instead of `:` as the classpath separator if needed. If you use
the individual Maven Central jars, point `--module-path` to the directory containing
`javafx-base`, `javafx-graphics` and `javafx-controls` jars instead of `lib`.

## OOP Concepts Practiced

- Encapsulation of state and behavior in dedicated classes
- Separation of concerns between UI components, event handlers and application logic
- Reusable helper classes and methods (custom button, model classes, UI factories)
- Inheritance and interfaces from Swing/JavaFX frameworks (`JFrame`, `JPanel`, `Application`)
- Event-driven programming with listeners, lambdas and observable properties
- Object composition and collections (`ArrayList`, `ObservableList`)

## Notes

- All source files are in the default package and compile independently.
- Run commands from the repository root.
- `SchoolManagementSystem` requires the JavaFX modules on the module path; the two
  Swing programs only need the standard JDK.
