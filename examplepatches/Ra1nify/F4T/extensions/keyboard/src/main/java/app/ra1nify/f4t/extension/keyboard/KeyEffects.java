package app.ra1nify.f4t.extension.keyboard;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Key effects engine: board and key transient effects drawn on the window overlay layer,
 * ported from the realOS Samsung-effector controller, including the Brownian blob model,
 * spring key motions, and the rasterized paint-gun / firecracker bitmap pipelines.
 */
final class KeyEffects {

    private static final String TAG = "F4TKeyEffects";
    private static final java.util.Map<String, Long> DIAG_LAST =
            java.util.Collections.synchronizedMap(new java.util.HashMap<>());

    private static void diagLog(String site, String message) {
        if (!KeyboardEntry.isDiagLogging()) return;
        long now = SystemClock.uptimeMillis();
        synchronized (DIAG_LAST) {
            Long last = DIAG_LAST.get(site);
            if (last != null && now - last < 2000L) return;
            DIAG_LAST.put(site, now);
        }
        Log.i(TAG, message);
    }

    private static void diagLogAlways(String message) {
        if (!KeyboardEntry.isDiagLogging()) return;
        Log.i(TAG, message);
    }

    static final String KEY_BOARD = "effects_board";
    static final String KEY_KEY = "effects_key";
    static final String KEY_COLOR_PRESET = "effects_color_preset";
    static final String KEY_MOTION = "effects_motion";
    static final String KEY_FOOT_PRINT = "effects_foot_print";
    static final String KEY_CUSTOM_PALETTE = "oplus_input_effects_custom_palette";
    static final String KEY_ALPHA_RATIO = "effects_alpha_ratio";
    static final String KEY_RANGE_RATIO = "effects_range_ratio";
    static final String KEY_SPEED_RATIO = "effects_speed_ratio";

    static final String[] BOARD_TYPES =
            {"RING_SPREAD", "BLOB_SPREAD", "SPARK", "OUTLINE", "BLOB", "SPARK_SPIN",
                    "PAINT_GUN", "FIRE_CRACKER", "NONE"};
    static final String[] BOARD_LABELS =
            {"Ring Spread", "Blob Spread", "Spark Particles", "Outline Expansion", "Blob Breath",
                    "Spark Spin", "Paint Splash", "Firecracker", "No Board Effect"};
    static final String[] KEY_TYPES =
            {"COLOR_FLASH", "OUTLINE", "BLOB", "BLOB_SPREAD", "SPARK_SPIN", "FOOT_PRINT", "NONE"};
    static final String[] KEY_LABELS =
            {"Color Flash", "Key Outline", "Bubble Disperse", "Bubble Spread", "Spark Spin",
                    "Foot Print", "No Key Effect"};
    static final String[] MOTION_TYPES =
            {"SPRING_DOWN", "SPRING_UP", "BOUNCE_UP", "BOUNCE_TOUCH", "TILT", "NONE"};
    static final String[] MOTION_LABELS =
            {"Spring Compress", "Spring Expand", "Bounce Up", "Bounce From Touch", "Tilt & Sway",
                    "No Key Motion"};
    static final String[] FOOTPRINT_KEYS =
            {"CAT", "DOG", "BEAR", "DUCK", "FROG", "HORSE", "PIG", "MAN", "WOMAN", "CUSTOM"};
    static final String[] FOOTPRINT_LABELS =
            {"Cat Paw", "Dog Paw", "Bear Paw", "Duck Foot", "Frog Foot", "Horse Hoof", "Pig Hoof",
                    "Man Footprint", "Woman Footprint", "Custom Image"};
    static final String KEY_CUSTOM_FOOTPRINT_FILE = "custom_footprint.png";
    static final String[] COLOR_PRESETS =
            {"POPSICLE", "KERMIT", "PASTEL", "SUNRISE", "FOUR_SEASONS", "OCEAN", "EMBERS", "RANDOM", "CUSTOM"};
    static final String[] COLOR_LABELS =
            {"Popsicle", "Kermit", "Pastel", "Sunrise", "Four Seasons", "Ocean", "Embers", "Rainbow", "Custom"};
    private static final int[][] COLOR_VALUES = {
            {0xFFF3533A, 0xFFFA9F42, 0xFF8AD879, 0xFF5ACFC9},
            {0xFF75BDE0, 0xFF78D1D2, 0xFF97DBAE, 0xFFCDE4AD},
            {0xFF91D2DB, 0xFFE9A7C6, 0xFF8ED1B7, 0xFFFECB52},
            {0xFF5F236B, 0xFFBE375F, 0xFFED8554, 0xFFF5E86D},
            {0xFF2E9599, 0xFFF7DC68, 0xFFF46C3F, 0xFFA7226F},
            {0xFF345DA7, 0xFF3B8AC4, 0xFF4BB4DE, 0xFFEFDBCB},
            {0xFF41436A, 0xFF984063, 0xFFF64668, 0xFFFE9677},
            {},
            {},
    };

    private static final PathInterpolator SINE = new PathInterpolator(0.17f, 0.17f, 0.2f, 1.0f);
    private static final DecelerateInterpolator DECEL = new DecelerateInterpolator();
    private static final AtomicInteger COLOR_COUNTER = new AtomicInteger();
    private static final Map<View, EffectsDrawable> OVERLAYS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private KeyEffects() {
    }

    // ---- preferences (keys mirror the realOS keyboard module) ----

    static boolean isEnabled() {
        // Mirrors the realOS gate: effects are enabled exactly when the board, key or
        // motion selection is not NONE (there is no separate master switch there).
        return !"NONE".equalsIgnoreCase(boardType())
                || !"NONE".equalsIgnoreCase(keyType())
                || !"NONE".equalsIgnoreCase(motionType());
    }

    static String boardType() {
        return prefString(KEY_BOARD, "RING_SPREAD");
    }

    static void setBoardType(String value) {
        putString(KEY_BOARD, value);
    }

    static String keyType() {
        return prefString(KEY_KEY, "COLOR_FLASH");
    }

    static void setKeyType(String value) {
        putString(KEY_KEY, value);
    }

    static String colorPreset() {
        return prefString(KEY_COLOR_PRESET, "POPSICLE");
    }

    static void setColorPreset(String value) {
        putString(KEY_COLOR_PRESET, value);
    }

    static float alphaRatio() {
        return clamp(prefFloat(KEY_ALPHA_RATIO, 1f), 0f, 1f);
    }

    static void setAlphaRatio(float value) {
        putFloat(KEY_ALPHA_RATIO, clamp(value, 0f, 1f));
    }

    static float rangeRatio() {
        return clamp(prefFloat(KEY_RANGE_RATIO, 1f), 0.5f, 2f);
    }

    static void setRangeRatio(float value) {
        putFloat(KEY_RANGE_RATIO, clamp(value, 0.5f, 2f));
    }

    static String motionType() {
        return prefString(KEY_MOTION, "SPRING_DOWN");
    }

    static void setMotionType(String value) {
        putString(KEY_MOTION, value);
    }

    static String footPrint() {
        return prefString(KEY_FOOT_PRINT, "CAT");
    }

    static void setFootPrint(String value) {
        putString(KEY_FOOT_PRINT, value);
    }

