package main;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;
import java.time.Period;

public class Registration extends Application {

	private TextField emailField;
	private PasswordField passwordField;
	private PasswordField confirmPasswordField;
	private DatePicker dobPicker;
	private RadioButton maleRadio, femaleRadio;
	private CheckBox termsCheckBox;
	private ToggleGroup genderGroup;
	private Connection connection;

	private Button registerButton; 

	@Override
	public void start(Stage primaryStage) {
		setupDatabaseConnection();
		
		Label goGoLabel = new Label("Go Go");
		Label queryLabel = new Label("Query");
		goGoLabel.setStyle(
				"-fx-font-size: 50px; -fx-font-weight: bold; -fx-font-style: italic; -fx-text-fill: white; -fx-translate-y: 60px;");
		queryLabel.setStyle(
				"-fx-font-size: 70px; -fx-font-weight: bold; -fx-font-style: italic; -fx-text-fill: #e56e05;");

		VBox titleContainer = new VBox(goGoLabel, queryLabel);
		titleContainer.setAlignment(Pos.BOTTOM_LEFT);
		titleContainer.setSpacing(0);

		GridPane formPane = createRegistrationForm(primaryStage);

		VBox vBox = new VBox(titleContainer, formPane);
		vBox.setAlignment(Pos.TOP_CENTER);
		vBox.setSpacing(20);
		vBox.setPadding(new Insets(20));
		vBox.setStyle("-fx-background-color: #2b2b38; -fx-pref-width: 1440px; -fx-pref-height: 900px;");

		Scene scene = new Scene(vBox, 900, 700);
		primaryStage.setScene(scene);
		primaryStage.setTitle("User Registration");
		primaryStage.show();
	}

	private GridPane createRegistrationForm(Stage primaryStage) {
		GridPane formPane = new GridPane();
		formPane.setAlignment(Pos.TOP_CENTER);
		formPane.setVgap(10);
		formPane.setHgap(10);
		formPane.setPadding(new Insets(20));
		formPane.setStyle(
				"-fx-background-color: #FFFFFF; -fx-background-radius: 10px; -fx-border-width: 2px; -fx-border-radius: 10px;");
		formPane.setMaxWidth(400);

		Label registerLabel = new Label("Register");
		registerLabel.setStyle("-fx-font-size: 25px; -fx-font-weight: bolder; -fx-text-fill: #000000;");

		Label emailLabel = new Label("Email");
		emailField = new TextField();

		Label passwordLabel = new Label("Password");
		passwordField = new PasswordField();

		Label confirmPasswordLabel = new Label("Confirm Password");
		confirmPasswordField = new PasswordField();

		Label dobLabel = new Label("Date of Birth");
		dobPicker = new DatePicker();

		Label genderLabel = new Label("Gender");
		maleRadio = new RadioButton("Male");
		femaleRadio = new RadioButton("Female");
		genderGroup = new ToggleGroup();
		maleRadio.setToggleGroup(genderGroup);
		femaleRadio.setToggleGroup(genderGroup);

		HBox genderBox = new HBox(10, maleRadio, femaleRadio);
		genderBox.setAlignment(Pos.CENTER);

		termsCheckBox = new CheckBox();
		Text termsStaticText = new Text("I accept the ");
		Text termsText = new Text("Terms and Conditions");
		termsText.setFill(Color.BLUE);
		termsText.setUnderline(true);
		TextFlow termsTextFlow = new TextFlow(termsStaticText, termsText);

		GridPane termsGrid = new GridPane();
		termsGrid.setHgap(5);
		termsGrid.add(termsCheckBox, 0, 0);
		termsGrid.add(termsTextFlow, 1, 0);

		registerButton = new Button("Register");
		registerButton.setStyle("-fx-background-color: #e56e05; -fx-text-fill: white;");
		registerButton.setOnAction(e -> handleRegistration(primaryStage));

		Text staticText = new Text("Already have an account? Sign in ");
		Hyperlink loginLink = new Hyperlink("Here!");
		loginLink.setOnAction(event -> {
			Login loginPage = new Login();
			loginPage.start(primaryStage);
		});
		TextFlow loginTextFlow = new TextFlow(staticText, loginLink);

		formPane.add(registerLabel, 0, 0);
		formPane.add(emailLabel, 0, 1);
		formPane.add(emailField, 0, 2);
		formPane.add(passwordLabel, 0, 3);
		formPane.add(passwordField, 0, 4);
		formPane.add(confirmPasswordLabel, 0, 5);
		formPane.add(confirmPasswordField, 0, 6);
		formPane.add(dobLabel, 0, 7);
		formPane.add(dobPicker, 0, 8);
		formPane.add(genderLabel, 0, 9);
		formPane.add(genderBox, 0, 10);
		formPane.add(termsGrid, 0, 11);
		formPane.add(registerButton, 0, 12);
		formPane.add(loginTextFlow, 0, 13);

		return formPane;
	}

