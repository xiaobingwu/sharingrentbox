package com.sharing.app.rentbox.mqtt;

/**
 * Created by Administrator on 2018-05-14.
 */

public enum MqttStatus {
    CONNECTED("CONNECTED"),
    LOST("LOST");

    private String name;

    private MqttStatus(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

