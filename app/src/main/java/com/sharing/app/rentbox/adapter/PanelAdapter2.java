package com.sharing.app.rentbox.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.sharing.app.rentbox.R;
import com.sharing.app.rentbox.bean.serialportdata.Panel;
import com.sharing.app.rentbox.bean.serialportdata.Store;
import com.sharing.app.rentbox.utils.ByteUtils;

import java.util.List;

public class PanelAdapter2 extends BaseAdapter {
    private List<Panel> datas;
    private LayoutInflater layoutInfalter;

    public PanelAdapter2(Context context, List<Panel> datas) {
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

        view = layoutInfalter.inflate(R.layout.panel_item, null);
        Panel panel = (Panel) getItem(i);
        TextView version = (TextView) view.findViewById(R.id.version);
        int i1 = Integer.parseInt(ByteUtils.to16Hex(panel.getAddress())) / 10;
        version.setText("机芯"+((i1 -1))+"-V"+panel.getViersion());

        return view;
    }
}
