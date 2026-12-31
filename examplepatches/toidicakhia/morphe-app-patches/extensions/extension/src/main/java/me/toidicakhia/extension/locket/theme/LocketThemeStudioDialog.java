/* Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.theme;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.util.function.IntConsumer;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.captions.LocketHsvColorPickerView;
import me.toidicakhia.extension.locket.ui.LocketBottomSheetChrome;
import me.toidicakhia.extension.locket.ui.LocketToggleView;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Theme editor using the same sheet chrome, typography and picker as Caption Studio. */
final class LocketThemeStudioDialog extends Dialog {
    private final Activity host;
    private final LocketThemeStore store;
    private final float density;
    private LocketThemePalette palette;
    private boolean enabled;
    private int tab;
    private FrameLayout backdrop;
    private LinearLayout sheet, body, stage, tabs;
    private ScrollView scroll;
    private Dialog child;
    private static final int TEXT = LocketUiKit.COLOR_TEXT_PRIMARY;
    private static final int MUTED = LocketUiKit.COLOR_TEXT_SECONDARY;
    private static final int GOLD = LocketUiKit.COLOR_ACCENT;

    LocketThemeStudioDialog(Activity host, LocketThemeStore store) {
        super(host, android.R.style.Theme_Material_NoActionBar);
        this.host = host;
        this.store = store;
        density = host.getResources().getDisplayMetrics().density;
        reload();
    }

