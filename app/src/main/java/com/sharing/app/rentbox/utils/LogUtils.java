package com.sharing.app.rentbox.utils;

import android.app.Activity;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.serialportdata.SerialPortData;
import com.sharing.app.rentbox.client.ClientConfig;
import com.sharing.app.rentbox.mqtt.MqttService;

import org.apache.commons.lang3.ArrayUtils;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;

public class LogUtils {

    private static final String TAG = "LogUtils";
    public static final String ADVERT_FILE = Environment.getExternalStorageDirectory().getAbsolutePath() + "/BroadcastReceiver/broadcast.txt";

    /**
     * 删除sd里面信息
     */
    public static void deleteLog(String path) throws Exception {
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidLog/" + path);
        if (file.isFile()) {
            file.delete();
        }
        file.exists();
    }


    /**
     * 读取日志文件
     *
     * @return 返回读取到的文件内容
     */
    public static String readData(String path) {

        String result = null;
        try {
//            File f = new File(Environment.getExternalStorageDirectory().getPath() + "/AndroidLog/" + path);
            File f = new File(Environment.getExternalStorageDirectory().getPath() + "/AndroidZip/" + path);
            int length = (int) f.length();
            byte[] buff = new byte[length];
            FileInputStream fin = new FileInputStream(f);
            fin.read(buff);
            fin.close();
            result = new String(buff, "UTF-8");
            Log.i(TAG, "readData1: " + result);
        } catch (Exception e) {
            e.printStackTrace();
            Log.i(TAG, "readData2: " + e.toString());
        }

        Log.i(TAG, "readData3: " + result);
        return result;

    }


