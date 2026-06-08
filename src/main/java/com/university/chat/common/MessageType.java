package com.university.chat.common;

import java.io.Serializable;

public enum MessageType implements Serializable {
    LOGIN,
    LOGIN_SUCCESS,
    LOGIN_FAILED,
    PUBLIC_MESSAGE,
    PRIVATE_MESSAGE,
    USER_LIST,
    FILE_TRANSFER
}
