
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

public class CustomerHomeSetupController {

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
    }


    // SET UP ACCOUNT
    @FXML
    private void setupAccount(ActionEvent event) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/template/customerSetupAccount.fxml"
                    )
            );

            Parent root = loader.load();

            CustomerSetupAccountController controller =
                    loader.getController();

            // PASS CUSTOMER ID TO THE NEXT PAGE
            controller.setUserId(userId);

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Tubigan - Customer Setup Account");
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(Alert.AlertType.ERROR,
                    "Unable to open setup account: " + e.getMessage());
        }
    }


    // LOGOUT
    @FXML
    private void handleLogout(ActionEvent event) {
        navigateTo(event,
                "/com/template/customerLogin.fxml",
                "Tubigan - Customer Login");
    }


    // TOGGLE LOGOUT
    @FXML
    private void toggleLogout(ActionEvent event) {
        handleLogout(event);
    }


    // HOME
    @FXML
    private void goHome(ActionEvent event) {
        showMessage(Alert.AlertType.INFORMATION,
                "You are already on the Home page.");
    }


    // ABOUT
    @FXML
    private void goAbout(ActionEvent event) {
        showMessage(Alert.AlertType.INFORMATION,
                "About Tubigan selected.");
    }


    // CONTACT
    @FXML
    private void goContact(ActionEvent event) {
        showMessage(Alert.AlertType.INFORMATION,
                "Contact Tubigan selected.");
    }


    // CUSTOMER ACCOUNT
    @FXML
    private void openCustomerAccount(ActionEvent event) {
        setupAccount(event);
    }


    // NAVIGATE TO ANOTHER PAGE
    private void navigateTo(
            ActionEvent event,
            String fxmlPath,
            String title) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath)
            );

            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle(title);
            stage.setResizable(false);
            stage.show();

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
        alert.setTitle("Tubigan");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}



