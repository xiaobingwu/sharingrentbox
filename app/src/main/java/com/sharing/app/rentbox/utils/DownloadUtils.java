package com.sharing.app.rentbox.utils;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Created by Administrator on 2018-05-04.
 */

public class DownloadUtils {
    public static final int DOWNLOAD_FAIL = 0;
    public static final int DOWNLOAD_PROGRESS = 1;
    public static final int DOWNLOAD_SUCCESS = 2;
    public static final int DOWNLOAD_BEFORE = 3;
    public static final int DOWNLOAD_FINISH = 4;

    private static DownloadUtils downloadUtil;
    private final OkHttpClient okHttpClient;

    public static DownloadUtils getInstance() {
        if (downloadUtil == null) {
            downloadUtil = new DownloadUtils();

        }
        return downloadUtil;
    }

    private DownloadUtils() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        builder.connectTimeout(300, TimeUnit.SECONDS);       //设置连接超时
        builder.readTimeout(300, TimeUnit.SECONDS);          //设置读超时
        builder.writeTimeout(300, TimeUnit.SECONDS);          //设置写超时
        builder.retryOnConnectionFailure(true);             //是否自动重连
        okHttpClient = builder.build();
    }

    /**
     *
     */
    public void download(final String url, final String saveDir, final OnDownloadListener listener) {
        this.listener = listener;
        mHandler.sendEmptyMessage(DOWNLOAD_BEFORE);
        Request request = new Request.Builder().url(url).build();


        okHttpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Message message = Message.obtain();
                message.what = DOWNLOAD_FAIL;
                message.obj = e;
                mHandler.sendMessage(message);
                mHandler.sendEmptyMessage(DOWNLOAD_FINISH);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                InputStream is = null;
                byte[] buf = new byte[10 * 1024];
                int len = 0;
                FileOutputStream fos = null;

                try {
                    if (!response.isSuccessful()) {
                        throw new Exception(response.toString());
                    }

                    //储存下载文件的目录
                    String savePath = isExistDir(saveDir);

                    is = response.body().byteStream();
                    long total = response.body().contentLength();
                    File file = new File(savePath, getNameFromUrl(url));
                    fos = new FileOutputStream(file);
                    long sum = 0;
                    int _progress = 0;

                    MessageDigest digest = MessageDigest.getInstance("MD5");

                    while ((len = is.read(buf)) != -1) {
                        fos.write(buf, 0, len);
                        sum += len;
                        int progress = (int) (sum * 1.0f / total * 100);
                        if(progress > 0 && progress != _progress){
                            Message message = Message.obtain();
                            message.what = DOWNLOAD_PROGRESS;
                            message.obj = progress;
                            mHandler.sendMessage(message);
                            _progress = progress;
                        }
                    }
                    fos.flush();

                    //计算MD5
                    String md5 = MD5Util.getFileMD5(file);

                    //下载完成
                    Message message = Message.obtain();
                    message.what = DOWNLOAD_SUCCESS;
                    Bundle bundle = new Bundle();
                    bundle.putCharSequence("fileName", file.getAbsolutePath());
                    bundle.putCharSequence("md5", md5);
                    message.obj = bundle;
                    mHandler.sendMessage(message);

                } catch (Exception e) {
                    Message message = Message.obtain();
                    message.what = DOWNLOAD_FAIL;
                    message.obj = e;
                    mHandler.sendMessage(message);
                } finally {
                    try {
                        if (is != null)
                            is.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    try {
                        if (fos != null) {
                            fos.close();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    mHandler.sendEmptyMessage(DOWNLOAD_FINISH);
                }
            }
        });
    }


    /**
     *
     */
    public void downloadBin(final String url, final String saveDir,String filename, final OnDownloadListener listener) {
        this.listener = listener;
        mHandler.sendEmptyMessage(DOWNLOAD_BEFORE);
        Request request = new Request.Builder().url(url).build();


        okHttpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Message message = Message.obtain();
                message.what = DOWNLOAD_FAIL;
                message.obj = e;
                mHandler.sendMessage(message);
                mHandler.sendEmptyMessage(DOWNLOAD_FINISH);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                InputStream is = null;
                byte[] buf = new byte[10 * 1024];
                int len = 0;
                FileOutputStream fos = null;

                try {
                    if (!response.isSuccessful()) {
                        throw new Exception(response.toString());
                    }

                    //储存下载文件的目录
                    String savePath = isExistDir(saveDir);

                    is = response.body().byteStream();
                    long total = response.body().contentLength();
                    File file = new File(savePath, filename);
                    fos = new FileOutputStream(file);
                    long sum = 0;
                    int _progress = 0;

                    MessageDigest digest = MessageDigest.getInstance("MD5");

                    while ((len = is.read(buf)) != -1) {
                        fos.write(buf, 0, len);
                        sum += len;
                        int progress = (int) (sum * 1.0f / total * 100);
                        if(progress > 0 && progress != _progress){
                            Message message = Message.obtain();
                            message.what = DOWNLOAD_PROGRESS;
                            message.obj = progress;
                            mHandler.sendMessage(message);
                            _progress = progress;
                        }
                    }
                    fos.flush();

                    //计算MD5
                    String md5 = MD5Util.getFileMD5(file);

                    //下载完成
                    Message message = Message.obtain();
                    message.what = DOWNLOAD_SUCCESS;
                    Bundle bundle = new Bundle();
                    bundle.putCharSequence("fileName", file.getAbsolutePath());
                    bundle.putCharSequence("md5", md5);
                    message.obj = bundle;
                    mHandler.sendMessage(message);

                } catch (Exception e) {
                    Message message = Message.obtain();
                    message.what = DOWNLOAD_FAIL;
                    message.obj = e;
                    mHandler.sendMessage(message);
                } finally {
                    try {
                        if (is != null)
                            is.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    try {
                        if (fos != null) {
                            fos.close();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    mHandler.sendEmptyMessage(DOWNLOAD_FINISH);
                }
            }
        });
    }


    private String getNameFromUrl(String url) {
        return url.substring(url.lastIndexOf("/") + 1);
    }


    private String isExistDir(String saveDir) throws IOException {
        File downloadFile = new File(saveDir);
        if (!downloadFile.mkdirs()) {
            downloadFile.createNewFile();
        }
        String savePath = downloadFile.getAbsolutePath();
        return savePath;
    }


    private Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case DOWNLOAD_PROGRESS:
                    listener.onDownloading((Integer) msg.obj);
                    break;
                case DOWNLOAD_FAIL:
                    listener.onDownloadFailed((Exception) msg.obj);
                    break;
                case DOWNLOAD_SUCCESS:
                    Bundle bundle = (Bundle) msg.obj;
                    String fileName = bundle.getString("fileName");
                    String md5 = bundle.getString("md5");
                    listener.onDownloadSuccess(fileName, md5);
                    break;
                case DOWNLOAD_BEFORE:
                    listener.onBefore();
                    break;
                case DOWNLOAD_FINISH:
                    listener.onFinish();
                    break;
            }
        }
    };


    OnDownloadListener listener;

    public interface OnDownloadListener {
        void onBefore();
        void onFinish();
        /**
         * 下载成功
         */
        void onDownloadSuccess(String fileName, String md5);


        /**
         * 下载进度
         *
         * @param progress
         */
        void onDownloading(int progress);

        /**
         * 下载失败
         */
        void onDownloadFailed(Exception ex);
    }
}
