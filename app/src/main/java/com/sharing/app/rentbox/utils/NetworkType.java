package com.sharing.app.rentbox.utils;

/**
 * Created by Administrator on 2018-05-21.
 */

public enum NetworkType {
    NONE("无网络"),
    MOBILE("GSM"),
    WIFI("WIFI"),
    OTHER("未知");

    private String name;

    NetworkType(String name) {
        this.name = name;
    }
}
