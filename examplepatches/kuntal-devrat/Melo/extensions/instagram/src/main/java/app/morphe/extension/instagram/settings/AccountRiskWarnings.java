/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.settings;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.preference.Preference;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import app.morphe.extension.instagram.constants.Constants;

import static app.morphe.extension.instagram.utils.IgStr.str;

/**
 * Registry and formatting helpers for settings that alter outbound server signals,
 * telemetry receipts, or payloads visible to Instagram/Meta and may risk account flags or bans.
 */
public final class AccountRiskWarnings {
    /** Extra storing the underlying preference key for search result rows. */
    public static final String EXTRA_RISK_KEY = "piko_account_risk_key";

    static final String WARNING_STRING_KEY = "piko_account_risk_warning_line";
    static final int LIGHT_WARNING_COLOR = 0xFFD93025;
    static final int DARK_WARNING_COLOR = 0xFFFF5449;

    private static final Set<String> RISKY_KEYS;

    static {
        Set<String> keys = new HashSet<>();
        // Ghost mode switches suppress read, watch, live, typing, or screenshot receipts.
        keys.add(Settings.TURN_ON_ALL_GHOST_MODES.key);
        keys.add(Settings.VIEW_STORIES_ANONYMOUSLY.key);
        keys.add(Settings.PAUSE_REELS_WATCH_HISTORY.key);
        keys.add(Settings.VIEW_LIVE_ANONYMOUSLY.key);
        keys.add(Settings.DISABLE_TYPING_STATUS.key);
        keys.add(Settings.DISABLE_SCREENSHOT_DETECTION.key);
        keys.add(Settings.VIEW_DM_ANONYMOUSLY.key);
        keys.add(Settings.MARK_AS_READ_AFTER_REPLY.key);

        // Non-standard server payloads, suppressed ephemeral receipts, and automated requests.
        keys.add(Settings.UNLIMITED_REPLAYS.key);
        keys.add(Settings.ENABLE_NOTES_CUSTOM_TEXT_COLOR.key);
        keys.add(Settings.INSTANTS_ALLOW_LONG_VIDEOS.key);
        keys.add(Settings.IMPROVE_IMAGE_VIEWING.key);
        keys.add(Settings.FIND_REEL_ORIGIN.key);

        // Internal MetaConfig / developer overrides.
        keys.add(Settings.DEVELOPER_OPTIONS.key);
        keys.add(Settings.DIRECTLY_OPEN_METACONFIG.key);
        keys.add(Settings.LOCAL_PLUS.key);
        keys.add(Constants.PIKO_FRAGMENT_REC_FLAGS);
        RISKY_KEYS = Collections.unmodifiableSet(keys);
    }

    private AccountRiskWarnings() {
    }

    /** Returns true if the given preference key carries account ban/flag risk. */
    public static boolean isRiskyKey(String key) {
        return key != null && RISKY_KEYS.contains(key);
    }

    /** Returns true if the preference (or its backing search key) carries account ban/flag risk. */
    public static boolean isRisky(Preference preference) {
        if (preference == null) {
            return false;
        }
        if (isRiskyKey(preference.getKey())) {
            return true;
        }
        Bundle extras = preference.peekExtras();
        return extras != null && isRiskyKey(extras.getString(EXTRA_RISK_KEY));
    }

    /** Tags a search result preference with its target setting key when that setting is risky. */
    public static void markRiskKeyIfRisky(Preference preference, String targetKey) {
        if (preference != null && isRiskyKey(targetKey)) {
            preference.getExtras().putString(EXTRA_RISK_KEY, targetKey);
        }
    }

    /** Resolves the red warning color for the current theme and enabled state. */
    public static int warningColor(boolean darkMode, boolean enabled) {
        int baseColor = darkMode ? DARK_WARNING_COLOR : LIGHT_WARNING_COLOR;
        if (enabled) {
            return baseColor;
        }
        int halfAlpha = Color.alpha(baseColor) / 2;
        return (baseColor & 0x00FFFFFF) | (halfAlpha << 24);
    }

    /** Returns the localized red warning line shown at the bottom of risky descriptions. */
    public static String warningText() {
        return str(WARNING_STRING_KEY);
    }

    /**
     * Appends the red warning line at the bottom of a preference summary when {@code risky} is true.
     * Avoids duplicating the warning line if {@link WarningSpan} is already present.
     */
    public static CharSequence formatSummary(
            CharSequence originalSummary,
            boolean risky,
            int warningColor
    ) {
        if (!risky) {
            return originalSummary;
        }

        CharSequence base = stripExistingWarning(originalSummary);
        SpannableStringBuilder builder = new SpannableStringBuilder();
        if (!TextUtils.isEmpty(base)) {
            builder.append(base).append('\n');
        }
        int start = builder.length();
        builder.append(warningText());
        builder.setSpan(
                new WarningSpan(warningColor),
                start,
                builder.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        return builder;
    }

    private static CharSequence stripExistingWarning(CharSequence text) {
        if (!(text instanceof Spanned)) {
            return text;
        }
        Spanned spanned = (Spanned) text;
        WarningSpan[] spans = spanned.getSpans(0, spanned.length(), WarningSpan.class);
        if (spans == null || spans.length == 0) {
            return text;
        }
        int start = spanned.getSpanStart(spans[0]);
        if (start <= 0) {
            return "";
        }
        int end = text.charAt(start - 1) == '\n' ? start - 1 : start;
        return spanned.subSequence(0, end);
    }

    /** Span marking the red warning line appended to a risky setting's description. */
    public static final class WarningSpan extends ForegroundColorSpan {
        public WarningSpan(int color) {
            super(color);
        }
    }

    /** Anti-aliased circular red exclamation badge rendered beside risky preference titles. */
    public static final class WarningBadgeDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int sizePx;

        public WarningBadgeDrawable(int color, int sizePx) {
            this.sizePx = sizePx;
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        public int color() {
            return paint.getColor();
        }

        @Override
        public int getIntrinsicWidth() {
            return sizePx;
        }

        @Override
        public int getIntrinsicHeight() {
            return sizePx;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float unit = Math.min(bounds.width(), bounds.height()) / 24f;
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2f * unit);
            canvas.drawCircle(cx, cy, 9f * unit, paint);
            canvas.drawLine(cx, cy - 4.2f * unit, cx, cy + 0.6f * unit, paint);

            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cx, cy + 4.2f * unit, 1.25f * unit, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
