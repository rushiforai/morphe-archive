package app.template.extension.mydialog;

import android.content.Context;
import app.template.extension.shared.settings.MorpheSettings;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
 * <p>String-table rewrite note: Hermes stores many entries back-to-back and
 * reuses shared prefix/suffix bytes between neighbouring strings. The applier
 * parses the small string table and only writes byte positions where every
 * covering entry agrees after transformation; a token whose bytes collide with
 * an unrelated entry is skipped rather than corrupting that string.
 *
 * <p>Scope note: bare `white` style values (used for text on accent as well as
 * some surfaces) stay untouched; hex surface tints and text tokens are swapped.
 */
public final class MyDialogThemeRuntime {

    /** Presets selectable in Morphe settings → Appearance. */
    private static final Map<String, Map<String, String>> PRESETS = buildPresets();

    private MyDialogThemeRuntime() {
    }

    private static Map<String, Map<String, String>> buildPresets() {
        Map<String, Map<String, String>> presets = new LinkedHashMap<>();

        // Dark: the app's light surface tints and dark text tokens, 1:1.
        // Each stored string in a Hermes string table may share suffix/prefix bytes
        // with a neighbouring entry; apply() pins those shared bytes and skips a
        // token instead of corrupting an unrelated string.
        Map<String, String> dark = new LinkedHashMap<>();
        map(dark, "#EFF3FF", "#12121F"); // home / page background
        map(dark, "#FFFFFF", "#222228"); // white cards, sheets, borders
        map(dark, "#fff", "#222"); // short white: cards, bottom bar, sheets
        map(dark, "#F4F4F8", "#161618"); // app background
        map(dark, "#F1F1F5", "#1E1E25"); // unfilled / grey card
        map(dark, "#F2F2F2", "#1E1E22");
        map(dark, "#F4F4F4", "#1E1E24");
        map(dark, "#F8F8F8", "#202028"); // light card
        map(dark, "#F3F3F3", "#242423");
        map(dark, "#F7EFF5", "#202025");
        map(dark, "#F0F0F0", "#242420");
        map(dark, "#F6F7F8", "#202028"); // active row
        map(dark, "#D8D8D8", "#333338"); // dividers
        // text
        map(dark, "#000", "#FFF"); // short black text token
        map(dark, "#000000", "#FFFFF0");
        map(dark, "#333333", "#E8E8EE");
        map(dark, "#333", "#E8E"); // prefix alias of #333333
        map(dark, "#4A4A4A", "#CFCFDA"); // keeps shared trailing A byte
        map(dark, "#2C2C2C", "#E4E4EC");
        map(dark, "#5F5F5F", "#B9B9CF");
        map(dark, "#727272", "#B9B9C2");
        map(dark, "#757575", "#B9B975"); // liteGray2 / grey500 labels; keeps shared suffix
        map(dark, "#797979", "#C4C479"); // textColor1
        presets.put("Dark", Collections.unmodifiableMap(dark));

        // AMOLED: pure-black surfaces, preserving the same shared-string boundary
        // characters as Dark so the token is not skipped by the conflict guard.
        Map<String, String> amoled = new LinkedHashMap<>(dark);
        amoled.put("#EFF3FF", "#00000F");
        amoled.put("#FFFFFF", "#000008");
        amoled.put("#fff", "#000");
        amoled.put("#F4F4F8", "#000008");
        amoled.put("#F1F1F5", "#000005");
        amoled.put("#F2F2F2", "#000002");
        amoled.put("#F4F4F4", "#000004");
        amoled.put("#F8F8F8", "#000008");
        amoled.put("#F3F3F3", "#000003");
        amoled.put("#F7EFF5", "#000005");
        amoled.put("#F0F0F0", "#000000");
        amoled.put("#F6F7F8", "#000008");
        amoled.put("#D8D8D8", "#111118");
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
        if (isHermes(data)) {
            return applyHermes(data, swaps);
        }
        return applyRawFallback(data, swaps);
    }

    private static boolean isHermes(byte[] data) {
        if (data == null || data.length < 12) return false;
        byte[] magic = { (byte) 0xC6, 0x1F, (byte) 0xBC, 0x03, (byte) 0xC1, 0x03, 0x19, 0x1F };
        for (int i = 0; i < magic.length; i++) {
            if (data[i] != magic[i]) return false;
        }
        return true;
    }

