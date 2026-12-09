package io.github.sabopura.violatv.emotes;

import android.content.Context;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.text.style.ReplacementSpan;
import android.widget.TextView;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.sabopura.violatv.chat.ChatInfo;
import io.github.sabopura.violatv.chat.ChatLook;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;

/**
 * Feature E1. Twitch's chat shows its own emotes only. While the switch is on, the emotes of BetterTTV,
 * FrankerFaceZ and 7TV (theirs for everyone, and the channel's) are read when a channel's chat or a video's
 * chat replay opens, and a word of a chat message or a replayed comment that is one of their codes is shown
 * as the emote's image, as Twitch shows its own. Danmaku (feature E4) flies them as images too. Twitch's emote
 * picker and the chat input's suggestions offer them too ([Picker]). In the chat an animated emote moves while
 * Twitch's own chat setting Animated Emotes is on, and stands still (its first frame) while it is off; and a 7TV
 * zero-width emote (a hat, say) is drawn over the emote before it ([Overlay]). The picker and danmaku draw stills.
 */
public final class Emotes {
    private static final int FEATURE = Features.EMOTES_THIRD_PARTY;
    /** The services, in the order the emote picker shows their sets. */
    static final String[] SERVICES = {"7TV", "BetterTTV", "FrankerFaceZ"};
    /** Codes to image addresses: the services' emotes for everyone. */
    static volatile Map<String, String> global = Collections.emptyMap();
    /** Codes to image addresses: the channel's own, which go over the global ones. */
    static volatile Map<String, String> channel = Collections.emptyMap();
    /** The same emotes each service apart, in [SERVICES]'s order and each sorted by name, for the emote picker. */
    static volatile List<Map<String, String>> globalSets = none();
    static volatile List<Map<String, String>> channelSets = none();
    /** The codes of the global and the channel's emotes that go over the emote before them (7TV's zero-width). */
    static volatile Set<String> globalOverlays = Collections.emptySet();
    static volatile Set<String> channelOverlays = Collections.emptySet();
    /** Twitch's own chat settings, and its switch whether emotes move (on until it is turned off). */
    static final String TWITCH_CHAT_SETTINGS = "ChatSettings";
    static final String TWITCH_ANIMATED_EMOTES = "is_animated_emotes_enabled";
    /** The most an emote list or image may take; a larger answer is refused, as a failed one. */
    static final int MOST = 8 << 20;
    private static volatile long channelId = -1;
    /**
     * Each service's list (in [SERVICES]' order) for everyone and for the channel, with 7TV's zero-width codes, once it
     * was read or answered for good; null while not. A list that failed in a way that may pass is read again after a
     * wait ([LISTS]), and the lists read stay meanwhile (QA 1.1.0, Q13b).
     */
    private static final Object[][] globalRead = new Object[3][];
    private static Object[][] channelRead = new Object[3][];
    /** Whether a chat asked for the lists: each message then asks for those not read yet ([again]). */
    private static volatile boolean asked;
    /** The lists, read on two threads, and asked again after a failure that may pass. */
    static final Retry LISTS = new Retry(2);
    /** The most an emote list or image may take to come whole. */
    static long totalMillis = 60_000;

    private Emotes() {
    }

