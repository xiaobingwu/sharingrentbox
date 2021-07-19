package com.sharing.app.rentbox.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sharing.app.rentbox.R;
import com.sharing.app.rentbox.bean.serialportdata.Store;
import com.sharing.app.rentbox.utils.ByteUtils;

import java.util.List;


public class PowerAdapter extends BaseAdapter {

    private List<Store> datas;
    private LayoutInflater layoutInfalter;

    public PowerAdapter(Context context, List<Store> datas) {
        this.layoutInfalter = LayoutInflater.from(context);
        this.datas = datas;
    }

    @Override
    public int getCount() {
        return datas.size();
    }

    @Override
    public Object getItem(int i) {
        return datas.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @SuppressLint({"InflateParams", "ViewHolder"})
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        view = layoutInfalter.inflate(R.layout.item_data, null);

        Store data = (Store)getItem(i);
        TextView sn = (TextView) view.findViewById(R.id.sn);
        TextView electricity = (TextView) view.findViewById(R.id.electricity);
        TextView voltage = (TextView) view.findViewById(R.id.voltage);
        TextView current = (TextView) view.findViewById(R.id.current);
        TextView temperature = (TextView) view.findViewById(R.id.temperature);
        TextView intentversion = (TextView) view.findViewById(R.id.intentversion);
        TextView status = (TextView) view.findViewById(R.id.status);
        LinearLayout linearLayout = (LinearLayout) view.findViewById(R.id.linearlayout);


        int i1 = ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(data.getSn()));
        if (i1 == 0){
            view.setBackgroundColor(Color.parseColor("#dddddd"));
        }else{
            if (ByteUtils.toUnsignedInt(ByteUtils.to16Hex(data.getStatus())) == 1){
                view.setBackgroundColor(Color.parseColor("#00FF66"));
            }else{
                view.setBackgroundColor(Color.parseColor("#FF6699"));
            }
        }

        sn.setText(i+1+"==="+"SN号:" + ByteUtils.toUnsignedInt(ByteUtils.to16Hexs(data.getSn())));

        int electricityValue = ByteUtils.toUnsignedInt(ByteUtils.to16Hex(data.getElectricity()));
        if (electricityValue == 255) {
            electricity.setText("电量:" + 0);
        } else {
            electricity.setText("电量:" + electricityValue);
        }


        int voltageValue = ByteUtils.toUnsignedInt(ByteUtils.to16Hex(data.getVoltage()));
        if (voltageValue == 255) {
            voltage.setText("电压:" + 0);
        } else {
            voltage.setText("电压:" + voltageValue / 10);
        }

        int currentValue = ByteUtils.toUnsignedInt(ByteUtils.to16Hex(data.getCurrent()));
        if (currentValue == 255) {
            current.setText("电流:" + 0);
        } else {
            current.setText("电流:" + currentValue / 10);
        }

        int temperatureValue = ByteUtils.toUnsignedInt(ByteUtils.to16Hex(data.getTemperature()));
        if (temperatureValue == 255) {
            temperature.setText("温度:" + 0);
        } else {
            temperature.setText("温度:" + temperatureValue);
        }


        intentversion.setText("软件版本:" + ByteUtils.toUnsignedInt(ByteUtils.to16Hex(data.getVersion())));
        status.setText("状态:" + ByteUtils.toUnsignedInt(ByteUtils.to16Hex(data.getStatus())));

        return view;
    }
}
