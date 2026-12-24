package app.morphe.extension.swiftkey.mods.theme;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Locale;

/**
 * Pure JSON engine for Theme Studio: parses/serializes {@link ThemeConfig},
 * transforms SwiftKey {@code style.json} payloads (font flags, key spacing/padding,
 * palette colors, secondary character alignment/visibility, spacebar branding),
 * and validates imported {@code style.json} files.
 * <p>
 * Safe for both Android runtime and plain JVM unit tests (uses {@code org.json}).
 */
public final class ThemeStudioEngine {
    public static final int DEFAULT_MODE = -1;
    public static final int OFF = 0;
    public static final int ON = 1;

    private ThemeStudioEngine() {
    }

    /** Complete editable tweak configuration stored by Theme Studio. */
    public static final class ThemeConfig {
        public boolean enabled = false;

        // Typography
        /** 70..140 percent; applied live to key label drawables via KeyDrawHook. */
        public int fontScalePercent = 100;
        /** -30..30 percent of key width; applied live to main label layer via KeyDrawHook. */
        public int mainOffsetX = 0;
        /** -30..30 percent of key height; applied live to main label layer via KeyDrawHook. */
        public int mainOffsetY = 0;
        public int bold = DEFAULT_MODE;   // -1 default, 0 false, 1 true
        public int italic = DEFAULT_MODE; // -1 default, 0 false, 1 true
        public int light = DEFAULT_MODE;  // -1 default, 0 false, 1 true

        // Key spacing (padding in dp units used by SwiftKey style.json)
        public boolean paddingOverride = false;
        public float padH = 4.0f; // left & right
        public float padV = 5.0f; // top & bottom
        public int seamless = DEFAULT_MODE; // -1 default, 0 false, 1 true

        // Palette color overrides (nullable ARGB integers)
        public Integer backgroundColor;
        public Integer keyBgColor;
        public Integer funcKeyBgColor;
        public Integer keyPressedColor;
        public Integer textColor;
        public Integer secondaryTextColor;
        public Integer accentColor;
        public Integer toolbarBgColor;
        public Integer spacebarBrandColor;
        public int showSpacebarBrand = DEFAULT_MODE; // -1 default, 0 hide, 1 show
        /** Strips .9.png resolution maps on assets with non-transparent fallback_color so palette colors apply cleanly. */
        public boolean forceFlatColors = false;

        // Secondary characters (top hints)
        public boolean hideSecondary = false;
        /** 50..200 percent; applied live to secondary label layers via KeyDrawHook. */
        public int secondaryFontScalePercent = 100;
        /** "", "RIGHT", or "CENTER". */
        public String secondaryAlign = "";
        /** -30..50 percent (applied to layer 2+ and synced to KeyHintWatermark when enabled). */
        public int secondaryOffsetX = 0;
        /** -30..50 percent (applied to layer 2+ and synced to KeyHintWatermark when enabled). */
        public int secondaryOffsetY = 0;
        /** 1..100 percent alpha applied to secondary character palette colors. */
        public int secondaryOpacityPercent = 100;

        public boolean hasStyleJsonOverrides() {
            return bold != DEFAULT_MODE
                    || italic != DEFAULT_MODE
                    || light != DEFAULT_MODE
                    || paddingOverride
                    || seamless != DEFAULT_MODE
                    || backgroundColor != null
                    || keyBgColor != null
                    || funcKeyBgColor != null
                    || keyPressedColor != null
                    || textColor != null
                    || secondaryTextColor != null
                    || accentColor != null
                    || toolbarBgColor != null
                    || spacebarBrandColor != null
                    || showSpacebarBrand != DEFAULT_MODE
                    || forceFlatColors
                    || hideSecondary
                    || (secondaryAlign != null && !secondaryAlign.isEmpty())
                    || secondaryOpacityPercent < 100;
        }

        public boolean hasAnyEffect() {
            return enabled && (fontScalePercent != 100
                    || mainOffsetX != 0
                    || mainOffsetY != 0
                    || secondaryFontScalePercent != 100
                    || secondaryOffsetX != 0
                    || secondaryOffsetY != 0
                    || hasStyleJsonOverrides());
        }

