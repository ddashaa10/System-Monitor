package org.example.frontend.controller;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.example.frontend.model.ProcessInfo;
import org.example.frontend.service.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ProcessController {

    @FXML private ProgressBar cpuBar, ramBar, diskBar, netBar;
    @FXML private Label cpuLabel, ramLabel, diskLabel, netLabel;
    @FXML private Label cpuLimitLabel, ramLimitLabel; // Добавляем метки для лимитов
    @FXML private TableView<ProcessInfo> table;
    @FXML private TableColumn<ProcessInfo, Long> pidCol;
    @FXML private TableColumn<ProcessInfo, String> nameCol;
    @FXML private TableColumn<ProcessInfo, Double> cpuCol;
    @FXML private TableColumn<ProcessInfo, Double> ramCol;
    @FXML private TextField searchField;
    @FXML private VBox notificationContainer;
    @FXML private Label processCountLabel;
    @FXML private Label updateIntervalLabel;

    private final ProcessService processService = new ProcessService();
    private final SystemInfoService systemService = new SystemInfoService();
    private final ObservableList<ProcessInfo> data = FXCollections.observableArrayList();
    private final SettingsService settings = new SettingsService();

    private boolean cpuWarningShown = false;
    private boolean ramWarningShown = false;

    @FXML
    public void initialize() {
        // Инициализация таблицы
        initializeTable();

        // Инициализация поиска
        searchField.textProperty().addListener((obs, oldV, newV) ->
                table.setItems(data.filtered(p ->
                        p.getName().toLowerCase().contains(newV.toLowerCase()) ||
                                String.valueOf(p.getPid()).contains(newV)))
        );

        // Отображение интервала обновления
        updateIntervalLabel.setText(settings.getInterval() + " сек");

        // Отображение текущих лимитов
        updateLimitLabels();

        // Запуск таймера обновления
        startUpdateTimer();

        // Первоначальное обновление
        update();
    }

    private void initializeTable() {
        pidCol.setCellValueFactory(c -> c.getValue().pidProperty().asObject());
        nameCol.setCellValueFactory(c -> c.getValue().nameProperty());
        cpuCol.setCellValueFactory(c -> c.getValue().cpuProperty().asObject());
        ramCol.setCellValueFactory(c -> c.getValue().ramProperty().asObject());

        // Форматирование ячеек CPU
        cpuCol.setCellFactory(col -> new TableCell<ProcessInfo, Double>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.format("%.1f", value));

                    // Подсветка если значение превышает лимит
                    if (value > settings.getCpuLimit()) {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    } else if (value > settings.getCpuLimit() * 0.8) {
                        setStyle("-fx-text-fill: #f39c12;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        // Форматирование ячеек RAM
        ramCol.setCellFactory(col -> new TableCell<ProcessInfo, Double>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.format("%.1f", value));

                    // Подсветка если значение превышает лимит
                    if (value > settings.getRamLimit()) {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    } else if (value > settings.getRamLimit() * 0.8) {
                        setStyle("-fx-text-fill: #f39c12;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        table.setItems(data);

        // Настройка стиля строк таблицы
        table.setRowFactory(tv -> new TableRow<ProcessInfo>() {
            @Override
            protected void updateItem(ProcessInfo item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else {
                    // Можно добавить чередование цветов строк
                    if (getIndex() % 2 == 0) {
                        setStyle("-fx-background-color: #f9f9f9;");
                    } else {
                        setStyle("-fx-background-color: white;");
                    }
                }
            }
        });
    }

    private void updateLimitLabels() {
        cpuLimitLabel.setText(String.format("CPU лимит: %.1f%%", settings.getCpuLimit()));
        ramLimitLabel.setText(String.format("RAM лимит: %.1f%%", settings.getRamLimit()));
    }

    private void startUpdateTimer() {
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(settings.getInterval()), e -> updateAndLog())
        );
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    private void updateAndLog() {
        update();

        // Логируем только процессы с высокой нагрузкой для уменьшения шума
        for (ProcessInfo p : data) {
            if (p.getCpu() > 5 || p.getRam() > 5) { // Логируем только процессы с нагрузкой > 5%
                String info = String.format("PID=%d, Name=%s, CPU=%.1f%%, RAM=%.1f%%",
                        p.getPid(), p.getName(), p.getCpu(), p.getRam());
                EventLogger.info(info);
            }
        }
    }

    public void updateIntervalDisplay() {
        Platform.runLater(() -> {
            updateIntervalLabel.setText(settings.getInterval() + " сек");
            updateLimitLabels();
        });
    }

    private void update() {
        var metrics = systemService.getMetrics();

        // Обновляем прогресс-бары
        updateProgressBar(cpuBar, metrics.getCpuLoad(), settings.getCpuLimit());
        updateProgressBar(ramBar, metrics.getMemoryUsage(), settings.getRamLimit());

        // Диск
        if (metrics.getTotalDisk() > 0) {
            double diskUsage = 100.0 * (metrics.getTotalDisk() - metrics.getFreeDisk()) / metrics.getTotalDisk();
            diskBar.setProgress(diskUsage / 100);
            diskLabel.setText(String.format("%.1f", diskUsage));
        } else {
            diskBar.setProgress(0);
            diskLabel.setText("N/A");
        }

        // Сеть (пока заглушка)
        netBar.setProgress(0);
        netLabel.setText("0.0");

        // CPU и RAM
        cpuLabel.setText(String.format("%.1f", metrics.getCpuLoad()));
        ramLabel.setText(String.format("%.1f", metrics.getMemoryUsage()));

        // Обновляем список процессов
        List<ProcessInfo> processes = processService.getProcesses();
        data.setAll(processes); // Используем setAll для более эффективного обновления

        // Обновляем счетчик процессов
        processCountLabel.setText(String.valueOf(processes.size()));

        // Проверка лимитов
        checkCpuLimit(metrics.getCpuLoad());
        checkRamLimit(metrics.getMemoryUsage());
    }

    private void updateProgressBar(ProgressBar bar, double value, double limit) {
        bar.setProgress(value / 100);

        // Подсветка прогресс-бара в зависимости от значения
        if (value > limit) {
            bar.setStyle("-fx-accent: #e74c3c;"); // Красный при превышении
        } else if (value > limit * 0.8) {
            bar.setStyle("-fx-accent: #f39c12;"); // Оранжевый при близком превышении
        } else {
            bar.setStyle("-fx-accent: #27ae60;"); // Зеленый в норме
        }
    }

    private void checkCpuLimit(double cpuLoad) {
        if (cpuLoad > settings.getCpuLimit()) {
            if (!cpuWarningShown) {
                cpuWarningShown = true;
                String message = String.format("CPU: %.1f%% > %.1f%%",
                        cpuLoad, settings.getCpuLimit());
                EventLogger.warn(message);
                showNotification("CPU превышен: " + String.format("%.1f", cpuLoad) + "%");
            }
        } else {
            cpuWarningShown = false;
        }
    }

    private void checkRamLimit(double ramUsage) {
        if (ramUsage > settings.getRamLimit()) {
            if (!ramWarningShown) {
                ramWarningShown = true;
                String message = String.format("RAM: %.1f%% > %.1f%%",
                        ramUsage, settings.getRamLimit());
                EventLogger.warn(message);
                showNotification("RAM превышен: " + String.format("%.1f", ramUsage) + "%");
            }
        } else {
            ramWarningShown = false;
        }
    }

    private void showNotification(String message) {
        Platform.runLater(() -> {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));

            Label label = new Label("⚠️ " + message);
            label.setWrapText(true);
            label.setMaxWidth(210);

            label.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #e74c3c, #c0392b); " +
                            "-fx-text-fill: white; " +
                            "-fx-padding: 8px 10px; " +
                            "-fx-background-radius: 6px; " +
                            "-fx-font-size: 11px; " +
                            "-fx-font-weight: bold; " +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 2); " +
                            "-fx-border-color: #ffffff20; " +
                            "-fx-border-width: 1px; " +
                            "-fx-border-radius: 6px;"
            );

            // Добавляем уведомление сверху
            notificationContainer.getChildren().add(0, label);

            // Ограничиваем количество уведомлений
            if (notificationContainer.getChildren().size() > 4) {
                notificationContainer.getChildren().remove(notificationContainer.getChildren().size() - 1);
            }

            // Анимация появления
            FadeTransition fadeIn = new FadeTransition(Duration.millis(250), label);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.setInterpolator(Interpolator.EASE_IN);

            // Пауза
            PauseTransition stay = new PauseTransition(Duration.seconds(4));

            // Анимация исчезновения
            FadeTransition fadeOut = new FadeTransition(Duration.millis(400), label);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);
            fadeOut.setInterpolator(Interpolator.EASE_OUT);
            fadeOut.setOnFinished(e -> notificationContainer.getChildren().remove(label));

            // Последовательная анимация
            SequentialTransition sequence = new SequentialTransition(fadeIn, stay, fadeOut);
            sequence.play();
        });
    }
}