    /**
     * Hermes string-table aware replacement. Entries in the storage blob share
     * prefix/suffix bytes, so a blind byte replace corrupts neighbouring strings.
     * We parse the small string table, transform each entry, and only apply byte
     * positions where every covering entry agrees; a token whose changed bytes
     * overlap an unrelated entry differently is skipped (fail-open, never corrupt).
     */
    private static int applyHermes(byte[] data, Map<String, String> swaps) {
        try {
            final int version = le32(data, 8);
            if (version < 96 || version > 98) return 0; // only verified layouts
            final int fileLength = le32(data, 32);
            if (fileLength < 0 || fileLength > data.length) return 0;
            final int functionCount = le32(data, 40);
            final int stringKindCount = le32(data, 44);
            final int identifierCount = le32(data, 48);
            final int stringCount = le32(data, 52);
            final int overflowStringCount = le32(data, 56);
            final int stringStorageSize = le32(data, 60);
            if (functionCount < 0 || stringKindCount < 0 || identifierCount < 0
                    || stringCount <= 0 || overflowStringCount < 0 || stringStorageSize <= 0) {
                return 0;
            }
            int pos = 128; // 109/113-byte packed header, 32-byte aligned
            pos += functionCount * (version >= 98 ? 12 : 16);
            pos = align4(pos);
            pos += stringKindCount * 4;
            pos = align4(pos);
            pos += identifierCount * 4;
            pos = align4(pos);
            final int smallTable = pos;
            pos += stringCount * 4;
            pos = align4(pos);
            final int overflowTable = pos;
            pos += overflowStringCount * 8;
            pos = align4(pos);
            final int storageOffset = pos;
            if (storageOffset + stringStorageSize > data.length) return 0;
            if (smallTable + stringCount * 4 > data.length) return 0;

            // Keys sorted longest-first so #000000 wins over #000 at the same offset.
            List<String> fromList = new ArrayList<>(swaps.keySet());
            Collections.sort(fromList, (a, b) -> Integer.compare(b.length(), a.length()));
            final byte[][] keyFrom = new byte[fromList.size()][];
            final byte[][] keyTo = new byte[fromList.size()][];
            for (int i = 0; i < fromList.size(); i++) {
                String from = fromList.get(i);
                String to = swaps.get(from);
                if (from == null || to == null || from.isEmpty() || from.length() != to.length()) return 0;
                keyFrom[i] = from.getBytes(StandardCharsets.ISO_8859_1);
                keyTo[i] = to.getBytes(StandardCharsets.ISO_8859_1);
            }
            final boolean[] active = new boolean[keyFrom.length];
            java.util.Arrays.fill(active, true);
            final int[] entryOffset = new int[stringCount];
            final int[] entryLength = new int[stringCount];
            final boolean[] entryAscii = new boolean[stringCount];
            for (int i = 0; i < stringCount; i++) {
                int word = le32(data, smallTable + i * 4);
                boolean utf16 = (word & 1) != 0;
                int off = (word >>> 1) & 0x7FFFFF;
                int len = (word >>> 24) & 0xFF;
                if (len == 0xFF) {
                    if (overflowTable + off * 8 + 8 > data.length) return 0;
                    final int overflowIndex = off;
                    off = le32(data, overflowTable + overflowIndex * 8);
                    len = le32(data, overflowTable + overflowIndex * 8 + 4);
                }
                int byteLen = utf16 ? len * 2 : len;
                if (off < 0 || byteLen < 0 || off + byteLen > stringStorageSize) return 0;
                entryOffset[i] = storageOffset + off;
                entryLength[i] = byteLen;
                entryAscii[i] = !utf16;
            }

            final byte[][] outCache = new byte[stringCount][];
            final int[][] keyCache = new int[stringCount][];
            final byte[] desired = new byte[stringStorageSize];
            final int[] owner = new int[stringStorageSize];
            int changedBytes = 0;
            while (true) {
                java.util.Arrays.fill(desired, (byte) -1);
                java.util.Arrays.fill(owner, -1);
                boolean conflict = false;
                // Pass 1: transform every ASCII entry containing a candidate token.
                for (int i = 0; i < stringCount; i++) {
                    outCache[i] = null;
                    keyCache[i] = null;
                    if (!entryAscii[i]) continue;
                    final int off = entryOffset[i];
                    final int len = entryLength[i];
                    boolean hasHash = false;
                    for (int j = 0; j < len; j++) {
                        if (data[off + j] == '#') { hasHash = true; break; }
                    }
                    if (!hasHash) continue;
                    byte[] raw = java.util.Arrays.copyOfRange(data, off, off + len);
                    byte[] out = new byte[len];
                    int[] prov = new int[len];
                    int p = 0;
                    while (p < len) {
                        int matched = -1;
                        for (int k = 0; k < keyFrom.length; k++) {
                            if (!active[k]) continue;
                            byte[] from = keyFrom[k];
                            if (!matchesAt(raw, p, from)) continue;
                            if (from.length == 4 && p + 4 < len && isHexByte(raw[p + 4])) continue;
                            matched = k;
                            break;
                        }
                        if (matched < 0) {
                            out[p] = raw[p];
                            prov[p] = -1;
                            p++;
                        } else {
                            byte[] to = keyTo[matched];
                            for (int q = 0; q < to.length; q++) {
                                out[p + q] = to[q];
                                prov[p + q] = matched;
                            }
                            p += to.length;
                        }
                    }
                    if (!java.util.Arrays.equals(raw, out)) {
                        outCache[i] = out;
                        keyCache[i] = prov;
                        for (int j = 0; j < len; j++) {
                            if (out[j] == raw[j]) continue;
                            int sp = off - storageOffset + j; // storage-relative position
                            byte val = out[j];
                            if (desired[sp] == -1) {
                                desired[sp] = val;
                                owner[sp] = prov[j];
                            } else if (desired[sp] != val) {
                                if (owner[sp] >= 0 && active[owner[sp]]) { active[owner[sp]] = false; conflict = true; }
                                if (prov[j] >= 0 && active[prov[j]]) { active[prov[j]] = false; conflict = true; }
                            }
                        }
                    }
                }
                if (conflict) continue;
                // Pass 2: verify no other entry covering a changed byte disagrees.
                for (int i = 0; i < stringCount && !conflict; i++) {
                    int off = entryOffset[i] - storageOffset; // storage-relative
                    int len = entryLength[i];
                    byte[] out = outCache[i];
                    int[] prov = keyCache[i];
                    for (int j = 0; j < len; j++) {
                        int sp = off + j;
                        if (sp < 0 || sp >= stringStorageSize || desired[sp] == -1) continue;
                        byte actual = out != null ? out[j] : data[storageOffset + sp];
                        if (actual != desired[sp]) {
                            int o = owner[sp];
                            if (o >= 0 && active[o]) { active[o] = false; conflict = true; }
                            if (prov != null && prov[j] >= 0 && active[prov[j]]) {
                                active[prov[j]] = false; conflict = true;
                            }
                            if (conflict) break;
                        }
                    }
                }
                if (!conflict) break;
            }
            for (int sp = 0; sp < stringStorageSize; sp++) {
                if (desired[sp] != -1) {
                    data[storageOffset + sp] = desired[sp];
                    changedBytes++;
                }
            }
            return changedBytes;
        } catch (Throwable ignored) {
            return 0; // fail open: caller falls back to stock bundle if nothing changed
        }
    }

