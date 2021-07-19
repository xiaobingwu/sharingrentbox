package com.sharing.app.rentbox.bean.serialportdata;

import com.sharing.app.rentbox.utils.ByteUtils;

import org.apache.commons.lang3.ArrayUtils;

public class Pinboard {
    private int[] data;

    private int index;

    private int  ioIndex;

    private int undefined1;

    private int undefined2;

    private int temp;

    private int softVersion;

    private int hardVersion;

    public Pinboard(int[] data, int ioIndex) {
        this.data = data;
        this.ioIndex = ioIndex;
        index = data[0];
        undefined1 = data[1];
        undefined2 = data[2];
        temp = data[3];
        softVersion = data[4];
        hardVersion = data[5];

    }
    public static void main(String[] args) {
        byte[] asd = new byte[]{10,20,30,40,50};
        byte[] asdaad = new byte[]{60,70,80,90,100};
        byte[] bytes = ArrayUtils.addAll(asd, asdaad);
        System.out.println(ByteUtils.to16Hexs(bytes));
    }

    public int[] getData() {
        return data;
    }

    public int getIndex() {
        return index;
    }

    public int getUndefined1() {
        return undefined1;
    }

    public int getUndefined2() {
        return undefined2;
    }

    public int getTemp() {
        return temp;
    }

    public int getSoftVersion() {
        return softVersion;
    }

    public int getHardVersion() {
        return hardVersion;
    }

    public int getIoIndex() {
        return ioIndex;
    }
}
