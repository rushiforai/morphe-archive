package io.github.sabopura.violatv.danmaku;

import android.content.Context;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.sabopura.violatv.chat.ChatVerdicts;
import io.github.sabopura.violatv.chat.Layers;
import io.github.sabopura.violatv.chat.SentClock;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature E4. Twitch's live chat hands each new message to its chat list, and a video's chat replay shows the
 * comments of each second as the video reaches it. While the switch is on, each live message and each replayed
 * comment also flies across the player on screen from right to left (a layer drawn on the video's own view,
 * under Twitch's buttons and sheets, so Twitch's layout is left alone), with its emotes as images. A message
 * the chat filters hide (feature E3) does not fly; one they highlight flies in purple. While chat.layers splits a
 * fast chat, only its cheers fly, and the talk stays in the rows.
 */
public final class Danmaku {
    private static final int FEATURE = Features.DANMAKU_CHAT;
    /** A replayed comment more than this many seconds older than the newest one shown with it doesn't fly. */
    static final int STALE_SECONDS = 2;
    /**
     * The replay shows one second's comments at a time as the video plays (twice a second at double speed);
     * seconds handed over faster than this are the replay catching up (after a seek), not playing, and don't fly.
     */
    static final long CATCHING_UP_MILLIS = 300;
    /** The layer over the player now on screen, held until the player leaves (nothing else holds it before its first message). */
    private static volatile Layer current;
    /** When the replay last showed a second's comments, in uptime milliseconds. */
    private static long lastReplayed = Long.MIN_VALUE / 2;
    /** A live message sent longer ago than this (by Twitch's clock) is history, and doesn't fly. */
    static final long LIVE_MS = 30_000;
    /**
     * The IDs of the live messages flown last: a reply comes to the chat and again to its thread's screen, which
     * takes messages by the same method (QA 1.1.0, Q6-R2-52), and flies once.
     */
    private static final int FLOWN_KEPT = 300;
    static final Map<String, Boolean> FLOWN = new java.util.LinkedHashMap<String, Boolean>(64, 0.75f, false) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > FLOWN_KEPT;
        }
    };

    private Danmaku() {
    }

    /**
     * From the player's shared hooks: a player took its view in [theatre], the stream screen's video container. The
     * layer is laid there while danmaku is off too (it draws nothing until a message flies), so turning danmaku on,
     * in the settings or with the player's button, works at once.
     */
    public static void player(View player, ViewGroup theatre) {
        try {
            if (Guard.failed(FEATURE)) return;
            Layer old = current;
            current = new Layer(player, theatre);
            if (old != null) old.leave();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Hook (ReplaceCalls of the chat's taking in of a message): the chat takes it, once, then it flies. An error of
     * the chat's goes on to Twitch as it would without ViolaTV; one of the flight stops the feature.
     */
    public static void deliver(Object chat, Object message) {
        boolean given = false;
        try {
            give(chat, message);
            given = true;
            if (on()) fly(message);
        } catch (Throwable error) {
            if (!given) throw error;
            Guard.failed(FEATURE, error);
        }
    }

    /** Sends a live [message] across the layer on screen, unless the chat filters hide it. */
    static void fly(Object message) {
        Layer layer = current;
        if (layer == null) return;
        List<?> tokens;
        Object sender;
        try {
            tokens = tokens(message);
            sender = sender(message);
        } catch (ClassCastException notALiveMessage) {
            return;
        }
        if (!layersLetFly(message) || !fresh(tagsOf(message), System.currentTimeMillis())) return;
        send(layer, lineOf(tokens), ChatVerdicts.matched(tokens), sender == null ? null : username(sender), sender == null ? null : displayName(sender));
    }

    /**
     * Whether a live message with [tags] is new to danmaku at [now]: a reply thread's screen takes its old replies as
     * it opens (sent long ago: history), and each new reply both there and in the chat (one ID: it flew already).
     */
    static boolean fresh(Map<?, ?> tags, long now) {
        if (tags == null) return true;
        long sent = SentClock.sent(tags);
        if (sent >= 0 && !SentClock.live(sent, now, LIVE_MS)) return false;
        Object id = tags.get("id");
        if (id == null) return true;
        synchronized (FLOWN) {
            return FLOWN.put(String.valueOf(id), Boolean.TRUE) == null;
        }
    }

    /** Whether chat.layers lets [message] fly; a failure of it (its class failing to load) stops it alone, and the message flies. */
    private static boolean layersLetFly(Object message) {
        try {
            return Layers.flies(message);
        } catch (Throwable error) {
            Guard.failed(Features.CHAT_LAYERS, error);
            return true;
        }
    }

    /** Whether live messages fly now: danmaku is on, over a player on screen; for chat.layers. */
    public static boolean flying() {
        Layer layer = current;
        return on() && layer != null && layer.shown();
    }

    /** A cheer may lose its chat row only if this filter lets it fly. Use the same emote parsing as send. */
    public static boolean accepts(List<?> tokens) {
        String mode = Settings.choice(Features.CHOICE_DANMAKU_CHAT_FILTER);
        return CommentFilter.ALL.equals(mode) || CommentFilter.apply(lineOf(tokens), mode) != null;
    }

    /**
     * Sends [line] from [user] (shown as [name]) across [layer], unless it is empty, the chat filters hide it for
     * what it [says] (a censored word as itself, as the chat's own rows are matched; the line shows its stars), or
     * danmaku's comment filter drops it. When danmaku.translate is on, foreign messages are translated off-thread first.
     */
    private static void send(Layer layer, Line line, String says, String user, String name) {
        if (line.plain().isEmpty()) return;
        String verdict = ChatVerdicts.of(user, name, says);
        if (ChatVerdicts.HIDE.equals(verdict)) return;
        Line filtered = CommentFilter.apply(line, Settings.choice(Features.CHOICE_DANMAKU_CHAT_FILTER));
        if (filtered == null) return;
        boolean highlight = ChatVerdicts.HIGHLIGHT.equals(verdict);
        Line immediate = DanmakuTranslate.enabled() ? DanmakuTranslate.submit(layer, filtered, highlight) : filtered;
        if (immediate != null) layer.add(immediate, highlight);
    }

    /**
     * A live message from its tokens as Twitch prints them: each token's text as the chat shows it (words, mentions,
     * emote names, a censored word's stars; ChatVerdicts.text), and each Twitch emote as that emote. A link does not fly.
     */
    static Line lineOf(List<?> tokens) {
        Line line = new Line(images());
        if (tokens == null) return line.done();
        for (Object token : tokens) {
            String printed = String.valueOf(token);
            String text = printed.startsWith("UrlToken(") ? null : ChatVerdicts.text(token);
            if (text == null) continue;
            String emote = ChatVerdicts.emoteId(token);
            if (emote != null) line.twitch(text, emote);
            else line.text(text);
        }
        return line.done();
    }

    /** Hook (ReplaceCalls of the (List)ArrayList call where the chat replay makes the rows of a second's comments): they fly. */
    public static ArrayList<Object> replay(Object owner, List<Object> comments) {
        ArrayList<Object> rows = null;
        boolean read = false;
        try {
            rows = shown(owner, comments);
            read = true;
            if (on()) replayed(rows, SystemClock.uptimeMillis());
        } catch (Throwable error) {
            if (!read) throw error;
            Guard.failed(FEATURE, error);
        }
        return rows;
    }

    /** The replay shows [comments] at [now]: those of the second it plays fly, unless it is catching up. */
    static void replayed(List<Object> comments, long now) {
        boolean catchingUp = now - lastReplayed < CATCHING_UP_MILLIS;
        lastReplayed = now;
        Layer layer = current;
        if (layer == null || catchingUp || comments == null) return;
        int newest = Integer.MIN_VALUE;
        for (Object comment : comments) newest = Math.max(newest, offsetOf(comment));
        for (Object comment : comments) {
            if (offsetOf(comment) >= newest - STALE_SECONDS) flyComment(layer, comment);
        }
    }

    private static void flyComment(Layer layer, Object comment) {
        Object message = commentMessage(comment);
        String body = message == null ? null : commentBody(message);
        if (body == null) return;
        Object commenter = commenter(comment);
        Line line = new Line(images());
        Object emotes = commentEmotes(message);
        line.text(body, twitchEmotes(body, emotes instanceof List ? (List<?>) emotes : null));
        Line done = line.done();
        send(layer, done, done.plain(), commenter == null ? null : commenterName(commenter), commenter == null ? null : commenterDisplayName(commenter));
    }

    /**
     * The words of [body] that are Twitch emotes, to their images: [emotes] give each one's id and where it
     * starts (counted in characters as Twitch counts them, which can't split a word, so the word there is the emote).
     */
    static Map<String, String> twitchEmotes(String body, List<?> emotes) {
        Map<String, String> found = new HashMap<>();
        if (emotes == null) return found;
        int characters = body.codePointCount(0, body.length());
        for (Object emote : emotes) {
            String id = emoteId(emote);
            int start = emoteStart(emote);
            if (id == null || start < 0 || start >= characters) continue;
            int at = body.offsetByCodePoints(0, start);
            int from = at, to = at;
            while (from > 0 && !Character.isWhitespace(body.charAt(from - 1))) from--;
            while (to < body.length() && !Character.isWhitespace(body.charAt(to))) to++;
            if (to > from) found.put(body.substring(from, to), String.format(Line.TWITCH, id));
        }
        return found;
    }

    /** Whether emotes fly as images: not while Twitch's own emotes are shown as text. */
    private static boolean images() {
        return !Settings.enabled(Features.CHAT_EMOTES_AS_TEXT);
    }

    /** From the player's danmaku button: saves the switch, and while off, the messages in flight leave the player. */
    static void turn(Context context, boolean on) {
        Settings.set(context, FEATURE, on);
        Layer layer = current;
        if (!on && layer != null) layer.clear();
    }

    /**
     * From the player's danmaku button, each frame: the player's controls it sits among show ([shown]) or not. The
     * messages fade while they show, over that player only (another player's controls leave its danmaku alone).
     */
    static void controls(View button, boolean shown) {
        if (Guard.failed(FEATURE)) return;
        try {
            Layer layer = current;
            if (layer != null) layer.controls(button, shown);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The player of [layer] left: forgets the layer, unless a newer one took its place. */
    static void left(Layer layer) {
        if (current == layer) current = null;
    }

    /** Whether [layer] is still the active layer on screen. */
    static boolean isCurrent(Layer layer) {
        return current == layer;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with the chat's taking in of a message. */
    static void give(Object chat, Object message) {
    }

    /** A bridge: the patch fills this with a read of a live message's tokens (a cast that fails for other messages). */
    static List<?> tokens(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's sender. */
    static Object sender(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's IRC tags. */
    static Map<?, ?> tagsOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's user name. */
    static String username(Object sender) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's display name. */
    static String displayName(Object sender) {
        return null;
    }

    /** A bridge: the patch fills this with the (List)ArrayList call the chat replay passes a second's comments through. */
    static ArrayList<Object> shown(Object owner, List<Object> comments) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a replay comment's place in the video, in seconds. */
    static int offsetOf(Object comment) {
        return 0;
    }

    /** A bridge: the patch fills this with a read of a replay comment's commenter. */
    static Object commenter(Object comment) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a replay comment's message. */
    static Object commentMessage(Object comment) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a replay message's body. */
    static String commentBody(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a replay message's Twitch emotes (a list of EmoticonModel). */
    static Object commentEmotes(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a commenter's user name. */
    static String commenterName(Object commenter) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a commenter's display name. */
    static String commenterDisplayName(Object commenter) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a Twitch emote's id. */
    static String emoteId(Object emote) {
        return null;
    }

    /** A bridge: the patch fills this with a read of where a Twitch emote starts in its message. */
    static int emoteStart(Object emote) {
        return -1;
    }
}
