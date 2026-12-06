package app.southstar21.extension.youtubemusic.notification;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.media.MediaMetadata;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Notification tweaks: the playback notification (and the media controls on the lock screen and
 * in quick settings) gets the repeat button where the like button was, and can leave out the
 * album art.
 * <p>
 * YouTube Music gives its media session a list of custom buttons (like, shuffle, repeat,
 * dislike...); the system shows the first ones that are switched on next to play/pause, previous
 * and next. The patch passes that list through {@link #customActions(List)} each time it's built.
 * Repeat is YouTube Music's own button, so pressing it works as in the app: off, all, one.
 * <p>
 * The album art reaches the system twice: in the session's metadata and as the notification's
 * large icon. Both go through this class. Without the art the system picks a color of its own
 * for the player (some phones a bright green), so the art is swapped for a plain picture in the
 * chosen color instead: the album's own color (picked from the art), black or dark grey.
 */
@SuppressWarnings("unused")
public final class NotificationTweaksPatch {
    private static final String LIKE = "thumbs_up_action";
    private static final String REPEAT = "loop_mode_action";

    private static final String[] ART_KEYS = {
            MediaMetadata.METADATA_KEY_ART,
            MediaMetadata.METADATA_KEY_ALBUM_ART,
            MediaMetadata.METADATA_KEY_DISPLAY_ICON,
    };
    private static final String[] ART_URI_KEYS = {
            MediaMetadata.METADATA_KEY_ART_URI,
            MediaMetadata.METADATA_KEY_ALBUM_ART_URI,
            MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI,
    };

    /** What shows instead of the art, in the menu's order. */
    public static final String[] ART_COLOR_NAMES = {"System", "Album color", "Black", "Dark grey"};
    /** The order the menu lists them in, by their stored value. */
    public static final int[] ART_COLOR_ORDER = {1, 2, 3, 0};
    private static final int ART_SYSTEM = 0, ART_ALBUM = 1, ART_BLACK = 2;
    private static final int DARK_GREY = 0xFF1C1C1E;
    /** The plain picture's size: small, but large enough for the system to sample it. */
    private static final int PLAIN_SIZE = 64;

    /** The last plain picture, and the art it was made for, so a song makes it once. */
    private static Bitmap plain;
    private static int plainColor;
    private static Bitmap plainFor;
    /** The color picked for the art last seen in the metadata (the large icon is the same art). */
    private static int albumColor = DARK_GREY;

    /** The method that gives a button's action name, per button class. */
    private static final Map<Class<?>, Method> idMethods = new HashMap<>();

    private NotificationTweaksPatch() {
    }

    /** The patch makes this return true. */
    public static boolean isIncluded() {
        return false;
    }

    /**
     * The name of the method that gives a button's action name ("thumbs_up_action"...). The patch
     * replaces this with the name it found where YouTube Music builds the buttons.
     */
    public static String actionNameMethod() {
        return "";
    }

    /**
     * Called by the patch with YouTube Music's list of custom buttons, in its order, before it
     * picks the ones that show. Returns the list to use: with repeat in like's place, if asked.
     */
    public static List<?> customActions(List<?> actions) {
        try {
            if (!isIncluded() || actions == null || !Settings.notificationRepeat()) return actions;
            int like = -1, repeat = -1;
            for (int i = 0; i < actions.size(); i++) {
                String name = actionName(actions.get(i));
                if (LIKE.equals(name)) like = i;
                else if (REPEAT.equals(name)) repeat = i;
            }
            if (like < 0 || repeat < 0) return actions;
            List<Object> reordered = new ArrayList<>(actions);
            Object repeatAction = reordered.remove(repeat);
            if (repeat < like) like--;
            reordered.set(like, repeatAction);
            return reordered;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Notification buttons", t);
            return actions;
        }
    }

    private static String actionName(Object action) {
        if (action == null) return null;
        Class<?> type = action.getClass();
        Method method = idMethods.get(type);
        if (method == null && !idMethods.containsKey(type)) {
            try {
                method = type.getMethod(actionNameMethod());
                if (method.getReturnType() != String.class) method = null;
            } catch (NoSuchMethodException e) {
                method = null;
            }
            idMethods.put(type, method);
        }
        if (method == null) return null;
        try {
            Object name = method.invoke(action);
            return name instanceof String ? (String) name : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Called by the patch with the metadata YouTube Music gives its media session. Without the
     * album art, if asked: the plain picture in its place (or nothing, for the system's own
     * look). The title, artist and duration stay.
     */
    public static MediaMetadata metadata(MediaMetadata metadata) {
        try {
            if (!isIncluded() || metadata == null || !Settings.notificationHideArt()) return metadata;
            Bitmap art = null;
            for (String key : ART_KEYS) {
                if (art == null && metadata.containsKey(key)) art = metadata.getBitmap(key);
            }
            Bitmap replacement = replacement(art);
            MediaMetadata.Builder builder = new MediaMetadata.Builder(metadata);
            for (String key : ART_KEYS) {
                if (metadata.containsKey(key) || replacement != null && !key.equals(MediaMetadata.METADATA_KEY_DISPLAY_ICON)) {
                    builder.putBitmap(key, replacement);
                }
            }
            for (String key : ART_URI_KEYS) {
                if (metadata.containsKey(key)) builder.putString(key, null);
            }
            return builder.build();
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Notification metadata", t);
            return metadata;
        }
    }

    /**
     * Called by the patch with the album art YouTube Music puts on the playback notification as
     * its large icon. The system shows it when the session has no art, so it's swapped too.
     */
    public static Bitmap largeIcon(Bitmap art) {
        try {
            if (!isIncluded() || !Settings.notificationHideArt()) return art;
            return replacement(art);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Notification art", t);
            return null;
        }
    }

    /** The plain picture for this art in the chosen color, or null for none (the system's look). */
    private static synchronized Bitmap replacement(Bitmap art) {
        int choice = Settings.notificationArtColor();
        if (choice == ART_SYSTEM) return null;
        int color;
        if (choice == ART_ALBUM) {
            if (art != null && art != plainFor && !art.isRecycled()) {
                albumColor = albumColor(art);
                plainFor = art;
            }
            color = albumColor;
        } else {
            color = choice == ART_BLACK ? Color.BLACK : DARK_GREY;
        }
        if (plain == null || plainColor != color) {
            Bitmap bitmap = Bitmap.createBitmap(PLAIN_SIZE, PLAIN_SIZE, Bitmap.Config.ARGB_8888);
            bitmap.eraseColor(color);
            plain = bitmap;
            plainColor = color;
        }
        return plain;
    }

    /**
     * The art's color: the average of its more colorful pixels (grey ones count for little),
     * darkened so white text stays readable on it, as the system does with album colors.
     */
    private static int albumColor(Bitmap art) {
        Bitmap small = Bitmap.createScaledBitmap(art, 24, 24, true);
        float[] hsv = new float[3];
        double r = 0, g = 0, b = 0, total = 0;
        for (int y = 0; y < small.getHeight(); y++) {
            for (int x = 0; x < small.getWidth(); x++) {
                int pixel = small.getPixel(x, y);
                Color.colorToHSV(pixel, hsv);
                // Colorful, not too dark: those carry the album's color.
                double weight = 0.05 + hsv[1] * hsv[1] * Math.min(1f, hsv[2] * 2f);
                r += Color.red(pixel) * weight;
                g += Color.green(pixel) * weight;
                b += Color.blue(pixel) * weight;
                total += weight;
            }
        }
        if (small != art) small.recycle();
        if (total <= 0) return DARK_GREY;
        int average = Color.rgb((int) (r / total), (int) (g / total), (int) (b / total));
        Color.colorToHSV(average, hsv);
        hsv[2] = Math.min(hsv[2], 0.38f);
        hsv[1] = Math.min(hsv[1], 0.75f);
        return Color.HSVToColor(hsv);
    }
}
