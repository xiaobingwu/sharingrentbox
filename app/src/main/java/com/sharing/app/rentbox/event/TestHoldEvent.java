package com.sharing.app.rentbox.event;

public class TestHoldEvent {

    private byte[] bytes;

    public TestHoldEvent(byte[] bytes) {
        this.bytes = bytes;
    }

    public byte[] getBytes() {
        return bytes;
    }

}
