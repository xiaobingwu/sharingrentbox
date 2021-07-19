package com.sharing.app.rentbox.utils;


import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Created by Administrator on 2018-qwe-qwe.
 */

public class IOService {

    public static boolean readValue(String ioName) throws IOException {
        BufferedReader reader = null;

        reader = new BufferedReader(new FileReader(ioName));
        String prop = reader.readLine();
        boolean value = ("1".equals(prop) ? true : false);
        reader.close();

        return value;
    }

    public static void writeValue(String ioName, boolean flag) throws IOException {
        Log.i("checkCacheIO", "重启MCU");
        BufferedWriter bufWriter = new BufferedWriter(new FileWriter(ioName));
        bufWriter.write(flag ? "1" : "0");
        bufWriter.flush();
        bufWriter.close();
    }




}
