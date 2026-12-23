package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Single global timeline filter state (replaces the old preset/spec system).
 *
 * Two parts:
 *  - Tweet Format: positive per-component display toggles (checked = show,
 *    unchecked = hide that component locally). Replies are the one tweet-level
 *    toggle: unchecked hides reply tweets entirely.
 *  - Blacklist: whole-tweet body-text matching block list. Each entry can be
 *    enabled/disabled and can opt into regex; default is literal substring.
 *
 * Feed source (For You / Following) also lives here as a plain field; it is
 * global state, not part of any template (templates no longer exist).
 */
public final class FilterState {

    public static volatile FilterState current = new FilterState();

    private static final String PREFS = "f4t_harpy";
    private static final String HIDDEN_TWEETS_KEY = "hiddenTweetIds";

    public boolean followingFeed;

    public boolean showImages = true;
    public boolean showGif = true;
    public boolean showVideo = true;
    public boolean showPolls = true;
    public boolean showQuotes = true;
    public boolean showLinkCards = true;
    public boolean showReplies = true;
    public boolean showRetweets = true;

    public static final class Entry {
        public String text = "";
        public boolean enabled = true;
        public boolean regex;

        public Entry() {
        }

        public Entry(String text, boolean enabled, boolean regex) {
            this.text = text != null ? text : "";
            this.enabled = enabled;
            this.regex = regex;
        }
    }

    public final List<Entry> blacklist = new ArrayList<>();

    private static final class CompiledRules {
        final List<String> plain;
        final List<Pattern> regex;

        CompiledRules(List<String> plain, List<Pattern> regex) {
            this.plain = plain;
            this.regex = regex;
        }
    }

    private transient volatile CompiledRules compiledRules;

