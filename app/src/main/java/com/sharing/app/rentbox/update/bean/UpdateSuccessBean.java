package com.sharing.app.rentbox.update.bean;
public class UpdateSuccessBean {

    private byte[] bytes;
    private int head;
    private int cmd ;
    private int address;
    private int type;
    private int parameter;
    private int length;
    private int length2;
    private int result;

    public UpdateSuccessBean(byte[] bytes) {
        this.bytes = bytes;
        this.head = bytes[0];
        this.length = bytes[1];
        this.length2 = bytes[2];
        this.cmd = bytes[3];
        this.address = bytes[4];
        this.type = bytes[5];
        this.parameter = bytes[6];
        this.result = bytes[7];
    }


    public byte[] getBytes() {
        return bytes;
    }

    public int getHead() {
        return head;
    }

    public int getCmd() {
        return cmd;
    }

    public int getAddress() {
        return address;
    }

    public int getType() {
        return type;
    }

    public int getParameter() {
        return parameter;
    }

    public int getLength() {
        return length;
    }

    public int getLength2() {
        return length2;
    }

    public int getResult() {
        return result;
    }
}
