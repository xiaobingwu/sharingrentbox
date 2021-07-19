package com.sharing.app.rentbox.bean.log;

import org.apache.commons.lang3.ArrayUtils;

public class HolePopupLogBean {

    private byte[] bytes;
    private int head;
    private int length;
    private int length2;
    private int cmd;
    private int address;
    private int data;
    private int result;

    public HolePopupLogBean(byte[] bytes) {
        this.bytes = bytes;
        this.bytes = bytes;
        this.head = bytes[0];
        this.length = bytes[1];
        this.length2 = bytes[2];
        this.cmd = bytes[3];
        this.address = bytes[4];
        this.data = bytes[5];
        this.result = bytes[6];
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

    public int getAddress() {
        return address;
    }

    public int getData() {
        return data;
    }

    public int getResult() {
        return result;
    }
}
