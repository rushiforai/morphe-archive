package app.template.extension.runna;

import android.content.Context;
import android.content.pm.PackageInfo;
import app.template.extension.shared.settings.MorpheSettings;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.json.JSONObject;

/**
 * Runtime theme colours for Runna.
 *
 * <p>The palette lives as literal hex strings compiled into the Hermes bytecode's
 * string table — there is no JS-level colour table to redirect, so the table is
 * applied by materialising a rewritten copy of the bundle in the cache dir and
 * handing its path to the stock file loader. The patched
 * {@code JSBundleLoader$Companion} wrappers call {@link #materialiseAsset} /
 * {@link #materialiseFile} at every bundle load; both fail open (null → stock
 * loader) on any problem, exactly like the other runtime hooks.</p>
 *
 * <p>The rewrite mirrors the patch-time Hermes helper byte for byte: same-length
 * ASCII replacements only, a token that occurs 0 or &gt;1 times is skipped rather
 * than guessed, and the SHA-1 trailer is recomputed for bundles with version &gt; 74.
 * The result is cached keyed by source identity + table content, so the 37 MB
 * rewrite runs once per colour change, not once per launch.</p>
 */
public final class RunnaThemeRuntime {
    /** Hermes bytecode magic (the first 8 bytes of every valid bundle). */
    private static final byte[] HERMES_MAGIC = {
        (byte) 0xC6, (byte) 0x1F, (byte) 0xBC, (byte) 0x03,
        (byte) 0xC1, (byte) 0x03, (byte) 0x19, (byte) 0x1F,
    };

    /** Colour slots: settings key, stock literal in the bundle, user-facing label. */
    static final String[] SLOT_KEYS = {"accent", "bg", "card", "text", "muted"};
    static final String[] SLOT_STOCK = {"#35CCB6", "#181B21", "#252B34", "#E2E8F0", "#64748B"};
    static final String[] SLOT_LABELS = {
        "Accent", "Background", "Cards", "Text", "Secondary text",
    };

    /** Presets offered by the settings screen (name → slot → hex). */
    private static final Map<String, Map<String, String>> PRESETS = buildPresets();

    private static volatile Context appContext;

    private RunnaThemeRuntime() {
    }

    /** Called from {@link RunnaHooks#onApplicationCreate} — captures the app context. */
    public static void onApplicationCreate(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
    }

    /** Preset names in display order. */
    public static String[] presetNames() {
        return PRESETS.keySet().toArray(new String[0]);
    }

    /** A preset's slot values (accent, background, cards, text, secondary), or null. */
    public static String[] presetValues(String name) {
        Map<String, String> preset = PRESETS.get(name);
        if (preset == null) return null;
        String[] values = new String[SLOT_KEYS.length];
        for (int i = 0; i < SLOT_KEYS.length; i++) {
            String value = preset.get(SLOT_KEYS[i]);
            if (value == null) return null;
            values[i] = value;
        }
        return values;
    }

    /** The settings-store JSON a preset produces (already normalised hex values). */
    public static String presetTable(String name) {
        Map<String, String> preset = PRESETS.get(name);
        if (preset == null) return "";
        try {
            JSONObject object = new JSONObject();
            for (int i = 0; i < SLOT_KEYS.length; i++) {
                String value = preset.get(SLOT_KEYS[i]);
                if (value != null) object.put(SLOT_KEYS[i], value);
            }
            return object.toString();
        } catch (Throwable failure) {
            log("preset encode failed: " + failure);
            return "";
        }
    }

    /** True when every slot in the table is either unset or equals the stock colour. */
    public static boolean isStockTable(String table) {
        return parseTable(table).isEmpty();
    }

    /** Current slot values for the UI: stock value when the table leaves a slot unset. */
    public static String[] currentValues(String table) {
        Map<String, String> chosen = parseTable(table);
        String[] values = new String[SLOT_KEYS.length];
        for (int i = 0; i < SLOT_KEYS.length; i++) {
            String value = chosen.get(SLOT_KEYS[i]);
            values[i] = value != null ? value : SLOT_STOCK[i];
        }
        return values;
    }

