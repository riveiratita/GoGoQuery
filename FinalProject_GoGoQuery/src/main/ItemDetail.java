package main;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.sql.*;

public class ItemDetail {
    private final int itemId;
    private final String userEmail;
    private static final String DB_URL = "jdbc:mysql://localhost:3308/GoGoQuery-DB";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public ItemDetail(int itemId, String userEmail) {
        this.itemId = itemId;
        this.userEmail = userEmail;
    }

    public void display() {
        Stage detailStage = new Stage();
        detailStage.setTitle("Item Details");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #1e1e2f;");

        HBox header = createHeader(detailStage);
        root.setTop(header);

        HBox mainContent = new HBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.setAlignment(Pos.CENTER);

        Pane imageBox = new Pane();
        imageBox.setPrefSize(300, 300);
        imageBox.setStyle("-fx-background-color: #d3d3d3; -fx-border-color: #cccccc; -fx-border-width: 2;");

        Label image = new Label("Image");
        image.setStyle("-fx-font-size: 14px; -fx-text-fill: black;");
        image.setAlignment(Pos.CENTER);

        StackPane imageStack = new StackPane(image);
        imageStack.setPrefSize(300, 300);

        VBox detailsBox = new VBox(10);
        detailsBox.setAlignment(Pos.TOP_LEFT);

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM MsItem WHERE ItemID = ?")) {
            stmt.setInt(1, itemId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String name = rs.getString("ItemName");
                double price = rs.getDouble("ItemPrice");
                int stock = rs.getInt("ItemStock");
                String description = rs.getString("ItemDesc");
                String category = rs.getString("ItemCategory");

                // Name
                Label nameLabel = new Label(name);
                nameLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");

                // Price
                Label priceLabel = new Label(String.format("$%.2f", price));
                priceLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: orange;");

                // Category
                Label categoryLabel = new Label("Category: " + category);
                categoryLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: grey;");

                // Specifications
                Label detailTitle = new Label("Item Detail");
                detailTitle.setStyle("-fx-font-size: 16px; -fx-text-fill: orange; -fx-underline: true;");

                Text descriptionText = new Text("Specification: \n" + description);
                descriptionText.setStyle("-fx-font-size: 12px; -fx-fill: white;");

                // Quantity and Stock
                Spinner<Integer> quantitySpinner = new Spinner<>(1, stock, 1);
                quantitySpinner.setEditable(true);
                Label stockLabel = new Label("Stock: " + stock);
                stockLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: white;");

                HBox stockBox = new HBox(10, new Label("Set item quantity:"), quantitySpinner, stockLabel);
                stockBox.setAlignment(Pos.CENTER_LEFT);

                // Add to Cart Button
                Button addToCartButton = new Button("Add to Cart");
                addToCartButton.setStyle("-fx-background-color: orange; -fx-text-fill: white; -fx-font-weight: bold;");
                addToCartButton.setOnAction(e -> addToCart(itemId, quantitySpinner.getValue()));

                // Best Seller Label
                Label bestSellerLabel = new Label("Best Seller!");
                bestSellerLabel.setStyle("-fx-background-color: purple; -fx-text-fill: white; -fx-padding: 5;");

                // Combine everything
                detailsBox.getChildren().addAll(
                        bestSellerLabel, nameLabel, priceLabel, categoryLabel, detailTitle,
                        descriptionText, stockBox, addToCartButton
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
            detailsBox.getChildren().add(new Label("Failed to load item details."));
        }

        mainContent.getChildren().addAll(imageStack, detailsBox);
        root.setCenter(mainContent);

        Scene scene = new Scene(root, 900, 600);
        detailStage.setScene(scene);
        detailStage.initOwner(null); 
        detailStage.show();
    }

    private HBox createHeader(Stage stage) {
        Label logo = new Label("Go Go Query");
        logo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: orange;");

        TextField searchField = new TextField();
        searchField.setPromptText("Search Items...");
        searchField.setPrefWidth(300);

        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> {
        });

        Button cartButton = new Button("My Cart");
        cartButton.setOnAction(e -> showCart(stage));

        Button logOutButton = new Button("Log Out");
        logOutButton.setStyle("-fx-background-color: red; -fx-text-fill: white;");
        logOutButton.setOnAction(e -> {
            Login loginPage = new Login();
            loginPage.start(stage);
        });

        HBox header = new HBox(10, logo, searchField, searchButton, cartButton, logOutButton);
        header.setPadding(new Insets(10));
        header.setStyle("-fx-background-color: #2c3e50;");
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private void addToCart(int itemId, int quantity) {
        String sql = "INSERT INTO MsCart (UserID, ItemID, Quantity) " +
                     "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE Quantity = Quantity + ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

        	ps.setInt(1, Shopper.getCurrentUserID());
        	ps.setInt(2, itemId);
        	ps.setInt(3, quantity);
        	ps.setInt(4, quantity);
        	ps.executeUpdate();

            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Item added to cart successfully!");
            alert.showAndWait();
        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to add item to cart.");
            alert.showAndWait();
        }
    }

    private void showCart(Stage stage) {
        Cart cart = new Cart();
        cart.display(stage);
    }
}
