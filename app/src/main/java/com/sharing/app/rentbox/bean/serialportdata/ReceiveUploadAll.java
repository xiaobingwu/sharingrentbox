package com.sharing.app.rentbox.bean.serialportdata;

import android.util.Log;

import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.utils.ByteUtils;
import com.sharing.app.rentbox.utils.JsonUtil;
import com.sharing.app.rentbox.utils.PreferencesUtils;

import org.apache.commons.lang3.ArrayUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;


import static com.sharing.app.rentbox.bean.serialportdata.SerialPortData.getMcuInt;
import static com.tencent.bugly.crashreport.crash.c.l;

public class ReceiveUploadAll {
    ReceiveUpload io0;

    ReceiveUpload io1;

    ReceiveUpload io2;

    List<Panel> panels = new LinkedList<>();
    List<Store> stores = new LinkedList<>();


    long lastUploadTime0 = 0;

    long lastUploadTime1 = 0;

    List<Store2> storeList = new ArrayList<>();
    List<Panel2> panel2List = new ArrayList<>();
    List<Store> storeArrayList = new ArrayList<>();

    public void setIo0(ReceiveUpload io0) {
        if (!JsonUtil.toJson(io0).equals(JsonUtil.toJson(this.io0))) {
            this.io0 = io0;
            this.reflush();
        }
        lastUploadTime0 = System.currentTimeMillis();
    }

    public void setIo0(byte[] bytes) throws Exception {
        ReceiveUpload receiveUpload = new ReceiveUpload(bytes, 0);
        setIo0(io0);
    }

    public void setIo1(ReceiveUpload io1) {
        if (!JsonUtil.toJson(io1).equals(JsonUtil.toJson(this.io1))) {
            this.io1 = io1;
            this.reflush();
        }
        lastUploadTime1 = System.currentTimeMillis();

    }

    public void setIo1(byte[] bytes) throws Exception {
        ReceiveUpload receiveUpload = new ReceiveUpload(bytes, 1);
        setIo1(receiveUpload.getBytes());
    }

    public void setIo2(ReceiveUpload io2) {
        this.io2 = io2;
        this.reflush();
    }

    public void setIo2(byte[] bytes) throws Exception {
        ReceiveUpload receiveUpload = new ReceiveUpload(bytes, 2);
        setIo2(io2);
    }


    //没收到数据，关闭串口，再去打开
    public boolean test0() {
        long currentTime = System.currentTimeMillis();
        boolean isEmpty = false;
        if ((currentTime - lastUploadTime0) / 1000 > 10) {
            isEmpty = true;
        }
        return isEmpty;
    }

    //没收到数据，关闭串口，再去打开
    public boolean test1() {
        long currentTime2 = System.currentTimeMillis();
        boolean isEmpty = false;
        if ((currentTime2 - lastUploadTime1) / 1000 > 10) {
            isEmpty = true;
        }
        return isEmpty;
    }

    public ReceiveUpload getIo0() {
        return io0;
    }

    public ReceiveUpload getIo1() {
        return io1;
    }

    public ReceiveUpload getIo2() {
        return io2;
    }

