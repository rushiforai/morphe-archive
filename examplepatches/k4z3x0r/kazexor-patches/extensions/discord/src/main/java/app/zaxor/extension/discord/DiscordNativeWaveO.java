// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordNativeWaveO.java
// Java / Android API 26+ / Wave O Native Hooks & Bridge Services:
// Bluetooth A2DP Clarity, System/Custom Font, System/Custom Emoji, Material You & JSON Theme Color Remap,
// Message Highlight Gutter, Video PiP, EXIF Image Compressor, OGG/Opus Voice Converter,
// Hardware Volume-Key Push-to-Mute, Metered/Thermal/Battery Telemetry, ExitInfo Profiler & AES-256-GCM Vault.

package app.zaxor.extension.discord;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.PictureInPictureParams;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.media.AudioDeviceInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.ExifInterface;
import android.media.MediaCodec;
import android.media.MediaCodecList;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Debug;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.KeyEvent;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

@SuppressWarnings("unused")
public final class DiscordNativeWaveO {

    private static final String FILES_DIR = "zaxor-discord-files";
    private static final String FONT_FILE = "custom_font.ttf";
    private static final String FONT_NAME_FILE = "custom_font.name";
    private static final String EMOJI_FONT_FILE = "custom_emoji.ttf";
    private static final String EMOJI_NAME_FILE = "custom_emoji.name";
    private static final String EMOJI_CACHE_DIR = "zaxor-emoji-v1";
    private static final String MONET_TABLE_FILE = "zaxor-monet-table.txt";
    private static final String COMPRESS_DIR = "zaxor-compress";
    private static final String VOICE_DIR = "zaxor-voice";
    private static final long MAX_FONT_BYTES = 32L * 1024L * 1024L;
    private static final long MAX_EMOJI_FONT_BYTES = 64L * 1024L * 1024L;
    private static final int MAX_MONET_ENTRIES = 1024;
    private static final int EMOJI_RENDER_PX = 128;

    private static final Pattern DISCORD_FONT_FAMILY = Pattern.compile(
            "^\\s*(ggsans|gg sans|NotoSans|ABCGinto[A-Za-z]*|ggmono|SourceCodePro)([^,]*)");
    private static final Pattern MONO_FONT_FAMILY = Pattern.compile("^(ggmono|SourceCodePro)$");
    private static final Pattern JOB_ID_RE = Pattern.compile("^[A-Za-z0-9_-]{1,80}$");
    private static final String[] MONET_PALETTES = {"accent1", "accent2", "accent3", "neutral1", "neutral2"};
    private static final int[] MONET_SHADES = {0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000};

    private static final Object SKIP_SENTINEL = new Object();
    private static final ConcurrentHashMap<String, Object[]> FONT_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> EMOJI_URL_CACHE = new ConcurrentHashMap<>();
    private static final WeakHashMap<Object, Integer> ORIG_GUTTER_WIDTHS = new WeakHashMap<>();
    private static final ConcurrentHashMap<String, Boolean> EMOJI_UNSUPPORTED = new ConcurrentHashMap<>();

    private static final ThreadPoolExecutor MEDIA_EXECUTOR = new ThreadPoolExecutor(
            1, 1, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(32),
            r -> {
                Thread t = new Thread(r, "DiscordX0R-Media");
                t.setDaemon(true);
                return t;
            },
            new ThreadPoolExecutor.AbortPolicy());

    static {
        MEDIA_EXECUTOR.allowCoreThreadTimeOut(true);
    }

    private static final class ColorTable {
        final int[] keys;
        final int[] values;
        final String raw;

        ColorTable(int[] keys, int[] values, String raw) {
            this.keys = keys;
            this.values = values;
            this.raw = raw;
        }
    }

    private static final ColorTable EMPTY_COLORS = new ColorTable(new int[0], new int[0], "");

    private static volatile Context appContext;
    private static volatile Typeface importedFont;
    private static volatile Typeface importedEmojiFont;
    private static volatile File emojiCacheFolder;
    private static volatile ColorTable colorTable = EMPTY_COLORS;
    private static volatile boolean inVoiceCall = false;
    private static volatile boolean pipVideoActive = false;
    private static volatile boolean inPipMode = false;
    private static volatile long lastVolDownMs = 0L;
    private static volatile boolean voiceMutedByKey = false;

