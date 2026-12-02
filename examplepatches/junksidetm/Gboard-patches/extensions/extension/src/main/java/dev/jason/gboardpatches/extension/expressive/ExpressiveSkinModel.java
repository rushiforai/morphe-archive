package dev.jason.gboardpatches.extension.expressive;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Parses Expressive Keyboard skin JSON definitions and applies dynamic theme options & knobs. */
public final class ExpressiveSkinModel {
    private ExpressiveSkinModel() {
    }

    public enum SkinMaterial {
        SOLID, GLASS, OUTLINE, NEUMORPH, BEVEL, NONE;

        public static SkinMaterial from(String raw) {
            if (raw == null) return SOLID;
            switch (raw.trim().toLowerCase()) {
                case "glass": return GLASS;
                case "outline": return OUTLINE;
                case "neumorph": return NEUMORPH;
                case "bevel": return BEVEL;
                case "none": return NONE;
                default: return SOLID;
            }
        }
    }

    public enum SkinShape {
        ROUNDED, PILL, CUT, SQUIRCLE, WAVY;

        public static SkinShape from(String raw) {
            if (raw == null) return ROUNDED;
            switch (raw.trim().toLowerCase()) {
                case "pill": return PILL;
                case "cut": return CUT;
                case "squircle": return SQUIRCLE;
                case "wavy": return WAVY;
                default: return ROUNDED;
            }
        }
    }

    public enum BorderStyle {
        SOLID, DOTS, DASHED;

        public static BorderStyle from(String raw) {
            if (raw == null) return SOLID;
            switch (raw.trim().toLowerCase()) {
                case "dots": return DOTS;
                case "dashed": return DASHED;
                default: return SOLID;
            }
        }
    }

    public enum LabelEffect {
        NONE, DOTS;

        public static LabelEffect from(String raw) {
            return "dots".equalsIgnoreCase(raw) ? DOTS : NONE;
        }
    }

    public static final class SkinFill {
        public enum Kind { SOLID, GRADIENT, PATTERN }
        public final Kind kind;
        public final int[] colors;
        public final float angle;
        public final boolean radial;
        public final String patternKind;
        public final float cellDp;
        public final int seed;

        public SkinFill(Kind kind, int[] colors, float angle, boolean radial,
                String patternKind, float cellDp, int seed) {
            this.kind = kind;
            this.colors = colors != null && colors.length > 0 ? colors : new int[]{Color.WHITE};
            this.angle = angle;
            this.radial = radial;
            this.patternKind = patternKind != null ? patternKind : "dots";
            this.cellDp = cellDp > 0 ? cellDp : 10f;
            this.seed = seed;
        }

        public int primaryColor() {
            return colors[0];
        }

        public SkinFill withAlphaFactor(float factor) {
            int[] next = new int[colors.length];
            for (int i = 0; i < colors.length; i++) {
                next[i] = ExpressiveConfig.Snapshot.withAlpha(colors[i], factor);
            }
            return new SkinFill(kind, next, angle, radial, patternKind, cellDp, seed);
        }
    }

    public static final class GlassSpec {
        public final float blur;
        public final float refraction;
        public final float dispersion;
        public final float highlight;
        public final float rim;
        public final float frost;
        public final float grain;
        public final float liquid;
        public final float opacity;
        public final Integer tint;

        public GlassSpec(float blur, float refraction, float dispersion, float highlight,
                float rim, float frost, float grain, float liquid, float opacity, Integer tint) {
            this.blur = blur;
            this.refraction = refraction;
            this.dispersion = dispersion;
            this.highlight = highlight;
            this.rim = rim;
            this.frost = frost;
            this.grain = grain;
            this.liquid = liquid;
            this.opacity = opacity;
            this.tint = tint;
        }
    }

    public static final class KeyStyle {
        public final SkinMaterial material;
        public final SkinShape shape;
        public final SkinFill fill;
        public final SkinFill pressedFill;
        public final Integer textColor;
        public final Integer pressedTextColor;
        public final Integer borderColor;
        public final float borderWidthDp;
        public final BorderStyle borderStyle;
        public final LabelEffect labelEffect;
        public final Float radiusDp;
        public final Float pressedRadiusDp;
        public final float shadowDp;
        public final Integer glowColor;
        public final float glowRadiusDp;
        public final float insetDp;
        public final float fontScale;
        public final int fontWeight;
        public final GlassSpec glass;

