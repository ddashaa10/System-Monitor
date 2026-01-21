package org.example.frontend.controller;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.util.Duration;
import org.example.frontend.model.SystemMetrics;
import org.example.frontend.service.AnalyticsService;
import org.example.frontend.service.SettingsService;

import java.util.List;

public class AnalyticsController {

    @FXML private LineChart<Number, Number> cpuChart;
    @FXML private LineChart<Number, Number> ramChart;

    @FXML private Label avgCpuLabel;
    @FXML private Label maxCpuLabel;
    @FXML private Label avgRamLabel;
    @FXML private Label maxRamLabel;

    @FXML private NumberAxis cpuXAxis;
    @FXML private NumberAxis ramXAxis;

    private final AnalyticsService service = new AnalyticsService();
    private final SettingsService settings = new SettingsService();

    private final XYChart.Series<Number, Number> cpuSeries = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> ramSeries = new XYChart.Series<>();

    private long elapsedSeconds = 0; // счётчик X-координаты

    @FXML
    public void initialize() {
        cpuSeries.setName("CPU");
        ramSeries.setName("RAM");

        cpuChart.getData().add(cpuSeries);
        ramChart.getData().add(ramSeries);

        cpuXAxis.setAutoRanging(false);
        ramXAxis.setAutoRanging(false);
        cpuXAxis.setLowerBound(0);
        cpuXAxis.setUpperBound(60); // показываем последние 60 секунд
        cpuXAxis.setTickUnit(10);
        ramXAxis.setLowerBound(0);
        ramXAxis.setUpperBound(60);
        ramXAxis.setTickUnit(10);

        elapsedSeconds = 0;

        updateStats(service.getHistory());

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(settings.getInterval()), e -> update())
        );
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    private void update() {
        service.collect();
        SystemMetrics m = service.getLastMetrics();

        elapsedSeconds += settings.getInterval();
        cpuSeries.getData().add(new XYChart.Data<>(elapsedSeconds, m.getCpuLoad()));
        ramSeries.getData().add(new XYChart.Data<>(elapsedSeconds, m.getMemoryUsage()));

        if (elapsedSeconds > cpuXAxis.getUpperBound()) {
            cpuXAxis.setLowerBound(elapsedSeconds - 60);
            cpuXAxis.setUpperBound(elapsedSeconds);
            ramXAxis.setLowerBound(elapsedSeconds - 60);
            ramXAxis.setUpperBound(elapsedSeconds);
        }

        // Ограничиваем количество точек
        if (cpuSeries.getData().size() > 200) cpuSeries.getData().remove(0);
        if (ramSeries.getData().size() > 200) ramSeries.getData().remove(0);

        // Обновляем статистику
        updateStats(service.getHistory());
    }


    private void updateStats(List<SystemMetrics> history) {
        if (history.isEmpty()) return;

        double avgCpu = history.stream().mapToDouble(SystemMetrics::getCpuLoad).average().orElse(0);
        double maxCpu = history.stream().mapToDouble(SystemMetrics::getCpuLoad).max().orElse(0);
        double avgRam = history.stream().mapToDouble(SystemMetrics::getMemoryUsage).average().orElse(0);
        double maxRam = history.stream().mapToDouble(SystemMetrics::getMemoryUsage).max().orElse(0);

        avgCpuLabel.setText(String.format("Среднее значение: %.1f", avgCpu));
        maxCpuLabel.setText(String.format("Пиковое значение: %.1f", maxCpu));
        avgRamLabel.setText(String.format("Среднее значение: %.1f", avgRam));
        maxRamLabel.setText(String.format("Пиковое значение: %.1f", maxRam));
    }


}
