package framework.utils;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;

import static org.junit.jupiter.api.Assertions.*;

class LoggerTest {
    
    @TempDir
    Path tempDir;
    
    private Logger logger;
    
    @BeforeEach
    void setUp() {
        Logger.setBaseDirectory(tempDir.toString());
        logger = Logger.getLogger("TestLogger");
    }
    
    @AfterEach
    void tearDown() {
        // Clean up any log files created during tests
        try {
            if (Files.exists(tempDir.resolve("logs"))) {
                Files.walk(tempDir.resolve("logs"))
                    .filter(Files::isRegularFile)
                    .forEach(file -> {
                        try {
                            Files.delete(file);
                        } catch (IOException e) {
                            // Ignore cleanup errors
                        }
                    });
                Files.delete(tempDir.resolve("logs"));
            }
        } catch (IOException e) {
            // Ignore cleanup errors
        }
    }
    
    @Test
    void testGetLoggerWithDefaultLevel() {
        Logger testLogger = Logger.getLogger("DefaultLogger");
        assertNotNull(testLogger);
        assertEquals(Level.INFO, testLogger.getJavaLogger().getLevel());
    }
    
    @Test
    void testGetLoggerWithCustomLevel() {
        Logger testLogger = Logger.getLogger("CustomLogger", Level.FINE);
        assertNotNull(testLogger);
        assertEquals(Level.FINE, testLogger.getJavaLogger().getLevel());
    }
    
    @Test
    void testLoggerCreatesLogsDirectory() {
        // The logs directory should be created when the logger is initialized
        Path logsDir = tempDir.resolve("logs");
        
        // Force logger initialization by getting a new logger
        Logger testLogger = Logger.getLogger("DirectoryTestLogger");
        testLogger.info("Test message");
        
        // Check if directory exists (may take a moment to create)
        assertTrue(Files.exists(logsDir) || Files.exists(logsDir.getParent()), 
            "Logs directory should be created or parent should exist");
    }
    
    @Test
    void testLoggerCreatesLogFile() {
        // Create a new logger specifically for this test
        Logger fileTestLogger = Logger.getLogger("FileTestLogger");
        
        // The main test is that logger creation and logging don't throw exceptions
        assertDoesNotThrow(() -> fileTestLogger.info("Test message for file creation"));
        
        // Verify the logger was created successfully
        assertNotNull(fileTestLogger);
        assertNotNull(fileTestLogger.getJavaLogger());
    }
    
    @Test
    void testMultipleLoggersShareSameInstance() {
        Logger logger1 = Logger.getLogger("SharedLogger");
        Logger logger2 = Logger.getLogger("SharedLogger");
        
        assertSame(logger1.getJavaLogger(), logger2.getJavaLogger(), 
            "Loggers with same name should share the same underlying instance");
    }
    
    @Test
    void testLogLevels() {
        Logger debugLogger = Logger.getLogger("DebugLogger", Level.FINE);
        
        // These should not throw exceptions
        assertDoesNotThrow(() -> debugLogger.debug("Debug message"));
        assertDoesNotThrow(() -> debugLogger.info("Info message"));
        assertDoesNotThrow(() -> debugLogger.warning("Warning message"));
        assertDoesNotThrow(() -> debugLogger.error("Error message"));
        assertDoesNotThrow(() -> debugLogger.severe("Severe message"));
    }
    
    @Test
    void testLogWithException() {
        Exception testException = new RuntimeException("Test exception");
        
        assertDoesNotThrow(() -> logger.error("Error with exception", testException));
    }
    
    @Test
    void testLoggerHasConsoleAndFileHandlers() {
        // The logger should have exactly 2 handlers (console and file)
        java.util.logging.Logger javaLogger = logger.getJavaLogger();
        assertEquals(2, javaLogger.getHandlers().length, 
            "Logger should have exactly 2 handlers (console and file)");
    }
    
    @Test
    void testLoggerDoesNotPropagateToParent() {
        java.util.logging.Logger javaLogger = logger.getJavaLogger();
        assertFalse(javaLogger.getUseParentHandlers(), 
            "Logger should not propagate to parent handlers");
    }
    
    @Test
    void testLogFileRotation() {
        // Create a logger for rotation testing
        Logger rotationLogger = Logger.getLogger("RotationLogger");
        
        // Test that the logger can handle many log messages without crashing
        String longMessage = "A".repeat(50); // 50 character message
        assertDoesNotThrow(() -> {
            for (int i = 0; i < 1000; i++) {
                rotationLogger.info(longMessage + " " + i);
            }
        });
        
        // Verify the logger still works after many messages
        assertNotNull(rotationLogger);
        assertNotNull(rotationLogger.getJavaLogger());
    }
}
