package com.sharing.app.rentbox.bean;

import com.sharing.app.rentbox.utils.ByteUtils;

import org.apache.commons.lang3.StringUtils;

public class OpenChargeBean {

    /*Byte0	Byte1~2	 Byte3	Byte4	Byte5	Byte6-9	  Byte10
    头码	     长度	  命令	机芯	    使能    	数据	       校验
    0xA8	0x000B	 0x1E	0x10	XX	     XX	        XX*/

    private byte[] bytes;
    private int head = 0XA8;
    private int[] length;
    private int cmd;
    private int machine;
    private int enable;
    private int[] hole;
    private int check;
    private int[] ints;

    public OpenChargeBean(int cmd, int machine, int enable, int[] hole) {
        this.cmd = cmd;
        this.hole = hole;
        this.machine = machine;
        this.enable = enable;
        this.length = getMcuInt(hole.length + 7, 2);   //头码+长度+补码=5

        this.ints = new int[hole.length + 7];
        this.ints[0] = head;
        this.ints[1] = length[0];
        this.ints[2] = length[1];
        this.ints[3] = cmd;
        this.ints[4] = machine;
        this.ints[5] = enable;
        for (int i = 0; i < hole.length; i++) {
            ints[i + 6] = hole[i];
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

    public int getEnable() {
        return enable;
    }

    public int[] getHole() {
        return hole;
    }

    public int getCheck() {
        return check;
    }

    public int[] getInts() {
        return ints;
    }
}
