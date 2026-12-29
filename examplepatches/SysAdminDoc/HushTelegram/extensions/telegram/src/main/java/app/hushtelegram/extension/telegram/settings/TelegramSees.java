/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026. HushGram's settings look
 * (https://github.com/SysAdminDoc/HushGram), by way of HushThreads.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushThreads (Threads), 2026.
 *
 */
package app.hushtelegram.extension.telegram.settings;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.preference.Preference;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.ReplacementSpan;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.settings.BooleanSetting;

/**
 * The switches that change what the app tells Telegram's servers, so Telegram can see when they're
 * on. Each ends in one short red line led by a red ! drawn inline (the 2026-12-28 redesign, in place
 * of a ! where its icon was), on its page, in the long list and in search. Nobody has reported a
 * Telegram account banned for these patches (checked 2026-12-12), so the line says only that
 * Telegram can see it.
 *
 * <p>A new switch belongs here when its hook stops, holds back, fakes or adds something about you
 * that Telegram's servers are sent. One that changes only what this phone shows doesn't, and neither
 * does one that leaves out content nobody asked for, like ads, popular apps or public search results.
 */
final class TelegramSees {
    /** The keys of the marked switches. */
    static final Set<String> KEYS = keys(
            // Holds back the usage reports and call logs Telegram would upload.
            Settings.DISABLE_ANALYTICS,
            Settings.DISABLE_CALL_DEBUG,
            // Read receipts, story views, typing and online status Telegram's servers never get.
            Settings.GHOST_MODE,
            Settings.GHOST_READS,
            Settings.GHOST_STORIES,
            Settings.GHOST_TYPING,
            Settings.GHOST_ONLINE,
            Settings.GHOST_CHATS,
            // A held receipt let out by a reply, and typing nobody is doing.
            Settings.GHOST_READ_AFTER_SEND,
            Settings.FAKE_TYPING,
            // Accounts that send nothing that writes, or nothing at all while still connected.
            Settings.RECEIVE_ONLY,
            Settings.POWER_OFF_ACCOUNTS,
            // The word that view-once and timed media was opened.
            Settings.KEEP_TIMED_MEDIA,
            // The screenshot notice a secret chat would send.
            Settings.SUPPRESS_SCREENSHOT_NOTIFICATION,
            // The integrity answer sent at sign-in.
            Settings.BYPASS_INTEGRITY_CHECK,
            // Draft link previews the app no longer asks the servers for.
            Settings.DISABLE_DRAFT_PREVIEWS,
            // Unsent drafts and typed searches that stay on the phone.
            Settings.LOCAL_DRAFTS,
            Settings.LOCAL_SEARCH,
            // A sign-up that asks for no notice to contacts, and a push address that isn't Firebase's.
            Settings.QUIET_SIGN_UP,
            Settings.UNIFIED_PUSH,
            // Chats and channels the servers marked restricted, asked for anyway.
            Settings.OPEN_RESTRICTED_CHATS,
            Settings.BYPASS_CHANNEL_RESTRICTIONS);

    private TelegramSees() {
    }

    private static Set<String> keys(BooleanSetting... settings) {
        Set<String> keys = new HashSet<>();
        for (BooleanSetting setting : settings) keys.add(setting.key);
        return Collections.unmodifiableSet(keys);
    }

    /** Whether [row] is one of the marked switches. */
    static boolean marked(@Nullable Preference row) {
        return row != null && row.hasKey() && KEYS.contains(row.getKey());
    }

    /** The red line's words. */
    static String line() {
        return L10n.t("Telegram can see this.");
    }

    /**
     * Gives a bound [view] of a marked [row] its red line, led by a red !: under the description (or,
     * greyed out, the line saying why), or alone when [lineOnly] (the description sits behind the
     * row's ?) or a greyed-out row above in its card already says why.
     */
    static void paint(View view, Preference row, ScreenColors colors, boolean lineOnly) {
        if (!marked(row)) return;
        TextView summary = view.findViewById(android.R.id.summary);
        if (summary == null) return;
        boolean saidAbove = !row.isEnabled() && ScreenColors.sameReasonAsAbove(row);
        summary.setText(withLine(lineOnly || saidAbove ? null : ScreenColors.restingLine(row), colors.danger));
        summary.setVisibility(View.VISIBLE);
    }

    /** [description] with the red line after it, or the line alone, led by the red !. */
    static CharSequence withLine(@Nullable CharSequence description, int red) {
        SpannableStringBuilder text = new SpannableStringBuilder();
        if (!TextUtils.isEmpty(description)) text.append(description).append('\n');
        int start = text.length();
        text.append(BANG).append(' ').append(line());
        text.setSpan(new Line(red), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new BangSpan(red), start, start + BANG.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    /** The character the red ! is drawn over, so the text still reads right copied or spoken. */
    static final String BANG = "!";

    /** The red line's color, a type of its own so the line can be found again. */
    static final class Line extends ForegroundColorSpan {
        Line(int color) {
            super(color);
        }
    }

    /** The red ! in its ring, as tall as the letters beside it, over {@link #BANG}. */
    static final class BangSpan extends ReplacementSpan {
        final int color;

        BangSpan(int color) {
            this.color = color;
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, @Nullable Paint.FontMetricsInt metrics) {
            return Math.round(paint.getTextSize());
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom,
                         Paint paint) {
            int size = Math.round(paint.getTextSize());
            int middle = Math.round(y + (paint.ascent() + paint.descent()) / 2);
            Bang bang = new Bang(color, 1);
            bang.setBounds(Math.round(x), middle - size / 2, Math.round(x) + size, middle - size / 2 + size);
            bang.draw(canvas);
        }
    }

    /** A red ring with an ! in it, drawn on a 24 grid so it sits where a row's icon does. */
    static final class Bang extends Drawable {
        final int color;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size;

        Bang(int color, float density) {
            this.color = color;
            paint.setColor(color);
            size = Math.round(24 * density);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float unit = Math.min(bounds.width(), bounds.height()) / 24f;
            float x = bounds.exactCenterX();
            float y = bounds.exactCenterY();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * unit);
            canvas.drawCircle(x, y, 9 * unit, paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(x - unit, y - 5.5f * unit, x + unit, y + 1.5f * unit, unit, unit, paint);
            canvas.drawCircle(x, y + 4.5f * unit, 1.25f * unit, paint);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
