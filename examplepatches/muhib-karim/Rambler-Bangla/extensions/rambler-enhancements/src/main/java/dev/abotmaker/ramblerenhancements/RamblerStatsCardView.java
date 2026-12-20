package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.util.Locale;

/** Renders the private, on-device Dictation Insights 2.0 card in Hub (compact) and subpage (full) modes. */
final class RamblerStatsCardView {
    private static final int[] TYPING_BASELINE_PRESETS = {30, 35, 40, 45, 50, 60};
    private static final String[] TYPING_BASELINE_LABELS = {
            "30 WPM (relaxed)", "35 WPM", "40 WPM (mobile average)", "45 WPM", "50 WPM (fast thumb typer)", "60 WPM (very fast)"
    };
    private static final int COLOR_MODE_BANGLA = Color.parseColor("#FF34D399"), COLOR_MODE_ENGLISH = Color.parseColor("#FFA78BFA");

    private RamblerStatsCardView() {}

    static LinearLayout buildCard(Context ctx, boolean compact, Runnable onCardClick, Runnable onChanged) {
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(ctx);
        RamblerDictationStats.StatsSnapshot stats = RamblerDictationStats.readSnapshot(ctx);
        boolean trackingOn = RamblerEnhancementsSettings.readStatsEnabled(ctx);
        int baseWpm = RamblerEnhancementsSettings.readTypingBaselineWpm(ctx), avgWpm = stats.averageWpm(), effWpm = stats.effectiveWpm();
        long nowMs = RamblerDictationStats.currentWallTimeMillis();
        String todayKey = RamblerDictationStats.formatDayKey(nowMs);
        long todayWords = stats.todayWordsFor(todayKey), todaySessions = stats.todaySessionsFor(todayKey);

        LinearLayout card = RamblerUiFactory.card(ctx, 16, 14, false);
        if (compact && onCardClick != null) { card.setClickable(true); card.setFocusable(true); card.setOnClickListener(v -> onCardClick.run()); }

        LinearLayout hdr = RamblerUiFactory.rowCenter(ctx);
        hdr.addView(RamblerUiFactory.text(ctx, "On-device dictation stats", 15f, pal.primary, true), RamblerUiFactory.weight1());
        String badge = !trackingOn ? "Paused" : (stats.isEmpty() ? "Private · Local" : RamblerDictationStats.formatSpeedBadge(stats.speedMultiplier(baseWpm)));
        hdr.addView(RamblerUiFactory.badgePill(ctx, badge, 11f, trackingOn ? pal.accent : pal.secondary, pal.selected, 8, 3));
        card.addView(hdr);

        LinearLayout hero = RamblerUiFactory.rowCenter(ctx, 12, 10, 12, 10), heroL = RamblerUiFactory.col(ctx);
        hero.setBackground(RamblerUiFactory.subTileBackground(ctx, pal));
        heroL.addView(RamblerUiFactory.text(ctx, "Estimated time saved", 11f, pal.secondary, true));
        heroL.addView(RamblerUiFactory.text(ctx, stats.isEmpty() ? "Dictate with Rambler to start measuring locally"
                : ("vs " + baseWpm + " WPM typing · includes cloud wait"), 11f, pal.secondary, false));
        hero.addView(heroL, RamblerUiFactory.weight1());
        hero.addView(RamblerUiFactory.text(ctx, RamblerDictationStats.formatTimeSaved(stats.estimatedTimeSavedMs(baseWpm), !stats.isEmpty()),
                20f, stats.isEmpty() ? pal.secondary : pal.accent, true), RamblerUiFactory.wrap(ctx, 10, 0));
        card.addView(hero, RamblerUiFactory.matchWrap(ctx, 10, 0));

        addMetricRow(ctx, card, pal, "Words dictated", stats.isEmpty() ? "0" : RamblerDictationStats.formatCount(stats.totalWords),
                "Sessions", stats.isEmpty() ? "0" : RamblerDictationStats.formatCount(stats.totalSessions));
        addMetricRow(ctx, card, pal, "Average WPM", RamblerDictationStats.formatWpm(avgWpm),
                "Avg cloud latency", RamblerDictationStats.formatLatency(stats.averageLatencyMs()));

        if (!compact || !stats.isEmpty()) card.addView(build7DaySparkline(ctx, pal, stats, nowMs, compact), RamblerUiFactory.matchWrap(ctx, 8, 0));
        if (stats.totalModeWords() > 0L) card.addView(buildModeSplitView(ctx, pal, stats, compact), RamblerUiFactory.matchWrap(ctx, 8, 0));

        StringBuilder footer = new StringBuilder();
        if (todaySessions > 0L) {
            footer.append("Today: ").append(RamblerDictationStats.formatCount(todayWords)).append(todayWords == 1L ? " word" : " words")
                    .append(" (").append(RamblerDictationStats.formatCount(todaySessions)).append(todaySessions == 1L ? " session)" : " sessions)");
        } else footer.append("Stored privately on device · excluded from backups");
        if (!compact) {
            if (effWpm > 0 && effWpm != avgWpm) footer.append(" · Net ").append(effWpm).append(" WPM");
            if (stats.bestWpm > 0) footer.append(" · Peak ").append(stats.bestWpm).append(" WPM");
            if (stats.lastLatencyMs > 0L) footer.append(" · Last ").append(RamblerDictationStats.formatLatency(stats.lastLatencyMs));
        } else footer.append(" · Tap for details");
        card.addView(RamblerUiFactory.text(ctx, footer.toString(), 11f, pal.secondary, false), RamblerUiFactory.matchWrap(ctx, 9, 0));

        if (!compact) {
            LinearLayout actions = RamblerUiFactory.row(ctx);
            actions.addView(chip(ctx, pal, String.format(Locale.US, "Typing speed: %d WPM", baseWpm), true,
                    () -> showTypingBaselineDialog(ctx, baseWpm, chosen -> {
                        RamblerEnhancementsSettings.writeTypingBaselineWpm(ctx, chosen); if (onChanged != null) onChanged.run();
                    })), RamblerUiFactory.weight1(ctx, 0, 6));
            actions.addView(chip(ctx, pal, "Reset stats", !stats.isEmpty(), () -> RamblerUiFactory.showConfirm(ctx, "Reset dictation stats?",
                    "Clear all local word, WPM, latency, and time-saved counters? Your saved dictation history is unaffected.", "Reset",
                    () -> { RamblerDictationStats.resetStats(ctx); if (onChanged != null) onChanged.run(); })), RamblerUiFactory.weight1(ctx, 6, 0));
            card.addView(actions, RamblerUiFactory.matchWrap(ctx, 10, 0));
        }
        return card;
    }

