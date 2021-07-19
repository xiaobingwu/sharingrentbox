package com.sharing.app.rentbox.mqtt;

import org.apache.commons.lang3.StringUtils;

/**
 * Created by Administrator on 2017-dudu-26.
 */

public class MqttParams {
    private String host;
    private String broker;
    private int port;
    private String userName;
    private String password;
    private String clientId;
    private String productKey;
    private String data;
    private String mClientId;


    public MqttParams(String data) {

        if (data.contains("|")){
            /*{"code":"200","type":"0","" +
                    "data":
                "864977040116331|securemode=3,signmethod=hmacsha1,timestamp=1607499820254|" +
                        ",a1Ztp03RX85" +
                        ",a1Ztp03RX85.iot-as-mqtt.cn-shanghai.aliyuncs.com" +
                        ",1883" +
                        ",864977040116331&a1Ztp03RX85" +
                        ",87713DF392AC9C6B8798F16AA9A0FFB98595CB32" +
                        ",0"}*/

            String str1=data.substring(0, data.lastIndexOf("|"))+"|";
            String substring = data.substring(data.lastIndexOf("|") + 2, data.length());
            String[] params = StringUtils.split(substring, ',');
            this.data = data;
            this.clientId = str1;
            mClientId = str1.substring(0, str1.indexOf("|"));
            this.productKey = params[0];
            this.host = params[1];
            this.port = Integer.valueOf(params[2]);
            this.userName = params[3];
            this.password = params[4];
            this.broker = "tcp://" + this.host;

        }else{
            String[] params = StringUtils.split(data, ',');
            this.data = data;
            this.clientId = params[0];
            this.productKey = params[1];
            this.host = params[2];
            this.port = Integer.valueOf(params[3]);
            this.userName = params[4];
            this.password = params[5];
            this.broker = "tcp://" + this.host;
        }
    }

    public String getBroker() {
        return broker;
    }

    public int getPort() {
        return port;
    }

    public String getUserName() {
        return userName;
    }

    public String getPassword() {
        return password;
    }


    public String getClientId() {
        return clientId;
    }

    public String getProductKey() {
        return productKey;
    }

    public String getData() {
        return data;
    }

    public String getmClientId() {
        return mClientId;
    }
}
