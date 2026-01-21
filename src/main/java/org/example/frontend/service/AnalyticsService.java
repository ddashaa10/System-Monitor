package org.example.frontend.service;

import lombok.Getter;
import org.example.frontend.model.SystemMetrics;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsService {

    private final SystemInfoService systemService = new SystemInfoService();

    @Getter
    private final List<SystemMetrics> history = new ArrayList<>(); // только для статистики

    @Getter
    private SystemMetrics lastMetrics = new SystemMetrics(); // для графика реального времени

    public AnalyticsService() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        history.addAll(AnalyticsLogger.load(yesterday, today));
    }

    // Метод для сбора новых метрик в реальном времени
    public void collect() {
        lastMetrics = systemService.getMetrics();
        AnalyticsLogger.log(lastMetrics);
    }
}