        public KeyStyle(
                SkinMaterial material,
                SkinShape shape,
                SkinFill fill,
                SkinFill pressedFill,
                Integer textColor,
                Integer pressedTextColor,
                Integer borderColor,
                float borderWidthDp,
                BorderStyle borderStyle,
                LabelEffect labelEffect,
                Float radiusDp,
                Float pressedRadiusDp,
                float shadowDp,
                Integer glowColor,
                float glowRadiusDp,
                float insetDp,
                float fontScale,
                int fontWeight,
                GlassSpec glass) {
            this.material = material != null ? material : SkinMaterial.SOLID;
            this.shape = shape != null ? shape : SkinShape.ROUNDED;
            this.fill = fill;
            this.pressedFill = pressedFill;
            this.textColor = textColor;
            this.pressedTextColor = pressedTextColor;
            this.borderColor = borderColor;
            this.borderWidthDp = borderWidthDp;
            this.borderStyle = borderStyle != null ? borderStyle : BorderStyle.SOLID;
            this.labelEffect = labelEffect != null ? labelEffect : LabelEffect.NONE;
            this.radiusDp = radiusDp;
            this.pressedRadiusDp = pressedRadiusDp;
            this.shadowDp = shadowDp;
            this.glowColor = glowColor;
            this.glowRadiusDp = glowRadiusDp;
            this.insetDp = insetDp;
            this.fontScale = fontScale > 0 ? fontScale : 1f;
            this.fontWeight = fontWeight;
            this.glass = glass;
        }
    }

    public static final class SkinOrb {
        public final int color;
        public final float x;
        public final float y;
        public final float r;

        public SkinOrb(int color, float x, float y, float r) {
            this.color = color;
            this.x = x;
            this.y = y;
            this.r = r;
        }
    }

    public static final class OptionChoice {
        public final String id;
        public final String title;
        public final JSONObject patch;

        public OptionChoice(String id, String title, JSONObject patch) {
            this.id = id;
            this.title = title;
            this.patch = patch;
        }
    }

    public static final class DeclaredOption {
        public enum Type { SLIDER, TOGGLE, CHOICE }
        public final String id;
        public final String title;
        public final Type type;
        public final Object defaultValue;
        public final float min;
        public final float max;
        public final String knob;
        public final List<OptionChoice> choices;
        public final JSONObject onPatch;
        public final JSONObject offPatch;

        public DeclaredOption(String id, String title, Type type, Object defaultValue,
                float min, float max, String knob, List<OptionChoice> choices,
                JSONObject onPatch, JSONObject offPatch) {
            this.id = id;
            this.title = title;
            this.type = type;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
            this.knob = knob;
            this.choices = choices != null ? choices : Collections.emptyList();
            this.onPatch = onPatch;
            this.offPatch = offPatch;
        }
    }

    public static final class ParsedSkin {
        public final String id;
        public final String name;
        public final SkinFill keyboardBackground;
        public final float windowBlur;
        public final Integer blurTint;
        public final Integer edgeColor;
        public final Integer trailColor;
        public final float cornerDp;
        public final List<SkinOrb> orbs;
        public final int backgroundColor;
        public final int keyColor;
        public final int keyTextColor;
        public final int funcColor;
        public final int funcTextColor;
        public final int accentColor;
        public final int accentTextColor;
        public final Map<String, KeyStyle> keyStyles;
        public final List<DeclaredOption> options;

        public ParsedSkin(
                String id,
                String name,
                SkinFill keyboardBackground,
                float windowBlur,
                Integer blurTint,
                Integer edgeColor,
                Integer trailColor,
                float cornerDp,
                List<SkinOrb> orbs,
                int backgroundColor,
                int keyColor,
                int keyTextColor,
                int funcColor,
                int funcTextColor,
                int accentColor,
                int accentTextColor,
                Map<String, KeyStyle> keyStyles,
                List<DeclaredOption> options) {
            this.id = id;
            this.name = name;
            this.keyboardBackground = keyboardBackground;
            this.windowBlur = windowBlur;
            this.blurTint = blurTint;
            this.edgeColor = edgeColor;
            this.trailColor = trailColor;
            this.cornerDp = cornerDp;
            this.orbs = orbs;
            this.backgroundColor = backgroundColor;
            this.keyColor = keyColor;
            this.keyTextColor = keyTextColor;
            this.funcColor = funcColor;
            this.funcTextColor = funcTextColor;
            this.accentColor = accentColor;
            this.accentTextColor = accentTextColor;
            this.keyStyles = keyStyles;
            this.options = options;
        }

