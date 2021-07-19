package com.sharing.app.rentbox.bean.config;

import com.sharing.app.rentbox.utils.ByteUtils;

public class getConfigBean {
    private byte[] bytes;
    private int head;//头码
    private int[] length;//长度
    private int cmd;//命令
    private int machine;//机芯
    private int type;//类型
    private int communicate;//通信
    private int area;//区域码
    private int magnetic;//电磁阀
    private int[] check;//自检
    private int charge;//轮循充
    private int software;//软件
    private int hardware;//硬件
    private int[] appcrc;//APP-CRC
    private int[] iapcrc;//IAP-CRC

    public getConfigBean(byte[] bytes) throws Exception {
        this.bytes = bytes;

        if (bytes.length < 19) {
            throw new Exception("数据长度校验失败");
        }

        this.head = bytes[0];
        this.length[0] = bytes[1];
        this.length[1] = bytes[2];
        this.cmd = bytes[3];
        this.machine = bytes[4];
        this.type = bytes[5];
        this.communicate = bytes[6];
        this.area = bytes[7];
        this.magnetic = bytes[8];
        this.check[0] = bytes[9];
        this.check[1] = bytes[10];
        this.charge = bytes[11];
        this.software = bytes[12];
        this.hardware = bytes[13];
        this.appcrc[0] = bytes[14];
        this.appcrc[1] = bytes[15];
        this.iapcrc[0] = bytes[16];
        this.iapcrc[1] = bytes[17];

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

    public int getType() {
        return type;
    }

    public int getCommunicate() {
        return communicate;
    }

    public int getArea() {
        return area;
    }

    public int getMagnetic() {
        return magnetic;
    }

    public int[] getCheck() {
        return check;
    }

    public int getCharge() {
        return charge;
    }

    public int getSoftware() {
        return software;
    }

    public int getHardware() {
        return hardware;
    }

    public int[] getAppcrc() {
        return appcrc;
    }

    public int[] getIapcrc() {
        return iapcrc;
    }
}
