package io.github.sabopura.violatv.chat;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.danmaku.Danmaku;

/**
 * Feature chat.layers. In a fast live chat the same emotes and short cheers fill the rows, and the talk scrolls away
 * before it can be read. While the switch is on and the chat is fast (more than [FAST] live messages in the last
 * [WINDOW_MS], after the first [WINDOW_MS] of a channel), each message [LayerRule] finds a cheer is left out of
 * Twitch's rows and counted in the strip over the chat ([Strip]); the talk stays a row. It stops once [WINDOW_MS]
 * passed with no more than [FAST] in the [WINDOW_MS] before each message. With danmaku flying, only cheers accepted
 * by its filter fly. Other messages keep their row. The chat's history is neither counted nor left out: a message
 * sent more than [LIVE_MS] ago, and the batch
 * of recent messages Twitch adds as the chat (re)joins. Nor is a message the chat filters hide, and nothing is left
 * out while no strip can show (no live chat list of chat.streamer_notes on screen) and danmaku isn't flying.
 *
 * <p>It has no hook of its own: chat.filters' hooks call it as Twitch makes a row of a live message (on the main
 * thread, where Twitch takes each message in; it notes the message) and as Twitch hands the row to its list, alone
 * for a live message or in the batch of history (it decides there). A message comes once: a second row of it (two
 * chats on screen at once) is neither counted again nor treated otherwise than the first. A message left out still
 * goes to chat.search, which keeps it to be found. Everything here belongs to one channel (the messages' "room-id");
 * a message of another starts again. Off, it forgets everything and the strip goes.
 */
public final class Layers {
    private static final int FEATURE = Features.CHAT_LAYERS;
    static final long WINDOW_MS = 10_000;
    /** More than this many live messages in [WINDOW_MS] (two a second) is a chat too fast to read. */
    static final int FAST = 20;
    /** A message sent longer ago than this is the chat's history. */
    static final long LIVE_MS = 30_000;
    /** How many arrivals are counted: past [FAST] the count only has to be over it. */
    static final int ARRIVALS_KEPT = 200;
    private static final int REMEMBERED = 500;

    static final LayerRule RULE = new LayerRule();
    /** When the live messages of the last [WINDOW_MS] came. */
    static final ArrayDeque<Long> ARRIVED = new ArrayDeque<>();
    /** The channel, when its first message came, whether the chat is split now and when it was last fast. */
    static String room;
    static long since, lastFast;
    static boolean splitting;
    /** The live messages noted as Twitch made their rows, by ID, with when they came, until their rows are handed over. */
    static final Map<String, Noted> NOTED = bounded();
    /** Whether the row of each message decided was left out, by ID: a second row of it is treated the same. */
    static final Map<String, Boolean> DECIDED = bounded();
    /** The talk that stays off danmaku while the chat is split, by ID. */
    static final Map<String, Boolean> ROWS_ONLY = bounded();

    /** A live message as the rule reads it, and when it came. */
    static final class Noted {
        final LayerRule.Message message;
        final long at;

        Noted(LayerRule.Message message, long at) {
            this.message = message;
            this.at = at;
        }
    }

    private Layers() {
    }

    /** Shared hook (chat.filters', as Twitch makes a row of [message]): notes it. */
    static void message(Object message) {
        try {
            if (on()) note(message, System.currentTimeMillis());
            else if (room != null) forget();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Notes [message] at [now], when it is live (sent in the last [LIVE_MS]); another channel's starts again. */
    static void note(Object message, long now) {
        String id = ChatFilters.messageId(message);
        Map<?, ?> tags = ChatFilters.tagsOf(message);
        if (id == null || tags == null) return;
        String channel = LayerRule.tag(tags, "room-id");
        if (channel != null && !channel.equals(room)) {
            forget();
            room = channel;
            since = now;
        }
        long sent = SentClock.sent(tags);
        // By Twitch's clock: a phone set by hand minutes off still tells live from history (QA 1.1.0, Q6-R2-07).
        if (sent < 0 || !SentClock.live(sent, now, LIVE_MS)) return;
        Object sender = ChatFilters.sender(message);
        String user = ChatText.plain(sender == null ? null : ChatFilters.username(sender));
        NOTED.put(id, new Noted(new LayerRule.Message(tags, user, ChatFilters.tokens(message)), now));
    }

    /**
     * Decides for the live message of [id] noted as [noted]: it counts as an arrival and joins the waves, and while
     * the chat is split a cheer is left out (and true returned) when a strip can show or it flies, and talk is kept
     * off danmaku.
     */
    static boolean decide(String id, Noted noted) {
        arrived(noted.at);
        LayerRule.Cheer cheer = RULE.cheer(noted.message, noted.at);
        boolean fold = false;
        if (splitting && Danmaku.flying()) {
            fold = cheer != null && Danmaku.accepts(noted.message.tokens);
            if (!fold) ROWS_ONLY.put(id, Boolean.TRUE);
        } else if (splitting && cheer != null && Strip.canShow()) {
            Strip.count(cheer, noted.at);
            fold = true;
        }
        DECIDED.put(id, fold);
        return fold;
    }

    /** A live message came at [now]: the chat splits once it is fast, and stops after [WINDOW_MS] that are not. */
    static void arrived(long now) {
        while (!ARRIVED.isEmpty() && (now - ARRIVED.peekFirst() > WINDOW_MS || ARRIVED.size() >= ARRIVALS_KEPT)) ARRIVED.pollFirst();
        ARRIVED.addLast(now);
        if (ARRIVED.size() > FAST && now - since >= WINDOW_MS) {
            splitting = true;
            lastFast = now;
        } else if (splitting && now - lastFast >= WINDOW_MS) {
            splitting = false;
        }
    }

    /**
     * Shared hook (chat.filters', as Twitch hands the row [item] to its list: [live] alone, or in the batch of history):
     * whether the row is left out, its message counted in the strip (or flying alone, with danmaku on). Only a live
     * row is decided, once; the history's are let be.
     */
    static boolean folds(Object item, boolean live) {
        try {
            if (NOTED.isEmpty() && DECIDED.isEmpty()) return false;
            String id = ChatFilters.idOfRow(item);
            Noted noted = id == null ? null : NOTED.remove(id);
            if (!live || id == null || !on()) return false;
            Boolean before = DECIDED.get(id);
            boolean fold = before != null ? before : noted != null && decide(id, noted);
            if (fold) ChatSearch.rows(Collections.singletonList(item));
            return fold;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** From danmaku, before a live [message] flies: whether it flies (talk does not, while the chat is split). */
    public static boolean flies(Object message) {
        try {
            if (ROWS_ONLY.isEmpty()) return true;
            String id = ChatFilters.messageId(message);
            return id == null || !ROWS_ONLY.containsKey(id) || !on();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return true;
        }
    }

    /** Forgets the channel and everything counted, and empties the strip. */
    static void forget() {
        room = null;
        since = lastFast = 0;
        splitting = false;
        ARRIVED.clear();
        RULE.forget();
        NOTED.clear();
        DECIDED.clear();
        ROWS_ONLY.clear();
        Strip.forget();
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    private static <V> Map<String, V> bounded() {
        return Collections.synchronizedMap(new LinkedHashMap<String, V>() {
            @Override protected boolean removeEldestEntry(Map.Entry<String, V> eldest) {
                return size() > REMEMBERED;
            }
        });
    }

}
