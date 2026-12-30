package app.morphe.extension.newx.postfilter;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.StringSetting;

public final class PostFilterRuleStore {
    static final String ENABLED_KEY = "newx.content.post_filtering.enabled";
    static final String STRUCTURED_RULES_KEY = "newx.content.post_filtering.rules";
    private static final int SCHEMA_VERSION = 1;

    public enum ValidationError {
        BLANK_PHRASE,
        NO_SCOPE,
        DUPLICATE_PHRASE,
        INVALID_REGEX,
        REGEX_TOO_LONG,
        INVALID_LANGUAGE,
    }

    public static final class BulkAddResult {
        private final int added;
        private final int skipped;

        public BulkAddResult(int added, int skipped) {
            this.added = added;
            this.skipped = skipped;
        }

        public int getAdded() {
            return added;
        }

        public int getSkipped() {
            return skipped;
        }
    }

    public static final class ValidationException extends IllegalArgumentException {
        private final ValidationError error;

        ValidationException(ValidationError error) {
            super(error.name());
            this.error = error;
        }

        public ValidationError getError() {
            return error;
        }
    }

    public static final class Snapshot {
        private static final Snapshot EMPTY = new Snapshot(Collections.emptyList());
        private final List<PostFilterRule> rules;
        private final List<String> contentPhrases;
        private final List<String> usernamePhrases;
        private final List<String> displayNamePhrases;
        private final List<String> urlPhrases;
        private final List<String> hashtagPhrases;
        private final List<PostFilterRule> advancedRules;
        private final boolean hasContentRules;
        private final boolean hasUsernameRules;
        private final boolean hasDisplayNameRules;
        private final boolean hasUrlRules;
        private final boolean hasHashtagRules;
        private final boolean hasMediaFilterRules;
        private final boolean hasLanguageFilterRules;
        private final boolean hasTimelineScopeRules;
        private final boolean hasExpiringRules;
        // Built once on first filter pass; snapshots are cached, so the
        // automaton cost amortizes across all timeline loads until rules change.
        private volatile PhraseMatcher contentMatcher;
        private volatile PhraseMatcher usernameMatcher;
        private volatile PhraseMatcher displayNameMatcher;
        private volatile PhraseMatcher urlMatcher;
        private volatile PhraseMatcher hashtagMatcher;

        private Snapshot(List<PostFilterRule> source) {
            rules = Collections.unmodifiableList(new ArrayList<>(source));
            List<String> content = new ArrayList<>();
            List<String> usernames = new ArrayList<>();
            List<String> displayNames = new ArrayList<>();
            List<String> urls = new ArrayList<>();
            List<String> hashtags = new ArrayList<>();
            List<PostFilterRule> advanced = new ArrayList<>();
            boolean anyContent = false;
            boolean anyUsername = false;
            boolean anyDisplayName = false;
            boolean anyUrl = false;
            boolean anyHashtag = false;
            boolean anyMedia = false;
            boolean anyLanguage = false;
            boolean anyTimelineScope = false;
            boolean anyExpiring = false;

            for (PostFilterRule rule : rules) {
                if (!rule.isEnabled()) continue;
                if (rule.hasMediaFilter()) anyMedia = true;
                if (rule.hasLanguageFilter()) anyLanguage = true;
                if (rule.getTimelineScope() != PostFilterRule.TimelineScope.ALL) anyTimelineScope = true;
                if (rule.getExpiresAtMs() > PostFilterRule.EXPIRES_NEVER) anyExpiring = true;

                boolean standalone = rule.isStandaloneFilter();
                if (!standalone) {
                    if (rule.matchesContent()) anyContent = true;
                    if (rule.matchesUsernames()) anyUsername = true;
                    if (rule.matchesDisplayNames()) anyDisplayName = true;
                    if (rule.matchesUrls()) anyUrl = true;
                    if (rule.matchesHashtags()) anyHashtag = true;
                }

                if (rule.isFastPathSubstring()) {
                    if (rule.matchesContent()) content.add(rule.getNormalizedPhrase());
                    if (rule.matchesUsernames()) {
                        String u = rule.getNormalizedUsernamePhrase();
                        if (!u.isEmpty()) usernames.add(u);
                    }
                    if (rule.matchesDisplayNames()) displayNames.add(rule.getNormalizedPhrase());
                    if (rule.matchesUrls()) urls.add(rule.getNormalizedPhrase());
                    if (rule.matchesHashtags()) {
                        String h = rule.getNormalizedHashtagPhrase();
                        if (!h.isEmpty()) hashtags.add(h);
                    }
                } else {
                    advanced.add(rule);
                }
            }

            contentPhrases = Collections.unmodifiableList(content);
            usernamePhrases = Collections.unmodifiableList(usernames);
            displayNamePhrases = Collections.unmodifiableList(displayNames);
            urlPhrases = Collections.unmodifiableList(urls);
            hashtagPhrases = Collections.unmodifiableList(hashtags);
            advancedRules = Collections.unmodifiableList(advanced);
            hasContentRules = anyContent;
            hasUsernameRules = anyUsername;
            hasDisplayNameRules = anyDisplayName;
            hasUrlRules = anyUrl;
            hasHashtagRules = anyHashtag;
            hasMediaFilterRules = anyMedia;
            hasLanguageFilterRules = anyLanguage;
            hasTimelineScopeRules = anyTimelineScope;
            hasExpiringRules = anyExpiring;
        }

