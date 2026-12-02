
package com.template;

import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Alert;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.ComboBoxTableCell;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardController {

    @FXML
    private TableView<OrderData> dashboardtable;

    @FXML
    private TableColumn<OrderData, Integer> orderNumberColumn;

    @FXML
    private TableColumn<OrderData, String> customerColumn;

    @FXML
    private TableColumn<OrderData, String> orderTypeColumn;

    @FXML
    private TableColumn<OrderData, String> orderStatusColumn;

    @FXML
    private TableColumn<OrderData, String> quantityColumn;

    @FXML
    private TableColumn<OrderData, String> refillColumn;

    @FXML
    private TableColumn<OrderData, String> feeColumn;

    private ObservableList<OrderData> orderList =
            FXCollections.observableArrayList();

    private ObservableList<String> statusOptions =
            FXCollections.observableArrayList(
                    "Pending",
                    "Out for delivery",
                    "Delivered",
                    "Cancelled"
            );

    @FXML
    public void initialize() {

        orderNumberColumn.setCellValueFactory(
                new PropertyValueFactory<>("orderNumber")
        );

        customerColumn.setCellValueFactory(
                new PropertyValueFactory<>("customer")
        );

        orderTypeColumn.setCellValueFactory(
                new PropertyValueFactory<>("orderType")
        );

        orderStatusColumn.setCellValueFactory(
                new PropertyValueFactory<>("orderStatus")
        );

        quantityColumn.setCellValueFactory(
                new PropertyValueFactory<>("quantity")
        );

        feeColumn.setCellValueFactory(
                new PropertyValueFactory<>("fee")
        );

        refillColumn.setCellValueFactory(
                new PropertyValueFactory<>("refill")
        );

        // Enable editing of the table
        dashboardtable.setEditable(true);

        // Add dropdown to Order Status column
        orderStatusColumn.setCellFactory(
                ComboBoxTableCell.forTableColumn(statusOptions)
        );

        // Save selected status to database
        orderStatusColumn.setOnEditCommit(event -> {

            OrderData selectedOrder = event.getRowValue();

            String oldStatus = event.getOldValue();
            String newStatus = event.getNewValue();

            selectedOrder.setOrderStatus(newStatus);

            updateOrderStatus(
                    String.valueOf(selectedOrder.getOrderNumber()),
                    newStatus,
                    selectedOrder,
                    oldStatus
            );
        });

        loadOrders();
    }

    // Retrieve orders from database

    private void loadOrders() {

        orderList.clear();

        String sql = "SELECT n.order_id, " +
                "c.fullname, " +
                "n.order_type, " +
                "n.order_status, " +
                "n.quantity, " +
                "n.total_price " +
                "FROM neworder n " +
                "LEFT JOIN customer_setup c " +
                "ON n.login_id = c.login_id " +
                "ORDER BY n.order_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                String orderType = rs.getString("order_type");

                int quantity = rs.getInt("quantity");
                double totalPrice = rs.getDouble("total_price");

                // Get actual total price
                String fee = "₱" + String.format("%.2f", totalPrice);

                // Calculate delivery fee
                double deliveryFee = 0;

                if ("Delivery (+25)".equals(orderType)) {
                    deliveryFee = 25;
                }

                // Determine gallon base price
                double basePrice = 0;

                if (quantity > 0) {
                    basePrice = (totalPrice - deliveryFee) / quantity;
                }

                // Determine if order is a refill
                String refill;

                if (Math.abs(basePrice - 50.0) < 0.01) {
                    refill = "YES";
                } else {
                    refill = "NO";
                }

                OrderData order = new OrderData(
                        rs.getInt("order_id"),
                        rs.getString("fullname") == null
                                ? "Unknown Customer"
                                : rs.getString("fullname"),
                        orderType,
                        rs.getString("order_status"),
                        String.valueOf(quantity),
                        fee,
                        refill
                );

                orderList.add(order);
            }

            dashboardtable.setItems(orderList);

        } catch (SQLException e) {

            e.printStackTrace();

            showMessage(
                    Alert.AlertType.ERROR,
                    "Unable to load orders: " + e.getMessage()
            );
        }
    }


    // Update order status in database
    private void updateOrderStatus(
            String orderNumber,
            String newStatus,
            OrderData selectedOrder,
            String oldStatus) {

        String sql = "UPDATE neworder SET order_status = ? " +
                "WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, Integer.parseInt(orderNumber));

            int result = stmt.executeUpdate();

            if (result > 0) {

                showMessage(
                        Alert.AlertType.INFORMATION,
                        "Order status updated successfully!"
                );

            } else {

                selectedOrder.setOrderStatus(oldStatus);
                dashboardtable.refresh();

                showMessage(
                        Alert.AlertType.ERROR,
                        "Unable to update order status."
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            selectedOrder.setOrderStatus(oldStatus);
            dashboardtable.refresh();

            showMessage(
                    Alert.AlertType.ERROR,
                    "Database error: " + e.getMessage()
            );
        }
    }

    // Display messages
    private void showMessage(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Tubigan");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Order information class

    public static class OrderData {

        private int orderNumber;
        private String customer;
        private String orderType;
        private String orderStatus;
        private String quantity;
        private String fee;
        private String refill;

        public OrderData(
                int orderNumber,
                String customer,
                String orderType,
                String orderStatus,
                String quantity,
                String fee,
                String refill) {

            this.orderNumber = orderNumber;
            this.customer = customer;
            this.orderType = orderType;
            this.orderStatus = orderStatus;
            this.quantity = quantity;
            this.fee = fee;
            this.refill = refill;
        }

        public int getOrderNumber() {
            return orderNumber;
        }

        public String getCustomer() {
            return customer;
        }

        public String getOrderType() {
            return orderType;
        }

        public String getOrderStatus() {
            return orderStatus;
        }

        public String getQuantity() {
            return quantity;
        }

        public String getFee() {
            return fee;
        }

        public String getRefill() {
            return refill;
        }

        public void setOrderStatus(String orderStatus) {
            this.orderStatus = orderStatus;
        }
    }
}