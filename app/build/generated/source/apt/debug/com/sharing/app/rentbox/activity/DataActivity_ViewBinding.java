// Generated code from Butter Knife. Do not modify!
package com.sharing.app.rentbox.activity;

import android.support.annotation.CallSuper;
import android.support.annotation.UiThread;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import com.sharing.app.rentbox.R;
import com.sharing.app.rentbox.utils.HorizontalListView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class DataActivity_ViewBinding implements Unbinder {
  private DataActivity target;

  private View view2131165228;

  private View view2131165229;

  private View view2131165232;

  private View view2131165224;

  private View view2131165226;

  private View view2131165227;

  @UiThread
  public DataActivity_ViewBinding(DataActivity target) {
    this(target, target.getWindow().getDecorView());
  }

  @UiThread
  public DataActivity_ViewBinding(final DataActivity target, View source) {
    this.target = target;

    View view;
    target.tvLog = Utils.findRequiredViewAsType(source, R.id.tv_log, "field 'tvLog'", TextView.class);
    target.svLog = Utils.findRequiredViewAsType(source, R.id.sv_log, "field 'svLog'", ScrollView.class);
    target.tvLog2 = Utils.findRequiredViewAsType(source, R.id.tv_log2, "field 'tvLog2'", TextView.class);
    target.svLog2 = Utils.findRequiredViewAsType(source, R.id.sv_log2, "field 'svLog2'", ScrollView.class);
    target.relativelayout = Utils.findRequiredViewAsType(source, R.id.relativelayout, "field 'relativelayout'", RelativeLayout.class);
    target.tvUrl = Utils.findRequiredViewAsType(source, R.id.tv_url, "field 'tvUrl'", TextView.class);
    target.tvUrl3 = Utils.findRequiredViewAsType(source, R.id.tv_url3, "field 'tvUrl3'", TextView.class);
    target.tvTime = Utils.findRequiredViewAsType(source, R.id.tv_time, "field 'tvTime'", TextView.class);
    view = Utils.findRequiredView(source, R.id.btn_reboot, "field 'btnReboot' and method 'onViewClicked'");
    target.btnReboot = Utils.castView(view, R.id.btn_reboot, "field 'btnReboot'", Button.class);
    view2131165228 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.btn_reboot_mcu, "field 'btnRebootMcu' and method 'onViewClicked'");
    target.btnRebootMcu = Utils.castView(view, R.id.btn_reboot_mcu, "field 'btnRebootMcu'", Button.class);
    view2131165229 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.btn_setting, "field 'btnSetting' and method 'onViewClicked'");
    target.btnSetting = Utils.castView(view, R.id.btn_setting, "field 'btnSetting'", Button.class);
    view2131165232 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.btn_internet, "field 'btnInternet' and method 'onViewClicked'");
    target.btnInternet = Utils.castView(view, R.id.btn_internet, "field 'btnInternet'", Button.class);
    view2131165224 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.btn_log, "field 'btnLog' and method 'onViewClicked'");
    target.btnLog = Utils.castView(view, R.id.btn_log, "field 'btnLog'", Button.class);
    view2131165226 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.btn_more, "field 'btnMore' and method 'onViewClicked'");
    target.btnMore = Utils.castView(view, R.id.btn_more, "field 'btnMore'", Button.class);
    view2131165227 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.gridview = Utils.findRequiredViewAsType(source, R.id.gridview, "field 'gridview'", GridView.class);
    target.gridview2 = Utils.findRequiredViewAsType(source, R.id.gridview2, "field 'gridview2'", GridView.class);
    target.btnJ = Utils.findRequiredViewAsType(source, R.id.btn_j, "field 'btnJ'", Button.class);
    target.btnH = Utils.findRequiredViewAsType(source, R.id.btn_h, "field 'btnH'", Button.class);
    target.tv_ResetOPinboard = Utils.findRequiredViewAsType(source, R.id.tv_reset_pinboard, "field 'tv_ResetOPinboard'", TextView.class);
    target.tv_ResetOPinboard2 = Utils.findRequiredViewAsType(source, R.id.tv_reset_pinboard2, "field 'tv_ResetOPinboard2'", TextView.class);
    target.linearlayout = Utils.findRequiredViewAsType(source, R.id.linearlayout, "field 'linearlayout'", LinearLayout.class);
    target.linearlayout2 = Utils.findRequiredViewAsType(source, R.id.linearlayout2, "field 'linearlayout2'", LinearLayout.class);
    target.listview = Utils.findRequiredViewAsType(source, R.id.listview, "field 'listview'", HorizontalListView.class);
    target.listview2 = Utils.findRequiredViewAsType(source, R.id.listview2, "field 'listview2'", HorizontalListView.class);
    target.tv_version = Utils.findRequiredViewAsType(source, R.id.tv_version, "field 'tv_version'", TextView.class);
    target.btn_stop_data = Utils.findRequiredViewAsType(source, R.id.btn_stop_data, "field 'btn_stop_data'", Button.class);
    target.tv_popup = Utils.findRequiredViewAsType(source, R.id.tv_popup, "field 'tv_popup'", TextView.class);
    target.open_main = Utils.findRequiredViewAsType(source, R.id.open_main, "field 'open_main'", TextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    DataActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.tvLog = null;
    target.svLog = null;
    target.tvLog2 = null;
    target.svLog2 = null;
    target.relativelayout = null;
    target.tvUrl = null;
    target.tvUrl3 = null;
    target.tvTime = null;
    target.btnReboot = null;
    target.btnRebootMcu = null;
    target.btnSetting = null;
    target.btnInternet = null;
    target.btnLog = null;
    target.btnMore = null;
    target.gridview = null;
    target.gridview2 = null;
    target.btnJ = null;
    target.btnH = null;
    target.tv_ResetOPinboard = null;
    target.tv_ResetOPinboard2 = null;
    target.linearlayout = null;
    target.linearlayout2 = null;
    target.listview = null;
    target.listview2 = null;
    target.tv_version = null;
    target.btn_stop_data = null;
    target.tv_popup = null;
    target.open_main = null;

    view2131165228.setOnClickListener(null);
    view2131165228 = null;
    view2131165229.setOnClickListener(null);
    view2131165229 = null;
    view2131165232.setOnClickListener(null);
    view2131165232 = null;
    view2131165224.setOnClickListener(null);
    view2131165224 = null;
    view2131165226.setOnClickListener(null);
    view2131165226 = null;
    view2131165227.setOnClickListener(null);
    view2131165227 = null;
  }
}
