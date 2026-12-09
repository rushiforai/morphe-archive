package io.github.sabopura.violatv.chat;

import android.annotation.SuppressLint;
import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature chat.mentions. Twitch marks "@you" in a message (its own check of the signed-in viewer) only by making
 * those letters bold. While the switch is on, a live message that names the viewer gets a faint red tint and a
 * red line on its left when its row is bound: Twitch's own mark of the viewer, or the viewer's user name or display
 * name (with or without @), or a name of the viewer's list. Twitch tells its chat connection who is signed in,
 * which is where the names come from; signed out (an anonymous "justinfan" viewer) only the list counts. The
 * viewer's own messages are never marked. With vibrating chosen, a message vibrates once, the first time it is
 * bound, if it was sent in the last half minute (so the chat's history and old rows scrolled back to stay quiet),
 * and no oftener than every two seconds.
 */
public final class Mentions {
    private static final int FEATURE = Features.CHAT_MENTIONS;
    /** How old (by its "tmi-sent-ts" tag) a message may be and still vibrate. */
    static final long RECENT_MS = 30_000;
    /** The least time between two vibrations. */
    static final long QUIET_MS = 2_000;
    static final long SHORT_MS = 60, LONG_MS = 300;
    private static final int REMEMBERED = 500;
    /** Messages that vibrated, by ID; the oldest let go first. */
    static final Map<String, Boolean> VIBRATED = Collections.synchronizedMap(new LinkedHashMap<String, Boolean>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > REMEMBERED;
        }
    });
    /** The signed-in viewer's user name and display name, plain; null signed out. */
    static volatile String login, displayName;
    static long lastVibration;

    private Mentions() {
    }

    /** Hook (SkipIf at the entry of the chat connection's setting of its user, which never skips): notes who it is. */
    public static boolean user(Object user) {
        try {
            String id = userIdOf(user);
            String name = loginOf(user);
            boolean signedIn = id != null && !"0".equals(id) && name != null && !name.startsWith("justinfan");
            login = signedIn ? ChatText.plain(name) : null;
            displayName = signedIn ? ChatText.plain(displayNameOf(user)) : null;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /**
     * Hook (ReplaceCalls of the regular row's own bind of its message, where the row is bound): binds, once, then
     * marks. An error of Twitch's own bind goes on to Twitch as it would without ViolaTV; one of the mark stops the
     * feature.
     */
    public static void bind(Object holder, Object item, boolean selected) {
        boolean bound = false;
        try {
            present(holder, item, selected);
            bound = true;
            // The same hook serves chat.message_menu (and through it chat.translate), which guards itself.
            MessageMenu.bound(holder, item);
            View row = itemView(holder);
            Object message = message(item);
            boolean mention = on() && message != null && mentions(message);
            if (row != null) RowPaint.mention(row, mention);
            if (mention && row != null) vibrate(row.getContext(), message, System.currentTimeMillis());
        } catch (Throwable error) {
            if (!bound) throw error;
            Guard.failed(FEATURE, error);
        }
    }

    /** The live message behind a row [item], or null for a row of another kind. */
    static Object message(Object item) {
        try {
            return messageOf(makerOf(item));
        } catch (ClassCastException notALiveMessage) {
            return null;
        }
    }

    /** Whether [message] names the viewer, and is not the viewer's own. */
    static boolean mentions(Object message) {
        Object sender = senderOf(message);
        return mentions(sender == null ? "" : ChatText.plain(usernameOf(sender)), tokensOf(message));
    }

    /** Whether a message from [from] (a plain user name) of [tokens] names the viewer, and is not the viewer's own; for chat.layers too. */
    static boolean mentions(String from, List<?> tokens) {
        String me = login;
        if (me != null && me.equals(from)) return false;
        if (me != null && ChatText.mentionsViewer(tokens)) return true;
        String text = ChatText.plain(ChatText.matched(tokens));
        if (me != null && ChatText.names(text, me)) return true;
        String shown = displayName;
        if (shown != null && !shown.isEmpty() && ChatText.names(text, shown)) return true;
        for (String name : Settings.words(Features.LIST_CHAT_MENTIONS_NAMES)) {
            if (ChatText.names(text, ChatText.plain(Settings.trim(name)))) return true;
        }
        return false;
    }

    /**
     * Vibrates once for [message], as chosen, if it is new: sent in the last [RECENT_MS], not vibrated for, and the last
     * vibration [QUIET_MS] ago. Twitch's manifest asks for VIBRATE (32.2.0, not 31.0.0), and the extension runs inside
     * Twitch: without it, nothing vibrates.
     */
    @SuppressLint("MissingPermission")
    static void vibrate(Context context, Object message, long now) {
        String choice = Settings.choice(Features.CHOICE_CHAT_MENTIONS_VIBRATE);
        long length = "short".equals(choice) ? SHORT_MS : "long".equals(choice) ? LONG_MS : 0;
        if (length == 0 || context == null || context.checkSelfPermission(Manifest.permission.VIBRATE) != PackageManager.PERMISSION_GRANTED) return;
        String id = idOf(message);
        long at = SentClock.sent(tagsOf(message));
        if (id == null || at < 0 || VIBRATED.containsKey(id)) return;
        // By Twitch's clock, learned from messages as they come: a phone set by hand minutes off still vibrates (QA
        // 1.1.0, Q6-R2-13). Until it is learned, by the phone's, and a mention left out is not marked as done.
        boolean known = SentClock.known();
        if (!SentClock.live(at, now, RECENT_MS)) {
            if (known) VIBRATED.put(id, Boolean.TRUE);
            return;
        }
        VIBRATED.put(id, Boolean.TRUE);
        synchronized (Mentions.class) {
            if (now - lastVibration < QUIET_MS) return;
            lastVibration = now;
        }
        Vibrator vibrator = context.getSystemService(Vibrator.class);
        if (vibrator != null) vibrator.vibrate(VibrationEffect.createOneShot(length, VibrationEffect.DEFAULT_AMPLITUDE));
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with the regular row's own bind of its message. */
    static void present(Object holder, Object item, boolean selected) {
    }

    /** A bridge: the patch fills this with a read of a row holder's view. */
    static View itemView(Object holder) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a row item's maker of its text (a lambda over the live message). */
    static Object makerOf(Object item) {
        return null;
    }

    /** A bridge: the patch fills this with a read of that lambda's live message (a cast that fails for other lambdas). */
    static Object messageOf(Object maker) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's ID. */
    static String idOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's tags. */
    static Map<?, ?> tagsOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's sender. */
    static Object senderOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's tokens. */
    static List<?> tokensOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's user name. */
    static String usernameOf(Object sender) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the signed-in user's ID ("0" signed out). */
    static String userIdOf(Object user) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the signed-in user's user name. */
    static String loginOf(Object user) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the signed-in user's display name. */
    static String displayNameOf(Object user) {
        return null;
    }
}
