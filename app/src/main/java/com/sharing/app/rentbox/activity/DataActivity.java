package com.sharing.app.rentbox.activity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.AssetManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.R;
import com.sharing.app.rentbox.adapter.PanelAdapter2;
import com.sharing.app.rentbox.adapter.PowerAdapter;
import com.sharing.app.rentbox.adapter.PowerAdapter2;
import com.sharing.app.rentbox.adapter.PanelAdapter;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.bean.log.BankLogBean;
import com.sharing.app.rentbox.bean.log.DateBean;
import com.sharing.app.rentbox.bean.serialportdata.IotMessage;
import com.sharing.app.rentbox.bean.serialportdata.Panel;
import com.sharing.app.rentbox.bean.serialportdata.SerialPortData;
import com.sharing.app.rentbox.bean.serialportdata.Store;
import com.sharing.app.rentbox.bean.snpower.SNPowerSendData;
import com.sharing.app.rentbox.client.ClientConfig;
import com.sharing.app.rentbox.event.AdavterEvent;
import com.sharing.app.rentbox.event.BankLogEvent;
import com.sharing.app.rentbox.event.Serialportevent;
import com.sharing.app.rentbox.event.Serialportevent2;
import com.sharing.app.rentbox.serialport.MySerialPortCallback;
import com.sharing.app.rentbox.serialport.MySerialPortCallback2;
import com.sharing.app.rentbox.serialport.SerialPortService;
import com.sharing.app.rentbox.serialport.SerialPortService2;
import com.sharing.app.rentbox.serialport.SerialPortVerifyException;
import com.sharing.app.rentbox.serialport.SerialPortVerifyException2;
import com.sharing.app.rentbox.utils.AdvertUtil;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.HorizontalListView;
import com.sharing.app.rentbox.utils.LayerUtil;
import com.sharing.app.rentbox.utils.LogUtils;
import com.sharing.app.rentbox.utils.PhoneUtil;
import com.sharing.app.rentbox.utils.PreferencesUtils;
import com.sharing.app.rentbox.utils.TimeUtils;
import com.sharing.app.rentbox.utils.VersionCodeUtils;

