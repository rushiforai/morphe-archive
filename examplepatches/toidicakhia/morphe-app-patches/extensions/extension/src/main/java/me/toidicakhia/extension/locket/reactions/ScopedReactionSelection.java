package me.toidicakhia.extension.locket.reactions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A durable, immutable snapshot. Only exact IDs can select a reaction; display names are ignored.
 * Scoped tails are independently enabled. An empty string sent by a stock button always means
 * "no override", rather than becoming a synthetic empty reaction.
 */
public final class ScopedReactionSelection {
    static String requireId(String id) { return Editor.requireId(id); }
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_GLOBAL = "global";
    private static final String KEY_FRIENDS = "friends";
    private static final String KEY_MOMENTS = "moments";
    private static final String DEFAULT_EMOJI = "❤️";

    private final boolean enabled;
    private final String global;
    private final Map<String, String> friends;
    private final Map<String, String> moments;

    public ScopedReactionSelection() {
        this(false, DEFAULT_EMOJI, Collections.<String, String>emptyMap(),
                Collections.<String, String>emptyMap());
    }

    ScopedReactionSelection(boolean enabled, String global, Map<String, String> friends,
                            Map<String, String> moments) {
        this.enabled = enabled;
        this.global = global == null ? "" : global;
        this.friends = Collections.unmodifiableMap(new LinkedHashMap<>(friends));
        this.moments = Collections.unmodifiableMap(new LinkedHashMap<>(moments));
    }

    public boolean isEnabled() { return enabled; }
    public String getGlobalReaction() { return global; }

    public String getFriendReaction(String authorUid) {
        return friends.get(requireId(authorUid));
    }

    public String getMomentReaction(ScopedReactionTarget target) {
        return target != null ? moments.get(momentKey(target)) : null;
    }

    /** Encoded exact IDs are internal persistence keys, never user-entered identity labels. */
    private static String momentKey(ScopedReactionTarget target) {
        return target.uid.length() + ":" + target.uid + ":" + target.authorUid;
    }

    public Map<String, String> getFriendReactions() { return friends; }
    public Map<String, String> getMomentReactions() { return moments; }

    public ScopedReactionSelection clearAll() { return new ScopedReactionSelection(); }

    public Editor edit() { return new Editor(this); }

    public String toJson() {
        JSONObject root = new JSONObject();
        try {
            root.put(KEY_ENABLED, enabled);
            root.put(KEY_GLOBAL, global);
            putValues(root, KEY_FRIENDS, friends);
            putValues(root, KEY_MOMENTS, moments);
        } catch (JSONException ignored) {
            // String/boolean/map values only: org.json throws on the signature, not for these values.
        }
        return root.toString();
    }

    private static void putValues(JSONObject root, String key, Map<String, String> values)
            throws JSONException {
        JSONArray array = new JSONArray();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            JSONArray pair = new JSONArray();
            pair.put(entry.getKey());
            pair.put(entry.getValue());
            array.put(pair);
        }
        root.put(key, array);
    }

    /** Invalid or unbound entries are discarded and can never match by blank ID/display name. */
    public static ScopedReactionSelection fromJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new ScopedReactionSelection();
        }
        try {
            JSONObject root = new JSONObject(json);
            return new ScopedReactionSelection(
                    root.optBoolean(KEY_ENABLED, false),
                    root.optString(KEY_GLOBAL, ""),
                    readValues(root.optJSONArray(KEY_FRIENDS), false),
                    readValues(root.optJSONArray(KEY_MOMENTS), true));
        } catch (JSONException | IllegalArgumentException ignored) {
            return new ScopedReactionSelection();
        }
    }

    private static Map<String, String> readValues(JSONArray array, boolean moment) {
        LinkedHashMap<String, String> values = new LinkedHashMap<>();
        if (array == null) {
            return values;
        }
        for (int i = 0; i < array.length(); i++) {
            JSONArray pair = array.optJSONArray(i);
            if (pair != null && pair.length() == 2 && pair.opt(1) instanceof String) {
                String id = pair.optString(0, "").trim();
                String reaction = pair.optString(1, "");
                if (!id.isEmpty() && ScopedReactionPalette.isValidOption(reaction)
                        && (!moment || isValidMomentKey(id))) {
                    values.put(id, reaction);
                }
            }
        }
        return values;
    }

    /** Reject arbitrary persisted labels/aliases in the compound moment-key namespace. */
    private static boolean isValidMomentKey(String key) {
        int separator = key.indexOf(':');
        if (separator <= 0) return false;
        try {
            int length = Integer.parseInt(key.substring(0, separator));
            int start = separator + 1;
            if (length <= 0 || start + length >= key.length()) return false;
            String uid = key.substring(start, start + length);
            String author = key.substring(start + length);
            return requireId(uid).equals(uid) && requireId(author).equals(author);
        } catch (IllegalArgumentException invalid) {
            return false;
        }
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ScopedReactionSelection)) {
            return false;
        }
        ScopedReactionSelection that = (ScopedReactionSelection) other;
        return enabled == that.enabled && global.equals(that.global)
                && friends.equals(that.friends) && moments.equals(that.moments);
    }

    @Override
    public int hashCode() { return Objects.hash(enabled, global, friends, moments); }

    /** Builder syntax keeps individual scopes optional and makes clearing an item explicit. */
    public static final class Editor {
        private boolean enabled;
        private String global;
        private final LinkedHashMap<String, String> friends;
        private final LinkedHashMap<String, String> moments;

        private Editor(ScopedReactionSelection snapshot) {
            enabled = snapshot.enabled;
            global = snapshot.global;
            friends = new LinkedHashMap<>(snapshot.friends);
            moments = new LinkedHashMap<>(snapshot.moments);
        }

        public Editor setEnabled(boolean value) { enabled = value; return this; }
        public Editor setGlobalReaction(String value) {
            global = value == null ? "" : value;
            return this;
        }

        public Editor clearGlobalReaction() { return setGlobalReaction(""); }

        public Editor setFriendReaction(String authorUid, String reaction) {
            put(friends, authorUid, reaction);
            return this;
        }

        public Editor clearFriendReaction(String authorUid) {
            friends.remove(requireId(authorUid));
            return this;
        }

        public Editor setMomentReaction(ScopedReactionTarget target, String reaction) {
            if (target == null || target.isOwn) {
                throw new IllegalArgumentException("A captured non-own Locket moment is required");
            }
            put(moments, momentKey(target), reaction);
            return this;
        }

        public Editor clearMomentReaction(ScopedReactionTarget target) {
            if (target != null) {
                moments.remove(momentKey(target));
            }
            return this;
        }

        private static void put(Map<String, String> values, String id, String reaction) {
            values.put(requireId(id), reaction == null ? "" : reaction);
        }

        public ScopedReactionSelection build() {
            return new ScopedReactionSelection(enabled,
                    ScopedReactionPalette.isValidOption(global) ? global : "",
                    friends, moments);
        }

        private static String requireId(String value) {
            String id = value == null ? "" : value.trim();
            if (id.isEmpty()) {
                throw new IllegalArgumentException("An exact Locket identity is required");
            }
            return id;
        }
    }
}
