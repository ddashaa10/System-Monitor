package org.example.frontend.service;

import org.example.frontend.model.SystemMetrics;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsLogger {

    private static final String LOG_DIR = "analytics_logs";

    static {
        try {
            Files.createDirectories(Paths.get(LOG_DIR));
        } catch (IOException ignored) {}
    }

    // Имя файла для конкретного дня
    private static String getFileName(LocalDate date) {
        return LOG_DIR + "/analytics-" + date + ".csv";
    }

    // Логирование метрик в CSV
    public static void log(SystemMetrics metrics) {
        String file = getFileName(LocalDate.now());
        try (FileWriter fw = new FileWriter(file, true)) {
            fw.write(String.format("%s,%.2f,%.2f,%.2f,%.2f\n",
                    LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), // обязательно со секундами
                    metrics.getCpuLoad(),
                    metrics.getMemoryUsage(),
                    100.0 * (metrics.getTotalDisk() - metrics.getFreeDisk()) / metrics.getTotalDisk(),
                    0.0
            ));
        } catch (IOException ignored) {}
    }

    // Загрузка истории за период
    public static List<SystemMetrics> load(LocalDate from, LocalDate to) {
        List<SystemMetrics> list = new ArrayList<>();
        LocalDate date = from;

        while (!date.isAfter(to)) {
            String file = getFileName(date);
            try {
                List<String> lines = Files.readAllLines(Paths.get(file));
                for (String line : lines) {
                    String[] parts = line.split(",");
                    if (parts.length < 5) continue;

                    SystemMetrics m = new SystemMetrics();
                    m.setCpuLoad(Double.parseDouble(parts[1]));
                    m.setMemoryUsage(Double.parseDouble(parts[2]));
                    m.setTotalDisk(100);
                    m.setFreeDisk(100 - Double.parseDouble(parts[3]));
                    String ts = parts[0];
                    LocalDateTime timestamp;
                    try {
                        timestamp = LocalDateTime.parse(ts);
                    } catch (Exception e) {
                        timestamp = LocalDateTime.parse(ts, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
                    }
                    m.setTimestamp(timestamp);

                    list.add(m);
                }
            } catch (IOException ignored) {}
            date = date.plusDays(1);
        }
        return list;
    }
}
