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
 * Full-card Clue dashboard widget displaying a proportional cycle ring, hero status,
 * phase-colored badge, labeled cycle timeline chart, and two roomy inner stat tiles.
 */
@SuppressWarnings("unused")
public class ClueDashboardWidgetProvider extends AppWidgetProvider {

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

    public static void updateAll(Context context) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(context, ClueDashboardWidgetProvider.class));
            if (ids != null && ids.length > 0) {
                updateWidgets(context, mgr, ids);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void updateWidgets(Context context, AppWidgetManager mgr, int[] ids) {
        String pkg = context.getPackageName();
        int layoutId = context.getResources().getIdentifier("clue_dashboard_widget", "layout", pkg);
        int rootId = context.getResources().getIdentifier("clue_dash_root", "id", pkg);
        int ringId = context.getResources().getIdentifier("clue_dash_ring", "id", pkg);
        int barId = context.getResources().getIdentifier("clue_dash_bar", "id", pkg);
        int headerId = context.getResources().getIdentifier("clue_dash_header", "id", pkg);
        int badgeId = context.getResources().getIdentifier("clue_dash_badge", "id", pkg);
        int periodId = context.getResources().getIdentifier("clue_dash_period", "id", pkg);
        int fertileId = context.getResources().getIdentifier("clue_dash_fertile", "id", pkg);
        int footerId = context.getResources().getIdentifier("clue_dash_footer", "id", pkg);
        if (layoutId == 0) return;

        ClueWidgetBridge.Snapshot snap = ClueWidgetBridge.computeSnapshot(context);
        String theme = ClueWidgetBridge.readTheme(context);
        float density = context.getResources().getDisplayMetrics().density;
        int ringPx = Math.max(180, Math.min(280, Math.round(80f * density)));
        Bitmap ringBmp = ringId != 0 ? ClueWidgetGraphs.renderCycleRing(snap, theme, ringPx, true) : null;

        int badgeBgRes = context.getResources().getIdentifier(
                ClueWidgetGraphs.phaseBadgeDrawableName(snap.phaseKey), "drawable", pkg);
        int badgeColor = ClueWidgetGraphs.phaseAccentColor(theme, snap.phaseKey);

        for (int id : ids) {
            Bundle opts = mgr.getAppWidgetOptions(id);
            int widthDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 320) : 320;
            int heightDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160) : 160;
            if (widthDp <= 0) widthDp = 320;
            if (heightDp <= 0) heightDp = 160;

            // Match the labeled timeline chart aspect ratio to the exact inner width of the card (32dp horizontal padding).
            float chartWidthDp = Math.max(widthDp - 32f, 180f);
            float chartHeightDp = heightDp >= 210 ? 44f : 38f;
            float scale = Math.min(density, 760f / chartWidthDp);
            int chartW = Math.max(300, Math.round(chartWidthDp * scale));
            int chartH = Math.max(58, Math.round(chartHeightDp * scale));
            Bitmap barBmp = barId != 0 ? ClueWidgetGraphs.renderLabeledTimelineBar(snap, theme, chartW, chartH) : null;

            RemoteViews views = new RemoteViews(pkg, layoutId);
            if (ringId != 0 && ringBmp != null) views.setImageViewBitmap(ringId, ringBmp);
            if (barId != 0 && barBmp != null) views.setImageViewBitmap(barId, barBmp);

            float headerSp = widthDp >= 340 ? 18f : (widthDp < 250 ? 15f : 17f);
            float subSp = widthDp >= 340 ? 12.5f : 11.5f;
            float statSp = widthDp >= 340 ? 14f : 13f;

            if (headerId != 0) {
                views.setTextViewText(headerId, snap.dashHeader);
                views.setTextViewTextSize(headerId, TypedValue.COMPLEX_UNIT_SP, headerSp);
            }
            if (badgeId != 0) {
                if (snap.phaseBadge != null && !snap.phaseBadge.isEmpty()) {
                    views.setViewVisibility(badgeId, View.VISIBLE);
                    views.setTextViewText(badgeId, snap.phaseBadge);
                    if (badgeBgRes != 0) views.setInt(badgeId, "setBackgroundResource", badgeBgRes);
                    views.setTextColor(badgeId, badgeColor);
                } else {
                    views.setViewVisibility(badgeId, View.GONE);
                }
            }
            if (periodId != 0) {
                views.setTextViewText(periodId, snap.dashPeriodLine);
                views.setTextViewTextSize(periodId, TypedValue.COMPLEX_UNIT_SP, statSp);
            }
            if (fertileId != 0) {
                views.setTextViewText(fertileId, snap.dashFertileLine);
                views.setTextViewTextSize(fertileId, TypedValue.COMPLEX_UNIT_SP, statSp);
            }
            if (footerId != 0) {
                views.setTextViewText(footerId, snap.dashFooterLine);
                views.setTextViewTextSize(footerId, TypedValue.COMPLEX_UNIT_SP, subSp);
            }
            if (rootId != 0) views.setOnClickPendingIntent(rootId, ClueWidgetBridge.createLaunchIntent(context));
            mgr.updateAppWidget(id, views);
        }
    }
}
