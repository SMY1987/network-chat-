package com.chatapp;

import java.io.*;
import java.net.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatServer {
    private int port;
    private ServerSocket serverSocket;
    private List<ClientHandler> clients = new ArrayList<>();
    private PrintWriter logWriter;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ChatServer() throws IOException {
        loadSettings();
        serverSocket = new ServerSocket(port);
        logWriter = new PrintWriter(new FileWriter("file.log", true), true);
        System.out.println("Сервер запущен на порту " + port);
    }

    private void loadSettings() throws IOException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("settings.txt")) {
            props.load(fis);
        }
        port = Integer.parseInt(props.getProperty("port", "8888"));
    }

    public void start() {
        try {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                clients.add(clientHandler);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        } finally {
            close();
        }
    }

    public synchronized void broadcastMessage(String message, String senderName) {
        String timestamp = LocalDateTime.now().format(formatter);
        String logMessage = String.format("[%s] %s: %s", timestamp, senderName, message);

        logWriter.println(logMessage);
        logWriter.flush();

        for (ClientHandler client : clients) {
            client.sendMessage(logMessage);
        }
    }

    public synchronized void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    private void close() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            if (logWriter != null) {
                logWriter.close();
            }
        } catch (IOException e) {
            System.err.println("Ошибка при закрытии сервера: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            ChatServer server = new ChatServer();
            server.start();
        } catch (IOException e) {
            System.err.println("Не удалось запустить сервер: " + e.getMessage());
        }
    }
}