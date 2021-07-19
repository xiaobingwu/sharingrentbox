package com.sharing.app.rentbox.bean.serialportdata;


import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.serialport.SerialPortError;
import com.sharing.app.rentbox.serialport.SerialPortException;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.PreferencesUtils;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.RandomUtils;

import java.util.ArrayList;
import java.util.List;

public class ReceiveUpload extends SerialPortData {
    List<Panel> panels = new ArrayList<>();
    List<Store> stores = new ArrayList<>();
    private int ioindex;

    public ReceiveUpload(byte[] bytes, int ioindex) throws Exception {
        super(bytes);
        this.ioindex = ioindex;
        String hexs = ByteUtils.to16Hexs(bytes);
        int hole = getHole(bytes);
        PreferencesUtils.putInt(MyApplication.getInstance(),"hole",hole);
        if (super.getCmd() != 0X10) {
            throw new SerialPortException(SerialPortError.CMD);
        }

        int[] data = getData();
        //机芯数据81 = 转接板6 + （充电宝15） * 5
        int pinboardAndPowerbank = (hole * 15 + 6);
        int pinboardCount = data.length / pinboardAndPowerbank;
        for (int i = 0; i < pinboardCount; i++) {
            int[] pinboardData = ArrayUtils.subarray(data, (i * pinboardAndPowerbank), 6 + (i * pinboardAndPowerbank));
            Panel pinboard = new Panel(pinboardData, ioindex);
            panels.add(pinboard);
            for (int j = 0; j < hole; j++) {
                int[] powerbankData = ArrayUtils.subarray(data, (6 + (i * pinboardAndPowerbank) + (j * 15)), (21 + (i * pinboardAndPowerbank) + (j * 15)));
                Store powerbank = new Store(powerbankData, pinboard.getAddress(), ioindex);
                stores.add(powerbank);
            }
        }
    }

    /**
     * 至少电量
     *
     * @param limitPower
     * @return
     */
    public List<Store> getPowerbanksByPower(int limitPower) {
        List<Store> data = new ArrayList<>();
        for (Store item : stores) {
            if (item.getStatus() == 0X01 && item.getElectricity() > limitPower && item.getElectricity() <= 100) {
                data.add(item);
            }
        }
        return data;
    }


    public Store getRandomPowerbankByPower(int limitPower) {
        List<Store> data = getPowerbanksByPower(limitPower);
        if (data.size() == 0) {
            return null;
        } else if (data.size() == 1) {
            return data.get(0);
        } else {
            int index = RandomUtils.nextInt(0, data.size());
            return data.get(index);
        }
    }

    public List<Panel> getPanels() {
        return panels;
    }

    public List<Store> getStores() {
        return stores;
    }

    public int getIoindex() {
        return ioindex;
    }


    /**
     * 获取机芯孔位数量
     *
     * @return
     */
    public int getHole() {
        return ReceiveUpload.getHole(getBytes());
    }

    /**
     * 获取机芯孔位数量
     *
     * @return
     */
    public static int getHole(byte[] bytes) {
        //排除头部4字节，尾部校验1字节
        float size = bytes.length - 5;

        //机芯公共字节6  孔位字节15
        Float pinboard = size / (6 + 15 * 2);   //机芯数量

        //单机芯（2口）
        if (pinboard == 1) {
            return 2;
        }

        //多机芯（5口）
        pinboard = size / (6 + 15 * 5);
        if (pinboard % pinboard.intValue() == 0) {
            return 5;
        }

        //多机芯（6口）
        pinboard = size / (6 + 15 * 6);
        if (pinboard % pinboard.intValue() == 0) {
            return 6;
        }

        //多机芯（8口）
        pinboard = size / (6 + 15 * 8);
        if (pinboard % pinboard.intValue() == 0) {
            return 8;
        }

        return 0;
    }
}