        public List<PostFilterRule> getRules() {
            return rules;
        }

        List<String> contentPhrases() {
            return contentPhrases;
        }

        List<String> usernamePhrases() {
            return usernamePhrases;
        }

        List<String> hashtagPhrases() {
            return hashtagPhrases;
        }

        List<PostFilterRule> advancedRules() {
            return advancedRules;
        }

        PhraseMatcher contentMatcher() {
            PhraseMatcher matcher = contentMatcher;
            if (matcher != null) return matcher;
            matcher = PhraseMatcher.of(contentPhrases);
            contentMatcher = matcher;
            return matcher;
        }

        PhraseMatcher usernameMatcher() {
            PhraseMatcher matcher = usernameMatcher;
            if (matcher != null) return matcher;
            matcher = PhraseMatcher.of(usernamePhrases);
            usernameMatcher = matcher;
            return matcher;
        }

        PhraseMatcher displayNameMatcher() {
            PhraseMatcher matcher = displayNameMatcher;
            if (matcher != null) return matcher;
            matcher = PhraseMatcher.of(displayNamePhrases);
            displayNameMatcher = matcher;
            return matcher;
        }

        PhraseMatcher urlMatcher() {
            PhraseMatcher matcher = urlMatcher;
            if (matcher != null) return matcher;
            matcher = PhraseMatcher.of(urlPhrases);
            urlMatcher = matcher;
            return matcher;
        }

        PhraseMatcher hashtagMatcher() {
            PhraseMatcher matcher = hashtagMatcher;
            if (matcher != null) return matcher;
            matcher = PhraseMatcher.of(hashtagPhrases);
            hashtagMatcher = matcher;
            return matcher;
        }

        public boolean hasEnabledRules() {
            return !contentPhrases.isEmpty()
                    || !usernamePhrases.isEmpty()
                    || !displayNamePhrases.isEmpty()
                    || !urlPhrases.isEmpty()
                    || !hashtagPhrases.isEmpty()
                    || !advancedRules.isEmpty();
        }

        public boolean hasContentRules() {
            return hasContentRules;
        }

        public boolean hasUsernameRules() {
            return hasUsernameRules;
        }

        public boolean hasDisplayNameRules() {
            return hasDisplayNameRules;
        }

        public boolean hasUrlRules() {
            return hasUrlRules;
        }

        public boolean hasHashtagRules() {
            return hasHashtagRules;
        }

        public boolean hasMediaFilterRules() {
            return hasMediaFilterRules;
        }

        public boolean hasLanguageFilterRules() {
            return hasLanguageFilterRules;
        }

        public boolean hasTimelineScopeRules() {
            return hasTimelineScopeRules;
        }

        public boolean hasExpiringRules() {
            return hasExpiringRules;
        }
    }

    interface Persistence {
        @Nullable String readStructuredRules();
        boolean readEnabled();
        void writeStructuredRules(String value);
        void writeEnabled(boolean enabled);
    }

