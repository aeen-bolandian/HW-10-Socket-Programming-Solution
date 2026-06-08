package com.university.chat.Server;

import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {

    private static final int PORT = 5000;
    private static final UserManager userManager = new UserManager();

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(PORT);
        System.out.println("Server Started on PORT " + PORT);

        while(true) {
            Socket socket = server.accept();
            new Thread(new ClientSession(socket, userManager)).start();
        }
    }
}
