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
import com.sharing.app.rentbox.client.ClientConfig;
import com.sharing.app.rentbox.event.BankLogEvent;
import com.sharing.app.rentbox.event.GiveBackPowerEvent;
import com.sharing.app.rentbox.event.HttpUpdataEvent;
import com.sharing.app.rentbox.event.LogEvent1;
import com.sharing.app.rentbox.event.Serialportevent;
import com.sharing.app.rentbox.event.TestHoldEvent;
import com.sharing.app.rentbox.event.TestSnEvent;
import com.sharing.app.rentbox.mqtt.MqttService;
import com.sharing.app.rentbox.update.bean.UpdateSuccessBean;
import com.sharing.app.rentbox.update.updateevent.UpdateEvent;
import com.sharing.app.rentbox.update.updateevent.UpdateEvent2;
import com.sharing.app.rentbox.update.updateevent.UpdateEvent3;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.PreferencesUtils;

import org.apache.log4j.Logger;
import org.greenrobot.eventbus.EventBus;

import java.security.PublicKey;

import javax.security.auth.callback.Callback;

public class MySerialPortCallback implements SerialPortCallback {
    public Logger log = Logger.getLogger(MySerialPortCallback.class);

    @Override
    public void sendMessage(byte[] bytes) throws SerialPortVerifyException {
    }

    @Override
    public void getMessage(byte[] bytes) {
    }

    @Override
    public void messageArrived(byte[] bytes) throws SerialPortVerifyException {

        int cmd = ByteUtils.toUnsignedInt(bytes[3]);
        String s = ByteUtils.to16Hexs(bytes);
        if (cmd == 0x10) {
            Log.i("fristio", "接受硬件数据0: " + s);
        } else {
//            Log.i("bingbing", "串口1: " + s);
        }

        switch (cmd) {
            case 0X10:
                //机柜每隔1秒主动向Android上报数据
                try {
                    ReceiveUpload receiveUpload = new ReceiveUpload(bytes, 0);
                    MyApplication.getInstance().getReceiveUploadAll().setIo0(receiveUpload);

                    EventBus.getDefault().post(new Serialportevent(receiveUpload));

                    log.debug("一串口心跳" + ByteUtils.to16Hexs(bytes));
                } catch (Exception e) {
                    e.printStackTrace();
                }

//                Log.i("index", "messageArrived: "+index);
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


                    log.debug("一串口归还:" + ByteUtils.to16Hexs(bytes));

                } catch (Exception e) {
                    e.printStackTrace();
                }

                break;
            case 0x21:
                //弹出充电宝，硬件返回的数据
                try {
                    MqttService.getInstance().publish(bytes, 1);
                } catch (Exception e) {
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

                try{
                    log.debug("一串口孔位返回:" + ByteUtils.to16Hexs(bytes));
                }catch (Exception e){
                    e.printStackTrace();
                }

                break;
            case 0x31:
                try {
                    MqttService.getInstance().publish(bytes, 1);

                    if (ClientConfig.HTTP_CLIENT_MINUTE) {
                        EventBus.getDefault().post(new HttpUpdataEvent());
                    }

                } catch (Exception e) {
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
                    log.debug("一串口SN返回:" + ByteUtils.to16Hexs(bytes));
                }catch (Exception e){
                    e.printStackTrace();
                }
                break;
            case 0xB5:
                Log.i("bingbing", "测试数据B5: " + ByteUtils.to16Hexs(bytes));
                UpdateSuccessBean updateSuccessBean1 = new UpdateSuccessBean(bytes);
                int type1 = updateSuccessBean1.getType();
                EventBus.getDefault().postSticky(new UpdateEvent(type1, "正在检测数据...", updateSuccessBean1));
                break;
            case 0xB7:
                Log.i("bingbing", "测试数据B7: " + ByteUtils.to16Hexs(bytes));
                UpdateSuccessBean updateSuccessBean2 = new UpdateSuccessBean(bytes);
                int type2 = updateSuccessBean2.getType();
                if (updateSuccessBean2.getType() == 3) {
                    EventBus.getDefault().postSticky(new UpdateEvent2(type2, "正在升级转接板,请等待...", updateSuccessBean2));
                } else {
                    EventBus.getDefault().postSticky(new UpdateEvent2(
                            type2, "正在升级机器,请等待...", updateSuccessBean2));
                }

                break;
            case 0xB8:
                Log.i("bingbing", "测试数据B8: " + ByteUtils.to16Hexs(bytes));
                UpdateSuccessBean updateSuccessBean3 = new UpdateSuccessBean(bytes);
                int type3 = updateSuccessBean3.getType();

                if (updateSuccessBean3.getType() == 3) {
                    EventBus.getDefault().postSticky(new UpdateEvent3(type3, "正在升级转接板,请等待...", updateSuccessBean3));
                } else {
                    EventBus.getDefault().postSticky(new UpdateEvent3(type3, "正在升级机器,请等待...", updateSuccessBean3));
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
            case 0x27:
                //机芯自检
                PreferencesUtils.putString(MyApplication.getInstance(), "dRotationRefer", "dRotationRefer");
                break;
            case 0x2D:
                //区域码
                PreferencesUtils.putString(MyApplication.getInstance(), "dAreaConfig", "dAreaConfig");
                break;
            case 0x2F:
                //头码
                PreferencesUtils.putString(MyApplication.getInstance(), "dHeadConfig", "dHeadConfig");
                break;
            case 0x2B:
                //电磁阀检测
                PreferencesUtils.putString(MyApplication.getInstance(), "dMotorEnable", "dMotorEnable");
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

                    Log.i("bingbing", "一串口数据"+ByteUtils.to16Hexs(bytes));
                    int[] ints = new int[]{0XA8, 0X00, 0X12, 0XA4, 0X10, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X92};
                    SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(ints));
                    SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case 0xA5:
                try {
                    int[] ints = new int[]{0XA8, 0X00, 0X12, 0XA4, 0X10, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X92};
                    SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(ints));
                    SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                    LogBean logBean = new LogBean(bytes);
                    log.debug("转接板日志: " + logBean.getAsciiString());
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
