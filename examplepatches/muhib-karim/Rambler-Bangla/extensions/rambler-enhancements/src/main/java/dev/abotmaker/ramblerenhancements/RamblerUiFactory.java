package dev.abotmaker.ramblerenhancements;

import android.app.*;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.text.*;
import android.util.TypedValue;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.function.*;

/** Shared declarative Android View, Dialog, and Waveform/Orb Studio builders. */
final class RamblerUiFactory {

    static final class SearchBarViews {
        final LinearLayout container; final EditText input; final TextView actionBtn;
        SearchBarViews(LinearLayout container, EditText input, TextView actionBtn) { this.container = container; this.input = input; this.actionBtn = actionBtn; }
    }

    static final class ChoiceOption {
        final String value, badge, rowSummary, title, desc;
        ChoiceOption(String v, String b, String rs, String t, String d) { value = v; badge = b; rowSummary = rs; title = t; desc = d; }
    }

    private static final class BrandPack {
        final String id, label, desc; final int accent; final int[] gradient;
        BrandPack(String id, String label, String desc, int accent, int... gradient) { this.id = id; this.label = label; this.desc = desc; this.accent = accent; this.gradient = gradient; }
    }

    private static final ChoiceOption[] OPT_ORB_TARGET = {
            opt(RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_GBOARD, "Gboard Settings", "Tapping \u2699 on the Floating Toolbar or Orb radial wheel opens normal Gboard Settings (Languages, Theme, Preferences, Rambler+).", "Gboard Settings (Default)", null),
            opt(RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS, "Rambler Hub", "Tapping \u2699 on the Floating Toolbar or Orb radial wheel opens the main Rambler+ Enhancements hub.", "Rambler+ Enhancements Hub", null),
            opt(RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ORB, "Orb Settings", "Tapping \u2699 on the Floating Toolbar or Orb radial wheel jumps straight to Floating Voice Toolbar & Orb settings.", "Voice Toolbar & Orb Settings", null)
    };
    private static final ChoiceOption[] OPT_ORB_CHIP = {
            opt(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO, "Auto-hide", "Auto-hide (Recommended) — \u232b and \u21b5 glide out on text, cursor tap, or dictation, and auto-fold when empty, speaking, or after 7s idle.", "Auto-hide when idle or empty (Recommended)", null),
            opt(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART, "Smart", "Smart (when box has text) — keeps \u232b and \u21b5 out whenever text is in the box, hiding cleanly when empty or speaking.", "Smart — stay out when box has text", null),
            opt(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS, "Always visible", "Always visible — keeps \u232b on the left and \u21b5 on the right whenever the Orb is open.", "Always visible", null),
            opt(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_OFF, "Off", "Hide both Orb quick wings completely.", "Off", null)
    };
    private static final ChoiceOption[] OPT_ORB_ORIENTATION = {
            opt(RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL, "Vertical", "Open toolbar Vertical or Horizontal (flip live anytime).", "Vertical (Recommended)\nSleek compact side pill that stays out of your way.", null),
            opt(RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL, "Horizontal", "Open toolbar Vertical or Horizontal (flip live anytime).", "Horizontal\nCompact top/bottom pill with wide thumb controls.", null)
    };

    private static final String[][] FULL_AREA_SHARED_MODES = {
            {RamblerWaveformSettings.LISTENING_MATRIX_WAVE, RamblerWaveformSettings.PROCESSING_MATRIX_WAVE, "Matrix Wave", "5\u00d75 glowing LED matrix sweeping left-to-right across the entire dictation area.", "5\u00d75 glowing LED matrix sweeping continuously across the entire dictation area."},
            {RamblerWaveformSettings.LISTENING_MATRIX_CORNER, RamblerWaveformSettings.PROCESSING_MATRIX_CORNER, "Matrix Corner Rise", "Diagonal ascending LED wave rising from the lower corner across the full grid.", "Diagonal ascending LED wave rising continuously across the full matrix grid."},
            {RamblerWaveformSettings.LISTENING_MATRIX_FRAME, RamblerWaveformSettings.PROCESSING_MATRIX_FRAME, "Matrix Frame Chase", "Concentric perimeter chase and rippling rings across an edge-to-edge LED grid.", null},
            {RamblerWaveformSettings.LISTENING_MATRIX_DIAMOND, RamblerWaveformSettings.PROCESSING_MATRIX_DIAMOND, "Matrix Diamond Pulse", "Center-out radial diamond and cross-axis LED pulse spanning the full area.", null},
            {RamblerWaveformSettings.LISTENING_MATRIX_SPARKLE, RamblerWaveformSettings.PROCESSING_MATRIX_SPARKLE, "Matrix Starfield", "Twinkling diagonal LED constellation glistening across the whole dictation bar.", null},
            {RamblerWaveformSettings.LISTENING_PLASMA_FILAMENT, RamblerWaveformSettings.PROCESSING_PLASMA_FILAMENT, "Plasma Filament", "Glowing blue-violet nebula with luminous electric caustic ribbons across the full bar.", null},
            {RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES, RamblerWaveformSettings.PROCESSING_PLASMA_RIPPLES, "Plasma Ripples", "Layered volumetric crescent light shells expanding across the full dictation area.", null},
            {RamblerWaveformSettings.LISTENING_PLASMA_HALO, RamblerWaveformSettings.PROCESSING_PLASMA_HALO, "Plasma Halo", "Velvety ethereal halo and soft caustic nebula filling the entire dictation bar.", null},
            {RamblerWaveformSettings.LISTENING_PLASMA_VORTEX, RamblerWaveformSettings.PROCESSING_PLASMA_VORTEX, "Plasma Vortex", "Intertwined blue-violet plasma ribbons orbiting smoothly across the full area.", null},
            {RamblerWaveformSettings.LISTENING_PLASMA_FLARE, RamblerWaveformSettings.PROCESSING_PLASMA_FLARE, "Plasma Flare Burst", "Radiant plasma core with sweeping starburst flare rays filling the whole bar.", null},
            {RamblerWaveformSettings.LISTENING_SPHERE_FIBONACCI, RamblerWaveformSettings.PROCESSING_SPHERE_FIBONACCI, "3D Dot Globe", "Rotating 3D Fibonacci dot sphere with panoramic orbital particle wings.", null},
            {RamblerWaveformSettings.LISTENING_SPHERE_MORPH, RamblerWaveformSettings.PROCESSING_SPHERE_MORPH, "3D Morph Cloud", "Undulating 3D wave-deformed particle cloud flowing across the full dictation area.", null},
            {RamblerWaveformSettings.LISTENING_SPHERE_MERIDIAN, RamblerWaveformSettings.PROCESSING_SPHERE_MERIDIAN, "3D Meridian Sphere", "Rotating 3D latitude-longitude dotted rings and sweeping orbital star waves.", null},
            {RamblerWaveformSettings.LISTENING_SPHERE_SWARM, RamblerWaveformSettings.PROCESSING_SPHERE_SWARM, "3D Particle Swarm", "Swirling multi-size 3D glowing particle vortex spanning the whole dictation bar.", null},
            {RamblerWaveformSettings.LISTENING_SPHERE_GYRO, RamblerWaveformSettings.PROCESSING_SPHERE_GYRO, "3D Orbital Gyro", "Intersecting 3D dotted elliptical rings and rotating axis spanning edge-to-edge.", null}
    };
    private static final String[][] LISTENING_MODES = spliceModes(false, new String[][]{
            {RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, "Dot Scope", "Braided dual-trace dot oscilloscope with phosphor trails."},
            {RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE, "Dot Wave", "7-row scrolling dot sine wave driven by live speech level."},
            {RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, "Liquid Ribbon", "Three overlapping translucent harmonic silk ribbons with an incandescent crest."},
            {RamblerWaveformSettings.LISTENING_SPECTRUM_BARS, "Spectrum Bars", "Center-mirrored studio EQ capsules with spring-damped peak-hold caps."},
            {RamblerWaveformSettings.LISTENING_AURORA_WAVE, "Aurora Wave", "Flowing luminous aurora curtains crowned by a razor-sharp horizon spline."},
            {RamblerWaveformSettings.LISTENING_VOICE_FILAMENT, "Voice Filament", "Analog CRT phosphor oscilloscope spline with dual fading ghost-echo trails."},
            {RamblerWaveformSettings.LISTENING_PARTICLE_STREAM, "Particle Stream", "Center-emitting stardust embers with velocity micro-streaks and soft halos."},
            {RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR, "Perplexity Liquid", "Whole-bar Perplexity liquid-teal fluid wave shader, Comet shimmer & 3D particle voice orb."},
            {RamblerWaveformSettings.LISTENING_CLAUDE_SPARK, "Claude Spark", "Claude Code terracotta-cream shimmer with live animated Mini Clawd & starburst."},
            {RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, "Gemini Aurora", "Editorial Google Gemini diffused bottom-up plasma mesh & graceful cubic-Bezier sparkle."},
            {RamblerWaveformSettings.LISTENING_SIRI_AURA, "Siri Aura", "Apple Intelligence chromatic pastel nebula mesh across the full bar & morphing glass orb."},
            {RamblerWaveformSettings.LISTENING_LIQUID_GLASS, "Liquid Glass", "Frosted liquid-glass optical refraction & minimalist studio voice wave (fits every color)."}
    }, new String[][]{
            {RamblerWaveformSettings.LISTENING_STOCK, "Gboard Default", "Disable custom animations and use Gboard's stock Rambler light bar."},
            {RamblerWaveformSettings.LISTENING_STOCK_GRADIENT, "Gboard Default (Gradient)", "Gboard's stock bar in its four-colour GLIF gradient look, which Gboard itself switches to while it listens."}
    });
    private static final String[][] PROCESSING_MODES = spliceModes(true, new String[][]{
            {RamblerWaveformSettings.PROCESSING_FLOW, "Flow", "Braid keeps turning while light flows left to right."},
            {RamblerWaveformSettings.PROCESSING_PULSE, "Pulse", "Light rings pulse outward from the center."},
            {RamblerWaveformSettings.PROCESSING_SWEEP, "Sweep", "Braid flattens into a line and a light beam sweeps back and forth."},
            {RamblerWaveformSettings.PROCESSING_COMET_ORBIT, "Comet Orbit", "Three glowing beads glide along a figure-8 Lissajous orbit with comet tails."},
            {RamblerWaveformSettings.PROCESSING_THINKING_WAVE, "Thinking Wave", "Calm breathing dual silk ribbon with a bright traveling phase crest."},
            {RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE, "Harmonic Ripple", "Symmetrical center-out cosine ripple gliding across rounded studio bars."},
            {RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER, "Prism Shimmer", "Translucent AI thinking capsule with dual counter-traveling shimmer highlights."},
            {RamblerWaveformSettings.PROCESSING_PERPLEXITY_SONAR, "Perplexity Liquid", "Full-bar Perplexity Comet diagonal light-beam sweep & swirling 3D teal particle orb."},
            {RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK, "Claude Spark", "Claude Code rotating 12-petal terracotta starburst & warm copper-cream shimmer."},
            {RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT, "Gemini Aurora", "Google Gemini diffused velvet veil & signature smooth 90\u00b0 quarter-turn sparkle."},
            {RamblerWaveformSettings.PROCESSING_SIRI_AURA, "Siri Aura", "Apple Intelligence rotating pastel nebula aura & morphing pearlescent glass core."},
            {RamblerWaveformSettings.PROCESSING_LIQUID_GLASS, "Liquid Glass", "Silky frosted-glass diagonal refraction sweep & rippling studio micro-capsules."}
    }, new String[0][0]);
    private static final String[] LISTENING_VALUES = colSlice(LISTENING_MODES, 0), LISTENING_LABELS = colSlice(LISTENING_MODES, 1), LISTENING_DESCS = colSlice(LISTENING_MODES, 2),
            PROCESSING_VALUES = colSlice(PROCESSING_MODES, 0), PROCESSING_LABELS = colSlice(PROCESSING_MODES, 1), PROCESSING_DESCS = colSlice(PROCESSING_MODES, 2);
    private static final String[] COLOR_VALUES = {
            RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.COLOR_THEME_AUTO, RamblerWaveformSettings.COLOR_BRAND_GEMINI,
            RamblerWaveformSettings.COLOR_BRAND_CLAUDE, RamblerWaveformSettings.COLOR_BRAND_PERPLEXITY, RamblerWaveformSettings.COLOR_BRAND_SIRI,
            RamblerWaveformSettings.PRESET_PEARL, RamblerWaveformSettings.PRESET_AGENT_BLUE, RamblerWaveformSettings.PRESET_CORAL,
            RamblerWaveformSettings.PRESET_EMERALD, RamblerWaveformSettings.PRESET_VIOLET, RamblerWaveformSettings.PRESET_AMBER,
            RamblerWaveformSettings.PRESET_CYAN, RamblerWaveformSettings.PRESET_WHITE, RamblerWaveformSettings.COLOR_SELECTION_CUSTOM
    };
    private static final String[] LISTENING_COLOR_LABELS = {"Studio Pearl", "Theme accent", "Gemini", "Claude", "Perplexity", "Siri Aura", "Pearl", "Agent Blue", "Coral", "Emerald", "Violet", "Amber", "Cyan", "White", "Custom"},
            PROCESSING_COLOR_LABELS = {"Studio Blue", "Theme accent", "Gemini", "Claude", "Perplexity", "Siri Aura", "Pearl", "Agent Blue", "Coral", "Emerald", "Violet", "Amber", "Cyan", "White", "Custom"};

