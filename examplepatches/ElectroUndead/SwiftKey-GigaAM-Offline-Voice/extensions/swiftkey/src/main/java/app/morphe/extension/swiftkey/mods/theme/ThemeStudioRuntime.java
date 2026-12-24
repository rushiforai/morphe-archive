package app.morphe.extension.swiftkey.mods.theme;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import app.morphe.extension.swiftkey.mods.settings.ModSettings;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Runtime hook and persistent storage for Theme Studio.
 * <p>
 * {@link #transformStyleJson(String)} is called from SwiftKey's {@code style.json} loader
 * (patched by {@code ThemeStudioPatch}) before JSON parsing, so edits apply to every theme
 * without rebuilding the APK.
 */
@SuppressWarnings("unused")
public final class ThemeStudioRuntime {
    private static final String TAG = "SwiftKeyThemeStudio";
    private static final String DIR_NAME = "theme_studio";
    private static final String CONFIG_FILE = "config.json";
    private static final String CUSTOM_STYLE_FILE = "custom_style.json";
    private static final String CUSTOM_ASSETS_DIR = "custom_assets";
    private static final String CUSTOM_ICONS_DIR = "custom_icons";
    private static final String ICON_RULES_FILE = "rules.json";
    private static final String ICON_SCALE_FILE = "icon_scale";
    private static final String LANG_KEY_ICON_FILE = "lang_key.png";
    private static final String LANG_KEY_TINT_FILE = "lang_key_tint";
    private static final int DEFAULT_ICON_SCALE_PERCENT = 62;
    private static final int MAX_STYLE_BYTES = 2 * 1024 * 1024;
    private static final int MAX_ASSET_BYTES = 4 * 1024 * 1024;
    private static final int MAX_ICON_DIM = 256;

    /** Single custom icon rule mapping one or more key text labels to a PNG bitmap. */
    public static final class KeyIconRule {
        public final String id;
        public final String label;
        public final String fileName;
        public final String[] matchKeys;
        public final boolean matchLangFamily;
        public final Bitmap bitmap;

        KeyIconRule(String id, String label, String fileName, String[] matchKeys, boolean matchLangFamily, Bitmap bitmap) {
            this.id = id;
            this.label = label;
            this.fileName = fileName;
            this.matchKeys = matchKeys;
            this.matchLangFamily = matchLangFamily;
            this.bitmap = bitmap;
        }
    }

    public static final String GLOBAL_THEME_ID = "__global__";
    private static final String BY_THEME_DIR = "by_theme";
    private static final String SELECTED_THEME_FILE = "selected_theme";

    /** Entry in Theme Studio's theme picker (global profile or a specific SwiftKey theme). */
    public static final class ThemeSlot {
        public final String id;
        public final String displayName;
        public final String assetDir;
        public final boolean isGlobal;
        public final boolean hasOverride;

        ThemeSlot(String id, String displayName, String assetDir, boolean isGlobal, boolean hasOverride) {
            this.id = id;
            this.displayName = displayName;
            this.assetDir = assetDir;
            this.isGlobal = isGlobal;
            this.hasOverride = hasOverride;
        }
    }

    private static volatile boolean initialized = false;
    private static volatile File studioDir;
    private static volatile String cachedSelectedThemeId = GLOBAL_THEME_ID;
    private static volatile ThemeStudioEngine.ThemeConfig cachedConfig = new ThemeStudioEngine.ThemeConfig();
    private static volatile String cachedCustomStyle = null;
    private static volatile float cachedFontScale = 1.0f;
    private static volatile float cachedMainOffsetX = 0.0f;
    private static volatile float cachedMainOffsetY = 0.0f;
    private static volatile float cachedSecondaryFontScale = 1.0f;
    private static volatile float cachedSecondaryOffsetX = 0.0f;
    private static volatile float cachedSecondaryOffsetY = 0.0f;
    private static volatile boolean cachedHideSecondary = false;
    private static volatile Bitmap cachedLangKeyIcon = null;
    private static volatile KeyIconRule[] cachedIconRules = new KeyIconRule[0];
    private static volatile int cachedIconScalePercent = DEFAULT_ICON_SCALE_PERCENT;
    private static volatile float cachedIconScale = DEFAULT_ICON_SCALE_PERCENT / 100f;
    private static volatile int langKeyIconVersion = 0;
    private static volatile boolean cachedLangKeyTint = false;
    private static volatile String lastThemeName = "";
    private static final String LAST_RAW_STYLE_FILE = "last_raw_style.json";

    private ThemeStudioRuntime() {
    }

    /** Patched to return true by ThemeStudioPatch when the Morphe patch is enabled. */
    public static boolean isPatchEnabled() {
        return false;
    }

    /** Fast zero-allocation getter used by KeyDrawHook when drawing key label layers. */
    public static float fontScale() {
        return cachedFontScale;
    }

    /** Horizontal shift fraction (-0.30..0.30) for main key label layer. */
    public static float mainOffsetX() {
        return cachedMainOffsetX;
    }

    /** Vertical shift fraction (-0.30..0.30) for main key label layer. */
    public static float mainOffsetY() {
        return cachedMainOffsetY;
    }

    /** Scale multiplier (0.50..2.00) for secondary hint label layers. */
    public static float secondaryFontScale() {
        return cachedSecondaryFontScale;
    }

    /** Horizontal shift fraction (-0.30..0.50) for secondary hint label layers. */
    public static float secondaryOffsetX() {
        return cachedSecondaryOffsetX;
    }

    /** Vertical shift fraction (-0.30..0.50) for secondary hint label layers. */
    public static float secondaryOffsetY() {
        return cachedSecondaryOffsetY;
    }

    /** Returns true when any live label scale, offset, hideSecondary, or custom key icon override is active. */
    public static boolean hasLiveLabelTransforms() {
        return cachedFontScale != 1.0f
                || cachedMainOffsetX != 0.0f
                || cachedMainOffsetY != 0.0f
                || cachedSecondaryFontScale != 1.0f
                || cachedSecondaryOffsetX != 0.0f
                || cachedSecondaryOffsetY != 0.0f
                || cachedHideSecondary
                || (cachedConfig.enabled && cachedIconRules.length > 0);
    }

    public static boolean hasCustomKeyIcons() {
        return cachedConfig.enabled && cachedIconRules.length > 0;
    }

    /** True when an imported custom style is active. Stock SwiftKey themes keep this empty. */
    public static boolean hasActiveCustomStyle() {
        return cachedCustomStyle != null && !cachedCustomStyle.isEmpty();
    }

    public static float keyIconScale() {
        return cachedIconScale;
    }

    public static int keyIconScalePercent() {
        return cachedIconScalePercent;
    }

    /** Matches a drawn key label string against all active custom PNG rules. */
    public static Bitmap findKeyIconForLabel(String drawnText) {
        if (!cachedConfig.enabled) return null;
        KeyIconRule[] rules = cachedIconRules;
        if (rules.length == 0 || drawnText == null) return null;
        String compact = compactLabel(drawnText);
        if (compact.isEmpty() || compact.length() > 12) return null;
        for (int i = 0; i < rules.length; i++) {
            KeyIconRule r = rules[i];
            if (r.bitmap == null || r.bitmap.isRecycled()) continue;
            if (r.matchLangFamily && isLangFamilyKey(compact)) {
                return r.bitmap;
            }
            for (int j = 0; j < r.matchKeys.length; j++) {
                if (compact.equals(r.matchKeys[j])) {
                    return r.bitmap;
                }
            }
        }
        return null;
    }

    private static String compactLabel(String raw) {
        if (raw == null) return "";
        String s = raw.trim().toUpperCase(Locale.US);
        if (s.isEmpty()) return "";
        return s.replace(" ", "").replace("/", "").replace("-", "")
                .replace("·", "").replace("•", "").replace(".", "")
                .replace(",", "").replace("|", "").replace("\\", "")
                .replace("\n", "").replace("\r", "");
    }

    private static boolean isLangFamilyKey(String compact) {
        return "EN".equals(compact)
                || "RU".equals(compact)
                || "ENRU".equals(compact)
                || "RUEN".equals(compact)
                || "ENG".equals(compact)
                || "RUS".equals(compact)
                || "РУС".equals(compact)
                || "АНГ".equals(compact);
    }

    /** Fast zero-allocation getter for the custom PNG icon replacing the En/Ru language key. */
    public static Bitmap langKeyIcon() {
        return cachedConfig.enabled ? cachedLangKeyIcon : null;
    }

    public static int langKeyIconVersion() {
        return langKeyIconVersion;
    }

    public static boolean tintLangKeyIcon() {
        return cachedLangKeyTint;
    }

    /** Fast zero-allocation getter for secondary hint visibility. */
    public static boolean hideSecondary() {
        return cachedHideSecondary;
    }

    public static String getLastThemeName() {
        return lastThemeName;
    }

    /**
     * Hooked into SwiftKey's theme loader right after reading {@code style.json} as UTF-8.
     * Always returns a valid JSON string (falls back to {@code rawJson} on any error).
     */
    public static String transformStyleJson(String rawJson) {
        if (rawJson == null || rawJson.isEmpty()) return rawJson;
        try {
            ensureInitialized(null);
            // Save the active theme's original style.json so Studio can preview/export it.
            saveLastRawStyleAsync(rawJson);
            lastThemeName = ThemeStudioEngine.extractThemeName(rawJson, "");

            ThemeStudioEngine.ThemeConfig cfg = resolveConfigForTheme(lastThemeName);
            String custom = cachedCustomStyle;

            String base = (custom != null && !custom.isEmpty() && cfg.enabled)
                    ? ThemeStudioEngine.mergeStyleJson(rawJson, custom)
                    : rawJson;
            if (!cfg.enabled || !cfg.hasStyleJsonOverrides()) {
                return base;
            }
            String result = ThemeStudioEngine.applyTweaks(base, cfg);
            if (ModSettings.debug()) {
                Log.d(TAG, "Transformed style.json (" + lastThemeName + "), len="
                        + rawJson.length() + " -> " + (result != null ? result.length() : 0));
            }
            return result != null ? result : base;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to transform style.json", t);
            return rawJson;
        }
    }

    public static synchronized void ensureInitialized(Context context) {
        if (initialized && studioDir != null) return;
        Context base = context != null ? context : getCurrentApplication();
        if (base == null) return;
        try {
            Context app = base.getApplicationContext() != null ? base.getApplicationContext() : base;
            Context storage = app.createDeviceProtectedStorageContext();
            File dir = new File(storage.getFilesDir(), DIR_NAME);
            if (!dir.exists()) dir.mkdirs();
            studioDir = dir;
            reloadLocked();
            initialized = true;
        } catch (Throwable t) {
            Log.e(TAG, "Theme Studio init failed", t);
        }
    }

    private static String normalizeThemeId(String raw) {
        if (raw == null) return GLOBAL_THEME_ID;
        String s = raw.trim().toLowerCase(Locale.US);
        if (s.isEmpty() || GLOBAL_THEME_ID.equals(s)) return GLOBAL_THEME_ID;
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-') {
                sb.append(c);
            } else if (c == ' ' || c == '/' || c == '.') {
                sb.append('_');
            }
        }
        String res = sb.toString().replaceAll("_+", "_");
        while (res.startsWith("_")) res = res.substring(1);
        while (res.endsWith("_")) res = res.substring(0, res.length() - 1);
        return res.isEmpty() ? GLOBAL_THEME_ID : res;
    }

    private static File configFileForTheme(String themeId) {
        String id = normalizeThemeId(themeId);
        if (GLOBAL_THEME_ID.equals(id)) {
            return new File(studioDir, CONFIG_FILE);
        }
        File dir = new File(new File(studioDir, BY_THEME_DIR), id);
        return new File(dir, CONFIG_FILE);
    }

    private static ThemeStudioEngine.ThemeConfig resolveConfigForTheme(String themeName) {
        if (studioDir != null && themeName != null && !themeName.isEmpty()) {
            String key = normalizeThemeId(themeName);
            if (!GLOBAL_THEME_ID.equals(key)) {
                File f = configFileForTheme(key);
                if (f.isFile() && f.length() > 0) {
                    String json = readTextFile(f);
                    if (json != null && !json.trim().isEmpty()) {
                        return ThemeStudioEngine.configFromJson(json);
                    }
                }
            }
        }
        return cachedConfig;
    }

    public static synchronized String getSelectedThemeId(Context context) {
        ensureInitialized(context);
        return cachedSelectedThemeId;
    }

    public static synchronized boolean hasThemeOverride(Context context, String themeId) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        File f = configFileForTheme(themeId);
        return f.isFile() && f.length() > 0;
    }

    public static synchronized void selectTheme(Context context, String themeId) {
        ensureInitialized(context);
        if (studioDir == null) return;
        String id = normalizeThemeId(themeId);
        cachedSelectedThemeId = id;
        writeTextFileAtomic(new File(studioDir, SELECTED_THEME_FILE), id);
        File f = configFileForTheme(id);
        String json = f.isFile() ? readTextFile(f) : null;
        ThemeStudioEngine.ThemeConfig cfg = ThemeStudioEngine.configFromJson(json);
        cachedConfig = cfg;
        updateFastCaches(cfg);
    }

    private static String readAssetText(java.io.InputStream in, int maxBytes) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0;
        int n;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > maxBytes) return null;
            out.write(buf, 0, n);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    public static synchronized List<ThemeSlot> listThemes(Context context) {
        ensureInitialized(context);
        List<ThemeSlot> out = new ArrayList<>();
        boolean globalOverride = studioDir != null && new File(studioDir, CONFIG_FILE).isFile();
        out.add(new ThemeSlot(GLOBAL_THEME_ID, "All themes (global)", "", true, globalOverride));

        java.util.LinkedHashMap<String, ThemeSlot> seen = new java.util.LinkedHashMap<>();
        Context app = context != null ? context : getCurrentApplication();
        if (app != null) {
            try {
                android.content.res.AssetManager am = app.getAssets();
                String[] dirs = am.list("themes");
                if (dirs != null) {
                    Arrays.sort(dirs);
                    for (String dir : dirs) {
                        if (dir == null || dir.isEmpty()) continue;
                        String stylePath = "themes/" + dir + "/style.json";
                        try (java.io.InputStream in = am.open(stylePath)) {
                            String fullJson = readAssetText(in, 512 * 1024);
                            if (fullJson == null || fullJson.isEmpty()) continue;
                            String name = ThemeStudioEngine.extractThemeName(fullJson, "").trim();
                            if (name.isEmpty()) name = dir;
                            String id = normalizeThemeId(name);
                            if (GLOBAL_THEME_ID.equals(id)) id = normalizeThemeId(dir);
                            if (!seen.containsKey(id)) {
                                seen.put(id, new ThemeSlot(id, name, dir, false, hasThemeOverride(app, id)));
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        String last = lastThemeName;
        if (last != null && !last.isEmpty()) {
            String lastId = normalizeThemeId(last);
            if (!GLOBAL_THEME_ID.equals(lastId) && !seen.containsKey(lastId)) {
                seen.put(lastId, new ThemeSlot(lastId, last, "", false, hasThemeOverride(app, lastId)));
            }
        }
        List<ThemeSlot> sorted = new ArrayList<>(seen.values());
        sorted.sort((a, b) -> a.displayName.compareToIgnoreCase(b.displayName));
        out.addAll(sorted);
        return out;
    }

    public static synchronized File getStudioDir(Context context) {
        ensureInitialized(context);
        return studioDir;
    }

    public static synchronized void reloadFromDisk(Context context) {
        ensureInitialized(context);
        if (studioDir != null) {
            reloadLocked();
        }
    }

    private static void reloadLocked() {
        if (studioDir == null) return;
        String sel = readTextFile(new File(studioDir, SELECTED_THEME_FILE));
        cachedSelectedThemeId = normalizeThemeId(sel);
        File cfgFile = configFileForTheme(cachedSelectedThemeId);
        String cfgJson = cfgFile.isFile() ? readTextFile(cfgFile) : null;
        ThemeStudioEngine.ThemeConfig cfg = ThemeStudioEngine.configFromJson(cfgJson);
        cachedConfig = cfg;
        updateFastCaches(cfg);

        String custom = readTextFile(new File(studioDir, CUSTOM_STYLE_FILE));
        if (custom != null && ThemeStudioEngine.isValidStyleJson(custom)) {
            cachedCustomStyle = custom;
        } else {
            cachedCustomStyle = null;
        }

        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        String tintRaw = readTextFile(new File(iconsDir, LANG_KEY_TINT_FILE));
        cachedLangKeyTint = "1".equals(tintRaw != null ? tintRaw.trim() : "");

        String scaleRaw = readTextFile(new File(iconsDir, ICON_SCALE_FILE));
        int parsedScale = DEFAULT_ICON_SCALE_PERCENT;
        if (scaleRaw != null) {
            try {
                parsedScale = Integer.parseInt(scaleRaw.trim());
            } catch (Throwable ignored) {
            }
        }
        cachedIconScalePercent = Math.max(40, Math.min(100, parsedScale));
        cachedIconScale = cachedIconScalePercent / 100f;

        reloadIconRulesLocked(iconsDir);
        langKeyIconVersion++;
    }

    private static void reloadIconRulesLocked(File iconsDir) {
        List<KeyIconRule> list = new ArrayList<>();
        File rulesFile = new File(iconsDir, ICON_RULES_FILE);
        String json = readTextFile(rulesFile);
        if (json != null && !json.trim().isEmpty()) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    String id = o.optString("id", "").trim();
                    String label = o.optString("label", "").trim();
                    String fileName = o.optString("file", "").trim();
                    if (id.isEmpty() || label.isEmpty() || fileName.isEmpty() || fileName.contains("..") || fileName.contains("/")) {
                        continue;
                    }
                    File f = new File(iconsDir, fileName);
                    if (!f.isFile() || f.length() == 0 || f.length() > MAX_ASSET_BYTES) continue;
                    Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
                    if (bmp == null) continue;
                    list.add(buildRule(id, label, fileName, bmp));
                }
            } catch (Throwable t) {
                Log.w(TAG, "Failed to parse custom icon rules", t);
            }
        } else {
            // Backward compatibility: auto-pick up legacy lang_key.png if rules.json does not exist yet.
            File langIconFile = new File(iconsDir, LANG_KEY_ICON_FILE);
            if (langIconFile.isFile() && langIconFile.length() > 0 && langIconFile.length() <= MAX_ASSET_BYTES) {
                Bitmap bmp = BitmapFactory.decodeFile(langIconFile.getAbsolutePath());
                if (bmp != null) {
                    list.add(buildRule("lang", "En / Ru", LANG_KEY_ICON_FILE, bmp));
                }
            }
        }
        cachedIconRules = list.toArray(new KeyIconRule[0]);
        cachedLangKeyIcon = findFirstLangBitmap(cachedIconRules);
    }

    private static KeyIconRule buildRule(String id, String label, String fileName, Bitmap bmp) {
        String[] parts = label.split(",");
        List<String> keys = new ArrayList<>();
        boolean langFamily = false;
        for (String p : parts) {
            String c = compactLabel(p);
            if (c.isEmpty()) continue;
            if (isLangFamilyKey(c)) langFamily = true;
            keys.add(c);
        }
        return new KeyIconRule(id, label, fileName, keys.toArray(new String[0]), langFamily, bmp);
    }

    private static Bitmap findFirstLangBitmap(KeyIconRule[] rules) {
        for (KeyIconRule r : rules) {
            if (r.matchLangFamily && r.bitmap != null) return r.bitmap;
        }
        return null;
    }

    private static boolean persistIconRulesLocked(File iconsDir, List<KeyIconRule> rules) {
        try {
            if (!iconsDir.exists()) iconsDir.mkdirs();
            JSONArray arr = new JSONArray();
            for (KeyIconRule r : rules) {
                JSONObject o = new JSONObject();
                o.put("id", r.id);
                o.put("label", r.label);
                o.put("file", r.fileName);
                arr.put(o);
            }
            return writeTextFileAtomic(new File(iconsDir, ICON_RULES_FILE), arr.toString(2));
        } catch (Throwable t) {
            Log.e(TAG, "Failed to persist icon rules", t);
            return false;
        }
    }

    public static synchronized List<KeyIconRule> listKeyIconRules(Context context) {
        ensureInitialized(context);
        if (cachedIconRules.length == 0) return Collections.emptyList();
        return new ArrayList<>(Arrays.asList(cachedIconRules));
    }

    public static synchronized boolean setKeyIconScalePercent(Context context, int percent) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        int clamped = Math.max(40, Math.min(100, percent));
        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        if (!iconsDir.exists()) iconsDir.mkdirs();
        boolean ok = writeTextFileAtomic(new File(iconsDir, ICON_SCALE_FILE), String.valueOf(clamped));
        if (ok) {
            cachedIconScalePercent = clamped;
            cachedIconScale = clamped / 100f;
            langKeyIconVersion++;
        }
        return ok;
    }

    public static synchronized boolean addKeyIconRule(Context context, String label, byte[] imageBytes) {
        ensureInitialized(context);
        if (studioDir == null || imageBytes == null || imageBytes.length == 0 || imageBytes.length > MAX_ASSET_BYTES) {
            return false;
        }
        String cleanLabel = label != null ? label.trim() : "";
        if (cleanLabel.isEmpty()) cleanLabel = "En / Ru";
        try {
            Bitmap finalBmp = decodeAndResizeIcon(imageBytes);
            if (finalBmp == null) return false;

            File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
            if (!iconsDir.exists()) iconsDir.mkdirs();

            List<KeyIconRule> current = new ArrayList<>(Arrays.asList(cachedIconRules));
            // Replace existing rule with the exact same normalized label, or add a new one.
            String targetCompact = compactLabel(cleanLabel);
            String ruleId = null;
            String fileName = null;
            int replaceIdx = -1;
            for (int i = 0; i < current.size(); i++) {
                KeyIconRule existing = current.get(i);
                if (compactLabel(existing.label).equals(targetCompact)
                        || (isLangFamilyKey(targetCompact) && existing.matchLangFamily)) {
                    ruleId = existing.id;
                    fileName = existing.fileName;
                    replaceIdx = i;
                    break;
                }
            }
            if (ruleId == null) {
                ruleId = isLangFamilyKey(targetCompact) ? "lang" : UUID.randomUUID().toString().substring(0, 8);
                fileName = "lang".equals(ruleId) ? LANG_KEY_ICON_FILE : ("icon_" + ruleId + ".png");
            }

            File target = new File(iconsDir, fileName);
            File tmp = new File(iconsDir, fileName + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                if (!finalBmp.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    tmp.delete();
                    return false;
                }
                out.flush();
            }
            if (target.exists() && !target.delete()) {
                tmp.delete();
                return false;
            }
            if (!tmp.renameTo(target)) {
                tmp.delete();
                return false;
            }

            KeyIconRule newRule = buildRule(ruleId, cleanLabel, fileName, finalBmp);
            if (replaceIdx >= 0) {
                current.set(replaceIdx, newRule);
            } else {
                current.add(newRule);
            }
            persistIconRulesLocked(iconsDir, current);
            cachedIconRules = current.toArray(new KeyIconRule[0]);
            cachedLangKeyIcon = findFirstLangBitmap(cachedIconRules);
            langKeyIconVersion++;
            Log.i(TAG, "Saved key icon rule: '" + cleanLabel + "' (" + finalBmp.getWidth() + "x" + finalBmp.getHeight() + ")");
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to save key icon rule", t);
            return false;
        }
    }

    public static synchronized boolean removeKeyIconRule(Context context, String id) {
        ensureInitialized(context);
        if (studioDir == null || id == null || id.isEmpty()) return false;
        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        List<KeyIconRule> current = new ArrayList<>(Arrays.asList(cachedIconRules));
        KeyIconRule removed = null;
        for (int i = 0; i < current.size(); i++) {
            if (id.equals(current.get(i).id)) {
                removed = current.remove(i);
                break;
            }
        }
        if (removed == null) return false;
        File f = new File(iconsDir, removed.fileName);
        if (f.exists()) f.delete();
        persistIconRulesLocked(iconsDir, current);
        cachedIconRules = current.toArray(new KeyIconRule[0]);
        cachedLangKeyIcon = findFirstLangBitmap(cachedIconRules);
        langKeyIconVersion++;
        return true;
    }

    private static Bitmap decodeAndResizeIcon(byte[] imageBytes) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

        int sample = 1;
        while (bounds.outWidth / sample > MAX_ICON_DIM * 2 || bounds.outHeight / sample > MAX_ICON_DIM * 2) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap decoded = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length, opts);
        if (decoded == null) return null;

        int maxDim = Math.max(decoded.getWidth(), decoded.getHeight());
        if (maxDim > MAX_ICON_DIM) {
            float scale = (float) MAX_ICON_DIM / maxDim;
            int w = Math.max(1, Math.round(decoded.getWidth() * scale));
            int h = Math.max(1, Math.round(decoded.getHeight() * scale));
            Bitmap scaled = Bitmap.createScaledBitmap(decoded, w, h, true);
            if (scaled != decoded) decoded.recycle();
            return scaled;
        }
        return decoded;
    }

    public static synchronized boolean hasCustomLangKeyIcon(Context context) {
        ensureInitialized(context);
        return cachedLangKeyIcon != null;
    }

    public static synchronized boolean saveCustomLangKeyIcon(Context context, byte[] imageBytes) {
        return addKeyIconRule(context, "En / Ru", imageBytes);
    }

    public static synchronized boolean clearCustomLangKeyIcon(Context context) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        boolean ok = removeKeyIconRule(context, "lang");
        File legacy = new File(new File(studioDir, CUSTOM_ICONS_DIR), LANG_KEY_ICON_FILE);
        if (legacy.exists()) legacy.delete();
        return ok;
    }

    public static synchronized boolean setTintLangKeyIcon(Context context, boolean tint) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        if (!iconsDir.exists()) iconsDir.mkdirs();
        boolean ok = writeTextFileAtomic(new File(iconsDir, LANG_KEY_TINT_FILE), tint ? "1" : "0");
        if (ok) {
            cachedLangKeyTint = tint;
            langKeyIconVersion++;
        }
        return ok;
    }

    private static void updateFastCaches(ThemeStudioEngine.ThemeConfig cfg) {
        if (cfg != null && cfg.enabled) {
            cachedFontScale = Math.max(0.7f, Math.min(1.4f, cfg.fontScalePercent / 100f));
            cachedMainOffsetX = Math.max(-0.3f, Math.min(0.3f, cfg.mainOffsetX / 100f));
            cachedMainOffsetY = Math.max(-0.3f, Math.min(0.3f, cfg.mainOffsetY / 100f));
            cachedSecondaryFontScale = Math.max(0.5f, Math.min(2.0f, cfg.secondaryFontScalePercent / 100f));
            cachedSecondaryOffsetX = Math.max(-0.3f, Math.min(0.5f, cfg.secondaryOffsetX / 100f));
            cachedSecondaryOffsetY = Math.max(-0.3f, Math.min(0.5f, cfg.secondaryOffsetY / 100f));
            cachedHideSecondary = cfg.hideSecondary;
        } else {
            cachedFontScale = 1.0f;
            cachedMainOffsetX = 0.0f;
            cachedMainOffsetY = 0.0f;
            cachedSecondaryFontScale = 1.0f;
            cachedSecondaryOffsetX = 0.0f;
            cachedSecondaryOffsetY = 0.0f;
            cachedHideSecondary = false;
        }
    }

    public static synchronized ThemeStudioEngine.ThemeConfig loadConfig(Context context) {
        ensureInitialized(context);
        return cachedConfig.copy();
    }

    public static synchronized boolean saveConfig(Context context, ThemeStudioEngine.ThemeConfig cfg) {
        ensureInitialized(context);
        if (studioDir == null || cfg == null) return false;
        String json = ThemeStudioEngine.configToJson(cfg);
        File target = configFileForTheme(cachedSelectedThemeId);
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        boolean ok = writeTextFileAtomic(target, json);
        if (ok) {
            cachedConfig = cfg.copy();
            updateFastCaches(cachedConfig);
            syncWatermarkPrefs(context, cachedConfig);
            Log.i(TAG, "Saved theme config (" + cachedSelectedThemeId + "): enabled=" + cfg.enabled
                    + " fontScale=" + cfg.fontScalePercent + "% padOverride=" + cfg.paddingOverride);
        }
        return ok;
    }

    private static final String PREF_WM_BACKUP_ACTIVE = "theme_studio_wm_backup_active";
    private static final String PREF_WM_BACKUP_HINTS = "theme_studio_wm_backup_hints";
    private static final String PREF_WM_BACKUP_OX = "theme_studio_wm_backup_ox";
    private static final String PREF_WM_BACKUP_OY = "theme_studio_wm_backup_oy";

    /**
     * Syncs secondary hint offset/hide settings into ModSettings so KeyHintWatermark reflects
     * Theme Studio changes instantaneously on the live keyboard without even reloading the theme.
     * Backs up the user's original watermark preferences once and restores them when
     * {@code hideSecondary} or Theme Studio itself is turned off.
     */
    private static void syncWatermarkPrefs(Context context, ThemeStudioEngine.ThemeConfig cfg) {
        if (context == null || cfg == null) return;
        try {
            SharedPreferences p = ModSettings.preferences(context);
            SharedPreferences.Editor ed = p.edit();
            boolean hasBackup = p.getBoolean(PREF_WM_BACKUP_ACTIVE, false);

            if (!cfg.enabled) {
                if (hasBackup) {
                    ed.putBoolean(ModSettings.WATERMARK_HINTS, p.getBoolean(PREF_WM_BACKUP_HINTS, false));
                    ed.putInt(ModSettings.WATERMARK_OFFSET_X, p.getInt(PREF_WM_BACKUP_OX, 0));
                    ed.putInt(ModSettings.WATERMARK_OFFSET_Y, p.getInt(PREF_WM_BACKUP_OY, 0));
                    ed.remove(PREF_WM_BACKUP_ACTIVE)
                            .remove(PREF_WM_BACKUP_HINTS)
                            .remove(PREF_WM_BACKUP_OX)
                            .remove(PREF_WM_BACKUP_OY);
                }
                ed.apply();
                return;
            }

            boolean origHints;
            int origOx;
            int origOy;
            if (!hasBackup) {
                origHints = p.getBoolean(ModSettings.WATERMARK_HINTS, false);
                origOx = p.getInt(ModSettings.WATERMARK_OFFSET_X, 0);
                origOy = p.getInt(ModSettings.WATERMARK_OFFSET_Y, 0);
                ed.putBoolean(PREF_WM_BACKUP_ACTIVE, true)
                        .putBoolean(PREF_WM_BACKUP_HINTS, origHints)
                        .putInt(PREF_WM_BACKUP_OX, origOx)
                        .putInt(PREF_WM_BACKUP_OY, origOy);
            } else {
                origHints = p.getBoolean(PREF_WM_BACKUP_HINTS, false);
                origOx = p.getInt(PREF_WM_BACKUP_OX, 0);
                origOy = p.getInt(PREF_WM_BACKUP_OY, 0);
            }

            if (cfg.hideSecondary) {
                ed.putBoolean(ModSettings.WATERMARK_HINTS, false);
            } else {
                ed.putBoolean(ModSettings.WATERMARK_HINTS, origHints);
            }

            if (cfg.secondaryOffsetX != 0 || cfg.secondaryOffsetY != 0) {
                ed.putInt(ModSettings.WATERMARK_OFFSET_X, cfg.secondaryOffsetX);
                ed.putInt(ModSettings.WATERMARK_OFFSET_Y, cfg.secondaryOffsetY);
            } else {
                ed.putInt(ModSettings.WATERMARK_OFFSET_X, origOx);
                ed.putInt(ModSettings.WATERMARK_OFFSET_Y, origOy);
            }
            ed.apply();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized boolean hasCustomStyle(Context context) {
        ensureInitialized(context);
        return cachedCustomStyle != null && !cachedCustomStyle.isEmpty();
    }

    public static synchronized String getCustomStyleName(Context context) {
        ensureInitialized(context);
        if (cachedCustomStyle == null) return "";
        return ThemeStudioEngine.extractThemeName(cachedCustomStyle, "Custom theme");
    }

    public static synchronized boolean saveCustomStyle(Context context, String rawStyleJson) {
        ensureInitialized(context);
        if (studioDir == null || !ThemeStudioEngine.isValidStyleJson(rawStyleJson)) {
            return false;
        }
        boolean ok = writeTextFileAtomic(new File(studioDir, CUSTOM_STYLE_FILE), rawStyleJson);
        if (ok) {
            cachedCustomStyle = rawStyleJson;
            lastThemeName = ThemeStudioEngine.extractThemeName(rawStyleJson, lastThemeName);
            Log.i(TAG, "Imported custom style.json (" + rawStyleJson.length() + " chars, name=" + lastThemeName + ")");
        }
        return ok;
    }

    /**
     * Hooked at the start of SwiftKey's theme asset loader ({@code AssetManager.open("themes/<id>/<relPath>")}).
     * If the user imported a {@code .zip} theme containing {@code <relPath>} (e.g. {@code default/xxhdpi/key.9.png}),
     * returns a stream to the extracted override file; otherwise returns {@code null} to fall back to stock.
     */
    public static BufferedInputStream openCustomThemeAsset(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) return null;
        try {
            if (!cachedConfig.enabled) return null;
            String normalized = normalizeRelativeAssetPath(relativePath);
            if (normalized == null) return null;
            // style.json is handled by transformStyleJson() so Studio tweaks apply on top.
            if ("style.json".equalsIgnoreCase(normalized)) return null;
            File dir = studioDir;
            if (dir == null) return null;
            File file = new File(new File(dir, CUSTOM_ASSETS_DIR), normalized);
            if (!file.isFile() || file.length() == 0) return null;
            if (ModSettings.debug()) {
                Log.d(TAG, "Serving custom theme asset: " + normalized + " (" + file.length() + " bytes)");
            }
            return new BufferedInputStream(new FileInputStream(file));
        } catch (Throwable t) {
            Log.e(TAG, "Failed to open custom theme asset: " + relativePath, t);
            return null;
        }
    }

    private static String normalizeRelativeAssetPath(String raw) {
        if (raw == null) return null;
        String s = raw.replace('\\', '/').trim();
        while (s.startsWith("/")) s = s.substring(1);
        if (s.isEmpty() || s.contains("..")) return null;
        return s;
    }

    public static synchronized boolean saveCustomThemeAsset(Context context, String relativePath, byte[] data) {
        ensureInitialized(context);
        if (studioDir == null || data == null || data.length == 0 || data.length > MAX_ASSET_BYTES) {
            return false;
        }
        String normalized = normalizeRelativeAssetPath(relativePath);
        if (normalized == null) return false;
        File assetsRoot = new File(studioDir, CUSTOM_ASSETS_DIR);
        File target = new File(assetsRoot, normalized);
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        File tmp = new File(parent, target.getName() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(data);
            out.flush();
        } catch (Throwable t) {
            Log.e(TAG, "Failed to write custom asset " + normalized, t);
            tmp.delete();
            return false;
        }
        if (target.exists() && !target.delete()) {
            tmp.delete();
            return false;
        }
        return tmp.renameTo(target);
    }

    public static synchronized void clearCustomAssets(Context context) {
        ensureInitialized(context);
        if (studioDir == null) return;
        File assetsRoot = new File(studioDir, CUSTOM_ASSETS_DIR);
        if (assetsRoot.exists()) {
            deleteRecursive(assetsRoot);
        }
    }

    private static void deleteRecursive(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        f.delete();
    }

    public static synchronized boolean clearCustomStyle(Context context) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        File f = new File(studioDir, CUSTOM_STYLE_FILE);
        boolean ok = !f.exists() || f.delete();
        cachedCustomStyle = null;
        clearCustomAssets(context);
        return ok;
    }

    /** Inspects the currently selected theme's style.json (.9.png backgrounds, dynamic palette). */
    public static synchronized ThemeStudioEngine.ThemeCapabilities inspectSelectedTheme(Context context) {
        ensureInitialized(context);
        String json = null;
        String selId = cachedSelectedThemeId;
        if (!GLOBAL_THEME_ID.equals(selId)) {
            Context app = context != null ? context : getCurrentApplication();
            if (app != null) {
                for (ThemeSlot slot : listThemes(app)) {
                    if (selId.equals(slot.id) && slot.assetDir != null && !slot.assetDir.isEmpty()) {
                        try (java.io.InputStream in = app.getAssets().open("themes/" + slot.assetDir + "/style.json")) {
                            json = readAssetText(in, 512 * 1024);
                        } catch (Throwable ignored) {
                        }
                        break;
                    }
                }
            }
        }
        if (json == null || json.isEmpty()) {
            json = readBaseStyleJson(context);
        }
        return ThemeStudioEngine.inspectTheme(json);
    }

    /** Resolved background/key/text colors and secondary-hint layout from the active SwiftKey theme + Theme Studio overrides. */
    public static final class PreviewPalette {
        public final Integer backgroundColor;
        public final Integer keyBgColor;
        public final Integer funcKeyBgColor;
        public final Integer textColor;
        public final Integer hintColor;
        public final Integer accentColor;
        /** Secondary character alignment: "LEFT", "CENTER", "RIGHT", or "" if unspecified. */
        public final String secondaryAlign;
        /** True when Theme Studio hides secondary corner hints. */
        public final boolean hideSecondary;

        public PreviewPalette(Integer backgroundColor, Integer keyBgColor, Integer funcKeyBgColor,
                              Integer textColor, Integer hintColor, Integer accentColor) {
            this(backgroundColor, keyBgColor, funcKeyBgColor, textColor, hintColor, accentColor, "", false);
        }

        public PreviewPalette(Integer backgroundColor, Integer keyBgColor, Integer funcKeyBgColor,
                              Integer textColor, Integer hintColor, Integer accentColor,
                              String secondaryAlign, boolean hideSecondary) {
            this.backgroundColor = backgroundColor;
            this.keyBgColor = keyBgColor;
            this.funcKeyBgColor = funcKeyBgColor;
            this.textColor = textColor;
            this.hintColor = hintColor;
            this.accentColor = accentColor;
            this.secondaryAlign = secondaryAlign != null ? secondaryAlign : "";
            this.hideSecondary = hideSecondary;
        }
    }

    /**
     * Reads palette colors and secondary-hint settings from the active theme's {@code style.json}
     * and applies any enabled Theme Studio overrides so Layout Studio can mirror the live keyboard.
     */
    public static synchronized PreviewPalette resolvePreviewPalette(Context context, boolean darkMode) {
        try {
            ensureInitialized(context);
            ThemeStudioEngine.ThemeConfig cfg = resolveConfigForTheme(lastThemeName);
            Integer bg = null, keyBg = null, funcKeyBg = null, text = null, hint = null, accent = null;
            String secondaryAlign = "";
            boolean hideSecondary = false;

            String base = readBaseStyleJson(context);
            if (base != null && !base.isEmpty()) {
                JSONObject root = new JSONObject(base);
                JSONObject palette = root.optJSONObject("palette");
                if (palette != null) {
                    bg = darkMode
                            ? firstPaletteColor(palette, "dark_background_color", "background_color")
                            : firstPaletteColor(palette, "background_color", "dark_background_color");
                    keyBg = darkMode
                            ? firstPaletteColor(palette, "dark_primary_key_background", "light_primary_key_background")
                            : firstPaletteColor(palette, "light_primary_key_background", "dark_primary_key_background");
                    funcKeyBg = darkMode
                            ? firstPaletteColor(palette, "dark_secondary_key_background", "light_secondary_key_background")
                            : firstPaletteColor(palette, "light_secondary_key_background", "dark_secondary_key_background");
                    text = darkMode
                            ? firstPaletteColor(palette, "dark_main_text", "main_text")
                            : firstPaletteColor(palette, "main_text", "dark_main_text");
                    hint = darkMode
                            ? firstPaletteColor(palette, "dark_secondary_characters", "light_secondary_characters")
                            : firstPaletteColor(palette, "light_secondary_characters", "dark_secondary_characters");
                    accent = darkMode
                            ? firstPaletteColor(palette, "dark_accent_color", "accent_color")
                            : firstPaletteColor(palette, "accent_color", "dark_accent_color");
                }
                secondaryAlign = readSecondaryAlignFromStyle(root);
            }

            if (cfg != null && cfg.enabled) {
                if (cfg.backgroundColor != null) bg = cfg.backgroundColor;
                if (cfg.keyBgColor != null) keyBg = cfg.keyBgColor;
                if (cfg.funcKeyBgColor != null) funcKeyBg = cfg.funcKeyBgColor;
                if (cfg.textColor != null) text = cfg.textColor;
                if (cfg.secondaryTextColor != null) hint = cfg.secondaryTextColor;
                if (cfg.accentColor != null) accent = cfg.accentColor;
                if (cfg.secondaryAlign != null && !cfg.secondaryAlign.isEmpty()) {
                    secondaryAlign = cfg.secondaryAlign.toUpperCase(Locale.US);
                }
                hideSecondary = cfg.hideSecondary;
            }
            return new PreviewPalette(bg, keyBg, funcKeyBg, text, hint, accent, secondaryAlign, hideSecondary);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to resolve theme preview palette", t);
            return new PreviewPalette(null, null, null, null, null, null, "", false);
        }
    }

    private static String readSecondaryAlignFromStyle(JSONObject root) {
        JSONObject primary = root.optJSONObject("primary_layout");
        JSONObject keys = primary != null ? primary.optJSONObject("keyboard_keys") : null;
        if (keys == null) return "";
        String[] candidates = {"base", "base_with_top_text", "function"};
        for (String keyType : candidates) {
            JSONObject keyObj = keys.optJSONObject(keyType);
            JSONObject topText = keyObj != null ? keyObj.optJSONObject("top_text_style") : null;
            if (topText != null) {
                String align = topText.optString("top_content_alignment", "").trim().toUpperCase(Locale.US);
                if ("LEFT".equals(align) || "CENTER".equals(align) || "RIGHT".equals(align)) {
                    return align;
                }
            }
        }
        return "";
    }

    private static Integer firstPaletteColor(JSONObject palette, String... names) {
        for (String name : names) {
            if (!palette.has(name) || palette.isNull(name)) continue;
            Object raw = palette.opt(name);
            if (raw instanceof Number) {
                int c = ((Number) raw).intValue();
                if ((c >>> 24) != 0) return c;
            } else if (raw instanceof String) {
                Integer parsed = ThemeStudioEngine.parseHexColor((String) raw);
                if (parsed != null && (parsed >>> 24) != 0) return parsed;
            }
        }
        return null;
    }

    /**
     * Returns the base style.json (imported custom style if active, otherwise last loaded theme).
     */
    public static synchronized String readBaseStyleJson(Context context) {
        ensureInitialized(context);
        if (cachedCustomStyle != null && !cachedCustomStyle.isEmpty()) {
            return cachedCustomStyle;
        }
        if (studioDir == null) return null;
        return readTextFile(new File(studioDir, LAST_RAW_STYLE_FILE));
    }

    /**
     * Returns the full style.json with current Theme Studio tweaks applied (ready for export).
     */
    public static synchronized String buildExportStyleJson(Context context, ThemeStudioEngine.ThemeConfig cfg) {
        String lastRaw = studioDir != null ? readTextFile(new File(studioDir, LAST_RAW_STYLE_FILE)) : null;
        String base;
        if (cachedCustomStyle != null && !cachedCustomStyle.isEmpty()) {
            base = ThemeStudioEngine.mergeStyleJson(lastRaw != null ? lastRaw : defaultFallbackStyleJson(), cachedCustomStyle);
        } else {
            base = lastRaw != null && !lastRaw.isEmpty() ? lastRaw : defaultFallbackStyleJson();
        }
        ThemeStudioEngine.ThemeConfig effective = cfg != null ? cfg.copy() : cachedConfig.copy();
        effective.enabled = true;
        return ThemeStudioEngine.applyTweaks(base, effective);
    }

    private static void saveLastRawStyleAsync(String rawJson) {
        if (rawJson == null || rawJson.length() > MAX_STYLE_BYTES) return;
        File dir = studioDir;
        if (dir == null) return;
        String currentName = ThemeStudioEngine.extractThemeName(rawJson, "");
        File target = new File(dir, LAST_RAW_STYLE_FILE);
        if (target.exists() && currentName.equals(lastThemeName) && target.length() > 0) {
            return;
        }
        new Thread(() -> writeTextFileAtomic(target, rawJson), "ThemeStudioSaveRaw").start();
    }

    private static String defaultFallbackStyleJson() {
        return "{\n"
                + "  \"name\": \"Theme Studio Export\",\n"
                + "  \"schema_version\": \"0.0.6\",\n"
                + "  \"format\": 5,\n"
                + "  \"version\": 14,\n"
                + "  \"shade\": \"DARK\",\n"
                + "  \"light_dark_theme\": false,\n"
                + "  \"palette\": {\n"
                + "    \"background_color\": -15790321,\n"
                + "    \"dark_background_color\": -15790321,\n"
                + "    \"light_primary_key_background\": -14342875,\n"
                + "    \"dark_primary_key_background\": -14342875,\n"
                + "    \"light_secondary_key_background\": -15132391,\n"
                + "    \"dark_secondary_key_background\": -15132391,\n"
                + "    \"light_primary_keypress\": -12763843,\n"
                + "    \"dark_primary_keypress\": -12763843,\n"
                + "    \"light_secondary_keypress\": -12763843,\n"
                + "    \"dark_secondary_keypress\": -12763843,\n"
                + "    \"main_text\": -1,\n"
                + "    \"dark_main_text\": -1,\n"
                + "    \"light_secondary_characters\": -6381922,\n"
                + "    \"dark_secondary_characters\": -6381922,\n"
                + "    \"accent_color\": -12627531,\n"
                + "    \"dark_accent_color\": -12627531,\n"
                + "    \"light_toolbar_background\": -15790321,\n"
                + "    \"dark_toolbar_background\": -15790321,\n"
                + "    \"light_spacebar_branding\": -8355712,\n"
                + "    \"dark_spacebar_branding\": -8355712\n"
                + "  },\n"
                + "  \"text_styles\": {\n"
                + "    \"Base Key Text\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"main_text\"}},\n"
                + "    \"123 Text\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"main_text\"}},\n"
                + "    \"Secondary Characters\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"light_secondary_characters\"}},\n"
                + "    \"Middle Candidate\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"main_text\"}},\n"
                + "    \"Secondary Candidates\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"light_secondary_characters\"}},\n"
                + "    \"Popup Text\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"main_text\"}},\n"
                + "    \"Spacebar Text\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"light_spacebar_branding\"}}\n"
                + "  },\n"
                + "  \"primary_layout\": {\n"
                + "    \"keyboard_keys\": {\n"
                + "      \"base\": {\"padding\": {\"unpressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}, \"pressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}}, \"seamless\": false, \"top_text_style\": {\"top_content_alignment\": \"RIGHT\"}},\n"
                + "      \"function\": {\"padding\": {\"unpressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}, \"pressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}}},\n"
                + "      \"numbers\": {\"padding\": {\"unpressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}, \"pressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}}},\n"
                + "      \"spacebar\": {\"padding\": {\"unpressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}, \"pressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}}, \"should_brand\": true}\n"
                + "    }\n"
                + "  }\n"
                + "}";
    }

    private static String readTextFile(File file) {
        if (file == null || !file.isFile() || file.length() == 0 || file.length() > MAX_STYLE_BYTES) {
            return null;
        }
        try (FileInputStream in = new FileInputStream(file);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to read " + file.getName(), t);
            return null;
        }
    }

    private static boolean writeTextFileAtomic(File target, String content) {
        if (target == null || content == null) return false;
        File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
            out.flush();
        } catch (Throwable t) {
            Log.e(TAG, "Failed to write " + target.getName(), t);
            tmp.delete();
            return false;
        }
        if (target.exists() && !target.delete()) {
            Log.w(TAG, "Could not replace " + target.getName());
        }
        if (!tmp.renameTo(target)) {
            tmp.delete();
            return false;
        }
        return true;
    }

    private static Application getCurrentApplication() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method m = at.getMethod("currentApplication");
            return (Application) m.invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }
}
