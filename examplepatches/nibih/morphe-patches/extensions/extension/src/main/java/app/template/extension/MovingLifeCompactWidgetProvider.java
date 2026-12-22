package app.template.extension;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

/**
 * Compact 4x1 MovingLife 2.0 home-screen widget displaying latest weight, delta,
 * body fat / lean metrics, and goal progress with per-widget AMOLED/Midnight/Light/Transparent styling.
 */
@SuppressWarnings("unused")
public class MovingLifeCompactWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        requestUpdate(context, appWidgetManager, appWidgetIds);
    }

    @Override
    public void onAppWidgetOptionsChanged(
            Context context,
            AppWidgetManager appWidgetManager,
            int appWidgetId,
            Bundle newOptions
    ) {
        requestUpdate(context, appWidgetManager, new int[]{appWidgetId});
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        MovingLifePrefs.deleteWidgetStyle(context, appWidgetIds);
    }

    public static void updateAll(Context context) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(context, MovingLifeCompactWidgetProvider.class));
            if (ids != null && ids.length > 0) {
                renderWidgets(context, mgr, ids);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void requestUpdate(final Context context, final AppWidgetManager mgr, final int[] ids) {
        MovingLifeWidgetBridge.bootstrapAsync(context, false, new Runnable() {
            @Override
            public void run() {
                renderWidgets(context, mgr, ids);
            }
        });
    }

    private static void renderWidgets(Context context, AppWidgetManager mgr, int[] ids) {
        String pkg = context.getPackageName();
        int layoutId = context.getResources().getIdentifier("ml_compact_widget", "layout", pkg);
        int rootId = context.getResources().getIdentifier("ml_compact_root", "id", pkg);
        int bgId = context.getResources().getIdentifier("ml_compact_bg", "id", pkg);
        int weightId = context.getResources().getIdentifier("ml_compact_weight", "id", pkg);
        int deltaId = context.getResources().getIdentifier("ml_compact_delta", "id", pkg);
        int subId = context.getResources().getIdentifier("ml_compact_sub", "id", pkg);
        int badgeId = context.getResources().getIdentifier("ml_compact_badge", "id", pkg);
        if (layoutId == 0) return;

        MovingLifeWidgetBridge.Snapshot snap = MovingLifeWidgetBridge.computeSnapshot(context);
        MovingLifeThemeEngine.LabPalette labPal = MovingLifeThemeEngine.palette(context);

        for (int id : ids) {
            String theme = MovingLifePrefs.getWidgetTheme(context, id);
            int opacity = MovingLifePrefs.getWidgetOpacity(context, id);
            boolean dark = MovingLifeWeightWidgetProvider.resolveDark(context, theme);
            String bgName = MovingLifeWeightWidgetProvider.resolveBgDrawableName(theme, dark);
            int bgRes = context.getResources().getIdentifier(bgName, "drawable", pkg);

            int titleColor = dark ? 0xFFE8F0EF : 0xFF161D1D;
            int subColor = dark ? 0xB8E8F0EF : 0xFF5A6867;
            int accentColor = MovingLifeWeightWidgetProvider.resolveWidgetAccent(context, dark);
            int deltaColor = MovingLifeWeightWidgetProvider.resolveDeltaColor(snap.deltaText, dark, accentColor);
            int alpha255 = Math.round(opacity * 2.55f);

            Bundle opts = mgr.getAppWidgetOptions(id);
            int widthDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 280) : 280;

            RemoteViews views = new RemoteViews(pkg, layoutId);
            if (bgId != 0 && bgRes != 0) {
                views.setImageViewResource(bgId, bgRes);
                views.setInt(bgId, "setImageAlpha", alpha255);
            }
            if (weightId != 0) {
                views.setTextViewText(weightId, snap.weightText);
                views.setTextColor(weightId, titleColor);
                views.setTextViewTextSize(weightId, TypedValue.COMPLEX_UNIT_SP, widthDp >= 300 ? 20f : 18f);
            }
            if (deltaId != 0) {
                if (snap.deltaText != null && !snap.deltaText.isEmpty()) {
                    views.setViewVisibility(deltaId, View.VISIBLE);
                    views.setTextViewText(deltaId, snap.deltaText);
                    views.setTextColor(deltaId, deltaColor);
                } else {
                    views.setViewVisibility(deltaId, View.GONE);
                }
            }
            if (subId != 0) {
                views.setTextViewText(subId, snap.metricsLine);
                views.setTextColor(subId, subColor);
            }
            if (badgeId != 0) {
                views.setTextViewText(badgeId, snap.dateText);
                views.setTextColor(badgeId, accentColor);
            }
            if (rootId != 0) {
                views.setOnClickPendingIntent(rootId, MovingLifeWidgetBridge.createLaunchIntent(context));
            }
            mgr.updateAppWidget(id, views);
        }
    }
}
