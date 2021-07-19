package com.sharing.app.rentbox.serialport;

import android.util.Log;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.LogBean;
import com.sharing.app.rentbox.bean.ResetMachineBean;
import com.sharing.app.rentbox.bean.ResetPinBoardBean;
import com.sharing.app.rentbox.bean.giveback.GiveBackPower;
import com.sharing.app.rentbox.bean.giveback.GiveBackPowerData;
import com.sharing.app.rentbox.bean.log.BankLogBean;
import com.sharing.app.rentbox.bean.log.HolePopupLogBean;
import com.sharing.app.rentbox.bean.log.SnPopupLogBean;
import com.sharing.app.rentbox.bean.serialportdata.ReceiveUpload;
import com.sharing.app.rentbox.event.BankLogEvent;
import com.sharing.app.rentbox.event.GiveBackPowerEvent;
import com.sharing.app.rentbox.event.LogEvent1;
import com.sharing.app.rentbox.event.LogEvent2;
import com.sharing.app.rentbox.event.Serialportevent2;
import com.sharing.app.rentbox.event.TestHoldEvent;
import com.sharing.app.rentbox.event.TestSnEvent;
import com.sharing.app.rentbox.mqtt.MqttService;
import com.sharing.app.rentbox.update.bean.UpdateSuccessBean;
import com.sharing.app.rentbox.update.updateevent.UpdateEventSerialport;
import com.sharing.app.rentbox.update.updateevent.UpdateEventSerialport2;
import com.sharing.app.rentbox.update.updateevent.UpdateEventSerialport3;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.PreferencesUtils;

import org.apache.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.greenrobot.eventbus.EventBus;

import java.text.SimpleDateFormat;
import java.util.Date;

public class MySerialPortCallback2 implements SerialPortCallback2 {
    private static String TAG = "MySerialPortCallback2";
    int index = 0;
    Logger log = Logger.getLogger(MySerialPortCallback2.class);

    @Override
    public void sendMessage(byte[] bytes) {


    }

    @Override
    public void getMessage(byte[] bytes) {

    }