    /** Path of a themed bundle copy for the given asset, or null for stock loading. */
    public static String materialiseAsset(Context context, String assetUrl) {
        try {
            if (context == null) return null;
            String raw = assetUrl;
            if (raw != null && raw.startsWith("assets://")) {
                raw = raw.substring("assets://".length());
            }
            if (raw == null || raw.isEmpty()) return null;
            final String name = raw;
            return materialise(context, "asset:" + name + ":" + apkLastUpdateTime(context),
                    () -> context.getAssets().open(name));
        } catch (Throwable failure) {
            log("asset rewrite failed: " + failure);
            return null;
        }
    }

    /** Path of a themed bundle copy for the given file, or null for stock loading. */
    public static String materialiseFile(String path) {
        try {
            Context context = appContext;
            if (context == null || path == null || path.isEmpty()) return null;
            File source = new File(path);
            // Never rewrite our own output (defensive against loader recursion).
            if (isInside(context.getCacheDir(), source)) return null;
            if (!source.isFile()) return null;
            long stamp = source.lastModified();
            return materialise(context, "file:" + path + ":" + source.length() + ":" + stamp,
                    () -> new FileInputStream(source));
        } catch (Throwable failure) {
            log("file rewrite failed: " + failure);
            return null;
        }
    }

    // ------------------------------------------------------------------ core

    private static String materialise(Context context, String sourceKey, StreamOpener opener) {
        String table = MorpheSettings.effectiveString(RunnaSettings.THEME_COLORS, "");
        Map<String, String> chosen = parseTable(table);
        if (chosen.isEmpty()) return null;
        List<String[]> pairs = new ArrayList<>();
        for (int i = 0; i < SLOT_KEYS.length; i++) {
            String value = chosen.get(SLOT_KEYS[i]);
            if (value != null) pairs.add(new String[] { SLOT_STOCK[i], value });
        }
        if (pairs.isEmpty()) return null;

        File cacheDir = new File(context.getCacheDir(), "morphe_theme");
        // React Native resolves APK assets relative to the JS bundle's folder once
        // the bundle is a file: a bundle in cache/morphe_theme makes the app look
        // for raw/<asset> inside that same directory. Without the mirror below the
        // Lottie loading animation (and every other res/raw asset) fails to open
        // and takes the process down with it, so the app's raw resources are
        // mirrored next to the themed copy.
        mirrorRawResources(context, cacheDir);
        File target = new File(cacheDir, md5Hex(sourceKey + "\n" + table) + ".bundle");
        if (target.isFile() && target.length() > 0) {
            return target.getAbsolutePath();
        }

        byte[] bytes;
        try (InputStream in = opener.open()) {
            bytes = readAll(in);
        } catch (Throwable failure) {
            log("bundle read failed: " + failure);
            return null;
        }
        if (bytes.length < 32 || !hasMagic(bytes)) return null;
        int version = littleInt(bytes, 8);

        int replaced = 0;
        for (String[] pair : pairs) {
            byte[] from = ascii(pair[0]);
            byte[] to = ascii(pair[1]);
            int index = indexOf(bytes, from, 0);
            if (index < 0) continue; // token absent from this bundle — skip it
            if (indexOf(bytes, from, index + 1) >= 0) continue; // ambiguous — refuse to guess
            System.arraycopy(to, 0, bytes, index, to.length);
            replaced++;
        }
        if (replaced == 0) return null;

        if (version > 74) {
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-1");
                digest.update(bytes, 0, bytes.length - 20);
                System.arraycopy(digest.digest(), 0, bytes, bytes.length - 20, 20);
            } catch (Throwable failure) {
                log("footer recompute failed: " + failure);
                return null;
            }
        }

