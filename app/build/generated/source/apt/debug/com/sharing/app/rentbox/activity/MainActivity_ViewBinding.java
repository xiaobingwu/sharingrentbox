// Generated code from Butter Knife. Do not modify!
package com.sharing.app.rentbox.activity;

import android.support.annotation.CallSuper;
import android.support.annotation.UiThread;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import cn.bingoogolapple.bgabanner.BGABanner;
import com.sharing.app.rentbox.R;
import java.lang.IllegalStateException;
import java.lang.Override;

public class MainActivity_ViewBinding implements Unbinder {
  private MainActivity target;

  @UiThread
  public MainActivity_ViewBinding(MainActivity target) {
    this(target, target.getWindow().getDecorView());
  }

  @UiThread
  public MainActivity_ViewBinding(MainActivity target, View source) {
    this.target = target;

    target.tvMqtt = Utils.findRequiredViewAsType(source, R.id.tv_mqtt, "field 'tvMqtt'", TextView.class);
    target.tvComA = Utils.findRequiredViewAsType(source, R.id.tv_com_a, "field 'tvComA'", TextView.class);
    target.tvSerialport = Utils.findRequiredViewAsType(source, R.id.tv_serialport, "field 'tvSerialport'", TextView.class);
    target.tvStatus = Utils.findRequiredViewAsType(source, R.id.tv_status, "field 'tvStatus'", TextView.class);
    target.tvNetwork = Utils.findRequiredViewAsType(source, R.id.tv_network, "field 'tvNetwork'", TextView.class);
    target.tvImei = Utils.findRequiredViewAsType(source, R.id.tv_imei, "field 'tvImei'", TextView.class);
    target.tvVersion = Utils.findRequiredViewAsType(source, R.id.tv_version, "field 'tvVersion'", TextView.class);
    target.qrcode = Utils.findRequiredViewAsType(source, R.id.qrcode, "field 'qrcode'", ImageView.class);
    target.upimage = Utils.findRequiredViewAsType(source, R.id.upimage, "field 'upimage'", BGABanner.class);
    target.relativelayout = Utils.findRequiredViewAsType(source, R.id.relativelayout, "field 'relativelayout'", RelativeLayout.class);
    target.tvBannerPointer = Utils.findRequiredViewAsType(source, R.id.tvBannerPointer, "field 'tvBannerPointer'", TextView.class);
    target.relative = Utils.findRequiredViewAsType(source, R.id.relative, "field 'relative'", RelativeLayout.class);
    target.tv_sim = Utils.findRequiredViewAsType(source, R.id.tv_sim, "field 'tv_sim'", TextView.class);
    target.Tvdownload = Utils.findRequiredViewAsType(source, R.id.download, "field 'Tvdownload'", TextView.class);
    target.tv_billing = Utils.findRequiredViewAsType(source, R.id.tv_billing, "field 'tv_billing'", TextView.class);
    target.tv_num = Utils.findRequiredViewAsType(source, R.id.tv_num, "field 'tv_num'", TextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    MainActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.tvMqtt = null;
    target.tvComA = null;
    target.tvSerialport = null;
    target.tvStatus = null;
    target.tvNetwork = null;
    target.tvImei = null;
    target.tvVersion = null;
    target.qrcode = null;
    target.upimage = null;
    target.relativelayout = null;
    target.tvBannerPointer = null;
    target.relative = null;
    target.tv_sim = null;
    target.Tvdownload = null;
    target.tv_billing = null;
    target.tv_num = null;
  }
}
