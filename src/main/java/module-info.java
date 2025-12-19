module com.example.project02 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jbcrypt;
    requires java.net.http;
    opens com.example.project02 to javafx.fxml;
    exports com.example.project02;
}