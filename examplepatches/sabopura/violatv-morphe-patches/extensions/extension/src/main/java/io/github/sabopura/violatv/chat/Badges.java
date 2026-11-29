package io.github.sabopura.violatv.chat;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.style.ForegroundColorSpan;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Features E5. Twitch's chat line builder makes a line's message first (with its sender), then its badges
 * in one loop over the sender's badge list. While "Third-party badges" is on, the badges FrankerFaceZ and
 * Chatterino give their users join the loop as Twitch's own badges (a name and an image). While "Pronouns" is
 * on, the pronouns a sender set on pronouns.alejo.io go in front of the message, dimmed. Both lists are read
 * off the main thread: the badges once, a sender's pronouns once, the first time they're seen.
 */
public final class Badges {
    static final String FFZ = "https://api.frankerfacez.com/v1/badges/ids";
    static final String CHATTERINO = "https://api.chatterino.com/badges";
    static final String PRONOUNS = "https://api.pronouns.alejo.io/v1/pronouns";
    static final String PRONOUN_USER = "https://api.pronouns.alejo.io/v1/users/";
    static final int DIM = 0x99FFFFFF;
    private static final int KEPT = 500;

    /** Third-party badges by user ID: each a name and an image address. */
    private static volatile Map<String, List<String[]>> badges = Collections.emptyMap();
    private static volatile boolean badgesAsked;
    /** Pronoun sets by ID ("hehim" to "He/Him"), read once. */
    private static volatile Map<String, String[]> pronounSets;
    /** A sender's pronouns by login, "" for none; the least recently seen let go first. */
    static final Map<String, String> PRONOUNS_OF = Collections.synchronizedMap(new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > KEPT;
        }
    });
    /** The sender of the line being built (Twitch builds lines on one thread at a time per line). */
    private static final ThreadLocal<Object> SENDER = new ThreadLocal<>();
    static Executor io;

    private Badges() {
    }

    /** Hook (ReplaceCalls of the line builder's message): notes the sender, and puts their pronouns in front while on. */
    public static SpannedString message(Object builder, android.content.Context context, String id, Object tuid, List<?> tokens, Object font,
                                        boolean action, Object options, Object reply, Object dispatcher, Object sender, boolean deleted) {
        SpannedString made = null;
        boolean built = false;
        try {
            SENDER.set(sender);
            made = build(builder, context, id, tuid, tokens, font, action, options, reply, dispatcher, sender, deleted);
            built = true;
            if (on(Features.CHAT_PRONOUNS) && sender != null) {
                String pronouns = pronounsOf(loginOf(sender));
                if (pronouns != null && !pronouns.isEmpty()) return withPronouns(pronouns, made);
            }
        } catch (Throwable error) {
            Guard.failed(Features.CHAT_PRONOUNS, error);
        }
        return built ? made : build(builder, context, id, tuid, tokens, font, action, options, reply, dispatcher, sender, deleted);
    }

    /** Hook (ReplaceCalls of Iterable.iterator() on the sender's badges in the line builder): Twitch's badges, then theirs. */
    public static Iterator<?> iterator(Iterable<?> twitchs) {
        try {
            Object sender = SENDER.get();
            if (on(Features.CHAT_THIRD_PARTY_BADGES) && sender != null) {
                loadBadges();
                List<String[]> extra = badges.get(String.valueOf(spadeId(userOf(sender))));
                if (extra != null) {
                    List<Object> all = new ArrayList<>();
                    for (Object badge : twitchs) all.add(badge);
                    for (String[] badge : extra) all.add(badge(badge[0], badge[1]));
                    return all.iterator();
                }
            }
        } catch (Throwable error) {
            Guard.failed(Features.CHAT_THIRD_PARTY_BADGES, error);
        }
        return twitchs.iterator();
    }

    static SpannedString withPronouns(String pronouns, SpannedString message) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        out.append("(").append(pronouns).append(") ");
        out.setSpan(new ForegroundColorSpan(DIM), 0, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.append(message);
        return new SpannedString(out);
    }

    /** Reads both badge lists once, off the main thread. */
    static void loadBadges() {
        if (badgesAsked) return;
        badgesAsked = true;
        run(() -> {
            Map<String, List<String[]>> loaded = new HashMap<>();
            try {
                ffz(fetchText(FFZ), loaded);
            } catch (Exception failed) {
                // FrankerFaceZ answers nothing usable: its badges stay away.
            }
            try {
                chatterino(fetchText(CHATTERINO), loaded);
            } catch (Exception failed) {
                // Likewise for Chatterino's.
            }
            badges = loaded;
        });
    }

    static void ffz(String json, Map<String, List<String[]>> into) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONArray list = root.getJSONArray("badges");
        Map<String, String[]> byId = new HashMap<>();
        for (int i = 0; i < list.length(); i++) {
            JSONObject badge = list.getJSONObject(i);
            JSONObject urls = badge.getJSONObject("urls");
            String url = urls.has("2") ? urls.getString("2") : urls.getString("1");
            byId.put(String.valueOf(badge.getInt("id")), new String[] {badge.optString("title", badge.optString("name")), url});
        }
        JSONObject users = root.getJSONObject("users");
        for (Iterator<String> ids = users.keys(); ids.hasNext(); ) {
            String id = ids.next();
            String[] badge = byId.get(id);
            if (badge == null) continue;
            JSONArray holders = users.getJSONArray(id);
            for (int i = 0; i < holders.length(); i++) add(into, String.valueOf(holders.get(i)), badge);
        }
    }

    static void chatterino(String json, Map<String, List<String[]>> into) throws Exception {
        JSONArray list = new JSONObject(json).getJSONArray("badges");
        for (int i = 0; i < list.length(); i++) {
            JSONObject badge = list.getJSONObject(i);
            String[] made = {badge.getString("tooltip"), badge.has("image2") ? badge.getString("image2") : badge.getString("image1")};
            JSONArray holders = badge.getJSONArray("users");
            for (int j = 0; j < holders.length(); j++) add(into, String.valueOf(holders.get(j)), made);
        }
    }

    private static void add(Map<String, List<String[]>> into, String user, String[] badge) {
        List<String[]> list = into.get(user);
        if (list == null) into.put(user, list = new ArrayList<>());
        list.add(badge);
    }

    /** A sender's pronouns ("He/Him"), "" for none, or null while they're being read. */
    static String pronounsOf(String login) {
        if (login == null) return null;
        String known = PRONOUNS_OF.get(login);
        if (known != null) return known;
        PRONOUNS_OF.put(login, "");
        run(() -> {
            if (pronounSets == null) pronounSets = sets(fetchText(PRONOUNS));
            String text = "";
            try {
                text = pronounText(new JSONObject(fetchText(PRONOUN_USER + login)), pronounSets);
            } catch (IOException noneSet) {
                // A viewer who set none answers 404.
            }
            PRONOUNS_OF.put(login, text);
        });
        return null;
    }

    static Map<String, String[]> sets(String json) throws Exception {
        Map<String, String[]> sets = new HashMap<>();
        JSONObject root = new JSONObject(json);
        for (Iterator<String> ids = root.keys(); ids.hasNext(); ) {
            String id = ids.next();
            JSONObject set = root.getJSONObject(id);
            sets.put(id, new String[] {set.getString("subject"), set.getString("object"), String.valueOf(set.optBoolean("singular"))});
        }
        return sets;
    }

    /** "He/Him", "He/They" (with an alternative), or "Any" (a singular set). */
    static String pronounText(JSONObject user, Map<String, String[]> sets) {
        String[] main = sets.get(user.optString("pronoun_id"));
        if (main == null) return "";
        String[] alternative = user.isNull("alt_pronoun_id") ? null : sets.get(user.optString("alt_pronoun_id"));
        if (alternative != null) return main[0] + "/" + alternative[0];
        return Boolean.parseBoolean(main[2]) ? main[0] : main[0] + "/" + main[1];
    }

    static synchronized void run(Work work) {
        if (io == null) io = Executors.newSingleThreadExecutor();
        io.execute(() -> {
            try {
                work.run();
            } catch (Throwable error) {
                // Off the main thread a service that fails just adds nothing.
            }
        });
    }

    /** Work that may fail on the network. */
    interface Work {
        void run() throws Exception;
    }

    static String fetchText(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            if (connection.getResponseCode() != 200) throw new IOException(url + " answered " + connection.getResponseCode());
            try (InputStream in = connection.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                for (int read; (read = in.read(buffer)) > 0; ) out.write(buffer, 0, read);
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    static boolean on(int feature) {
        return Settings.enabled(feature) && !Guard.failed(feature);
    }

    /** A bridge: the patch fills this with the line builder's message builder. */
    static SpannedString build(Object builder, android.content.Context context, String id, Object tuid, List<?> tokens, Object font,
                               boolean action, Object options, Object reply, Object dispatcher, Object sender, boolean deleted) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's user ID. */
    static Object userOf(Object sender) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's login. */
    static String loginOf(Object sender) {
        return null;
    }

    /** A bridge: the patch fills this with Tuid.toSpadeLong(), the user's number. */
    static long spadeId(Object tuid) {
        return -1;
    }

    /** A bridge: the patch fills this with Twitch's badge model's constructor (name, image address). */
    static Object badge(String name, String url) {
        return null;
    }
}
