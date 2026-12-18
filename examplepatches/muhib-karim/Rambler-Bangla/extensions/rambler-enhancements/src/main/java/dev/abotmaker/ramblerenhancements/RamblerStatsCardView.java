package dev.abotmaker.ramblerenhancements;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Renders the private, on-device Dictation Insights 2.0 card in both compact Hub mode and full
 * subpage mode (with 7-day rolling sparkline bars, Bangla/Mixed/English mode split, custom typing
 * WPM baseline picker, and reset control).
 */
final class RamblerStatsCardView {
    private static final int[] TYPING_BASELINE_PRESETS = {30, 35, 40, 45, 50, 60};
    private static final String[] TYPING_BASELINE_LABELS = {
            "30 WPM (relaxed)", "35 WPM", "40 WPM (mobile average)",
            "45 WPM", "50 WPM (fast thumb typer)", "60 WPM (very fast)"
    };
    private static final int COLOR_MODE_BANGLA = Color.parseColor("#FF34D399");
    private static final int COLOR_MODE_ENGLISH = Color.parseColor("#FFA78BFA");

    private RamblerStatsCardView() {
    }

    static LinearLayout buildCard(
            Context context, boolean compact, Runnable onCardClick, Runnable onChanged) {
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(context);
        RamblerDictationStats.StatsSnapshot stats = RamblerDictationStats.readSnapshot(context);
        boolean trackingOn = RamblerEnhancementsSettings.readStatsEnabled(context);
        int baselineWpm = RamblerEnhancementsSettings.readTypingBaselineWpm(context);
        long nowWallMs = RamblerDictationStats.currentWallTimeMillis();
        String todayKey = RamblerDictationStats.formatDayKey(nowWallMs);

        long todayWords = stats.todayWordsFor(todayKey);
        long todaySessions = stats.todaySessionsFor(todayKey);
        int avgWpm = stats.averageWpm();
        int effWpm = stats.effectiveWpm();
        long savedMs = stats.estimatedTimeSavedMs(baselineWpm);

        LinearLayout card = RamblerUiFactory.card(context, 16, 14, false);
        if (compact && onCardClick != null) {
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(v -> onCardClick.run());
        }

        // Header: Title + privacy / speed badge
        LinearLayout headerRow = RamblerUiFactory.rowCenter(context);
        headerRow.addView(RamblerUiFactory.text(context, "On-device dictation stats", 15f, pal.primary, true),
                RamblerUiFactory.weight1());
        String badgeText = !trackingOn ? "Paused"
                : (stats.isEmpty() ? "Private · Local"
                        : RamblerDictationStats.formatSpeedBadge(stats.speedMultiplier(baselineWpm)));
        headerRow.addView(RamblerUiFactory.badgePill(
                context, badgeText, 11f, trackingOn ? pal.accent : pal.secondary, pal.selected, 8, 3));
        card.addView(headerRow);

        // Hero highlight: Estimated time saved vs. typing
        LinearLayout heroBox = RamblerUiFactory.rowCenter(context, 12, 10, 12, 10);
        heroBox.setBackground(RamblerUiFactory.subTileBackground(context, pal));
        LinearLayout heroLeft = RamblerUiFactory.col(context);
        heroLeft.addView(RamblerUiFactory.text(context, "Estimated time saved", 11f, pal.secondary, true));
        heroLeft.addView(RamblerUiFactory.text(context,
                stats.isEmpty() ? "Dictate with Rambler to start measuring locally"
                        : ("vs " + baselineWpm + " WPM typing · includes cloud wait"),
                11f, pal.secondary, false));
        heroBox.addView(heroLeft, RamblerUiFactory.weight1());
        heroBox.addView(RamblerUiFactory.text(context,
                RamblerDictationStats.formatTimeSaved(savedMs, !stats.isEmpty()),
                20f, stats.isEmpty() ? pal.secondary : pal.accent, true),
                RamblerUiFactory.wrap(context, 10, 0));
        card.addView(heroBox, RamblerUiFactory.matchWrap(context, 10, 0));

        // 2x2 metric grid
        addMetricRow(context, card, pal,
                "Words dictated", stats.isEmpty() ? "0" : RamblerDictationStats.formatCount(stats.totalWords),
                "Sessions", stats.isEmpty() ? "0" : RamblerDictationStats.formatCount(stats.totalSessions));
        addMetricRow(context, card, pal,
                "Average WPM", RamblerDictationStats.formatWpm(avgWpm),
                "Avg cloud latency", RamblerDictationStats.formatLatency(stats.averageLatencyMs()));

        if (!compact || !stats.isEmpty()) {
            card.addView(build7DaySparkline(context, pal, stats, nowWallMs, compact),
                    RamblerUiFactory.matchWrap(context, 8, 0));
        }
        if (stats.totalModeWords() > 0L) {
            card.addView(buildModeSplitView(context, pal, stats, compact),
                    RamblerUiFactory.matchWrap(context, 8, 0));
        }

        // Footer summary
        StringBuilder footer = new StringBuilder();
        if (todaySessions > 0L) {
            footer.append("Today: ").append(RamblerDictationStats.formatCount(todayWords))
                    .append(todayWords == 1L ? " word" : " words")
                    .append(" (").append(RamblerDictationStats.formatCount(todaySessions))
                    .append(todaySessions == 1L ? " session)" : " sessions)");
        } else {
            footer.append("Stored privately on device · excluded from backups");
        }
        if (!compact) {
            if (effWpm > 0 && effWpm != avgWpm) footer.append(" · Net ").append(effWpm).append(" WPM");
            if (stats.bestWpm > 0) footer.append(" · Peak ").append(stats.bestWpm).append(" WPM");
            if (stats.lastLatencyMs > 0L) {
                footer.append(" · Last ").append(RamblerDictationStats.formatLatency(stats.lastLatencyMs));
            }
        } else {
            footer.append(" · Tap for details");
        }
        card.addView(RamblerUiFactory.text(context, footer.toString(), 11f, pal.secondary, false),
                RamblerUiFactory.matchWrap(context, 9, 0));

        if (!compact) {
            LinearLayout actions = RamblerUiFactory.row(context);
            actions.addView(chipButton(context, pal,
                    String.format(Locale.US, "Typing speed: %d WPM", baselineWpm), true,
                    () -> showTypingBaselineDialog(context, baselineWpm, chosen -> {
                        RamblerEnhancementsSettings.writeTypingBaselineWpm(context, chosen);
                        if (onChanged != null) onChanged.run();
                    })), RamblerUiFactory.weight1(context, 0, 6));
            actions.addView(chipButton(context, pal, "Reset stats", !stats.isEmpty(),
                    () -> RamblerEnhancementsActivity.showTrackedDialog(context, new AlertDialog.Builder(context)
                            .setTitle("Reset dictation stats?")
                            .setMessage("Clear all local word, WPM, latency, and time-saved counters? Your saved dictation history is unaffected.")
                            .setPositiveButton("Reset", (ignored, which) -> {
                                RamblerDictationStats.resetStats(context);
                                if (onChanged != null) onChanged.run();
                            })
                            .setNegativeButton("Cancel", null))),
                    RamblerUiFactory.weight1(context, 6, 0));
            card.addView(actions, RamblerUiFactory.matchWrap(context, 10, 0));
        }
        return card;
    }