    private RamblerUiFactory() {}

    static ChoiceOption opt(String v, String b, String rs, String t, String d) { return new ChoiceOption(v, b, rs, t, d); }
    static ChoiceOption findOpt(ChoiceOption[] opts, String v) { for (ChoiceOption o : opts) if (o.value.equals(v)) return o; return opts[0]; }
    static String plural(int c, String s, String p) { return c + " " + (c == 1 ? s : p); }
    static String truncate(String s, int max) { return s.length() > max ? (s.substring(0, max) + "\u2026") : s; }
    private static String[] colSlice(String[][] rows, int c) { String[] o = new String[rows.length]; for (int i = 0; i < rows.length; i++) o[i] = rows[i][c]; return o; }
    private static String[][] spliceModes(boolean isProc, String[][] top, String[][] bottom) {
        String[][] out = new String[top.length + FULL_AREA_SHARED_MODES.length + bottom.length][];
        System.arraycopy(top, 0, out, 0, top.length);
        for (int i = 0; i < FULL_AREA_SHARED_MODES.length; i++) {
            String[] s = FULL_AREA_SHARED_MODES[i];
            out[top.length + i] = new String[]{isProc ? s[1] : s[0], s[2], (isProc && s[4] != null) ? s[4] : s[3]};
        }
        System.arraycopy(bottom, 0, out, top.length + FULL_AREA_SHARED_MODES.length, bottom.length);
        return out;
    }

