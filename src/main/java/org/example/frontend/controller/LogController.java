package org.example.frontend.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.frontend.service.EventLogger;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class LogController {

    @FXML
    private TextArea logArea;

    @FXML
    private Label logStatusLabel;

    @FXML
    private TextField filterField;

    private Path logFile = Paths.get("system.log");
    private List<String> allLogLines = new ArrayList<>();
    private boolean autoRefresh = true;
    private Timer refreshTimer;

    @FXML
    public void initialize() {
        // Инициализация поиска
        filterField.textProperty().addListener((obs, oldVal, newVal) -> {
            filterLogs(newVal);
        });

        // Загрузка логов
        loadLogs();

        // Запуск автообновления
        startAutoRefresh();
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(true);
        refreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (autoRefresh) {
                    Platform.runLater(() -> loadLogs());
                }
            }
        }, 2000, 2000); // Обновление каждые 2 секунды
    }

    @FXML
    private void clearLogs() {
        try {
            // Очищаем файл логов
            Files.write(logFile, new byte[0], StandardOpenOption.TRUNCATE_EXISTING);

            // Очищаем список строк
            allLogLines.clear();

            // Очищаем TextArea
            logArea.clear();

            // Обновляем статус
            logStatusLabel.setText("Статус: Логи очищены");
            logStatusLabel.setStyle("-fx-text-fill: #f39c12;");

            // Логируем действие
            EventLogger.info("Логи очищены пользователем");

            // Показываем подтверждение
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Очистка логов");
            alert.setHeaderText(null);
            alert.setContentText("Логи успешно очищены");
            alert.show();

        } catch (IOException e) {
            logStatusLabel.setText("Статус: Ошибка очистки");
            logStatusLabel.setStyle("-fx-text-fill: #e74c3c;");

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Не удалось очистить логи");
            alert.setContentText(e.getMessage());
            alert.show();
        }
    }

    private void loadLogs() {
        try {
            if (!Files.exists(logFile)) {
                logArea.setText("Файл логов не найден\nСоздайте файл system.log в корневой директории");
                logStatusLabel.setText("Статус: Файл не найден");
                logStatusLabel.setStyle("-fx-text-fill: #e74c3c;");
                allLogLines.clear();
                return;
            }

            // Читаем все строки из файла
            List<String> newLines = Files.readAllLines(logFile);

            // Проверяем, изменился ли файл
            if (!newLines.equals(allLogLines)) {
                allLogLines = newLines;

                // Применяем текущий фильтр
                filterLogs(filterField.getText());

                // Обновляем статус
                updateStatusLabel(allLogLines.size());
            }

        } catch (IOException e) {
            Platform.runLater(() -> {
                logArea.setText("Ошибка при чтении файла логов: " + e.getMessage());
                logStatusLabel.setText("Статус: Ошибка чтения");
                logStatusLabel.setStyle("-fx-text-fill: #e74c3c;");
            });
        }
    }

    private void filterLogs(String filterText) {
        if (allLogLines.isEmpty()) {
            logArea.setText("Лог файл пуст");
            return;
        }

        List<String> filteredLines;
        if (filterText == null || filterText.trim().isEmpty()) {
            filteredLines = allLogLines;
        } else {
            String filterLower = filterText.toLowerCase();
            filteredLines = allLogLines.stream()
                    .filter(line -> line.toLowerCase().contains(filterLower))
                    .collect(Collectors.toList());
        }

        // Формируем текст с подсветкой
        StringBuilder result = new StringBuilder();
        for (String line : filteredLines) {
            result.append(line).append("\n");
        }

        logArea.setText(result.toString());

        // Прокручиваем вниз
        logArea.setScrollTop(Double.MAX_VALUE);

        updateStatusLabel(filteredLines.size(), allLogLines.size());
    }

    private void updateStatusLabel(int visibleLines) {
        updateStatusLabel(visibleLines, visibleLines);
    }

    private void updateStatusLabel(int visibleLines, int totalLines) {
        String statusText;
        if (filterField.getText() == null || filterField.getText().trim().isEmpty()) {
            statusText = String.format("Строк: %d", visibleLines);
        } else {
            statusText = String.format("Строк: %d/%d", visibleLines, totalLines);
        }

        logStatusLabel.setText("Статус: " + statusText);

        if (visibleLines == 0 && totalLines > 0) {
            logStatusLabel.setStyle("-fx-text-fill: #f39c12;"); // Оранжевый - ничего не найдено
        } else {
            logStatusLabel.setStyle("-fx-text-fill: #27ae60;"); // Зеленый - все ок
        }
    }
}