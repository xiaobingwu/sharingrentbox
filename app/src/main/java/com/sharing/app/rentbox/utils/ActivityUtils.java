package com.sharing.app.rentbox.utils;

import android.app.ActivityManager;
import android.content.Context;
import android.graphics.PixelFormat;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.WindowManager;

import java.util.List;

public class ActivityUtils {

    CustomViewGroup view;
    WindowManager manager;
    /**
     * 判断某个界面是否在前台
     *
     * @param context   Context
     * @param className 界面的类名
     * @return 是否在前台显示
     */
    public static boolean isForeground(Context context, String className) {
        if (context == null || TextUtils.isEmpty(className))
            return false;
        ActivityManager am = (ActivityManager) context.getSystemService(context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> list = am.getRunningTasks(1);
        for (ActivityManager.RunningTaskInfo taskInfo : list) {
            if (taskInfo.topActivity.getShortClassName().contains(className)) { // 说明它已经启动了
                return true;
            }
        }
        return false;
    }


    /** 查看服务是否开启*/
    public static Boolean isServiceRunning(Context context, String serviceName) {
        //获取服务方法  参数 必须用大写的Context！！！
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningServiceInfo> infos = am.getRunningServices(100);
        for (ActivityManager.RunningServiceInfo info : infos) {
            String className = info.service.getClassName();
            if(serviceName.equals(className))
                return true;
        }
        return false;
    }


//    private static void prohibitDropDown(Context context) {
//        manager = ((WindowManager) context.getApplicationContext()
//                .getSystemService(Context.WINDOW_SERVICE));
//        WindowManager.LayoutParams localLayoutParams = new WindowManager.LayoutParams();
//        localLayoutParams.type = WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;
//        localLayoutParams.gravity = Gravity.TOP;
//        localLayoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|
//                // this is to enable the notification to recieve touch events
//                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
//                // Draws over status bar
//                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
//        localLayoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
//        localLayoutParams.height = (int) (50 * context.getResources()
//                .getDisplayMetrics().scaledDensity);
//        localLayoutParams.format = PixelFormat.TRANSPARENT;
//        view = new CustomViewGroup(context);
//        manager.addView(view, localLayoutParams);
//    }


    private static void allowDropDown(){




    }





}
