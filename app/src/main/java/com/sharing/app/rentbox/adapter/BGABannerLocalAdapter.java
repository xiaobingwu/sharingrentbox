package com.sharing.app.rentbox.adapter;

import android.support.annotation.Nullable;
import android.widget.ImageView;

import com.sharing.app.rentbox.activity.MainActivity;

import cn.bingoogolapple.bgabanner.BGABanner;

/**
 * Created by Administrator on 2018-05-19.
 */

public class BGABannerLocalAdapter implements BGABanner.Adapter<ImageView, String> {
    private MainActivity mainActivity;

    public BGABannerLocalAdapter(MainActivity mainActivity) {
        this.mainActivity = mainActivity;
    }

    //图片索引
    @Override
    public void fillBannerItem(BGABanner banner, ImageView itemView, @Nullable String model, int position) {
        String pointer = (position == 0 ?  banner.getViews().size() : position)
                + "/" + banner.getViews().size();

        if (mainActivity.getAdvertInfos() != null && mainActivity.getAdvertInfos().size() > 0){
          pointer += mainActivity.getAdvertInfos().get(position).getAutopayTime();
        }
        mainActivity.tvBannerPointer.setText(pointer);
    }

}
