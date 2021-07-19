package com.sharing.app.rentbox.utils;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.telephony.TelephonyManager;
import android.util.Log;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.APN;

public class ApnUtils {

    private static final String TAG = "APNUTILS";
    private static Uri APN_URI = Uri.parse("content://telephony/carriers");//取得全部apn列表
    private static Uri CURRENT_APN_URI = Uri.parse("content://telephony/carriers/preferapn");//取得当前设置的apn
    private static Uri CURRENT_APN_URI2 = Uri.parse("content://telephony/carriers/current");//取得current=1的apn列表

    public static int addAPN(Context context) {
        APN apn = MyApplication.getInstance().getApn();
        int id = -1;
        String NUMERIC = getSIMInfo(context);
        try {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put("name", apn.getName());
            values.put("apn", apn.getApn());
            values.put("type", "default");
            values.put("numeric", NUMERIC.substring(0,5));
            values.put("mcc", NUMERIC.substring(0, 3));
            values.put("mnc", NUMERIC.substring(3, 5));
            Cursor c = null;
            Uri newRow = resolver.insert(APN_URI, values);
            if (newRow != null) {
                c = resolver.query(newRow, null,  null, null, null);
                int idIndex = c.getColumnIndex("_id");
                c.moveToFirst();
                id = c.getShort(idIndex);
            }
            if (c != null)
                c.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return id;
    }

    public static void SetAPN(int id, Context context) {
        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put("apn_id", id);
        resolver.update(CURRENT_APN_URI, values, null, null);




    }

    @SuppressLint("MissingPermission")
    public static String getSIMInfo(Context context) {
        TelephonyManager iPhoneManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        return iPhoneManager.getSubscriberId();
    }


    public static boolean hasThisAPN( Context context,String apnName){
        boolean isHave=false;
        //current不为空表示可以使用的APN
        String  projection[] = {"_id,apn,type,current"};
        Cursor cr = context.getContentResolver().query(CURRENT_APN_URI, projection, null, null, null);
        while(cr!=null && cr.moveToNext()){
            if (apnName.equals(cr.getString(cr.getColumnIndex("apn")))){
                isHave=true;
                break;
            }
        }
        if(cr!=null)
            cr.close();
        return isHave;
    }


    public static boolean isNetworkAvailable(Activity activity) {
        Context context = activity.getApplicationContext();
        // 获取手机所有连接管理对象（包括对wi-fi,net等连接的管理）
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) {
            return false;
        } else {
            // 获取NetworkInfo对象
            NetworkInfo[] networkInfo = connectivityManager.getAllNetworkInfo();
            if (networkInfo != null && networkInfo.length > 0) {
                for (int i = 0; i < networkInfo.length; i++) {
                    System.out.println(i + "===状态===" + networkInfo[i].getState());
                    System.out.println(i + "===类型===" + networkInfo[i].getTypeName());
                    // 判断当前网络状态是否为连接状态
                    if (networkInfo[i].getState() == NetworkInfo.State.CONNECTED) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}





