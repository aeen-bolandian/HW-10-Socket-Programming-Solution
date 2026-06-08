package com.university.chat.Client;

import com.university.chat.common.ChatMessage;
import com.university.chat.common.FileMessage;

import java.io.ObjectInputStream;

public class ServerListener implements Runnable{

    private ObjectInputStream in;

    public ServerListener(ObjectInputStream in) {
        this.in = in;
    }

    @Override
    public void run() {

        try {
            while (true) {

                Object obj = in.readObject();

                if (obj instanceof ChatMessage msg) {
                    System.out.println(msg.getSender() + ": " + msg.getContent());
                }
                else if(obj instanceof FileMessage fileMsg) {
                    System.out.println("Received file: "
                        + fileMsg.getFilename()
                        + " from "
                        + fileMsg.getSender());
                }
            }
        } catch (Exception e) {
            System.out.println("Disconnected from server");
        }
    }
}
