module org.example.frontend {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires jdk.management;
    requires java.logging;

    opens org.example.frontend.controller to javafx.fxml;
    opens org.example.frontend.model to com.fasterxml.jackson.databind;
    opens org.example.frontend to javafx.fxml;

    exports org.example.frontend;
}