package com.sharing.app.rentbox.event;

public class LogEvent1 {

   private byte[] bytes;

    public LogEvent1(byte[] bytes) {
        this.bytes = bytes;
    }

    public byte[] getBytes() {
        return bytes;
    }
}
