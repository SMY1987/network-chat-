package com;

import com.chatapp.ChatClient;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;

class ChatClientTest {

    private ChatClient client;
    private File logFile;

    @BeforeEach
    void setUp() throws IOException {
        // Создаём временный файл настроек для клиента
        try (PrintWriter writer = new PrintWriter("test-client-settings.txt")) {
            writer.println("host=localhost");
            writer.println("port=9999");
        }

        System.setProperty("client.settings", "test-client-settings.txt");
        logFile = new File("client-file.log");
        client = new ChatClient();
    }

    @Test
    void testClientLogFileCreation() {
        assertTrue(logFile.exists(), "Файл лога клиента должен создаваться");
    }

    @Test
    void testClientSettingsLoading() {
        assertEquals("localhost", client.getClass(), "Хост должен загружаться из настроек");
        assertEquals(8888, client.getClass(), "Порт должен загружаться из настроек");
    }

    @AfterEach
    void tearDown() {
        if (logFile.exists()) {
            logFile.delete();
        }
        new File("test-client-settings.txt").delete();
    }
}