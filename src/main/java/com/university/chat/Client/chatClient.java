package com.university.chat.Client;

import com.university.chat.common.ChatMessage;
import com.university.chat.common.FileMessage;
import com.university.chat.common.MessageType;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.util.Scanner;

public class chatClient {

    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5000);

        ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
        ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter username: ");
        String username = scanner.nextLine();

        out.writeObject(new ChatMessage(
                MessageType.LOGIN, username, null, null
        ));

        new Thread(new ServerListener(in)).start();

        while(true) {

            try {
                String input = scanner.nextLine();

                if (input.startsWith("/msg")) {
                    String[] parts = input.split(" ", 3);
                    out.writeObject(new ChatMessage(
                            MessageType.PRIVATE_MESSAGE,
                            username,
                            parts[1],
                            parts[2]
                    ));
                    out.flush();
                } else if (input.equals("/users")) {

                    out.writeObject(new ChatMessage(
                            MessageType.USER_LIST,
                            username,
                            null,
                            null
                    ));
                    out.flush();
                } else if (input.startsWith("/sendfile")) {

                    String[] parts = input.split(" ", 3);
                    String receiver = parts[1];
                    File file = new File(parts[2]);

                    if (!file.exists()) {
                        System.out.println("File not found.");
                        continue;
                    }

                    long total = file.length();

                    TransferProgress progress = new TransferProgress(total);

                    ByteArrayOutputStream buffer = new ByteArrayOutputStream((int) total);

                    try(InputStream inputStream = new FileInputStream(file)) {

                        byte[] chunk = new byte[4096];
                        int read;
                        long sent = 0;

                        while ((read = inputStream.read(chunk)) != -1) {
                            buffer.write(chunk, 0, read);
                            sent += read;

                            progress.update(sent);
                        }
                    }

                    byte[] data = buffer.toByteArray();

                    out.writeObject(new FileMessage(
                            username,
                            receiver,
                            file.getName(),
                            data
                    ));

                    out.flush();
                } else {
                    out.writeObject(new ChatMessage(
                            MessageType.PUBLIC_MESSAGE,
                            username,
                            null,
                            input
                    ));
                }
            } catch (Exception e) {
                System.out.println("command failed: " + e.getMessage());
            }
        }
    }
}