    public void reflush() {
        panels.clear();
        stores.clear();
        if (io0 != null) {
            panels.addAll(io0.getPanels());
            stores.addAll(io0.getStores());
        }
        if (io1 != null) {
            panels.addAll(io1.getPanels());
            stores.addAll(io1.getStores());
        }
        if (io2 != null) {
            panels.addAll(io2.getPanels());
            stores.addAll(io2.getStores());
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


    public byte[] getCheckData() {
        if (panels.size() == 0) {
            return null;
        }

        int[] data = panels.get(0).getData();

        for (Store item : stores) {
            ArrayUtils.addAll(data, item.getData());
        }

        SerialPortData serialPortData = new SerialPortData(0X10, data);
        return serialPortData.getBytes();
    }

    String d = "";

    //整机上报数据
    public byte[] getAllData() {
        d = "";
        if (panels.size() == 0 || stores.size() < 5) {
            return null;
        }

        byte[] data1 = null;
        byte[] data2 = null;

        try {
            data1 = ArrayUtils.subarray(getIo0().getBytes(), 4, getIo0().getBytes().length - 1);
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            data2 = ArrayUtils.subarray(getIo1().getBytes(), 4, getIo1().getBytes().length - 1);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (data1 == null && data2 == null) return null;

        byte[] data = null;
        if (data1 != null && data2 == null) {

            int[] mcuInt = getMcuInt((data1.length) + 5, 2);
            int[] int1 = ArrayUtils.addAll(ArrayUtils.addAll(new int[]{0XA8}, mcuInt), new int[]{0x10});
            int[] int2 = ArrayUtils.addAll(int1, ByteUtils.toUnsignedInts(data1));
            int not1Value = SerialPortData.getNOT1Value(int2);
            int[] int3 = ArrayUtils.addAll(int2, new int[]{not1Value});
            data = ByteUtils.toBytes(int3);
            Log.i("receiveuploadall", "第一个串口上报的数据: " + ByteUtils.to16Hexs(data));
        }

        if (data2 != null && data1 == null) {

            int[] mcuInt = getMcuInt((data2.length) + 5, 2);
            int[] int1 = ArrayUtils.addAll(ArrayUtils.addAll(new int[]{0XA8}, mcuInt), new int[]{0x10});
            int[] int2 = ArrayUtils.addAll(int1, ByteUtils.toUnsignedInts(data2));
            int not1Value = SerialPortData.getNOT1Value(int2);
            int[] int3 = ArrayUtils.addAll(int2, new int[]{not1Value});
            data = ByteUtils.toBytes(int3);
            Log.i("receiveuploadall", "第二个串口上报的数据: " + ByteUtils.to16Hexs(data));
        }

        if (data1 != null && data2 != null) {
            int q = 0;
            List<Store> stores = getIo1().getStores();
            List<Panel> panels = getIo1().getPanels();
            int i1 = (stores.size()) / panels.size();

            for (int j = 0; j < panels.size(); j++) {
                Panel panel = panels.get(j);
                int[] data4 = panel.getData();
                data4[0] = panel.getAddress() + ByteUtils.toUnsignedInt(String.valueOf(50));
                Panel2 panel2 = new Panel2(data4);
                panel2List.add(panel2);
                storeArrayList = stores.subList(q, q + i1);
                d += ByteUtils.to16Hexs(panel2.getData()) + " ";
                q += i1;
                getdata(storeArrayList);
                if (j == panel2List.size()) {
                    break;
                }
            }

            String[] split = d.split(" ");
            int[] mcuInt = getMcuInt((data1.length + data2.length) + 5, 2);
            int[] int1 = ArrayUtils.addAll(ArrayUtils.addAll(new int[]{0XA8}, mcuInt), new int[]{0x10});
            int[] int2 = ArrayUtils.addAll(ArrayUtils.addAll(int1, ByteUtils.toUnsignedInts(data1)), ByteUtils.toUnsignedInts(split));
            int not1Value = SerialPortData.getNOT1Value(int2);
            int[] int3 = ArrayUtils.addAll(int2, new int[]{not1Value});
            data = ByteUtils.toBytes(int3);
            Log.i("receiveuploadall", "两个串口上报的数据: " + ByteUtils.to16Hexs(data));
        }

//            int[] mcuInt = getMcuInt((data1.length + data2.length) + 5, 2);
//            int[] int1 = ArrayUtils.addAll(ArrayUtils.addAll(new int[]{0XA8}, mcuInt), new int[]{0x10});
//            int[] int2 = ArrayUtils.addAll(ArrayUtils.addAll(int1, ByteUtils.toUnsignedInts(data1)), ByteUtils.toUnsignedInts(data2));
//            int not1Value = SerialPortData.getNOT1Value(int2);
//            int[] int3 = ArrayUtils.addAll(int2, new int[]{not1Value});
//            data = ByteUtils.toBytes(int3);
//            Log.i("receiveuploadall", "两个串口上报的数据: " + ByteUtils.to16Hexs(data));
//        }
        return data;
    }


    private void getdata(List<Store> list) {
        int size = getIo0().getStores().size();
        for (int i = 0; i < list.size(); i++) {
            Store store = list.get(i);
            int[] data3 = store.getData();
            data3[0] = store.getIndex() + 30;
            Store2 store2 = new Store2(data3);
            storeList.add(store2);
            d += ByteUtils.to16Hexs(store2.getBytes()) + " ";

        }
    }


    //5个最高电量的充电宝
    public SerialPortData getCheckDatas() {
        if (panels.size() == 0 || stores.size() < 5) {
            return null;
        }

        List<Store> list = new ArrayList<>();
        List<Store> storeList = new ArrayList<>();

        List<Panel> list2 = new ArrayList<>();

        if (io0 != null) {
            list.addAll(io0.getStores());
            storeList.addAll(io0.getStores());
            list2.addAll(io0.getPanels());
        }
        if (io1 != null) {
            list.addAll(io1.getStores());
            storeList.addAll(io1.getStores());
            list2.addAll(io1.getPanels());
        }


        try {
            byte[] allData = getAllData();
            ReceiveUpload receiveUpload = new ReceiveUpload(allData, 0);
            List<Store> stores = receiveUpload.getStores();
            list = stores;
        } catch (Exception e) {
            e.printStackTrace();
        }

        Iterator<Store> it = list.iterator();
        while (it.hasNext()) {
            Store next = it.next();
            if (next.getElectricity() == 255 || next.getElectricity() == 0 || next.getStatus() != 1) {
                it.remove();
            }
        }


        //随机排序list
        Collections.shuffle(list);

        //电量最高排序
        Collections.sort(list, new Comparator<Store>() {
            public int compare(Store h1, Store h2) {
                int n = h1.getElectricity() - h2.getElectricity();
                if (n > 0)
                    return -1;
                else if (n == 0)
                    return 0;
                else
                    return 0;
            }
        });

        List<Store> myStores = list.subList(0, (list.size() > 5 ? 5 : list.size()));

        if (myStores.size() < 5) {
            for (Store store : storeList) {
                if (store.getElectricity() == 255 || store.getElectricity() == 0 || store.getStatus() != 1) {
                    myStores.add(store);
                }
                if (myStores.size() == 5) {
                    break;
                }
            }
        }

        int[] data = list2.get(0).getData();
        for (Store store : myStores) {
            data = ArrayUtils.addAll(data, store.getData());
        }

        SerialPortData serialPortData = new SerialPortData(0X10, data);
        return serialPortData;
    }


    //打开轮训充解析
    public List<Store> t() {
        if (io0 == null) {
            return null;
        }

        List<Store> list = new ArrayList<>();
        if (io0 != null) {
            list.addAll(io0.getStores());
        }

        Iterator<Store> it = list.iterator();
        while (it.hasNext()) {
            Store next = it.next();
            if (SerialPortData.getJavaInt(next.getSn()) == 0 || ByteUtils.toUnsignedInt(ByteUtils.to16Hex(next.getElectricity())) > 94) {
                it.remove();
            }
        }
//        List<Store> storeList = list.subList(0, (list.size() > 4 ? 4 : list.size()));
        List<Store> storeList = new ArrayList<>();

        try {

            if (MyApplication.getInstance().getConfigBean() != null || !MyApplication.getInstance().getConfigBean().getdRotationNumber().equals("")) {
                if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J) || MyApplication.getInstance().getPlatform().equals(Platform.MTK6373)) {
                    storeList = list.subList(0, list.size() > 5 ? 5 : list.size());
                } else {
                    storeList = list.subList(0, list.size() > 12 ? 12 : list.size());
                }
//                storeList = list.subList(0, list.size() > Integer.parseInt(MyApplication.getInstance().getConfigBean().getdRotationNumber()) ? Integer.parseInt(MyApplication.getInstance().getConfigBean().getdRotationNumber()) : list.size());
            } else {
                if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J) || MyApplication.getInstance().getPlatform().equals(Platform.MTK6373)) {
                    storeList = list.subList(0, list.size() > 5 ? 5 : list.size());
                } else {
                    storeList = list.subList(0, list.size() > 12 ? 12 : list.size());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J) || MyApplication.getInstance().getPlatform().equals(Platform.MTK6373)) {
                storeList = list.subList(0, list.size() > 5 ? 5 : list.size());
            } else {
                storeList = list.subList(0, list.size() > 12 ? 12 : list.size());
            }
        }

