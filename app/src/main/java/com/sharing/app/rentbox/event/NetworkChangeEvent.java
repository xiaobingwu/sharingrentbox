package com.sharing.app.rentbox.event;

import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.telephony.SignalStrength;

import com.sharing.app.rentbox.utils.NetworkType;

/**
 * Created by Administrator on 2018-05-21.
 */

public class NetworkChangeEvent {

    NetworkType networkType = NetworkType.NONE;

    NetworkInfo networkInfo;

    WifiInfo wifiInfo;

    SignalStrength signalStrength;

    private int level;

    private String name;

    public NetworkType getNetworkType() {
        return networkType;
    }

    public void setNetworkType(NetworkType networkType) {
        this.networkType = networkType;
    }

    public NetworkInfo getNetworkInfo() {
        return networkInfo;
    }

    public void setNetworkInfo(NetworkInfo networkInfo) {
        this.networkInfo = networkInfo;
    }

    public WifiInfo getWifiInfo() {
        return wifiInfo;
    }

    public void setWifiInfo(WifiInfo wifiInfo) {
        this.wifiInfo = wifiInfo;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public SignalStrength getSignalStrength() {
        return signalStrength;
    }

    public void setSignalStrength(SignalStrength signalStrength) {
        this.signalStrength = signalStrength;
    }
}
