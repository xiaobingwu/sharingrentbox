package com.sharing.app.rentbox.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;
import android.util.Log;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.ResetMachine;
import com.sharing.app.rentbox.bean.serialportdata.Panel;
import com.sharing.app.rentbox.serialport.MySerialPortCallback;
import com.sharing.app.rentbox.serialport.SerialPortService;
import com.sharing.app.rentbox.utils.TimeUtils;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class RebootService extends Service {

    Timer rebootTimer;

    @Override
    public void onCreate() {
        super.onCreate();

        //设置每天凌晨5点重启
        rebootTimer = new Timer();
        TimerTask rebootTask = new TimerTask() {
            @Override
            public void run() {
                boolean currentInTimeScope = TimeUtils.isCurrentInTimeScope(5, 0, 5, 59);
                if (currentInTimeScope) {
                    try {
                        if (MyApplication.getInstance().getReceiveUploadAll().getIo0().getPanels() != null) {
                            List<Panel> panels = MyApplication.getInstance().getReceiveUploadAll().getIo0().getPanels();
                            for (Panel panel : panels) {
                                int address = panel.getAddress();
                                if (address != 0) {
                                    ResetMachine resetMachine = new ResetMachine(address);
                                    SerialPortService.getInstance().sendMessage(resetMachine.getBytes());
                                    SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    try {
                        if (MyApplication.getInstance().getReceiveUploadAll().getIo1().getPanels() != null) {
                            List<Panel> panels = MyApplication.getInstance().getReceiveUploadAll().getIo1().getPanels();
                            for (Panel panel : panels) {
                                int address = panel.getAddress();
                                if (address != 0) {
                                    ResetMachine resetMachine = new ResetMachine(address);
                                    SerialPortService.getInstance().sendMessage(resetMachine.getBytes());
                                    SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    //重启
                    Intent intent = new Intent(Intent.ACTION_REBOOT);
                    intent.putExtra("nowait", 1);
                    intent.putExtra("interval", 1);
                    intent.putExtra("window", 0);
                    sendBroadcast(intent);
                }
            }
        };
        rebootTimer.schedule(rebootTask, 1800 * 1000, 1800 * 1000);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void onDestroy() {
        if (rebootTimer != null) {
            rebootTimer.cancel();
            rebootTimer.purge();
            rebootTimer = null;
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

