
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

public class OrderMainController {

    // Customer account ID
    private int userId;

    // Receive customer ID from previous page
    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Open Order Choice page
    @FXML
    private void setupAccount1(ActionEvent event) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/template/orderchoice.fxml")
            );

            Parent root = loader.load();

            // Get OrderChoiceController
            OrderChoiceController controller = loader.getController();

            // Pass customer ID
            controller.setUserId(userId);

            // Change scene
            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Tubigan - Order Choice");
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to open Order Choice page: " + e.getMessage());
        }
    }

    // Toggle Logout
    @FXML
    private void toggleLogout(ActionEvent event) {
        handleLogout(event);
    }

    // Logout
    @FXML
    private void handleLogout(ActionEvent event) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/template/customerLogin.fxml")
            );

            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Tubigan - Customer Login");
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to logout: " + e.getMessage());
        }
    }

    // Alert messages
    private void showMessage(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Tubigan");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

