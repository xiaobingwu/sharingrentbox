package com.sharing.app.rentbox.utils;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.bean.TimeBean;
import com.sharing.app.rentbox.bean.serialportdata.SerialPortData;
import com.sharing.app.rentbox.serialport.MySerialPortCallback;
import com.sharing.app.rentbox.serialport.MySerialPortCallback2;
import com.sharing.app.rentbox.serialport.SerialPortService;
import com.sharing.app.rentbox.serialport.SerialPortService2;
import com.sharing.app.rentbox.serialport.SerialPortVerifyException;
import com.sharing.app.rentbox.serialport.SerialPortVerifyException2;

import java.io.IOException;

public class SerialportUtils {
    public static void Timing() {
        try {
            int[] data = new int[]{0XA8, 0X00, 0X06, 0X11, 0X10, 0X31};
            byte[] bytes = ByteUtils.toBytes(data);
            SerialPortService.getInstance().sendMessage(bytes);
        } catch (Exception e) {
            e.printStackTrace();
        }


//        try {
//            long l = System.currentTimeMillis() / 1000;
//            int[] mcuInt = SerialPortData.getMcuInt((int) l, 4);
//            int[] reverse = SerialPortData.reverse(mcuInt);
//            TimeBean timeBean = new TimeBean(reverse);
//            SerialPortService.getInstance().sendMessage(timeBean.getBytes());
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }


    public static void Timing2() {
        try {
            int[] data = new int[]{0XA8, 0X00, 0X06, 0X11, 0X10, 0X31};
            byte[] bytes = ByteUtils.toBytes(data);
            SerialPortService2.getInstance().sendMessage(bytes);
        } catch (Exception e) {
            e.printStackTrace();
        }


        /*try {
            long l = System.currentTimeMillis() / 1000;
            int[] mcuInt = SerialPortData.getMcuInt((int) l, 4);
            int[] reverse = SerialPortData.reverse(mcuInt);
            TimeBean timeBean = new TimeBean(reverse);
            SerialPortService2.getInstance().sendMessage(timeBean.getBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }*/


    }

    public static void startSerialport() {

        try {
            SerialPortService.getInstance().start();
            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
        } catch (Exception e) {
            e.printStackTrace();
        }


        if ((MyApplication.getInstance().getPlatform() != null && MyApplication.getInstance().getPlatform().equals(Platform.IOT3288))) {
            try {
                SerialPortService2.getInstance().start();
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ((MyApplication.getInstance().getPlatform() != null && MyApplication.getInstance().getPlatform().equals(Platform.SC20J))) {
            try {
                SerialPortService2.getInstance().start();
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ((MyApplication.getInstance().getPlatform() != null && MyApplication.getInstance().getPlatform().equals(Platform.A40))) {
            try {
                SerialPortService2.getInstance().start();
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ((MyApplication.getInstance().getPlatform() != null && MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK))) {
            try {
                SerialPortService2.getInstance().start();
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}