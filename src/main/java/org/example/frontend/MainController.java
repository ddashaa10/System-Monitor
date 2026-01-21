package org.example.frontend;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainController {

    @FXML
    private StackPane contentPane;

    private Stage primaryStage;

    @FXML
    public void initialize() {
        showProcesses();
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
        setupWindowLimits();
    }

    private void setupWindowLimits() {
        if (primaryStage != null) {
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(600);
            primaryStage.setMaxWidth(1400);
            primaryStage.setMaxHeight(900);

            primaryStage.centerOnScreen();
        }
    }

    @FXML
    public void showProcesses() {
        loadView("/org/example/frontend/processes.fxml");
    }

    @FXML
    public void showAnalytics() {
        loadView("/org/example/frontend/analytics.fxml");
    }

    @FXML
    public void showLogs() {
        loadView("/org/example/frontend/logs.fxml");
    }

    @FXML
    public void showSettings() {
        loadView("/org/example/frontend/settings.fxml");
    }

    private void loadView(String path) {
        try {
            Pane view = FXMLLoader.load(getClass().getResource(path));
            contentPane.getChildren().setAll(view);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}