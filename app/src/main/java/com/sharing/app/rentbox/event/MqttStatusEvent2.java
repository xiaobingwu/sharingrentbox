package com.sharing.app.rentbox.event;


import com.sharing.app.rentbox.mqtt.MqttStatus;

public class MqttStatusEvent2 {
    private MqttStatus mqttStatus;

    public MqttStatusEvent2(MqttStatus mqttStatus) {
        this.mqttStatus = mqttStatus;
    }

    public MqttStatus getMqttStatus() {
        return mqttStatus;
    }

}