    private final Object lock = new Object();
    private final Persistence persistence;
    private volatile Snapshot cachedSnapshot;
    private volatile boolean cachedEnabled;
    private volatile boolean loaded;
    private volatile boolean loadCorrupted;

    PostFilterRuleStore(Persistence persistence) {
        this.persistence = persistence;
    }

    public static PostFilterRuleStore shared() {
        return Holder.INSTANCE;
    }

    public static Snapshot snapshotOf(List<PostFilterRule> rules) {
        return rules.isEmpty() ? Snapshot.EMPTY : new Snapshot(rules);
    }

    public Snapshot snapshot() {
        ensureLoaded();
        return cachedSnapshot;
    }

    public boolean isEnabled() {
        ensureLoaded();
        return cachedEnabled;
    }

    public boolean isCorrupted() {
        ensureLoaded();
        return loadCorrupted;
    }

    public void resetCorrupted() {
        ensureLoaded();
        synchronized (lock) {
            loadCorrupted = false;
            publish(Collections.emptyList());
        }
    }

    public void setEnabled(boolean enabled) {
        ensureLoaded();
        synchronized (lock) {
            if (cachedEnabled == enabled) return;
            persistence.writeEnabled(enabled);
            cachedEnabled = enabled;
        }
    }

    public int pruneExpired() {
        return pruneExpired(System.currentTimeMillis());
    }

    public int pruneExpired(long nowMs) {
        ensureLoaded();
        synchronized (lock) {
            if (loadCorrupted) return 0;
            List<PostFilterRule> current = cachedSnapshot.rules;
            if (current.isEmpty()) return 0;
            List<PostFilterRule> remaining = null;
            int removed = 0;
            for (int index = 0; index < current.size(); index++) {
                PostFilterRule rule = current.get(index);
                if (rule.isExpired(nowMs)) {
                    if (remaining == null) {
                        remaining = new ArrayList<>(current.subList(0, index));
                    }
                    removed++;
                } else if (remaining != null) {
                    remaining.add(rule);
                }
            }
            if (removed > 0 && remaining != null) {
                publish(remaining);
            }
            return removed;
        }
    }

    public PostFilterRule add(String phrase, boolean matchContent, boolean matchUsernames) {
        return save(
                null,
                phrase,
                matchContent,
                matchUsernames,
                false,
                false,
                false,
                PostFilterRule.MatchMode.SUBSTRING,
                false,
                PostFilterRule.MediaFilter.ANY,
                PostFilterRule.TimelineScope.ALL,
                "",
                PostFilterRule.EXPIRES_NEVER
        );
    }

    public PostFilterRule add(
            String phrase,
            boolean matchContent,
            boolean matchUsernames,
            boolean matchDisplayNames,
            boolean matchUrls,
            PostFilterRule.MatchMode matchMode,
            boolean caseSensitive
    ) {
        return save(
                null,
                phrase,
                matchContent,
                matchUsernames,
                matchDisplayNames,
                matchUrls,
                false,
                matchMode,
                caseSensitive,
                PostFilterRule.MediaFilter.ANY,
                PostFilterRule.TimelineScope.ALL,
                "",
                PostFilterRule.EXPIRES_NEVER
        );
    }

    public PostFilterRule add(
            String phrase,
            boolean matchContent,
            boolean matchUsernames,
            boolean matchDisplayNames,
            boolean matchUrls,
            boolean matchHashtags,
            PostFilterRule.MatchMode matchMode,
            boolean caseSensitive,
            @Nullable PostFilterRule.MediaFilter mediaFilter,
            @Nullable PostFilterRule.TimelineScope timelineScope,
            @Nullable String languageFilter,
            long expiresAtMs
    ) {
        return save(
                null,
                phrase,
                matchContent,
                matchUsernames,
                matchDisplayNames,
                matchUrls,
                matchHashtags,
                matchMode,
                caseSensitive,
                mediaFilter,
                timelineScope,
                languageFilter,
                expiresAtMs
        );
    }

