package dev.abotmaker.ramblerenhancements;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.Locale;

/** Live-previewed customization dialogs for the standalone Rambler Waveform settings screen. */
final class RamblerWaveformDialogs {
    private static final String TAG = "RamblerWaveform";
    private static final int COLOR_TILE_HEIGHT_DP = 132, MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final String[] AI_THEME_VALUES = {
            RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR, RamblerWaveformSettings.LISTENING_CLAUDE_SPARK,
            RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, RamblerWaveformSettings.LISTENING_SIRI_AURA, RamblerWaveformSettings.LISTENING_LIQUID_GLASS
    };
    private static final String[] AI_THEME_LABELS = {"Perplexity", "Claude", "Gemini", "Siri Aura", "Glass"};
    private static final String[] CLASSIC_LISTEN_VALUES = {
            RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
            RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, RamblerWaveformSettings.LISTENING_SPECTRUM_BARS,
            RamblerWaveformSettings.LISTENING_AURORA_WAVE, RamblerWaveformSettings.LISTENING_VOICE_FILAMENT,
            RamblerWaveformSettings.LISTENING_PARTICLE_STREAM, RamblerWaveformSettings.LISTENING_STOCK, RamblerWaveformSettings.LISTENING_STOCK_GRADIENT
    };
    private static final String[] CLASSIC_LISTEN_LABELS = {"Dot Scope", "Dot Wave", "Ribbon", "EQ Bars", "Aurora", "Filament", "Embers", "Stock", "Gradient"};
    private static final String[] CLASSIC_PROC_VALUES = {
            RamblerWaveformSettings.PROCESSING_FLOW, RamblerWaveformSettings.PROCESSING_PULSE, RamblerWaveformSettings.PROCESSING_SWEEP,
            RamblerWaveformSettings.PROCESSING_COMET_ORBIT, RamblerWaveformSettings.PROCESSING_THINKING_WAVE,
            RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE, RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER
    };
    private static final String[] CLASSIC_PROC_LABELS = {"Flow", "Pulse", "Sweep", "Orbit", "Thinking", "Ripple", "Prism"};
    private static final float[] TUNING_MINS = {RamblerWaveformSettings.MIN_DOT_SPACING_DP, RamblerWaveformSettings.MIN_GLOW_INTENSITY, RamblerWaveformSettings.MIN_VOICE_RESPONSE};
    private static final float[] TUNING_MAXS = {RamblerWaveformSettings.MAX_DOT_SPACING_DP, RamblerWaveformSettings.MAX_GLOW_INTENSITY, RamblerWaveformSettings.MAX_VOICE_RESPONSE};
    private static final float[] TUNING_DEFAULTS = {RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP, RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY, RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE};
    private static final String[] TUNING_TITLES = {"Dot spacing", "Glow", "Voice response"};

    interface SelectionConsumer { void accept(String value); }
    interface TuningConsumer { void accept(String glowLook, float dotSpacingDp, float glowIntensity, float voiceResponse); }
    private interface IntConsumer { void accept(int value); }
    private RamblerWaveformDialogs() {}