    public boolean isActive() {
        if (followingFeed) return true;
        if (!showImages || !showGif || !showVideo || !showPolls || !showQuotes
                || !showLinkCards || !showReplies || !showRetweets) {
            return true;
        }
        for (Entry e : blacklist) {
            if (e != null && e.enabled && e.text != null && !e.text.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public boolean kindEnabled(String kind) {
        if ("gif".equals(kind)) return showGif;
        if ("video".equals(kind)) return showVideo;
        return showImages;
    }

    /** Whole-tweet hide test used by list filtering (blacklist + replies + retweets toggles). */
    public boolean shouldHide(TweetModel model) {
        if (model == null) return false;
        if (!showRetweets && isRetweet(model)) return true;
        if (!showReplies && isReply(model)) return true;
        String text = model.text != null ? model.text : "";
        if (text.isEmpty()) return false;
        String lower = text.toLowerCase(Locale.ROOT);
        CompiledRules rules = getCompiledRules();
        for (int i = 0; i < rules.plain.size(); i++) {
            String needle = rules.plain.get(i);
            if (!needle.isEmpty() && lower.contains(needle)) return true;
        }
        for (int i = 0; i < rules.regex.size(); i++) {
            Pattern p = rules.regex.get(i);
            try {
                if (p.matcher(text).find()) return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    /** Whole-tweet hide test including locally hidden ("not interested") tweets. */
    public boolean shouldHide(TweetModel model, Context context) {
        if (model == null) return false;
        if (shouldHide(model)) return true;
        return isHiddenTweet(context, model.tweetId);
    }

    /** Returns true when the user marked this tweet as not interested. */
    public static boolean isHiddenTweet(Context context, long tweetId) {
        if (context == null || tweetId <= 0L) return false;
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            Set<String> hidden = prefs.getStringSet(HIDDEN_TWEETS_KEY, null);
            return hidden != null && hidden.contains(String.valueOf(tweetId));
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Persists a local "not interested" mark for the tweet id. */
    public static void hideTweet(Context context, long tweetId) {
        if (context == null || tweetId <= 0L) return;
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            Set<String> prev = prefs.getStringSet(HIDDEN_TWEETS_KEY, null);
            HashSet<String> next = new HashSet<>();
            if (prev != null) next.addAll(prev);
            next.add(String.valueOf(tweetId));
            prefs.edit().putStringSet(HIDDEN_TWEETS_KEY, next).apply();
        } catch (Throwable ignored) {
        }
    }

    static boolean isRetweet(TweetModel model) {
        if (model == null) return false;
        if ((model.retweeterName != null && !model.retweeterName.isEmpty())
                || (model.retweeterHandle != null && !model.retweeterHandle.isEmpty())) {
            return true;
        }
        String text = model.text != null ? model.text.trim() : "";
        return text.length() >= 4 && text.toLowerCase(Locale.ROOT).startsWith("rt @");
    }

    static boolean isReply(TweetModel model) {
        if (model == null) return false;
        if (isRetweet(model)) return false;
        if (model.parentTweetId > 0L) return true;
        String text = model.text != null ? model.text.trim() : "";
        return text.startsWith("@");
    }

    private CompiledRules getCompiledRules() {
        CompiledRules current = compiledRules;
        if (current != null) return current;
        synchronized (this) {
            if (compiledRules != null) return compiledRules;
            List<String> plain = new ArrayList<>();
            List<Pattern> regex = new ArrayList<>();
            for (Entry e : new ArrayList<>(blacklist)) {
                if (e == null || !e.enabled || e.text == null || e.text.trim().isEmpty()) {
                    continue;
                }
                String value = e.text.trim();
                if (e.regex) {
                    try {
                        regex.add(Pattern.compile(value, Pattern.CASE_INSENSITIVE));
                    } catch (Throwable ignored) {
                        plain.add(value.toLowerCase(Locale.ROOT));
                    }
                } else {
                    plain.add(value.toLowerCase(Locale.ROOT));
                }
            }
            CompiledRules fresh = new CompiledRules(plain, regex);
            compiledRules = fresh;
            return fresh;
        }
    }

    /** Drops compiled matchers; call after any blacklist mutation. */
    public synchronized void invalidateCache() {
        compiledRules = null;
    }

    /** Server search query expressing the enabled blacklist as exclusions. */
    public String toSearchQuery() {
        StringBuilder q = new StringBuilder();
        for (Entry e : blacklist) {
            if (e == null || !e.enabled || e.regex || e.text == null) continue;
            String term = e.text.trim();
            if (term.isEmpty()) continue;
            if (q.length() > 0) q.append(' ');
            if (term.contains(" ")) {
                q.append("-\"").append(term.replace("\"", "")).append('"');
            } else {
                q.append('-').append(term);
            }
        }
        return q.toString();
    }

    public String toJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("followingFeed", followingFeed);
            root.put("showImages", showImages);
            root.put("showGif", showGif);
            root.put("showVideo", showVideo);
            root.put("showPolls", showPolls);
            root.put("showQuotes", showQuotes);
            root.put("showLinkCards", showLinkCards);
            root.put("showReplies", showReplies);
            root.put("showRetweets", showRetweets);
            JSONArray entries = new JSONArray();
            for (Entry e : blacklist) {
                JSONObject item = new JSONObject();
                item.put("text", e.text != null ? e.text : "");
                item.put("enabled", e.enabled);
                item.put("regex", e.regex);
                entries.put(item);
            }
            root.put("blacklist", entries);
            return root.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static FilterState fromJson(String json) {
        FilterState state = new FilterState();
        if (json == null || json.isEmpty()) return state;
        try {
            JSONObject root = new JSONObject(json);
            state.followingFeed = root.optBoolean("followingFeed", false);
            state.showImages = root.optBoolean("showImages", true);
            state.showGif = root.optBoolean("showGif", true);
            state.showVideo = root.optBoolean("showVideo", true);
            state.showPolls = root.optBoolean("showPolls", true);
            state.showQuotes = root.optBoolean("showQuotes", true);
            state.showLinkCards = root.optBoolean("showLinkCards", true);
            state.showReplies = root.optBoolean("showReplies", true);
            state.showRetweets = root.optBoolean("showRetweets", true);
            JSONArray entries = root.optJSONArray("blacklist");
            if (entries != null) {
                for (int i = 0; i < entries.length(); i++) {
                    JSONObject item = entries.optJSONObject(i);
                    if (item == null) continue;
                    Entry e = new Entry(item.optString("text", ""),
                            item.optBoolean("enabled", true),
                            item.optBoolean("regex", false));
                    if (!e.text.trim().isEmpty()) state.blacklist.add(e);
                }
            }
        } catch (Throwable ignored) {
        }
        return state;
    }

    /**
     * Migrates one legacy FilterSpec JSON (the previously active preset) into
     * the new state. Include lists have no equivalent in the new model and are
     * dropped; exclude lists become blacklist entries.
     */
    public static FilterState fromLegacySpecJson(String json) {
        FilterState state = new FilterState();
        if (json == null || json.isEmpty()) return state;
        try {
            JSONObject root = new JSONObject(json);
            state.followingFeed = root.optBoolean("followingFeed", false);
            state.showReplies = !root.optBoolean("excludeReplies", false);
            state.showRetweets = !root.optBoolean("excludeRetweets", false);
            addLegacyEntries(state, root, "excludeKeywords", "");
            addLegacyEntries(state, root, "excludeHashtags", "#");
            addLegacyEntries(state, root, "excludeMentions", "@");
        } catch (Throwable ignored) {
        }
        return state;
    }

    private static void addLegacyEntries(FilterState state, JSONObject root,
                                         String key, String prefix) {
        JSONArray arr = root.optJSONArray(key);
        if (arr == null) return;
        for (int i = 0; i < arr.length(); i++) {
            String value = arr.optString(i, "").trim();
            if (value.isEmpty()) continue;
            if (!prefix.isEmpty() && !value.startsWith(prefix)) value = prefix + value;
            state.blacklist.add(new Entry(value, true, false));
        }
    }
}