    public PostFilterRule update(
            String id,
            String phrase,
            boolean matchContent,
            boolean matchUsernames
    ) {
        return save(
                id,
                phrase,
                matchContent,
                matchUsernames,
                false,
                false,
                false,
                PostFilterRule.MatchMode.SUBSTRING,
                false,
                PostFilterRule.MediaFilter.ANY,
                PostFilterRule.TimelineScope.ALL,
                "",
                PostFilterRule.EXPIRES_NEVER
        );
    }

    public PostFilterRule update(
            String id,
            String phrase,
            boolean matchContent,
            boolean matchUsernames,
            boolean matchDisplayNames,
            boolean matchUrls,
            PostFilterRule.MatchMode matchMode,
            boolean caseSensitive
    ) {
        return save(
                id,
                phrase,
                matchContent,
                matchUsernames,
                matchDisplayNames,
                matchUrls,
                false,
                matchMode,
                caseSensitive,
                PostFilterRule.MediaFilter.ANY,
                PostFilterRule.TimelineScope.ALL,
                "",
                PostFilterRule.EXPIRES_NEVER
        );
    }

    public PostFilterRule update(
            String id,
            String phrase,
            boolean matchContent,
            boolean matchUsernames,
            boolean matchDisplayNames,
            boolean matchUrls,
            boolean matchHashtags,
            PostFilterRule.MatchMode matchMode,
            boolean caseSensitive,
            @Nullable PostFilterRule.MediaFilter mediaFilter,
            @Nullable PostFilterRule.TimelineScope timelineScope,
            @Nullable String languageFilter,
            long expiresAtMs
    ) {
        return save(
                id,
                phrase,
                matchContent,
                matchUsernames,
                matchDisplayNames,
                matchUrls,
                matchHashtags,
                matchMode,
                caseSensitive,
                mediaFilter,
                timelineScope,
                languageFilter,
                expiresAtMs
        );
    }

    public BulkAddResult bulkAdd(
            String multiLineInput,
            boolean matchContent,
            boolean matchUsernames,
            boolean matchDisplayNames,
            boolean matchUrls,
            PostFilterRule.MatchMode matchMode,
            boolean caseSensitive
    ) {
        return bulkAdd(
                multiLineInput,
                matchContent,
                matchUsernames,
                matchDisplayNames,
                matchUrls,
                false,
                matchMode,
                caseSensitive,
                PostFilterRule.MediaFilter.ANY,
                PostFilterRule.TimelineScope.ALL,
                "",
                PostFilterRule.EXPIRES_NEVER
        );
    }

    public BulkAddResult bulkAdd(
            String multiLineInput,
            boolean matchContent,
            boolean matchUsernames,
            boolean matchDisplayNames,
            boolean matchUrls,
            boolean matchHashtags,
            PostFilterRule.MatchMode matchMode,
            boolean caseSensitive,
            @Nullable PostFilterRule.MediaFilter mediaFilter,
            @Nullable PostFilterRule.TimelineScope timelineScope,
            @Nullable String languageFilter,
            long expiresAtMs
    ) {
        ensureLoaded();
        if (!matchContent && !matchUsernames && !matchDisplayNames && !matchUrls && !matchHashtags) {
            throw new ValidationException(ValidationError.NO_SCOPE);
        }
        String trimmedLanguage = languageFilter == null ? "" : languageFilter.trim();
        if (!PostFilterRule.isValidLanguageFilterInput(trimmedLanguage)) {
            throw new ValidationException(ValidationError.INVALID_LANGUAGE);
        }
        synchronized (lock) {
            requireNotCorruptedLocked();
            List<PostFilterRule> updated = new ArrayList<>(cachedSnapshot.rules);
            Set<String> seenKeys = new LinkedHashSet<>();
            for (PostFilterRule existing : updated) {
                seenKeys.add(dedupKey(existing));
            }
            int added = 0;
            int skipped = 0;
            if (multiLineInput != null) {
                for (String rawLine : multiLineInput.split("\r?\n")) {
                    String trimmed = rawLine.trim();
                    if (trimmed.isEmpty()) continue;
                    try {
                        PostFilterRule candidate = buildValidatedRule(
                                UUID.randomUUID().toString(),
                                trimmed,
                                matchContent,
                                matchUsernames,
                                matchDisplayNames,
                                matchUrls,
                                matchHashtags,
                                matchMode,
                                caseSensitive,
                                mediaFilter,
                                timelineScope,
                                trimmedLanguage,
                                expiresAtMs,
                                true
                        );
                        String key = dedupKey(candidate);
                        if (seenKeys.add(key)) {
                            updated.add(candidate);
                            added++;
                        } else {
                            skipped++;
                        }
                    } catch (IllegalArgumentException ignored) {
                        skipped++;
                    }
                }
            }
            if (added > 0) {
                publish(updated);
            }
            return new BulkAddResult(added, skipped);
        }
    }

