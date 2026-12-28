package app.schweizerle.extension.beeper;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.util.Log;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.util.ArrayList;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Colors the rows of the chat list in the main color of each chat's profile picture.
 *
 * The row composable hands over the avatar URL of the chat ({@link #remember}) and then its
 * background color ({@link #tint}). Colors are computed once per picture from a tiny decode of
 * the avatar file and kept across starts, so later starts color every row right away.
 */
@SuppressWarnings("unused")
public final class RowTint {

    private static final String TAG = "SchweizerlePatches";
    private static final String CACHE_NAME = "schweizerle_row_palettes_v2";
    private static final long MIN_IMAGE_BYTES = 512;
    private static final int MAX_FOLDER_DEPTH = 4;
    private static final int DECODE_SIDE_PX = 24;
    private static final int GRID = 8;

    public static final float PRIMARY_VALUE = .91f;
    public static final float SECONDARY_VALUE = .80f;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    // Palette and row registrations belong to one Studio generation, on the main thread.
    static final class Palette {
        int primary, secondary;
        int readId, unreadId;
        long retryAt;
        ArrayList<Runnable> waiting;
    }
    private static final Palette THEME = new Palette();
    private static final Map<String, Palette> PALETTES = new HashMap<>();
    private static long indexedAt;
    private static Field avatarField, markedField, countField, mutedField;
    private static Class<?> modelClass;
    private static boolean clearIdle;
    private static float mix;
    private static final Executor DECODER = Executors.newSingleThreadExecutor();
    private static Map<String, File> filesByName;
    private static Boolean enabled;
    private static boolean usesPalette;
    private static float strength;
    private static Object pendingChat;
    private static SharedPreferences cache;

    static void resetSettings() {
        enabled = null;
        PALETTES.clear();
        THEME.readId = THEME.unreadId = 0;
        pendingChat = null;
    }

    private RowTint() {
    }

    /** Called with the chat of the row that is composed next. */
    public static void remember(Object chat) {
        AvatarBackdrop.inboxComposed();
        pendingChat = chat;
    }

    private static final String AVATAR_SCHEME = "mxc://";

    // 4.64.0 InboxChat. Read only the avatar model and three counters/flags. Neither
    // a message preview nor the last sender's picture participates in the palette.
    private static boolean bindFields(Object chat) {
        Class<?> type = chat.getClass();
        if (type != modelClass) {
            modelClass = type;
            avatarField = null;
            try {
                Field avatar = type.getDeclaredField("r");
                if (!avatar.getType().getName().startsWith("com.beeper.avatars.")) return false;
                markedField = type.getDeclaredField("s");
                countField = type.getDeclaredField("t");
                mutedField = type.getDeclaredField("x");
                markedField.setAccessible(true);
                countField.setAccessible(true);
                mutedField.setAccessible(true);
                avatar.setAccessible(true);
                avatarField = avatar;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                Log.w(TAG, "Inbox palette unavailable for this model");
            }
        }
        return avatarField != null;
    }

    private static String firstMediaUrl(Object model) throws IllegalAccessException {
        for (Field field : model.getClass().getDeclaredFields()) {
            if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            field.setAccessible(true);
            Object value = field.get(model);
            if (value instanceof String && ((String) value).startsWith(AVATAR_SCHEME)) {
                return (String) value;
            }
        }
        return null;
    }

    /** Invoked only for Settled, before Beeper animates the swipe action colour. */
    public static long settledColor(long original) {
        // Reads the settings. Beeper's own rows let the background through as well.
        isEnabled();
        return clearIdle ? 0L : original;
    }

    public static long tint(long color) {
        Object chat = pendingChat;
        pendingChat = null;
        boolean styled = isEnabled();
        boolean follow = clearIdle && InboxFlow.active();
        if (chat == null || (!styled && !follow)) return color;
        try {
            if (bindFields(chat)) {
                boolean unread = !mutedField.getBoolean(chat)
                        && (markedField.getBoolean(chat) || countField.getInt(chat) > 0);
                Object avatar = (usesPalette || follow) ? avatarField.get(chat) : null;
                String url = avatar == null ? null : firstMediaUrl(avatar);
                Palette palette = url == null ? THEME : paletteFor(url);
                if (follow) InboxFlow.remember(chat,palette);
                return styled ? RowGlass.marker(palette,strength,mix,unread) : color;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Keep the selected shape when an avatar is unavailable.
        }
        return styled ? RowGlass.marker(THEME, strength, mix, false) : color;
    }

    private static boolean isEnabled() {
        if (enabled == null) {
            SharedPreferences preferences = PatchSettings.preferences();
            if (preferences == null) {
                return false;
            }
            strength = preferences.getFloat(PatchSettings.KEY_LIST_TINT_STRENGTH, PatchSettings.DEFAULT_LIST_TINT_STRENGTH);
            String style = preferences.getString(PatchSettings.KEY_LIST_STYLE, PatchSettings.DEFAULT_LIST_STYLE);
            mix = Math.max(0, Math.min(1, preferences.getFloat(PatchSettings.KEY_PROFILE_MIX,
                    PatchSettings.DEFAULT_PROFILE_MIX)));
            clearIdle = PatchSettings.glassBars(preferences);
            usesPalette = mix > 0 && RowGlass.usesAvatar(style);
            enabled = !RowGlass.LIST_OFF.equals(style);
        }
        return enabled;
    }

    private static Palette paletteFor(String url) {
        Palette entry = PALETTES.computeIfAbsent(url, key -> new Palette());
        if (entry.primary != 0 || entry.waiting != null || SystemClock.uptimeMillis() < entry.retryAt) return entry;
        Context context = PatchSettings.application();
        if (context == null) return THEME;
        entry.waiting = new ArrayList<>();
        decode(context,url,entry,true);
        return entry;
    }

    private static void decode(Context context, String url, Palette entry, boolean retry) {
        DECODER.execute(() -> {
            int[] pair = null;
            try {
                if (cache == null) cache = context.getSharedPreferences(CACHE_NAME, Context.MODE_PRIVATE);
                long stored = cache.getLong(url,0L);
                if (stored != 0L) {
                    pair = new int[]{(int)(stored >>> 32), (int)stored};
                } else {
                    File file = fileFor(context,url);
                    if (file != null) pair = palette(file);
                    if (pair != null) cache.edit().putLong(url,
                            ((long) pair[0] << 32) | (pair[1] & 0xFFFFFFFFL)).apply();
                }
                if (pair != null) {
                    pair[0] = harmonize(pair[0], PRIMARY_VALUE);
                    pair[1] = harmonize(pair[1], SECONDARY_VALUE);
                }
            } catch (RuntimeException | OutOfMemoryError ignored) {
                pair = null;
            }
            int[] result = pair;
            MAIN.post(() -> {
                if (PALETTES.get(url) != entry) return;
                if (result == null && retry && !entry.waiting.isEmpty()) {
                    // Beeper may still be fetching the first portrait when it composes the row.
                    MAIN.postDelayed(() -> {
                        if (PALETTES.get(url) == entry) decode(context,url,entry,false);
                    }, 2600);
                    return;
                }
                ArrayList<Runnable> rows = entry.waiting;
                entry.waiting = null;
                if (result == null) {
                    entry.retryAt = SystemClock.uptimeMillis() + 30000;
                    // Next successful lookup must not reuse a row cached with a missing photo.
                    entry.readId = entry.unreadId = 0;
                    return;
                }
                entry.primary = result[0];
                entry.secondary = result[1];
                for (Runnable update : rows) {
                    try {
                        update.run();
                    } catch (RuntimeException ignored) {
                        // An old hardware display list may already have been discarded.
                    }
                }
                if (!rows.isEmpty() || InboxFlow.active()) AvatarBackdrop.invalidateInbox();
            });
        });
    }

    /** Only the cached avatar file named after the Matrix media id is considered. */
    private static File fileFor(Context context, String url) {
        Uri uri = Uri.parse(url);
        String name = uri.getLastPathSegment();
        if (name == null) {
            return null;
        }
        String key = name.toLowerCase(Locale.ROOT);
        File known = filesByName == null ? null : filesByName.get(key);
        if (known != null && known.isFile()) return known;
        if (filesByName == null || SystemClock.uptimeMillis()-indexedAt > 2400) {
            indexedAt = SystemClock.uptimeMillis();
            filesByName = new HashMap<>();
            index(new File(context.getCacheDir(), "avatars"), 0);
            index(new File(context.getFilesDir(), "avatars"), 0);
        }
        return filesByName.get(key);
    }

    /** Indexes every image-sized file by its name without the extension. */
    private static void index(File folder, int depth) {
        File[] children = folder.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            String name = child.getName().toLowerCase(Locale.ROOT);
            if (child.isDirectory()) {
                if (depth < MAX_FOLDER_DEPTH) {
                    index(child, depth + 1);
                }
            } else if (child.length() >= MIN_IMAGE_BYTES) {
                int dot = name.indexOf('.');
                String key = dot > 0 ? name.substring(0, dot) : name;
                // A disk cache entry has a small metadata file next to the data file; keep the larger.
                File known = filesByName.get(key);
                if (known == null || known.length() < child.length()) {
                    filesByName.put(key, child);
                }
            }
        }
    }

    /**
     * Every row gets the same brightness and at most a moderate saturation; only the hue comes from
     * the picture. Rows then read as one calm surface instead of a stripe of unrelated colors.
     */
    public static int harmonize(int color, float value) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[1] = Math.min(hsv[1] * 1.18f, .78f);
        hsv[2] = value;
        return Color.HSVToColor(hsv);
    }

    /** Only an 8 × 8 grid is used for colour selection. */
    private static int[] palette(File file) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = Math.max(1, Math.max(bounds.outWidth, bounds.outHeight) / DECODE_SIDE_PX);
        Bitmap bitmap = BitmapFactory.decodeFile(file.getPath(), options);
        if (bitmap == null) {
            return null;
        }
        Bitmap small = Bitmap.createScaledBitmap(bitmap, GRID, GRID, true);
        int[] pixels = new int[GRID*GRID];
        small.getPixels(pixels,0,GRID,0,0,GRID,GRID);
        if (small != bitmap) small.recycle();
        bitmap.recycle();
        return PortraitPalette.extract(pixels);
    }
}
