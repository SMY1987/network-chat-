package com.chatapp;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private ChatServer server;
    private BufferedReader in;
    private PrintWriter out;
    private String clientName;

    public ClientHandler(Socket socket, ChatServer server) {
        this.clientSocket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            out = new PrintWriter(clientSocket.getOutputStream(), true);

            clientName = in.readLine();
            server.broadcastMessage("Пользователь " + clientName + " присоединился к чату", "SERVER");

            String message;
            while ((message = in.readLine()) != null) {
                if (message.equals("/exit")) {
                    break;
                }
                server.broadcastMessage(message, clientName);
            }

            server.broadcastMessage("Пользователь " + clientName + " покинул чат", "SERVER");
        } catch (IOException e) {
            System.err.println("Ошибка обработки клиента: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
                server.removeClient(this);
            } catch (IOException e) {
                System.err.println("Ошибка закрытия соединения: " + e.getMessage());
            }
        }
    }

    public void sendMessage(String message) {
        out.println(message);
    }
}