    private DiscordNativeWaveO() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        try {
            File dir = new File(appContext.getFilesDir(), FILES_DIR);
            File fontFile = new File(dir, FONT_FILE);
            if (fontFile.isFile()) {
                importedFont = loadValidTypeface(fontFile, MAX_FONT_BYTES);
            }
            File emojiFile = new File(dir, EMOJI_FONT_FILE);
            if (emojiFile.isFile()) {
                importedEmojiFont = loadValidTypeface(emojiFile, MAX_EMOJI_FONT_BYTES);
            }
            File cache = new File(appContext.getCacheDir(), EMOJI_CACHE_DIR);
            if (cache.isDirectory() || cache.mkdirs()) {
                emojiCacheFolder = cache;
            }
            File monetFile = new File(appContext.getFilesDir(), MONET_TABLE_FILE);
            if (monetFile.isFile() && monetFile.length() <= MAX_MONET_ENTRIES * 12L + 16L) {
                String raw = new String(Files.readAllBytes(monetFile.toPath()), StandardCharsets.UTF_8).trim();
                ColorTable parsed = parseColorTable(raw);
                if (parsed != null) colorTable = parsed;
            }
        } catch (Throwable ignored) {
        }
    }

    // ==================== 1. Bluetooth A2DP Call Clarity ====================

    private static boolean hasA2dpHeadphones(AudioManager manager) {
        if (manager == null) return false;
        try {
            AudioDeviceInfo[] outputs = manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            if (outputs == null) return false;
            for (AudioDeviceInfo dev : outputs) {
                if (dev == null) continue;
                int t = dev.getType();
                if (t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                        || (Build.VERSION.SDK_INT >= 31 && t == AudioDeviceInfo.TYPE_BLE_SPEAKER)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void guardBluetoothSetMode(AudioManager manager, int mode) {
        if (manager == null) return;
        try {
            if (mode == AudioManager.MODE_IN_COMMUNICATION
                    && DiscordSettings.isFeatureActive(DiscordPatchFeature.BLUETOOTH_A2DP_CLARITY)
                    && hasA2dpHeadphones(manager)) {
                if (manager.getMode() == AudioManager.MODE_IN_COMMUNICATION) {
                    manager.setMode(AudioManager.MODE_NORMAL);
                }
                DiscordLogger.recordHit("bt_a2dp_mode_kept");
                return;
            }
            manager.setMode(mode);
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    public static void guardBluetoothStartSco(AudioManager manager) {
        if (manager == null) return;
        try {
            if (DiscordSettings.isFeatureActive(DiscordPatchFeature.BLUETOOTH_A2DP_CLARITY)
                    && hasA2dpHeadphones(manager)) {
                if (manager.getMode() == AudioManager.MODE_IN_COMMUNICATION) {
                    manager.setMode(AudioManager.MODE_NORMAL);
                }
                DiscordLogger.recordHit("bt_a2dp_sco_blocked");
                return;
            }
            manager.startBluetoothSco();
        } catch (Throwable ignored) {
        }
    }

    public static boolean guardBluetoothSetCommDevice(AudioManager manager, AudioDeviceInfo device) {
        if (manager == null || device == null) return false;
        try {
            int type = device.getType();
            boolean isHandsfree = type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                    || (Build.VERSION.SDK_INT >= 31 && Api31Audio.isBleHeadsetType(type));
            if (isHandsfree
                    && DiscordSettings.isFeatureActive(DiscordPatchFeature.BLUETOOTH_A2DP_CLARITY)
                    && hasA2dpHeadphones(manager)) {
                if (manager.getMode() == AudioManager.MODE_IN_COMMUNICATION) {
                    manager.setMode(AudioManager.MODE_NORMAL);
                }
                DiscordLogger.recordHit("bt_a2dp_comm_blocked");
                return false;
            }
            if (Build.VERSION.SDK_INT >= 31) {
                return Api31Audio.setCommunicationDevice(manager, device);
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    // ==================== 2. System & Custom Font Override ====================

    public static boolean isCustomFontActive() {
        return Build.VERSION.SDK_INT >= 28 && (
                DiscordSettings.isFeatureActive(DiscordPatchFeature.CUSTOM_FONT_OVERRIDE)
                        || DiscordSettings.isFeatureActive(DiscordPatchFeature.DYSLEXIA_READING_MODE));
    }

    /**
     * Resolves system or imported typeface for Discord font families.
     * Bit 14 (0x4000) of weightAndItalic carries italic; lower bits carry weight (100..900).
     */
    public static Typeface resolveCustomTypeface(String family, int weightAndItalic) {
        if (Build.VERSION.SDK_INT < 28 || family == null || !isCustomFontActive()) return null;
        boolean italicArg = (weightAndItalic & 0x4000) != 0;
        int rawWeight = weightAndItalic & 0x3FFF;
        int styleSlot = ((rawWeight >= 700 ? 1 : 0) | (italicArg ? 2 : 0)) & 3;

        Object[] slots = FONT_CACHE.get(family);
        if (slots == null) {
            Object[] created = new Object[4];
            if (FONT_CACHE.size() < 256) {
                Object[] prev = FONT_CACHE.putIfAbsent(family, created);
                slots = prev != null ? prev : created;
            } else {
                slots = created;
            }
        }
        Object cached;
        synchronized (slots) {
            cached = slots[styleSlot];
        }
        if (cached != null) {
            return cached == SKIP_SENTINEL ? null : (Typeface) cached;
        }
        Typeface made = buildTypeface(family, rawWeight, italicArg);
        synchronized (slots) {
            slots[styleSlot] = made != null ? made : SKIP_SENTINEL;
        }
        if (made != null) DiscordLogger.recordHit("custom_font_resolved");
        return made;
    }

    private static Typeface buildTypeface(String family, int requestedWeight, boolean requestedItalic) {
        Matcher m = DISCORD_FONT_FAMILY.matcher(family);
        if (!m.lookingAt()) return null;
        String baseName = m.group(1);
        String suffix = m.group(2) != null ? m.group(2) : "";
        int weight = 400;
        if (suffix.contains("ExtraBold")) weight = 800;
        else if (suffix.contains("Black")) weight = 900;
        else if (suffix.contains("SemiBold") || suffix.contains("Semibold")) weight = 600;
        else if (suffix.contains("Bold")) weight = 700;
        else if (suffix.contains("Medium")) weight = 500;
        if (requestedWeight >= 100 && requestedWeight <= 1000 && requestedWeight > weight) {
            weight = requestedWeight;
        }
        boolean italic = requestedItalic || suffix.contains("Italic");
        boolean isMono = baseName != null && MONO_FONT_FAMILY.matcher(baseName).matches();
        Typeface base = isMono ? Typeface.MONOSPACE : (importedFont != null ? importedFont : Typeface.SANS_SERIF);
        if (Build.VERSION.SDK_INT < 28) return null;
        Typeface made = Api28Typeface.create(base, weight, italic);
        // Discord's font loader rejects Typeface.DEFAULT; shift weight by +1 when equal.
        if (made == Typeface.DEFAULT) {
            made = Api28Typeface.create(base, Math.min(1000, weight + 1), italic);
        }
        return made == Typeface.DEFAULT ? null : made;
    }

    private static boolean hasValidFontMagic(File file) {
        if (file == null || !file.isFile() || file.length() < 12L) return false;
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] head = new byte[4];
            if (fis.read(head) != 4) return false;
            int tag = ((head[0] & 0xFF) << 24) | ((head[1] & 0xFF) << 16)
                    | ((head[2] & 0xFF) << 8) | (head[3] & 0xFF);
            return tag == 0x00010000 || tag == 0x4F54544F || tag == 0x74746366 || tag == 0x74727565;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Typeface loadValidTypeface(File file, long maxBytes) {
        if (file == null || !file.isFile() || file.length() < 12L || file.length() > maxBytes) return null;
        if (!hasValidFontMagic(file)) return null;
        try {
            Typeface tf = Typeface.createFromFile(file);
            return (tf == null || tf == Typeface.DEFAULT) ? null : tf;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean hasColorEmojiTable(File file) {
        if (file == null || !file.isFile()) return false;
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long len = raf.length();
            if (len < 16L) return false;
            int headTag = raf.readInt();
            long offset = 0L;
            if (headTag == 0x74746366) { // ttcf collection
                if (len < 28L) return false;
                raf.seek(12L);
                offset = raf.readInt() & 0xFFFFFFFFL;
                if (offset + 12L > len) return false;
                raf.seek(offset);
                raf.readInt();
            }
            int numTables = raf.readUnsignedShort();
            if (numTables <= 0 || numTables > 256) return false;
            raf.seek(offset + 12L);
            for (int i = 0; i < numTables && raf.getFilePointer() + 16L <= len; i++) {
                int tag = raf.readInt();
                // CBDT, COLR, sbix, SVG
                if (tag == 0x43424454 || tag == 0x434F4C52 || tag == 0x73626978 || tag == 0x53564720) {
                    return true;
                }
                raf.skipBytes(12);
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static String handleFontBridge(String action, String payload) {
        Context ctx = appContext;
        if (ctx == null) return "{\"ok\":false,\"error\":\"no_context\"}";
        File dir = new File(ctx.getFilesDir(), FILES_DIR);
        File font = new File(dir, FONT_FILE);
        File nameFile = new File(dir, FONT_NAME_FILE);
        try {
            if ("info".equals(action)) {
                JSONObject o = new JSONObject();
                o.put("active", importedFont != null);
                o.put("exists", font.isFile());
                if (font.isFile()) {
                    o.put("size", font.length());
                    o.put("name", nameFile.isFile() && nameFile.length() < 1024
                            ? new String(Files.readAllBytes(nameFile.toPath()), StandardCharsets.UTF_8) : "");
                }
                return o.toString();
            } else if ("remove".equals(action)) {
                font.delete();
                nameFile.delete();
                importedFont = null;
                FONT_CACHE.clear();
                return "{\"ok\":true,\"removed\":true}";
            } else if ("import".equals(action) && payload != null) {
                JSONObject req = new JSONObject(payload);
                File picked = new File(req.optString("path", ""));
                String cacheRoot = ctx.getCacheDir().getCanonicalPath() + File.separator;
                if (!picked.getCanonicalPath().startsWith(cacheRoot) || !picked.isFile()) {
                    return "{\"ok\":false,\"error\":\"unreadable\"}";
                }
                Typeface loaded = loadValidTypeface(picked, MAX_FONT_BYTES);
                if (loaded == null) return "{\"ok\":false,\"error\":\"not_a_font\"}";
                if (!dir.isDirectory() && !dir.mkdirs()) return "{\"ok\":false,\"error\":\"mkdir_failed\"}";
                File tmp = new File(dir, FONT_FILE + ".tmp");
                Files.copy(picked.toPath(), tmp.toPath(), StandardCopyOption.REPLACE_EXISTING);
                if (!tmp.renameTo(font)) {
                    tmp.delete();
                    return "{\"ok\":false,\"error\":\"rename_failed\"}";
                }
                String label = req.optString("name", "Custom Font");
                if (label.length() > 120) label = label.substring(0, 120);
                Files.write(nameFile.toPath(), label.getBytes(StandardCharsets.UTF_8));
                importedFont = loaded;
                FONT_CACHE.clear();
                return "{\"ok\":true,\"active\":true}";
            }
        } catch (Throwable ignored) {
        }
        return "{\"ok\":false}";
    }

    // ==================== 3. System & Custom Emoji Pack ====================

    public static boolean isSystemEmojiActive() {
        return DiscordSettings.isFeatureActive(DiscordPatchFeature.SYSTEM_EMOJI_OVERRIDE);
    }

    public static String resolveSystemEmojiUrl(String surrogates) {
        if (!isSystemEmojiActive() || surrogates == null || surrogates.isEmpty() || surrogates.length() > 64) {
            return null;
        }
        String cached = EMOJI_URL_CACHE.get(surrogates);
        if (cached != null) return cached;
        if (EMOJI_UNSUPPORTED.containsKey(surrogates)) return null;
        String rendered = renderEmojiPng(surrogates);
        if (rendered == null) {
            if (EMOJI_UNSUPPORTED.size() < 4096) EMOJI_UNSUPPORTED.put(surrogates, Boolean.TRUE);
        } else if (EMOJI_URL_CACHE.size() < 8192) {
            EMOJI_URL_CACHE.put(surrogates, rendered);
            DiscordLogger.recordHit("system_emoji_rendered");
        }
        return rendered;
    }

    private static String renderEmojiPng(String surrogates) {
        File dir = emojiCacheFolder;
        if (dir == null) return null;
        try {
            StringBuilder name = new StringBuilder();
            for (int i = 0; i < surrogates.length(); ) {
                int cp = Character.codePointAt(surrogates, i);
                if (name.length() > 0) name.append('-');
                name.append(Integer.toHexString(cp));
                i += Character.charCount(cp);
            }
            name.append(".png");
            File out = new File(dir, name.toString());
            if (out.isFile() && out.length() > 0L) return "file://" + out.getAbsolutePath();

            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setTypeface(importedEmojiFont != null ? importedEmojiFont : Typeface.DEFAULT);
            paint.setTextSize(EMOJI_RENDER_PX * 0.8f);
            paint.setTextAlign(Paint.Align.CENTER);
            if (!paint.hasGlyph(surrogates)) return null;
            float w = paint.measureText(surrogates);
            if (w > EMOJI_RENDER_PX) paint.setTextSize(paint.getTextSize() * EMOJI_RENDER_PX / w);
            Paint.FontMetrics fm = paint.getFontMetrics();
            Bitmap bmp = Bitmap.createBitmap(EMOJI_RENDER_PX, EMOJI_RENDER_PX, Bitmap.Config.ARGB_8888);
            try {
                Canvas canvas = new Canvas(bmp);
                canvas.drawText(surrogates, EMOJI_RENDER_PX / 2f,
                        EMOJI_RENDER_PX / 2f - (fm.ascent + fm.descent) / 2f, paint);
                File tmp = new File(dir, out.getName() + "." + Thread.currentThread().getId() + ".tmp");
                try {
                    try (FileOutputStream fos = new FileOutputStream(tmp)) {
                        if (!bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)) return null;
                    }
                    if (!tmp.renameTo(out) && !out.isFile()) return null;
                } finally {
                    tmp.delete();
                }
            } finally {
                bmp.recycle();
            }
            return "file://" + out.getAbsolutePath();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String handleEmojiBridge(String action, String payload) {
        Context ctx = appContext;
        if (ctx == null) return "{\"ok\":false,\"error\":\"no_context\"}";
        File dir = new File(ctx.getFilesDir(), FILES_DIR);
        File font = new File(dir, EMOJI_FONT_FILE);
        File nameFile = new File(dir, EMOJI_NAME_FILE);
        try {
            if ("info".equals(action)) {
                JSONObject o = new JSONObject();
                o.put("active", importedEmojiFont != null);
                o.put("exists", font.isFile());
                if (font.isFile()) o.put("size", font.length());
                return o.toString();
            } else if ("remove".equals(action)) {
                font.delete();
                nameFile.delete();
                importedEmojiFont = null;
                EMOJI_URL_CACHE.clear();
                EMOJI_UNSUPPORTED.clear();
                return "{\"ok\":true,\"removed\":true}";
            } else if ("import".equals(action) && payload != null) {
                JSONObject req = new JSONObject(payload);
                File picked = new File(req.optString("path", ""));
                String cacheRoot = ctx.getCacheDir().getCanonicalPath() + File.separator;
                if (!picked.getCanonicalPath().startsWith(cacheRoot) || !picked.isFile()) {
                    return "{\"ok\":false,\"error\":\"unreadable\"}";
                }
                Typeface tf = loadValidTypeface(picked, MAX_EMOJI_FONT_BYTES);
                if (tf == null || !hasColorEmojiTable(picked)) {
                    return "{\"ok\":false,\"error\":\"no_color_emoji_table\"}";
                }
                if (!dir.isDirectory() && !dir.mkdirs()) return "{\"ok\":false,\"error\":\"mkdir_failed\"}";
                File tmp = new File(dir, EMOJI_FONT_FILE + ".tmp");
                Files.copy(picked.toPath(), tmp.toPath(), StandardCopyOption.REPLACE_EXISTING);
                if (!tmp.renameTo(font)) {
                    tmp.delete();
                    return "{\"ok\":false,\"error\":\"rename_failed\"}";
                }
                importedEmojiFont = tf;
                EMOJI_URL_CACHE.clear();
                EMOJI_UNSUPPORTED.clear();
                return "{\"ok\":true,\"active\":true}";
            }
        } catch (Throwable ignored) {
        }
        return "{\"ok\":false}";
    }

    // ==================== 4. Material You Dynamic Colors & JSON Themes ====================

    public static boolean isNativeColorRemapActive() {
        return colorTable.keys.length > 0 && (
                DiscordSettings.isFeatureActive(DiscordPatchFeature.MATERIAL_YOU_COLORS)
                        || DiscordSettings.isFeatureActive(DiscordPatchFeature.CUSTOM_JSON_THEMES));
    }

    public static int remapNativeThemeColor(int color) {
        ColorTable cur = colorTable;
        int[] keys = cur.keys;
        if (keys.length == 0) return color;
        int at = Arrays.binarySearch(keys, color & 0xFFFFFF);
        if (at < 0 || at >= cur.values.length) return color;
        DiscordLogger.recordHit("native_color_remapped");
        return (color & 0xFF000000) | cur.values[at];
    }

    public static String readMaterialYouPalettesJson(Context ctx) {
        Context c = ctx != null ? ctx : appContext;
        if (Build.VERSION.SDK_INT < 31 || c == null) return "";
        try {
            StringBuilder out = new StringBuilder(1024).append('{');
            for (int p = 0; p < MONET_PALETTES.length; p++) {
                if (p > 0) out.append(',');
                out.append('"').append(MONET_PALETTES[p]).append("\":[");
                for (int s = 0; s < MONET_SHADES.length; s++) {
                    int id = c.getResources().getIdentifier(
                            "system_" + MONET_PALETTES[p] + "_" + MONET_SHADES[s], "color", "android");
                    if (id == 0) return "";
                    int rgb = c.getResources().getColor(id, null) & 0xFFFFFF;
                    if (s > 0) out.append(',');
                    String hex = Integer.toHexString(rgb | 0x1000000).substring(1);
                    out.append("\"#").append(hex).append('"');
                }
                out.append(']');
            }
            return out.append('}').toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static ColorTable parseColorTable(String text) {
        if (text == null || text.isEmpty()) return null;
        int size = text.length() / 12;
        if (size <= 0 || size > MAX_MONET_ENTRIES || text.length() != size * 12) return null;
        int[] keys = new int[size];
        int[] values = new int[size];
        try {
            for (int i = 0; i < size; i++) {
                int k = Integer.parseInt(text.substring(i * 12, i * 12 + 6), 16);
                int v = Integer.parseInt(text.substring(i * 12 + 6, i * 12 + 12), 16);
                if (i > 0 && k <= keys[i - 1]) return null;
                keys[i] = k;
                values[i] = v;
            }
            return new ColorTable(keys, values, text);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String handleMonetBridge(String action, String payload) {
        Context ctx = appContext;
        if ("colors".equals(action)) {
            return readMaterialYouPalettesJson(ctx);
        } else if ("off".equals(action)) {
            colorTable = EMPTY_COLORS;
            if (ctx != null) new File(ctx.getFilesDir(), MONET_TABLE_FILE).delete();
            return "off";
        } else if ("map".equals(action) && payload != null) {
            ColorTable parsed = parseColorTable(payload.trim());
            if (parsed == null) return "error:bad_table";
            colorTable = parsed;
            if (ctx != null) {
                try {
                    File dst = new File(ctx.getFilesDir(), MONET_TABLE_FILE);
                    File tmp = new File(ctx.getFilesDir(), MONET_TABLE_FILE + ".tmp");
                    Files.write(tmp.toPath(), parsed.raw.getBytes(StandardCharsets.UTF_8));
                    if (!tmp.renameTo(dst)) tmp.delete();
                } catch (Throwable ignored) {
                }
            }
            DiscordLogger.recordHit("monet_table_synced");
            return "on";
        }
        return "error:unknown";
    }

    // ==================== 5. Message Highlight Gutter Styling ====================

    public static int decodeHighlightMultiplier(Object colorObj) {
        if (!(colorObj instanceof Integer)) return 0;
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.MESSAGE_HIGHLIGHT_GUTTER)) return 0;
        int color = (Integer) colorObj;
        int code = 256 - ((color >>> 24) & 0xFF);
        if (code >= 2 && code <= 8) {
            DiscordLogger.recordHit("highlight_gutter_scaled");
            return code;
        }
        return 1;
    }

    public static Integer stripHighlightAlphaCode(Object colorObj) {
        if (!(colorObj instanceof Integer)) return null;
        int color = (Integer) colorObj;
        return color | 0xFF000000;
    }

    public static int computeHighlightGutterPx(View view, int mult) {
        float density = 2.0f;
        if (view != null && view.getResources() != null && view.getResources().getDisplayMetrics() != null) {
            density = view.getResources().getDisplayMetrics().density;
        }
        int base = Math.max(1, Math.round(2.0f * density));
        int safeMult = Math.max(1, Math.min(8, mult));
        return base * safeMult;
    }

    /** Computes scaled width while active, and restores original stock width when toggled OFF. */
    public static int resolveHighlightGutterWidth(Object drawer, View view, int currentWidth, int mult) {
        if (drawer != null) {
            synchronized (ORIG_GUTTER_WIDTHS) {
                if (mult <= 0) {
                    Integer saved = ORIG_GUTTER_WIDTHS.remove(drawer);
                    return saved != null ? saved : currentWidth;
                }
                if (!ORIG_GUTTER_WIDTHS.containsKey(drawer)) {
                    ORIG_GUTTER_WIDTHS.put(drawer, currentWidth);
                }
            }
        }
        return mult > 0 ? computeHighlightGutterPx(view, mult) : currentWidth;
    }

    // ==================== 6. Video PiP & Background Media Controls ====================

    public static boolean onActivityUserLeaveHint(Activity activity) {
        if (activity == null || !DiscordSettings.isFeatureActive(DiscordPatchFeature.BACKGROUND_MEDIA_PIP)) {
            return false;
        }
        if (!pipVideoActive) return false;
        try {
            PictureInPictureParams params = new PictureInPictureParams.Builder().build();
            if (activity.enterPictureInPictureMode(params)) {
                inPipMode = true;
                DiscordLogger.recordHit("video_pip_entered");
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void onActivityPipChanged(Activity activity, boolean isInPip) {
        inPipMode = isInPip;
        if (!isInPip) pipVideoActive = false;
    }

    public static boolean shouldKeepVideoConfig(View view) {
        return inPipMode && DiscordSettings.isFeatureActive(DiscordPatchFeature.BACKGROUND_MEDIA_PIP);
    }

    public static String handlePipBridge(String action) {
        if ("arm".equals(action)) {
            pipVideoActive = true;
            return "armed";
        } else if ("disarm".equals(action)) {
            pipVideoActive = false;
            return "disarmed";
        } else if ("enter".equals(action)) {
            pipVideoActive = true;
            Activity top = DiscordRuntime.getTopActivity();
            if (top != null && !top.isFinishing() && !top.isDestroyed()) {
                top.runOnUiThread(() -> onActivityUserLeaveHint(top));
                return "requested";
            }
        }
        return "ignored";
    }

    // ==================== 7. EXIF-Upright Image Compressor & OGG/Opus Voice Converter ====================

    public static void handleCompressBridgeAsync(String payloadJson, Object promiseObj) {
        Context ctx = appContext;
        if (ctx == null || payloadJson == null) {
            resolvePromise(promiseObj, "{\"changed\":false}");
            return;
        }
        try {
            MEDIA_EXECUTOR.execute(() -> {
                try {
                    JSONObject req = new JSONObject(payloadJson);
                    String id = req.optString("id", "job");
                    if (!JOB_ID_RE.matcher(id).matches()) {
                        resolvePromise(promiseObj, "{\"changed\":false,\"error\":\"bad_id\"}");
                        return;
                    }
                    String uriStr = req.optString("uri", "");
                    long limit = req.optLong("limit", 10L * 1024L * 1024L);
                    long budget = Math.min(limit, req.optLong("budget", (long) (limit * 0.94)));
                    Uri uri = Uri.parse(uriStr);
                    if (!isAllowedMediaUri(ctx, uri)) {
                        resolvePromise(promiseObj, "{\"changed\":false,\"error\":\"bad_scheme\"}");
                        return;
                    }
                    JSONObject res = compressImageSync(ctx, uri, limit, Math.max(65536L, budget), id);
                    DiscordLogger.recordHit("native_media_compressed");
                    resolvePromise(promiseObj, res.toString());
                } catch (Throwable e) {
                    resolvePromise(promiseObj, "{\"changed\":false}");
                }
            });
        } catch (RejectedExecutionException busy) {
            resolvePromise(promiseObj, "{\"changed\":false,\"error\":\"busy\"}");
        }
    }

    private static boolean isAllowedMediaUri(Context ctx, Uri uri) {
        if (uri == null || ctx == null) return false;
        String scheme = uri.getScheme();
        if ("content".equals(scheme)) return true;
        if ("file".equals(scheme)) {
            String path = uri.getPath();
            if (path == null || path.isEmpty()) return false;
            try {
                File f = new File(path);
                if (!f.isFile() || Files.isSymbolicLink(f.toPath())) return false;
                String canon = f.getCanonicalPath();
                String cacheRoot = ctx.getCacheDir().getCanonicalPath() + File.separator;
                if (canon.startsWith(cacheRoot)) return true;
                File extCache = ctx.getExternalCacheDir();
                if (extCache != null && canon.startsWith(extCache.getCanonicalPath() + File.separator)) return true;
            } catch (Throwable ignored) { }
        }
        return false;
    }

    private static JSONObject compressImageSync(Context ctx, Uri uri, long limit, long budget, String id) throws Exception {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
            if (is == null) return new JSONObject().put("changed", false);
            BitmapFactory.decodeStream(is, null, bounds);
        }
        String mime = bounds.outMimeType != null ? bounds.outMimeType : "";
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0 || "image/gif".equals(mime)) {
            return new JSONObject().put("changed", false);
        }
        int sample = 1;
        while ((long) (bounds.outWidth / sample) * (bounds.outHeight / sample) > 24_000_000L) sample *= 2;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap bmp;
        try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
            bmp = is != null ? BitmapFactory.decodeStream(is, null, opts) : null;
        }
        if (bmp == null) return new JSONObject().put("changed", false);
        bmp = applyExifUpright(ctx, uri, bmp);
        try {
            boolean hasAlpha = bmp.hasAlpha() && ("image/png".equals(mime) || "image/webp".equals(mime));
            @SuppressWarnings("deprecation")
            Bitmap.CompressFormat fmt = hasAlpha
                    ? (Build.VERSION.SDK_INT >= 30 ? Api30Webp.lossyFormat() : Bitmap.CompressFormat.WEBP)
                    : Bitmap.CompressFormat.JPEG;
            String ext = hasAlpha ? "webp" : "jpg";
            String outMime = hasAlpha ? "image/webp" : "image/jpeg";
            byte[] encoded = bisectQuality(bmp, fmt, 96, 84, budget);
            Bitmap cur = bmp;
            double scale = 1.0;
            for (int tries = 0; encoded == null && tries < 5; tries++) {
                scale *= 0.78;
                int nw = Math.max(1, (int) Math.round(bmp.getWidth() * scale));
                int nh = Math.max(1, (int) Math.round(bmp.getHeight() * scale));
                Bitmap scaled = Bitmap.createScaledBitmap(bmp, nw, nh, true);
                if (cur != bmp && cur != scaled) cur.recycle();
                cur = scaled;
                encoded = bisectQuality(cur, fmt, 92, 82, budget);
            }
            if (cur != bmp) cur.recycle();
            if (encoded == null) return new JSONObject().put("changed", false);
            File dir = new File(ctx.getCacheDir(), COMPRESS_DIR);
            if (!dir.isDirectory()) dir.mkdirs();
            File out = new File(dir, id + "." + ext);
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(encoded);
            }
            return new JSONObject()
                    .put("changed", true)
                    .put("uri", Uri.fromFile(out).toString())
                    .put("mimeType", outMime)
                    .put("extension", ext)
                    .put("size", out.length());
        } finally {
            bmp.recycle();
        }
    }

    private static Bitmap applyExifUpright(Context ctx, Uri uri, Bitmap bmp) {
        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
            if (is != null) {
                orientation = new ExifInterface(is).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            }
        } catch (Throwable ignored) {
        }
        Matrix m = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90: m.postRotate(90f); break;
            case ExifInterface.ORIENTATION_ROTATE_180: m.postRotate(180f); break;
            case ExifInterface.ORIENTATION_ROTATE_270: m.postRotate(270f); break;
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL: m.postScale(-1f, 1f); break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL: m.postScale(1f, -1f); break;
            default: return bmp;
        }
        Bitmap turned = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
        if (turned != bmp) bmp.recycle();
        return turned;
    }

    private static byte[] bisectQuality(Bitmap bmp, Bitmap.CompressFormat fmt, int hi, int lo, long budget) {
        byte[] floor = compressBytes(bmp, fmt, lo);
        if (floor == null || floor.length > budget) return null;
        byte[] best = floor;
        int l = lo + 1;
        int r = hi;
        while (l <= r) {
            int mid = (l + r) >>> 1;
            byte[] cand = compressBytes(bmp, fmt, mid);
            if (cand != null && cand.length <= budget) {
                best = cand;
                l = mid + 1;
            } else {
                r = mid - 1;
            }
        }
        return best;
    }

    private static byte[] compressBytes(Bitmap bmp, Bitmap.CompressFormat fmt, int q) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream(65536);
        return bmp.compress(fmt, q, baos) ? baos.toByteArray() : null;
    }

    public static void handleVoiceOggBridgeAsync(String payloadJson, Object promiseObj) {
        Context ctx = appContext;
        if (ctx == null || payloadJson == null || Build.VERSION.SDK_INT < 29) {
            resolvePromise(promiseObj, "{\"ok\":false,\"error\":\"requires_api29\"}");
            return;
        }
        try {
            MEDIA_EXECUTOR.execute(() -> {
                try {
                    JSONObject req = new JSONObject(payloadJson);
                    String id = req.optString("id", "voice");
                    if (!JOB_ID_RE.matcher(id).matches()) {
                        resolvePromise(promiseObj, "{\"ok\":false,\"error\":\"bad_id\"}");
                        return;
                    }
                    Uri uri = Uri.parse(req.optString("uri", ""));
                    if (!isAllowedMediaUri(ctx, uri)) {
                        resolvePromise(promiseObj, "{\"ok\":false,\"error\":\"bad_scheme\"}");
                        return;
                    }
                    JSONObject out = transcodeToVoiceOgg(ctx, uri, id);
                    DiscordLogger.recordHit("native_voice_ogg_created");
                    resolvePromise(promiseObj, out.toString());
                } catch (Throwable e) {
                    resolvePromise(promiseObj, "{\"ok\":false}");
                }
            });
        } catch (RejectedExecutionException busy) {
            resolvePromise(promiseObj, "{\"ok\":false,\"error\":\"busy\"}");
        }
    }

    /** Downmixes interleaved signed PCM-16LE audio to mono and linearly resamples to 48000 Hz. */
    static byte[] downmixAndResampleTo48kMono(byte[] rawPcm, int srcChannels, int srcRate) {
        if (rawPcm == null || rawPcm.length < 2) return new byte[0];
        int ch = Math.max(1, Math.min(8, srcChannels));
        int rate = srcRate > 0 ? srcRate : 48000;
        int bytesPerFrame = ch * 2;
        int srcFrames = rawPcm.length / bytesPerFrame;
        if (srcFrames <= 0) return new byte[0];
        if (ch == 1 && rate == 48000) {
            int evenLen = srcFrames * 2;
            return evenLen == rawPcm.length ? rawPcm : Arrays.copyOf(rawPcm, evenLen);
        }
        short[] mono = new short[srcFrames];
        for (int f = 0; f < srcFrames; f++) {
            int sum = 0;
            int base = f * bytesPerFrame;
            for (int c = 0; c < ch; c++) {
                int off = base + c * 2;
                short sample = (short) ((rawPcm[off] & 0xFF) | (rawPcm[off + 1] << 8));
                sum += sample;
            }
            mono[f] = (short) Math.max(-32768, Math.min(32767, sum / ch));
        }
        int dstFrames = rate == 48000 ? srcFrames : Math.max(1, (int) Math.round((srcFrames * 48000.0) / rate));
        byte[] out = new byte[dstFrames * 2];
        double ratio = (double) srcFrames / (double) dstFrames;
        for (int i = 0; i < dstFrames; i++) {
            double pos = i * ratio;
            int idx0 = Math.min(srcFrames - 1, (int) pos);
            int idx1 = Math.min(srcFrames - 1, idx0 + 1);
            double frac = pos - idx0;
            int interp = (int) Math.round(mono[idx0] * (1.0 - frac) + mono[idx1] * frac);
            int clamped = Math.max(-32768, Math.min(32767, interp));
            out[i * 2] = (byte) (clamped & 0xFF);
            out[i * 2 + 1] = (byte) ((clamped >> 8) & 0xFF);
        }
        return out;
    }

    private static JSONObject transcodeToVoiceOgg(Context ctx, Uri uri, String id) throws Exception {
        File dir = new File(ctx.getCacheDir(), VOICE_DIR);
        if (!dir.isDirectory()) dir.mkdirs();
        File outFile = new File(dir, id + ".ogg");
        MediaExtractor extractor = new MediaExtractor();
        MediaCodec decoder = null;
        MediaCodec encoder = null;
        MediaMuxer muxer = null;
        boolean muxerStarted = false;
        boolean success = false;
        try {
            extractor.setDataSource(ctx, uri, null);
            int track = -1;
            MediaCodecList codecs = new MediaCodecList(MediaCodecList.REGULAR_CODECS);
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat f = extractor.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("audio/") && codecs.findDecoderForFormat(f) != null) {
                    track = i;
                    break;
                }
            }
            if (track < 0) return new JSONObject().put("ok", false).put("error", "no_audio_track");
            extractor.selectTrack(track);
            MediaFormat inFmt = extractor.getTrackFormat(track);
            long durUs = inFmt.containsKey(MediaFormat.KEY_DURATION) ? inFmt.getLong(MediaFormat.KEY_DURATION) : 1_000_000L;
            if (durUs > 1_200_000_000L) return new JSONObject().put("ok", false).put("error", "too_long");

            int decSampleRate = inFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE) ? inFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE) : 48000;
            int decChannels = inFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT) ? inFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 1;

            inFmt.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT);
            decoder = MediaCodec.createDecoderByType(inFmt.getString(MediaFormat.KEY_MIME));
            decoder.configure(inFmt, null, null, 0);
            decoder.start();

            MediaFormat encFmt = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_OPUS, 48000, 1);
            encFmt.setInteger(MediaFormat.KEY_BIT_RATE, 64000);
            encFmt.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT);
            encFmt.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 3840);
            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_OPUS);
            encoder.configure(encFmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            encoder.start();

            muxer = new MediaMuxer(outFile.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_OGG);
            int outTrack = -1;
            byte[] waveformBins = new byte[256];
            int[] binCounts = new int[256];
            long[] binSums = new long[256];
            long totalSamples = 0L;
            long queuedFrames = 0L;
            boolean inDone = false;
            boolean decDone = false;
            boolean encDone = false;
            final long deadlineMs = SystemClock.elapsedRealtime() + 25_000L;
            int decIters = 0;
            MediaCodec.BufferInfo decInfo = new MediaCodec.BufferInfo();
            MediaCodec.BufferInfo encInfo = new MediaCodec.BufferInfo();

            while (!decDone && decIters++ < 60_000 && SystemClock.elapsedRealtime() < deadlineMs) {
                if (!inDone) {
                    int inIdx = decoder.dequeueInputBuffer(0);
                    if (inIdx >= 0) {
                        ByteBuffer buf = decoder.getInputBuffer(inIdx);
                        if (buf != null) {
                            buf.clear();
                            int sz = extractor.readSampleData(buf, 0);
                            if (sz < 0) {
                                decoder.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                                inDone = true;
                            } else {
                                decoder.queueInputBuffer(inIdx, 0, sz, Math.max(0L, extractor.getSampleTime()), 0);
                                extractor.advance();
                            }
                        }
                    }
                }
                int outIdx = decoder.dequeueOutputBuffer(decInfo, 10_000);
                if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    MediaFormat outDecFmt = decoder.getOutputFormat();
                    if (outDecFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                        decSampleRate = outDecFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE);
                    }
                    if (outDecFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                        decChannels = outDecFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
                    }
                } else if (outIdx >= 0) {
                    try {
                        if (decInfo.size > 0 && (decInfo.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            ByteBuffer ob = decoder.getOutputBuffer(outIdx);
                            if (ob != null) {
                                ob.position(decInfo.offset);
                                ob.limit(decInfo.offset + decInfo.size);
                                byte[] rawPcm = new byte[decInfo.size];
                                ob.get(rawPcm);
                                byte[] pcm = downmixAndResampleTo48kMono(rawPcm, decChannels, decSampleRate);
                                int sampleCnt = pcm.length / 2;
                                for (int s = 0; s < sampleCnt; s++) {
                                    int v = (short) ((pcm[s * 2] & 0xFF) | (pcm[s * 2 + 1] << 8));
                                    int bin = (int) Math.min(255L, (totalSamples * 256L) / Math.max(1L, (durUs * 48L) / 1000L));
                                    binSums[bin] += Math.abs(v);
                                    binCounts[bin]++;
                                    totalSamples++;
                                }
                                int pos = 0;
                                int encStalls = 0;
                                while (pos < pcm.length && encStalls < 400 && SystemClock.elapsedRealtime() < deadlineMs) {
                                    int eIn = encoder.dequeueInputBuffer(10_000);
                                    if (eIn >= 0) {
                                        ByteBuffer eb = encoder.getInputBuffer(eIn);
                                        if (eb != null) {
                                            eb.clear();
                                            int take = Math.min(eb.remaining(), pcm.length - pos) & ~1;
                                            if (take < 2) {
                                                encoder.queueInputBuffer(eIn, 0, 0, queuedFrames * 1_000_000L / 48000L, 0);
                                                break;
                                            }
                                            eb.put(pcm, pos, take);
                                            encoder.queueInputBuffer(eIn, 0, take, queuedFrames * 1_000_000L / 48000L, 0);
                                            pos += take;
                                            queuedFrames += take / 2;
                                            encStalls = 0;
                                        }
                                    } else {
                                        encStalls++;
                                    }
                                    int eOut = encoder.dequeueOutputBuffer(encInfo, 0);
                                    while (eOut != MediaCodec.INFO_TRY_AGAIN_LATER) {
                                        if (eOut == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                                            if (!muxerStarted) {
                                                outTrack = muxer.addTrack(encoder.getOutputFormat());
                                                muxer.start();
                                                muxerStarted = true;
                                            }
                                        } else if (eOut >= 0) {
                                            try {
                                                if (muxerStarted && encInfo.size > 0 && (encInfo.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                                                    ByteBuffer eob = encoder.getOutputBuffer(eOut);
                                                    if (eob != null) {
                                                        eob.position(encInfo.offset);
                                                        eob.limit(encInfo.offset + encInfo.size);
                                                        muxer.writeSampleData(outTrack, eob, encInfo);
                                                    }
                                                }
                                            } finally {
                                                encoder.releaseOutputBuffer(eOut, false);
                                            }
                                        }
                                        eOut = encoder.dequeueOutputBuffer(encInfo, 0);
                                    }
                                }
                            }
                        }
                        if ((decInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) decDone = true;
                    } finally {
                        decoder.releaseOutputBuffer(outIdx, false);
                    }
                }
            }
            for (int eosTry = 0; eosTry < 40 && SystemClock.elapsedRealtime() < deadlineMs; eosTry++) {
                int eosIn = encoder.dequeueInputBuffer(10_000);
                if (eosIn >= 0) {
                    encoder.queueInputBuffer(eosIn, 0, 0, queuedFrames * 1_000_000L / 48000L, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                    break;
                }
            }
            int emptyDrains = 0;
            while (!encDone && emptyDrains < 25 && SystemClock.elapsedRealtime() < deadlineMs) {
                int eOut = encoder.dequeueOutputBuffer(encInfo, 10_000);
                if (eOut == MediaCodec.INFO_TRY_AGAIN_LATER) {
                    emptyDrains++;
                    continue;
                }
                emptyDrains = 0;
                if (eOut == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED && !muxerStarted) {
                    outTrack = muxer.addTrack(encoder.getOutputFormat());
                    muxer.start();
                    muxerStarted = true;
                } else if (eOut >= 0) {
                    try {
                        if (muxerStarted && encInfo.size > 0 && (encInfo.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            ByteBuffer eob = encoder.getOutputBuffer(eOut);
                            if (eob != null) {
                                eob.position(encInfo.offset);
                                eob.limit(encInfo.offset + encInfo.size);
                                muxer.writeSampleData(outTrack, eob, encInfo);
                            }
                        }
                        if ((encInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) encDone = true;
                    } finally {
                        encoder.releaseOutputBuffer(eOut, false);
                    }
                }
            }
            if (muxerStarted) {
                muxer.stop();
                muxerStarted = false;
            }
            for (int b = 0; b < 256; b++) {
                long avg = binCounts[b] > 0 ? (binSums[b] / binCounts[b]) : 0L;
                int scaled = (int) Math.min(255L, (avg * 255L) / 16384L);
                waveformBins[b] = (byte) scaled;
            }
            success = outFile.isFile() && outFile.length() > 0L;
            return new JSONObject()
                    .put("ok", success)
                    .put("uri", Uri.fromFile(outFile).toString())
                    .put("filename", "voice-message.ogg")
                    .put("mimeType", "audio/ogg")
                    .put("size", outFile.length())
                    .put("durationSecs", Math.max(0.5, queuedFrames / 48000.0))
                    .put("waveform", Base64.getEncoder().encodeToString(waveformBins));
        } finally {
            if (decoder != null) {
                try { decoder.stop(); } catch (Throwable ignored) {}
                try { decoder.release(); } catch (Throwable ignored) {}
            }
            if (encoder != null) {
                try { encoder.stop(); } catch (Throwable ignored) {}
                try { encoder.release(); } catch (Throwable ignored) {}
            }
            if (muxer != null) {
                if (muxerStarted) try { muxer.stop(); } catch (Throwable ignored) {}
                try { muxer.release(); } catch (Throwable ignored) {}
            }
            try { extractor.release(); } catch (Throwable ignored) {}
            if (!success) outFile.delete();
        }
    }

    // ==================== 8. Hardware Volume-Key Push-to-Mute ====================

    public static void setVoiceCallState(boolean active) {
        inVoiceCall = active;
        if (!active) voiceMutedByKey = false;
    }

    public static boolean isVoiceMutedByKey() {
        return voiceMutedByKey;
    }

    public static boolean onActivityKeyEvent(Activity activity, KeyEvent event) {
        if (activity == null || event == null || !inVoiceCall) return false;
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.HARDWARE_KEY_VOICE_MUTE)) return false;
        if (event.getKeyCode() != KeyEvent.KEYCODE_VOLUME_DOWN || event.getAction() != KeyEvent.ACTION_DOWN) {
            return false;
        }
        if (event.getRepeatCount() > 0) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastVolDownMs <= 450L) {
            lastVolDownMs = 0L;
            try {
                AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
                if (am != null) {
                    boolean nextMute = !am.isMicrophoneMute();
                    am.setMicrophoneMute(nextMute);
                    voiceMutedByKey = nextMute;
                    triggerHapticPulse(activity, nextMute ? "double" : "light");
                    DiscordLogger.recordHit("hw_key_voice_mute");
                    return true;
                }
            } catch (Throwable ignored) {
            }
        } else {
            lastVolDownMs = now;
        }
        return false;
    }

    // ==================== 9. Metered / Thermal / Battery / Audio / ExitInfo Telemetry ====================

    public static boolean isNetworkMetered(Context ctx) {
        Context c = ctx != null ? ctx : appContext;
        if (c == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm != null && cm.isActiveNetworkMetered();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int getBatteryPercent(Context ctx) {
        Context c = ctx != null ? ctx : appContext;
        if (c == null) return 100;
        try {
            BatteryManager bm = (BatteryManager) c.getSystemService(Context.BATTERY_SERVICE);
            if (bm == null) return 100;
            int pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            return pct >= 0 && pct <= 100 ? pct : 100;
        } catch (Throwable ignored) {
            return 100;
        }
    }

    public static int getThermalStatus(Context ctx) {
        Context c = ctx != null ? ctx : appContext;
        if (c == null || Build.VERSION.SDK_INT < 29) return 0;
        return Api29Thermal.getThermalStatus(c);
    }

    public static boolean isPowerSaveMode(Context ctx) {
        Context c = ctx != null ? ctx : appContext;
        if (c == null) return false;
        try {
            PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.isPowerSaveMode();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String describeActiveAudioOutput(Context ctx) {
        Context c = ctx != null ? ctx : appContext;
        if (c == null) return "speaker";
        try {
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return "speaker";
            AudioDeviceInfo[] devs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            if (devs == null) return "speaker";
            for (AudioDeviceInfo d : devs) {
                int t = d.getType();
                if (t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP) return "bt_a2dp";
                if (Build.VERSION.SDK_INT >= 31 && Api31Audio.isBleHeadsetType(t)) return "bt_ble";
                if (t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO) return "bt_sco";
                if (t == AudioDeviceInfo.TYPE_WIRED_HEADSET || t == AudioDeviceInfo.TYPE_WIRED_HEADPHONES || t == AudioDeviceInfo.TYPE_USB_HEADSET) {
                    return "wired";
                }
            }
        } catch (Throwable ignored) {
        }
        return "speaker";
    }

    public static String collectMemoryAndExitInfoJson(Context ctx, boolean trimCache) {
        Context c = ctx != null ? ctx : appContext;
        JSONObject out = new JSONObject();
        try {
            long freedBytes = 0L;
            if (trimCache && c != null) {
                freedBytes = DiscordWindowController.clearCacheSafe(c);
            }
            Runtime rt = Runtime.getRuntime();
            out.put("javaUsedMb", (rt.totalMemory() - rt.freeMemory()) / 1048576L);
            out.put("javaMaxMb", rt.maxMemory() / 1048576L);
            out.put("nativeAllocMb", Debug.getNativeHeapAllocatedSize() / 1048576L);
            Debug.MemoryInfo mi = new Debug.MemoryInfo();
            Debug.getMemoryInfo(mi);
            out.put("pssMb", mi.getTotalPss() / 1024L);
            out.put("freedKb", freedBytes / 1024L);
            if (c != null && Build.VERSION.SDK_INT >= 30) {
                JSONArray arr = Api30ExitReasons.collectJson(c);
                if (arr != null) out.put("exitReasons", arr);
            }
        } catch (Throwable ignored) {
        }
        return out.toString();
    }

    public static void triggerHapticPulse(Context ctx, String pattern) {
        Context c = ctx != null ? ctx : appContext;
        if (c == null) return;
        try {
            Vibrator vib = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
            if (vib == null || !vib.hasVibrator()) return;
            if ("double".equals(pattern)) {
                vib.vibrate(VibrationEffect.createWaveform(new long[]{0L, 24L, 55L, 28L}, -1));
            } else if ("medium".equals(pattern)) {
                vib.vibrate(VibrationEffect.createOneShot(38L, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vib.vibrate(VibrationEffect.createOneShot(20L, VibrationEffect.DEFAULT_AMPLITUDE));
            }
            DiscordLogger.recordHit("call_haptic_pulse");
        } catch (Throwable ignored) {
        }
    }

    // ==================== 10. AES-256-GCM Local Encrypted Metadata Vault ====================

    public static String encryptVaultPayload(String passphrase, String plaintext) {
        if (passphrase == null || passphrase.length() < 4 || plaintext == null) return "";
        try {
            SecureRandom rng = new SecureRandom();
            byte[] salt = new byte[16];
            byte[] iv = new byte[12];
            rng.nextBytes(salt);
            rng.nextBytes(iv);
            SecretKeySpec key = deriveVaultKey(passphrase, salt);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
            byte[] ct = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return "v1:" + Base64.getEncoder().encodeToString(salt)
                    + ":" + Base64.getEncoder().encodeToString(iv)
                    + ":" + Base64.getEncoder().encodeToString(ct);
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String decryptVaultPayload(String passphrase, String envelope) {
        if (passphrase == null || passphrase.length() < 4 || envelope == null || !envelope.startsWith("v1:")) {
            return "";
        }
        try {
            String[] parts = envelope.split(":");
            if (parts.length != 4) return "";
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] iv = Base64.getDecoder().decode(parts[2]);
            byte[] ct = Base64.getDecoder().decode(parts[3]);
            if (salt.length != 16 || iv.length != 12 || ct.length < 16) return "";
            SecretKeySpec key = deriveVaultKey(passphrase, salt);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            byte[] pt = cipher.doFinal(ct);
            return new String(pt, StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static SecretKeySpec deriveVaultKey(String passphrase, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(passphrase.toCharArray(), salt, 100_000, 256);
        byte[] rawKey = null;
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            rawKey = skf.generateSecret(spec).getEncoded();
            return new SecretKeySpec(rawKey, "AES");
        } finally {
            spec.clearPassword();
            if (rawKey != null) java.util.Arrays.fill(rawKey, (byte) 0);
        }
    }

    public static String handleVaultBridge(String action, String payload) {
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.LOCAL_ENCRYPTED_VAULT)) {
            return "{\"ok\":false,\"error\":\"disabled\"}";
        }
        try {
            JSONObject req = new JSONObject(payload != null ? payload : "{}");
            String pass = req.optString("passphrase", "");
            if ("encrypt".equals(action)) {
                String enc = encryptVaultPayload(pass, req.optString("data", ""));
                return new JSONObject().put("ok", !enc.isEmpty()).put("vault", enc).toString();
            } else if ("decrypt".equals(action)) {
                String dec = decryptVaultPayload(pass, req.optString("vault", ""));
                return new JSONObject().put("ok", !dec.isEmpty()).put("data", dec).toString();
            }
        } catch (Throwable ignored) {
        }
        return "{\"ok\":false}";
    }

    private static void resolvePromise(Object promiseObj, Object value) {
        if (promiseObj == null) return;
        try {
            Method resolve = promiseObj.getClass().getMethod("resolve", Object.class);
            resolve.invoke(promiseObj, value);
        } catch (Throwable ignored) {
        }
    }

    public static boolean isInVoiceCall() {
        return inVoiceCall;
    }

    public static boolean shouldThrottleForThermalOrBattery(Context ctx) {
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.THERMAL_BATTERY_GOVERNOR)) return false;
        return getBatteryPercent(ctx) <= 15 || getThermalStatus(ctx) >= 2 || isPowerSaveMode(ctx);
    }

    public static String safeLowerRoot(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }

    // ==================== Wave P Helpers (Token Leak Shield & Markdown Table Export) ====================

    private static final Pattern DISCORD_WEBHOOK_RE = Pattern.compile(
            "https?://(?:ptb\\.|canary\\.)?discord(?:app)?\\.com/api/webhooks/\\d{15,22}/[A-Za-z0-9_-]{20,}",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern DISCORD_MFA_TOKEN_RE = Pattern.compile("mfa\\.[A-Za-z0-9_-]{20,}");
    private static final Pattern DISCORD_JWT_TOKEN_RE = Pattern.compile(
            "[A-Za-z0-9_-]{24,28}\\.[A-Za-z0-9_-]{6}\\.[A-Za-z0-9_-]{25,45}");

    /** Detects Discord auth tokens or webhook secrets before accidental transmission. */
    public static boolean containsDiscordSecretToken(String text) {
        if (text == null || text.length() < 24) return false;
        return DISCORD_WEBHOOK_RE.matcher(text).find()
                || DISCORD_MFA_TOKEN_RE.matcher(text).find()
                || DISCORD_JWT_TOKEN_RE.matcher(text).find();
    }

    /** Converts a pipe-delimited Markdown table into RFC-4180 CSV text (returns empty string if not a valid table). */
    public static String markdownTableToCsv(String markdown) {
        if (markdown == null || !markdown.contains("|")) return "";
        String[] lines = markdown.split("\\r?\\n");
        StringBuilder csv = new StringBuilder();
        int rows = 0;
        for (String raw : lines) {
            String line = raw.trim();
            if (!line.contains("|")) continue;
            if (line.startsWith("|")) line = line.substring(1);
            if (line.endsWith("|")) line = line.substring(0, line.length() - 1);
            String[] cells = line.split("\\|", -1);
            boolean separator = true;
            for (String c : cells) {
                String t = c.trim();
                if (t.isEmpty() || !t.matches(":?-{2,}:?")) {
                    separator = false;
                    break;
                }
            }
            if (separator) continue;
            if (rows > 0) csv.append('\n');
            for (int i = 0; i < cells.length; i++) {
                if (i > 0) csv.append(',');
                String cell = cells[i].trim();
                if (cell.contains(",") || cell.contains("\"")) {
                    csv.append('"').append(cell.replace("\"", "\"\"")).append('"');
                } else {
                    csv.append(cell);
                }
            }
            rows++;
        }
        return rows >= 2 ? csv.toString() : "";
    }

    /** Normalizes fifix typingAvatarsMax setting: 0 or false -> 0 (unlimited), true -> 3, clamped 0..6. */
    public static int normalizeTypingAvatarsCap(Object raw) {
        if (raw instanceof Boolean) return ((Boolean) raw) ? 3 : 0;
        if (raw instanceof Number) {
            int n = ((Number) raw).intValue();
            if (n <= 0) return 0;
            return Math.min(6, n);
        }
        return 3;
    }

    /** Outlined API 28+ Typeface.create helper so API 26-27 ART verification stays clean. */
    private static final class Api28Typeface {
        static Typeface create(Typeface base, int weight, boolean italic) {
            return Typeface.create(base, weight, italic);
        }
    }

    /** Outlined API 30+ WebP compress format helper so API 26-29 ART verification stays clean. */
    private static final class Api30Webp {
        static Bitmap.CompressFormat lossyFormat() {
            return Bitmap.CompressFormat.WEBP_LOSSY;
        }
    }

    /** Outlined API 29+ thermal status helper so API 26-28 ART verification stays clean. */
    private static final class Api29Thermal {
        static int getThermalStatus(Context ctx) {
            try {
                PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
                return pm != null ? pm.getCurrentThermalStatus() : 0;
            } catch (Throwable ignored) {
                return 0;
            }
        }
    }

    /** Outlined API 30+ ApplicationExitInfo reader so API 26-29 ART verification stays clean. */
    private static final class Api30ExitReasons {
        static JSONArray collectJson(Context ctx) {
            try {
                ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
                if (am == null) return null;
                List<android.app.ApplicationExitInfo> reasons =
                        am.getHistoricalProcessExitReasons(ctx.getPackageName(), 0, 5);
                if (reasons == null) return null;
                JSONArray arr = new JSONArray();
                for (android.app.ApplicationExitInfo info : reasons) {
                    if (info == null) continue;
                    int r = info.getReason();
                    if (r == android.app.ApplicationExitInfo.REASON_CRASH
                            || r == android.app.ApplicationExitInfo.REASON_CRASH_NATIVE
                            || r == android.app.ApplicationExitInfo.REASON_ANR
                            || r == android.app.ApplicationExitInfo.REASON_LOW_MEMORY) {
                        JSONObject item = new JSONObject();
                        item.put("reason", r);
                        item.put("ts", info.getTimestamp());
                        item.put("pssMb", info.getPss() / 1024L);
                        arr.put(item);
                    }
                }
                return arr;
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    /** Outlined API 31+ Bluetooth communication device helper so API 26-30 ART verification stays clean. */
    private static final class Api31Audio {
        static boolean isBleHeadsetType(int type) {
            return type == AudioDeviceInfo.TYPE_BLE_HEADSET;
        }

        static boolean setCommunicationDevice(AudioManager manager, AudioDeviceInfo device) {
            return manager.setCommunicationDevice(device);
        }
    }
}
