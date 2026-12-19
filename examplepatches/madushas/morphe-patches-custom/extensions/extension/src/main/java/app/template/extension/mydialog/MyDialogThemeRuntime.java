package app.template.extension.mydialog;

import android.content.Context;
import app.template.extension.shared.settings.MorpheSettings;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Runtime theme colours for MyDialog — the Runna RuntimeThemePatch pattern
 * applied to this app.
 *
 * <p>The app's palette lives as literal hex strings in the compiled Hermes
 * bundle (one entry per value in the string table, referenced by id), so a
 * preset is a same-length value swap: light surface tints become dark ones and
 * dark text becomes light text. The brand purple and the status colours
 * (available/failed/pending) are deliberately untouched — they read on both
 * backgrounds.
 *
 * <p>Swaps are applied to a cache COPY of the bundle, written by
 * {@link #materialise(File, String, String)} from the patched bundle loaders:
 * the stock loader runs untouched whenever the copy cannot be produced
 * (fail-open), so a broken theme can never break the app.
 *
 * <p>Scope note: the page background (`#FFFFFF` and a few other values that are
 * also used for text on accent and borders) is NOT swapped — swapping them
 * wholesale would break text on the brand-purple surfaces. Everything app-
 * specific is covered; remaining white surfaces are tracked as a follow-up.
 */
public final class MyDialogThemeRuntime {

    /** Presets selectable in Morphe settings → Appearance. */
    private static final Map<String, Map<String, String>> PRESETS = buildPresets();

    private MyDialogThemeRuntime() {
    }

    private static Map<String, Map<String, String>> buildPresets() {
        Map<String, Map<String, String>> presets = new LinkedHashMap<>();

        // Dark: the app's light surface tints and dark text tokens, 1:1.
        Map<String, String> dark = new LinkedHashMap<>();
        map(dark, "#F4F4F8", "#16161A"); // app background
        map(dark, "#F1F1F5", "#1E1E24"); // unfilled / grey card
        map(dark, "#F2F2F2", "#1E1E24");
        map(dark, "#F8F8F8", "#202027"); // light card
        map(dark, "#EEEEEE", "#24242C");
        map(dark, "#F0F0F0", "#24242C");
        map(dark, "#F6F7F8", "#202027"); // active row
        map(dark, "#F1F1F1", "#24242C");
        map(dark, "#EBEBEB", "#2A2A33"); // borders on light surfaces
        map(dark, "#D8D8D8", "#33333D"); // dividers
        // text
        map(dark, "#111111", "#F2F2F5");
        map(dark, "#212121", "#EDEDF2");
        map(dark, "#272727", "#E4E4EA");
        map(dark, "#2C2C2C", "#E4E4EA");
        map(dark, "#333333", "#E8E8EE");
        map(dark, "#4A4A4A", "#CFCFD8");
        map(dark, "#666666", "#B9B9C4");
        map(dark, "#727272", "#B9B9C4");
        map(dark, "#757575", "#B9B9C4");
        presets.put("Dark", Collections.unmodifiableMap(dark));

        // AMOLED: pure-black surfaces.
        Map<String, String> amoled = new LinkedHashMap<>(dark);
        amoled.put("#F4F4F8", "#000000");
        amoled.put("#F1F1F5", "#050507");
        amoled.put("#F2F2F2", "#050507");
        amoled.put("#F8F8F8", "#08080B");
        amoled.put("#EEEEEE", "#0A0A0E");
        amoled.put("#F0F0F0", "#0A0A0E");
        amoled.put("#F6F7F8", "#08080B");
        amoled.put("#F1F1F1", "#0A0A0E");
        amoled.put("#EBEBEB", "#15151A");
        amoled.put("#D8D8D8", "#15151A");
        presets.put("AMOLED", Collections.unmodifiableMap(amoled));

        // Light: identity.
        presets.put("Light", Collections.<String, String>emptyMap());
        return Collections.unmodifiableMap(presets);
    }

    private static void map(Map<String, String> into, String from, String to) {
        if (from.length() != to.length()) {
            throw new IllegalStateException("theme swap length mismatch: " + from + " -> " + to);
        }
        into.put(from, to);
    }

    public static Set<String> presetNames() {
        return PRESETS.keySet();
    }

    /** The preset's swaps, or an empty map for Light/unknown (identity). */
    public static Map<String, String> preset(String name) {
        Map<String, String> preset = PRESETS.get(name);
        return preset == null ? Collections.<String, String>emptyMap() : preset;
    }

    /**
     * Applies the preset to a bundle byte array in place; returns how many
     * targets were present. Non-destructive for absent targets, and an empty
     * swap set is a no-op.
     */
    public static int apply(byte[] data, Map<String, String> swaps) {
        if (swaps == null || swaps.isEmpty()) return 0;
        String text = new String(data, StandardCharsets.ISO_8859_1);
        int changed = 0;
        for (Map.Entry<String, String> entry : swaps.entrySet()) {
            String from = entry.getKey();
            int index = text.indexOf(from);
            while (index >= 0) {
                changed++;
                index = text.indexOf(from, index + from.length());
            }
            text = text.replace(from, entry.getValue());
        }
        byte[] out = text.getBytes(StandardCharsets.ISO_8859_1);
        System.arraycopy(out, 0, data, 0, Math.min(out.length, data.length));
        return changed;
    }

    /** Called from the app-create hook: captures the app context for file loads. */
    public static void onApplicationCreate(final Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
    }

    /** Path of a themed bundle copy for an APK asset, or null for stock loading. */
    public static String materialiseAsset(final Context context, final String assetUrl) {
        try {
            if (context == null) return null;
            String raw = assetUrl;
            if (raw != null && raw.startsWith("assets://")) {
                raw = raw.substring("assets://".length());
            }
            if (raw == null || raw.isEmpty()) return null;
            final String name = raw;
            final String key = "asset:" + name + ":" + apkLastUpdateTime(context);
            return materialise(context, key, new StreamOpener() {
                @Override
                public java.io.InputStream open() throws Exception {
                    return context.getAssets().open(name);
                }
            });
        } catch (Throwable failure) {
            return null; // fail open
        }
    }

    /** Path of a themed bundle copy for an on-disk file, or null for stock loading. */
    public static String materialiseFile(final String path) {
        try {
            final Context context = appContext;
            if (context == null || path == null || path.isEmpty()) return null;
            final File source = new File(path);
            if (isInsideThemeDir(context, source)) return null; // never rewrite our own output
            if (!source.isFile()) return null;
            final String key = "file:" + path + ":" + source.length() + ":"
                    + source.lastModified();
            return materialise(context, key, new StreamOpener() {
                @Override
                public java.io.InputStream open() throws Exception {
                    return new FileInputStream(source);
                }
            });
        } catch (Throwable failure) {
            return null; // fail open
        }
    }

    private interface StreamOpener {
        java.io.InputStream open() throws Exception;
    }

    private static volatile Context appContext;

    private static String materialise(final Context context, final String sourceKey,
            final StreamOpener opener) {
        final String presetName = currentPreset();
        final Map<String, String> swaps = preset(presetName);
        if (swaps.isEmpty()) return null;

        final File cacheDir = new File(context.getCacheDir(), THEME_CACHE_DIR);
        // React Native resolves APK raw assets relative to the JS bundle's folder
        // once the bundle is a file: without the mirror below every res/raw asset
        // fails to open (Runna lost its Lottie loading animation that way).
        mirrorRawResources(context, cacheDir);
        final File target = new File(cacheDir, cacheKey(sourceKey, presetName) + ".bundle");
        if (target.isFile() && target.length() > 0) {
            return target.getAbsolutePath();
        }

        byte[] bytes;
        try {
            java.io.InputStream in = opener.open();
            bytes = readAll(in);
            in.close();
        } catch (Throwable failure) {
            return null;
        }
        if (bytes.length < 32 || !hasMagic(bytes)) return null;
        apply(bytes, swaps);

        try {
            if (littleInt(bytes, 8) > 74) {
                byte[] content = new byte[bytes.length - 20];
                System.arraycopy(bytes, 0, content, 0, content.length);
                byte[] digest = MessageDigest.getInstance("SHA-1").digest(content);
                byte[] whole = new byte[content.length + 20];
                System.arraycopy(content, 0, whole, 0, content.length);
                System.arraycopy(digest, 0, whole, content.length, 20);
                bytes = whole;
            }
        } catch (Throwable failure) {
            return null;
        }

        try {
            File temporary = new File(target.getAbsolutePath() + ".tmp");
            FileOutputStream out = new FileOutputStream(temporary);
            out.write(bytes);
            out.close();
            if (!temporary.renameTo(target)) {
                temporary.delete();
                return null;
            }
            return target.getAbsolutePath();
        } catch (Throwable failure) {
            return null;
        }
    }

    /** Persists the chosen preset from the Appearance picker. */
    public static void setPreset(final String presetName) {
        final String name = (presetName != null && PRESETS.containsKey(presetName))
                ? presetName : "Light";
        try {
            final Context context = appContext;
            if (context != null) {
                MorpheSettings.setString(MyDialogSettings.THEME, name);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * The active preset — the single source is Morphe settings → Appearance.
     * Any value outside the preset set resolves to Light (the identity: the
     * stock bundle runs untouched). Changes take effect at the next app start.
     */
    public static String currentPreset() {
        final Context context = appContext;
        if (context == null) return "Light";
        try {
            final String chosen = app.template.extension.shared.settings.MorpheSettings
                    .effectiveString(app.template.extension.mydialog.MyDialogSettings.THEME, "Light");
            final String name = chosen == null ? "Light" : chosen.trim();
            if (!PRESETS.containsKey(name)) return "Light";
            return name;
        } catch (Throwable failure) {
            return "Light";
        }
    }

    private static final String THEME_CACHE_DIR = "morphe_theme";
    private static final byte[] HERMES_MAGIC = {
        (byte) 0xC6, (byte) 0x1F, (byte) 0xBC, (byte) 0x03,
        (byte) 0xC1, (byte) 0x03, (byte) 0x19, (byte) 0x1F,
    };

    private static boolean hasMagic(final byte[] data) {
        if (data.length < HERMES_MAGIC.length) return false;
        for (int i = 0; i < HERMES_MAGIC.length; i++) {
            if (data[i] != HERMES_MAGIC[i]) return false;
        }
        return true;
    }

    private static int littleInt(final byte[] data, final int offset) {
        return (data[offset] & 0xFF) | ((data[offset + 1] & 0xFF) << 8)
                | ((data[offset + 2] & 0xFF) << 16) | ((data[offset + 3] & 0xFF) << 24);
    }

    private static boolean isInsideThemeDir(final Context context, final File file) {
        final String path;
        try {
            path = file.getCanonicalPath();
        } catch (Throwable failure) {
            return true; // defensive: unknown paths are treated as ours
        }
        final File dir = new File(context.getCacheDir(), THEME_CACHE_DIR);
        try {
            return path.startsWith(dir.getCanonicalPath());
        } catch (Throwable failure) {
            return false;
        }
    }

    private static long apkLastUpdateTime(final Context context) {
        try {
            android.content.pm.PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return info.lastUpdateTime;
        } catch (Throwable failure) {
            return 0L;
        }
    }

    /** Mirrors the app's raw resources next to the themed bundle copy. */
    private static void mirrorRawResources(final Context context, final File cacheDir) {
        try {
            if (!cacheDir.exists()) cacheDir.mkdirs();
            final File rawDir = new File(cacheDir, "raw");
            if (!rawDir.exists()) rawDir.mkdirs();
            final android.content.res.Resources resources = context.getResources();
            final String packageName = context.getPackageName();
            final java.util.zip.ZipFile apk =
                    new java.util.zip.ZipFile(context.getPackageCodePath());
            try {
                java.util.Enumeration<? extends java.util.zip.ZipEntry> entries = apk.entries();
                while (entries.hasMoreElements()) {
                    java.util.zip.ZipEntry entry = entries.nextElement();
                    if (entry.isDirectory() || !entry.getName().startsWith("res/raw/")) continue;
                    final File out = new File(rawDir, entry.getName().substring("res/raw/".length()));
                    if (out.isFile() && out.length() > 0) continue;
                    java.io.InputStream in = apk.getInputStream(entry);
                    FileOutputStream target = new FileOutputStream(out);
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = in.read(buffer)) > 0) {
                        target.write(buffer, 0, read);
                    }
                    target.close();
                    in.close();
                }
            } finally {
                apk.close();
            }
        } catch (Throwable ignored) {
            // The mirror is best effort: its absence only costs resource lookups.
        }
    }

    /** The cache key for a source/preset pair; null for identity presets. */
    public static String cacheKey(String bundleName, String presetName) {
        if (preset(presetName).isEmpty()) return null;
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((bundleName + "\u0000" + presetName).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                sb.append(Character.forDigit((digest[i] >> 4) & 0xF, 16));
                sb.append(Character.forDigit(digest[i] & 0xF, 16));
            }
            return sb.toString();
        } catch (Throwable failure) {
            return Integer.toHexString((bundleName + presetName).hashCode());
        }
    }

    private static byte[] readAll(java.io.InputStream in) {
        try {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        } catch (Throwable failure) {
            return new byte[0];
        }
    }
}
