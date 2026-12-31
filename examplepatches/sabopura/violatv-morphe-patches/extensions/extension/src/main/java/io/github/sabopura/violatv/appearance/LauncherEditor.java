package io.github.sabopura.violatv.appearance;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import java.util.Collections;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.playback.Tools;

/** Same inline editor in ViolaTV settings and the player's sheet. No extra window over a stream. */
public final class LauncherEditor extends LinearLayout {
    private final StageColors colors;
    private final float unit;
    private final LinearLayout rows;
    private final TextView heading;

    public LauncherEditor(Context context) {
        super(context);
        colors = new StageColors(context);
        unit = getResources().getDisplayMetrics().density;
        setOrientation(VERTICAL);
        setPadding(dp(16), 0, dp(16), dp(6));
        heading = label("", colors.text);
        heading.setTextSize(15);
        heading.setPadding(dp(12), 0, dp(12), 0);
        heading.setBackground(surface(0));
        heading.setOnClickListener(v -> display(rowsVisible() ? null : LauncherOrder.load()));
        addView(heading);
        rows = new LinearLayout(context);
        rows.setOrientation(VERTICAL);
        rows.setPadding(dp(12), dp(6), dp(8), 0);
        rows.setBackground(PlayerStyle.face(colors.face, StageColors.mix(colors.face, colors.text, .13f), dp(18), unit));
        addView(rows);
        display(null);
    }

    private RippleDrawable surface(int inset) {
        return new RippleDrawable(ColorStateList.valueOf(StageColors.mix(colors.face, colors.accent, .32f)),
                new InsetDrawable(PlayerStyle.face(colors.face, StageColors.mix(colors.face, colors.text, .16f),
                        dp(18), unit), dp(inset)), null);
    }

    private boolean rowsVisible() {
        return rows.getVisibility() == VISIBLE;
    }

    private int dp(int value) {
        return Math.round(unit * value);
    }

    private TextView label(String title, int color) {
        TextView view = new TextView(getContext());
        view.setText(title);
        view.setTextColor(color);
        view.setTypeface(colors.semibold);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setMinHeight(dp(48));
        view.setFocusable(true);
        return view;
    }

    private void display(LauncherOrder model) {
        int key = LauncherOrder.KEY;
        String title = colors.text(Features.LIST_TITLE_EN[key], Features.LIST_TITLE_JA[key]);
        heading.setText(title + (model == null ? "  ⌄" : "   " + model.enabled.size() + " / " + LauncherOrder.LIMIT + "  ⌃"));
        rows.removeAllViews();
        rows.setVisibility(model == null ? GONE : VISIBLE);
        if (model == null) return;
        TextView hint = label(colors.text(Features.LIST_HINT_EN[key], Features.LIST_HINT_JA[key]), colors.text2);
        hint.setFocusable(false);
        hint.setTextSize(13);
        rows.addView(hint);
        for (int i = 0; i < model.order.size(); i++) {
            String tool = model.order.get(i);
            LinearLayout row = new LinearLayout(getContext());
            row.setGravity(Gravity.CENTER_VERTICAL);
            Switch toggle = new Switch(getContext());
            toggle.setText(Tools.title(tool));
            StageIcon glyph = new StageIcon(tool, colors.text2);
            glyph.setBounds(0, 0, dp(19), dp(19));
            toggle.setCompoundDrawablePadding(dp(8));
            toggle.setCompoundDrawablesRelative(glyph, null, null, null);
            toggle.setTypeface(colors.semibold);
            toggle.setTextColor(colors.text);
            toggle.setMinHeight(dp(52));
            toggle.setChecked(model.enabled.contains(tool));
            toggle.setEnabled(toggle.isChecked() || model.enabled.size() < LauncherOrder.LIMIT);
            toggle.setAlpha(toggle.isEnabled() ? 1f : .46f);
            toggle.setOnCheckedChangeListener((v, checked) -> {
                if (checked) model.enabled.add(tool);
                else model.enabled.remove(tool);
                save(model);
            });
            row.addView(toggle, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
            arrow(row, model, i, -1);
            arrow(row, model, i, 1);
            rows.addView(row);
        }
        TextView reset = label(colors.text("Restore defaults", "既定に戻す"), colors.accent);
        reset.setOnClickListener(v -> save(null));
        rows.addView(reset);
    }

    private void arrow(LinearLayout row, LauncherOrder model, int index, int step) {
        int next = index + step;
        TextView action = label(step < 0 ? "↑" : "↓", colors.text);
        action.setTextSize(18);
        action.setBackground(surface(5));
        action.setGravity(Gravity.CENTER);
        action.setContentDescription(Tools.title(model.order.get(index))
                + (step < 0 ? colors.text(", move up", "を上へ") : colors.text(", move down", "を下へ")));
        action.setEnabled(next >= 0 && next < model.order.size());
        action.setAlpha(action.isEnabled() ? 1f : .25f);
        action.setOnClickListener(v -> {
            Collections.swap(model.order, index, next);
            save(model);
        });
        row.addView(action, dp(48), dp(48));
    }

    private void save(LauncherOrder model) {
        try {
            Settings.keep(getContext(), LauncherOrder.KEY, model == null ? "" : model.encode());
            display(LauncherOrder.load());
        } catch (Throwable error) {
            Guard.failed(Features.PLAYBACK_GESTURES, error);
            display(null);
        }
    }
}
