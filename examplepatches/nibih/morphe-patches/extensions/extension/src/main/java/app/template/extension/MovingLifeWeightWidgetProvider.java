package app.template.extension;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

/**
 * Full-width MovingLife Weight & 7-day EMA Trend home-screen widget with Material 3 accent
 * synchronization, gradient sparkline, semantic delta coloring, and 1-tap quick weigh-in.
 */
@SuppressWarnings("unused")
public class MovingLifeWeightWidgetProvider extends AppWidgetProvider {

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
            int[] ids = mgr.getAppWidgetIds(new ComponentName(context, MovingLifeWeightWidgetProvider.class));
            if (ids != null && ids.length > 0) {
                renderWidgets(context, mgr, ids);
            }
        } catch (Throwable ignored) {
        }
    }

    static boolean resolveDark(Context context, String theme) {
        if ("light".equals(theme)) return false;
        if ("amoled".equals(theme) || "midnight".equals(theme) || "transparent".equals(theme)) return true;
        return MovingLifeWidgetBridge.isDarkMode(context);
    }

    static String resolveBgDrawableName(String theme, boolean dark) {
        if ("amoled".equals(theme)) return "ml_bg_amoled";
        if ("midnight".equals(theme)) return "ml_bg_midnight";
        if ("transparent".equals(theme)) return "ml_bg_transparent";
        if ("light".equals(theme)) return "ml_bg_light";
        return dark ? "ml_bg_midnight" : "ml_bg_light";
    }

    static int resolveWidgetAccent(Context context, boolean dark) {
        String key = MovingLifePrefs.getAccent(context);
        if ("emerald".equals(key)) return dark ? 0xFF4EE09A : 0xFF157A4C;
        if ("blue".equals(key)) return dark ? 0xFF7BB4FF : 0xFF1A65C2;
        if ("coral".equals(key)) return dark ? 0xFFFF8A7A : 0xFFC44536;
        if ("violet".equals(key)) return dark ? 0xFFC4B0FF : 0xFF644BC2;
        return dark ? 0xFF4FD8D5 : 0xFF006A6A;
    }

    static int resolveDeltaColor(String deltaText, boolean dark, int fallbackAccent) {
        if (deltaText == null || deltaText.isEmpty()) return fallbackAccent;
        if (deltaText.startsWith("-")) return dark ? 0xFF3CE094 : 0xFF198754;
        if (deltaText.startsWith("+")) return dark ? 0xFFFFB74D : 0xFFC27200;
        return fallbackAccent;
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
        int layoutId = context.getResources().getIdentifier("ml_weight_widget", "layout", pkg);
        int rootId = context.getResources().getIdentifier("ml_widget_root", "id", pkg);
        int bgId = context.getResources().getIdentifier("ml_widget_bg", "id", pkg);
        int weightId = context.getResources().getIdentifier("ml_widget_weight", "id", pkg);
        int deltaId = context.getResources().getIdentifier("ml_widget_delta", "id", pkg);
        int dateId = context.getResources().getIdentifier("ml_widget_date", "id", pkg);
        int weighBtnId = context.getResources().getIdentifier("ml_widget_weigh_btn", "id", pkg);
        int metricsId = context.getResources().getIdentifier("ml_widget_metrics", "id", pkg);
        int chartId = context.getResources().getIdentifier("ml_widget_chart", "id", pkg);
        if (layoutId == 0) return;

        MovingLifeWidgetBridge.Snapshot snap = MovingLifeWidgetBridge.computeSnapshot(context);
        float density = context.getResources().getDisplayMetrics().density;

        for (int id : ids) {
            String theme = MovingLifePrefs.getWidgetTheme(context, id);
            int opacity = MovingLifePrefs.getWidgetOpacity(context, id);
            boolean dark = resolveDark(context, theme);
            int bgRes = context.getResources().getIdentifier(resolveBgDrawableName(theme, dark), "drawable", pkg);

            int titleColor = dark ? 0xFFE8F0EF : 0xFF161D1D;
            int subColor = dark ? 0xB8E8F0EF : 0xFF5A6867;
            int accentColor = resolveWidgetAccent(context, dark);
            int deltaColor = resolveDeltaColor(snap.deltaText, dark, accentColor);
            int alpha255 = Math.round(opacity * 2.55f);

            Bundle opts = mgr.getAppWidgetOptions(id);
            int widthDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 300) : 300;
            int heightDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110) : 110;
            if (widthDp <= 0) widthDp = 300;
            if (heightDp <= 0) heightDp = 110;

            float chartWdp = Math.max(widthDp - 32f, 160f);
            float chartHdp = heightDp >= 140 ? 44f : 32f;
            float scale = Math.min(density, 720f / chartWdp);
            int chartW = Math.max(240, Math.round(chartWdp * scale));
            int chartH = Math.max(44, Math.round(chartHdp * scale));
            Bitmap spark = chartId != 0
                    ? MovingLifeWidgetBridge.renderSparkline(snap.history, dark, accentColor, chartW, chartH)
                    : null;

            RemoteViews views = new RemoteViews(pkg, layoutId);
            if (bgId != 0 && bgRes != 0) {
                views.setImageViewResource(bgId, bgRes);
                views.setInt(bgId, "setImageAlpha", alpha255);
            }
            if (chartId != 0 && spark != null) views.setImageViewBitmap(chartId, spark);

            if (weightId != 0) {
                views.setTextViewText(weightId, snap.weightText);
                views.setTextColor(weightId, titleColor);
                views.setTextViewTextSize(weightId, TypedValue.COMPLEX_UNIT_SP, widthDp >= 320 ? 22f : 19f);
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
            if (dateId != 0) {
                views.setTextViewText(dateId, snap.dateText);
                views.setTextColor(dateId, subColor);
            }
            if (weighBtnId != 0) {
                views.setTextColor(weighBtnId, accentColor);
                views.setOnClickPendingIntent(weighBtnId, MovingLifeWidgetBridge.createWeighInIntent(context));
            }
            if (metricsId != 0) {
                views.setTextViewText(metricsId, snap.metricsLine);
                views.setTextColor(metricsId, subColor);
            }
            if (rootId != 0) views.setOnClickPendingIntent(rootId, MovingLifeWidgetBridge.createLaunchIntent(context));
            mgr.updateAppWidget(id, views);
        }
    }
}
