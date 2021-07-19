package com.sharing.app.rentbox.event;

/**
 * Created by Administrator on 2018-05-14.
 */

public class MqttStatusEvent {

    private String data;
    private int qrcodeId;


    public MqttStatusEvent(String data,int qrcodeId) {
        this.data = data;
        this.qrcodeId = qrcodeId;
    }

    public String getData() {
        return data;
    }

    public int getQrcodeId() {
        return qrcodeId;
    }
}