    public String exportJson() {
        ensureLoaded();
        synchronized (lock) {
            try {
                return new JSONObject(serialize(cachedSnapshot.rules)).toString(2);
            } catch (JSONException exception) {
                throw new IllegalStateException("Could not export post-filter rules", exception);
            }
        }
    }

    public int importJson(String serialized, boolean replaceExisting) throws JSONException {
        ensureLoaded();
        List<PostFilterRule> incoming = deserialize(serialized);
        synchronized (lock) {
            List<PostFilterRule> updated = replaceExisting
                    ? new ArrayList<>()
                    : new ArrayList<>(cachedSnapshot.rules);
            Set<String> seenKeys = new LinkedHashSet<>();
            for (PostFilterRule existing : updated) {
                seenKeys.add(dedupKey(existing));
            }
            int added = 0;
            for (PostFilterRule rule : incoming) {
                if (seenKeys.add(dedupKey(rule))) {
                    updated.add(rule);
                    added++;
                }
            }
            loadCorrupted = false;
            publish(updated);
            return added;
        }
    }

    public void remove(String id) {
        ensureLoaded();
        synchronized (lock) {
            requireNotCorruptedLocked();
            List<PostFilterRule> updated = new ArrayList<>(cachedSnapshot.rules);
            if (!updated.removeIf(rule -> rule.getId().equals(id))) return;
            publish(updated);
        }
    }

    public void setRuleEnabled(String id, boolean enabled) {
        ensureLoaded();
        synchronized (lock) {
            requireNotCorruptedLocked();
            List<PostFilterRule> updated = new ArrayList<>(cachedSnapshot.rules);
            for (int index = 0; index < updated.size(); index++) {
                PostFilterRule rule = updated.get(index);
                if (!rule.getId().equals(id)) continue;
                if (rule.isEnabled() == enabled) return;
                updated.set(index, rule.withEnabled(enabled));
                publish(updated);
                return;
            }
        }
    }

    private PostFilterRule save(
            @Nullable String id,
            String phrase,
            boolean matchContent,
            boolean matchUsernames,
            boolean matchDisplayNames,
            boolean matchUrls,
            boolean matchHashtags,
            PostFilterRule.MatchMode matchMode,
            boolean caseSensitive,
            @Nullable PostFilterRule.MediaFilter mediaFilter,
            @Nullable PostFilterRule.TimelineScope timelineScope,
            @Nullable String languageFilter,
            long expiresAtMs
    ) {
        ensureLoaded();
        String trimmedPhrase = phrase == null ? "" : phrase.trim();
        String trimmedLanguage = languageFilter == null ? "" : languageFilter.trim();
        synchronized (lock) {
            requireNotCorruptedLocked();
            List<PostFilterRule> updated = new ArrayList<>(cachedSnapshot.rules);
            int existingIndex = id == null ? -1 : indexOf(updated, id);
            if (id != null && existingIndex < 0) {
                throw new IllegalArgumentException("Unknown post-filter rule: " + id);
            }
            boolean enabled = existingIndex < 0 || updated.get(existingIndex).isEnabled();
            PostFilterRule saved = buildValidatedRule(
                    id == null ? UUID.randomUUID().toString() : id,
                    trimmedPhrase,
                    matchContent,
                    matchUsernames,
                    matchDisplayNames,
                    matchUrls,
                    matchHashtags,
                    matchMode,
                    caseSensitive,
                    mediaFilter,
                    timelineScope,
                    trimmedLanguage,
                    expiresAtMs,
                    enabled
            );
            String candidateKey = dedupKey(saved);
            for (PostFilterRule existing : cachedSnapshot.rules) {
                if (existing.getId().equals(id)) continue;
                if (dedupKey(existing).equals(candidateKey)) {
                    throw new ValidationException(ValidationError.DUPLICATE_PHRASE);
                }
            }
            if (existingIndex < 0) {
                updated.add(saved);
            } else {
                updated.set(existingIndex, saved);
            }
            publish(updated);
            return saved;
        }
    }

