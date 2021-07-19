package com.sharing.app.rentbox.bean.serialportdata;


import android.util.Log;

import com.sharing.app.rentbox.mqtt.MqttService;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.JsonUtil;
import com.sharing.app.rentbox.utils.LogUtils;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class SerialPortData {
    private byte[] bytes;
    private int[] ints;
    private int head = 0XA8;
    private int[] length;
    private int cmd;
    private int[] data;
    private int not1;



    public SerialPortData(byte[] bytes) throws Exception {
        this.bytes = bytes;
        this.ints = ByteUtils.toUnsignedInts(bytes);

        if (bytes.length < 5) {
            throw new Exception("数据长度校验失败");
        }

        if (ints[0] != head) {
            throw new Exception("头码校验失败：" + ByteUtils.to16Hex(ints[0]));
        }

        this.length = new int[]{ints[1], ints[2]};
        if (getJavaInt(this.length) != bytes.length) {
            throw new Exception("长度校验失败");
        }

        this.cmd = this.ints[3];
        this.data = ArrayUtils.subarray(this.ints, 4, bytes.length - 1);
        this.not1 = getNOT1Value(ArrayUtils.subarray(this.ints, 0, bytes.length - 1));
        if (this.not1 != this.ints[bytes.length - 1]) {
            throw new Exception("补码校验失败");
        }
    }

    public SerialPortData(int cmd, int[] data) {
        this.cmd = cmd;
        this.data = data;
        this.length = getMcuInt(data.length + 5,2);   //头码+长度+补码=5

        this.ints = new int[data.length + 5];
        this.ints[0] = head;
        this.ints[1] = length[0];
        this.ints[2] = length[1];
        this.ints[3] = cmd;
        for (int i = 0; i < data.length; i++) {
            ints[i + 4] = data[i];
        }
        this.ints[ints.length - 1] = getNOT1Value(ints);
        this.bytes = ByteUtils.toBytes(ints);
    }

    /**
     * MCU长度为2个字节
     *
     * @param data
     * @return
     */
    public static int[] getMcuInt(int data, int length) {
        String hex = ByteUtils.to16Hex(data);
        hex = StringUtils.leftPad(hex, length * 2, "0");

        int[] value = new int[length];
        for (int i = 0; i < length; i++) {
            value[i] = ByteUtils.toUnsignedInt(hex.substring(i * 2, (i + 1) * 2));
        }
        return value;
    }


    /**
     * MCU长度为2个字节
     *
     * @param data
     * @return
     */
    public static int[] getMcuInt(long data, int length) {
        String hex = ByteUtils.to16Hex(data);
        hex = StringUtils.leftPad(hex, length * 2, "0");

        int[] value = new int[length];
        for (int i = 0; i < length; i++) {
            value[i] = ByteUtils.toUnsignedInt(hex.substring(i * 2, (i + 1) * 2));
        }
        return value;
    }

    public static Integer getJavaInt(int[] data) {
        String hexs = ByteUtils.to16Hexs(data);
        int value = ByteUtils.toUnsignedInt(hexs);
        return value;
    }

    /**
     * 取反+1
     *
     * @return
     */
    public static int getNOT1Value(int... datas) {
        int result = 0;
        for (int data : datas) {
            result += data;
        }
        result = ~result + 1;

        String hex = Integer.toHexString(result);
        result = ByteUtils.toUnsignedInt(hex.substring(hex.length() - 2));
        return result;
    }

    public static int[] reverse(int[] arr){
        for(int i = 0;i < arr.length / 2;i++){
            // 交换元素
            int temp = arr[arr.length -i - 1];
            arr[arr.length -i - 1] = arr[i];
            arr[i] = temp;
        }
        return arr;
    }





    public byte[] getBytes() {
        return bytes;
    }

    public int getHead() {
        return head;
    }

    public int getCmd() {
        return cmd;
    }

    public int[] getData() {
        return data;
    }

    public int getNot1() {
        return not1;
    }

    public int[] getInts() {
        return ints;
    }

    public int[] getLength() {
        return length;
    }
}