    private void reload() {
        LocketThemeStore.State state = store.getState();
        palette = state.palette;
        enabled = state.enabled;
    }
    private int dp(float value) { return Math.round(value * density); }
    private LinearLayout column() {
        LinearLayout v = new LinearLayout(host); v.setOrientation(LinearLayout.VERTICAL); return v;
    }
    private LinearLayout row() {
        LinearLayout v = new LinearLayout(host); v.setGravity(Gravity.CENTER_VERTICAL); return v;
    }
    private TextView label(String value, float size, int color, boolean bold) {
        TextView v = new TextView(host); v.setText(value); v.setTextSize(size); v.setTextColor(color);
        v.setTypeface(bold ? LocketFonts.brandBold(host) : LocketFonts.brandMedium(host)); return v;
    }
    private GradientDrawable background(int color, int radius) {
        GradientDrawable bg = new GradientDrawable(); bg.setColor(color); bg.setCornerRadius(dp(radius)); return bg;
    }
    private void gap(LinearLayout parent, int height) {
        parent.addView(new View(host), new LinearLayout.LayoutParams(1, dp(height)));
    }
    private LinearLayout card() {
        LinearLayout v = column(); v.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = background(0xFF262629, 18); bg.setStroke(dp(1), 0x14FFFFFF); v.setBackground(bg);
        return v;
    }
    private TextView button(String title, int variant, Runnable click) {
        return LocketUiKit.buildModalButton(host, title, variant, click);
    }
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        backdrop = new FrameLayout(host); backdrop.setBackgroundColor(LocketUiKit.COLOR_SCRIM);
        backdrop.setOnClickListener(v -> dismiss());
        sheet = column(); sheet.setClickable(true); sheet.setPadding(0, dp(10), 0, dp(14));
        sheet.setBackground(LocketBottomSheetChrome.buildSheetBackground(density, LocketUiKit.COLOR_CARD, 0x1FFFFFFF));
        sheet.addView(LocketBottomSheetChrome.buildGrabber(host, density, LocketUiKit.COLOR_STROKE, sheet, this::dismiss));
        LinearLayout header = row(); header.setPadding(dp(20), dp(4), dp(12), dp(10));
        TextView title = label(LocketStrings.t("locket.local_theme_title"), 18.5f, TEXT, true); LocketUiKit.setHeadingRole(title);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        header.addView(LocketBottomSheetChrome.buildCloseButton(host, density, MUTED, 0x14FFFFFF,
                tr("close"), this::dismiss)); sheet.addView(header);
        scroll = new ScrollView(host) {
            @Override protected void onMeasure(int w, int h) {
                int cap = Math.round(getResources().getDisplayMetrics().heightPixels * .74f);
                if (MeasureSpec.getMode(h) != MeasureSpec.UNSPECIFIED) cap = Math.min(cap, MeasureSpec.getSize(h));
                super.onMeasure(w, MeasureSpec.makeMeasureSpec(cap, MeasureSpec.AT_MOST));
            }
        };
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content = column(); content.setPadding(dp(20), 0, dp(20), dp(12));
        stage = column(); content.addView(stage); gap(content, 12);
        tabs = row(); tabs.setPadding(dp(4), dp(4), dp(4), dp(4));
        tabs.setBackground(background(LocketUiKit.COLOR_SURFACE, 14)); content.addView(tabs); gap(content, 14);
        body = column(); content.addView(body); scroll.addView(content); sheet.addView(scroll);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.topMargin = dp(32); backdrop.addView(sheet, params); setContentView(backdrop); render();
    }
    @Override protected void onStart() {
        super.onStart(); LocketBottomSheetChrome.configureWindow(getWindow(), backdrop, sheet, dp(32), dp(14), true);
        LocketBottomSheetChrome.animateEntrance(sheet, density);
    }
    @Override public void dismiss() {
        if (child != null) child.dismiss();
        super.dismiss();
    }
    private void save(LocketThemePalette next) {
        store.setPalette(next); palette = next;
        if (enabled) LocketThemeStudio.refresh(host);
        preview();
    }
    private void preview() {
        stage.removeAllViews(); stage.setPadding(dp(16), dp(14), dp(16), dp(16));
        stage.setBackground(LocketThemeStudio.editorBackground(palette));
        stage.setClipToOutline(true);
        LinearLayout top = row();
        top.addView(label(tr("your_palette"), 10, palette.getTextColor(), true), new LinearLayout.LayoutParams(0, -2, 1));
        TextView live = label(tr("preview"), 10, palette.getAccentColor(), true); top.addView(live); stage.addView(top); gap(stage, 12);
        LinearLayout sample = column(); sample.setPadding(dp(16), dp(14), dp(16), dp(14));
        sample.setBackground(LocketThemeStudio.cardBackground(palette, 16, host));
        sample.addView(label(tr("preview_title"), 23, palette.getTextColor(), true)); gap(sample, 4);
        sample.addView(label(tr("preview_description"), 12, palette.getTextColor(), false)); gap(sample, 12);
        TextView cta = label(tr("preview_button"), 13, palette.buttonTextColor(), true);
        cta.setGravity(Gravity.CENTER); cta.setPadding(dp(12), dp(10), dp(12), dp(10));
        cta.setBackground(background(palette.getButtonColor(), 12)); sample.addView(cta); stage.addView(sample);
    }
    private void render() {
        preview(); tabs.removeAllViews(); body.removeAllViews();
        String[] titles = {tr("design"), tr("effects"), tr("library")};
        for (int i = 0; i < titles.length; i++) {
            final int index = i;
            TextView t = button(titles[i], i == tab ? LocketUiKit.BUTTON_PRIMARY : LocketUiKit.BUTTON_TEXT_SECONDARY,
                    () -> { tab = index; render(); scroll.smoothScrollTo(0, 0); });
            tabs.addView(t, new LinearLayout.LayoutParams(0, dp(44), 1));
        }
        if (tab == 0) design(); else if (tab == 1) effects(); else library();
    }
    private void toggle(LinearLayout parent, String title, String detail, boolean checked,
            java.util.function.Consumer<Boolean> changed) {
        LinearLayout r = row(); r.setPadding(0, dp(8), 0, dp(8));
        LinearLayout labels = column(); labels.addView(label(title, 14, TEXT, true));
        if (detail != null) { gap(labels, 3); labels.addView(label(detail, 11, MUTED, false)); }
        r.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
        LocketToggleView toggle = new LocketToggleView(host, checked);
        toggle.setContentDescription(title); toggle.setOnToggleListener(changed::accept);
        r.addView(toggle); parent.addView(r);
    }
    private void design() {
        LinearLayout enable = card();
        toggle(enable, tr("use_custom_theme"), tr("use_custom_theme_description"), enabled, value -> {
            enabled = value; store.setEnabled(value); LocketThemeStudio.refresh(host);
        }); body.addView(enable); gap(body, 14);
        LinearLayout colors = card();
        color(colors, tr("background"), palette.getBackgroundColor(), c -> save(palette.withBackgroundColor(c)));
        color(colors, tr("surface"), palette.getSurfaceColor(), c -> save(palette.withSurfaceColor(c)));
        color(colors, tr("text"), palette.getTextColor(), c -> save(palette.withTextColor(c)));
        color(colors, tr("accent"), palette.getAccentColor(), c -> save(palette.withAccentColor(c)));
        color(colors, tr("button"), palette.getButtonColor(), c -> save(palette.withButtonColor(c)));
        body.addView(colors); gap(body, 12);
        body.addView(label(tr("restart_note"), 11, MUTED, false));
    }
    private void color(LinearLayout parent, String name, int value, IntConsumer apply) {
        LinearLayout r = row(); r.setPadding(0, dp(6), 0, dp(6)); r.setMinimumHeight(dp(52));
        View swatch = new View(host); GradientDrawable bg = background(value, 10); bg.setStroke(dp(1), 0x33FFFFFF); swatch.setBackground(bg);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(dp(32), dp(32)); sp.rightMargin = dp(12); r.addView(swatch, sp);
        r.addView(label(name, 14, TEXT, true), new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(label(LocketHsvColorPickerView.formatHexRgb(value) + "  ›", 12, MUTED, false));
        r.setContentDescription(tr("edit_color", name)); r.setOnClickListener(v -> editColor(name, value, apply)); parent.addView(r);
    }
    private void editColor(String name, int original, IntConsumer apply) {
        LinearLayout controls = LocketUiKit.createModalBody(host);
        controls.addView(LocketUiKit.createModalTitle(host, tr("color_title", name)));
        controls.addView(LocketUiKit.createModalSubtitle(host, tr("color_description"))); gap(controls, 16);
        final int[] selected = {original};
        LocketHsvColorPickerView picker = new LocketHsvColorPickerView(host, density, LocketFonts.brandBold(host));
        picker.setColor(original); picker.setOnColorChangedListener(c -> selected[0] = c);
        controls.addView(picker); gap(controls, 16);
        Dialog dialog = LocketUiKit.createDarkDialog(host, controls); child = dialog;
        controls.addView(LocketUiKit.createActionBar(host,
                button(LocketStrings.t("locket.cancel"), LocketUiKit.BUTTON_OUTLINED, dialog::dismiss),
                button(LocketStrings.t("locket.apply"), LocketUiKit.BUTTON_PRIMARY, () -> { apply.accept(selected[0]); render(); dialog.dismiss(); })));
        dialog.show(); LocketUiKit.styleDarkDialogWindow(host, dialog);
    }
    private void effects() {
        LinearLayout fades = card();
        toggle(fades, tr("background_fade"), null, palette.isBackgroundFadeEnabled(), v -> { save(palette.withBackgroundFade(v)); render(); });
        toggle(fades, tr("surface_fade"), null, palette.isSurfaceFadeEnabled(), v -> { save(palette.withSurfaceFade(v)); render(); });
        if (palette.isSurfaceFadeEnabled()) {
            slider(fades, tr("surface_tint"), Math.round(palette.getAccentSurfaceAlpha()*100), 100, "%", v -> save(palette.withAccentSurfaceAlpha(v/100f)));
        }
        slider(fades, tr("preview_border"), Math.round(palette.getAccentBorderAlpha()*100), 100, "%", v -> save(palette.withAccentBorderAlpha(v/100f)))
                .setEnabled(palette.isSurfaceFadeEnabled());
        body.addView(fades); gap(body, 12);
        LinearLayout gradient = card();
        toggle(gradient, tr("background_gradient"), tr("gradient_description"), palette.isBackgroundGradientEnabled(), v -> {
            save(palette.withGradient(v, palette.getGradientEndColor(), palette.getGradientAngle())); render();
        });
        if (palette.isBackgroundGradientEnabled()) {
            color(gradient, tr("end_color"), palette.getGradientEndColor(), c -> save(palette.withGradientEndColor(c)));
            slider(gradient, tr("direction"), palette.getGradientAngle(), 360, "°", v -> save(palette.withGradient(true, palette.getGradientEndColor(), v)));
        }
        body.addView(gradient); gap(body, 12);
        body.addView(label(tr("effects_note"), 11, MUTED, false));
    }
    private SeekBar slider(LinearLayout parent, String name, int value, int max, String unit, IntConsumer change) {
        gap(parent, 8); TextView title = label(name + "  " + value + unit, 12, MUTED, true); parent.addView(title);
        SeekBar bar = new SeekBar(host); bar.setMax(max); bar.setProgress(value); bar.setContentDescription(name);
        bar.setThumbTintList(ColorStateList.valueOf(GOLD)); bar.setProgressTintList(ColorStateList.valueOf(GOLD));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int v, boolean user) { title.setText(name + "  " + v + unit); if (user) change.accept(v); }
            public void onStartTrackingTouch(SeekBar b) {} public void onStopTrackingTouch(SeekBar b) {}
        }); parent.addView(bar, new LinearLayout.LayoutParams(-1, dp(44)));
        return bar;
    }
    private void library() {
        body.addView(button(tr("save_current_palette"), LocketUiKit.BUTTON_PRIMARY, () -> nameDialog(null))); gap(body, 12);
        LocketThemeStore.State state = store.getState();
        if (state.palettes.isEmpty()) {
            LinearLayout empty = card(); empty.addView(label(tr("empty_title"), 16, TEXT, true)); gap(empty, 6);
            empty.addView(label(tr("empty_description"), 12, MUTED, false)); body.addView(empty);
        }
        for (LocketThemeStore.SavedPalette saved : state.palettes) {
            String title = saved.id.equals(state.selectedPaletteId) ? tr("selected_palette", saved.name) : saved.name;
            LinearLayout c = card(); c.addView(label(title, 15, TEXT, true)); gap(c, 10);
            c.addView(LocketUiKit.createActionBar(host,
                    button(tr("use"), LocketUiKit.BUTTON_OUTLINED, () -> { store.selectPalette(saved.id); reload(); LocketThemeStudio.refresh(host); render(); }),
                    button(tr("rename"), LocketUiKit.BUTTON_TEXT_SECONDARY, () -> nameDialog(saved)),
                    button(LocketStrings.t("locket.delete"), LocketUiKit.BUTTON_TEXT_SECONDARY, () -> confirmDelete(saved))));
            body.addView(c); gap(body, 10);
        }
        gap(body, 16); body.addView(button(tr("restore_stock"), LocketUiKit.BUTTON_OUTLINED, () -> {
            store.setEnabled(false); enabled = false; save(LocketThemePalette.stock()); LocketThemeStudio.refresh(host); render();
        }));
    }
    private void nameDialog(LocketThemeStore.SavedPalette saved) {
        LinearLayout controls = LocketUiKit.createModalBody(host);
        controls.addView(LocketUiKit.createModalTitle(host, tr(saved == null ? "save_palette" : "rename_palette"))); gap(controls, 12);
        EditText input = new EditText(host); input.setSingleLine(true); input.setTextColor(TEXT); input.setHintTextColor(MUTED);
        input.setHint(tr("palette_name")); if (saved != null) input.setText(saved.name); controls.addView(input);
        TextView error = label("", 12, LocketUiKit.COLOR_DANGER, false); controls.addView(error);
        Dialog dialog = LocketUiKit.createDarkDialog(host, controls); child = dialog;
        controls.addView(LocketUiKit.createActionBar(host, button(LocketStrings.t("locket.cancel"), LocketUiKit.BUTTON_OUTLINED, dialog::dismiss),
                button(LocketStrings.t("locket.save"), LocketUiKit.BUTTON_PRIMARY, () -> {
                    try { if (saved == null) store.savePalette(input.getText().toString()); else store.renamePalette(saved.id, input.getText().toString());
                        render(); dialog.dismiss();
                    } catch (IllegalArgumentException | IllegalStateException e) { error.setText(LocketStrings.t(e.getMessage())); }
                })));
        dialog.show(); LocketUiKit.styleDarkDialogWindow(host, dialog);
    }
    private void confirmDelete(LocketThemeStore.SavedPalette saved) {
        LinearLayout controls = LocketUiKit.createModalBody(host);
        controls.addView(LocketUiKit.createModalTitle(host, tr("confirm_delete")));
        controls.addView(LocketUiKit.createModalSubtitle(host, saved.name));
        Dialog dialog = LocketUiKit.createDarkDialog(host, controls); child = dialog;
        controls.addView(LocketUiKit.createActionBar(host, button(LocketStrings.t("locket.cancel"), LocketUiKit.BUTTON_OUTLINED, dialog::dismiss),
                button(LocketStrings.t("locket.delete"), LocketUiKit.BUTTON_DANGER, () -> { store.deletePalette(saved.id); render(); dialog.dismiss(); })));
        dialog.show(); LocketUiKit.styleDarkDialogWindow(host, dialog);
    }

    private static String tr(String id, Object... args) {
        String key = "locket.theme_studio_" + id;
        return LocketStrings.t(key, args);
    }
}
