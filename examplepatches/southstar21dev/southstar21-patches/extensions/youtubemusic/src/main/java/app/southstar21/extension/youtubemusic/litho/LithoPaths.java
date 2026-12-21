package app.southstar21.extension.youtubemusic.litho;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Litho components by their path: the names (.eml) of the server-built components the patches
 * look for, kept in one place, and reading a component's path from its conversion context.
 * <p>
 * These names come with YouTube Music's server data, not with the app, so they can change
 * without an app update: a patch that stops finding one just stops changing that component.
 */
public final class LithoPaths {
    /** The buttons under the song (like, lyrics, save...). */
    public static final String VIDEO_ACTION_BAR = "video_action_bar.eml";
    /** The like button's animated icon. */
    public static final String ANIMATED_LIKE_ICON = "animated_like_icon.eml";
    /** The like and dislike pill under the song. */
    public static final String VIDEO_ACTION_BUTTON_PILL = "video_action_button_pill.eml";
    /** A Home shelf's header, with its title. */
    public static final String MUSIC_SHELF_HEADER = "music_shelf_header.eml";
    /** Home's speed dial, the grid of tiles at its top. */
    public static final String MUSIC_SPEED_DIAL_SHELF = "music_speed_dial_shelf.eml";
    /** Your downloads on Home. */
    public static final String MUSIC_DOWNLOADS_SHELF = "music_downloads_shelf.eml";
    /** The banner in Your downloads (Smart downloads' prompt). */
    public static final String MUSIC_COMPACT_BANNER = "music_compact_banner.eml";

    /** Each conversion context class's path field, or {@link Boolean#FALSE} for a class without one. */
    private static final Map<Class<?>, Object> PATH_FIELDS = new ConcurrentHashMap<>();

    private LithoPaths() {
    }

    /**
     * The component's path in its tree ("...|video_action_bar.eml|...", empty for a top
     * component), from its conversion context: the context's StringBuilder field, found once per
     * context class. Null when the context has no such field.
     */
    public static CharSequence path(Object context) throws IllegalAccessException {
        Class<?> type = context.getClass();
        Object found = PATH_FIELDS.get(type);
        if (found == null) {
            found = Boolean.FALSE;
            for (Field f : type.getDeclaredFields()) {
                if (f.getType() == StringBuilder.class) {
                    f.setAccessible(true);
                    found = f;
                    break;
                }
            }
            PATH_FIELDS.put(type, found);
        }
        return found instanceof Field ? (CharSequence) ((Field) found).get(context) : null;
    }
}
