package com.sharing.app.rentbox.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.TimeBean;
import com.sharing.app.rentbox.bean.serialportdata.SerialPortData;
import com.sharing.app.rentbox.serialport.MySerialPortCallback;
import com.sharing.app.rentbox.serialport.MySerialPortCallback2;
import com.sharing.app.rentbox.serialport.SerialPortService;
import com.sharing.app.rentbox.serialport.SerialPortService2;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.ConfigUtils;
import com.sharing.app.rentbox.utils.PreferencesUtils;

import java.util.Timer;
import java.util.TimerTask;

public class ConfigService extends Service {
    /**
     * rentboxSN
     * dRotationEnable    是否打开轮训充,0是关闭，非0是打开
     * dRotationNumber    打开轮训充的时间
     * dRotationRefer     机芯自检的时间
     * dAreaConfig        区域码 （0x0E）
     * dHeadConfig        头码 （2B）
     * dMotorEnable       电池阀检测（开）
     * sign               校验
     */
    private Timer dRotationReferTimer;
    private Timer dRotationReferTimer2;
    private Timer dHeadConfigTimer;
    private Timer dHeadConfigTimer2;
    private Timer dMotorEnableTimer;
    private Timer dMotorEnableTimer2;
    private Timer dAreaConfigTimer;
    private Timer dAreaConfigTimer2;
    private Timer dRotationEnableTimer;


    int dHeadConfigIndex = 0;
    int dHeadConfigIndex2 = 0;
    int dAreaConfigIndex = 0;
    int dAreaConfigIndex2 = 0;
    int dRotationReferIndex = 0;
    int dRotationReferIndex2 = 0;
    int dMotorEnableIndex = 0;
    int dMotorEnableIndex2 = 0;

