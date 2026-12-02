
package com.template;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;


import java.io.IOException;
import java.net.URL;


public class MainController {


    @FXML
    private void openCustomer(ActionEvent event) {
        navigateTo(event,
                "/com/template/customerCreate.fxml",
                "Tubigan - Customer Registration");


        System.out.println("Welcome Customer!");
    }


    @FXML
    private void openAdmin(ActionEvent event) {
        navigateTo(event,
                "/com/template/adminLogin.fxml",
                "Tubigan System - Admin Account");


        System.out.println("Welcome Admin!");
    }


    private void navigateTo(ActionEvent event, String fxml,
                            String title) {


        try {
            URL location = getClass().getResource(fxml);


            if (location == null) {
                showMessage("Navigation Error",
                        "FXML file not found: " + fxml
                                + "\n\nPlease check the file location.");
                System.out.println("FXML NOT FOUND: " + fxml);
                return;
            }


            Parent root = FXMLLoader.load(location);


            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();


            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle(title);
            stage.setResizable(false);
            stage.show();


        } catch (IOException e) {
            e.printStackTrace();


            showMessage("FXML Loading Error",
                    "Unable to load " + fxml
                            + "\nCheck the FXML controller and XML structure.");
        }
    }


    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

