package com.example.project02;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ForgotPasswordController {
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField newPasswordField;
    @FXML
    private Label statusLabel;

    @FXML
    public void onResetPasswordClick() {
        String email = emailField.getText();
        String newPassword = newPasswordField.getText();

        if (email.isEmpty() || newPassword.isEmpty()) {
            statusLabel.setText("Please enter both fields.");
            return;
        }
        // Start MFA setup/link flow: call the assignment endpoint and show the link in the MFA modal
        try {
            String encoded = URLEncoder.encode(email, StandardCharsets.UTF_8);
            String setupUrl = "https://wa-ocu-mfa-fre6d6guhve2afcw.centralus-01.azurewebsites.net/mfa/setup/link/" + encoded;
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest req = HttpRequest.newBuilder(URI.create(setupUrl)).GET().build();
            client.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(resp -> {
                if (resp.statusCode() == 200) {
                    String link = (resp.body() == null) ? "" : resp.body().trim();
                    javafx.application.Platform.runLater(() -> {
                        try {
                            FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("mfa-view-fxml.fxml"));
                            Stage dialog = new Stage();
                            dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                            Scene scene = new Scene(fxmlLoader.load(), 600, 400);
                            MfaController controller = fxmlLoader.getController();
                            controller.setEmail(email);
                            controller.setOtpauthLink(link);
                            controller.setStage(dialog);
                            dialog.setScene(scene);
                            dialog.showAndWait();
                            if (!controller.isVerified()) {
                                statusLabel.setText("Verification failed or canceled.");
                                return;
                            }

                            // Verified - now perform password update
                            try {
                                Encryption encryption = new Encryption();
                                String secretKey = "HELLO";
                                String encryptedEmail = encryption.encrypt(email, secretKey);
                                String newHashedPassword = Hash2.hashWithBcrypt(newPassword);

                                List<String> lines = Files.readAllLines(Paths.get("users.txt"));
                                List<String> updatedLines = new ArrayList<>();
                                boolean updated = false;

                                for (String line : lines) {
                                    String[] parts = line.split(",");
                                    if (parts.length >= 2 && parts[0].equals(encryptedEmail)) {
                                        // preserve additional fields (names) if present
                                        StringBuilder sb = new StringBuilder();
                                        sb.append(encryptedEmail).append(",").append(newHashedPassword);
                                        for (int i = 2; i < parts.length; i++) sb.append(",").append(parts[i]);
                                        updatedLines.add(sb.toString());
                                        updated = true;
                                    } else {
                                        updatedLines.add(line);
                                    }
                                }

                                if (updated) {
                                    Files.write(Paths.get("users.txt"), updatedLines);
                                    statusLabel.setText("Password reset successful!");
                                } else {
                                    statusLabel.setText("Email not found.");
                                }
                            } catch (Exception ex) {
                                statusLabel.setText("Error updating password: " + ex.getMessage());
                                ex.printStackTrace();
                            }

                        } catch (IOException e) {
                            statusLabel.setText("Error showing verification dialog: " + e.getMessage());
                            e.printStackTrace();
                        }
                    });
                } else {
                    javafx.application.Platform.runLater(() -> statusLabel.setText("Failed to get MFA setup link"));
                }
            }).exceptionally(ex -> {
                javafx.application.Platform.runLater(() -> statusLabel.setText("Error contacting MFA service: " + ex.getMessage()));
                return null;
            });
        } catch (Exception e) {
            statusLabel.setText("Error initiating MFA: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void onCancelButtonClick() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.setScene(scene);
        stage.show();
    }
}
