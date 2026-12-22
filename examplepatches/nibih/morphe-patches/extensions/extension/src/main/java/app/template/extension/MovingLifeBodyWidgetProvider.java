package app.template.extension;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;
import android.util.TypedValue;
import android.widget.RemoteViews;

import java.util.Locale;

/**
 * MovingLife Body Composition home-screen widget: latest weight, body fat, lean mass,
 * muscle rate, and BMR, sharing the per-widget theme/opacity settings of the other widgets.
 */
@SuppressWarnings("unused")
public class MovingLifeBodyWidgetProvider extends AppWidgetProvider {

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
            int[] ids = mgr.getAppWidgetIds(new ComponentName(context, MovingLifeBodyWidgetProvider.class));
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
        int layoutId = context.getResources().getIdentifier("ml_body_widget", "layout", pkg);
        int rootId = context.getResources().getIdentifier("ml_body_root", "id", pkg);
        int bgId = context.getResources().getIdentifier("ml_body_bg", "id", pkg);
        int titleId = context.getResources().getIdentifier("ml_body_title", "id", pkg);
        int weightId = context.getResources().getIdentifier("ml_body_weight", "id", pkg);
        int fatId = context.getResources().getIdentifier("ml_body_fat", "id", pkg);
        int leanId = context.getResources().getIdentifier("ml_body_lean", "id", pkg);
        int muscleId = context.getResources().getIdentifier("ml_body_muscle", "id", pkg);
        int bmrId = context.getResources().getIdentifier("ml_body_bmr", "id", pkg);
        if (layoutId == 0) return;

        MovingLifeWidgetBridge.Snapshot snap = MovingLifeWidgetBridge.computeSnapshot(context);
        boolean imp = MovingLifePrefs.isImperial(context);
        String weightVal = snap.synced ? snap.weightText : "--";
        String fatVal = snap.fatPct > 1f ? String.format(Locale.US, "%.1f%%", snap.fatPct) : "--";
        String leanVal = snap.leanKg > 5f ? MovingLifePrefs.formatWeight(snap.leanKg, imp) : "--";
        String muscleVal = snap.musclePct > 0f ? String.format(Locale.US, "%.1f%%", snap.musclePct) : "--";
        String bmrVal = snap.bmr > 0 ? (snap.bmr + " kcal") : "--";

        for (int id : ids) {
            String theme = MovingLifePrefs.getWidgetTheme(context, id);
            int opacity = MovingLifePrefs.getWidgetOpacity(context, id);
            boolean dark = MovingLifeWeightWidgetProvider.resolveDark(context, theme);
            int bgRes = context.getResources().getIdentifier(
                    MovingLifeWeightWidgetProvider.resolveBgDrawableName(theme, dark), "drawable", pkg);
            int titleColor = dark ? 0xFFE8F0EF : 0xFF161D1D;
            int subColor = dark ? 0xB8E8F0EF : 0xFF5A6867;
            int accentColor = MovingLifeWeightWidgetProvider.resolveWidgetAccent(context, dark);
            int alpha255 = Math.round(opacity * 2.55f);
            Bundle opts = mgr.getAppWidgetOptions(id);
            int widthDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 280) : 280;

            RemoteViews views = new RemoteViews(pkg, layoutId);
            if (bgId != 0 && bgRes != 0) {
                views.setImageViewResource(bgId, bgRes);
                views.setInt(bgId, "setImageAlpha", alpha255);
            }
            if (titleId != 0) {
                views.setTextViewText(titleId, "Body composition");
                views.setTextColor(titleId, accentColor);
            }
            if (weightId != 0) {
                views.setTextViewText(weightId, weightVal);
                views.setTextViewTextSize(weightId, TypedValue.COMPLEX_UNIT_SP, widthDp >= 300 ? 13f : 11.5f);
                views.setTextColor(weightId, titleColor);
            }
            setMetric(views, fatId, fatVal, titleColor, widthDp);
            setMetric(views, leanId, leanVal, titleColor, widthDp);
            setMetric(views, muscleId, muscleVal, titleColor, widthDp);
            setMetric(views, bmrId, bmrVal, titleColor, widthDp);
            if (rootId != 0) {
                views.setOnClickPendingIntent(rootId, MovingLifeWidgetBridge.createLaunchIntent(context));
            }
            mgr.updateAppWidget(id, views);
        }
    }

    private static void setMetric(
            RemoteViews views, int valueId, String value, int valueColor, int widthDp
    ) {
        if (valueId == 0) return;
        views.setTextViewText(valueId, value);
        views.setTextColor(valueId, valueColor);
        views.setTextViewTextSize(valueId, TypedValue.COMPLEX_UNIT_SP, widthDp >= 300 ? 13f : 11.5f);
    }
}