    static AlertDialog showAnimationChoiceDialog(Context ctx, String title, String whenCaption, String[] labels, String[] descriptions,
            String[] values, String currentValue, RamblerWaveformSettings.SettingsSnapshot baseSnap, boolean isProc, SelectionConsumer consumer) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(ctx)) return null;
        String[] selected = {currentValue}; HexDotScopeSimulation.Stage stage = isProc ? HexDotScopeSimulation.Stage.PROCESSING : HexDotScopeSimulation.Stage.RECORDING;
        LinearLayout container = newLinear(ctx, false, 0, 0, 0, 0), header = newLinear(ctx, false, 18, 8, 18, 6), root = newLinear(ctx, false, 18, 4, 18, 8);
        RamblerWaveformSettings.SettingsSnapshot init = snapshotForAnimationChoice(baseSnap, selected[0], isProc);
        RamblerWaveformPreviewView preview = addPreview(ctx, header, init, stage, 72, 0, 0, 8);
        TextView activeTitle = styledLabel(ctx, lookup(values, labels, selected[0], selected[0]), 14.5f, palette(ctx).primary, true, 0);
        header.addView(activeTitle, matchWrap(ctx, 0, 2));
        TextView activeDesc = styledLabel(ctx, lookup(values, descriptions, selected[0], whenCaption), 12f, palette(ctx).secondary, false, 2);
        header.addView(activeDesc, matchWrap(ctx, 0, 0));
        container.addView(header, matchWrap(ctx, 0, 0));

        String nCol = gridPreviewColorSpec(isProc ? init.getProcessingColorValue() : init.getListeningColorValue());
        RamblerFullAreaStyleGridView styleGrid = new RamblerFullAreaStyleGridView(ctx);
        styleGrid.setSelectionState(RamblerWaveformSettings.isFullAreaStyle(selected[0]) ? selected[0] : null, nCol, isProc);
        addSectionGrid(ctx, root, "Full-Area Studio (15)", styleGrid, 12);
        RamblerVisualStyleGridView aiGrid = new RamblerVisualStyleGridView(ctx, AI_THEME_VALUES, AI_THEME_LABELS, 5, isProc, "AI Themes animation style grid");
        aiGrid.setSelectionState(contains(AI_THEME_VALUES, selected[0]) ? selected[0] : null, nCol);
        addSectionGrid(ctx, root, "AI Themes (5)", aiGrid, 12);
        String[] cVals = isProc ? CLASSIC_PROC_VALUES : CLASSIC_LISTEN_VALUES, cLabels = isProc ? CLASSIC_PROC_LABELS : CLASSIC_LISTEN_LABELS;
        RamblerVisualStyleGridView classicGrid = new RamblerVisualStyleGridView(ctx, cVals, cLabels, isProc ? 4 : 5, isProc, "Classic animation style grid");
        classicGrid.setSelectionState(contains(cVals, selected[0]) ? selected[0] : null, nCol);
        addSectionGrid(ctx, root, isProc ? "Classic Visualizers (7)" : "Classic & Stock (9)", classicGrid, 4);

        RamblerFullAreaStyleGridView.OnStyleSelectedListener onPick = ch -> runSafely("preview visual animation choice", () -> {
            selected[0] = ch; RamblerWaveformSettings.SettingsSnapshot next = snapshotForAnimationChoice(baseSnap, ch, isProc);
            String nc = gridPreviewColorSpec(isProc ? next.getProcessingColorValue() : next.getListeningColorValue());
            styleGrid.setSelectionState(RamblerWaveformSettings.isFullAreaStyle(ch) ? ch : null, nc, isProc);
            aiGrid.setSelectionState(contains(AI_THEME_VALUES, ch) ? ch : null, nc); classicGrid.setSelectionState(contains(cVals, ch) ? ch : null, nc);
            activeTitle.setText(lookup(values, labels, ch, ch)); activeDesc.setText(lookup(values, descriptions, ch, whenCaption)); preview.setPreviewState(next, stage);
        });
        styleGrid.setOnStyleSelectedListener(onPick); aiGrid.setOnStyleSelectedListener(onPick); classicGrid.setOnStyleSelectedListener(onPick);
        ScrollView scroll = new ScrollView(ctx); scroll.addView(root); container.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        return showDialog(ctx, title, container, false, "Save", (d, w) -> runSafely("save animation choice", () -> consumer.accept(selected[0])), null);
    }

    static AlertDialog showTuningDialog(Context ctx, RamblerWaveformSettings.SettingsSnapshot baseSnap, TuningConsumer consumer) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(ctx)) return null;
        RamblerWaveformSettings.SettingsSnapshot init = baseSnap == null ? RamblerWaveformSettings.defaultSnapshot() : baseSnap;
        RamblerWaveformSettings.SettingsSnapshot prevBase = init.isGboardDefault() ? init.withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE) : init;
        String[] glowLook = {init.getGlowLook()};
        float[] vals = {init.getDotSpacingDp(), init.getGlowIntensity(), init.getVoiceResponse()};
        LinearLayout root = newLinear(ctx, false, 18, 8, 18, 4);
        RamblerWaveformPreviewView preview = addPreview(ctx, root, prevBase, HexDotScopeSimulation.Stage.RECORDING, 56, 0, 0, 8);
        root.addView(styledLabel(ctx, "Applies live to both Listening and Processing animations.", 12f, palette(ctx).secondary, false, 0));
        root.addView(styledLabel(ctx, "Glow style", 13f, palette(ctx).primary, true, 0));

        LinearLayout lookRow = newLinear(ctx, true, 0, 0, 0, 0); root.addView(lookRow, matchWrap(ctx, 6, 12));
        LinearLayout stripCard = optionCard(ctx, "Strip trace", "Glow under lit dots and bars.", RamblerWaveformSettings.GLOW_LOOK_STRIP.equals(glowLook[0]));
        LinearLayout iosCard = optionCard(ctx, "iOS halo", "Soft side edge lobes and outer halo glow.", RamblerWaveformSettings.GLOW_LOOK_IOS_HALO.equals(glowLook[0]));
        LinearLayout.LayoutParams lpL = new LinearLayout.LayoutParams(0, WRAP, 1f), lpR = new LinearLayout.LayoutParams(0, WRAP, 1f);
        lpL.setMarginEnd(dp(ctx, 4)); lpR.setMarginStart(dp(ctx, 4)); lookRow.addView(stripCard, lpL); lookRow.addView(iosCard, lpR);

        Runnable refreshPrev = () -> preview.setPreviewState(prevBase.withTuning(glowLook[0], vals[0], vals[1], vals[2]), null);
        Runnable refreshLooks = () -> { boolean st = RamblerWaveformSettings.GLOW_LOOK_STRIP.equals(glowLook[0]); setCardSelected(ctx, stripCard, st); setCardSelected(ctx, iosCard, !st); };
        stripCard.setOnClickListener(v -> runSafely("select strip look", () -> { glowLook[0] = RamblerWaveformSettings.GLOW_LOOK_STRIP; refreshLooks.run(); refreshPrev.run(); }));
        iosCard.setOnClickListener(v -> runSafely("select iOS look", () -> { glowLook[0] = RamblerWaveformSettings.GLOW_LOOK_IOS_HALO; refreshLooks.run(); refreshPrev.run(); }));

        TextView[] titles = new TextView[3]; SeekBar[] bars = new SeekBar[3];
        for (int i = 0; i < 3; i++) {
            final int idx = i; titles[i] = label(ctx, fmtTuning(idx, vals[idx]));
            bars[i] = addTenthSlider(ctx, root, titles[i], TUNING_MINS[i], TUNING_MAXS[i], vals[i], p -> {
                vals[idx] = clampTuning(idx, TUNING_MINS[idx] + p * 0.1f); titles[idx].setText(fmtTuning(idx, vals[idx])); refreshPrev.run();
            });
        }
        AlertDialog dialog = showDialog(ctx, "Glow & motion tuning", root, true, "Save",
                (d, w) -> runSafely("save tuning", () -> consumer.accept(glowLook[0], vals[0], vals[1], vals[2])), "Reset");
        dialog.setOnShowListener(ignored -> runSafely("bind reset", () -> dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> runSafely("reset tuning", () -> {
            glowLook[0] = RamblerWaveformSettings.DEFAULT_GLOW_LOOK; refreshLooks.run();
            for (int i = 0; i < 3; i++) { vals[i] = TUNING_DEFAULTS[i]; bars[i].setProgress(Math.round((vals[i] - TUNING_MINS[i]) * 10f)); titles[i].setText(fmtTuning(i, vals[i])); }
            refreshPrev.run();
        }))));
        return dialog;
    }

    static AlertDialog showPaletteDialog(Context ctx, String title, String[] labels, String[] summaries, String[] values,
            String currentSelection, RamblerWaveformSettings.SettingsSnapshot snap, boolean isProc, Runnable customAction, SelectionConsumer consumer) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(ctx)) return null;
        LinearLayout root = newLinear(ctx, false, 12, 8, 12, 8);
        RamblerWaveformSettings.SettingsSnapshot ps = snap != null && snap.isGboardDefault() ? snap.withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE) : snap;
        addPreview(ctx, root, ps, isProc ? HexDotScopeSimulation.Stage.PROCESSING : HexDotScopeSimulation.Stage.RECORDING, 56, 4, 4, 10);
        GridLayout grid = new GridLayout(ctx); grid.setColumnCount(3); AlertDialog[] holder = new AlertDialog[1];
        for (int i = 0; i < values.length; i++) {
            final String value = values[i]; boolean isCustom = RamblerWaveformSettings.COLOR_SELECTION_CUSTOM.equals(value);
            LinearLayout tile = colorTile(ctx, labels[i], summaries[i], value, isCustom, isProc, value.equals(currentSelection));
            tile.setOnClickListener(v -> runSafely("select color", () -> {
                if (holder[0] != null) holder[0].dismiss();
                if (isCustom) new Handler(Looper.getMainLooper()).post(() -> runSafely("open custom color picker", customAction));
                else consumer.accept(value);
            }));
            GridLayout.LayoutParams gp = new GridLayout.LayoutParams(); gp.width = 0; gp.height = dp(ctx, COLOR_TILE_HEIGHT_DP);
            gp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f); gp.setMargins(dp(ctx, 4), dp(ctx, 4), dp(ctx, 4), dp(ctx, 4)); grid.addView(tile, gp);
        }
        root.addView(grid);
        return holder[0] = showDialog(ctx, title, root, true, null, null, null);
    }

    static AlertDialog showColorPickerDialog(Context ctx, String title, String initialValue, RamblerWaveformSettings.SettingsSnapshot baseSnap, boolean isProc, SelectionConsumer consumer) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(ctx)) return null;
        int initColor = parseColorOrDefault(initialValue, isProc); int[] alpha = {Color.alpha(initColor)}; boolean[] syncing = {false};
        LinearLayout content = newLinear(ctx, false, 24, 8, 24, 0);
        RamblerWaveformPreviewView preview = addPreview(ctx, content, snapshotWithColor(baseSnap, formatColor(initColor), isProc),
                isProc ? HexDotScopeSimulation.Stage.PROCESSING : HexDotScopeSimulation.Stage.RECORDING, 52, 0, 0, 12);
        HsvColorPickerView picker = new HsvColorPickerView(ctx); picker.setColor(initColor); content.addView(picker, new LinearLayout.LayoutParams(MATCH, dp(ctx, 224)));
        content.addView(label(ctx, "Opacity"), matchWrap(ctx, 12, 0));
        SeekBar alphaBar = new SeekBar(ctx); alphaBar.setMax(255); alphaBar.setProgress(alpha[0]); alphaBar.setMinimumHeight(dp(ctx, 48)); content.addView(alphaBar);
        content.addView(label(ctx, "Hex color (#RRGGBB or #AARRGGBB)"));
        EditText input = new EditText(ctx); input.setSingleLine(true); input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        input.setHint("#DBD4C4"); input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(9)}); input.setText(formatColor(initColor)); input.setSelectAllOnFocus(true);
        input.setMinimumHeight(dp(ctx, 48)); content.addView(input);

        Runnable sync = () -> runSafely("sync color picker", () -> {
            if (syncing[0]) return; syncing[0] = true;
            try { int rgb = picker.getColor(); String hex = formatColor(Color.argb(alpha[0], Color.red(rgb), Color.green(rgb), Color.blue(rgb))); input.setText(hex); input.setSelection(input.length()); preview.setPreviewState(snapshotWithColor(baseSnap, hex, isProc), null); }
            finally { syncing[0] = false; }
        });
        picker.setListener(ignored -> sync.run()); alphaBar.setOnSeekBarChangeListener(seekListener(p -> { alpha[0] = p; sync.run(); }));
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                runSafely("apply hex color", () -> {
                    Integer parsed = syncing[0] ? null : RamblerWaveformSettings.tryParseArgb(s == null ? null : s.toString()); if (parsed == null) return; syncing[0] = true;
                    try { alpha[0] = Color.alpha(parsed); alphaBar.setProgress(alpha[0]); picker.setColor(parsed); preview.setPreviewState(snapshotWithColor(baseSnap, formatColor(parsed), isProc), null); }
                    finally { syncing[0] = false; }
                });
            }
        });
        AlertDialog dialog = showDialog(ctx, title, content, true, "Save", null, null);
        dialog.setOnShowListener(ignored -> runSafely("init color save button", () -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> runSafely("save custom color", () -> {
            String norm = RamblerWaveformSettings.tryNormalizeColorHex(input.getText().toString());
            if (norm == null) { input.setError("Enter a 6- or 8-digit hex color (e.g. #DBD4C4)"); return; }
            consumer.accept(norm); dialog.dismiss();
        }))));
        return dialog;
    }

    static RamblerWaveformSettings.SettingsSnapshot snapshotForAnimationChoice(RamblerWaveformSettings.SettingsSnapshot base, String value, boolean isProc) {
        RamblerWaveformSettings.SettingsSnapshot res = base == null ? RamblerWaveformSettings.defaultSnapshot() : base;
        String curCol = isProc ? res.getProcessingColorValue() : res.getListeningColorValue(), brandCol = RamblerWaveformSettings.brandColorForStyle(value);
        if (brandCol != null && (RamblerWaveformSettings.isHexDefault(curCol) || RamblerWaveformSettings.isBrandColor(curCol))) res = res.withColor(brandCol, isProc);
        else if (RamblerWaveformSettings.isFullAreaStyle(value) && RamblerWaveformSettings.isBrandColor(curCol)) res = res.withColor(RamblerWaveformSettings.COLOR_HEX_DEFAULT, isProc);
        return isProc ? (res.isGboardDefault() ? res.withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE) : res).withProcessingStyle(value) : res.withListeningStyle(value);
    }
    static String gridPreviewColorSpec(String c) { return RamblerWaveformSettings.isBrandColor(c) ? RamblerWaveformSettings.COLOR_HEX_DEFAULT : RamblerWaveformSettings.normalizeColorValue(c); }
    static Drawable colorBadgeDrawable(Context ctx, String c, boolean isProc, boolean sel) {
        String brandId = RamblerWaveformSettings.brandIdForColor(c);
        if (RamblerWaveformSettings.isHexDefault(c)) return swatchDrawable(ctx, isProc ? RamblerWaveformSettings.PRESET_AGENT_BLUE : RamblerWaveformSettings.PRESET_PEARL, sel);
        if (RamblerWaveformSettings.isThemeAuto(c)) return swatchDrawable(ctx, String.format(Locale.ROOT, "#%06X", RamblerWaveformPrimitives.resolveThemeAccent(ctx) & 0xFFFFFF), sel);
        return brandId != null ? brandSwatchDrawable(ctx, RamblerWaveformPrimitives.brandSpecOrGemini(brandId).swatchColors, sel) : swatchDrawable(ctx, c, sel);
    }
    static RamblerWaveformSettings.SettingsSnapshot snapshotWithColor(RamblerWaveformSettings.SettingsSnapshot base, String hex, boolean isProc) {
        RamblerWaveformSettings.SettingsSnapshot res = base == null ? RamblerWaveformSettings.defaultSnapshot() : base;
        return (res.isGboardDefault() ? res.withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE) : res).withColor(hex, isProc);
    }

    private static AlertDialog showDialog(Context ctx, String title, View v, boolean scroll, String posLbl, DialogInterface.OnClickListener pos, String neutLbl) {
        View body = v; if (scroll) { ScrollView sv = new ScrollView(ctx); sv.addView(v); body = sv; }
        AlertDialog.Builder b = new AlertDialog.Builder(ctx).setTitle(title).setView(body).setNegativeButton("Cancel", null);
        if (posLbl != null) b.setPositiveButton(posLbl, pos);
        if (neutLbl != null) b.setNeutralButton(neutLbl, null);
        return RamblerEnhancementsActivity.showTrackedDialog(ctx, b.create());
    }
    private static void addSectionGrid(Context ctx, LinearLayout root, String title, View grid, int bottomDp) { root.addView(styledLabel(ctx, title, 13f, palette(ctx).primary, true, 0), matchWrap(ctx, 0, 6)); root.addView(grid, matchWrap(ctx, 0, bottomDp)); }
    private static boolean contains(String[] vals, String t) { if (vals != null && t != null) for (String v : vals) if (t.equals(v)) return true; return false; }
    private static String lookup(String[] k, String[] v, String key, String fb) { if (k != null && v != null && key != null) for (int i = 0; i < k.length && i < v.length; i++) if (key.equals(k[i])) return v[i]; return fb == null ? "" : fb; }

    private static LinearLayout colorTile(Context ctx, String labelText, String summary, String value, boolean custom, boolean isProc, boolean selected) {
        LinearLayout tile = newLinear(ctx, false, 8, 10, 8, 10); tile.setGravity(Gravity.CENTER_HORIZONTAL); tile.setMinimumHeight(dp(ctx, COLOR_TILE_HEIGHT_DP));
        tile.setClickable(true); tile.setFocusable(true); setCardSelected(ctx, tile, selected);
        TextView sw = new TextView(ctx); sw.setGravity(Gravity.CENTER); sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        Palette pal = palette(ctx); String brandId = RamblerWaveformSettings.brandIdForColor(value);
        if (custom && (summary == null || summary.isEmpty())) { sw.setText("+"); sw.setTextColor(pal.primary); sw.setBackground(swatchDrawable(ctx, null, selected)); }
        else if (RamblerWaveformSettings.COLOR_HEX_DEFAULT.equals(value)) { sw.setText("S"); sw.setTextColor(0xFF161B22); sw.setBackground(swatchDrawable(ctx, isProc ? RamblerWaveformSettings.PRESET_AGENT_BLUE : RamblerWaveformSettings.PRESET_PEARL, selected)); }
        else if (RamblerWaveformSettings.COLOR_THEME_AUTO.equals(value)) { sw.setText("A"); sw.setTextColor(pal.primary); sw.setBackground(swatchDrawable(ctx, null, selected)); }
        else if (brandId != null) {
            sw.setText(RamblerWaveformSettings.THEME_PACK_GEMINI.equals(brandId) ? "\u2726" : RamblerWaveformSettings.THEME_PACK_CLAUDE.equals(brandId) ? "\u2733" : RamblerWaveformSettings.THEME_PACK_PERPLEXITY.equals(brandId) ? "\u25ce" : "\u25c8");
            sw.setTextColor(Color.WHITE); sw.setBackground(brandSwatchDrawable(ctx, RamblerWaveformPrimitives.brandSpecOrGemini(brandId).swatchColors, selected));
        } else sw.setBackground(swatchDrawable(ctx, custom ? summary : value, selected));
        tile.addView(sw, new LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 48)));
        TextView tv = label(ctx, labelText); tv.setGravity(Gravity.CENTER); tile.addView(tv, matchWrap(ctx, 8, 0));
        TextView sub = styledLabel(ctx, summary == null ? "" : summary, 11f, pal.secondary, false, 2); sub.setGravity(Gravity.CENTER); tile.addView(sub); return tile;
    }

    private static LinearLayout newLinear(Context ctx, boolean horiz, int s, int t, int e, int b) {
        LinearLayout ll = new LinearLayout(ctx); ll.setOrientation(horiz ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        if ((s | t | e | b) != 0) ll.setPaddingRelative(dp(ctx, s), dp(ctx, t), dp(ctx, e), dp(ctx, b)); return ll;
    }
    private static LinearLayout.LayoutParams matchWrap(Context ctx, int topDp, int botDp) { LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP); lp.topMargin = dp(ctx, topDp); lp.bottomMargin = dp(ctx, botDp); return lp; }
    private static RamblerWaveformPreviewView addPreview(Context ctx, LinearLayout p, RamblerWaveformSettings.SettingsSnapshot s, HexDotScopeSimulation.Stage st, int hDp, int lDp, int tDp, int bDp) {
        RamblerWaveformPreviewView v = new RamblerWaveformPreviewView(ctx); v.setPreviewState(s, st);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, dp(ctx, hDp)); lp.setMargins(dp(ctx, lDp), dp(ctx, tDp), dp(ctx, lDp), dp(ctx, bDp)); p.addView(v, lp); return v;
    }
    private static LinearLayout optionCard(Context ctx, String title, String desc, boolean sel) {
        LinearLayout c = newLinear(ctx, false, 10, 9, 10, 9); c.setClickable(true); c.setFocusable(true); setCardSelected(ctx, c, sel);
        c.addView(styledLabel(ctx, title, 13f, palette(ctx).primary, true, 0)); c.addView(styledLabel(ctx, desc, 11f, palette(ctx).secondary, false, 0), matchWrap(ctx, 2, 0)); return c;
    }
    private static void setCardSelected(Context ctx, View card, boolean sel) { card.setSelected(sel); card.setBackground(tileBackground(ctx, sel)); }
    private static SeekBar addTenthSlider(Context ctx, LinearLayout root, TextView tv, float min, float max, float cur, IntConsumer cb) {
        root.addView(tv); SeekBar bar = new SeekBar(ctx); bar.setMax(Math.round((max - min) * 10f)); bar.setProgress(Math.round((cur - min) * 10f));
        bar.setMinimumHeight(dp(ctx, 42)); bar.setOnSeekBarChangeListener(seekListener(cb)); root.addView(bar); return bar;
    }
    private static SeekBar.OnSeekBarChangeListener seekListener(IntConsumer cb) {
        return new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean u) { runSafely("handle slider", () -> cb.accept(p)); }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        };
    }
    private static float clampTuning(int idx, float v) { return idx == 0 ? RamblerWaveformSettings.clampDotSpacingDp(v) : idx == 1 ? RamblerWaveformSettings.clampGlowIntensity(v) : RamblerWaveformSettings.clampVoiceResponse(v); }
    private static String fmtTuning(int idx, float v) { return String.format(Locale.US, idx == 0 ? "%s: %.1f dp" : "%s: %.1fx", TUNING_TITLES[idx], v); }
    static TextView label(Context ctx, String text) { return styledLabel(ctx, text, 13f, palette(ctx).primary, false, 0); }
    private static TextView styledLabel(Context ctx, String text, float sp, int color, boolean bold, int lines) {
        TextView v = new TextView(ctx); v.setText(text); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD); if (lines > 0) { v.setMinLines(lines); v.setMaxLines(lines); } return v;
    }
    static Drawable tileBackground(Context ctx, boolean selected) {
        Palette pal = palette(ctx); GradientDrawable content = new GradientDrawable(), mask = new GradientDrawable();
        content.setColor(selected ? pal.selected : pal.surface); content.setCornerRadius(dp(ctx, 16)); content.setStroke(dp(ctx, selected ? 2 : 1), selected ? pal.accent : pal.stroke);
        mask.setColor(Color.WHITE); mask.setCornerRadius(dp(ctx, 16)); return new RippleDrawable(ColorStateList.valueOf(pal.pressed), content, mask);
    }
    private static Drawable swatchDrawable(Context ctx, String hex, boolean sel) {
        Palette pal = palette(ctx); GradientDrawable d = new GradientDrawable(); d.setShape(GradientDrawable.OVAL);
        Integer p = hex == null ? null : RamblerWaveformSettings.tryParseArgb(hex); d.setColor(p == null ? pal.surfaceAlt : p); d.setStroke(dp(ctx, sel ? 3 : 1), sel ? pal.accent : pal.stroke); return d;
    }
    private static Drawable brandSwatchDrawable(Context ctx, int[] cols, boolean sel) {
        Palette pal = palette(ctx); GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, cols);
        d.setShape(GradientDrawable.OVAL); d.setStroke(dp(ctx, sel ? 3 : 1), sel ? pal.accent : pal.stroke); return d;
    }
    private static void runSafely(String op, Runnable r) { if (r != null) try { r.run(); } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to " + op, t); } }
    private static int parseColorOrDefault(String v, boolean proc) { Integer p = RamblerWaveformSettings.tryParseArgb(v); return p != null ? p : Color.parseColor(proc ? RamblerWaveformSettings.DEFAULT_CUSTOM_PROCESSING_HEX : RamblerWaveformSettings.DEFAULT_CUSTOM_LISTENING_HEX); }
    private static String formatColor(int c) { return Color.alpha(c) == 255 ? String.format(Locale.ROOT, "#%02X%02X%02X", Color.red(c), Color.green(c), Color.blue(c)) : String.format(Locale.ROOT, "#%08X", c); }
    static int dp(Context ctx, int value) { return Math.round(value * ctx.getResources().getDisplayMetrics().density); }
    static Palette palette(Context ctx) {
        return RamblerWaveformPrimitives.isDarkMode(ctx)
                ? new Palette(0xFF0E1117, 0xFFF3F5F8, 0xFFAAB3C0, 0xFF121821, 0xFF161B22, 0x1FFFFFFF, 0xFF172554, 0xFF8AB4F8, 0x1F8AB4F8)
                : new Palette(0xFFF6F7FB, 0xFF101828, 0xFF5F6B7A, 0xFFEEF3FB, Color.WHITE, 0x140F172A, 0xFFE8F0FE, 0xFF1A73E8, 0x141A73E8);
    }
    static final class Palette {
        final int background, primary, secondary, surfaceAlt, surface, stroke, selected, accent, pressed;
        Palette(int bg, int pri, int sec, int sAlt, int surf, int strk, int sel, int acc, int pres) {
            background = bg; primary = pri; secondary = sec; surfaceAlt = sAlt; surface = surf; stroke = strk; selected = sel; accent = acc; pressed = pres;
        }
    }

    private static final class HsvColorPickerView extends View {
        interface Listener { void onColorChanged(int color); }
        private static final int[] HUE_COLORS = {Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED};
        private final Paint paint = RamblerWaveformPrimitives.newFillPaint(), indicatorPaint = RamblerWaveformPrimitives.newStrokePaint(0f);
        private final RectF plane = new RectF(), hue = new RectF();
        private final float density;
        private final float[] hsv = {38f, 0.11f, 0.86f}, hueScratch = {0f, 1f, 1f};
        private Shader hueShader, valueShader, planeShader;
        private int cachedHueColor; private Listener listener; private boolean draggingHue, draggingPlane;

        HsvColorPickerView(Context ctx) { super(ctx); density = ctx.getResources().getDisplayMetrics().density; setClickable(true); setFocusable(true); setMinimumHeight(dp(224)); }
        void setColor(int c) { Color.colorToHSV(c, hsv); invalidate(); }
        int getColor() { return Color.HSVToColor(hsv); }
        void setListener(Listener l) { listener = l; }
        @Override protected void onMeasure(int ws, int hs) { setMeasuredDimension(resolveSize(dp(300), ws), resolveSize(dp(224), hs)); }
        @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
            float ins = dp(4), hh = dp(44), gap = dp(14); plane.set(ins, ins, w - ins, Math.max(ins, h - ins - hh - gap)); hue.set(ins, plane.bottom + gap, w - ins, h - ins);
            valueShader = new LinearGradient(plane.left, plane.top, plane.left, plane.bottom, Color.WHITE, Color.BLACK, Shader.TileMode.CLAMP);
            hueShader = new LinearGradient(hue.left, hue.top, hue.right, hue.top, HUE_COLORS, null, Shader.TileMode.CLAMP); planeShader = null;
        }
        @Override protected void onDraw(Canvas c) {
            try {
                if (valueShader == null || hueShader == null) return;
                hueScratch[0] = hsv[0]; int hc = Color.HSVToColor(hueScratch);
                if (planeShader == null || cachedHueColor != hc) { planeShader = new ComposeShader(new LinearGradient(plane.left, plane.top, plane.right, plane.top, Color.WHITE, hc, Shader.TileMode.CLAMP), valueShader, PorterDuff.Mode.MULTIPLY); cachedHueColor = hc; }
                paint.setShader(planeShader); c.drawRoundRect(plane, dp(12), dp(12), paint); paint.setShader(hueShader); c.drawRoundRect(hue, dp(12), dp(12), paint); paint.setShader(null);
                drawIndicator(c, plane.left + hsv[1] * plane.width(), plane.top + (1f - hsv[2]) * plane.height(), dp(10)); drawIndicator(c, hue.left + (hsv[0] / 360f) * hue.width(), hue.centerY(), dp(11));
            } catch (Throwable ignored) { paint.setShader(null); }
        }
        @Override public boolean onTouchEvent(MotionEvent ev) {
            try {
                if (!isEnabled()) return false; int act = ev.getActionMasked();
                if (act == MotionEvent.ACTION_DOWN) { draggingHue = hue.contains(ev.getX(), ev.getY()); draggingPlane = plane.contains(ev.getX(), ev.getY()); if (!draggingHue && !draggingPlane) return false; if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true); update(ev); return true; }
                if (act == MotionEvent.ACTION_MOVE || act == MotionEvent.ACTION_UP) { update(ev); if (act == MotionEvent.ACTION_UP) { if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false); performClick(); } return true; }
                if (act == MotionEvent.ACTION_CANCEL) { if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false); return true; }
                return super.onTouchEvent(ev);
            } catch (Throwable ignored) { return false; }
        }
        @Override public boolean performClick() { super.performClick(); return true; }
        private void update(MotionEvent ev) {
            if (draggingHue && hue.width() > 0f) hsv[0] = RamblerWaveformPrimitives.clamp((ev.getX() - hue.left) / hue.width(), 0f, 1f) * 360f;
            else if (draggingPlane && plane.width() > 0f && plane.height() > 0f) { hsv[1] = RamblerWaveformPrimitives.clamp((ev.getX() - plane.left) / plane.width(), 0f, 1f); hsv[2] = 1f - RamblerWaveformPrimitives.clamp((ev.getY() - plane.top) / plane.height(), 0f, 1f); }
            invalidate(); if (listener != null) runSafely("notify color listener", () -> listener.onColorChanged(getColor()));
        }
        private void drawIndicator(Canvas c, float x, float y, float r) { indicatorPaint.setStrokeWidth(dp(4)); indicatorPaint.setColor(Color.BLACK); c.drawCircle(x, y, r, indicatorPaint); indicatorPaint.setStrokeWidth(dp(2)); indicatorPaint.setColor(Color.WHITE); c.drawCircle(x, y, r, indicatorPaint); }
        private int dp(int v) { return Math.round(v * density); }
    }
}