import org.apache.commons.lang3.ArrayUtils;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class DataActivity extends AppCompatActivity {
    @BindView(R.id.tv_log)
    TextView tvLog;
    @BindView(R.id.sv_log)
    ScrollView svLog;
    @BindView(R.id.tv_log2)
    TextView tvLog2;
    @BindView(R.id.sv_log2)
    ScrollView svLog2;
    public static Activity mActivity;
    @BindView(R.id.relativelayout)
    RelativeLayout relativelayout;
    @BindView(R.id.tv_url)
    TextView tvUrl;
    @BindView(R.id.tv_url3)
    TextView tvUrl3;
    @BindView(R.id.tv_time)
    TextView tvTime;
    @BindView(R.id.btn_reboot)
    Button btnReboot;
    @BindView(R.id.btn_reboot_mcu)
    Button btnRebootMcu;
    @BindView(R.id.btn_setting)
    Button btnSetting;
    @BindView(R.id.btn_internet)
    Button btnInternet;
    @BindView(R.id.btn_log)
    Button btnLog;
    @BindView(R.id.btn_more)
    Button btnMore;
    @BindView(R.id.gridview)
    GridView gridview;
    @BindView(R.id.gridview2)
    GridView gridview2;
    @BindView(R.id.btn_j)
    Button btnJ;
    @BindView(R.id.btn_h)
    Button btnH;
    @BindView(R.id.tv_reset_pinboard)
    TextView tv_ResetOPinboard;
    @BindView(R.id.tv_reset_pinboard2)
    TextView tv_ResetOPinboard2;

    @BindView(R.id.linearlayout)
    LinearLayout linearlayout;
    @BindView(R.id.linearlayout2)
    LinearLayout linearlayout2;
    @BindView(R.id.listview)
    HorizontalListView listview;
    @BindView(R.id.listview2)
    HorizontalListView listview2;
    @BindView(R.id.tv_version)
    TextView tv_version;
    @BindView(R.id.btn_stop_data)
    Button btn_stop_data;
    @BindView(R.id.tv_popup)
    TextView tv_popup;
    @BindView(R.id.open_main)
    TextView open_main;

    private int CYCLE_TIME_ERROR = 30000;
    private String mNtpServer = "0.android.pool.ntp.org";
    private static final int msgKey1 = 1;
    PowerAdapter powerAdapter;
    List<Store> list;
    PowerAdapter2 powerAdapter2;
    List<Store> list2;
    private PanelAdapter adapter;
    private PanelAdapter2 adapter2;
    private boolean isStopData = true;
    private int mMachineVersion = 0;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data);
        ButterKnife.bind(this);
        EventBus.getDefault().register(this);
        mActivity = this;
        new TimeThread().start();
        initEvent();
    }


    private void initEvent() {
        relativelayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mActivity.finish();
            }
        });
        String authentication = PreferencesUtils.getString(this, "Authentication");
        String creatConnect = PreferencesUtils.getString(this, "creatConnect");
        tvUrl.setText(authentication);
        tvUrl3.setText(creatConnect);
        tv_version.setText(ClientConfig.CLIENT_TYPE.getName() + "-V" + VersionCodeUtils.getVersionCode(this));

        getCurrentNetDBM(this);


        open_main.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //打开主程序
                Intent intent = getPackageManager().getLaunchIntentForPackage("com.sharing.app.main");
                startActivity(intent);
            }
        });


        btn_stop_data.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isStopData) {
                    btn_stop_data.setText("开始数据");
                    isStopData = false;
                } else {
                    btn_stop_data.setText("停止数据");
                    isStopData = true;
                }
            }
        });


        tv_popup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    List<Store> stores = MyApplication.getInstance().getReceiveUploadAll().getIo0().getStores();
                    if (stores != null) {
                        for (Store store : stores) {
                            if (store.getSn() != null) {
                                if (SerialPortData.getJavaInt(store.getSn()) != 0) {
                                    try {
                                        int[] ints = ArrayUtils.addAll(new int[]{0x10}, store.getSn());

                                        SNPowerSendData sendData = new SNPowerSendData(0x30, ints);
                                        SerialPortService.getInstance().sendMessage(sendData.getBytes());
                                        SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                                        BankLogBean bankLogBean = new BankLogBean("转接板1向机芯:" + (Integer.parseInt(ByteUtils.to16Hex(store.getPinboardIndex())) / 10) + "==>" + "发送SN号弹出:" + SerialPortData.getJavaInt(store.getSn()));
                                        EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }

                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }


                try {
                    List<Store> stores1 = MyApplication.getInstance().getReceiveUploadAll().getIo1().getStores();
                    if (stores1 != null) {
                        for (Store store : stores1) {
                            if (store.getSn() != null) {
                                if (SerialPortData.getJavaInt(store.getSn()) != 0) {
                                    try {
                                        int[] ints = ArrayUtils.addAll(new int[]{0x10}, store.getSn());
                                        SNPowerSendData sendData = new SNPowerSendData(0x30, ints);
                                        SerialPortService2.getInstance().sendMessage(sendData.getBytes());
                                        SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                                        BankLogBean bankLogBean = new BankLogBean("转接板2向机芯:" + (Integer.parseInt(ByteUtils.to16Hex(store.getPinboardIndex())) / 10) + "==>" + "发送SN号弹出:" + SerialPortData.getJavaInt(store.getSn()));
                                        EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });


        tv_ResetOPinboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Toast.makeText(DataActivity.this, "1", Toast.LENGTH_SHORT).show();
                    int[] data = new int[]{0XA8, 0X00, 0X07, 0X70, 0X10, 0X00, 0XD1};
                    SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(data));
                    SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                    BankLogBean bankLogBean = new BankLogBean("复位1号转接板");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        tv_ResetOPinboard2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Toast.makeText(DataActivity.this, "2", Toast.LENGTH_SHORT).show();
                    int[] data = new int[]{0XA8, 0X00, 0X07, 0X70, 0X10, 0X00, 0XD1};
                    SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(data));
                    SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                    BankLogBean bankLogBean = new BankLogBean("复位2号转接板");
                    EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });


        listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                switch (position + 1) {
                    case 1:
                        try {
                            Toast.makeText(DataActivity.this, "1", Toast.LENGTH_SHORT).show();
                            int[] data = new int[]{0XA8, 0X00, 0X07, 0X80, 0X10, 0X00, 0XC1};
                            SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(data));
                            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                            BankLogBean bankLogBean = new BankLogBean("复位1号机芯");
                            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case 2:
                        try {
                            Toast.makeText(DataActivity.this, "2", Toast.LENGTH_SHORT).show();
                            int[] data = new int[]{0XA8, 0X00, 0X07, 0X80, 0X20, 0X00, 0XB1};
                            SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(data));
                            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                            BankLogBean bankLogBean = new BankLogBean("复位2号机芯");
                            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case 3:
                        try {
                            Toast.makeText(DataActivity.this, "3", Toast.LENGTH_SHORT).show();
                            int[] data = new int[]{0XA8, 0X00, 0X07, 0X80, 0X30, 0X00, 0XA1};
                            SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(data));
                            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                            BankLogBean bankLogBean = new BankLogBean("复位3号机芯");
                            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case 4:
                        try {
                            Toast.makeText(DataActivity.this, "4", Toast.LENGTH_SHORT).show();
                            int[] data = new int[]{0XA8, 0X00, 0X07, 0X80, 0X40, 0X00, 0X91};
                            SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(data));
                            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                            BankLogBean bankLogBean = new BankLogBean("复位4号机芯");
                            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case 5:
                        try {
                            Toast.makeText(DataActivity.this, "5", Toast.LENGTH_SHORT).show();
                            int[] data = new int[]{0XA8, 0X00, 0X07, 0X80, 0X50, 0X00, 0X81};
                            SerialPortService.getInstance().sendMessage(ByteUtils.toBytes(data));
                            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                            BankLogBean bankLogBean = new BankLogBean("复位5号机芯");
                            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                }
            }
        });

        listview2.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                switch (position + 1) {
                    case 1:
                        try {
                            Toast.makeText(DataActivity.this, "1", Toast.LENGTH_SHORT).show();
                            int[] data = new int[]{0XA8, 0X00, 0X07, 0X80, 0X10, 0X00, 0XC1};
                            SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(data));
                            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());

                            BankLogBean bankLogBean = new BankLogBean("复位1号机芯");
                            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case 2:
                        try {
                            Toast.makeText(DataActivity.this, "2", Toast.LENGTH_SHORT).show();
                            int[] data = new int[]{0XA8, 0X00, 0X07, 0X80, 0X20, 0X00, 0XB1};
                            SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(data));
                            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                            BankLogBean bankLogBean = new BankLogBean("复位2号机芯");
                            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case 3:
                        try {
                            Toast.makeText(DataActivity.this, "3", Toast.LENGTH_SHORT).show();
                            int[] data = new int[]{0XA8, 0X00, 0X07, 0X80, 0X30, 0X00, 0XA1};
                            SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(data));
                            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                            BankLogBean bankLogBean = new BankLogBean("复位3号机芯");
                            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case 4:
                        try {
                            Toast.makeText(DataActivity.this, "4", Toast.LENGTH_SHORT).show();
                            int[] data = new int[]{0XA8, 0X00, 0X07, 0X80, 0X40, 0X00, 0X91};
                            SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(data));
                            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                            BankLogBean bankLogBean = new BankLogBean("复位4号机芯");
                            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case 5:
                        try {
                            Toast.makeText(DataActivity.this, "5", Toast.LENGTH_SHORT).show();
                            int[] data = new int[]{0XA8, 0X00, 0X07, 0X80, 0X50, 0X00, 0X81};
                            SerialPortService2.getInstance().sendMessage(ByteUtils.toBytes(data));
                            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                            BankLogBean bankLogBean = new BankLogBean("复位5号机芯");
                            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                }
            }
        });


        gridview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                List<Store> stores = MyApplication.getInstance().getReceiveUploadAll().getIo0().getStores();
                List<Panel> panel = MyApplication.getInstance().getReceiveUploadAll().getIo0().getPanels();
                Store store = stores.get(i);
                int[] sn = store.getSn();
                int pinboardIndex = store.getPinboardIndex();
                for (Panel panel1 : panel) {
                    if (pinboardIndex == panel1.getAddress()) {
                        int address = panel1.getAddress();
                        mMachineVersion = panel1.getAddress();
                        int[] SnData = new int[]{address};
                        int[] ints = ArrayUtils.addAll(SnData, sn);
                        SNPowerSendData sendData = new SNPowerSendData(0x30, ints);
                        try {
                            SerialPortService.getInstance().setSerialPortCallback(new MySerialPortCallback());
                            SerialPortService.getInstance().sendMessage(sendData.getBytes());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
                BankLogBean bankLogBean = new BankLogBean("转接板1向机芯" + (Integer.parseInt(ByteUtils.to16Hex(mMachineVersion)) / 10) + "==>" + "发送SN号弹出:" + SerialPortData.getJavaInt(sn));
                EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
            }
        });


        gridview2.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

                List<Store> stores = MyApplication.getInstance().getReceiveUploadAll().getIo1().getStores();
                List<Panel> panel = MyApplication.getInstance().getReceiveUploadAll().getIo1().getPanels();
                Store store = stores.get(i);
                int[] sn = store.getSn();
                int pinboardIndex = store.getPinboardIndex();
                for (Panel panel1 : panel) {
                    if (pinboardIndex == panel1.getAddress()) {
                        int address = panel1.getAddress();
                        mMachineVersion = panel1.getAddress();
                        int[] SnData = new int[]{address};
                        int[] ints = ArrayUtils.addAll(SnData, sn);
                        SNPowerSendData sendData = new SNPowerSendData(0x30, ints);
                        try {
                            SerialPortService2.getInstance().setSerialPortCallback2(new MySerialPortCallback2());
                            SerialPortService2.getInstance().sendMessage(sendData.getBytes());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
                BankLogBean bankLogBean = new BankLogBean("转接板2向机芯" + (Integer.parseInt(ByteUtils.to16Hex(mMachineVersion)) / 10) + "==>" + "发送SN号弹出:" + SerialPortData.getJavaInt(sn));
                EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
            }
        });
    }


    //弹出设备
    public void popup(View view) {
        int index = Integer.parseInt(view.getTag().toString());
        if (index <= 30) {
            IotMessage.popups(index, 0);
            BankLogBean bankLogBean = new BankLogBean("转接板1发送孔位号弹出:" + index);
            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
        } else {
            int i = index - 30;
            IotMessage.popups(i, 1);
            BankLogBean bankLogBean = new BankLogBean("转接板2发送孔位号弹出:" + i);
            EventBus.getDefault().postSticky(new BankLogEvent(bankLogBean));
        }
    }

    StringBuilder logs = new StringBuilder();
    SimpleDateFormat dateFormat = new SimpleDateFormat("hh：mm：ss --> ");

    int pinBoardVersion = 0;

    //第一个串口数据
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void Serialporteventa(Serialportevent event) {
        linearlayout.setVisibility(View.VISIBLE);
        if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
            List<Panel> panels = event.getReceiveUpload().getPanels();

            for (Panel panel : panels) {
                if (panel.getStay1() != 0) {
                    pinBoardVersion = panel.getStay1();
                }
            }
            tv_ResetOPinboard.setText("转接板1/V:" + pinBoardVersion);
        }

        if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
            List<Panel> panels = event.getReceiveUpload().getPanels();

            for (Panel panel : panels) {
                if (panel.getStay1() != 0) {
                    pinBoardVersion = panel.getStay1();
                }
            }
            tv_ResetOPinboard.setText("转接板1/V:" + pinBoardVersion);
        }

        if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
            List<Panel> panels = event.getReceiveUpload().getPanels();

            for (Panel panel : panels) {
                if (panel.getStay1() != 0) {
                    pinBoardVersion = panel.getStay1();
                }
            }
            tv_ResetOPinboard.setText("转接板1/V:" + pinBoardVersion);
        }


        if (isStopData) {
            if (logs.length() > 50000) {
                logs.setLength(0);
            }
            logs.append("#1 --> " + dateFormat.format(new Date()) + "   " + ByteUtils.to16Hexs(event.getReceiveUpload().getBytes()) + "\r\n");
            tvLog.setText(logs);
            tvLog.post(new Runnable() {
                @Override
                public void run() {
                    int offset = tvLog.getMeasuredHeight() - svLog.getMeasuredHeight();
                    offset = offset < 0 ? 0 : offset;
                    svLog.scrollTo(0, offset);
                }
            });
        }


        list = event.getReceiveUpload().getStores();
        powerAdapter = new PowerAdapter(DataActivity.this, list);
        gridview.setAdapter(powerAdapter);


        adapter = new PanelAdapter(DataActivity.this, event.getReceiveUpload().getPanels());
        listview.setAdapter(adapter);


        PreferencesUtils.putInt(DataActivity.this, "list", list.size());


        List<String> listsize = new ArrayList<>();
        List<String> listsize2 = new ArrayList<>();


        int store1 = 0;
        int store2 = 0;
        try {
            List<Store> stores = MyApplication.getInstance().getReceiveUploadAll().getIo0().getStores();
            if (stores != null) {
                store1 = stores.size();
                for (Store store : stores) {
                    if (ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(store.getSn())) == 0) {
                        listsize.add("1");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


        try {
            List<Store> stores1 = MyApplication.getInstance().getReceiveUploadAll().getIo1().getStores();
            if (stores1 != null) {
                store2 = stores1.size();
                for (Store store : stores1) {
                    if (ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(store.getSn())) == 0) {
                        listsize2.add("1");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        btnJ.setText("可借: " + ((store1 + store2) - (listsize.size() + listsize2.size())));
        btnH.setText("可还: " + (listsize.size() + listsize2.size()) + "");
    }


    private static String hexToAscii(String hexStr) {
        StringBuilder output = new StringBuilder("");

        for (int i = 0; i < hexStr.length(); i += 2) {
            String str = hexStr.substring(i, i + 2);
            output.append((char) Integer.parseInt(str, 16));
        }

        return output.toString();

    }

    public static void main(String[] args) {
        String a = "0X54 59 56 31 30 30 38 00";
//        int[] asd = new int[]{0X00};
//        int[] asd = new int[]{5459563130303800};
//        String s = ByteUtils.to16Hexs("");
        String hex = hexToAscii("5631303033000000");
        System.out.println(hex);
    }


    //第二个串口数据
    int pinBoardVersion2 = 0;

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void Serialportevent2(Serialportevent2 event) {
        linearlayout2.setVisibility(View.VISIBLE);
        if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
            List<Panel> panels = event.getReceiveUpload().getPanels();
            for (Panel panel : panels) {
                if (panel.getStay1() != 0) {
                    pinBoardVersion2 = panel.getStay1();
                }
            }
            tv_ResetOPinboard2.setText("转接板2/V:" + pinBoardVersion2);
        }
        if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
            List<Panel> panels = event.getReceiveUpload().getPanels();
            for (Panel panel : panels) {
                if (panel.getStay1() != 0) {
                    pinBoardVersion2 = panel.getStay1();
                }
            }
            tv_ResetOPinboard2.setText("转接板2/V:" + pinBoardVersion2);
        }

        if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
            List<Panel> panels = event.getReceiveUpload().getPanels();
            for (Panel panel : panels) {
                if (panel.getStay1() != 0) {
                    pinBoardVersion2 = panel.getStay1();
                }
            }
            tv_ResetOPinboard2.setText("转接板2/V:" + pinBoardVersion2);
        }

        if (isStopData) {
            if (logs.length() > 50000) {
                logs.setLength(0);
            }
            logs.append("#2 --> " + dateFormat.format(new Date()) + "   " + ByteUtils.to16Hexs(event.getReceiveUpload().getBytes()) + "\r\n");
            tvLog.setText(logs);
            tvLog.post(new Runnable() {
                @Override
                public void run() {
                    int offset = tvLog.getMeasuredHeight() - svLog.getMeasuredHeight();
                    offset = offset < 0 ? 0 : offset;
                    svLog.scrollTo(0, offset);
                }
            });
        }


        list2 = event.getReceiveUpload().getStores();
        powerAdapter2 = new PowerAdapter2(DataActivity.this, list2);
        gridview2.setAdapter(powerAdapter2);


        adapter2 = new PanelAdapter2(DataActivity.this, event.getReceiveUpload().getPanels());
        listview2.setAdapter(adapter2);

        PreferencesUtils.putInt(DataActivity.this, "list2", list2.size());


        List<String> listsize = new ArrayList<>();
        List<String> listsize2 = new ArrayList<>();

        int store1 = 0;
        int store2 = 0;
        try {
            List<Store> stores = MyApplication.getInstance().getReceiveUploadAll().getIo0().getStores();
            if (stores != null) {
                store1 = stores.size();
                for (Store store : stores) {
                    if (ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(store.getSn())) == 0) {
                        listsize.add("1");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


        try {
            List<Store> stores1 = MyApplication.getInstance().getReceiveUploadAll().getIo1().getStores();
            if (stores1 != null) {
                store2 = stores1.size();
                for (Store store : stores1) {
                    if (ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(store.getSn())) == 0) {
                        listsize2.add("1");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        btnJ.setText("可借: " + ((store1 + store2) - (listsize.size() + listsize2.size())));
        btnH.setText("可还: " + (listsize.size() + listsize2.size()) + "");
    }


    StringBuilder logs2 = new StringBuilder();
    SimpleDateFormat dateFormat2 = new SimpleDateFormat("hh：mm：ss --> ");


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void BankLogEvent(BankLogEvent event) {
        BankLogBean bankLogBean = event.getBankLogBean();
        List<DateBean> bankLogBeans = bankLogBean.getBankLogBeans();
        for (DateBean bankLogBean1 : bankLogBeans) {

            if (logs2.length() > 5000) {
                logs2.setLength(0);
            }
            logs2.append(dateFormat2.format(new Date()) + "   " + bankLogBean1.getData() + "\r\n");
            tvLog2.setText(logs2);
            tvLog2.post(new Runnable() {
                @Override
                public void run() {
                    int offset = tvLog2.getMeasuredHeight() - svLog2.getMeasuredHeight();
                    offset = offset < 0 ? 0 : offset;
                    svLog2.scrollTo(0, offset);
                }
            });
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();

        gridview.removeAllViewsInLayout();
        gridview = null;
        gridview2.removeAllViewsInLayout();
        gridview2 = null;

        EventBus.getDefault().unregister(this);
    }

    @OnClick({R.id.btn_reboot, R.id.btn_reboot_mcu, R.id.btn_setting, R.id.btn_internet, R.id.btn_log, R.id.btn_more})
    public void onViewClicked(View view) {
        Intent intent;
        switch (view.getId()) {
            case R.id.btn_reboot:
                //重启机柜
                intent = new Intent(Intent.ACTION_REBOOT);
                intent.putExtra("nowait", 1);
                intent.putExtra("interval", 1);
                intent.putExtra("window", 0);
                sendBroadcast(intent);
                break;
            case R.id.btn_reboot_mcu:
                //重启MCU
//                ResetUtils.reset();
                break;
            case R.id.btn_setting:
                //系统设置
                intent = getPackageManager().getLaunchIntentForPackage("com.android.settings");
                startActivity(intent);
                break;
            case R.id.btn_internet:
                //查看网络
                intent = new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS);
                startActivity(intent);
                break;
            case R.id.btn_log:
                //查看Log
                LogDialog();
                break;
            case R.id.btn_more:
                //更多
                showListDialog();
                break;
        }
    }


    /**
     * 得到当前的手机蜂窝网络信号强度
     * 获取LTE网络和3G/2G网络的信号强度的方式有一点不同，
     * LTE网络强度是通过解析字符串获取的，
     * 3G/2G网络信号强度是通过API接口函数完成的。
     * <p>
     * asu 与 dbm 之间的换算关系是 dbm=-113 + 2*asu
     */
    public void getCurrentNetDBM(Context context) {

        final TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        PhoneStateListener mylistener = new PhoneStateListener() {
            public void onSignalStrengthsChanged(SignalStrength signalStrength) {
                super.onSignalStrengthsChanged(signalStrength);
                if (tm.getNetworkType() == TelephonyManager.NETWORK_TYPE_LTE) {
                    int asu = signalStrength.getGsmSignalStrength();
                    int dbm = -113 + 2 * asu;
                    btnMore.setText("更多" + asu);
                } else {
                    //2G网络最佳范围>-90dBm 越大越好
                    int asu = signalStrength.getGsmSignalStrength();
                    int dbm = -113 + 2 * asu;
                    btnMore.setText("更多" + asu + "=" + dbm);
                }
            }
        };
        //开始监听
        tm.listen(mylistener, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);
    }


    /**
     * 列表Dialog
     */
    private void showListDialog() {
        final String[] items = {"一串口升级", "二串口升级", "设置语言", "刷新广告", "干扰时间", "同步时间", "串口干扰", "查看IMEI", "打开WIFI", "打开存储", "关闭一串口", "打开一串口", "关闭二串口", "打开二串口", "打开配置界面", "打开WebView"};
        AlertDialog.Builder listDialog = new AlertDialog.Builder(DataActivity.this);
        listDialog.setItems(items, new DialogInterface.OnClickListener() {
            @SuppressLint("MissingPermission")
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (items[which]) {
                    case "一串口升级":
//
//                        try {
////                          int[] data = new int[]{0XA8, 0X00, 0X07, 0X80, 0X10, 0X00, 0XC1};
//                            int[] data = new int[]{0XA8, 0X00, 0X06, 0X70, 0X00, 0XE2};
//                            byte[] bytes = ByteUtils.toBytes(data);
//                            SerialPortService.getInstance().sendMessage(bytes);
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//
//                        SerialPortService.getInstance().closeSerialPort();
//                        SerialPortService2.getInstance().closeSerialPort();
//                        SerialPortManagementMCU.getInstance().openSerialPw Handler().postDelayed(new Runnable() {
////                            @Override
////                            public void run() {
////                                try {
////                                    byte[] bytes = iniasdatTime(DataActivity.this, "PinBoard_V1123_0x9741.bin");
////                                    updateProxy.setUpadteBuffer(1, bytes, "PinBoard_V1123_0x9741.bin");
////                                    updateProxy.checkUpdate(isMini, 1);
////                                } catch (Exception e) {
////                                    Toast.makeText(DataActivity.this, e.toString(), Toast.LENGTH_SHORT).show();
////                                }
////                            }
////                        }, 2000);ort(serialInterface);
//
//
//                        ne
                        break;
                    case "二串口升级":

//                        try {
//                            int[] data = new int[]{0XA8, 0X00, 0X06, 0X70, 0X00, 0XE2};
//                            byte[] bytes = ByteUtils.toBytes(data);
//                            try {
//                                SerialPortService2.getInstance().sendMessage(bytes);
//                            } catch (SerialPortVerifyException2 serialPortVerifyException) {
//                                serialPortVerifyException.printStackTrace();
//                            }
//                        } catch (IOException e) {
//                            e.printStackTrace();
//                        }
//
//                        SerialPortService.getInstance().closeSerialPort();
//                        SerialPortService2.getInstance().closeSerialPort();
//
//
//                        new Handler().postDelayed(new Runnable() {
//                            @Override
//                            public void run() {
////                                try {
////                                    SerialPortManagement_MCU.getInstance().openSerialPort();
////                                    byte[] bytes = iniasdatTime(DataActivity.this, "PinBoard_V1031_0x0D80.bin");
////                                    updateProxy.setUpadteBuffer(1, bytes, "PinBoard_V1031_0x0D80.bin");
////                                    updateProxy.checkUpdate(isMini, 1);
////                                } catch (Exception e) {
////                                    Toast.makeText(DataActivity.this, e.toString(), Toast.LENGTH_SHORT).show();
////                                    e.printStackTrace();
////                                }
//                            }
//                        }, 1000);

                        break;
                    case "设置语言":
                        Intent intent = new Intent(Settings.ACTION_LOCALE_SETTINGS);
                        startActivity(intent);
                        break;
                    case "刷新广告":
                        AdvertUtil.requestAdvert(DataActivity.this, true);
                        EventBus.getDefault().post(new AdavterEvent());
                        break;
                    case "干扰时间":
                        SystemClock.setCurrentTimeMillis(20000000);//设置系统时间
                        break;
                    case "同步时间":
                        TimeUtils.startCalibrateTime(mNtpServer, CYCLE_TIME_ERROR);
                        break;
                    case "串口干扰":
                        Toast.makeText(DataActivity.this, "串口干扰", Toast.LENGTH_SHORT).show();
                        break;
                    case "打开WIFI":
                        Intent wifiintent = new Intent(Settings.ACTION_WIFI_SETTINGS);
                        startActivity(wifiintent);
                        break;
                    case "打开存储":

                        Intent intentC = new Intent(getPackageManager().getLaunchIntentForPackage("com.cyanogenmod.filemanager"));
                        startActivity(intentC);
                        break;
                    case "查看IMEI":
                        android.support.v7.app.AlertDialog.Builder builder = new android.support.v7.app.AlertDialog.Builder(DataActivity.this);
                        builder.setTitle("IMEI&SIM");
                        try {
                            TelephonyManager tm = (TelephonyManager) getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE);
                            StringBuffer sb = new StringBuffer();
                            sb.append("IMEI:" + PhoneUtil.getIMEI(DataActivity.this));
                            sb.append("\n手机号码：" + tm.getLine1Number());
                            sb.append("\n运营商编号：" + tm.getNetworkOperator());
                            sb.append("\n运营商名称：" + tm.getNetworkOperatorName());
                            sb.append("\nSimCountryIso" + tm.getSimCountryIso());
                            sb.append("\nSimOperator = " + tm.getSimOperator());
                            sb.append("\nSimOperatorName = " + tm.getSimOperatorName());
                            sb.append("\nSimSerialNumber = " + tm.getSimSerialNumber());
                            sb.append("\nSubscriberId(IMSI) = " + tm.getSubscriberId());
                            builder.setMessage(sb.toString());
                        } catch (Exception ex) {
                            builder.setMessage("ERROR:" + ex.toString());
                        }
                        builder.show();
                        break;
                    case "打开视频":
                        startActivity(new Intent(DataActivity.this, BootBroadCastActivity.class));
                        break;
                    case "关闭一串口":
                        SerialPortService.getInstance().closeSerialPort();
                        break;
                    case "打开一串口":
                        try {
                            SerialPortService.getInstance().start();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case "关闭二串口":
                        SerialPortService2.getInstance().closeSerialPort();
                        break;
                    case "打开二串口":
                        try {
                            SerialPortService2.getInstance().start();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case "打开配置界面":

                        List<String> filesAllName = LogUtils.getSettingFilesAllName();
                        if (filesAllName == null) return;
                        String[] array = (String[]) filesAllName.toArray(new String[filesAllName.size()]);
                        Intent settingintent = new Intent(Intent.ACTION_VIEW);
                        settingintent.addCategory(Intent.CATEGORY_DEFAULT);
                        settingintent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        Uri uri = Uri.fromFile(new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/settings/" + array[0] + ".txt"));
                        settingintent.setDataAndType(uri, "text/plain");
                        startActivity(settingintent);

                        break;
                }
            }
        });
        listDialog.show();
    }

    /**
     * 列表Dialog
     */
    private void LogDialog() {
        String[] array = null;
        try {
            List<String> filesAllName = LogUtils.getFilesAllName();
            if (filesAllName == null) return;
            int size = filesAllName.size();
            array = (String[]) filesAllName.toArray(new String[size]);
        } catch (Exception e) {
            e.printStackTrace();
        }
        AlertDialog.Builder listDialog = new AlertDialog.Builder(DataActivity.this);
        listDialog.setItems(array, new DialogInterface.OnClickListener() {
            @SuppressLint("MissingPermission")
            @Override
            public void onClick(DialogInterface dialog, int which) {
                try {
                    List<String> filesAllName = LogUtils.getFilesAllName();
                    if (filesAllName == null) return;
                    String[] array = (String[]) filesAllName.toArray(new String[filesAllName.size()]);
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.addCategory(Intent.CATEGORY_DEFAULT);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    Uri uri = Uri.fromFile(new File(Environment.getExternalStorageDirectory() + "/AndroidLog/" + array[which] + ".txt"));
                    intent.setDataAndType(uri, "text/plain");
                    startActivity(intent);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        });
        listDialog.show();
    }


    private byte[] iniasdatTime(Context context, String file) throws IOException {
        AssetManager am = context.getResources().getAssets();
        InputStream input = null;
        input = am.open(file);
        int len = input.available();
        byte[] buffer = new byte[len];
        input.read(buffer);
        input.close();
        return buffer;
    }


    public class TimeThread extends Thread {
        @Override
        public void run() {
            do {
                try {
                    Thread.sleep(1000);
                    Message msg = new Message();
                    msg.what = msgKey1;
                    mHandler.sendMessage(msg);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            } while (true);
        }
    }

    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case msgKey1:
                    tvTime.setText(getTime());
                    break;
                default:
                    break;
            }
        }
    };

    //获得当前年月日时分秒星期
    public String getTime() {
        final Calendar c = Calendar.getInstance();
        c.setTimeZone(TimeZone.getTimeZone("GMT+8:00"));
        String mYear = String.valueOf(c.get(Calendar.YEAR)); // 获取当前年份
        String mMonth = String.valueOf(c.get(Calendar.MONTH) + 1);// 获取当前月份
        String mDay = String.valueOf(c.get(Calendar.DAY_OF_MONTH));// 获取当前月份的日期号码
        String mWay = String.valueOf(c.get(Calendar.DAY_OF_WEEK));
        String mHour = String.valueOf(c.get(Calendar.HOUR_OF_DAY));//时
        String mMinute = String.valueOf(c.get(Calendar.MINUTE));//分
        String mSecond = String.valueOf(c.get(Calendar.SECOND));//秒
        if ("1".equals(mWay)) {
            mWay = "天";
        } else if ("2".equals(mWay)) {
            mWay = "一";
        } else if ("3".equals(mWay)) {
            mWay = "二";
        } else if ("4".equals(mWay)) {
            mWay = "三";
        } else if ("5".equals(mWay)) {
            mWay = "四";
        } else if ("6".equals(mWay)) {
            mWay = "五";
        } else if ("7".equals(mWay)) {
            mWay = "六";
        }
        return mYear + "年" + mMonth + "月" + mDay + "日" + " " + "星期" + mWay + " " + mHour + ":" + mMinute + ":" + mSecond;
    }
}


