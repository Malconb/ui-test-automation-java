/*
(c) Copyright Jalasoft. 2024

Logger.java
    configuration of logger file
*/

package framework.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.*;

public class Logger {
    private static final Level DEFAULT_LOG_LEVEL = Level.INFO;
    private static final String DEFAULT_LOG_FORMAT = "[%1$tF %1$tT] [%2$s] %3$s: %4$s %n";
    private static String baseDirectory = System.getProperty("user.dir");
    
    public static void setBaseDirectory(String directory) {
        baseDirectory = directory;
    }
    
    public static Logger getLogger(String name) {
        return getLogger(name, DEFAULT_LOG_LEVEL);
    }
    
    public static Logger getLogger(String name, Level level) {
        return new Logger(name, level);
    }
    
    private final java.util.logging.Logger logger;
    
    private Logger(String name, Level level) {
        this.logger = java.util.logging.Logger.getLogger(name);
        
        if (this.logger.getHandlers().length == 0) {
            setupLogger(level);
        }
    }
    
    private void setupLogger(Level level) {
        try {
            // Remove any existing handlers
            for (Handler handler : logger.getHandlers()) {
                logger.removeHandler(handler);
            }
            
            // Create console handler
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(level);
            consoleHandler.setFormatter(new SimpleFormatter() {
                @Override
                public String format(LogRecord record) {
                    return String.format(DEFAULT_LOG_FORMAT,
                            LocalDateTime.now(),
                            record.getLevel(),
                            record.getLoggerName(),
                            record.getMessage());
                }
            });
            
            // Create file handler
            String logFileName = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM_dd_yyyy_HH_mm_ss"));
            Path logsDir = Paths.get(baseDirectory, "logs");
            if (!Files.exists(logsDir)) {
                Files.createDirectories(logsDir);
            }
            
            FileHandler fileHandler = new FileHandler(logsDir.resolve(logFileName + ".log").toString(), 1000000, 5, true);
            fileHandler.setLevel(level);
            fileHandler.setFormatter(new SimpleFormatter() {
                @Override
                public String format(LogRecord record) {
                    return String.format(DEFAULT_LOG_FORMAT,
                            LocalDateTime.now(),
                            record.getLevel(),
                            record.getLoggerName(),
                            record.getMessage());
                }
            });
            
            // Add handlers to logger
            logger.addHandler(consoleHandler);
            logger.addHandler(fileHandler);
            logger.setLevel(level);
            logger.setUseParentHandlers(false);
            
        } catch (IOException e) {
            logger.severe("Failed to setup logger: " + e.getMessage());
        }
    }
    
    public void debug(String message) {
        logger.fine(message);
    }
    
    public void info(String message) {
        logger.info(message);
    }
    
    public void warning(String message) {
        logger.warning(message);
    }
    
    public void error(String message) {
        logger.severe(message);
    }
    
    public void error(String message, Throwable throwable) {
        logger.log(Level.SEVERE, message, throwable);
    }
    
    public void severe(String message) {
        logger.severe(message);
    }
    
    public java.util.logging.Logger getJavaLogger() {
        return logger;
    }
}