    @Override
    public void onCreate() {
        super.onCreate();

        //电池阀检测
        dMotorEnableTimer = new Timer();
        TimerTask dMotorEnableTask = new TimerTask() {
            @Override
            public void run() {

                try {
                    if (MyApplication.getInstance().getConfigBean() != null) {
                        String dMotorEnable = PreferencesUtils.getString(MyApplication.getInstance(), "dMotorEnable", "");
                        if (dMotorEnable.equals("dMotorEnable") || dMotorEnable.contains("dMotorEnable")) {
                            dMotorEnableTimerCancel();
                        } else {
                            dMotorEnableIndex++;
                            ConfigUtils.dMotorEnable(Integer.parseInt(MyApplication.getInstance().getConfigBean().getdMotorEnable()));
                        }
                    }

                    if (dMotorEnableIndex >= 4) {
                        dMotorEnableTimerCancel();
                    }
                } catch (Exception e) {
                    dMotorEnableTimerCancel();
                    e.printStackTrace();
                }

            }
        };
        dMotorEnableTimer.schedule(dMotorEnableTask, 10 * 1000, 20 * 1000);


        //电池阀检测2
        dMotorEnableTimer2 = new Timer();
        TimerTask dMotorEnableTask2 = new TimerTask() {
            @Override
            public void run() {

                try {
                    if (MyApplication.getInstance().getReceiveUploadAll().getIo1() != null) {
                        if (MyApplication.getInstance().getConfigBean() != null && !MyApplication.getInstance().getConfigBean().getdMotorEnable().equals("")) {
                            String dMotorEnables = PreferencesUtils.getString(MyApplication.getInstance(), "dMotorEnables", "");
                            if (dMotorEnables.equals("dMotorEnables") || dMotorEnables.contains("dMotorEnables")) {
                                dMotorEnableTimerCancel2();
                            } else {
                                dMotorEnableIndex2++;
                                ConfigUtils.dMotorEnable2(Integer.parseInt(MyApplication.getInstance().getConfigBean().getdMotorEnable()));
                            }
                        }
                    }

                    if (dMotorEnableIndex2 >= 4) {
                        dMotorEnableTimerCancel2();
                    }

                } catch (Exception e) {
                    dMotorEnableTimerCancel2();
                    e.printStackTrace();
                }

            }
        };
        dMotorEnableTimer2.schedule(dMotorEnableTask2, 10 * 1000, 20 * 1000);


        //设置头码
        dHeadConfigTimer = new Timer();
        TimerTask dHeadConfigTask = new TimerTask() {
            @Override
            public void run() {
                try {
                    if (MyApplication.getInstance().getConfigBean() != null && !MyApplication.getInstance().getConfigBean().getdHeadConfig().equals("")) {
                        String dHeadConfig = PreferencesUtils.getString(MyApplication.getInstance(), "dHeadConfig", "");
                        if (dHeadConfig.equals("dHeadConfig") || dHeadConfig.contains("dHeadConfig")) {
                            dHeadConfigTimerCancel();
                        } else {
                            dHeadConfigIndex++;
                            ConfigUtils.dHeadConfig(ByteUtils.to16Hex(MyApplication.getInstance().getConfigBean().getdHeadConfig()));
                        }
                    }

                    if (dHeadConfigIndex >= 4) {
                        dHeadConfigTimerCancel();
                    }
                } catch (Exception e) {
                    dHeadConfigTimerCancel();
                    e.printStackTrace();
                }
            }
        };
        dHeadConfigTimer.schedule(dHeadConfigTask, 10 * 1000, 20 * 1000);


        //设置头码2
        dHeadConfigTimer2 = new Timer();
        TimerTask dHeadConfigTask2 = new TimerTask() {
            @Override
            public void run() {
                try {
                    if (MyApplication.getInstance().getReceiveUploadAll().getIo1() != null) {
                        if (MyApplication.getInstance().getConfigBean() != null && !MyApplication.getInstance().getConfigBean().getdHeadConfig().equals("")) {
                            String dHeadConfigs = PreferencesUtils.getString(MyApplication.getInstance(), "dHeadConfigs", "");
                            if (dHeadConfigs.equals("dHeadConfigs") || dHeadConfigs.contains("dHeadConfigs")) {
                                dHeadConfigTimerCancel2();
                            } else {
                                dHeadConfigIndex2++;

                                ConfigUtils.dHeadConfig2(ByteUtils.to16Hex(MyApplication.getInstance().getConfigBean().getdHeadConfig()));
                            }
                        }
                    }

                    if (dHeadConfigIndex2 >= 4) {
                        dHeadConfigTimerCancel2();
                    }

                } catch (Exception e) {
                    dHeadConfigTimerCancel2();
                    e.printStackTrace();
                }
            }
        };
        dHeadConfigTimer2.schedule(dHeadConfigTask2, 10 * 1000, 20 * 1000);


        //设置区域码
        dAreaConfigTimer = new Timer();
        TimerTask dAreaConfigTask = new TimerTask() {
            @Override
            public void run() {
                try {
                    if (MyApplication.getInstance().getConfigBean() != null && !MyApplication.getInstance().getConfigBean().getdAreaConfig().equals("")) {
                        String dAreaConfig = PreferencesUtils.getString(MyApplication.getInstance(), "dAreaConfig", "");
                        if (dAreaConfig.equals("dAreaConfig") || dAreaConfig.contains("dAreaConfig")) {
                            dAreaConfigTimerCancel();
                        } else {
                            dAreaConfigIndex++;
                            ConfigUtils.dAreaConfig(ByteUtils.to16Hex(MyApplication.getInstance().getConfigBean().getdAreaConfig()));
                        }
                    }

                    if (dAreaConfigIndex >= 4) {
                        dAreaConfigTimerCancel();
                    }

                } catch (Exception e) {
                    dAreaConfigTimerCancel();
                    e.printStackTrace();
                }
            }
        };
        dAreaConfigTimer.schedule(dAreaConfigTask, 10 * 1000, 20 * 1000);


        //设置区域码2
        dAreaConfigTimer2 = new Timer();
        TimerTask dAreaConfigTask2 = new TimerTask() {
            @Override
            public void run() {
                try {
                    if (MyApplication.getInstance().getReceiveUploadAll().getIo1() != null) {
                        if (MyApplication.getInstance().getConfigBean() != null && !MyApplication.getInstance().getConfigBean().getdAreaConfig().equals("")) {
                            String dAreaConfigs = PreferencesUtils.getString(MyApplication.getInstance(), "dAreaConfigs", "");
                            if (dAreaConfigs.equals("dAreaConfigs") || dAreaConfigs.contains("dAreaConfigs")) {
                                dAreaConfigTimerCancel2();
                            } else {
                                dAreaConfigIndex2++;
                                ConfigUtils.dAreaConfig2(ByteUtils.to16Hex(MyApplication.getInstance().getConfigBean().getdAreaConfig()));
                            }
                        }
                    }

                    if (dAreaConfigIndex2 >= 4) {
                        dAreaConfigTimerCancel2();
                    }

                } catch (Exception e) {
                    dAreaConfigTimerCancel2();
                    e.printStackTrace();
                }
            }
        };
        dAreaConfigTimer2.schedule(dAreaConfigTask2, 10 * 1000, 20 * 1000);


        //机芯自检
        dRotationReferTimer = new Timer();
        TimerTask dRotationReferTask = new TimerTask() {
            @Override
            public void run() {
                //机芯自检
                try {
                    if (MyApplication.getInstance().getConfigBean() != null && !MyApplication.getInstance().getConfigBean().getdRotationRefer().equals("")) {
                        String dRotationRefer = PreferencesUtils.getString(MyApplication.getInstance(), "dRotationRefer", "");
                        if (dRotationRefer.equals("dRotationRefer") || dRotationRefer.contains("dRotationRefer")) {
                            dRotationReferTimerCancel();
                        } else {
                            dRotationReferIndex++;
                            ConfigUtils.dRotationRefer(SerialPortData.getMcuInt(Integer.parseInt(MyApplication.getInstance().getConfigBean().getdRotationRefer()), 2));
                        }
                    }

                    if (dRotationReferIndex >= 4) {
                        dRotationReferTimerCancel();
                    }
                } catch (Exception e) {
                    dRotationReferTimerCancel();
                    e.printStackTrace();
                }
            }
        };
        dRotationReferTimer.schedule(dRotationReferTask, 30 * 1000, 20 * 1000);


        //机芯自检2
        dRotationReferTimer2 = new Timer();
        TimerTask dRotationReferTask2 = new TimerTask() {
            @Override
            public void run() {

                try {
                    if (MyApplication.getInstance().getReceiveUploadAll().getIo1() != null) {
                        if (MyApplication.getInstance().getConfigBean() != null && !MyApplication.getInstance().getConfigBean().getdRotationRefer().equals("")) {
                            String dRotationRefers = PreferencesUtils.getString(MyApplication.getInstance(), "dRotationRefers", "");
                            if (dRotationRefers.equals("dRotationRefers") || dRotationRefers.contains("dRotationRefers")) {
                                dRotationReferTimerCancel2();
                            } else {
                                dRotationReferIndex2++;
                                ConfigUtils.dRotationRefer2(SerialPortData.getMcuInt(Integer.parseInt(MyApplication.getInstance().getConfigBean().getdRotationRefer()), 2));
                            }
                        }
                    }

                    if (dRotationReferIndex2 >= 4) {
                        dRotationReferTimerCancel2();
                    }

                } catch (Exception e) {
                    dRotationReferTimerCancel2();
                    e.printStackTrace();
                }
            }
        };
        dRotationReferTimer2.schedule(dRotationReferTask2, 10 * 1000, 20 * 1000);


        //设置轮训充
        dRotationEnableTimer = new Timer();
        TimerTask dRotationEnableTask = new TimerTask() {
            @Override
            public void run() {
                try {
                    if (MyApplication.getInstance().getConfigBean() != null && !MyApplication.getInstance().getConfigBean().getdRotationEnable().equals("")) {
                        int dRotationEnable = Integer.parseInt(MyApplication.getInstance().getConfigBean().getdRotationEnable());
                        ConfigUtils.dRotationEnable(dRotationEnable);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        dRotationEnableTimer.schedule(dRotationEnableTask, 10 * 1000,300 * 1000);

    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }


    @Override
    public void onDestroy() {
        dMotorEnableTimerCancel();
        dMotorEnableTimerCancel2();
        dHeadConfigTimerCancel();
        dHeadConfigTimerCancel2();
        dAreaConfigTimerCancel();
        dAreaConfigTimerCancel2();
        dRotationReferTimerCancel();
        dRotationReferTimerCancel2();
        dRotationEnableTimerCancel();
        super.onDestroy();
    }

    private void dMotorEnableTimerCancel() {
        if (dMotorEnableTimer != null) {
            dMotorEnableTimer.cancel();
            dMotorEnableTimer = null;
        }
    }


    private void dMotorEnableTimerCancel2() {
        if (dMotorEnableTimer2 != null) {
            dMotorEnableTimer2.cancel();
            dMotorEnableTimer2 = null;
        }
    }


    private void dHeadConfigTimerCancel() {
        if (dHeadConfigTimer != null) {
            dHeadConfigTimer.cancel();
            dHeadConfigTimer = null;
        }
    }


    private void dHeadConfigTimerCancel2() {
        if (dHeadConfigTimer2 != null) {
            dHeadConfigTimer2.cancel();
            dHeadConfigTimer2 = null;
        }
    }


    private void dAreaConfigTimerCancel() {
        if (dAreaConfigTimer != null) {
            dAreaConfigTimer.cancel();
            dAreaConfigTimer = null;
        }
    }


    private void dAreaConfigTimerCancel2() {
        if (dAreaConfigTimer2 != null) {
            dAreaConfigTimer2.cancel();
            dAreaConfigTimer2 = null;
        }
    }

    private void dRotationReferTimerCancel() {
        if (dRotationReferTimer != null) {
            dRotationReferTimer.cancel();
            dRotationReferTimer = null;
        }
    }


    private void dRotationReferTimerCancel2() {
        if (dRotationReferTimer2 != null) {
            dRotationReferTimer2.cancel();
            dRotationReferTimer2 = null;
        }
    }

    private void dRotationEnableTimerCancel() {
        if (dRotationEnableTimer != null) {
            dRotationEnableTimer.cancel();
            dRotationEnableTimer = null;
        }
    }
}