    private static void addMetricRow(
            Context ctx, LinearLayout card, RamblerWaveformDialogs.Palette pal,
            String l1, String v1, String l2, String v2) {
        LinearLayout row = RamblerUiFactory.row(ctx);
        row.addView(metricTile(ctx, pal, l1, v1), RamblerUiFactory.weight1(ctx, 0, 6));
        row.addView(metricTile(ctx, pal, l2, v2), RamblerUiFactory.weight1(ctx, 6, 0));
        card.addView(row, RamblerUiFactory.matchWrap(ctx, 8, 0));
    }

    static void showTypingBaselineDialog(
            Context context, int currentWpm, RamblerProductivityDialogs.IntConsumer onSelect) {
        int clamped = RamblerEnhancementsSettings.clampTypingBaselineWpm(currentWpm);
        String[] labels = new String[TYPING_BASELINE_LABELS.length + 1];
        System.arraycopy(TYPING_BASELINE_LABELS, 0, labels, 0, TYPING_BASELINE_LABELS.length);
        int checked = TYPING_BASELINE_LABELS.length;
        for (int i = 0; i < TYPING_BASELINE_PRESETS.length; i++) {
            if (TYPING_BASELINE_PRESETS[i] == clamped) {
                checked = i;
                break;
            }
        }
        labels[TYPING_BASELINE_LABELS.length] = checked == TYPING_BASELINE_LABELS.length
                ? String.format(Locale.US, "Custom (%d WPM)…", clamped)
                : "Custom WPM (15–120)…";

        RamblerEnhancementsActivity.showTrackedDialog(context, new AlertDialog.Builder(context)
                .setTitle("Typing speed baseline")
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (which == TYPING_BASELINE_LABELS.length) {
                        RamblerUiFactory.showNumberInputDialog(
                                context,
                                "Custom typing speed (WPM)",
                                String.format(Locale.US, "Typing speed (%d–%d WPM)",
                                        RamblerEnhancementsSettings.MIN_TYPING_BASELINE_WPM,
                                        RamblerEnhancementsSettings.MAX_TYPING_BASELINE_WPM),
                                clamped,
                                true,
                                RamblerEnhancementsSettings.MIN_TYPING_BASELINE_WPM,
                                RamblerEnhancementsSettings.MAX_TYPING_BASELINE_WPM,
                                "Enter between " + RamblerEnhancementsSettings.MIN_TYPING_BASELINE_WPM
                                        + " and " + RamblerEnhancementsSettings.MAX_TYPING_BASELINE_WPM + " WPM.",
                                "Enter a valid number of WPM.",
                                onSelect::accept);
                    } else if (which >= 0 && which < TYPING_BASELINE_PRESETS.length) {
                        onSelect.accept(TYPING_BASELINE_PRESETS[which]);
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    private static LinearLayout build7DaySparkline(
            Context context, RamblerWaveformDialogs.Palette pal,
            RamblerDictationStats.StatsSnapshot stats, long nowWallMs, boolean compact) {
        long[] counts = stats.last7DaysWords(nowWallMs);
        String[] labels = RamblerDictationStats.last7DayLabels(nowWallMs);
        long maxCount = 0L, total7 = 0L;
        for (long c : counts) {
            total7 += c;
            if (c > maxCount) maxCount = c;
        }

        LinearLayout box = RamblerUiFactory.col(context, 12, 9, 12, 9);
        box.setBackground(RamblerUiFactory.subTileBackground(context, pal));

        LinearLayout top = RamblerUiFactory.rowCenter(context);
        top.addView(RamblerUiFactory.text(context, "7-day activity", 11f, pal.secondary, true),
                RamblerUiFactory.weight1());
        top.addView(RamblerUiFactory.text(context,
                RamblerDictationStats.formatCount(total7) + (total7 == 1L ? " word" : " words"),
                11f, total7 > 0L ? pal.accent : pal.secondary, true));
        box.addView(top);

        int maxBarH = RamblerUiFactory.dp(context, compact ? 22 : 34);
        int minBarH = RamblerUiFactory.dp(context, 3);
        int softAccent = adjustAlpha(pal.accent, 0.52f);

        LinearLayout barsRow = RamblerUiFactory.row(context);
        barsRow.setGravity(Gravity.BOTTOM);
        for (int i = 0; i < counts.length; i++) {
            boolean isToday = (i == counts.length - 1);
            LinearLayout col = RamblerUiFactory.col(context);
            col.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            LinearLayout barTrack = RamblerUiFactory.col(context);
            barTrack.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            View bar = new View(context);
            int barH = (maxCount > 0L && counts[i] > 0L)
                    ? Math.max(RamblerUiFactory.dp(context, 5), Math.min(maxBarH, Math.round((float) counts[i] / (float) maxCount * maxBarH)))
                    : minBarH;
            bar.setBackground(RamblerUiFactory.roundedBg(context,
                    counts[i] > 0L ? (isToday ? pal.accent : softAccent) : pal.stroke, 4));
            barTrack.addView(bar, new LinearLayout.LayoutParams(RamblerUiFactory.dp(context, compact ? 14 : 18), barH));
            col.addView(barTrack, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, maxBarH));

            TextView dayLbl = RamblerUiFactory.text(context, labels[i], 10f, isToday ? pal.accent : pal.secondary, isToday);
            dayLbl.setGravity(Gravity.CENTER);
            col.addView(dayLbl, RamblerUiFactory.matchWrap(context, 3, 0));
            barsRow.addView(col, RamblerUiFactory.weight1());
        }
        box.addView(barsRow, RamblerUiFactory.matchWrap(context, 6, 0));
        return box;
    }

    private static LinearLayout buildModeSplitView(
            Context context, RamblerWaveformDialogs.Palette pal,
            RamblerDictationStats.StatsSnapshot stats, boolean compact) {
        LinearLayout box = RamblerUiFactory.col(context, 12, 8, 12, 8);
        box.setBackground(RamblerUiFactory.subTileBackground(context, pal));

        LinearLayout bar = RamblerUiFactory.row(context);
        addModeSegment(context, bar, stats.pureBnWords, COLOR_MODE_BANGLA);
        addModeSegment(context, bar, stats.mixedWords, pal.accent);
        addModeSegment(context, bar, stats.enWords, COLOR_MODE_ENGLISH);
        box.addView(bar, RamblerUiFactory.matchHeight(context, 6));

        int[] pcts = computeModeSplitPercentages(stats.pureBnWords, stats.mixedWords, stats.enWords);
        String legend = compact
                ? ("বাংলা " + pcts[0] + "% · Mixed " + pcts[1] + "% · EN " + pcts[2] + "%")
                : ("Pure বাংলা " + RamblerDictationStats.formatCount(stats.pureBnWords) + " (" + pcts[0] + "%)"
                        + " · Mixed " + RamblerDictationStats.formatCount(stats.mixedWords) + " (" + pcts[1] + "%)"
                        + " · EN " + RamblerDictationStats.formatCount(stats.enWords) + " (" + pcts[2] + "%)");
        box.addView(RamblerUiFactory.text(context, legend, 11f, pal.secondary, false),
                RamblerUiFactory.matchWrap(context, 5, 0));
        return box;
    }

    private static void addModeSegment(Context context, LinearLayout bar, long weightWords, int color) {
        if (weightWords <= 0L) return;
        View seg = new View(context);
        seg.setBackground(RamblerUiFactory.roundedBg(context, color, 3));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, (float) weightWords);
        if (bar.getChildCount() > 0) lp.setMarginStart(RamblerUiFactory.dp(context, 2));
        bar.addView(seg, lp);
    }

    static int[] computeModeSplitPercentages(long pureBnWords, long mixedWords, long enWords) {
        long bn = Math.max(0L, pureBnWords);
        long mix = Math.max(0L, mixedWords);
        long en = Math.max(0L, enWords);
        long total = bn + mix + en;
        if (total <= 0L) return new int[]{0, 0, 0};
        int bnPct = Math.max(0, Math.min(100, (int) Math.round(bn * 100.0 / total)));
        int mixPct = Math.min(Math.max(0, (int) Math.round(mix * 100.0 / total)), 100 - bnPct);
        int enPct = Math.max(0, 100 - bnPct - mixPct);
        return new int[]{bnPct, mixPct, enPct};
    }

    private static int adjustAlpha(int color, float factor) {
        int alpha = Math.max(0, Math.min(255, Math.round(Color.alpha(color) * factor)));
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private static LinearLayout metricTile(
            Context context, RamblerWaveformDialogs.Palette pal, String label, String value) {
        LinearLayout tile = RamblerUiFactory.col(context, 12, 9, 12, 9);
        tile.setBackground(RamblerUiFactory.subTileBackground(context, pal));
        tile.addView(RamblerUiFactory.text(context, value, 16f, pal.primary, true));
        tile.addView(RamblerUiFactory.text(context, label, 11f, pal.secondary, false),
                RamblerUiFactory.matchWrap(context, 2, 0));
        return tile;
    }

    private static TextView chipButton(
            Context context, RamblerWaveformDialogs.Palette pal,
            String label, boolean enabled, Runnable onClick) {
        TextView btn = RamblerUiFactory.text(context, label, 12f, enabled ? pal.accent : pal.secondary, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPaddingRelative(RamblerUiFactory.dp(context, 10), RamblerUiFactory.dp(context, 9),
                RamblerUiFactory.dp(context, 10), RamblerUiFactory.dp(context, 9));
        int minTouch = RamblerUiFactory.dp(context, 48);
        btn.setMinHeight(minTouch);
        btn.setMinimumHeight(minTouch);
        btn.setMinWidth(minTouch);
        btn.setMinimumWidth(minTouch);
        btn.setBackground(RamblerUiFactory.rippleBg(context, pal.surfaceAlt, 12, 1, pal.stroke, pal.pressed));
        btn.setAlpha(enabled ? 1.0f : 0.45f);
        btn.setEnabled(enabled);
        btn.setClickable(enabled);
        btn.setFocusable(enabled);
        if (enabled && onClick != null) btn.setOnClickListener(v -> onClick.run());
        return btn;
    }
}
