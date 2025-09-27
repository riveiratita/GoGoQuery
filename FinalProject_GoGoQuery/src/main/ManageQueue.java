package main;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleDoubleProperty;

import java.sql.*;

public class ManageQueue extends Application {

	private final ObservableList<TransactionHeader> transactionsList = FXCollections.observableArrayList();
	private final TableView<TransactionHeader> tableView = new TableView<>();
	private static final String DB_URL = "jdbc:mysql://localhost:3308/GoGoQuery-DB";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = "";

	@Override
	public void start(Stage primaryStage) {
		BorderPane root = new BorderPane();
		root.setPadding(new Insets(10));

		Label titleLabel = new Label("Queue Manager");
		titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: orange;");

		setupTableView();

		Button sendButton = new Button("Send Package");
		sendButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
		sendButton.setOnAction(e -> handleSendPackage());

		VBox centerLayout = new VBox(10);
		centerLayout.setPadding(new Insets(10));
		centerLayout.getChildren().addAll(titleLabel, tableView, sendButton);
		root.setCenter(centerLayout);

		loadTransactions();

		Scene scene = new Scene(root, 900, 700);
		primaryStage.setScene(scene);
		primaryStage.setTitle("Queue Management");
		primaryStage.show();
	}

	private void setupTableView() {

		TableColumn<TransactionHeader, Integer> idColumn = new TableColumn<>("Transaction ID");
		idColumn.setCellValueFactory(cellData -> cellData.getValue().transactionIDProperty().asObject());

		TableColumn<TransactionHeader, Integer> customerColumn = new TableColumn<>("Customer ID");
		customerColumn.setCellValueFactory(cellData -> cellData.getValue().customerIDProperty().asObject());

		TableColumn<TransactionHeader, String> emailColumn = new TableColumn<>("Customer Email");
		emailColumn.setCellValueFactory(cellData -> cellData.getValue().customerEmailProperty());

		TableColumn<TransactionHeader, String> dateColumn = new TableColumn<>("Date");
		dateColumn.setCellValueFactory(cellData -> cellData.getValue().dateProperty());

		TableColumn<TransactionHeader, Double> totalColumn = new TableColumn<>("Total");
		totalColumn.setCellValueFactory(cellData -> cellData.getValue().totalProperty().asObject());

		TableColumn<TransactionHeader, String> statusColumn = new TableColumn<>("Status");
		statusColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());

		tableView.getColumns().addAll(idColumn, customerColumn, emailColumn, dateColumn, totalColumn, statusColumn);
		tableView.setItems(transactionsList);
	}

	private void loadTransactions() {
		transactionsList.clear();

		String sql = "SELECT t.TransactionID, t.UserID, u.UserEmail, t.DateCreated, t.Status, "
				+ "SUM(i.ItemPrice * td.Quantity) AS total " + "FROM TransactionHeader t "
				+ "JOIN MsUser u ON t.UserID = u.UserID "
				+ "JOIN TransactionDetail td ON t.TransactionID = td.TransactionID "
				+ "JOIN MsItem i ON td.ItemID = i.ItemID " + "WHERE t.Status = 'In Queue' "
				+ "GROUP BY t.TransactionID, t.UserID, u.UserEmail, t.DateCreated, t.Status";

		try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				int transactionID = rs.getInt("TransactionID");
				int userID = rs.getInt("UserID");
				String userEmail = rs.getString("UserEmail");
				String dateCreated = rs.getString("DateCreated");
				String status = rs.getString("Status");
				double total = rs.getDouble("total");

				transactionsList
						.add(new TransactionHeader(transactionID, userID, userEmail, dateCreated, total, status));
			}

		} catch (SQLException e) {
			e.printStackTrace();
			showAlert(Alert.AlertType.ERROR, "Database Error", "Error loading transactions: " + e.getMessage());
		}
	}

	private void handleSendPackage() {

		TransactionHeader selectedTransaction = tableView.getSelectionModel().getSelectedItem();

		if (selectedTransaction == null) {

			showAlert(Alert.AlertType.ERROR, "No Transaction Selected", "Please select a transaction to send.");
		} else {

			updateTransactionStatus(selectedTransaction);
		}
	}

	private void updateTransactionStatus(TransactionHeader transaction) {
		String sql = "UPDATE TransactionHeader SET Status = 'Sent' WHERE TransactionID = ?";

		try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setInt(1, transaction.getTransactionID());
			int rowsUpdated = ps.executeUpdate();

			if (rowsUpdated > 0) {

				transaction.setStatus("Sent");
				tableView.refresh();
				showAlert(Alert.AlertType.INFORMATION, "Transaction Sent", "Transaction has been marked as Sent.");
			}

		} catch (SQLException e) {
			e.printStackTrace();
			showAlert(Alert.AlertType.ERROR, "Database Error", "Error updating transaction status: " + e.getMessage());
		}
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

	public static class TransactionHeader {
		private final SimpleIntegerProperty transactionID;
		private final SimpleIntegerProperty customerID;
		private final SimpleStringProperty customerEmail;
		private final SimpleStringProperty date;
		private final SimpleDoubleProperty total;
		private final SimpleStringProperty status;

		public TransactionHeader(int transactionID, int customerID, String customerEmail, String date, double total,
				String status) {
			this.transactionID = new SimpleIntegerProperty(transactionID);
			this.customerID = new SimpleIntegerProperty(customerID);
			this.customerEmail = new SimpleStringProperty(customerEmail);
			this.date = new SimpleStringProperty(date);
			this.total = new SimpleDoubleProperty(total);
			this.status = new SimpleStringProperty(status);
		}

		public int getTransactionID() {
			return transactionID.get();
		}

		public SimpleIntegerProperty transactionIDProperty() {
			return transactionID;
		}

		public int getCustomerID() {
			return customerID.get();
		}

		public SimpleIntegerProperty customerIDProperty() {
			return customerID;
		}

		public String getCustomerEmail() {
			return customerEmail.get();
		}

		public SimpleStringProperty customerEmailProperty() {
			return customerEmail;
		}

		public String getDate() {
			return date.get();
		}

		public SimpleStringProperty dateProperty() {
			return date;
		}

		public double getTotal() {
			return total.get();
		}

		public SimpleDoubleProperty totalProperty() {
			return total;
		}

		public String getStatus() {
			return status.get();
		}

		public SimpleStringProperty statusProperty() {
			return status;
		}

		public void setStatus(String status) {
			this.status.set(status);
		}
	}
}
