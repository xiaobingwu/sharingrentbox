package com.sharing.app.rentbox.bean.log;

import android.util.Log;

import org.apache.commons.lang3.ArrayUtils;

public class SnPopupLogBean {

    private byte[] bytes;
    private int head;
    private int length;
    private int length2;
    private int cmd;
    private int address;
    private byte[] sn;
    private int result;

    public SnPopupLogBean(byte[] bytes) {
        this.bytes = bytes;
        this.head = bytes[0];
        this.length = bytes[1];
        this.length2 = bytes[2];
        this.cmd = bytes[3];
        this.address = bytes[4];
        this.sn = ArrayUtils.subarray(bytes,5,9);
        this.result = bytes[9];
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

    public int getCmd() {
        return cmd;
    }

    public int getAddress() {
        return address;
    }

    public byte[] getSn() {
        return sn;
    }

    public int getResult() {
        return result;
    }
}
