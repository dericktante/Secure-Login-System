package com.example.project02;

import java.io.BufferedReader;
import java.io.FileReader;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label statusLabel;

    private int failedAttempts = 0;
    private final int MAX_ATTEMPTS = 5;

    @FXML
    protected void onLoginButtonClick() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both email and password.");
            return;
        }

        try {
            if (failedAttempts > 0) {
                int delay = (int) Math.pow(2, failedAttempts);
                statusLabel.setText("Please wait " + delay + " seconds before retrying");
                Thread.sleep(delay * 1000L);
            }

            Encryption encryption = new Encryption();
            String secretKey = "HELLO";
            String encryptedEmail = encryption.encrypt(email, secretKey);

            BufferedReader reader = new BufferedReader(new FileReader("users.txt"));
            String line;
            boolean found = false;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2 && parts[0].equals(encryptedEmail)) {
                    String storedHash = parts[1];
                    if (Hash2.verifyPassword(password, storedHash)) {
                        String firstName = (parts.length >= 3) ? parts[2] : null;
                        String lastName = (parts.length >= 4) ? parts[3] : null;
                        found = true;
                        try {
                            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("main-view.fxml"));
                            Scene mainScene = new Scene(loader.load(), 600, 400);
                            Stage stage = (Stage) emailField.getScene().getWindow();
                            stage.setScene(mainScene);
                            MainController mainController = loader.getController();
                            if (firstName != null && lastName != null) {
                                mainController.loginStatusLabel.setText("Login Success. Welcome " + firstName + " " + lastName);
                            } else {
                                mainController.loginStatusLabel.setText("Login Success.");
                            }
                        } catch (IOException e) {
                            statusLabel.setText("Error: " + e.getMessage());
                            e.printStackTrace();
                        }
                        failedAttempts = 0;
                        break;
                    }
                }
            }
            reader.close();

            if (!found) {
                failedAttempts++;
                if(failedAttempts >= MAX_ATTEMPTS) {
                    statusLabel.setText("Too many failed attempts. Try again later.");
                } else {
                    statusLabel.setText("Invalid email or password");
                }
            }

        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    protected void onCancelButtonClick() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    protected void onForgotPasswordButtonClick() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("forgot-password-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.setScene(scene);
        stage.show();
    }
}

