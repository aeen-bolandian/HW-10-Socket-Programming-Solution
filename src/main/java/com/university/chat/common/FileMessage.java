package com.university.chat.common;

import java.io.Serializable;

public class FileMessage implements Serializable {

    private static final long SerialVersionUID = 1L;

    private String sender;
    private String receiver;
    private String filename;
    private byte[] data;

    public FileMessage(String sender, String receiver, String filename, byte[] data) {
        this.sender = sender;
        this.receiver = receiver;
        this.filename = filename;
        this.data = data;
    }

    public String getSender() {
        return sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public String getFilename() {
        return filename;
    }

    public byte[] getData() {
        return data;
    }
}
