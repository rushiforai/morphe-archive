package app.template.extension.zalo.navigation;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.settings.ZenPrefs;

public final class ConversationGlass {
    private ConversationGlass() {}

    public static void fitFoldPreview(Object menu) {
        fitFoldPreview(menu, null);
    }

    static void fitFoldPreview(Object menu, View foldColumn) {
        try {
            View preview = (View) menu.getClass().getField("L1").get(menu);
            if (preview == null || !(preview.getParent() instanceof FrameLayout)
                    || !(preview.getLayoutParams() instanceof FrameLayout.LayoutParams)) return;
            android.app.Activity activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(preview.getContext());
            if (activity == null && foldColumn == null) return;
            View column = foldColumn != null ? foldColumn : foldListColumn(activity);
            if (column == null) return;
            int margin = Math.round(8 * preview.getResources().getDisplayMetrics().density);
            int width = column.getWidth() - 2 * margin;
            if (width <= 0) return;
            FrameLayout parent = (FrameLayout) preview.getParent();
            int[] position = new int[2];
            column.getLocationOnScreen(position);
            int left = position[0] + margin;
            parent.getLocationOnScreen(position);
            left -= position[0] + parent.getPaddingLeft();
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) preview.getLayoutParams();
            int gravity = (Math.max(0, params.gravity) & android.view.Gravity.VERTICAL_GRAVITY_MASK)
                | android.view.Gravity.LEFT;
            if (params.width != width || params.leftMargin != left || params.gravity != gravity) {
                params.width = width;
                params.leftMargin = left;
                params.gravity = gravity;
                preview.setLayoutParams(params);
            }
            if (preview.getTranslationX() != 0f) preview.setTranslationX(0f);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Keep the native preview if the conversation menu layout is unavailable.
        }
    }

    static View foldListColumn(android.app.Activity activity) {
        int pagerId = activity.getResources().getIdentifier("pager", "id", activity.getPackageName());
        View pager = pagerId == 0 ? null : activity.findViewById(pagerId);
        return pager == null ? null : app.template.extension.zalo.messages.FoldMessages.visibleListColumn(
            pager, new android.graphics.Rect());
    }

    public static void attach(View popup) {
        if (!ZenPrefs.glassEnabled(popup.getContext(), ZenPrefs.LIQUID_GLASS_MESSAGES)) return;
        try {
            View content = (View) popup.getClass().getMethod("getMainPopupView").invoke(popup);
            if (content == null || !(content.getParent() instanceof FrameLayout)) return;
            FrameLayout parent = (FrameLayout) content.getParent();
            if (parent instanceof LiquidGlassView) return;
            float density = popup.getResources().getDisplayMetrics().density;
            LiquidGlassView glass = new LiquidGlassView(popup.getContext());
            glass.setCornerRadius(18 * density);
            LiquidGlassNav.registerHeader(glass);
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
