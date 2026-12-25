/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Layout;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig;
import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * "Customize liquid glass": a live preview (sample content under a real {@link LiquidGlassView}
 * pill with a working {@link GlassTabIndicator}), style presets, sliders and switches. Edits a
 * draft; Apply saves it and updates the live bars through {@link LiquidGlassNav#applyConfig}.
 * Cancel, back and a tap outside discard the draft.
 */
public final class LiquidGlassDialog {
    private static final String TAG = "LiquidGlassDialog";
    private static final int BG_PHOTO = 0;
    private static final int BG_LIST = 1;
    private static final int BG_TEXT = 2;
    private static final int INITIAL_TAB = 2;
    private static final float SELECTED_WEIGHT = 1.7f;
    private static final float MAX_HEIGHT_FRACTION = 0.86f;

    /** Visual order in the segmented preset selector (flagship iOS 27.3 RC + iOS 26 Floating first). */
    private static final int[] PRESET_ORDER = {
        GlassConfig.PRESET_IOS27_RC,
        GlassConfig.PRESET_IOS26_FLOATING,
        GlassConfig.PRESET_CLEAR,
        GlassConfig.PRESET_BALANCED,
        GlassConfig.PRESET_FROSTED,
    };

    /** Name of the style the saved or drafted look matches, or "Custom". */
    public static String styleName(GlassConfig config, boolean vietnamese) {
        Strings strings = new Strings(vietnamese);
        int preset = config.preset();
        return preset >= 0 && preset < strings.presets.length ? strings.presets[preset] : strings.custom;
    }

    /** Opens the dialog over {@code context}'s window; {@code onApplied} runs after Apply saved. */
    public static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onApplied) {
        try {
            new LiquidGlassDialog(context, darkMode, vietnamese, onApplied).open();
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.e(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "customize dialog failed", failure);
        }
    }

    // ==================== state ====================

    private final Context context;
    private final boolean dark;
    private final Strings s;
    private final String language;
    private final Runnable onApplied;
    private final GlassConfig draft;
    private final int accent;
    private final int textColor;
    private final int subColor;
    private final int dividerColor;

    private Dialog dialog;
    private PreviewBackdrop backdrop;
    private LiquidGlassView pill;
    private FakeTabBar previewBar;
    private GlassTabIndicator indicator;
    private final TextView[] bgChips = new TextView[3];
    private TextView runChip;
    private TextView styleHeader;
    private final TextView[] presetButtons = new TextView[PRESET_ORDER.length];
    private Slider blurSlider;
    private Slider refractSlider;
    private Slider tintSlider;
    private Slider dispersionSlider;
    private CompoundButton dropSwitch;
    private CompoundButton dragSwitch;
    private CompoundButton pressSwitch;
    private CompoundButton hideTabLabelsSwitch;
    private View dragRow;
    private TextView dragNote;
    private boolean binding;

    private LiquidGlassDialog(Context context, boolean darkMode, boolean vietnamese, Runnable onApplied) {
        this.context = context;
        this.dark = darkMode;
        this.s = new Strings(vietnamese);
        this.language = app.zaxor.aurora.AuroraI18n.resolveForAurora(context, vietnamese);
        this.onApplied = onApplied;
        this.draft = GlassConfig.fromPrefs(context);
        accent = ZaloUi.accentColor(darkMode);
        textColor = ZaloUi.primaryText(context, darkMode);
        subColor = ZaloUi.secondaryText(darkMode);
        dividerColor = ZaloUi.divider(context, darkMode);
    }

    private int dp(float value) {
        return ZaloUi.px(context, value);
    }

    private void open() {
        dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        // Capped below the screen height so the rounded bottom and the actions never touch the screen edge.
        int maxHeight = Math.round(context.getResources().getDisplayMetrics().heightPixels * MAX_HEIGHT_FRACTION);
        LinearLayout box = new MaxHeightLinearLayout(context, maxHeight);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(18), dp(16), dp(14));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(dp(12));
        box.setBackground(background);

        TextView title = ZaloUi.text(context, s.title, dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.bottomMargin = dp(10);
        box.addView(title, titleParams);

        // The preview stays above the scrolling controls, so every slider is seen acting on it.
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(196));
        previewParams.bottomMargin = dp(10);
        box.addView(buildPreview(), previewParams);

        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout controls = new LinearLayout(context);
        controls.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(controls, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        buildControls(controls);
        // Height 0 + weight: the scroller takes what is left once the box reaches its max height.
        box.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsParams.topMargin = dp(10);
        box.addView(buildActions(), actionsParams);

        dialog.setContentView(box);
        dialog.setOnDismissListener(view -> backdrop.stop());
        Window window = dialog.getWindow();
        if (window != null) window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        ChatScreenGlass.applyDialogGlass(dialog, box, context, dark);
        refresh(true);
        dialog.show();
        if (window != null) {
            int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - dp(32), dp(360));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    // ==================== preview ====================

    private View buildPreview() {
        FrameLayout preview = new FrameLayout(context);
        int section = ZaloUi.section(context, dark);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(section);
        shape.setCornerRadius(dp(12));
        preview.setBackground(shape);
        preview.setClipToOutline(true);

        backdrop = new PreviewBackdrop(context, dark, s);
        preview.addView(backdrop, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        pill = new LiquidGlassView(context);
        pill.setElevation(0f);
        pill.setCornerRadius(dp(23));
        pill.setBackdropSource(backdrop);
        pill.setBackdropBaseColor(section);
        pill.setDynamicBackground(true);
        LiquidGlassNav.applyDockPrismLook(pill, context, draft, dark);

        FakeTabBar bar = new FakeTabBar(context, s.tabs, textColor, accent);
        bar.setHideLabels(draft.hideTabLabels);
        previewBar = bar;
        pill.addView(bar, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        try {
            indicator = GlassTabIndicator.attach(pill, bar, backdrop, section, dark);
            if (indicator != null) indicator.applyConfig(draft, true);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "preview indicator failed", failure);
        }
        try {
            DockGlassStretch.install(pill);
        } catch (RuntimeException | LinkageError ignored) { }

        FrameLayout.LayoutParams pillParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(46), Gravity.BOTTOM);
        pillParams.leftMargin = dp(10);
        pillParams.rightMargin = dp(10);
        pillParams.bottomMargin = dp(10);
        preview.addView(pill, pillParams);
        return preview;
    }

    // ==================== controls ====================

    private void buildControls(LinearLayout list) {
        HorizontalScrollView chipScroll = new HorizontalScrollView(context);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout chips = new LinearLayout(context);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        for (int index = 0; index < 3; index++) {
            int kind = index;
            bgChips[index] = chip(s.backgrounds[index]);
            bgChips[index].setOnClickListener(view -> {
                backdrop.setKind(kind);
                refreshChips();
            });
            chips.addView(bgChips[index], chipParams(index > 0));
        }
        runChip = chip(s.run);
        runChip.setOnClickListener(view -> {
            backdrop.setRunning(!backdrop.isRunning());
            refreshChips();
        });
        chips.addView(runChip, chipParams(true));
        chipScroll.addView(chips);
        list.addView(chipScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        styleHeader = section(list, s.style);
        LinearLayout segment = new LinearLayout(context);
        segment.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable border = new GradientDrawable();
        border.setColor(0x00000000);
        border.setStroke(Math.max(1, dp(1)), dividerColor);
        border.setCornerRadius(dp(10));
        segment.setBackground(border);
        segment.setClipToOutline(true);
        for (int slot = 0; slot < PRESET_ORDER.length; slot++) {
            if (slot > 0) {
                View line = new View(context);
                line.setBackgroundColor(dividerColor);
                segment.addView(line, new LinearLayout.LayoutParams(Math.max(1, dp(1)), ViewGroup.LayoutParams.MATCH_PARENT));
            }
            int preset = PRESET_ORDER[slot];
            TextView button = ZaloUi.text(context, s.presets[preset], dark);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            button.setGravity(Gravity.CENTER);
            button.setSingleLine(true);
            button.setEllipsize(TextUtils.TruncateAt.END);
            button.setPadding(dp(3), dp(8), dp(3), dp(8));
            button.setOnClickListener(view -> {
                try { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                draft.applyPreset(preset);
                refresh(true);
            });
            presetButtons[slot] = button;
            segment.addView(button, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        list.addView(segment, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView transfer = chip(local("Import or export glass style", "Nhập hoặc xuất kiểu kính"));
        transfer.setMinHeight(dp(48));
        transfer.setOnClickListener(v -> transfer());
        list.addView(transfer);
        TextView reduce = chip(local("Reduce motion and blur", "Giảm chuyển động và độ mờ"));
        reduce.setMinHeight(dp(48));
        reduce.setOnClickListener(v -> {
            draft.drop = draft.press = draft.drag = false;
            draft.blurDp = draft.refractDp = draft.dispersion = 0;
            refresh(true);
        });
        list.addView(reduce);
        section(list, s.look);
        boolean lens = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
        boolean blur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        blurSlider = new Slider(list, s.blur, GlassConfig.MAX_BLUR_DP, " dp", blur ? null : s.needs12,
            value -> draft.blurDp = value);
        refractSlider = new Slider(list, s.refract, GlassConfig.MAX_REFRACT_DP, " dp", lens ? null : s.needs13,
            value -> draft.refractDp = value);
        tintSlider = new Slider(list, s.tint + (dark ? s.tintDark : s.tintLight), GlassConfig.MAX_TINT, " %", null,
            value -> {
                if (dark) draft.tintDark = value;
                else draft.tintLight = value;
            });
        dispersionSlider = new Slider(list, s.dispersion, GlassConfig.MAX_DISPERSION, " %", lens ? null : s.needs13,
            value -> draft.dispersion = value);

        section(list, s.motion);
        dropSwitch = toggle(list, s.drop, null, checked -> draft.drop = checked).toggle;
        ToggleRow drag = toggle(list, s.drag, s.dragNote, checked -> draft.drag = checked);
        dragSwitch = drag.toggle;
        dragRow = drag.row;
        dragNote = drag.note;
        pressSwitch = toggle(list, s.press, null, checked -> draft.press = checked).toggle;
        hideTabLabelsSwitch = toggle(list, s.hideTabLabels, s.hideTabLabelsNote,
            checked -> draft.hideTabLabels = checked).toggle;

        TextView note = ZaloUi.text(context, s.note, dark);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setTextColor(subColor);
        note.setGravity(Gravity.START);
        note.setLineSpacing(0f, 1.2f);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = dp(10);
        list.addView(note, noteParams);
    }

    private String local(String en, String vi) {
        return app.zaxor.aurora.AuroraI18n.selectEnViOrTr(language, en, vi);
    }

    private void transfer() {
        android.widget.EditText code = new android.widget.EditText(context);
        code.setSingleLine(true);
        code.setText(GlassPresetCode.encode(draft));
        code.setSelectAllOnFocus(true);
        android.app.AlertDialog prompt = new android.app.AlertDialog.Builder(context)
            .setTitle(local("Glass style code", "Mã kiểu kính"))
            .setMessage(local("Copy this code or paste another to preview it. Apply saves the preview.",
                "Sao chép mã này hoặc dán mã khác để xem trước. Bấm Áp dụng để lưu."))
            .setView(code).setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(local("Preview", "Xem trước"), null).show();
        prompt.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (!dialog.isShowing()) { prompt.dismiss(); return; }
            if (!GlassPresetCode.readInto(code.getText().toString(), draft)) {
                code.setError(local("Invalid glass style code", "Mã kiểu kính không hợp lệ"));
                return;
            }
            refresh(true);
            prompt.dismiss();
        });
    }

    private View buildActions() {
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView reset = ZaloUi.text(context, s.defaults, dark);
        reset.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        reset.setTextColor(accent);
        reset.setSingleLine(true);
        reset.setPadding(dp(6), dp(9), dp(6), dp(9));
        reset.setClickable(true);
        reset.setOnClickListener(view -> {
            GlassConfig defaults = GlassConfig.defaults();
            draft.blurDp = defaults.blurDp;
            draft.refractDp = defaults.refractDp;
            draft.tintLight = defaults.tintLight;
            draft.tintDark = defaults.tintDark;
            draft.dispersion = defaults.dispersion;
            draft.drop = defaults.drop;
            draft.drag = defaults.drag;
            draft.press = defaults.press;
            refresh(true);
        });
        actions.addView(reset);
        actions.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1f));
        TextView cancel = ZaloUi.button(context, s.cancel, false, dark);
        cancel.setOnClickListener(view -> dialog.cancel());
        actions.addView(cancel);
        TextView apply = ZaloUi.button(context, s.apply, true, dark);
        apply.setOnClickListener(view -> apply());
        LinearLayout.LayoutParams applyParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        applyParams.leftMargin = dp(8);
        actions.addView(apply, applyParams);
        return actions;
    }

    private void apply() {
        try {
            draft.save(context);
            if (ChatScreenGlass.isSoftBlurEnabled(context) && (draft.refractDp > 0 || draft.dispersion > 0)) {
                app.zaxor.extension.zalo.settings.ZaxorPrefs.of(context).edit()
                    .putBoolean(app.zaxor.extension.zalo.settings.ZaxorPrefs.LIQUID_GLASS_SOFT_BLUR, false)
                    .apply();
                ChatScreenGlass.refreshAll(context);
                app.zaxor.extension.zalo.messages.InboxFilter.refreshGlassTheme(context);
            }
            LiquidGlassNav.applyConfig(context);
            ZaxorLog.i(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "look applied: preset=" + draft.preset()
                + " blur=" + draft.blurDp + " refract=" + draft.refractDp + " tint=" + draft.tintLight + "/" + draft.tintDark
                + " dispersion=" + draft.dispersion + " drop=" + draft.drop + " drag=" + draft.drag + " press=" + draft.press);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.e(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "apply failed", failure);
            dialog.dismiss();
            return;
        }
        dialog.dismiss();
        if (onApplied != null) onApplied.run();
        int preset = draft.preset();
        Toast.makeText(context, s.applied + (preset >= 0 ? s.presets[preset] : s.custom), Toast.LENGTH_SHORT).show();
    }

    /** Pushes the draft into the preview and the controls; {@code controls} also resets slider/switch positions. */
    private void refresh(boolean controls) {
        binding = true;
        try {
            LiquidGlassNav.applyDockPrismLook(pill, context, draft, dark);
            if (previewBar != null) previewBar.setHideLabels(draft.hideTabLabels);
            if (indicator != null) indicator.applyConfig(draft, true);
            int preset = draft.preset();
            styleHeader.setText(preset >= 0 && preset < s.presets.length ? s.style : s.style + " · " + s.custom);
            for (int slot = 0; slot < presetButtons.length; slot++) {
                boolean on = PRESET_ORDER[slot] == preset;
                presetButtons[slot].setBackgroundColor(on ? accent : 0x00000000);
                presetButtons[slot].setTextColor(on ? 0xFFFFFFFF : textColor);
                presetButtons[slot].setTypeface(null, on ? Typeface.BOLD : Typeface.NORMAL);
            }
            if (controls) {
                blurSlider.set(draft.blurDp);
                refractSlider.set(draft.refractDp);
                tintSlider.set(dark ? draft.tintDark : draft.tintLight);
                dispersionSlider.set(draft.dispersion);
                dropSwitch.setChecked(draft.drop);
                pressSwitch.setChecked(draft.press);
                if (hideTabLabelsSwitch != null) hideTabLabelsSwitch.setChecked(draft.hideTabLabels);
            }
            // Without the drop there is nothing to drag: shown off and disabled, the saved choice is kept.
            dragSwitch.setChecked(draft.drop && draft.drag);
            dragSwitch.setEnabled(draft.drop);
            dragRow.setEnabled(draft.drop);
            dragRow.setAlpha(draft.drop ? 1f : 0.45f);
            dragNote.setVisibility(draft.drop ? View.GONE : View.VISIBLE);
            refreshChips();
        } finally {
            binding = false;
        }
    }

    private void refreshChips() {
        for (int index = 0; index < bgChips.length; index++) setChip(bgChips[index], backdrop.kind() == index);
        setChip(runChip, backdrop.isRunning());
    }

    // ==================== small builders ====================

    private TextView section(LinearLayout list, String title) {
        TextView heading = ZaloUi.text(context, title, dark);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        heading.setTextColor(ZaloUi.groupColor(dark));
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(14);
        params.bottomMargin = dp(6);
        list.addView(heading, params);
        return heading;
    }

    private TextView chip(String value) {
        TextView chip = ZaloUi.text(context, value, dark);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setSingleLine(true);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(10), dp(4), dp(10), dp(4));
        chip.setClickable(true);
        return chip;
    }

    private LinearLayout.LayoutParams chipParams(boolean gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (gap) params.leftMargin = dp(6);
        return params;
    }

    private void setChip(TextView chip, boolean on) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(14));
        shape.setStroke(Math.max(1, dp(1)), on ? accent : dividerColor);
        shape.setColor(on ? (accent & 0x00FFFFFF) | 0x1A000000 : 0x00000000);
        chip.setBackground(shape);
        chip.setTextColor(on ? accent : textColor);
    }

    private interface IntSetter {
        void set(int value);
    }

    private interface BoolSetter {
        void set(boolean value);
    }

    /** Label + value on one line, a Zalo-blue SeekBar under it, and an optional note (shown disabled). */
    private final class Slider {
        private final SeekBar seek;
        private final TextView value;
        private final String unit;

        Slider(LinearLayout list, String label, int max, String unit, String disabledNote, IntSetter setter) {
            this.unit = unit;
            LinearLayout block = new LinearLayout(context);
            block.setOrientation(LinearLayout.VERTICAL);
            LinearLayout header = new LinearLayout(context);
            header.setGravity(Gravity.CENTER_VERTICAL);
            TextView name = ZaloUi.text(context, label, dark);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            name.setSingleLine(true);
            name.setEllipsize(TextUtils.TruncateAt.END);
            header.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            value = ZaloUi.text(context, "", dark);
            value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            value.setTextColor(subColor);
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            valueParams.leftMargin = dp(8);
            header.addView(value, valueParams);
            block.addView(header);

            seek = new SeekBar(context);
            seek.setMax(max);
            seek.setProgressTintList(ColorStateList.valueOf(accent));
            seek.setThumbTintList(ColorStateList.valueOf(accent));
            seek.setProgressBackgroundTintList(ColorStateList.valueOf(dark ? 0xFF4A4D52 : 0xFFC4C9CF));
            seek.setPadding(dp(8), dp(6), dp(8), dp(6));
            seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                    showValue(progress);
                    if (!fromUser || binding) return;
                    setter.set(progress);
                    refresh(false);
                }

                @Override
                public void onStartTrackingTouch(SeekBar bar) { }

                @Override
                public void onStopTrackingTouch(SeekBar bar) { }
            });
            LinearLayout.LayoutParams seekParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            seekParams.topMargin = dp(2);
            block.addView(seek, seekParams);
            if (disabledNote != null) {
                seek.setEnabled(false);
                block.setAlpha(0.45f);
                TextView note = ZaloUi.text(context, disabledNote, dark);
                note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                note.setTextColor(subColor);
                block.addView(note);
            }
            LinearLayout.LayoutParams blockParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blockParams.topMargin = dp(8);
            list.addView(block, blockParams);
        }

        void set(int progress) {
            seek.setProgress(progress);
            showValue(progress);
        }

        private void showValue(int progress) {
            value.setText(progress + unit);
        }
    }

    /** Vertical box that never grows past {@code maxHeight}; weighted children shrink to fit. */
    private static final class MaxHeightLinearLayout extends LinearLayout {
        private final int maxHeight;

        MaxHeightLinearLayout(Context context, int maxHeight) {
            super(context);
            this.maxHeight = maxHeight;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int mode = MeasureSpec.getMode(heightMeasureSpec);
            int size = MeasureSpec.getSize(heightMeasureSpec);
            int limit = mode == MeasureSpec.UNSPECIFIED ? maxHeight : Math.min(size, maxHeight);
            super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST));
        }
    }

    private static final class ToggleRow {
        View row;
        CompoundButton toggle;
        TextView note;
    }

    /** Label (and a note line, hidden until needed) with Zalo's switch; tapping the row flips it. */
    private ToggleRow toggle(LinearLayout list, String label, String note, BoolSetter setter) {
        ToggleRow result = new ToggleRow();
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(44));
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView name = ZaloUi.text(context, label, dark);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        name.setLineSpacing(0f, 1.15f);
        texts.addView(name);
        if (note != null) {
            result.note = ZaloUi.text(context, note, dark);
            result.note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            result.note.setTextColor(subColor);
            result.note.setVisibility(View.GONE);
            texts.addView(result.note);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        CompoundButton toggle = ZaloUi.switchButton(context, dark);
        toggle.setContentDescription(label);
        toggle.setOnCheckedChangeListener((button, checked) -> {
            if (binding) return;
            setter.set(checked);
            refresh(false);
        });
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleParams.leftMargin = dp(8);
        row.addView(toggle, toggleParams);
        row.setOnClickListener(view -> {
            if (toggle.isEnabled()) toggle.setChecked(!toggle.isChecked());
        });
        list.addView(row, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        result.row = row;
        result.toggle = toggle;
        return result;
    }

    // ==================== strings ====================

    private static final class Strings {
        final String title;
        final String[] backgrounds;
        final String run;
        final String style;
        final String[] presets;
        final String custom;
        final String look;
        final String blur;
        final String refract;
        final String tint;
        final String tintLight;
        final String tintDark;
        final String dispersion;
        final String motion;
        final String drop;
        final String drag;
        final String dragNote;
        final String press;
        final String hideTabLabels;
        final String hideTabLabelsNote;
        final String note;
        final String defaults;
        final String cancel;
        final String apply;
        final String applied;
        final String needs13;
        final String needs12;
        final String[] tabs;
        final String userA;
        final String[] paragraphs;
        final String bold;

        Strings(boolean vi) {
            title = vi ? "Tuỳ chỉnh kính lỏng" : "Customize liquid glass";
            backgrounds = vi ? new String[] { "Ảnh", "Danh sách", "Chữ" } : new String[] { "Photo", "List", "Text" };
            run = vi ? "Nội dung chạy" : "Moving content";
            style = vi ? "Kiểu" : "Style";
            presets = vi
                ? new String[] { "Trong", "Cân bằng", "Mờ", "iOS 27.3 RC", "iOS 26 Nổi" }
                : new String[] { "Clear", "Balanced", "Frosted", "iOS 27.3 RC", "iOS 26 Float" };
            custom = vi ? "Tuỳ chỉnh" : "Custom";
            look = vi ? "Thông số" : "Look";
            blur = vi ? "Độ mờ nền" : "Background blur";
            refract = vi ? "Khúc xạ ở viền" : "Edge refraction";
            tint = vi ? "Độ phủ màu" : "Tint";
            tintLight = vi ? " (giao diện sáng)" : " (light theme)";
            tintDark = vi ? " (giao diện tối)" : " (dark theme)";
            dispersion = vi ? "Ánh cầu vồng ở viền" : "Rainbow edge";
            motion = vi ? "Giọt kính và tương tác" : "Drop and interaction";
            drop = vi ? "Giọt kính dưới mục đang chọn" : "Glass drop under the selected tab";
            drag = vi ? "Kéo giọt kính để chuyển mục" : "Drag the drop to switch tabs";
            dragNote = vi ? "Cần bật giọt kính" : "Needs the glass drop";
            press = vi ? "Hiệu ứng khi nhấn" : "Press effect";
            hideTabLabels = vi ? "Ẩn chữ tiêu đề tab (chỉ hiện icon)" : "Hide tab titles (icons only)";
            hideTabLabelsNote = vi ? "Ẩn chữ Tin nhắn, Cá nhân... để tránh đè lên biểu tượng trên thanh kính lỏng"
                : "Hides bottom tab labels to prevent text overlapping icons on the liquid glass dock";
            note = vi ? "Thay đổi áp dụng ngay cho thanh điều hướng, kính lỏng Chat/Tìm kiếm & thanh lọc tin nhắn."
                : "Changes apply immediately to the navigation bar, Chat/Search glass, and inbox filter bar.";
            defaults = vi ? "Mặc định" : "Default";
            cancel = vi ? "Huỷ" : "Cancel";
            apply = vi ? "Áp dụng" : "Apply";
            applied = vi ? "Đã áp dụng kiểu kính lỏng: " : "Liquid glass style applied: ";
            needs13 = vi ? "Cần Android 13 trở lên" : "Needs Android 13 or later";
            needs12 = vi ? "Cần Android 12 trở lên" : "Needs Android 12 or later";
            tabs = vi ? new String[] { "Tin nhắn", "Danh bạ", "Nhật ký", "Cá nhân" }
                : new String[] { "Messages", "Contacts", "Newsfeed", "Me" };
            userA = vi ? "Người dùng A" : "User A";
            paragraphs = vi ? new String[] {
                "Em có những lúc muốn chậm lại, tìm về một góc yên bình và nghe mưa rơi.",
                "Thanh điều hướng phải đọc được trên mọi đoạn chữ, kể cả khi chữ trôi ngay dưới lớp kính.",
                "Chữ nhỏ bị bẻ cong ở mép viền, đó chính là chất kính lỏng.",
                "Cuộn tiếp để thấy mép kính kéo các dòng chữ lại.",
            } : new String[] {
                "Sometimes I just want to slow down, find a quiet corner and listen to the rain.",
                "The bar should stay readable over any text, even when it scrolls right under the glass.",
                "Tiny letters bend at the rim, that is the liquid look.",
                "Keep scrolling to see the edge pull the lines in.",
            };
            bold = vi ? "chậm lại" : "slow down";
        }
    }

    // ==================== preview backdrop ====================

    /** Sample screen content (feed cards, chat rows or text) drawn in code, with an optional slow scroll. */
    private static final class PreviewBackdrop extends View {
        private static final long SCROLL_MS = 9000;

        private final Strings strings;
        private final int sectionColor;
        private final int surfaceColor;
        private final int textColor;
        private final int lineColor;
        private final int accent;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint namePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint bodyPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float density;

        private int kind = BG_PHOTO;
        private boolean running = true;
        private float offset;
        private float contentHeight;
        private int builtWidth = -1;
        private int builtKind = -1;
        private Shader[] imageShaders;
        private Shader[] avatarShaders;
        private StaticLayout[] layouts;
        private ValueAnimator scroller;

        private static final int[][] PHOTO_COLORS = {
            { 0xFFFFB347, 0xFFFF5E62, 0xFF6A3093 },
            { 0xFF43CEA2, 0xFF185A9D },
            { 0xFFF6D365, 0xFFFDA085, 0xFFE96443 },
        };
        private static final float[][] PHOTO_STOPS = { { 0f, 0.45f, 1f }, { 0f, 1f }, { 0f, 0.6f, 1f } };
        private static final float[] PHOTO_ANGLES = { 160f, 200f, 120f };
        private static final int[][] CARD_AVATARS = {
            { 0xFFFF9A8B, 0xFFFF6A88 }, { 0xFF4FACFE, 0xFF00F2FE }, { 0xFFF6D365, 0xFFFDA085 },
        };
        private static final int[][] ROW_AVATARS = {
            { 0xFFFF9A8B, 0xFFFF6A88 }, { 0xFF7EE8FA, 0xFF4FACFE }, { 0xFFF6D365, 0xFFFDA085 }, { 0xFFA1C4FD, 0xFFC2E9FB },
            { 0xFFD4FC79, 0xFF96E6A1 }, { 0xFFFBC2EB, 0xFFA6C1EE }, { 0xFF84FAB0, 0xFF8FD3F4 },
        };

        PreviewBackdrop(Context context, boolean dark, Strings strings) {
            super(context);
            this.strings = strings;
            density = getResources().getDisplayMetrics().density;
            sectionColor = ZaloUi.section(context, dark);
            surfaceColor = ZaloUi.surface(context, dark);
            textColor = ZaloUi.primaryText(context, dark);
            lineColor = (textColor & 0x00FFFFFF) | 0x38000000;
            accent = ZaloUi.accentColor(dark);
            namePaint.setColor(textColor);
            namePaint.setTextSize(12f * getResources().getDisplayMetrics().scaledDensity);
            namePaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            bodyPaint.setColor(textColor);
            bodyPaint.setTextSize(13f * getResources().getDisplayMetrics().scaledDensity);
        }

        int kind() {
            return kind;
        }

        void setKind(int value) {
            if (kind == value) return;
            kind = value;
            offset = 0f;
            if (scroller != null && scroller.isStarted()) {
                scroller.cancel();
                scroller = null;
                updateScroller();
            }
            invalidate();
        }

        boolean isRunning() {
            return running;
        }

        void setRunning(boolean value) {
            running = value;
            updateScroller();
        }

        void stop() {
            running = false;
            if (scroller != null) scroller.cancel();
            scroller = null;
        }

        private float px(float dp) {
            return dp * density;
        }

        private void updateScroller() {
            if (!running || !isAttachedToWindow()) {
                if (scroller != null && scroller.isRunning()) scroller.pause();
                return;
            }
            if (scroller != null) {
                if (scroller.isPaused()) scroller.resume();
                return;
            }
            ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(SCROLL_MS);
            animator.setInterpolator(new AccelerateDecelerateInterpolator());
            animator.setRepeatMode(ValueAnimator.REVERSE);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.addUpdateListener(animation -> {
                offset = (float) animation.getAnimatedValue() * range();
                invalidate();
            });
            scroller = animator;
            animator.start();
        }

        private float range() {
            return Math.max(0f, contentHeight - getHeight());
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            updateScroller();
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (scroller != null) scroller.cancel();
            scroller = null;
        }

        // ---------- content ----------

        private void build(int width) {
            builtWidth = width;
            builtKind = kind;
            float inner = width - px(24);
            if (kind == BG_PHOTO) {
                imageShaders = new Shader[3];
                avatarShaders = new Shader[3];
                float cardInner = inner - px(16);
                for (int index = 0; index < 3; index++) {
                    imageShaders[index] = cssGradient(cardInner, px(86), PHOTO_ANGLES[index], PHOTO_COLORS[index], PHOTO_STOPS[index]);
                    avatarShaders[index] = cssGradient(px(22), px(22), 135f, CARD_AVATARS[index], null);
                }
                contentHeight = px(10) + 3 * px(156) + 2 * px(8) + px(10);
            } else if (kind == BG_LIST) {
                avatarShaders = new Shader[ROW_AVATARS.length];
                for (int index = 0; index < ROW_AVATARS.length; index++) {
                    avatarShaders[index] = cssGradient(px(32), px(32), 135f, ROW_AVATARS[index], null);
                }
                contentHeight = px(10) + ROW_AVATARS.length * px(46) + (ROW_AVATARS.length - 1) * px(8) + px(10);
            } else {
                int textWidth = Math.max(1, Math.round(inner - px(20)));
                layouts = new StaticLayout[strings.paragraphs.length];
                float height = px(10);
                for (int index = 0; index < layouts.length; index++) {
                    CharSequence text = strings.paragraphs[index];
                    int bold = index == 0 ? strings.paragraphs[0].indexOf(strings.bold) : -1;
                    if (bold >= 0) {
                        SpannableString styled = new SpannableString(text);
                        int end = bold + strings.bold.length();
                        styled.setSpan(new StyleSpan(Typeface.BOLD), bold, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        styled.setSpan(new ForegroundColorSpan(accent), bold, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        text = styled;
                    }
                    layouts[index] = StaticLayout.Builder.obtain(text, 0, text.length(), bodyPaint, textWidth)
                        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                        .setLineSpacing(0f, 1.3f)
                        .build();
                    height += layouts[index].getHeight() + px(16) + (index > 0 ? px(8) : 0f);
                }
                contentHeight = height + px(10);
            }
        }

        /** A CSS linear-gradient(angle, ...) over a w x h box with its origin at 0,0. */
        private static Shader cssGradient(float w, float h, float degrees, int[] colors, float[] stops) {
            double angle = Math.toRadians(degrees);
            float dx = (float) Math.sin(angle);
            float dy = (float) -Math.cos(angle);
            float length = Math.abs(w * dx) + Math.abs(h * dy);
            float cx = w / 2f;
            float cy = h / 2f;
            return new LinearGradient(cx - dx * length / 2f, cy - dy * length / 2f,
                cx + dx * length / 2f, cy + dy * length / 2f, colors, stops, Shader.TileMode.CLAMP);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            canvas.drawColor(sectionColor);
            int width = getWidth();
            if (width <= 0) return;
            if (width != builtWidth || kind != builtKind) build(width);
            offset = Math.min(offset, range());
            int save = canvas.save();
            canvas.translate(px(12), px(10) - offset);
            float inner = width - px(24);
            if (kind == BG_PHOTO) drawCards(canvas, inner);
            else if (kind == BG_LIST) drawRows(canvas, inner);
            else drawText(canvas, inner);
            canvas.restoreToCount(save);
        }

        private void drawCards(Canvas canvas, float inner) {
            String[] names = { strings.userA, "Zalo Video", "Báo Mới" };
            float y = 0f;
            float cardInner = inner - px(16);
            for (int index = 0; index < 3; index++) {
                paint.setShader(null);
                paint.setColor(surfaceColor);
                rect.set(0f, y, inner, y + px(156));
                canvas.drawRoundRect(rect, px(10), px(10), paint);
                float x = px(8);
                float top = y + px(8);
                drawCircle(canvas, x, top, px(22), avatarShaders[index]);
                Paint.FontMetrics metrics = namePaint.getFontMetrics();
                canvas.drawText(names[index], x + px(30), top + px(11) - (metrics.ascent + metrics.descent) / 2f, namePaint);
                top += px(28);
                int save = canvas.save();
                canvas.translate(x, top);
                paint.setShader(imageShaders[index]);
                rect.set(0f, 0f, cardInner, px(86));
                canvas.drawRoundRect(rect, px(8), px(8), paint);
                paint.setShader(null);
                canvas.restoreToCount(save);
                top += px(92);
                drawLine(canvas, x, top, cardInner * 0.85f);
                drawLine(canvas, x, top + px(13), cardInner * 0.55f);
                y += px(156) + px(8);
            }
        }

        private void drawRows(Canvas canvas, float inner) {
            float y = 0f;
            for (int index = 0; index < ROW_AVATARS.length; index++) {
                paint.setShader(null);
                paint.setColor(surfaceColor);
                rect.set(0f, y, inner, y + px(46));
                canvas.drawRoundRect(rect, px(10), px(10), paint);
                drawCircle(canvas, px(8), y + px(7), px(32), avatarShaders[index]);
                float x = px(50);
                float available = inner - x - px(8);
                drawLine(canvas, x, y + px(13), available * (40 + (index * 13) % 35) / 100f);
                drawLine(canvas, x, y + px(25), available * (70 - (index * 7) % 30) / 100f);
                y += px(46) + px(8);
            }
        }

        private void drawText(Canvas canvas, float inner) {
            float y = 0f;
            for (StaticLayout layout : layouts) {
                paint.setShader(null);
                paint.setColor(surfaceColor);
                float height = layout.getHeight() + px(16);
                rect.set(0f, y, inner, y + height);
                canvas.drawRoundRect(rect, px(10), px(10), paint);
                int save = canvas.save();
                canvas.translate(px(10), y + px(8));
                layout.draw(canvas);
                canvas.restoreToCount(save);
                y += height + px(8);
            }
        }

        private void drawCircle(Canvas canvas, float left, float top, float size, Shader shader) {
            int save = canvas.save();
            canvas.translate(left, top);
            paint.setShader(shader);
            canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint);
            paint.setShader(null);
            canvas.restoreToCount(save);
        }

        private void drawLine(Canvas canvas, float left, float top, float width) {
            paint.setShader(null);
            paint.setColor(lineColor);
            rect.set(left, top, left + Math.max(0f, width), top + px(7));
            canvas.drawRoundRect(rect, px(3.5f), px(3.5f), paint);
        }
    }

    // ==================== stand-in tab bar ====================

    /**
     * The shape GlassTabIndicator reads: a container holding a LinearLayout of tabs where the selected
     * tab is wider (weight 1.7 against 1, animated), and a tab's click selects it.
     */
    private static final class FakeTabBar extends FrameLayout {
        private final LinearLayout row;
        private final FakeTab[] tabs;
        private int selected = INITIAL_TAB;
        private ValueAnimator animator;

        FakeTabBar(Context context, String[] labels, int textColor, int accent) {
            super(context);
            row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            int pad = ZaloUi.px(context, 4);
            row.setPadding(pad, 0, pad, 0);
            tabs = new FakeTab[labels.length];
            for (int index = 0; index < labels.length; index++) {
                int tab = index;
                tabs[index] = new FakeTab(context, index, labels[index], textColor, accent);
                tabs[index].setProgress(index == selected ? 1f : 0f);
                tabs[index].setOnClickListener(view -> select(tab));
                row.addView(tabs[index], new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, index == selected ? SELECTED_WEIGHT : 1f));
            }
            addView(row, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        void setHideLabels(boolean hide) {
            for (FakeTab tab : tabs) tab.setHideLabel(hide);
        }

        void select(int index) {
            if (index == selected) return;
            selected = index;
            if (animator != null) animator.cancel();
            float[] from = new float[tabs.length];
            for (int tab = 0; tab < tabs.length; tab++) from[tab] = tabs[tab].progress;
            ValueAnimator animation = ValueAnimator.ofFloat(0f, 1f);
            animation.setDuration(300);
            animation.setInterpolator(new PathInterpolator(0.4f, 0f, 0.2f, 1f));
            animation.addUpdateListener(update -> {
                float fraction = (float) update.getAnimatedValue();
                for (int tab = 0; tab < tabs.length; tab++) {
                    float target = tab == selected ? 1f : 0f;
                    float progress = from[tab] + (target - from[tab]) * fraction;
                    tabs[tab].setProgress(progress);
                    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) tabs[tab].getLayoutParams();
                    params.weight = 1f + (SELECTED_WEIGHT - 1f) * progress;
                }
                row.requestLayout();
            });
            animator = animation;
            animation.start();
        }
    }

    /** One tab: a line icon, and the label under it in Zalo blue as the tab becomes selected. */
    private static final class FakeTab extends View {
        private final int kind;
        private final String label;
        private final int textColor;
        private final int accent;
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint labelPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();
        float progress;
        boolean hideLabel;

        FakeTab(Context context, int kind, String label, int textColor, int accent) {
            super(context);
            this.kind = kind;
            this.label = label;
            this.textColor = textColor;
            this.accent = accent;
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            labelPaint.setTextSize(10f * getResources().getDisplayMetrics().scaledDensity);
            labelPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            labelPaint.setTextAlign(Paint.Align.CENTER);
            setClickable(true);
            setContentDescription(label);
        }

        void setProgress(float value) {
            if (progress == value) return;
            progress = value;
            invalidate();
        }

        void setHideLabel(boolean hide) {
            if (hideLabel == hide) return;
            hideLabel = hide;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float density = getResources().getDisplayMetrics().density;
            int color = blend(textColor, accent, progress);
            float icon = 20f * density;
            Paint.FontMetrics metrics = labelPaint.getFontMetrics();
            float labelHeight = metrics.descent - metrics.ascent;
            float cx = getWidth() / 2f;
            float effectiveProgress = hideLabel ? 0f : progress;
            float iconTop = (getHeight() - icon) / 2f - (labelHeight + density) / 2f * effectiveProgress;
            int save = canvas.save();
            canvas.translate(cx - icon / 2f, iconTop);
            float scale = icon / 24f;
            canvas.scale(scale, scale);
            stroke.setColor(color);
            stroke.setStrokeWidth(1.6f);
            drawIcon(canvas);
            canvas.restoreToCount(save);
            if (!hideLabel && progress > 0.01f) {
                labelPaint.setColor(color);
                labelPaint.setAlpha(Math.round(255 * progress));
                CharSequence text = TextUtils.ellipsize(label, labelPaint, Math.max(0f, getWidth() - 4f * density),
                    TextUtils.TruncateAt.END);
                canvas.drawText(text, 0, text.length(), cx, iconTop + icon + density - metrics.ascent, labelPaint);
            }
        }

        /** The prototype's 24-unit line icons: chat bubble, contact card, feed, person. */
        private void drawIcon(Canvas canvas) {
            path.reset();
            if (kind == 0) {
                path.moveTo(4f, 5f);
                path.lineTo(20f, 5f);
                path.lineTo(20f, 16f);
                path.lineTo(9f, 16f);
                path.lineTo(5f, 19f);
                path.lineTo(5f, 16f);
                path.lineTo(4f, 16f);
                path.close();
                path.moveTo(8f, 9.5f);
                path.lineTo(16f, 9.5f);
                path.moveTo(8f, 12.5f);
                path.lineTo(13f, 12.5f);
                canvas.drawPath(path, stroke);
            } else if (kind == 1) {
                rect.set(5f, 3.5f, 19f, 20.5f);
                canvas.drawRoundRect(rect, 2f, 2f, stroke);
                canvas.drawCircle(12f, 10f, 2.6f, stroke);
                path.moveTo(8f, 17f);
                path.cubicTo(8.7f, 15f, 10.2f, 14f, 12f, 14f);
                path.cubicTo(13.8f, 14f, 15.3f, 15f, 16f, 17f);
                canvas.drawPath(path, stroke);
            } else if (kind == 2) {
                rect.set(3.5f, 5f, 20.5f, 19f);
                canvas.drawRoundRect(rect, 2f, 2f, stroke);
                stroke.setStyle(Paint.Style.FILL);
                canvas.drawCircle(7.5f, 10f, 1f, stroke);
                stroke.setStyle(Paint.Style.STROKE);
                path.moveTo(10.5f, 10f);
                path.lineTo(16.5f, 10f);
                path.moveTo(3.5f, 13.5f);
                path.lineTo(20.5f, 13.5f);
                canvas.drawPath(path, stroke);
            } else {
                canvas.drawCircle(12f, 8f, 3.6f, stroke);
                path.moveTo(4.5f, 20f);
                path.cubicTo(5.3f, 16.2f, 8.4f, 14f, 12f, 14f);
                path.cubicTo(15.6f, 14f, 18.7f, 16.2f, 19.5f, 20f);
                canvas.drawPath(path, stroke);
            }
        }

        private static int blend(int from, int to, float ratio) {
            int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * ratio);
            int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * ratio);
            int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * ratio);
            return 0xFF000000 | (r << 16) | (g << 8) | b;
        }
    }
}
