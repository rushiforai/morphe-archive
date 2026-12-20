/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6649
 * Modified for bin0culars-patches.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.bin0culars.extension.reddit;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.bin0culars.extension.reddit.ThemeColorPreset.PreviewColors;
import app.bin0culars.extension.reddit.settings.BinocularsMods;

final class ThemeCardsView extends LinearLayout {

    private static final String TAG = "bin0culars";
    private static final int STOCK_LOGO_ORANGE = 0xFFFF4500;
    private static final int TITLE_ALPHA = Math.round(0.7f * 255);

    private static final class CardEntry {
        final ThemeColorPreset preset;
        final LinearLayout card;
        final ThumbnailView thumbnail;
        final TextView label;

        CardEntry(ThemeColorPreset preset, LinearLayout card, ThumbnailView thumbnail, TextView label) {
            this.preset = preset;
            this.card = card;
            this.thumbnail = thumbnail;
            this.label = label;
        }
    }

    private final int textColor;
    private final int secondaryColor;
    private final int dividerColor;
    private final List<CardEntry> cardEntries = new ArrayList<>();
    private boolean darkMode;

    ThemeCardsView(Context context, int textColor, int secondaryColor, int dividerColor,
                   boolean darkMode, View.AccessibilityDelegate checkableDelegate) {
        super(context);
        this.textColor = textColor;
        this.secondaryColor = secondaryColor;
        this.dividerColor = dividerColor;
        this.darkMode = darkMode;

        setOrientation(VERTICAL);
        setPadding(0, dp(context, 8), 0, dp(context, 4));

        try {
            LinearLayout header = new LinearLayout(context);
            header.setOrientation(HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPaddingRelative(dp(context, 16), 0, dp(context, 16), dp(context, 8));

            TextView title = new TextView(context);
            title.setText(BinocularsMods.getString(context, "bin0culars_theme_cards_title"));
            title.setTextSize(13);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            title.setTextColor(textColor);
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            titleParams.setMarginEnd(dp(context, 8));
            header.addView(title, titleParams);

            TextView hint = new TextView(context);
            hint.setText(BinocularsMods.getString(context, "bin0culars_theme_cards_hint"));
            hint.setTextSize(12);
            hint.setTextColor(secondaryColor);
            hint.setGravity(Gravity.END);
            hint.setSingleLine(true);
            hint.setEllipsize(TextUtils.TruncateAt.END);
            header.addView(hint, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            addView(header, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            HorizontalScrollView scrollView = new HorizontalScrollView(context);
            scrollView.setHorizontalScrollBarEnabled(false);
            scrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);

            LinearLayout row = new LinearLayout(context);
            row.setOrientation(HORIZONTAL);
            row.setPaddingRelative(dp(context, 16), dp(context, 4), dp(context, 16), dp(context, 4));
            row.setClipToPadding(false);

            int cardWidth = dp(context, 84);
            int thumbHeight = dp(context, 108);
            int cardGap = dp(context, 8);
            String cdFormat = BinocularsMods.getString(context, "bin0culars_theme_card_theme");

            for (ThemeColorPreset preset : ThemeColorPreset.values()) {
                if (!preset.isAvailable()) {
                    continue;
                }
                LinearLayout card = new LinearLayout(context);
                card.setOrientation(VERTICAL);
                card.setGravity(Gravity.CENTER_HORIZONTAL);
                card.setClickable(true);
                card.setFocusable(true);
                String name = preset.getName(context);
                card.setContentDescription(cdFormat.isEmpty() ? name : String.format(cdFormat, name));
                card.setAccessibilityDelegate(checkableDelegate);
                card.setOnClickListener(v -> onCardClick(preset));

                ThumbnailView thumbnail = new ThumbnailView(context);
                card.addView(thumbnail, new LinearLayout.LayoutParams(cardWidth, thumbHeight));

                TextView label = new TextView(context);
                label.setText(name);
                label.setTextSize(12);
                label.setGravity(Gravity.CENTER);
                label.setSingleLine(true);
                label.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                labelParams.topMargin = dp(context, 4);
                card.addView(label, labelParams);

                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        cardWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (!cardEntries.isEmpty()) {
                    cardParams.setMarginStart(cardGap);
                }
                row.addView(card, cardParams);
                cardEntries.add(new CardEntry(preset, card, thumbnail, label));
            }

            scrollView.addView(row, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            addView(scrollView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            refresh();
        } catch (Exception ex) {
            Log.e(TAG, "ThemeCardsView build failure", ex);
        }
    }

    void setDarkMode(boolean dark) {
        if (this.darkMode == dark) {
            return;
        }
        this.darkMode = dark;
        refresh();
    }

    void refresh() {
        try {
            Typeface medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
            for (CardEntry entry : cardEntries) {
                boolean selected = entry.preset.matches();
                entry.card.setSelected(selected);
                entry.thumbnail.setState(
                        entry.preset.getPreviewColors(darkMode),
                        selected,
                        textColor,
                        dividerColor);
                entry.label.setTextColor(selected ? textColor : secondaryColor);
                entry.label.setTypeface(selected ? medium : Typeface.DEFAULT);
            }
        } catch (Exception ex) {
            Log.e(TAG, "ThemeCardsView refresh failure", ex);
        }
    }

    private void onCardClick(ThemeColorPreset preset) {
        try {
            if (!preset.matches()) {
                preset.apply();
                BinocularsMods.notifyChanged(ThemePatch.KEY_DARK);
            }
            refresh();
        } catch (Exception ex) {
            Log.e(TAG, "onCardClick failure", ex);
        }
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()));
    }

    private static final class ThumbnailView extends View {
        private static final float OUTER_CORNER_DP = 14f;
        private static final float SHEET_CORNER_DP = 16f;
        private static final float BAND_HEIGHT_DP = 26f;
        private static final float SELECTED_BORDER_DP = 3f;
        private static final float DEFAULT_BORDER_DP = 1f;

        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final Path clipPath = new Path();
        private final Path sheetPath = new Path();
        private final float[] sheetRadii = new float[8];

        private final RectF cardRect = new RectF();
        private final RectF logoDotRect = new RectF();
        private final RectF headerPillRect = new RectF();
        private final RectF sheetRect = new RectF();
        private final RectF titleBarRect = new RectF();
        private final RectF boxRect = new RectF();
        private final RectF upvotePillRect = new RectF();
        private final RectF outlinePillRect = new RectF();
        private final RectF borderRect = new RectF();

        private final float density;
        private final float outerCorner;
        private final float sheetCorner;
        private final float selectedStrokeWidth;
        private final float defaultStrokeWidth;
        private final float pillStrokeWidth;
        private final float boxRadius;

        private PreviewColors colors;
        private boolean selected;
        private int selectedBorderColor;
        private int defaultBorderColor;

        ThumbnailView(Context context) {
            super(context);
            density = context.getResources().getDisplayMetrics().density;
            outerCorner = OUTER_CORNER_DP * density;
            sheetCorner = SHEET_CORNER_DP * density;
            selectedStrokeWidth = SELECTED_BORDER_DP * density;
            defaultStrokeWidth = DEFAULT_BORDER_DP * density;
            pillStrokeWidth = density;
            boxRadius = 8f * density;
            strokePaint.setStyle(Paint.Style.STROKE);
        }

        void setState(PreviewColors colors, boolean selected,
                      int selectedBorderColor, int defaultBorderColor) {
            this.colors = colors;
            this.selected = selected;
            this.selectedBorderColor = selectedBorderColor;
            this.defaultBorderColor = defaultBorderColor;
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w <= 0 || h <= 0) {
                return;
            }

            cardRect.set(0, 0, w, h);
            clipPath.rewind();
            clipPath.addRoundRect(cardRect, outerCorner, outerCorner, Path.Direction.CW);

            float bandH = BAND_HEIGHT_DP * density;
            float pad = 8f * density;
            float dotSize = 10f * density;
            float dotTop = (bandH - dotSize) / 2f;
            logoDotRect.set(pad, dotTop, pad + dotSize, dotTop + dotSize);

            float headerPillHeight = 12f * density;
            float headerPillTop = (bandH - headerPillHeight) / 2f;
            headerPillRect.set(logoDotRect.right + 5f * density, headerPillTop,
                    w - pad, headerPillTop + headerPillHeight);

            sheetRect.set(0, bandH, w, h);
            sheetRadii[0] = sheetCorner;
            sheetRadii[1] = sheetCorner;
            sheetRadii[2] = sheetCorner;
            sheetRadii[3] = sheetCorner;
            sheetPath.rewind();
            sheetPath.addRoundRect(sheetRect, sheetRadii, Path.Direction.CW);

            float titleTop = bandH + 9f * density;
            titleBarRect.set(pad, titleTop, w - 22f * density, titleTop + 6f * density);

            float boxTop = titleBarRect.bottom + 6f * density;
            float boxBottom = h - 24f * density;
            boxRect.set(pad, boxTop, w - pad, boxBottom);

            float pillTop = boxBottom + 6f * density;
            float pillBottom = pillTop + 11f * density;
            upvotePillRect.set(pad, pillTop, pad + 26f * density, pillBottom);
            outlinePillRect.set(upvotePillRect.right + 5f * density, pillTop,
                    upvotePillRect.right + 31f * density, pillBottom);

            if (getLayoutDirection() == LAYOUT_DIRECTION_RTL) {
                mirror(logoDotRect, w);
                mirror(headerPillRect, w);
                mirror(titleBarRect, w);
                mirror(boxRect, w);
                mirror(upvotePillRect, w);
                mirror(outlinePillRect, w);
            }
        }

        private static void mirror(RectF rect, float width) {
            rect.set(width - rect.right, rect.top, width - rect.left, rect.bottom);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            PreviewColors c = colors;
            if (c == null || getWidth() <= 0 || getHeight() <= 0) {
                return;
            }

            int saveCount = canvas.save();
            try {
                canvas.clipPath(clipPath);

                fillPaint.setColor(c.canvas);
                canvas.drawRect(cardRect, fillPaint);

                fillPaint.setColor(STOCK_LOGO_ORANGE);
                canvas.drawOval(logoDotRect, fillPaint);

                strokePaint.setStrokeWidth(pillStrokeWidth);
                strokePaint.setColor(c.outline);
                float headerRadius = headerPillRect.height() / 2f;
                canvas.drawRoundRect(headerPillRect, headerRadius, headerRadius, strokePaint);

                fillPaint.setColor(c.background);
                canvas.drawPath(sheetPath, fillPaint);

                fillPaint.setColor(ThemeColorMath.setAlphaComponent(c.foreground, TITLE_ALPHA));
                float titleRadius = titleBarRect.height() / 2f;
                canvas.drawRoundRect(titleBarRect, titleRadius, titleRadius, fillPaint);

                fillPaint.setColor(c.boxes);
                canvas.drawRoundRect(boxRect, boxRadius, boxRadius, fillPaint);

                fillPaint.setColor(c.upvote);
                float actionRadius = upvotePillRect.height() / 2f;
                canvas.drawRoundRect(upvotePillRect, actionRadius, actionRadius, fillPaint);

                strokePaint.setColor(c.outline);
                canvas.drawRoundRect(outlinePillRect, actionRadius, actionRadius, strokePaint);
            } catch (Exception ex) {
                Log.e(TAG, "ThumbnailView onDraw failure", ex);
            } finally {
                canvas.restoreToCount(saveCount);
            }

            float strokeWidth = selected ? selectedStrokeWidth : defaultStrokeWidth;
            float inset = strokeWidth / 2f;
            borderRect.set(inset, inset, getWidth() - inset, getHeight() - inset);
            float borderRadius = Math.max(0f, outerCorner - inset);
            strokePaint.setStrokeWidth(strokeWidth);
            strokePaint.setColor(selected ? selectedBorderColor : defaultBorderColor);
            canvas.drawRoundRect(borderRect, borderRadius, borderRadius, strokePaint);
        }
    }
}
