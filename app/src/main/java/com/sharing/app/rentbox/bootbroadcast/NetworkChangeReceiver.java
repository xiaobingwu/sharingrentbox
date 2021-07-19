package com.sharing.app.rentbox.bootbroadcast;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.support.annotation.RequiresApi;
import android.telephony.SignalStrength;
import android.util.Log;

import com.sharing.app.rentbox.event.NetworkChangeEvent;
import com.sharing.app.rentbox.utils.JsonUtil;
import com.sharing.app.rentbox.utils.NetworkType;

import org.apache.commons.lang3.StringUtils;
import org.greenrobot.eventbus.EventBus;

/**
 * Created by Administrator on 2018-05-21.
 */

public class NetworkChangeReceiver extends BroadcastReceiver {
    public static final String TAG = NetworkChangeReceiver.class.getName();

    ConnectivityManager connMgr;
    WifiManager wifiManager;


    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onReceive(Context context, Intent intent) {
        NetworkChangeEvent event = new NetworkChangeEvent();

        if(connMgr ==null){
            connMgr = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        }
        if(wifiManager == null){
            wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        }


        NetworkInfo networkInfo = connMgr.getActiveNetworkInfo();
        event.setNetworkInfo(networkInfo);

        if(networkInfo != null && networkInfo.isConnected()){
            if(networkInfo.getType() == ConnectivityManager.TYPE_WIFI){
                WifiInfo wifiInfo = wifiManager.getConnectionInfo();
                if(wifiInfo.getSSID() != null){
                    event.setNetworkType(NetworkType.WIFI);
                    event.setName(wifiInfo.getSSID());
                    event.setLevel(WifiManager.calculateSignalLevel(wifiInfo                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  .getRssi(), 5));
                    event.setWifiInfo(wifiInfo);  //WIFI信号
                }
            }
            else if(networkInfo.getType() == ConnectivityManager.TYPE_MOBILE){
                event.setNetworkType(NetworkType.MOBILE);
                event.setName("信号");

                SignalStrength signalStrength = intent.getParcelableExtra("signalStrength");

                if(signalStrength != null){
                    String imsi = intent.getStringExtra("imsi");
                    event.setLevel(signalStrength.getLevel());
                    event.setName(getImsiName(imsi));
                    event.setSignalStrength(signalStrength);
                }
            }
            else{
                event.setNetworkType(NetworkType.OTHER);
                event.setName(networkInfo.getTypeName());
            }
        }
       ;
        EventBus.getDefault().post(event);
//        Log.i(TAG, intent.getAction());
        Log.i(TAG, JsonUtil.toJson(event));
    }

    public String getImsiName(String imsi) {
        if(StringUtils.isBlank(imsi)){
            return "";
        }

        String imsiName = "其他运营商";

        if (imsi.startsWith("46000") || imsi.startsWith("46002") || imsi.startsWith("46004")) {
            imsiName = "移动";
        } else if (imsi.startsWith("46001")) {
            imsiName = "联通";
        } else if (imsi.startsWith("46003")) {
            imsiName = "电信";
        }

        return imsiName;
    }


}
