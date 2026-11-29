package io.github.sabopura.violatv.emotes;

import android.content.Context;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.text.style.ReplacementSpan;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import io.github.sabopura.violatv.chat.ChatInfo;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;

/**
 * Feature E1. Twitch's chat shows its own emotes only. While the switch is on, the emotes of BetterTTV,
 * FrankerFaceZ and 7TV (theirs for everyone, and the channel's) are read when a channel's chat or a video's
 * chat replay opens, and a word of a chat message or a replayed comment that is one of their codes is shown
 * as the emote's image, as Twitch shows its own. Danmaku (feature E4) flies them as images too. Twitch's emote
 * picker and the chat input's suggestions offer them too ([Picker]).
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
    private static volatile long channelId = -1;
    private static volatile boolean globalAsked;
    /** Where the lists and images are read: two threads of the app's own, made when first needed. */
    static Executor io;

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

    /** The chat of the channel numbered [id] is open: reads the emotes for everyone once, and the channel's when it is a new one. */
    static void watching(long id) {
        if (!globalAsked) {
            globalAsked = true;
            run(() -> {
                List<Map<String, String>> loaded = load(EmoteSets.BTTV_GLOBAL, EmoteSets.FFZ_GLOBAL, EmoteSets.SEVENTV_GLOBAL);
                Trace.note(FEATURE, "emotes for everyone: " + counts(loaded));
                globalSets = loaded;
                global = merged(loaded);
            });
        }
        if (id > 0 && id != channelId) {
            channelId = id;
            channel = Collections.emptyMap();
            channelSets = none();
            run(() -> {
                List<Map<String, String>> loaded = load(EmoteSets.BTTV_CHANNEL + id, EmoteSets.FFZ_CHANNEL + id, EmoteSets.SEVENTV_CHANNEL + id);
                Trace.note(FEATURE, "the channel's emotes: " + counts(loaded));
                if (channelId != id) return;
                channelSets = loaded;
                channel = merged(loaded);
            });
        }
    }

    private static List<Map<String, String>> none() {
        return Arrays.asList(Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
    }

    /** The emotes at [bttv], [ffz] and [seventv], in [SERVICES]'s order, each sorted by name; a service that fails has none. */
    static List<Map<String, String>> load(String bttv, String ffz, String seventv) {
        Map<String, String> fromBttv = Collections.emptyMap(), fromFfz = Collections.emptyMap(), fromSeventv = Collections.emptyMap();
        try {
            fromBttv = sorted(EmoteSets.bttv(fetchText(bttv)));
        } catch (Exception failed) {
            // A channel the service doesn't know answers 404.
        }
        try {
            fromFfz = sorted(EmoteSets.ffz(fetchText(ffz)));
        } catch (Exception failed) {
            // Likewise.
        }
        try {
            fromSeventv = sorted(EmoteSets.seventv(fetchText(seventv)));
        } catch (Exception failed) {
            // Likewise.
        }
        return Arrays.asList(fromSeventv, fromBttv, fromFfz);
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

    /** [text] with each word that is an emote code shown as the emote; words Twitch already draws are left alone. */
    static CharSequence decorate(TextView view, CharSequence text) {
        if (text == null || (global.isEmpty() && channel.isEmpty())) return text;
        SpannableStringBuilder out = null;
        int height = Math.round(view.getTextSize() * 1.6f);
        int length = text.length();
        int start = 0;
        while (start < length) {
            while (start < length && Character.isWhitespace(text.charAt(start))) start++;
            int end = start;
            while (end < length && !Character.isWhitespace(text.charAt(end))) end++;
            if (end > start) {
                String word = text.subSequence(start, end).toString();
                String url = address(word);
                if (url != null && !drawn(text, start, end)) {
                    if (out == null) out = new SpannableStringBuilder(text);
                    EmoteDrawable image = new EmoteDrawable(url, height, view);
                    out.setSpan(new ImageSpan(image, ImageSpan.ALIGN_BOTTOM), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    android.text.style.ClickableSpan tap = ChatInfo.tap(word, image);
                    if (tap != null) out.setSpan(tap, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            }
            start = end;
        }
        return out == null ? text : out;
    }

    /** Whether Twitch already draws something over [start, end) of [text] (its own emote, say). */
    static boolean drawn(CharSequence text, int start, int end) {
        return text instanceof Spanned && ((Spanned) text).getSpans(start, end, ReplacementSpan.class).length > 0;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** Runs [work] off the main thread. */
    static synchronized void run(Runnable work) {
        if (io == null) io = Executors.newFixedThreadPool(2);
        io.execute(() -> {
            try {
                work.run();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        });
    }

    static String fetchText(String url) throws IOException {
        return new String(fetch(url), StandardCharsets.UTF_8);
    }

    /** The body at [url] (an emote list or image), or an IOException for any answer but 200. */
    public static byte[] fetch(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            if (connection.getResponseCode() != 200) throw new IOException(url + " answered " + connection.getResponseCode());
            try (InputStream in = connection.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                for (int read; (read = in.read(buffer)) > 0; ) out.write(buffer, 0, read);
                return out.toByteArray();
            }
        } finally {
            connection.disconnect();
        }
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
