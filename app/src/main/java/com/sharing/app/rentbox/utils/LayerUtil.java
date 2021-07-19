package com.sharing.app.rentbox.utils;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.support.v7.app.AlertDialog;
import android.view.WindowManager;
import android.widget.Toast;

import com.sharing.app.rentbox.MyApplication;

/**
 * Created by Administrator on 2018-05-14.
 */

public class LayerUtil {
    static ProgressDialog dialog;

    public static AlertDialog.Builder showMessage(Context context, String title, String msg) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setMessage(msg);
        builder.setPositiveButton("确定", null);
        builder.show();
        return builder;
    }

    public static void showToast(String msg) {
        showToast(msg, Toast.LENGTH_LONG);
    }

    public static void showToast(final String msg, final int duration) {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.post(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(MyApplication.getInstance().getApplicationContext(), msg, duration).show();
            }
        });

    }

    public static ProgressDialog showLoadingSpinner(Context context) {

        return showLoadingSpinner(context, "加载中，请稍后.");
    }

    public static ProgressDialog showLoadingSpinner(Context context, String msg) {
        dialog = new ProgressDialog(context);
        dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
        dialog.setMessage(msg);
        dialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        //dialog.setCancelable(false);
        dialog.show();
        return dialog;
    }

    public static void dismiss() {
        dialog.dismiss();
    }

    public static boolean isShow() {
        return dialog.isShowing();

    }

}
