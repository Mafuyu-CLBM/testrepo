
package com.template;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class RefillController {

    @FXML
    private ChoiceBox<String> neworderquantity;

    @FXML
    private ChoiceBox<String> neworderchoice;

    @FXML
    private TextField newordergallon;


    @FXML
    private ChoiceBox<String> neworderpayment;

    @FXML
    private TextField newordertotal;

    private int userId;

    private static final int PRICE_PER_GALLON = 50;
    private static final int DELIVERY_FEE = 25;

    // Receive customer login ID
    public void setUserId(int userId) {
        this.userId = userId;
    }

    @FXML
    public void initialize() {

        neworderquantity.getItems().addAll(
                "1", "2", "3", "4", "5"
        );

        neworderchoice.getItems().addAll(
                "Delivery (+25)", "Pick-up"
        );

        neworderpayment.getItems().addAll(
                "GCash", "Cash on Delivery"
        );

        neworderquantity.setValue("1");
        neworderchoice.setValue("Pick-up");
        neworderpayment.setValue("Cash on Delivery");

        newordertotal.setEditable(false);
        newordergallon.setEditable(false);

        neworderquantity.setOnAction(e -> calculateTotal());
        neworderchoice.setOnAction(e -> calculateTotal());

        calculateTotal();
    }

    // Calculate order total
    private int calculateTotal() {

        if (neworderquantity.getValue() == null ||
                neworderchoice.getValue() == null) {
            return 0;
        }

        int quantity = Integer.parseInt(
                neworderquantity.getValue()
        );

        int subtotal = quantity * PRICE_PER_GALLON;

        int total = subtotal;

        if (neworderchoice.getValue().equals("Delivery (+25)")) {
            total += DELIVERY_FEE;
        }

        newordertotal.setText("₱" + total + ".00");
        newordergallon.setText("Gallon = ₱50.00");

        return total;
    }

    // Save order to database
    @FXML
    private void handlePlaceOrder(ActionEvent event) {

        if (userId <= 0) {
            showMessage(Alert.AlertType.ERROR,
                    "Customer ID not found. Please log in again.");
            return;
        }

        if (neworderquantity.getValue() == null ||
                neworderchoice.getValue() == null ||
                neworderpayment.getValue() == null) {

            showMessage(Alert.AlertType.WARNING,
                    "Please complete all order details.");
            return;
        }

        String sql = "INSERT INTO neworder " +
                "(login_id, quantity, order_type, payment_method, total_price) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            int quantity = Integer.parseInt(
                    neworderquantity.getValue()
            );

            int total = calculateTotal();

            stmt.setInt(1, userId);
            stmt.setInt(2, quantity);
            stmt.setString(3, neworderchoice.getValue());
            stmt.setString(4, neworderpayment.getValue());
            stmt.setDouble(5, total);

            int result = stmt.executeUpdate();

            if (result > 0) {

                // Get newly generated order ID
                try (ResultSet keys = stmt.getGeneratedKeys()) {

                    if (keys.next()) {

                        int orderId = keys.getInt(1);

                        // Open receipt
                        openReceipt(event, orderId);

                    } else {

                        showMessage(Alert.AlertType.ERROR,
                                "Order saved, but unable to get order number.");
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to save order: " + e.getMessage());
        }
    }

    // Open Receipt page

    private void openReceipt(ActionEvent event, int orderId) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/template/refillreceipt.fxml")
            );

            Parent root = loader.load();

            // Get the correct controller for refillreceipt.fxml
            RefillReceiptController controller = loader.getController();

            // Pass order ID and customer login ID
            controller.setOrderId(orderId);
            controller.setUserId(userId);

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Tubigan - Refill Receipt");
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to open refill receipt: " + e.getMessage());
        }
    }


    // Display alerts
    private void showMessage(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Tubigan");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
