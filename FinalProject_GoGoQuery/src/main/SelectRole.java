package main;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SelectRole {

    private Connection connection;
    private String userEmail;
    private String userPassword;
    private String userDob;

    public SelectRole(String email, String password, String dob) {
        this.userEmail = email;
        this.userPassword = password;
        this.userDob = dob;
        setupDatabaseConnection();
    }

    public void display(Stage primaryStage) {
        primaryStage.setTitle("Select Role");

        Label titleLabel = new Label("Go Go Query");
        titleLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #ff9900;");
        titleLabel.setAlignment(Pos.CENTER);

    
        VBox managerBox = createRoleBox(
        	    "Manager",
        	    "Manage products and deliveries, be the ruler!",
        	    "Register as Manager",
        	    "Manager",
        	    primaryStage
        	);

        	VBox shopperBox = createRoleBox(
        	    "Shopper",
        	    "Search products, manage your cart, go shopping!",
        	    "Register as Shopper",
        	    "Shopper",
        	    primaryStage
        	);


        HBox roleSelectionBox = new HBox(50, managerBox, shopperBox);
        roleSelectionBox.setAlignment(Pos.CENTER);
        roleSelectionBox.setPadding(new Insets(20));

        // Main Layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);
        mainLayout.setCenter(roleSelectionBox);
        mainLayout.setPadding(new Insets(30));
        mainLayout.setStyle("-fx-background-color: #2b2b38;");

        Scene scene = new Scene(mainLayout, 900, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createRoleBox(String roleName, String roleDescription, String buttonText, String role, Stage primaryStage) {
        Label roleLabel = new Label(roleName);
        roleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #000000;");

        Label descriptionLabel = new Label(roleDescription);
        descriptionLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666666;");

        Button roleButton = new Button(buttonText);
        roleButton.setStyle("-fx-background-color: #ff9900; -fx-text-fill: white; -fx-font-size: 14px;");
        roleButton.setOnAction(e -> handleRoleSelection(role, primaryStage));

        VBox roleBox = new VBox(15, roleLabel, descriptionLabel, roleButton);
        roleBox.setAlignment(Pos.CENTER);
        roleBox.setStyle("-fx-background-color: white; -fx-padding: 20px; -fx-background-radius: 10px; -fx-border-radius: 10px;");
        roleBox.setPrefSize(300, 200);

        return roleBox;
    }

    private void handleRoleSelection(String role, Stage primaryStage) {
        try {
      
            String sql = "UPDATE MsUser SET UserRole = ? WHERE UserEmail = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, role);  
            ps.setString(2, userEmail);  

            int updatedRows = ps.executeUpdate();

            if (updatedRows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Role Selection Success",
                        "Your role has been set to: " + role + "\nPlease log in to continue.");

                Login loginPage = new Login();
                loginPage.start(primaryStage);
            } else {
                showAlert(Alert.AlertType.ERROR, "Role Selection Failed",
                        "User not found. Please register again.");
            }

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Error updating role: " + e.getMessage());
        }
    }


    private void setupDatabaseConnection() {
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3308/GoGoQuery-DB", "root", "");
            System.out.println("Database connected successfully!");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to connect to database.\n" + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
