package com.example.project02;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class MfaController {
    @FXML private TextField linkField;
    @FXML private TextField codeField;
    @FXML private Label statusLabel;
    @FXML private Button copyButton;
    @FXML private Button verifyButton;

    private String email;
    private Stage stage;
    private boolean verified = false;

    public void setEmail(String email) { this.email = email; }
    public void setOtpauthLink(String link) { if (link != null) linkField.setText(link); }
    public void setStage(Stage stage) { this.stage = stage; }

    @FXML
    protected void onCopyClick() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(linkField.getText());
        clipboard.setContent(content);
        statusLabel.setText("Link copied to clipboard");
    }

    @FXML
    protected void onVerifyClick() {
        String code = codeField.getText();
        if (code == null || code.isBlank()) {
            statusLabel.setText("Please enter a code");
            return;
        }
        try {
            String json = String.format("{\"id\":\"%s\",\"code\":\"%s\"}", email, code);
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest req = HttpRequest.newBuilder(URI.create("https://wa-ocu-mfa-fre6d6guhve2afcw.centralus-01.azurewebsites.net/mfa/verify/auth"))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .header("Content-Type", "application/json")
                    .build();
            client.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(resp -> {
                String body = (resp.body() == null) ? "" : resp.body().trim();
                boolean ok = false;
                try { ok = body.equalsIgnoreCase("true") || body.equalsIgnoreCase("TRUE") || (resp.statusCode() == 200 && body.equalsIgnoreCase("true")); } catch (Exception ex) { ok = false; }
                final boolean verifiedOk = ok;
                javafx.application.Platform.runLater(() -> {
                    if (verifiedOk) {
                        this.verified = true;
                        statusLabel.setText("Verified. Logging in...");
                        if (stage != null) stage.close();
                    } else {
                        statusLabel.setText("Invalid code or verification failed.");
                    }
                });
            }).exceptionally(ex -> {
                javafx.application.Platform.runLater(() -> statusLabel.setText("Error verifying: " + ex.getMessage()));
                return null;
            });
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    protected void onCancelClick() {
        if (stage != null) stage.close();
    }

    public boolean isVerified() { return verified; }

}
