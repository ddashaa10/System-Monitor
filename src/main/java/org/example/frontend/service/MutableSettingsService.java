package org.example.frontend.service;

import java.io.FileOutputStream;
import java.util.Properties;

public class MutableSettingsService extends SettingsService {

    public void save(int interval, double cpu, double ram) {
        try {
            Properties props = new Properties();

            props.setProperty("update.interval", String.valueOf(interval));
            props.setProperty("cpu.limit", String.valueOf(cpu));
            props.setProperty("ram.limit", String.valueOf(ram));

            props.store(new FileOutputStream("settings.properties"),
                    "Monitoring settings");
        } catch (Exception ignored) {}
    }
}
