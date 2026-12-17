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
 * Full-width sleek home-screen widget displaying cycle ring, primary countdown,
 * secondary cycle/prediction line, phase-colored badge, and edge-to-edge timeline strip.
 */
@SuppressWarnings("unused")
public class ClueCompactWidgetProvider extends AppWidgetProvider {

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
            int[] ids = mgr.getAppWidgetIds(new ComponentName(context, ClueCompactWidgetProvider.class));
            if (ids != null && ids.length > 0) {
                updateWidgets(context, mgr, ids);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void updateWidgets(Context context, AppWidgetManager mgr, int[] ids) {
        String pkg = context.getPackageName();
        int layoutId = context.getResources().getIdentifier("clue_compact_widget", "layout", pkg);
        int rootId = context.getResources().getIdentifier("clue_compact_root", "id", pkg);
        int bgId = context.getResources().getIdentifier("clue_compact_bg", "id", pkg);
        int ringId = context.getResources().getIdentifier("clue_compact_ring", "id", pkg);
        int barId = context.getResources().getIdentifier("clue_compact_bar", "id", pkg);
        int titleId = context.getResources().getIdentifier("clue_compact_title", "id", pkg);
        int subtitleId = context.getResources().getIdentifier("clue_compact_subtitle", "id", pkg);
        int badgeId = context.getResources().getIdentifier("clue_compact_badge", "id", pkg);
        if (layoutId == 0) return;

        ClueWidgetBridge.Snapshot snap = ClueWidgetBridge.computeSnapshot(context);
        float density = context.getResources().getDisplayMetrics().density;
        int ringPx = Math.max(120, Math.min(200, Math.round(48f * density)));
        int badgeBgRes = context.getResources().getIdentifier(
                ClueWidgetGraphs.phaseBadgeDrawableName(snap.phaseKey), "drawable", pkg);

        for (int id : ids) {
            String configuredTheme = ClueWidgetBridge.getWidgetTheme(context, id);
            String effectiveTheme = ClueWidgetBridge.resolveEffectiveTheme(context, configuredTheme);
            int opacity = ClueWidgetBridge.getWidgetOpacity(context, id);
            int alpha255 = Math.round(opacity * 2.55f);

            int cardBgRes = context.getResources().getIdentifier(
                    ClueWidgetBridge.cardBgDrawableName(effectiveTheme), "drawable", pkg);
            int[] textColors = ClueWidgetBridge.resolveTextColors(context, effectiveTheme);
            int badgeColor = ClueWidgetGraphs.phaseAccentColor(effectiveTheme, snap.phaseKey);

            Bundle opts = mgr.getAppWidgetOptions(id);
            int widthDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 300) : 300;
            int heightDp = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 72) : 72;
            if (widthDp <= 0) widthDp = 300;
            if (heightDp <= 0) heightDp = 72;

            float barWidthDp = Math.max(widthDp - 28f, 140f);
            float barHeightDp = heightDp >= 96 ? 18f : 14f;
            float scale = Math.min(density, 720f / barWidthDp);
            int barW = Math.max(220, Math.round(barWidthDp * scale));
            int barH = Math.max(22, Math.round(barHeightDp * scale));

            Bitmap ringBmp = ringId != 0 ? ClueWidgetGraphs.renderCycleRing(snap, effectiveTheme, ringPx, false) : null;
            Bitmap barBmp = barId != 0 ? ClueWidgetGraphs.renderTimelineBar(snap, effectiveTheme, barW, barH) : null;

            RemoteViews views = new RemoteViews(pkg, layoutId);
            if (bgId != 0) {
                if (cardBgRes != 0) views.setImageViewResource(bgId, cardBgRes);
                views.setInt(bgId, "setImageAlpha", alpha255);
            }
            if (ringId != 0 && ringBmp != null) views.setImageViewBitmap(ringId, ringBmp);
            if (barId != 0 && barBmp != null) views.setImageViewBitmap(barId, barBmp);

            float titleSp = widthDp >= 340 ? 16f : (widthDp < 240 ? 13.5f : 15f);
            float subSp = widthDp >= 340 ? 12.5f : 11.5f;
            if (titleId != 0) {
                views.setTextViewText(titleId, snap.compactTitle);
                views.setTextColor(titleId, textColors[0]);
                views.setTextViewTextSize(titleId, TypedValue.COMPLEX_UNIT_SP, titleSp);
            }
            if (subtitleId != 0) {
                views.setTextViewText(subtitleId, snap.compactSubtitle);
                views.setTextColor(subtitleId, textColors[1]);
                views.setTextViewTextSize(subtitleId, TypedValue.COMPLEX_UNIT_SP, subSp);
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
            if (rootId != 0) views.setOnClickPendingIntent(rootId, ClueWidgetBridge.createLaunchIntent(context));
            mgr.updateAppWidget(id, views);
        }
    }
}