        public KeyStyle resolveKeyStyle(boolean isActionKey, boolean isFuncKey, boolean isSpace) {
            KeyStyle base = keyStyles.get("*");
            KeyStyle specific = null;
            if (isActionKey) specific = keyStyles.get("enter");
            else if (isSpace) specific = keyStyles.get("space");
            else if (isFuncKey) specific = keyStyles.get("func");
            if (specific == null && isFuncKey) specific = keyStyles.get("shift");
            return mergeKeyStyle(base, specific);
        }
    }

    public static ParsedSkin resolveForSnapshot(ExpressiveConfig.Snapshot snap, boolean darkTheme) {
        return resolveForSnapshot(null, snap, darkTheme);
    }

    public static ParsedSkin resolveForSnapshot(Context context, ExpressiveConfig.Snapshot snap,
            boolean darkTheme) {
        if (snap == null) {
            snap = ExpressiveSettings.defaultSnapshot();
        }
        String skinId = snap.activeSkinId;
        JSONObject skinRoot = loadSkinJson(skinId, darkTheme);
        if (skinRoot == null) {
            return defaultExpressiveSkin(context, snap, darkTheme);
        }
        List<DeclaredOption> options = parseDeclaredOptions(skinRoot);
        JSONObject patched = applyOptionPatches(skinRoot, options, snap.activeSkinOptions);
        String styleTitle = snap.designStyle != null ? snap.designStyle.title : "Expressive";
        ParsedSkin parsed = parseSkinObject(context, skinId, styleTitle, patched, snap, darkTheme);
        return applySnapshotOverrides(parsed, snap);
    }

    public static List<DeclaredOption> declaredOptionsForSkin(String skinId) {
        JSONObject root = loadSkinJson(skinId, false);
        return root == null ? Collections.emptyList() : parseDeclaredOptions(root);
    }

