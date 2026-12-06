package dev.jason.gboardpatches.extension.typingstats;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Samsung Keys Cafe-inspired Typing Statistics & Typo Analyze dashboard embedded in Settings:
 * - Today / 7-day toggle
 * - WPM, Words, Accuracy % hero cards
 * - Mini keyboard Typo vs Expected heatmap with top-pair directional arrow
 * - Top-3 typos breakdown and privacy notice
 */
public final class GboardTypingStatsDashboardView {
    private static final int COLOR_TYPO = 0xFFEF5350;
    private static final int COLOR_EXPECTED = 0xFF26A69A;
    private static final int COLOR_ACCENT = 0xFF42A5F5;

    private GboardTypingStatsDashboardView() {
    }

    public static View create(Context context) {
        boolean dark = (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int cardBg = dark ? 0xFF1E222A : 0xFFF3F5F9;
        int surfaceBg = dark ? 0xFF282D37 : 0xFFE6EAF2;
        int primaryText = dark ? 0xFFF2F4F8 : 0xFF181C24;
        int secondaryText = dark ? 0xFF9AA4B5 : 0xFF5C6678;

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(context, 12);
        root.setPadding(pad, dp(context, 8), pad, dp(context, 12));

        // 1. Today / 7-day segmented toggle
        LinearLayout rangeBar = new LinearLayout(context);
        rangeBar.setOrientation(LinearLayout.HORIZONTAL);
        rangeBar.setBackground(roundRect(surfaceBg, dp(context, 20)));
        int barPad = dp(context, 3);
        rangeBar.setPadding(barPad, barPad, barPad, barPad);

        TextView todayTab = makeTabButton(context,
                text(context, R.string.gboard_patches_typing_stats_range_today), primaryText);
        TextView weekTab = makeTabButton(context,
                text(context, R.string.gboard_patches_typing_stats_range_7days), secondaryText);
        rangeBar.addView(todayTab, new LinearLayout.LayoutParams(0, dp(context, 36), 1f));
        rangeBar.addView(weekTab, new LinearLayout.LayoutParams(0, dp(context, 36), 1f));
        root.addView(rangeBar, marginParams(context, 0, 0, 0, 12));

        // 2. Three Hero Metric Cards (WPM, Words, Accuracy %)
        LinearLayout metricsRow = new LinearLayout(context);
        metricsRow.setOrientation(LinearLayout.HORIZONTAL);
        MetricCard wpmCard = makeMetricCard(context,
                text(context, R.string.gboard_patches_typing_stats_wpm), cardBg, primaryText, secondaryText);
        MetricCard wordsCard = makeMetricCard(context,
                text(context, R.string.gboard_patches_typing_stats_words), cardBg, primaryText, secondaryText);
        MetricCard accCard = makeMetricCard(context,
                text(context, R.string.gboard_patches_typing_stats_accuracy), cardBg, primaryText, secondaryText);

        LinearLayout.LayoutParams cardLp1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cardLp1.setMarginEnd(dp(context, 6));
        LinearLayout.LayoutParams cardLp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cardLp2.setMarginStart(dp(context, 3));
        cardLp2.setMarginEnd(dp(context, 3));
        LinearLayout.LayoutParams cardLp3 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cardLp3.setMarginStart(dp(context, 6));

        metricsRow.addView(wpmCard.container, cardLp1);
        metricsRow.addView(wordsCard.container, cardLp2);
        metricsRow.addView(accCard.container, cardLp3);
        root.addView(metricsRow, marginParams(context, 0, 0, 0, 12));

        // 3. Mini Keyboard Typo Analyze Card
        LinearLayout mapCard = new LinearLayout(context);
        mapCard.setOrientation(LinearLayout.VERTICAL);
        mapCard.setBackground(roundRect(cardBg, dp(context, 16)));
        mapCard.setPadding(dp(context, 12), dp(context, 12), dp(context, 12), dp(context, 12));

        LinearLayout mapHeader = new LinearLayout(context);
        mapHeader.setOrientation(LinearLayout.HORIZONTAL);
        mapHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView mapTitle = new TextView(context);
        mapTitle.setText(text(context, R.string.gboard_patches_typing_stats_typo_map_title));
        mapTitle.setTextColor(primaryText);
        mapTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        mapTitle.setTypeface(Typeface.DEFAULT_BOLD);
        mapHeader.addView(mapTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView legend = new TextView(context);
        String typoLabel = text(context, R.string.gboard_patches_typing_stats_legend_typo);
        String expLabel = text(context, R.string.gboard_patches_typing_stats_legend_expected);
        SpannableStringBuilder sb = new SpannableStringBuilder();
        sb.append("●");
        sb.setSpan(new ForegroundColorSpan(COLOR_TYPO), 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.append(" ").append(typoLabel).append("   ");
        int dot2 = sb.length();
        sb.append("●");
        sb.setSpan(new ForegroundColorSpan(COLOR_EXPECTED), dot2, dot2 + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.append(" ").append(expLabel);
        legend.setText(sb);
        legend.setTextColor(secondaryText);
        legend.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        mapHeader.addView(legend);
        mapCard.addView(mapHeader, marginParams(context, 0, 0, 0, 10));

        MiniKeyboardHeatmapView heatmapView = new MiniKeyboardHeatmapView(context, dark);
        mapCard.addView(heatmapView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 138)));
        root.addView(mapCard, marginParams(context, 0, 0, 0, 12));

        // 4. Top-3 Typos Card
        LinearLayout topCard = new LinearLayout(context);
        topCard.setOrientation(LinearLayout.VERTICAL);
        topCard.setBackground(roundRect(cardBg, dp(context, 16)));
        topCard.setPadding(dp(context, 12), dp(context, 12), dp(context, 12), dp(context, 12));

        TextView topTitle = new TextView(context);
        topTitle.setText(text(context, R.string.gboard_patches_typing_stats_top_typos_title));
        topTitle.setTextColor(primaryText);
        topTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        topTitle.setTypeface(Typeface.DEFAULT_BOLD);
        topCard.addView(topTitle, marginParams(context, 0, 0, 0, 8));

        LinearLayout topList = new LinearLayout(context);
        topList.setOrientation(LinearLayout.VERTICAL);
        topCard.addView(topList);
        root.addView(topCard, marginParams(context, 0, 0, 0, 10));

        // 5. Privacy badge
        TextView privacy = new TextView(context);
        privacy.setText(text(context, R.string.gboard_patches_typing_stats_privacy_note));
        privacy.setTextColor(secondaryText);
        privacy.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        privacy.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(privacy, marginParams(context, 4, 2, 4, 2));

        final boolean[] showSevenDays = new boolean[] { false };
        Runnable bindData = () -> {
            boolean week = showSevenDays[0];
            todayTab.setBackground(week ? null : roundRect(cardBg, dp(context, 17)));
            todayTab.setTextColor(week ? secondaryText : primaryText);
            todayTab.setTypeface(week ? Typeface.DEFAULT : Typeface.DEFAULT_BOLD);

            weekTab.setBackground(week ? roundRect(cardBg, dp(context, 17)) : null);
            weekTab.setTextColor(week ? primaryText : secondaryText);
            weekTab.setTypeface(week ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);

            GboardTypingStatsSettings.Snapshot snap =
                    GboardTypingStatsSettings.readSnapshot(context, week);
            wpmCard.value.setText(String.valueOf(snap.wpm));
            wpmCard.value.setTextColor(COLOR_ACCENT);

            wordsCard.value.setText(String.valueOf(snap.words));
            wordsCard.value.setTextColor(primaryText);

            accCard.value.setText(snap.accuracyPercent + "%");
            accCard.value.setTextColor(snap.accuracyPercent >= 90
                    ? COLOR_EXPECTED
                    : (snap.accuracyPercent >= 75 ? 0xFFFFB74D : COLOR_TYPO));

            heatmapView.setSnapshot(snap);
            bindTopTypos(context, topList, snap.topTypos, dark, primaryText, secondaryText);
        };

        todayTab.setOnClickListener(v -> {
            showSevenDays[0] = false;
            bindData.run();
        });
        weekTab.setOnClickListener(v -> {
            showSevenDays[0] = true;
            bindData.run();
        });

        bindData.run();
        return root;
    }

    private static void bindTopTypos(
            Context context,
            LinearLayout container,
            List<GboardTypingStatsSettings.TypoPair> pairs,
            boolean dark,
            int primaryText,
            int secondaryText) {
        container.removeAllViews();
        if (pairs == null || pairs.isEmpty()) {
            TextView empty = new TextView(context);
            empty.setText(text(context, R.string.gboard_patches_typing_stats_empty));
            empty.setTextColor(secondaryText);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            container.addView(empty);
            return;
        }
        int limit = Math.min(3, pairs.size());
        int maxCount = Math.max(1, pairs.get(0).count);
        int barBg = dark ? 0xFF2B313D : 0xFFDCE2EC;
        for (int i = 0; i < limit; i++) {
            GboardTypingStatsSettings.TypoPair pair = pairs.get(i);
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);

            TextView rank = new TextView(context);
            rank.setText("#" + (i + 1));
            rank.setTextColor(secondaryText);
            rank.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            rank.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(rank, new LinearLayout.LayoutParams(dp(context, 26), LinearLayout.LayoutParams.WRAP_CONTENT));

            TextView typoBadge = makeKeyBadge(context,
                    String.valueOf(pair.typo).toUpperCase(Locale.ROOT), COLOR_TYPO);
            row.addView(typoBadge);

            TextView arrow = new TextView(context);
            arrow.setText("  ->  ");
            arrow.setTextColor(secondaryText);
            arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            row.addView(arrow);

            TextView expBadge = makeKeyBadge(context,
                    String.valueOf(pair.expected).toUpperCase(Locale.ROOT), COLOR_EXPECTED);
            row.addView(expBadge);

            View barWrap = new View(context) {
                private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final RectF r = new RectF();
                @Override
                protected void onDraw(Canvas canvas) {
                    float h = getHeight();
                    float w = getWidth();
                    float rad = h * 0.5f;
                    p.setColor(barBg);
                    r.set(0, 0, w, h);
                    canvas.drawRoundRect(r, rad, rad, p);
                    p.setColor(COLOR_TYPO);
                    r.set(0, 0, Math.max(h, w * (pair.count / (float) maxCount)), h);
                    canvas.drawRoundRect(r, rad, rad, p);
                }
            };
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(0, dp(context, 8), 1f);
            barLp.setMarginStart(dp(context, 12));
            barLp.setMarginEnd(dp(context, 10));
            row.addView(barWrap, barLp);

            TextView countView = new TextView(context);
            countView.setText(pair.count + "x");
            countView.setTextColor(primaryText);
            countView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            countView.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(countView);

            container.addView(row, marginParams(context, 0, i == 0 ? 0 : 8, 0, 0));
        }
    }

    private static TextView makeKeyBadge(Context context, String label, int bgColor) {
        TextView tv = new TextView(context);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(roundRect(bgColor, dp(context, 8)));
        int size = dp(context, 28);
        tv.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        return tv;
    }

    private static TextView makeTabButton(Context context, String label, int color) {
        TextView tv = new TextView(context);
        tv.setText(label);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    private static MetricCard makeMetricCard(
            Context context, String title, int bgColor, int primaryText, int secondaryText) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setBackground(roundRect(bgColor, dp(context, 14)));
        box.setPadding(dp(context, 8), dp(context, 12), dp(context, 8), dp(context, 12));

        TextView val = new TextView(context);
        val.setText("0");
        val.setTextColor(primaryText);
        val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        val.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(val);

        TextView lbl = new TextView(context);
        lbl.setText(title);
        lbl.setTextColor(secondaryText);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        box.addView(lbl, marginParams(context, 0, 3, 0, 0));
        return new MetricCard(box, val);
    }

    private static GradientDrawable roundRect(int color, int radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(color);
        gd.setCornerRadius(radiusPx);
        return gd;
    }

    private static LinearLayout.LayoutParams marginParams(
            Context context, int lDp, int tDp, int rDp, int bDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(context, lDp), dp(context, tDp), dp(context, rDp), dp(context, bDp));
        return lp;
    }

