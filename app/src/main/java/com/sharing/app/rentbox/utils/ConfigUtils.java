package com.sharing.app.rentbox.utils;

import android.util.Log;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.OpenChargeBean;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.bean.config.dAreaConfigBean;
import com.sharing.app.rentbox.bean.config.dHeadConfigBean;
import com.sharing.app.rentbox.bean.config.dRotationReferBean;
import com.sharing.app.rentbox.bean.serialportdata.SerialPortData;
import com.sharing.app.rentbox.serialport.MySerialPortCallback;
import com.sharing.app.rentbox.serialport.MySerialPortCallback2;
import com.sharing.app.rentbox.serialport.SerialPortService;
import com.sharing.app.rentbox.serialport.SerialPortService2;

public class ConfigUtils {

    /**
     * 是否打开电磁阀检测
     *
     * @param i
     */
    public static void dMotorEnable(int i) {

        Log.i("bingbing", "电磁阀检测 ");
        if (i == 1) {
            try {
                //开启电磁阀检测
                int[] on = new int[]{0XA8, 0X00, 0X07, 0X2A, 0X10, 0X01, 0X16};
                SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(on));
                SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                Log.i("bingbing", "打开电磁阀: " + ByteUtils.to16Hexs(ByteUtils.toBytes(on)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            try {
                //关闭电磁阀检测
                int[] off = new int[]{0XA8, 0X00, 0X07, 0X2A, 0X10, 0X00, 0X17};
                SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(off));
                SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                Log.i("bingbing", "关闭电磁阀: " + ByteUtils.to16Hexs(ByteUtils.toBytes(off)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * 是否打开电磁阀检测2
     *
     * @param i
     */
    public static void dMotorEnable2(int i) {

        Log.i("bingbing", "电磁阀检测 ");
        if (i == 1) {
            try {
                //开启电磁阀检测
                int[] on = new int[]{0XA8, 0X00, 0X07, 0X2A, 0X10, 0X01, 0X16};
                SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(on));
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());

                Log.i("bingbing", "打开电磁阀: " + ByteUtils.to16Hexs(ByteUtils.toBytes(on)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            try {
                //关闭电磁阀检测
                int[] off = new int[]{0XA8, 0X00, 0X07, 0X2A, 0X10, 0X00, 0X17};
                SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(off));
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());

                Log.i("bingbing", "关闭电磁阀: " + ByteUtils.to16Hexs(ByteUtils.toBytes(off)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * 设置区域码
     */
    public static void dAreaConfig(String areacode) {
        try {
            String[] a = new String[]{areacode};
            dAreaConfigBean dc = new dAreaConfigBean(ByteUtils.toUnsignedInts(a));
            SerialPortService.getInstance().sendMessage(dc.getBytes());
            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 设置区域码2
     */
    public static void dAreaConfig2(String areacode) {

        try {
            String[] a = new String[]{areacode};
            dAreaConfigBean dc = new dAreaConfigBean(ByteUtils.toUnsignedInts(a));
            SerialPortService2.getInstance().sendMessage(dc.getBytes());
            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 设置头码
     */
    public static void dHeadConfig(String setHead) {
        try {
            String[] a = new String[]{setHead};
            dHeadConfigBean dc = new dHeadConfigBean(ByteUtils.toUnsignedInts(a));
            SerialPortService.getInstance().sendMessage(dc.getBytes());
            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 设置头码2
     */
    public static void dHeadConfig2(String setHead) {
        try {
            String[] a = new String[]{setHead};
            dHeadConfigBean dc = new dHeadConfigBean(ByteUtils.toUnsignedInts(a));
            SerialPortService2.getInstance().sendMessage(dc.getBytes());
            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 设置机芯自检的时间
     */
    public static void dRotationRefer(int[] time) {

        try {
            int[] reverseTime = SerialPortData.reverse(time);
            dRotationReferBean dr = new dRotationReferBean(reverseTime);
            SerialPortService.getInstance().sendMessage(dr.getBytes());
            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
            Log.i("bingbing", "设置机芯自检的时间: " + ByteUtils.to16Hexs(dr.getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 设置机芯自检的时间2
     */
    public static void dRotationRefer2(int[] time) {

        try {
            int[] reverseTime = SerialPortData.reverse(time);
            dRotationReferBean dr = new dRotationReferBean(reverseTime);
            SerialPortService2.getInstance().sendMessage(dr.getBytes());
            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
            Log.i("bingbing", "设置机芯自检的时间: " + ByteUtils.to16Hexs(dr.getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 设置是否开启轮训充
     */
    public static void dRotationEnable(int isopen) {
        if (isopen == 1) {
//            if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J)) {

            if (MyApplication.getInstance().getReceiveUploadAll().getIo0() != null) {
                try {
                    String getbit = MyApplication.getInstance().getReceiveUploadAll().getbit();
                    int i = Integer.valueOf(getbit, 2);
                    int[] mcuInt = SerialPortData.getMcuInt(i, 4);
                    int[] reverse = SerialPortData.reverse(mcuInt);
                    OpenChargeBean chargeBean = new OpenChargeBean(0X1E, 0X10, 0X01, reverse);

                    SerialPortService.getInstance().sendMessage(chargeBean.getBytes());
                    SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                    Log.i("bingbing", i + "======" + getbit + ByteUtils.to16Hexs(chargeBean.getBytes()));

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }


            if (MyApplication.getInstance().getReceiveUploadAll().getIo1() != null) {
                try {
                    String getbit2 = MyApplication.getInstance().getReceiveUploadAll().getbit2();
                    int i = Integer.valueOf(getbit2, 2);
                    int[] mcuInt = SerialPortData.getMcuInt(i, 4);
                    int[] reverse = SerialPortData.reverse(mcuInt);
                    OpenChargeBean chargeBean = new OpenChargeBean(0X1E, 0X10, 0X01, reverse);

                    SerialPortService2.getInstance().sendMessage(chargeBean.getBytes());
                    SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                    Log.i("bingbing", i + "======" + getbit2 + ByteUtils.to16Hexs(chargeBean.getBytes()));

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else {

            if (MyApplication.getInstance().getReceiveUploadAll().getIo0() != null) {
                try {
                    int[] data = new int[]{0XA8, 0X00, 0X0B, 0X1E, 0X10, 0X00, 0X00, 0X00, 0X00, 0X00, 0X1F};
                    byte[] bytes = ByteUtils.toBytes(data);
                    SerialPortService.getInstance().sendMessage(bytes);
                    SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (MyApplication.getInstance().getReceiveUploadAll().getIo1() != null) {
                try {
                    if (MyApplication.getInstance().getReceiveUploadAll().getIo1() != null) {
                        int[] data = new int[]{0XA8, 0X00, 0X0B, 0X1E, 0X10, 0X00, 0X00, 0X00, 0X00, 0X00, 0X1F};
                        byte[] bytes = ByteUtils.toBytes(data);
                        SerialPortService2.getInstance().sendMessage(bytes);
                        SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }


    public static void CloseChange() {
        if (MyApplication.getInstance().getReceiveUploadAll().getIo0() != null) {
            try {
                int[] data = new int[]{0XA8, 0X00, 0X0B, 0X1E, 0X10, 0X00, 0X00, 0X00, 0X00, 0X00, 0X1F};
                byte[] bytes = ByteUtils.toBytes(data);
                SerialPortService.getInstance().sendMessage(bytes);
                SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (MyApplication.getInstance().getReceiveUploadAll().getIo1() != null) {
            try {
                if (MyApplication.getInstance().getReceiveUploadAll().getIo1() != null) {
                    int[] data = new int[]{0XA8, 0X00, 0X0B, 0X1E, 0X10, 0X00, 0X00, 0X00, 0X00, 0X00, 0X1F};
                    byte[] bytes = ByteUtils.toBytes(data);
                    SerialPortService2.getInstance().sendMessage(bytes);
                    SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


}
