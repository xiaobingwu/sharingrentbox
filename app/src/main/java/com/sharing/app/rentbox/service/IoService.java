package com.sharing.app.rentbox.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;
import android.util.Log;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.mqtt.MqttService;
import com.sharing.app.rentbox.serialport.MySerialPortCallback;
import com.sharing.app.rentbox.serialport.MySerialPortCallback2;
import com.sharing.app.rentbox.serialport.SerialPortService;
import com.sharing.app.rentbox.serialport.SerialPortService2;

import java.util.Timer;
import java.util.TimerTask;

import javax.security.auth.login.LoginException;

public class IoService extends Service {
    Timer DataTimerA;
    Timer DataTimerB;
    Timer DataTimerC;
    Timer DataTimerD;
    Timer DataTimerE;

    @Override
    public void onCreate() {
        super.onCreate();

        DataTimerA = new Timer();
        TimerTask DataTaskA = new TimerTask() {
            @Override
            public void run() {
                boolean isUpdate = MyApplication.getInstance().getIsUpdate();
                if (!isUpdate) {
                    boolean io1IsEmpty = MyApplication.getInstance().getReceiveUploadAll().test0();
                    boolean io2IsEmpty = MyApplication.getInstance().getReceiveUploadAll().test1();
                    if (io1IsEmpty) {
                        if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
                            SerialPortService.getInstance().closeSerialPort();

                            DataTimerB = new Timer();
                            TimerTask DataTaskB = new TimerTask() {
                                @Override
                                public void run() {
                                    try {
                                        SerialPortService.getInstance().start();
                                        SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            };
                            DataTimerB.schedule(DataTaskB, 5 * 1000);

                        } else if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
                            SerialPortService.getInstance().closeSerialPort();

                            DataTimerB = new Timer();
                            TimerTask DataTaskB = new TimerTask() {
                                @Override
                                public void run() {
                                    try {
                                        SerialPortService.getInstance().start();
                                        SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            };
                            DataTimerB.schedule(DataTaskB, 5 * 1000);

                        } else if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
                            SerialPortService.getInstance().closeSerialPort();

                            DataTimerB = new Timer();
                            TimerTask DataTaskB = new TimerTask() {
                                @Override
                                public void run() {
                                    try {
                                        SerialPortService.getInstance().start();
                                        SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            };
                            DataTimerB.schedule(DataTaskB, 5 * 1000);

                        } else {
                            SerialPortService.getInstance().closeSerialPort();

                            DataTimerC = new Timer();
                            TimerTask DataTaskC = new TimerTask() {
                                @Override
                                public void run() {
                                    try {
                                        SerialPortService.getInstance().start();
                                        SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            };
                            DataTimerC.schedule(DataTaskC, 5 * 1000);
                        }
                    }


                    if (io2IsEmpty) {
                        if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
                            SerialPortService2.getInstance().closeSerialPort();

                            DataTimerD = new Timer();
                            TimerTask DataTaskD = new TimerTask() {
                                @Override
                                public void run() {
                                    try {
                                        SerialPortService2.getInstance().start();
                                        SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            };
                            DataTimerD.schedule(DataTaskD, 10 * 1000);

                        } else if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
                            SerialPortService2.getInstance().closeSerialPort();

                            DataTimerD = new Timer();
                            TimerTask DataTaskD = new TimerTask() {
                                @Override
                                public void run() {
                                    try {
                                        SerialPortService2.getInstance().start();
                                        SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            };
                            DataTimerD.schedule(DataTaskD, 10 * 1000);

                        } else if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
                            SerialPortService2.getInstance().closeSerialPort();

                            DataTimerD = new Timer();
                            TimerTask DataTaskD = new TimerTask() {
                                @Override
                                public void run() {
                                    try {
                                        SerialPortService2.getInstance().start();
                                        SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            };
                            DataTimerD.schedule(DataTaskD, 10 * 1000);

                        } else {
                            if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J)) {
                                SerialPortService2.getInstance().closeSerialPort();
                                DataTimerD = new Timer();
                                TimerTask DataTaskD = new TimerTask() {
                                    @Override
                                    public void run() {
                                        try {
                                            SerialPortService2.getInstance().start();
                                            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                    }
                                };
                                DataTimerD.schedule(DataTaskD, 10 * 1000);
                            }
                        }
                    }
                }
            }
        };
        DataTimerA.schedule(DataTaskA, 10 * 1000, 30 * 1000);
    }

    @Override
    public void onDestroy() {

        if (DataTimerA != null) {
            DataTimerA.cancel();
            DataTimerA.purge();
            DataTimerA = null;
        }

        if (DataTimerB != null) {
            DataTimerB.cancel();
            DataTimerB.purge();
            DataTimerB = null;
        }

        if (DataTimerC != null) {
            DataTimerC.cancel();
            DataTimerC.purge();
            DataTimerC = null;
        }

        if (DataTimerD != null) {
            DataTimerD.cancel();
            DataTimerD.purge();
            DataTimerD = null;
        }

        if (DataTimerE != null) {
            DataTimerE.cancel();
            DataTimerE.purge();
            DataTimerE = null;
        }

        super.onDestroy();

    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
