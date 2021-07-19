package com.sharing.app.rentbox.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.support.annotation.RequiresApi;
import android.telephony.CellInfo;
import android.telephony.CellInfoCdma;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoWcdma;
import android.telephony.CellSignalStrengthCdma;
import android.telephony.CellSignalStrengthGsm;
import android.telephony.CellSignalStrengthLte;
import android.telephony.CellSignalStrengthWcdma;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;
import android.util.Log;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.client.ClientConfig;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

import static android.telephony.CellSignalStrength.SIGNAL_STRENGTH_NONE_OR_UNKNOWN;


public class NetDBMUtils {

    /**
     * 得到当前的手机蜂窝网络信号强度
     * 获取LTE网络和3G/2G网络的信号强度的方式有一点不同，
     * LTE网络强度是通过解析字符串获取的，
     * 3G/2G网络信号强度是通过API接口函数完成的。
     * <p>"2G:114 WIFI:56"
     * asu 与 dbm 之间的换算关系是 dbm=-113 + 2*asu
     * dbm = -140 +asu
     */
    public static void getCurrentNetDBM(Context context) {
        try {
            final TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            PhoneStateListener mylistener = new PhoneStateListener() {
                @RequiresApi(api = Build.VERSION_CODES.M)
                public void onSignalStrengthsChanged(SignalStrength signalStrength) {
                    super.onSignalStrengthsChanged(signalStrength);

                    if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
                        try {
                            int getAsuLevel = (Integer) signalStrength.getClass().getMethod("getAsuLevel").invoke(signalStrength);
                            int i = getAsuLevel / 2;
                            if (i > 31) {
                                PreferencesUtils.putInt(MyApplication.getInstance(), "signal", 31);
                            } else {
                                PreferencesUtils.putInt(MyApplication.getInstance(), "signal", i);
                            }

                            Log.i("bingbing", "onSignalStrengthsChanged2: " + signalStrength.getGsmSignalStrength());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        if (signalStrength.getGsmSignalStrength() == 99 || signalStrength.getGsmSignalStrength() == 0) {
                            if (tm.getNetworkType() == TelephonyManager.NETWORK_TYPE_LTE) {
                        /*int Itedbm = Integer.parseInt(params[9]);
                        int i = (-113 - Itedbm) / 2;
                        int j = i - (i * 2);*/

                                try {
                                    int lte_sinr = (Integer) signalStrength.getClass().getMethod("getLteSignalStrength").invoke(signalStrength);
                                    PreferencesUtils.putInt(MyApplication.getInstance(), "signal", lte_sinr);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }


                            }
                        } else {
                            Log.i("bingbing", "onSignalStrengthsChanged2: " + signalStrength.getGsmSignalStrength());
                            PreferencesUtils.putInt(MyApplication.getInstance(), "signal", signalStrength.getGsmSignalStrength());
                        }
                    }
                }
            };
            //开始监听
            tm.listen(mylistener, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    //获取网络状态的工具类
    public static String GetNetworkType(Context context) {
        String strNetworkType = "";
        ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = manager.getActiveNetworkInfo();

        if (networkInfo != null && networkInfo.isConnected()) {
            if (networkInfo.getType() == ConnectivityManager.TYPE_WIFI) {
                int wifi = checkWifiState(context);
                strNetworkType = "WIFI:" + wifi;
            } else if (networkInfo.getType() == ConnectivityManager.TYPE_MOBILE) {
                String _strSubTypeName = networkInfo.getSubtypeName();
                Log.e("cocos2d-x", "Network getSubtypeName : " + _strSubTypeName);

                // TD-SCDMA   networkType is 17
                int networkType = networkInfo.getSubtype();
                switch (networkType) {
                    case TelephonyManager.NETWORK_TYPE_GPRS:
                    case TelephonyManager.NETWORK_TYPE_EDGE:
                    case TelephonyManager.NETWORK_TYPE_CDMA:
                    case TelephonyManager.NETWORK_TYPE_1xRTT:
                    case TelephonyManager.NETWORK_TYPE_IDEN: //api<8 : replace by 11
                        strNetworkType = "2G:";
                        break;
                    case TelephonyManager.NETWORK_TYPE_UMTS:
                    case TelephonyManager.NETWORK_TYPE_EVDO_0:
                    case TelephonyManager.NETWORK_TYPE_EVDO_A:
                    case TelephonyManager.NETWORK_TYPE_HSDPA:
                    case TelephonyManager.NETWORK_TYPE_HSUPA:
                    case TelephonyManager.NETWORK_TYPE_HSPA:
                    case TelephonyManager.NETWORK_TYPE_EVDO_B: //api<9 : replace by 14
                    case TelephonyManager.NETWORK_TYPE_EHRPD: //api<11 : replace by dudu
                    case TelephonyManager.NETWORK_TYPE_HSPAP: //api<13 : replace by 15
                        strNetworkType = "3G:";
                        break;
                    case TelephonyManager.NETWORK_TYPE_LTE: //api<11 : replace by 13
                        strNetworkType = "4G:";
                        break;
                }
            }
        }
        return strNetworkType;
    }


    public static int checkWifiState(Context context) {
        WifiManager mWifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        WifiInfo mWifiInfo = mWifiManager.getConnectionInfo();
        int wifi = mWifiInfo.getRssi();//获取wifi信号强度
        return wifi;
    }


    /**
     * 检查wifi是否处开连接状态
     *
     * @return
     */
    public static boolean isWifiConnect(Context context) {
        ConnectivityManager connManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo mWifiInfo = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        return mWifiInfo.isConnected();
    }
}








