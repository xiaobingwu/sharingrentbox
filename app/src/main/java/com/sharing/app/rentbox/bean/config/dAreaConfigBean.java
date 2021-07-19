package com.sharing.app.rentbox.bean.config;

import com.sharing.app.rentbox.utils.ByteUtils;
import org.apache.commons.lang3.StringUtils;

public class dAreaConfigBean {

    private byte[] bytes;
    private int head = 0XA8;
    private int[] length;
    private int cmd = 0x2C;
    private int machine = 0X10;
    private int[] areacode;
    private int[] ints;

    public dAreaConfigBean(int[] areacode) {
        this.areacode = areacode;
        this.ints = new int[areacode.length + 6];
        this.length = getMcuInt(areacode.length + 6, 2);   //头码+长度+补码=5
        this.ints[0] = head;
        this.ints[1] = length[0];
        this.ints[2] = length[1];
        this.ints[3] = cmd;
        this.ints[4] = machine;

        for (int i = 0; i < areacode.length; i++) {
            this.ints[i + 5] = areacode[i];
        }
        this.ints[this.ints.length - 1] = getNOT1Value(this.ints);
        this.bytes = ByteUtils.toBytes(this.ints);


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

    public int getHead() {
        return head;
    }

    public int[] getLength() {
        return length;
    }

    public int getCmd() {
        return cmd;
    }

    public int getMachine() {
        return machine;
    }

    public int[] getInts() {
        return ints;
    }
}
