package com.example.eventus.data;

/** The server answered with an error. The message is written for the user. */
public class ServerSideException extends Exception {
    private final int returnCode;

    public ServerSideException(int returnCode, String message) {
        super(message);
        this.returnCode = returnCode;
    }

    public int getReturnCode() {
        return returnCode;
    }
}
