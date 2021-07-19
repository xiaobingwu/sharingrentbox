package com.sharing.app.rentbox.utils;

import android.app.Service;
import android.content.Context;
import android.media.AudioManager;
import android.nfc.FormatException;
import android.os.Environment;
import android.util.Log;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.client.ClientConfig;
import com.sharing.app.rentbox.event.PlayVideoEvent;
import com.sharing.app.rentbox.event.UploadVideoEvent;

import org.apache.commons.io.FileUtils;
import org.greenrobot.eventbus.EventBus;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by Administrator on 2018-05-14.
 */

public class AdvertUtil {


    public static final String TAG = AdvertUtil.class.getName();
    public static final String ADVERT_FILE = Environment.getExternalStorageDirectory().getAbsolutePath() + "/mmr/common/advert.txt";
    public static boolean isFileEmpty = false;

    public static List<AdvertInfo> getAdvertInfos() throws IOException {
        File file = new File(ADVERT_FILE);
        if (!file.exists()) {
            return null;
        }

        String json = FileUtils.readFileToString(file, Charset.forName("UTF-8"));
        List<AdvertInfo> advertInfos = JsonUtil.toList(json, AdvertInfo.class);

        return advertInfos;
    }


    //请求网络广告
    public static void requestAdvert(final Context context, final boolean showMsg) {
        String uuid = null;
        try {
            uuid = PhoneUtil.getIMEI(context);
        } catch (Exception e) {
            e.printStackTrace();
        }
        String position = "screen";
        Map map = new HashMap<>();
        map.put("uuid", uuid);
        map.put("position", position);
        String sign = SignUtils.getSign(map);

        String url = String.format(ClientConfig.HTTP_CLIENT_ADVERT, uuid, position, sign);


        final Response.Listener<JSONObject> listener = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.toString());
                    JSONArray data = jsonObject.getJSONArray("data");//数组对应的标签

                    if (data == null || data.length() == 0) return;