	private void setupDatabaseConnection() {
		try {
			connection = DriverManager.getConnection("jdbc:mysql://localhost:3308/GoGoQuery-DB", "root", "");
			System.out.println("Database connected!");
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void handleRegistration(Stage primaryStage) {

		registerButton.setDisable(true);

		if (validateInputs()) {
			String email = emailField.getText();
			String password = passwordField.getText();
			LocalDate dob = dobPicker.getValue();
			String gender = maleRadio.isSelected() ? "Male" : "Female";
			String role = "User";  

			try {

				if (isEmailAlreadyRegistered(email)) {
					showAlert(Alert.AlertType.ERROR, "Registration Failed",
							"Email is already registered. Please use a different email.");
					return;
				}
				String sql = "INSERT INTO MsUser (UserEmail, UserPassword, UserDOB, UserGender, UserRole) VALUES (?, ?, ?, ?, ?)";
				PreparedStatement ps = connection.prepareStatement(sql);
				ps.setString(1, email);
				ps.setString(2, password);
				ps.setString(3, dob.toString());
				ps.setString(4, gender);
				ps.setString(5, role);
				ps.executeUpdate();

				SelectRole selectRolePage = new SelectRole(email, password, dob.toString());
				selectRolePage.display(primaryStage);

			} catch (SQLException e) {
				e.printStackTrace();
				showAlert(Alert.AlertType.ERROR, "Database Error",
						"An error occurred while registering. Please try again.");
			} finally {

				registerButton.setDisable(false);
			}
		} else {

			registerButton.setDisable(false);
		}
	}

	private boolean validateInputs() {
		String email = emailField.getText();
		String password = passwordField.getText();
		String confirmPassword = confirmPasswordField.getText();
		LocalDate dob = dobPicker.getValue();

		if (email.isEmpty() || !email.endsWith("@gomail.com")) {
			showAlert(Alert.AlertType.ERROR, "Validation Error", "Email must end with '@gomail.com'.");
			return false;
		}

		if (password.isEmpty() || !validateAlphanumeric(password) || !password.equals(confirmPassword)) {
			showAlert(Alert.AlertType.ERROR, "Validation Error",
					"Password must be alphanumeric, match confirmation, and contain at least one letter and one number.");
			return false;
		}

		if (dob == null || Period.between(dob, LocalDate.now()).getYears() < 17) {
			showAlert(Alert.AlertType.ERROR, "Validation Error", "You must be at least 17 years old.");
			return false;
		}

		if (!termsCheckBox.isSelected()) {
			showAlert(Alert.AlertType.ERROR, "Validation Error", "You must accept the Terms and Conditions.");
			return false;
		}

		return true;
	}

	private boolean validateAlphanumeric(String input) {
		boolean hasAlphabetic = false;
		boolean hasNumeric = false;

		for (char c : input.toCharArray()) {
			if (Character.isLetter(c)) {
				hasAlphabetic = true;
			} else if (Character.isDigit(c)) {
				hasNumeric = true;
			}

			if (hasAlphabetic && hasNumeric) {
				return true;
			}
		}
		return false;
	}

	private boolean isEmailAlreadyRegistered(String email) {
		try {
			String sql = "SELECT COUNT(*) FROM MsUser WHERE LOWER(UserEmail) = LOWER(?)";
			PreparedStatement ps = connection.prepareStatement(sql);
			ps.setString(1, email);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while checking the email.");
		}
		return false;
	}

	private void showAlert(Alert.AlertType type, String title, String message) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}

	public static void main(String[] args) {
		launch(args);
	}
}
	