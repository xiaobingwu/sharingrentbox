package com.sharing.app.rentbox.serialport;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import android.serialport.SerialPort;
import android.util.Log;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.event.SerialPortLogEvent;
import com.sharing.app.rentbox.event.TestHoldEvent2;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.CMDInfo;
import com.sharing.app.rentbox.utils.LayerUtil;
import com.sharing.app.rentbox.utils.TimeUtils;

import org.apache.commons.lang3.ArrayUtils;
import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.List;


public class SerialPortService extends Service {
    public static final String TAG = SerialPortService.class.getName();
    private SerialPort mSerialPort;
    private OutputStream mOutputStream;
    private InputStream mInputStream;
    private static SerialPortService instance;
    private ReadThread mReadThread;
    private int uartBaudrate = 115200;
    private int length = 0;
    private List<Byte> bytes = new ArrayList<>();
    private SerialPortCallback serialPortCallback;

    public static SerialPortService getInstance() {
        if (instance == null) {
            instance = new SerialPortService();
        }
        return instance;
    }

    public void start() throws Exception {
        if (mSerialPort != null) {
            EventBus.getDefault().post(new SerialPortLogEvent("串口已打开！"));
            return;
        }

        EventBus.getDefault().post(new SerialPortLogEvent("打开串口"));
        mSerialPort = new SerialPort(new File(MyApplication.getInstance().getPlatform().getSerialPort1()), uartBaudrate);
        mOutputStream = mSerialPort.getOutputStream();
        mInputStream = mSerialPort.getInputStream();
        mReadThread = new ReadThread();
        mReadThread.start();

        Log.i("testserialport", "openSerialPort: ");

    }

    int count = 0;
    byte[] trulyData;
    int trueSize;
    int totalSize = 0;
    static long mcuMsgReadTime = 0;

    /**
     * 读串口数据
     */
    private int index = 0;
    private long lastReadTime = 0;
    private static long startTime;
    public boolean isReadThread = true;

