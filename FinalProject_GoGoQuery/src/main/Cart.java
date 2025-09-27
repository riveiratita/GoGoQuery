package main;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.*;

public class Cart {
	private static final String DB_URL = "jdbc:mysql://localhost:3308/GoGoQuery-DB";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = "";

	private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
	private double grandTotal;

	private VBox productList;
	private Label totalPriceLabel;
	private ScrollPane itemsScroll;

	public void display(Stage primaryStage) {
		Stage cartStage = new Stage();
		cartStage.setTitle("My Cart");

		BorderPane root = new BorderPane();
		root.setPrefSize(900, 600);
		root.setStyle("-fx-background-color: #1e1e2f;");

		HBox header = createHeader(cartStage);
		root.setTop(header);

		HBox mainContent = new HBox(30);
		mainContent.setPadding(new Insets(20));

		VBox itemsContainer = new VBox(20);
		itemsContainer.setPrefWidth(600);

		// Ambil userEmail dari database menggunakan UserID
		String userEmail = getUserEmailFromDB();
		String username = extractUsername(userEmail);

		Label userCartLabel = new Label(username + "'s Cart");
		userCartLabel.setStyle("-fx-font-size: 36px; -fx-text-fill: orange; -fx-font-weight: bold;");

		Label itemCountLabel = new Label();
		itemCountLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: white;");

		itemsScroll = new ScrollPane();
		itemsScroll.setFitToWidth(true);
		itemsScroll.setStyle("-fx-background: transparent; -fx-border-color: transparent;");
		itemsScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

		productList = new VBox(20);
		productList.setPadding(new Insets(20, 0, 20, 0));

		fetchCartItems();
		itemCountLabel.setText("Showing " + cartItems.size() + " products in cart");

		for (CartItem item : cartItems) {
			HBox itemBox = createCartItemBox(item);
			productList.getChildren().add(itemBox);
		}

		itemsScroll.setContent(productList);
		itemsContainer.getChildren().addAll(userCartLabel, itemCountLabel, itemsScroll);

		VBox billingBox = createBillingSummaryBox(cartStage);

		mainContent.getChildren().addAll(itemsContainer, billingBox);
		root.setCenter(mainContent);

		Scene scene = new Scene(root);
		cartStage.setScene(scene);
		cartStage.initOwner(primaryStage);
		cartStage.show();
	}

	private HBox createHeader(Stage stage) {
		HBox header = new HBox(20);
		header.setPadding(new Insets(10));
		header.setAlignment(Pos.CENTER_LEFT);
		header.setStyle("-fx-background-color: #2c3e50;");

		Label logo = new Label("Go Go Query");
		logo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: orange;");

		TextField searchField = new TextField();
		searchField.setPromptText("Search Items in GoGoQuery Store");
		searchField.setPrefWidth(300);

		Button searchButton = new Button("Search");

		Button myCartButton = new Button("My Cart");
		myCartButton.setStyle("-fx-background-color: #3b3b4a; -fx-text-fill: white;");

		Button logOutButton = new Button("Log Out");
		logOutButton.setStyle("-fx-background-color: red; -fx-text-fill: white;");
		logOutButton.setOnAction(e -> {
			Login loginPage = new Login();
			loginPage.start(stage);
		});

		header.getChildren().addAll(logo, searchField, searchButton, myCartButton, logOutButton);
		return header;
	}

