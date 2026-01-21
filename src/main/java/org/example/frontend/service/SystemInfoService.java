package org.example.frontend.service;


import org.example.frontend.model.SystemMetrics;

public class SystemInfoService {

    private final CpuService cpuService = new CpuService();
    private final MemoryService memoryService = new MemoryService();
    private final DiskService diskService = new DiskService();

    public SystemMetrics getMetrics() {
        SystemMetrics m = new SystemMetrics();

        m.setCpuLoad(cpuService.getCpuLoad());
        m.setMemoryUsage(memoryService.getMemoryUsagePercent());
        m.setTotalMemory(memoryService.getTotalMemory());
        m.setFreeMemory(memoryService.getFreeMemory());
        m.setTotalDisk(diskService.getTotalDiskSpace());
        m.setFreeDisk(diskService.getFreeDiskSpace());

        return m;
    }
}

