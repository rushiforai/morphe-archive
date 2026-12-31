/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.widget.RemoteViews;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

public final class LocketWidgetTimestamp {
    private static final AtomicBoolean DRAW_WARNED = new AtomicBoolean();

    private LocketWidgetTimestamp() {}

    /** Draws onto the widget's own output bitmap before it is handed to RemoteViews. */
    public static String draw(Context context, Bitmap bitmap, Long timestampMs) {
        if (bitmap == null || timestampMs == null) {
            return null;
        }
        try {
            Locale locale = context.getResources().getConfiguration().getLocales().get(0);
            String text = format(timestampMs, System.currentTimeMillis(), locale, ZoneId.systemDefault());
            if (text == null) {
                return null;
            }

            float width = bitmap.getWidth();
            float shortSide = Math.min(width, bitmap.getHeight());
            // Keep the pill inside the widget's rounded top-left corner.
            float inset = shortSide * 0.07f;
            float density = context.getResources().getDisplayMetrics().density;
            float textSize = Math.min(shortSide * 0.105f, 16f * density);
            float horizontalPadding = textSize * 0.65f;
            float verticalPadding = textSize * 0.24f;
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextAlign(Paint.Align.LEFT);
            paint.setTextSize(textSize);
            float maxTextWidth = width - 2f * (inset + horizontalPadding);
            float measuredWidth = paint.measureText(text);
            if (measuredWidth > maxTextWidth) {
                paint.setTextSize(textSize * maxTextWidth / measuredWidth);
                measuredWidth = maxTextWidth;
            }
            float pillWidth = measuredWidth + 2f * horizontalPadding;
            float pillHeight = paint.descent() - paint.ascent() + 2f * verticalPadding;
            float radius = pillHeight / 2f;
            Canvas canvas = new Canvas(bitmap);
            paint.setColor(0xBF101014);
            canvas.drawRoundRect(inset, inset, inset + pillWidth, inset + pillHeight, radius, radius, paint);
            paint.setColor(Color.WHITE);
            canvas.drawText(text, inset + horizontalPadding, inset + verticalPadding - paint.ascent(), paint);
            return text;
        } catch (RuntimeException error) {
            if (DRAW_WARNED.compareAndSet(false, true)) {
                LocketLogger.w("LocketWidgetTimestamp", "Failed to draw widget timestamp", error);
            }
            return null;
        }
    }

    public static void setContentDescription(RemoteViews views, int id, CharSequence description, String timestamp) {
        views.setContentDescription(id, withTimestamp(description, timestamp));
    }

    static CharSequence withTimestamp(CharSequence description, String timestamp) {
        if (timestamp == null) {
            return description;
        }
        return description == null || description.length() == 0 ? timestamp : description + ". " + timestamp;
    }

    static String format(Long timestampMs, long nowMs, Locale locale, ZoneId zone) {
        if (timestampMs == null || timestampMs <= 0 || LocketSettings.isPaused()
                || !LocketSettings.CUSTOM_WIDGET.isApplied()) {
            return null;
        }
        if (LocketSettings.WIDGET_EXACT_TIMESTAMP.get()) {
            return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                    .withLocale(locale).withZone(zone).format(Instant.ofEpochMilli(timestampMs));
        }

        long minutes = Math.max(0L, nowMs - timestampMs) / 60_000L;
        String language = LocketSettings.resolveEffectiveLanguage();
        if (minutes < 1) {
            return LocketStrings.tForLanguage(language, "locket.just_now");
        }
        if (minutes < 60) {
            return LocketStrings.tForLanguage(language, "locket.d_m_ago", minutes);
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return LocketStrings.tForLanguage(language, "locket.d_h_ago", hours);
        }
        return LocketStrings.tForLanguage(language, "locket.d_d_ago", hours / 24);
    }
}
