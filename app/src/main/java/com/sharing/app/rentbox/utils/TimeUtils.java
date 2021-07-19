package com.sharing.app.rentbox.utils;

import android.os.SystemClock;
import android.text.TextUtils;
import android.text.format.Time;

import com.sharing.app.rentbox.MyApplication;

import java.util.Timer;
import java.util.TimerTask;

public class TimeUtils {

    private static Timer mCycleTimer;
    private static TimerTask mCycleTask;
    private static SntpClient mNtpClient;
    private static boolean isInErrorCycle;
    private static boolean isTurnToSuccess;

    public static void startCalibrateTime(final String mhostAddress, final int cycleTime) {
        if (mCycleTimer != null) {
            mCycleTask.cancel();
            mCycleTimer.cancel();
            mCycleTimer.purge();
            mCycleTask = null;
            mCycleTimer = null;
        }
        mCycleTask = new TimerTask() {
            @Override
            public void run() {
                long time = getTimeFromNtpServer(mhostAddress);//从获取ntp服务器上获取时间
                if (time == -1) {
                    PreferencesUtils.putInt(MyApplication.getInstance().getApplicationContext(),"time",2);
                } else {
                    SystemClock.setCurrentTimeMillis(time);//设置系统时间
                    PreferencesUtils.putInt(MyApplication.getInstance().getApplicationContext(),"time",1);
                }
                if (isTurnToSuccess) {
                    isTurnToSuccess = false;
                }
            }

            @Override
            public boolean cancel() {
                return super.cancel();
            }
        };
        mCycleTimer = new Timer();
        mCycleTimer.schedule(mCycleTask, 1000, cycleTime);
    }


    public static long getTimeFromNtpServer(String hostAddress) {
        if (TextUtils.isEmpty(hostAddress)) {
            return -1;
        }
        if (mNtpClient == null) {
            mNtpClient = new SntpClient();
        }
        boolean isSuccessful = mNtpClient.requestTime(hostAddress, 20000);
        if (isSuccessful) {
            long now = mNtpClient.getNtpTime();//now就是获取的时间
            if (isInErrorCycle) {
                if (!isTurnToSuccess) {
                    isTurnToSuccess = true;
                }
                isInErrorCycle = false;
            }
            return now;
        } else {
            if (!isInErrorCycle) {
                isInErrorCycle = true;
                isTurnToSuccess = false;
            }

        }
        return -1;
    }



    public static void stopCalibrateTimer() {
        if (mCycleTimer != null) {
            mCycleTask.cancel();
            mCycleTimer.cancel();
            mCycleTimer.purge();
            mCycleTask = null;
            mCycleTimer = null;
        }
    }






    /**
     * 获取系统当前时间
     * @return
     */
    public static long getCurrentTime() {
        long currentTimeMillis = System.currentTimeMillis();
        return currentTimeMillis;
    }


    /**
     * 判断当前系统时间是否在指定时间的范围内
     *
     * beginHour 开始小时,例如22
     * beginMin  开始小时的分钟数,例如30
     * endHour   结束小时,例如 8
     * endMin    结束小时的分钟数,例如0
     * true表示在范围内, 否则false
     */
    public static boolean isCurrentInTimeScope(int beginHour, int beginMin, int endHour, int endMin) {
        boolean result = false;
        final long aDayInMillis = 1000 * 60 * 60 * 24;
        final long currentTimeMillis = System.currentTimeMillis();
        Time now = new Time();
        now.set(currentTimeMillis);
        Time startTime = new Time();
        startTime.set(currentTimeMillis);
        startTime.hour = beginHour;
        startTime.minute = beginMin;
        Time endTime = new Time();
        endTime.set(currentTimeMillis);
        endTime.hour = endHour;
        endTime.minute = endMin;
        // 跨天的特殊情况(比如22:00-8:00)
        if (!startTime.before(endTime)) {
            startTime.set(startTime.toMillis(true) - aDayInMillis);
            result = !now.before(startTime) && !now.after(endTime); // startTime <= now <= endTime
            Time startTimeInThisDay = new Time();
            startTimeInThisDay.set(startTime.toMillis(true) + aDayInMillis);
            if (!now.before(startTimeInThisDay)) {
                result = true;
            }
        } else {
            //普通情况(比如 8:00 - 14:00)
            result = !now.before(startTime) && !now.after(endTime); // startTime <= now <= endTime
        }
        return result;
    }


}
