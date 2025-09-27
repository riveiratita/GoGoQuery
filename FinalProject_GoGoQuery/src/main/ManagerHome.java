package main;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;

public class ManagerHome extends Application {

    private static final String DB_URL = "jdbc:mysql://localhost:3308/GoGoQuery-DB";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    @Override
    public void start(Stage primaryStage) {

        BorderPane managerPage = new BorderPane();

        MenuBar menuBar = new MenuBar();
        Menu menu = new Menu("Menu");
        MenuItem addItemMenu = new MenuItem("Add Item");
        MenuItem manageQueueMenu = new MenuItem("Manage Queue");
        MenuItem logoutMenu = new MenuItem("Log Out");

        menu.getItems().addAll(addItemMenu, manageQueueMenu, logoutMenu);
        menuBar.getMenus().add(menu);
        managerPage.setTop(menuBar);

        VBox managerContent = new VBox(20);
        managerContent.setPadding(new Insets(20));
        managerContent.setStyle("-fx-background-color: #f4f4f4;");

        Label welcomeMessage = new Label("Welcome to GoGoQuery Manager 2.0");
        welcomeMessage.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-text-fill: #333;");

        managerContent.getChildren().add(welcomeMessage);
        managerPage.setCenter(managerContent);

        Scene managerScene = new Scene(managerPage, 900, 700);

        BorderPane addItemPage = new BorderPane();
        MenuBar addItemMenuBar = new MenuBar();
        Menu addItemMenuList = new Menu("Menu");
        MenuItem backToManagerMenu = new MenuItem("Back to Manager Page");
        addItemMenuList.getItems().add(backToManagerMenu);
        addItemMenuBar.getMenus().add(addItemMenuList);
        addItemPage.setTop(addItemMenuBar);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));
        form.setStyle("-fx-background-color: #D4E6F1; -fx-border-color: #000; -fx-border-width: 2;");

        Label nameLabel = new Label("Item Name:");
        TextField nameField = new TextField();

        Label descLabel = new Label("Item Desc:");
        TextArea descField = new TextArea();

        Label priceLabel = new Label("Item Price:");
        TextField priceField = new TextField();

        Label categoryLabel = new Label("Item Category:");
        TextField categoryField = new TextField();

        Label quantityLabel = new Label("Quantity:");
        Spinner<Integer> quantitySpinner = new Spinner<>(1, 300, 1);
        quantitySpinner.setEditable(true);

        Button addButton = new Button("Add Item");
        addButton.setStyle("-fx-background-color: #28A745; -fx-text-fill: white; -fx-font-weight: bold;");

        form.add(nameLabel, 0, 0);
        form.add(nameField, 1, 0);
        form.add(descLabel, 0, 1);
        form.add(descField, 1, 1);
        form.add(priceLabel, 0, 2);
        form.add(priceField, 1, 2);
        form.add(categoryLabel, 0, 3);
        form.add(categoryField, 1, 3);
        form.add(quantityLabel, 0, 4);
        form.add(quantitySpinner, 1, 4);
        form.add(addButton, 1, 5);

        addItemPage.setCenter(form);
        Scene addItemScene = new Scene(addItemPage, 800, 600);

        addItemMenu.setOnAction(event -> primaryStage.setScene(addItemScene));
        backToManagerMenu.setOnAction(event -> primaryStage.setScene(managerScene));

        logoutMenu.setOnAction(event -> {
            Alert logoutAlert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to log out?");
            logoutAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    primaryStage.close();
                }
            });
        });

        addButton.setOnAction(event -> {
            String name = nameField.getText();
            String desc = descField.getText();
            String priceText = priceField.getText();
            String category = categoryField.getText();
            String stock = quantitySpinner.getValue().toString();

            if (name.isEmpty() || desc.isEmpty() || priceText.isEmpty() || category.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Insert Error", "All fields must be filled out.");
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceText);
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Insert Error", "Invalid price format.");
                return;
            }

            try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                String sql = "INSERT INTO MsItem (ItemID, ItemName, ItemPrice, ItemDesc, ItemStock, ItemCategory) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = connection.prepareStatement(sql);

                int itemID = (int) (Math.random() * 100000);
                ps.setInt(1, itemID);
                ps.setString(2, name);
                ps.setDouble(3, price);
                ps.setString(4, desc);
                ps.setString(5, stock);
                ps.setString(6, category);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    showAlert(Alert.AlertType.INFORMATION, "Insert Success", "Item added successfully.");
                    nameField.clear();
                    descField.clear();
                    priceField.clear();
                    categoryField.clear();
                    quantitySpinner.getValueFactory().setValue(1);
                } else {
                    showAlert(Alert.AlertType.ERROR, "Insert Error", "Failed to add the item.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database Error", "Error adding item: " + e.getMessage());
            }
        });

        manageQueueMenu.setOnAction(event -> {
            ManageQueue manageQueuePage = new ManageQueue();
            manageQueuePage.start(primaryStage);
        });

        primaryStage.setScene(managerScene);
        primaryStage.setTitle("Manager Home");
        primaryStage.show();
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
