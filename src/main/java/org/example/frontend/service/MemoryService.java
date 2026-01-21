package org.example.frontend.service;

import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;

public class MemoryService {

    private final OperatingSystemMXBean osBean =
            (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

    public long getTotalMemory() {
        return osBean.getTotalMemorySize();
    }

    public long getFreeMemory() {
        return osBean.getFreeMemorySize();
    }

    public double getMemoryUsagePercent() {
        return 100.0 * (1.0 - (double) getFreeMemory() / getTotalMemory());
    }
}


