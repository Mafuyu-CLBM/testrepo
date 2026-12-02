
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
import java.sql.SQLException;

public class CustomerSetupAccountController {

    @FXML
    private TextField Setup_Fullname;

    @FXML
    private TextField Setup_CompleteAddress;

    @FXML
    private TextField Setup_ContactNumber;

    private int userId;


    // RECEIVE CUSTOMER ID
    public void setUserId(int userId) {

        this.userId = userId;

        loadCustomerInfo();
    }


    // LOAD CUSTOMER INFORMATION
    private void loadCustomerInfo() {

        String sql = "SELECT fullname, complete_address, contact_number "
                + "FROM customer_setup WHERE login_id = ?";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    Setup_Fullname.setText(
                            rs.getString("fullname"));

                    Setup_CompleteAddress.setText(
                            rs.getString("complete_address"));

                    Setup_ContactNumber.setText(
                            rs.getString("contact_number"));
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to load customer information: "
                            + e.getMessage());
        }
    }

    private void openOrderMain(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/template/ordermain.fxml")
            );

            Parent root = loader.load();

            OrderMainController controller = loader.getController();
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
                    "Unable to open order main: " + e.getMessage());
        }
    }


    // SAVE CUSTOMER INFORMATION
    @FXML
    private void handleSave(ActionEvent event) {

        if (userId <= 0) {
            showMessage(Alert.AlertType.WARNING,
                    "Customer ID was not received. Please log in again.");
            return;
        }

        String fullname = Setup_Fullname.getText().trim();
        String address = Setup_CompleteAddress.getText().trim();
        String contact = Setup_ContactNumber.getText().trim();

        if (fullname.isEmpty() || address.isEmpty() || contact.isEmpty()) {
            showMessage(Alert.AlertType.WARNING,
                    "Please fill in all fields.");
            return;
        }

        String sql = "INSERT INTO customer_setup "
                + "(login_id, fullname, complete_address, contact_number) "
                + "VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "fullname = VALUES(fullname), "
                + "complete_address = VALUES(complete_address), "
                + "contact_number = VALUES(contact_number)";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, userId);
            stmt.setString(2, fullname);
            stmt.setString(3, address);
            stmt.setString(4, contact);

            stmt.executeUpdate();

            showMessage(Alert.AlertType.INFORMATION,
                    "Customer information successfully saved!");

            // GO DIRECTLY TO ORDER MAIN
            openOrderMain(event);

        } catch (SQLException e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Database error: " + e.getMessage());
        }
    }


    // RETURN TO CUSTOMER HOME
    private void openCustomerHome(ActionEvent event) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/template/customerHomeSetup.fxml"
                    )
            );

            Parent root = loader.load();

            CustomerHomeSetupController controller =
                    loader.getController();

            // KEEP THE SAME CUSTOMER ID
            controller.setUserId(userId);

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Tubigan - Customer Home");
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to return to customer home: "
                            + e.getMessage());
        }
    }


    // ALERT
    private void showMessage(
            Alert.AlertType type,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Tubigan - Customer Setup Account");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}





