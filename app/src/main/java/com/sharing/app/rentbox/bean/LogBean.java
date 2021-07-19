package com.sharing.app.rentbox.bean;

import org.apache.commons.lang3.ArrayUtils;

public class LogBean {
    byte[] log;
    byte[] data;

    public LogBean(byte[] data) {
        this.data = data;
        this.log = ArrayUtils.subarray(data, 17, data.length - 1);
    }

    public byte[] getLog() {
        return log;
    }

    public byte[] getData() {
        return data;
    }

    public String getAsciiString(){
        return new String(log);
    }
}
