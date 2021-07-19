// Generated code from Butter Knife. Do not modify!
package com.sharing.app.rentbox.activity;

import android.support.annotation.CallSuper;
import android.support.annotation.UiThread;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.sharing.app.rentbox.R;
import java.lang.IllegalStateException;
import java.lang.Override;

public class WebViewActivity_ViewBinding implements Unbinder {
  private WebViewActivity target;

  @UiThread
  public WebViewActivity_ViewBinding(WebViewActivity target) {
    this(target, target.getWindow().getDecorView());
  }

  @UiThread
  public WebViewActivity_ViewBinding(WebViewActivity target, View source) {
    this.target = target;

    target.linearlayout = Utils.findRequiredViewAsType(source, R.id.linearlayout, "field 'linearlayout'", LinearLayout.class);
    target.webviewtime = Utils.findRequiredViewAsType(source, R.id.webviewtime, "field 'webviewtime'", TextView.class);
    target.clear = Utils.findRequiredViewAsType(source, R.id.clear, "field 'clear'", ImageView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    WebViewActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.linearlayout = null;
    target.webviewtime = null;
    target.clear = null;
  }
}
