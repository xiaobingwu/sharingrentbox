
package com.sharing.app.rentbox.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.utils.ConfigUtils;

import java.util.Timer;
import java.util.TimerTask;

public class DefaultConfigService extends Service {

    Timer dRotationEnableTimer;

    @Override
    public void onCreate() {
        super.onCreate();

        //设置轮训充
        dRotationEnableTimer = new Timer();
        TimerTask dRotationEnableTask = new TimerTask() {
            @Override
            public void run() {
                try {
                    if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
                        ConfigUtils.dRotationEnable(0);
                    } else if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
                        ConfigUtils.dRotationEnable(0);
                    }else if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
                        ConfigUtils.dRotationEnable(0);
                    }else if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J)) {
                        ConfigUtils.dRotationEnable(0);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        dRotationEnableTimer.schedule(dRotationEnableTask, 10 * 1000, 600 * 1000);

    }

    @Override
    public void onDestroy() {
        if (dRotationEnableTimer != null) {
            dRotationEnableTimer.cancel();
            dRotationEnableTimer = null;
        }
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
