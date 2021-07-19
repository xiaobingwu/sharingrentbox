package com.sharing.app.rentbox.event;

public class MqttMessageArrivedEvent {
    private String data;

    public MqttMessageArrivedEvent(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }
}
