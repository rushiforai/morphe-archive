package nl.johninnl.soundcloud;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Liquid Glass settings screen with presets (plain JSON, tap to apply, long-press for menu,
 * delete button on user presets), smooth slider gliding on preset apply, and interactive
 * live AGSL preview.
 */
final class LiquidGlassSettingsPage {

    private static final String HIGHLIGHT_SHADER =
            "uniform float2 size;\n" +
            "layout(color) uniform half4 color;\n" +
            "uniform float radius;\n" +
            "uniform float2 position;\n" +
            "half4 main(float2 coord) {\n" +
            "    float dist = distance(coord, position);\n" +
            "    float intensity = smoothstep(radius, radius * 0.5, dist);\n" +
            "    return color * intensity;\n" +
            "}\n";

    interface PreviewHandle {
        void onConfigChanged();
        void stop();
    }

    private final MorpheSettingsDialog host;
    private final Context ctx;
    private ScrollView scroll;
    private LinearLayout list;
    private GlassPreviewView preview;

    private LiquidGlassSettingsPage(MorpheSettingsDialog host) {
        this.host = host;
        this.ctx = host.activity;
    }

    static View build(MorpheSettingsDialog host, PreviewHandle[] outHandle) {
        LiquidGlassSettingsPage page = new LiquidGlassSettingsPage(host);
        View v = page.createRoot();
        if (outHandle != null && outHandle.length > 0) {
            outHandle[0] = page.preview;
        }
        return v;
    }

    private View createRoot() {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout previewCard = host.makeCard();
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pLp.setMargins(host.dp(14), host.dp(2), host.dp(14), host.dp(8));

        LinearLayout headerRow = new LinearLayout(ctx);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setPadding(host.dp(14), host.dp(10), host.dp(14), host.dp(4));

        TextView title = new TextView(ctx);
        title.setText(s("morphe_lg_preview", "Live preview"));
        title.setTextColor(host.subInk);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        headerRow.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView hint = new TextView(ctx);
        hint.setText(s("morphe_lg_preview_hint", "Drag the tabs"));
        hint.setTextColor(host.subInk);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        headerRow.addView(hint);
        previewCard.addView(headerRow);

        preview = new GlassPreviewView(ctx, host.dark, host.accent);
        LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, host.dp(168));
        pvLp.setMargins(host.dp(10), host.dp(4), host.dp(10), host.dp(10));
        previewCard.addView(preview, pvLp);

        root.addView(previewCard, pLp);

