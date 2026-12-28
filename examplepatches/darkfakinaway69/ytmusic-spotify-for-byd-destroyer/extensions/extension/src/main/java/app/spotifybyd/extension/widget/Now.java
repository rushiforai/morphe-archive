package app.spotifybyd.extension.widget;

import android.graphics.Bitmap;

import java.util.Collections;
import java.util.List;

/** What the widgets show: the song, the player's state, the lyrics, what comes next and the home page's covers. */
final class Now {
    static final int REPEAT_OFF = 0, REPEAT_ALL = 1, REPEAT_ONE = 2;

    /** Null: nothing has played yet. */
    String appName = "YouTube Music";
    String title;
    String artist = "";
    Bitmap cover;
    boolean playing;
    long duration;
    long position;

    /** Whether the music app offers these buttons now. */
    boolean canLike, canShuffle, canRepeat;
    boolean liked, shuffled;
    int repeat;

    List<Item> next = Collections.emptyList();
    List<Item> picks = Collections.emptyList();

    /** Null: none; then [lyricsNote] says why. */
    String[] lines;
    /** The line being sung (-1: none yet); [timed] false: the lyrics have no times, so no line is marked. */
    int line = -1;
    boolean timed;
    String lyricsNote;

    /** A song or playlist: from the queue ([queueId]), YouTube Music's home page ([video] / [list]), or Spotify ([mediaId]). */
    static final class Item {
        String title = "", subtitle = "", art, video, list, mediaId;
        long queueId = -1;

        boolean isList() {
            if (mediaId != null) return mediaId.contains(":playlist:") || mediaId.contains(":album:");
            return video == null;
        }
    }

    /** Covers by address; null while one is still loading (it asks for a redraw when it is there). */
    interface Covers {
        Bitmap get(String art);
    }
}