    private static JSONObject loadSkinJson(String skinId, boolean darkTheme) {
        if (skinId == null || skinId.isEmpty()) return null;
        String fileName = skinFileNameForId(skinId);
        String raw = fileName != null ? ExpressiveBuiltInPluginData.readUtf8(fileName) : null;
        if (raw == null) {
            raw = ExpressivePluginManager.readExternalPluginJson(skinId);
        }
        if (raw == null) return null;
        try {
            JSONObject plugin = new JSONObject(raw);
            JSONObject skin = plugin.optJSONObject("skin");
            if (skin == null) return null;
            if (darkTheme && skin.has("dark")) {
                JSONObject merged = new JSONObject(skin.toString());
                JSONObject darkOverlay = skin.optJSONObject("dark");
                if (darkOverlay != null) {
                    deepMerge(merged, darkOverlay);
                }
                return merged;
            }
            return skin;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String skinFileNameForId(String skinId) {
        switch (skinId) {
            case "builtin.classic": return "classic.json";
            case "builtin.liquid-glass": return "liquid_glass.json";
            case "builtin.material": return "material.json";
            case "builtin.minecraft": return "minecraft.json";
            case "builtin.neon": return "neon.json";
            case "builtin.neumorph": return "neumorph.json";
            case "builtin.nothing": return "nothing.json";
            case "builtin.samsung": return "samsung.json";
            default: return null;
        }
    }

    private static List<DeclaredOption> parseDeclaredOptions(JSONObject skin) {
        JSONArray arr = skin.optJSONArray("options");
        if (arr == null) return Collections.emptyList();
        List<DeclaredOption> out = new ArrayList<>();
        int limit = Math.min(arr.length(), 16);
        for (int i = 0; i < limit; i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String id = o.optString("id", "");
            if (id.isEmpty()) continue;
            String title = o.optString("title", id);
            String typeStr = o.optString("type", "slider").toLowerCase();
            if ("choice".equals(typeStr)) {
                JSONArray ch = o.optJSONArray("choices");
                List<OptionChoice> choices = new ArrayList<>();
                if (ch != null) {
                    for (int j = 0; j < ch.length(); j++) {
                        JSONObject cj = ch.optJSONObject(j);
                        if (cj == null) continue;
                        choices.add(new OptionChoice(
                                cj.optString("id", ""),
                                cj.optString("title", cj.optString("id", "")),
                                cj.optJSONObject("patch")));
                    }
                }
                String def = o.optString("default", choices.isEmpty() ? "" : choices.get(0).id);
                out.add(new DeclaredOption(id, title, DeclaredOption.Type.CHOICE, def,
                        0f, 1f, null, choices, null, null));
            } else if ("toggle".equals(typeStr)) {
                boolean def = o.optBoolean("default", false);
                out.add(new DeclaredOption(id, title, DeclaredOption.Type.TOGGLE, def,
                        0f, 1f, null, null, o.optJSONObject("on"), o.optJSONObject("off")));
            } else {
                float def = (float) o.optDouble("default", 1.0);
                float min = (float) o.optDouble("min", 0.0);
                float max = (float) o.optDouble("max", 1.0);
                String knob = o.optString("knob", "");
                out.add(new DeclaredOption(id, title, DeclaredOption.Type.SLIDER, def,
                        min, max, knob.isEmpty() ? null : knob, null, null, null));
            }
        }
        return out;
    }

    private static JSONObject applyOptionPatches(JSONObject skin, List<DeclaredOption> options,
            Map<String, Object> values) {
        try {
            JSONObject copy = new JSONObject(skin.toString());
            for (DeclaredOption opt : options) {
                Object val = values.get(opt.id);
                if (opt.type == DeclaredOption.Type.TOGGLE) {
                    boolean checked = val instanceof Boolean ? (Boolean) val : Boolean.TRUE.equals(opt.defaultValue);
                    JSONObject patch = checked ? opt.onPatch : opt.offPatch;
                    if (patch != null) deepMerge(copy, patch);
                } else if (opt.type == DeclaredOption.Type.CHOICE) {
                    String selected = val != null ? String.valueOf(val) : String.valueOf(opt.defaultValue);
                    for (OptionChoice choice : opt.choices) {
                        if (choice.id.equals(selected) && choice.patch != null) {
                            deepMerge(copy, choice.patch);
                            break;
                        }
                    }
                }
            }
            return copy;
        } catch (Throwable ignored) {
            return skin;
        }
    }

    private static void deepMerge(JSONObject target, JSONObject overlay) {
        Iterator<String> keys = overlay.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            Object val = overlay.opt(key);
            if (val instanceof JSONObject && target.opt(key) instanceof JSONObject) {
                deepMerge(target.optJSONObject(key), (JSONObject) val);
            } else {
                try {
                    target.put(key, val);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static ParsedSkin parseSkinObject(Context context, String id, String name,
            JSONObject skin, ExpressiveConfig.Snapshot snap, boolean darkTheme) {
        JSONObject kb = skin.optJSONObject("keyboard");
        JSONObject colors = skin.optJSONObject("colors");
        int[] m3 = resolvePalette(context, snap, darkTheme);
        int bgCol = parseColor(colors, "background", m3[0]);
        int keyCol = parseColor(colors, "key", m3[1]);
        int keyTextCol = parseColor(colors, "keyText", m3[2]);
        int funcCol = parseColor(colors, "func", colors != null && colors.has("key") ? keyCol : m3[3]);
        int funcTextCol = parseColor(colors, "funcText", keyTextCol);
        int accentCol = parseColor(colors, "accent", m3[4]);
        int accentTextCol = parseColor(colors, "accentText", m3[5]);

        SkinFill kbBg = kb != null ? parseFill(kb.opt("background"), bgCol) : new SkinFill(SkinFill.Kind.SOLID, new int[]{bgCol}, 90f, false, null, 10f, 1);
        float windowBlur = kb != null ? (float) kb.optDouble("windowBlur", 0.0) : 0f;
        Integer blurTint = kb != null && kb.has("blurTint") ? parseColorNullable(kb.optString("blurTint")) : null;
        Integer edgeColor = kb != null && kb.has("edge") ? parseColorNullable(kb.optString("edge")) : null;
        Integer trailColor = kb != null && kb.has("trail") ? parseColorNullable(kb.optString("trail")) : null;
        float cornerDp = kb != null ? (float) kb.optDouble("corner", snap.keyCornerDp) : snap.keyCornerDp;

        List<SkinOrb> orbs = new ArrayList<>();
        if (kb != null && kb.has("orbs")) {
            JSONArray arr = kb.optJSONArray("orbs");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    Integer c = parseColorNullable(o.optString("color"));
                    if (c != null) {
                        orbs.add(new SkinOrb(c, (float) o.optDouble("x", 0.5),
                                (float) o.optDouble("y", 0.5), (float) o.optDouble("r", 0.45)));
                    }
                }
            }
        }

        Map<String, KeyStyle> keyStyles = new LinkedHashMap<>();
        JSONObject keysObj = skin.optJSONObject("keys");
        if (keysObj != null) {
            Iterator<String> kIter = keysObj.keys();
            while (kIter.hasNext()) {
                String k = kIter.next();
                JSONObject jo = keysObj.optJSONObject(k);
                if (jo != null) {
                    keyStyles.put(k, parseKeyStyle(jo));
                }
            }
        }
        return new ParsedSkin(id, name, kbBg, windowBlur, blurTint, edgeColor, trailColor,
                cornerDp, orbs, bgCol, keyCol, keyTextCol, funcCol, funcTextCol, accentCol,
                accentTextCol, keyStyles, parseDeclaredOptions(skin));
    }

    private static KeyStyle parseKeyStyle(JSONObject jo) {
        SkinMaterial mat = jo.has("material") ? SkinMaterial.from(jo.optString("material")) : null;
        SkinShape shape = jo.has("shape") ? SkinShape.from(jo.optString("shape")) : null;
        SkinFill fill = jo.has("background") ? parseFill(jo.opt("background"), Color.WHITE) : null;
        SkinFill pressedFill = jo.has("pressedBackground") ? parseFill(jo.opt("pressedBackground"), Color.LTGRAY) : null;
        Integer text = jo.has("text") ? parseColorNullable(jo.optString("text")) : null;
        Integer pressedText = jo.has("pressedText") ? parseColorNullable(jo.optString("pressedText")) : null;
        Integer border = jo.has("border") ? parseColorNullable(jo.optString("border")) : null;
        float borderWidth = (float) jo.optDouble("borderWidth", mat == SkinMaterial.OUTLINE ? 1.5 : 0.0);
        BorderStyle borderStyle = jo.has("borderStyle") ? BorderStyle.from(jo.optString("borderStyle")) : null;
        LabelEffect labelEffect = jo.has("labelEffect") ? LabelEffect.from(jo.optString("labelEffect")) : null;
        Float radius = jo.has("radius") ? (float) jo.optDouble("radius") : null;
        Float pressedRadius = jo.has("pressedRadius") ? (float) jo.optDouble("pressedRadius") : null;
        float shadow = (float) jo.optDouble("shadow", mat == SkinMaterial.NEUMORPH ? 7.0 : 0.0);
        Integer glowColor = null;
        float glowRadius = 0f;
        if (jo.has("glow")) {
            Object rawGlow = jo.opt("glow");
            if (rawGlow instanceof JSONObject) {
                JSONObject g = (JSONObject) rawGlow;
                glowColor = parseColorNullable(g.optString("color"));
                glowRadius = (float) g.optDouble("radius", 10.0);
            } else if (rawGlow instanceof String) {
                glowColor = parseColorNullable((String) rawGlow);
                glowRadius = 10f;
            }
        }
        float inset = (float) jo.optDouble("inset", 0.0);
        float fontScale = (float) jo.optDouble("fontScale", 1.0);
        int fontWeight = jo.optInt("fontWeight", 0);
        GlassSpec glass = null;
        if (jo.has("glass") && jo.opt("glass") instanceof JSONObject) {
            JSONObject gl = jo.optJSONObject("glass");
            glass = new GlassSpec(
                    (float) gl.optDouble("blur", 16.0),
                    (float) gl.optDouble("refraction", 0.5),
                    (float) gl.optDouble("dispersion", 0.08),
                    (float) gl.optDouble("highlight", 0.75),
                    (float) gl.optDouble("rim", 0.8),
                    (float) gl.optDouble("frost", 0.35),
                    (float) gl.optDouble("grain", 0.15),
                    (float) gl.optDouble("liquid", 0.65),
                    (float) gl.optDouble("opacity", 0.85),
                    gl.has("tint") ? parseColorNullable(gl.optString("tint")) : null);
        }
        return new KeyStyle(mat, shape, fill, pressedFill, text, pressedText, border, borderWidth,
                borderStyle, labelEffect, radius, pressedRadius, shadow, glowColor, glowRadius,
                inset, fontScale, fontWeight, glass);
    }

    private static SkinFill parseFill(Object raw, int fallback) {
        if (raw instanceof String) {
            Integer c = parseColorNullable((String) raw);
            return new SkinFill(SkinFill.Kind.SOLID, new int[]{c != null ? c : fallback}, 90f, false, null, 10f, 1);
        }
        if (raw instanceof JSONObject) {
            JSONObject jo = (JSONObject) raw;
            JSONArray arr = jo.optJSONArray("colors");
            int[] cols = new int[]{fallback};
            if (arr != null && arr.length() > 0) {
                cols = new int[arr.length()];
                for (int i = 0; i < arr.length(); i++) {
                    Integer c = parseColorNullable(arr.optString(i));
                    cols[i] = c != null ? c : fallback;
                }
            }
            if (jo.has("pattern")) {
                return new SkinFill(SkinFill.Kind.PATTERN, cols, 90f, false,
                        jo.optString("pattern", "dots"), (float) jo.optDouble("cell", 10.0),
                        jo.optInt("seed", 1));
            }
            return new SkinFill(SkinFill.Kind.GRADIENT, cols, (float) jo.optDouble("angle", 90.0),
                    jo.optBoolean("radial", false), null, 10f, 1);
        }
        return new SkinFill(SkinFill.Kind.SOLID, new int[]{fallback}, 90f, false, null, 10f, 1);
    }

    /**
     * Resolves [bg, key, keyText, func, accent, accentText] honoring Material You (API 31+)
     * when enabled, and dark/light Material 3 fallbacks otherwise.
     */
    private static int[] resolvePalette(Context context, ExpressiveConfig.Snapshot snap,
            boolean dark) {
        int bg = dark ? 0xFF141218 : 0xFFF3EFF7;
        int key = dark ? 0xFF2B2930 : 0xFFFFFFFF;
        int text = dark ? 0xFFE6E1E5 : 0xFF1D1B20;
        int func = dark ? 0xFF4A4458 : 0xFFE4DCF0;
        int accent = dark ? 0xFFD0BCFF : 0xFF6750A4;
        int accentText = dark ? 0xFF381E72 : 0xFFFFFFFF;

        if (snap != null && snap.materialYouEnabled && context != null
                && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                Resources res = context.getResources();
                Resources.Theme theme = context.getTheme();
                bg = res.getColor(dark ? android.R.color.system_neutral1_900
                        : android.R.color.system_neutral2_50, theme);
                key = res.getColor(dark ? android.R.color.system_neutral1_800
                        : android.R.color.system_neutral1_0, theme);
                text = res.getColor(dark ? android.R.color.system_neutral1_100
                        : android.R.color.system_neutral1_900, theme);
                func = res.getColor(dark ? android.R.color.system_accent2_700
                        : android.R.color.system_accent2_100, theme);
                accent = res.getColor(dark ? android.R.color.system_accent1_200
                        : android.R.color.system_accent1_600, theme);
                accentText = res.getColor(dark ? android.R.color.system_accent1_900
                        : android.R.color.system_neutral1_0, theme);
            } catch (Throwable ignored) {
            }
        }
        return new int[]{bg, key, text, func, accent, accentText};
    }

    private static ParsedSkin defaultExpressiveSkin(Context context, ExpressiveConfig.Snapshot snap,
            boolean dark) {
        int[] p = resolvePalette(context, snap, dark);
        int bg = p[0];
        int key = p[1];
        int text = p[2];
        int func = p[3];
        int accent = p[4];
        int accentText = p[5];

        float corner = snap.keyCornerDp;
        float pressedCorner = Math.min(26f, corner * 1.35f);
        float enterPressedCorner = Math.max(8f, corner * 0.65f);
        Map<String, KeyStyle> styles = new LinkedHashMap<>();
        styles.put("*", new KeyStyle(SkinMaterial.SOLID, SkinShape.ROUNDED,
                new SkinFill(SkinFill.Kind.SOLID, new int[]{key}, 90f, false, null, 10f, 1),
                new SkinFill(SkinFill.Kind.SOLID, new int[]{func}, 90f, false, null, 10f, 1),
                text, text, null, 0f, BorderStyle.SOLID, LabelEffect.NONE,
                corner, pressedCorner, 1.5f, null, 0f, 0f, 1f, snap.fontWeight, null));
        styles.put("func", new KeyStyle(SkinMaterial.SOLID, SkinShape.ROUNDED,
                new SkinFill(SkinFill.Kind.SOLID, new int[]{func}, 90f, false, null, 10f, 1),
                null, text, null, null, 0f, BorderStyle.SOLID, LabelEffect.NONE,
                corner, pressedCorner, 1.5f, null, 0f, 0f, 1f, snap.fontWeight, null));
        styles.put("enter", new KeyStyle(SkinMaterial.SOLID, SkinShape.PILL,
                new SkinFill(SkinFill.Kind.SOLID, new int[]{accent}, 90f, false, null, 10f, 1),
                null, accentText, null, null, 0f, BorderStyle.SOLID, LabelEffect.NONE,
                corner, enterPressedCorner, 2f, null, 0f, 0f, 1f, snap.fontWeight, null));
        return new ParsedSkin("builtin.expressive", "Material 3 Expressive",
                new SkinFill(SkinFill.Kind.SOLID, new int[]{bg}, 90f, false, null, 10f, 1),
                0f, null, null, accent, corner, Collections.emptyList(),
                bg, key, text, func, text, accent, accentText, styles, Collections.emptyList());
    }

    private static ParsedSkin applySnapshotOverrides(ParsedSkin skin, ExpressiveConfig.Snapshot snap) {
        float keyAlpha = snap.keyOpacityPercent / 100f;
        float bgAlpha = snap.keyboardOpacityPercent / 100f;
        int bgColor = snap.useCustomColors ? snap.customBackgroundColor : skin.backgroundColor;
        int keyColor = snap.useCustomColors ? snap.customKeyColor : skin.keyColor;
        int keyText = snap.useCustomColors ? snap.customKeyTextColor : skin.keyTextColor;
        int funcColor = snap.useCustomColors ? snap.customFuncColor : skin.funcColor;
        int funcText = snap.useCustomColors ? snap.customFuncTextColor : skin.funcTextColor;
        int accent = snap.useCustomColors ? snap.customAccentColor : skin.accentColor;

        SkinFill nextKbBg = snap.useCustomColors
                ? new SkinFill(SkinFill.Kind.SOLID, new int[]{bgColor}, 90f, false, null, 10f, 1).withAlphaFactor(bgAlpha)
                : skin.keyboardBackground.withAlphaFactor(bgAlpha);

        boolean cornerCustomized = snap.designStyle == null
                || Math.abs(snap.keyCornerDp - snap.designStyle.defaultCornerDp) > 0.1f;

        Map<String, KeyStyle> nextStyles = new LinkedHashMap<>();
        for (Map.Entry<String, KeyStyle> entry : skin.keyStyles.entrySet()) {
            KeyStyle st = entry.getValue();
            String role = entry.getKey();
            boolean isFuncRole = "func".equals(role) || "shift".equals(role);
            boolean isEnterRole = "enter".equals(role);
            SkinFill fill = st.fill != null ? st.fill.withAlphaFactor(keyAlpha) : null;
            if (snap.useCustomColors && "*".equals(role)) {
                fill = new SkinFill(SkinFill.Kind.SOLID, new int[]{keyColor}, 90f, false, null, 10f, 1).withAlphaFactor(keyAlpha);
            } else if (snap.useCustomColors && isFuncRole) {
                fill = new SkinFill(SkinFill.Kind.SOLID, new int[]{funcColor}, 90f, false, null, 10f, 1).withAlphaFactor(keyAlpha);
            } else if (snap.useCustomColors && isEnterRole) {
                fill = new SkinFill(SkinFill.Kind.SOLID, new int[]{accent}, 90f, false, null, 10f, 1).withAlphaFactor(keyAlpha);
            }
            BorderStyle borderStyle = st.borderStyle;
            if (snap.borderStyleMode == ExpressiveConfig.BorderStyleMode.DOTS) borderStyle = BorderStyle.DOTS;
            else if (snap.borderStyleMode == ExpressiveConfig.BorderStyleMode.DASHED) borderStyle = BorderStyle.DASHED;
            else if (snap.borderStyleMode == ExpressiveConfig.BorderStyleMode.SOLID) borderStyle = BorderStyle.SOLID;
            float bw = snap.borderStyleMode == ExpressiveConfig.BorderStyleMode.NONE ? 0f : st.borderWidthDp;

            GlassSpec g = st.glass;
            if (g != null || snap.designStyle == ExpressiveConfig.DesignStyle.GLASS) {
                boolean useSkinGlass = g != null && snap.designStyle != ExpressiveConfig.DesignStyle.GLASS;
                g = new GlassSpec(
                        g != null ? g.blur : 16f,
                        useSkinGlass ? g.refraction : (snap.glassRefractionPercent / 100f),
                        useSkinGlass ? g.dispersion : ((snap.glassDispersionPercent / 100f) * 0.25f),
                        useSkinGlass ? g.highlight : (snap.glassHighlightPercent / 100f),
                        useSkinGlass ? g.rim : (snap.glassRimPercent / 100f),
                        useSkinGlass ? g.frost : (snap.glassFrostPercent / 100f),
                        useSkinGlass ? g.grain : (snap.glassGrainPercent / 100f),
                        g != null ? g.liquid : 0.7f,
                        keyAlpha,
                        g != null ? g.tint : null);
            }
            Float effectiveRadius = (st.radiusDp != null && !cornerCustomized)
                    ? st.radiusDp
                    : Float.valueOf(snap.keyCornerDp);
            Integer effectiveTextColor = snap.useCustomColors
                    ? (isFuncRole ? Integer.valueOf(funcText)
                    : (isEnterRole ? st.textColor : Integer.valueOf(keyText)))
                    : st.textColor;
            nextStyles.put(role, new KeyStyle(
                    st.material, st.shape, fill, st.pressedFill,
                    effectiveTextColor,
                    st.pressedTextColor, st.borderColor, bw, borderStyle,
                    snap.fontStyle == ExpressiveConfig.FontStyle.DOT_MATRIX ? LabelEffect.DOTS : st.labelEffect,
                    effectiveRadius, st.pressedRadiusDp, st.shadowDp, st.glowColor, st.glowRadiusDp,
                    st.insetDp, st.fontScale, st.fontWeight, g));
        }

        return new ParsedSkin(skin.id, skin.name, nextKbBg,
                Math.max(skin.windowBlur, snap.windowBlurRadiusPx),
                skin.blurTint, skin.edgeColor, skin.trailColor, snap.keyCornerDp,
                skin.orbs, bgColor, keyColor, keyText, funcColor, funcText, accent,
                skin.accentTextColor, nextStyles, skin.options);
    }

    private static KeyStyle mergeKeyStyle(KeyStyle base, KeyStyle override) {
        if (base == null && override == null) {
            return new KeyStyle(SkinMaterial.SOLID, SkinShape.ROUNDED, null, null, null, null,
                    null, 0f, BorderStyle.SOLID, LabelEffect.NONE, null, null, 0f, null, 0f, 0f,
                    1f, 0, null);
        }
        if (base == null) return override;
        if (override == null) return base;
        return new KeyStyle(
                override.material != null ? override.material : base.material,
                override.shape != null ? override.shape : base.shape,
                override.fill != null ? override.fill : base.fill,
                override.pressedFill != null ? override.pressedFill : base.pressedFill,
                override.textColor != null ? override.textColor : base.textColor,
                override.pressedTextColor != null ? override.pressedTextColor : base.pressedTextColor,
                override.borderColor != null ? override.borderColor : base.borderColor,
                override.borderWidthDp > 0 ? override.borderWidthDp : base.borderWidthDp,
                override.borderStyle != null ? override.borderStyle : base.borderStyle,
                override.labelEffect != null ? override.labelEffect : base.labelEffect,
                override.radiusDp != null ? override.radiusDp : base.radiusDp,
                override.pressedRadiusDp != null ? override.pressedRadiusDp : base.pressedRadiusDp,
                override.shadowDp > 0 ? override.shadowDp : base.shadowDp,
                override.glowColor != null ? override.glowColor : base.glowColor,
                override.glowRadiusDp > 0 ? override.glowRadiusDp : base.glowRadiusDp,
                override.insetDp > 0 ? override.insetDp : base.insetDp,
                override.fontScale != 1f ? override.fontScale : base.fontScale,
                override.fontWeight > 0 ? override.fontWeight : base.fontWeight,
                override.glass != null ? override.glass : base.glass);
    }

    private static int parseColor(JSONObject obj, String key, int fallback) {
        if (obj == null || !obj.has(key)) return fallback;
        Integer c = parseColorNullable(obj.optString(key));
        return c != null ? c : fallback;
    }

    private static Integer parseColorNullable(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        try {
            return Color.parseColor(raw.trim());
        } catch (Throwable ignored) {
            return null;
        }
    }
}
