package com.example.project02;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    public Label loginStatusLabel;

    private void switchScene(ActionEvent event, String fxmlFile, String title) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxmlFile));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle(title);
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    protected void onLoginButtonClick(ActionEvent event) throws IOException {
        switchScene(event, "login-view.fxml", "Login");
    }

    @FXML
    protected void onSignupButtonClick(ActionEvent event) throws IOException {
        switchScene(event, "signup-view.fxml", "Signup");
    }


}
