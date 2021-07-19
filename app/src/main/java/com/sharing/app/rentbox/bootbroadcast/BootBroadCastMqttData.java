package com.sharing.app.rentbox.bootbroadcast;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.sharing.app.rentbox.event.MqttMessageArrivedEvent;
import com.sharing.app.rentbox.event.MqttStatusEvent;
import com.sharing.app.rentbox.utils.LayerUtil;
import com.sharing.app.rentbox.utils.LogUtils;
import com.sharing.app.rentbox.utils.PreferencesUtils;

import org.greenrobot.eventbus.EventBus;

public class BootBroadCastMqttData extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            Bundle extras = intent.getExtras();
            String data = extras.getString("data");
            String qrcode = extras.getString("qrcode");
            int qrcodeId = extras.getInt("qrcodeId");
            String action = intent.getAction();

            Log.i("mqttstatus", "廣播傳給我的qrcode " + qrcode);
            Log.i("mqttstatus", "廣播傳給我的qrcodeId " + qrcodeId);

            if ("com.sharing.app.main.action.MQTT_DATA".equals(action)) {
                MqttMessageArrivedEvent mqttDataEvent = new MqttMessageArrivedEvent(data);
                EventBus.getDefault().postSticky(mqttDataEvent);
            } else if ("com.sharing.app.main.action.MQTT_STATUS".equals(action)) {

                try {
                    if (qrcode != null) {
                        if (!qrcode.equals("uuid=") && !qrcode.contains("uuid=")) {
                            try {
                                LogUtils.saveQrcode(qrcode);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    String idcode = "";
                    try {
                        idcode = LogUtils.readQrcode();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    if (idcode == null) {
                        MqttStatusEvent statusEvent = new MqttStatusEvent(qrcode, qrcodeId);
                        EventBus.getDefault().postSticky(statusEvent);
                    } else {
                        MqttStatusEvent statusEvent = new MqttStatusEvent(idcode, qrcodeId);
                        EventBus.getDefault().postSticky(statusEvent);
                    }

                    if (qrcodeId > 0) {
                        PreferencesUtils.putInt(context, "qrcodeid", qrcodeId);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    MqttStatusEvent statusEvent = new MqttStatusEvent(qrcode, qrcodeId);
                    EventBus.getDefault().postSticky(statusEvent);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
