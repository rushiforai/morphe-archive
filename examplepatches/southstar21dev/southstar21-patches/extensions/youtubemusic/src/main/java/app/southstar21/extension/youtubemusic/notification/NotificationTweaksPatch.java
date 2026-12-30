package app.southstar21.extension.youtubemusic.notification;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.util.Log;

import app.southstar21.extension.shared.settings.SystemColors;
import java.lang.ref.WeakReference;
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
 * chosen color instead: the album's own color (picked from the art), black or dark gray.
 * <p>
 * The art can also show on the lock screen, through a live wallpaper the patch adds: see
 * {@link LockScreenArt}.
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

    /** What shows instead of the art, by stored value (the menu lists them in ART_COLOR_ORDER). */
    public static final String[] ART_COLOR_NAMES = {"System", "Album color", "Black", "Dark gray"};
    /** The order the menu lists them in, by their stored value. */
    public static final int[] ART_COLOR_ORDER = {1, 2, 3, 0};
    private static final int ART_SYSTEM = 0, ART_ALBUM = 1, ART_BLACK = 2;
    private static final int DARK_GREY = SystemColors.GREY_DARK_CARD;
    /** The plain picture's size: small, but large enough for the system to sample it. */
    private static final int PLAIN_SIZE = 64;

    /** The last plain picture, and the art it was made for, so a song makes it once. */
    private static Bitmap plain;
    private static int plainColor;
    /** Weak: the art is YouTube Music's, and goes with its song. */
    private static WeakReference<Bitmap> plainFor = new WeakReference<>(null);
    /** The color picked for the art last seen in the metadata (the large icon is the same art). */
    private static int albumColor = DARK_GREY;

    /** The lock screen wallpaper's styles, by stored value. */
    public static final String[] LOCK_ART_STYLE_NAMES = LockScreenArt.STYLE_NAMES;
    /** The album art wallpaper's effects, by stored value. */
    public static final String[] LOCK_EFFECT_NAMES = WallpaperEffect.NAMES;

    /** The method that gives a button's action name, per button class (filled from the session's threads). */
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
        Method method;
        synchronized (idMethods) {
            method = idMethods.get(type);
            if (method == null && !idMethods.containsKey(type)) {
                try {
                    method = type.getMethod(actionNameMethod());
                    if (method.getReturnType() != String.class) method = null;
                } catch (NoSuchMethodException e) {
                    method = null;
                }
                idMethods.put(type, method);
            }
        }
        if (method == null) return null;
        try {
            Object name = method.invoke(action);
            return name instanceof String ? (String) name : null;
        } catch (Throwable t) {
            return null;
        }
    }

    // region The album art wallpaper, for the menu

    /** Whether the album art wallpaper is the lock screen's wallpaper now. */
    public static boolean lockWallpaperActive(Context context) {
        return LockScreenArt.isActive(context);
    }

    /** Opens the system's preview of the album art wallpaper, to set it. */
    public static void openLockWallpaper(Activity activity) {
        LockScreenArt.openChooser(activity);
    }

    /** Whether a picture is picked for when nothing plays. */
    public static boolean hasLockPicture(Context context) {
        return LockScreenArt.hasPicture(context);
    }

    /** Opens the photo picker for the picture shown when nothing plays. */
    public static void pickLockPicture(Activity activity) {
        LockScreenArt.pickPicture(activity);
    }

    /** Back to black when nothing plays. */
    public static void clearLockPicture(Context context) {
        LockScreenArt.clearPicture(context);
    }

    /** The picked picture's file, to bring it back if its removal is undone; null without one. */
    public static byte[] lockPictureBytes(Context context) {
        return LockScreenArt.pictureBytes(context);
    }

    /** Puts back a picture kept with {@link #lockPictureBytes}. */
    public static void restoreLockPicture(Context context, byte[] picture) {
        LockScreenArt.restorePicture(context, picture);
    }

    /** The menu's live picture of the lock screen with the album art wallpaper. */
    public static android.view.View lockPreview(Context context) {
        return new LockScreenPreview(context);
    }

    /** The style or the effect changed: draw again. */
    public static void lockWallpaperStyleChanged() {
        LockScreenArt.notifyChanged();
    }

    // endregion

    /** Called by the patch with the media session, right before its metadata. */
    public static void session(MediaSession session) {
        try {
            if (isIncluded()) LockScreenArt.session(session);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Notification session", t);
        }
    }

    /**
     * Called by the patch with the metadata YouTube Music gives its media session. Without the
     * album art, if asked: the plain picture in its place (or nothing, for the system's own
     * look). The title, artist and duration stay. The art as it came is the lock screen's.
     */
    public static MediaMetadata metadata(MediaMetadata metadata) {
        try {
            if (isIncluded()) LockScreenArt.metadata(metadata);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Lock screen art", t);
        }
        try {
            if (!isIncluded() || metadata == null || !Settings.notificationHideArt()) return metadata;
            Bitmap art = null;
            for (String key : ART_KEYS) {
                if (art == null && metadata.containsKey(key)) art = metadata.getBitmap(key);
            }
            Bitmap replacement = replacement(art, true);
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
            return replacement(art, false);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Notification art", t);
            return art;
        }
    }

    /**
     * The plain picture for this art in the chosen color, or null for none (the system's look).
     *
     * @param metadata whether the art is the session's, which tells the song's color (the large
     *                 icon is the same art, and may be missing while the session has it)
     */
    private static synchronized Bitmap replacement(Bitmap art, boolean metadata) {
        int choice = Settings.notificationArtColor();
        if (choice == ART_SYSTEM) return null;
        int color;
        if (choice == ART_ALBUM) {
            if (art == null ? metadata : art.isRecycled() && art != plainFor.get()) {
                // No art to pick from (yet): not the last song's color.
                albumColor = DARK_GREY;
                plainFor = new WeakReference<>(null);
            } else if (art != null && art != plainFor.get()) {
                albumColor = albumColor(art);
                plainFor = new WeakReference<>(art);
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