    private static void addMetricRow(Context ctx, LinearLayout card, RamblerWaveformDialogs.Palette pal, String l1, String v1, String l2, String v2) {
        LinearLayout row = RamblerUiFactory.row(ctx);
        row.addView(metricTile(ctx, pal, l1, v1), RamblerUiFactory.weight1(ctx, 0, 6));
        row.addView(metricTile(ctx, pal, l2, v2), RamblerUiFactory.weight1(ctx, 6, 0));
        card.addView(row, RamblerUiFactory.matchWrap(ctx, 8, 0));
    }

    static void showTypingBaselineDialog(Context ctx, int currentWpm, RamblerProductivityDialogs.IntConsumer onSelect) {
        int clamped = RamblerEnhancementsSettings.clampTypingBaselineWpm(currentWpm), checked = TYPING_BASELINE_LABELS.length;
        String[] labels = new String[checked + 1]; System.arraycopy(TYPING_BASELINE_LABELS, 0, labels, 0, checked);
        for (int i = 0; i < TYPING_BASELINE_PRESETS.length; i++) if (TYPING_BASELINE_PRESETS[i] == clamped) { checked = i; break; }
        labels[TYPING_BASELINE_LABELS.length] = checked == TYPING_BASELINE_LABELS.length ? String.format(Locale.US, "Custom (%d WPM)…", clamped) : "Custom WPM (15–120)…";
        RamblerEnhancementsActivity.showTrackedDialog(ctx, new android.app.AlertDialog.Builder(ctx).setTitle("Typing speed baseline")
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    d.dismiss();
                    if (which == TYPING_BASELINE_LABELS.length) {
                        int min = RamblerEnhancementsSettings.MIN_TYPING_BASELINE_WPM, max = RamblerEnhancementsSettings.MAX_TYPING_BASELINE_WPM;
                        RamblerUiFactory.showNumberInputDialog(ctx, "Custom typing speed (WPM)", String.format(Locale.US, "Typing speed (%d–%d WPM)", min, max),
                                clamped, true, min, max, "Enter between " + min + " and " + max + " WPM.", "Enter a valid number of WPM.", onSelect::accept);
                    } else if (which >= 0 && which < TYPING_BASELINE_PRESETS.length) onSelect.accept(TYPING_BASELINE_PRESETS[which]);
                }).setNegativeButton("Cancel", null));
    }

    private static LinearLayout build7DaySparkline(Context ctx, RamblerWaveformDialogs.Palette pal, RamblerDictationStats.StatsSnapshot stats, long nowMs, boolean compact) {
        long[] counts = stats.last7DaysWords(nowMs); String[] labels = RamblerDictationStats.last7DayLabels(nowMs);
        long max = 0L, total7 = 0L; for (long c : counts) { total7 += c; if (c > max) max = c; }
        LinearLayout box = RamblerUiFactory.col(ctx, 12, 9, 12, 9), top = RamblerUiFactory.rowCenter(ctx), barsRow = RamblerUiFactory.row(ctx);
        box.setBackground(RamblerUiFactory.subTileBackground(ctx, pal));
        top.addView(RamblerUiFactory.text(ctx, "7-day activity", 11f, pal.secondary, true), RamblerUiFactory.weight1());
        top.addView(RamblerUiFactory.text(ctx, RamblerDictationStats.formatCount(total7) + (total7 == 1L ? " word" : " words"), 11f, total7 > 0L ? pal.accent : pal.secondary, true));
        box.addView(top);
        int maxBarH = RamblerUiFactory.dp(ctx, compact ? 22 : 34), minBarH = RamblerUiFactory.dp(ctx, 3);
        int softAccent = Color.argb(Math.max(0, Math.min(255, Math.round(Color.alpha(pal.accent) * 0.52f))), Color.red(pal.accent), Color.green(pal.accent), Color.blue(pal.accent));
        barsRow.setGravity(Gravity.BOTTOM);
        for (int i = 0; i < counts.length; i++) {
            boolean today = (i == counts.length - 1);
            LinearLayout col = RamblerUiFactory.col(ctx), track = RamblerUiFactory.col(ctx);
            col.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL); track.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            View bar = new View(ctx);
            int barH = (max > 0L && counts[i] > 0L) ? Math.max(RamblerUiFactory.dp(ctx, 5), Math.min(maxBarH, Math.round((float) counts[i] / (float) max * maxBarH))) : minBarH;
            bar.setBackground(RamblerUiFactory.roundedBg(ctx, counts[i] > 0L ? (today ? pal.accent : softAccent) : pal.stroke, 4));
            track.addView(bar, new LinearLayout.LayoutParams(RamblerUiFactory.dp(ctx, compact ? 14 : 18), barH));
            col.addView(track, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, maxBarH));
            TextView lbl = RamblerUiFactory.text(ctx, labels[i], 10f, today ? pal.accent : pal.secondary, today); lbl.setGravity(Gravity.CENTER);
            col.addView(lbl, RamblerUiFactory.matchWrap(ctx, 3, 0)); barsRow.addView(col, RamblerUiFactory.weight1());
        }
        box.addView(barsRow, RamblerUiFactory.matchWrap(ctx, 6, 0));
        return box;
    }

    private static LinearLayout buildModeSplitView(Context ctx, RamblerWaveformDialogs.Palette pal, RamblerDictationStats.StatsSnapshot s, boolean compact) {
        LinearLayout box = RamblerUiFactory.col(ctx, 12, 8, 12, 8), bar = RamblerUiFactory.row(ctx);
        box.setBackground(RamblerUiFactory.subTileBackground(ctx, pal));
        addModeSeg(ctx, bar, s.pureBnWords, COLOR_MODE_BANGLA); addModeSeg(ctx, bar, s.mixedWords, pal.accent); addModeSeg(ctx, bar, s.enWords, COLOR_MODE_ENGLISH);
        box.addView(bar, RamblerUiFactory.matchHeight(ctx, 6));
        int[] p = computeModeSplitPercentages(s.pureBnWords, s.mixedWords, s.enWords);
        String leg = compact ? ("বাংলা " + p[0] + "% · Mixed " + p[1] + "% · EN " + p[2] + "%")
                : ("Pure বাংলা " + RamblerDictationStats.formatCount(s.pureBnWords) + " (" + p[0] + "%) · Mixed "
                + RamblerDictationStats.formatCount(s.mixedWords) + " (" + p[1] + "%) · EN " + RamblerDictationStats.formatCount(s.enWords) + " (" + p[2] + "%)");
        box.addView(RamblerUiFactory.text(ctx, leg, 11f, pal.secondary, false), RamblerUiFactory.matchWrap(ctx, 5, 0));
        return box;
    }
    private static void addModeSeg(Context ctx, LinearLayout bar, long w, int col) {
        if (w <= 0L) return; View v = new View(ctx); v.setBackground(RamblerUiFactory.roundedBg(ctx, col, 3));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, (float) w);
        if (bar.getChildCount() > 0) lp.setMarginStart(RamblerUiFactory.dp(ctx, 2)); bar.addView(v, lp);
    }
    static int[] computeModeSplitPercentages(long pureBn, long mixed, long en) {
        long b = Math.max(0L, pureBn), m = Math.max(0L, mixed), e = Math.max(0L, en), tot = b + m + e;
        if (tot <= 0L) return new int[]{0, 0, 0};
        int bp = Math.max(0, Math.min(100, (int) Math.round(b * 100.0 / tot)));
        int mp = Math.min(Math.max(0, (int) Math.round(m * 100.0 / tot)), 100 - bp);
        return new int[]{bp, mp, Math.max(0, 100 - bp - mp)};
    }
    private static LinearLayout metricTile(Context ctx, RamblerWaveformDialogs.Palette pal, String l, String v) {
        LinearLayout t = RamblerUiFactory.col(ctx, 12, 9, 12, 9); t.setBackground(RamblerUiFactory.subTileBackground(ctx, pal));
        t.addView(RamblerUiFactory.text(ctx, v, 16f, pal.primary, true)); t.addView(RamblerUiFactory.text(ctx, l, 11f, pal.secondary, false), RamblerUiFactory.matchWrap(ctx, 2, 0)); return t;
    }
    private static TextView chip(Context ctx, RamblerWaveformDialogs.Palette pal, String l, boolean en, Runnable onClick) {
        return RamblerUiFactory.setMinTouch(RamblerUiFactory.actionChip(ctx, pal, l, pal.surfaceAlt, en ? pal.accent : pal.secondary, pal.stroke, 12, 10, 9, en, onClick), ctx, true);
    }
}
