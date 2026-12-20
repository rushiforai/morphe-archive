package io.github.sabopura.violatv.chat;

import android.os.Looper;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.Reference;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.LongSupplier;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;

/**
 * Feature N5, recent messages. When the chat joins a channel and stays a moment, ViolaTV asks
 * recent-messages.robotty.de (a public service that keeps the last lines of channels' chat) for the channel's last
 * messages, off the main thread; the service is told only the channel's name. Twitch asks its own server for the
 * channel's history at the same time, and starts the live messages only once that answer is in: ViolaTV adds the
 * service's messages to that answer, so they take Twitch's own way for history. They show above Twitch's "New" line,
 * with the time they were sent, and features that follow live messages (danmaku) leave them. Twitch makes each one
 * from its chat server's line with the maker its reader of those lines keeps and the channel's properties, which the
 * server sends on joining. People you blocked and deleted messages are left out, and a message Twitch has is not
 * added twice. Twitch's answer waits for the service [PATIENCE] from the join at most (on a phone the channel's
 * live messages came only after that answer, so the wait loses none); a service that fails, is slow, or answers
 * something unreadable adds nothing. The service's newest messages can reach the chat live too, a moment after the
 * history, so for [REPEATS] after it added them to a part of the screen's chat ViolaTV leaves out a live message of
 * that part with the ID of one it added, where Twitch leaves out the messages of people you blocked. Other parts that
 * show the channel's live messages (with no history, or another) keep all of them.
 */
