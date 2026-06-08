package com.university.chat.Server;

import com.university.chat.common.ChatMessage;
import com.university.chat.common.FileMessage;
import com.university.chat.common.MessageType;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.nio.file.Files;

public class ClientSession  implements Runnable{

    private Socket socket;
    private UserManager userManager;

    private ObjectInputStream in;
    private ObjectOutputStream out;

    private String username;

    public ClientSession(Socket socket, UserManager userManager) throws IOException {
        this.socket = socket;
        this.userManager = userManager;

        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
    }

    @Override
    public void run() {
        try {

            Object firstObj = in.readObject();

            if(firstObj instanceof ChatMessage loginMSG &&
                    loginMSG.getType() == MessageType.LOGIN) {
                username = loginMSG.getSender();

                if (!userManager.addUser(username, this)) {
                    out.writeObject(new ChatMessage(
                            MessageType.LOGIN_FAILED,
                            "SERVER",username,
                            "Username already taken"
                    ));
                    socket.close();
                    return;
                }

                FileManager.createUserFolders(username);

                out.writeObject(new ChatMessage(
                        MessageType.LOGIN_SUCCESS,
                        "SERVER", username,
                        "Welcome " + username
                ));
            }

            while (true) {

                Object obj = in.readObject();

                if (obj instanceof ChatMessage msg) {
                    handleChatMessage(msg);
                }

                else if(obj instanceof FileMessage fileMsg) {
                    handleFileMessage(fileMsg);
                }
            }
        }
        catch (Exception e) {
            System.out.println("Disconnected: " + username);
        }
        finally {
            userManager.removeUser(username);
        }
    }

    private void handleChatMessage(ChatMessage msg) throws IOException {

        switch (msg.getType()) {

            case PUBLIC_MESSAGE -> {
                for (ClientSession session : userManager.getAllSessions()) {
                    session.out.writeObject(msg);
                    session.out.flush();
                }
            }

            case PRIVATE_MESSAGE -> {
                ClientSession receiver = userManager.getUser(msg.getReceiver());
                if (receiver != null) {
                    receiver.out.writeObject(msg);
                    receiver.out.flush();
                }
            }

            case USER_LIST -> {
                out.writeObject(new ChatMessage(
                        MessageType.USER_LIST,
                        "SERVER",
                        username,
                        userManager.listUsers()
                ));
                out.flush();
            }
        }
    }

    private void handleFileMessage(FileMessage fileMsg) throws IOException {

        var sentPath = FileManager.getSentPath(fileMsg.getSender(), fileMsg.getFilename());
        var recvPath = FileManager.getReceivedPath(fileMsg.getReceiver(), fileMsg.getFilename());

        Files.write(sentPath, fileMsg.getData());
        Files.write(recvPath, fileMsg.getData());

        ClientSession receiver =
                userManager.getUser(fileMsg.getReceiver());

        if (receiver != null) {
            receiver.out.writeObject(fileMsg);
        }
    }
}
