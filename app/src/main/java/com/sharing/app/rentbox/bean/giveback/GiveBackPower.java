package com.sharing.app.rentbox.bean.giveback;


import com.sharing.app.rentbox.utils.ByteUtils;

import org.apache.commons.lang3.ArrayUtils;

/**
 * 归还移动电源{机柜发送的Beam}
 */
public class GiveBackPower extends GiveBackPowerData {
    private byte[] bytes;//整条数据
    private int head;//头码
    private int length;//长度
    private int length2;//长度
    private int cmd;//命令
    private int address;//地址
    private int data;//数据
    private int region;//区域
    private int[] data2;
    private int data3;
    private int not1;//校验
    private int[] senddata;

    public GiveBackPower(byte[] bytes) throws Exception {
        super(bytes);
        this.bytes = bytes;
        this.head = ByteUtils.toUnsignedInt(bytes[0]);
        this.length = ByteUtils.toUnsignedInt(bytes[1]);
        this.length2 = ByteUtils.toUnsignedInt(bytes[2]);
        this.cmd = ByteUtils.toUnsignedInt(bytes[3]);
        this.address = ByteUtils.toUnsignedInt(bytes[4]);
        this.data = ByteUtils.toUnsignedInt(bytes[5]);
        this.region = ByteUtils.toUnsignedInt(bytes[6]);
        this.data2 = ByteUtils.toUnsignedInts(ArrayUtils.subarray(bytes, 7, 11));
        this.data3 = ByteUtils.toUnsignedInt(bytes[11]);
        this.not1 = ByteUtils.toUnsignedInt(bytes[12]);

        int[] ints = ByteUtils.toUnsignedInts(ArrayUtils.subarray(bytes, 4, 13));
        this.senddata = ints;
    }
    public byte[] getBytes() {
        return bytes;
    }

    //头码
    public int getHead() {
        return head;
    }

    //长度
    public int getlength() {
        return length;
    }

    //长度
    public int getLength2() {
        return length2;
    }

    //命令
    public int getCmd() {
        return cmd;
    }

    //地址
    public int getAddress() {
        return address;
    }


    public int getdata() {
        return data;
    }

    //数据2
    public int[] getData2() {
        return data2;
    }


    public int getRegion() {
        return region;
    }

    public int getData3() {
        return data3;
    }

    //校验码
    public int getNot1() {
        return not1;
    }

    public int[] getSenddata() {
        return senddata;
    }
}