    /** Hook (SkipIf at the entry of the chat header's render, which never skips): reads the channel's emotes. */
    public static boolean header(Object state) {
        try {
            if (on()) heard(state);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    static void heard(Object state) {
        Object info;
        try {
            info = channelInfo(state);
        } catch (ClassCastException noChannel) {
            return;
        }
        if (info != null) watching(spadeId(tuidOf(info)));
    }

    /** Hook (SkipIf at the entry of a video's chat replay connecting, which never skips): reads the video's channel's emotes. */
    public static boolean video(Object channel) {
        try {
            if (on() && channel != null) watching(spadeId(channelTuid(channel)));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /**
     * The chat of the channel numbered [id] is open: reads the emotes for everyone once, and the channel's when it is
     * a new one; a list that failed in a way that may pass is read again after a wait ([LISTS]).
     */
    static void watching(long id) {
        asked = true;
        read(new String[] {EmoteSets.SEVENTV_GLOBAL, EmoteSets.BTTV_GLOBAL, EmoteSets.FFZ_GLOBAL}, -1);
        if (id <= 0) return;
        synchronized (Emotes.class) {
            if (id != channelId) {
                channelId = id;
                channelRead = new Object[3][];
                channel = Collections.emptyMap();
                channelSets = none();
                channelOverlays = Collections.emptySet();
            }
        }
        read(new String[] {EmoteSets.SEVENTV_CHANNEL + id, EmoteSets.BTTV_CHANNEL + id, EmoteSets.FFZ_CHANNEL + id}, id);
    }

    /**
     * Reads each of the lists at [urls] (in [SERVICES]' order) not read yet, whose turn it is: for everyone with [id]
     * -1, else the channel's. A read whose turn comes after the channel was left is let go ([Retry]). A list answered
     * for good (a channel the service doesn't know answers 404) has none.
     */
    private static void read(String[] urls, long id) {
        for (int i = 0; i < urls.length; i++) {
            int service = i;
            String url = urls[i];
            synchronized (Emotes.class) {
                if (readOf(id) == null || readOf(id)[service] != null) continue;
            }
            LISTS.read(url, FEATURE, () -> readOf(id) != null, () -> {
                Set<String> overlays = new HashSet<>();
                Map<String, String> emotes;
                try {
                    emotes = list(service, url, overlays);
                } catch (Retry.Refused gone) {
                    emotes = Collections.emptyMap();
                    overlays.clear();
                }
                took(id, service, emotes, overlays);
            });
        }
    }

    /** The lists read of [id] (-1: for everyone), or null when [id] is no longer the channel watched. */
    private static synchronized Object[][] readOf(long id) {
        return id < 0 ? globalRead : id == channelId ? channelRead : null;
    }

    /** [service]'s list of [id] was read as [emotes] and [overlays]: the lookups are made again of all read so far. */
    private static synchronized void took(long id, int service, Map<String, String> emotes, Set<String> overlays) {
        Object[][] read = readOf(id);
        if (read == null) return;
        read[service] = new Object[] {emotes, overlays};
        List<Map<String, String>> sets = new ArrayList<>(none());
        Set<String> zeroWidth = new HashSet<>();
        for (int i = 0; i < read.length; i++) {
            if (read[i] == null) continue;
            @SuppressWarnings("unchecked") Map<String, String> each = (Map<String, String>) read[i][0];
            @SuppressWarnings("unchecked") Set<String> over = (Set<String>) read[i][1];
            sets.set(i, each);
            zeroWidth.addAll(over);
        }
        Trace.note(FEATURE, (id < 0 ? "emotes for everyone: " : "the channel's emotes: ") + counts(sets) + ", " + zeroWidth.size() + " zero-width");
        if (id < 0) {
            globalSets = sets;
            globalOverlays = zeroWidth;
            global = merged(sets);
        } else {
            channelSets = sets;
            channelOverlays = zeroWidth;
            channel = merged(sets);
        }
    }

    /** From each message: the lists not read yet are asked for again, once their wait went by; none once all are (QA 1.1.0, Q13d). */
    static void again() {
        if (!asked) return;
        synchronized (Emotes.class) {
            if (whole(globalRead) && (channelId <= 0 || whole(channelRead))) return;
        }
        watching(channelId);
    }

    private static boolean whole(Object[][] read) {
        for (Object[] each : read) if (each == null) return false;
        return true;
    }

    private static List<Map<String, String>> none() {
        return Arrays.asList(Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
    }

    /**
     * The emotes at [url] of [service] (an index of [SERVICES]), sorted by name; the codes of 7TV's zero-width emotes
     * go in [overlays]. A failure says why ([Retry.again]).
     */
    static Map<String, String> list(int service, String url, Set<String> overlays) throws Exception {
        String text = fetchText(url);
        return sorted(service == 0 ? EmoteSets.seventv(text, overlays) : service == 1 ? EmoteSets.bttv(text) : EmoteSets.ffz(text));
    }

    /** How many emotes each service of [sets] gave, for the detailed log. */
    static String counts(List<Map<String, String>> sets) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < SERVICES.length; i++) text.append(i == 0 ? "" : ", ").append(SERVICES[i]).append(' ').append(sets.get(i).size());
        return text.append(" (0: none, or its list failed)").toString();
    }

    /** [emotes] in the order of their names, as a reader looks them up (capitals don't count, then they do). */
    private static Map<String, String> sorted(Map<String, String> emotes) {
        List<String> names = new ArrayList<>(emotes.keySet());
        Collections.sort(names, String.CASE_INSENSITIVE_ORDER.thenComparing(Comparator.naturalOrder()));
        Map<String, String> out = new LinkedHashMap<>();
        for (String name : names) out.put(name, emotes.get(name));
        return out;
    }

    /** The services' [sets] as one lookup: where two share a code, 7TV's goes over FrankerFaceZ's, and that over BetterTTV's. */
    static Map<String, String> merged(List<Map<String, String>> sets) {
        Map<String, String> emotes = new HashMap<>(sets.get(1));
        emotes.putAll(sets.get(2));
        emotes.putAll(sets.get(0));
        return emotes;
    }

    /** The image of the emote [code] in this channel's chat: the channel's own first, then the one for everyone. */
    static String address(String code) {
        String own = channel.get(code);
        return own != null ? own : global.get(code);
    }

    /** Whether the emote [code] goes over the emote before it, as the channel's own or the global one it is. */
    static boolean overlay(String code) {
        return channel.containsKey(code) ? channelOverlays.contains(code) : globalOverlays.contains(code);
    }

    /** Whether emotes move in the chat of [view]: Twitch's own setting Animated Emotes, on when it can't be read. */
    static boolean moving(TextView view) {
        try {
            return view.getContext().getSharedPreferences(TWITCH_CHAT_SETTINGS, Context.MODE_PRIVATE).getBoolean(TWITCH_ANIMATED_EMOTES, true);
        } catch (RuntimeException unreadable) {
            return true;
        }
    }

    /** [text] with third-party emote codes shown as images while on and emotes are not shown as text; else [text]. */
    public static CharSequence decorateIfOn(TextView view, CharSequence text) {
        return on() && !Settings.enabled(Features.CHAT_EMOTES_AS_TEXT) ? decorate(view, text) : text;
    }

    /** Hook (ReplaceCalls of TextView.setText where a chat message's row is bound): shows emote codes as images. */
    public static void text(TextView view, CharSequence text, TextView.BufferType type) {
        CharSequence shown = text;
        try {
            if (on() && !Settings.enabled(Features.CHAT_EMOTES_AS_TEXT)) shown = decorate(view, text);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        view.setText(shown, type);
    }

    /**
     * Hook (ReplaceCalls of Twitch's loading of its emotes into a chat replay row, right after the row's text is
     * set): the row shows emote codes as images, then Twitch loads its own into it.
     */
    public static List<?> replayText(Context context, Spanned text, TextView view) {
        Spanned shown = text;
        try {
            if (on() && !Settings.enabled(Features.CHAT_EMOTES_AS_TEXT)) {
                CharSequence decorated = decorate(view, text);
                if (decorated != text) {
                    view.setText(decorated);
                    shown = (Spanned) decorated;
                }
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return twitchImages(context, shown, view);
    }

    /** The image address of the emote whose code is [word] (the channel's first), or null; for danmaku (feature E4). */
    public static String urlOf(String word) {
        if (!on()) return null;
        String url = channel.get(word);
        return url != null ? url : global.get(word);
    }

    /**
     * [text] with each word that is an emote code shown as the emote, as tall as the text's height times 1.6 and the
     * emote size chosen for the chat (feature chat.image_size), moving while Twitch's Animated Emotes is on; words
     * Twitch already draws are left alone. A zero-width emote right after an emote (Twitch's or another service's,
     * with only spaces between) is drawn over it, and the space and its code take no room.
     */
    static CharSequence decorate(TextView view, CharSequence text) {
        again();
        if (text == null || (global.isEmpty() && channel.isEmpty())) return text;
        SpannableStringBuilder out = null;
        int height = Math.round(view.getTextSize() * 1.6f * ChatLook.emoteScale());
        boolean moving = moving(view);
        int length = text.length();
        int start = 0;
        // The image the last word showed, and where it is in the text; null when the last word was no image.
        ReplacementSpan before = null;
        int beforeStart = 0;
        int beforeEnd = 0;
        while (start < length) {
            while (start < length && Character.isWhitespace(text.charAt(start))) start++;
            int end = start;
            while (end < length && !Character.isWhitespace(text.charAt(end))) end++;
            if (end > start) {
                String word = text.subSequence(start, end).toString();
                String url = address(word);
                ReplacementSpan twitch = drawnOver(text, start, end);
                if (url != null && twitch == null) {
                    if (out == null) out = new SpannableStringBuilder(text);
                    EmoteDrawable image = new EmoteDrawable(moving ? EmoteSets.moving(url) : url, height, view, moving);
                    if (before != null && overlay(word)) {
                        // Several may go over the same emote: the emote before stays the one they go over.
                        out.setSpan(new Overlay(image, before, beforeStart, beforeEnd), beforeEnd, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    } else {
                        ImageSpan shown = new ImageSpan(image, ImageSpan.ALIGN_BOTTOM);
                        out.setSpan(shown, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        android.text.style.ClickableSpan tap = ChatInfo.tap(word, image);
                        if (tap != null) out.setSpan(tap, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        before = shown;
                        beforeStart = start;
                        beforeEnd = end;
                    }
                } else if (twitch != null && ((Spanned) text).getSpanEnd(twitch) <= end) {
                    before = twitch;
                    beforeStart = ((Spanned) text).getSpanStart(twitch);
                    beforeEnd = ((Spanned) text).getSpanEnd(twitch);
                } else {
                    before = null;
                }
            }
            start = end;
        }
        return out == null ? text : out;
    }

    /** What Twitch already draws over [start, end) of [text] (its own emote, say), or null. */
    static ReplacementSpan drawnOver(CharSequence text, int start, int end) {
        if (!(text instanceof Spanned)) return null;
        ReplacementSpan[] drawn = ((Spanned) text).getSpans(start, end, ReplacementSpan.class);
        return drawn.length > 0 ? drawn[0] : null;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    static String fetchText(String url) throws IOException {
        return new String(fetch(url), StandardCharsets.UTF_8);
    }

    /** The body at [url] (an emote list or image), of [MOST] bytes at most, come whole within [totalMillis]. */
    public static byte[] fetch(String url) throws IOException {
        return Retry.fetch(url, MOST, 15_000, totalMillis, null);
    }

    /** The image address of a third-party emote's drawable, or null for any other drawable (for feature E10). */
    public static String imageUrl(Object drawable) {
        return drawable instanceof EmoteDrawable ? ((EmoteDrawable) drawable).url : null;
    }

    /** A bridge: the patch fills this with a read of the channel a chat header's state shows (a cast that fails for other states). */
    static Object channelInfo(Object state) {
        return null;
    }

    /** A bridge: the patch fills this with ChannelInfo.getTuid(). */
    static Object tuidOf(Object info) {
        return null;
    }

    /** A bridge: the patch fills this with ChannelModel.getTuid() (a video's channel). */
    static Object channelTuid(Object channel) {
        return null;
    }

    /** A bridge: the patch fills this with Twitch's loading of its emotes into a chat replay row's text view. */
    static List<?> twitchImages(Context context, Spanned text, TextView view) {
        return null;
    }

    /** A bridge: the patch fills this with Tuid.toSpadeLong(), the user's number. */
    static long spadeId(Object tuid) {
        return -1;
    }
}
