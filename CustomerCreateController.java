
package com.template;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;


import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;


public class CustomerCreateController {


    @FXML
    private TextField username_createaccount;


    @FXML
    private TextField email_createaccount;


    @FXML
    private PasswordField password_createaccount;


    @FXML
    private PasswordField confirm_createaccount;




    // CREATE ACCOUNT
    @FXML
    private void handleCreateAccount(ActionEvent event) {


        String username = username_createaccount.getText().trim();
        String email = email_createaccount.getText().trim();
        String password = password_createaccount.getText();
        String confirmPassword = confirm_createaccount.getText();


        // CHECK EMPTY FIELDS
        if (username.isEmpty() || email.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()) {


            showMessage(Alert.AlertType.WARNING,
                    "Please fill in all fields.");
            return;
        }


        // VALIDATE EMAIL
        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {


            showMessage(Alert.AlertType.WARNING,
                    "Please enter a valid email address.");
            return;
        }


        // VALIDATE PASSWORD
        if (!password.equals(confirmPassword)) {


            showMessage(Alert.AlertType.WARNING,
                    "Passwords do not match!");
            confirm_createaccount.clear();
            return;
        }


        // DATABASE QUERY
        String sql = "INSERT INTO login "
                + "(username, password1, email) VALUES (?, ?, ?)";


        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {


            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, email);


            int result = stmt.executeUpdate();


            if (result > 0) {


                showMessage(Alert.AlertType.INFORMATION,
                        "Account successfully created!");


                clearFields();


                System.out.println("Customer account saved successfully!");


            }


        } catch (SQLException e) {


            e.printStackTrace();


            if ("23000".equals(e.getSQLState())) {


                showMessage(Alert.AlertType.WARNING,
                        "This email may already be registered.");


            } else {


                showMessage(Alert.AlertType.ERROR,
                        "Unable to create account: " + e.getMessage());
            }
        }
    }




    // BACK TO MAIN SCREEN
    @FXML
    private void goBack(ActionEvent event) {


        loadScreen(event, "/com/template/main.fxml",
                "Tubigan System");
    }




    // GO TO CUSTOMER LOGIN
    @FXML
    private void goToLogin(ActionEvent event) {


        loadScreen(event, "/com/template/customerLogin.fxml",
                "Tubigan System - Customer Login");
    }




    // SCREEN NAVIGATION
    private void loadScreen(ActionEvent event,
                            String fxmlPath,
                            String title) {


        try {


            java.net.URL location =
                    getClass().getResource(fxmlPath);


            if (location == null) {
                throw new IOException(
                        "FXML file not found: " + fxmlPath);
            }


            FXMLLoader loader = new FXMLLoader(location);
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
                    "Unable to open screen: " + fxmlPath
                            + "\n" + e.getMessage());
        }
    }




    // CLEAR ALL FIELDS
    private void clearFields() {


        username_createaccount.clear();
        email_createaccount.clear();
        password_createaccount.clear();
        confirm_createaccount.clear();
    }




    // ALERT MESSAGE
    private void showMessage(Alert.AlertType type,
                             String message) {


        Alert alert = new Alert(type);


        alert.setTitle("Tubigan - Customer Registration");
        alert.setHeaderText(null);
        alert.setContentText(message);


        alert.showAndWait();
    }
}




