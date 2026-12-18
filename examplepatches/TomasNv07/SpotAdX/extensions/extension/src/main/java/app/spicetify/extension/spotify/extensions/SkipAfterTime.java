package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.text.InputType;
import android.widget.LinearLayout;
import java.util.Collections;
import java.util.List;

/**
 * Skip After Timestamp, after Aimarekin's desktop extension: skips each song once it has played to the
 * time the user sets, in seconds or as a share of the song. As on desktop, a song already past the time
 * when it's set, or paused past it, plays on, and a song's menu can let it play once.
 */
final class SkipAfterTime extends Skips.Rule {
    static final String ID = "skip_after_time";
    /** "90" for seconds, "50%" for a share of the song, or "" for no time. */
    private static final String MARK = ID + ":mark";
    /** Desktop skips nothing in a song's first second; 3 keeps the engine from giving up in normal use. */
    private static final long LEAST_MILLIS = 3000;
    /** A time this close to the end is left to the song's own end, since a skip there could pass the next song. */
    private static final long END_MILLIS = 1500;

    SkipAfterTime() {
        super(ID, "Aimarekin/Aimarekins-Spicetify-Extensions/_dist/skip-after-timestamp.js", "Skip after timestamp",
                "Skip each song once it has played for as long as you set.", false);
    }

    @Override
    long skipAt(Context context, Esperanto.PlayerState state) {
        String mark = mark(context);
        if (mark.isEmpty()) return -1;
        long at;
        if (mark.endsWith("%")) {
            if (state.duration <= 0) return -1;
            at = state.duration * Long.parseLong(mark.substring(0, mark.length() - 1)) / 100;
        } else {
            at = Long.parseLong(mark) * 1000;
        }
        at = Math.max(at, LEAST_MILLIS);
        return state.duration > 0 && at >= state.duration - END_MILLIS ? -1 : at;
    }

    /** Keeps {@code text} as the time, such as 90, 1:30 or 50%, or none for 0. False when it's anything else. */
    static boolean save(Context context, String text) {
        String mark = text.replace(" ", "");
        if (!mark.matches("[1-9]\\d?%")) {
            long seconds = Skips.seconds(mark);
            if (seconds < 0) return false;
            mark = seconds == 0 ? "" : String.valueOf(seconds);
        }
        Extensions.preferences(context).edit().putString(MARK, mark).apply();
        return true;
    }

    private static String mark(Context context) {
        return Extensions.preferences(context).getString(MARK, "");
    }

    private static String shown(String mark) {
        if (mark.isEmpty()) return "Not set";
        return mark.endsWith("%") ? mark : Skips.time(Long.parseLong(mark));
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        Context context = rows.getContext();
        Skips.valueRow(rows, ID, "Skip after", "A time such as 90 or 1:30, or a share such as 50%. 0 for none.",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                () -> shown(mark(context)), text -> save(context, text));
    }

    @Override
    List<Action> trackActions(String uri) {
        Context context = Extensions.appContext();
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (context == null || state == null || !uri.equals(state.trackUri) || mark(context).isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.singletonList(new Action("Let this song play past " + shown(mark(context)), activity -> {
            Skips.spare();
            RandomSong.tell(activity, ID, "This song plays on");
        }));
    }
}
