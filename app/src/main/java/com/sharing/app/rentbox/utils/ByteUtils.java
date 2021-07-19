package com.sharing.app.rentbox.utils;


import android.content.Context;
import android.content.res.AssetManager;
import android.os.Environment;

import com.sharing.app.rentbox.bean.serialportdata.SerialPortData;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ByteUtils {
    /**
     * 无符号byte
     *
     * @param data
     * @return
     */
    public static int toUnsignedInt(String data) {
        data = StringUtils.deleteWhitespace(data);
        return Integer.parseInt(data, 16);
    }

    /**
     * 无符号byte
     *
     * @param data
     * @return
     */
    public static int toUnsignedInt(byte data) {
        return data & 0xff;
    }

    /**
     * 无符号byte
     *
     * @param datas
     * @return
     */
    public static int[] toUnsignedInts(byte... datas) {
        int[] result = new int[datas.length];
        for (int i = 0; i < result.length; i++) {
            result[i] = toUnsignedInt(datas[i]);
        }
        return result;
    }

    /**
     * 无符号byte
     *
     * @param datas
     * @return
     */
    public static int[] toUnsignedInts(String... datas) {
        int[] result = new int[datas.length];
        for (int i = 0; i < result.length; i++) {
            result[i] = toUnsignedInt(datas[i]);
        }
        return result;
    }

    /**
     * 有符号byte
     *
     * @param data
     * @return
     */
    public static byte toByte(int data) {
        return (byte) data;
    }

    /**
     * 有符号byte
     *
     * @param datas
     * @return
     */
    public static byte[] toBytes(int... datas) {
        byte[] result = new byte[datas.length];
        for (int i = 0; i < result.length; i++) {
            result[i] = (byte) datas[i];
        }

        return result;
    }


    public static String to16Hex(String data) {
        String hex = Integer.toHexString(Integer.parseInt(data));
        hex = StringUtils.leftPad(hex, 2, "0").toUpperCase();
        return hex;
    }
    public static String to16Hex(Byte data) {
        String hex = Integer.toHexString(toUnsignedInt(data));
        hex = StringUtils.leftPad(hex, 2, "0").toUpperCase();
        return hex;
    }

    public static String to16Hex(Integer data) {
        String hex = Integer.toHexString(data);
        hex = StringUtils.leftPad(hex, 2, "0").toUpperCase();
        return hex;
    }

    public static String to16Hex(Long data) {
        String hex = Long.toHexString(data);
        hex = StringUtils.leftPad(hex, 2, "0").toUpperCase();
        return hex;
    }

    public static String to16Hexs(Byte... datas) {
        if (datas == null || datas.length == 0) {
            return null;
        }

        List<String> list = new ArrayList<>();
        for (Byte b : datas) {
            list.add(to16Hex(b));
        }


        return StringUtils.join(list, " ");
    }

    public static String to16Hexs(byte... datas) {
        if (datas == null || datas.length == 0) {
            return null;
        }

        return to16Hexs(ArrayUtils.toObject(datas));
    }


    public static String to16Hexs(Integer... datas) {
        if (datas == null || datas.length == 0) {
            return null;
        }

        List<String> list = new ArrayList<>();
        for (Integer i : datas) {
            list.add(to16Hex(i));
        }

        return StringUtils.join(list, " ");
    }

    public static String to16Hexs(int... datas) {
        return to16Hexs(ArrayUtils.toObject(datas));
    }


    public static int[] getAllInts(int[] a, int[] b, int[] c, int[] d) {
        int[] data = ArrayUtils.addAll(a, b);
        int[] data2 = ArrayUtils.addAll(data, c);
        int[] data3 = ArrayUtils.addAll(data2, d);
        return data3;
    }

    public static int[] getInts(String CRC) {
        int i = ByteUtils.toUnsignedInt(CRC);
        int[] mcuInt = SerialPortData.getMcuInt(i, 4);
        ArrayUtils.reverse(mcuInt);
        return mcuInt;
    }


    public static byte[] getUpdateFile(Context context, String file) throws IOException {
        AssetManager am = context.getResources().getAssets();
        InputStream input = null;
        input = am.open(file);
        int len = input.available();
        byte[] buffer = new byte[len];
        input.read(buffer);
        input.close();
        return buffer;
    }


    public static byte[] getUpdateFile2(String filename) throws IOException{
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/_UPDATE/"+filename);
        InputStream input = null;
        input = new FileInputStream(file);
        int len = input.available();
        byte[] buffer = new byte[len];
        input.read(buffer);
        input.close();
        return buffer;
    }




}
