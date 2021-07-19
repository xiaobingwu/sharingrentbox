package com.sharing.app.rentbox.update.bean;

import com.sharing.app.rentbox.utils.ByteUtils;

import org.apache.commons.lang3.StringUtils;

public class UpdateBean {

    private byte[] bytes;
    private int[] ints;
    private int head = 0XA8;
    private int cmd = 0XB4;
    private int address = 0X10;
    private int type;
    private int parameter = 0X01;
    private int[] length;
    private int[] data;

    public UpdateBean(byte[] bytes) {
        this.bytes = bytes;
    }

    public UpdateBean(int type, int[] data) {

        this.data = data;
        this.length = getMcuInt(data.length + 8,2);
        this.ints = new int[data.length + 8];
        this.ints[0] = head;
        this.ints[1] = length[0];
        this.ints[2] = length[1];
        this.ints[3] = cmd;
        this.ints[4] = address;
        this.ints[5] = type;
        this.ints[6] = parameter;
        for (int i = 0; i < data.length; i++) {
            ints[i + 7] = data[i];
        }
        this.ints[ints.length - 1] = getNOT1Value(ints);
        this.bytes = ByteUtils.toBytes(ints);

    }

    /**
     * MCU长度为2个字节
     *
     * @param data
     * @return
     */
    public static int[] getMcuInt(int data, int length) {
        String hex = ByteUtils.to16Hex(data);
        hex = StringUtils.leftPad(hex, length * 2, "0");

        int[] value = new int[length];
        for (int i = 0; i < length; i++) {
            value[i] = ByteUtils.toUnsignedInt(hex.substring(i * 2, (i + 1) * 2));
        }
        return value;
    }



    public static Integer getJavaInt(int[] data) {
        String hexs = ByteUtils.to16Hexs(data);
        int value = ByteUtils.toUnsignedInt(hexs);
        return value;
    }

    /**
     * 取反+1
     *
     * @return
     */
    public static int getNOT1Value(int... datas) {
        int result = 0;
        for (int data : datas) {
            result += data;
        }
        result = ~result + 1;

        String hex = Integer.toHexString(result);
        result = ByteUtils.toUnsignedInt(hex.substring(hex.length() - 2));
        return result;
    }

    public byte[] getBytes() {
        return bytes;
    }

    public int[] getInts() {
        return ints;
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

    public int[] getLength() {
        return length;
    }

    public int[] getData() {
        return data;
    }

}