    public static String readZipData(String file) {
        StringBuilder result = new StringBuilder();
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            String s = null;
            while ((s = br.readLine()) != null) {
                result.append(System.lineSeparator() + s);
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result.toString();

    }


    //获取文件夹下面的所有文件
    public static List<String> getFilesAllName() {
        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidLog";
        File file = new File(path);
        File[] files = file.listFiles();
        if (files == null) {
            Log.e("error", "空目录");
            return null;
        }
        List<String> s = new ArrayList<>();
        for (int i = 0; i < files.length; i++) {

            String name = files[i].getName();
            String replaceAll = name.replaceAll(".txt", "");
            s.add(replaceAll);
        }
        return s;
    }


    //获取文件夹下面的所有文件
    public static List<String> getSettingFilesAllName() {
        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/settings";
        File file = new File(path);
        File[] files = file.listFiles();
        if (files == null) {
            Log.e("error", "空目录");
            return null;
        }
        List<String> s = new ArrayList<>();
        for (int i = 0; i < files.length; i++) {

            String name = files[i].getName();
            String replaceAll = name.replaceAll(".txt", "");
            s.add(replaceAll);
        }
        return s;
    }


    //获取本地视频文件
    public static List<String> getVideoFile() {
        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo";
        File file = new File(path);
        File[] files = file.listFiles();
        if (files == null) {
            Log.e("error", "空目录");
            return null;
        }
        List<String> s = new ArrayList<>();
        for (int i = 0; i < files.length; i++) {
            s.add(files[i].getName());
        }
        return s;
    }

    //获取本地视频文件
    public static List<String> getVideoFile2() {
        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidVideo3";
        File file = new File(path);
        File[] files = file.listFiles();
        if (files == null) {
            Log.e("error", "空目录");
            return null;
        }
        List<String> s = new ArrayList<>();
        for (int i = 0; i < files.length; i++) {
            s.add(files[i].getName());
        }
        return s;
    }


    //string数组转int数组
    public static int[] strArrayToIntArray(String[] a) {
        int[] b = new int[a.length];
        for (int i = 0; i < a.length; i++) {
            b[i] = Integer.parseInt(a[i]);
        }
        return b;
    }


    //获取int数组最小值
    public static int getint(int[] ints) {
        int min;
        min = ints[0];
        for (int i = 0; i < ints.length; i++) {
            if (ints[i] < min) {
                min = ints[i];
            }
        }
        return min;
    }


    /**
     * 压缩文件和文件夹
     *
     * @param srcFileString 要压缩的文件或文件夹
     * @param zipFileString 压缩完成的Zip路径
     * @throws Exception
     */
    public static int ZipFolder(String srcFileString, String zipFileString) throws Exception {
        int statas;
        ZipOutputStream outZip = new ZipOutputStream(new FileOutputStream(zipFileString));
        File file = new File(srcFileString);
        ZipFiles(file.getParent() + File.separator, file.getName(), outZip);
        outZip.finish();
        outZip.close();
        statas = 1;
        Log.i("ZipFolder", "压缩完成");
        return statas;
    }

    /**
     * 压缩文件
     *
     * @param folderString
     * @param fileString
     * @param zipOutputSteam
     * @throws Exception
     */
    private static void ZipFiles(String folderString, String fileString, ZipOutputStream zipOutputSteam) throws Exception {
        if (zipOutputSteam == null)
            return;
        File file = new File(folderString + fileString);
        if (file.isFile()) {
            ZipEntry zipEntry = new ZipEntry(fileString);
            FileInputStream inputStream = new FileInputStream(file);
            zipOutputSteam.putNextEntry(zipEntry);
            int len;
            byte[] buffer = new byte[10 * 4096];
            while ((len = inputStream.read(buffer)) != -1) {
                zipOutputSteam.write(buffer, 0, len);
            }
            zipOutputSteam.closeEntry();
            Log.i("ZipFolder", "压缩完成");
        } else {
            //文件夹
            String fileList[] = file.list();
            //没有子文件和压缩
            if (fileList.length <= 0) {
                ZipEntry zipEntry = new ZipEntry(fileString + File.separator);
                zipOutputSteam.putNextEntry(zipEntry);
                zipOutputSteam.closeEntry();
            }
            //子文件和递归
            for (int i = 0; i < fileList.length; i++) {
                ZipFiles(folderString + fileString + "/", fileList[i], zipOutputSteam);
            }
        }
    }


    //新建文件夹
    public static void newDirectory(String _path, String dirName) {
        File file = new File(_path + "/" + dirName);
        try {
            if (!file.exists() && !file.isDirectory()) {
                file.mkdirs();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    //判断本地是否有文件
    public static boolean IsExist(String path) {
        boolean isExist;
        File file = new File(path);
        try {
            if (!file.exists()) {
                isExist = false;
            } else {
                isExist = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
            isExist = false;
        }
        return isExist;
    }


    public static byte[] File2Bytes(File file) {
        int byte_size = 4096 * 10;
        byte[] b = new byte[byte_size];
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream(byte_size);
            for (int length; (length = fileInputStream.read(b)) != -1; ) {
                outputStream.write(b, 0, length);
            }
            fileInputStream.close();
            outputStream.close();
            return outputStream.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;

    }


    public static void getLog(String name) throws Exception {
        String rentboxSN = PhoneUtil.getIMEI(MyApplication.getInstance());
       /* String url = String.format(ClientConfig.HTTP_CLIENT_LOG, rentboxSN, name);
        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidLog/";
        File file = new File(path+"20200916.txt");
        RequestBody filebody = RequestBody.create(MediaType.parse("application/octet-stream"),file);
        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file","20200916.txt",filebody)
                .build();
        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(url)
                .post(requestBody)
                .build();*/


        final Response.Listener<JSONObject> listener = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                LayerUtil.showToast("LOG上报成功");
                String data = null;
                try {
                    data = response.getString("data");
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                try {

                    if (!TextUtils.isEmpty(data)) {
                        SerialPortData serialPortData = new SerialPortData(0X23, ByteUtils.toUnsignedInts(data.getBytes()));
                        MqttService.getInstance().publish(serialPortData.getBytes(), 1);
                        Log.i("onResponseonResponse", "onResponse: " + ByteUtils.to16Hexs(serialPortData.getBytes()));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        };
        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                LayerUtil.showToast(error.toString());
            }
        };


        String url = String.format(ClientConfig.HTTP_CLIENT_LOG, rentboxSN, name);

        Log.i("getLoggetLog", "getLog: " + url);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, listener, error) {
            @Override
            public byte[] getBody() {
                byte[] bytes = LogUtils.File2Bytes(new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidZip/" + name + ".zip"));
                Log.i("getBody", "getBody: " + ByteUtils.to16Hexs(bytes));
                return bytes;
            }


            @Override
            public String getBodyContentType() {
                return "multipart/form-data";
            }
        };

        Log.i(TAG, "getLog: " + url);
        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); //20秒超时
        MyApplication.getInstance().getRequestQueue().add(request);
    }


    public static void getLog2(String name) throws Exception {
        String rentboxSN = PhoneUtil.getIMEI(MyApplication.getInstance());
        String u = "http://www.dudubox.com/log.php?imei=%s&fileName=%s";
         SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date(System.currentTimeMillis());
        String time = simpleDateFormat.format(date);
        String replaceTime = time.replace("-", "");
        String url = String.format(u, "A" + rentboxSN, name + replaceTime + ".zip");
        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String s) {
                LayerUtil.showToast("上传成功");
                LayerUtil.dismiss();
                MyApplication.getInstance().setShowing(false);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError volleyError) {
                LayerUtil.showToast("上传失败");
                LayerUtil.dismiss();
                MyApplication.getInstance().setShowing(false);
            }
        }) {

            @Override
            public byte[] getBody() throws AuthFailureError {
                byte[] bytes = LogUtils.File2Bytes(new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/AndroidZip/" + "logfile" + ".zip"));
                return bytes;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); //20秒超时
        MyApplication.getInstance().getRequestQueue().add(request);
    }


    /**
     * 向sdcard中写入文件
     *
     * @param content 文件内容
     */
    public static void saveQrcode(String content) throws Exception {
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/_QRCODE.txt");
        OutputStream out = new FileOutputStream(file);
        out.write(content.getBytes());
        out.close();
    }

    public static String readQrcode() {
        String result = null;
        try {
            File f = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/_QRCODE.txt");
            int length = (int) f.length();
            byte[] buff = new byte[length];
            FileInputStream fin = new FileInputStream(f);
            fin.read(buff);
            fin.close();
            result = new String(buff, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }


    /**
     * 向sdcard中写入文件
     *
     * @param content 文件内容
     */
    public static void saveConfig(String content, String path) throws Exception {
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/" + path + ".txt");
        OutputStream out = new FileOutputStream(file);
        out.write(content.getBytes());
        out.close();
    }

    public static String readConfig(String path) {
        String result = null;
        try {
            File f = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/" + path + ".txt");
            int length = (int) f.length();
            byte[] buff = new byte[length];
            FileInputStream fin = new FileInputStream(f);
            fin.read(buff);
            fin.close();
            result = new String(buff, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }


    /**
     * 向sdcard中写入文件
     *
     * @param content 文件内容
     */
    public static void saveLanguage(String content) throws Exception {
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/_Language.txt");
        OutputStream out = new FileOutputStream(file);
        out.write(content.getBytes());
        out.close();
    }

    public static String readLanguage() {
        String result = null;
        try {
            File f = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/_Language.txt");
            int length = (int) f.length();
            byte[] buff = new byte[length];
            FileInputStream fin = new FileInputStream(f);
            fin.read(buff);
            fin.close();
            result = new String(buff, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }



    /**
     * 把文件拷贝到某一目录下
     * @param srcFile
     * @param destDir
     * @return
     */
    public static boolean copyFileToDir(String srcFile, String destDir){
        File fileDir = new File(destDir);
        if (!fileDir.exists()) {
            fileDir.mkdir();
        }
        String destFile = destDir +"/" + new File(srcFile).getName();
        try{
            InputStream streamFrom = new FileInputStream(srcFile);
            OutputStream streamTo = new FileOutputStream(destFile);
            byte buffer[]=new byte[4096];
            int len;
            while ((len= streamFrom.read(buffer)) > 0){
                streamTo.write(buffer, 0, len);
            }
            streamFrom.close();
            streamTo.close();
            return true;
        } catch(Exception ex){
            return false;
        }
    }






}
