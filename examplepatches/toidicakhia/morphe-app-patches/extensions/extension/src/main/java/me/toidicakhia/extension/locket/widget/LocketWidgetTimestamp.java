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
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.SizeF;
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
    public static String draw(Context context, Bitmap bitmap, Long timestampMs, Typeface typeface,
                              SizeF widgetSize, RectF count, RectF streak) {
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
            float inset = shortSide * 0.07f;
            // Native badge bounds are in the renderer's logical canvas, before its bitmap scale.
            float side = Math.max(110f, Math.min(600f, Math.min(widgetSize.getWidth(), widgetSize.getHeight())));
            float bitmapScale = shortSide / side;
            float clearance = shortSide * 0.02f;
            float minLeft = streak == null ? inset : Math.max(inset, streak.right * bitmapScale + clearance);
            float maxRight = count == null ? width - inset : Math.min(width - inset, count.left * bitmapScale - clearance);
            float availableWidth = maxRight - minLeft;
            if (availableWidth <= 0f) {
                return text; // No room to paint, but keep the timestamp in the accessibility label.
            }
            float scale = bitmapScale * Math.max(0.7f, Math.min(1f, side / 188f));
            float textSize = 13f * context.getResources().getConfiguration().fontScale * scale;
            float horizontalPadding = 6f * scale;
            float verticalPadding = 6.5f * scale;
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setTypeface(typeface);
            paint.setTextSize(textSize);
            float fit = fitScale(paint.measureText(text) + 2f * horizontalPadding, availableWidth);
            paint.setTextSize(textSize * fit);
            horizontalPadding *= fit;
            verticalPadding *= fit;
            Paint.FontMetrics metrics = paint.getFontMetrics();
            float pillWidth = Math.min(availableWidth, paint.measureText(text) + 2f * horizontalPadding);
            float left = pillLeft(width, pillWidth, minLeft, maxRight, streak != null);
            float pillHeight = metrics.bottom - metrics.top + 2f * verticalPadding;
            RectF badge = streak != null ? streak : count;
            float top = badge == null ? inset : Math.max(0f, badge.centerY() * bitmapScale - pillHeight / 2f);
            float radius = 17f * scale * fit;
            Canvas canvas = new Canvas(bitmap);
            paint.setColor(0x4D000000);
            canvas.drawRoundRect(left, top, left + pillWidth, top + pillHeight, radius, radius, paint);
            paint.setColor(Color.WHITE);
            canvas.drawText(text, left + horizontalPadding, top + verticalPadding - metrics.top, paint);
            return text;
        } catch (RuntimeException error) {
            if (DRAW_WARNED.compareAndSet(false, true)) {
                LocketLogger.w("LocketWidgetTimestamp", "Failed to draw widget timestamp", error);
            }
            return null;
        }
    }

    static float pillLeft(float width, float pillWidth, float minLeft, float maxRight, boolean streakVisible) {
        return streakVisible ? Math.max(minLeft, Math.min((width - pillWidth) / 2f, maxRight - pillWidth)) : minLeft;
    }

    static float fitScale(float pillWidth, float availableWidth) {
        return Math.min(1f, availableWidth / pillWidth);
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
                || !LocketSettings.CUSTOM_WIDGET.isApplied() || LocketSettings.WIDGET_HIDE_TIMESTAMP.get()) {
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
