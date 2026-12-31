package io.github.sabopura.violatv.chat;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.style.ForegroundColorSpan;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Json;
import io.github.sabopura.violatv.core.Retry;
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
    /** The most bytes read of one answer: FrankerFaceZ's badge list, the largest, is about 400 kB (2026-12). */
    static final int MOST = 4 << 20;
    static long totalMillis = 30_000;
    static final int DIM = 0x99FFFFFF;
    private static final int KEPT = 500;

    /** Third-party badges by user ID: each a name and an image address. */
    private static volatile Map<String, List<String[]>> badges = Collections.emptyMap();
    /**
     * Each service's badges by user ID, once its list was read or answered for good; a list that failed in a way that
     * may pass is asked again after a wait ([LISTS]), and the other's badges stay meanwhile (QA 1.1.0, Q13b).
     */
    private static final Map<String, Map<String, List<String[]>>> READ = new LinkedHashMap<>();
    /**
     * The lists and each sender's pronouns, read on one thread, and asked again after a failure that may pass. A sender
     * whose read waited past [staleMillis] is long scrolled away: it is asked again when seen again.
     */
    static final Retry LISTS = new Retry(1);
    static long staleMillis = 60_000;
    /** Pronoun sets by ID ("hehim" to "He/Him"), read once. */
    private static volatile Map<String, String[]> pronounSets;
    /** A sender's pronouns by login, "" for none; the least recently seen let go first. */
    static final Map<String, String> PRONOUNS_OF = Collections.synchronizedMap(new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > KEPT;
        }
    });
    /** The sender of the line being built (Twitch builds lines on one thread at a time per line), removed once consumed. */
    static final ThreadLocal<Object> SENDER = new ThreadLocal<>();

    private Badges() {
    }

    /**
     * Hook (ReplaceCalls of the line builder's message): notes the sender, builds the message once, and puts their
     * pronouns in front while on. An error of Twitch's building goes on to Twitch as it would without ViolaTV; one of
     * the pronouns stops the feature.
     */
    public static SpannedString message(Object builder, android.content.Context context, String id, Object tuid, List<?> tokens, Object font,
                                        boolean action, Object options, Object reply, Object dispatcher, Object sender, boolean deleted) {
        SpannedString made = null;
        boolean built = false;
        try {
            if (on(Features.CHAT_THIRD_PARTY_BADGES) && sender != null) SENDER.set(sender);
            else SENDER.remove();
            made = build(builder, context, id, tuid, tokens, font, action, options, reply, dispatcher, sender, deleted);
            built = true;
            if (on(Features.CHAT_PRONOUNS) && sender != null) {
                String pronouns = pronounsOf(loginOf(sender));
                if (pronouns != null && !pronouns.isEmpty()) return withPronouns(pronouns, made);
            }
        } catch (Throwable error) {
            if (!built) SENDER.remove();
            if (!built) throw error;
            Guard.failed(Features.CHAT_PRONOUNS, error);
        }
        return made;
    }

    /** Hook (ReplaceCalls of Iterable.iterator() on the sender's badges in the line builder): Twitch's badges, then theirs. */
    public static Iterator<?> iterator(Iterable<?> twitchs) {
        try {
            Object sender = SENDER.get();
            if (on(Features.CHAT_THIRD_PARTY_BADGES) && sender != null) {
                loadBadges();
                Object userId = userOf(sender);
                List<String[]> extra = userId == null ? null : badges.get(String.valueOf(spadeId(userId)));
                if (extra != null) {
                    List<Object> all = new ArrayList<>();
                    for (Object badge : twitchs) all.add(badge);
                    for (String[] badge : extra) all.add(badge(badge[0], badge[1]));
                    return all.iterator();
                }
            }
        } catch (Throwable error) {
            Guard.failed(Features.CHAT_THIRD_PARTY_BADGES, error);
        } finally {
            SENDER.remove();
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

    /**
     * Reads each badge list once, off the main thread; one that failed in a way that may pass is asked again after a
     * wait ([LISTS]), and one answered for good (a 404, too big) adds none.
     */
    static void loadBadges() {
        for (String list : new String[] {FFZ, CHATTERINO}) {
            synchronized (READ) {
                if (READ.containsKey(list)) continue;
            }
            LISTS.read(list, Features.CHAT_THIRD_PARTY_BADGES, () -> true, () -> {
                Map<String, List<String[]>> loaded = new HashMap<>();
                try {
                    if (FFZ.equals(list)) ffz(fetchText(list), loaded);
                    else chatterino(fetchText(list), loaded);
                } catch (Retry.Refused gone) {
                    // This service adds none.
                }
                read(list, loaded);
            });
        }
    }

    /** [list] was read as [loaded]: the badges are both services' read so far, FrankerFaceZ's first. */
    private static void read(String list, Map<String, List<String[]>> loaded) {
        synchronized (READ) {
            READ.put(list, loaded);
            Map<String, List<String[]>> all = new HashMap<>();
            for (String each : new String[] {FFZ, CHATTERINO}) {
                Map<String, List<String[]>> service = READ.get(each);
                if (service == null) continue;
                for (Map.Entry<String, List<String[]>> user : service.entrySet()) {
                    for (String[] badge : user.getValue()) add(all, user.getKey(), badge);
                }
            }
            badges = all;
        }
    }

    static void ffz(String json, Map<String, List<String[]>> into) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONArray list = root.getJSONArray("badges");
        Map<String, String[]> byId = new HashMap<>();
        for (int i = 0; i < list.length(); i++) {
            try {
                JSONObject badge = list.getJSONObject(i);
                JSONObject urls = badge.getJSONObject("urls");
                String url = Json.text(urls, "2") != null ? Json.text(urls, "2") : Json.text(urls, "1");
                String title = Json.text(badge, "title") != null ? Json.text(badge, "title") : Json.text(badge, "name");
                if (url != null && title != null) byId.put(String.valueOf(badge.getInt("id")), new String[] {title, url});
            } catch (JSONException broken) {
                // One broken badge leaves out that badge only, not every holder of every badge (QA 1.1.0, R2-34).
            }
        }
        JSONObject users = root.getJSONObject("users");
        for (Iterator<String> ids = users.keys(); ids.hasNext(); ) {
            String id = ids.next();
            String[] badge = byId.get(id);
            // One broken list of holders leaves out that badge's holders only (QA 1.1.0, Q6-V5).
            JSONArray holders = badge == null ? null : users.optJSONArray(id);
            if (holders == null) continue;
            for (int i = 0; i < holders.length(); i++) {
                String holder = Json.text(holders, i);
                if (holder != null) add(into, holder, badge);
            }
        }
    }

    static void chatterino(String json, Map<String, List<String[]>> into) throws Exception {
        JSONArray list = new JSONObject(json).getJSONArray("badges");
        for (int i = 0; i < list.length(); i++) {
            try {
                JSONObject badge = list.getJSONObject(i);
                String[] made = {Json.text(badge, "tooltip"), Json.text(badge, "image2") != null ? Json.text(badge, "image2") : Json.text(badge, "image1")};
                if (made[0] == null || made[1] == null) continue;
                JSONArray holders = badge.getJSONArray("users");
                for (int j = 0; j < holders.length(); j++) {
                    String holder = Json.text(holders, j);
                    if (holder != null) add(into, holder, made);
                }
            } catch (JSONException broken) {
                // One broken badge leaves out that badge only (QA 1.1.0, R2-34).
            }
        }
    }

    private static void add(Map<String, List<String[]>> into, String user, String[] badge) {
        List<String[]> list = into.get(user);
        if (list == null) into.put(user, list = new ArrayList<>());
        list.add(badge);
    }

    /**
     * A sender's pronouns ("He/Him"), "" for none, or null while they're being read (the sender is asked again when
     * seen again). None is asked before the pronoun sets came, and none at all when there are none (QA 1.1.0, Q13c).
     */
    static String pronounsOf(String login) {
        if (login == null) return null;
        String known = PRONOUNS_OF.get(login);
        if (known != null) return known;
        Map<String, String[]> sets = pronounSets;
        if (sets == null) {
            LISTS.read(PRONOUNS, Features.CHAT_PRONOUNS, () -> true, () -> pronounSets = readSets());
            return null;
        }
        if (sets.isEmpty()) return "";
        String key = PRONOUN_USER + login;
        // Let go once long scrolled away, or once the stream is left (QA 1.1.0, Q13d).
        long asked = Retry.clock.getAsLong();
        LISTS.read(key, Features.CHAT_PRONOUNS, () -> Retry.clock.getAsLong() - asked <= staleMillis, () -> {
            String text = "";
            try {
                text = pronounText(new JSONObject(fetchText(key)), sets);
            } catch (Retry.Refused noneSet) {
                // A viewer who set none answers 404.
            }
            PRONOUNS_OF.put(login, text);
        });
        return null;
    }

    /** The pronoun sets; none when the list is answered for good (no sender has pronouns to show). */
    static Map<String, String[]> readSets() throws Exception {
        try {
            return sets(fetchText(PRONOUNS));
        } catch (Retry.Refused gone) {
            return Collections.emptyMap();
        }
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

    /** The text at [url], of [MOST] bytes at most, come whole within [totalMillis]. */
    static String fetchText(String url) throws IOException {
        return new String(Retry.fetch(url, MOST, 15_000, totalMillis, null), StandardCharsets.UTF_8);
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