    static int dp(Context ctx, int value) { return RamblerWaveformDialogs.dp(ctx, value); }
    static RamblerWaveformDialogs.Palette palette(Context ctx) { return RamblerWaveformDialogs.palette(ctx); }
    static boolean isUsable(Activity activity) { return activity != null && !activity.isFinishing() && !activity.isDestroyed(); }
    static void toast(Context ctx, String msg) { try { Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {} }

    static LinearLayout.LayoutParams matchWrap() { return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); }
    static LinearLayout.LayoutParams matchWrap(Context ctx, int topDp, int bottomDp) { LinearLayout.LayoutParams lp = matchWrap(); lp.topMargin = dp(ctx, topDp); lp.bottomMargin = dp(ctx, bottomDp); return lp; }
    static LinearLayout.LayoutParams matchHeight(Context ctx, int heightDp) { return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, heightDp)); }
    static LinearLayout.LayoutParams wrap() { return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); }
    static LinearLayout.LayoutParams wrap(Context ctx, int sDp, int eDp) { LinearLayout.LayoutParams lp = wrap(); lp.setMarginStart(dp(ctx, sDp)); lp.setMarginEnd(dp(ctx, eDp)); return lp; }
    static LinearLayout.LayoutParams weight1() { return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f); }
    static LinearLayout.LayoutParams weight1(Context ctx, int sDp, int eDp) { LinearLayout.LayoutParams lp = weight1(); lp.setMarginStart(dp(ctx, sDp)); lp.setMarginEnd(dp(ctx, eDp)); return lp; }

    private static LinearLayout linear(Context ctx, int orient) { LinearLayout ll = new LinearLayout(ctx); ll.setOrientation(orient); return ll; }
    static LinearLayout col(Context ctx) { return linear(ctx, LinearLayout.VERTICAL); }
    static LinearLayout col(Context ctx, int s, int t, int e, int b) { LinearLayout ll = col(ctx); ll.setPaddingRelative(dp(ctx, s), dp(ctx, t), dp(ctx, e), dp(ctx, b)); return ll; }
    static LinearLayout row(Context ctx) { return linear(ctx, LinearLayout.HORIZONTAL); }
    static LinearLayout rowCenter(Context ctx) { LinearLayout ll = row(ctx); ll.setGravity(Gravity.CENTER_VERTICAL); return ll; }
    static LinearLayout rowCenter(Context ctx, int s, int t, int e, int b) { LinearLayout ll = rowCenter(ctx); ll.setPaddingRelative(dp(ctx, s), dp(ctx, t), dp(ctx, e), dp(ctx, b)); return ll; }
    static LinearLayout card(Context ctx, int hPad, int vPad, boolean selected) { LinearLayout c = col(ctx, hPad, vPad, hPad, vPad); c.setBackground(RamblerWaveformDialogs.tileBackground(ctx, selected)); return c; }
    static LinearLayout clickableRow(Context ctx, int hPad, int vPad, boolean selected, Runnable onClick) {
        LinearLayout r = rowCenter(ctx, hPad, vPad, hPad, vPad); r.setBackground(RamblerWaveformDialogs.tileBackground(ctx, selected));
        r.setClickable(onClick != null); r.setFocusable(onClick != null); if (onClick != null) r.setOnClickListener(v -> onClick.run()); return r;
    }
    static ScrollView wrapScroll(Context ctx, View child) { ScrollView sv = new ScrollView(ctx); sv.addView(child, matchWrap()); return sv; }
    static void enableNestedVerticalScroll(ScrollView scroll, boolean onlyWhenScrollable) {
        scroll.setOnTouchListener((v, ev) -> {
            ViewParent p = v.getParent();
            if (p != null && ev != null) {
                int a = ev.getActionMasked();
                if ((a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_MOVE) && (!onlyWhenScrollable || scroll.canScrollVertically(1) || scroll.canScrollVertically(-1))) p.requestDisallowInterceptTouchEvent(true);
                else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) p.requestDisallowInterceptTouchEvent(false);
            }
            return false;
        });
    }

    static GradientDrawable roundedBg(Context ctx, int fill, int radiusDp) { GradientDrawable d = new GradientDrawable(); d.setColor(fill); d.setCornerRadius(dp(ctx, radiusDp)); return d; }
    static GradientDrawable roundedBg(Context ctx, int fill, int radiusDp, int strokeDp, int strokeColor) { GradientDrawable d = roundedBg(ctx, fill, radiusDp); d.setStroke(Math.max(1, dp(ctx, strokeDp)), strokeColor); return d; }
    static RippleDrawable rippleBg(Context ctx, int fill, int radiusDp, int strokeDp, int strokeColor, int pressed) {
        GradientDrawable bg = strokeDp > 0 ? roundedBg(ctx, fill, radiusDp, strokeDp, strokeColor) : roundedBg(ctx, fill, radiusDp);
        return new RippleDrawable(ColorStateList.valueOf(pressed), bg, roundedBg(ctx, Color.WHITE, radiusDp));
    }
    static void styleSelectableChip(Context ctx, TextView v, RamblerWaveformDialogs.Palette pal, boolean sel, int radiusDp, int unselectedFill) {
        v.setBackground(rippleBg(ctx, sel ? pal.selected : unselectedFill, radiusDp, 1, sel ? pal.accent : pal.stroke, pal.pressed));
        v.setTextColor(sel ? pal.accent : pal.primary); v.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
    }
    static Drawable subTileBackground(Context ctx, RamblerWaveformDialogs.Palette pal) { return roundedBg(ctx, pal.surfaceAlt, 12); }
    static <T extends View> T setMinTouch(T v, Context ctx, boolean includeWidth) {
        int m = dp(ctx, 48); v.setMinimumHeight(m); if (includeWidth) v.setMinimumWidth(m);
        if (v instanceof TextView tv) { tv.setMinHeight(m); if (includeWidth) tv.setMinWidth(m); }
        return v;
    }

    static TextView text(Context ctx, String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(ctx); if (text != null) tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); tv.setTextColor(color); if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD); return tv;
    }
    static TextView fieldLabel(Context ctx, String text, RamblerWaveformDialogs.Palette pal) { return text(ctx, text, 12f, pal.accent, true); }
    static TextView emptyMessage(Context ctx, String text, RamblerWaveformDialogs.Palette pal) { TextView tv = text(ctx, text, 13f, pal.secondary, false); tv.setPadding(dp(ctx, 4), dp(ctx, 14), dp(ctx, 4), dp(ctx, 14)); return tv; }
    static TextView linkAction(Context ctx, String label, float sp, int color, int s, int t, int e, int b, Runnable onClick) {
        TextView btn = setMinTouch(text(ctx, label, sp, color, true), ctx, true);
        btn.setGravity(Gravity.CENTER); btn.setPaddingRelative(dp(ctx, s), dp(ctx, t), dp(ctx, e), dp(ctx, b));
        btn.setClickable(true); btn.setFocusable(true); if (onClick != null) btn.setOnClickListener(v -> onClick.run()); return btn;
    }
    static TextView chipButton(Context ctx, String label, RamblerWaveformDialogs.Palette pal, boolean sel, int radiusDp, int unselectedFill, int hPad, int vPad) {
        TextView btn = setMinTouch(text(ctx, label, 12f, pal.primary, false), ctx, true);
        btn.setGravity(Gravity.CENTER); btn.setPaddingRelative(dp(ctx, hPad), dp(ctx, vPad), dp(ctx, hPad), dp(ctx, vPad));
        btn.setClickable(true); btn.setFocusable(true); styleSelectableChip(ctx, btn, pal, sel, radiusDp, unselectedFill); return btn;
    }
    static TextView actionChip(Context ctx, RamblerWaveformDialogs.Palette pal, String label, int bg, int fg, int stroke, int r, int h, int v, boolean enabled, Runnable onClick) {
        TextView btn = text(ctx, label, 12f, fg, true); btn.setGravity(Gravity.CENTER);
        btn.setPaddingRelative(dp(ctx, h), dp(ctx, v), dp(ctx, h), dp(ctx, v));
        btn.setBackground(rippleBg(ctx, bg, r, stroke != 0 ? 1 : 0, stroke, pal.pressed));
        btn.setEnabled(enabled); btn.setClickable(enabled && onClick != null); btn.setFocusable(enabled && onClick != null);
        btn.setAlpha(enabled ? 1f : 0.45f); if (enabled && onClick != null) btn.setOnClickListener(vw -> onClick.run()); return btn;
    }
    static TextView badgePill(Context ctx, String label, float sp, int fg, int bg, int h, int v) {
        TextView tv = text(ctx, label, sp, fg, true); tv.setPadding(dp(ctx, h), dp(ctx, v), dp(ctx, h), dp(ctx, v)); tv.setBackground(roundedBg(ctx, bg, 999)); return tv;
    }

    private static EditText initInput(EditText et, String hint, String init, int type, RamblerWaveformDialogs.Palette pal) {
        et.setHint(hint); if (type != 0) et.setInputType(type);
        if (pal != null) { et.setTextColor(pal.primary); et.setHintTextColor(pal.secondary); }
        if (init != null) { et.setText(init); et.setSelection(et.getText().length()); }
        return et;
    }
    static EditText singleLineInput(Context ctx, String hint, String init, int type, RamblerWaveformDialogs.Palette pal) { EditText et = new EditText(ctx); et.setSingleLine(true); return initInput(et, hint, init, type, pal); }
    static EditText multiLineInput(Context ctx, String hint, String init, int type, int min, int max) { EditText et = new EditText(ctx); et.setMinLines(min); et.setMaxLines(max); return initInput(et, hint, init, type, null); }
    static CheckBox checkBox(Context ctx, String label, float sp, int color, boolean checked) { CheckBox cb = new CheckBox(ctx); cb.setText(label); if (sp > 0f) cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); cb.setTextColor(color); cb.setChecked(checked); return cb; }
    static SearchBarViews searchBar(Context ctx, String hint, String initQuery, String actionLabel, RamblerWaveformDialogs.Palette pal, Runnable onAction) {
        LinearLayout bar = rowCenter(ctx, 14, 2, 14, 2); bar.setBackground(RamblerWaveformDialogs.tileBackground(ctx, false));
        EditText input = setMinTouch(singleLineInput(ctx, hint, initQuery == null ? "" : initQuery, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, pal), ctx, false);
        input.setBackground(null); input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f); input.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        bar.addView(input, weight1()); TextView btn = linkAction(ctx, actionLabel, 12f, pal.accent, 10, 6, 2, 6, onAction); bar.addView(btn);
        return new SearchBarViews(bar, input, btn);
    }
    static void onTextChanged(EditText edit, Consumer<String> listener) {
        edit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { listener.accept(s == null ? "" : s.toString()); }
        });
    }
    static String rawTextOf(EditText input) { return input.getText() == null ? "" : input.getText().toString(); }
    static String trimmedTextOf(EditText input) { return rawTextOf(input).trim(); }

    static TextView addSectionHeader(Context ctx, LinearLayout c, String title, RamblerWaveformDialogs.Palette pal) {
        TextView h = text(ctx, title, 13f, pal.accent, true); c.addView(h, matchWrap(ctx, c.getChildCount() == 0 ? 2 : 16, 8)); return h;
    }
    static LinearLayout addSettingsRow(Context ctx, LinearLayout c, String title, String summary, String badge, boolean clickable, Runnable onClick) {
        RamblerWaveformDialogs.Palette pal = palette(ctx);
        LinearLayout card = card(ctx, 16, 13, false), top = rowCenter(ctx); boolean active = clickable || onClick == null;
        card.setEnabled(active); card.setClickable(clickable && onClick != null); card.setFocusable(clickable && onClick != null);
        card.setAlpha(active ? 1.0f : 0.55f); if (clickable && onClick != null) card.setOnClickListener(v -> onClick.run());
        top.addView(text(ctx, title, 15f, pal.primary, true), weight1());
        if (badge != null && !badge.isEmpty()) top.addView(text(ctx, badge, 13f, active ? pal.accent : pal.secondary, true), wrap(ctx, 10, 0));
        card.addView(top); card.addView(text(ctx, summary, 13f, pal.secondary, false), matchWrap(ctx, 4, 0));
        c.addView(card, matchWrap(ctx, 0, 9)); return card;
    }
    static LinearLayout addDisabledRow(Context ctx, LinearLayout c, String title, String summary, String badge) { return addDisabledRowWithSecretTap(ctx, c, title, summary, badge, null); }

    /** Renders a disabled settings row that preserves non-clickable state while allowing Dev Options secret taps. */
    static LinearLayout addDisabledRowWithSecretTap(Context ctx, LinearLayout c, String title, String summary, String badge, Runnable onSecretTap) {
        RamblerWaveformDialogs.Palette pal = palette(ctx);
        LinearLayout card = onSecretTap != null ? new SecretTapDisabledCard(ctx, onSecretTap) : col(ctx, 16, 13, 16, 13);
        if (onSecretTap != null) { card.setOrientation(LinearLayout.VERTICAL); card.setPaddingRelative(dp(ctx, 16), dp(ctx, 13), dp(ctx, 16), dp(ctx, 13)); }
        card.setBackground(RamblerWaveformDialogs.tileBackground(ctx, false));
        card.setEnabled(false); card.setClickable(false); card.setFocusable(false); card.setAlpha(0.50f);
        LinearLayout top = rowCenter(ctx); TextView tv = text(ctx, title, 15f, pal.secondary, true); tv.setEnabled(false); top.addView(tv, weight1());
        if (badge != null && !badge.isEmpty()) {
            TextView pill = text(ctx, badge, 11.5f, pal.secondary, true); pill.setEnabled(false);
            pill.setPadding(dp(ctx, 9), dp(ctx, 3), dp(ctx, 9), dp(ctx, 3)); pill.setBackground(roundedBg(ctx, Color.TRANSPARENT, 99, 1, pal.stroke)); top.addView(pill, wrap(ctx, 10, 0));
        }
        card.addView(top);
        if (summary != null && !summary.isEmpty()) { TextView sv = text(ctx, summary, 13f, pal.secondary, false); sv.setEnabled(false); card.addView(sv, matchWrap(ctx, 4, 0)); }
        c.addView(card, matchWrap(ctx, 0, 9)); return card;
    }

    private static final class SecretTapDisabledCard extends LinearLayout {
        private final Runnable onSecretTap; private final int touchSlop; private float downX, downY; private boolean tracking;
        SecretTapDisabledCard(Context ctx, Runnable onSecretTap) { super(ctx); this.onSecretTap = onSecretTap; this.touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop(); }
        @Override public boolean dispatchTouchEvent(MotionEvent ev) {
            if (isEnabled() || onSecretTap == null || ev == null || !RamblerEnhancementsSettings.isAndroidDeveloperOptionsEnabled(getContext())) { tracking = false; return super.dispatchTouchEvent(ev); }
            return switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> { downX = ev.getX(); downY = ev.getY(); tracking = true; yield true; }
                case MotionEvent.ACTION_MOVE -> { if (tracking && (Math.abs(ev.getX() - downX) > touchSlop || Math.abs(ev.getY() - downY) > touchSlop)) tracking = false; yield tracking; }
                case MotionEvent.ACTION_UP -> { boolean tap = tracking && Math.abs(ev.getX() - downX) <= touchSlop && Math.abs(ev.getY() - downY) <= touchSlop; tracking = false; if (tap) onSecretTap.run(); yield true; }
                case MotionEvent.ACTION_CANCEL -> { tracking = false; yield false; }
                default -> tracking || super.dispatchTouchEvent(ev);
            };
        }
    }

    static LinearLayout addToggleRow(Context ctx, LinearLayout c, String title, String tagBadge, String summary, boolean initialChecked, Consumer<Boolean> onToggle) {
        RamblerWaveformDialogs.Palette pal = palette(ctx);
        LinearLayout card = card(ctx, 16, 13, false); card.setClickable(true); card.setFocusable(true);
        LinearLayout top = rowCenter(ctx), titleWrap = rowCenter(ctx); titleWrap.addView(text(ctx, title, 15f, pal.primary, true), wrap());
        if (tagBadge != null && !tagBadge.isEmpty()) {
            int r = Color.red(pal.accent), g = Color.green(pal.accent), b = Color.blue(pal.accent);
            TextView pill = text(ctx, tagBadge, 10f, pal.accent, true); pill.setPadding(dp(ctx, 7), dp(ctx, 2), dp(ctx, 7), dp(ctx, 2));
            pill.setBackground(roundedBg(ctx, Color.argb(38, r, g, b), 99, 1, Color.argb(110, r, g, b))); titleWrap.addView(pill, wrap(ctx, 8, 0));
        }
        top.addView(titleWrap, weight1());
        Switch toggle = setMinTouch(new Switch(ctx), ctx, true); toggle.setChecked(initialChecked);
        toggle.setClickable(false); toggle.setFocusable(false); toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        toggle.setOnCheckedChangeListener((ig, ch) -> onToggle.accept(ch));
        top.addView(toggle); card.addView(top);
        card.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info); info.setClassName(Switch.class.getName()); info.setCheckable(true); info.setChecked(toggle.isChecked());
            }
        });
        card.setOnClickListener(v -> toggle.setChecked(!toggle.isChecked()));
        card.addView(text(ctx, summary, 13f, pal.secondary, false), matchWrap(ctx, 4, 0));
        c.addView(card, matchWrap(ctx, 0, 9)); return card;
    }

    static void addSliderRow(Context ctx, LinearLayout c, String title, String summary, String contentDesc, int min, int max, int init, IntFunction<String> fmt, IntConsumer onLive, IntConsumer onCommit) {
        RamblerWaveformDialogs.Palette pal = palette(ctx); int clamped = Math.max(min, Math.min(max, init));
        LinearLayout card = card(ctx, 16, 13, false), header = rowCenter(ctx);
        header.addView(text(ctx, title, 15f, pal.primary, true), weight1());
        TextView badge = text(ctx, fmt.apply(clamped), 13f, pal.accent, true); header.addView(badge, wrap());
        card.addView(header, matchWrap()); card.addView(text(ctx, summary, 12.5f, pal.secondary, false), matchWrap(ctx, 3, 0));
        SeekBar bar = new SeekBar(ctx); bar.setMax(max - min); bar.setProgress(clamped - min); bar.setContentDescription(contentDesc);
        boolean[] tr = {false};
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean user) { int v = min + p; badge.setText(fmt.apply(v)); if (user && !tr[0] && onLive != null) onLive.accept(v); }
            @Override public void onStartTrackingTouch(SeekBar sb) { tr[0] = true; }
            @Override public void onStopTrackingTouch(SeekBar sb) { tr[0] = false; if (onCommit != null) onCommit.accept(min + sb.getProgress()); }
        });
        card.addView(bar, matchWrap(ctx, 8, 0)); c.addView(card, matchWrap(ctx, 0, 10));
    }

    static void addBool(Context ctx, LinearLayout c, String t, String s, Predicate<Context> r, BiConsumer<Context, Boolean> w, Runnable onRefresh) {
        addToggleRow(ctx, c, t, null, s, r.test(ctx), v -> { w.accept(ctx, v); onRefresh.run(); });
    }
    static void addOptRow(RamblerEnhancementsActivity act, LinearLayout c, String t, ChoiceOption[] opts, String cur, String dt, String cap, boolean styled, Consumer<String> onPick, Runnable onRefresh) {
        ChoiceOption ch = findOpt(opts, cur); addOptRow(act, c, t, ch.rowSummary, ch.badge, opts, cur, dt, cap, styled, null, null, onPick, onRefresh);
    }
    static void addOptRow(RamblerEnhancementsActivity act, LinearLayout c, String t, String s, String b, ChoiceOption[] opts, String cur, String dt, String cap, boolean styled, String done, Runnable onDismiss, Consumer<String> onPick, Runnable onRefresh) {
        addSettingsRow(act, c, t, s, b, true, () -> showOptPicker(act, dt, cap, opts, cur, styled, true, done, onDismiss, chosen -> { onPick.accept(chosen); onRefresh.run(); }));
    }
    static void showOptPicker(RamblerEnhancementsActivity act, String dt, String cap, ChoiceOption[] opts, String cur, boolean styled, boolean autoClose, String done, Runnable onDismiss, Consumer<String> onPick) {
        String[] vals = new String[opts.length], titles = new String[opts.length], descs = styled ? new String[opts.length] : null;
        for (int i = 0; i < opts.length; i++) { vals[i] = opts[i].value; titles[i] = opts[i].title; if (styled) descs[i] = opts[i].desc; }
        if (styled) showStyledChoiceDialog(act, dt, cap, vals, titles, descs, cur, autoClose, done, onDismiss, onPick);
        else showSingleChoiceDialog(act, dt, titles, vals, cur, onPick);
    }
    static void addFooterNote(Context ctx, LinearLayout c, String text, int topDp) { c.addView(text(ctx, text, 12f, palette(ctx).secondary, false), matchWrap(ctx, topDp, 0)); }

    static AlertDialog showConfirm(Context ctx, String title, String msg, String posLabel, Runnable onConfirm) {
        return RamblerEnhancementsActivity.showTrackedDialog(ctx, new AlertDialog.Builder(ctx).setTitle(title).setMessage(msg)
                .setPositiveButton(posLabel, (ig, w) -> { if (onConfirm != null) onConfirm.run(); }).setNegativeButton("Cancel", null));
    }
    static AlertDialog showContentDialog(Context ctx, String title, View content, String posLabel, Runnable onPos, String negLabel) {
        AlertDialog.Builder b = new AlertDialog.Builder(ctx).setTitle(title).setView(content);
        if (posLabel != null) b.setPositiveButton(posLabel, onPos != null ? (ig, w) -> onPos.run() : null);
        if (negLabel != null) b.setNegativeButton(negLabel, null);
        return RamblerEnhancementsActivity.showTrackedDialog(ctx, b);
    }
    static AlertDialog showValidatedDialog(Context ctx, String title, View content, String posLabel, String neuLabel, Runnable onNeutral, Predicate<AlertDialog> onValidate) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(ctx)) return null;
        AlertDialog.Builder b = new AlertDialog.Builder(ctx).setTitle(title).setView(content).setPositiveButton(posLabel, null).setNegativeButton("Cancel", null);
        if (neuLabel != null && onNeutral != null) b.setNeutralButton(neuLabel, (ig, w) -> onNeutral.run());
        AlertDialog dlg = b.create();
        dlg.setOnShowListener(d -> { View sb = dlg.getButton(AlertDialog.BUTTON_POSITIVE); if (sb != null) sb.setOnClickListener(v -> { if (onValidate.test(dlg)) dlg.dismiss(); }); });
        return RamblerEnhancementsActivity.showTrackedDialog(ctx, dlg);
    }
    static void showNumberInputDialog(Context ctx, String title, String hint, int initVal, boolean prefill, int min, int max, String rangeErr, String invalidErr, IntConsumer onValid) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(ctx)) return;
        LinearLayout box = col(ctx, 20, 10, 20, 4);
        EditText input = singleLineInput(ctx, hint, (prefill && initVal >= min && initVal <= max) ? Integer.toString(initVal) : null, InputType.TYPE_CLASS_NUMBER, null);
        box.addView(input, matchWrap());
        showValidatedDialog(ctx, title, box, "Save", null, null, d -> {
            try {
                int v = Integer.parseInt(trimmedTextOf(input));
                if (v < min || v > max) { Toast.makeText(ctx, rangeErr, Toast.LENGTH_SHORT).show(); return false; }
                onValid.accept(v); return true;
            } catch (NumberFormatException e) { Toast.makeText(ctx, invalidErr, Toast.LENGTH_SHORT).show(); return false; }
        });
    }
    static void showTextInputDialog(Context ctx, String title, String hint, String init, boolean single, boolean secret, Consumer<String> onSave) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(ctx)) return;
        LinearLayout c = col(ctx, 20, 12, 20, 4);
        EditText in = single ? singleLineInput(ctx, hint, init == null ? "" : init, InputType.TYPE_CLASS_TEXT | (secret ? InputType.TYPE_TEXT_VARIATION_PASSWORD : InputType.TYPE_TEXT_VARIATION_URI) | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null)
                : multiLineInput(ctx, hint, init == null ? "" : init, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 3, 8);
        if (single && secret) in.setImeOptions(in.getImeOptions() | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        c.addView(in, matchWrap()); showContentDialog(ctx, title, c, "Save", () -> onSave.accept(rawTextOf(in)), "Cancel");
    }
    static void showSingleChoiceDialog(Context ctx, String title, String[] items, String[] values, String cur, Consumer<String> onSelect) {
        int checked = 0; for (int i = 0; i < values.length; i++) if (values[i].equals(cur)) { checked = i; break; }
        RamblerEnhancementsActivity.showTrackedDialog(ctx, new AlertDialog.Builder(ctx).setTitle(title)
                .setSingleChoiceItems(items, checked, (d, w) -> { if (w >= 0 && w < values.length) onSelect.accept(values[w]); d.dismiss(); }).setNegativeButton("Cancel", null));
    }
    static void showStyledChoiceDialog(RamblerEnhancementsActivity act, String title, String subtitle, String[] values, String[] titles,
            String[] descs, String cur, boolean dismissOnSelect, String posLabel, Runnable onDismiss, Consumer<String> onSelect) {
        if (!isUsable(act)) return;
        RamblerWaveformDialogs.Palette pal = palette(act); LinearLayout root = col(act, 18, 6, 18, 4);
        if (subtitle != null && !subtitle.isEmpty()) root.addView(text(act, subtitle, 12.5f, pal.secondary, false), matchWrap(act, 0, 12));
        LinearLayout[] cards = new LinearLayout[values.length]; TextView[] tv = new TextView[values.length], cv = new TextView[values.length]; AlertDialog[] ref = {null};
        for (int i = 0; i < values.length; i++) {
            final int idx = i; final String val = values[i]; boolean sel = val.equals(cur);
            LinearLayout card = clickableRow(act, 14, 11, sel, () -> {
                for (int j = 0; j < cards.length; j++) {
                    boolean a = j == idx; cards[j].setSelected(a); cards[j].setBackground(RamblerWaveformDialogs.tileBackground(act, a));
                    tv[j].setTextColor(a ? pal.accent : pal.primary); styleChoiceCheckBadge(act, cv[j], pal, a);
                }
                onSelect.accept(val); if (dismissOnSelect && ref[0] != null) ref[0].dismiss();
            });
            card.setSelected(sel); LinearLayout tc = col(act);
            TextView t = text(act, titles[i], 14.5f, sel ? pal.accent : pal.primary, true); tc.addView(t);
            TextView d = text(act, descs[i], 12f, pal.secondary, false); d.setLineSpacing(0f, 1.15f); tc.addView(d, matchWrap(act, 2, 0));
            TextView chk = text(act, "", 12f, pal.background, true); chk.setGravity(Gravity.CENTER); styleChoiceCheckBadge(act, chk, pal, sel);
            card.addView(tc, weight1(act, 0, 12)); card.addView(chk, new LinearLayout.LayoutParams(dp(act, 22), dp(act, 22)));
            cards[i] = card; tv[i] = t; cv[i] = chk; root.addView(card, matchWrap(act, 0, i == values.length - 1 ? 2 : 8));
        }
        ScrollView sv = wrapScroll(act, root); sv.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        AlertDialog.Builder b = new AlertDialog.Builder(act).setTitle(title).setView(sv);
        if (posLabel != null) b.setPositiveButton(posLabel, null); else b.setNegativeButton("Cancel", null);
        AlertDialog dlg = b.create(); ref[0] = dlg; act.trackDialog(dlg, onDismiss != null ? ig -> onDismiss.run() : null); dlg.show();
    }
    private static void styleChoiceCheckBadge(Context ctx, TextView badge, RamblerWaveformDialogs.Palette pal, boolean sel) {
        GradientDrawable c = new GradientDrawable(); c.setShape(GradientDrawable.OVAL);
        if (sel) { c.setColor(pal.accent); badge.setText("\u2713"); badge.setTextColor(pal.background); }
        else { c.setColor(Color.TRANSPARENT); c.setStroke(dp(ctx, 1), pal.stroke); badge.setText(""); }
        badge.setBackground(c);
    }

    static String displayListening(String v) { return LISTENING_LABELS[indexOf(LISTENING_VALUES, v)]; }
    static String displayProcessing(String v) { return PROCESSING_LABELS[indexOf(PROCESSING_VALUES, v)]; }
    static String displayColor(String val, boolean isProc) {
        String[] labels = isProc ? PROCESSING_COLOR_LABELS : LISTENING_COLOR_LABELS;
        if (RamblerWaveformSettings.isHexDefault(val)) return labels[0];
        if (RamblerWaveformSettings.isThemeAuto(val)) return labels[1];
        for (int i = 2; i < COLOR_VALUES.length - 1; i++) if (COLOR_VALUES[i].equals(val)) return labels[i];
        return val;
    }
    static String displayTuning(RamblerWaveformSettings.SettingsSnapshot s) {
        if (s == null || s.isDefaultTuning()) return "Default";
        if (s.isIosHaloGlow() && Math.abs(s.getDotSpacingDp() - RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP) < 0.02f
                && Math.abs(s.getGlowIntensity() - RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY) < 0.02f
                && Math.abs(s.getVoiceResponse() - RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE) < 0.02f) return "iOS halo";
        return "Custom";
    }
    private static int indexOf(String[] arr, String val) { for (int i = 0; i < arr.length; i++) if (arr[i].equals(val)) return i; return 0; }

    static void buildWaveformSection(RamblerEnhancementsActivity act, LinearLayout c, boolean orbAvail, Runnable onOpenOrb, Runnable onRefresh) {
        RamblerWaveformSettings.SettingsSnapshot snap = RamblerWaveformSettings.snapshotFromPreferences(RamblerWaveformSettings.preferencesOrNull(act));
        boolean animOn = !snap.isGboardDefault(); if (!animOn) act.previewStage = HexDotScopeSimulation.Stage.RECORDING;
        RamblerWaveformDialogs.Palette pal = palette(act);
        if (animOn) {
            LinearLayout hdr = rowCenter(act); hdr.addView(text(act, "Live preview", 12f, pal.secondary, false), weight1());
            boolean rec = act.previewStage == HexDotScopeSimulation.Stage.RECORDING;
            TextView lPill = chipButton(act, "Listening", pal, rec, 99, pal.surface, 12, 5), pPill = chipButton(act, "Processing", pal, !rec, 99, pal.surface, 12, 5);
            lPill.setOnClickListener(v -> { if (act.previewStage != HexDotScopeSimulation.Stage.RECORDING) { act.previewStage = HexDotScopeSimulation.Stage.RECORDING; onRefresh.run(); } });
            pPill.setOnClickListener(v -> { if (act.previewStage != HexDotScopeSimulation.Stage.PROCESSING) { act.previewStage = HexDotScopeSimulation.Stage.PROCESSING; onRefresh.run(); } });
            hdr.addView(lPill, wrap(act, 6, 6)); hdr.addView(pPill, wrap()); c.addView(hdr, matchWrap(act, 0, 2));
        } else c.addView(text(act, "Live preview", 12f, pal.secondary, false), matchWrap(act, 0, 2));
        RamblerWaveformPreviewView preview = new RamblerWaveformPreviewView(act); preview.setPreviewState(snap, act.previewStage);
        addPreviewContainer(act, c, preview, 76);
        addStyleColorComboCards(act, c, snap, false, animOn, onRefresh);
        addFullAreaStudioGrid(act, c, snap, false, act.previewStage == HexDotScopeSimulation.Stage.PROCESSING, onRefresh);
        addAiBrandThemeStudio(act, c, snap, false, onRefresh);
        addFullAreaGlowBool(act, c, snap, onRefresh);
        addSettingsRow(act, c, "Glow & motion tuning", animOn ? "Glow look, dot spacing, glow strength, and voice response." : "Select an animation style above to customize.",
                animOn ? displayTuning(snap) : "Stock", animOn, () -> RamblerWaveformDialogs.showTuningDialog(act, snap, (gl, sp, gw, rp) -> { RamblerWaveformSettings.writeTuning(act, gl, sp, gw, rp); onRefresh.run(); }));
        if (orbAvail) {
            boolean follows = RamblerWaveformSettings.readOrbBorderFollowsWaveform(act); RamblerWaveformSettings.SettingsSnapshot os = RamblerWaveformSettings.orbCustomSnapshot(act);
            addSettingsRow(act, c, "Floating Toolbar & Orb", follows ? "Matching keyboard animation — tap to customize separately."
                    : ("Custom: " + displayListening(os.getListeningStyle()) + " \u00b7 " + displayProcessing(os.getProcessingStyle())), follows ? "Matching" : "Custom", true, onOpenOrb);
        }
    }

    static void buildVoiceOrbSection(RamblerEnhancementsActivity act, LinearLayout c, Runnable onRefresh) {
        RamblerWaveformDialogs.Palette pal = palette(act); RamblerWaveformSettings.SettingsSnapshot orbSnap = RamblerWaveformSettings.orbBorderSnapshot(act);
        LinearLayout hdr = rowCenter(act); hdr.addView(text(act, "Live border preview", 12f, pal.secondary, false), weight1());
        RamblerBorderWaveformPreviewView preview = new RamblerBorderWaveformPreviewView(act);
        preview.setPreviewState(orbSnap, act.orbPreviewStage); preview.setClickable(true); preview.setFocusable(true); preview.setOnClickListener(v -> preview.triggerCommitSweep());
        TextView stToggle = linkAction(act, act.orbPreviewStage == RamblerBorderWaveformRenderer.STAGE_LISTENING ? "Listening" : "Processing", 12f, pal.accent, 8, 2, 8, 2, null);
        stToggle.setOnClickListener(v -> {
            act.orbPreviewStage = act.orbPreviewStage == RamblerBorderWaveformRenderer.STAGE_LISTENING ? RamblerBorderWaveformRenderer.STAGE_PROCESSING : RamblerBorderWaveformRenderer.STAGE_LISTENING;
            preview.setPreviewState(orbSnap, act.orbPreviewStage); stToggle.setText(act.orbPreviewStage == RamblerBorderWaveformRenderer.STAGE_LISTENING ? "Listening" : "Processing");
        });
        hdr.addView(stToggle); hdr.addView(linkAction(act, "Commit sweep", 12f, pal.accent, 8, 2, 4, 2, preview::triggerCommitSweep));
        c.addView(hdr); addPreviewContainer(act, c, preview, 96);

        addSectionHeader(act, c, "Orb & toolbar border animation", pal);
        boolean follows = RamblerWaveformSettings.readOrbBorderFollowsWaveform(act);
        addFullAreaStudioGrid(act, c, orbSnap, !follows, act.orbPreviewStage == RamblerBorderWaveformRenderer.STAGE_PROCESSING, onRefresh);
        addAiBrandThemeStudio(act, c, orbSnap, !follows, onRefresh);
        addFullAreaGlowBool(act, c, orbSnap, onRefresh);
        addBool(act, c, "Match keyboard animations", "Use the same listening/processing styles and colors as the keyboard bar.", x -> follows, RamblerWaveformSettings::writeOrbBorderFollowsWaveform, onRefresh);
        if (!follows) addStyleColorComboCards(act, c, RamblerWaveformSettings.orbCustomSnapshot(act), true, true, onRefresh);

        addSectionHeader(act, c, "Orb & wheel controls", pal);
        addToggleRow(act, c, "Show Voice Toolbar button", null, "Adds a draggable Voice Toolbar entry in Gboard's 4-square quick menu.",
                RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(act), ch -> {
                    RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(act, ch); RamblerToolbarAccessPoint.refreshRegisteredControllers(act);
                    if (!ch && RamblerVoiceOrbRuntime.isFloatingModeActive()) RamblerVoiceOrbRuntime.exitFloatingMode(); onRefresh.run();
                });
        addOptRow(act, c, "Settings button opens", OPT_ORB_TARGET, RamblerEnhancementsSettings.readOrbSettingsTarget(act), "Settings button (\u2699) opens", null, false, v -> RamblerEnhancementsSettings.writeOrbSettingsTarget(act, v), onRefresh);
        String chipMode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(act);
        addOptRow(act, c, "Orb quick chips (\u232b & \u21b5)", OPT_ORB_CHIP, chipMode, "Orb quick chips (\u232b & \u21b5)", null, false, v -> RamblerEnhancementsSettings.writeOrbBackspaceChipMode(act, v), onRefresh);
        if (!RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_OFF.equals(chipMode))
            addBool(act, c, "Show 1-tap Enter wing on right", "Places \u232b on the left and a 1-tap \u21b5 Enter wing on the right (switches to Search in search bars) — auto-hiding cleanly when the box is empty or while speaking.", RamblerEnhancementsSettings::readOrbSendChipEnabled, RamblerEnhancementsSettings::writeOrbSendChipEnabled, onRefresh);
        addBool(act, c, "Swipe to dock on screen edge", "Push or flick the Orb or Floating Toolbar into the left or right screen edge to tuck it into a slim side handle (tap or swipe in to reopen).", RamblerEnhancementsSettings::readOrbSideDockEnabled, RamblerEnhancementsSettings::writeOrbSideDockEnabled, onRefresh);
        boolean idleDimOn = RamblerEnhancementsSettings.readOrbIdleDimEnabled(act); int idleDimPct = Math.round(RamblerEnhancementsSettings.readOrbIdleDimAlpha(act) * 100f);
        addBool(act, c, "Auto-dim idle Orb", "Gently dims the shrunk Orb (" + idleDimPct + "%) and side wings after 5 seconds idle so chat text underneath stays easy to read (wakes instantly on tap or voice).", x -> idleDimOn, RamblerEnhancementsSettings::writeOrbIdleDimEnabled, onRefresh);
        if (idleDimOn) addSliderRow(act, c, "Idle Orb dim level", "Lower values make the idle Orb & side wings more see-through (20%\u201395%).", "Idle Orb dim level slider",
                Math.round(RamblerEnhancementsSettings.MIN_ORB_IDLE_DIM_ALPHA * 100f), Math.round(RamblerEnhancementsSettings.MAX_ORB_IDLE_DIM_ALPHA * 100f), idleDimPct, pct -> pct + "%",
                pct -> { RamblerEnhancementsSettings.writeOrbIdleDimAlpha(act, pct / 100f); RamblerVoiceOrbRuntime.refreshIdleDimFromSettings(act); },
                pct -> { RamblerEnhancementsSettings.writeOrbIdleDimAlpha(act, pct / 100f); RamblerVoiceOrbRuntime.refreshIdleDimFromSettings(act); onRefresh.run(); });
        addBool(act, c, "Magnetic edge snap", "Snaps the shrunk Orb neatly to the nearest left or right screen edge when you finish dragging.", RamblerEnhancementsSettings::readOrbEdgeSnapEnabled, RamblerEnhancementsSettings::writeOrbEdgeSnapEnabled, onRefresh);
        addBool(act, c, "Quick Undo & Enter in radial wheel", "Adds \u21a9 Undo & \u21b5 Enter alongside Toolbar, Settings, Keyboard & Languages.", RamblerEnhancementsSettings::readRadialWheelQuickActionsEnabled, RamblerEnhancementsSettings::writeRadialWheelQuickActionsEnabled, onRefresh);
        addBool(act, c, "Live voice commands (EN & Bangla)", "Undo, scratch that, delete word/sentence, clear all, send, new line, switch language & expand/shrink by voice.", RamblerEnhancementsSettings::readVoiceControlCommandsEnabled, RamblerEnhancementsSettings::writeVoiceControlCommandsEnabled, onRefresh);
        addOptRow(act, c, "Default orientation", OPT_ORB_ORIENTATION, RamblerEnhancementsSettings.readFloatingToolbarOrientation(act), "Default orientation", null, false,
                ch -> { RamblerEnhancementsSettings.writeFloatingToolbarOrientation(act, ch); toast(act, "Default orientation: " + findOpt(OPT_ORB_ORIENTATION, ch).badge); }, onRefresh);
        addBool(act, c, "Auto-start dictation", "Start Rambler+ automatically when opening the Floating Voice Toolbar.", RamblerEnhancementsSettings::readFloatingToolbarAutoStart, RamblerEnhancementsSettings::writeFloatingToolbarAutoStart, onRefresh);
        addSettingsRow(act, c, "Reset positions", "Restore default screen coordinates for Toolbar and Orb.", "Reset", true,
                () -> { RamblerEnhancementsSettings.resetFloatingToolbarPositions(act); toast(act, "Floating Toolbar & Orb positions reset."); onRefresh.run(); });
        boolean customOrder = !RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER.equals(RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(act));
        addSettingsRow(act, c, "Reset toolbar button order", "Long-press any toolbar button (Settings, Flip, Shrink, Enter, Keyboard, Mic, or handle) to drag & rearrange all 8 buttons live.",
                customOrder ? "Custom \u00b7 Reset" : "Default", true, () -> {
                    boolean ok = RamblerEnhancementsSettings.resetFloatingToolbarButtonOrder(act);
                    if (ok) RamblerVoiceOrbRuntime.refreshToolbarButtonOrderFromSettings(act);
                    toast(act, ok ? "Floating Toolbar button order reset to default." : "Could not reset Floating Toolbar button order."); onRefresh.run();
                });

        addSectionHeader(act, c, "Google Seamless voice typing", pal);
        boolean nativeVt = RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(act);
        addToggleRow(act, c, "Google Seamless voice typing", null, "Optional: enable Google's built-in Seamless voice toolbar alongside Rambler's Floating Toolbar.", nativeVt, ch -> {
            RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(act); applyVoiceToolbarFlag(act, RamblerEnhancementsSettings::writeNativeVoiceToolbarEnabled, ch); onRefresh.run();
        });
        if (nativeVt) {
            addToggleRow(act, c, "Auto-collapse on first mic tap", null, "Collapse the full keyboard into Google's Seamless toolbar on first mic tap.", RamblerEnhancementsSettings.readAutoCollapseOnMic(act), ch -> { applyVoiceToolbarFlag(act, RamblerEnhancementsSettings::writeAutoCollapseOnMic, ch); onRefresh.run(); });
            addToggleRow(act, c, "Open directly into Seamless toolbar", null, "Open text fields directly into Google's collapsed Seamless toolbar.", RamblerEnhancementsSettings.readDirectToVoiceToolbar(act), ch -> { applyVoiceToolbarFlag(act, RamblerEnhancementsSettings::writeDirectToVoiceToolbar, ch); onRefresh.run(); });
        }
        addFooterNote(act, c, "Tip: Hold the Orb (0.2s) for Toolbar, Settings, Keyboard & Languages. On the Toolbar, long-press a button to drag-rearrange all 8 buttons, or hold the Language chip for + Languages.", 8);
    }

    private static void addPreviewContainer(Context ctx, LinearLayout c, View p, int h) { LinearLayout.LayoutParams lp = matchHeight(ctx, h); lp.topMargin = dp(ctx, 6); lp.bottomMargin = dp(ctx, 12); c.addView(p, lp); }
    private static void addFullAreaGlowBool(Context ctx, LinearLayout c, RamblerWaveformSettings.SettingsSnapshot snap, Runnable onRefresh) {
        addBool(ctx, c, "Full-area animation & toolbar glow", "Expands animations across the entire dictation bar and Floating Toolbar pill surface (turn off for compact / border-only).", x -> snap.isFullBarGlowEnabled(), RamblerWaveformSettings::writeFullBarGlowEnabled, onRefresh);
    }
    private static void applyVoiceToolbarFlag(Context ctx, BiConsumer<Context, Boolean> w, boolean ch) { w.accept(ctx, ch); RamblerHiddenFlagOverrideRuntime.applyVoiceToolbarOverrides(ctx); RamblerFlagRuntime.refreshLiveFlags(); }

    private static void addStyleColorComboCards(RamblerEnhancementsActivity act, LinearLayout c, RamblerWaveformSettings.SettingsSnapshot snap, boolean orbOnly, boolean enabled, Runnable onRefresh) {
        RamblerWaveformDialogs.Palette pal = palette(act); LinearLayout sr = row(act), cr = row(act);
        sr.addView(buildComboCard(act, pal, orbOnly ? "ORB LISTENING" : "LISTENING", displayListening(snap.getListeningStyle()), null, false, true, () -> openAnimationDialog(act, orbOnly, false, snap, onRefresh)), weight1(act, 0, 4));
        sr.addView(buildComboCard(act, pal, orbOnly ? "ORB PROCESSING" : "PROCESSING", enabled ? displayProcessing(snap.getProcessingStyle()) : "Stock", null, true, enabled, () -> openAnimationDialog(act, orbOnly, true, snap, onRefresh)), weight1(act, 4, 0));
        c.addView(sr, matchWrap(act, 0, 8));
        SharedPreferences prefs = RamblerWaveformSettings.preferencesOrNull(act);
        String lSel = orbOnly ? RamblerWaveformSettings.readOrbListeningColorSelection(prefs) : RamblerWaveformSettings.readListeningColorSelection(prefs),
                pSel = orbOnly ? RamblerWaveformSettings.readOrbProcessingColorSelection(prefs) : RamblerWaveformSettings.readProcessingColorSelection(prefs),
                lCust = orbOnly ? RamblerWaveformSettings.readOrbListeningCustomColor(prefs) : RamblerWaveformSettings.readListeningCustomColor(prefs),
                pCust = orbOnly ? RamblerWaveformSettings.readOrbProcessingCustomColor(prefs) : RamblerWaveformSettings.readProcessingCustomColor(prefs),
                lv = snap.getListeningColorValue(), pv = snap.getProcessingColorValue();
        cr.addView(buildComboCard(act, pal, "Listening color", enabled ? displayColor(lv, false) : "Stock", lv, false, enabled, () -> openWaveformColorDialog(act, orbOnly, false, orbOnly ? "Orb listening color" : "Listening animation color", lv, lSel, lCust, snap, onRefresh)), weight1(act, 0, 4));
        cr.addView(buildComboCard(act, pal, "Processing color", enabled ? displayColor(pv, true) : "Stock", pv, true, enabled, () -> openWaveformColorDialog(act, orbOnly, true, orbOnly ? "Orb processing color" : "Processing animation color", pv, pSel, pCust, snap, onRefresh)), weight1(act, 4, 0));
        c.addView(cr, matchWrap(act, 0, 10));
    }
    private static LinearLayout buildComboCard(Context ctx, RamblerWaveformDialogs.Palette pal, String eyebrow, String val, String swVal, boolean proc, boolean en, Runnable onClick) {
        LinearLayout card = card(ctx, 12, 10, false), top = rowCenter(ctx);
        card.setEnabled(en); card.setClickable(en && onClick != null); card.setFocusable(en && onClick != null); card.setAlpha(en ? 1f : 0.55f);
        if (en && onClick != null) card.setOnClickListener(v -> onClick.run());
        if (swVal != null) { View sw = new View(ctx); sw.setBackground(RamblerWaveformDialogs.colorBadgeDrawable(ctx, swVal, proc, false)); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(ctx, 14), dp(ctx, 14)); lp.setMarginEnd(dp(ctx, 6)); top.addView(sw, lp); }
        top.addView(text(ctx, eyebrow, 11f, pal.secondary, true), weight1());
        top.addView(text(ctx, ctx.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? "\u2039" : "\u203a", 14f, en ? pal.accent : pal.secondary, true));
        card.addView(top); card.addView(text(ctx, val, 13.5f, pal.primary, true), matchWrap(ctx, 3, 0)); return card;
    }
    private static void writeWaveformPref(Context ctx, boolean orb, boolean proc, int kind, String v) {
        if (kind == 0) { if (orb) { if (proc) RamblerWaveformSettings.writeOrbProcessingStyle(ctx, v); else RamblerWaveformSettings.writeOrbListeningStyle(ctx, v); } else { if (proc) RamblerWaveformSettings.writeProcessingStyle(ctx, v); else RamblerWaveformSettings.writeListeningStyle(ctx, v); } }
        else if (kind == 1) { if (orb) { if (proc) RamblerWaveformSettings.writeOrbProcessingColor(ctx, v); else RamblerWaveformSettings.writeOrbListeningColor(ctx, v); } else { if (proc) RamblerWaveformSettings.writeProcessingColor(ctx, v); else RamblerWaveformSettings.writeListeningColor(ctx, v); } }
        else { if (orb) { if (proc) RamblerWaveformSettings.writeOrbProcessingCustomColor(ctx, v); else RamblerWaveformSettings.writeOrbListeningCustomColor(ctx, v); } else { if (proc) RamblerWaveformSettings.writeProcessingCustomColor(ctx, v); else RamblerWaveformSettings.writeListeningCustomColor(ctx, v); } }
    }
    private static void openAnimationDialog(RamblerEnhancementsActivity act, boolean orbOnly, boolean isProc, RamblerWaveformSettings.SettingsSnapshot snap, Runnable onRefresh) {
        String title = (orbOnly ? "Orb " : "") + (isProc ? (orbOnly ? "processing" : "Processing") : (orbOnly ? "listening" : "Listening")) + " animation";
        String cap = orbOnly ? ("Shown around the Floating Toolbar & Orb while " + (isProc ? "transcribing." : "speaking.")) : (isProc ? "Shown briefly after you stop speaking while Rambler transcribes." : "Shown while you speak. Tap an option to preview.");
        RamblerWaveformDialogs.showAnimationChoiceDialog(act, title, cap, isProc ? PROCESSING_LABELS : LISTENING_LABELS, isProc ? PROCESSING_DESCS : LISTENING_DESCS,
                isProc ? PROCESSING_VALUES : LISTENING_VALUES, isProc ? snap.getProcessingStyle() : snap.getListeningStyle(), snap, isProc, sel -> {
                    writeWaveformPref(act, orbOnly, isProc, 0, sel);
                    String brand = RamblerWaveformSettings.brandColorForStyle(sel), prev = isProc ? snap.getProcessingColorValue() : snap.getListeningColorValue();
                    if (brand != null && (RamblerWaveformSettings.isHexDefault(prev) || RamblerWaveformSettings.isBrandColor(prev))) writeWaveformPref(act, orbOnly, isProc, 1, brand);
                    else if (RamblerWaveformSettings.isFullAreaStyle(sel) && RamblerWaveformSettings.isBrandColor(prev)) writeWaveformPref(act, orbOnly, isProc, 1, RamblerWaveformSettings.COLOR_HEX_DEFAULT);
                    onRefresh.run();
                });
    }
    private static void openWaveformColorDialog(RamblerEnhancementsActivity act, boolean orb, boolean proc, String title, String cur, String sel, String cust, RamblerWaveformSettings.SettingsSnapshot snap, Runnable onRefresh) {
        String[] summaries = {"Adaptive style palette", "System accent", "Blue \u00b7 Iris \u00b7 Sky", "Terracotta \u00b7 Cream", "Teal \u00b7 Cyan \u00b7 Ice", "Periwinkle \u00b7 Rose \u00b7 Gold",
                COLOR_VALUES[6], COLOR_VALUES[7], COLOR_VALUES[8], COLOR_VALUES[9], COLOR_VALUES[10], COLOR_VALUES[11], COLOR_VALUES[12], COLOR_VALUES[13], cust == null ? "" : cust};
        RamblerWaveformDialogs.showPaletteDialog(act, title, proc ? PROCESSING_COLOR_LABELS : LISTENING_COLOR_LABELS, summaries, COLOR_VALUES, sel, snap, proc, () -> {
            String fb = proc ? RamblerWaveformSettings.DEFAULT_CUSTOM_PROCESSING_HEX : RamblerWaveformSettings.DEFAULT_CUSTOM_LISTENING_HEX;
            String init = cust != null ? cust : (RamblerWaveformSettings.tryNormalizeColorHex(cur) != null ? cur : fb);
            RamblerWaveformDialogs.showColorPickerDialog(act, title, init, snap, proc, hex -> { writeWaveformPref(act, orb, proc, 2, hex); onRefresh.run(); });
        }, s -> { writeWaveformPref(act, orb, proc, 1, s); onRefresh.run(); });
    }
    private static void addFullAreaStudioGrid(Context ctx, LinearLayout c, RamblerWaveformSettings.SettingsSnapshot snap, boolean orbOnly, boolean isProc, Runnable onRefresh) {
        RamblerWaveformDialogs.Palette pal = palette(ctx); LinearLayout w = col(ctx);
        w.addView(text(ctx, "Full-Area Studio (15 live animations)", 12.5f, pal.secondary, true), matchWrap(ctx, 0, 2));
        w.addView(text(ctx, "Tap any Matrix, Plasma, or 3D Sphere tile to animate both stages across bar, Toolbar & Orb.", 11.2f, pal.secondary, false), matchWrap(ctx, 0, 6));
        RamblerFullAreaStyleGridView grid = new RamblerFullAreaStyleGridView(ctx);
        String st = snap == null ? null : (isProc ? snap.getProcessingStyle() : snap.getListeningStyle()), col = snap == null ? RamblerWaveformSettings.COLOR_HEX_DEFAULT : (isProc ? snap.getProcessingColorValue() : snap.getListeningColorValue());
        grid.setSelectionState(RamblerWaveformSettings.isFullAreaStyle(st) ? st : null, RamblerWaveformDialogs.gridPreviewColorSpec(col), isProc);
        grid.setOnStyleSelectedListener(style -> { RamblerWaveformSettings.applyFullAreaStyle(ctx, style, orbOnly); onRefresh.run(); });
        w.addView(grid, matchWrap(ctx, 0, 8)); c.addView(w, matchWrap(ctx, 0, 6));
    }
    private static void addAiBrandThemeStudio(Context ctx, LinearLayout c, RamblerWaveformSettings.SettingsSnapshot snap, boolean orbOnly, Runnable onRefresh) {
        RamblerWaveformDialogs.Palette pal = palette(ctx); String activePack = RamblerWaveformSettings.detectActiveThemePack(snap);
        LinearLayout w = col(ctx); w.addView(text(ctx, "1-Tap AI Brand Themes", 12.5f, pal.secondary, true), matchWrap(ctx, 0, 6));
        BrandPack[] packs = {
                new BrandPack(RamblerWaveformSettings.THEME_PACK_PERPLEXITY, "\u25ce Perplexity", "Whole-bar fluid & 3D orb", RamblerAiBrandWaveformRenderer.PERPLEXITY_CYAN_ARGB, RamblerAiBrandWaveformRenderer.PERPLEXITY_DEEP_ARGB, RamblerAiBrandWaveformRenderer.PERPLEXITY_CYAN_ARGB, RamblerAiBrandWaveformRenderer.PERPLEXITY_MINT_ARGB),
                new BrandPack(RamblerWaveformSettings.THEME_PACK_GEMINI, "\u2726 Gemini", "Diffused plasma & sparkle", RamblerAiBrandWaveformRenderer.GEMINI_BLUE, RamblerAiBrandWaveformRenderer.GEMINI_BLUE, RamblerAiBrandWaveformRenderer.GEMINI_INDIGO, RamblerAiBrandWaveformRenderer.GEMINI_VIOLET, RamblerAiBrandWaveformRenderer.GEMINI_CYAN),
                new BrandPack(RamblerWaveformSettings.THEME_PACK_CLAUDE, "\u2733 Claude", "Mini Clawd & terracotta", RamblerAiBrandWaveformRenderer.CLAUDE_TERRA_ARGB, RamblerAiBrandWaveformRenderer.CLAUDE_DEEP_ARGB, RamblerAiBrandWaveformRenderer.CLAUDE_TERRA_ARGB, RamblerAiBrandWaveformRenderer.CLAUDE_AMBER_ARGB),
                new BrandPack(RamblerWaveformSettings.THEME_PACK_SIRI, "\u25c8 Siri Aura", "Apple pastel nebula mesh", RamblerAiBrandWaveformRenderer.SIRI_AMETHYST_ARGB, RamblerAiBrandWaveformRenderer.SIRI_PERIWINKLE_ARGB, RamblerAiBrandWaveformRenderer.SIRI_AMETHYST_ARGB, RamblerAiBrandWaveformRenderer.SIRI_ROSE_ARGB, RamblerAiBrandWaveformRenderer.SIRI_APRICOT_ARGB),
                new BrandPack(RamblerWaveformSettings.THEME_PACK_LIQUID_GLASS, "\u25c7 Liquid Glass", "Frosted caustic & studio EQ", pal.accent, 0xFFE2E8F0, 0xFF94A3B8, 0xFFF8FAFC),
                new BrandPack(RamblerWaveformSettings.THEME_PACK_HEX, "\u25cf Dot Classic", "Dot Scope, Flow & Pearl", pal.accent, 0xFFDBD4C4, 0xFF7FA6E8)
        };
        for (int r = 0; r < 3; r++) {
            LinearLayout row = row(ctx);
            for (int colIdx = 0; colIdx < 2; colIdx++) {
                BrandPack pack = packs[r * 2 + colIdx]; boolean sel = pack.id.equals(activePack);
                LinearLayout card = col(ctx, 12, 10, 12, 10), top = rowCenter(ctx);
                card.setClickable(true); card.setFocusable(true); card.setSelected(sel);
                card.setBackground(roundedBg(ctx, sel ? pal.selected : pal.surface, 14, sel ? 2 : 1, sel ? pack.accent : pal.stroke));
                View sw = new View(ctx); GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, pack.gradient); g.setShape(GradientDrawable.OVAL); sw.setBackground(g);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(ctx, 14), dp(ctx, 14)); slp.setMarginEnd(dp(ctx, 7)); top.addView(sw, slp);
                top.addView(text(ctx, pack.label, 13.5f, pal.primary, true), weight1()); if (sel) top.addView(text(ctx, "\u2713", 13f, pack.accent, true));
                card.addView(top); card.addView(text(ctx, pack.desc, 11.2f, pal.secondary, false), matchWrap(ctx, 3, 0));
                card.setOnClickListener(v -> { RamblerWaveformSettings.applyThemePack(ctx, pack.id, orbOnly); onRefresh.run(); });
                row.addView(card, weight1(ctx, colIdx == 0 ? 0 : 4, colIdx == 0 ? 4 : 0));
            }
            w.addView(row, matchWrap(ctx, 0, 8));
        }
        c.addView(w, matchWrap(ctx, 0, 6));
    }
}
