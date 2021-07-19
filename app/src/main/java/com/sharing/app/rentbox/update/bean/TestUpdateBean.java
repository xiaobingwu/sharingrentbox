package com.sharing.app.rentbox.update.bean;

import android.util.Log;

import com.sharing.app.rentbox.utils.ByteUtils;

import org.apache.commons.lang3.StringUtils;

public class TestUpdateBean {

    private byte[] bytes;
    private int[] ints;
    private int head = 0XA8;
    private int cmd = 0XB6;
    private int address = 0X10;
    private int type;
    private int parameter = 0X01;
    private int[] length;
    private int[] datalength;
    private int[] data;
    private int not1;

  /*  Byte0	Byte1~2	Byte3	Byte4	Byte5	Byte6	Byte7~10	Byte11~n	Byte n+1
    头码	长度	命令	地址	类型	参数	数据长度	数据内容	校验*/

    public TestUpdateBean(byte[] bytes) {
        this.bytes = bytes;
    }

    public TestUpdateBean(int type, int[] datalength, int[] data) {
        try{
        this.data = data;
        this.length = getMcuInt(data.length + 12,2);   //头码+长度+补码=5
        this.ints = new int[data.length + 12];
        this.ints[0] = head;
        this.ints[1] = length[0];
        this.ints[2] = length[1];
        this.ints[3] = cmd;
        this.ints[4] = address;
        this.ints[5] = type;
        this.ints[6] = parameter;
        this.ints[7] = datalength[0];
        this.ints[8] = datalength[1];
        this.ints[9] = datalength[2];
        this.ints[10] = datalength[3];
        for (int i = 0; i < data.length; i++) {
            ints[i + 11] = data[i];
        }
        this.ints[ints.length - 1] = getNOT1Value(ints);
        this.bytes = ByteUtils.toBytes(ints);
        }catch (Exception e) {
            Log.i("bingbing", "串口抛异常了: "+e.toString());
        }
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

    public int getNot1() {
        return not1;
    }
}
