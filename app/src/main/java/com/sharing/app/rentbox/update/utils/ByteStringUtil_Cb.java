package com.sharing.app.rentbox.update.utils;


import com.sharing.app.rentbox.utils.ByteUtils;

import org.apache.commons.lang3.StringUtils;

public class ByteStringUtil_Cb {

    //16进制字符串，转二进制数组
    public static byte[] hexStrToByteArray(String str) {
        if (str == null) {
            return null;
        }
        if (str.length() == 0) {
            return new byte[0];
        }
        byte[] byteArray = new byte[str.length() / 2];
        for (int i = 0; i < byteArray.length; i++) {
            String subStr = str.substring(2 * i, 2 * i + 2);
            byteArray[i] = ((byte) Integer.parseInt(subStr, 16));
        }
        return byteArray;
    }

    //二进制数组，转十六进制字符串
    public static String byteArrayToHexStr(byte[] byteArray) {
        if (byteArray == null) {
            return null;
        }
        char[] hexArray = "0123456789ABCDEF".toCharArray();
        char[] hexChars = new char[byteArray.length * 2];
        for (int j = 0; j < byteArray.length; j++) {
            int v = byteArray[j] & 0xFF;
            hexChars[j * 2] = hexArray[v >>> 4];
            hexChars[j * 2 + 1] = hexArray[v & 0x0F];
        }
        return new String(hexChars);
    }

    //byte ---》 String
    public static String byteArrayToHexString(byte[] src) {
        if (src == null || src.length <= 0) {
            return null;
        }
        StringBuilder hexBuilder = new StringBuilder();
        for (byte aByte : src) {
            int data = aByte & 0xff;
            String hexStr = Integer.toHexString(data);
            hexBuilder.append(hexStr);
            hexBuilder.append(",");
        }
        return hexBuilder.toString().trim();
    }

    public static String StrToAddHexStr(String[] strings) {
        long all = Long.parseLong("0", 16);
        for (int i = 0; i < strings.length; i++) {
            long one = Long.parseLong(strings[i], 16);
            all = all + one;
        }
        return Long.toHexString(256 - (all % 256));
    }



    public static byte[] toBytes(int data) {
        String hex = Integer.toHexString(data);
        hex = StringUtils.leftPad(hex, 8, "0");

        int d1 = Integer.valueOf(hex.substring(0, 2), 16);
        int d2 = Integer.valueOf(hex.substring(2, 4), 16);
        int d3 = Integer.valueOf(hex.substring(4, 6), 16);
        int d4 = Integer.valueOf(hex.substring(6), 16);

        byte[] bytes = new byte[4];
        bytes[0] = ByteUtils.toByte(d4);
        bytes[1] = ByteUtils.toByte(d3);
        bytes[2] = ByteUtils.toByte(d2);
        bytes[3] = ByteUtils.toByte(d1);

        return bytes;
    }

}