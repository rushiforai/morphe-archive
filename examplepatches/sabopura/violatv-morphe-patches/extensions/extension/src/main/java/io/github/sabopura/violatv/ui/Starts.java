package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Presets;

/**
 * The ways to start (Features.START_PRESETS) at the top of ViolaTV's settings. Until one is picked or put off, a card
 * asks how the viewer watches and offers each as a tile: its own icon (not its group's, so it doesn't read as the way
 * into a group), its name and a short line; a tile whose features are all on says so. A tile opens the ways to start's
 * page at its own, which lists what it turns on before anything does (QA 1.1.0, S23-13: a tap used to turn them all
 * on at once). Afterwards one quiet row leads to the same page.
 * Drawn in the settings' palette with Nocturne's rules: surfaces rather than lines, one accent, two weights.
 */
final class Starts {
    /** The icon of each way to start, in Features.START_PRESETS's order: quiet watching, saving data, enjoying chat. */
    static final int[] ICONS = {Glyph.MOON, Glyph.BATTERY, Glyph.HEART};

    /** What a tap on a tile does: [preset] is the tile's. */
    interface Pick {
        void pick(int preset);
    }

    private final Context context;
    private final Palette palette;
    private final TwitchStyle style;
    private final boolean japanese;
    private final Patched patched;

    Starts(Context context, Palette palette, TwitchStyle style, boolean japanese, Patched patched) {
        this.context = context;
        this.palette = palette;
        this.style = style;
        this.japanese = japanese;
        this.patched = patched;
    }

    /** Whether any way to start has a feature this app was patched with: without one, the settings show none. */
    boolean any() {
        return java.util.Arrays.stream(Features.START_PRESETS).anyMatch(preset -> Presets.features(patched, preset) > 0);
    }

    /** The card of the first visit: a question, a line on what a pick does, a tile per way to start, and "Later". */
    View card(Pick pick, View.OnClickListener later) {
        LinearLayout card = vertical();
        card.setPadding(dp(14), dp(10), dp(14), dp(14));
        card.setBackground(rounded(palette.stage, 12));
        LinearLayout head = new LinearLayout(context);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(strong(text("どう使いますか", "How do you watch?"), TwitchStyle.TITLE, palette.text), weighted());
        TextView put = strong(text("あとで", "Later"), TwitchStyle.BODY, palette.secondary);
        put.setMinHeight(dp(48));
        put.setGravity(Gravity.CENTER_VERTICAL);
        put.setPadding(dp(16), 0, dp(2), 0);
        put.setOnClickListener(later);
        head.addView(put);
        card.addView(head);
        TextView about = label(text("押すと、オンになる機能の一覧を開きます。見てから、まとめてオンにできます。オンにしたあとも元に戻せます。",
                "A tap opens what it turns on, to look before turning it all on. It can be undone afterwards."),
                TwitchStyle.BODY, palette.secondary);
        about.setPadding(0, 0, 0, dp(4));
        card.addView(about);
        for (int start = 0; start < Features.START_PRESETS.length; start++) {
            int preset = Features.START_PRESETS[start];
            if (Presets.features(patched, preset) == 0) continue;
            View tile = tile(preset, ICONS[start], text(Features.START_LINE_JA[start], Features.START_LINE_EN[start]));
            tile.setOnClickListener(v -> pick.pick(preset));
            LinearLayout.LayoutParams gap = matchWidth();
            gap.setMargins(0, dp(8), 0, 0);
            card.addView(tile, gap);
        }
        LinearLayout.LayoutParams margins = matchWidth();
        margins.setMargins(dp(18), 0, dp(18), dp(10));
        card.setLayoutParams(margins);
        return card;
    }

    /** The row after the first visit: the ways to start by name, leading to their page. */
    View row(View.OnClickListener open) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackground(rounded(palette.stage, 12));
        row.addView(icon(Features.ICON_SPARKLE, Features.HUE_GREY));
        StringBuilder names = new StringBuilder();
        for (int preset : Features.START_PRESETS) {
            if (Presets.features(patched, preset) == 0) continue;
            names.append(names.length() == 0 ? "" : text("・", ", ")).append(text(Features.PRESET_TITLE_JA[preset], Features.PRESET_TITLE_EN[preset]));
        }
        row.addView(words(text("始め方を選ぶ", "Ways to start"), names), weighted());
        row.addView(chevron());
        row.setOnClickListener(open);
        LinearLayout.LayoutParams margins = matchWidth();
        margins.setMargins(dp(18), 0, dp(18), dp(10));
        row.setLayoutParams(margins);
        return row;
    }

    /** A way to start as a tile: its [glyph], its name and [line], and "On" once everything it turns on is on. */
    private View tile(int preset, int glyph, String line) {
        LinearLayout tile = new LinearLayout(context);
        tile.setGravity(Gravity.CENTER_VERTICAL);
        tile.setPadding(dp(10), dp(10), dp(10), dp(10));
        tile.setMinimumHeight(dp(56));
        tile.setBackground(rounded(palette.field, 10));
        tile.addView(icon(glyph, Features.GROUP_HUE[Features.PRESET_GROUP[preset]]));
        tile.addView(words(text(Features.PRESET_TITLE_JA[preset], Features.PRESET_TITLE_EN[preset]), line), weighted());
        boolean on = Presets.applied(patched, preset);
        TextView end = on ? strong(text("オン", "On"), TwitchStyle.BODY, palette.accent) : chevron();
        tile.addView(end);
        return tile;
    }

    /** The arrow a row that opens or picks something ends with: drawn only, so a screen reader reads the row without it. */
    private TextView chevron() {
        TextView arrow = label("›", TwitchStyle.BAR, palette.faint);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return arrow;
    }

    private View icon(int glyph, int hue) {
        ImageView tile = new ImageView(context);
        tile.setBackground(rounded(palette.hueTile(hue), 9));
        tile.setImageDrawable(new Glyph(glyph, palette.hueInk(hue)));
        tile.setPadding(dp(8), dp(8), dp(8), dp(8));
        tile.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tile.setLayoutParams(new LinearLayout.LayoutParams(dp(34), dp(34)));
        return tile;
    }

    private LinearLayout words(String name, CharSequence line) {
        LinearLayout words = vertical();
        words.setPadding(dp(12), 0, dp(8), 0);
        words.addView(strong(name, TwitchStyle.TITLE, palette.text));
        words.addView(label(line, TwitchStyle.BODY, palette.secondary));
        return words;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable back = new GradientDrawable();
        back.setColor(color);
        back.setCornerRadius(dp(radius));
        return back;
    }

    private String text(String ja, String en) {
        return japanese ? ja : en;
    }

    private TextView label(CharSequence value, float sp, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        view.setTypeface(style.regular);
        view.setLineSpacing(0, 1.15f);
        return view;
    }

    private TextView strong(String value, float sp, int color) {
        TextView view = label(value, sp, color);
        view.setTypeface(style.semibold);
        return view;
    }

    private LinearLayout vertical() {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    private static LinearLayout.LayoutParams weighted() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
    }

    private static LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
