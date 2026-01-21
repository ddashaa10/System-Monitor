package org.example.frontend.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.example.frontend.service.MutableSettingsService;

public class SettingsController {

    @FXML private TextField intervalField;
    @FXML private TextField cpuLimitField;
    @FXML private TextField ramLimitField;
    @FXML private Label statusLabel;

    private final MutableSettingsService settings = new MutableSettingsService();

    @FXML
    public void initialize() {
        loadCurrentSettings();
    }

    private void loadCurrentSettings() {
        intervalField.setText(String.valueOf(settings.getInterval()));
        cpuLimitField.setText(String.valueOf(settings.getCpuLimit()));
        ramLimitField.setText(String.valueOf(settings.getRamLimit()));
        statusLabel.setText("");
    }

    @FXML
    public void saveSettings() {
        try {
            int interval = Integer.parseInt(intervalField.getText());
            double cpuLimit = Double.parseDouble(cpuLimitField.getText());
            double ramLimit = Double.parseDouble(ramLimitField.getText());

            // Валидация
            if (interval < 1 || interval > 60) {
                statusLabel.setText("Ошибка: интервал должен быть от 1 до 60 секунд");
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                return;
            }

            if (cpuLimit < 0 || cpuLimit > 100 || ramLimit < 0 || ramLimit > 100) {
                statusLabel.setText("Ошибка: лимиты должны быть от 0 до 100");
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                return;
            }

            settings.save(interval, cpuLimit, ramLimit);
            statusLabel.setText("Настройки успешно сохранены");
            statusLabel.setStyle("-fx-text-fill: #27ae60;");

        } catch (NumberFormatException e) {
            statusLabel.setText("Ошибка: введите корректные числовые значения");
            statusLabel.setStyle("-fx-text-fill: #e74c3c;");
        }
    }

    @FXML
    private void resetToDefaults() {
        intervalField.setText("5");
        cpuLimitField.setText("80");
        ramLimitField.setText("85");
        statusLabel.setText("Значения сброшены к настройкам по умолчанию");
        statusLabel.setStyle("-fx-text-fill: #f39c12;");
    }
}