        public ThemeConfig copy() {
            ThemeConfig c = new ThemeConfig();
            c.enabled = enabled;
            c.fontScalePercent = fontScalePercent;
            c.mainOffsetX = mainOffsetX;
            c.mainOffsetY = mainOffsetY;
            c.bold = bold;
            c.italic = italic;
            c.light = light;
            c.paddingOverride = paddingOverride;
            c.padH = padH;
            c.padV = padV;
            c.seamless = seamless;
            c.backgroundColor = backgroundColor;
            c.keyBgColor = keyBgColor;
            c.funcKeyBgColor = funcKeyBgColor;
            c.keyPressedColor = keyPressedColor;
            c.textColor = textColor;
            c.secondaryTextColor = secondaryTextColor;
            c.accentColor = accentColor;
            c.toolbarBgColor = toolbarBgColor;
            c.spacebarBrandColor = spacebarBrandColor;
            c.showSpacebarBrand = showSpacebarBrand;
            c.forceFlatColors = forceFlatColors;
            c.hideSecondary = hideSecondary;
            c.secondaryFontScalePercent = secondaryFontScalePercent;
            c.secondaryAlign = secondaryAlign != null ? secondaryAlign : "";
            c.secondaryOffsetX = secondaryOffsetX;
            c.secondaryOffsetY = secondaryOffsetY;
            c.secondaryOpacityPercent = secondaryOpacityPercent;
            return c;
        }

        public void resetTypography() {
            fontScalePercent = 100;
            mainOffsetX = 0;
            mainOffsetY = 0;
            bold = DEFAULT_MODE;
            italic = DEFAULT_MODE;
            light = DEFAULT_MODE;
        }

        public void resetSpacing() {
            paddingOverride = false;
            padH = 4.0f;
            padV = 5.0f;
            seamless = DEFAULT_MODE;
        }

        public void resetColors() {
            backgroundColor = null;
            keyBgColor = null;
            funcKeyBgColor = null;
            keyPressedColor = null;
            textColor = null;
            secondaryTextColor = null;
            accentColor = null;
            toolbarBgColor = null;
            spacebarBrandColor = null;
            showSpacebarBrand = DEFAULT_MODE;
            forceFlatColors = false;
        }

        public void resetSecondary() {
            hideSecondary = false;
            secondaryFontScalePercent = 100;
            secondaryAlign = "";
            secondaryOffsetX = 0;
            secondaryOffsetY = 0;
            secondaryOpacityPercent = 100;
        }

        public void resetAll() {
            enabled = false;
            resetTypography();
            resetSpacing();
            resetColors();
            resetSecondary();
        }
    }

    public static String configToJson(ThemeConfig cfg) {
        try {
            JSONObject o = new JSONObject();
            o.put("enabled", cfg.enabled);
            o.put("fontScalePercent", clamp(cfg.fontScalePercent, 70, 140));
            o.put("mainOffsetX", clamp(cfg.mainOffsetX, -30, 30));
            o.put("mainOffsetY", clamp(cfg.mainOffsetY, -30, 30));
            o.put("bold", cfg.bold);
            o.put("italic", cfg.italic);
            o.put("light", cfg.light);
            o.put("paddingOverride", cfg.paddingOverride);
            o.put("padH", roundHalf(clampF(cfg.padH, 0f, 16f)));
            o.put("padV", roundHalf(clampF(cfg.padV, 0f, 16f)));
            o.put("seamless", cfg.seamless);
            putNullableInt(o, "backgroundColor", cfg.backgroundColor);
            putNullableInt(o, "keyBgColor", cfg.keyBgColor);
            putNullableInt(o, "funcKeyBgColor", cfg.funcKeyBgColor);
            putNullableInt(o, "keyPressedColor", cfg.keyPressedColor);
            putNullableInt(o, "textColor", cfg.textColor);
            putNullableInt(o, "secondaryTextColor", cfg.secondaryTextColor);
            putNullableInt(o, "accentColor", cfg.accentColor);
            putNullableInt(o, "toolbarBgColor", cfg.toolbarBgColor);
            putNullableInt(o, "spacebarBrandColor", cfg.spacebarBrandColor);
            o.put("showSpacebarBrand", cfg.showSpacebarBrand);
            o.put("forceFlatColors", cfg.forceFlatColors);
            o.put("hideSecondary", cfg.hideSecondary);
            o.put("secondaryFontScalePercent", clamp(cfg.secondaryFontScalePercent, 50, 200));
            o.put("secondaryAlign", cfg.secondaryAlign != null ? cfg.secondaryAlign : "");
            o.put("secondaryOffsetX", clamp(cfg.secondaryOffsetX, -30, 50));
            o.put("secondaryOffsetY", clamp(cfg.secondaryOffsetY, -30, 50));
            o.put("secondaryOpacityPercent", clamp(cfg.secondaryOpacityPercent, 0, 100));
            return o.toString(2);
        } catch (Throwable t) {
            return "{}";
        }
    }

