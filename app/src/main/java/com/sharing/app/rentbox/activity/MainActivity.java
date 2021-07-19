package com.sharing.app.rentbox.activity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.support.annotation.RequiresApi;
import android.support.v7.app.AppCompatActivity;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.R;
import com.sharing.app.rentbox.bean.ResetMachine;
import com.sharing.app.rentbox.bean.config.ConfigBean;
import com.sharing.app.rentbox.bean.log.BankLogBean;
import com.sharing.app.rentbox.bean.serialportdata.Panel;
import com.sharing.app.rentbox.bean.serialportdata.ReceiveUpload;
import com.sharing.app.rentbox.event.BankLogEvent;
import com.sharing.app.rentbox.event.DownloadEvent2;
import com.sharing.app.rentbox.event.ShowDialogEvent;
import com.sharing.app.rentbox.service.ConfigService;
import com.sharing.app.rentbox.service.DefaultConfigService;
import com.sharing.app.rentbox.update.bean.DataBean2;
import com.sharing.app.rentbox.update.bean.UpdateSuccessBean;
import com.sharing.app.rentbox.update.updateevent.UpdateEvent3;
import com.sharing.app.rentbox.update.updateevent.UpdateEventSerialport;
import com.sharing.app.rentbox.update.updateevent.UpdateEventSerialport2;
import com.sharing.app.rentbox.update.updateevent.UpdateEventSerialport3;
import com.sharing.app.rentbox.update.utils.ByteStringUtil_Cb;
import com.sharing.app.rentbox.update.utils.CRC3_Cb;
import com.sharing.app.rentbox.update.bean.DataBean;
import com.sharing.app.rentbox.update.bean.TestUpdateBean;
import com.sharing.app.rentbox.update.bean.UpdateBean;
import com.sharing.app.rentbox.adapter.BGABannerLocalAdapter;
import com.sharing.app.rentbox.adapter.BGABannerNetworkAdapter;
import com.sharing.app.rentbox.bean.APN;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.bean.giveback.GiveBackPower;
import com.sharing.app.rentbox.bean.giveback.GiveBackSendData;
import com.sharing.app.rentbox.bean.serialportdata.SerialPortData;
import com.sharing.app.rentbox.client.ClientConfig;
import com.sharing.app.rentbox.event.AdavterEvent;
import com.sharing.app.rentbox.event.AdverUpdataEvent;
import com.sharing.app.rentbox.event.DownloadEvent;
import com.sharing.app.rentbox.event.GiveBackPowerEvent;
import com.sharing.app.rentbox.event.HttpUpdataEvent;
import com.sharing.app.rentbox.event.MqttStatusEvent;
import com.sharing.app.rentbox.event.MqttStatusEvent2;
import com.sharing.app.rentbox.event.PlayVideoEvent;
import com.sharing.app.rentbox.event.UploadVideoEvent;
import com.sharing.app.rentbox.mqtt.MqttService;
import com.sharing.app.rentbox.serialport.MySerialPortCallback;
import com.sharing.app.rentbox.serialport.MySerialPortCallback2;
import com.sharing.app.rentbox.serialport.SerialPortService;
import com.sharing.app.rentbox.serialport.SerialPortService2;
import com.sharing.app.rentbox.service.IoService;
import com.sharing.app.rentbox.service.RebootService;
import com.sharing.app.rentbox.service.TimeService;
import com.sharing.app.rentbox.update.updateevent.UpdateEvent;
import com.sharing.app.rentbox.update.updateevent.UpdateEvent2;
import com.sharing.app.rentbox.update.utils.UpdateUtils;
import com.sharing.app.rentbox.utils.ActivityUtils;
import com.sharing.app.rentbox.utils.AdvertInfo;
import com.sharing.app.rentbox.utils.AdvertUtil;
import com.sharing.app.rentbox.utils.ApnUtils;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.ConfigUtils;
import com.sharing.app.rentbox.utils.CustomViewGroup;
import com.sharing.app.rentbox.utils.DownloadUtils;
import com.sharing.app.rentbox.utils.IOService;
import com.sharing.app.rentbox.utils.LayerUtil;
import com.sharing.app.rentbox.utils.LogUtils;
import com.sharing.app.rentbox.utils.NavigationBarUtil;
import com.sharing.app.rentbox.utils.NetDBMUtils;
import com.sharing.app.rentbox.utils.PhoneUtil;
import com.sharing.app.rentbox.utils.PreferencesUtils;
import com.sharing.app.rentbox.utils.QRCodeUtil;
import com.sharing.app.rentbox.utils.ResetUtils;
import com.sharing.app.rentbox.utils.SerialportUtils;
import com.sharing.app.rentbox.utils.SignUtils;
import com.sharing.app.rentbox.utils.VersionCodeUtils;
import com.sharing.app.rentbox.utils.ZipUtils;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.log4j.Logger;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindView;
import butterknife.ButterKnife;
import cn.bingoogolapple.bgabanner.BGABanner;
import cn.bingoogolapple.bgabanner.BGABannerUtil;
import cn.bingoogolapple.bgabanner.BGALocalImageSize;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    @BindView(R.id.tv_mqtt)
    TextView tvMqtt;
    @BindView(R.id.tv_com_a)
    TextView tvComA;
    @BindView(R.id.tv_serialport)
    TextView tvSerialport;
    @BindView(R.id.tv_status)
    TextView tvStatus;
    @BindView(R.id.tv_network)
    TextView tvNetwork;
    @BindView(R.id.tv_imei)
    TextView tvImei;
    @BindView(R.id.tv_version)
    TextView tvVersion;
    @BindView(R.id.qrcode)
    ImageView qrcode;
    @BindView(R.id.upimage)
    BGABanner upimage;
    @BindView(R.id.relativelayout)
    RelativeLayout relativelayout;


    @BindView(R.id.tvBannerPointer)
    public TextView tvBannerPointer;
    @BindView(R.id.relative)
    RelativeLayout relative;

    @BindView(R.id.tv_sim)
    TextView tv_sim;
    @BindView(R.id.download)
    TextView Tvdownload;
    @BindView(R.id.tv_billing)
    TextView tv_billing;
    @BindView(R.id.tv_num)
    TextView tv_num;


    private CountDownTimer mCountDownTimer;
    private CountDownTimer mCountDownTimerReport;
    private MyApplication mApplication = MyApplication.getInstance();
    Logger log = Logger.getLogger(MainActivity.class);

    Timer apnTimer;
    Timer fristDataTimer;

    private String code;
    boolean isConfig = false;
    public static Activity mActivity;

    @SuppressLint({"ClickableViewAccessibility"})
    @RequiresApi(api = Build.VERSION_CODES.N)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mActivity = this;
        //获取信号值
        NetDBMUtils.getCurrentNetDBM(this);
        int intent = PreferencesUtils.getInt(MyApplication.getInstance(), "signal", 0);
        String wifi = NetDBMUtils.GetNetworkType(MyApplication.getInstance());


        if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
            setContentView(R.layout.activity_main);
        } else if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
            setContentView(R.layout.activity_main);
        } else if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
            setContentView(R.layout.activity_main_mtk);
        } else {
            setContentView(R.layout.activity_main_min);

        }
        ButterKnife.bind(this);

        EventBus.getDefault().register(this);


        //开启串口
        SerialportUtils.startSerialport();

        //获取二维码显示
        try {
            String readQrcode = LogUtils.readQrcode();
            if (!MyApplication.getInstance().getPlatform().equals(Platform.MTK6373) || !MyApplication.getInstance().getPlatform().equals(Platform.SC20J)) {
                qrcode.setVisibility(View.VISIBLE);
                Bitmap bitmap = QRCodeUtil.createQRImage(readQrcode, 240, 240, null);
                qrcode.setImageBitmap(bitmap);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


        //创建本地ZIP文件夹
        LogUtils.newDirectory(Environment.getExternalStorageDirectory().getAbsolutePath(), "AndroidZip");
        initTime();
        initEvent();

        initBanner();

        if (wifi.contains("WIFI")) {

            tv_sim.setText(wifi);
        } else {
            tv_sim.setText(wifi + intent);
        }
    }




    private void initTime() {
        //延时15秒上报机器日志
        mCountDownTimer = new CountDownTimer(15 * 1000, 1000) {
            @Override
            public void onTick(long l) {

            }

            @Override
            public void onFinish() {
                try {
                    byte[] allData = MyApplication.getInstance().getReceiveUploadAll().getAllData();
                    if (allData != null) {
                        initReport();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.start();


        mCountDownTimerReport = new CountDownTimer(1800 * 1000, 1000) {
            @Override
            public void onTick(long l) {

            }

            @Override
            public void onFinish() {
                mCountDownTimerReport.start();
                try {
                    //请求广告
                    AdvertUtil.requestAdvert(MainActivity.this, true);
                    initBanner();

                    //上报整机数据
                    byte[] allData = MyApplication.getInstance().getReceiveUploadAll().getAllData();
                    if (allData != null) {
                        initReport();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.start();
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    private void initEvent() {

        //获取版本号
        tvVersion.setText("V" + VersionCodeUtils.getVersionCode(this));


        //设置IMEI号
        try {
            tvImei.setText(PhoneUtil.getIMEI(MainActivity.this) + "");
        } catch (Exception e) {
            e.printStackTrace();
        }

        relative.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                startActivity(new Intent(MainActivity.this, DataActivity.class));
                return true;
            }
        });


        //设置apn
        apnTimer = new Timer();
        TimerTask apnTask = new TimerTask() {
            @Override
            public void run() {
                String simInfo = ApnUtils.getSIMInfo(MainActivity.this);
                ConnectivityManager connMgr = (ConnectivityManager) MainActivity.this.getSystemService(Context.CONNECTIVITY_SERVICE);
                NetworkInfo networkInfo = connMgr.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
                boolean isMobileConn = networkInfo.isConnected();

                if (simInfo != null && !isMobileConn) {
                    List<APN> apnlist = ClientConfig.APNLIST;
                    for (APN apn1 : apnlist) {
                        APN apns = MyApplication.getInstance().getApn();
                        apns.setName(apn1.getName());
                        apns.setApn(apn1.getApn());
                        if (!ApnUtils.hasThisAPN(MainActivity.this, apn1.getApn())) {
                            int cmnet = ApnUtils.addAPN(MainActivity.this);
                            ApnUtils.SetAPN(cmnet, MainActivity.this);
                            LayerUtil.showToast("APN设置成功" + apns.getName() + "||" + apns.getApn() + "||" + simInfo);
                        }
                    }
                }
            }
        };
        apnTimer.schedule(apnTask, 20 * 1000);


        fristDataTimer = new Timer();
        TimerTask fristDataTask = new TimerTask() {
            @Override
            public void run() {
                boolean io1IsEmpty = MyApplication.getInstance().getReceiveUploadAll().test0();
                boolean io2IsEmpty = MyApplication.getInstance().getReceiveUploadAll().test1();
                if (io1IsEmpty && io2IsEmpty) {

                    if (!MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
                        ResetUtils.reset();
                        Log.i("bingbing", "复位");
                    }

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


                    Intent intent = new Intent(Intent.ACTION_REBOOT);
                    intent.putExtra("nowait", 1);
                    intent.putExtra("interval", 1);
                    intent.putExtra("window", 0);
                    sendBroadcast(intent);
                }


//                try {
//                    if (MyApplication.getInstance().getMqttStatus().getName().contains("LOST")) {
//                        Intent intent = new Intent(Intent.ACTION_REBOOT);
//                        intent.putExtra("nowait", 1);
//                        intent.putExtra("interval", 1);
//                        intent.putExtra("window", 0);
//                        sendBroadcast(intent);
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }

            }
        };
        fristDataTimer.schedule(fristDataTask, 300 * 1000, 300 * 1000);

    }


    //收到后台消息请求广告
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void adverupdataevent(AdverUpdataEvent event) {
        AdvertUtil.requestAdvert(this, true);
        initBanner();
    }


    //上报整机数据
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void HttpUpdataEvent(HttpUpdataEvent event) {

        //HTTP上报数据
        try {
            byte[] allData = MyApplication.getInstance().getReceiveUploadAll().getAllData();
            if (allData != null) {
                initReport();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    //广播收到的MQTT状态
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void MqttStatusEvent2(MqttStatusEvent2 event) {
        String status = event.getMqttStatus().toString();
        if (status.equals("LOST")) {
            tvMqtt.setText(" LOST");
            //隐藏导航栏,显示状态栏
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_VISIBLE);
        } else if (status.equals("CONNECTING")) {
            tvMqtt.setText("CONNECTING...");
            //隐藏导航栏,显示状态栏
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_VISIBLE);
        } else if (status.equals("CONNECTED")) {
            tvMqtt.setText(" CONNECTED");
            if (!isConfig) {
                try {
                    AdvertUtil.requestAdvert(MainActivity.this, true);
                    //清除保存的配置文件
                    PreferencesUtils.clearPreferences(MyApplication.getInstance());
                    getConfigurationFile();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                isConfig = true;
            }

            //隐藏导航栏,隐藏状态栏
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void ShowDialogEvent(ShowDialogEvent event) {
        LayerUtil.showLoadingSpinner(this, "正在上传日志，请稍等...");
    }


    //归还设备并发送命令给硬件
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void GiveBackPowerEvent(GiveBackPowerEvent event) throws Exception {
        String hexs = ByteUtils.to16Hexs(event.getBytes());
        Log.i("GiveBackPowerEvent", "GiveBackPowerEvent: " + hexs);
        GiveBackPower power = new GiveBackPower(event.getBytes());
        GiveBackSendData giveBackSendData = new GiveBackSendData(0x41, power.getSenddata());
        byte[] bytes = giveBackSendData.getBytes();
        SerialPortService.getInstance().sendMessage(bytes);
        SerialPortService2.getInstance().sendMessage(bytes);

        //归还成功发送信息给后台
        giveBack(power);
    }

    //本地按钮刷新广告
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void AdavterEvent(AdavterEvent event) {
        initBanner();
    }

    private void giveBack(GiveBackPower power) throws Exception {

        int sn = SerialPortData.getJavaInt(power.getData2());
        int data3 = power.getData3();

        Log.i(TAG, "giveBack: " + data3);
        if ((sn > 0 && data3 == 1)) {

            String imei = PhoneUtil.getIMEI(this);
            Map map = new HashMap<>();
            map.put("rentboxSN", imei);
            map.put("singleSN", sn);
            map.put("hole", power.getdata());

            String sign = SignUtils.getSign(map);
            final Response.Listener<JSONObject> listener = new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    Toast.makeText(mApplication, "Return success", Toast.LENGTH_SHORT).show();
                    Log.i("response", "onResponse: " + response.toString());
                    BankLogBean bankLogBean = new BankLogBean("服务器归还成功");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                }
            };
            Response.ErrorListener error = new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    if (!ClientConfig.IOT_NEW_LOG) {
                        Toast.makeText(MainActivity.this, error.toString(), Toast.LENGTH_SHORT).show();

                        BankLogBean bankLogBean = new BankLogBean("服务器归还失败");
                        EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                    }
                }
            };

            if (power.getBytes() != null) {
                power.getBytes();
                String url = String.format(ClientConfig.HTTP_ORDER_RETURN, imei, sn, power.getdata(), sign);

                Log.i("giveBackgiveBack", "giveBack: " + url);
                JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, listener, error);
                request.setShouldCache(false);
                request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); //20秒超时
                MyApplication.getInstance().getRequestQueue().add(request);
            }
        }

        try {
            log.debug("HTTP归还" + sn);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    //广播获取到的QR和QRID
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void MqttStatusEvent(MqttStatusEvent event) {
        try {
            String qrcodes = "";
            String data = event.getData();
            int qrcodeIds = event.getQrcodeId();
            String s = LogUtils.readQrcode();
            if (s == null) {
                qrcodes = data;
            } else {
                qrcodes = s;
            }
            code = qrcodes;

            tvStatus.setText("");
            Log.i(TAG, "MqttStatusEvent: " + qrcodes);
            if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
                qrcode.setVisibility(View.VISIBLE);
                Bitmap bitmap = QRCodeUtil.createQRImage(qrcodes, 240, 240, null);
                qrcode.setImageBitmap(bitmap);


                try {
                    tv_num.setVisibility(View.VISIBLE);
                    tv_num.setText(qrcodeIds + "");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
                qrcode.setVisibility(View.VISIBLE);
                Bitmap bitmap = QRCodeUtil.createQRImage(qrcodes, 240, 240, null);
                qrcode.setImageBitmap(bitmap);

                try {
                    tv_num.setVisibility(View.VISIBLE);
                    tv_num.setText(qrcodeIds + "");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
                qrcode.setVisibility(View.VISIBLE);
                Bitmap bitmap = QRCodeUtil.createQRImage(qrcodes, 240, 240, null);
                qrcode.setImageBitmap(bitmap);

                try {
                    tv_num.setVisibility(View.VISIBLE);
                    tv_num.setText(qrcodeIds + "");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                int code = PreferencesUtils.getInt(mApplication, "qrcodeid", 1);
                if (qrcodeIds == 0 && code == 0) {
                    Bitmap bitmap = QRCodeUtil.createQRImage(qrcodes, 120, 120, null);
                    qrcode.setImageBitmap(bitmap);
                } else {
                    qrcode.setVisibility(View.GONE);
                }
                /*Bitmap bitmap = QRCodeUtil.createQRImage(PhoneUtil.getIMEI(this), 120, 120, null);
                qrcode.setImageBitmap(bitmap);
                qrcode.setVisibility(View.VISIBLE);*/
            }

            tvImei.setText(PhoneUtil.getIMEI(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void UploadLogEvent(UploadVideoEvent event) {
        DownVideo(event.getPath());
    }

    private void DownVideo(String videourl) {

        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo2";
        String path2 = Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo";
        final ProgressDialog dialog = new ProgressDialog(getApplicationContext());
        DownloadUtils.getInstance().download(videourl, path, new DownloadUtils.OnDownloadListener() {
            @Override
            public void onBefore() {
//                dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
//                dialog.setProgress(0);
//                StringBuffer msg = new StringBuffer("发现新媒体文件");
//                dialog.setTitle(msg.toString());
//                dialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
//                dialog.setCancelable(true);
//                dialog.show();
            }

            @Override
            public void onFinish() {
            }

            @Override
            public void onDownloadSuccess(String fileName, String md5) {
                LayerUtil.showToast("下载成功");
                LogUtils.copyFileToDir(fileName, path2);
//                startActivity(new Intent(MainActivity.this, BootBroadCastActivity.class));
                EventBus.getDefault().post(new PlayVideoEvent());
            }

            @Override
            public void onDownloading(int progress) {
            }

            @Override
            public void onDownloadFailed(Exception ex) {
                LayerUtil.showToast("下载失败");
            }
        });
    }


    //跳转到播放视频
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void PlayVideoEvent(PlayVideoEvent event) {
        try {
            List<String> videoFile = LogUtils.getVideoFile();
            String[] array = (String[]) videoFile.toArray(new String[videoFile.size()]);
            if (array.length > 0) {
                boolean Isopenactivity = ActivityUtils.isForeground(MainActivity.this, "BootBroadCastActivity");
                if (!Isopenactivity) {
                    startActivity(new Intent(MainActivity.this, BootBroadCastActivity.class));
                }
            } else {
                boolean Isopenactivity = ActivityUtils.isForeground(MainActivity.this, "BootBroadCastActivity");
                if (Isopenactivity) {
                    BootBroadCastActivity.mActivity.finish();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    protected void onStart() {
        super.onStart();

        SerialportUtils.startSerialport();
        //开启服务
        startService(new Intent(MyApplication.getInstance(), TimeService.class));
        startService(new Intent(MyApplication.getInstance(), RebootService.class));
        startService(new Intent(MyApplication.getInstance(), IoService.class));
    }

    @Override
    protected void onDestroy() {
        EventBus.getDefault().unregister(this);
        MqttService.getInstance().stop();
        SerialPortService.getInstance().closeSerialPort();
        SerialPortService2.getInstance().closeSerialPort();

        if (apnTimer != null) {
            apnTimer.cancel();
            apnTimer.purge();
            apnTimer = null;
        }


        if (fristDataTimer != null) {
            fristDataTimer.cancel();
            fristDataTimer.purge();
            fristDataTimer = null;
        }
        stopService(new Intent(MyApplication.getInstance(), IoService.class));
        stopService(new Intent(MyApplication.getInstance(), TimeService.class));
        stopService(new Intent(MyApplication.getInstance(), RebootService.class));
        stopService(new Intent(MyApplication.getInstance(), ConfigService.class));
        stopService(new Intent(MyApplication.getInstance(), DefaultConfigService.class));

        if (mCountDownTimerReport != null) {
            mCountDownTimerReport.cancel();
            mCountDownTimerReport = null;
        }

        if (mCountDownTimer != null) {
            mCountDownTimer.cancel();
            mCountDownTimer = null;
        }

        PreferencesUtils.clearPreferences(MyApplication.getInstance());
        super.onDestroy();
    }


    List<AdvertInfo> advertInfos = null;

    public List<AdvertInfo> getAdvertInfos() {
        return advertInfos;
    }

    private void initBanner() {
        try {
            advertInfos = AdvertUtil.getAdvertInfos();
        } catch (IOException e) {
            Log.e(TAG, "广告加载失败", e);
        }
        if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
            //设置系统内置图片
            if (advertInfos == null || advertInfos.size() == 0) {
                upimage.setAutoPlayAble(false);
                upimage.setAdapter(new BGABannerLocalAdapter(this));

                BGALocalImageSize localImageSize = new BGALocalImageSize(1080, 1920, 1080, 1920);

                List<View> views = new ArrayList<>();
                views.add(BGABannerUtil.getItemImageView(MainActivity.this, R.drawable.h_no_image, localImageSize, ImageView.ScaleType.CENTER_CROP));
                upimage.setData(views);
                upimage.setAutoPlayAble(false);

            } else {
                upimage.setAutoPlayAble(advertInfos.size() == 1 ? false : true);
                upimage.setAdapter(new BGABannerNetworkAdapter(this));
                upimage.setData(advertInfos, null);
            }

        } else if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
            //设置系统内置图片
            if (advertInfos == null || advertInfos.size() == 0) {
                upimage.setAutoPlayAble(false);
                upimage.setAdapter(new BGABannerLocalAdapter(this));

                BGALocalImageSize localImageSize = new BGALocalImageSize(1080, 240, 1080, 240);

                List<View> views = new ArrayList<>();
                views.add(BGABannerUtil.getItemImageView(MainActivity.this, R.drawable.h_no_image, localImageSize, ImageView.ScaleType.CENTER_CROP));
                upimage.setData(views);
                upimage.setAutoPlayAble(false);

            } else {
                upimage.setAutoPlayAble(advertInfos.size() == 1 ? false : true);
                upimage.setAdapter(new BGABannerNetworkAdapter(this));
                upimage.setData(advertInfos, null);
            }

        } else if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
            //设置系统内置图片
            if (advertInfos == null || advertInfos.size() == 0) {
                upimage.setAutoPlayAble(false);
                upimage.setAdapter(new BGABannerLocalAdapter(this));

                BGALocalImageSize localImageSize = new BGALocalImageSize(1080, 1920, 1080, 1920);

                List<View> views = new ArrayList<>();
                views.add(BGABannerUtil.getItemImageView(MainActivity.this, R.drawable.h_no_image, localImageSize, ImageView.ScaleType.CENTER_CROP));
                upimage.setData(views);
                upimage.setAutoPlayAble(false);

            } else {
                upimage.setAutoPlayAble(advertInfos.size() == 1 ? false : true);
                upimage.setAdapter(new BGABannerNetworkAdapter(this));
                upimage.setData(advertInfos, null);
            }

        } else {
            //设置系统内置图片
            if (advertInfos == null || advertInfos.size() == 0) {
                upimage.setAutoPlayAble(false);
                upimage.setAdapter(new BGABannerLocalAdapter(this));

                BGALocalImageSize localImageSize = new BGALocalImageSize(720, 1280, 720, 1280);

                List<View> views = new ArrayList<>();
                views.add(BGABannerUtil.getItemImageView(MainActivity.this, R.drawable.w_no_image, localImageSize, ImageView.ScaleType.CENTER_CROP));
                upimage.setData(views);
                upimage.setAutoPlayAble(false);
            } else {
                upimage.setAutoPlayAble(advertInfos.size() == 1 ? false : true);
                upimage.setAdapter(new BGABannerNetworkAdapter(this));
                upimage.setData(advertInfos, null);

            }
        }
    }


    //半小时上报硬件数据
    private void initReport() throws Exception {
        String rentboxSN = PhoneUtil.getIMEI(this);
        Map map = new HashMap<>();
        NetDBMUtils.getCurrentNetDBM(this);

        int intent = PreferencesUtils.getInt(this, "signal", -1);
        String wifi = NetDBMUtils.GetNetworkType(MainActivity.this);
        String signal = "";

        if (wifi.contains("WIFI")) {
            signal = wifi;
        } else {
            if (wifi.contains("4G:") || wifi.equals("4G:")) {
                signal = wifi + intent;
            } else {
                signal = "4G:" + intent;
            }
        }

        map.put("rentboxSN", rentboxSN);
        map.put("signal", signal);
        map.put("io", 0);
        String sign = SignUtils.getSign(map);


        final Response.Listener<JSONObject> listener = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Toast.makeText(mApplication, "Data reported successfully", Toast.LENGTH_SHORT).show();
                Log.i("responseresponse", "onResponse: " + response.toString());
            }
        };
        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(MainActivity.this, error.toString() + error.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "onErrorResponse: " + error.toString(), error);
            }
        };

        String url = String.format(ClientConfig.HTTP_CLIENT_REPORT, rentboxSN, signal, 0, sign);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, listener, error) {
            @Override
            public byte[] getBody() {
                byte[] allData = MyApplication.getInstance().getReceiveUploadAll().getAllData();
                String hexs = ByteUtils.to16Hexs(allData);
                Log.i("bingbing", "HTTP整机上报的数据: " + hexs);
                return allData;
            }


            @Override
            public String getBodyContentType() {
                return "application/octet-stream";
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); //20秒超时
        MyApplication.getInstance().getRequestQueue().add(request);
    }


    //开机获取配置文件
    private void getConfigurationFile() throws Exception {
        /**
         rentboxSN
         dRotationEnable    是否打开轮训充,0是关闭，非0是打开
         dRotationNumber    打开轮训充的个数
         dRotationRefer     机芯自检的时间
         dAreaConfig        区域码 （0x0E）
         dHeadConfig        头码 （2B）
         dMotorEnable       电池阀检测（开）
         sign               校验
         */

        String rentboxSN = PhoneUtil.getIMEI(this);
        String sign = "";
        String config = "";
        Map map = new HashMap<>();
        try {
            config = LogUtils.readConfig("_CONFIG");
            JSONObject data2 = new JSONObject(config);
            if (!config.isEmpty() || !config.equals("")) {
                map.put("rentboxSN", rentboxSN);
                map.put("dRotationRefer", data2.optString("dRotationRefer", null));
                map.put("dHeadConfig", data2.optString("dHeadConfig", null));
                map.put("dRotationNumber", data2.optString("dRotationNumber", null));
                map.put("dRotationEnable", data2.optString("dRotationEnable", null));
                map.put("dMotorEnable", data2.optString("dMotorEnable", null));
                map.put("dAreaConfig", data2.optString("dAreaConfig", null));
            } else {
                map.put("rentboxSN", rentboxSN);
                map.put("dRotationRefer", 15);
                map.put("dHeadConfig", 43);
                map.put("dRotationNumber", 5);
                map.put("dRotationEnable", 1);
                map.put("dMotorEnable", 1);
                map.put("dAreaConfig", 27);
            }
        } catch (Exception e) {
            map.put("rentboxSN", rentboxSN);
            map.put("dRotationRefer", 15);
            map.put("dHeadConfig", "2B");
            map.put("dRotationNumber", 5);
            map.put("dRotationEnable", 1);
            map.put("dMotorEnable", 1);
            map.put("dAreaConfig", 27);
            e.printStackTrace();
        }

        sign = SignUtils.getSign(map);
        Response.Listener<JSONObject> listener = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.toString());
                    Log.i("bingbing", response.toString());
                    if (jsonObject.optString("data", null) != null || TextUtils.isEmpty(jsonObject.optString("data", null))) {
                        String data1 = jsonObject.optString("data", null);
                        if (!data1.equals("")) {
                            JSONObject data2 = new JSONObject(data1);
                            String dRotationRefer = data2.optString("dRotationRefer", null);
                            String dHeadConfig = data2.optString("dHeadConfig", null);
                            String dRotationNumber = data2.optString("dRotationNumber", null);
                            String dRotationEnable = data2.optString("dRotationEnable", null);
                            String dMotorEnable = data2.optString("dMotorEnable", null);
                            String dAreaConfig = data2.optString("dAreaConfig", null);

                            if (!dRotationRefer.equals("")
                                    && !dHeadConfig.equals("")
                                    && !dRotationNumber.equals("")
                                    && !dRotationEnable.equals("")
                                    && !dMotorEnable.equals("")
                                    && !dAreaConfig.equals("")) {

                                LogUtils.saveConfig(data1, "_CONFIG");

                                ConfigBean configBean = new ConfigBean(dRotationRefer, dHeadConfig, dRotationNumber, dRotationEnable, dMotorEnable, dAreaConfig);
                                MyApplication.getInstance().setConfigBean(configBean);

                                startService(new Intent(MainActivity.this, ConfigService.class));
                                //判断服务是否在运行
                                Boolean defaultConfigService = ActivityUtils.isServiceRunning(MyApplication.getInstance(), "DefaultConfigService");
                                if (defaultConfigService) {
                                    stopService(new Intent(MainActivity.this, DefaultConfigService.class));
                                }
                            }
                        } else {
                            try {
                                String configData2 = LogUtils.readConfig("_CONFIG");
                                if (!configData2.isEmpty() || !configData2.equals("")) {
                                    JSONObject jsonObject1 = new JSONObject(configData2);
                                    ConfigBean configBean = new ConfigBean(jsonObject1.optString("dRotationRefer", null)
                                            , jsonObject1.optString("dHeadConfig", null)
                                            , jsonObject1.optString("dRotationNumber", null)
                                            , jsonObject1.optString("dRotationEnable", null)
                                            , jsonObject1.optString("dMotorEnable", null)
                                            , jsonObject1.optString("dAreaConfig", null));
                                    MyApplication.getInstance().setConfigBean(configBean);

                                    startService(new Intent(MainActivity.this, ConfigService.class));
                                    //判断服务是否在运行
                                    Boolean defaultConfigService = ActivityUtils.isServiceRunning(MyApplication.getInstance(), "DefaultConfigService");
                                    if (defaultConfigService) {
                                        stopService(new Intent(MainActivity.this, DefaultConfigService.class));
                                    }
                                } else {
                                    startService(new Intent(MainActivity.this, DefaultConfigService.class));
                                }
                            } catch (Exception e) {
                                startService(new Intent(MainActivity.this, DefaultConfigService.class));
                                e.printStackTrace();
                            }
                        }
                    } else {
                        try {
                            String configData2 = LogUtils.readConfig("_CONFIG");
                            if (!configData2.isEmpty() || !configData2.equals("")) {
                                JSONObject jsonObject1 = new JSONObject(configData2);
                                ConfigBean configBean = new ConfigBean(jsonObject1.optString("dRotationRefer", null)
                                        , jsonObject1.optString("dHeadConfig", null)
                                        , jsonObject1.optString("dRotationNumber", null)
                                        , jsonObject1.optString("dRotationEnable", null)
                                        , jsonObject1.optString("dMotorEnable", null)
                                        , jsonObject1.optString("dAreaConfig", null));
                                MyApplication.getInstance().setConfigBean(configBean);

                                startService(new Intent(MainActivity.this, ConfigService.class));
                                //判断服务是否在运行
                                Boolean defaultConfigService = ActivityUtils.isServiceRunning(MyApplication.getInstance(), "DefaultConfigService");
                                if (defaultConfigService) {
                                    stopService(new Intent(MainActivity.this, DefaultConfigService.class));
                                }
                            } else {
                                startService(new Intent(MainActivity.this, DefaultConfigService.class));
                            }
                        } catch (Exception e) {
                            startService(new Intent(MainActivity.this, DefaultConfigService.class));
                        }
                    }
                } catch (Exception e) {
                    //如果请求失败，直接打开默认
                    try {
                        String configData2 = LogUtils.readConfig("_CONFIG");
                        if (!configData2.isEmpty() || !configData2.equals("")) {
                            JSONObject jsonObject1 = new JSONObject(configData2);
                            ConfigBean configBean = new ConfigBean(jsonObject1.optString("dRotationRefer", null)
                                    , jsonObject1.optString("dHeadConfig", null)
                                    , jsonObject1.optString("dRotationNumber", null)
                                    , jsonObject1.optString("dRotationEnable", null)
                                    , jsonObject1.optString("dMotorEnable", null)
                                    , jsonObject1.optString("dAreaConfig", null));
                            MyApplication.getInstance().setConfigBean(configBean);

                            startService(new Intent(MainActivity.this, ConfigService.class));
                            //判断服务是否在运行
                            Boolean defaultConfigService = ActivityUtils.isServiceRunning(MyApplication.getInstance(), "DefaultConfigService");
                            if (defaultConfigService) {
                                stopService(new Intent(MainActivity.this, DefaultConfigService.class));
                            }
                        } else {
                            startService(new Intent(MainActivity.this, DefaultConfigService.class));
                        }
                    } catch (Exception e2) {
                        startService(new Intent(MainActivity.this, DefaultConfigService.class));
                        e2.printStackTrace();
                    }
                    e.printStackTrace();
                }
            }
        };
        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                startService(new Intent(MainActivity.this, DefaultConfigService.class));
            }
        };

        String url = "";
        try {
            String config2 = LogUtils.readConfig("_CONFIG");
            if (!config2.isEmpty() || !config2.equals("")) {
                JSONObject configData = new JSONObject(config);
                map.put("dRotationRefer", configData.optString("dRotationRefer", null));
                map.put("dHeadConfig", configData.optString("dHeadConfig", null));
                map.put("dRotationNumber", configData.optString("dRotationNumber", null));
                map.put("dRotationEnable", configData.optString("dRotationEnable", null));
                map.put("dMotorEnable", configData.optString("dMotorEnable", null));
                map.put("dAreaConfig", configData.optString("dAreaConfig", null));
                url = String.format(ClientConfig.HTTP_CLIENT_CONFIG
                        , rentboxSN
                        , configData.optString("dRotationRefer", null)
                        , configData.optString("dHeadConfig", null)
                        , configData.optString("dRotationNumber", null)
                        , configData.optString("dRotationEnable", null)
                        , configData.optString("dMotorEnable", null)
                        , configData.optString("dAreaConfig", null)
                        , sign);

            } else {
                url = String.format(ClientConfig.HTTP_CLIENT_CONFIG, rentboxSN, 15, 43, 5, 1, 1, 12, sign);
            }
        } catch (Exception e) {
            url = String.format(ClientConfig.HTTP_CLIENT_CONFIG, rentboxSN, 15, 43, 5, 1, 1, 12, sign);
            e.printStackTrace();
        }

        Log.i("bingbing", "getConfigurationFile: " + url);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, listener, error) {
            @Override
            public byte[] getBody() {
                Map<String, String> stringMap = new HashMap<>();

                String apn = "";
                List<APN> apnlist = ClientConfig.APNLIST;
                for (APN apn1 : apnlist) {
                    apn = apn1.getApn();
                }

                stringMap.put("APN", apn);
                stringMap.put("soft", ClientConfig.CLIENT_TYPE.getName() + "-V" + VersionCodeUtils.getVersionCode(MainActivity.this));
                stringMap.put("hard", "");
                stringMap.put("CRC16", "");
                stringMap.put("EC20_Mead", "");
                stringMap.put("EC20_Type", "");
                stringMap.put("EC20_Version", Build.MANUFACTURER.toLowerCase());
                JSONObject jsonObject = new JSONObject(stringMap);
                Log.i("bingbing", "getBody: " + jsonObject.toString());
                return jsonObject.toString().getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/octet-stream";
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(30 * 1000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MyApplication.getInstance().getRequestQueue().add(request);
    }


    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        try {
            @SuppressLint("WrongConstant") Object service = getSystemService("statusbar");
            Class<?> statusbarManager = Class.forName("android.app.StatusBarManager");
            Method test = statusbarManager.getMethod("collapse");
            test.invoke(service);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    //升级过程日志
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void DownloadEvent(DownloadEvent event) throws Exception {
        int updateVersion = 0;
        if (event.getVersion() == 3) {
            updateVersion = 3;
        } else if (event.getVersion() == 4) {
            updateVersion = 4;
        } else if (event.getVersion() == 5) {
            updateVersion = 5;
        }

        upimage.setVisibility(View.INVISIBLE);
        Tvdownload.setVisibility(View.VISIBLE);
        Tvdownload.setText(event.getLog());
        DataBean dataBean = MyApplication.getInstance().getDataBean();

        byte[] bytes = ByteUtils.getUpdateFile2(dataBean.getFileName());
        int length = bytes.length;
        String s = dataBean.getFileName().replaceAll(".bin", "");
        String[] split1 = s.split("_");
        String version = split1[1].substring(split1[1].length() - 3, split1[1].length());
        String CRC = split1[2].substring(split1[2].length() - 4, split1[2].length());
        int[] intsCRC = ByteUtils.getInts(CRC);
        int[] intsLength = ByteUtils.getInts(ByteUtils.to16Hex(length));
        int[] data = new int[]{0X53, 0X22, 0X05, 0X00};
        int[] allInts = ByteUtils.getAllInts(SerialPortData.getMcuInt(Integer.parseInt(ByteUtils.to16Hex(ByteUtils.toUnsignedInt(version))), 1), intsLength, intsCRC, data);
        UpdateBean updateBean = new UpdateBean(updateVersion, allInts);

        try {
            SerialPortService.getInstance().sendMessage(updateBean.getBytes());
            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    //升级过程日志
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void DownloadEvent2(DownloadEvent2 event) throws Exception {
        int updateVersion = 0;
        if (event.getVersion() == 3) {
            updateVersion = 3;
        } else if (event.getVersion() == 4) {
            updateVersion = 4;
        } else if (event.getVersion() == 5) {
            updateVersion = 5;
        }

        upimage.setVisibility(View.INVISIBLE);
        Tvdownload.setVisibility(View.VISIBLE);
        Tvdownload.setText(event.getLog());
        DataBean2 dataBean2 = MyApplication.getInstance().getDataBean2();

        byte[] bytes = ByteUtils.getUpdateFile2(dataBean2.getFileName());
        int length = bytes.length;
        String s = dataBean2.getFileName().replaceAll(".bin", "");
        String[] split1 = s.split("_");
        String version = split1[1].substring(split1[1].length() - 3, split1[1].length());
        String CRC = split1[2].substring(split1[2].length() - 4, split1[2].length());
        int[] intsCRC = ByteUtils.getInts(CRC);
        int[] intsLength = ByteUtils.getInts(ByteUtils.to16Hex(length));
        int[] data = new int[]{0X53, 0X22, 0X05, 0X00};
        int[] allInts = ByteUtils.getAllInts(SerialPortData.getMcuInt(Integer.parseInt(ByteUtils.to16Hex(ByteUtils.toUnsignedInt(version))), 1), intsLength, intsCRC, data);
        UpdateBean updateBean = new UpdateBean(updateVersion, allInts);

        try {
            SerialPortService2.getInstance().sendMessage(updateBean.getBytes());
            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void UpdateEventSerialport(UpdateEventSerialport event) throws Exception {

        int updateVersion = 0;
        if (event.getVersion() == 3) {
            updateVersion = 3;
        } else if (event.getVersion() == 4) {
            updateVersion = 4;
        } else if (event.getVersion() == 5) {
            updateVersion = 5;
        }

        UpdateSuccessBean updateSuccessBean = event.getUpdateSuccessBean();
        int result = updateSuccessBean.getResult();
//        if (result == 0X0B) {
//            //机柜升级成功
//            upimage.setVisibility(View.VISIBLE);
//            Tvdownload.setVisibility(View.GONE);
//            burnindex = 0;
//            MyApplication.getInstance().setIsUpdate(false);
//
//
//            if (updateVersion == 3){
//                //升级机器
//                UpdateUtils.UpdateBigMachine();
//            }else if (updateVersion == 4){
//                MyApplication.getInstance().setIsUpdate(false);
//                LayerUtil.showToast("机器升级完成");
//            }else if (updateVersion == 5){
//                MyApplication.getInstance().setIsUpdate(false);
//                LayerUtil.showToast("机器升级完成");
//            }
//            return;
//        }
//
//        if (result == 0X09) {
//            //机柜升级失败
//            upimage.setVisibility(View.VISIBLE);
//            Tvdownload.setVisibility(View.GONE);
//            burnindex = 0;
//            MyApplication.getInstance().setIsUpdate(false);
//            LayerUtil.showToast("机器升级失败,请重试...");
//            return;
//        }


        Tvdownload.setText(event.getLog());
        int[] length = new int[]{0X40, 0X00, 0X00, 0X00};
        DataBean2 dataBean2 = MyApplication.getInstance().getDataBean2();
        byte[] bytes = ByteUtils.getUpdateFile2(dataBean2.getFileName());
        int length1 = bytes.length;
        byte[] subarray = ArrayUtils.subarray(bytes, 0, 64);

        String hexs = ByteUtils.to16Hexs(subarray);
        Log.i("bingbing", "截取的byte: " + length1 + "===" + hexs);

        TestUpdateBean updateBean = new TestUpdateBean(updateVersion, length, ByteUtils.toUnsignedInts(subarray));
        try {
            byte[] bytes1 = updateBean.getBytes();
            Log.i("bingbing", "准备发送的byte: " + ByteUtils.to16Hexs(bytes1));
            SerialPortService2.getInstance().sendMessage(updateBean.getBytes());
            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void UpdateEvent(UpdateEvent event) throws Exception {

        int updateVersion = 0;
        if (event.getVersion() == 3) {
            updateVersion = 3;
        } else if (event.getVersion() == 4) {
            updateVersion = 4;
        } else if (event.getVersion() == 5) {
            updateVersion = 5;
        }

        UpdateSuccessBean updateSuccessBean = event.getUpdateSuccessBean();
        int result = updateSuccessBean.getResult();
//        if (result == 0X0B) {
//            //机柜升级成功
//            upimage.setVisibility(View.VISIBLE);
//            Tvdownload.setVisibility(View.GONE);
//            burnindex = 0;
//            MyApplication.getInstance().setIsUpdate(false);
//
//
//            if (updateVersion == 3){
//                //升级机器
//                UpdateUtils.UpdateBigMachine();
//            }else if (updateVersion == 4){
//                MyApplication.getInstance().setIsUpdate(false);
//                LayerUtil.showToast("机器升级完成");
//            }else if (updateVersion == 5){
//                MyApplication.getInstance().setIsUpdate(false);
//                LayerUtil.showToast("机器升级完成");
//            }
//            return;
//        }
//
//        if (result == 0X09) {
//            //机柜升级失败
//            upimage.setVisibility(View.VISIBLE);
//            Tvdownload.setVisibility(View.GONE);
//            burnindex = 0;
//            MyApplication.getInstance().setIsUpdate(false);
//            LayerUtil.showToast("机器升级失败,请重试...");
//            return;
//        }


        Tvdownload.setText(event.getLog());
        int[] length = new int[]{0X40, 0X00, 0X00, 0X00};
        DataBean dataBean = MyApplication.getInstance().getDataBean();
        byte[] bytes = ByteUtils.getUpdateFile2(dataBean.getFileName());
        int length1 = bytes.length;
        byte[] subarray = ArrayUtils.subarray(bytes, 0, 64);

        String hexs = ByteUtils.to16Hexs(subarray);
        Log.i("bingbing", "截取的byte: " + length1 + "===" + hexs);

        TestUpdateBean updateBean = new TestUpdateBean(updateVersion, length, ByteUtils.toUnsignedInts(subarray));
        try {
            SerialPortService.getInstance().sendMessage(updateBean.getBytes());
            byte[] bytes1 = updateBean.getBytes();
            Log.i("bingbing", "准备发送的byte: " + ByteUtils.to16Hexs(bytes1));
            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private int pageSize = 64;
    private int burnindex = 0;

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void UpdateEvent2(UpdateEvent2 event) throws Exception {
        int updateVersion = 0;
        if (event.getVersion() == 3) {
            updateVersion = 3;
        } else if (event.getVersion() == 4) {
            updateVersion = 4;
        } else if (event.getVersion() == 5) {
            updateVersion = 5;
        }


        Tvdownload.setText(event.getLog());
        burnindex++;
        int begin = burnindex * pageSize;
        int end = (burnindex + 1) * pageSize;
        DataBean dataBean = MyApplication.getInstance().getDataBean();
        byte[] bytes = ByteUtils.getUpdateFile2(dataBean.getFileName());

//        UpdateSuccessBean updateSuccessBean = event.getUpdateSuccessBean();

//        int result = updateSuccessBean.getResult();

//        if (result == 0X0B) {
//            //机柜升级成功
//            upimage.setVisibility(View.VISIBLE);
//            Tvdownload.setVisibility(View.GONE);
//            burnindex = 0;
//            MyApplication.getInstance().setIsUpdate(false);
//
//
//            if (updateVersion == 3){
//                //升级机器
//                UpdateUtils.UpdateBigMachine();
//            }else if (updateVersion == 4){
//                MyApplication.getInstance().setIsUpdate(false);
//                LayerUtil.showToast("机器升级完成");
//            }else if (updateVersion == 5){
//                MyApplication.getInstance().setIsUpdate(false);
//                LayerUtil.showToast("机器升级完成");
//            }
//            return;
//        }
//
//        if (result == 0X09) {
//            //机柜升级失败
//            upimage.setVisibility(View.VISIBLE);
//            Tvdownload.setVisibility(View.GONE);
//            burnindex = 0;
//            MyApplication.getInstance().setIsUpdate(false);
//            LayerUtil.showToast("机器升级失败,请重试...");
//            return;
//        }

        int bytelLength;
        if (bytes.length % pageSize == 0) {
            bytelLength = bytes.length / pageSize;
        } else {
            bytelLength = (bytes.length / pageSize) + 1;
        }
        if (bytelLength == (burnindex)) {
            //数据发送完成
            upimage.setVisibility(View.VISIBLE);
            Tvdownload.setVisibility(View.GONE);
            burnindex = 0;
            MyApplication.getInstance().setIsUpdate(false);
            LayerUtil.showToast("机器发送完升级指令");

            UpdateUtils.UpdateMachine2();
            return;
        }

        if (bytes == null || bytes.length == 0) return;
        if (bytes.length > 2055) {
            byte[] bytes1 = ByteStringUtil_Cb.hexStrToByteArray(CRC3_Cb.intToHex(bytes.length));
            String s = ByteUtils.to16Hexs(bytes1);
            Log.i("bingbing", "./////////////////////////////" + s);
            List<Byte> temps = new ArrayList<>();
            for (byte aByte : bytes1) {
                temps.add(aByte);
            }
            bytes[2048] = 0;
            bytes[2049] = 0;
            bytes[2050] = 0;
            bytes[2051] = 0;
            bytes[2052] = temps.get(1);
            bytes[2053] = temps.get(0);
            bytes[2054] = 0;
            bytes[2055] = 0;
        }

        byte[] subarray = ArrayUtils.subarray(bytes, begin, end);
        String hexs = ByteUtils.to16Hexs(subarray);
        if (hexs != null || hexs.length() > 0) {
            try {
                Log.i("bingbing", "截取的byte: " + burnindex + "//" + subarray.length + "===" + hexs);
                int[] length = new int[]{subarray.length, 0X00, 0X00, 0X00};

                TestUpdateBean updateBean = new TestUpdateBean(updateVersion, length, ByteUtils.toUnsignedInts(subarray));
                byte[] bytes1 = updateBean.getBytes();
                Log.i("bingbing", "准备发送的byte: " + ByteUtils.to16Hexs(bytes1));
                SerialPortService.getInstance().sendMessage(updateBean.getBytes());
                SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
            } catch (Exception e) {
                e.printStackTrace();
                Log.i("bingbing", "串口抛异常22222: " + e.toString());
            }
        }
    }


    private int pageSize2 = 64;
    private int burnindex2 = 0;

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void UpdateEventSerialport2(UpdateEventSerialport2 event) throws Exception {
        int updateVersion = 0;
        if (event.getVersion() == 3) {
            updateVersion = 3;
        } else if (event.getVersion() == 4) {
            updateVersion = 4;
        } else if (event.getVersion() == 5) {
            updateVersion = 5;
        }


        Tvdownload.setText(event.getLog());
        burnindex2++;
        int begin = burnindex2 * pageSize2;
        int end = (burnindex2 + 1) * pageSize2;
        DataBean2 dataBean2 = MyApplication.getInstance().getDataBean2();
        byte[] bytes = ByteUtils.getUpdateFile2(dataBean2.getFileName());

//        UpdateSuccessBean updateSuccessBean = event.getUpdateSuccessBean();

//        int result = updateSuccessBean.getResult();

//        if (result == 0X0B) {
//            //机柜升级成功
//            upimage.setVisibility(View.VISIBLE);
//            Tvdownload.setVisibility(View.GONE);
//            burnindex = 0;
//            MyApplication.getInstance().setIsUpdate(false);
//
//
//            if (updateVersion == 3){
//                //升级机器
//                UpdateUtils.UpdateBigMachine();
//            }else if (updateVersion == 4){
//                MyApplication.getInstance().setIsUpdate(false);
//                LayerUtil.showToast("机器升级完成");
//            }else if (updateVersion == 5){
//                MyApplication.getInstance().setIsUpdate(false);
//                LayerUtil.showToast("机器升级完成");
//            }
//            return;
//        }
//
//        if (result == 0X09) {
//            //机柜升级失败
//            upimage.setVisibility(View.VISIBLE);
//            Tvdownload.setVisibility(View.GONE);
//            burnindex = 0;
//            MyApplication.getInstance().setIsUpdate(false);
//            LayerUtil.showToast("机器升级失败,请重试...");
//            return;
//        }

        int bytelLength;
        if (bytes.length % pageSize2 == 0) {
            bytelLength = bytes.length / pageSize2;
        } else {
            bytelLength = (bytes.length / pageSize2) + 1;
        }
        if (bytelLength == (burnindex2)) {
            //数据发送完成
            upimage.setVisibility(View.VISIBLE);
            Tvdownload.setVisibility(View.GONE);
            burnindex2 = 0;
            MyApplication.getInstance().setIsUpdate(false);
            LayerUtil.showToast("机器发送完升级指令");
            return;
        }

        if (bytes == null || bytes.length == 0) return;
        if (bytes.length > 2055) {
            byte[] bytes1 = ByteStringUtil_Cb.hexStrToByteArray(CRC3_Cb.intToHex(bytes.length));
            String s = ByteUtils.to16Hexs(bytes1);
            Log.i("bingbing", "./////////////////////////////" + s);
            List<Byte> temps = new ArrayList<>();
            for (byte aByte : bytes1) {
                temps.add(aByte);
            }
            bytes[2048] = 0;
            bytes[2049] = 0;
            bytes[2050] = 0;
            bytes[2051] = 0;
            bytes[2052] = temps.get(1);
            bytes[2053] = temps.get(0);
            bytes[2054] = 0;
            bytes[2055] = 0;
        }

        byte[] subarray = ArrayUtils.subarray(bytes, begin, end);
        String hexs = ByteUtils.to16Hexs(subarray);
        if (hexs != null || hexs.length() > 0) {
            try {
                Log.i("bingbing", "截取的byte: " + burnindex2 + "//" + subarray.length + "===" + hexs);
                int[] length = new int[]{subarray.length, 0X00, 0X00, 0X00};

                TestUpdateBean updateBean = new TestUpdateBean(updateVersion, length, ByteUtils.toUnsignedInts(subarray));
                byte[] bytes1 = updateBean.getBytes();
                Log.i("bingbing", "准备发送的byte: " + ByteUtils.to16Hexs(bytes1));
                SerialPortService2.getInstance().sendMessage(updateBean.getBytes());
                SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
            } catch (Exception e) {
                e.printStackTrace();
                Log.i("bingbing", "串口抛异常22222: " + e.toString());
            }
        }
    }


    int updateIndex2 = 0;

    //升级过程日志
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void UpdateEvent3(UpdateEvent3 event) throws Exception {

        int updateVersion = 0;
        if (event.getVersion() == 3) {
            updateVersion = 3;
        } else if (event.getVersion() == 4) {
            updateVersion = 4;
        } else if (event.getVersion() == 5) {
            updateVersion = 5;
        }

        UpdateSuccessBean updateSuccessBean = event.getUpdateSuccessBean();
        int result = updateSuccessBean.getResult();

//        if (result == 0X0B) {
        //机柜升级成功
        upimage.setVisibility(View.VISIBLE);
        Tvdownload.setVisibility(View.GONE);
        burnindex = 0;
        MyApplication.getInstance().setIsUpdate(false);


        if (updateVersion == 3) {
            //升级机器
            LayerUtil.showToast("转接板升级完成");
            UpdateUtils.UpdateBigMachine();
        } else if (updateVersion == 4) {
            if (updateIndex2 == 0) {
                updateIndex2++;
                if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J)) {
                    UpdateUtils.UpdateMachine2();

                } else {
                    UpdateUtils.UpdatePinBoard2();
                }
            }


            try {
                ReceiveUpload io1 = MyApplication.getInstance().getReceiveUploadAll().getIo1();
                if (io1 == null) {
                    if (event.getUpdateSuccessBean().getParameter() >= 4) {
                        MyApplication.getInstance().setIsUpdate(false);
                    }
                }
            } catch (Exception e) {
                //第二个串口为空，直接打开没数据重启的动作
                if (event.getUpdateSuccessBean().getParameter() >= 4) {
                    MyApplication.getInstance().setIsUpdate(false);
                }
                e.printStackTrace();
            }


            LayerUtil.showToast("机器升级完成");
            startService(new Intent(MainActivity.this, IOService.class));
        } else if (updateVersion == 5) {
            MyApplication.getInstance().setIsUpdate(false);
            LayerUtil.showToast("机器升级完成");
        }
//            return;
//        }

//        if (result == 0X09) {
//            //机柜升级失败
//            upimage.setVisibility(View.VISIBLE);
//            Tvdownload.setVisibility(View.GONE);
//            burnindex = 0;
//            MyApplication.getInstance().setIsUpdate(false);
//            LayerUtil.showToast("机器升级失败,请重试...");
//            return;
//        }
    }


    int updateIndex = 0;

    //升级过程日志
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void UpdateEventSerialport3(UpdateEventSerialport3 event) throws Exception {

        int updateVersion = 0;
        if (event.getVersion() == 3) {
            updateVersion = 3;
        } else if (event.getVersion() == 4) {
            updateVersion = 4;
        } else if (event.getVersion() == 5) {
            updateVersion = 5;
        }

        UpdateSuccessBean updateSuccessBean = event.getUpdateSuccessBean();
        int result = updateSuccessBean.getResult();

//        if (result == 0X0B) {
        //机柜升级成功
        upimage.setVisibility(View.VISIBLE);
        Tvdownload.setVisibility(View.GONE);
        burnindex2 = 0;
        MyApplication.getInstance().setIsUpdate(false);

        if (updateVersion == 3) {
            //升级机器
            if (updateIndex == 0) {
                updateIndex++;
                UpdateUtils.UpdateBigMachine2();
            }
            LayerUtil.showToast("转接板升级完成");
        } else if (updateVersion == 4) {
            updateIndex = 0;

            if (event.getUpdateSuccessBean().getParameter() >= 4) {
                MyApplication.getInstance().setIsUpdate(false);
            }
            startService(new Intent(MainActivity.this, IOService.class));
            LayerUtil.showToast("机器升级完成");
        } else if (updateVersion == 5) {
            MyApplication.getInstance().setIsUpdate(false);
            LayerUtil.showToast("机器升级完成");
        }
//            return;
//        }

//        if (result == 0X09) {
//            //机柜升级失败
//            upimage.setVisibility(View.VISIBLE);
//            Tvdownload.setVisibility(View.GONE);
//            burnindex = 0;
//            MyApplication.getInstance().setIsUpdate(false);
//            LayerUtil.showToast("机器升级失败,请重试...");
//            return;
//        }
    }

//    int index = 0;
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    public void LogEvent1(LogEvent1 event) throws Exception {
//        if (index <= 1024) {
//            index++;
//            int[] ints = new int[]{0XA8, 0X00, 0X12, 0XA4, 0X10, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X92};
//            SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(ints));
//            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
//
////            LogBean logBean = new LogBean(event.getBytes());
////            log.debug("转接板日志: " + ByteUtils.to16Hexs(logBean.getLog()));
//        }
//    }

//    int index2 = 0;
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    public void LogEvent2(LogEvent2 event) throws Exception {
//        if (index2 <= 1024) {
//            index2++;
//            int[] ints = new int[]{0XA8, 0X00, 0X12, 0XA4, 0X10, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00, 0X92};
//            SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(ints));
//            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
//
////            LogBean logBean = new LogBean(event.getBytes());
////            log.debug("转接板日志/////////: " + ByteUtils.to16Hexs(logBean.getLog()));
//        }
//    }
}