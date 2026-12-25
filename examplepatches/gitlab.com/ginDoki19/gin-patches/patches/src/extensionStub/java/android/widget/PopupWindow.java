package android.widget;

import android.graphics.drawable.Drawable;
import android.view.View;

public class PopupWindow {
    public PopupWindow() { throw new RuntimeException(); }
    public PopupWindow(View contentView) { throw new RuntimeException(); }
    public void setContentView(View contentView) {}
    public View getContentView() { throw new RuntimeException(); }
    public void setWidth(int width) {}
    public void setHeight(int height) {}
    public void setBackgroundDrawable(Drawable background) {}
    public void setOutsideTouchable(boolean touchable) {}
    public void setTouchable(boolean touchable) {}
    public void setFocusable(boolean focusable) {}
    public void setClippingEnabled(boolean enabled) {}
    public void showAsDropDown(View anchor, int xoff, int yoff) {}
    public void dismiss() {}
    public boolean isShowing() { throw new RuntimeException(); }
}
