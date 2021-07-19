package com.sharing.app.rentbox.mqtt;

import android.annotation.SuppressLint;
import android.content.Context;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.RequestFuture;
import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.client.ClientConfig;
import com.sharing.app.rentbox.serialport.MySerialPortCallback;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.PhoneUtil;
import com.sharing.app.rentbox.utils.PreferencesUtils;
import com.sharing.app.rentbox.utils.SignUtils;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MqttDefaultFilePersistence;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;


public class MqttService {


    Logger log = Logger.getLogger(MySerialPortCallback.class);
    private final String TAG = MqttService.class.getName();
    private MyApplication mApplication = MyApplication.getInstance();
    private Thread mThread;
    private static MqttService mInstance;
    private MqttClient mClient ;
    private int tryTime = 30 * 1000;
    private MqttParams mqttParams;


    public static MqttService getInstance() {
        if (mInstance == null) {
            mInstance = new MqttService();
        }
        return mInstance;
    }

    public void start() {
        if (mThread != null) {
            return;
        }
        mThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (!Thread.interrupted()) {
                    try {
                        if (mClient != null && mClient.isConnected()) {
                            mApplication.setMqttStatus(MqttStatus.CONNECTED);
                        }else{
                            requestParams();
                        }

                    } catch (Exception e) {
                        disConnect();
                        mApplication.setMqttStatus(MqttStatus.LOST);
                    } finally {
                        try {
                            Thread.sleep(tryTime);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        Log.d(TAG, "MQTT定时检测:" + mApplication.getMqttStatus());
                    }
                }
            }
        });
        mThread.setDaemon(true);
        mThread.start();
    }


    /**
     * 创建MQTT连接
     *
     * @param mqttParams
     * @throws MqttException
     */
    public void creatConnect(MqttParams mqttParams) throws MqttException {
        String tmpDir = System.getProperty("java.io.tmpdir");
        MqttDefaultFilePersistence dataStore = new MqttDefaultFilePersistence(tmpDir);

        MqttConnectOptions mOptions = new MqttConnectOptions();
        mOptions.setMqttVersion(MqttConnectOptions.MQTT_VERSION_3_1_1);
        mOptions.setCleanSession(true);

        if (mqttParams.getPassword() != null) {
            mOptions.setPassword(mqttParams.getPassword().toCharArray());
        }
        if (mqttParams.getUserName() != null) {
            mOptions.setUserName(mqttParams.getUserName());
        }

        mClient = new MqttClient(mqttParams.getBroker(), mqttParams.getClientId(), dataStore);
        mClient.setCallback(new MqttCallback());
        mClient.connect(mOptions);


        if (mClient.isConnected()) {
            if (ClientConfig.IOT_NEW_VERSION) {
                if (mqttParams.getData().contains("|")) {
                    mClient.subscribe(("/" + mqttParams.getProductKey() + "/" + mqttParams.getmClientId() + "/user/get"), 1);
                    PreferencesUtils.putString(mApplication, "creatConnect", "/" + mqttParams.getProductKey() + "/" + mqttParams.getClientId() + "/user/get");
                } else {
                    mClient.subscribe(("/" + mqttParams.getProductKey() + "/" + mqttParams.getClientId() + "/user/get"), 1);
                    PreferencesUtils.putString(mApplication, "creatConnect", "/" + mqttParams.getProductKey() + "/" + mqttParams.getClientId() + "/user/get");
                }
            } else {
                if (mqttParams.getData().contains("|")) {
                    mClient.subscribe(("/" + mqttParams.getProductKey() + "/" + mqttParams.getmClientId() + "/get"), 1);
                    PreferencesUtils.putString(mApplication, "creatConnect", "/" + mqttParams.getProductKey() + "/" + mqttParams.getClientId() + "/get");
                } else {
                    mClient.subscribe(("/" + mqttParams.getProductKey() + "/" + mqttParams.getClientId() + "/get"), 1);
                    PreferencesUtils.putString(mApplication, "creatConnect", "/" + mqttParams.getProductKey() + "/" + mqttParams.getClientId() + "/get");
                }
            }

            log.debug("连接成功");
        }else{
            log.debug("连接失败");
        }
    }


    public void publish(byte[] bytes, int qos) throws MqttException {
        if (mClient != null && mClient.isConnected()) {
            String topic;
            if (ClientConfig.IOT_NEW_VERSION) {
                if (mqttParams.getData().contains("|")) {
                    topic = "/" + mqttParams.getProductKey() + "/" + mqttParams.getmClientId() + "/user/update";
                } else {
                    topic = "/" + mqttParams.getProductKey() + "/" + mqttParams.getClientId() + "/user/update";
                }
            } else {
                if (mqttParams.getData().contains("|")) {
                    topic = "/" + mqttParams.getProductKey() + "/" + mqttParams.getmClientId() + "/update";
                } else {
                    topic = "/" + mqttParams.getProductKey() + "/" + mqttParams.getClientId() + "/update";
                }
            }
            if (bytes == null || bytes.length < 1) return;
            PreferencesUtils.putString(mApplication, "publish", topic + "\r\n" + ByteUtils.to16Hexs(bytes));
            mClient.publish(topic, bytes, qos, false);
        }
    }

    /**
     * 断开MQTT连接
     *
     * @throws MqttException
     */
    public void disConnect() {
        if (mClient != null) {
            try {
                mClient.disconnect();
            } catch (MqttException e) {
                e.printStackTrace();
            }
            mClient = null;
        }
    }

    public void stop() {
        if (mThread == null) {
            return;
        }
        disConnect();
        mThread.interrupt();
        mThread = null;
    }

    @SuppressLint("MissingPermission")
    public MqttParams requestParams() throws Exception {
        int qrcodeid = PreferencesUtils.getInt(mApplication, "qrcodeid", 1);
        if (qrcodeid > 0) {
            String uuid = PhoneUtil.getIMEI(mApplication);
            String simUUID = "";
            String simMobile = "";

            if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
                try {
                    List<SubscriptionInfo> list = SubscriptionManager.from(MyApplication.getInstance()).getActiveSubscriptionInfoList();
                    for (SubscriptionInfo info : list) {
                        simUUID = info.getIccId();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            } else {
                try {
                    TelephonyManager tm = (TelephonyManager) mApplication.getSystemService(Context.TELEPHONY_SERVICE);
                    if (!StringUtils.isBlank(tm.getSimSerialNumber())) {
                        simUUID = tm.getSimSerialNumber();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }

            Map map = new HashMap<>();
            map.put("uuid", uuid);
            map.put("simUUID", simUUID);
            map.put("simMobile", simMobile);
            map.put("deviceId", qrcodeid);
            String sign = SignUtils.getSign(map);
            Log.i(TAG, "requestParams: " + sign);
            if (StringUtils.isBlank(uuid)) {
                throw new Exception("IMEI读取失败");
            }

            String url = String.format(ClientConfig.HTTP_CLIENT_CON, simUUID, simMobile, uuid, qrcodeid, sign);
            PreferencesUtils.putString(mApplication, "Authentication", url);
            Log.i("mqttstatus", "每次的鑒權地址 " + url);
            log.debug("每次的鑒權地址" + url);
            RequestFuture<JSONObject> future = RequestFuture.newFuture();
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, future, future);
            mApplication.getRequestQueue().add(request);
            JSONObject object = future.get(30, TimeUnit.SECONDS);
            String data = object.optString("data", "");
            int codes = object.optInt("code", 1);

            if (codes == 200){
                mqttParams = new MqttParams(data);
                creatConnect(mqttParams);
                log.debug("鉴权成功:"+data);
            }
        }
        return mqttParams;
    }

}
