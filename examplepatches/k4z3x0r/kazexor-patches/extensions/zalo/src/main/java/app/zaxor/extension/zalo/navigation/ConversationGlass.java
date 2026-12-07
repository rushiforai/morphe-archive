package app.zaxor.extension.zalo.navigation;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/** Wraps the conversation long-press popover menu in a live Liquid Glass lens when Liquid Glass is on. */
public final class ConversationGlass {
    private static final String TAG = "ConversationGlass";

    private ConversationGlass() { }

    public static void attach(View popup) {
        if (popup == null) return;
        if (!ZaxorPrefs.bool(popup.getContext(), ZaxorPrefs.LIQUID_GLASS_NAV, true)) return;
        try {
            Object main = popup.getClass().getMethod("getMainPopupView").invoke(popup);
            if (!(main instanceof View)) return;
            View content = (View) main;
            if (!(content.getParent() instanceof FrameLayout)) return;
            FrameLayout parent = (FrameLayout) content.getParent();
            if (parent instanceof LiquidGlassView) return;

            float density = popup.getResources().getDisplayMetrics().density;
            LiquidGlassView glass = new LiquidGlassView(popup.getContext());
            glass.setCornerRadius(18f * density);
            LiquidGlassNav.styleOverlay(glass);

            int index = parent.indexOfChild(content);
            ViewGroup.LayoutParams placement = content.getLayoutParams();
            Drawable original = content.getBackground();
            int left = content.getPaddingLeft();
            int top = content.getPaddingTop();
            int right = content.getPaddingRight();
            int bottom = content.getPaddingBottom();

            parent.removeView(content);
            try {
                content.setBackground(null);
                content.setPadding(left, top, right, bottom);
                glass.addView(content, new FrameLayout.LayoutParams(placement.width, placement.height));
                parent.addView(glass, index, placement);
            } catch (RuntimeException failure) {
                glass.removeView(content);
                content.setBackground(original);
                content.setPadding(left, top, right, bottom);
                parent.addView(content, index, placement);
                ZaxorLog.swallowedOnce(Patch.CONVERSATION_GLASS_MENU, TAG, "popover re-parenting reverted", failure);
                return;
            }
            glass.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View view) {
                    Activity activity = ZaloEnv.activityOf(view.getContext());
                    if (activity != null && activity.getWindow() != null) {
                        glass.setBackdropSource(activity.getWindow().getDecorView());
                    }
                }

                @Override public void onViewDetachedFromWindow(View view) {
                    glass.setBackdropSource(null);
                }
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CONVERSATION_GLASS_MENU, TAG, "conversation glass attach skipped", failure);
        }
    }
}