    public static ThemeConfig configFromJson(String json) {
        ThemeConfig cfg = new ThemeConfig();
        if (json == null || json.trim().isEmpty()) return cfg;
        try {
            JSONObject o = new JSONObject(json);
            cfg.enabled = o.optBoolean("enabled", false);
            cfg.fontScalePercent = clamp(o.optInt("fontScalePercent", 100), 70, 140);
            cfg.mainOffsetX = clamp(o.optInt("mainOffsetX", 0), -30, 30);
            cfg.mainOffsetY = clamp(o.optInt("mainOffsetY", 0), -30, 30);
            cfg.bold = clamp(o.optInt("bold", DEFAULT_MODE), DEFAULT_MODE, ON);
            cfg.italic = clamp(o.optInt("italic", DEFAULT_MODE), DEFAULT_MODE, ON);
            cfg.light = clamp(o.optInt("light", DEFAULT_MODE), DEFAULT_MODE, ON);
            cfg.paddingOverride = o.optBoolean("paddingOverride", false);
            cfg.padH = roundHalf(clampF((float) o.optDouble("padH", 4.0), 0f, 16f));
            cfg.padV = roundHalf(clampF((float) o.optDouble("padV", 5.0), 0f, 16f));
            cfg.seamless = clamp(o.optInt("seamless", DEFAULT_MODE), DEFAULT_MODE, ON);
            cfg.backgroundColor = optNullableInt(o, "backgroundColor");
            cfg.keyBgColor = optNullableInt(o, "keyBgColor");
            cfg.funcKeyBgColor = optNullableInt(o, "funcKeyBgColor");
            cfg.keyPressedColor = optNullableInt(o, "keyPressedColor");
            cfg.textColor = optNullableInt(o, "textColor");
            cfg.secondaryTextColor = optNullableInt(o, "secondaryTextColor");
            cfg.accentColor = optNullableInt(o, "accentColor");
            cfg.toolbarBgColor = optNullableInt(o, "toolbarBgColor");
            cfg.spacebarBrandColor = optNullableInt(o, "spacebarBrandColor");
            cfg.showSpacebarBrand = clamp(o.optInt("showSpacebarBrand", DEFAULT_MODE), DEFAULT_MODE, ON);
            cfg.forceFlatColors = o.optBoolean("forceFlatColors", false);
            cfg.hideSecondary = o.optBoolean("hideSecondary", false);
            cfg.secondaryFontScalePercent = clamp(o.optInt("secondaryFontScalePercent", 100), 50, 200);
            String align = o.optString("secondaryAlign", "");
            cfg.secondaryAlign = ("RIGHT".equals(align) || "CENTER".equals(align)) ? align : "";
            cfg.secondaryOffsetX = clamp(o.optInt("secondaryOffsetX", 0), -30, 50);
            cfg.secondaryOffsetY = clamp(o.optInt("secondaryOffsetY", 0), -30, 50);
            cfg.secondaryOpacityPercent = clamp(o.optInt("secondaryOpacityPercent", 100), 0, 100);
        } catch (Throwable ignored) {
        }
        return cfg;
    }

    /** Capability snapshot detected automatically from a SwiftKey {@code style.json}. */
    public static final class ThemeCapabilities {
        public final String themeName;
        public final int ninePatchAssetCount;
        public final int flattenableAssetCount;
        public final boolean isDynamicAdaptive;
        public final boolean hasPalette;

