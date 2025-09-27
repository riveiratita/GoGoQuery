package main;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

import java.sql.*;

public class Login extends Application {

	private Connection connection;

	@Override
	public void start(Stage primaryStage) {
		setupDatabaseConnection();

		primaryStage.setTitle("Go Go Query - Login");

		StackPane root = new StackPane();
		root.setStyle("-fx-background-color: #2b2b38;");

		Label titleLabel = new Label("Go Go");
		Label titleLabel2 = new Label("Query");
		titleLabel
				.setStyle("-fx-font-size: 80px; -fx-font-weight: bold; -fx-font-style: italic; -fx-text-fill: white;");
		titleLabel2.setStyle(
				"-fx-font-size: 95px; -fx-font-weight: bold; -fx-font-style: italic; -fx-text-fill: #e56e05;");

		VBox titleContainer = new VBox(titleLabel, titleLabel2);
		titleContainer.setAlignment(Pos.BOTTOM_LEFT);

		// Login Form
		Label loginLabel = new Label("Login");
		loginLabel.setStyle("-fx-font-size: 25px; -fx-font-weight: bolder; -fx-text-fill: #000000;");

		TextField emailField = new TextField();
		emailField.setPromptText("Enter your email");

		PasswordField passwordField = new PasswordField();
		passwordField.setPromptText("Enter your password");

		Button loginButton = new Button("Login");
		loginButton.setStyle(
				"-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white; -fx-background-color: #e56e05;");
		loginButton.setOnAction(event -> {
			String email = emailField.getText().trim();
			String password = passwordField.getText().trim();

			if (email.isEmpty() || password.isEmpty()) {
				showAlert(Alert.AlertType.ERROR, "Login Failed", "Please fill out all fields.");
			} else {
				validateCredentials(email, password, primaryStage);
			}
		});

		Text staticText = new Text("New user? Register ");
		Hyperlink registerLink = new Hyperlink("here!");
		registerLink.setOnAction(event -> {
			Registration registrationPage = new Registration();
			registrationPage.start(primaryStage);
		});
		TextFlow registerTextFlow = new TextFlow(staticText, registerLink);

		GridPane form = new GridPane();
		form.setAlignment(Pos.CENTER);
		form.setVgap(10);
		form.setHgap(10);
		form.setPadding(new Insets(20));
		form.setStyle(
				"-fx-background-color: white; -fx-background-radius: 10px; -fx-border-width: 2px; -fx-border-radius: 10px;");
		form.setMaxWidth(400);

		form.add(loginLabel, 0, 0);
		form.add(emailField, 0, 1);
		form.add(passwordField, 0, 2);
		form.add(loginButton, 0, 3);
		form.add(registerTextFlow, 0, 4);

		VBox container = new VBox(titleContainer, form);
		container.setAlignment(Pos.CENTER);
		container.setSpacing(20);
		container.setPadding(new Insets(20));

		root.getChildren().add(container);

		primaryStage.setScene(new Scene(root, 900, 700));
		primaryStage.show();
	}

	private void setupDatabaseConnection() {
		try {
			connection = DriverManager.getConnection("jdbc:mysql://localhost:3308/GoGoQuery-DB", "root", "");
			System.out.println("Database connected!");
		} catch (SQLException e) {
			e.printStackTrace();
			showAlert(Alert.AlertType.ERROR, "Database Error", "Unable to connect to the database.");
		}
	}

	private void validateCredentials(String email, String password, Stage primaryStage) {
		String sql = "SELECT UserID, UserRole FROM MsUser WHERE LOWER(UserEmail) = LOWER(?) AND UserPassword = ?";
		try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/GoGoQuery-DB", "root", "");
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, email);
			ps.setString(2, password);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				int userID = rs.getInt("UserID");
				String role = rs.getString("UserRole");

				Shopper.setCurrentUserID(userID);

				showSuccessAlertAndRedirect(primaryStage, role, email);

			} else {
				showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid email or password.");
			}
		} catch (SQLException e) {
			e.printStackTrace();
			showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred during login.");
		}
	}

	private void showSuccessAlertAndRedirect(Stage primaryStage, String role, String email) {
		Alert alert = new Alert(Alert.AlertType.INFORMATION);
		alert.setTitle("Login Success");
		alert.setHeaderText(null);
		alert.setContentText("Welcome, " + email + "!");

		alert.showAndWait().ifPresent(response -> {
			if (response == ButtonType.OK) {
				if ("Manager".equalsIgnoreCase(role)) {
					ManagerHome managerHome = new ManagerHome();
					managerHome.start(primaryStage);
				} else {
					Shopper shopperPage = new Shopper();
					shopperPage.display(primaryStage, email);
				}
			}
		});
	}

	private void showAlert(Alert.AlertType alertType, String title, String message) {
		Alert alert = new Alert(alertType);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}

	public static void main(String[] args) {
		launch(args);
	}
}