        scroll = new ScrollView(ctx);
        list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(host.dp(14), 0, host.dp(14), host.dp(32) + host.bottomInsetPx);
        scroll.addView(list);

        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        rebuildSections(false, true);
        preview.startLoop();
        return root;
    }

    private void rebuildSections(boolean preserveScroll, boolean animateCards) {
        final int savedY = preserveScroll ? scroll.getScrollY() : 0;
        list.removeAllViews();
        host.clearBindings();

        LiquidGlassConfig.Snapshot lg = LiquidGlassConfig.get();
        int idx = 0;

        // ── General ──
        LinearLayout genCard = host.makeCard();
        host.addSwitchRow(genCard, LiquidGlassConfig.K_ENABLED,
                s("morphe_lg_enable", "Enable Liquid Glass"),
                s("morphe_lg_enable_sub", "Turn glass tab bar and mini-player on or off"),
                lg.enabled,
                on -> {
                    MorphePrefs.putBoolean(LiquidGlassConfig.K_ENABLED, on);
                    if (preview != null) preview.onConfigChanged();
                }, true);
        host.addSwitchRow(genCard, LiquidGlassConfig.K_GLASS_SLIDERS,
                s("morphe_lg_glass_sliders", "Glass sliders"),
                s("morphe_lg_glass_sliders_sub", "Use frosted lens thumbs inside Patch settings"),
                lg.glassSliders,
                on -> {
                    MorphePrefs.putBoolean(LiquidGlassConfig.K_GLASS_SLIDERS, on);
                    rebuildSections(true, false);
                }, false);
        list.addView(genCard);
        if (animateCards) host.staggerAppear(genCard, idx++);

        // ── Presets ──
        host.addSectionTitle(list, s("morphe_viz_section_presets", "Presets"));
        LinearLayout presetCard = host.makeCard();
        host.addNavRow(presetCard,
                s("morphe_viz_presets_browse", "Presets"),
                s("morphe_lg_presets_sub", "Tap to apply, hold for options"),
                this::showPresetsDialog, true);
        host.addNavRow(presetCard,
                s("morphe_viz_preset_save", "Save current look"),
                null,
                this::showSavePresetDialog, true);
        host.addNavRow(presetCard,
                s("morphe_viz_preset_import", "Import JSON"),
                s("morphe_viz_preset_import_sub", "Paste preset JSON settings"),
                this::showImportPresetDialog, true);
        host.addNavRow(presetCard,
                s("morphe_viz_reset_defaults", "Reset to defaults"),
                null,
                () -> {
                    LiquidGlassConfig.restoreAllBuiltins();
                    applyPresetSmooth(LiquidGlassConfig.buildPresetJson(LiquidGlassConfig.PRESET_DEFAULT));
                    host.toast(s("morphe_lg_toast_reset", "Liquid Glass settings reset"));
                }, false);
        list.addView(presetCard);
        if (animateCards) host.staggerAppear(presetCard, idx++);

        // ── Glass Optics ──
        host.addSectionTitle(list, s("morphe_lg_section_optics", "Glass optics"));
        LinearLayout optCard = host.makeCard();
        host.addSliderRow(optCard, LiquidGlassConfig.K_TRANSPARENCY,
                s("morphe_lg_transparency", "Transparency"),
                null,
                0f, 100f, 1f, 0f, 100f,
                lg.transparencyPct, "%.0f%%",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_TRANSPARENCY, v), true);
        host.addSliderRow(optCard, LiquidGlassConfig.K_BLUR_DP,
                s("morphe_lg_blur", "Backdrop blur"),
                null,
                0f, 24f, 0.5f, 0f, 32f,
                lg.blurDp, "%.1f dp",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_BLUR_DP, v), true);
        host.addSliderRow(optCard, LiquidGlassConfig.K_SATURATION,
                s("morphe_lg_saturation", "Backdrop saturation"),
                null,
                0.25f, 2.5f, 0.05f, 0f, 3.0f,
                lg.saturation, "%.2f",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_SATURATION, v), true);
        host.addSliderRow(optCard, LiquidGlassConfig.K_REFRACTION_DP,
                s("morphe_lg_refraction", "Refraction depth"),
                s("morphe_lg_refraction_sub", "Edge lens distortion (Android 13+)"),
                0f, 56f, 1f, 0f, 80f,
                lg.refractionDp, "%.0f dp",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_REFRACTION_DP, v), true);
        host.addSliderRow(optCard, LiquidGlassConfig.K_MINI_REFR_SCALE,
                s("morphe_lg_mini_refr_scale", "Mini-player refraction"),
                s("morphe_lg_mini_refr_scale_sub", "Ratio relative to the tab bar"),
                0f, 1.5f, 0.05f, 0f, 2.0f,
                lg.miniRefractionScale, "%.2f\u00D7",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_MINI_REFR_SCALE, v), true);
        host.addSliderRow(optCard, LiquidGlassConfig.K_DISPERSION,
                s("morphe_lg_dispersion", "RGB dispersion"),
                s("morphe_lg_dispersion_sub", "Chromatic prism edge split"),
                0f, 3.0f, 0.05f, 0f, 4.0f,
                lg.dispersion, "%.2f",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_DISPERSION, v), true);
        host.addSliderRow(optCard, LiquidGlassConfig.K_LENS_DISP_SCALE,
                s("morphe_lg_lens_disp_scale", "Active lens dispersion"),
                null,
                0f, 2.0f, 0.05f, 0f, 3.0f,
                lg.lensDispersionScale, "%.2f\u00D7",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_LENS_DISP_SCALE, v), true);
        host.addSliderRow(optCard, LiquidGlassConfig.K_DEPTH_EFFECT,
                s("morphe_lg_depth", "Depth bulge"),
                s("morphe_lg_depth_sub", "Curved surface magnification"),
                0f, 1.5f, 0.05f, 0f, 2.0f,
                lg.depthEffect, "%.2f",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_DEPTH_EFFECT, v), true);
        host.addSliderRow(optCard, LiquidGlassConfig.K_RIM_ALPHA,
                s("morphe_lg_rim_alpha", "Edge rim highlight"),
                null,
                0f, 150f, 5f, 0f, 200f,
                lg.rimAlpha * 100f, "%.0f%%",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_RIM_ALPHA, v / 100f), true);
        host.addSwitchRow(optCard, LiquidGlassConfig.K_SHEEN,
                s("morphe_lg_sheen", "Glass sheen"),
                s("morphe_lg_sheen_sub", "Soft top-to-bottom glossy reflection"),
                lg.sheenEnabled,
                on -> MorphePrefs.putBoolean(LiquidGlassConfig.K_SHEEN, on), false);
        list.addView(optCard);
        if (animateCards) host.staggerAppear(optCard, idx++);

        // ── Tab Bar & Lens ──
        host.addSectionTitle(list, s("morphe_lg_section_bar", "Tab bar & lens"));
        LinearLayout barCard = host.makeCard();
        host.addSliderRow(barCard, LiquidGlassConfig.K_CAPSULE_MARGIN,
                s("morphe_lg_margin", "Side margin"),
                null,
                4f, 32f, 1f, 0f, 48f,
                lg.capsuleMarginDp, "%.0f dp",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_CAPSULE_MARGIN, v), true);
        host.addSliderRow(barCard, LiquidGlassConfig.K_ICON_SIZE,
                s("morphe_lg_icon_size", "Icon size"),
                null,
                24f, 32f, 1f, 24f, 32f,
                lg.iconSizeDp, "%.0f dp",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_ICON_SIZE, v), true);
        host.addSwitchRow(barCard, LiquidGlassConfig.K_HIDE_PLUS_ICON,
                s("morphe_lg_hide_plus", "Hide + button"),
                s("morphe_lg_hide_plus_sub", "Remove Create/Upload tab (restart app to apply)"),
                lg.hidePlusIcon,
                on -> {
                    MorphePrefs.putBoolean(LiquidGlassConfig.K_HIDE_PLUS_ICON, on);
                    host.toast(s("morphe_lg_restart_hint", "Restart SoundCloud to apply"));
                    if (preview != null) preview.onConfigChanged();
                }, true);
        host.addSwitchRow(barCard, LiquidGlassConfig.K_SHOW_PLUS_CHIP,
                s("morphe_lg_plus_chip", "Frosted + button pill"),
                s("morphe_lg_plus_chip_sub", "Glass pill background behind the + icon"),
                lg.showPlusChip,
                on -> MorphePrefs.putBoolean(LiquidGlassConfig.K_SHOW_PLUS_CHIP, on), true);
        host.addSliderRow(barCard, LiquidGlassConfig.K_LENS_PRESS_SCALE,
                s("morphe_lg_lens_scale", "Lens press scale"),
                s("morphe_lg_lens_scale_sub", "How much the active lens expands"),
                1.05f, 1.65f, 0.02f, 1.0f, 2.0f,
                lg.lensPressScale, "%.2f\u00D7",
                v -> MorphePrefs.putFloat(LiquidGlassConfig.K_LENS_PRESS_SCALE, v), true);
        host.addSwitchRow(barCard, LiquidGlassConfig.K_LENS_HIGHLIGHT,
                s("morphe_lg_lens_highlight", "Touch highlight glow"),
                s("morphe_lg_lens_highlight_sub", "Radial glow under finger inside the bar"),
                lg.lensHighlight,
                on -> MorphePrefs.putBoolean(LiquidGlassConfig.K_LENS_HIGHLIGHT, on), false);
        list.addView(barCard);
        if (animateCards) host.staggerAppear(barCard, idx++);

        // ── Mini-player & Gestures ──
        host.addSectionTitle(list, s("morphe_lg_section_mini", "Mini-player & gestures"));
        LinearLayout miniCard = host.makeCard();
        host.addSwitchRow(miniCard, LiquidGlassConfig.K_MINI_HIDE_FOLLOW,
                s("morphe_lg_hide_follow", "Hide Follow button"),
                s("morphe_lg_hide_follow_sub", "More room for track title on the mini-player"),
                lg.miniHideFollow,
                on -> MorphePrefs.putBoolean(LiquidGlassConfig.K_MINI_HIDE_FOLLOW, on), true);
        host.addSwitchRow(miniCard, LiquidGlassConfig.K_MINI_SWIPE_NEXT,
                s("morphe_lg_swipe_next", "Swipe down: Play next"),
                s("morphe_lg_swipe_next_sub", "Pull mini-player down to queue the track next"),
                lg.miniSwipeNext,
                on -> MorphePrefs.putBoolean(LiquidGlassConfig.K_MINI_SWIPE_NEXT, on), true);
        host.addSwitchRow(miniCard, LiquidGlassConfig.K_MINI_LONG_PRESS,
                s("morphe_lg_long_press", "Long press: Track menu"),
                s("morphe_lg_long_press_sub", "Hold mini-player to open track actions"),
                lg.miniLongPressMenu,
                on -> MorphePrefs.putBoolean(LiquidGlassConfig.K_MINI_LONG_PRESS, on), true);
        host.addSwitchRow(miniCard, LiquidGlassConfig.K_MINI_PULL_GLOW,
                s("morphe_lg_pull_glow", "Pull-down glow"),
                s("morphe_lg_pull_glow_sub", "Additive glass shimmer while pulling down"),
                lg.miniPullGlow,
                on -> MorphePrefs.putBoolean(LiquidGlassConfig.K_MINI_PULL_GLOW, on), true);
        host.addSwitchRow(miniCard, LiquidGlassConfig.K_PLAY_RING_GLOW,
                s("morphe_lg_play_ring_glow", "Play ring glow"),
                null,
                lg.playRingGlow,
                on -> MorphePrefs.putBoolean(LiquidGlassConfig.K_PLAY_RING_GLOW, on), true);
        host.addSwitchRow(miniCard, LiquidGlassConfig.K_ACCENT_CONTROLS,
                s("morphe_lg_accent_controls", "Theme accent controls"),
                s("morphe_lg_accent_controls_sub", "Sync play ring & heart with Theme patch / Monet"),
                lg.accentControls,
                on -> MorphePrefs.putBoolean(LiquidGlassConfig.K_ACCENT_CONTROLS, on), true);
        host.addSwitchRow(miniCard, LiquidGlassConfig.K_ZALGO_FILTER,
                s("morphe_lg_zalgo_filter", "Clean glitch text"),
                s("morphe_lg_zalgo_filter_sub", "Strip Zalgo combining marks in titles"),
                lg.zalgoFilter,
                on -> MorphePrefs.putBoolean(LiquidGlassConfig.K_ZALGO_FILTER, on), true);
        host.addSwitchRow(miniCard, LiquidGlassConfig.K_HAPTICS,
                s("morphe_lg_haptics", "Haptic feedback"),
                null,
                lg.haptics,
                on -> MorphePrefs.putBoolean(LiquidGlassConfig.K_HAPTICS, on), false);
        list.addView(miniCard);
        if (animateCards) host.staggerAppear(miniCard, idx);

        if (preserveScroll) {
            scroll.post(() -> scroll.scrollTo(0, savedY));
        }
    }

    private void applyPresetSmooth(JSONObject data) {
        LiquidGlassConfig.applyPresetJson(data);
        LiquidGlassConfig.Snapshot lg = LiquidGlassConfig.get();

        host.animateSliderTo(LiquidGlassConfig.K_TRANSPARENCY, lg.transparencyPct);
        host.animateSliderTo(LiquidGlassConfig.K_BLUR_DP, lg.blurDp);
        host.animateSliderTo(LiquidGlassConfig.K_SATURATION, lg.saturation);
        host.animateSliderTo(LiquidGlassConfig.K_REFRACTION_DP, lg.refractionDp);
        host.animateSliderTo(LiquidGlassConfig.K_MINI_REFR_SCALE, lg.miniRefractionScale);
        host.animateSliderTo(LiquidGlassConfig.K_DISPERSION, lg.dispersion);
        host.animateSliderTo(LiquidGlassConfig.K_LENS_DISP_SCALE, lg.lensDispersionScale);
        host.animateSliderTo(LiquidGlassConfig.K_DEPTH_EFFECT, lg.depthEffect);
        host.animateSliderTo(LiquidGlassConfig.K_RIM_ALPHA, lg.rimAlpha * 100f);
        host.animateSliderTo(LiquidGlassConfig.K_CAPSULE_MARGIN, lg.capsuleMarginDp);
        host.animateSliderTo(LiquidGlassConfig.K_ICON_SIZE, lg.iconSizeDp);
        host.animateSliderTo(LiquidGlassConfig.K_LENS_PRESS_SCALE, lg.lensPressScale);

        host.setSwitchSilent(LiquidGlassConfig.K_SHEEN, lg.sheenEnabled);
        host.setSwitchSilent(LiquidGlassConfig.K_SHOW_PLUS_CHIP, lg.showPlusChip);
        host.setSwitchSilent(LiquidGlassConfig.K_LENS_HIGHLIGHT, lg.lensHighlight);
        host.setSwitchSilent(LiquidGlassConfig.K_MINI_HIDE_FOLLOW, lg.miniHideFollow);
        host.setSwitchSilent(LiquidGlassConfig.K_MINI_SWIPE_NEXT, lg.miniSwipeNext);
        host.setSwitchSilent(LiquidGlassConfig.K_MINI_LONG_PRESS, lg.miniLongPressMenu);
        host.setSwitchSilent(LiquidGlassConfig.K_MINI_PULL_GLOW, lg.miniPullGlow);
        host.setSwitchSilent(LiquidGlassConfig.K_PLAY_RING_GLOW, lg.playRingGlow);
        host.setSwitchSilent(LiquidGlassConfig.K_ACCENT_CONTROLS, lg.accentControls);
        host.setSwitchSilent(LiquidGlassConfig.K_ZALGO_FILTER, lg.zalgoFilter);
        host.setSwitchSilent(LiquidGlassConfig.K_HAPTICS, lg.haptics);

        if (preview != null) preview.onConfigChanged();
    }

    private void showPresetsDialog() {
        Map<String, JSONObject> user = LiquidGlassConfig.loadUserPresets();
        List<MorpheSettingsDialog.PresetEntry> entries = new ArrayList<>();
        for (String id : LiquidGlassConfig.BUILTIN_IDS) {
            if (LiquidGlassConfig.isBuiltinHidden(id)) continue;
            entries.add(new MorpheSettingsDialog.PresetEntry(
                    LiquidGlassConfig.presetDisplayName(ctx, id),
                    LiquidGlassConfig.buildPresetJson(id),
                    id,
                    null));
        }
        for (Map.Entry<String, JSONObject> e : user.entrySet()) {
            entries.add(new MorpheSettingsDialog.PresetEntry(e.getKey(), e.getValue(), null, e.getKey()));
        }

        host.showPresetListDialog(
                s("morphe_viz_presets_browse", "Presets"),
                entries,
                new MorpheSettingsDialog.PresetCallbacks() {
                    @Override
                    public void onApply(MorpheSettingsDialog.PresetEntry entry) {
                        applyPresetSmooth(entry.data);
                        host.toast(String.format(Locale.ROOT,
                                s("morphe_viz_toast_applied", "Applied preset: %1$s"), entry.name));
                    }

                    @Override
                    public void onCopy(MorpheSettingsDialog.PresetEntry entry) {
                        try {
                            host.copyToClipboard(LiquidGlassConfig.exportPresetJson(entry.name, entry.data));
                            host.toast(s("morphe_viz_toast_copied", "Preset JSON copied"));
                        } catch (Exception e) {
                            host.toast(s("morphe_viz_toast_error", "Error") + ": " + e.getMessage());
                        }
                    }

                    @Override
                    public void onDelete(MorpheSettingsDialog.PresetEntry entry) {
                        if (entry.builtinId != null) {
                            LiquidGlassConfig.hideBuiltinPreset(entry.builtinId);
                            host.toast(s("morphe_viz_toast_deleted", "Preset deleted"));
                            return;
                        }
                        if (entry.userKey == null) return;
                        Map<String, JSONObject> map = LiquidGlassConfig.loadUserPresets();
                        map.remove(entry.userKey);
                        LiquidGlassConfig.saveUserPresets(map);
                        host.toast(s("morphe_viz_toast_deleted", "Preset deleted"));
                    }
                });
    }

    private void showSavePresetDialog() {
        host.showTextDialog(
                s("morphe_viz_preset_save", "Save current look"),
                s("morphe_viz_preset_name_hint", "Preset name"),
                "",
                raw -> {
                    String name = raw.trim();
                    if (name.isEmpty()) return;
                    Map<String, JSONObject> map = LiquidGlassConfig.loadUserPresets();
                    map.put(name, LiquidGlassConfig.snapshotToPresetJson(LiquidGlassConfig.get()));
                    LiquidGlassConfig.saveUserPresets(map);
                    host.toast(s("morphe_viz_toast_saved", "Preset saved"));
                });
    }

    private void showImportPresetDialog() {
        String initial = "";
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = cm != null ? cm.getPrimaryClip() : null;
            if (clip != null && clip.getItemCount() > 0) {
                CharSequence txt = clip.getItemAt(0).coerceToText(ctx);
                if (txt != null && txt.toString().trim().startsWith("{")) {
                    initial = txt.toString().trim();
                }
            }
        } catch (Throwable ignored) {
        }
        host.showTextDialog(
                s("morphe_viz_preset_import", "Import JSON"),
                "{ \"name\": \"...\", \"settings\": { ... } }",
                initial,
                raw -> {
                    try {
                        VisualizerConfig.DecodedPreset dec = LiquidGlassConfig.parsePresetJson(raw);
                        Map<String, JSONObject> map = LiquidGlassConfig.loadUserPresets();
                        map.put(dec.name, dec.settings);
                        LiquidGlassConfig.saveUserPresets(map);
                        applyPresetSmooth(dec.settings);
                        host.toast(String.format(Locale.ROOT,
                                s("morphe_viz_toast_applied", "Applied preset: %1$s"), dec.name));
                    } catch (Exception e) {
                        host.toast(s("morphe_viz_toast_import_fail", "Invalid preset JSON"));
                    }
                });
    }

    private String s(String key, String fallback) {
        return host.s(key, fallback);
    }

    // ── Isolated API 33+ AGSL renderer (safe on minSdk 32 ART verifier) ────

    private static final class AgslPreview {
        final RuntimeShader barShader;
        final RuntimeShader miniShader;
        final RuntimeShader lensShader;
        final RuntimeShader highlightShader;
        final RenderNode backdropNode;
        final RenderNode barGlassNode;
        final RenderNode miniGlassNode;
        final RenderNode lensGlassNode;
        final float[] radii = new float[4];

        AgslPreview() {
            barShader = new RuntimeShader(LiquidGlassControls.PILL_REFRACTION_DISPERSION_SHADER);
            miniShader = new RuntimeShader(LiquidGlassControls.PILL_REFRACTION_DISPERSION_SHADER);
            lensShader = new RuntimeShader(LiquidGlassControls.PILL_REFRACTION_DISPERSION_SHADER);
            highlightShader = new RuntimeShader(HIGHLIGHT_SHADER);
            backdropNode = new RenderNode("lg_prev_backdrop");
            barGlassNode = new RenderNode("lg_prev_bar");
            miniGlassNode = new RenderNode("lg_prev_mini");
            lensGlassNode = new RenderNode("lg_prev_lens");
        }

        RenderEffect makeBaseEffect(float blurPx, float sat) {
            ColorMatrix cm = new ColorMatrix();
            cm.setSaturation(sat);
            RenderEffect chain = RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(cm));
            if (blurPx > 0.2f) {
                chain = RenderEffect.createChainEffect(
                        RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP), chain);
            }
            return chain;
        }

        void drawGlassCapsule(Canvas canvas, RenderNode targetNode, RuntimeShader shader,
                              int w, int h, RectF rect, float radius,
                              float refPx, float depth, float dispersion,
                              RenderEffect baseEffect) {
            if (refPx > 0.5f || dispersion > 0.01f) {
                radii[0] = radii[1] = radii[2] = radii[3] = radius;
                shader.setFloatUniform("size", rect.width(), rect.height());
                shader.setFloatUniform("offset", -rect.left, -rect.top);
                shader.setFloatUniform("cornerRadii", radii);
                shader.setFloatUniform("refractionHeight", Math.max(1f, refPx));
                shader.setFloatUniform("refractionAmount", -Math.max(1f, refPx));
                shader.setFloatUniform("depthEffect", depth);
                shader.setFloatUniform("chromaticAberration", dispersion);
                targetNode.setRenderEffect(RenderEffect.createChainEffect(
                        RenderEffect.createRuntimeShaderEffect(shader, "content"), baseEffect));
            } else {
                targetNode.setRenderEffect(baseEffect);
            }
            targetNode.setPosition(0, 0, w, h);
            Canvas gc = targetNode.beginRecording(w, h);
            try {
                gc.drawRenderNode(backdropNode);
            } finally {
                targetNode.endRecording();
            }
            canvas.drawRenderNode(targetNode);
        }

        void drawHighlight(Canvas canvas, Paint paint, RectF barRect, float cx, float cy, float press) {
            paint.setBlendMode(BlendMode.PLUS);
            paint.setShader(null);
            paint.setColor(Color.argb(Math.round(255f * 0.08f * press), 255, 255, 255));
            canvas.drawRect(barRect, paint);
            highlightShader.setFloatUniform("size", barRect.width(), barRect.height());
            highlightShader.setColorUniform("color", Color.argb(Math.round(255f * 0.18f * press), 255, 255, 255));
            highlightShader.setFloatUniform("radius", barRect.height() * 1.2f);
            highlightShader.setFloatUniform("position", cx, cy);
            paint.setShader(highlightShader);
            canvas.drawRect(barRect, paint);
            paint.setShader(null);
            paint.setBlendMode(null);
        }
    }

    // ── Interactive Live Glass Preview View ─────────────────────────────────

    private static final class GlassPreviewView extends View implements PreviewHandle {
        private final boolean dark;
        private final int themeAccent;
        private final float density;
        private final AgslPreview agsl;

        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bgRect = new RectF();
        private final RectF miniRect = new RectF();
        private final RectF barRect = new RectF();
        private final RectF lensRect = new RectF();
        private final RectF tmpR = new RectF();
        private final Path clipPath = new Path();
        private final Path triPath = new Path();
        private final Matrix mat = new Matrix();

        private boolean running;
        private boolean dragging;
        private int lastTickTab = 0;
        private float springPos = 0f;
        private float springVel = 0f;
        private float targetPos = 0f;
        private float press = 0f;
        private float pressVel = 0f;
        private float pressTarget = 0f;
        private long lastNs;

        private final Runnable frame = new Runnable() {
            @Override
            public void run() {
                if (!running || !isAttachedToWindow()) return;
                invalidate();
            }
        };

        GlassPreviewView(Context ctx, boolean dark, int themeAccent) {
            super(ctx);
            this.dark = dark;
            this.themeAccent = themeAccent;
            this.density = ctx.getResources().getDisplayMetrics().density;
            AgslPreview helper = null;
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    helper = new AgslPreview();
                } catch (Throwable ignored) {
                }
            }
            this.agsl = helper;
            rimPaint.setStyle(Paint.Style.STROKE);
            sheenPaint.setStyle(Paint.Style.FILL);
            setWillNotDraw(false);
        }

        void startLoop() {
            running = true;
            lastNs = SystemClock.elapsedRealtimeNanos();
            invalidate();
        }

        @Override
        public void stop() {
            running = false;
            removeCallbacks(frame);
        }

        @Override
        public void onConfigChanged() {
            int maxTab = LiquidGlassConfig.get().hidePlusIcon ? 3 : 4;
            if (targetPos > maxTab) targetPos = maxTab;
            if (springPos > maxTab) springPos = maxTab;
            invalidate();
        }

        @Override
        protected void onDetachedFromWindow() {
            stop();
            super.onDetachedFromWindow();
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            float x = ev.getX();
            float y = ev.getY();
            if (action == MotionEvent.ACTION_DOWN) {
                if (y >= barRect.top - dp(10) && y <= barRect.bottom + dp(10)) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                    dragging = true;
                    pressTarget = 1f;
                    updateTargetFromX(x);
                    invalidate();
                    return true;
                }
                return false;
            }
            if (!dragging) return false;
            if (action == MotionEvent.ACTION_MOVE) {
                updateTargetFromX(x);
                invalidate();
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                dragging = false;
                pressTarget = 0f;
                int maxTab = LiquidGlassConfig.get().hidePlusIcon ? 3 : 4;
                targetPos = Math.max(0f, Math.min(maxTab, Math.round(targetPos)));
                invalidate();
                return true;
            }
            return false;
        }

        private void updateTargetFromX(float x) {
            int maxTab = LiquidGlassConfig.get().hidePlusIcon ? 3 : 4;
            float span = Math.max(1f, barRect.width() - dp(12));
            float norm = (x - (barRect.left + dp(6))) / span;
            targetPos = Math.max(0f, Math.min(maxTab, norm * maxTab));
            int rounded = Math.round(targetPos);
            if (rounded != lastTickTab) {
                lastTickTab = rounded;
                if (LiquidGlassConfig.get().haptics) {
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                }
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            long nowNs = SystemClock.elapsedRealtimeNanos();
            float dt = Math.min(0.05f, Math.max(0.001f, (nowNs - lastNs) / 1e9f));
            lastNs = nowNs;

            float cS = 2f * (float) Math.sqrt(620f);
            springVel += (-620f * (springPos - targetPos) - cS * springVel) * dt;
            springPos += springVel * dt;

            float cP = 2f * (float) Math.sqrt(750f);
            pressVel += (-750f * (press - pressTarget) - cP * pressVel) * dt;
            press = Math.max(0f, Math.min(1f, press + pressVel * dt));

            LiquidGlassConfig.Snapshot lg = LiquidGlassConfig.get();
            boolean hidePlus = lg.hidePlusIcon;
            int tabCount = hidePlus ? 4 : 5;
            float outerR = dp(16);
            bgRect.set(0f, 0f, w, h);

            int saveRoot = canvas.save();
            clipPath.reset();
            clipPath.addRoundRect(bgRect, outerR, outerR, Path.Direction.CW);
            canvas.clipPath(clipPath);

            double nowSec = nowNs / 1e9;
            boolean useAgsl = lg.enabled && (agsl != null && Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated());
            if (useAgsl) {
                agsl.backdropNode.setPosition(0, 0, w, h);
                Canvas bc = agsl.backdropNode.beginRecording(w, h);
                try {
                    drawBackdropArtwork(bc, w, h, nowSec);
                } finally {
                    agsl.backdropNode.endRecording();
                }
                canvas.drawRenderNode(agsl.backdropNode);
            } else {
                drawBackdropArtwork(canvas, w, h, nowSec);
            }

            // Fixed width for mini-player so Side Margin only moves the tab bar preview
            float miniMarginPx = dp(14f);
            float barMarginPx = lg.enabled ? dp(Math.min(32f, lg.capsuleMarginDp)) : dp(0f);
            float barH = dp(56);
            float barBot = h - dp(12);
            barRect.set(barMarginPx, barBot - barH, w - barMarginPx, barBot);
            float barR = lg.enabled ? (barH * 0.5f) : dp(8);

            float miniH = dp(52);
            float miniBot = barRect.top - dp(14);
            miniRect.set(miniMarginPx, miniBot - miniH, w - miniMarginPx, miniBot);
            float miniR = miniH * 0.5f;

            float op = 1f - lg.transparencyPct / 100f;
            int surfAlpha = lg.enabled
                    ? Math.round(28f + op * (dark ? 190f : 196f))
                    : 235;
            int surfColor = dark
                    ? Color.argb(surfAlpha, 18, 18, 22)
                    : Color.argb(surfAlpha, 244, 246, 252);

            Object baseEffect = useAgsl ? agsl.makeBaseEffect(dp(lg.blurDp), lg.saturation) : null;

            // 1. Mini-player capsule
            canvas.save();
            clipPath.reset();
            clipPath.addRoundRect(miniRect, miniR, miniR, Path.Direction.CW);
            canvas.clipPath(clipPath);
            if (useAgsl) {
                agsl.drawGlassCapsule(canvas, agsl.miniGlassNode, agsl.miniShader, w, h,
                        miniRect, miniR,
                        dp(lg.refractionDp * lg.miniRefractionScale),
                        lg.depthEffect,
                        lg.dispersion * 0.45f,
                        (RenderEffect) baseEffect);
            }
            p.reset();
            p.setAntiAlias(true);
            p.setColor(surfColor);
            canvas.drawRoundRect(miniRect, miniR, miniR, p);
            if (lg.enabled && lg.sheenEnabled) drawSheen(canvas, miniRect, miniR);
            if (VisualizerConfig.get().enabled) drawMockMiniWave(canvas, miniRect, nowSec);
            drawMiniMockControls(canvas, miniRect, lg);
            if (lg.enabled) drawRim(canvas, miniRect, miniR, dp(1f), 0.78f * lg.rimAlpha, -45f);
            canvas.restore();

            // 2. Bottom tab bar capsule
            canvas.save();
            clipPath.reset();
            clipPath.addRoundRect(barRect, barR, barR, Path.Direction.CW);
            canvas.clipPath(clipPath);
            if (useAgsl) {
                agsl.drawGlassCapsule(canvas, agsl.barGlassNode, agsl.barShader, w, h,
                        barRect, barR,
                        dp(lg.refractionDp),
                        lg.depthEffect,
                        lg.dispersion * 0.45f,
                        (RenderEffect) baseEffect);
            }
            p.reset();
            p.setAntiAlias(true);
            p.setColor(surfColor);
            canvas.drawRoundRect(barRect, barR, barR, p);
            if (lg.enabled && lg.sheenEnabled) drawSheen(canvas, barRect, barR);
            if (useAgsl && lg.lensHighlight && press > 0.01f) {
                float span = Math.max(1f, barRect.width() - dp(12));
                float hx = barRect.left + dp(6) + (springPos / Math.max(1, tabCount - 1)) * span;
                agsl.drawHighlight(canvas, p, barRect, hx, barRect.centerY(), press);
            }
            drawMockTabs(canvas, barRect, lg, tabCount, false);
            if (lg.enabled) drawRim(canvas, barRect, barR, dp(1f), 0.78f * lg.rimAlpha, -45f);
            canvas.restore();

            // 3. Sliding interactive glass lens (only when Liquid Glass is enabled)
            if (lg.enabled) {
                float innerL = barRect.left + dp(6);
                float innerW = Math.max(1f, barRect.width() - dp(12));
                float slotW = innerW / tabCount;
                float cx = innerL + slotW * (springPos + 0.5f);
                float cy = barRect.centerY();
                float scale = 1f + (lg.lensPressScale - 1f) * press;
                float lw = Math.min(slotW, dp(72)) * scale;
                float lh = Math.max(dp(34), barH - dp(8)) * scale;
                lensRect.set(cx - lw * 0.5f, cy - lh * 0.5f, cx + lw * 0.5f, cy + lh * 0.5f);
                float lensR = lh * 0.5f;

                canvas.save();
                clipPath.reset();
                clipPath.addRoundRect(lensRect, lensR, lensR, Path.Direction.CW);
                canvas.clipPath(clipPath);
                if (useAgsl && press > 0.01f && (lg.refractionDp > 0.5f || lg.dispersion > 0.01f)) {
                    agsl.drawGlassCapsule(canvas, agsl.lensGlassNode, agsl.lensShader, w, h,
                            lensRect, lensR,
                            dp(lg.refractionDp * 0.52f) * press,
                            1f,
                            lg.dispersion * lg.lensDispersionScale,
                            (RenderEffect) baseEffect);
                }
                p.reset();
                p.setAntiAlias(true);
                int restA = Math.round(38f * (1f - press));
                p.setColor(dark ? Color.argb(restA, 255, 255, 255) : Color.argb(Math.round(28f * (1f - press)), 0, 0, 0));
                canvas.drawRoundRect(lensRect, lensR, lensR, p);
                if (press > 0.01f) {
                    p.setColor(Color.argb(Math.round(28f * press), 255, 255, 255));
                    canvas.drawRoundRect(lensRect, lensR, lensR, p);
                }
                drawMockTabs(canvas, barRect, lg, tabCount, true);
                canvas.restore();

                if (press > 0.01f) {
                    drawRim(canvas, lensRect, lensR, dp(1.2f), press * lg.rimAlpha, 90f);
                } else {
                    rimPaint.setShader(null);
                    rimPaint.setStrokeWidth(dp(0.95f));
                    rimPaint.setColor(dark ? 0x36FFFFFF : 0x22000000);
                    canvas.drawRoundRect(lensRect, lensR, lensR, rimPaint);
                }
            }

            canvas.restoreToCount(saveRoot);

            if (running) {
                removeCallbacks(frame);
                postOnAnimation(frame);
            }
        }

        private void drawBackdropArtwork(Canvas c, int w, int h, double t) {
            p.reset();
            p.setAntiAlias(true);
            p.setShader(new LinearGradient(0f, 0f, w, h,
                    dark ? new int[]{0xFF151226, 0xFF0E1D2E, 0xFF1F1219}
                         : new int[]{0xFFE8ECF8, 0xFFF7EAF2, 0xFFE6F4F1},
                    null, Shader.TileMode.CLAMP));
            c.drawRect(0f, 0f, w, h, p);
            p.setShader(null);

            float ox1 = (float) (w * (0.28 + 0.16 * Math.sin(t * 0.7)));
            float oy1 = (float) (h * (0.45 + 0.20 * Math.cos(t * 0.55)));
            p.setColor(dark ? 0xCCFF5500 : 0xAAFF6A2B);
            c.drawCircle(ox1, oy1, dp(52), p);

            float ox2 = (float) (w * (0.72 + 0.14 * Math.cos(t * 0.6)));
            float oy2 = (float) (h * (0.58 + 0.18 * Math.sin(t * 0.5)));
            p.setColor(dark ? 0xCC7B2FF7 : 0xAA8E54E9);
            c.drawCircle(ox2, oy2, dp(48), p);

            float ox3 = (float) (w * (0.50 + 0.22 * Math.sin(t * 0.45 + 1.2)));
            float oy3 = (float) (h * (0.75 + 0.12 * Math.cos(t * 0.65)));
            p.setColor(dark ? 0xAA00D2FF : 0x9900B4DB);
            c.drawCircle(ox3, oy3, dp(40), p);

            p.setColor(dark ? 0x26FFFFFF : 0x26000000);
            p.setStrokeWidth(dp(4));
            float step = dp(24);
            for (float sx = -h; sx < w + h; sx += step) {
                c.drawLine(sx, 0f, sx + h * 0.75f, h, p);
            }
        }

        private void drawSheen(Canvas c, RectF r, float rad) {
            sheenPaint.setShader(new LinearGradient(r.centerX(), r.top, r.centerX(), r.bottom,
                    dark ? new int[]{0x22FFFFFF, 0x05FFFFFF, 0x18000000}
                         : new int[]{0x38FFFFFF, 0x06FFFFFF, 0x0A000000},
                    new float[]{0f, 0.42f, 1f}, Shader.TileMode.CLAMP));
            c.drawRoundRect(r, rad, rad, sheenPaint);
        }

        private void drawRim(Canvas c, RectF r, float rad, float stroke, float alphaScale, float deg) {
            if (alphaScale <= 0.01f) return;
            double a = deg * Math.PI / 180.0;
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            float cx = r.centerX();
            float cy = r.centerY();
            float hw = r.width() * 0.5f;
            float hh = r.height() * 0.5f;
            rimPaint.setStrokeWidth(stroke);
            rimPaint.setShader(new LinearGradient(
                    cx + sin * hw, cy - cos * hh,
                    cx - sin * hw, cy + cos * hh,
                    new int[]{
                            Color.argb(Math.min(255, Math.round(220 * alphaScale)), 255, 255, 255),
                            Color.argb(Math.min(255, Math.round(32 * alphaScale)), 255, 255, 255),
                            Color.argb(Math.min(255, Math.round(98 * alphaScale)), 255, 255, 255)
                    },
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            c.drawRoundRect(r, rad, rad, rimPaint);
        }

        private void drawMockMiniWave(Canvas c, RectF r, double t) {
            p.reset();
            p.setAntiAlias(true);
            p.setColor(dark ? 0x55FFFFFF : 0x33000000);
            int bars = 26;
            float bw = (r.width() - dp(20)) / bars;
            for (int i = 0; i < bars; i++) {
                float lvl = (float) (0.28 + 0.38 * Math.sin(t * 4.0 + i * 0.48) * Math.sin(t * 1.6 + i * 0.14));
                float bh = Math.max(dp(2), Math.abs(lvl) * r.height() * 0.65f);
                float bx = r.left + dp(10) + i * bw;
                tmpR.set(bx, r.bottom - bh, bx + Math.max(1f, bw - dp(2)), r.bottom);
                c.drawRoundRect(tmpR, dp(1.5f), dp(1.5f), p);
            }
        }

        private void drawMiniMockControls(Canvas c, RectF r, LiquidGlassConfig.Snapshot lg) {
            int ctrlAccent = lg.accentControls ? themeAccent : 0xFFFF5500;
            float cy = r.centerY();
            float playCx = r.left + dp(26);
            float ringR = dp(17);

            p.reset();
            p.setAntiAlias(true);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2.2f));
            p.setColor(dark ? 0x33FFFFFF : 0x22000000);
            c.drawCircle(playCx, cy, ringR, p);

            tmpR.set(playCx - ringR, cy - ringR, playCx + ringR, cy + ringR);
            p.setStrokeCap(Paint.Cap.ROUND);
            if (lg.playRingGlow) {
                p.setStrokeWidth(dp(4f));
                p.setColor(WidgetPaletteExtractor.withAlpha(ctrlAccent, 0x30));
                c.drawArc(tmpR, -90f, 220f, false, p);
            }
            p.setStrokeWidth(dp(2.2f));
            SweepGradient sg = new SweepGradient(playCx, cy,
                    new int[]{ctrlAccent, VisualizerConfig.lerpColor(ctrlAccent, Color.WHITE, 0.16f), ctrlAccent},
                    null);
            mat.setRotate(-90f, playCx, cy);
            sg.setLocalMatrix(mat);
            p.setShader(sg);
            c.drawArc(tmpR, -90f, 220f, false, p);
            p.setShader(null);

            p.setStyle(Paint.Style.FILL);
            p.setColor(dark ? 0xEEFFFFFF : 0xDD1A1C22);
            triPath.reset();
            triPath.moveTo(playCx - dp(3.5f), cy - dp(5.5f));
            triPath.lineTo(playCx + dp(5.5f), cy);
            triPath.lineTo(playCx - dp(3.5f), cy + dp(5.5f));
            triPath.close();
            c.drawPath(triPath, p);

            float tx = playCx + ringR + dp(12);
            p.setColor(dark ? 0xDDF0F2F5 : 0xCC16181E);
            c.drawRoundRect(tx, cy - dp(7), Math.min(r.right - dp(74), tx + dp(112)), cy - dp(1), dp(3), dp(3), p);
            p.setColor(dark ? 0x66FFFFFF : 0x44000000);
            c.drawRoundRect(tx, cy + dp(3), Math.min(r.right - dp(104), tx + dp(70)), cy + dp(7.5f), dp(2), dp(2), p);

            if (!lg.miniHideFollow) {
                p.setColor(dark ? 0x44FFFFFF : 0x22000000);
                float fx = r.right - dp(72);
                c.drawRoundRect(fx, cy - dp(10), fx + dp(32), cy + dp(10), dp(10), dp(10), p);
            }

            p.setColor(ctrlAccent);
            c.drawCircle(r.right - dp(22), cy, dp(6.5f), p);
        }

        private void drawMockTabs(Canvas c, RectF r, LiquidGlassConfig.Snapshot lg, int tabCount, boolean highlightAll) {
            float innerL = r.left + dp(6);
            float innerW = Math.max(1f, r.width() - dp(12));
            float slotW = innerW / tabCount;
            float iconHalf = dp(lg.iconSizeDp * 0.42f);
            float cy = r.centerY();
            // Kinds: [Home, Feed, (Plus), Search, Library]
            int[] kinds = lg.hidePlusIcon ? new int[]{0, 1, 3, 4} : new int[]{0, 1, 2, 3, 4};

            for (int i = 0; i < kinds.length; i++) {
                int kind = kinds[i];
                float cx = innerL + slotW * (i + 0.5f);
                boolean active = highlightAll || (Math.round(targetPos) == i);
                int col = active
                        ? (dark ? 0xFFFFFFFF : 0xFF14161C)
                        : (dark ? 0x88FFFFFF : 0x66000000);

                p.reset();
                p.setAntiAlias(true);
                p.setColor(col);
                if (kind == 2) {
                    if (lg.showPlusChip) {
                        tmpR.set(cx - dp(22), cy - dp(16), cx + dp(22), cy + dp(16));
                        p.setColor(dark ? 0x22FFFFFF : 0x16000000);
                        c.drawRoundRect(tmpR, dp(16), dp(16), p);
                        p.setStyle(Paint.Style.STROKE);
                        p.setStrokeWidth(dp(0.9f));
                        p.setColor(dark ? 0x5CFFFFFF : 0x40000000);
                        c.drawRoundRect(tmpR, dp(16), dp(16), p);
                    }
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(dp(2f));
                    p.setStrokeCap(Paint.Cap.ROUND);
                    p.setColor(dark ? 0xEBFFFFFF : 0xDD161616);
                    float arm = Math.min(dp(8), iconHalf);
                    c.drawLine(cx - arm, cy, cx + arm, cy, p);
                    c.drawLine(cx, cy - arm, cx, cy + arm, p);
                } else {
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(dp(1.8f));
                    if (kind == 0) {
                        triPath.reset();
                        triPath.moveTo(cx, cy - iconHalf);
                        triPath.lineTo(cx + iconHalf, cy - iconHalf * 0.1f);
                        triPath.lineTo(cx + iconHalf * 0.78f, cy + iconHalf * 0.85f);
                        triPath.lineTo(cx - iconHalf * 0.78f, cy + iconHalf * 0.85f);
                        triPath.lineTo(cx - iconHalf, cy - iconHalf * 0.1f);
                        triPath.close();
                        p.setStyle(active ? Paint.Style.FILL : Paint.Style.STROKE);
                        c.drawPath(triPath, p);
                    } else if (kind == 1) {
                        p.setStyle(Paint.Style.FILL);
                        c.drawRoundRect(cx - iconHalf * 0.75f, cy - iconHalf * 0.25f, cx + iconHalf * 0.75f, cy + iconHalf * 0.85f, dp(2), dp(2), p);
                        c.drawRoundRect(cx - iconHalf * 0.55f, cy - iconHalf * 0.62f, cx + iconHalf * 0.55f, cy - iconHalf * 0.42f, dp(1), dp(1), p);
                    } else if (kind == 3) {
                        float sr = iconHalf * 0.58f;
                        c.drawCircle(cx - dp(1.5f), cy - dp(1.5f), sr, p);
                        c.drawLine(cx + sr * 0.55f, cy + sr * 0.55f, cx + iconHalf * 0.85f, cy + iconHalf * 0.85f, p);
                    } else {
                        p.setStyle(Paint.Style.FILL);
                        c.drawRoundRect(cx - iconHalf * 0.75f, cy - iconHalf * 0.8f, cx - iconHalf * 0.42f, cy + iconHalf * 0.8f, dp(1), dp(1), p);
                        c.drawRoundRect(cx - iconHalf * 0.2f, cy - iconHalf * 0.8f, cx + iconHalf * 0.13f, cy + iconHalf * 0.8f, dp(1), dp(1), p);
                        c.save();
                        c.rotate(-14f, cx + iconHalf * 0.5f, cy);
                        c.drawRoundRect(cx + iconHalf * 0.34f, cy - iconHalf * 0.8f, cx + iconHalf * 0.67f, cy + iconHalf * 0.8f, dp(1), dp(1), p);
                        c.restore();
                    }
                }
            }
        }

        private float dp(float v) {
            return v * density;
        }
    }
}