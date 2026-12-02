
package com.template;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.io.IOException;

public class CustomerLoginController {

    @FXML
    private TextField email_account;

    @FXML
    private PasswordField password_account;


    // LOGIN
    @FXML
    private void handleLoginAccount(ActionEvent event) {

        String email = email_account.getText().trim();
        String password = password_account.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showMessage(Alert.AlertType.WARNING,
                    "Please enter your email and password.");
            return;
        }

        String sql = "SELECT id FROM login WHERE email = ? AND password1 = ?";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    int userId = rs.getInt("id");

                    showMessage(Alert.AlertType.INFORMATION,
                            "Login successful! Welcome to Tubigan.");

                    checkCustomerSetup(event, userId);

                } else {

                    showMessage(Alert.AlertType.WARNING,
                            "Invalid email or password.");

                    password_account.clear();
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Database error: " + e.getMessage());
        }
    }


    // CHECK IF CUSTOMER HAS COMPLETED SETUP
    private void checkCustomerSetup(ActionEvent event, int userId) {

        String sql = "SELECT id FROM customer_setup WHERE login_id = ?";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    loadCustomerHome(event, userId);

                } else {

                    loadCustomerSetup(event, userId);
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to check customer setup: " + e.getMessage());
        }
    }


    // OPEN CUSTOMER HOME
    private void loadCustomerHome(ActionEvent event, int userId) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/template/customerHomeSetup.fxml"
                    )
            );

            Parent root = loader.load();

            CustomerHomeSetupController controller =
                    loader.getController();

            controller.setUserId(userId);

            changeScene(event, root, "Tubigan - Customer Home");

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to open customer home: " + e.getMessage());
        }
    }


    // OPEN CUSTOMER SETUP
    private void loadCustomerSetup(ActionEvent event, int userId) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/template/customerHomeSetup.fxml"
                    )
            );

            Parent root = loader.load();

            CustomerHomeSetupController controller =
                    loader.getController();

            controller.setUserId(userId);

            changeScene(event, root, "Tubigan - Customer Setup");

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to open customer setup: " + e.getMessage());
        }
    }


    // CREATE ACCOUNT
    @FXML
    private void goToCreate(ActionEvent event) {

        navigateTo(event,
                "/com/template/customerCreate.fxml",
                "Tubigan - Customer Registration");
    }


    // CHANGE SCENE
    private void changeScene(
            ActionEvent event,
            Parent root,
            String title) {

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setScene(new Scene(root, 800, 600));
        stage.setTitle(title);
        stage.setResizable(false);
        stage.show();
    }


    // NAVIGATION
    private void navigateTo(
            ActionEvent event,
            String fxmlPath,
            String title) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath)
            );

            Parent root = loader.load();

            changeScene(event, root, title);

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to open page: " + e.getMessage());
        }
    }


    // ALERT
    private void showMessage(
            Alert.AlertType type,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Tubigan - Customer Login");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}


