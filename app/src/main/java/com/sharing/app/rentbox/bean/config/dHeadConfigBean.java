package com.sharing.app.rentbox.bean.config;

import com.sharing.app.rentbox.utils.ByteUtils;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

public class dHeadConfigBean {

    private byte[] bytes;
    private int head = 0XA8;
    private int[] length;
    private int cmd = 0x2E;
    private int machine = 0X10;
    private int[] setHead;
    private int[] ints;

    /**
     * 0xA8	0x0007	0x2E	0x10	0xDD	0x36
     */
    public dHeadConfigBean(int[] setHead) {
        this.setHead = setHead;
        this.length = getMcuInt(setHead.length + 6, 2);   //头码+长度+补码=5
        this.ints = new int[setHead.length + 6];
        this.ints[0] = head;
        this.ints[1] = length[0];
        this.ints[2] = length[1];
        this.ints[3] = cmd;
        this.ints[4] = machine;

        for (int i = 0; i < setHead.length; i++) {
            this.ints[i + 5] = setHead[i];
        }
        this.ints[this.ints.length - 1] = getNOT1Value(this.ints);
        this.bytes = ByteUtils.toBytes(this.ints);


    }

    public static void main(String[] args) {


        String str = "1,2,3,4,5,6";
        String[] array = new String[]{"DD"};
        int[] intArray=new int[array.length];
        for(int i=0;i<array.length;i++){
            intArray[i]=Integer.parseInt(array[i]);
        }
        System.out.println(Arrays.toString(intArray));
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

    public int[] getSetHead() {
        return setHead;
    }

    public int[] getInts() {
        return ints;
    }
}
