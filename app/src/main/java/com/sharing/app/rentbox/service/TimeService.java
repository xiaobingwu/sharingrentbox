package com.sharing.app.rentbox.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;
import android.util.Log;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.utils.SerialportUtils;

import java.util.Timer;
import java.util.TimerTask;

public class TimeService extends Service {
    Timer fristSerialportTime;
    Timer twoSerialportTime;
    Timer threeSerialportTime;

    @Override
    public void onCreate() {
        super.onCreate();

        //第一個串口延迟1S，1分钟发送心跳包
        fristSerialportTime = new Timer();
        TimerTask fristSerialportTask = new TimerTask() {
            @Override
            public void run() {
                SerialportUtils.Timing();
            }
        };
        fristSerialportTime.schedule(fristSerialportTask, 20 * 1000, 30 * 1000);


        //第二個串口延迟1S，1分钟发送心跳包
        if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
            twoSerialportTime = new Timer();
            TimerTask twoSerialportTask = new TimerTask() {
                @Override
                public void run() {
                    SerialportUtils.Timing2();
                }
            };
            twoSerialportTime.schedule(twoSerialportTask, 18 * 1000, 30 * 1000);
        }

        //第二個串口延迟1S，1分钟发送心跳包
        if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J)) {
            threeSerialportTime = new Timer();
            TimerTask threeSerialportTask = new TimerTask() {
                @Override
                public void run() {
                    SerialportUtils.Timing2();
                }
            };
            threeSerialportTime.schedule(threeSerialportTask, 20 * 1000, 30 * 1000);
        }

        //第二個串口延迟1S，1分钟发送心跳包
        if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
            threeSerialportTime = new Timer();
            TimerTask threeSerialportTask = new TimerTask() {
                @Override
                public void run() {
                    SerialportUtils.Timing2();
                }
            };
            threeSerialportTime.schedule(threeSerialportTask, 20 * 1000, 30 * 1000);
        }

        //第二個串口延迟1S，1分钟发送心跳包
        if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
            threeSerialportTime = new Timer();
            TimerTask threeSerialportTask = new TimerTask() {
                @Override
                public void run() {
                    SerialportUtils.Timing2();
                }
            };
            threeSerialportTime.schedule(threeSerialportTask, 20 * 1000, 30 * 1000);
        }

        Log.i("service", "TimeService2");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void onDestroy() {
        if (fristSerialportTime != null) {
            fristSerialportTime.cancel();
            fristSerialportTime.purge();
            fristSerialportTime = null;
        }

        if (twoSerialportTime != null) {
            twoSerialportTime.cancel();
            twoSerialportTime.purge();
            twoSerialportTime = null;
        }

        if (threeSerialportTime != null) {
            threeSerialportTime.cancel();
            threeSerialportTime.purge();
            threeSerialportTime = null;
        }

        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        return true;
    }

    @Override
    public void onRebind(Intent intent) {
        super.onRebind(intent);
    }

}

