
package com.template;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RefillReceiptController {

    @FXML
    private TextField receiptcustomer;

    @FXML
    private TextField receiptgallon;

    @FXML
    private TextField receiptquantity;

    @FXML
    private TextField receiptamount1;

    @FXML
    private TextField receiptfee;

    @FXML
    private TextField receiptamount2;

    @FXML
    private TextField receiptpayment;

    @FXML
    private TextField receiptamount3;

    @FXML
    private TextField receipttotal;

    @FXML
    private TextField receiptamount4;

    private int orderId;
    private int userId;

    private static final int PRICE_PER_GALLON = 50;
    private static final int DELIVERY_FEE = 25;

    // Receive order ID
    public void setOrderId(int orderId) {
        this.orderId = orderId;
        loadReceipt();
    }

    // Receive customer login ID
    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Load receipt information from database
    private void loadReceipt() {

        String sql = "SELECT n.order_id, n.login_id, " +
                "c.fullname, n.quantity, n.order_type, " +
                "n.payment_method, n.total_price " +
                "FROM neworder n " +
                "LEFT JOIN customer_setup c ON n.login_id = c.login_id " +
                "WHERE n.order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    String customerName = rs.getString("fullname");
                    int quantity = rs.getInt("quantity");
                    String orderType = rs.getString("order_type");
                    String payment = rs.getString("payment_method");
                    double total = rs.getDouble("total_price");

                    int subtotal = quantity * PRICE_PER_GALLON;

                    int fee = 0;

                    if (orderType.equals("Delivery (+25)")) {
                        fee = DELIVERY_FEE;
                    }

                    receiptcustomer.setText(customerName);
                    receiptgallon.setText("Water Gallon");
                    receiptquantity.setText(String.valueOf(quantity));
                    receiptamount1.setText("₱" + subtotal + ".00");

                    receiptfee.setText(
                            fee > 0 ? "Delivery Fee" : "Pick-up"
                    );

                    receiptamount2.setText("₱" + fee + ".00");

                    receiptpayment.setText(payment);
                    receiptamount3.setText("-");

                    receipttotal.setText("Total Amount");
                    receiptamount4.setText("₱" + total + ".00");

                    // Make receipt fields non-editable
                    receiptcustomer.setEditable(false);
                    receiptgallon.setEditable(false);
                    receiptquantity.setEditable(false);
                    receiptamount1.setEditable(false);
                    receiptfee.setEditable(false);
                    receiptamount2.setEditable(false);
                    receiptpayment.setEditable(false);
                    receiptamount3.setEditable(false);
                    receipttotal.setEditable(false);
                    receiptamount4.setEditable(false);

                } else {

                    showMessage(Alert.AlertType.ERROR,
                            "Receipt not found.");
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to load receipt: " + e.getMessage());
        }
    }

    // Back to Order Main page
    @FXML
    private void openCustomerHome(ActionEvent event) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/template/ordermain.fxml")
            );

            Parent root = loader.load();

            OrderMainController controller = loader.getController();

            // Keep the same customer login ID
            controller.setUserId(userId);

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Tubigan - Order Main");
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to return to home: " + e.getMessage());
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
