
package com.template;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AdminLoginController {

    @FXML
    private TextField admin_username;

    @FXML
    private PasswordField admin_password;

    // Predefined admin credentials
    private final String ADMIN_USERNAME = "tubigan123";
    private final String ADMIN_PASSWORD = "14321";

    // ADMIN LOGIN
    @FXML
    private void handleAdminLogin(ActionEvent event) {

        String username = admin_username.getText().trim();
        String password = admin_password.getText();

        if (username.isEmpty() || password.isEmpty()) {

            showMessage(Alert.AlertType.WARNING,
                    "Please enter your username and password.");
            return;
        }

        if (username.equals(ADMIN_USERNAME)
                && password.equals(ADMIN_PASSWORD)) {

            showMessage(Alert.AlertType.INFORMATION,
                    "Admin login successful! Welcome to Tubigan.");

            loadScreen(event, "dashboard.fxml");

        } else {

            showMessage(Alert.AlertType.ERROR,
                    "Invalid username or password.");

            admin_password.clear();
        }
    }

    // BACK TO MAIN SCREEN
    @FXML
    private void goBack(ActionEvent event) {

        loadScreen(event, "main.fxml");
    }

    // NAVIGATION
    private void loadScreen(ActionEvent event, String file) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/template/" + file)
            );

            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Tubigan System - Admin");
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to open " + file +
                            ". Check the FXML file and its controller.");
        }
    }

    // ALERT
    private void showMessage(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Tubigan - Admin Login");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}


