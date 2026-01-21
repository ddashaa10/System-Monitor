package org.example.frontend.service;

import com.sun.management.OperatingSystemMXBean;

import java.lang.management.ManagementFactory;

public class CpuService {

    private final OperatingSystemMXBean osBean =
            (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

    public double getCpuLoad() {
        return osBean.getSystemCpuLoad() * 100;
    }
}