    static int[] customPalette() {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs == null) return new int[]{0xFF00E5FF, 0xFFFF007F};
        try {
            String raw = prefs.getString(KEY_CUSTOM_PALETTE, null);
            if (raw == null) return new int[]{0xFF00E5FF, 0xFFFF007F};
            org.json.JSONArray array = new org.json.JSONArray(raw);
            int[] out = new int[Math.min(array.length(), 8)];
            for (int i = 0; i < out.length; i++) out[i] = array.getInt(i);
            return out.length > 0 ? out : new int[]{0xFF00E5FF, 0xFFFF007F};
        } catch (Throwable ignored) {
            return new int[]{0xFF00E5FF, 0xFFFF007F};
        }
    }

    static void setCustomPalette(int[] colors) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs == null) return;
        try {
            org.json.JSONArray array = new org.json.JSONArray();
            for (int i = 0; i < Math.min(colors.length, 8); i++) array.put(colors[i]);
            prefs.edit().putString(KEY_CUSTOM_PALETTE, array.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    static float speedRatio() {
        return clamp(prefFloat(KEY_SPEED_RATIO, 1f), 0.5f, 2f);
    }

    static void setSpeedRatio(float value) {
        putFloat(KEY_SPEED_RATIO, clamp(value, 0.5f, 2f));
    }

    private static boolean safeBoolean(SharedPreferences prefs, String key, boolean fallback) {
        try {
            return prefs.getBoolean(key, fallback);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static String prefString(String key, String fallback) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs == null) return fallback;
        try {
            String value = prefs.getString(key, fallback);
            return value != null ? value : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static float prefFloat(String key, float fallback) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs == null) return fallback;
        try {
            return prefs.getFloat(key, fallback);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static void putBoolean(String key, boolean value) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs != null) prefs.edit().putBoolean(key, value).apply();
    }

    private static void putString(String key, String value) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs != null) prefs.edit().putString(key, value).apply();
    }

    private static void putFloat(String key, float value) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs != null) prefs.edit().putFloat(key, value).apply();
    }

    private static float clamp(float value, float min, float max) {
        if (value < min) return min;
        return Math.min(value, max);
    }

    // ---- touch dispatch ----

    static void onKeyboardTouch(View view, MotionEvent event, PerKeyBounds.Target resolvedTarget) {
        try {
            if (view == null || event == null) return;
            int action = event.getActionMasked();
            long now = SystemClock.uptimeMillis();
            if (action == MotionEvent.ACTION_POINTER_UP) {
                releaseMotion(event.getPointerId(event.getActionIndex()), now);
                return;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                releaseMotion(null, now);
                return;
            }
            if (action != MotionEvent.ACTION_DOWN
                    && action != MotionEvent.ACTION_POINTER_DOWN) return;
            if (view.getWidth() <= 0 || view.getHeight() <= 0) return;
            if (!isEnabled()) return;

            int index = event.getActionIndex();
            float x = event.getX(index);
            float y = event.getY(index);
            if (y < 0f || y > view.getHeight()) return;

            View host = view.getRootView();
            if (host == null) host = view;
            EffectsDrawable drawable = getOrAttach(host);
            if (drawable == null) return;
            syncHierarchyClipping(view);

            int[] kbLoc = new int[2];
            int[] hostLoc = new int[2];
            view.getLocationInWindow(kbLoc);
            host.getLocationInWindow(hostLoc);
            float offsetX = kbLoc[0] - hostLoc[0];
            float offsetY = kbLoc[1] - hostLoc[1];

            RectF kbRect = new RectF(offsetX, offsetY,
                    offsetX + view.getWidth(), offsetY + view.getHeight());
            drawable.spawn(
                    view, x, y, x + offsetX, y + offsetY, offsetX, offsetY, kbRect,
                    resolvedTarget != null ? resolvedTarget.bounds : null,
                    resolvedTarget != null ? resolvedTarget.entity : null);

            String motion = motionType().toUpperCase(Locale.ROOT);
            if (!"NONE".equals(motion) && resolvedTarget != null) {
                startMotion(view, event.getPointerId(index), motion, resolvedTarget, x, y, now);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Audition flash for the settings page, drawn on the given host view's overlay. */
    static void preview(View host) {
        try {
            if (host == null || host.getWidth() <= 0 || host.getHeight() <= 0) return;
            EffectsDrawable drawable = getOrAttach(host);
            if (drawable == null) return;
            float cx = host.getWidth() / 2f;
            float cy = host.getHeight() / 2f;
            RectF kbRect = new RectF(0, 0, host.getWidth(), host.getHeight());
            // Spawn with no keyboard view: skip per-key lookup by passing null view coords path.
            drawable.spawnPreview(cx, cy, kbRect);
        } catch (Throwable ignored) {
        }
    }

    private static final java.util.Map<View, Boolean> ORIGINAL_CLIP_CHILDREN =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.Map<View, Boolean> ORIGINAL_CLIP_TO_PADDING =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    /**
     * Unclips the keyboard body's ancestors up to the root view (mirrors the realOS hook's
     * hierarchy sync), so motion-transformed keys and board effects are not cut by
     * intermediate parents. Original flags are recorded once per ancestor.
     */
    private static void syncHierarchyClipping(View keyboardView) {
        try {
            View root = keyboardView.getRootView();
            View current = keyboardView;
            while (current != null) {
                if (!(current.getParent() instanceof ViewGroup)) break;
                ViewGroup group = (ViewGroup) current.getParent();
                synchronized (ORIGINAL_CLIP_CHILDREN) {
                    if (!ORIGINAL_CLIP_CHILDREN.containsKey(group)) {
                        ORIGINAL_CLIP_CHILDREN.put(group, group.getClipChildren());
                    }
                    if (!ORIGINAL_CLIP_TO_PADDING.containsKey(group)) {
                        ORIGINAL_CLIP_TO_PADDING.put(group, group.getClipToPadding());
                    }
                }
                group.setClipChildren(false);
                group.setClipToPadding(false);
                if (group == root) break;
                current = group;
            }
        } catch (Throwable ignored) {
        }
    }

    private static EffectsDrawable getOrAttach(View host) {
        EffectsDrawable drawable;
        synchronized (OVERLAYS) {
            drawable = OVERLAYS.get(host);
        }
        if (drawable == null) {
            drawable = new EffectsDrawable(host);
            synchronized (OVERLAYS) {
                OVERLAYS.put(host, drawable);
            }
            try {
                host.getOverlay().add(drawable);
            } catch (Throwable ignored) {
                return null;
            }
        }
        if (host.getWidth() > 0 && host.getHeight() > 0) {
            drawable.setBounds(0, 0, host.getWidth(), host.getHeight());
        }
        return drawable;
    }

    // ---- color helpers ----

    private static int pickColor(String presetKey) {
        int index = COLOR_COUNTER.getAndIncrement();
        int[] palette = paletteFor(presetKey);
        if (palette != null && palette.length > 0) {
            return palette[Math.floorMod(index, palette.length)];
        }
        float[] hsv = {(float) (Math.random() * 360f), 0.75f, 1f};
        return Color.HSVToColor(hsv);
    }

    private static int[] paletteFor(String presetKey) {
        if ("CUSTOM".equalsIgnoreCase(presetKey)) return customPalette();
        for (int i = 0; i < COLOR_PRESETS.length; i++) {
            if (COLOR_PRESETS[i].equalsIgnoreCase(presetKey)) return COLOR_VALUES[i];
        }
        return COLOR_VALUES[0];
    }

    private static int lighter(int color, float factor) {
        float inverse = 1f - factor;
        int r = clamp((int) (((Color.red(color) * inverse) / 255f + factor) * 255f), 0, 255);
        int g = clamp((int) (((Color.green(color) * inverse) / 255f + factor) * 255f), 0, 255);
        int b = clamp((int) (((Color.blue(color) * inverse) / 255f + factor) * 255f), 0, 255);
        return Color.argb(255, r, g, b);
    }

    private static float dp(float value, float density) {
        return (int) (value * density);
    }

    private static int clamp(int value, int min, int max) {
        if (value < min) return min;
        return Math.min(value, max);
    }

    private static float afSine(float linear) {
        return SINE.getInterpolation(linear);
    }

    private static float afDecel(float linear) {
        return DECEL.getInterpolation(linear);
    }

    private static int linearDecreaseAlpha(float af, int coefficient) {
        return clamp((int) ((1f - af) * coefficient), 0, 255);
    }

    private static int linearIncreaseAlpha(float af, int coefficient) {
        return clamp((int) (af * coefficient), 0, 255);
    }

    private static int blobSpreadAlpha(float af) {
        float t = af < 0.3f ? af / 0.3f : 1f - (af - 0.3f) / 0.7f;
        return clamp((int) (t * 255f), 0, 255);
    }

    private static int paintGunAlpha(float af) {
        if (af < 0.3f) return 255;
        float t = 1f - (af - 0.3f) / 0.7f;
        return clamp((int) (t * 255f), 0, 255);
    }

    // ---- embedded vector paths ----

    private static final Path[][] PAINT_GUN_CACHE = new Path[VectorPaths.PAINT_GUNS.length][];
    private static final Path[][] FOOT_PRINT_CACHE = new Path[VectorPaths.FOOT_PRINTS.length][];
    private static volatile android.graphics.Bitmap customFootPrintBitmap;

    private static float viewportOf(String entry) {
        int sep = entry.indexOf('|');
        try {
            return Float.parseFloat(entry.substring(0, sep));
        } catch (Throwable ignored) {
            return 1f;
        }
    }

    private static Path[] parsedPaths(String[] entries, int index) {
        Path[][] cache = entries == VectorPaths.PAINT_GUNS ? PAINT_GUN_CACHE : FOOT_PRINT_CACHE;
        Path[] hit = cache[index];
        if (hit != null) return hit;
        try {
            String[] parts = entries[index].split("\\|", -1);
            Path[] parsed = new Path[Math.max(0, parts.length - 2)];
            for (int i = 2; i < parts.length; i++) {
                parsed[i - 2] = parseSvgPath(parts[i]);
            }
            cache[index] = parsed;
            return parsed;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static android.graphics.Bitmap loadCustomFootPrint() {
        if (customFootPrintBitmap != null) return customFootPrintBitmap;
        try {
            android.content.Context context = KeyboardEntry.context();
            if (context == null) return null;
            java.io.File file = new java.io.File(context.getCacheDir(), KEY_CUSTOM_FOOTPRINT_FILE);
            if (!file.exists()) return null;
            android.graphics.Bitmap bitmap = decodeCustomFootPrintFile(file);
            customFootPrintBitmap = bitmap;
            return bitmap;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static void invalidateCustomFootPrint() {
        customFootPrintBitmap = null;
    }

    static void setCustomFootPrintBitmap(android.graphics.Bitmap bitmap) {
        customFootPrintBitmap = bitmap;
    }

    /** Decodes the custom icon at a capped size; the footprint is drawn small regardless. */
    static android.graphics.Bitmap decodeCustomFootPrintFile(java.io.File file) {
        try {
            android.graphics.BitmapFactory.Options bounds = new android.graphics.BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            android.graphics.BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            int sample = 1;
            while (maxDim / sample > 512) sample *= 2;
            android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
            options.inSampleSize = sample;
            return android.graphics.BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Minimal SVG path parser for the embedded icon data (M/L/H/V/C/S/Q/T/Z). */
    private static Path parseSvgPath(String data) {
        Path path = new Path();
        int[] pos = {0};
        char command = 0;
        float curX = 0;
        float curY = 0;
        float startX = 0;
        float startY = 0;
        float prevCubicX = 0;
        float prevCubicY = 0;
        float prevQuadX = 0;
        float prevQuadY = 0;
        boolean hasPrevCubic = false;
        boolean hasPrevQuad = false;

        java.util.function.Supplier<Float> number = () -> {
            while (pos[0] < data.length()) {
                char c = data.charAt(pos[0]);
                if (c == ',' || c == ' ' || c == '\t' || c == '\n' || c == '\r') pos[0]++;
                else break;
            }
            int start = pos[0];
            if (pos[0] < data.length() && (data.charAt(pos[0]) == '-' || data.charAt(pos[0]) == '+')) pos[0]++;
            boolean seenDigit = false;
            while (pos[0] < data.length()) {
                char c = data.charAt(pos[0]);
                if (c >= '0' && c <= '9') {
                    seenDigit = true;
                    pos[0]++;
                } else if (c == '.') {
                    pos[0]++;
                } else {
                    break;
                }
            }
            if (!seenDigit && pos[0] == start) return 0f;
            try {
                return Float.parseFloat(data.substring(start, pos[0]));
            } catch (NumberFormatException e) {
                return 0f;
            }
        };

        while (pos[0] < data.length()) {
            char c = data.charAt(pos[0]);
            if (c == ',' || c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                pos[0]++;
                continue;
            }
            if (Character.isLetter(c)) {
                command = c;
                pos[0]++;
                if (command == 'Z' || command == 'z') {
                    path.close();
                    curX = startX;
                    curY = startY;
                    hasPrevCubic = false;
                    hasPrevQuad = false;
                    continue;
                }
            }
            if (command == 0) break;
            boolean relative = Character.isLowerCase(command);
            char upper = Character.toUpperCase(command);
            switch (upper) {
                case 'M': {
                    float x = number.get();
                    float y = number.get();
                    if (relative) {
                        x += curX;
                        y += curY;
                    }
                    if (command == 'M' || command == 'm') {
                        // First pair after M is moveto; subsequent pairs are implicit lineto.
                        path.moveTo(x, y);
                        startX = x;
                        startY = y;
                        command = relative ? 'l' : 'L';
                    } else {
                        path.lineTo(x, y);
                    }
                    curX = x;
                    curY = y;
                    hasPrevCubic = false;
                    hasPrevQuad = false;
                    break;
                }
                case 'L': {
                    float x = number.get();
                    float y = number.get();
                    if (relative) {
                        x += curX;
                        y += curY;
                    }
                    path.lineTo(x, y);
                    curX = x;
                    curY = y;
                    hasPrevCubic = false;
                    hasPrevQuad = false;
                    break;
                }
                case 'H': {
                    float x = number.get();
                    if (relative) x += curX;
                    path.lineTo(x, curY);
                    curX = x;
                    hasPrevCubic = false;
                    hasPrevQuad = false;
                    break;
                }
                case 'V': {
                    float y = number.get();
                    if (relative) y += curY;
                    path.lineTo(curX, y);
                    curY = y;
                    hasPrevCubic = false;
                    hasPrevQuad = false;
                    break;
                }
                case 'C': {
                    float x1 = number.get();
                    float y1 = number.get();
                    float x2 = number.get();
                    float y2 = number.get();
                    float x = number.get();
                    float y = number.get();
                    if (relative) {
                        x1 += curX;
                        y1 += curY;
                        x2 += curX;
                        y2 += curY;
                        x += curX;
                        y += curY;
                    }
                    path.cubicTo(x1, y1, x2, y2, x, y);
                    prevCubicX = x2;
                    prevCubicY = y2;
                    hasPrevCubic = true;
                    hasPrevQuad = false;
                    curX = x;
                    curY = y;
                    break;
                }
                case 'S': {
                    float x2 = number.get();
                    float y2 = number.get();
                    float x = number.get();
                    float y = number.get();
                    if (relative) {
                        x2 += curX;
                        y2 += curY;
                        x += curX;
                        y += curY;
                    }
                    float x1 = hasPrevCubic ? 2 * curX - prevCubicX : curX;
                    float y1 = hasPrevCubic ? 2 * curY - prevCubicY : curY;
                    path.cubicTo(x1, y1, x2, y2, x, y);
                    prevCubicX = x2;
                    prevCubicY = y2;
                    hasPrevCubic = true;
                    hasPrevQuad = false;
                    curX = x;
                    curY = y;
                    break;
                }
                case 'Q': {
                    float x1 = number.get();
                    float y1 = number.get();
                    float x = number.get();
                    float y = number.get();
                    if (relative) {
                        x1 += curX;
                        y1 += curY;
                        x += curX;
                        y += curY;
                    }
                    path.quadTo(x1, y1, x, y);
                    prevQuadX = x1;
                    prevQuadY = y1;
                    hasPrevQuad = true;
                    hasPrevCubic = false;
                    curX = x;
                    curY = y;
                    break;
                }
                case 'T': {
                    float x = number.get();
                    float y = number.get();
                    if (relative) {
                        x += curX;
                        y += curY;
                    }
                    float x1 = hasPrevQuad ? 2 * curX - prevQuadX : curX;
                    float y1 = hasPrevQuad ? 2 * curY - prevQuadY : curY;
                    path.quadTo(x1, y1, x, y);
                    prevQuadX = x1;
                    prevQuadY = y1;
                    hasPrevQuad = true;
                    hasPrevCubic = false;
                    curX = x;
                    curY = y;
                    break;
                }
                case 'A': {
                    // Arc: approximate with a straight line to the endpoint (unused by our data).
                    number.get();
                    number.get();
                    number.get();
                    number.get();
                    number.get();
                    float x = number.get();
                    float y = number.get();
                    if (relative) {
                        x += curX;
                        y += curY;
                    }
                    path.lineTo(x, y);
                    curX = x;
                    curY = y;
                    hasPrevCubic = false;
                    hasPrevQuad = false;
                    break;
                }
                default:
                    pos[0] = data.length();
                    break;
            }
        }
        return path;
    }

    private static float lerp(float from, float to, float fraction) {
        return from + (to - from) * fraction;
    }


    // ---- key motion (transforms applied inside the host per-key draw) ----

    private static final List<MotionFx> ACTIVE_MOTIONS = new ArrayList<>();
    private static final ThreadLocal<ArrayDeque<Integer>> DRAW_SAVES =
            ThreadLocal.withInitial(ArrayDeque::new);
    private static java.lang.ref.WeakReference<View> motionViewRef;
    private static boolean motionFramePosted;
    private static int motionRedrawFailureCount;

    /** Absolute motion lifetime, mirroring the realOS MOTION_MAX_LIFETIME_MS contract. */
    private static final long MOTION_MAX_LIFETIME_MS = 600L;

    /** Frame-start timestamp snapshot: prune, bake-skip and overlay partition share it so a
     * motion cannot expire mid-frame between the bake skip and the overlay redraw. */
    private static volatile long frameTimeMs;

    /** Consecutive frame redraw failures before live motions are abandoned. */
    private static final int MAX_MOTION_REDRAW_FAILURES = 8;

    private static final Runnable MOTION_FRAME = new Runnable() {
        @Override
        public void run() {
            motionFramePosted = false;
            View view = motionViewRef != null ? motionViewRef.get() : null;
            if (view == null) return;
            if (!view.isAttachedToWindow() || view.getWidth() <= 0 || view.getHeight() <= 0) {
                if (view.isAttachedToWindow()) view.invalidate();
                synchronized (ACTIVE_MOTIONS) {
                    ACTIVE_MOTIONS.clear();
                }
                motionRedrawFailureCount = 0;
                return;
            }
            long now = SystemClock.uptimeMillis();
            synchronized (ACTIVE_MOTIONS) {
                if (ACTIVE_MOTIONS.isEmpty()) {
                    motionRedrawFailureCount = 0;
                    return;
                }
                java.util.List<MotionFx> finished = new ArrayList<>();
                java.util.List<Object> finishedEntities = new ArrayList<>();
                for (MotionFx motion : ACTIVE_MOTIONS) {
                    motion.update(now);
                    if (now - motion.startMs > MOTION_MAX_LIFETIME_MS
                            || (motion.released && motion.atRest(now))) {
                        finished.add(motion);
                        finishedEntities.add(motion.entity);
                    }
                }
                ACTIVE_MOTIONS.removeAll(finished);
                for (Object entity : finishedEntities) {
                    PerKeyBounds.requestRedraw(view, entity);
                }
                if (ACTIVE_MOTIONS.isEmpty()) {
                    if (finishedEntities.isEmpty()) {
                        PerKeyBounds.requestRedraw(view, null);
                    }
                    try {
                        if (view.getParent() instanceof View) {
                            ((View) view.getParent()).invalidate();
                        }
                    } catch (Throwable ignored) {
                    }
                    motionRedrawFailureCount = 0;
                    return;
                }
                boolean anySuccess = false;
                for (MotionFx motion : ACTIVE_MOTIONS) {
                    if (PerKeyBounds.requestRedraw(view, motion.entity)) anySuccess = true;
                }
                if (!anySuccess) {
                    motionRedrawFailureCount++;
                    view.invalidate();
                    if (motionRedrawFailureCount < MAX_MOTION_REDRAW_FAILURES) {
                        scheduleMotionFrame(view);
                    } else {
                        ACTIVE_MOTIONS.clear();
                        motionRedrawFailureCount = 0;
                    }
                    return;
                }
                motionRedrawFailureCount = 0;
                scheduleMotionFrame(view);
            }
        }
    };

    /** Drops stale motions at frame start, before the bake. */
    public static void pruneAtFrameStart(View keyboardView) {
        pruneStaleMotions(keyboardView, SystemClock.uptimeMillis());
    }

    /** Clears the frame-time snapshot at the end of the host body draw. */
    public static void endDrawFrame() {
        frameTimeMs = 0;
    }

    private static void pruneStaleMotions(View view, long now) {
        if (view == null) return;
        frameTimeMs = now;
        java.util.List<MotionFx> drop = null;
        java.util.Map<MotionFx, Object> rebuiltCurrent = new java.util.IdentityHashMap<>();
        synchronized (ACTIVE_MOTIONS) {
            for (MotionFx motion : ACTIVE_MOTIONS) {
                if (!motion.isLive(now)) {
                    if (drop == null) drop = new ArrayList<>();
                    drop.add(motion);
                    continue;
                }
                Object current = PerKeyBounds.entityAt(view, motion.bounds.centerX(),
                        motion.bounds.centerY());
                if (current != null && current != motion.entity) {
                    if (PerKeyBounds.matchesBounds(current, motion.bounds)) {
                        // Same geometry, new instance: rebind so the shadow passes keep
                        // following and the finish repair finds the live entity.
                        motion.entity = current;
                    } else {
                        if (drop == null) drop = new ArrayList<>();
                        drop.add(motion);
                        rebuiltCurrent.put(motion, current);
                    }
                }
            }
            if (drop != null) ACTIVE_MOTIONS.removeAll(drop);
        }
        if (drop != null) {
            diagLogAlways("prune drop count=" + drop.size());
            for (MotionFx motion : drop) {
                Object current = rebuiltCurrent.get(motion);
                if (current != null) {
                    PerKeyBounds.requestRedraw(view, current);
                    continue;
                }
                // Expired motion: the layout may have been rebuilt too, so prefer the live
                // entity at the same geometry; fall back to a full buffer rebuild.
                Object live = PerKeyBounds.entityAt(view, motion.bounds.centerX(),
                        motion.bounds.centerY());
                if (live != null) {
                    PerKeyBounds.requestRedraw(view, live);
                } else {
                    PerKeyBounds.requestRedraw(view, motion.entity);
                    PerKeyBounds.requestFullRedraw(view);
                }
            }
        }
    }

    private static void scheduleMotionFrame(View view) {
        if (motionFramePosted || view == null) return;
        motionFramePosted = true;
        view.postOnAnimation(MOTION_FRAME);
    }

    private static void startMotion(View keyboardView, int pointerId, String type,
                                      PerKeyBounds.Target target, float localX, float localY, long now) {
        synchronized (ACTIVE_MOTIONS) {
            ACTIVE_MOTIONS.removeIf(motion -> motion.entity == target.entity);
            motionRedrawFailureCount = 0;
            MotionFx motion = new MotionFx(pointerId, target.entity, type,
                    new RectF(target.bounds), now);
            switch (type) {
                case "SPRING_DOWN":
                    motion.scaleX.setTarget(0.7f, now);
                    motion.scaleY.setTarget(0.7f, now);
                    break;
                case "SPRING_UP":
                    motion.scaleX.setTarget(1.3f, now);
                    motion.scaleY.setTarget(1.3f, now);
                    break;
                case "BOUNCE_UP":
                    motion.translationY.setTarget(-20f, now);
                    break;
                case "BOUNCE_TOUCH": {
                    float dx = target.bounds.centerX() - localX;
                    float dy = target.bounds.centerY() - localY;
                    float distance = (float) Math.hypot(dx, dy);
                    if (distance > 0.001f) {
                        float factor = 20f / distance;
                        motion.translationX.setTarget(dx * factor, now);
                        motion.translationY.setTarget(dy * factor, now);
                    }
                    break;
                }
                case "TILT":
                    motion.translationY.setTarget(-9f, now);
                    motion.rotation.setTarget(9f, now);
                    break;
                default:
                    return;
            }
            ACTIVE_MOTIONS.add(motion);
            diagLogAlways("motion start type=" + type);
        }
        motionViewRef = new java.lang.ref.WeakReference<>(keyboardView);
        scheduleMotionFrame(keyboardView);
    }

    private static void releaseMotion(Integer pointerId, long now) {
        List<MotionFx> targets = new ArrayList<>();
        synchronized (ACTIVE_MOTIONS) {
            for (MotionFx motion : ACTIVE_MOTIONS) {
                if (pointerId == null || motion.pointerId == pointerId) targets.add(motion);
            }
        }
        if (targets.isEmpty()) return;
        for (MotionFx motion : targets) {
            motion.released = true;
            motion.scaleX.setTarget(1f, now);
            motion.scaleY.setTarget(1f, now);
            motion.translationX.setTarget(0f, now);
            motion.translationY.setTarget(0f, now);
            motion.rotation.setTarget(0f, now);
        }
        View view = motionViewRef != null ? motionViewRef.get() : null;
        if (view != null) scheduleMotionFrame(view);
        scheduleSafetyRedraw(targets);
    }

    /**
     * Fallback redraw after release (repairs the key-disappears-after-press case).
     *
     * Waits one motion lifetime past release, then repaints the live entity at the motion
     * geometry; the layout may have rebuilt key objects, making the captured entity stale.
     */
    private static void scheduleSafetyRedraw(List<MotionFx> motions) {
        View view = motionViewRef != null ? motionViewRef.get() : null;
        if (view == null) return;
        for (MotionFx motion : motions) {
            Object oldEntity = motion.entity;
            RectF bounds = motion.bounds;
            view.postDelayed(() -> {
                View currentView = motionViewRef != null ? motionViewRef.get() : null;
                if (currentView == null) return;
                if (findMotion(oldEntity) != null) return;
                Object liveEntity = PerKeyBounds.entityAt(currentView,
                        bounds.centerX(), bounds.centerY());
                if (liveEntity != null && findMotion(liveEntity) != null) return;
                if (liveEntity != null) {
                    PerKeyBounds.requestRedraw(currentView, liveEntity);
                } else {
                    PerKeyBounds.requestRedraw(currentView, oldEntity);
                    PerKeyBounds.requestFullRedraw(currentView);
                }
            }, MOTION_MAX_LIFETIME_MS + 50L);
        }
    }

    private static final ThreadLocal<Integer> TRANSFORM_DEPTH = ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<Boolean> SHADOW_REENTRY = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<ArrayDeque<java.util.List<Object>>> SHADOW_ORIGINALS =
            ThreadLocal.withInitial(ArrayDeque::new);
    private static java.lang.ref.WeakReference<View> lastKeyboardView;

    /**
     * True during the buffer bake for a motion-active key (never during the screen redraw):
     * the injected head returns early so the at-rest face is not baked underneath the
     * transformed one.
     */
    static boolean shouldSkipBake(Object entity) {
        return !Boolean.TRUE.equals(SHADOW_REENTRY.get()) && findMotion(entity) != null;
    }

    /** Injected at the head of the host per-key draw; applies the motion transform. */
    static void beginKeyDraw(android.graphics.Canvas canvas, Object entity, View view) {
        try {
            if (view != null) lastKeyboardView = new java.lang.ref.WeakReference<>(view);
            int depth = TRANSFORM_DEPTH.get();
            if (depth > 0) {
                if (Boolean.TRUE.equals(SHADOW_REENTRY.get())) {
                    // Nested entry (shadow-pass redraw): the outer transform already applies.
                    TRANSFORM_DEPTH.set(depth + 1);
                    return;
                }
                // Leaked transform: a previous key's draw returned through a path the tail
                // injection does not cover, so its save is still on the canvas. Restore to
                // the outermost save instead of nesting forever (which both disables later
                // motions and distorts every following key in the frame).
                ArrayDeque<Integer> leaked = DRAW_SAVES.get();
                if (leaked != null && !leaked.isEmpty()) {
                    canvas.restoreToCount(leaked.peekLast());
                    leaked.clear();
                }
                TRANSFORM_DEPTH.set(0);
                depth = 0;
            }
            if (!Boolean.TRUE.equals(SHADOW_REENTRY.get())) {
                diagLog("bake", "beginKeyDraw bake-skip");
                // Bake pass into the host's shared offscreen buffer: transforming here clips
                // the scaled key against the buffer. The realOS hook skips the bake entirely
                // and applies the transform only on the screen canvas in the overlay pass.
                return;
            }
            MotionFx motion = findMotion(entity);
            if (motion == null) {
                diagLog("screen", "beginKeyDraw screen no-motion");
                return;
            }
            diagLog("screen", "beginKeyDraw screen apply identity=" + (motion.entity == entity));
            int saveCount = canvas.save();
            DRAW_SAVES.get().push(saveCount);
            TRANSFORM_DEPTH.set(1);
            RectF bounds = motion.bounds;
            float cx = bounds.centerX();
            float cy = bounds.centerY();
            long now = SystemClock.uptimeMillis();
            canvas.translate(motion.translationX.update(now), motion.translationY.update(now));
            canvas.translate(cx, cy);
            canvas.rotate(motion.rotation.update(now));
            canvas.scale(motion.scaleX.update(now), motion.scaleY.update(now));
            canvas.translate(-cx, -cy);
        } catch (Throwable ignored) {
        }
    }

    /** Injected before every return of the host per-key draw. */
    static void endKeyDraw(android.graphics.Canvas canvas) {
        try {
            int depth = TRANSFORM_DEPTH.get();
            if (depth <= 0) return;
            if (depth > 1) {
                TRANSFORM_DEPTH.set(depth - 1);
                return;
            }
            TRANSFORM_DEPTH.set(0);
            ArrayDeque<Integer> stack = DRAW_SAVES.get();
            if (stack != null && !stack.isEmpty()) {
                canvas.restoreToCount(stack.pop());
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Head of a native shadow pass: splits motion-active entities out of the list the host
     * proceeds with. Returns the (possibly filtered) list to draw natively.
     */
    static java.util.List<Object> beginShadowPass(android.graphics.Canvas canvas,
                                                    java.util.List<Object> entities,
                                                    boolean enabled, boolean isOverlay) {
        try {
            if (entities == null || Boolean.TRUE.equals(SHADOW_REENTRY.get())) return entities;
            synchronized (ACTIVE_MOTIONS) {
                if (ACTIVE_MOTIONS.isEmpty()) return entities;
            }
            // Pruning happens at the onDraw head (pruneAtFrameStart), before the bake: a
            // motion dropped here would already have skipped its bake this frame and would
            // leave a hole (the intermittent missing key background).
            java.util.List<Object> inactive = new ArrayList<>(entities.size());
            boolean anyActive = false;
            int activeCount = 0;
            for (Object entity : entities) {
                if (entity != null && findMotion(entity) != null) {
                    anyActive = true;
                    activeCount++;
                } else {
                    inactive.add(entity);
                }
            }
            diagLog("partition", "beginShadowPass total=" + entities.size()
                    + " active=" + activeCount + " overlay=" + isOverlay);
            if (!anyActive) return entities;
            SHADOW_ORIGINALS.get().push(new ArrayList<>(entities));
            return inactive;
        } catch (Throwable ignored) {
            return entities;
        }
    }

    /**
     * Tail of a native shadow pass: redraws each motion-active entity's shadow with the
     * motion transform applied (overlay pass also repaints the key face on screen first).
     */
    static void endShadowPass(android.graphics.Canvas canvas, boolean enabled, int isOverlay,
                                String className, String methodName) {
        try {
            if (Boolean.TRUE.equals(SHADOW_REENTRY.get())) return;
            ArrayDeque<java.util.List<Object>> originals = SHADOW_ORIGINALS.get();
            if (originals == null || originals.isEmpty()) return;
            java.util.List<Object> original = originals.pop();
            java.util.List<Object> active = new ArrayList<>();
            for (Object entity : original) {
                if (entity != null && findMotion(entity) != null) active.add(entity);
            }
            diagLog("endpass", "endShadowPass active=" + active.size() + " overlay=" + isOverlay);
            if (active.isEmpty()) return;

            View view = lastKeyboardView != null ? lastKeyboardView.get() : null;
            ClassLoader loader = view != null ? view.getClass().getClassLoader()
                    : KeyEffects.class.getClassLoader();
            java.lang.reflect.Method shadowMethod;
            try {
                shadowMethod = Class.forName(className, false, loader)
                        .getDeclaredMethod(methodName, android.graphics.Canvas.class,
                                java.util.List.class, boolean.class);
                shadowMethod.setAccessible(true);
            } catch (Throwable ignored) {
                return;
            }

            SHADOW_REENTRY.set(Boolean.TRUE);
            int outerSave = canvas.getSaveCount();
            try {
                for (Object entity : active) {
                    int entitySave = canvas.getSaveCount();
                    beginKeyDraw(canvas, entity, view);
                    try {
                        if (isOverlay != 0 && view != null) {
                            PerKeyBounds.requestKeyDraw(view, canvas, entity);
                        }
                        shadowMethod.invoke(null, canvas,
                                Collections.singletonList(entity), enabled);
                    } finally {
                        endKeyDraw(canvas);
                        // Per-entity hard reset: if the nested per-key draw leaked its
                        // transform (uncovered conditional exit), the next entity would
                        // otherwise inherit this entity's transform and move in sync with it.
                        try {
                            canvas.restoreToCount(entitySave);
                        } catch (Throwable ignored) {
                        }
                        TRANSFORM_DEPTH.set(0);
                        ArrayDeque<Integer> saves = DRAW_SAVES.get();
                        if (saves != null) saves.clear();
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                // Guarantee no transform leaks into the host's remaining pass draws: a nested
                // per-key draw that returns through an uncovered conditional exit leaves the
                // depth counter above zero and the canvas transformed.
                try {
                    canvas.restoreToCount(outerSave);
                } catch (Throwable ignored) {
                }
                TRANSFORM_DEPTH.set(0);
                ArrayDeque<Integer> saves = DRAW_SAVES.get();
                if (saves != null) saves.clear();
                SHADOW_REENTRY.set(Boolean.FALSE);
            }
        } catch (Throwable ignored) {
        }
    }

    private static MotionFx findMotion(Object entity) {
        if (entity == null) return null;
        long snapshot = frameTimeMs;
        long now = snapshot > 0 ? snapshot : SystemClock.uptimeMillis();
        synchronized (ACTIVE_MOTIONS) {
            for (MotionFx motion : ACTIVE_MOTIONS) {
                if (!motion.isLive(now)) continue;
                if (motion.entity == entity || PerKeyBounds.matchesBounds(entity, motion.bounds)) {
                    return motion;
                }
            }
        }
        return null;
    }

    /** Motion matching a key effect's spawn entity (no liveness filter, mirroring realOS). */
    private static MotionFx findMotionForEffect(Object entity) {
        if (entity == null) return null;
        synchronized (ACTIVE_MOTIONS) {
            for (MotionFx motion : ACTIVE_MOTIONS) {
                if (motion.entity == entity || PerKeyBounds.matchesBounds(entity, motion.bounds)) {
                    return motion;
                }
            }
        }
        return null;
    }

    /** Applies a motion's spring transform around the effect bounds center. */
    private static void applyEffectMotionTransform(android.graphics.Canvas canvas, MotionFx motion,
                                                   RectF bounds, long now) {
        float cx = bounds.centerX();
        float cy = bounds.centerY();
        canvas.translate(motion.translationX.update(now), motion.translationY.update(now));
        canvas.translate(cx, cy);
        canvas.rotate(motion.rotation.update(now));
        canvas.scale(motion.scaleX.update(now), motion.scaleY.update(now));
        canvas.translate(-cx, -cy);
    }

    /** Analytic underdamped spring, mirroring the realOS SpringValue. */
    private static final class SpringValue {
        private final float dampingRatio;
        private final float stiffness;
        private float value;
        private float velocity;
        private float target;
        private float startValue;
        private float startVelocity;
        private long startMs;

        SpringValue(float initial, float dampingRatio, float stiffness) {
            this.dampingRatio = dampingRatio;
            this.stiffness = stiffness;
            value = initial;
            target = initial;
            startValue = initial;
            startMs = SystemClock.uptimeMillis();
        }

        void setTarget(float newTarget, long nowMs) {
            update(nowMs);
            startValue = value;
            startVelocity = velocity;
            target = newTarget;
            startMs = nowMs;
        }

        float update(long nowMs) {
            float elapsed = Math.max(0L, nowMs - startMs) / 1000f;
            float omega0 = (float) Math.sqrt(stiffness);
            float decay = dampingRatio * omega0;
            float omegaD = omega0 * (float) Math.sqrt(1f - dampingRatio * dampingRatio);
            float displacement = startValue - target;
            float sineCoeff = (startVelocity + decay * displacement) / omegaD;
            double expTerm = Math.exp(-decay * elapsed);
            float cosTerm = (float) Math.cos(omegaD * elapsed);
            float sinTerm = (float) Math.sin(omegaD * elapsed);
            float inner = displacement * cosTerm + sineCoeff * sinTerm;
            value = target + (float) expTerm * inner;
            velocity = (float) expTerm * (-decay * inner
                    + (-displacement * omegaD * sinTerm + sineCoeff * omegaD * cosTerm));
            return value;
        }

        boolean atRest(long nowMs) {
            update(nowMs);
            return Math.abs(value - target) < 0.001f && Math.abs(velocity) < 0.01f;
        }
    }

    private static final class MotionFx {
        final int pointerId;
        Object entity;
        final String type;
        final RectF bounds;
        final long startMs;
        final SpringValue scaleX = new SpringValue(1f, 0.5f, 1500f);
        final SpringValue scaleY = new SpringValue(1f, 0.5f, 1500f);
        final SpringValue translationX = new SpringValue(0f, 0.5f, 1500f);
        final SpringValue translationY = new SpringValue(0f, 0.5f, 1500f);
        final SpringValue rotation = new SpringValue(0f, 0.2f, 1500f);
        boolean released;

        MotionFx(int pointerId, Object entity, String type, RectF bounds, long now) {
            this.pointerId = pointerId;
            this.entity = entity;
            this.type = type;
            this.bounds = bounds;
            this.startMs = now;
        }

        void update(long now) {
            scaleX.update(now);
            scaleY.update(now);
            translationX.update(now);
            translationY.update(now);
            rotation.update(now);
        }

        boolean atRest(long now) {
            return scaleX.atRest(now) && scaleY.atRest(now) && translationX.atRest(now)
                    && translationY.atRest(now) && rotation.atRest(now);
        }

        boolean isLive(long now) {
            if (now - startMs > MOTION_MAX_LIFETIME_MS) return false;
            return !released || !atRest(now);
        }
    }

    // ---- effect records ----

    private static final class BoardFx {
        String type;
        float originX;
        float originY;
        long startMs;
        long durationMs;
        int color;
        int color2;
        float alphaRatio;
        float rangeRatio;
        float density;
        float sparkDelta;
        float sparkFromRotate;
        BrownianMotion[] blobBrownian;
        float blobDotRadius;
        RectF outlineTarget;
        LinearGradient outlineShader;
        float outlineShaderWidth = -1f;
        int paintGunIndex;
        float paintGunSize;
        float paintGunRotation;
        int[] firePalette;
    }

    private static final class KeyFx {
        String type;
        RectF bounds;
        float originX;
        float originY;
        long startMs;
        long durationMs;
        int color;
        float alphaRatio;
        float rangeRatio;
        float density;
        float blobFMin;
        float blobPivotX;
        float blobPivotY;
        BrownianMotion[] blobBrownian;
        float sparkIS;
        float sparkFromRotate;
        RadialGradient blobShader;
        int footIconIndex;
        float footRotation;
        int footSizePx;
        Object motionEntity;
    }

    private static long boardDuration(String type) {
        switch (type) {
            case "RING_SPREAD": return 1800L;
            case "BLOB_SPREAD": return 1500L;
            case "BLOB": return 1500L;
            case "SPARK": return 2000L;
            case "SPARK_SPIN": return 2000L;
            case "OUTLINE": return 1000L;
            case "PAINT_GUN": return 2000L;
            case "FIRE_CRACKER": return 1500L;
            default: return 0L;
        }
    }

    private static long keyDuration(String type) {
        switch (type) {
            case "COLOR_FLASH": return 1000L;
            case "OUTLINE": return 1200L;
            case "BLOB": return 1200L;
            case "BLOB_SPREAD": return 1200L;
            case "SPARK_SPIN": return 1200L;
            case "FOOT_PRINT": return 2000L;
            default: return 0L;
        }
    }

    /** Overlay drawable holding board and key effects. */
    private static final class EffectsDrawable extends Drawable {

        private final View host;
        private final List<BoardFx> boardFx = new ArrayList<>();
        private final List<KeyFx> keyFx = new ArrayList<>();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clipPath = new Path();
        private final Path tempPath = new Path();
        private final RectF tempRect = new RectF();
        private final Matrix tempMatrix = new Matrix();
        private RectF clipRect = new RectF(0, 0, 0, 0);
        private static final int CORNER_SEGMENTS = 12;
        private static final float[] CORNER_UNIT = buildCornerUnit();

        private static float[] buildCornerUnit() {
            float[] unit = new float[(CORNER_SEGMENTS + 1) * 2];
            double n = 3.0;
            for (int i = 0; i <= CORNER_SEGMENTS; i++) {
                double u = (Math.PI / 2) * i / CORNER_SEGMENTS;
                unit[i * 2] = (float) Math.pow(Math.cos(u), 2.0 / n);
                unit[i * 2 + 1] = (float) Math.pow(Math.sin(u), 2.0 / n);
            }
            return unit;
        }
        private final Bitmap[] paintGunBitmaps =
                new Bitmap[VectorPaths.PAINT_GUNS.length];
        private Bitmap fireCrackerBitmap;
        private PorterDuffColorFilter paintGunFilter;
        private int paintGunFilterColor;
        private boolean animating;

        private final Runnable frameCallback = new Runnable() {
            @Override
            public void run() {
                if (!animating) return;
                invalidateSelf();
                if (hasActive(SystemClock.uptimeMillis())) {
                    host.postOnAnimation(this);
                } else {
                    animating = false;
                }
            }
        };

        EffectsDrawable(View host) {
            this.host = host;
        }

        /** Rasterizes one paint-gun vector at its intrinsic 100dp size, cached per index. */
        private Bitmap paintGunBitmap(int index) {
            Bitmap hit = paintGunBitmaps[index];
            if (hit != null) return hit;
            try {
                Path[] paths = parsedPaths(VectorPaths.PAINT_GUNS, index);
                if (paths == null) return null;
                float viewport = viewportOf(VectorPaths.PAINT_GUNS[index]);
                int intrinsic = Math.max(1, Math.round(
                        100f * host.getResources().getDisplayMetrics().density));
                Bitmap bitmap = Bitmap.createBitmap(intrinsic, intrinsic, Bitmap.Config.ARGB_8888);
                Canvas bitmapCanvas = new Canvas(bitmap);
                bitmapCanvas.scale(intrinsic / viewport, intrinsic / viewport);
                Paint rasterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                rasterPaint.setStyle(Paint.Style.FILL);
                rasterPaint.setColor(0xFF231815);
                for (Path path : paths) bitmapCanvas.drawPath(path, rasterPaint);
                paintGunBitmaps[index] = bitmap;
                return bitmap;
            } catch (Throwable ignored) {
                return null;
            }
        }

        /** Rasterizes the 6dp oval firecracker particle once, like the Samsung drawable. */
        private Bitmap fireCrackerBitmap() {
            if (fireCrackerBitmap != null) return fireCrackerBitmap;
            try {
                int size = Math.max(1, Math.round(
                        6f * host.getResources().getDisplayMetrics().density));
                Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
                Canvas bitmapCanvas = new Canvas(bitmap);
                Paint rasterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                rasterPaint.setStyle(Paint.Style.FILL);
                rasterPaint.setColor(Color.BLACK);
                bitmapCanvas.drawOval(0, 0, size, size, rasterPaint);
                fireCrackerBitmap = bitmap;
                return bitmap;
            } catch (Throwable ignored) {
                return null;
            }
        }

        private boolean hasActive(long now) {
            for (BoardFx fx : boardFx) if (now - fx.startMs <= fx.durationMs) return true;
            for (KeyFx fx : keyFx) if (now - fx.startMs <= fx.durationMs) return true;
            return false;
        }

        /**
         * Computes the IME clip bounds like the realOS drawable: toolbar top found by sibling
         * traversal (46dp fallback), bottom at the keyboard bottom or window bottom when
         * docked, full host width for standard layouts. Effects never draw above the toolbar.
         */
        private void updateImeBounds(View keyboardView, float offsetX, float offsetY, float density) {
            float kbW = keyboardView.getWidth();
            float kbH = keyboardView.getHeight();
            float hostW = host.getWidth();
            float hostH = host.getHeight();
            if (hostW <= 0 || hostH <= 0 || kbW <= 0 || kbH <= 0) {
                clipRect.set(offsetX, offsetY, offsetX + kbW, offsetY + kbH);
                buildClipPath(KeyboardEntry.getCornerRadiusDp() * density,
                        KeyboardEntry.getCornerRadiusDp() * density);
                return;
            }
            float kbLeft = offsetX;
            float kbTop = offsetY;
            float kbRight = kbLeft + kbW;
            float kbBottom = kbTop + kbH;

            float toolbarTop = kbTop;
            int[] locHost = new int[2];
            int[] locChild = new int[2];
            host.getLocationInWindow(locHost);
            View current = keyboardView;
            while (current != null && current != host) {
                if (!(current.getParent() instanceof ViewGroup)) break;
                ViewGroup parent = (ViewGroup) current.getParent();
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View child = parent.getChildAt(i);
                    if (child == current || child.getVisibility() != View.VISIBLE
                            || child.getHeight() <= 0) {
                        continue;
                    }
                    child.getLocationInWindow(locChild);
                    float childTop = locChild[1] - locHost[1];
                    float diff = kbTop - childTop;
                    if (diff > 0f && diff <= kbH * 0.65f && childTop < toolbarTop) {
                        toolbarTop = childTop;
                    }
                }
                current = parent;
            }
            if (toolbarTop >= kbTop) {
                toolbarTop = Math.max(0f, kbTop - 46f * density);
            }

            float distToBottom = hostH - kbBottom;
            boolean docked = distToBottom <= 120f * density;
            float imeBottom = docked ? hostH : kbBottom;

            float imeLeft;
            float imeRight;
            if (kbW >= hostW * 0.92f) {
                imeLeft = 0f;
                imeRight = hostW;
            } else {
                imeLeft = Math.max(0f, kbLeft);
                imeRight = Math.min(hostW, kbRight);
            }
            clipRect.set(imeLeft, toolbarTop, imeRight, imeBottom);
            float topRadius = KeyboardEntry.getCornerRadiusDp() * density;
            buildClipPath(topRadius, docked ? 0f : topRadius);
        }

        private void buildClipPath(float topRadius, float bottomRadius) {
            buildSmoothRoundRectPath(clipPath, clipRect.left, clipRect.top, clipRect.right,
                    clipRect.bottom, topRadius, topRadius, bottomRadius, bottomRadius);
        }

        /**
         * Smooth round rect matching the host panel corner (superellipse exponent 3, like the
         * realOS port of the host AGSL sdRoundRect); a circular arc would cut a lens notch.
         */
        private static void buildSmoothRoundRectPath(Path path, float l, float t, float r, float b,
                                                     float rTL, float rTR, float rBR, float rBL) {
            path.reset();
            path.moveTo(l + rTL, t);
            path.lineTo(r - rTR, t);
            addCornerArc(path, r - rTR, t + rTR, 1f, -1f, rTR, false);
            path.lineTo(r, b - rBR);
            addCornerArc(path, r - rBR, b - rBR, 1f, 1f, rBR, true);
            path.lineTo(l + rBL, b);
            addCornerArc(path, l + rBL, b - rBL, -1f, 1f, rBL, false);
            path.lineTo(l, t + rTL);
            addCornerArc(path, l + rTL, t + rTL, -1f, -1f, rTL, true);
            path.close();
        }

        private static void addCornerArc(Path path, float cx, float cy, float sx, float sy,
                                         float radius, boolean forward) {
            if (radius <= 0.01f) {
                path.lineTo(cx, cy);
                return;
            }
            for (int i = 0; i <= CORNER_SEGMENTS; i++) {
                int idx = forward ? i : CORNER_SEGMENTS - i;
                path.lineTo(cx + sx * radius * CORNER_UNIT[idx * 2],
                        cy + sy * radius * CORNER_UNIT[idx * 2 + 1]);
            }
        }

        void spawnPreview(float centerX, float centerY, RectF kbRect) {
            long now = SystemClock.uptimeMillis();
            float density = host.getResources().getDisplayMetrics().density;
            String preset = colorPreset();
            int color = pickColor(preset);
            clipRect.set(kbRect);
            float previewRadius = KeyboardEntry.getCornerRadiusDp() * density;
            float previewBottomRadius = kbRect.bottom >= host.getHeight() ? 0f : previewRadius;
            buildSmoothRoundRectPath(clipPath, clipRect.left, clipRect.top, clipRect.right,
                    clipRect.bottom, previewRadius, previewRadius,
                    previewBottomRadius, previewBottomRadius);
            spawnBoard("preview", centerX, centerY, kbRect, color, preset, density, now);
            float w = Math.min(kbRect.width() / 4f, 320f * density);
            float h = Math.min(kbRect.height() / 6f, 160f * density);
            RectF keyBounds = new RectF(centerX - w / 2, centerY - h / 2, centerX + w / 2, centerY + h / 2);
            spawnKey("preview", keyBounds, centerX, centerY, color, density, now);
            kick();
        }

        void spawn(View keyboardView, float localX, float localY,
                   float rootX, float rootY, float offsetX, float offsetY, RectF kbRect,
                   RectF exactBounds, Object motionEntity) {
            long now = SystemClock.uptimeMillis();
            float density = keyboardView.getResources().getDisplayMetrics().density;
            String preset = colorPreset();
            int color = pickColor(preset);
            updateImeBounds(keyboardView, offsetX, offsetY, density);

            spawnBoard(keyboardView, rootX, rootY, kbRect, color, preset, density, now,
                    localX, localY, offsetX, offsetY, exactBounds);
            RectF keyBounds = null;
            if (exactBounds != null) {
                keyBounds = new RectF(exactBounds);
                keyBounds.offset(offsetX, offsetY);
            } else if (keyboardView != null) {
                // Fail-closed like the realOS hook: no exact per-key rect, no key effect
                // (the estimate box is only used for whole-keyboard board sizing).
                RectF exact = PerKeyBounds.boundsFor(keyboardView, localX, localY);
                if (exact != null) {
                    keyBounds = new RectF(exact);
                    keyBounds.offset(offsetX, offsetY);
                }
            }
            spawnKey((View) null, rootX, rootY, color, density, now,
                    localX, localY, offsetX, offsetY, keyBounds, motionEntity);
            kick();
        }

        private void kick() {
            if (!animating) {
                animating = true;
                host.postOnAnimation(frameCallback);
            }
            invalidateSelf();
        }

        private void spawnBoard(String ignored, float rootX, float rootY, RectF kbRect,
                                  int color, String preset, float density, long now) {
            spawnBoard((View) null, rootX, rootY, kbRect, color, preset, density, now, 0, 0, 0, 0, null);
        }

        private void spawnBoard(View keyboardView, float rootX, float rootY, RectF kbRect,
                                  int color, String preset, float density, long now,
                                  float localX, float localY, float offsetX, float offsetY,
                                  RectF exactBounds) {
            String type = boardType().toUpperCase(Locale.ROOT);
            if ("NONE".equals(type)) return;
            long duration = boardDuration(type);
            if (duration <= 0) return;
            BoardFx fx = new BoardFx();
            fx.type = type;
            fx.originX = rootX;
            fx.originY = rootY;
            fx.startMs = now;
            fx.durationMs = (long) (duration / speedRatio());
            fx.color = color;
            fx.color2 = pickColor(preset);
            fx.alphaRatio = alphaRatio();
            fx.rangeRatio = rangeRatio();
            fx.density = density;
            Random random = new Random(now ^ (long) (rootX * 1000));
            if ("SPARK".equals(type)) {
                fx.sparkDelta = random.nextFloat() * 90f;
                fx.sparkFromRotate = random.nextFloat() * 90f;
            } else if ("SPARK_SPIN".equals(type)) {
                fx.sparkDelta = random.nextFloat() * 360f;
                fx.sparkFromRotate = random.nextFloat() * 90f;
            }
            if ("PAINT_GUN".equals(type)) {
                fx.paintGunIndex = random.nextInt(VectorPaths.PAINT_GUNS.length);
                paintGunBitmap(fx.paintGunIndex);
                float scale = 0.3f + random.nextFloat() * 0.4f;
                fx.paintGunSize = Math.min(kbRect.width(), kbRect.height()) * scale * fx.rangeRatio;
                fx.paintGunRotation = -100f + random.nextFloat() * 200f;
                int[] palette = paletteFor(preset);
                if (palette != null && palette.length > 0) {
                    fx.color = palette[random.nextInt(palette.length)];
                }
            }
            if ("FIRE_CRACKER".equals(type)) {
                fireCrackerBitmap();
                fx.firePalette = paletteFor(preset);
                if (fx.firePalette != null && fx.firePalette.length > 0) {
                    fx.color = fx.firePalette[random.nextInt(fx.firePalette.length)];
                }
            }
            if ("OUTLINE".equals(type)) {
                RectF target = null;
                if (exactBounds != null) {
                    target = new RectF(exactBounds);
                    target.offset(offsetX, offsetY);
                } else if (keyboardView != null) {
                    RectF exact = PerKeyBounds.boundsFor(keyboardView, localX, localY);
                    if (exact != null) {
                        target = new RectF(exact);
                        target.offset(offsetX, offsetY);
                    }
                }
                if (target == null) return;
                fx.outlineTarget = target;
            }
            if ("BLOB_SPREAD".equals(type) || "BLOB".equals(type)) {
                boolean spread = "BLOB_SPREAD".equals(type);
                int count = spread ? 3 : 5;
                float motionScale = (spread ? 0.7f : 0.5f) * fx.rangeRatio;
                fx.blobDotRadius = Math.min(kbRect.width(), kbRect.height()) * 0.3f * fx.rangeRatio;
                fx.blobBrownian = new BrownianMotion[count];
                for (int i = 0; i < count; i++) {
                    fx.blobBrownian[i] = new BrownianMotion(
                            kbRect.width() * motionScale, kbRect.height() * motionScale, 0.2f);
                }
            }
            boardFx.add(fx);
        }

        private void spawnKey(String ignored, RectF bounds, float rootX, float rootY,
                                int color, float density, long now) {
            spawnKey((View) null, rootX, rootY, color, density, now, 0, 0, 0, 0, bounds, null);
        }

        private void spawnKey(View ignored, float rootX, float rootY, int color, float density, long now,
                                float localX, float localY, float offsetX, float offsetY, RectF bounds,
                                Object motionEntity) {
            String type = keyType().toUpperCase(Locale.ROOT);
            if ("NONE".equals(type)) return;
            long duration = keyDuration(type);
            if (duration <= 0 || bounds == null) return;
            KeyFx fx = new KeyFx();
            fx.type = type;
            fx.bounds = new RectF(bounds);
            fx.motionEntity = motionEntity;
            fx.originX = rootX;
            fx.originY = rootY;
            fx.startMs = now;
            fx.durationMs = (long) (duration / speedRatio());
            fx.color = color;
            fx.alphaRatio = alphaRatio();
            fx.rangeRatio = rangeRatio();
            fx.density = density;
            Random random = new Random(now ^ (long) (rootX * 7717));
            if ("BLOB".equals(type) || "BLOB_SPREAD".equals(type)) {
                boolean spread = "BLOB_SPREAD".equals(type);
                float dotScale = (spread ? 1.5f : 0.8f) * fx.rangeRatio;
                fx.blobFMin = Math.min(bounds.width(), bounds.height()) * dotScale;
                fx.blobPivotX = type.equals("BLOB")
                        ? bounds.width() / 4f + random.nextFloat() * bounds.width() / 12f : 0f;
                fx.blobPivotY = type.equals("BLOB")
                        ? bounds.height() / 4f + random.nextFloat() * bounds.height() / 12f : 0f;
                fx.blobBrownian = new BrownianMotion[5];
                for (int i = 0; i < 5; i++) {
                    fx.blobBrownian[i] = new BrownianMotion(
                            bounds.width() * 1.5f * fx.rangeRatio,
                            bounds.height() * 1.5f * fx.rangeRatio, 0.2f);
                }
                float r = Math.max(1f, fx.blobFMin);
                fx.blobShader = new RadialGradient(r / 2f, r / 2f, r,
                        new int[]{color, 0x00000000}, null, Shader.TileMode.CLAMP);
            }
            if ("SPARK_SPIN".equals(type)) {
                fx.sparkIS = random.nextFloat() * 150f;
                fx.sparkFromRotate = random.nextFloat() * 90f;
            }
            if ("FOOT_PRINT".equals(type)) {
                String icon = footPrint();
                fx.footIconIndex = -1;
                for (int i = 0; i < FOOTPRINT_KEYS.length; i++) {
                    if (FOOTPRINT_KEYS[i].equalsIgnoreCase(icon)) {
                        fx.footIconIndex = i;
                        break;
                    }
                }
                if (fx.footIconIndex < 0) fx.footIconIndex = 0;
                fx.footRotation = -30f + random.nextFloat() * 60f;
                fx.footSizePx = Math.max(1, (int) (Math.min(bounds.width(), bounds.height()) * 0.75f));
            }
            keyFx.add(fx);
        }

        @Override
        public void draw(Canvas canvas) {
            long now = SystemClock.uptimeMillis();
            boardFx.removeIf(fx -> now - fx.startMs > fx.durationMs);
            keyFx.removeIf(fx -> now - fx.startMs > fx.durationMs);
            if (boardFx.isEmpty() && keyFx.isEmpty()) return;
            if (clipRect.width() <= 0 || clipRect.height() <= 0) return;

            int save = canvas.save();
            canvas.clipPath(clipPath);
            for (int i = 0; i < boardFx.size(); i++) {
                BoardFx fx = boardFx.get(i);
                float progress = Math.min(1f, (now - fx.startMs) / (float) fx.durationMs);
                drawBoard(canvas, fx, progress, now);
            }
            for (int i = 0; i < keyFx.size(); i++) {
                KeyFx fx = keyFx.get(i);
                float progress = Math.min(1f, (now - fx.startMs) / (float) fx.durationMs);
                drawKey(canvas, fx, progress, now);
            }
            canvas.restoreToCount(save);
        }

        private void drawBoard(Canvas canvas, BoardFx fx, float progress, long now) {
            if (fx.alphaRatio <= 0.001f) return;
            float af = afSine(progress);
            paint.setShader(null);
            switch (fx.type) {
                case "RING_SPREAD": {
                    float f = -0.64f + 1.28f * af;
                    float radius = Math.max(1f,
                            ((float) Math.hypot(clipRect.width(), clipRect.height()) / 2f) * fx.rangeRatio);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setShader(new RadialGradient(fx.originX, fx.originY, radius,
                            new int[]{0x00000000, fx.color, 0x00000000},
                            new float[]{0f, 0.35f + f, 0.64f + f}, Shader.TileMode.CLAMP));
                    paint.setAlpha(clamp((int) (linearDecreaseAlpha(af, 255) * fx.alphaRatio), 0, 255));
                    canvas.drawRect(clipRect, paint);
                    paint.setShader(null);
                    paint.setAlpha(255);
                    break;
                }
                case "BLOB":
                case "BLOB_SPREAD": {
                    boolean spread = "BLOB_SPREAD".equals(fx.type);
                    float r = fx.blobDotRadius;
                    float current = spread ? r / 3f + (r - r / 3f) * af : (1f - af) * r;
                    int alpha = clamp((int) ((spread ? blobSpreadAlpha(af)
                            : linearIncreaseAlpha(af, 255)) * fx.alphaRatio), 0, 255);
                    int saved = canvas.save();
                    canvas.translate(fx.originX - r / 4f,
                            fx.originY - (spread ? r / 3f : r / 4f));
                    paint.setStyle(Paint.Style.FILL);
                    paint.setShader(new RadialGradient(r / 2f, r / 2f, Math.max(1f, r),
                            new int[]{fx.color, 0x00000000}, null, Shader.TileMode.CLAMP));
                    paint.setAlpha(alpha);
                    for (int i = 0; i < fx.blobBrownian.length; i++) {
                        BrownianMotion motion = fx.blobBrownian[i];
                        motion.update();
                        int inner = canvas.save();
                        canvas.translate(motion.x, motion.y);
                        canvas.drawCircle(current / 2f, current / 2f, current, paint);
                        canvas.restoreToCount(inner);
                    }
                    canvas.restoreToCount(saved);
                    paint.setShader(null);
                    paint.setAlpha(255);
                    break;
                }
                case "SPARK":
                case "SPARK_SPIN": {
                    boolean spin = "SPARK_SPIN".equals(fx.type);
                    int alpha = clamp((int) (linearDecreaseAlpha(af, 125) * fx.alphaRatio), 0, 255);
                    float orbit = 100f * fx.density * fx.rangeRatio;
                    float currentRadius = af * orbit;
                    paint.setStyle(Paint.Style.FILL);
                    paint.setShader(new RadialGradient(fx.originX, fx.originY,
                            Math.max(1f, orbit),
                            new int[]{fx.color, 0x00000000}, null, Shader.TileMode.CLAMP));
                    paint.setAlpha(alpha);
                    float halfSide = lerp(30f, 15f, af) * fx.density;
                    float corner = 10f * fx.density;
                    int ix = Math.round(af * 360f);
                    float delta1 = spin ? fx.sparkDelta - ix : fx.sparkDelta;
                    float delta2 = spin ? 36f + fx.sparkDelta + ix : 36f + fx.sparkDelta;
                    drawSparkDots(canvas, fx.originX, fx.originY, currentRadius, delta1,
                            halfSide, corner, af, fx.sparkFromRotate);
                    drawSparkDots(canvas, fx.originX, fx.originY, currentRadius / 2f, delta2,
                            halfSide, corner, af, fx.sparkFromRotate);
                    paint.setShader(null);
                    paint.setAlpha(255);
                    break;
                }
                case "OUTLINE": {
                    if (fx.outlineTarget == null) return;
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeJoin(Paint.Join.ROUND);
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    paint.setStrokeWidth(Math.max(0f, af * 200f * fx.rangeRatio));
                    paint.setAlpha(clamp((int) (linearDecreaseAlpha(af, 255) * fx.alphaRatio), 0, 255));
                    float outlineWidth = Math.max(1f, clipRect.width());
                    if (fx.outlineShader == null || fx.outlineShaderWidth != outlineWidth) {
                        fx.outlineShader = new LinearGradient(0f, 0f, 0f, outlineWidth,
                                new int[]{fx.color, fx.color2}, null, Shader.TileMode.CLAMP);
                        fx.outlineShaderWidth = outlineWidth;
                    }
                    tempMatrix.reset();
                    tempMatrix.setRotate(af * 360f);
                    fx.outlineShader.setLocalMatrix(tempMatrix);
                    paint.setShader(fx.outlineShader);

                    Path path = new Path();
                    float radius = 8f * fx.density;
                    path.addRoundRect(fx.outlineTarget, radius, radius, Path.Direction.CW);
                    PathMeasure measure = new PathMeasure(path, false);
                    tempPath.reset();
                    measure.getSegment(0f, measure.getLength() * af, tempPath, true);
                    canvas.drawPath(tempPath, paint);
                    paint.setShader(null);
                    paint.setAlpha(255);
                    break;
                }
                case "PAINT_GUN": {
                    float t = Math.min(af * 5f, 1f);
                    float side = t * fx.paintGunSize;
                    if (side <= 0f) return;
                    int alpha = clamp((int) (paintGunAlpha(af) * fx.alphaRatio), 0, 255);
                    Bitmap bitmap = paintGunBitmap(fx.paintGunIndex);
                    int saved = canvas.save();
                    canvas.translate(fx.originX, fx.originY);
                    canvas.rotate(fx.paintGunRotation);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setShader(null);
                    paint.setAlpha(alpha);
                    if (bitmap != null) {
                        // Same pipeline as the realOS hook: intrinsic-size bitmap, SRC_IN tint,
                        // scaled into the square dest rect.
                        if (paintGunFilter == null || paintGunFilterColor != fx.color) {
                            paintGunFilter = new PorterDuffColorFilter(fx.color, PorterDuff.Mode.SRC_IN);
                            paintGunFilterColor = fx.color;
                        }
                        paint.setColorFilter(paintGunFilter);
                        float half = side / 2f;
                        tempRect.set(-half, -half, half, half);
                        canvas.drawBitmap(bitmap, null, tempRect, paint);
                        paint.setColorFilter(null);
                    } else {
                        Path[] paths = parsedPaths(VectorPaths.PAINT_GUNS, fx.paintGunIndex);
                        if (paths != null) {
                            float viewport = viewportOf(VectorPaths.PAINT_GUNS[fx.paintGunIndex]);
                            float scale = side / viewport;
                            canvas.scale(scale, scale);
                            canvas.translate(-viewport / 2f, -viewport / 2f);
                            paint.setColor(fx.color);
                            for (Path p : paths) canvas.drawPath(p, paint);
                        }
                    }
                    canvas.restoreToCount(saved);
                    paint.setAlpha(255);
                    break;
                }
                case "FIRE_CRACKER": {
                    float fuseRadius = af * 80f * fx.rangeRatio;
                    int alpha = clamp(
                            (int) (linearDecreaseAlpha(af, 175) * fx.alphaRatio), 0, 255);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setShader(null);
                    paint.setAlpha(alpha);
                    if (fuseRadius < 15f) {
                        paint.setColor(fx.color);
                        canvas.drawCircle(fx.originX, fx.originY,
                                Math.max(0f, fuseRadius), paint);
                    } else {
                        int[] palette = fx.firePalette != null && fx.firePalette.length > 0
                                ? fx.firePalette : new int[]{fx.color};
                        java.util.Random random = new java.util.Random();
                        Bitmap bitmap = fireCrackerBitmap();
                        if (bitmap != null) {
                            // Same transform as the realOS hook: rotate around (w/2, -fuse),
                            // then translate by (-w/2, fuse); particles orbit at fuse + half size.
                            int saved = canvas.save();
                            canvas.translate(fx.originX, fx.originY);
                            float halfW = bitmap.getWidth() / 2f;
                            for (int i = 0; i < 8; i++) {
                                paint.setColorFilter(new PorterDuffColorFilter(
                                        palette[random.nextInt(palette.length)], PorterDuff.Mode.SRC_IN));
                                Matrix matrix = new Matrix();
                                matrix.postRotate(i * 45f, halfW, -fuseRadius);
                                matrix.postTranslate(-halfW, fuseRadius);
                                canvas.drawBitmap(bitmap, matrix, paint);
                            }
                            paint.setColorFilter(null);
                            canvas.restoreToCount(saved);
                        } else {
                            float particle = 6f * fx.density;
                            for (int i = 0; i < 8; i++) {
                                paint.setColor(palette[random.nextInt(palette.length)]);
                                int saved = canvas.save();
                                canvas.translate(fx.originX, fx.originY);
                                canvas.rotate(i * 45f);
                                canvas.translate(0f, -fuseRadius);
                                canvas.drawOval(-particle / 2f, -particle / 2f,
                                        particle / 2f, particle / 2f, paint);
                                canvas.restoreToCount(saved);
                            }
                        }
                    }
                    paint.setAlpha(255);
                    break;
                }
                default:
                    break;
            }
        }

        private void drawSparkDots(Canvas canvas, float centerX, float centerY, float radius,
                                     float angleDelta, float halfSide, float corner,
                                     float af, float fromRotate) {
            for (int i = 0; i < 5; i++) {
                double angle = Math.toRadians(72f * i - angleDelta);
                float x = centerX + (float) (Math.cos(angle) * radius);
                float y = centerY + (float) (Math.sin(angle) * radius);
                int saved = canvas.save();
                canvas.rotate(af * 90f + fromRotate, x, y);
                tempRect.set(x - halfSide, y - halfSide, x + halfSide, y + halfSide);
                canvas.drawRoundRect(tempRect, corner, corner, paint);
                canvas.restoreToCount(saved);
            }
        }

        private void drawKey(Canvas canvas, KeyFx fx, float progress, long now) {
            if (fx.alphaRatio <= 0.001f) return;
            int saved = canvas.save();
            MotionFx effectMotion = findMotionForEffect(fx.motionEntity);
            if (effectMotion != null) {
                applyEffectMotionTransform(canvas, effectMotion, fx.bounds, now);
            }
            Path clip = new Path();
            float clipRadius = 8f * fx.density;
            clip.addRoundRect(fx.bounds, clipRadius, clipRadius, Path.Direction.CW);
            canvas.clipPath(clip);
            try {
                switch (fx.type) {
                    case "COLOR_FLASH": {
                        float af = afDecel(progress);
                        paint.setStyle(Paint.Style.FILL);
                        paint.setShader(null);
                        paint.setColor(fx.color);
                        paint.setAlpha(clamp(
                                (int) (linearDecreaseAlpha(af, 255) * fx.alphaRatio), 0, 255));
                        canvas.drawRect(fx.bounds, paint);
                        paint.setAlpha(255);
                        break;
                    }
                    case "OUTLINE": {
                        float af = afSine(progress);
                        float stroke = dp(6f, fx.density) * fx.rangeRatio;
                        float corner = dp(8f, fx.density);
                        float half = stroke * 0.5f;
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(stroke);
                        paint.setShader(null);
                        paint.setColor(fx.color);
                        paint.setAlpha(clamp(
                                (int) (linearDecreaseAlpha(af, 255) * fx.alphaRatio), 0, 255));
                        tempRect.set(
                                fx.bounds.left + half, fx.bounds.top + half,
                                fx.bounds.right - half, fx.bounds.bottom - half);
                        canvas.drawRoundRect(tempRect, corner, corner, paint);
                        paint.setAlpha(255);
                        break;
                    }
                    case "BLOB":
                    case "BLOB_SPREAD": {
                        boolean spread = "BLOB_SPREAD".equals(fx.type);
                        float af = afSine(progress);
                        int alphaCoef = spread ? 125 : 255;
                        int alpha = clamp(
                                (int) (linearDecreaseAlpha(af, alphaCoef) * fx.alphaRatio), 0, 255);
                        paint.setStyle(Paint.Style.FILL);
                        paint.setShader(null);
                        paint.setColor(lighter(fx.color, 0.3f));
                        paint.setAlpha(alpha);
                        canvas.drawRect(fx.bounds, paint);

                        float r = spread ? af * fx.blobFMin : (1f - af) * fx.blobFMin;
                        float tx = spread ? fx.originX : fx.bounds.left + fx.blobPivotX;
                        float ty = spread ? fx.originY : fx.bounds.top + fx.blobPivotY;
                        int innerSave = canvas.save();
                        canvas.translate(tx, ty);
                        paint.setShader(fx.blobShader);
                        paint.setAlpha(alpha);
                        for (int i = 0; i < fx.blobBrownian.length; i++) {
                            BrownianMotion motion = fx.blobBrownian[i];
                            motion.update();
                            int blobSave = canvas.save();
                            canvas.translate(motion.x, motion.y);
                            canvas.drawCircle(r / 2f, r / 2f, r, paint);
                            canvas.restoreToCount(blobSave);
                        }
                        canvas.restoreToCount(innerSave);
                        paint.setShader(null);
                        paint.setAlpha(255);
                        break;
                    }
                    case "SPARK_SPIN": {
                        float af = afSine(progress);
                        int bgAlpha = clamp(
                                (int) (linearDecreaseAlpha(af, 255) * fx.alphaRatio), 0, 255);
                        paint.setStyle(Paint.Style.FILL);
                        paint.setShader(null);
                        paint.setColor(lighter(fx.color, 0.3f));
                        paint.setAlpha(bgAlpha);
                        canvas.drawRect(fx.bounds, paint);

                        float w = fx.bounds.width();
                        float h = fx.bounds.height();
                        float hypot = (float) Math.hypot(w, h);
                        int sparkAlpha = clamp(
                                (int) (Math.round(255f + (0f - 255f) * af) * fx.alphaRatio), 0, 255);
                        paint.setShader(new RadialGradient(fx.originX, fx.originY,
                                Math.max(1f, hypot),
                                new int[]{fx.color, 0x00000000}, null, Shader.TileMode.CLAMP));
                        paint.setAlpha(sparkAlpha);
                        float animRadius = af * (hypot / 2f) * fx.rangeRatio;
                        int ix = Math.round(45f * af);
                        float fromHalf = Math.max(w, h) * 0.3f * fx.rangeRatio;
                        float halfSide = lerp(fromHalf, fromHalf * 0.5f, af);
                        float corner = 5f * fx.density;
                        drawKeySparkDots(canvas, fx, animRadius, fx.sparkIS - ix, halfSide, corner, af);
                        drawKeySparkDots(canvas, fx, animRadius / 2f, 60f + fx.sparkIS + ix, halfSide, corner, af);
                        paint.setShader(null);
                        paint.setAlpha(255);
                        break;
                    }
                    case "FOOT_PRINT": {
                        int alpha = clamp(
                                (int) (linearDecreaseAlpha(afSine(progress), 175) * fx.alphaRatio), 0, 255);
                        int footSave = canvas.save();
                        canvas.translate(fx.originX, fx.originY);
                        canvas.rotate(fx.footRotation);
                        boolean custom = fx.footIconIndex >= 0
                                && FOOTPRINT_KEYS[fx.footIconIndex].equals("CUSTOM");
                        if (custom) {
                            android.graphics.Bitmap bitmap = loadCustomFootPrint();
                            if (bitmap != null) {
                                paint.setShader(null);
                                paint.setColorFilter(null);
                                paint.setAlpha(alpha);
                                tempRect.set(-fx.footSizePx / 2f, -fx.footSizePx / 2f,
                                        fx.footSizePx / 2f, fx.footSizePx / 2f);
                                canvas.drawBitmap(bitmap, null, tempRect, paint);
                            }
                        } else if (fx.footIconIndex >= 0) {
                            Path[] paths = parsedPaths(VectorPaths.FOOT_PRINTS, fx.footIconIndex);
                            if (paths != null) {
                                float viewport = viewportOf(VectorPaths.FOOT_PRINTS[fx.footIconIndex]);
                                float scale = fx.footSizePx / viewport;
                                canvas.scale(scale, scale);
                                canvas.translate(-viewport / 2f, -viewport / 2f);
                                paint.setStyle(Paint.Style.FILL);
                                paint.setShader(null);
                                paint.setColor(fx.color);
                                paint.setAlpha(alpha);
                                for (Path p : paths) canvas.drawPath(p, paint);
                            }
                        }
                        canvas.restoreToCount(footSave);
                        paint.setAlpha(255);
                        break;
                    }
                    default:
                        break;
                }
            } finally {
                canvas.restoreToCount(saved);
            }
        }

        private void drawKeySparkDots(Canvas canvas, KeyFx fx, float radius, float angleDelta,
                                        float halfSide, float corner, float af) {
            for (int i = 0; i < 3; i++) {
                double angle = Math.toRadians(120f * i - angleDelta);
                float x = fx.originX + (float) (Math.cos(angle) * radius);
                float y = fx.originY + (float) (Math.sin(angle) * radius);
                int saved = canvas.save();
                canvas.rotate(af * 90f + fx.sparkFromRotate, x, y);
                tempRect.set(x - halfSide, y - halfSide, x + halfSide, y + halfSide);
                canvas.drawRoundRect(tempRect, corner, corner, paint);
                canvas.restoreToCount(saved);
            }
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