    @Override
    public void messageArrived(byte[] bytes) {

        int cmd = ByteUtils.toUnsignedInt(bytes[3]);
        String s = ByteUtils.to16Hexs(bytes);
        if (cmd == 0x10) {
            Log.i("fristio", "接受硬件数据2: " + s);
        } else {
            Log.i("bingbing", "串口2: " + s);
        }


        //获取当前时间
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = new Date(System.currentTimeMillis());
        switch (cmd) {
            case 0X10:
                //机柜每隔1秒主动向Android上报数据
                try {
                    ReceiveUpload receiveUpload = new ReceiveUpload(bytes, 1);
                    MyApplication.getInstance().getReceiveUploadAll().setIo1(receiveUpload);

                    EventBus.getDefault().post(new Serialportevent2(receiveUpload));
                    log.debug("二串口心跳" + ByteUtils.to16Hexs(bytes));
                } catch (Exception e) {
                    e.printStackTrace();
                }



                break;
            case 0x40:
                //归还移动电源Android上报数据
                try {
                    //上报消息给MQTT
                    //保存到bean里面
                    GiveBackPowerData giveBackPowerData = new GiveBackPowerData(bytes);
                    byte[] giveBankByte = giveBackPowerData.getBytes();
                    EventBus.getDefault().post(new GiveBackPowerEvent(giveBankByte));
                    MqttService.getInstance().publish(bytes, 1);

                    GiveBackPower giveBackPower = new GiveBackPower(bytes);
                    if (giveBackPower.getData3() == 1) {
                        BankLogBean bankLogBean = new BankLogBean(ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(giveBackPower.getData2())) + "归还成功");
                        EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                    } else if (giveBackPower.getData3() == 2) {
                        BankLogBean bankLogBean = new BankLogBean(ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(giveBackPower.getData2())) + "归还失败，有按键检测，无通讯把他弹出去");
                        EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                    } else if (giveBackPower.getData3() == 3) {
                        BankLogBean bankLogBean = new BankLogBean(ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(giveBackPower.getData2())) + "归还成功，无按键检测，有通讯   然后这个槽口的状态也标识为 按键损坏");
                        EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                    } else if (giveBackPower.getData3() == 6) {
                        BankLogBean bankLogBean = new BankLogBean(ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(giveBackPower.getData2())) + "归还的时候马达未归位");
                        EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                    }

                    log.debug("二串口归还:" + ByteUtils.to16Hexs(bytes));
                } catch (Exception e) {
                    e.printStackTrace();
                }

                break;
            case 0x21:
                //弹出充电宝，硬件返回的数据

                try {
                    MqttService.getInstance().publish(bytes, 1);
                    log.debug("二串口孔位返回:" + ByteUtils.to16Hexs(bytes));
                } catch (MqttException e) {
                    e.printStackTrace();
                }

                EventBus.getDefault().post(new TestHoldEvent(bytes));

                HolePopupLogBean holePopupLogBean = new HolePopupLogBean(bytes);
                if (holePopupLogBean.getResult() == 0) {
                    BankLogBean bankLogBean = new BankLogBean("孔位弹出失败");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                } else if (holePopupLogBean.getResult() == 1) {
                    BankLogBean bankLogBean = new BankLogBean("孔位弹出成功");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                } else if (holePopupLogBean.getResult() == 2) {
                    BankLogBean bankLogBean = new BankLogBean("孔位防盗协议通讯失败");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                }


                break;
            case 0x31:
                try {
                    MqttService.getInstance().publish(bytes, 1);
                } catch (MqttException e) {
                    e.printStackTrace();
                }

                EventBus.getDefault().post(new TestSnEvent(bytes));

                SnPopupLogBean snPopupLogBean = new SnPopupLogBean(bytes);
                if (snPopupLogBean.getResult() == 0) {
                    BankLogBean bankLogBean = new BankLogBean("SN:" + ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(snPopupLogBean.getSn())) + "弹出失败");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                } else if (snPopupLogBean.getResult() == 1) {
                    BankLogBean bankLogBean = new BankLogBean("SN:" + ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(snPopupLogBean.getSn())) + "弹出成功");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                } else if (snPopupLogBean.getResult() == 2) {
                    BankLogBean bankLogBean = new BankLogBean("SN:" + ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(snPopupLogBean.getSn())) + "防盗协议通讯失败");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                }


                try{
                    log.debug("二串口SN返回:" + ByteUtils.to16Hexs(bytes));
                }catch (Exception e){
                    e.printStackTrace();
                }

                break;
            case 0x71:
                ResetPinBoardBean resetPinBoardBean = new ResetPinBoardBean(bytes);
                if (resetPinBoardBean.getResult() == 1) {
                    BankLogBean bankLogBean = new BankLogBean("转接板复位成功");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                } else {
                    BankLogBean bankLogBean = new BankLogBean("转接板复位失败");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                }
                break;
            case 0x81:
                ResetMachineBean resetMachineBean = new ResetMachineBean(bytes);
                if (resetMachineBean.getResult() == 1) {
                    BankLogBean bankLogBean2 = new BankLogBean("机芯复位成功");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean2));
                } else {
                    BankLogBean bankLogBean2 = new BankLogBean("机芯复位失败");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean2));
                }
                break;
            case 0xB5:
                Log.i("bingbing", "测试数据B5: " + ByteUtils.to16Hexs(bytes));
                UpdateSuccessBean updateSuccessBean1 = new UpdateSuccessBean(bytes);
                int type1 = updateSuccessBean1.getType();
                EventBus.getDefault().postSticky(new UpdateEventSerialport(type1, "正在检测数据...", updateSuccessBean1));
                break;
            case 0xB7:
                Log.i("bingbing", "测试数据B7: " + ByteUtils.to16Hexs(bytes));
                UpdateSuccessBean updateSuccessBean2 = new UpdateSuccessBean(bytes);
                int type2 = updateSuccessBean2.getType();
                if (updateSuccessBean2.getType() == 3) {
                    EventBus.getDefault().postSticky(new UpdateEventSerialport2(type2, "正在升级转接板2,请等待...", updateSuccessBean2));
                } else {
                    EventBus.getDefault().postSticky(new UpdateEventSerialport2(type2, "正在升级机器2,请等待...", updateSuccessBean2));
                }

                break;
            case 0xB8:
                Log.i("bingbing", "测试数据B8: " + ByteUtils.to16Hexs(bytes));
                UpdateSuccessBean updateSuccessBean3 = new UpdateSuccessBean(bytes);
                int type3 = updateSuccessBean3.getType();

                if (updateSuccessBean3.getType() == 3) {
                    EventBus.getDefault().postSticky(new UpdateEventSerialport3(type3, "正在升级转接板2,请等待...", updateSuccessBean3));
                } else {
                    EventBus.getDefault().postSticky(new UpdateEventSerialport3(type3, "正在升级机器2,请等待...", updateSuccessBean3));
                }
                break;
            case 0x27:
                //机芯自检
                PreferencesUtils.putString(MyApplication.getInstance(), "dRotationRefers", "dRotationRefers");
                break;
            case 0x2D:
                //区域码
                PreferencesUtils.putString(MyApplication.getInstance(), "dAreaConfigs", "dAreaConfigs");
                break;
            case 0x2F:
                //头码
                PreferencesUtils.putString(MyApplication.getInstance(), "dHeadConfigs", "dHeadConfigs");
                break;
            case 0x2B:
                //电磁阀检测
                PreferencesUtils.putString(MyApplication.getInstance(), "dMotorEnables", "dMotorEnables");
                break;
            case 0x33:
                //获取配置文件
                try {
                    MqttService.getInstance().publish(bytes, 1);
                    log.debug("获取配置信息：" + ByteUtils.to16Hexs(bytes));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case 0xA3:
                try {
                    int[] ints = new int[]{0XA8, 0X00, 0X12, 0XA4, 0X10, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0XE6, 0X00, 0X00, 0X00, 0XAC};
                    SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(ints));
                    SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case 0xA5:
                try {
                    int[] ints = new int[]{0XA8, 0X00, 0X12, 0XA4, 0X10, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X92};
                    SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(ints));
                    SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                    LogBean logBean = new LogBean(bytes);
                    log.debug("转接板日志2: "  +logBean.getAsciiString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
        }
    }

    @Override
    public void error(byte[] bytes, String message, Exception e) {

    }
}
