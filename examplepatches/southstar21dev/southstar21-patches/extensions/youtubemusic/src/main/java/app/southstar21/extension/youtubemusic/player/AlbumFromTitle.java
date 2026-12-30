package app.southstar21.extension.youtubemusic.player;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.TextView;

import java.util.List;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Player tweaks: a tap on the full player's title opens the album, single or EP the song is from. It's
 * the command of Go to album in the song's own menu, which YouTube Music runs as its own. A finger held
 * on the title or drawn along it keeps what YouTube Music does then: to Android that's a click too.
 */
@SuppressWarnings("unused")
public final class AlbumFromTitle {
    /** What YouTube Music's ids of albums, singles and EPs start with. */
    private static final String ALBUM_ID = "MPREb_";

    private static final TitleTouch touch = new TitleTouch();
    /** What the menu calls opening the album of the song the title was last asked about, or null. */
    private static CharSequence opens;

    private AlbumFromTitle() {
    }

    /** Replaced by the patch: the items of a song's menu, or null. */
    public static List<?> menuItems(Object song) {
        return null;
    }

    /** Replaced by the patch: what a menu's item opens, or null. */
    public static Object itemCommand(Object item) {
        return null;
    }

    /** Replaced by the patch: the text of a menu's item, in the user's language, or null. */
    public static CharSequence itemText(Object item) {
        return null;
    }

    /**
     * Replaced by the patch: a command's browse id, or null if it isn't a browse command. The
     * other parameters are registers for the patch's code.
     */
    public static String browseId(Object command, Object unused, int unusedToo) {
        return null;
    }

    /**
     * Called by the patch as YouTube Music asks what the title of the song that's on opens. Returns
     * the command that opens its album, or null to leave the title as it is.
     */
    public static Object albumCommand(Object song) {
        opens = null;
        try {
            if (song == null || !Settings.titleOpensAlbum() || touch.standsBack()) return null;
            List<?> items = menuItems(song);
            if (items == null) return null;
            for (Object item : items) {
                Object command = item == null ? null : itemCommand(item);
                if (command != null && isAlbum(browseId(command, null, 0))) {
                    opens = itemText(item);
                    return command;
                }
            }
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Album from the title", t);
        }
        return null;
    }

    /**
     * Called by the patch after YouTube Music has set the title's description for TalkBack and whether
     * it can be tapped: the description names what a tap opens in the words of the song's menu.
     */
    public static void onTitle(TextView title) {
        try {
            if (title == null || !title.isClickable() || !Settings.titleOpensAlbum()) return;
            String label = label(title.getText(), opens);
            if (label != null) title.setContentDescription(label);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Album from the title, description", t);
        }
    }

    /** The title and what a tap on it does, or null to leave YouTube Music's description. */
    static String label(CharSequence title, CharSequence opens) {
        if (title == null || opens == null) return null;
        String name = title.toString().trim(), action = opens.toString().trim();
        return name.isEmpty() || action.isEmpty() ? null : name + ", " + action;
    }

    /** Called with each touch on the main layout, before YouTube Music sees it. */
    static void onTouch(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                Context context = Settings.context();
                if (context != null) touch.slop = ViewConfiguration.get(context).getScaledTouchSlop();
                touch.down(event.getEventTime(), event.getRawX(), event.getRawY());
                break;
            case MotionEvent.ACTION_UP:
                touch.move(event.getRawX(), event.getRawY(), event.getPointerCount());
                if (touch.up(event.getEventTime(), ViewConfiguration.getLongPressTimeout())) {
                    // Android posts the click while it hands out this event, so a message posted from
                    // the next one comes after it.
                    int gesture = touch.gesture();
                    Handler main = new Handler(Looper.getMainLooper());
                    main.post(() -> main.post(() -> touch.clicked(gesture)));
                }
                break;
            default:
                touch.move(event.getRawX(), event.getRawY(), event.getPointerCount());
        }
    }

    static boolean isAlbum(String browseId) {
        return browseId != null && browseId.startsWith(ALBUM_ID);
    }
}
