package org.example.frontend;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApplication extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/frontend/main.fxml"));
        Parent root = loader.load();

        // Получаем контроллер и передаем ему Stage
        MainController controller = loader.getController();
        controller.setPrimaryStage(primaryStage);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/org/example/frontend/styles.css").toExternalForm());

        primaryStage.setTitle("System Monitor");
        primaryStage.setScene(scene);

        primaryStage.setWidth(1200);
        primaryStage.setHeight(750);

        primaryStage.setMaximized(false);
        primaryStage.setResizable(false);

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}