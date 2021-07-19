package com.sharing.app.rentbox;

import android.app.Application;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Environment;
import android.util.DisplayMetrics;
import android.util.Log;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.sharing.app.rentbox.bean.OpenChargeBean;
import com.sharing.app.rentbox.bean.config.ConfigBean;
import com.sharing.app.rentbox.bean.log.BankLogBean;
import com.sharing.app.rentbox.event.BankLogEvent;
import com.sharing.app.rentbox.event.ShowDialogEvent;
import com.sharing.app.rentbox.update.bean.DataBean;
import com.sharing.app.rentbox.update.bean.DataBean2;
import com.sharing.app.rentbox.update.utils.UpdateUtils;
import com.sharing.app.rentbox.activity.DataActivity;
import com.sharing.app.rentbox.bean.APN;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.bean.serialportdata.IotMessage;
import com.sharing.app.rentbox.bean.serialportdata.SerialPortData;
import com.sharing.app.rentbox.bean.serialportdata.Store;
import com.sharing.app.rentbox.bean.snpower.SNPowerSendData;
import com.sharing.app.rentbox.client.ClientConfig;
import com.sharing.app.rentbox.event.AdverUpdataEvent;
import com.sharing.app.rentbox.event.HttpUpdataEvent;
import com.sharing.app.rentbox.event.MqttMessageArrivedEvent;
import com.sharing.app.rentbox.event.MqttStatusEvent2;
import com.sharing.app.rentbox.bean.serialportdata.ReceiveUploadAll;
import com.sharing.app.rentbox.mqtt.MqttService;
import com.sharing.app.rentbox.mqtt.MqttStatus;
import com.sharing.app.rentbox.serialport.MySerialPortCallback;
import com.sharing.app.rentbox.serialport.MySerialPortCallback2;
import com.sharing.app.rentbox.serialport.SerialPortService;
import com.sharing.app.rentbox.serialport.SerialPortService2;
import com.sharing.app.rentbox.serialport.SerialPortVerifyException;
import com.sharing.app.rentbox.serialport.SerialPortVerifyException2;
import com.sharing.app.rentbox.utils.ApnUtils;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.ConfigUtils;
import com.sharing.app.rentbox.utils.IOService;
import com.sharing.app.rentbox.utils.LayerUtil;
import com.sharing.app.rentbox.utils.LogUtils;
import com.sharing.app.rentbox.utils.PhoneUtil;
import com.sharing.app.rentbox.utils.ResetUtils;
import com.sharing.app.rentbox.utils.VersionCodeUtils;
import com.sharing.app.rentbox.utils.ZipUtils;
import com.tencent.bugly.crashreport.CrashReport;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.RandomUtils;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import de.mindpipe.android.logging.log4j.LogConfigurator;

import static com.tencent.bugly.crashreport.crash.c.a;


public class MyApplication extends Application {

    public final static String TAG = MyApplication.class.getName();
    private static MyApplication instance;

    public static MyApplication getInstance() {
        return instance;
    }

    public ReceiveUploadAll receiveUploadAll = new ReceiveUploadAll();
    private Platform platform;
    private MqttStatus mqttStatus;
    private APN apn = new APN();
    private RequestQueue requestQueue;
    private long time;
    private DataBean dataBean;
    private DataBean2 dataBean2;
    private boolean isUpdate = false;
    private int updateIndex = 0;
    private int updateIndex2 = 0;
    Logger log;
    private boolean isShowing = false;

    private ConfigBean configBean;


    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        EventBus.getDefault().register(this);

        CrashReport.initCrashReport(getApplicationContext(), "97a53c00c0", true);


        LogUtils.newDirectory(Environment.getExternalStorageDirectory().getAbsolutePath(), "AndroidZip");
        LogUtils.newDirectory(Environment.getExternalStorageDirectory().getAbsolutePath(), "AndroidLog");

        try {
            String imei = PhoneUtil.getIMEI(getInstance());
            initBugly(imei);
        } catch (Exception e) {
            e.printStackTrace();
        }