    private static int dp(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }

    private static final class MetricCard {
        final LinearLayout container;
        final TextView value;
        MetricCard(LinearLayout container, TextView value) {
            this.container = container;
            this.value = value;
        }
    }

    /** Custom Canvas mini keyboard highlighting Typo (red) vs Expected (teal) keys. */
    private static final class MiniKeyboardHeatmapView extends View {
        private static final String[] QWERTY = { "qwertyuiop", "asdfghjkl", "zxcvbnm" };
        private static final String[] CYRILLIC = { "йцукенгшщзх", "фывапролджэ", "ячсмитьбю" };

        private final boolean dark;
        private final Paint keyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path arrowPath = new Path();
        private GboardTypingStatsSettings.Snapshot snapshot = GboardTypingStatsSettings.Snapshot.empty();

        MiniKeyboardHeatmapView(Context context, boolean dark) {
            super(context);
            this.dark = dark;
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            arrowPaint.setStyle(Paint.Style.STROKE);
            arrowPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        void setSnapshot(GboardTypingStatsSettings.Snapshot snapshot) {
            this.snapshot = snapshot != null ? snapshot : GboardTypingStatsSettings.Snapshot.empty();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            String[] rows = selectRows(snapshot);
            float density = getResources().getDisplayMetrics().density;
            int maxCols = rows[0].length();
            float gap = 3.5f * density;
            float keyW = (w - gap * (maxCols + 1)) / maxCols;
            float keyH = (h - gap * 4) / 3f;
            float corner = 6f * density;
            textPaint.setTextSize(Math.min(keyH * 0.44f, 13f * density));

            int baseKeyBg = dark ? 0xFF2D3340 : 0xFFDCE2EE;
            int baseKeyText = dark ? 0xFFD6DCE8 : 0xFF2B3240;

            int maxTypo = maxValue(snapshot.typoCounts);
            int maxExp = maxValue(snapshot.expectedCounts);
            Map<Character, float[]> centers = new HashMap<>();

            for (int r = 0; r < rows.length; r++) {
                String rowStr = rows[r];
                float rowWidth = rowStr.length() * keyW + (rowStr.length() - 1) * gap;
                float startX = (w - rowWidth) * 0.5f;
                float top = gap + r * (keyH + gap);

                for (int c = 0; c < rowStr.length(); c++) {
                    char ch = rowStr.charAt(c);
                    float left = startX + c * (keyW + gap);
                    rect.set(left, top, left + keyW, top + keyH);
                    centers.put(ch, new float[] { rect.centerX(), rect.centerY() });

                    int typoHits = snapshot.typoCounts.containsKey(ch) ? snapshot.typoCounts.get(ch) : 0;
                    int expHits = snapshot.expectedCounts.containsKey(ch) ? snapshot.expectedCounts.get(ch) : 0;

                    int bg = baseKeyBg;
                    int fg = baseKeyText;
                    if (typoHits > 0 && typoHits >= expHits) {
                        float t = 0.45f + 0.55f * (typoHits / (float) Math.max(1, maxTypo));
                        bg = blendColor(baseKeyBg, COLOR_TYPO, t);
                        fg = Color.WHITE;
                    } else if (expHits > 0) {
                        float t = 0.45f + 0.55f * (expHits / (float) Math.max(1, maxExp));
                        bg = blendColor(baseKeyBg, COLOR_EXPECTED, t);
                        fg = Color.WHITE;
                    }

                    keyPaint.setColor(bg);
                    canvas.drawRoundRect(rect, corner, corner, keyPaint);

                    textPaint.setColor(fg);
                    float textY = rect.centerY() - (textPaint.descent() + textPaint.ascent()) * 0.5f;
                    canvas.drawText(String.valueOf(ch).toUpperCase(Locale.ROOT), rect.centerX(), textY, textPaint);
                }
            }

            // Draw subtle directional arc for #1 top typo pair
            if (!snapshot.topTypos.isEmpty()) {
                GboardTypingStatsSettings.TypoPair top = snapshot.topTypos.get(0);
                float[] from = centers.get(top.typo);
                float[] to = centers.get(top.expected);
                if (from != null && to != null) {
                    arrowPaint.setColor(0xEEFFD54F);
                    arrowPaint.setStrokeWidth(2.2f * density);
                    arrowPath.reset();
                    arrowPath.moveTo(from[0], from[1]);
                    float midX = (from[0] + to[0]) * 0.5f;
                    float midY = Math.min(from[1], to[1]) - 14f * density;
                    arrowPath.quadTo(midX, midY, to[0], to[1]);
                    canvas.drawPath(arrowPath, arrowPaint);
                }
            }
        }

        private static String[] selectRows(GboardTypingStatsSettings.Snapshot snap) {
            if (snap != null && !snap.topTypos.isEmpty()) {
                char c = snap.topTypos.get(0).typo;
                if (c >= 'Ѐ' && c <= 'ӿ') {
                    return CYRILLIC;
                }
                if (c >= 'a' && c <= 'z') {
                    return QWERTY;
                }
            }
            String lang = Locale.getDefault().getLanguage();
            if ("ru".equals(lang) || "uk".equals(lang)) {
                return CYRILLIC;
            }
            return QWERTY;
        }

        private static int maxValue(Map<Character, Integer> map) {
            int max = 0;
            for (Integer v : map.values()) {
                if (v != null && v > max) max = v;
            }
            return max;
        }

        private static int blendColor(int base, int overlay, float ratio) {
            float inv = 1f - ratio;
            int r = Math.round(Color.red(base) * inv + Color.red(overlay) * ratio);
            int g = Math.round(Color.green(base) * inv + Color.green(overlay) * ratio);
            int b = Math.round(Color.blue(base) * inv + Color.blue(overlay) * ratio);
            return Color.rgb(r, g, b);
        }
    }
}
