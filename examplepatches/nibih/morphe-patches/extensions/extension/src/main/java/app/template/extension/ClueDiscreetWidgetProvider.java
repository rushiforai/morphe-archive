package app.template.extension;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;
import android.util.TypedValue;
import android.widget.RemoteViews;

/**
 * Minimal privacy-friendly widget showing a subtle phase dot and compact shorthand (e.g. "D14 · -10d").
 */
@SuppressWarnings("unused")
public class ClueDiscreetWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        updateWidgets(context, appWidgetManager, appWidgetIds);
    }

    @Override
    public void onAppWidgetOptionsChanged(
            Context context,
            AppWidgetManager appWidgetManager,
            int appWidgetId,
            Bundle newOptions
    ) {
        updateWidgets(context, appWidgetManager, new int[]{appWidgetId});
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        ClueWidgetBridge.deleteWidgetStyle(context, appWidgetIds);
    }

    public static void updateAll(Context context) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(context, ClueDiscreetWidgetProvider.class));
            if (ids != null && ids.length > 0) {
                updateWidgets(context, mgr, ids);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void updateWidgets(Context context, AppWidgetManager mgr, int[] ids) {
        String pkg = context.getPackageName();
        int layoutId = context.getResources().getIdentifier("clue_discreet_widget", "layout", pkg);
        int rootId = context.getResources().getIdentifier("clue_discreet_root", "id", pkg);
        int bgId = context.getResources().getIdentifier("clue_discreet_bg", "id", pkg);
        int dotId = context.getResources().getIdentifier("clue_discreet_dot", "id", pkg);
        int textId = context.getResources().getIdentifier("clue_discreet_text", "id", pkg);
        if (layoutId == 0) return;

        ClueWidgetBridge.Snapshot snap = ClueWidgetBridge.computeSnapshot(context);
        int dotRes = context.getResources().getIdentifier(
                ClueWidgetGraphs.phaseDotDrawableName(snap.phaseKey), "drawable", pkg);

        for (int id : ids) {
            String configuredTheme = ClueWidgetBridge.getWidgetTheme(context, id);
            String effectiveTheme = ClueWidgetBridge.resolveEffectiveTheme(context, configuredTheme);
            int opacity = ClueWidgetBridge.getWidgetOpacity(context, id);
            int alpha255 = Math.round(opacity * 2.55f);

            int cardBgRes = context.getResources().getIdentifier(
                    ClueWidgetBridge.cardBgDrawableName(effectiveTheme), "drawable", pkg);
            int[] textColors = ClueWidgetBridge.resolveTextColors(context, effectiveTheme);

            Bundle opts = mgr.getAppWidgetOptions(id);
            int widthDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 140) : 140;
            float textSp = widthDp >= 240 ? 17f : (widthDp >= 160 ? 15.5f : 14f);

            RemoteViews views = new RemoteViews(pkg, layoutId);
            if (bgId != 0) {
                if (cardBgRes != 0) views.setImageViewResource(bgId, cardBgRes);
                views.setInt(bgId, "setImageAlpha", alpha255);
            }
            if (dotId != 0 && dotRes != 0) views.setImageViewResource(dotId, dotRes);
            if (textId != 0) {
                views.setTextViewText(textId, snap.discreetText);
                views.setTextColor(textId, textColors[0]);
                views.setTextViewTextSize(textId, TypedValue.COMPLEX_UNIT_SP, textSp);
            }
            if (rootId != 0) views.setOnClickPendingIntent(rootId, ClueWidgetBridge.createLaunchIntent(context));
            mgr.updateAppWidget(id, views);
        }
    }
}
