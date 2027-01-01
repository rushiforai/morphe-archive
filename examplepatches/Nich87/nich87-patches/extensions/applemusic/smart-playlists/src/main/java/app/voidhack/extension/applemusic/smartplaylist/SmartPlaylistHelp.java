package app.voidhack.extension.applemusic.smartplaylist;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistExample.Mode;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistIcon.Symbol;

import static app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistStyle.tint;

final class SmartPlaylistHelp extends SmartPlaylistPage {
    private final SmartPlaylistExample sample = new SmartPlaylistExample(this::label);
    private final SmartPlaylistDiagramView diagram = new SmartPlaylistDiagramView(this);
    private final TextView[] options = new TextView[Mode.values().length];
    private final TextView count = text("", 12, true, ui.link);
    private final LinearLayout results = ui.group(true);
    private final TextView explanation = text("", 14, false, ui.secondary);
    private final Toggle toggle = new Toggle();
    private Mode mode;
    private boolean exclude;

    SmartPlaylistHelp(Activity activity) {
        this(activity, Mode.COMBINE, false);
    }

    SmartPlaylistHelp(Activity activity, Mode initialMode, boolean initialExclude) {
        super(activity, "help_title");
        new SmartPlaylistDialog(activity, dialog, null, null);
        mode = initialMode;
        exclude = initialExclude;
        LinearLayout body = createScrollBody();
        ((View) body.getParent()).setVerticalScrollBarEnabled(false);
        body.setPadding(dp(16), dp(8), dp(16), dp(24));
        LinearLayout hero = ui.group(true);
        hero.setBackground(ui.shape(ui.card, 20, ui.divider));
        hero.setPadding(dp(18), dp(18), dp(18), dp(18));
        body.addView(hero);

        LinearLayout modes = segments(hero, true);
        for (Mode choice : Mode.values()) {
            String key = choice == Mode.COMBINE ? "any" : choice == Mode.SHARED ? "shared_short" : "minus_short";
            options[choice.ordinal()] = segment(modes, key, null, () -> {
                mode = choice;
                refresh();
            });
        }
        LinearLayout.LayoutParams graphic = new LinearLayout.LayoutParams(-1, dp(136));
        graphic.topMargin = dp(7);
        hero.addView(diagram, graphic);
        explanation.setGravity(Gravity.CENTER);
        explanation.setTextSize(13.5f);
        explanation.setLineSpacing(0, 1.35f);
        explanation.setPadding(0, dp(5), 0, dp(13));
        hero.addView(explanation);
        ui.divide(hero, 0);
        hero.addView(toggle);
        ui.divide(hero, 0);

        LinearLayout heading = ui.group(false);
        heading.setMinimumHeight(dp(44));
        heading.addView(text(label("chosen"), 13, true, ui.secondary), new LinearLayout.LayoutParams(0, -2, 1));
        count.setPadding(dp(9), dp(3), dp(9), dp(3));
        count.setBackground(ui.shape(tint(accent, 40), 14, tint(accent, 80)));
        count.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        heading.addView(count);
        hero.addView(heading);
        results.setBackground(round(ui.recessed, 14));
        hero.addView(results);
        refresh();

        LinearLayout guide = ui.group(true);
        guide.setBackground(ui.shape(ui.card, 16, ui.divider));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(16);
        body.addView(guide, params);
        guide(guide, Symbol.COMBINE, "any", "any_hint");
        guide(guide, Symbol.SHARED, "all", "all_hint");
        guide(guide, Symbol.MINUS, "exclude", "minus_hint");
        guide(guide, Symbol.ADD, "add_group", "group_hint");
        guide(guide, Symbol.LIST, "limit", "limit_hint");
        TextView note = text(label("safe"), 12, false, ui.secondary);
        note.setLineSpacing(0, 1.3f);
        note.setPadding(dp(16), dp(12), dp(16), 0);
        body.addView(note);
    }

    private void refresh() {
        boolean required = mode == Mode.EXCLUDE_ONLY;
        boolean minus = required || exclude;
        for (Mode choice : Mode.values()) select(options[choice.ordinal()], choice == mode, true);
        toggle.update(minus, required);
        diagram.show(mode, minus);
        List<String> kept = sample.result(mode, minus);
        count.setText(label(kept.size() == 1 ? "result_one" : "result", kept.size()));
        count.setContentDescription(count.getText() + ", " + sample.titles(kept));
        results.removeAllViews();
        for (String song : sample.library) {
            if (!required && !sample.commute.contains(song) && !sample.weekend.contains(song)) continue;
            track(song, kept.contains(song), minus && sample.later.contains(song));
        }
        String hint = required ? "demo_library" : mode == Mode.SHARED
                ? (minus ? "demo_shared_minus" : "demo_shared") : (minus ? "demo_any_minus" : "demo_any");
        explanation.setText(label(hint));
    }

