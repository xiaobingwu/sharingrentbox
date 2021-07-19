package com.sharing.app.rentbox.event;

public class GiveBackPowerEvent {
    private byte[] bytes;

    public GiveBackPowerEvent(byte[] bytes) {
        this.bytes = bytes;
    }

    public byte[] getBytes() {
        return bytes;
    }
}