        String manufacturer = Build.MANUFACTURER.toLowerCase();
        Log.i("manufacturer", "onCreate: " + manufacturer);
        switch (manufacturer) {
            case "alps":
                platform = Platform.MTK6373;
                break;
            case "quectel":
                platform = Platform.SC20J;
                break;
            case "rockchip":
                platform = Platform.IOT3288;
                break;
            case "allwinner":
                platform = Platform.A40;
                break;
            case "newalps":
                platform = Platform.NEWMTK;
                break;
            case "unknown":
                platform = Platform.SC20J;
                break;

        }

        //开启MQTT
        MqttService.getInstance().start();

        try {
            configLog();
            log = Logger.getLogger(MyApplication.class);
            log.debug("开始收集日志...");
        } catch (Exception e) {
            e.printStackTrace();
        }


        hookWebView();

        try {
            String language = LogUtils.readLanguage();
            Log.i("language", "onCreate: " + language);
            if (language.contains("_language/th")) {
                Resources res = getResources();
                DisplayMetrics dm = res.getDisplayMetrics();
                Configuration conf = res.getConfiguration();
                conf.setLocale(new Locale("th", "TH"));
                res.updateConfiguration(conf, dm);
            } else if (language.contains("_language/en")) {
                Resources res2 = getResources();
                DisplayMetrics dm2 = res2.getDisplayMetrics();
                Configuration conf2 = res2.getConfiguration();
                conf2.setLocale(new Locale("en", "US"));
                res2.updateConfiguration(conf2, dm2);
            } else if (language.contains("_language/zh-CN")) {
                Resources res3 = getResources();
                DisplayMetrics dm3 = res3.getDisplayMetrics();
                Configuration conf3 = res3.getConfiguration();
                conf3.setLocale(new Locale("zh", "ZH"));
                res3.updateConfiguration(conf3, dm3);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    public APN getApn() {
        return apn;
    }

    public void setApn(APN apn) {
        this.apn = apn;
    }


    @Override
    public void onTerminate() {
        super.onTerminate();
        MqttService.getInstance().stop();
        EventBus.getDefault().unregister(this);
    }


    //各种的串口名字类
    public Platform getPlatform() {
        return platform;
    }


    //mqtt的状态
    public MqttStatus getMqttStatus() {
        return mqttStatus;
    }

    public void setMqttStatus(MqttStatus mqttStatus) {
        this.mqttStatus = mqttStatus;
        EventBus.getDefault().postSticky(new MqttStatusEvent2(mqttStatus));
    }


    public RequestQueue getRequestQueue() {
        if (requestQueue == null) {
            requestQueue = Volley.newRequestQueue(getApplicationContext());
        }
        return requestQueue;
    }


    public ReceiveUploadAll getReceiveUploadAll() {
        return receiveUploadAll;
    }


    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public DataBean getDataBean() {
        return dataBean;
    }

    public void setDataBean(DataBean dataBean) {
        this.dataBean = dataBean;
    }


    public DataBean2 getDataBean2() {
        return dataBean2;
    }

    public void setDataBean2(DataBean2 dataBean2) {
        this.dataBean2 = dataBean2;
    }

    public boolean getIsUpdate() {
        return isUpdate;
    }

    public void setIsUpdate(boolean update) {
        isUpdate = update;
    }


    public int getUpdateIndex() {
        return updateIndex;
    }

    public void setUpdateIndex(int updateIndex) {
        this.updateIndex = updateIndex;
    }

    public int getUpdateIndex2() {
        return updateIndex2;
    }

    public void setUpdateIndex2(int updateIndex2) {
        this.updateIndex2 = updateIndex2;
    }

    public ConfigBean getConfigBean() {
        return configBean;
    }

    public void setConfigBean(ConfigBean configBean) {
        this.configBean = configBean;
    }

    public boolean isShowing() {
        return isShowing;
    }

    public void setShowing(boolean showing) {
        isShowing = showing;
    }

    //订阅激活消息
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEventBackground(MqttMessageArrivedEvent event) throws JSONException, IOException, SerialPortVerifyException, MqttException, SerialPortVerifyException2 {
        String json = event.getData();
        JSONObject jsonObject = new JSONObject(json);
        String string = jsonObject.toString();
        String cmd = jsonObject.getString("cmd");
        Log.i("bingbing", "接受mqtt消息" + json);
        log.debug("MQTT指令" + cmd);

        if (cmd.equals("popup")) {
            try {
                log.debug("MQTT上报所有的数据:" + ByteUtils.to16Hexs(getReceiveUploadAll().getAllData()));
            } catch (Exception e) {
                e.printStackTrace();
            }

            //孔位弹出
            int index = jsonObject.optInt("data", 1);
            int io = jsonObject.optInt("io", 1);
            IotMessage.popups(index, io);
            Log.i("bingbing", "孔位弹出" + json);

            if (io == 0) {
                BankLogBean bankLogBean = new BankLogBean("转接板1发送" + index + "号孔位弹出");
                EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
            } else if (io == 1) {
                BankLogBean bankLogBean = new BankLogBean("转接板2发送" + index + "号孔位弹出");
                EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
            }


        } else if (cmd.equals("open_main")) {

            //打开主程序
            Intent intent = getPackageManager().getLaunchIntentForPackage("com.sharing.app.main");
            startActivity(intent);
            if (!ClientConfig.IOT_NEW_LOG) {
                LayerUtil.showToast(string);
            }

        } else if (cmd.equals("check")) {

            Log.i("bingbing", "收到check命令");
            //上报5个最高电量
            SerialPortData checkDatas = getReceiveUploadAll().getCheckDatas();
            String hexs = ByteUtils.to16Hexs(checkDatas.getBytes());
            Log.i("bingbing", "上报5个高电量MQTT数据: " + hexs);
            MqttService.getInstance().publish(checkDatas.getBytes(), 1);

            BankLogBean bankLogBean = new BankLogBean("安卓上报5个最高电量的充电宝");
            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));

            log.debug("MQTT上报5个高电量数据:" + ByteUtils.to16Hexs(checkDatas.getBytes()));

        } else if (cmd.equals("check_all")) {

            // 上报所有的数据
            MqttService.getInstance().publish(getReceiveUploadAll().getAllData(), 1);
            Log.i("bingbing", "上报5个全部数据: " + ByteUtils.to16Hexs(getReceiveUploadAll().getAllData()));

            BankLogBean bankLogBean = new BankLogBean("安卓上报所有充电宝");
            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
            log.debug("MQTT上报所有的数据:" + ByteUtils.to16Hexs(getReceiveUploadAll().getAllData()));
        } else if (cmd.equals("popup_sn")) {

            try {
                log.debug("MQTT上报所有的数据:" + ByteUtils.to16Hexs(getReceiveUploadAll().getAllData()));
            } catch (Exception e) {
                e.printStackTrace();
            }


            //SN号弹出
            int data = jsonObject.optInt("data", 1);
            if (MyApplication.getInstance().getReceiveUploadAll().getIo0() != null) {
                for (Store store : MyApplication.getInstance().getReceiveUploadAll().getIo0().getStores()) {
                    if (SerialPortData.getJavaInt(store.getSn()) == data) {
                        int[] mcuInt = SerialPortData.getMcuInt(data, 4);
                        int[] ints = ArrayUtils.addAll(new int[]{0x10}, mcuInt);
                        SNPowerSendData sendData = new SNPowerSendData(0x30, ints);
                        SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                        SerialPortService.getInstance().sendMessage(sendData.getBytes());
                        log.debug("SN号弹出:" + ByteUtils.to16Hexs(sendData.getBytes()));
                    }
                }


                BankLogBean bankLogBean = new BankLogBean("服务器弹出转接板1的充电宝:" + data);
                EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
            }

            if (MyApplication.getInstance().getReceiveUploadAll().getIo1() != null) {
                for (Store store : MyApplication.getInstance().getReceiveUploadAll().getIo1().getStores()) {
                    if (SerialPortData.getJavaInt(store.getSn()) == data) {
                        int[] mcuInt = SerialPortData.getMcuInt(data, 4);
                        int[] ints = ArrayUtils.addAll(new int[]{0x10}, mcuInt);
                        SNPowerSendData sendData = new SNPowerSendData(0x30, ints);
                        SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                        SerialPortService2.getInstance().sendMessage(sendData.getBytes());
                        log.debug("SN号弹出:" + ByteUtils.to16Hexs(sendData.getBytes()));
                    }
                }
                BankLogBean bankLogBean = new BankLogBean("服务器弹出转接板2的的充电宝:" + data);
                EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
            }
        } else if (cmd.equals("popup_power")) {

            //根据电量弹出
            int data = jsonObject.optInt("data", 1);
            List<Store> storeList = MyApplication.getInstance().getReceiveUploadAll().getStores();
            List<Store> checkStores = new ArrayList<>();
            for (Store store : storeList) {
                int electricity = store.getElectricity();
                if (electricity > data && electricity <= 100) {
                    checkStores.add(store);
                }
            }

            int randomIndex = RandomUtils.nextInt(0, checkStores.size());
            checkStores.get(randomIndex);
            for (Store storelist : checkStores) {
                int[] SnData = new int[]{0x10};
                int[] ints = ArrayUtils.addAll(SnData, storelist.getSn());
                SNPowerSendData sendData = new SNPowerSendData(0x30, ints);
                SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                SerialPortService.getInstance().sendMessage(sendData.getBytes());
            }
            if (!ClientConfig.IOT_NEW_LOG) {
                LayerUtil.showToast(string);
            }

        } else if (cmd.equals("imei")) {

            //设置IMEI号
            int data = jsonObject.optInt("data", 1);
            if (data == 1) {
                try {
                    PhoneUtil.setIMEI();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (data == 0) {
                try {
                    PhoneUtil.deleteImei();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            if (!ClientConfig.IOT_NEW_LOG) {
                LayerUtil.showToast(string);
            }


        } else if (cmd.equals("openvideo")) {

        } else if (cmd.equals("closevideo")) {
            //关闭视频
        } else if (cmd.equals("load_ad")) {

            //更新广告
            EventBus.getDefault().post(new AdverUpdataEvent());
            LayerUtil.showToast(string);

        } else if (cmd.equals("reboot")) {

            //重启
            Intent intent = new Intent(Intent.ACTION_REBOOT);
            intent.putExtra("nowait", 1);
            intent.putExtra("interval", 1);
            intent.putExtra("window", 0);
            sendBroadcast(intent);
            if (!ClientConfig.IOT_NEW_LOG) {
                LayerUtil.showToast(string);
            }
        } else if (cmd.equals("upload_all")) {
            Log.i("bingbing", "收到upload_all命令");
            //HTTP上报整机数据
            EventBus.getDefault().post(new HttpUpdataEvent());

        } else if (cmd.equals("open_log")) {
            //打开Log
            Intent intent = new Intent(this, DataActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);

        } else if (cmd.equals("close_log")) {
            DataActivity.mActivity.finish();
        } else if (cmd.equals("reset_mcu")) {
            ResetUtils.reset();
        } else if (cmd.equals("check_log")) {

            if (!isShowing()) {
                EventBus.getDefault().post(new ShowDialogEvent());
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date date = new Date(System.currentTimeMillis());
                String time = simpleDateFormat.format(date);
                String replaceTime = time.replace("-", "");
                try {
                    ZipUtils.ZipFolder(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidLog", Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidZip", "logfile" + ".zip");
                    LogUtils.getLog2("logfile");
                } catch (Exception e) {
                    e.printStackTrace();
                }

                setShowing(true);
            }
        } else if (cmd.equals("upload_log")) {

            if (!isShowing()) {
                EventBus.getDefault().post(new ShowDialogEvent());
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date date = new Date(System.currentTimeMillis());
                String time = simpleDateFormat.format(date);
                String replaceTime = time.replace("-", "");
                try {
                    ZipUtils.ZipFolder(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidLog/" + replaceTime + ".txt", Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidZip", replaceTime + ".zip");
                    LogUtils.getLog2(replaceTime);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                setShowing(true);
            }


        } else if (cmd.equals("motor")) {
            String data = jsonObject.optString("data");
            if (data.equals("on") || data.contains("on")) {
                //开启电磁阀检测
                int[] on = new int[]{0XA8, 0X00, 0X07, 0X2A, 0X10, 0X01, 0X16};
                SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(on));
                SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(on));
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
            } else if (data.equals("off") || data.contains("off")) {
                //关闭电磁阀检测
                int[] off = new int[]{0XA8, 0X00, 0X07, 0X2A, 0X10, 0X00, 0X17};
                SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(off));
                SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(off));
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
            }


        } else if (cmd.equals("push_version_publish")) {

            stopService(new Intent(MyApplication.getInstance(), IOService.class));
            //检查机芯版本
            if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
                //升级大机器
                try {
                    setIsUpdate(true);
                    UpdateUtils.UpdatePinBoard();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
                //升级大机器
                try {
                    setIsUpdate(true);
                    UpdateUtils.UpdatePinBoard();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
                //升级大机器
                try {
                    setIsUpdate(true);
                    UpdateUtils.UpdatePinBoard();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                //升级小机器
                try {
                    setIsUpdate(true);
                    UpdateUtils.UpdateMachine();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else if (cmd.equals("self-test")) {
            //机芯自检
            try {
                int index = jsonObject.optInt("data", 1);
                ConfigUtils.dRotationRefer(SerialPortData.getMcuInt(index, 2));
                ConfigUtils.dRotationRefer2(SerialPortData.getMcuInt(index, 2));
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (cmd.equals("set-config")) {
            //设置配置文件
            try {
                String data = jsonObject.getString("data");
                JSONObject data2 = new JSONObject(data);
                String dRotationRefer = data2.optString("dRotationRefer", "");
                String dHeadConfig = data2.optString("dHeadConfig", "");
                String dRotationNumber = data2.optString("dRotationNumber", "");
                String dRotationEnable = data2.optString("dRotationEnable", "");
                String dMotorEnable = data2.optString("dMotorEnable", "");
                String dAreaConfig = data2.optString("dAreaConfig", "");

                if (Integer.parseInt(dRotationEnable) == 1) {
                    if (MyApplication.getInstance().getReceiveUploadAll().getIo0() != null && MyApplication.getInstance().getReceiveUploadAll().getIo1() != null) {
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
                    ConfigUtils.CloseChange();
                }


                ConfigUtils.dMotorEnable(Integer.parseInt(dMotorEnable));
                ConfigUtils.dMotorEnable2(Integer.parseInt(dMotorEnable));

                ConfigUtils.dAreaConfig(dAreaConfig);
                ConfigUtils.dAreaConfig2(dAreaConfig);

                ConfigUtils.dHeadConfig(dHeadConfig);
                ConfigUtils.dHeadConfig2(dHeadConfig);

                ConfigUtils.dRotationRefer(SerialPortData.getMcuInt(Integer.parseInt(dRotationRefer), 2));
                ConfigUtils.dRotationRefer2(SerialPortData.getMcuInt(Integer.parseInt(dRotationRefer), 2));

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (cmd.equals("compress_log")) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date date = new Date(System.currentTimeMillis());
            String time = simpleDateFormat.format(date);
            String replaceTime = time.replace("-", "");
            ZipUtils.ZipFolder(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidLog/" + replaceTime + ".txt", Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidZip", replaceTime + ".zip");
        } else if (cmd.equals("get_config")) {
            try {
                int[] ints = new int[]{0XA8, 0X00, 0X07, 0X32, 0X10, 0X00, 0X0F};
                SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(ints));
                SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(ints));
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (cmd.equals("any_data")) {
            try {
                String data = jsonObject.getString("data");
                int[] ints = ByteUtils.toUnsignedInts(data.split(" "));
                SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(ints));
                SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(ints));
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (cmd.equals("close_serialport")) {
            try {
                SerialPortService.getInstance().closeSerialPort();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (cmd.equals("close_serialport2")) {
            try {
                SerialPortService2.getInstance().closeSerialPort();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (cmd.equals("open_serialport")) {
            try {
                SerialPortService.getInstance().start();
                SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (cmd.equals("open_serialport2")) {
            try {
                SerialPortService2.getInstance().start();
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (cmd.equals("set_apn")) {
            try {
                String data = jsonObject.getString("data");
                APN apns = MyApplication.getInstance().getApn();
                apns.setName(data);
                apns.setApn(data);
                int cmnet = ApnUtils.addAPN(MyApplication.getInstance());
                ApnUtils.SetAPN(cmnet, MyApplication.getInstance());
                LayerUtil.showToast("APN设置成功");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public void configLog() {
        //获取当前时间
       /*SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date(System.currentTimeMillis());
        String time = simpleDateFormat.format(date);
        String replaceTime = time.replace("-", "");*/
        LogConfigurator logConfigurator = new LogConfigurator();
        logConfigurator.setFileName(Environment.getExternalStorageDirectory() + File.separator + "AndroidLog" + File.separator + "log" + ".txt");
        logConfigurator.setRootLevel(Level.DEBUG);
        logConfigurator.setLevel("org.apache", Level.DEBUG);
        logConfigurator.setFilePattern("%d %-5p [%c{2}]-[%L] %m%n");
        logConfigurator.setMaxFileSize(1024 * 1024 * 50);
        logConfigurator.setMaxBackupSize(1);
        logConfigurator.setImmediateFlush(true);
        logConfigurator.configure();
    }


    public static void hookWebView() {
        int sdkInt = Build.VERSION.SDK_INT;
        try {
            Class<?> factoryClass = Class.forName("android.webkit.WebViewFactory");
            Field field = factoryClass.getDeclaredField("sProviderInstance");
            field.setAccessible(true);
            Object sProviderInstance = field.get(null);
            if (sProviderInstance != null) {
                Log.i(TAG, "sProviderInstance isn't null");
                return;
            }

            Method getProviderClassMethod;
            if (sdkInt > 22) {
                getProviderClassMethod = factoryClass.getDeclaredMethod("getProviderClass");
            } else if (sdkInt == 22) {
                getProviderClassMethod = factoryClass.getDeclaredMethod("getFactoryClass");
            } else {
                Log.i(TAG, "Don't need to Hook WebView");
                return;
            }
            getProviderClassMethod.setAccessible(true);
            Class<?> factoryProviderClass = (Class<?>) getProviderClassMethod.invoke(factoryClass);
            Class<?> delegateClass = Class.forName("android.webkit.WebViewDelegate");
            Constructor<?> delegateConstructor = delegateClass.getDeclaredConstructor();
            delegateConstructor.setAccessible(true);
            if (sdkInt < 26) {//低于Android O版本
                Constructor<?> providerConstructor = factoryProviderClass.getConstructor(delegateClass);
                if (providerConstructor != null) {
                    providerConstructor.setAccessible(true);
                    sProviderInstance = providerConstructor.newInstance(delegateConstructor.newInstance());
                }
            } else {
                Field chromiumMethodName = factoryClass.getDeclaredField("CHROMIUM_WEBVIEW_FACTORY_METHOD");
                chromiumMethodName.setAccessible(true);
                String chromiumMethodNameStr = (String) chromiumMethodName.get(null);
                if (chromiumMethodNameStr == null) {
                    chromiumMethodNameStr = "create";
                }
                Method staticFactory = factoryProviderClass.getMethod(chromiumMethodNameStr, delegateClass);
                if (staticFactory != null) {
                    sProviderInstance = staticFactory.invoke(null, delegateConstructor.newInstance());
                }
            }

            if (sProviderInstance != null) {
                field.set("sProviderInstance", sProviderInstance);
                Log.i(TAG, "Hook success!");
            } else {
                Log.i(TAG, "Hook failed!");
            }
        } catch (Throwable e) {
            Log.w(TAG, e);
        }
    }


    private void initBugly(String imei) {

        CrashReport.UserStrategy strategy = new CrashReport.UserStrategy(this);
        strategy.setAppChannel("bugly");  //设置渠道
        int versionCode = VersionCodeUtils.getVersionCode(MyApplication.getInstance());
        strategy.setAppVersion(String.valueOf(versionCode));      //App的版本
        strategy.setAppPackageName(getPackageName());  //App的包名
        strategy.setCrashHandleCallback(new CrashReport.CrashHandleCallback() {
            public Map<String, String> onCrashHandleStart(int crashType, String errorType, String errorMessage, String errorStack) {
                LinkedHashMap<String, String> map = new LinkedHashMap<String, String>();
                map.put("key", "testValue");
                return map;
            }

            @Override
            public byte[] onCrashHandleStart2GetExtraDatas(int crashType, String errorType, String errorMessage, String errorStack) {
                try {
                    return "Extra data.".getBytes("UTF-8");
                } catch (Exception e) {
                    return null;
                }
            }
        });
        CrashReport.initCrashReport(this, "97a53c00c0", true, strategy);
        CrashReport.setUserId(ClientConfig.CLIENT_TYPE.toString() + imei);
    }


}
