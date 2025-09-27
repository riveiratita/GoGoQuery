package main;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Shopper {

    private final VBox productsContainer = new VBox(10);
    private String userEmail;
    private static final String DB_URL = "jdbc:mysql://localhost:3308/GoGoQuery-DB";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    private static int currentUserID;

    public static void setCurrentUserID(int userID) {
        currentUserID = userID;
    }

    public static int getCurrentUserID() {
        return currentUserID;
    }

    void display(Stage primaryStage, String email) {
        this.userEmail = email;

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        HBox header = createHeader(primaryStage);
        root.setTop(header);

        Label welcomeLabel = new Label("Welcome, " + extractUsername(userEmail));
        welcomeLabel.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
        welcomeLabel.setFont(new javafx.scene.text.Font("Arial", 24));

        VBox filterSection = createFilterSection();

        ScrollPane productScrollPane = new ScrollPane(productsContainer);
        productScrollPane.setFitToWidth(true);
        productScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        productScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        HBox content = new HBox(20, filterSection, productScrollPane);
        content.setPadding(new Insets(10));

        VBox centerSection = new VBox(10, welcomeLabel, content);
        centerSection.setPadding(new Insets(10));
        root.setCenter(centerSection);

        fetchProductsFromDatabase("");

        Scene scene = new Scene(root, 900, 700);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Shopper Home Page");
        primaryStage.show();
    }

    private HBox createHeader(Stage stage) {
        Label logo = new Label("Go Go Query");
        logo.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
        logo.setFont(new javafx.scene.text.Font("Arial", 24));

        TextField searchField = new TextField();
        searchField.setPromptText("Search Items...");
        searchField.setPrefWidth(300);

        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> {
            String query = searchField.getText().trim();
            if (!query.isEmpty()) {
                fetchProductsFromDatabase("WHERE LOWER(ItemName) LIKE ?", query);
            } else {
                fetchProductsFromDatabase("");
            }
        });

        Button myCartButton = new Button("My Cart");
        myCartButton.setOnAction(e -> showCartPage(stage));

        Button logOutButton = new Button("Log Out");
        logOutButton.setStyle("-fx-background-color: red; -fx-text-fill: white;");
        logOutButton.setOnAction(e -> {
            Login loginPage = new Login();
            loginPage.start(stage);
        });

        HBox header = new HBox(10, logo, searchField, searchButton, myCartButton, logOutButton);
        header.setPadding(new Insets(10));
        header.setStyle("-fx-background-color: #2c3e50;");
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private VBox createFilterSection() {
        Label filterLabel = new Label("Filter");
        filterLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: white; -fx-font-weight: bold;");

        ComboBox<String> categoryComboBox = new ComboBox<>();
        categoryComboBox.setPromptText("Select a category");
        populateCategories(categoryComboBox); // Load categories from database

        Button applyButton = new Button("Apply");
        applyButton.setOnAction(e -> {
            String selectedCategory = categoryComboBox.getValue();
            if (selectedCategory != null && !selectedCategory.isEmpty()) {
                fetchProductsFromDatabase("WHERE ItemCategory = ?", selectedCategory);
            } else {
                fetchProductsFromDatabase("");
            }
        });

        VBox filterContainer = new VBox(10, filterLabel, categoryComboBox, applyButton);
        filterContainer.setStyle("-fx-background-color: #34495e; -fx-padding: 15;");
        filterContainer.setPrefWidth(200);
        filterContainer.setAlignment(Pos.TOP_LEFT);

        return filterContainer;
    }

    
    private void populateCategories(ComboBox<String> categoryComboBox) {
        String sql = "SELECT DISTINCT ItemCategory FROM MsItem";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            List<String> categories = new ArrayList<>();
            while (rs.next()) {
                String category = rs.getString("ItemCategory");
                if (category != null && !category.trim().isEmpty()) {
                    categories.add(category);
                }
            }

            categoryComboBox.getItems().addAll(categories);

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to load categories from database.");
            alert.showAndWait();
        }
    }


    private void fetchProductsFromDatabase(String condition, String param) {
        productsContainer.getChildren().clear();

        String baseSQL = "SELECT ItemID, ItemName, ItemPrice, ItemStock, ItemCategory FROM MsItem ";
        String finalSQL = baseSQL + (condition != null ? condition : "");

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(finalSQL)) {

            if (condition != null && !condition.isEmpty()) {
                if (condition.startsWith("WHERE LOWER(ItemName) LIKE ?")) {
                	ps.setString(1, "%" + param.toLowerCase() + "%");
                } else if (condition.startsWith("WHERE ItemCategory = ?")) {
                	ps.setString(1, param);
                }
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int itemId = rs.getInt("ItemID");
                String name = rs.getString("ItemName");
                double price = rs.getDouble("ItemPrice");
                int stock = rs.getInt("ItemStock");
                String category = rs.getString("ItemCategory");

                HBox productBox = createProductBox(itemId, name, price, stock, category);
                productsContainer.getChildren().add(productBox);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to fetch products from database.");
            alert.showAndWait();
        }
    }

    
    private void fetchProductsFromDatabase(String condition) {
        fetchProductsFromDatabase(condition, null);
    }

   
    private HBox createProductBox(int itemId, String name, double price, int stock, String category) {
      
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white; -fx-cursor: hand;");

        nameLabel.setOnMouseClicked(e -> openItemDetailPage(itemId));

        Label priceLabel = new Label(String.format("$%.2f", price));
        priceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: orange; -fx-font-weight: bold;");

        Label stockLabel = new Label(stock + " Left");
        stockLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: red;");

        VBox productDetails = new VBox(5, nameLabel, priceLabel, stockLabel);
        productDetails.setAlignment(Pos.CENTER_LEFT);

        Label categoryLabel = new Label("Category: " + category);
        categoryLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: grey;");

        VBox detailsBox = new VBox(10, productDetails, categoryLabel);
        detailsBox.setAlignment(Pos.CENTER_LEFT);

        Pane imageBox = new Pane();
        imageBox.setPrefSize(100, 100);
        imageBox.setStyle("-fx-background-color: #808080; -fx-border-color: #cccccc; -fx-border-width: 2;");

        Label image = new Label("Image");
        image.setStyle("-fx-font-size: 14px; -fx-text-fill: black;");
        image.setAlignment(Pos.CENTER);

        
        StackPane imageStack = new StackPane(image);
        imageStack.setPrefSize(100, 100);

   
        HBox productBox = new HBox(10, imageStack, detailsBox);
        productBox.setPadding(new Insets(10));
        productBox.setStyle("-fx-background-color: #292d38; -fx-border-color: orange; -fx-border-radius: 5;");
        productBox.setPrefWidth(600);
        productBox.setAlignment(Pos.CENTER_LEFT);
        productBox.setOnMouseClicked(e -> openItemDetailPage(itemId));
        productBox.setCursor(javafx.scene.Cursor.HAND);

        return productBox;
    }

    private void openItemDetailPage(int itemId) {
        if (itemId != -1) {
            ItemDetail itemDetailPage = new ItemDetail(itemId, userEmail);
            itemDetailPage.display();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Item details not found.");
            alert.showAndWait();
        }
    }

    private void showCartPage(Stage stage) {
        Cart cart = new Cart();
        cart.display(stage);
    }

    private String extractUsername(String email) {
        return email.split("@")[0];
    }

  
    private int getItemIdByName(String itemName) {
        String sql = "SELECT ItemID FROM MsItem WHERE ItemName = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, itemName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("ItemID");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; 
    }


    public static class Item {
        private final int id;
        private final String name;
        private final double price;
        private final String description;

        public Item(int id, String name, double price, String description) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.description = description;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }
    }
}
