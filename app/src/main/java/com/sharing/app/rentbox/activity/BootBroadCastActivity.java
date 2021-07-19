package com.sharing.app.rentbox.activity;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.R;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.client.ClientConfig;
import com.sharing.app.rentbox.event.MqttStatusEvent;
import com.sharing.app.rentbox.event.MqttStatusEvent2;
import com.sharing.app.rentbox.utils.LayerUtil;
import com.sharing.app.rentbox.utils.LogUtils;
import com.sharing.app.rentbox.utils.NavigationBarUtil;
import com.sharing.app.rentbox.utils.PhoneUtil;
import com.sharing.app.rentbox.utils.PreferencesUtils;
import com.sharing.app.rentbox.utils.QRCodeUtil;
import com.sharing.app.rentbox.utils.VersionCodeUtils;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONObject;

import java.util.List;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import cn.bingoogolapple.bgabanner.BGABanner;


public class BootBroadCastActivity extends AppCompatActivity implements SurfaceHolder.Callback {
    public static Activity mActivity;
    @BindView(R.id.surfaceview)
    SurfaceView surfaceview;
    @BindView(R.id.qrcode)
    ImageView qrcode;
    @BindView(R.id.tv_serialport)
    TextView tvSerialport;
    @BindView(R.id.tv_status)
    TextView tvStatus;
    @BindView(R.id.tv_mqtt)
    TextView tvMqtt;
    @BindView(R.id.tv_imei)
    TextView tvImei;
    @BindView(R.id.tv_version)
    TextView tvVersion;
    @BindView(R.id.tvBannerPointer)
    public TextView tvBannerPointer;
    @BindView(R.id.tv_sim)
    TextView tvSim;
    @BindView(R.id.power)
    TextView power;
    @BindView(R.id.msg)
    TextView msg;
    @BindView(R.id.tv_billing)
    TextView tv_billing;
    @BindView(R.id.tv_num)
    TextView tv_num;
    private MediaPlayer mMediaPlayer = null;
    private SurfaceHolder mSurfaceHolder;
    private int currentPosition = 0;
    private int index = 0;
    private MediaPlayer mMediaPlayer2 = null;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
            setContentView(R.layout.activity_bootbroadcast);
        } else if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
            setContentView(R.layout.activity_bootbroadcast);
        } else if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
            setContentView(R.layout.activity_bootbroadcast_mtk);
        } else {
            setContentView(R.layout.activity_minibootbroadcast);
        }

        ButterKnife.bind(this);
        mActivity = this;

        EventBus.getDefault().register(this);

        //获取二维码显示
        try {
            String readQrcode = LogUtils.readQrcode();
//            if (readQrcode != null && !readQrcode.equals("") && !readQrcode.contains("")) {
            if (!MyApplication.getInstance().getPlatform().equals(Platform.MTK6373) || !MyApplication.getInstance().getPlatform().equals(Platform.SC20J)) {
                qrcode.setVisibility(View.VISIBLE);
                Bitmap bitmap = QRCodeUtil.createQRImage(readQrcode, 240, 240, null);
                qrcode.setImageBitmap(bitmap);
            }
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }


        try {
            List<String> videoFile = LogUtils.getVideoFile();
            String[] array = (String[]) videoFile.toArray(new String[videoFile.size()]);
            if (array.length == 0) {
                finish();
            }
        } catch (Exception e) {
            finish();
            e.printStackTrace();
        }


        mSurfaceHolder = surfaceview.getHolder();
        mSurfaceHolder.addCallback(this);
        mMediaPlayer = new MediaPlayer();

        initEvent();
    }


    @Override
    public void surfaceCreated(SurfaceHolder surfaceHolder) {

        try {
            String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo/";
            List<String> videoFile = LogUtils.getVideoFile();
            String[] array = (String[]) videoFile.toArray(new String[videoFile.size()]);
            if (videoFile.size() > 0) {
                mMediaPlayer.setDisplay(mSurfaceHolder);
                play(currentPosition, path + array[0]);
            } else {
                finish();
            }
        } catch (Exception e) {
            finish();
            e.printStackTrace();
        }
    }


    @Override
    public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i1, int i2) {

    }

    @Override
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {

    }


    private void initEvent() {
        try {

            mMediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {

                    try {
                        index++;
                        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo/";
                        List<String> videoFile = LogUtils.getVideoFile();
                        String[] array = (String[]) videoFile.toArray(new String[videoFile.size()]);

                        if (index < videoFile.size()) {
                            mMediaPlayer.reset();
                            mMediaPlayer.setDisplay(mSurfaceHolder);
                            play(0, path + array[index]);
                        } else {
                            index = 0;
                            mMediaPlayer.reset();
                            mMediaPlayer.setDisplay(mSurfaceHolder);
                            play(0, path + array[index]);
                        }

                        if (videoFile.size() == 0) {
                            finish();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        finish();
                    }

                }
            });


            mMediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer mediaPlayer, int i, int i1) {
                    finish();
                    return false;
                }
            });

            //获取版本号
            tvVersion.setText("V" + VersionCodeUtils.getVersionCode(this) + " ");


            //设置IMEI号
            try {
                tvImei.setText(PhoneUtil.getIMEI(BootBroadCastActivity.this) + "");
            } catch (Exception e) {
                e.printStackTrace();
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
            //隐藏导航栏,隐藏状态栏
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN);
        }
    }


    //广播获取到的QR和QRID
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void MqttStatusEvent(MqttStatusEvent event) {
        String qrcodes = event.getData();
        int qrcodeIds = event.getQrcodeId();
        tvStatus.setText("");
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
            if (qrcodeIds == 0) {
                Bitmap bitmap = QRCodeUtil.createQRImage(qrcodes, 120, 120, null);
                qrcode.setImageBitmap(bitmap);
            } else {
                qrcode.setVisibility(View.GONE);
            }
        }

        try {
            tvImei.setText(PhoneUtil.getIMEI(BootBroadCastActivity.this) + "");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void play(int msec, String paths) {
        try {
            mMediaPlayer.reset();
            mMediaPlayer.setDataSource(paths);
            mMediaPlayer.prepare();
            mMediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mp) {
                    mMediaPlayer.start();
                    mMediaPlayer.seekTo(msec);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        try {
            if (mMediaPlayer != null) {
                mMediaPlayer.stop();
                mMediaPlayer.reset();
                mMediaPlayer.release();
                mMediaPlayer = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


        try {
            if (mMediaPlayer2 != null) {
                mMediaPlayer2.stop();
                mMediaPlayer2.reset();
                mMediaPlayer2.release();
                mMediaPlayer2 = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        super.onDestroy();

        EventBus.getDefault().unregister(this);
    }
}