        try {
            cacheDir.mkdirs();
            File temp = new File(cacheDir, target.getName() + ".tmp");
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(temp)) {
                out.write(bytes);
            }
            if (target.exists() && !target.delete()) {
                temp.delete();
                return null;
            }
            if (!temp.renameTo(target)) {
                temp.delete();
                return null;
            }
        } catch (Throwable failure) {
            log("cache write failed: " + failure);
            return null;
        }
        log("themed bundle ready (" + replaced + " colour(s))");
        return target.getAbsolutePath();
    }

    /**
     * Mirrors the app's {@code res/raw} entries into the theme cache directory,
     * so the relocated JS bundle does not break relative asset resolution.
     *
     * <p>The whole tree is a couple of megabytes, so it is extracted once (a
     * marker file keyed by the install timestamp decides when to redo it) and
     * shared by every themed bundle copy. Failures are non-fatal: the worst case
     * is the stock behaviour of a missing asset.</p>
     */
    private static void mirrorRawResources(Context context, File cacheDir) {
        try {
            long stamp = apkLastUpdateTime(context);
            File marker = new File(cacheDir, ".raw-mirror-" + stamp);
            if (marker.isFile()) return;

            File mirror = new File(cacheDir, "raw");
            if (!mirror.isDirectory() && !mirror.mkdirs()) return;

            String apk = context.getApplicationInfo().sourceDir;
            if (apk == null) return;
            int copied = 0;
            try (ZipFile zip = new ZipFile(apk)) {
                java.util.Enumeration<? extends ZipEntry> entries = zip.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    if (entry.isDirectory()) continue;
                    String path = entry.getName();
                    String prefix = "res/raw/";
                    if (!path.startsWith(prefix)) continue;
                    String name = path.substring(prefix.length());
                    File target = new File(mirror, name);
                    if (target.isFile() && target.length() == entry.getSize()) continue;
                    copyEntry(zip, entry, target);
                    copied++;
                }
            }
            marker.createNewFile();
            log("raw mirror ready (" + copied + " entr(y|ies) refreshed)");
        } catch (Throwable failure) {
            log("raw mirror failed: " + failure);
        }
    }

    private static void copyEntry(ZipFile zip, ZipEntry entry, File target) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory()) parent.mkdirs();
        File temp = new File(parent, target.getName() + ".tmp");
        try (InputStream in = zip.getInputStream(entry);
             java.io.FileOutputStream out = new java.io.FileOutputStream(temp)) {
            byte[] buffer = new byte[1 << 16];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
        }
        if (target.exists() && !target.delete()) {
            temp.delete();
            return;
        }
        if (!temp.renameTo(target)) {
            temp.delete();
        }
    }

    /** Reads the stream into an exact-size array (chunk list, one final copy). */
    private static byte[] readAll(InputStream in) throws IOException {
        List<byte[]> chunks = new ArrayList<>();
        int total = 0;
        byte[] buffer = new byte[1 << 16];
        int read;
        while ((read = in.read(buffer)) > 0) {
            byte[] chunk = new byte[read];
            System.arraycopy(buffer, 0, chunk, 0, read);
            chunks.add(chunk);
            total += read;
        }
        byte[] result = new byte[total];
        int offset = 0;
        for (byte[] chunk : chunks) {
            System.arraycopy(chunk, 0, result, offset, chunk.length);
            offset += chunk.length;
        }
        return result;
    }

    // ----------------------------------------------------------------- table

    /** Parses the settings-store JSON into (stock, chosen) pairs; invalid values drop. */
    static Map<String, String> parseTable(String table) {
        Map<String, String> pairs = new LinkedHashMap<>();
        if (table == null || table.isEmpty()) return pairs;
        try {
            JSONObject object = new JSONObject(table);
            for (int i = 0; i < SLOT_KEYS.length; i++) {
                String normalised = normaliseHex(object.optString(SLOT_KEYS[i], ""));
                if (normalised == null) continue;
                if (normalised.equalsIgnoreCase(SLOT_STOCK[i])) continue;
                pairs.put(SLOT_KEYS[i], normalised);
            }
        } catch (Throwable failure) {
            log("table parse failed: " + failure);
        }
        return pairs;
    }

    /** Normalises user input to the 7-char "#RRGGBB" form (same length as stock). */
    static String normaliseHex(String value) {
        if (value == null) return null;
        String hex = value.trim();
        if (hex.startsWith("#")) hex = hex.substring(1);
        if (hex.length() != 6) return null;
        for (int i = 0; i < hex.length(); i++) {
            char c = hex.charAt(i);
            boolean digit = c >= '0' && c <= '9';
            boolean lower = c >= 'a' && c <= 'f';
            boolean upper = c >= 'A' && c <= 'F';
            if (!digit && !lower && !upper) return null;
        }
        return "#" + hex.toUpperCase();
    }

    // -------------------------------------------------------------- plumbing

    private static boolean hasMagic(byte[] bytes) {
        for (int i = 0; i < HERMES_MAGIC.length; i++) {
            if (bytes[i] != HERMES_MAGIC[i]) return false;
        }
        return true;
    }

    private static int littleInt(byte[] bytes, int offset) {
        int value = 0;
        for (int i = 0; i < 4; i++) {
            value |= (bytes[offset + i] & 0xFF) << (i * 8);
        }
        return value;
    }

    private static int indexOf(byte[] haystack, byte[] needle, int start) {
        if (needle.length == 0 || needle.length > haystack.length) return -1;
        int last = haystack.length - needle.length;
        outer:
        for (int offset = start; offset <= last; offset++) {
            for (int i = 0; i < needle.length; i++) {
                if (haystack[offset + i] != needle[i]) continue outer;
            }
            return offset;
        }
        return -1;
    }

    private static byte[] ascii(String value) {
        byte[] bytes = new byte[value.length()];
        for (int i = 0; i < value.length(); i++) {
            bytes[i] = (byte) value.charAt(i);
        }
        return bytes;
    }

    private static String md5Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] bytes = digest.digest(value.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                hex.append("0123456789abcdef".charAt((b >> 4) & 0xF));
                hex.append("0123456789abcdef".charAt(b & 0xF));
            }
            return hex.toString();
        } catch (Throwable failure) {
            return Integer.toHexString(value.hashCode());
        }
    }

    private static long apkLastUpdateTime(Context context) {
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return info.lastUpdateTime;
        } catch (Throwable failure) {
            return 0L;
        }
    }

    private static boolean isInside(File dir, File file) {
        try {
            return file.getCanonicalPath().startsWith(dir.getCanonicalPath() + File.separator);
        } catch (IOException ignored) {
            return false;
        }
    }

    /** Log.w: the phone suppresses INFO-level output globally (persist.log.tag=W). */
    private static void log(String message) {
        android.util.Log.w("MorpheRunna", "theme: " + message);
    }

    private interface StreamOpener {
        InputStream open() throws IOException;
    }

    private static Map<String, Map<String, String>> buildPresets() {
        Map<String, Map<String, String>> presets = new LinkedHashMap<>();
        presets.put("Runna (stock)", Collections.emptyMap());
        presets.put("AMOLED", preset("#00E5A0", "#000000", "#14171C", "#F5F7FA", "#8A94A6"));
        presets.put("Nord", preset("#88C0D0", "#2E3440", "#3B4252", "#ECEFF4", "#81A1C1"));
        presets.put("Rose", preset("#FF5C8A", "#1E1A21", "#2C2630", "#F3E9EE", "#9A8794"));
        presets.put("Neon", preset("#00FF9C", "#0A0A12", "#171725", "#FFFFFF", "#9CA3FF"));
        presets.put("Ocean", preset("#3AA8FF", "#0D1B2A", "#1B263B", "#E0F2FE", "#7391B4"));
        return presets;
    }

    private static Map<String, String> preset(String accent, String bg, String card, String text, String muted) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("accent", accent);
        values.put("bg", bg);
        values.put("card", card);
        values.put("text", text);
        values.put("muted", muted);
        return values;
    }
}
