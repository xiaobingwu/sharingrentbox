package com.sharing.app.rentbox.utils;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.Platform;

import java.io.IOException;

public class ResetUtils {

    //复位MCU
    public static void reset() {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                String ioName = "";
                if (MyApplication.getInstance().getPlatform().equals(Platform.MTK6373)){
                    ioName = "/sys/devices/power_bank/power_bank_mcu_rst";
                }

                if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J)){
                    ioName = "/sys/devices/soc.0/power_bank.33/power_bank_mcu_rst";
                }

                try {
                    IOService.writeValue(ioName, true);
                    Thread.sleep(100);
                    IOService.writeValue(ioName, false);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        thread.start();
    }
}