        return storeList;
    }


    //打开轮训充解析
    public List<Store> t1() {
        if (io1 == null) {
            return null;
        }
        List<Store> list = new ArrayList<>();
        if (io1 != null) {
            list.addAll(io1.getStores());
        }
        List<Store> myStores = null;

        try {
            Iterator<Store> it = list.iterator();
            while (it.hasNext()) {
                Store next = it.next();
                if (SerialPortData.getJavaInt(next.getSn()) == 0 || ByteUtils.toUnsignedInt(ByteUtils.to16Hex(next.getElectricity())) > 94) {
                    it.remove();
                }
            }

            int sizeT = 0;
            try{
                sizeT = t().size();
            }catch (Exception e){
                e.printStackTrace();
            }

            try {
                if (MyApplication.getInstance().getConfigBean() != null || !MyApplication.getInstance().getConfigBean().getdRotationNumber().equals("")) {
//                    int i = Integer.parseInt(MyApplication.getInstance().getConfigBean().getdRotationNumber());
                    int i;
                    if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J) || MyApplication.getInstance().getPlatform().equals(Platform.MTK6373)) {
                        i = 6;
                    } else {
                        i = 12;
                    }

                    if (sizeT == 0) {
                        myStores = list.subList(0, list.size() > i ? i : list.size());
                    } else {
                        int b = i - sizeT;
                        myStores = list.subList(0, list.size() > b ? b : list.size());
                    }
                } else {

                    if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J) || MyApplication.getInstance().getPlatform().equals(Platform.MTK6373)) {
                        if (sizeT == 0) {
                            myStores = list.subList(0, list.size() > 5 ? 5 : list.size());
                        } else if (sizeT == 1) {
                            myStores = list.subList(0, list.size() > 4 ? 4 : list.size());
                        } else if (sizeT == 2) {
                            myStores = list.subList(0, list.size() > 3 ? 3 : list.size());
                        } else if (sizeT == 3) {
                            myStores = list.subList(0, list.size() > 2 ? 2 : list.size());
                        } else if (sizeT == 4) {
                            myStores = list.subList(0, list.size() > 1 ? 1 : list.size());
                        }else if (sizeT == 5) {
                            myStores = list.subList(0, list.size() > 1 ? 1 : list.size());
                        }
                    } else if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288) || MyApplication.getInstance().getPlatform().equals(Platform.A40) || MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
                        if (sizeT == 0) {
                            myStores = list.subList(0, list.size() > 12 ? 12 : list.size());
                        } else if (sizeT == 1) {
                            myStores = list.subList(0, list.size() > 11 ? 11 : list.size());
                        } else if (sizeT == 2) {
                            myStores = list.subList(0, list.size() > 10 ? 10 : list.size());
                        } else if (sizeT == 3) {
                            myStores = list.subList(0, list.size() > 9 ? 9 : list.size());
                        } else if (sizeT == 4) {
                            myStores = list.subList(0, list.size() > 8 ? 8 : list.size());
                        } else if (sizeT == 5) {
                            myStores = list.subList(0, list.size() > 7 ? 7 : list.size());
                        } else if (sizeT == 6) {
                            myStores = list.subList(0, list.size() > 6 ? 6 : list.size());
                        } else if (sizeT == 7) {
                            myStores = list.subList(0, list.size() > 5 ? 5 : list.size());
                        } else if (sizeT == 8) {
                            myStores = list.subList(0, list.size() > 4 ? 4 : list.size());
                        } else if (sizeT == 9) {
                            myStores = list.subList(0, list.size() > 3 ? 3 : list.size());
                        } else if (sizeT == 10) {
                            myStores = list.subList(0, list.size() > 2 ? 2 : list.size());
                        } else if (sizeT == 11) {
                            myStores = list.subList(0, list.size() > 1 ? 1 : list.size());
                        } else if (sizeT == 12) {
                            myStores = list.subList(0, list.size() > 1 ? 1 : list.size());
                        }
                    }
                }
            } catch (Exception e) {
                if (MyApplication.getInstance().getPlatform().equals(Platform.SC20J) || MyApplication.getInstance().getPlatform().equals(Platform.MTK6373)) {
                    if (sizeT == 0) {
                        myStores = list.subList(0, list.size() > 5 ? 5 : list.size());
                    } else if (sizeT == 1) {
                        myStores = list.subList(0, list.size() > 4 ? 4 : list.size());
                    } else if (sizeT == 2) {
                        myStores = list.subList(0, list.size() > 3 ? 3 : list.size());
                    } else if (sizeT == 3) {
                        myStores = list.subList(0, list.size() > 2 ? 2 : list.size());
                    } else if (sizeT == 4) {
                        myStores = list.subList(0, list.size() > 1 ? 1 : list.size());
                    }else if (sizeT == 5) {
                        myStores = list.subList(0, list.size() > 1 ? 1 : list.size());
                    }
                } else if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288) || MyApplication.getInstance().getPlatform().equals(Platform.A40) || MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)) {
                    if (sizeT == 0) {
                        myStores = list.subList(0, list.size() > 12 ? 12 : list.size());
                    } else if (sizeT == 1) {
                        myStores = list.subList(0, list.size() > 11 ? 11 : list.size());
                    } else if (sizeT == 2) {
                        myStores = list.subList(0, list.size() > 10 ? 10 : list.size());
                    } else if (sizeT == 3) {
                        myStores = list.subList(0, list.size() > 9 ? 9 : list.size());
                    } else if (sizeT == 4) {
                        myStores = list.subList(0, list.size() > 8 ? 8 : list.size());
                    } else if (sizeT == 5) {
                        myStores = list.subList(0, list.size() > 7 ? 7 : list.size());
                    } else if (sizeT == 6) {
                        myStores = list.subList(0, list.size() > 6 ? 6 : list.size());
                    } else if (sizeT == 7) {
                        myStores = list.subList(0, list.size() > 5 ? 5 : list.size());
                    } else if (sizeT == 8) {
                        myStores = list.subList(0, list.size() > 4 ? 4 : list.size());
                    } else if (sizeT == 9) {
                        myStores = list.subList(0, list.size() > 3 ? 3 : list.size());
                    } else if (sizeT == 10) {
                        myStores = list.subList(0, list.size() > 2 ? 2 : list.size());
                    } else if (sizeT == 11) {
                        myStores = list.subList(0, list.size() > 1 ? 1 : list.size());
                    } else if (sizeT == 12) {
                        myStores = list.subList(0, list.size() > 1 ? 1 : list.size());
                    }
                }
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return myStores;
    }


    public String getbit() {
        StringBuffer sb = new StringBuffer("00000000000000000000000000000000");

        try {
            for (Store store : t()) {
                int index = store.getIndex();
                String hex = ByteUtils.to16Hex(store.getIndex());
                Log.i("bingbing", "getbit: " + index + "+++++" + hex);
                sb.replace((32 - (store.getIndex() - 1) - 1), (32 - (store.getIndex() - 1)), "1");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return sb.toString();
    }

    public String getbit2() {
        StringBuffer sb = new StringBuffer("00000000000000000000000000000000");
        try {
            for (Store store : t1()) {
                int index = store.getIndex();
                String hex = ByteUtils.to16Hex(store.getIndex());
                Log.i("bingbing", "getbit: " + index + "+++++" + hex);
                sb.replace((32 - (store.getIndex() - 1) - 1), (32 - (store.getIndex() - 1)), "1");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sb.toString();
    }


    public static void main(String[] args) {
        int i = ByteUtils.toUnsignedInt("3C");

        System.out.println(i);
    }


    public List<Panel> getPanels() {
        return panels;
    }

    public List<Store> getStores() {
        return stores;
    }
}
