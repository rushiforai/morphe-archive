package com.android.launcher3.popup;

import android.content.Context;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageView;
import android.widget.TextView;
import com.android.launcher3.model.data.ItemInfo;
import com.android.launcher3.views.ActivityContext;

public abstract class SystemShortcut<T extends ActivityContext> extends ItemInfo
        implements View.OnClickListener {
    private int mIconResId;
    protected int mAccessibilityActionId;
    protected final T mTarget;
    protected final ItemInfo mItemInfo;
    protected final View mOriginalView;

    public SystemShortcut(int iconResId, int labelResId, T target, ItemInfo itemInfo,
            View originalView) {
        throw new UnsupportedOperationException("stub");
    }

    public void setIconAndLabelFor(View iconView, TextView labelView) {
        throw new UnsupportedOperationException("stub");
    }

    public void setIconAndContentDescriptionFor(ImageView imageView) {
        throw new UnsupportedOperationException("stub");
    }

    public AccessibilityNodeInfo.AccessibilityAction createAccessibilityAction(Context context) {
        throw new UnsupportedOperationException("stub");
    }
}
