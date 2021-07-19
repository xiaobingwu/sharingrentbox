// Generated code from Butter Knife. Do not modify!
package com.sharing.app.rentbox.activity;

import android.support.annotation.CallSuper;
import android.support.annotation.UiThread;
import android.view.SurfaceView;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.sharing.app.rentbox.R;
import java.lang.IllegalStateException;
import java.lang.Override;

public class BootBroadCastActivity_ViewBinding implements Unbinder {
  private BootBroadCastActivity target;

  @UiThread
  public BootBroadCastActivity_ViewBinding(BootBroadCastActivity target) {
    this(target, target.getWindow().getDecorView());
  }

  @UiThread
  public BootBroadCastActivity_ViewBinding(BootBroadCastActivity target, View source) {
    this.target = target;

    target.surfaceview = Utils.findRequiredViewAsType(source, R.id.surfaceview, "field 'surfaceview'", SurfaceView.class);
    target.qrcode = Utils.findRequiredViewAsType(source, R.id.qrcode, "field 'qrcode'", ImageView.class);
    target.tvSerialport = Utils.findRequiredViewAsType(source, R.id.tv_serialport, "field 'tvSerialport'", TextView.class);
    target.tvStatus = Utils.findRequiredViewAsType(source, R.id.tv_status, "field 'tvStatus'", TextView.class);
    target.tvMqtt = Utils.findRequiredViewAsType(source, R.id.tv_mqtt, "field 'tvMqtt'", TextView.class);
    target.tvImei = Utils.findRequiredViewAsType(source, R.id.tv_imei, "field 'tvImei'", TextView.class);
    target.tvVersion = Utils.findRequiredViewAsType(source, R.id.tv_version, "field 'tvVersion'", TextView.class);
    target.tvBannerPointer = Utils.findRequiredViewAsType(source, R.id.tvBannerPointer, "field 'tvBannerPointer'", TextView.class);
    target.tvSim = Utils.findRequiredViewAsType(source, R.id.tv_sim, "field 'tvSim'", TextView.class);
    target.power = Utils.findRequiredViewAsType(source, R.id.power, "field 'power'", TextView.class);
    target.msg = Utils.findRequiredViewAsType(source, R.id.msg, "field 'msg'", TextView.class);
    target.tv_billing = Utils.findRequiredViewAsType(source, R.id.tv_billing, "field 'tv_billing'", TextView.class);
    target.tv_num = Utils.findRequiredViewAsType(source, R.id.tv_num, "field 'tv_num'", TextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    BootBroadCastActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.surfaceview = null;
    target.qrcode = null;
    target.tvSerialport = null;
    target.tvStatus = null;
    target.tvMqtt = null;
    target.tvImei = null;
    target.tvVersion = null;
    target.tvBannerPointer = null;
    target.tvSim = null;
    target.power = null;
    target.msg = null;
    target.tv_billing = null;
    target.tv_num = null;
  }
}
