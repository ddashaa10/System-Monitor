package org.example.frontend.service;

import java.io.FileInputStream;
import java.util.Properties;

public class SettingsService {

    private final Properties props = new Properties();

    public SettingsService() {
        try {
            props.load(new FileInputStream("settings.properties"));
        } catch (Exception ignored) {}
    }

    public int getInterval() {
        return Integer.parseInt(props.getProperty("update.interval", "1"));
    }

    public double getCpuLimit() {
        return Double.parseDouble(props.getProperty("cpu.limit", "80"));
    }

    public double getRamLimit() {
        return Double.parseDouble(props.getProperty("ram.limit", "75"));
    }
}