    private void track(String song, boolean kept, boolean removed) {
        if (results.getChildCount() > 0) ui.divide(results, 48);
        LinearLayout row = ui.group(false);
        row.setPadding(dp(10), dp(4), dp(10), dp(4));
        row.setMinimumHeight(dp(46));
        List<String> sources = new ArrayList<>();
        if (sample.commute.contains(song)) sources.add(label("commute"));
        if (sample.weekend.contains(song)) sources.add(label("weekend"));
        if (sample.later.contains(song)) sources.add(label("later"));
        if (sources.isEmpty()) sources.add(label("library_short"));
        int ink = sample.commute.contains(song) ? (ui.dark ? 0xFF71B4FF : 0xFF2076CD)
                : (ui.dark ? 0xFFA599FF : 0xFF6652CB);
        ImageView tile = ui.icon(Symbol.NOTE, ink, 15, 28);
        tile.setBackground(round(tint(ink, 40), 7));
        row.addView(tile);
        LinearLayout copy = ui.group(true);
        copy.setPaddingRelative(dp(10), 0, dp(4), 0);
        TextView title = ui.label(song, 14, ui.primary, false);
        copy.addView(title);
        TextView source = text(String.join(" · ", sources), 12, false, ui.secondary);
        source.setTextSize(11.5f);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            source.setEllipsize(android.text.TextUtils.TruncateAt.END);
            source.setMaxLines(1);
            source.setAutoSizeTextTypeUniformWithConfiguration(dp(9), Math.max(dp(9) + 1, Math.round(source.getTextSize())),
                    1, android.util.TypedValue.COMPLEX_UNIT_PX);
        }
        source.setPadding(0, dp(1), 0, 0);
        copy.addView(source);
        row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        if (kept) {
            title.setContentDescription(label("kept", song));
            row.addView(ui.icon(Symbol.CHECK, ui.link, 17, 20));
        } else if (removed) {
            tile.setAlpha(.48f);
            title.setTextColor(ui.secondary);
            title.setPaintFlags(title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            TextView badge = text(label("excluded"), 11, true, ui.roseText);
            badge.setPadding(dp(8), dp(3), dp(8), dp(3));
            badge.setBackground(ui.shape(ui.rose, 12, tint(ui.coral, 85)));
            row.addView(badge);
        } else {
            row.addView(text("—", 14, false, ui.secondary));
            title.setContentDescription(label("unmatched", song));
            row.setAlpha(.38f);
        }
        results.addView(row);
    }

    private void guide(LinearLayout group, Symbol symbol, String title, String hint) {
        if (group.getChildCount() > 0) ui.divide(group, 54);
        LinearLayout row = ui.group(false);
        row.setPadding(dp(16), dp(10), dp(12), dp(10));
        row.addView(ui.icon(symbol, symbol == Symbol.MINUS ? ui.coral : ui.link, 26, 26));
        LinearLayout copy = ui.group(true);
        copy.setPaddingRelative(dp(12), 0, 0, 0);
        copy.addView(text(label(title), 15, true, ui.primary));
        TextView subtitle = text(label(hint), 13, false, ui.secondary);
        subtitle.setPadding(0, dp(3), 0, 0);
        copy.addView(subtitle);
        row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        group.addView(row);
    }

    private final class Toggle extends LinearLayout {
        private final View thumb = new View(activity);
        private final LinearLayout track = ui.group(false);
        private boolean checked;

        Toggle() {
            super(activity);
            setMinimumHeight(dp(50));
            setGravity(Gravity.CENTER_VERTICAL);
            setBackground(ui.button(Color.TRANSPARENT, 10, 0));
            addView(ui.icon(Symbol.MINUS, ui.coral, 21, 22));
            LinearLayout copy = ui.group(true);
            copy.setPadding(dp(8), dp(4), dp(4), dp(4));
            copy.addView(ui.label(label("exclude_later"), 14, ui.primary, false));
            copy.addView(text(label("home"), 11, false, ui.secondary));
            addView(copy, new LayoutParams(0, -2, 1));
            track.setPadding(dp(2), 0, dp(2), 0);
            thumb.setBackground(round(Color.WHITE, 11));
            thumb.setElevation(dp(2));
            track.addView(thumb, new LayoutParams(dp(22), dp(22)));
            addView(track, new LayoutParams(dp(44), dp(26)));
            setFocusable(true);
            setOnClickListener(v -> {
                exclude = !exclude;
                refresh();
            });
        }

        void update(boolean on, boolean required) {
            checked = on;
            setEnabled(!required);
            setContentDescription(required ? label("required", label("exclude_later")) : label("exclude_later"));
            track.setAlpha(required ? .55f : 1);
            track.setBackground(round(on ? 0xFFFF453A : ui.dark ? 0xFF39393D : 0xFFD1D1D6, 13));
            float offset = on ? dp(18) : 0;
            if (isLaidOut()) thumb.animate().translationX(offset).setDuration(165).start();
            else thumb.setTranslationX(offset);
        }

        @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName("android.widget.Switch");
            info.setCheckable(true);
            info.setChecked(checked);
        }
    }
}