    private static PostFilterRule buildValidatedRule(
            String id,
            String trimmedPhrase,
            boolean matchContent,
            boolean matchUsernames,
            boolean matchDisplayNames,
            boolean matchUrls,
            boolean matchHashtags,
            PostFilterRule.MatchMode matchMode,
            boolean caseSensitive,
            @Nullable PostFilterRule.MediaFilter mediaFilter,
            @Nullable PostFilterRule.TimelineScope timelineScope,
            String trimmedLanguage,
            long expiresAtMs,
            boolean enabled
    ) {
        if (!PostFilterRule.isValidLanguageFilterInput(trimmedLanguage)) {
            throw new ValidationException(ValidationError.INVALID_LANGUAGE);
        }
        PostFilterRule.MediaFilter resolvedMedia =
                mediaFilter == null ? PostFilterRule.MediaFilter.ANY : mediaFilter;
        PostFilterRule.TimelineScope resolvedScope =
                timelineScope == null ? PostFilterRule.TimelineScope.ALL : timelineScope;
        PostFilterRule.MatchMode resolvedMode =
                matchMode == null ? PostFilterRule.MatchMode.SUBSTRING : matchMode;
        boolean hasStandaloneCriteria =
                resolvedMedia != PostFilterRule.MediaFilter.ANY || !trimmedLanguage.isEmpty();

        if (trimmedPhrase.isEmpty()) {
            if (!hasStandaloneCriteria) {
                throw new ValidationException(ValidationError.BLANK_PHRASE);
            }
        } else {
            if (!matchContent && !matchUsernames && !matchDisplayNames && !matchUrls && !matchHashtags) {
                throw new ValidationException(ValidationError.NO_SCOPE);
            }
            if (resolvedMode == PostFilterRule.MatchMode.REGEX) {
                if (trimmedPhrase.length() > PostFilterRule.MAX_REGEX_LENGTH) {
                    throw new ValidationException(ValidationError.REGEX_TOO_LONG);
                }
                try {
                    PostFilterRule.compileRegex(trimmedPhrase, caseSensitive);
                } catch (IllegalArgumentException exception) {
                    throw new ValidationException(ValidationError.INVALID_REGEX);
                }
            } else {
                boolean usernameOnly = matchUsernames
                        && !matchContent && !matchDisplayNames && !matchUrls && !matchHashtags;
                boolean hashtagOnly = matchHashtags
                        && !matchContent && !matchUsernames && !matchDisplayNames && !matchUrls;
                String normalized;
                if (usernameOnly) {
                    normalized = PostFilterRule.normalizeUsername(trimmedPhrase);
                } else if (hashtagOnly) {
                    normalized = PostFilterRule.normalizeHashtag(trimmedPhrase);
                } else {
                    normalized = PostFilterRule.normalize(trimmedPhrase);
                }
                if (normalized.isEmpty()) {
                    throw new ValidationException(ValidationError.BLANK_PHRASE);
                }
            }
        }

        return new PostFilterRule(
                id,
                trimmedPhrase,
                matchContent,
                matchUsernames,
                matchDisplayNames,
                matchUrls,
                matchHashtags,
                resolvedMode,
                caseSensitive,
                resolvedMedia,
                resolvedScope,
                trimmedLanguage,
                expiresAtMs,
                enabled
        );
    }

    private static String dedupKey(PostFilterRule rule) {
        boolean hasV3Qualifiers = rule.getMediaFilter() != PostFilterRule.MediaFilter.ANY
                || rule.getTimelineScope() != PostFilterRule.TimelineScope.ALL
                || !rule.getNormalizedLanguageFilter().isEmpty()
                || rule.matchesHashtags();
        if (!hasV3Qualifiers
                && rule.getMatchMode() == PostFilterRule.MatchMode.SUBSTRING
                && !rule.isCaseSensitive()) {
            return rule.getNormalizedPhrase();
        }
        return rule.getMatchMode().name()
                + "|" + rule.isCaseSensitive()
                + "|" + rule.getNormalizedPhrase()
                + "|" + rule.getMediaFilter().name()
                + "|" + rule.getTimelineScope().name()
                + "|" + rule.getNormalizedLanguageFilter()
                + "|" + rule.matchesHashtags();
    }

