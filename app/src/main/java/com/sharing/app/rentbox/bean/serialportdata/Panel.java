package com.sharing.app.rentbox.bean.serialportdata;

public class Panel {
    private int[] data; //機櫃的整條數據
    private int ioindex;
    private int address;//地址
    private int stay1;//預留1
    private int stay2;//預留2
    private int temperature;//溫度
    private int viersion;//版本號
    private int hardware;//硬件號

    public Panel(int[] data,int ioindex) {
        this.data = data;
        this.ioindex = ioindex;
        address = data[0];
        stay1 = data[1];
        stay2 = data[2];
        temperature = data[3];
        viersion = data[4];
        hardware = data[5];
    }

    public int[] getData() {
        return data;
    }

    public int getAddress() {
        return address;
    }

    public int getStay1() {
        return stay1;
    }

    public int getStay2() {
        return stay2;
    }

    public int getTemperature() {
        return temperature;
    }

    public int getViersion() {
        return viersion;
    }

    public int getHardware() {
        return hardware;
    }

    public int getIoindex() {
        return ioindex;
    }

    public void setStay1(int stay1) {
        this.stay1 = stay1;
    }

    public void setStay2(int stay2) {
        this.stay2 = stay2;
    }

    public void setData(int[] data) {
        this.data = data;
    }

    public void setIoindex(int ioindex) {
        this.ioindex = ioindex;
    }

    public void setAddress(int address) {
        this.address = address;
    }

    public void setTemperature(int temperature) {
        this.temperature = temperature;
    }

    public void setViersion(int viersion) {
        this.viersion = viersion;
    }

    public void setHardware(int hardware) {
        this.hardware = hardware;
    }
}