                    List<AdvertInfo> advertInfos = new ArrayList<>();
                    List<AdvertInfo2> advertInfos2 = new ArrayList<>();
                    for (int i = 0; i < data.length(); i++) {
                        JSONObject dataJSONObject = data.getJSONObject(i);
                        if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {

                            AdvertInfo advertInfo = new AdvertInfo();
                            String url2 = dataJSONObject.getString("url2");
                            if (!url2.equals("")) {
                                advertInfo.setResourceUrlH(url2);
                                advertInfo.setTitle(dataJSONObject.getString("title"));
                                advertInfo.setResource(dataJSONObject.getInt("fileType"));
                                advertInfo.setAutopayTime(dataJSONObject.getInt("playTime"));
                                advertInfos.add(advertInfo);

                                int volume = 2;
                                if (url2.contains("mp4")) {
                                    int weight = dataJSONObject.getInt("weight");
                                    if (weight == 0) {
                                        volume = 0;
                                    } else if (weight > 0 && weight < 11) {
                                        volume = 2;
                                    } else if (weight > 11 && weight < 21) {
                                        volume = 4;
                                    } else if (weight > 21 && weight < 31) {
                                        volume = 6;
                                    } else if (weight > 31 && weight < 41) {
                                        volume = 8;
                                    } else if (weight > 41 && weight < 51) {
                                        volume = 10;
                                    } else if (weight > 51 && weight < 61) {
                                        volume = 12;
                                    } else if (weight > 61 && weight < 71) {
                                        volume = 14;
                                    } else if (weight > 71 && weight < 81) {
                                        volume = 16;
                                    } else if (weight > 81 && weight < 91) {
                                        volume = 18;
                                    } else if (weight > 91 && weight < 101) {
                                        volume = 20;
                                    }
                                    AudioManager audio = (AudioManager) MyApplication.getInstance().getSystemService(Service.AUDIO_SERVICE);
                                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, volume, AudioManager.FLAG_PLAY_SOUND);
                                }
                            }

                            if (url2.contains("mp4")) {
                                try {
                                    isFileEmpty = true;

                                    boolean isVideoEmpty = false;

                                    List<String> videoFile = LogUtils.getVideoFile();

                                    String substring = url2.substring(url2.length() - 36);
                                    if (videoFile == null || videoFile.size() == 0) {
                                        EventBus.getDefault().post(new UploadVideoEvent(url2));
                                    } else {
                                        for (int j = 0; j < videoFile.size(); j++) {
                                            if (substring.equals(videoFile.get(j))) {
                                                isVideoEmpty = true;
                                            }
                                        }

                                        if (!isVideoEmpty) {
                                            EventBus.getDefault().post(new UploadVideoEvent(url2));
                                        }
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }


                        } else if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {

                            AdvertInfo advertInfo = new AdvertInfo();
                            String url2 = dataJSONObject.getString("url2");
                            if (!url2.equals("")) {
                                advertInfo.setResourceUrlH(url2);
                                advertInfo.setTitle(dataJSONObject.getString("title"));
                                advertInfo.setResource(dataJSONObject.getInt("fileType"));
                                advertInfo.setAutopayTime(dataJSONObject.getInt("playTime"));
                                advertInfos.add(advertInfo);

                                int volume = 2;
                                if (url2.contains("mp4")) {
                                    int weight = dataJSONObject.getInt("weight");
                                    if (weight == 0) {
                                        volume = 0;
                                    } else if (weight > 0 && weight < 11) {
                                        volume = 2;
                                    } else if (weight > 11 && weight < 21) {
                                        volume = 4;
                                    } else if (weight > 21 && weight < 31) {
                                        volume = 6;
                                    } else if (weight > 31 && weight < 41) {
                                        volume = 8;
                                    } else if (weight > 41 && weight < 51) {
                                        volume = 10;
                                    } else if (weight > 51 && weight < 61) {
                                        volume = 12;
                                    } else if (weight > 61 && weight < 71) {
                                        volume = 14;
                                    } else if (weight > 71 && weight < 81) {
                                        volume = 16;
                                    } else if (weight > 81 && weight < 91) {
                                        volume = 18;
                                    } else if (weight > 91 && weight < 101) {
                                        volume = 20;
                                    }
                                    AudioManager audio = (AudioManager) MyApplication.getInstance().getSystemService(Service.AUDIO_SERVICE);
                                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, volume, AudioManager.FLAG_PLAY_SOUND);
                                }
                            }

                            if (url2.contains("mp4")) {
                                try {
                                    isFileEmpty = true;

                                    boolean isVideoEmpty = false;

                                    List<String> videoFile = LogUtils.getVideoFile();

                                    String substring = url2.substring(url2.length() - 36);
                                    if (videoFile == null || videoFile.size() == 0) {
                                        EventBus.getDefault().post(new UploadVideoEvent(url2));
                                    } else {
                                        for (int j = 0; j < videoFile.size(); j++) {
                                            if (substring.equals(videoFile.get(j))) {
                                                isVideoEmpty = true;
                                            }
                                        }

                                        if (!isVideoEmpty) {
                                            EventBus.getDefault().post(new UploadVideoEvent(url2));
                                        }
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }


                        } else if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {

                            AdvertInfo advertInfo = new AdvertInfo();
                            String url2 = dataJSONObject.getString("url2");
                            if (!url2.equals("")) {
                                advertInfo.setResourceUrlH(url2);
                                advertInfo.setTitle(dataJSONObject.getString("title"));
                                advertInfo.setResource(dataJSONObject.getInt("fileType"));
                                advertInfo.setAutopayTime(dataJSONObject.getInt("playTime"));
                                advertInfos.add(advertInfo);

                                int volume = 2;
                                if (url2.contains("mp4")) {
                                    int weight = dataJSONObject.getInt("weight");
                                    if (weight == 0) {
                                        volume = 0;
                                    } else if (weight > 0 && weight < 11) {
                                        volume = 2;
                                    } else if (weight > 11 && weight < 21) {
                                        volume = 4;
                                    } else if (weight > 21 && weight < 31) {
                                        volume = 6;
                                    } else if (weight > 31 && weight < 41) {
                                        volume = 8;
                                    } else if (weight > 41 && weight < 51) {
                                        volume = 10;
                                    } else if (weight > 51 && weight < 61) {
                                        volume = 12;
                                    } else if (weight > 61 && weight < 71) {
                                        volume = 14;
                                    } else if (weight > 71 && weight < 81) {
                                        volume = 16;
                                    } else if (weight > 81 && weight < 91) {
                                        volume = 18;
                                    } else if (weight > 91 && weight < 101) {
                                        volume = 20;
                                    }
                                    AudioManager audio = (AudioManager) MyApplication.getInstance().getSystemService(Service.AUDIO_SERVICE);
                                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, volume, AudioManager.FLAG_PLAY_SOUND);
                                }
                            }

                            if (url2.contains("mp4")) {
                                try {
                                    isFileEmpty = true;

                                    boolean isVideoEmpty = false;

                                    List<String> videoFile = LogUtils.getVideoFile();

                                    String substring = url2.substring(url2.length() - 36);
                                    if (videoFile == null || videoFile.size() == 0) {
                                        EventBus.getDefault().post(new UploadVideoEvent(url2));
                                    } else {
                                        for (int j = 0; j < videoFile.size(); j++) {
                                            if (substring.equals(videoFile.get(j))) {
                                                isVideoEmpty = true;
                                            }
                                        }

                                        if (!isVideoEmpty) {
                                            EventBus.getDefault().post(new UploadVideoEvent(url2));
                                        }
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }


                        } else {
                            AdvertInfo advertInfo = new AdvertInfo();
                            String url1 = dataJSONObject.getString("url1");

                            if (!url1.equals("")) {
                                advertInfo.setResourceUrlW(url1);
                                advertInfo.setTitle(dataJSONObject.getString("title"));
                                advertInfo.setResource(dataJSONObject.getInt("fileType"));
                                advertInfo.setAutopayTime(dataJSONObject.getInt("playTime"));
                                advertInfos.add(advertInfo);
                            }

                            int volume = 8;
                            if (url1.contains("mp4")) {
                                int weight = dataJSONObject.getInt("weight");
                                if (weight > 0 && weight < 11) {
                                    volume = 2;
                                } else if (weight > 11 && weight < 21) {
                                    volume = 4;
                                } else if (weight > 21 && weight < 31) {
                                    volume = 6;
                                } else if (weight > 31 && weight < 41) {
                                    volume = 8;
                                } else if (weight > 41 && weight < 51) {
                                    volume = 10;
                                } else if (weight > 51 && weight < 61) {
                                    volume = 12;
                                } else if (weight > 61 && weight < 71) {
                                    volume = 14;
                                } else if (weight > 71 && weight < 81) {
                                    volume = 16;
                                } else if (weight > 81 && weight < 91) {
                                    volume = 18;
                                } else if (weight > 91 && weight < 101) {
                                    volume = 20;
                                }
                                AudioManager audio = (AudioManager) MyApplication.getInstance().getSystemService(Service.AUDIO_SERVICE);
                                audio.setStreamVolume(AudioManager.STREAM_MUSIC, volume, AudioManager.FLAG_PLAY_SOUND);
                            }


                            if (url1.contains("mp4")) {
                                try {
                                    isFileEmpty = true;
                                    boolean isVideoEmpty = false;
                                    List<String> videoFile = LogUtils.getVideoFile();

                                    String substring = url1.substring(url1.length() - 36);
                                    if (videoFile == null || videoFile.size() == 0) {
                                        EventBus.getDefault().post(new UploadVideoEvent(url1));
                                    } else {
                                        for (int j = 0; j < videoFile.size(); j++) {

                                            String s = videoFile.get(0);
                                            Log.i("onResponseonResponse", "onResponse: " + s);

                                            if (substring.equals(videoFile.get(j))) {
                                                isVideoEmpty = true;
                                            }
                                        }

                                        if (!isVideoEmpty) {
                                            EventBus.getDefault().post(new UploadVideoEvent(url1));
                                        }
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }


                    if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
                        try {
                            List<String> videoFile = LogUtils.getVideoFile();
                            for (int i = 0; i < videoFile.size(); i++) {
                                boolean isVideoEmpty = false;
                                for (AdvertInfo advertInfo : advertInfos) {
                                    String substring = advertInfo.getResourceUrlH().substring(advertInfo.getResourceUrlH().length() - 36);
                                    if (videoFile.get(i).contains(substring)) {
                                        isVideoEmpty = true;
                                    }
                                }
                                if (!isVideoEmpty) {
                                    PhoneUtil.deleteVideo(videoFile.get(i));
                                    PhoneUtil.deleteVideo2(videoFile.get(i));
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    } else if (MyApplication.getInstance().getPlatform().equals(Platform.A40)) {
                        try {
                            List<String> videoFile = LogUtils.getVideoFile();
                            for (int i = 0; i < videoFile.size(); i++) {
                                boolean isVideoEmpty = false;
                                for (AdvertInfo advertInfo : advertInfos) {
                                    String substring = advertInfo.getResourceUrlH().substring(advertInfo.getResourceUrlH().length() - 36);
                                    if (videoFile.get(i).contains(substring)) {
                                        isVideoEmpty = true;
                                    }
                                }
                                if (!isVideoEmpty) {
                                    PhoneUtil.deleteVideo(videoFile.get(i));
                                    PhoneUtil.deleteVideo2(videoFile.get(i));
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    } else if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
                        try {
                            List<String> videoFile = LogUtils.getVideoFile();
                            for (int i = 0; i < videoFile.size(); i++) {
                                boolean isVideoEmpty = false;
                                for (AdvertInfo2 advertInfo : advertInfos2) {
                                    String substring = advertInfo.getResourceUrlH().substring(advertInfo.getResourceUrlH().length() - 36);
                                    if (videoFile.get(i).contains(substring)) {
                                        isVideoEmpty = true;
                                    }
                                }
                                if (!isVideoEmpty) {
                                    PhoneUtil.deleteVideo(videoFile.get(i));
                                    PhoneUtil.deleteVideo2(videoFile.get(i));
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    } else {

                        try {
                            List<String> videoFile = LogUtils.getVideoFile();
                            for (int i = 0; i < videoFile.size(); i++) {
                                boolean isVideoEmpty = false;
                                for (AdvertInfo advertInfo : advertInfos) {
                                    String substring = advertInfo.getResourceUrlW().substring(advertInfo.getResourceUrlW().length() - 36);
                                    if (videoFile.get(i).contains(substring)) {
                                        isVideoEmpty = true;
                                    }
                                }

                                if (!isVideoEmpty) {
                                    PhoneUtil.deleteVideo(videoFile.get(i));
                                    PhoneUtil.deleteVideo2(videoFile.get(i));
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    File file = new File(ADVERT_FILE);
                    if (!file.exists()) {
                        FileUtils.forceMkdirParent(file);
                    }

                    FileUtils.writeStringToFile(file, JsonUtil.toJson(advertInfos), Charset.forName("UTF-8"));
                    //后台没传视频，就删除本地所有的视频
                    if (!isFileEmpty) {
                        try {
                            PhoneUtil.deleteAllFile();
                            PhoneUtil.deleteAllFile2();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    EventBus.getDefault().post(new PlayVideoEvent());
                } catch (Exception e) {
                    EventBus.getDefault().post(new PlayVideoEvent());
                }
            }
        };
        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                EventBus.getDefault().post(new PlayVideoEvent());
            }
        };

        Log.i("bingbing", "requestAdvert: " + url);
        JsonObjectRequest request = new JsonObjectRequest(url, listener, error);
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(30 * 1000, 3, 1.0f));
        MyApplication.getInstance().getRequestQueue().add(request);
    }
}