public final class RecentMessages {
    private static final int FEATURE = Features.CHAT_RECENT_MESSAGES;
    static final String SERVICE = "https://recent-messages.robotty.de/api/v2/recent-messages/";
    static final int LIMIT = 100;
    /** The most of the service's answer ViolaTV reads. */
    static final int MOST = 1 << 20;
    /** How long after the join Twitch's history waits for the service at most, in milliseconds. */
    static final long PATIENCE = 4000;
    /** How long after Twitch's history took the service's messages the live ones with their IDs are left out, in milliseconds. */
    static final long REPEATS = 10_000;
    /** Cooldown duration when recent-messages.robotty.de fails consecutively so stream switches never stall 4s per join. */
    static final long COOLDOWN_MS = 60_000L;
    static final int FAILURE_THRESHOLD = 2;
    static LongSupplier clock = SystemClock::elapsedRealtime;
    static int consecutiveFailures;
    static long cooldownUntil;
    /** A channel left sooner than this after joining (scrolled past) is not asked about, in milliseconds. */
    static long settle = 400;
    /** Each question on a thread of its own, so a slow one holds up no other. */
    static Executor io = Executors.newCachedThreadPool();
    /** Where a visit is let go once its time is up. */
    static Executor tidy = io;
    /** The channel the chat joined last, until its time is up. */
    static volatile Visit visit;
    /** The chat's reader of its server's lines, once it read one. */
    static volatile Reference<Object> reader;
    /** The latest channels' properties by channel name, as the server last sent their state. */
    static final Map<String, Object> STATES = new LinkedHashMap<String, Object>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
            return size() > 4;
        }
    };
    /** How many parts of the screen [PARTS] remembers. */
    static final int PARTS_KEPT = 8;
    /** The parts of the screen that started their chat last, each with its sources of history and of live messages (guarded by itself). */
    static final List<Part> PARTS = new ArrayList<>();
    /** The messages ViolaTV added to the histories of the channel the chat joined last, while their live repeats are left out. */
    static volatile Repeats repeats;
    /** Guards [visit]'s waits, [STATES] and each visit's lines; notified when any of them changes. */
    static final Object LOCK = new Object();

    private RecentMessages() {
    }

    /** A channel the chat joined: the service's lines once read. */
    static final class Visit {
        final Object channel;
        final String login;
        final long until;
        /** The service's lines (null when it gave none), once [read]. */
        List<String> lines;
        boolean read;
        /** Set when the chat joins another channel: the service is not asked, or its answer not waited for. */
        boolean left;
        /** The lines made into Twitch's messages, once a history needed them (guarded by the visit). */
        List<Object> ours;

        Visit(Object channel, String login) {
            this.channel = channel;
            this.login = login;
            this.until = now() + PATIENCE;
        }
    }

    /** A part of the screen's chat: the source of its history, and the source of its live messages. */
    static final class Part {
        final Reference<Object> history;
        final Reference<Object> live;

        Part(Object history, Object live) {
            this.history = new WeakReference<>(history);
            this.live = new WeakReference<>(live);
        }
    }

    /** The messages ViolaTV added to a channel's histories ([lists]), all of one [type]; made anew for each change. */
    static final class Repeats {
        final Object channel;
        final Class<?> type;
        final List<Added> lists;

        Repeats(Object channel, Class<?> type, List<Added> lists) {
            this.channel = channel;
            this.type = type;
            this.lists = lists;
        }
    }

    /** The IDs of the messages ViolaTV added to one part's history, and until when that part's live messages with them are left out. */
    static final class Added {
        final Reference<Object> live;
        final Set<String> ids;
        final long until;

        Added(Object live, Set<String> ids, long until) {
            this.live = new WeakReference<>(live);
            this.ids = ids;
            this.until = until;
        }
    }

    static long now() {
        return System.nanoTime() / 1_000_000;
    }

    static final class StatusException extends IOException {
        final int status;

        StatusException(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    private static boolean inCooldownLocked() {
        return cooldownUntil > 0 && clock.getAsLong() < cooldownUntil;
    }

    static void noteHostSuccess() {
        synchronized (LOCK) {
            consecutiveFailures = 0;
            cooldownUntil = 0;
        }
    }

    static void noteHostFailure() {
        synchronized (LOCK) {
            consecutiveFailures++;
            if (consecutiveFailures >= FAILURE_THRESHOLD) {
                cooldownUntil = clock.getAsLong() + COOLDOWN_MS;
            }
        }
    }

    /** Hook (SkipIf at the entry of the chat's join of a channel, which never skips): asks for the channel's last messages. */
    public static boolean join(Object channelInfo) {
        try {
            if (on()) {
                Object channel = tuidOf(channelInfo);
                String name = nameOf(channelInfo);
                if (channel == null || name == null || name.isEmpty()) return false;
                Visit now;
                synchronized (LOCK) {
                    // Another channel's repeats are no longer the chat's.
                    Repeats added = repeats;
                    if (added != null && !added.channel.equals(channel)) repeats = null;
                    Visit last = visit;
                    // Joined again while the visit lasts (it reconnected): one question will do.
                    if (last != null && last.channel.equals(channel) && now() < last.until) return false;
                    if (last != null) last.left = true;
                    if (inCooldownLocked()) {
                        visit = null;
                        LOCK.notifyAll();
                        return false;
                    }
                    now = new Visit(channel, name.toLowerCase(Locale.ROOT));
                    visit = now;
                    LOCK.notifyAll();
                }
                io.execute(() -> fetch(now));
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** Hook (SkipIf at the entry of the chat's reading of its server's line, which never skips): notes the reader. */
    public static boolean read(Object lineReader) {
        try {
            if (on() && (reader == null || reader.get() != lineReader)) {
                synchronized (LOCK) {
                    reader = new WeakReference<>(lineReader);
                    LOCK.notifyAll();
                }
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** Hook (ReplaceReturn of the channel properties' restrictions, read when the server sends the channel's state): notes them. */
    public static Object state(Object restrictions, Object properties) {
        try {
            if (on()) {
                Object channel = channelOf(properties);
                String name = channel == null ? null : channelNameOf(channel);
                if (name != null) {
                    synchronized (LOCK) {
                        STATES.put(name.toLowerCase(Locale.ROOT), properties);
                        LOCK.notifyAll();
                    }
                }
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return restrictions;
    }

    /** Off the main thread: reads the channel's last lines unless the chat moved on; a service that fails or is slow gives none. */
    static void fetch(Visit now) {
        List<String> lines = null;
        try {
            if (settle > 0) Thread.sleep(settle);
            synchronized (LOCK) {
                if (now.left) return;
            }
            synchronized (LOCK) {
                if (inCooldownLocked()) return;
            }
            if (!Retry.ready.getAsBoolean()) return;
            String body = fetchText(SERVICE + URLEncoder.encode(now.login, "UTF-8") + "?limit=" + LIMIT
                    + "&hide_moderated_messages=true", now.until);
            noteHostSuccess();
            JSONArray messages = new JSONObject(body).getJSONArray("messages");
            List<String> read = new ArrayList<>();
            // The service gives the oldest first: the newest LIMIT are kept.
            for (int i = Math.max(0, messages.length() - LIMIT); i < messages.length(); i++) {
                String line = messages.optString(i, null);
                if (line != null) read.add(line);
            }
            lines = read;
        } catch (Throwable unanswered) {
            if (unanswered instanceof StatusException) {
                int st = ((StatusException) unanswered).status;
                if (st == 404) noteHostSuccess();
                else if (st >= 500) noteHostFailure();
            } else if (unanswered instanceof IOException && Retry.ready.getAsBoolean()) {
                String msg = unanswered.getMessage();
                if (msg == null || !msg.contains("answered more than ")) noteHostFailure();
            }
            // No answer, a late one, or one this does not read: the chat starts as Twitch starts it.
            Trace.note(FEATURE, "the service gave no messages: " + unanswered.getClass().getSimpleName());
        } finally {
            synchronized (LOCK) {
                now.lines = lines;
                now.read = true;
                LOCK.notifyAll();
            }
            tidy.execute(() -> forget(now));
        }
    }

    /** Once [now]'s time is up: lets go of the visit, its lines and its messages. */
    static void forget(Visit now) {
        try {
            long left = now.until - now();
            if (left > 0) Thread.sleep(left);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
        synchronized (LOCK) {
            if (visit == now) visit = null;
            now.lines = null;
        }
        synchronized (now) {
            now.ours = null;
        }
    }

    /** The text at [url], read before [until] (or failing), of [MOST] bytes at most. */
    static String fetchText(String url, long until) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            int left = (int) Math.max(1, until - now());
            connection.setConnectTimeout(left);
            connection.setReadTimeout(left);
            int status = connection.getResponseCode();
            if (status != 200) throw new StatusException(status, url + " answered " + status);
            try (InputStream in = connection.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                for (int read; (read = in.read(buffer)) > 0; ) {
                    out.write(buffer, 0, read);
                    if (out.size() > MOST) throw new IOException(url + " answered more than " + MOST + " bytes");
                    if (now() > until) throw new IOException(url + " answered too slowly");
                }
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Hook (ReplaceReturn of Twitch's asking its server for a channel's history, a suspend function that ends in the
     * chat's event of messages from history): adds the service's messages to the event of the channel the chat joined,
     * waiting for them until the visit's time is up. Twitch asks once for each part of the screen that shows the chat,
     * and each gets them, as each gets Twitch's own. Off the main thread (Twitch asks on its workers).
     */
    public static Object history(Object result, Object source) {
        try {
            Visit now = visit;
            if (result == null || now == null || !on()) return result;
            // The function also returns Twitch's mark of a suspension, which is not the event.
            Object empty = event(now.channel, Collections.emptyList(), true);
            if (empty == null || result.getClass() != empty.getClass() || !now.channel.equals(eventChannelOf(result))) return result;
            List<String> lines;
            Object properties;
            Object lineReader;
            synchronized (LOCK) {
                boolean wait = !onMainThread();
                for (long left; ; LOCK.wait(left)) {
                    lineReader = reader == null ? null : reader.get();
                    properties = STATES.get(now.login);
                    left = now.until - now();
                    if (now.left || !wait || left <= 0 || (now.read && properties != null && lineReader != null)) break;
                }
                lines = now.left ? null : now.lines;
            }
            // The switch may have been turned off while it waited: it takes effect at once.
            if (lines == null || properties == null || lineReader == null || !on()) {
                Trace.note(FEATURE, "nothing added: lines " + (lines != null) + ", channel state " + (properties != null) + ", reader " + (lineReader != null));
                return result;
            }
            List<Object> ours;
            synchronized (now) {
                if (now.ours == null) now.ours = make(lines, makerOf(lineReader), properties);
                ours = now.ours;
            }
            List<?> theirs = messagesOf(result);
            List<Object> all = merge(ours, theirs, blockerOf(source));
            Trace.note(FEATURE, ours.size() + " of " + lines.size() + " lines made, " + (all.size() - theirs.size()) + " added to Twitch's " + theirs.size());
            if (all.size() == theirs.size()) return result;
            remember(now.channel, source, all, theirs);
            return event(now.channel, all, true);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return result;
    }

    /**
     * Hook (SkipIf at the entry of a part of the screen's start of its chat, which never skips): notes which source of
     * live messages goes with which source of history. Noted while the switch is off too (it changes nothing), so a
     * part that started before the switch was turned on is known.
     */
    public static boolean part(Object merge) {
        try {
            Object history = historySourceOf(merge);
            Object live = liveSourceOf(merge);
            if (history != null && live != null && !Guard.failed(FEATURE)) {
                synchronized (PARTS) {
                    for (Iterator<Part> parts = PARTS.iterator(); parts.hasNext(); ) {
                        Part part = parts.next();
                        Object its = part.history.get();
                        if (its == null || its == history || part.live.get() == null) parts.remove();
                    }
                    PARTS.add(new Part(history, live));
                    if (PARTS.size() > PARTS_KEPT) PARTS.remove(0);
                }
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** The source of live messages of the part whose source of history [source] is, or null when no part started with it. */
    static Object liveOf(Object source) {
        synchronized (PARTS) {
            for (Part part : PARTS) {
                if (part.history.get() == source) return part.live.get();
            }
        }
        return null;
    }

    /**
     * Notes the IDs of the messages ViolaTV added to [channel]'s history [all] from [source] (Twitch's own being
     * [theirs]) for that part's live messages, with those it added to the part's history before; the other parts' stay.
     * Nothing is noted for a part ViolaTV does not know.
     */
    static void remember(Object channel, Object source, List<Object> all, List<?> theirs) {
        Object live = liveOf(source);
        if (live == null) {
            Trace.note(FEATURE, "the history's part is unknown: its live repeats are not left out");
            return;
        }
        Set<String> have = new HashSet<>();
        for (Object message : theirs) have.add(idOf(message));
        Set<String> ids = new HashSet<>();
        Class<?> type = null;
        for (Object message : all) {
            String id = idOf(message);
            if (id == null || id.isEmpty() || have.contains(id)) continue;
            ids.add(id);
            type = message.getClass();
        }
        synchronized (LOCK) {
            long time = now();
            List<Added> lists = new ArrayList<>();
            Repeats last = repeats;
            if (last != null && last.channel.equals(channel)) {
                for (Added added : last.lists) {
                    Object its = added.live.get();
                    if (its == null || time > added.until) continue;
                    if (its == live) ids.addAll(added.ids);
                    else lists.add(added);
                }
            }
            lists.add(new Added(live, ids, time + REPEATS));
            repeats = new Repeats(channel, type, lists);
        }
    }

    /**
     * Hook (ReplaceReturn of Twitch's test of each live message of a part of the screen's chat, whose answer [shown]
     * is false for people the viewer blocked; [test] holds the part's source of live messages): false too for a live
     * message with the ID of one ViolaTV added to that part's history a moment ago, which the part shows already.
     * Twitch's lambda also answers other questions, with what is not a Boolean, of what is not a message: those go
     * as they are.
     */
    public static Object live(Object shown, Object message, Object test) {
        try {
            Repeats last = repeats;
            if (last == null || !Boolean.TRUE.equals(shown) || message == null || message.getClass() != last.type || !on()) return shown;
            Object live = testSourceOf(test);
            long time = now();
            boolean lasts = false;
            for (Added added : last.lists) {
                if (time > added.until) continue;
                lasts = true;
                Object its = added.live.get();
                if (its != null && its == live && added.ids.contains(idOf(message))) {
                    Trace.note(FEATURE, "a live message the history shows already was left out");
                    return Boolean.FALSE;
                }
            }
            if (!lasts) {
                // Their time is up: let them go, unless a history added newer ones meanwhile.
                synchronized (LOCK) {
                    if (repeats == last) repeats = null;
                }
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return shown;
    }

    static boolean onMainThread() {
        Looper main = Looper.getMainLooper();
        return main != null && main.getThread() == Thread.currentThread();
    }

    /** The service's [lines] made into Twitch's messages; a line Twitch's maker cannot read (a broken tag, say) is left out. */
    static List<Object> make(List<String> lines, Object maker, Object properties) {
        List<Object> made = new ArrayList<>();
        for (String raw : lines) {
            try {
                Line line = Line.parse(raw);
                if (line == null || !line.isMessage()) continue;
                Object info = info(maker, line.text, line.login, null, line.tags, flags(line.action, false), properties, null);
                if (info != null) made.add(message(info, line.tags.get("id")));
            } catch (RuntimeException unreadable) {
                Trace.note(FEATURE, "a line was left out: " + unreadable.getClass().getSimpleName());
            }
        }
        return made;
    }

    /**
     * Twitch's history [theirs] with the service's messages [ours] (the oldest first) around it: those older than
     * all of Twitch's above it, those newer below it; when the two do not meet, which is older is unknown, so
     * Twitch's alone. Messages of people [blocker] blocks are left out, as Twitch leaves them out of its own.
     */
    static List<Object> merge(List<Object> ours, List<?> theirs, Object blocker) {
        Set<String> have = new HashSet<>();
        for (Object message : theirs) have.add(idOf(message));
        List<Object> above = new ArrayList<>();
        List<Object> below = new ArrayList<>();
        boolean met = false;
        for (Object message : ours) {
            if (have.contains(idOf(message))) {
                met = true;
                below.clear();
            } else if (!blocked(blocker, userIdOf(userOf(infoOf(message))))) {
                (met ? below : above).add(message);
            }
        }
        if (!met && !theirs.isEmpty()) return new ArrayList<>(theirs);
        List<Object> all = new ArrayList<>(above);
        all.addAll(theirs);
        all.addAll(below);
        return all;
    }

    /** One line of Twitch's chat server: its tags, the sender's login, its command, and its text. */
    static final class Line {
        final Map<String, String> tags = new LinkedHashMap<>();
        String login = "";
        String command = "";
        String text = "";
        boolean action;

        /** A chat message that was not deleted, with an ID and a sender. */
        boolean isMessage() {
            String id = tags.get("id");
            return "PRIVMSG".equals(command) && id != null && !id.isEmpty() && !login.isEmpty() && !"1".equals(tags.get("rm-deleted"));
        }

        /** [raw] taken apart, or null when it is not a line at all. */
        static Line parse(String raw) {
            if (raw == null || raw.isEmpty()) return null;
            Line line = new Line();
            String rest = raw;
            if (rest.startsWith("@")) {
                int end = rest.indexOf(' ');
                if (end < 0) return null;
                for (String tag : rest.substring(1, end).split(";")) {
                    int equals = tag.indexOf('=');
                    if (equals < 0) line.tags.put(tag, "");
                    else line.tags.put(tag.substring(0, equals), unescape(tag.substring(equals + 1)));
                }
                rest = rest.substring(end + 1);
            }
            if (rest.startsWith(":")) {
                int end = rest.indexOf(' ');
                if (end < 0) return null;
                String prefix = rest.substring(1, end);
                int bang = prefix.indexOf('!');
                line.login = bang < 0 ? prefix : prefix.substring(0, bang);
                rest = rest.substring(end + 1);
            }
            int end = rest.indexOf(' ');
            line.command = end < 0 ? rest : rest.substring(0, end);
            if (end >= 0) {
                // The channel, then the text: after " :", or the one word left.
                String params = rest.substring(end + 1);
                int colon = params.indexOf(" :");
                int space = params.indexOf(' ');
                line.text = colon >= 0 ? params.substring(colon + 2) : space >= 0 ? params.substring(space + 1) : "";
            }
            if (line.text.startsWith("\u0001ACTION ") && line.text.endsWith("\u0001")) {
                line.action = true;
                line.text = line.text.substring(8, line.text.length() - 1);
            }
            return line;
        }

        /** A tag's value as IRCv3 escapes it: \: is ;, \s a space, \\ a backslash, \r and \n the line ends. */
        static String unescape(String value) {
            if (value.indexOf('\\') < 0) return value;
            StringBuilder out = new StringBuilder(value.length());
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                if (c != '\\') {
                    out.append(c);
                } else if (++i < value.length()) {
                    char next = value.charAt(i);
                    out.append(next == ':' ? ';' : next == 's' ? ' ' : next == 'r' ? '\r' : next == 'n' ? '\n' : next);
                }
            }
            return out.toString();
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with ChannelInfo.getTuid(). */
    static Object tuidOf(Object channelInfo) {
        return null;
    }

    /** A bridge: the patch fills this with ChannelInfo.getName(), the channel's login. */
    static String nameOf(Object channelInfo) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a message's ID. */
    static String idOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a message's info. */
    static Object infoOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a message info's sender. */
    static Object userOf(Object info) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's user ID. */
    static String userIdOf(Object user) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the history's keeper of the people the viewer blocked. */
    static Object blockerOf(Object source) {
        return null;
    }

    /** A bridge: the patch fills this with that keeper's question whether the viewer blocked a user ID. */
    static boolean blocked(Object blocker, String userId) {
        return false;
    }

    /** A bridge: the patch fills this with a read of a part of the screen's source of history. */
    static Object historySourceOf(Object merge) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a part of the screen's source of live messages. */
    static Object liveSourceOf(Object merge) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the source of live messages a test of them belongs to. */
    static Object testSourceOf(Object test) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a channel's properties' channel info. */
    static Object channelOf(Object properties) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a channel info's name. */
    static String channelNameOf(Object channel) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the line reader's maker of messages. */
    static Object makerOf(Object lineReader) {
        return null;
    }

    /** A bridge: the patch fills this with Twitch's making of a message's info from its chat server's line (no viewer, no bits). */
    static Object info(Object maker, String text, String login, Object user, Map<String, String> tags, Object flags, Object properties, Object bits) {
        return null;
    }

    /** A bridge: the patch fills this with the constructor of a message's flags (an action, deleted). */
    static Object flags(boolean action, boolean deleted) {
        return null;
    }

    /** A bridge: the patch fills this with the constructor of a message (its info, its ID). */
    static Object message(Object info, String id) {
        return null;
    }

    /** A bridge: the patch fills this with the constructor of the chat's event of received messages (channel, messages, from history). */
    static Object event(Object channel, List<?> messages, boolean history) {
        return null;
    }

    /** A bridge: the patch fills this with a read of that event's channel. */
    static Object eventChannelOf(Object event) {
        return null;
    }

    /** A bridge: the patch fills this with a read of that event's messages. */
    static List<?> messagesOf(Object event) {
        return null;
    }
}
