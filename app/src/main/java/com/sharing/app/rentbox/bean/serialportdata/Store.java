package com.sharing.app.rentbox.bean.serialportdata;

import com.sharing.app.rentbox.utils.ByteUtils;

public class Store {
    private byte[] bytes;
    private int[] data;
    private int ioIndex;
    private int pinboardIndex;
    private int index;//孔維
    private int status;//狀態
    private int stay1;//預留1
    private int stay2;//預留2
    private int dstrict;//區域
    private int[] sn;//SN號
    private int electricity;//電量
    private int temperature;//溫度
    private int voltage;//电压
    private int current;//电流
    private int version;//软件版本
    private int hardware;//硬件版本

    public Store(int[] data, int pinboardIndex, int  ioIndex) {
        this.data = data;
        this.ioIndex = ioIndex;
        this.pinboardIndex = pinboardIndex;
        this.index = data[0];
        this.status = data[1];
        this.stay1 = data[2];
        this.stay2 = data[3];
        this.dstrict = data[4];
        this.sn = new int[]{data[5], data[6], data[7], data[8]};
        this.electricity = data[9];
        this.temperature = data[10];
        this.voltage = data[11];
        this.current = data[12];
        this.version = data[13];
        this.hardware = data[14];
        this.bytes = ByteUtils.toBytes(data);
    }


    public int[] getData() {
        return data;
    }

    public int getPinboardIndex() {
        return pinboardIndex;
    }

    public int getIndex() {
        return index;
    }

    public int getStatus() {
        return status;
    }

    public int getStay1() {
        return stay1;
    }

    public int getStay2() {
        return stay2;
    }

    public int getDstrict() {
        return dstrict;
    }

    public int[] getSn() {
        return sn;
    }

    public int getElectricity() {
        return electricity;
    }

    public int getTemperature() {
        return temperature;
    }

    public int getVoltage() {
        return voltage;
    }

    public int getCurrent() {
        return current;
    }

    public int getVersion() {
        return version;
    }

    public int getHardware() {
        return hardware;
    }

    public int getIoIndex() {
        return ioIndex;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int getSNAsInt(){
        int value = SerialPortData.getJavaInt(this.getSn());

        return value;
    }

    public String getSNAsString(){
        return String.valueOf(getSNAsInt());
    }

    public byte[] getBytes() {
        return bytes;
    }

    public void setPinboardIndex(int pinboardIndex) {
        this.pinboardIndex = pinboardIndex;
    }
}
