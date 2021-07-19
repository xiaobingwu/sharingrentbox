package com.sharing.app.rentbox.utils;


public class CMDInfo {
    public CMDInfo(byte[] bytes, int size) {
        this.bytes = bytes;
        this.size = size;
    }

    private byte[] bytes;
    private int size;

    public byte[] getBytes() {
        return bytes;
    }

    public void setBytes(byte[] bytes) {
        this.bytes = bytes;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

}
