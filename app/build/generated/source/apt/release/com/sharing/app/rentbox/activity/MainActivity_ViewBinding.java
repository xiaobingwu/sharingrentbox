// Generated code from Butter Knife. Do not modify!
package com.sharing.app.rentbox.activity;

import android.support.annotation.CallSuper;
import android.support.annotation.UiThread;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
    target.lease = Utils.findRequiredViewAsType(source, R.id.lease, "field 'lease'", ImageView.class);
    target.returns = Utils.findRequiredViewAsType(source, R.id.returns, "field 'returns'", ImageView.class);
    target.lineDown = Utils.findRequiredViewAsType(source, R.id.line_down, "field 'lineDown'", LinearLayout.class);
    target.iv_T = Utils.findRequiredViewAsType(source, R.id.iv_T, "field 'iv_T'", ImageView.class);
    target.iv_Y = Utils.findRequiredViewAsType(source, R.id.iv_Y, "field 'iv_Y'", ImageView.class);
    target.iv_Z = Utils.findRequiredViewAsType(source, R.id.iv_Z, "field 'iv_Z'", ImageView.class);
    target.line_T = Utils.findRequiredViewAsType(source, R.id.line_T, "field 'line_T'", LinearLayout.class);
    target.line_Z = Utils.findRequiredViewAsType(source, R.id.line_Z, "field 'line_Z'", LinearLayout.class);
    target.line_Y = Utils.findRequiredViewAsType(source, R.id.line_Y, "field 'line_Y'", LinearLayout.class);
    target.Tvdownload = Utils.findRequiredViewAsType(source, R.id.download, "field 'Tvdownload'", TextView.class);
    target.tv_billing = Utils.findRequiredViewAsType(source, R.id.tv_billing, "field 'tv_billing'", TextView.class);
    target.tv_num = Utils.findRequiredViewAsType(source, R.id.tv_num, "field 'tv_num'", TextView.class);
    target.linepay = Utils.findRequiredViewAsType(source, R.id.linepay, "field 'linepay'", ImageView.class);
    target.alipayicon = Utils.findRequiredViewAsType(source, R.id.alipayicon, "field 'alipayicon'", ImageView.class);
    target.wechatpay = Utils.findRequiredViewAsType(source, R.id.wechatpay, "field 'wechatpay'", ImageView.class);
    target.promptpay = Utils.findRequiredViewAsType(source, R.id.promptpay, "field 'promptpay'", ImageView.class);
    target.ivlanguage = Utils.findRequiredViewAsType(source, R.id.language, "field 'ivlanguage'", ImageView.class);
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
    target.lease = null;
    target.returns = null;
    target.lineDown = null;
    target.iv_T = null;
    target.iv_Y = null;
    target.iv_Z = null;
    target.line_T = null;
    target.line_Z = null;
    target.line_Y = null;
    target.Tvdownload = null;
    target.tv_billing = null;
    target.tv_num = null;
    target.linepay = null;
    target.alipayicon = null;
    target.wechatpay = null;
    target.promptpay = null;
    target.ivlanguage = null;
  }
}