    public class ReadThread extends Thread {
        @Override
        public void run() {
            super.run();
            while (isReadThread && !interrupted()) {
                try {
                    int size;
                    byte[] buffer = new byte[1024];

                    if (mInputStream == null) return;
                    mcuMsgReadTime = TimeUtils.getCurrentTime();
                    startTime = mcuMsgReadTime;
                    size = mInputStream.read(buffer);




                    if (count == 1) {
                            if (lastReadTime > 0) {
                            long time = System.currentTimeMillis() - lastReadTime;
                            if (time > 500) {
                                count = 0;
                                lastReadTime = 0;
                            }
                        }
                    }

                    lastReadTime = System.currentTimeMillis();
                    if (((buffer[0] & 0xff) == 0xA8 && (buffer[1] & 0xff) * 256 + (buffer[2] & 0xff) > size) || count == 1) {//分流处理
                        readCmd(buffer, size);
                    } else {
                        List<CMDInfo> infoList = new ArrayList<>();
                        int len = 0;
                        int index = 0;
                        int lastIndex = 1;
                        parsingCmd(buffer, infoList, len, index, lastIndex, size);
                        for (CMDInfo info : infoList) {
                            readCmd(info.getBytes(), info.getSize());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) {

        long l = System.currentTimeMillis();


        System.out.println(l);
        int i = 0;
        while (i < 100000){
            System.out.println(i);
            i++;
            try {
                i++;
                if(i == 99990){
                    long l2 = System.currentTimeMillis();
                    System.out.println(l2+"//////////////");
                    throw new Exception("asdsad");
                }
            }
            catch (Exception e){
                //e.printStackTrace();
                System.out.println("sssss");
            }
        }
    }


    /**
     * 解析指令信息
     *
     * @param buffer
     * @param size
     */
    private void readCmd(byte[] buffer, int size) {
        switch (count) {
            case 0:
                if ((buffer[0] & 0xff) == 0xA8) {
                    index = 0;
                    trueSize = (buffer[1] & 0xff) * 256 + (buffer[ 2] & 0xff);
                    trulyData = new byte[trueSize];
                    totalSize = size;
                    if (trueSize < size) {
                        size = trueSize;
                    }
                    for (int i = 0; i < size; i++) {
                        trulyData[i] = buffer[i];
                        index++;
                    }
                    if (trueSize > size) {
                        count++;
                    } else {
                        count = 0;
                        totalSize = 0;
                        //读完数据处理
                        Log.i("readCmd1", "readCmd: " + ByteUtils.to16Hexs(trulyData));
                        try {
                            Byte[] bytes = toByte(trulyData);
                            serialPortCallback.messageArrived(ArrayUtils.toPrimitive(bytes));
                        } catch (SerialPortVerifyException e) {
                            e.printStackTrace();
                        }
                    }
                }
                break;
            case 1:
                Log.i("Serialport1", "run: "+ByteUtils.to16Hexs(buffer));
                for (int i = 0; i < size; i++) {
                    if (index >= trueSize) {
                        break;
                    }
//                    Log.d("xxxxx", trulyData.length + ":" + totalSize + ":" + buffer.length + ":" + i);
                    trulyData[totalSize + i] = buffer[i];
                    index++;
                }

                totalSize += size;
                if (trueSize <= totalSize) {
                    count = 0;
                    totalSize = 0;
                    //读完数据处理
                    Log.i("readCmd2", "readCmd: " + ByteUtils.to16Hexs(trulyData));
                    try {
                        Byte[] bytes = toByte(trulyData);
                        serialPortCallback.messageArrived(ArrayUtils.toPrimitive(bytes));
                    } catch (SerialPortVerifyException e) {
                        e.printStackTrace();
                    }

                }
                index = 0;
                break;
        }
    }

    //byte[] 转 Byte[]
    private Byte[] toByte(byte[] bytesPrim) {
        Byte[] bytes = new Byte[bytesPrim.length];
        int i = 0;
        for (byte b : bytesPrim) bytes[i++] = b; // Autoboxing
        return bytes;
    }


    /**
     * 分析指令信息数量
     *
     * @param cmd
     * @param infoList
     * @param len
     * @param index
     * @param lastIndex
     */
    private void parsingCmd(byte[] cmd, List<CMDInfo> infoList, int len, int index, int lastIndex, int size) {
        while (true) {
            if ((cmd[len] & 0xff) == 0xA8) {
                trueSize = (cmd[1 + len] & 0xff) * 256 + (cmd[2 + len] & 0xff);
                byte[] b = new byte[trueSize];
                for (int i = 0; i < trueSize; i++) {
                    if (size <= i + len)
                        break;
                    b[i] = cmd[i + len];
                    index++;
                }
                CMDInfo info = new CMDInfo(b, trueSize);
                if (validate(b))
                    infoList.add(info);
                len += trueSize;
                if (len >= size)
                    break;
            } else {
                if (len + lastIndex >= size)
                    break;
                if ((cmd[len + lastIndex] & 0xff) == 0xA8) {
                    parsingCmd(cmd, infoList, len + lastIndex, 0, lastIndex, size);
                    break;
                }
                lastIndex++;
            }
        }
    }


    /**
     * 校验
     *
     * @param buffer
     * @return
     */
    private boolean validate(final byte[] buffer) {
        if (!isReadThread)
            return false;
        if (buffer == null || buffer.length <= 2) {
            return false;

        }

        int size = (buffer[1] & 0xff) * 256 + (buffer[2] & 0xff);
        int total = 0;
        for (int i = 0; i < size - 1; i++) {
            byte b = buffer[i];
            int ii = b & 0xFF;
            total += ii;
        }

        int validate = (256 - (total % 256)) & 0xFF;
        int validateValue = buffer[size - 1] & 0xFF;

        return validate == validateValue;
    }

    public static String byteArrayToHexString(byte[] src) {
        if (src == null || src.length <= 0) {
            return null;
        }
        StringBuilder hexBuilder = new StringBuilder();
        for (byte aByte : src) {
            int data = aByte & 0xff;
            String hex = Integer.toHexString(data);
            String hexStr = hex.length() == 1 ? "0" + hex : hex;
            hexBuilder.append(hexStr);
            hexBuilder.append(" ");
        }
        return hexBuilder.toString().trim();
    }


    public void closeSerialPort() {
        try {
            if (mInputStream != null) {
                mInputStream.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            mInputStream = null;
        }
        try {
            if (mOutputStream != null) {
                mOutputStream.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            mOutputStream = null;
        }

        try {
            if (mSerialPort != null) {
                mSerialPort.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            mSerialPort = null;
        }

        if (mReadThread != null) {
            mReadThread.interrupt();
            bytes.clear();
            length = 0;
        }
    }


    @Override
    public void onCreate() {
        super.onCreate();

        if ((MyApplication.getInstance().getPlatform().getSerialPort1().length() == 0) || (uartBaudrate == -1)) {
            throw new InvalidParameterException();
        }
        try {
            if (mSerialPort == null) {
                mSerialPort = new SerialPort(new File(MyApplication.getInstance().getPlatform().getSerialPort1()), uartBaudrate);
                mOutputStream = mSerialPort.getOutputStream();
                mReadThread = new SerialPortService.ReadThread();
                mReadThread.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
        }
        EventBus.getDefault().register(this);
    }

    @Override
    public void onDestroy() {
        EventBus.getDefault().unregister(this);
//        closeSerialPort();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.m
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return super.onStartCommand(intent, flags, startId);
    }


    //发送串口数据
    public void sendMessage(byte[] bytes) {

        try {
            if (mOutputStream != null) {
                String hexs = ByteUtils.to16Hexs(bytes);
                mOutputStream.write(bytes);
                mOutputStream.flush();
                Log.i("bingbing", "发送串口1: " + hexs);

                if (serialPortCallback != null) {
                    serialPortCallback.sendMessage(bytes);
                }
            } else {
                LayerUtil.showToast("OutputStream==null");
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void setSerialPortCallback(SerialPortCallback serialPortCallback) {
        this.serialPortCallback = serialPortCallback;
    }


//    //读串口线程

//    private class ReadThread extends Thread {
//        @Override
//        public void run() {
//            super.run();
//            while (!interrupted()) {
//
//                try {
//                    byte[] buffer = new byte[4096];
//                    if (mInputStream == null) {
//                        continue;
//                    }
//                    int size = mInputStream.read(buffer);
//                    if (size == 0) {
//                        continue;
//                    }
//                    buffer = ArrayUtils.subarray(buffer, 0, size);
//
//                    if (serialPortCallback != null) {
//                        serialPortCallback.getMessage(buffer);
//                    }
//
//                    Log.i("SerialPortService", "run: "+ ByteUtil.to16Hexs(buffer));
//                    for (int i = 0; i < size; i++) {
//                        String valuew = ByteUtils.to16Hex(buffer[i]);
//                        if ((valuew.equals("A8") || valuew.contains("A8")) && buffer.length < 50) {
//                            EventBus.getDefault().post(new TestHoldEvent2(buffer));
//                        }
//
//                        int value = ByteUtils.toUnsignedInt(buffer[i]);
//                        if (value == 0XA8 && length == 0) {
//                            bytes.add(buffer[i]);
//                            length = SerialPortData.getJavaInt(ByteUtils.toUnsignedInts(buffer[1], buffer[2]));
//                            continue;
//                        }
//
//                        if (length > 0) {
//                            bytes.add(buffer[i]);
//                        }
//
//                        if (length > 0 && length == bytes.size()) {
//                            Byte[] result = bytes.toArray(new Byte[length]);
//
//                            if (serialPortCallback != null) {
//                                serialPortCallback.messageArrived(ArrayUtils.toPrimitive(result));
//                            }
//                            clear();
//                            System.gc();
//                        }
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                    Log.d("bing", "第一个串口读取数据失败");
//                }
//            }
//        }
//    }

}
