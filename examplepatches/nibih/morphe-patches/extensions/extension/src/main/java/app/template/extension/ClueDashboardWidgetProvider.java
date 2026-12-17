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

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        ClueWidgetBridge.deleteWidgetStyle(context, appWidgetIds);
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
        int bgId = context.getResources().getIdentifier("clue_dash_bg", "id", pkg);
        int tile1BgId = context.getResources().getIdentifier("clue_dash_tile1_bg", "id", pkg);
        int tile2BgId = context.getResources().getIdentifier("clue_dash_tile2_bg", "id", pkg);
        int ringId = context.getResources().getIdentifier("clue_dash_ring", "id", pkg);
        int barId = context.getResources().getIdentifier("clue_dash_bar", "id", pkg);
        int headerId = context.getResources().getIdentifier("clue_dash_header", "id", pkg);
        int badgeId = context.getResources().getIdentifier("clue_dash_badge", "id", pkg);
        int periodLabelId = context.getResources().getIdentifier("clue_dash_period_label", "id", pkg);
        int periodId = context.getResources().getIdentifier("clue_dash_period", "id", pkg);
        int fertileLabelId = context.getResources().getIdentifier("clue_dash_fertile_label", "id", pkg);
        int fertileId = context.getResources().getIdentifier("clue_dash_fertile", "id", pkg);
        int footerId = context.getResources().getIdentifier("clue_dash_footer", "id", pkg);
        if (layoutId == 0) return;

        ClueWidgetBridge.Snapshot snap = ClueWidgetBridge.computeSnapshot(context);
        float density = context.getResources().getDisplayMetrics().density;
        int ringPx = Math.max(180, Math.min(280, Math.round(80f * density)));
        int badgeBgRes = context.getResources().getIdentifier(
                ClueWidgetGraphs.phaseBadgeDrawableName(snap.phaseKey), "drawable", pkg);

        for (int id : ids) {
            String configuredTheme = ClueWidgetBridge.getWidgetTheme(context, id);
            String effectiveTheme = ClueWidgetBridge.resolveEffectiveTheme(context, configuredTheme);
            int opacity = ClueWidgetBridge.getWidgetOpacity(context, id);
            int alpha255 = Math.round(opacity * 2.55f);
            int tileAlpha = "transparent".equals(effectiveTheme)
                    ? Math.max(46, Math.round(alpha255 * 0.65f))
                    : Math.max(36, Math.round(alpha255 * 0.85f));

            int cardBgRes = context.getResources().getIdentifier(
                    ClueWidgetBridge.cardBgDrawableName(effectiveTheme), "drawable", pkg);
            int tileBgRes = context.getResources().getIdentifier(
                    ClueWidgetBridge.tileBgDrawableName(effectiveTheme), "drawable", pkg);
            int[] textColors = ClueWidgetBridge.resolveTextColors(context, effectiveTheme);
            int badgeColor = ClueWidgetGraphs.phaseAccentColor(effectiveTheme, snap.phaseKey);

            Bundle opts = mgr.getAppWidgetOptions(id);
            int widthDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 320) : 320;
            int heightDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160) : 160;
            if (widthDp <= 0) widthDp = 320;
            if (heightDp <= 0) heightDp = 160;

            float chartWidthDp = Math.max(widthDp - 32f, 180f);
            float chartHeightDp = heightDp >= 210 ? 44f : 38f;
            float scale = Math.min(density, 760f / chartWidthDp);
            int chartW = Math.max(300, Math.round(chartWidthDp * scale));
            int chartH = Math.max(58, Math.round(chartHeightDp * scale));

            Bitmap ringBmp = ringId != 0 ? ClueWidgetGraphs.renderCycleRing(snap, effectiveTheme, ringPx, true) : null;
            Bitmap barBmp = barId != 0 ? ClueWidgetGraphs.renderLabeledTimelineBar(snap, effectiveTheme, chartW, chartH) : null;

            RemoteViews views = new RemoteViews(pkg, layoutId);
            if (bgId != 0) {
                if (cardBgRes != 0) views.setImageViewResource(bgId, cardBgRes);
                views.setInt(bgId, "setImageAlpha", alpha255);
            }
            if (tile1BgId != 0) {
                if (tileBgRes != 0) views.setImageViewResource(tile1BgId, tileBgRes);
                views.setInt(tile1BgId, "setImageAlpha", tileAlpha);
            }
            if (tile2BgId != 0) {
                if (tileBgRes != 0) views.setImageViewResource(tile2BgId, tileBgRes);
                views.setInt(tile2BgId, "setImageAlpha", tileAlpha);
            }
            if (ringId != 0 && ringBmp != null) views.setImageViewBitmap(ringId, ringBmp);
            if (barId != 0 && barBmp != null) views.setImageViewBitmap(barId, barBmp);

            float headerSp = widthDp >= 340 ? 18f : (widthDp < 250 ? 15f : 17f);
            float subSp = widthDp >= 340 ? 12.5f : 11.5f;
            float statSp = widthDp >= 340 ? 14f : 13f;

            if (headerId != 0) {
                views.setTextViewText(headerId, snap.dashHeader);
                views.setTextColor(headerId, textColors[0]);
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
            if (periodLabelId != 0) views.setTextColor(periodLabelId, textColors[2]);
            if (periodId != 0) {
                views.setTextViewText(periodId, snap.dashPeriodLine);
                views.setTextColor(periodId, textColors[0]);
                views.setTextViewTextSize(periodId, TypedValue.COMPLEX_UNIT_SP, statSp);
            }
            if (fertileLabelId != 0) views.setTextColor(fertileLabelId, textColors[2]);
            if (fertileId != 0) {
                views.setTextViewText(fertileId, snap.dashFertileLine);
                views.setTextColor(fertileId, textColors[0]);
                views.setTextViewTextSize(fertileId, TypedValue.COMPLEX_UNIT_SP, statSp);
            }
            if (footerId != 0) {
                views.setTextViewText(footerId, snap.dashFooterLine);
                views.setTextColor(footerId, textColors[1]);
                views.setTextViewTextSize(footerId, TypedValue.COMPLEX_UNIT_SP, subSp);
            }
            if (rootId != 0) views.setOnClickPendingIntent(rootId, ClueWidgetBridge.createLaunchIntent(context));
            mgr.updateAppWidget(id, views);
        }
    }
}
