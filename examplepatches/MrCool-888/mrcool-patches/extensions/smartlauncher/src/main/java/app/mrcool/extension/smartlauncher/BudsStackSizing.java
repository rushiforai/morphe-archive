package app.mrcool.extension.smartlauncher;

import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.os.Build;
import android.view.View;
import android.view.ViewParent;

// Morphe retains existing extension classes when updating a previously patched APK.
public final class BudsStackSizing {
    private static final String STACK_CLASS = "ginlemon.flower.widgets.stack.StackWidget";

    // A pager child and its stack can both report sizes for the same widget id.
    public static boolean updateBudsHostSize(AppWidgetHostView host) {
        if (Build.VERSION.SDK_INT < 31 || !isBudsProvider(host.getAppWidgetInfo())) return false;
        if (!host.isAttachedToWindow()) return true;
        for (ViewParent parent = host.getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof View && STACK_CLASS.equals(parent.getClass().getName())) {
                return updateBudsStackSize((View) parent, host.getAppWidgetId());
            }
        }
        return false;
    }

    public static boolean updateBudsStackSize(View stack, int widgetId) {
        AppWidgetManager manager = AppWidgetManager.getInstance(stack.getContext());
        if (Build.VERSION.SDK_INT < 31 || !isBudsProvider(manager.getAppWidgetInfo(widgetId))) return false;
        // The stack coroutine captures dimensions before loading its members. Read them
        // on the UI thread after lookup so a late callback can't restore an old size.
        if (stack.isAttachedToWindow()) {
            stack.post(() -> {
                if (!stack.isAttachedToWindow()) return;
                float density = stack.getResources().getDisplayMetrics().density;
                // Match StackWidget's 1 dp inset on each side.
                WidgetSizing.updateBudsSize(manager, widgetId, stack.getWidth() / density - 2f,
                        stack.getHeight() / density - 2f);
            });
        }
        return true;
    }

    private static boolean isBudsProvider(AppWidgetProviderInfo info) {
        return info != null && info.provider != null
                && WidgetConfiguration.BUDS_PACKAGE.equals(info.provider.getPackageName());
    }
}
