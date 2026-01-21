package org.example.frontend.service;

import lombok.Getter;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class EventLogger {

    @Getter
    private static final Logger logger = Logger.getLogger("SystemMonitorLogger");
    private static FileHandler fileHandler;

    static {
        try {
            fileHandler = new FileHandler("system.log", true);
            fileHandler.setFormatter(new SimpleFormatter()); // читаемый формат
            logger.addHandler(fileHandler);
            logger.setUseParentHandlers(false); // не выводим в консоль
            logger.setLevel(Level.ALL);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String format(String message) {
        return LocalDateTime.now() + " " + message;
    }

    public static void info(String message) {
        logger.log(Level.INFO, message);
    }

    public static void warn(String message) {
        logger.log(Level.WARNING, message);
    }

    public static void error(String message) {
        logger.log(Level.SEVERE, message);
    }
}

