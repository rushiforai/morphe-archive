package app.template.extension.zalo.navigation;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.ui.ZaloUi;

public final class ConversationGlass {
    private ConversationGlass() {}

    public static void attach(View popup) {
        if (!NezumiPrefs.glassEnabled(popup.getContext(), NezumiPrefs.LIQUID_GLASS_MESSAGES)) return;
        try {
            View content = (View) popup.getClass().getMethod("getMainPopupView").invoke(popup);
            if (content == null || !(content.getParent() instanceof FrameLayout)) return;
            FrameLayout parent = (FrameLayout) content.getParent();
            if (parent instanceof LiquidGlassView) return;
            boolean dark = ZaloUi.isDarkMode(popup.getContext(), content);
            float density = popup.getResources().getDisplayMetrics().density;
            LiquidGlassView glass = new LiquidGlassView(popup.getContext());
            glass.setCornerRadius(18 * density);
            glass.setBlurRadius(16 * density);
            glass.setPressEffect(false);
            glass.setTints(dark ? 0xDC15263B : 0xDEF7FAFF,
                dark ? 0xFF172638 : 0xFFF7FAFF, dark ? 0x55FFFFFF : 0xDFFFFFFF);
            glass.setBackdropBaseColor(dark ? 0xFF172638 : 0xFFF7FAFF);
            int index = parent.indexOfChild(content);
            ViewGroup.LayoutParams placement = content.getLayoutParams();
            Drawable original = content.getBackground();
            int left = content.getPaddingLeft(), top = content.getPaddingTop();
            int right = content.getPaddingRight(), bottom = content.getPaddingBottom();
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
                return;
            }
            glass.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View view) {
                    android.app.Activity activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(view.getContext());
                    if (activity != null) glass.setBackdropSource(activity.getWindow().getDecorView());
                }
                @Override public void onViewDetachedFromWindow(View view) {
                    glass.setBackdropSource(null);
                }
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // Keep the native menu when its layout is unavailable.
        }
    }
}
