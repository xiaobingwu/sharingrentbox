package com.sharing.app.rentbox.adapter;

import android.annotation.SuppressLint;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.support.annotation.Nullable;
import android.support.annotation.RequiresApi;
import android.util.Log;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.sharing.app.rentbox.MyApplication;
import com.sharing.app.rentbox.R;
import com.sharing.app.rentbox.activity.MainActivity;
import com.sharing.app.rentbox.bean.Platform;
import com.sharing.app.rentbox.utils.AdvertInfo;
import com.sharing.app.rentbox.utils.LayerUtil;


import java.util.List;

import cn.bingoogolapple.bgabanner.BGABanner;


/**
 * Created by Administrator on 2018-05-19.
 */

public class BGABannerNetworkAdapter implements BGABanner.Adapter<ImageView, AdvertInfo> {
    private MainActivity mainActivity;

    public BGABannerNetworkAdapter(MainActivity mainActivity) {
        this.mainActivity = mainActivity;
    }

    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
    @Override
    public void fillBannerItem(BGABanner banner, ImageView itemView, @Nullable AdvertInfo advertInfo, int position) {
        if (MyApplication.getInstance().getPlatform().equals(Platform.IOT3288)) {
            itemView.setMinimumWidth(1280);
            RequestOptions options = new RequestOptions()
                    .centerCrop()
                    .placeholder(R.drawable.h_loading)
                    .error(R.drawable.h_fail_image)
                    .fitCenter()
                    .diskCacheStrategy(DiskCacheStrategy.ALL);
            String url = advertInfo.getResourceUrlH();
            Glide.with(mainActivity)
                    .load(url)
                    .apply(options)
                    .into(itemView);



            List<AdvertInfo> advertInfos = mainActivity.getAdvertInfos();
            if (advertInfos == null) {
                return;
            }

            int index = (position - 1 < 0) ? advertInfos.size() - 1 : (position - 1);
            try {

                String pointer = (position == 0 ? banner.getViews().size() : position) + "/" + banner.getViews().size();
                mainActivity.tvBannerPointer.setText(pointer);

                AdvertInfo next = advertInfos.get(index);
                banner.setAutoPlayInterval(next.getAutopayTime() * 1000);

            } catch (Exception e) {
                Log.e("AD ERROR", e.toString());
            }

            System.gc();
        } else if (MyApplication.getInstance().getPlatform().equals(Platform.A40)){
            itemView.setMinimumWidth(1280);
            RequestOptions options = new RequestOptions()
                    .centerCrop()
                    .placeholder(R.drawable.h_loading)
                    .error(R.drawable.h_fail_image)
                    .fitCenter()
                    .diskCacheStrategy(DiskCacheStrategy.ALL);
            String url = advertInfo.getResourceUrlH();
            Glide.with(mainActivity)
                    .load(url)
                    .apply(options)
                    .into(itemView);


            List<AdvertInfo> advertInfos = mainActivity.getAdvertInfos();
            if (advertInfos == null) {
                return;
            }

            int index = (position - 1 < 0) ? advertInfos.size() - 1 : (position - 1);
            try {

                String pointer = (position == 0 ? banner.getViews().size() : position) + "/" + banner.getViews().size();
                mainActivity.tvBannerPointer.setText(pointer);

                AdvertInfo next = advertInfos.get(index);
                banner.setAutoPlayInterval(next.getAutopayTime() * 1000);

            } catch (Exception e) {
                Log.e("AD ERROR", e.toString());
            }

            System.gc();
        }else if (MyApplication.getInstance().getPlatform().equals(Platform.NEWMTK)){
            itemView.setMinimumWidth(1280);
            RequestOptions options = new RequestOptions()
                    .centerCrop()
                    .placeholder(R.drawable.h_loading)
                    .error(R.drawable.h_fail_image)
                    .fitCenter()
                    .diskCacheStrategy(DiskCacheStrategy.ALL);
            String url = advertInfo.getResourceUrlH();
            Glide.with(mainActivity)
                    .load(url)
                    .apply(options)
                    .into(itemView);


            List<AdvertInfo> advertInfos = mainActivity.getAdvertInfos();
            if (advertInfos == null) {
                return;
            }

            int index = (position - 1 < 0) ? advertInfos.size() - 1 : (position - 1);
            try {

                String pointer = (position == 0 ? banner.getViews().size() : position) + "/" + banner.getViews().size();
                mainActivity.tvBannerPointer.setText(pointer);

                AdvertInfo next = advertInfos.get(index);
                banner.setAutoPlayInterval(next.getAutopayTime() * 1000);

            } catch (Exception e) {
                Log.e("AD ERROR", e.toString());
            }

            System.gc();
        }else {
            itemView.setMinimumWidth(1280);
            RequestOptions options = new RequestOptions()
                    .centerCrop()
                    .placeholder(R.drawable.w_loading)
                    .error(R.drawable.w_fail_image)
                    .fitCenter()
                    .diskCacheStrategy(DiskCacheStrategy.ALL);
            String url = advertInfo.getResourceUrlW();
            Log.i("fillBannerItem", "fillBannerItem: "+url);
            Glide.with(mainActivity)
                    .load(url)
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            LayerUtil.showToast("图片加载失败"+e+"==="+url);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            return false;
                        }
                    })
                    .apply(options)
                    .into(itemView);


            List<AdvertInfo> advertInfos = mainActivity.getAdvertInfos();
            if (advertInfos == null) {
                return;
            }
            int index = (position - 1 < 0) ? advertInfos.size() - 1 : (position - 1);
            try {
                String pointer = (position == 0 ? banner.getViews().size() : position) + "/" + banner.getViews().size();
                mainActivity.tvBannerPointer.setText(pointer);

                AdvertInfo next = advertInfos.get(index);
                banner.setAutoPlayInterval(next.getAutopayTime() * 1000);
            } catch (Exception e) {
                Log.e("AD ERROR", e.toString());
            }

            System.gc();


//            banner.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
//                @Override
//                public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
//
//                }
//
//                @Override
//                public void onPageSelected(int position) {
//
//                }
//
//                @Override
//                public void onPageScrollStateChanged(int state) {
//                    if (index == state) {
//                        EventBus.getDefault().postSticky(new PlayVideoEvent());
//                    }
//                }
//            });

        }
    }
}
