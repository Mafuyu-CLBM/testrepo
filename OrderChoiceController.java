

package com.template;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

public class OrderChoiceController {

    private int userId;

    // Receive the ID of the currently logged-in user
    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Customer button - opens neworder.fxml
    @FXML
    private void openCustomer(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/template/neworder.fxml")
            );

            Parent root = loader.load();

            NewOrderController controller = loader.getController();

            // Keep the logged-in customer's ID
            controller.setUserId(userId);

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Tubigan - New Order");
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();

            showMessage(
                    Alert.AlertType.ERROR,
                    "Unable to open New Order: " + e.getMessage()
            );
        }
    }

    // Admin button - opens refill.fxml

    @FXML
    private void openAdmin(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/template/refill.fxml")
            );

            Parent root = loader.load();

            // Get RefillController
            RefillController controller = loader.getController();

            // Pass the logged-in customer's ID
            controller.setUserId(userId);

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Tubigan - Refill");
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to open Refill: " + e.getMessage());
        }
    }


    // Display error messages
    private void showMessage(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Tubigan");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