    private void requireNotCorruptedLocked() {
        if (loadCorrupted) {
            throw new IllegalStateException(
                    "Post-filter rules storage is corrupted; import or reset before mutating"
            );
        }
    }

    private void ensureLoaded() {
        if (loaded) return;
        synchronized (lock) {
            if (loaded) return;
            cachedEnabled = persistence.readEnabled();
            cachedSnapshot = loadRules();
            loaded = true;
        }
    }

    private Snapshot loadRules() {
        String structured = persistence.readStructuredRules();
        if (structured != null && !structured.isEmpty()) {
            try {
                loadCorrupted = false;
                List<PostFilterRule> deserialized = deserialize(structured);
                long nowMs = System.currentTimeMillis();
                List<PostFilterRule> kept = null;
                for (int index = 0; index < deserialized.size(); index++) {
                    PostFilterRule rule = deserialized.get(index);
                    if (rule.isExpired(nowMs)) {
                        if (kept == null) {
                            kept = new ArrayList<>(deserialized.subList(0, index));
                        }
                    } else if (kept != null) {
                        kept.add(rule);
                    }
                }
                if (kept != null) {
                    persistence.writeStructuredRules(serialize(kept));
                    return kept.isEmpty() ? Snapshot.EMPTY : new Snapshot(kept);
                }
                return deserialized.isEmpty() ? Snapshot.EMPTY : new Snapshot(deserialized);
            } catch (JSONException | IllegalArgumentException exception) {
                loadCorrupted = true;
                NewXLogger.printException(() -> "Failed to read NewX post-filter rules", exception);
                return Snapshot.EMPTY;
            }
        }

        loadCorrupted = false;
        return Snapshot.EMPTY;
    }

    private void publish(List<PostFilterRule> rules) {
        String serialized = serialize(rules);
        persistence.writeStructuredRules(serialized);
        cachedSnapshot = rules.isEmpty() ? Snapshot.EMPTY : new Snapshot(rules);
    }

    static String serialize(List<PostFilterRule> rules) {
        try {
            JSONObject root = new JSONObject();
            root.put("version", SCHEMA_VERSION);
            JSONArray serializedRules = new JSONArray();
            for (PostFilterRule rule : rules) {
                JSONObject serializedRule = new JSONObject();
                serializedRule.put("id", rule.getId());
                serializedRule.put("phrase", rule.getPhrase());
                serializedRule.put("content", rule.matchesContent());
                serializedRule.put("usernames", rule.matchesUsernames());
                if (rule.matchesDisplayNames()) {
                    serializedRule.put("displayNames", true);
                }
                if (rule.matchesUrls()) {
                    serializedRule.put("urls", true);
                }
                if (rule.matchesHashtags()) {
                    serializedRule.put("hashtags", true);
                }
                if (rule.getMatchMode() != PostFilterRule.MatchMode.SUBSTRING) {
                    serializedRule.put("matchMode", rule.getMatchMode().name());
                }
                if (rule.isCaseSensitive()) {
                    serializedRule.put("caseSensitive", true);
                }
                if (rule.getMediaFilter() != PostFilterRule.MediaFilter.ANY) {
                    serializedRule.put("mediaFilter", rule.getMediaFilter().name());
                }
                if (rule.getTimelineScope() != PostFilterRule.TimelineScope.ALL) {
                    serializedRule.put("timelineScope", rule.getTimelineScope().name());
                }
                if (!rule.getLanguageFilter().isEmpty()) {
                    serializedRule.put("languageFilter", rule.getLanguageFilter());
                }
                if (rule.getExpiresAtMs() > PostFilterRule.EXPIRES_NEVER) {
                    serializedRule.put("expiresAtMs", rule.getExpiresAtMs());
                }
                serializedRule.put("enabled", rule.isEnabled());
                serializedRules.put(serializedRule);
            }
            root.put("rules", serializedRules);
            return root.toString();
        } catch (JSONException exception) {
            throw new IllegalStateException("Could not serialize post-filter rules", exception);
        }
    }

