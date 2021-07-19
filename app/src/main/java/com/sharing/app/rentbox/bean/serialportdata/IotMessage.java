package com.sharing.app.rentbox.bean.serialportdata;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.serialport.MySerialPortCallback;
import com.sharing.app.rentbox.serialport.MySerialPortCallback2;
import com.sharing.app.rentbox.serialport.SerialPortService;
import com.sharing.app.rentbox.serialport.SerialPortService2;
import com.sharing.app.rentbox.serialport.SerialPortVerifyException;
import com.sharing.app.rentbox.serialport.SerialPortVerifyException2;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.PreferencesUtils;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.log4j.Logger;

import java.io.IOException;

public class IotMessage {
    public static void popups(int index, int io) {
        Logger log = Logger.getLogger(IotMessage.class);

        int address = 0;
//        if (index > 0 && index <= 5) {
//            address = 0x10;
//        }
//
//        if (index > 5 && index <= 10) {
//            address = 0x20;
//        }
//
//        if (index > 10 && index <= 15) {
//            address = 0x30;
//        }
//
//        if (index > 15 && index <= 20) {
//            address = 0x40;
//        }
//        if (index > 20 && index <= 25) {
//            address = 0x50;
//        }

        if (index > 0 && index <= 6) {
            address = 0x10;
        }

        if (index > 6 && index <= 12) {
            address = 0x20;
        }

        if (index > 12 && index <= 18) {
            address = 0x30;
        }

        if (index > 18 && index <= 24) {

            address = 0x40;
        }
        if (index > 24 && index <= 30) {
            address = 0x50;
        }

        int hole = PreferencesUtils.getInt(MyApplication.getInstance(), "hole");
        if (hole == 8) {
            if (io == 0) {
                try {
                    int[] Data = new int[]{address, index};
                    int[] ints = ArrayUtils.addAll(Data);
                    SerialPortData sendData = new SerialPortData(0x20, ints);
                    SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                    SerialPortService.getInstance().sendMessage(sendData.getBytes());
                    log.debug("孔位弹出:" + ByteUtils.to16Hexs(sendData.getBytes()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (io == 1) {
                try {
                    int[] Data = new int[]{address, index};
                    int[] ints = ArrayUtils.addAll(Data);
                    SerialPortData sendData = new SerialPortData(0x20, ints);
                    SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                    SerialPortService2.getInstance().sendMessage(sendData.getBytes());
                    log.debug("孔位弹出:" + ByteUtils.to16Hexs(sendData.getBytes()));
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        } else {
            if (io == 0) {
                try {
                    int[] Data = new int[]{address, index};
                    int[] ints = ArrayUtils.addAll(Data);
                    SerialPortData sendData = new SerialPortData(0x20, ints);
                    SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                    SerialPortService.getInstance().sendMessage(sendData.getBytes());
                    log.debug("孔位弹出:" + ByteUtils.to16Hexs(sendData.getBytes()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (io == 1) {
                try {
                    int[] Data = new int[]{address, index};
                    int[] ints = ArrayUtils.addAll(Data);
                    SerialPortData sendData = new SerialPortData(0x20, ints);
                    SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                    SerialPortService2.getInstance().sendMessage(sendData.getBytes());
                    log.debug("孔位弹出:" + ByteUtils.to16Hexs(sendData.getBytes()));
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        }
//
//
//
//
//            if (io == 0) {
//                try {
//                    int[] Data = new int[]{address, index};
//                    int[] ints = ArrayUtils.addAll(Data);
//                    SerialPortData sendData = new SerialPortData(0x20, ints);
//                    SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
//                    SerialPortService.getInstance().sendMessage(sendData.getBytes());
//                } catch (IOException e) {
//                    e.printStackTrace();
//                } catch (SerialPortVerifyException e) {
//                    e.printStackTrace();
//                }
//            } else if (io == 1) {
//                try {
//                    int[] Data = new int[]{address, index};
//                    int[] ints = ArrayUtils.addAll(Data);
//                    SerialPortData sendData = new SerialPortData(0x20, ints);
//                    SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
//                    SerialPortService2.getInstance().sendMessage(sendData.getBytes());
//                } catch (IOException e) {
//                    e.printStackTrace();
//                } catch (SerialPortVerifyException2 serialPortVerifyException2) {
//                    serialPortVerifyException2.printStackTrace();
//                }
//
//            }

    }
}
