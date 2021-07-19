package com.sharing.app.rentbox.bean;

/**
 * Created by Administrator on 2018-qwe-qwe.
 */

public enum Platform {
    MTK6373("MTK6373_M803", "", "/sys/devices/power_bank/power_bank_mcu_rst", "", "/dev/ttyMT2", ""),
    SC20J("SC20J_M802", "", "/sys/devices/soc.0/power_bank.33/power_bank_mcu_rst", "", "/dev/ttyHSL1","/dev/ttyHSL0"),
    IOT3288("IOT3288", "", "/sys/devices/soc.0/power_bank.33/power_bank_mcu_rst", "", "/dev/ttyS3", "/dev/ttyS4"),
    A40("A40", "", "/sys/devices/soc.0/power_bank.33/power_bank_mcu_rst", "", "/dev/ttyS2", "/dev/ttyS7"),
    NEWMTK("NEWMTK", "", "/sys/devices/soc.0/power_bank.33/power_bank_mcu_rst", "", "/dev/ttyMT1", "/dev/ttyMT0");

    private String name;

    private String note;

    private String IO1;

    private String IO2;

    private String SerialPort1;

    private String SerialPort2;

    Platform(String name, String note, String IO1, String IO2, String serialPort1, String serialPort2) {
        this.name = name;
        this.note = note;
        this.IO1 = IO1;
        this.IO2 = IO2;
        SerialPort1 = serialPort1;
        SerialPort2 = serialPort2;
    }

    public String getName() {
        return name;
    }

    public String getNote() {
        return note;
    }

    public String getIO1() {
        return IO1;
    }

    public String getIO2() {
        return IO2;
    }

    public String getSerialPort1() {
        return SerialPort1;
    }

    public String getSerialPort2() {
        return SerialPort2;
    }
}
