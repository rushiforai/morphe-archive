package app.morphe.extension.lawnchair;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageView;
import android.widget.TextView;
import com.android.launcher3.AbstractFloatingView;
import com.android.launcher3.model.data.ItemInfo;
import com.android.launcher3.popup.SystemShortcut;
import com.android.launcher3.views.ActivityContext;

public final class AddToFolderShortcut extends SystemShortcut<ActivityContext> {
    static final String LABEL = "Add to folder";

    private final int iconResId;

    public AddToFolderShortcut(int iconResId, ActivityContext target, ItemInfo itemInfo, View originalView) {
        super(iconResId, 0, target, itemInfo, originalView);
        this.iconResId = iconResId;
    }

    @Override
    public void setIconAndLabelFor(View iconView, TextView labelView) {
        iconView.setBackgroundResource(iconResId);
        labelView.setText(LABEL);
    }

    @Override
    public void setIconAndContentDescriptionFor(ImageView imageView) {
        imageView.setImageResource(iconResId);
        imageView.setContentDescription(LABEL);
    }

    @Override
    public AccessibilityNodeInfo.AccessibilityAction createAccessibilityAction(Context context) {
        return new AccessibilityNodeInfo.AccessibilityAction(mAccessibilityActionId, LABEL);
    }

    @Override
    public void onClick(View v) {
        AbstractFloatingView.closeAllOpenViews(mTarget);
        if (mTarget instanceof Activity) {
            AddToFolderHelper.openDialog((Activity) mTarget, mItemInfo);
        }
    }
}
