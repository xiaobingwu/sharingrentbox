package com.sharing.app.rentbox.update.utils;

import android.os.Environment;
import android.util.Log;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.serialportdata.Panel;
import com.sharing.app.rentbox.bean.serialportdata.ReceiveUpload;
import com.sharing.app.rentbox.bean.serialportdata.SerialPortData;
import com.sharing.app.rentbox.event.DownloadEvent;
import com.sharing.app.rentbox.event.DownloadEvent2;
import com.sharing.app.rentbox.update.bean.DataBean;
import com.sharing.app.rentbox.update.bean.DataBean2;
import com.sharing.app.rentbox.update.bean.UpdateBean;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.DownloadUtils;
import com.sharing.app.rentbox.utils.LayerUtil;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class UpdateUtils {

    //小机柜升级的机芯文件=========================================================================================================start
    public static void UpdateMachine() throws Exception {
        final Response.Listener<JSONObject> listener = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    JSONObject jsonObjectALL = new JSONObject(response.toString());
                    String data = jsonObjectALL.optString("data", null);

                    DataBean dataBean = new DataBean(data);
                    MyApplication.getInstance().setDataBean(dataBean);

                    /*if (!TextUtils.isEmpty(data)) {
                        JSONObject jsonObject = new JSONObject(data);
                        String file_name = jsonObject.optString("file_name", null);
                        String file_url1 = jsonObject.optString("file_url1", null);

                        Update update = new Update(file_name, file_url1);
                        MyApplication.getInstance().setUpdate(update);
                        DownBin(file_url1, file_name);
                    }*/
                    try {
                        String s = dataBean.getFileName().replaceAll(".bin", "");
                        Log.i("bingbing", "onResponse: "+s);
                        String[] split1 = s.split("_");
                        String versionS = split1[1].substring(split1[1].length() - 3, split1[1].length());
                        int i = Integer.parseInt(ByteUtils.to16Hex(ByteUtils.toUnsignedInt(versionS)));
                        int viersion = 0;
                        List<Panel> panels = MyApplication.getInstance().getReceiveUploadAll().getIo0().getPanels();
                        for (Panel panel : panels) {
                            if (panel.getViersion() != 0){
                                viersion = ByteUtils.toUnsignedInt(ByteUtils.to16Hex(panel.getViersion()));
                            }
                        }
                        if (viersion != i) {
                            if (dataBean.getUrl() != null && dataBean.getFileName() != null) {
                                DownBin(dataBean.getUrl(), dataBean.getFileName());
                            }
                        } else {

                            UpdateMachine2();
                            LayerUtil.showToast("机芯版本一致，请尝试其他版本");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

            }
        };

        String url = "https://s.dudubox.com/sw/api/iot/app/version/publish/mcu?appUuid=b927ecf3f7cc49c0a458d5fddb8f8560&sign=b3cdde748f102cdc2efd0f1650c09d01";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, listener, error);
        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); //20秒超时
        MyApplication.getInstance().getRequestQueue().add(request);
    }

    public static void DownBin(String url, String file_name) {

        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/_UPDATE";
        DownloadUtils.getInstance().downloadBin(url, path, file_name, new DownloadUtils.OnDownloadListener() {
            @Override
            public void onBefore() {

            }

            @Override
            public void onFinish() {

            }

            @Override
            public void onDownloadSuccess(String fileName, String md5) {
                LayerUtil.showToast("下载成功");
                EventBus.getDefault().postSticky(new DownloadEvent(4,"下载升级文件成功..."));

            }

            @Override
            public void onDownloading(int progress) {

            }

            @Override
            public void onDownloadFailed(Exception ex) {
                LayerUtil.showToast("下载机芯文件失败");
            }
        });
    }



    public static void UpdateMachine2() throws Exception {
        final Response.Listener<JSONObject> listener = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    JSONObject jsonObjectALL = new JSONObject(response.toString());
                    String data = jsonObjectALL.optString("data", null);

                    DataBean2 dataBean2 = new DataBean2(data);
                    MyApplication.getInstance().setDataBean2(dataBean2);

                    /*if (!TextUtils.isEmpty(data)) {
                        JSONObject jsonObject = new JSONObject(data);
                        String file_name = jsonObject.optString("file_name", null);
                        String file_url1 = jsonObject.optString("file_url1", null);

                        Update update = new Update(file_name, file_url1);
                        MyApplication.getInstance().setUpdate(update);
                        DownBin(file_url1, file_name);
                    }*/
                    try {
                        String s = dataBean2.getFileName().replaceAll(".bin", "");
                        String[] split1 = s.split("_");
                        String versionS = split1[1].substring(split1[1].length() - 3, split1[1].length());
                        int i = Integer.parseInt(ByteUtils.to16Hex(ByteUtils.toUnsignedInt(versionS)));
                        int viersion = 0;
                        List<Panel> panels = MyApplication.getInstance().getReceiveUploadAll().getIo1().getPanels();
                        for (Panel panel : panels) {
                            if (panel.getViersion() != 0){
                                viersion = ByteUtils.toUnsignedInt(ByteUtils.to16Hex(panel.getViersion()));
                            }
                        }
                        if (viersion != i) {
                            if (dataBean2.getUrl() != null && dataBean2.getFileName() != null) {
                                DownBin2(dataBean2.getUrl(), dataBean2.getFileName());
                            }
                        } else {
                            LayerUtil.showToast("机芯版本2一致，请尝试其他版本");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

            }
        };

        String url = "https://s.dudubox.com/sw/api/iot/app/version/publish/mcu?appUuid=b927ecf3f7cc49c0a458d5fddb8f8560&sign=b3cdde748f102cdc2efd0f1650c09d01";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, listener, error);
        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); //20秒超时
        MyApplication.getInstance().getRequestQueue().add(request);
    }


    public static void DownBin2(String url, String file_name) {

        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/_UPDATE";
        DownloadUtils.getInstance().downloadBin(url, path, file_name, new DownloadUtils.OnDownloadListener() {
            @Override
            public void onBefore() {

            }

            @Override
            public void onFinish() {

            }

            @Override
            public void onDownloadSuccess(String fileName, String md5) {
                LayerUtil.showToast("下载成功");
                EventBus.getDefault().postSticky(new DownloadEvent2(4,"下载升级文件成功2..."));

            }

            @Override
            public void onDownloading(int progress) {

            }

            @Override
            public void onDownloadFailed(Exception ex) {
                LayerUtil.showToast("下载机芯文件失败");
            }
        });
    }
    //小机柜升级的机芯文件=========================================================================================================end










    //大机柜升级的机芯文件=========================================================================================================start
    public static void UpdateBigMachine() throws Exception {
            final Response.Listener<JSONObject> listener = new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        JSONObject jsonObjectALL = new JSONObject(response.toString());
                        String data = jsonObjectALL.optString("data", null);

                        DataBean dataBean = new DataBean(data);
                        MyApplication.getInstance().setDataBean(dataBean);

                        try {
                            String s = dataBean.getFileName().replaceAll(".bin", "");
                            String[] split1 = s.split("_");
                            String versionS = split1[1].substring(split1[1].length() - 3, split1[1].length());
                            int i = Integer.parseInt(ByteUtils.to16Hex(ByteUtils.toUnsignedInt(versionS)));
                            int version = 0;


                            List<Panel> panels = MyApplication.getInstance().getReceiveUploadAll().getIo0().getPanels();
                            for (Panel panel : panels) {
                                if (panel.getViersion() != 0) {
                                    version = panel.getViersion();
                                }
                            }

                            Log.i("bingbing", "onResponse: "+s+version);

                            if (version != i) {
                                if (dataBean.getUrl() != null && dataBean.getFileName() != null) {
                                    DownBigMachine(dataBean.getUrl(), dataBean.getFileName());
                                }
                            } else {
                                LayerUtil.showToast("机芯版本一致，请尝试其他版本");
                                UpdateUtils.UpdatePinBoard2();
                            }
                        } catch (Exception e) {
                            if (dataBean.getUrl() != null && dataBean.getFileName() != null) {
                                DownBigMachine(dataBean.getUrl(), dataBean.getFileName());
                            }
                            e.printStackTrace();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            Response.ErrorListener error = new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            };

            String url = "https://s.dudubox.com/sw/api/iot/app/version/publish/mcu?appUuid=b927ecf3f7cc49c0a458d5fddb8f8560&sign=b3cdde748f102cdc2efd0f1650c09d01";
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, listener, error);
            request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); //20秒超时
            MyApplication.getInstance().getRequestQueue().add(request);
        }







    //大机柜升级的机芯文件=========================================================================================================start
    public static void UpdateBigMachine2() throws Exception {
            final Response.Listener<JSONObject> listener = new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        JSONObject jsonObjectALL = new JSONObject(response.toString());
                        String data = jsonObjectALL.optString("data", null);

                        DataBean2 dataBean2 = new DataBean2(data);
                        MyApplication.getInstance().setDataBean2(dataBean2);

                        try {
                            String s = dataBean2.getFileName().replaceAll(".bin", "");
                            String[] split1 = s.split("_");
                            String versionS = split1[1].substring(split1[1].length() - 3, split1[1].length());
                            int i = Integer.parseInt(ByteUtils.to16Hex(ByteUtils.toUnsignedInt(versionS)));
                            int version = 0;


                            List<Panel> panels = MyApplication.getInstance().getReceiveUploadAll().getIo0().getPanels();
                            for (Panel panel : panels) {
                                if (panel.getViersion() != 0) {
                                    version = panel.getViersion();
                                }
                            }

                            Log.i("bingbing", "onResponse: "+s+version);


                            if (version != i) {
                                if (dataBean2.getUrl() != null && dataBean2.getFileName() != null) {
                                    DownBigMachine2(dataBean2.getUrl(), dataBean2.getFileName());
                                }
                            } else {
                                LayerUtil.showToast("机芯版本2一致，请尝试其他版本");
                                try {
                                    ReceiveUpload io1 = MyApplication.getInstance().getReceiveUploadAll().getIo1();
                                    if (io1 != null){
                                        LayerUtil.showToast("下载机芯文件2成功...");
                                        EventBus.getDefault().postSticky(new DownloadEvent2(4,"下载机芯文件2成功..."));
                                    }
                                }catch (Exception e){
                                    e.printStackTrace();
                                    LayerUtil.showToast("第二个机芯文件没数据");
                                }
                            }
                        } catch (Exception e) {
                            if (dataBean2.getUrl() != null && dataBean2.getFileName() != null) {
                                DownBigMachine2(dataBean2.getUrl(), dataBean2.getFileName());
                            }
                            e.printStackTrace();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            Response.ErrorListener error = new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            };

            String url = "https://s.dudubox.com/sw/api/iot/app/version/publish/mcu?appUuid=b927ecf3f7cc49c0a458d5fddb8f8560&sign=b3cdde748f102cdc2efd0f1650c09d01";
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, listener, error);
            request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); //20秒超时
            MyApplication.getInstance().getRequestQueue().add(request);
        }



    public static void DownBigMachine(String url, String file_name) {

        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/_UPDATE";
        DownloadUtils.getInstance().downloadBin(url, path, file_name, new DownloadUtils.OnDownloadListener() {
            @Override
            public void onBefore() {

            }

            @Override
            public void onFinish() {

            }

            @Override
            public void onDownloadSuccess(String fileName, String md5) {
                LayerUtil.showToast("下载大机器机芯文件成功");
                EventBus.getDefault().postSticky(new DownloadEvent(4,"下载大机器文件成功..."));

            }

            @Override
            public void onDownloading(int progress) {

            }

            @Override
            public void onDownloadFailed(Exception ex) {
            LayerUtil.showToast("下载机芯文件失败");
            }
        });
    }

    //大机柜升级的机芯文件=========================================================================================================end





    public static void DownBigMachine2(String url, String file_name) {

        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/_UPDATE";
        DownloadUtils.getInstance().downloadBin(url, path, file_name, new DownloadUtils.OnDownloadListener() {
            @Override
            public void onBefore() {

            }

            @Override
            public void onFinish() {

            }

            @Override
            public void onDownloadSuccess(String fileName, String md5) {
                LayerUtil.showToast("下载大机器机芯2文件成功");
                EventBus.getDefault().postSticky(new DownloadEvent2(4,"下载大机器2文件成功..."));

            }

            @Override
            public void onDownloading(int progress) {

            }

            @Override
            public void onDownloadFailed(Exception ex) {
            LayerUtil.showToast("下载机芯文件失败");
            }
        });
    }

    //大机柜升级的机芯文件=========================================================================================================end









    //大机柜升级的转接板文件=========================================================================================================start
    public static void UpdatePinBoard() throws Exception {
            final Response.Listener<JSONObject> listener = new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        JSONObject jsonObjectALL = new JSONObject(response.toString());
                        String data = jsonObjectALL.optString("data", null);

                        DataBean dataBean = new DataBean(data);
                        MyApplication.getInstance().setDataBean(dataBean);

                        try {
                            String s = dataBean.getFileName().replaceAll(".bin", "");
                            String[] split1 = s.split("_");
                            String versionS = split1[1].substring(split1[1].length() - 3, split1[1].length());
                            int i = Integer.parseInt(ByteUtils.to16Hex(ByteUtils.toUnsignedInt(versionS)));
                            int viersion = 0;
                            List<Panel> panels = MyApplication.getInstance().getReceiveUploadAll().getIo0().getPanels();
                            for (Panel panel : panels) {
                                if (panel.getStay1() != 0) {
                                    viersion = panel.getStay1();
                                }
                            }
                            if (viersion != i) {
                                if (dataBean.getUrl() != null && dataBean.getFileName() != null) {
                                    DownPinBoard(dataBean.getUrl(), dataBean.getFileName());
                                }
                            } else {

                                LayerUtil.showToast("转接板一版本一致，正在尝试升级机芯");
                                UpdateBigMachine();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            Response.ErrorListener error = new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    LayerUtil.showToast("转接板请求失败");
                }
            };

            String url = "https://s.dudubox.com/sw/api/iot/app/version/publish/mcu?appUuid=9cb84c7c84c245a6a97e8a12d8e2efc7&sign=560f834fbe23e786faa62bd0e9c0cc11";
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, listener, error);
            request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); //20秒超时
            MyApplication.getInstance().getRequestQueue().add(request);
        }




    //大机柜升级的转接板文件=========================================================================================================start
    public static void UpdatePinBoard2() throws Exception {
            final Response.Listener<JSONObject> listener = new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        JSONObject jsonObjectALL = new JSONObject(response.toString());
                        String data = jsonObjectALL.optString("data", null);

                        DataBean2 dataBean2 = new DataBean2(data);
                        MyApplication.getInstance().setDataBean2(dataBean2);

                        try {
                            String s = dataBean2.getFileName().replaceAll(".bin", "");
                            String[] split1 = s.split("_");
                            String versionS = split1[1].substring(split1[1].length() - 3, split1[1].length());
                            int i = Integer.parseInt(ByteUtils.to16Hex(ByteUtils.toUnsignedInt(versionS)));
                            int viersion = 0;
                            List<Panel> panels = MyApplication.getInstance().getReceiveUploadAll().getIo1().getPanels();
                            for (Panel panel : panels) {
                                if (panel.getStay1() != 0) {
                                    viersion = panel.getStay1();
                                }
                            }
                            if (viersion != i) {
                                if (dataBean2.getUrl() != null && dataBean2.getFileName() != null) {
                                    DownPinBoard2(dataBean2.getUrl(), dataBean2.getFileName());
                                }
                            } else {
                                LayerUtil.showToast("转接板二版本一致，正在尝试升级机芯2");
                                UpdateBigMachine2();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            Response.ErrorListener error = new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    LayerUtil.showToast("转接板请求失败");
                }
            };

            String url = "https://s.dudubox.com/sw/api/iot/app/version/publish/mcu?appUuid=9cb84c7c84c245a6a97e8a12d8e2efc7&sign=560f834fbe23e786faa62bd0e9c0cc11";
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, listener, error);
            request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); //20秒超时
            MyApplication.getInstance().getRequestQueue().add(request);
        }










    public static void DownPinBoard2(String url, String file_name) {

        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/_UPDATE";
        DownloadUtils.getInstance().downloadBin(url, path, file_name, new DownloadUtils.OnDownloadListener() {
            @Override
            public void onBefore() {

            }

            @Override
            public void onFinish() {

            }

            @Override
            public void onDownloadSuccess(String fileName, String md5) {
                try {
                    ReceiveUpload io1 = MyApplication.getInstance().getReceiveUploadAll().getIo1();
                    if (io1 != null){
                        LayerUtil.showToast("下载转接板2文件成功...");
                        EventBus.getDefault().postSticky(new DownloadEvent2(3,"下载转接板文件2成功..."));
                    }
                }catch (Exception e){
                    e.printStackTrace();
                    LayerUtil.showToast("第二个转接板没数据");
                }

            }

            @Override
            public void onDownloading(int progress) {

            }

            @Override
            public void onDownloadFailed(Exception ex) {
            LayerUtil.showToast("下载转接板2文件失败");
            }
        });
    }






    public static void DownPinBoard(String url, String file_name) {

        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/_UPDATE";
        DownloadUtils.getInstance().downloadBin(url, path, file_name, new DownloadUtils.OnDownloadListener() {
            @Override
            public void onBefore() {

            }

            @Override
            public void onFinish() {

            }

            @Override
            public void onDownloadSuccess(String fileName, String md5) {
                LayerUtil.showToast("下载转接板1文件成功");
                EventBus.getDefault().postSticky(new DownloadEvent(3,"下载转接板1文件成功..."));
            }

            @Override
            public void onDownloading(int progress) {

            }

            @Override
            public void onDownloadFailed(Exception ex) {
            LayerUtil.showToast("下载转接板1文件失败");
            }
        });
    }

    //大机柜升级的转接板文件=========================================================================================================end








    public static byte[] readasdasTxt(String filename) throws IOException {
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/_UPDATE/" + filename);
        InputStream input = null;
        input = new FileInputStream(file);
        int len = input.available();
        byte[] buffer = new byte[len];
        input.read(buffer);
        input.close();
        return buffer;
    }


    private byte[] InputStreamToByte(InputStream is) throws IOException {
        ByteArrayOutputStream bytestream = new ByteArrayOutputStream();
        int ch;
        while ((ch = is.read()) != -1) {
            bytestream.write(ch);
        }
        byte imgdata[] = bytestream.toByteArray();
        bytestream.close();
        return imgdata;
    }


}
