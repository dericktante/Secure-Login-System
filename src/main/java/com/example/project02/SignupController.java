package com.example.project02;

import java.io.FileWriter;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;



public class SignupController {
    @FXML
    public TextField emailField;
    @FXML
    public TextField firstNameField;
    @FXML
    public TextField lastNameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public Label statusLabel;

    @FXML
    public void onSignupButtonClick() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter first name, last name, email and password");
            return;
        }


        String emailRegex = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";
        if (!email.matches(emailRegex)) {
            statusLabel.setText("Please enter a valid email address");
            return;
        }

        if (firstName.contains(",") || lastName.contains(",")) {
            statusLabel.setText("Names cannot contain commas");
            return;
        }

        try {

            Encryption encryption = new Encryption();
            String secretKey = "HELLO";
            String encryptedEmail = encryption.encrypt(email, secretKey);

            //Hash Password
            String hashedPassword = Hash2.hashWithBcrypt(password);

            //Save to File: encryptedEmail,hashedPassword,firstName,lastName
            FileWriter writer = new FileWriter("users.txt", true);
            writer.write(encryptedEmail + "," + hashedPassword + "," + firstName + "," + lastName + "\n");
            writer.close();

            statusLabel.setText("Signup Successful!");
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void onCancelButtonClick() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("main-view.fxml"));
        Stage stage = (Stage) emailField.getScene().getWindow();
        // Increased scene size by 20% (was 600x400)
            Scene scene = new Scene(fxmlLoader.load(),600,400);
        stage.setScene(scene);
        stage.show();

    }
}