    private static boolean matchesAt(byte[] raw, int pos, byte[] pattern) {
        if (pos + pattern.length > raw.length) return false;
        for (int i = 0; i < pattern.length; i++) {
            if (raw[pos + i] != pattern[i]) return false;
        }
        return true;
    }

    private static boolean isHexByte(byte b) {
        return (b >= '0' && b <= '9') || (b >= 'a' && b <= 'f') || (b >= 'A' && b <= 'F');
    }

    private static int le32(byte[] data, int offset) {
        if (offset < 0 || offset + 4 > data.length) throw new IllegalArgumentException("out of bounds");
        return (data[offset] & 0xFF) | ((data[offset + 1] & 0xFF) << 8)
                | ((data[offset + 2] & 0xFF) << 16) | ((data[offset + 3] & 0xFF) << 24);
    }

    private static int align4(int value) {
        return (value + 3) & ~3;
    }

    /** Raw fallback for small synthetic test buffers that are not Hermes bundles. */
    private static int applyRawFallback(byte[] data, Map<String, String> swaps) {
        String text = new String(data, StandardCharsets.ISO_8859_1);
        int changed = 0;
        for (Map.Entry<String, String> entry : swaps.entrySet()) {
            final String from = entry.getKey();
            final String to = entry.getValue();
            int index = text.indexOf(from);
            while (index >= 0) {
                final int end = index + from.length();
                final boolean longerColour = from.length() == 4
                        && end < text.length() && isHexDigit(text.charAt(end));
                if (!longerColour) {
                    changed++;
                    text = text.substring(0, index) + to + text.substring(end);
                    index = text.indexOf(from, index + to.length());
                } else {
                    index = text.indexOf(from, end);
                }
            }
        }
        byte[] out = text.getBytes(StandardCharsets.ISO_8859_1);
        System.arraycopy(out, 0, data, 0, Math.min(out.length, data.length));
        return changed;
    }

    private static boolean isHexDigit(char c) {
        return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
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
        // Bump the suffix whenever the preset map/rewriter changes: the
        // materialised copy otherwise survives app updates and hides the new map.
        final File target = new File(cacheDir, cacheKey(sourceKey, presetName) + ".v3.bundle");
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
            MorpheSettings.setString(MyDialogSettings.THEME, name);
        } catch (Throwable ignored) {
        }
    }

    /**
     * The active preset — the single source is Morphe settings → Appearance.
     * Any value outside the preset set resolves to Light (the identity: the
     * stock bundle runs untouched). Changes take effect at the next app start.
     */
    public static String currentPreset() {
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
