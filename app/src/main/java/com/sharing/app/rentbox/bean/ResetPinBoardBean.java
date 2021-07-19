package com.sharing.app.rentbox.bean;

public class ResetPinBoardBean {
    private byte[] bytes;
    private int head;
    private int length;
    private int length2;
    private int cmd;
    private int result;

    public ResetPinBoardBean(byte[] bytes) {
        this.bytes = bytes;
        this.head = bytes[0];
        this.length = bytes[1];
        this.length2 = bytes[2];
        this.cmd = bytes[3];
        this.result = bytes[4];
    }

    public byte[] getBytes() {
        return bytes;
    }

    public int getHead() {
        return head;
    }

    public int getLength() {
        return length;
    }

    public int getLength2() {
        return length2;
    }

    public int getCmd() {
        return cmd;
    }

    public int getResult() {
        return result;
    }
}
