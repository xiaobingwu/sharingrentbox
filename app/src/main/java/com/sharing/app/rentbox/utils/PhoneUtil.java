package com.sharing.app.rentbox.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Environment;
import android.telephony.TelephonyManager;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.util.Random;

/**
 * Created by Administrator on 2018-05-02.
 */

public class PhoneUtil {

    /**
     * 获取手机IMEI号
     */
    public static String getIMEI(Context context) throws Exception {
        String imei = null;
        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(context.TELEPHONY_SERVICE);
        Class clazz = telephonyManager.getClass();
        try {
            Method getImei = clazz.getDeclaredMethod("getImei", int.class); //0卡1  1卡2
            imei = (String) getImei.invoke(telephonyManager, 0);
        } catch (Exception e) {
            e.printStackTrace();
        }

        //读取本地文件IMEI
        if (StringUtils.isBlank(imei)) {
            String fileUrl = Environment.getExternalStorageDirectory().getAbsolutePath() + "/IMEI.txt";
            File file = new File(fileUrl);
            if (file.exists()) {
                imei = FileUtils.readFileToString(file, Charset.forName("UTF-8"));
            }
        }

        if (StringUtils.isBlank(imei)) {
            throw new Exception("IMEI读取失败");
        }
        return imei;
    }

    /**
     * 获取手机IMSI号
     */
    public static String getIMSI(Context context) throws Exception {
        TelephonyManager mTelephonyMgr = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        @SuppressLint({"HardwareIds", "MissingPermission"}) String imsi = mTelephonyMgr.getSubscriberId();
        if (StringUtils.isBlank(imsi)) {
            throw new Exception("读取IMEI为空");
        }
        return imsi;
    }


    /**
     * 设置手机IMSI号
     */
    public static void setIMEI() throws Exception {
        String random = setRandom();
        String sd = Environment.getExternalStorageDirectory().getAbsolutePath();
        BufferedOutputStream outputStream = new BufferedOutputStream(new FileOutputStream(sd + "/IMEI.txt", true));
        outputStream.write(random.getBytes());
        outputStream.close();

    }

    /**
     * 随机16位数字
     */
    public static String setRandom() throws Exception {
        Random rand = new Random();
        StringBuffer sb = new StringBuffer();
        for (int i = 1; i <= 16; i++) {
            int randNum = rand.nextInt(9) + 1;
            String num = randNum + "";
            sb = sb.append(num);
        }
        String random = String.valueOf(sb);
        return random;
    }


    /**
     * 删除sd里面信息
     */
    public static void deleteImei() throws Exception {
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/IMEI.txt");
        if (file.isFile()) {
            file.delete();
        }
        file.exists();
    }


    /**
     * 删除視頻文件
     */
    public static void deleteVideo(String path) throws Exception {
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo/" + path);
        if (file.isFile()) {
            file.delete();
        }
        file.exists();
    }

    /**
     * 删除視頻文件
     */
    public static void deleteVideo2(String path) throws Exception {
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo2/" + path);
        if (file.isFile()) {
            file.delete();
        }
        file.exists();
    }
    /**
     * 删除視頻文件
     */
    public static void deleteVideo3(String path) throws Exception {
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo3/" + path);
        if (file.isFile()) {
            file.delete();
        }
        file.exists();
    }

    /**
     * 删除視頻文件
     */
    public static void deleteVideo4(String path) throws Exception {
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo4/" + path);
        if (file.isFile()) {
            file.delete();
        }
        file.exists();
    }


    /**
     * 删除文件夹修的所有文件
     */
    public static void deleteAllFile() {
        File file1 = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo/");
        for (File file : file1.listFiles()) {
            if (file.isFile())
                file.delete();
        }
    }

    /**
     * 删除文件夹修的所有文件
     */
    public static void deleteAllFile2() {
        File file1 = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo2/");
        for (File file : file1.listFiles()) {
            if (file.isFile())
                file.delete();
        }
    }


}
