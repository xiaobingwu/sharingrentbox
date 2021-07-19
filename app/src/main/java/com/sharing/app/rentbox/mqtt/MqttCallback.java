package com.sharing.app.rentbox.mqtt;

import android.util.Log;

import com.sharing.app.rentbox.event.MqttMessageArrivedEvent;
import com.sharing.app.rentbox.utils.JsonUtil;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.greenrobot.eventbus.EventBus;

public class MqttCallback implements org.eclipse.paho.client.mqttv3.MqttCallback {
    private final String TAG = MqttCallback.class.getName();
    @Override
    public void connectionLost(Throwable cause) {
        Log.e(TAG, cause.toString());
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        Log.i(TAG, "接收MQTT ->" + topic + " -> " + message.toString());
        Log.i(TAG, "接收MQTT2 ->" + JsonUtil.toJson(message));
        MqttMessageArrivedEvent mqttDataEvent = new MqttMessageArrivedEvent(message.toString());
        EventBus.getDefault().postSticky(mqttDataEvent);
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        Log.i(TAG, "上报MQTT ->" + token.toString());
    }

}
