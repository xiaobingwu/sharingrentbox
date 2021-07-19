package com.sharing.app.rentbox.client;

import android.util.Log;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.APN;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class ClientConfig {
    private static final String TAG = "ClientConfig";

    //切换客户端
    public static final ClientType CLIENT_TYPE = ClientType.DUDU_RELEASE;
    public static String HTTP_CLIENT_CON;
    public static String HTTP_ORDER_RETURN;
    public static Boolean IOT_NEW_VERSION;
    public static Boolean IOT_NEW_LOG;
    public static String HTTP_CLIENT_ADVERT;
    public static String HTTP_CLIENT_REPORT;
    public static String HTTP_CLIENT_LOG;
    public static String HTTP_CLIENT_CONFIG;
    public static Boolean HTTP_CLIENT_MINUTE;
    public static final List<APN> APNLIST = new ArrayList<>();

    static {
        String httpClientCon = "";
        String httpOrderReturn = "";
        String httpClientAdvert = "";
        String httpClientReport = "";
        String httpClientLog = "";
        String httpClientConfig = "";
        Boolean httpClientMinute = false;
        Boolean iotNewVersion = false;
        Boolean iotNewLog = false;

        try {
            Log.d(TAG, "客户配置初始化：" + CLIENT_TYPE.toString());
            Properties prop = new Properties();
            InputStream inputStream = MyApplication.getInstance().getApplicationContext().getAssets().open("client/" + CLIENT_TYPE.getFileName());
            prop.load(inputStream);
            Iterator<String> it = prop.stringPropertyNames().iterator();
            Map<String, String> propertys = new HashMap<>();
            List<String> apns = new ArrayList<>();
            while (it.hasNext()) {
                String key = it.next();
                switch (key) {
                    case "http.client.con":
                        httpClientCon = prop.getProperty(key);
                        break;
                    case "http.order.return":
                        httpOrderReturn = prop.getProperty(key);
                        break;
                    case "iot.new.version":
                        iotNewVersion = Boolean.valueOf(prop.getProperty(key));
                        break;
                    case "iot.new.log":
                        iotNewLog = Boolean.valueOf(prop.getProperty(key));
                        break;
                    case "http.client.advert":
                        httpClientAdvert = prop.getProperty(key);
                        break;
                    case "http.client.report":
                        httpClientReport = prop.getProperty(key);
                        break;
                    case "apn.cmnet":
                        propertys.put(key, prop.getProperty(key));
                        if (key.indexOf("apn.") == 0) {
                            apns.add(key);
                        }
                        for (String item : apns) {
                            String[] values = propertys.get(item).split("\\|");
                            APN apn = new APN();
                            apn.setName(values[0]);
                            apn.setApn(values[1]);
                            APNLIST.add(apn);
                        }
                        break;
                    case "http.client.log":
                        httpClientLog = prop.getProperty(key);
                        break;
                    case "iot.new.minute":
                        httpClientLog = prop.getProperty(key);
                        break;
                    case "http.client.config":
                        httpClientConfig = prop.getProperty(key);
                        break;
                }
            }

            inputStream.close();
        } catch (IOException e) {
            Log.d(TAG, "客户初始化失败", e);
        }

        HTTP_CLIENT_CON = httpClientCon;
        HTTP_ORDER_RETURN = httpOrderReturn;
        IOT_NEW_VERSION = iotNewVersion;
        IOT_NEW_LOG = iotNewLog;
        HTTP_CLIENT_ADVERT = httpClientAdvert;
        HTTP_CLIENT_REPORT = httpClientReport;
        HTTP_CLIENT_LOG = httpClientLog;
        HTTP_CLIENT_MINUTE = httpClientMinute;
        HTTP_CLIENT_CONFIG = httpClientConfig;
    }
}