        public ThemeCapabilities(String themeName, int ninePatchAssetCount, int flattenableAssetCount,
                                 boolean isDynamicAdaptive, boolean hasPalette) {
            this.themeName = themeName;
            this.ninePatchAssetCount = ninePatchAssetCount;
            this.flattenableAssetCount = flattenableAssetCount;
            this.isDynamicAdaptive = isDynamicAdaptive;
            this.hasPalette = hasPalette;
        }

        public boolean hasNinePatchBackgrounds() {
            return ninePatchAssetCount > 0;
        }
    }

    /** Automatically inspects {@code style.json} to detect .9.png backgrounds and adaptive palettes. */
    public static ThemeCapabilities inspectTheme(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return new ThemeCapabilities("", 0, 0, false, false);
        }
        try {
            JSONObject root = new JSONObject(rawJson);
            String name = root.optString("name", "").trim();
            JSONObject palette = root.optJSONObject("palette");
            boolean hasPalette = palette != null && palette.length() > 0;
            boolean dynamic = name.toLowerCase(Locale.US).contains("adaptive")
                    || (palette != null && palette.toString().toLowerCase(Locale.US).contains("dynamic"));

            int nineCount = 0;
            int flatCount = 0;
            JSONObject assets = root.optJSONObject("assets");
            if (assets != null) {
                Iterator<String> it = assets.keys();
                while (it.hasNext()) {
                    JSONObject asset = assets.optJSONObject(it.next());
                    if (asset == null) continue;
                    JSONObject res = asset.optJSONObject("resolutions");
                    if (res != null && res.toString().toLowerCase(Locale.US).contains(".9.png")) {
                        nineCount++;
                        if (hasNonTransparentFallback(asset)) {
                            flatCount++;
                        }
                    }
                }
            }
            return new ThemeCapabilities(name, nineCount, flatCount, dynamic, hasPalette);
        } catch (Throwable t) {
            return new ThemeCapabilities("", 0, 0, false, false);
        }
    }

    private static boolean hasNonTransparentFallback(JSONObject asset) {
        JSONObject fb = asset.optJSONObject("fallback_color");
        if (fb == null) return false;
        String colorName = fb.optString("color", "").trim().toLowerCase(Locale.US);
        return !colorName.isEmpty() && !colorName.contains("transparen");
    }

    /**
     * Validates that {@code json} looks like a SwiftKey {@code style.json} theme definition.
     */
    public static boolean isValidStyleJson(String json) {
        if (json == null || json.length() < 16) return false;
        try {
            JSONObject root = new JSONObject(json);
            return root.has("palette") || root.has("primary_layout") || root.has("text_styles");
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Returns true when {@code json} appears to be a complete SwiftKey {@code style.json}
     * containing the structural sections SwiftKey's parser expects.
     */
    public static boolean isCompleteStyleJson(String json) {
        if (json == null || json.length() < 16) return false;
        try {
            JSONObject root = new JSONObject(json);
            if (!root.has("assets") || !root.has("icons") || !root.has("palette")) {
                return false;
            }
            JSONObject primary = root.optJSONObject("primary_layout");
            return primary != null && primary.has("background") && primary.has("keyboard_keys");
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Merges a partial imported theme JSON on top of a complete base {@code style.json}
     * so SwiftKey never fails with "No theme loaded" when a user imports only colors/padding/text styles.
     * Complete imported themes are returned directly.
     */
    public static String mergeStyleJson(String baseRawJson, String importedJson) {
        if (importedJson == null || importedJson.trim().isEmpty()) {
            return baseRawJson;
        }
        if (isCompleteStyleJson(importedJson) || baseRawJson == null || baseRawJson.trim().isEmpty()) {
            return importedJson;
        }
        try {
            JSONObject base = new JSONObject(baseRawJson);
            JSONObject overlay = new JSONObject(importedJson);
            deepMerge(base, overlay);
            return base.toString();
        } catch (Throwable t) {
            return baseRawJson;
        }
    }

    private static void deepMerge(JSONObject target, JSONObject source) throws JSONException {
        Iterator<String> it = source.keys();
        while (it.hasNext()) {
            String key = it.next();
            Object srcVal = source.get(key);
            Object dstVal = target.opt(key);
            if (srcVal instanceof JSONObject && dstVal instanceof JSONObject) {
                deepMerge((JSONObject) dstVal, (JSONObject) srcVal);
            } else {
                target.put(key, srcVal);
            }
        }
    }

    /**
     * Extracts theme display name from {@code style.json}, or returns fallback.
     */
    public static String extractThemeName(String json, String fallback) {
        if (json == null) return fallback;
        try {
            JSONObject root = new JSONObject(json);
            String name = root.optString("name", "");
            return name != null && !name.trim().isEmpty() ? name.trim() : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    /**
     * Applies {@code cfg} tweaks on top of {@code rawStyleJson} and returns the modified JSON.
     * On any error, returns {@code rawStyleJson} unchanged so the keyboard never breaks.
     */
    public static String applyTweaks(String rawStyleJson, ThemeConfig cfg) {
        if (rawStyleJson == null || cfg == null || !cfg.enabled || !cfg.hasStyleJsonOverrides()) {
            return rawStyleJson;
        }
        try {
            JSONObject root = new JSONObject(rawStyleJson);
            boolean modified = false;

            // 1. Typography flags (bold / italic / light) in text_styles
            if (cfg.bold != DEFAULT_MODE || cfg.italic != DEFAULT_MODE || cfg.light != DEFAULT_MODE) {
                JSONObject textStyles = root.optJSONObject("text_styles");
                if (textStyles != null) {
                    Iterator<String> it = textStyles.keys();
                    while (it.hasNext()) {
                        String styleName = it.next();
                        JSONObject ts = textStyles.optJSONObject(styleName);
                        if (ts == null) continue;
                        if (cfg.bold != DEFAULT_MODE) ts.put("bold", cfg.bold == ON);
                        if (cfg.italic != DEFAULT_MODE) ts.put("italic", cfg.italic == ON);
                        if (cfg.light != DEFAULT_MODE) ts.put("light", cfg.light == ON);
                        modified = true;
                    }
                }
            }

            // 1.5. Force flat colors: replace .9.png bitmap assets with solid RECTANGLE layer shapes
            // referencing their fallback_color so SwiftKey's asset loader never NPEs on empty resolutions.
            if (cfg.forceFlatColors) {
                JSONObject assets = root.optJSONObject("assets");
                if (assets != null) {
                    java.util.List<String> keysToFlatten = new java.util.ArrayList<>();
                    Iterator<String> aIt = assets.keys();
                    while (aIt.hasNext()) {
                        String assetKey = aIt.next();
                        JSONObject asset = assets.optJSONObject(assetKey);
                        if (asset == null) continue;
                        JSONObject res = asset.optJSONObject("resolutions");
                        if (res != null && res.toString().toLowerCase(Locale.US).contains(".9.png")
                                && hasNonTransparentFallback(asset)) {
                            keysToFlatten.add(assetKey);
                        }
                    }
                    for (String assetKey : keysToFlatten) {
                        JSONObject asset = assets.optJSONObject(assetKey);
                        JSONObject fb = asset != null ? asset.optJSONObject("fallback_color") : null;
                        if (fb == null) continue;
                        String lowerKey = assetKey.toLowerCase(Locale.US);
                        boolean isSurface = lowerKey.contains("toolbar")
                                || lowerKey.contains("panel")
                                || lowerKey.contains("popup")
                                || lowerKey.contains("candidate");
                        int inset = isSurface ? 0 : 2;
                        int radius = isSurface ? 0 : 5;
                        JSONObject shape = new JSONObject();
                        shape.put("shape", "RECTANGLE");
                        if (radius > 0) {
                            JSONObject corners = new JSONObject();
                            corners.put("top_left_radius", radius);
                            corners.put("top_right_radius", radius);
                            corners.put("bottom_left_radius", radius);
                            corners.put("bottom_right_radius", radius);
                            shape.put("corners", corners);
                        }
                        shape.put("gradient", JSONObject.NULL);
                        shape.put("solid", new JSONObject(fb.toString()));
                        JSONObject layer = new JSONObject();
                        layer.put("left", inset);
                        layer.put("right", inset);
                        layer.put("top", inset);
                        layer.put("bottom", inset);
                        layer.put("asset", shape);
                        org.json.JSONArray layers = new org.json.JSONArray();
                        layers.put(layer);
                        JSONObject flatAsset = new JSONObject();
                        flatAsset.put("layers", layers);
                        assets.put(assetKey, flatAsset);
                        modified = true;
                    }
                }
            }

            // 2. Palette colors
            JSONObject palette = root.optJSONObject("palette");
            if (palette == null && hasAnyColorOrSecondaryAlpha(cfg)) {
                palette = new JSONObject();
                root.put("palette", palette);
            }
            if (palette != null) {
                modified |= applyColorPair(palette, cfg.backgroundColor, "background_color", "dark_background_color");
                modified |= applyColorPair(palette, cfg.keyBgColor, "light_primary_key_background", "dark_primary_key_background");
                modified |= applyColorPair(palette, cfg.funcKeyBgColor, "light_secondary_key_background", "dark_secondary_key_background");
                modified |= applyColorPair(palette, cfg.keyPressedColor, "light_primary_keypress", "dark_primary_keypress",
                        "light_secondary_keypress", "dark_secondary_keypress");
                modified |= applyColorPair(palette, cfg.textColor, "main_text", "dark_main_text");
                modified |= applyColorPair(palette, cfg.accentColor, "accent_color", "dark_accent_color");
                modified |= applyColorPair(palette, cfg.toolbarBgColor, "light_toolbar_background", "dark_toolbar_background");
                modified |= applyColorPair(palette, cfg.spacebarBrandColor, "light_spacebar_branding", "dark_spacebar_branding");

                // Secondary characters: hide overrides opacity to 0; otherwise color + opacity.
                if (cfg.hideSecondary) {
                    modified |= applyColorPair(palette, 0x00000000,
                            "light_secondary_characters", "dark_secondary_characters");
                } else {
                    if (cfg.secondaryTextColor != null) {
                        int c = applyOpacity(cfg.secondaryTextColor, cfg.secondaryOpacityPercent);
                        modified |= applyColorPair(palette, c,
                                "light_secondary_characters", "dark_secondary_characters");
                    } else if (cfg.secondaryOpacityPercent < 100) {
                        modified |= scaleExistingOpacity(palette, "light_secondary_characters", cfg.secondaryOpacityPercent);
                        modified |= scaleExistingOpacity(palette, "dark_secondary_characters", cfg.secondaryOpacityPercent);
                    }
                }
            }

            // 3. Keyboard keys: padding, seamless, top_text_style alignment, spacebar branding
            JSONObject primary = root.optJSONObject("primary_layout");
            JSONObject keys = primary != null ? primary.optJSONObject("keyboard_keys") : null;
            if (keys != null) {
                Iterator<String> keyIt = keys.keys();
                while (keyIt.hasNext()) {
                    String keyType = keyIt.next();
                    JSONObject keyObj = keys.optJSONObject(keyType);
                    if (keyObj == null) continue;

                    if (cfg.paddingOverride) {
                        JSONObject padding = keyObj.optJSONObject("padding");
                        if (padding == null) {
                            padding = new JSONObject();
                            keyObj.put("padding", padding);
                        }
                        float h = roundHalf(clampF(cfg.padH, 0f, 16f));
                        float v = roundHalf(clampF(cfg.padV, 0f, 16f));
                        applyPaddingState(padding, "unpressed", h, v);
                        applyPaddingState(padding, "pressed", h, v);
                        modified = true;
                    }

                    if (cfg.seamless != DEFAULT_MODE && ("base".equals(keyType) || "base_with_top_text".equals(keyType))) {
                        keyObj.put("seamless", cfg.seamless == ON);
                        modified = true;
                    }

                    if (cfg.secondaryAlign != null && !cfg.secondaryAlign.isEmpty()) {
                        JSONObject topText = keyObj.optJSONObject("top_text_style");
                        if (topText != null) {
                            topText.put("top_content_alignment", cfg.secondaryAlign);
                            modified = true;
                        }
                    }

                    if (cfg.hideSecondary) {
                        // Also make sure top_text_style points to a transparent entry if theme uses hex-named keys.
                        JSONObject topText = keyObj.optJSONObject("top_text_style");
                        if (topText != null) {
                            JSONObject textStyles = root.optJSONObject("text_styles");
                            if (textStyles != null && palette != null) {
                                palette.put("studio_hidden_secondary", 0);
                                JSONObject hidden = new JSONObject();
                                hidden.put("bold", false);
                                hidden.put("italic", false);
                                hidden.put("light", false);
                                hidden.put("color", new JSONObject().put("color", "studio_hidden_secondary"));
                                textStyles.put("Studio Hidden Secondary", hidden);
                                topText.put("unpressed", "Studio Hidden Secondary");
                                topText.put("pressed", "Studio Hidden Secondary");
                                modified = true;
                            }
                        }
                    }

                    if ("spacebar".equals(keyType) && cfg.showSpacebarBrand != DEFAULT_MODE) {
                        keyObj.put("should_brand", cfg.showSpacebarBrand == ON);
                        modified = true;
                    }
                }
            }

            return modified ? root.toString() : rawStyleJson;
        } catch (Throwable t) {
            return rawStyleJson;
        }
    }

    /** Formats an ARGB integer as {@code #AARRGGBB} or {@code #RRGGBB} (when opaque). */
    public static String formatHex(int argb) {
        int a = (argb >>> 24) & 0xFF;
        if (a == 0xFF) {
            return String.format(Locale.US, "#%06X", argb & 0xFFFFFF);
        }
        return String.format(Locale.US, "#%08X", argb);
    }

    /** Parses {@code #RRGGBB} or {@code #AARRGGBB} (case-insensitive). Returns null if invalid. */
    public static Integer parseHexColor(String input) {
        if (input == null) return null;
        String s = input.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() == 6) {
            s = "FF" + s;
        }
        if (s.length() != 8) return null;
        try {
            long val = Long.parseLong(s, 16);
            return (int) val;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean hasAnyColorOrSecondaryAlpha(ThemeConfig cfg) {
        return cfg.backgroundColor != null
                || cfg.keyBgColor != null
                || cfg.funcKeyBgColor != null
                || cfg.keyPressedColor != null
                || cfg.textColor != null
                || cfg.secondaryTextColor != null
                || cfg.accentColor != null
                || cfg.toolbarBgColor != null
                || cfg.spacebarBrandColor != null
                || cfg.hideSecondary
                || cfg.secondaryOpacityPercent < 100;
    }

    private static boolean applyColorPair(JSONObject palette, Integer color, String... names) throws JSONException {
        if (color == null) return false;
        boolean changed = false;
        for (String name : names) {
            palette.put(name, color.intValue());
            changed = true;
        }
        return changed;
    }

    private static boolean scaleExistingOpacity(JSONObject palette, String name, int opacityPercent) throws JSONException {
        if (!palette.has(name)) return false;
        int orig = palette.optInt(name, 0);
        if (orig == 0 && !palette.isNull(name)) return false;
        palette.put(name, applyOpacity(orig, opacityPercent));
        return true;
    }

    private static int applyOpacity(int argb, int opacityPercent) {
        int clamped = clamp(opacityPercent, 0, 100);
        int origAlpha = (argb >>> 24) & 0xFF;
        int newAlpha = Math.round(origAlpha * (clamped / 100f));
        return (newAlpha << 24) | (argb & 0x00FFFFFF);
    }

    private static void applyPaddingState(JSONObject padding, String stateName, float h, float v) throws JSONException {
        JSONObject state = padding.optJSONObject(stateName);
        if (state == null) {
            state = new JSONObject();
            padding.put(stateName, state);
        }
        state.put("left", h);
        state.put("right", h);
        state.put("top", v);
        state.put("bottom", v);
    }

    private static void putNullableInt(JSONObject o, String key, Integer val) throws JSONException {
        if (val != null) {
            o.put(key, val.intValue());
        }
    }

    private static Integer optNullableInt(JSONObject o, String key) {
        return o.has(key) && !o.isNull(key) ? o.optInt(key) : null;
    }

    private static int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }

    private static float clampF(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }

    private static float roundHalf(float val) {
        return Math.round(val * 2f) / 2f;
    }
}
