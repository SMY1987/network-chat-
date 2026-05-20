package com.chatapp;

import java.io.*;
import java.net.*;
import java.util.Properties;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatClient {
    private String host;
    private int port;
    private Socket socket;
    private BufferedReader consoleReader;
    private BufferedReader serverReader;
    private PrintWriter serverWriter;
    private PrintWriter logWriter;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private String username;

    public ChatClient() throws IOException {
        loadSettings();
        consoleReader = new BufferedReader(new InputStreamReader(System.in));
        logWriter = new PrintWriter(new FileWriter("client-file.log", true), true);
    }

    private void loadSettings() throws IOException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("settings.txt")) {
            props.load(fis);
        }
        host = props.getProperty("host", "localhost");
        port = Integer.parseInt(props.getProperty("port", "8888"));
    }

    public void start() throws IOException {
        socket = new Socket(host, port);
        serverReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        serverWriter = new PrintWriter(socket.getOutputStream(), true);

        System.out.print("Введите ваше имя: ");
        username = consoleReader.readLine();
        serverWriter.println(username);

        Thread receiveThread = new Thread(() -> {
            try {
                String message;
                while ((message = serverReader.readLine()) != null) {
                    System.out.println(message);
                    logMessage(message);
                }
            } catch (IOException e) {
                System.err.println("Потеряно соединение с сервером");
            }
        });
        receiveThread.start();

        String userInput;
        while ((userInput = consoleReader.readLine()) != null) {
            if (userInput.equals("/exit")) {
                serverWriter.println("/exit");
                break;
            }
            serverWriter.println(userInput);
            logMessage("[" + LocalDateTime.now().format(formatter) + "] Вы: " + userInput);
        }

        close();
    }

    private void logMessage(String message) {
        logWriter.println(message);
        logWriter.flush();
    }

    private void close() {
        try {
            if (consoleReader != null) consoleReader.close();
            if (serverReader != null) serverReader.close();
            if (serverWriter != null) serverWriter.close();
            if (socket != null) socket.close();
            if (logWriter != null) logWriter.close();
        } catch (IOException e) {
            System.err.println("Ошибка при закрытии клиента: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            ChatClient client = new ChatClient();
            client.start();
        } catch (IOException e) {
            System.err.println("Не удалось подключиться к серверу: " + e.getMessage());
        }
    }
}