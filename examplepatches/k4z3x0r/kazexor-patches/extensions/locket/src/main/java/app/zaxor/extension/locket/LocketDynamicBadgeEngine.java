/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketDynamicBadgeEngine.java
// Java / Android API 26+ / Live Dynamic Photo Badges (Battery %, Anniversary Counter & Mini Music Pill)

package app.zaxor.extension.locket;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.BatteryManager;
import android.text.TextPaint;
import android.text.TextUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Renders crisp iOS-style frosted glass badges directly onto outgoing Locket snapshots (so both
 * iOS and Android recipients see them natively without server-side feature flags):
 * <ul>
 *   <li>Live phone battery percentage ({@code 🔋 84%} or low-battery red {@code 🪫 12%})</li>
 *   <li>Love / Anniversary / Countdown day counter ({@code ❤️ D+365 bên nhau})</li>
 *   <li>Mini Now-Playing glass music pill ({@code 🎵 Song — Artist})</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketDynamicBadgeEngine {

    public static final String PREF_LOVE_START_DATE = "lp_badge_love_start_date";
    public static final String PREF_LOVE_LABEL = "lp_badge_love_label";

    public static final String POS_TOP_RIGHT = "top_right";
    public static final String POS_TOP_LEFT = "top_left";
    public static final String POS_BOTTOM_LEFT = "bottom_left";
    public static final String POS_BOTTOM_RIGHT = "bottom_right";

    public static final String DEFAULT_LOVE_DATE = "2025-01-01";
    public static final String DEFAULT_LOVE_LABEL = "bên nhau";

    public static final class BadgeSpec {
        public final String text;
        public final int accentColor;

        public BadgeSpec(String text, int accentColor) {
            this.text = text;
            this.accentColor = accentColor;
        }
    }

    private LocketDynamicBadgeEngine() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.LIVE_DYNAMIC_BADGES)
                && LocketPatchesSettings.isActive(LocketPatchFeature.LIVE_DYNAMIC_BADGES);
    }

    public static boolean isAnyBadgeEnabled() {
        if (!isFeatureActive()) {
            return false;
        }
        return LocketPatchesSettings.getOptionBoolean(LocketPatchOption.BADGE_SHOW_BATTERY)
                || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.BADGE_SHOW_LOVE_DAYS)
                || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.BADGE_SHOW_MINI_MUSIC);
    }

    public static String getLoveStartDate() {
        String s = LocketPatchesSettings.getExtraString(PREF_LOVE_START_DATE, DEFAULT_LOVE_DATE);
        return isValidIsoDate(s) ? s.trim() : DEFAULT_LOVE_DATE;
    }

    public static String getLoveLabel() {
        String s = LocketPatchesSettings.getExtraString(PREF_LOVE_LABEL, DEFAULT_LOVE_LABEL);
        return s == null || s.trim().isEmpty() ? DEFAULT_LOVE_LABEL : s.trim();
    }

    public static void saveLoveCounter(Context context, String isoDate, String label) {
        if (isValidIsoDate(isoDate)) {
            LocketPatchesSettings.setExtraString(context, PREF_LOVE_START_DATE, isoDate.trim());
        }
        String cleanLabel = label == null ? "" : label.trim();
        if (cleanLabel.length() > 28) {
            cleanLabel = cleanLabel.substring(0, 28).trim();
        }
        LocketPatchesSettings.setExtraString(context, PREF_LOVE_LABEL, cleanLabel);
    }

    /** Reads current device battery percentage ({@code 0..100}) and charging state without extra permissions. */
    public static int[] readBatteryStatus(Context context) {
        int pct = -1;
        int charging = 0;
        if (context != null) {
            try {
                Intent intent = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if (intent != null) {
                    int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                    int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                    if (level >= 0 && scale > 0) {
                        pct = Math.max(0, Math.min(100, Math.round(level * 100f / scale)));
                    }
                    int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                    if (status == BatteryManager.BATTERY_STATUS_CHARGING
                            || status == BatteryManager.BATTERY_STATUS_FULL) {
                        charging = 1;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return new int[]{pct, charging};
    }

    /** Applies enabled Live Dynamic Badges directly onto a fresh mutable copy of {@code source}. */
    public static Bitmap applyDynamicBadgesIfEnabled(Bitmap source) {
        return applyDynamicBadgesIfEnabled(source, 0.072f, 0.068f);
    }

    /**
     * Applies enabled Live Dynamic Badges with customizable top/side safe insets (e.g. shifted below
     * Leica archival header bar or inside 35mm film sprocket rails).
     */
    public static Bitmap applyDynamicBadgesIfEnabled(Bitmap source, float topInsetFrac, float sideInsetFrac) {
        if (source == null || source.isRecycled() || !isAnyBadgeEnabled()) {
            return source;
        }
        Context ctx = LocketPatchesSettings.getAppContext();
        List<BadgeSpec> badges = collectActiveBadges(ctx);
        if (badges.isEmpty()) {
            return source;
        }
        String pos = normalizePosition(LocketPatchesSettings.getOptionString(LocketPatchOption.BADGE_POSITION));
        return renderBadgesOnBitmap(source, badges, pos, topInsetFrac, sideInsetFrac);
    }

    public static List<BadgeSpec> collectActiveBadges(Context context) {
        List<BadgeSpec> out = new ArrayList<>(3);
        int accent = LocketAccentColorEngine.getActiveAccentArgb();
        if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.BADGE_SHOW_BATTERY)) {
            int[] bat = readBatteryStatus(context);
            int pct = bat[0] >= 0 ? bat[0] : 85;
            boolean charging = bat[1] == 1;
            int batColor = pct <= 20 ? 0xFFFF453A : (charging ? 0xFF4ADE80 : accent);
            out.add(new BadgeSpec(formatBatteryBadge(pct, charging), batColor));
        }
        if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.BADGE_SHOW_LOVE_DAYS)) {
            long days = computeDaysDeltaFromIso(getLoveStartDate(), System.currentTimeMillis());
            out.add(new BadgeSpec(formatLoveCounterBadge(days, getLoveLabel()), 0xFFFF4D8D));
        }
        if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.BADGE_SHOW_MINI_MUSIC)) {
            String title = null;
            String artist = null;
            if (!LocketMusicSpoofer.isCustomOverrideEnabled()) {
                LocketLiveMusicReader.LiveTrack live = LocketLiveMusicReader.peekVerifiedMediaSessionTrack(context);
                if (live != null) {
                    title = live.title;
                    artist = live.artist;
                } else if (LocketNowPlayingSync.isBadgeSyncEnabled()) {
                    LocketNowPlayingSync.LiveTrack syncLive = LocketNowPlayingSync.getActiveLiveTrack();
                    if (syncLive != null && syncLive.isValid()) {
                        title = syncLive.title;
                        artist = syncLive.artist;
                    }
                }
            }
            if (title == null || title.isEmpty()) {
                title = LocketMusicSpoofer.getTitle();
                artist = LocketMusicSpoofer.getArtist();
            }
            String combined = "\uD83C\uDFB5 " + title + " \u2022 " + artist;
            if (combined.length() > 34) {
                int cut = 33;
                if (Character.isHighSurrogate(combined.charAt(cut - 1))) {
                    cut--;
                }
                combined = combined.substring(0, cut) + "\u2026";
            }
            out.add(new BadgeSpec(combined, 0xFF1DB954));
        }
        return out;
    }

    public static Bitmap renderBadgesOnBitmap(Bitmap src, List<BadgeSpec> badges, String position) {
        return renderBadgesOnBitmap(src, badges, position, 0.072f, 0.068f);
    }

    /**
     * Always copies {@code src} into a fresh mutable {@link Bitmap} before painting so cached base
     * backdrops (e.g. {@link LocketDynamicBadgeDialog}) are never mutated or smeared across toggles,
     * and ellipsizes pill text to fit snugly inside {@code maxPillW}.
     */
    public static Bitmap renderBadgesOnBitmap(
            Bitmap src,
            List<BadgeSpec> badges,
            String position,
            float topInsetFrac,
            float sideInsetFrac
    ) {
        if (src == null || src.isRecycled() || badges == null || badges.isEmpty()) {
            return src;
        }
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        if (out == null) {
            return src;
        }
        int w = out.getWidth();
        int h = out.getHeight();
        float minDim = Math.min(w, h);
        Canvas c = new Canvas(out);

        String pos = normalizePosition(position);
        boolean right = POS_TOP_RIGHT.equals(pos) || POS_BOTTOM_RIGHT.equals(pos);
        boolean bottom = POS_BOTTOM_LEFT.equals(pos) || POS_BOTTOM_RIGHT.equals(pos);

        float marginX = minDim * Math.max(0.04f, Math.min(0.22f, sideInsetFrac));
        float marginTop = minDim * Math.max(0.05f, Math.min(0.28f, topInsetFrac));
        float marginBottom = minDim * 0.165f; // Clears Locket's bottom caption pill safely
        float textSize = Math.max(20f, minDim * 0.030f);
        float padH = textSize * 0.62f;
        float padV = textSize * 0.36f;
        float gap = textSize * 0.38f;

        TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(textSize);
        textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        textPaint.setColor(0xFFFFFFFF);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textH = fm.descent - fm.ascent;
        float pillH = textH + padV * 2f;
        float cornerR = pillH * 0.5f;

        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(0xB8101014);
        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(Math.max(1.5f, minDim * 0.0022f));

        float maxPillW = Math.max(pillH * 2f, w - marginX * 2f);
        maxPillW = Math.min(maxPillW, w * 0.76f);
        float maxTextW = Math.max(24f, maxPillW - padH * 2f);

        float curY = bottom ? (h - marginBottom - pillH) : marginTop;
        for (BadgeSpec badge : badges) {
            if (badge == null || badge.text == null || badge.text.isEmpty()) {
                continue;
            }
            CharSequence clipped = TextUtils.ellipsize(badge.text, textPaint, maxTextW, TextUtils.TruncateAt.END);
            String drawStr = clipped != null ? clipped.toString() : badge.text;
            float tw = textPaint.measureText(drawStr);
            float pillW = Math.min(maxPillW, tw + padH * 2f);
            float left = right ? (w - marginX - pillW) : marginX;
            RectF rect = new RectF(left, curY, left + pillW, curY + pillH);
            c.drawRoundRect(rect, cornerR, cornerR, bgPaint);
            strokePaint.setColor((badge.accentColor & 0x00FFFFFF) | 0xAA000000);
            c.drawRoundRect(rect, cornerR, cornerR, strokePaint);
            float baseline = rect.centerY() - (fm.ascent + fm.descent) * 0.5f;
            c.drawText(drawStr, left + padH, baseline, textPaint);
            curY = bottom ? (curY - pillH - gap) : (curY + pillH + gap);
        }
        return out;
    }

    // =========================================================================
    // Pure-JVM formatting & date helpers (unit-tested without Android runtime)
    // =========================================================================

    public static String normalizePosition(String raw) {
        if (POS_TOP_LEFT.equals(raw) || POS_BOTTOM_LEFT.equals(raw) || POS_BOTTOM_RIGHT.equals(raw)) {
            return raw;
        }
        return POS_TOP_RIGHT;
    }

    public static String formatBatteryBadge(int pct, boolean charging) {
        int clamped = Math.max(0, Math.min(100, pct));
        if (charging) {
            return "\u26A1 " + clamped + "%";
        }
        if (clamped <= 20) {
            return "\uD83E\uDEAB " + clamped + "%";
        }
        return "\uD83D\uDD0B " + clamped + "%";
    }

    public static boolean isValidIsoDate(String raw) {
        if (raw == null) {
            return false;
        }
        String t = raw.trim();
        if (!t.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            sdf.setLenient(false);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            return sdf.parse(t) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Computes signed day count since {@code yyyy-MM-dd}: positive = days passed, negative = countdown. */
    public static long computeDaysDeltaFromIso(String isoDate, long nowMs) {
        if (!isValidIsoDate(isoDate)) {
            return 1L;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            sdf.setLenient(false);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date parsed = sdf.parse(isoDate.trim());
            if (parsed == null) {
                return 1L;
            }
            long dayMs = 86_400_000L;
            long startDay = parsed.getTime() / dayMs;
            long today = nowMs / dayMs;
            return today - startDay;
        } catch (Throwable ignored) {
            return 1L;
        }
    }

    public static String formatLoveCounterBadge(long daysDelta, String label) {
        String cleanLabel = label == null ? "" : label.trim();
        String core;
        if (daysDelta >= 0) {
            core = "\u2764\uFE0F D+" + (daysDelta + 1L);
        } else {
            core = "\u23F3 D" + daysDelta;
        }
        return cleanLabel.isEmpty() ? core : (core + " " + cleanLabel);
    }
}
