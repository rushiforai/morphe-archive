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
    public static final String NUMBER_PAD_GROUP = "PAD:*";

    // Only used on the pad page. Serialized key type is not SwiftKey's parsed style.
    static boolean isPadPreviewKey(String label, double width) {
        return Math.abs(width - 13.0) < 0.1 && (ThemeConfig.isSingleDigit(label)
                || ",".equals(label) || ".".equals(label));
    }

    public static String pageTarget(String label, int page, boolean pad) {
        if (pad) return numberPadLabel(label);
        return page == 0 ? label : ThemeConfig.symbolsDigitLabel(label);
    }

    public static String numberPadLabel(String label) {
        if (isNumberPadLabel(label)) return label;
        if (label == null) return null;
        return "PAD:" + (",".equals(label) ? "COMMA" : label);
    }

    public static boolean isNumberPadLabel(String label) {
        return label != null && label.startsWith("PAD:");
    }

    private ThemeStudioEngine() {
    }

    /** Complete editable tweak configuration stored by Theme Studio. */
    public static final class ThemeConfig {
        public boolean enabled = false;

        // Typography
        /** 70..180 percent; applied live to key label drawables via KeyDrawHook (never scaled in style.json). */
        public int fontScalePercent = 100;
        public java.util.Map<String,Integer> labelSizes = new java.util.HashMap<>();
        public final java.util.Map<String,Integer> labelOffsetsX = new java.util.HashMap<>();
        public final java.util.Map<String,Integer> labelOffsetsY = new java.util.HashMap<>();
        public final java.util.Map<String,Integer> hintSizes = new java.util.HashMap<>();
        public final java.util.Map<String,Integer> hintOffsetsX = new java.util.HashMap<>();
        public final java.util.Map<String,Integer> hintOffsetsY = new java.util.HashMap<>();

        public int labelOffsetX(String text) {
            return text == null || labelOffsetsX.isEmpty() ? 0 : labelOffsetsX.getOrDefault(labelKey(text), 0);
        }

        public int labelOffsetY(String text) {
            return text == null || labelOffsetsY.isEmpty() ? 0 : labelOffsetsY.getOrDefault(labelKey(text), 0);
        }

        public int hintOffsetX(String text) {
            return text == null || hintOffsetsX.isEmpty() ? 0 : hintOffsetsX.getOrDefault(labelKey(text), 0);
        }

        public int hintOffsetY(String text) {
            return text == null || hintOffsetsY.isEmpty() ? 0 : hintOffsetsY.getOrDefault(labelKey(text), 0);
        }

        public float hintScale(String text) {
            if (hintSizes.isEmpty() || text == null) return 1f;
            Integer size = hintSizes.get(labelKey(text));
            return size == null ? 1f : size / 100f;
        }

        public int effectiveLabelOffsetX(String text) {
            return labelOffsetX(text) + (isNumberPadLabel(text) ? labelOffsetX(NUMBER_PAD_GROUP) : 0);
        }

        public int effectiveLabelOffsetY(String text) {
            return labelOffsetY(text) + (isNumberPadLabel(text) ? labelOffsetY(NUMBER_PAD_GROUP) : 0);
        }

        public float labelScale(String text) {
            if (labelSizes.isEmpty() || text == null) return 1f;
            Integer size = labelSizes.get(labelKey(text));
            return size == null ? 1f : size / 100f;
        }

        static String labelKey(String text) {
            String key = text.trim().toUpperCase(java.util.Locale.ROOT);
            if (key.startsWith("SYM:") && key.length() > 4) key = "123:" + key.substring(4);
            if (ThemeStudioRuntime.isLanguageLabel(key)) return "En/Ru";
            if (key.equals("?123") || key.equals("!#1")) return "123";
            if (key.equals("ENTER") || key.equals("⏎") || key.equals("ВВОД")) return "↵";
            return key;
        }

        public static boolean isSingleDigit(String text) {
            if (text == null) return false;
            String s = text.trim();
            return s.length() == 1 && s.charAt(0) >= '0' && s.charAt(0) <= '9';
        }

        public static String symbolsDigitLabel(String text) {
            return isSingleDigit(text) ? "123:" + text.trim() : text;
        }
        /** -30..30 percent of key width; applied live to main label layer via KeyDrawHook. */
        public int mainOffsetX = 0;
        /** -30..30 percent of key height; applied live to main label layer via KeyDrawHook. */
        public int mainOffsetY = 0;
        public int bold = DEFAULT_MODE;   // -1 default, 0 false, 1 true
        public int italic = DEFAULT_MODE; // -1 default, 0 false, 1 true
        public int light = DEFAULT_MODE;  // -1 default, 0 false, 1 true

        // Key spacing: real gap between keys (live in KeyDrawHook) + inner padding (style.json)
        /** -4.0..12.0 dp; 0 = theme default, positive widens gap between keys, negative narrows it. */
        public float keyGapH = 0.0f;
        public float keyGapV = 0.0f;
        public boolean paddingOverride = false;
        public float padH = 4.0f; // left & right
        public float padV = 5.0f; // top & bottom
        public int seamless = DEFAULT_MODE; // -1 default, 0 false, 1 true
        public Integer seamlessBorderColor;
        public float seamlessBorderWidthDp = 1.0f;
        public int seamlessBorderOpacityPercent = 100;

        // Palette color overrides (nullable ARGB integers)
        public Integer backgroundColor;
        public Integer keyBgColor;
        public Integer funcKeyBgColor;
        public Integer keyPressedColor;
        public Integer textColor;
        public Integer secondaryTextColor;
        public Integer accentColor;
        public Integer toolbarBgColor;
        public Integer candidateTextColor;
        public Integer spacebarBrandColor;
        public boolean autoContrastTopAndSpace = false;
        public int showSpacebarBrand = DEFAULT_MODE; // -1 default, 0 hide, 1 show
        public boolean spaceImage;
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

        /** Optional custom layout preset bound to this theme ("" = default, "none" = disabled, e.g. "kirhe_tufi_arr"). */
        public String boundLayoutPreset = "";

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
                    || candidateTextColor != null
                    || spacebarBrandColor != null
                    || autoContrastTopAndSpace
                    || showSpacebarBrand != DEFAULT_MODE
                    || forceFlatColors
                    || (secondaryAlign != null && !secondaryAlign.isEmpty())
                    || secondaryOpacityPercent < 100;
        }

        public boolean hasAnyEffect() {
            return enabled && (!labelSizes.isEmpty() || !labelOffsetsX.isEmpty() || !labelOffsetsY.isEmpty()
                    || !hintSizes.isEmpty() || !hintOffsetsX.isEmpty() || !hintOffsetsY.isEmpty()
                    || fontScalePercent != 100
                    || mainOffsetX != 0
                    || mainOffsetY != 0
                    || keyGapH != 0.0f
                    || keyGapV != 0.0f
                    || seamlessBorderColor != null
                    || secondaryFontScalePercent != 100
                    || secondaryOffsetX != 0
                    || secondaryOffsetY != 0
                    || spaceImage
                    || (boundLayoutPreset != null && !boundLayoutPreset.isEmpty())
                    || hasStyleJsonOverrides());
        }

        public ThemeConfig copy() {
            ThemeConfig c = new ThemeConfig();
            c.enabled = enabled;
            c.labelSizes.putAll(labelSizes);
            c.labelOffsetsX.putAll(labelOffsetsX);
            c.labelOffsetsY.putAll(labelOffsetsY);
            c.hintSizes.putAll(hintSizes);
            c.hintOffsetsX.putAll(hintOffsetsX);
            c.hintOffsetsY.putAll(hintOffsetsY);
            c.fontScalePercent = fontScalePercent;
            c.mainOffsetX = mainOffsetX;
            c.mainOffsetY = mainOffsetY;
            c.bold = bold;
            c.italic = italic;
            c.light = light;
            c.keyGapH = keyGapH;
            c.keyGapV = keyGapV;
            c.paddingOverride = paddingOverride;
            c.padH = padH;
            c.padV = padV;
            c.seamless = seamless;
            c.seamlessBorderColor = seamlessBorderColor;
            c.seamlessBorderWidthDp = seamlessBorderWidthDp;
            c.seamlessBorderOpacityPercent = seamlessBorderOpacityPercent;
            c.backgroundColor = backgroundColor;
            c.keyBgColor = keyBgColor;
            c.funcKeyBgColor = funcKeyBgColor;
            c.keyPressedColor = keyPressedColor;
            c.textColor = textColor;
            c.secondaryTextColor = secondaryTextColor;
            c.accentColor = accentColor;
            c.toolbarBgColor = toolbarBgColor;
            c.candidateTextColor = candidateTextColor;
            c.spacebarBrandColor = spacebarBrandColor;
            c.autoContrastTopAndSpace = autoContrastTopAndSpace;
            c.showSpacebarBrand = showSpacebarBrand;
            c.spaceImage = spaceImage;
            c.forceFlatColors = forceFlatColors;
            // Hint visibility is owned by SwiftKey's own "Long-press symbols" switch.
            c.hideSecondary = false;
            c.secondaryFontScalePercent = secondaryFontScalePercent;
            c.secondaryAlign = secondaryAlign != null ? secondaryAlign : "";
            c.secondaryOffsetX = secondaryOffsetX;
            c.secondaryOffsetY = secondaryOffsetY;
            c.secondaryOpacityPercent = secondaryOpacityPercent;
            c.boundLayoutPreset = boundLayoutPreset != null ? boundLayoutPreset : "";
            return c;
        }

        public static ThemeConfig composeConfig(ThemeConfig global, ThemeConfig theme) {
            boolean useGlobal = global != null && global.enabled;
            ThemeConfig out = useGlobal ? global.copy() : new ThemeConfig();
            if (theme == null || !theme.enabled || theme == global) return out;
            out.enabled = true;
            if (theme.fontScalePercent != 100) out.fontScalePercent = theme.fontScalePercent;
            if (theme.mainOffsetX != 0) out.mainOffsetX = theme.mainOffsetX;
            if (theme.mainOffsetY != 0) out.mainOffsetY = theme.mainOffsetY;
            if (theme.bold != DEFAULT_MODE) out.bold = theme.bold;
            if (theme.italic != DEFAULT_MODE) out.italic = theme.italic;
            if (theme.light != DEFAULT_MODE) out.light = theme.light;
            if (theme.keyGapH != 0.0f) out.keyGapH = theme.keyGapH;
            if (theme.keyGapV != 0.0f) out.keyGapV = theme.keyGapV;
            if (theme.paddingOverride) {
                out.paddingOverride = true;
                out.padH = theme.padH;
                out.padV = theme.padV;
            }
            if (theme.seamless != DEFAULT_MODE) out.seamless = theme.seamless;
            if (theme.seamlessBorderColor != null) out.seamlessBorderColor = theme.seamlessBorderColor;
            if (theme.seamlessBorderWidthDp != 1.0f) out.seamlessBorderWidthDp = theme.seamlessBorderWidthDp;
            if (theme.seamlessBorderOpacityPercent != 100) out.seamlessBorderOpacityPercent = theme.seamlessBorderOpacityPercent;
            if (theme.backgroundColor != null) out.backgroundColor = theme.backgroundColor;
            if (theme.keyBgColor != null) out.keyBgColor = theme.keyBgColor;
            if (theme.funcKeyBgColor != null) out.funcKeyBgColor = theme.funcKeyBgColor;
            if (theme.keyPressedColor != null) out.keyPressedColor = theme.keyPressedColor;
            if (theme.textColor != null) out.textColor = theme.textColor;
            if (theme.secondaryTextColor != null) out.secondaryTextColor = theme.secondaryTextColor;
            if (theme.accentColor != null) out.accentColor = theme.accentColor;
            if (theme.toolbarBgColor != null) out.toolbarBgColor = theme.toolbarBgColor;
            if (theme.candidateTextColor != null) out.candidateTextColor = theme.candidateTextColor;
            if (theme.spacebarBrandColor != null) out.spacebarBrandColor = theme.spacebarBrandColor;
            if (theme.autoContrastTopAndSpace) out.autoContrastTopAndSpace = true;
            if (theme.showSpacebarBrand != DEFAULT_MODE) out.showSpacebarBrand = theme.showSpacebarBrand;
            if (theme.spaceImage) out.spaceImage = true;
            if (theme.forceFlatColors) out.forceFlatColors = true;
            out.hideSecondary = false;
            if (theme.secondaryFontScalePercent != 100) out.secondaryFontScalePercent = theme.secondaryFontScalePercent;
            if (!theme.secondaryAlign.isEmpty()) out.secondaryAlign = theme.secondaryAlign;
            if (theme.secondaryOffsetX != 0) out.secondaryOffsetX = theme.secondaryOffsetX;
            if (theme.secondaryOffsetY != 0) out.secondaryOffsetY = theme.secondaryOffsetY;
            if (theme.secondaryOpacityPercent != 100) out.secondaryOpacityPercent = theme.secondaryOpacityPercent;
            if (theme.boundLayoutPreset != null && !theme.boundLayoutPreset.isEmpty()) out.boundLayoutPreset = theme.boundLayoutPreset;
            out.labelSizes.putAll(theme.labelSizes);
            out.labelOffsetsX.putAll(theme.labelOffsetsX);
            out.labelOffsetsY.putAll(theme.labelOffsetsY);
            out.hintSizes.putAll(theme.hintSizes);
            out.hintOffsetsX.putAll(theme.hintOffsetsX);
            out.hintOffsetsY.putAll(theme.hintOffsetsY);
            return out;
        }

        public void resetTypography() {
            labelSizes.clear();
            labelOffsetsX.clear();
            labelOffsetsY.clear();
            fontScalePercent = 100;
            mainOffsetX = 0;
            mainOffsetY = 0;
            bold = DEFAULT_MODE;
            italic = DEFAULT_MODE;
            light = DEFAULT_MODE;
        }

        public void resetSpacing() {
            keyGapH = 0.0f;
            keyGapV = 0.0f;
            paddingOverride = false;
            padH = 4.0f;
            padV = 5.0f;
            seamless = DEFAULT_MODE;
            seamlessBorderColor = null;
            seamlessBorderWidthDp = 1.0f;
            seamlessBorderOpacityPercent = 100;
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
            candidateTextColor = null;
            spacebarBrandColor = null;
            autoContrastTopAndSpace = false;
            showSpacebarBrand = DEFAULT_MODE;
            spaceImage = false;
            forceFlatColors = false;
        }

        public void resetSecondary() {
            hideSecondary = false;
            secondaryFontScalePercent = 100;
            secondaryAlign = "";
            secondaryOffsetX = 0;
            secondaryOffsetY = 0;
            secondaryOpacityPercent = 100;
            hintSizes.clear();
            hintOffsetsX.clear();
            hintOffsetsY.clear();
        }

        public void resetAll() {
            enabled = false;
            boundLayoutPreset = "";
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
            o.put("labelSizes", new JSONObject(cfg.labelSizes));
            o.put("labelOffsetsX", new JSONObject(cfg.labelOffsetsX));
            o.put("labelOffsetsY", new JSONObject(cfg.labelOffsetsY));
            o.put("hintSizes", new JSONObject(cfg.hintSizes));
            o.put("hintOffsetsX", new JSONObject(cfg.hintOffsetsX));
            o.put("hintOffsetsY", new JSONObject(cfg.hintOffsetsY));
            o.put("fontScalePercent", clamp(cfg.fontScalePercent, 70, 180));
            o.put("mainOffsetX", clamp(cfg.mainOffsetX, -30, 30));
            o.put("mainOffsetY", clamp(cfg.mainOffsetY, -30, 30));
            o.put("bold", cfg.bold);
            o.put("italic", cfg.italic);
            o.put("light", cfg.light);
            o.put("keyGapH", roundHalf(clampF(cfg.keyGapH, -4f, 12f)));
            o.put("keyGapV", roundHalf(clampF(cfg.keyGapV, -4f, 12f)));
            o.put("paddingOverride", cfg.paddingOverride);
            o.put("padH", roundHalf(clampF(cfg.padH, 0f, 16f)));
            o.put("padV", roundHalf(clampF(cfg.padV, 0f, 16f)));
            o.put("seamless", cfg.seamless);
            putNullableInt(o, "seamlessBorderColor", cfg.seamlessBorderColor);
            o.put("seamlessBorderWidthDp", roundHalf(clampF(cfg.seamlessBorderWidthDp, 0.5f, 3.0f)));
            o.put("seamlessBorderOpacityPercent", clamp(cfg.seamlessBorderOpacityPercent, 10, 100));
            putNullableInt(o, "backgroundColor", cfg.backgroundColor);
            putNullableInt(o, "keyBgColor", cfg.keyBgColor);
            putNullableInt(o, "funcKeyBgColor", cfg.funcKeyBgColor);
            putNullableInt(o, "keyPressedColor", cfg.keyPressedColor);
            putNullableInt(o, "textColor", cfg.textColor);
            putNullableInt(o, "secondaryTextColor", cfg.secondaryTextColor);
            putNullableInt(o, "accentColor", cfg.accentColor);
            putNullableInt(o, "toolbarBgColor", cfg.toolbarBgColor);
            putNullableInt(o, "candidateTextColor", cfg.candidateTextColor);
            putNullableInt(o, "spacebarBrandColor", cfg.spacebarBrandColor);
            o.put("autoContrastTopAndSpace", cfg.autoContrastTopAndSpace);
            o.put("showSpacebarBrand", cfg.showSpacebarBrand);
            o.put("spaceImage", cfg.spaceImage);
            o.put("forceFlatColors", cfg.forceFlatColors);
            o.put("hideSecondary", cfg.hideSecondary);
            o.put("secondaryFontScalePercent", clamp(cfg.secondaryFontScalePercent, 50, 200));
            o.put("secondaryAlign", cfg.secondaryAlign != null ? cfg.secondaryAlign : "");
            o.put("secondaryOffsetX", clamp(cfg.secondaryOffsetX, -30, 50));
            o.put("secondaryOffsetY", clamp(cfg.secondaryOffsetY, -30, 50));
            o.put("secondaryOpacityPercent", clamp(cfg.secondaryOpacityPercent, 0, 100));
            o.put("boundLayoutPreset", cfg.boundLayoutPreset != null ? cfg.boundLayoutPreset : "");
            return o.toString(2);
        } catch (Throwable t) {
            return "{}";
        }
    }

    private static void readLabelOffsets(JSONObject offsets, java.util.Map<String, Integer> target) {
        readOffsets(offsets, target, -30, 30);
    }

    private static void readOffsets(JSONObject offsets, java.util.Map<String, Integer> target, int min, int max) {
        if (offsets == null) return;
        java.util.Iterator<String> keys = offsets.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            int offset = clamp(offsets.optInt(key), min, max);
            if (offset != 0) target.put(key, offset);
        }
    }

    public static ThemeConfig configFromJson(String json) {
        ThemeConfig cfg = new ThemeConfig();
        if (json == null || json.trim().isEmpty()) return cfg;
        try {
            JSONObject o = new JSONObject(json);
            cfg.enabled = o.optBoolean("enabled", false);
            JSONObject sizes = o.optJSONObject("labelSizes");
            if (sizes != null) {
                java.util.Iterator<String> keys = sizes.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    int size = clamp(sizes.optInt(key, 100), 50, 180);
                    if (size != 100) cfg.labelSizes.put(key, size);
                }
            }
            readLabelOffsets(o.optJSONObject("labelOffsetsX"), cfg.labelOffsetsX);
            readLabelOffsets(o.optJSONObject("labelOffsetsY"), cfg.labelOffsetsY);
            JSONObject hSizes = o.optJSONObject("hintSizes");
            if (hSizes != null) {
                java.util.Iterator<String> keys = hSizes.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    int size = clamp(hSizes.optInt(key, 100), 50, 200);
                    if (size != 100) cfg.hintSizes.put(key, size);
                }
            }
            readOffsets(o.optJSONObject("hintOffsetsX"), cfg.hintOffsetsX, -30, 50);
            readOffsets(o.optJSONObject("hintOffsetsY"), cfg.hintOffsetsY, -30, 50);
            cfg.fontScalePercent = clamp(o.optInt("fontScalePercent", 100), 70, 180);
            cfg.mainOffsetX = clamp(o.optInt("mainOffsetX", 0), -30, 30);
            cfg.mainOffsetY = clamp(o.optInt("mainOffsetY", 0), -30, 30);
            cfg.bold = clamp(o.optInt("bold", DEFAULT_MODE), DEFAULT_MODE, ON);
            cfg.italic = clamp(o.optInt("italic", DEFAULT_MODE), DEFAULT_MODE, ON);
            cfg.light = clamp(o.optInt("light", DEFAULT_MODE), DEFAULT_MODE, ON);
            cfg.keyGapH = roundHalf(clampF((float) o.optDouble("keyGapH", 0.0), -4f, 12f));
            cfg.keyGapV = roundHalf(clampF((float) o.optDouble("keyGapV", 0.0), -4f, 12f));
            cfg.paddingOverride = o.optBoolean("paddingOverride", false);
            cfg.padH = roundHalf(clampF((float) o.optDouble("padH", 4.0), 0f, 16f));
            cfg.padV = roundHalf(clampF((float) o.optDouble("padV", 5.0), 0f, 16f));
            cfg.seamless = clamp(o.optInt("seamless", DEFAULT_MODE), DEFAULT_MODE, ON);
            cfg.seamlessBorderColor = optNullableInt(o, "seamlessBorderColor");
            cfg.seamlessBorderWidthDp = roundHalf(clampF((float) o.optDouble("seamlessBorderWidthDp", 1.0), 0.5f, 3.0f));
            cfg.seamlessBorderOpacityPercent = clamp(o.optInt("seamlessBorderOpacityPercent", 100), 10, 100);
            cfg.backgroundColor = optNullableInt(o, "backgroundColor");
            cfg.keyBgColor = optNullableInt(o, "keyBgColor");
            cfg.funcKeyBgColor = optNullableInt(o, "funcKeyBgColor");
            cfg.keyPressedColor = optNullableInt(o, "keyPressedColor");
            cfg.textColor = optNullableInt(o, "textColor");
            cfg.secondaryTextColor = optNullableInt(o, "secondaryTextColor");
            cfg.accentColor = optNullableInt(o, "accentColor");
            cfg.toolbarBgColor = optNullableInt(o, "toolbarBgColor");
            cfg.candidateTextColor = optNullableInt(o, "candidateTextColor");
            cfg.spacebarBrandColor = optNullableInt(o, "spacebarBrandColor");
            cfg.autoContrastTopAndSpace = o.optBoolean("autoContrastTopAndSpace", false);
            cfg.showSpacebarBrand = clamp(o.optInt("showSpacebarBrand", DEFAULT_MODE), DEFAULT_MODE, ON);
            cfg.spaceImage = o.optBoolean("spaceImage", false);
            cfg.forceFlatColors = o.optBoolean("forceFlatColors", false);
            // Old profiles could save hideSecondary=true; hint visibility now belongs to SwiftKey.
            cfg.hideSecondary = false;
            cfg.secondaryFontScalePercent = clamp(o.optInt("secondaryFontScalePercent", 100), 50, 200);
            String align = o.optString("secondaryAlign", "");
            cfg.secondaryAlign = ("RIGHT".equals(align) || "CENTER".equals(align)) ? align : "";
            cfg.secondaryOffsetX = clamp(o.optInt("secondaryOffsetX", 0), -30, 50);
            cfg.secondaryOffsetY = clamp(o.optInt("secondaryOffsetY", 0), -30, 50);
            cfg.secondaryOpacityPercent = clamp(o.optInt("secondaryOpacityPercent", 100), 0, 100);
            cfg.boundLayoutPreset = o.optString("boundLayoutPreset", "");
        } catch (Throwable ignored) {
        }
        return cfg;
    }

    /** Exact capability snapshot inspected directly from a SwiftKey {@code style.json}. */
    public static final class ThemeCapabilities {
        public final String themeName;
        public final boolean styleLoaded;
        public final int ninePatchAssetCount;
        public final int flattenableAssetCount;
        public final int gradientAssetCount;
        public final boolean isDynamicAdaptive;
        public final boolean hasPalette;
        public final boolean hasPrimaryLayout;

        public final boolean supportsBackground;
        public final boolean supportsKeyBg;
        public final boolean supportsFuncKeyBg;
        public final boolean supportsPressed;
        public final boolean supportsToolbar;
        public final boolean supportsText;
        public final boolean supportsSecondaryText;
        public final boolean supportsAccent;
        public final boolean supportsSpacebarBrand;

        public final boolean bgImage;
        public final boolean bgGradient;
        public final boolean keyBgImage;
        public final boolean keyBgGradient;
        public final boolean funcKeyBgImage;
        public final boolean funcKeyBgGradient;
        public final boolean pressedImage;
        public final boolean pressedGradient;
        public final boolean toolbarImage;
        public final boolean toolbarGradient;

        public ThemeCapabilities(String themeName, int ninePatchAssetCount, int flattenableAssetCount,
                                 boolean isDynamicAdaptive, boolean hasPalette) {
            this(themeName, true, ninePatchAssetCount, flattenableAssetCount, 0, isDynamicAdaptive, hasPalette, true,
                    true, true, true, true, true, true, true, true, true,
                    false, false, ninePatchAssetCount > 0, false, false, false, false, false, false, false);
        }

        public ThemeCapabilities(String themeName, boolean styleLoaded,
                                 int ninePatchAssetCount, int flattenableAssetCount, int gradientAssetCount,
                                 boolean isDynamicAdaptive, boolean hasPalette, boolean hasPrimaryLayout,
                                 boolean supportsBackground, boolean supportsKeyBg, boolean supportsFuncKeyBg,
                                 boolean supportsPressed, boolean supportsToolbar, boolean supportsText,
                                 boolean supportsSecondaryText, boolean supportsAccent, boolean supportsSpacebarBrand,
                                 boolean bgImage, boolean bgGradient,
                                 boolean keyBgImage, boolean keyBgGradient,
                                 boolean funcKeyBgImage, boolean funcKeyBgGradient,
                                 boolean pressedImage, boolean pressedGradient,
                                 boolean toolbarImage, boolean toolbarGradient) {
            this.themeName = themeName;
            this.styleLoaded = styleLoaded;
            this.ninePatchAssetCount = ninePatchAssetCount;
            this.flattenableAssetCount = flattenableAssetCount;
            this.gradientAssetCount = gradientAssetCount;
            this.isDynamicAdaptive = isDynamicAdaptive;
            this.hasPalette = hasPalette;
            this.hasPrimaryLayout = hasPrimaryLayout;
            this.supportsBackground = supportsBackground;
            this.supportsKeyBg = supportsKeyBg;
            this.supportsFuncKeyBg = supportsFuncKeyBg;
            this.supportsPressed = supportsPressed;
            this.supportsToolbar = supportsToolbar;
            this.supportsText = supportsText;
            this.supportsSecondaryText = supportsSecondaryText;
            this.supportsAccent = supportsAccent;
            this.supportsSpacebarBrand = supportsSpacebarBrand;
            this.bgImage = bgImage;
            this.bgGradient = bgGradient;
            this.keyBgImage = keyBgImage;
            this.keyBgGradient = keyBgGradient;
            this.funcKeyBgImage = funcKeyBgImage;
            this.funcKeyBgGradient = funcKeyBgGradient;
            this.pressedImage = pressedImage;
            this.pressedGradient = pressedGradient;
            this.toolbarImage = toolbarImage;
            this.toolbarGradient = toolbarGradient;
        }

        public boolean bgLocked() { return bgImage || bgGradient; }
        public boolean keyBgLocked() { return keyBgImage || keyBgGradient; }
        public boolean funcKeyBgLocked() { return funcKeyBgImage || funcKeyBgGradient; }
        public boolean pressedLocked() { return pressedImage || pressedGradient; }
        public boolean toolbarLocked() { return toolbarImage || toolbarGradient; }

        public boolean hasImageSurfaceLocks() {
            return bgImage || keyBgImage || funcKeyBgImage || pressedImage || toolbarImage;
        }

        public boolean hasGradientSurfaceLocks() {
            return bgGradient || keyBgGradient || funcKeyBgGradient || pressedGradient || toolbarGradient;
        }

        public boolean hasLockedSurfaces() {
            return hasImageSurfaceLocks() || hasGradientSurfaceLocks()
                    || (!hasPrimaryLayout && (ninePatchAssetCount > 0 || gradientAssetCount > 0));
        }

        public boolean hasNinePatchBackgrounds() {
            return ninePatchAssetCount > 0 || hasImageSurfaceLocks();
        }

        public boolean hasGradientBackgrounds() {
            return gradientAssetCount > 0 || hasGradientSurfaceLocks();
        }

        public boolean hasTexturedSurfaces() {
            return hasLockedSurfaces();
        }

        public boolean hasLimitations(boolean forceFlatColors) {
            if (!styleLoaded) return true;
            if (!hasPrimaryLayout || !hasPalette) return true;
            if (isDynamicAdaptive) return true;
            return !forceFlatColors && hasLockedSurfaces();
        }
    }

    /** Automatically inspects {@code style.json} per surface (background, keys, function keys, pressed, toolbar) and palette/layout sections. */
    public static ThemeCapabilities inspectTheme(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return unloadedCapabilities();
        }
        try {
            JSONObject root = new JSONObject(rawJson);
            String name = root.optString("name", "").trim();
            JSONObject palette = root.optJSONObject("palette");
            boolean hasPalette = palette != null && palette.length() > 0;
            JSONObject primary = root.optJSONObject("primary_layout");
            JSONObject keys = primary != null ? primary.optJSONObject("keyboard_keys") : null;
            boolean hasPrimaryLayout = keys != null && keys.length() > 0;
            JSONObject assets = root.optJSONObject("assets");
            if (!hasPalette && !hasPrimaryLayout && (assets == null || assets.length() == 0)) {
                return unloadedCapabilities();
            }

            boolean dynamic = root.optBoolean("dynamic_color_theme", false)
                    || hasDynamicPaletteTokens(palette);

            int nineCount = 0;
            int flatCount = 0;
            int gradCount = 0;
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
                    org.json.JSONArray layers = asset.optJSONArray("layers");
                    if (layers != null) {
                        for (int i = 0; i < layers.length(); i++) {
                            JSONObject layer = layers.optJSONObject(i);
                            JSONObject shape = layer != null ? layer.optJSONObject("asset") : null;
                            if (shape != null && shape.optJSONObject("gradient") != null) {
                                gradCount++;
                                break;
                            }
                        }
                    }
                }
            }

            StudioStyle style = new StudioStyle(root);
            JSONObject bgRef = style.surface("backgroundColor");
            JSONObject keyRef = style.surface("keyBgColor");
            JSONObject funcRef = style.surface("funcKeyBgColor");
            JSONObject pressedRef = style.surface("keyPressedColor");
            JSONObject toolbarRef = style.surface("toolbarBgColor");

            boolean bgImg = style.hasImageTexture(bgRef);
            boolean bgGrad = !bgImg && style.hasGradient(bgRef);
            boolean keyImg = style.hasImageTexture(keyRef);
            boolean keyGrad = !keyImg && style.hasGradient(keyRef);
            boolean funcImg = style.hasImageTexture(funcRef);
            boolean funcGrad = !funcImg && style.hasGradient(funcRef);
            boolean pressedImg = style.hasImageTexture(pressedRef);
            boolean pressedGrad = !pressedImg && style.hasGradient(pressedRef);
            boolean tbImg = style.hasImageTexture(toolbarRef);
            boolean tbGrad = !tbImg && style.hasGradient(toolbarRef);

            return new ThemeCapabilities(
                    name, true, nineCount, flatCount, gradCount, dynamic, hasPalette, hasPrimaryLayout,
                    style.supports("backgroundColor"),
                    style.supports("keyBgColor"),
                    style.supports("funcKeyBgColor"),
                    style.supports("keyPressedColor"),
                    style.supports("toolbarBgColor"),
                    style.supports("textColor"),
                    style.supports("secondaryTextColor"),
                    style.supports("accentColor"),
                    style.supports("spacebarBrandColor"),
                    bgImg, bgGrad,
                    keyImg, keyGrad,
                    funcImg, funcGrad,
                    pressedImg, pressedGrad,
                    tbImg, tbGrad);
        } catch (Throwable t) {
            return unloadedCapabilities();
        }
    }

    private static ThemeCapabilities unloadedCapabilities() {
        return new ThemeCapabilities(
                "", false, 0, 0, 0, false, false, false,
                false, false, false, false, false, false, false, false, false,
                false, false, false, false, false, false, false, false, false, false);
    }

    private static boolean hasDynamicPaletteTokens(JSONObject palette) {
        if (palette == null || palette.length() == 0) return false;
        Iterator<String> it = palette.keys();
        while (it.hasNext()) {
            String key = it.next();
            String lk = key.toLowerCase(Locale.US);
            if (lk.contains("dynamic") || lk.contains("monet") || lk.contains("system_accent")) {
                return true;
            }
            Object val = palette.opt(key);
            if (val instanceof String) {
                String lv = ((String) val).toLowerCase(Locale.US);
                if (lv.contains("dynamic") || lv.contains("monet") || lv.contains("system_accent")) {
                    return true;
                }
            }
        }
        return false;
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
            if (srcVal instanceof JSONObject && dstVal instanceof JSONObject
                    && !isAtomicStyleRef((JSONObject) srcVal)) {
                deepMerge((JSONObject) dstVal, (JSONObject) srcVal);
            } else {
                target.put(key, srcVal);
            }
        }
    }

    private static boolean isAtomicStyleRef(JSONObject obj) {
        return obj.length() == 1 && (obj.has("asset") || obj.has("color"));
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

            // 1.5. Force flat colors / palette / seamless key surfaces
            if (hasAnyColorOrSecondaryAlpha(cfg) || cfg.forceFlatColors || cfg.seamless == ON) {
                new StudioStyle(root).apply(cfg);
                modified = true;
            }
            if (cfg.forceFlatColors && !root.has("primary_layout")) {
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
                modified |= applyColorPair(palette, cfg.candidateTextColor,
                        "light_secondary_candidates", "dark_secondary_candidates",
                        "Middle Candidate", "Secondary Candidates", "Secondary Candidates Dark");
                modified |= applyColorPair(palette, cfg.spacebarBrandColor,
                        "light_spacebar_branding", "dark_spacebar_branding",
                        "Spacebar Branding", "Spacebar Branding Dark");

                // Secondary characters: colour + opacity only. Visibility is controlled by
                // SwiftKey's own "Long-press symbols" switch, never hidden by a theme profile.
                if (cfg.secondaryTextColor != null) {
                    int c = applyOpacity(cfg.secondaryTextColor, cfg.secondaryOpacityPercent);
                    palette.put("Studio Secondary", c);
                    modified = true;
                    modified |= applyColorPair(palette, c,
                            "light_secondary_characters", "dark_secondary_characters");
                    modified |= applyColorPair(palette, c,
                            "Secondary Characters", "Secondary Characters Dark");
                } else if (cfg.secondaryOpacityPercent < 100) {
                    modified |= scaleExistingOpacity(palette, "light_secondary_characters", cfg.secondaryOpacityPercent);
                    modified |= scaleExistingOpacity(palette, "dark_secondary_characters", cfg.secondaryOpacityPercent);
                    modified |= scaleExistingOpacity(palette, "Secondary Characters", cfg.secondaryOpacityPercent);
                    modified |= scaleExistingOpacity(palette, "Secondary Characters Dark", cfg.secondaryOpacityPercent);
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

                    if (cfg.paddingOverride || cfg.seamless == ON) {
                        JSONObject padding = keyObj.optJSONObject("padding");
                        if (padding == null) {
                            padding = new JSONObject();
                            keyObj.put("padding", padding);
                        }
                        float h = cfg.paddingOverride ? roundHalf(clampF(cfg.padH, 0f, 16f)) : 0f;
                        float v = cfg.paddingOverride ? roundHalf(clampF(cfg.padV, 0f, 16f)) : 0f;
                        applyPaddingState(padding, "unpressed", h, v);
                        applyPaddingState(padding, "pressed", h, v);
                        modified = true;
                    }

                    if (cfg.seamless != DEFAULT_MODE) {
                        keyObj.put("seamless", cfg.seamless == ON);
                        modified = true;
                    }

                    if (cfg.secondaryTextColor != null) {
                        JSONObject topText = keyObj.optJSONObject("top_text_style");
                        if (topText != null) {
                            JSONObject topColor = topText.optJSONObject("color");
                            if (topColor == null) {
                                topColor = new JSONObject();
                                topText.put("color", topColor);
                            }
                            topColor.put("color", "Studio Secondary");
                            modified = true;
                        }
                    }

                    if (cfg.secondaryAlign != null && !cfg.secondaryAlign.isEmpty()) {
                        JSONObject topText = keyObj.optJSONObject("top_text_style");
                        if (topText != null) {
                            topText.put("top_content_alignment", cfg.secondaryAlign);
                            modified = true;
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
                || cfg.candidateTextColor != null
                || cfg.spacebarBrandColor != null
                || cfg.autoContrastTopAndSpace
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
