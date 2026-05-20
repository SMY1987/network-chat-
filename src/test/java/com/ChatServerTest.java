package com;

import com.chatapp.ChatServer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;

class ChatServerTest {

    private ChatServer server;
    private File logFile;

    @BeforeEach
    void setUp() throws IOException {
        // Создаём временный файл настроек
        try (PrintWriter writer = new PrintWriter("test-settings.txt")) {
            writer.println("port=9999");
        }

        // Подменяем файл настроек для теста
        System.setProperty("chat.settings", "test-settings.txt");

        server = new ChatServer();
        logFile = new File("file.log");
    }

    @Test
    void testLogFileCreation() {
        assertTrue(logFile.exists(), "Файл лога должен создаваться при запуске сервера");
    }

    @Test
    void testMessageLogging() throws IOException {
        server.broadcastMessage("Test message", "TestUser");

        String content = new String(Files.readAllBytes(Paths.get("file.log")));
        assertTrue(content.contains("TestUser: Test message"),
                "Сообщение должно записываться в лог-файл");
    }

    @AfterEach
    void tearDown() {
        if (logFile.exists()) {
            logFile.delete();
        }
        new File("test-settings.txt").delete();
    }
}