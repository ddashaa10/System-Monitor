package org.example.frontend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SystemMetrics {
    private double cpuLoad;      // %
    private double memoryUsage;  // %
    private long totalMemory;
    private long freeMemory;
    private long totalDisk;
    private double freeDisk;
    private LocalDateTime timestamp;
}