	private HBox createCartItemBox(CartItem item) {
		HBox itemBox = new HBox(20);
		itemBox.setPadding(new Insets(10));
		itemBox.setAlignment(Pos.CENTER_LEFT);
		itemBox.setStyle("-fx-background-color: #292d38; -fx-border-width: 1;");

		Pane imageBox = new Pane();
		imageBox.setPrefSize(60, 60);
		imageBox.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-width: 1;");

		Label imagePlaceholder = new Label("Image");
		imagePlaceholder.setStyle("-fx-text-fill: black;");
		StackPane imageStack = new StackPane(imagePlaceholder);
		imageStack.setPrefSize(60, 60);
		imageBox.getChildren().add(imageStack);

		VBox detailsBox = new VBox(5);
		Label nameLabel = new Label(item.getItemName());
		nameLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: white; -fx-font-weight: bold;");
		Label priceLabel = new Label(String.format("$%.2f", item.getPrice()));
		priceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: orange;");
		detailsBox.getChildren().addAll(nameLabel, priceLabel);

		Spinner<Integer> quantitySpinner = new Spinner<>(1, 100, item.getQuantity());
		quantitySpinner.setEditable(true);
		quantitySpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
			item.setQuantity(newVal);
			updateTotalLabel(totalPriceLabel);
		});

		Button removeButton = new Button("X");
		removeButton.setStyle("-fx-background-color: red; -fx-text-fill: white; -fx-font-weight: bold;");
		removeButton.setOnAction(e -> {
			removeItem(item.getItemID());
			fetchCartItems();
			refreshItemsDisplay(productList);
			updateTotalLabel(totalPriceLabel);
		});

		Region spacer = new Region();
		HBox.setHgrow(spacer, Priority.ALWAYS);

		itemBox.getChildren().addAll(imageBox, detailsBox, spacer, quantitySpinner, removeButton);

		return itemBox;
	}

	private VBox createBillingSummaryBox(Stage cartStage) {
		VBox billingBox = new VBox(20);
		billingBox.setPadding(new Insets(20));
		billingBox.setAlignment(Pos.TOP_LEFT);
		billingBox.setStyle(
				"-fx-background-color: #2c2c3c; -fx-border-color: #444; -fx-border-width: 1; -fx-background-radius: 5;");

		Label billingTitle = new Label("Billing summary");
		billingTitle.setStyle("-fx-font-size: 18px; -fx-text-fill: white; -fx-font-weight: bold;");

		totalPriceLabel = new Label();
		totalPriceLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: orange; -fx-font-weight: bold;");
		updateTotalLabel(totalPriceLabel);

		Label noteLabel = new Label("*Tax and delivery cost included");
		noteLabel.setStyle("-fx-text-fill: grey; -fx-font-size: 12px;");

		Button checkoutBtn = new Button("Checkout Items");
		checkoutBtn.setStyle(
				"-fx-background-color: orange; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10px 20px;");
		checkoutBtn.setOnAction(e -> checkoutCart(cartStage));

		billingBox.getChildren().addAll(billingTitle, totalPriceLabel, noteLabel, checkoutBtn);

		return billingBox;
	}

	private void fetchCartItems() {
		cartItems.clear();
		grandTotal = 0;

		String sql = "SELECT c.ItemID, i.ItemName, i.ItemPrice, c.Quantity "
				+ "FROM mscart c JOIN msitem i ON c.ItemID = i.ItemID " + "WHERE c.UserID = ?";
		try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
				PreparedStatement st = conn.prepareStatement(sql)) {

			st.setInt(1, Shopper.getCurrentUserID());
			ResultSet rs = st.executeQuery();

			while (rs.next()) {
				int itemID = rs.getInt("ItemID");
				String itemName = rs.getString("ItemName");
				double price = rs.getDouble("ItemPrice");
				int quantity = rs.getInt("Quantity");

				cartItems.add(new CartItem(itemID, itemName, price, quantity));
				grandTotal += price * quantity;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to fetch cart items.");
			alert.showAndWait();
		}
	}

	private void removeItem(int itemID) {
		String sql = "DELETE FROM mscart WHERE UserID = ? AND ItemID = ?";
		try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, Shopper.getCurrentUserID());
			stmt.setInt(2, itemID);
			stmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to remove item from cart.");
			alert.showAndWait();
		}
	}

	private void checkoutCart(Stage cartStage) {
		Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to checkout your cart?",
				ButtonType.OK, ButtonType.CANCEL);
		confirm.showAndWait().ifPresent(e -> {
			if (e == ButtonType.OK) {
				try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
					conn.setAutoCommit(false); 

					String insertHeaderSQL = "INSERT INTO transactionheader (UserID, DateCreated, Status) VALUES (?, CURDATE(), 'In Queue')";
					PreparedStatement psHeader = conn.prepareStatement(insertHeaderSQL,
							Statement.RETURN_GENERATED_KEYS);
					psHeader.setInt(1, Shopper.getCurrentUserID());
					psHeader.executeUpdate();

					ResultSet generatedKeys = psHeader.getGeneratedKeys();
					int transactionID = generatedKeys.next() ? generatedKeys.getInt(1) : -1;

					if (transactionID == -1) {
						throw new SQLException("Failed to retrieve transaction ID.");
					}

					String insertDetailSQL = "INSERT INTO transactiondetail (TransactionID, ItemID, Quantity) VALUES (?, ?, ?)";
					String updateStockSQL = "UPDATE msitem SET ItemStock = ItemStock - ? WHERE ItemID = ?";
					String clearCartSQL = "DELETE FROM mscart WHERE UserID = ?";

					for (CartItem item : cartItems) {
						PreparedStatement ps = conn.prepareStatement(insertDetailSQL);
						ps.setInt(1, transactionID);
						ps.setInt(2, item.getItemID());
						ps.setInt(3, item.getQuantity());
						ps.executeUpdate();

						PreparedStatement psStock = conn.prepareStatement(updateStockSQL);
						psStock.setInt(1, item.getQuantity());
						psStock.setInt(2, item.getItemID());
						psStock.executeUpdate();
					}

					PreparedStatement psClear = conn.prepareStatement(clearCartSQL);
					psClear.setInt(1, Shopper.getCurrentUserID());
					psClear.executeUpdate();

					conn.commit();

					Alert success = new Alert(Alert.AlertType.INFORMATION,
							"Transaction successful! Your order is now in queue.");
					success.showAndWait();
					cartStage.close();

				} catch (SQLException a) {
					a.printStackTrace();
					Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to checkout cart.");
					alert.showAndWait();
				}
			}
		});
	}

	private void updateTotalLabel(Label label) {
		grandTotal = cartItems.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
		label.setText("Total : $" + String.format("%.2f", grandTotal));
	}

	private void updateTotalLabel() {
		updateTotalLabel(totalPriceLabel);
	}

	private void refreshItemsDisplay(VBox productList) {
		productList.getChildren().clear();
		for (CartItem item : cartItems) {
			HBox itemBox = createCartItemBox(item);
			productList.getChildren().add(itemBox);
		}
	}

	private String getUserEmailFromDB() {
		String userEmail = "user@example.com";
		String sql = "SELECT UserEmail FROM MsUser WHERE UserID = ?";

		try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, Shopper.getCurrentUserID());
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				userEmail = rs.getString("UserEmail");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return userEmail;
	}

	// Metode extractUsername untuk mengambil username dari email
	private String extractUsername(String email) {
		return email.split("@")[0];
	}

	public static class CartItem {
		private final int itemID;
		private final String itemName;
		private final double price;
		private int quantity;

		public CartItem(int itemID, String itemName, double price, int quantity) {
			this.itemID = itemID;
			this.itemName = itemName;
			this.price = price;
			this.quantity = quantity;
		}

		public int getItemID() {
			return itemID;
		}

		public String getItemName() {
			return itemName;
		}

		public double getPrice() {
			return price;
		}

		public int getQuantity() {
			return quantity;
		}

		public void setQuantity(int q) {
			this.quantity = q;
		}
	}
}