    static List<PostFilterRule> deserialize(String serialized) throws JSONException {
        JSONObject root = new JSONObject(serialized);
        int version = root.getInt("version");
        if (version != SCHEMA_VERSION) {
            throw new IllegalArgumentException("Unsupported post-filter schema version: " + version);
        }

        JSONArray serializedRules = root.getJSONArray("rules");
        List<PostFilterRule> rules = new ArrayList<>();
        Set<String> seenKeys = new LinkedHashSet<>();
        for (int index = 0; index < serializedRules.length(); index++) {
            JSONObject value = serializedRules.getJSONObject(index);
            PostFilterRule.MatchMode matchMode =
                    PostFilterRule.MatchMode.parse(value.optString("matchMode", "SUBSTRING"));
            boolean caseSensitive = value.optBoolean("caseSensitive", false);
            PostFilterRule.MediaFilter mediaFilter =
                    PostFilterRule.MediaFilter.parse(value.optString("mediaFilter", "ANY"));
            PostFilterRule.TimelineScope timelineScope =
                    PostFilterRule.TimelineScope.parse(value.optString("timelineScope", "ALL"));
            String languageFilter = value.optString("languageFilter", "").trim();
            long expiresAtMs = Math.max(PostFilterRule.EXPIRES_NEVER, value.optLong("expiresAtMs", 0L));
            PostFilterRule rule = new PostFilterRule(
                    value.getString("id"),
                    value.getString("phrase").trim(),
                    value.getBoolean("content"),
                    value.getBoolean("usernames"),
                    value.optBoolean("displayNames", false),
                    value.optBoolean("urls", false),
                    value.optBoolean("hashtags", false),
                    matchMode,
                    caseSensitive,
                    mediaFilter,
                    timelineScope,
                    languageFilter,
                    expiresAtMs,
                    value.getBoolean("enabled")
            );
            if (rule.getId().isEmpty()) {
                throw new IllegalArgumentException("Invalid post-filter rule");
            }
            if (rule.getNormalizedPhrase().isEmpty() && !rule.hasStandaloneCriteria()) {
                throw new IllegalArgumentException("Invalid post-filter rule");
            }
            if (!rule.getNormalizedPhrase().isEmpty() && !rule.hasTextScope()) {
                throw new IllegalArgumentException("Post-filter rule has no scope");
            }
            if (!rule.hasAnyScope()) {
                throw new IllegalArgumentException("Post-filter rule has no scope");
            }
            if (!seenKeys.add(dedupKey(rule))) {
                throw new IllegalArgumentException("Duplicate post-filter phrase");
            }
            rules.add(rule);
        }
        return Collections.unmodifiableList(rules);
    }

    private static int indexOf(List<PostFilterRule> rules, String id) {
        for (int index = 0; index < rules.size(); index++) {
            if (rules.get(index).getId().equals(id)) return index;
        }
        return -1;
    }

    private static final class Holder {
        private static final PostFilterRuleStore INSTANCE =
                new PostFilterRuleStore(new SharedPreferencesPersistence());
    }

    private static final class SharedPreferencesPersistence implements Persistence {
        private static final BooleanSetting ENABLED_SETTING = new BooleanSetting(ENABLED_KEY, true);
        private static final StringSetting STRUCTURED_RULES_SETTING =
                new StringSetting(STRUCTURED_RULES_KEY, "");

        @Override
        public String readStructuredRules() {
            String serializedRules = STRUCTURED_RULES_SETTING.get();
            return serializedRules.isEmpty() ? null : serializedRules;
        }

        @Override
        public boolean readEnabled() {
            return ENABLED_SETTING.get();
        }

        @Override
        public void writeStructuredRules(String value) {
            STRUCTURED_RULES_SETTING.save(value);
        }

        @Override
        public void writeEnabled(boolean enabled) {
            ENABLED_SETTING.save(enabled);
        }
    }
}
