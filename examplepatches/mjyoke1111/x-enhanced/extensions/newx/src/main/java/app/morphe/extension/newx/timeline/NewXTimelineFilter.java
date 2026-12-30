package app.morphe.extension.newx.timeline;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import app.morphe.extension.newx.filteredreplies.FilteredRepliesStore;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.postfilter.PostFilterMatcher;
import app.morphe.extension.newx.postfilter.PostFilterRule;
import app.morphe.extension.newx.postfilter.PostFilterRuleStore;
import app.morphe.extension.newx.postfilter.VerifiedAccountWhitelistStore;
import app.morphe.extension.newx.translation.QuotedPostTranslator;
import app.morphe.extension.newx.utils.NewXUtils;
import app.morphe.extension.newx.utils.ToStringParser;

public final class NewXTimelineFilter {

    private static final String DEBUG_LOG_PREFIX = "[DEBUG-newx-timeline] ";
    private static final String AI_SOURCE_USER_MARKED = "UserMarked";
    private static final String AI_SOURCE_AUTO_DETECTED = "AutoDetected";
    private static final String AI_SOURCE_NOT_IDENTIFIED = "SourceNotIdentified";
    private static final String VERIFIED_TYPE_BUSINESS = "Business";
    private static final String VERIFIED_TYPE_GOVERNMENT = "Government";
    private static final String VERIFIED_TYPE_USER = "User";
    private static final String VERIFIED_TYPE_UNKNOWN = "Unknown";
    private static final String DISCOVER_MORE_ENTRY_ID = "tweetdetailrelatedtweets";
    private static final String VIDEOS_FOR_YOU_ENTRY_ID_PREFIX = "video-carousel-";

    static final String REC_MODULE_STORIES = "stories";
    static final String REC_MODULE_COMMUNITY_TO_JOIN = "community_to_join";
    static final String REC_MODULE_WHO_TO_SUBSCRIBE = "who_to_subscribe";
    static final String REC_MODULE_BOOKMARKED = "bookmarked";
    static final String REC_MODULE_PINNED_TWEETS = "pinned_tweets";
    static final String REC_MODULE_MESSAGE_PROMPT = "message_prompt";
    static final String REC_MODULE_TOP_PEOPLE_SEARCH = "top_people_search";

    static final String HIDE_REPOSTS_OFF = "off";
    static final String HIDE_REPOSTS_FOR_YOU = "for_you";
    static final String HIDE_REPOSTS_ALL = "all";

    private static final Set<String> SUPPORTED_VERIFIED_TYPES = unmodifiableSetOf(
            VERIFIED_TYPE_BUSINESS, VERIFIED_TYPE_GOVERNMENT, VERIFIED_TYPE_USER, VERIFIED_TYPE_UNKNOWN
    );
    private static final Set<String> SUPPORTED_AI_SOURCES = unmodifiableSetOf(
            AI_SOURCE_USER_MARKED, AI_SOURCE_AUTO_DETECTED, AI_SOURCE_NOT_IDENTIFIED
    );
    private static final Set<String> SUPPORTED_REC_MODULES = unmodifiableSetOf(
            REC_MODULE_STORIES, REC_MODULE_COMMUNITY_TO_JOIN, REC_MODULE_WHO_TO_SUBSCRIBE,
            REC_MODULE_BOOKMARKED, REC_MODULE_PINNED_TWEETS, REC_MODULE_MESSAGE_PROMPT,
            REC_MODULE_TOP_PEOPLE_SEARCH
    );

    private static final int MAX_PARENT_HOPS = 32;
    private static final ResultMemo RESULT_MEMO = new ResultMemo();
    private static final ThreadLocal<Evaluation> CURRENT_EVALUATION = new ThreadLocal<>();
    private static final TimelineModelAccess PRODUCTION_MODEL_ACCESS = new TimelineModelAccess() {
        @Override boolean isModuleItem(Object value) { return isTimelineModuleItem(value); }
        @Override boolean isPost(Object value) { return isTimelinePost(value); }
        @Override boolean isModule(Object value) { return isTimelineModule(value); }
        @Override boolean isRtbImageAd(Object value) { return isTimelineRtbImageAd(value); }
        @Override Object getModuleItem(Object wrapper) { return NewXTimelineFilter.getModuleItem(wrapper); }
        @Override boolean isModuleItemDispensable(Object wrapper) { return NewXTimelineFilter.isModuleItemDispensable(wrapper); }
        @Override Object copyModuleItem(Object wrapper, Object item, boolean dispensable) { return NewXTimelineFilter.copyModuleItem(wrapper, item, dispensable); }
        @Override List<?> getModuleChildren(Object module) { return getModuleInnerContent(module); }
        @Override Object getModuleDisplayType(Object module) { return NewXTimelineFilter.getModuleDisplayType(module); }
        @Override Object copyModule(Object module, List<?> children, Object displayType) {
            return NewXTimelineFilter.copyModule(
                    module, children, getModuleHeader(module), getModuleFooter(module),
                    displayType, getModuleSortIndex(module), getModuleEntryId(module), getModuleClientEventInfo(module)
            );
        }
        @Override Object getPostId(Object post) { return NewXTimelineFilter.getPostId(post); }
        @Override Object getPostRepliedPostId(Object post) { return NewXTimelineFilter.getPostRepliedPostId(post); }
        @Override boolean isVerticalConversation(Object displayType) { return NewXTimelineFilter.isVerticalConversation(displayType); }
        @Override List<?> getVerticalConversationPostIds(Object displayType) { return NewXTimelineFilter.getVerticalConversationPostIds(displayType); }
        @Override Object copyVerticalConversation(Object displayType, List<?> postIds) { return NewXTimelineFilter.copyVerticalConversation(displayType, postIds); }
        @Override String getModuleEntryId(Object module) { return NewXTimelineFilter.getModuleEntryId(module); }
        @Override Object getModuleClientEventInfo(Object module) { return NewXTimelineFilter.getModuleClientEventInfo(module); }
        @Override String getPostEntryId(Object post) { return NewXTimelineFilter.getPostEntryId(post); }
        @Override Object getPostClientEventInfo(Object post) { return NewXTimelineFilter.getPostClientEventInfo(post); }
        @Override Object getPostPromotedMetadata(Object post) { return NewXTimelineFilter.getPostPromotedMetadata(post); }
        @Override boolean isTrend(Object value) { return isTimelineTrend(value); }
        @Override String getTrendEntryId(Object trend) { return NewXTimelineFilter.getTrendEntryId(trend); }
        @Override Object getTrendClientEventInfo(Object trend) { return NewXTimelineFilter.getTrendClientEventInfo(trend); }
        @Override Object getTrendPromotedMetadata(Object trend) { return NewXTimelineFilter.getTrendPromotedMetadata(trend); }
        @Override String getTrendPromotedDescription(Object trend) { return NewXTimelineFilter.getTrendPromotedDescription(trend); }
        @Override boolean isEventSummary(Object value) { return isTimelineEventSummary(value); }
        @Override String getEventSummaryEntryId(Object eventSummary) { return NewXTimelineFilter.getEventSummaryEntryId(eventSummary); }
        @Override Object getEventSummaryClientEventInfo(Object eventSummary) { return NewXTimelineFilter.getEventSummaryClientEventInfo(eventSummary); }
        @Override Object getEventSummaryPromotedMetadata(Object eventSummary) { return NewXTimelineFilter.getEventSummaryPromotedMetadata(eventSummary); }
        @Override boolean isUser(Object value) { return isTimelineUser(value); }
        @Override String getUserEntryId(Object user) { return NewXTimelineFilter.getUserEntryId(user); }
        @Override Object getUserClientEventInfo(Object user) { return NewXTimelineFilter.getUserClientEventInfo(user); }
        @Override Object getUserPromotedMetadata(Object user) { return NewXTimelineFilter.getUserPromotedMetadata(user); }
        @Override boolean isPrompt(Object value) { return isTimelinePrompt(value); }
        @Override String getPromptEntryId(Object prompt) { return NewXTimelineFilter.getPromptEntryId(prompt); }
        @Override Object getPromptClientEventInfo(Object prompt) { return NewXTimelineFilter.getPromptClientEventInfo(prompt); }
        @Override boolean isPromotedClientEventInfo(Object eventInfo) { return NewXTimelineFilter.isPromotedClientEventInfo(eventInfo); }
        @Override String getPostText(Object post) { return NewXTimelineFilter.getPostText(post); }
        @Override List<?> getPostMentions(Object post) { return NewXTimelineFilter.getPostMentions(post); }
        @Override int getMentionStartIdx(Object mention) { return NewXTimelineFilter.getMentionStartIdx(mention); }
        @Override int getMentionEndIdx(Object mention) { return NewXTimelineFilter.getMentionEndIdx(mention); }
        @Override String getMentionScreenName(Object mention) { return NewXTimelineFilter.getMentionScreenName(mention); }
        @Override String getPostAuthorScreenName(Object post) { return NewXTimelineFilter.getPostAuthorScreenName(post); }
        @Override Object getPostAuthorVerifiedType(Object post) { return NewXTimelineFilter.getPostAuthorVerifiedType(post); }
        @Override String getPostAuthorId(Object post) { return NewXTimelineFilter.getPostAuthorId(post); }
        @Override Object getEffectiveCanonicalPost(Object post) { return NewXTimelineFilter.getEffectiveCanonicalPost(post); }
        @Override Object getWrapperCanonicalPost(Object post) { return NewXTimelineFilter.getWrapperCanonicalPost(post); }
        @Override Object getQuotedCanonicalPost(Object post) { return NewXTimelineFilter.getQuotedCanonicalPost(post); }
        @Override Object getNestedQuotedCanonicalPost(Object post) { return NewXTimelineFilter.getNestedQuotedCanonicalPost(post); }
        @Override String getCanonicalPostText(Object canonicalPost) { return NewXTimelineFilter.getCanonicalPostText(canonicalPost); }
        @Override String getCanonicalPostAuthorScreenName(Object canonicalPost) { return NewXTimelineFilter.getCanonicalPostAuthorScreenName(canonicalPost); }
        @Override String getCanonicalPostAuthorName(Object canonicalPost) { return NewXTimelineFilter.getCanonicalPostAuthorName(canonicalPost); }
        @Override Object getCanonicalPostAuthorVerifiedType(Object canonicalPost) { return NewXTimelineFilter.getCanonicalPostAuthorVerifiedType(canonicalPost); }
        @Override String getCanonicalPostAuthorId(Object canonicalPost) { return NewXTimelineFilter.getCanonicalPostAuthorId(canonicalPost); }
        @Override boolean isCanonicalPostAuthorFollowed(Object canonicalPost) { return NewXTimelineFilter.isCanonicalPostAuthorFollowed(canonicalPost); }
        @Override List<?> getCanonicalPostUrls(Object canonicalPost) { return NewXTimelineFilter.getCanonicalPostUrls(canonicalPost); }
        @Override String getUrlEntityExpandedUrl(Object urlEntity) { return NewXTimelineFilter.getUrlEntityExpandedUrl(urlEntity); }
        @Override String getUrlEntityDisplayUrl(Object urlEntity) { return NewXTimelineFilter.getUrlEntityDisplayUrl(urlEntity); }
        @Override Iterable<?> getCanonicalPostMedia(Object canonicalPost) { return NewXTimelineFilter.getCanonicalPostMedia(canonicalPost); }
        @Override int getMediaItemKind(Object mediaItem) { return NewXTimelineFilter.getMediaItemKind(mediaItem); }
        @Override boolean hasCanonicalPostLegacyCard(Object canonicalPost) { return NewXTimelineFilter.hasCanonicalPostLegacyCard(canonicalPost); }
        @Override String getCanonicalPostLang(Object canonicalPost) { return NewXTimelineFilter.getCanonicalPostLang(canonicalPost); }
        @Override List<?> getCanonicalPostHashtags(Object canonicalPost) { return NewXTimelineFilter.getCanonicalPostHashtags(canonicalPost); }
        @Override String getHashtagEntityText(Object hashtagEntity) { return NewXTimelineFilter.getHashtagEntityText(hashtagEntity); }
        @Override boolean isPostRepost(Object post) { return NewXTimelineFilter.isPostRepost(post); }
        @Override boolean isPostQuote(Object post) { return NewXTimelineFilter.isPostQuote(post); }
        @Override boolean isPostSocialProof(Object post) { return NewXTimelineFilter.isPostSocialProof(post); }
        @Override Object getContentDisclosure(Object post) { return NewXTimelineFilter.getContentDisclosure(post); }
        @Override Object getWrapperContentDisclosure(Object post) { return NewXTimelineFilter.getWrapperContentDisclosure(post); }
        @Override Object getQuotedContentDisclosure(Object post) { return NewXTimelineFilter.getQuotedContentDisclosure(post); }
        @Override boolean hasAiGeneratedDisclosure(Object disclosure) { return NewXTimelineFilter.hasAiGeneratedDisclosure(disclosure); }
        @Override Object getAiDetectionSource(Object disclosure) { return NewXTimelineFilter.getAiDetectionSource(disclosure); }
    };

    private static Set<String> unmodifiableSetOf(String... values) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(values)));
    }

    private NewXTimelineFilter() {
    }

    /** Applies all selected timeline filters in one traversal of the immutable item tree. */
    public static Object filterTimelineItems(Object timelineItems) {
        if (timelineItems == null) return null;

        boolean filterPromotedItems = readBooleanSetting(
                "newx.content.filter_promoted_posts",
                false
        );
        boolean hideWhoToFollow = readBooleanSetting(
                "newx.content.hide_who_to_follow",
                false
        );
        boolean hideDiscoverMore = readBooleanSetting(
                "newx.content.hide_discover_more",
                false
        );
        boolean hideVideosForYou = readBooleanSetting(
                "newx.content.hide_videos_for_you",
                false
        );
        Set<String> hiddenRecommendationModules = parseRecommendationModules(readStringSetSetting(
                "newx.content.hidden_recommendation_modules"
        ));
        String hideRepostsMode = normalizeHideRepostsMode(readStringSetting(
                "newx.timeline.hide_reposts",
                HIDE_REPOSTS_OFF
        ));
        boolean hideQuoteTweets = readBooleanSetting(
                "newx.timeline.hide_quote_tweets",
                false
        );
        boolean hideSocialProof = readBooleanSetting(
                "newx.timeline.hide_social_proof",
                false
        );
        Set<String> aiSourcesToHide = parseAiSources(readStringSetSetting(
                "newx.content.hide_ai_generated_posts"
        ));

        PostFilterRuleStore.Snapshot ruleSnapshot = null;
        if (SettingsRegistry.isRegistered("newx.content.post_filtering")) {
            try {
                PostFilterRuleStore store = PostFilterRuleStore.shared();
                if (store.isEnabled()) ruleSnapshot = store.snapshot();
            } catch (RuntimeException exception) {
                logFailure("post-filter rule loading", exception);
            }
        }

        boolean filterTimeline = readBooleanSetting(
                "newx.content.verified_account_filtering.timeline",
                false
        );
        boolean filterThread = readBooleanSetting(
                "newx.content.verified_account_filtering.thread",
                false
        );
        Set<String> verifiedTypesToHide = (filterTimeline || filterThread)
                ? readVerifiedTypesToHide()
                : Collections.emptySet();
        boolean allowFollowedVerified = readBooleanSetting(
                "newx.content.hide_verified_allow_followed",
                true
        );
        Set<String> whitelist = Collections.emptySet();
        if (!verifiedTypesToHide.isEmpty() && (filterTimeline || filterThread)) {
            try {
                whitelist = VerifiedAccountWhitelistStore.shared().snapshot();
            } catch (RuntimeException exception) {
                logFailure("verified-account whitelist loading", exception);
            }
        }

        FilterConfig config = FilterConfig.builder(PRODUCTION_MODEL_ACCESS)
                .filterPromotedItems(filterPromotedItems)
                .hideWhoToFollow(hideWhoToFollow)
                .ruleSnapshot(ruleSnapshot)
                .aiSourcesToHide(aiSourcesToHide)
                .hideDiscoverMore(hideDiscoverMore)
                .hideVideosForYou(hideVideosForYou)
                .hiddenRecommendationModules(hiddenRecommendationModules)
                .hideRepostsMode(hideRepostsMode)
                .hideQuoteTweets(hideQuoteTweets)
                .hideSocialProof(hideSocialProof)
                .verifiedTypesToHide(verifiedTypesToHide)
                .whitelist(whitelist)
                .allowFollowedVerified(allowFollowedVerified)
                .filterTimeline(filterTimeline)
                .filterThread(filterThread)
                .build();
        Object result = filterTimelineItems(timelineItems, config, RESULT_MEMO);
        app.morphe.extension.newx.translation.PostTranslator.prefetchTimelineItems(result);
        return result;
    }

    /** Paired canonical, quoted, and nested-quoted post entry extracted for prefetching. */
    public static final class PrefetchPostEntry {
        public final Object canonicalPost;
        public final Object quotedPost;
        public final Object nestedQuotedPost;

        PrefetchPostEntry(Object canonicalPost, Object quotedPost, Object nestedQuotedPost) {
            this.canonicalPost = canonicalPost;
            this.quotedPost = quotedPost;
            this.nestedQuotedPost = nestedQuotedPost;
        }
    }

    /**
     * Collects paired canonical, quoted, and nested-quoted posts from {@code timelineItems} in
     * top-to-bottom display order for background translation prefetching, bounded by
     * {@code maxEntries} (tail-slicing when {@code timelineItems} exceeds {@code maxEntries}).
     */
    public static void extractTimelineEntriesForPrefetch(
            Object timelineItems,
            List<PrefetchPostEntry> outEntries,
            int maxEntries
    ) {
        extractTimelineEntriesForPrefetch(timelineItems, outEntries, maxEntries, PRODUCTION_MODEL_ACCESS);
    }

    static void extractTimelineEntriesForPrefetch(
            Object timelineItems,
            List<PrefetchPostEntry> outEntries,
            int maxEntries,
            TimelineModelAccess modelAccess
    ) {
        if (outEntries == null || maxEntries <= 0 || !(timelineItems instanceof Iterable<?> iterable)) {
            return;
        }
        if (timelineItems instanceof List<?> list) {
            int start = Math.max(0, list.size() - maxEntries);
            for (int i = start; i < list.size(); i++) {
                if (outEntries.size() >= maxEntries) break;
                extractSingleItemEntries(list.get(i), outEntries, maxEntries, modelAccess);
            }
            return;
        }
        for (Object item : iterable) {
            if (outEntries.size() >= maxEntries) break;
            extractSingleItemEntries(item, outEntries, maxEntries, modelAccess);
        }
    }

    private static void extractSingleItemEntries(
            Object item,
            List<PrefetchPostEntry> outEntries,
            int maxEntries,
            TimelineModelAccess modelAccess
    ) {
        if (item == null || outEntries.size() >= maxEntries) return;
        try {
            Object candidate = modelAccess.isModuleItem(item) ? modelAccess.getModuleItem(item) : item;
            if (candidate == null) return;
            if (modelAccess.isPost(candidate)) {
                collectPostEntryForPrefetch(candidate, outEntries, modelAccess);
            } else if (modelAccess.isModule(candidate)) {
                collectModuleEntriesForPrefetch(candidate, outEntries, maxEntries, modelAccess, 0);
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void collectModuleEntriesForPrefetch(
            Object module,
            List<PrefetchPostEntry> outEntries,
            int maxEntries,
            TimelineModelAccess modelAccess,
            int depth
    ) {
        if (depth > 2) return;
        List<?> children = modelAccess.getModuleChildren(module);
        if (children == null || children.isEmpty()) return;
        for (Object child : children) {
            if (outEntries.size() >= maxEntries) break;
            if (child == null) continue;
            try {
                Object childItem = modelAccess.isModuleItem(child) ? modelAccess.getModuleItem(child) : child;
                if (childItem == null) continue;
                if (modelAccess.isPost(childItem)) {
                    collectPostEntryForPrefetch(childItem, outEntries, modelAccess);
                } else if (modelAccess.isModule(childItem)) {
                    collectModuleEntriesForPrefetch(childItem, outEntries, maxEntries, modelAccess, depth + 1);
                }
            } catch (RuntimeException ignored) {
            }
        }
    }

    private static void collectPostEntryForPrefetch(
            Object postItem,
            List<PrefetchPostEntry> outEntries,
            TimelineModelAccess modelAccess
    ) {
        Object effective = modelAccess.getEffectiveCanonicalPost(postItem);
        Object quoted = modelAccess.getQuotedCanonicalPost(postItem);
        Object nested = QuotedPostTranslator.isNestedEnabled()
                ? modelAccess.getNestedQuotedCanonicalPost(postItem)
                : null;
        if (effective != null || quoted != null || nested != null) {
            outEntries.add(new PrefetchPostEntry(effective, quoted, nested));
        }
    }

    /**
     * Collects effective and quoted canonical posts from {@code timelineItems} in top-to-bottom
     * display order for background translation prefetching, bounded by {@code maxPosts}.
     */
    public static void extractCanonicalPostsForPrefetch(
            Object timelineItems,
            List<Object> outCanonicalPosts,
            List<Object> outQuotedCanonicalPosts,
            int maxPosts
    ) {
        extractCanonicalPostsForPrefetch(
                timelineItems,
                outCanonicalPosts,
                outQuotedCanonicalPosts,
                maxPosts,
                PRODUCTION_MODEL_ACCESS
        );
    }

    static void extractCanonicalPostsForPrefetch(
            Object timelineItems,
            List<Object> outCanonicalPosts,
            List<Object> outQuotedCanonicalPosts,
            int maxPosts,
            TimelineModelAccess modelAccess
    ) {
        if (outCanonicalPosts == null || maxPosts <= 0 || !(timelineItems instanceof Iterable<?> iterable)) {
            return;
        }
        for (Object item : iterable) {
            if (outCanonicalPosts.size() >= maxPosts) break;
            if (item == null) continue;
            try {
                Object candidate = modelAccess.isModuleItem(item) ? modelAccess.getModuleItem(item) : item;
                if (candidate == null) continue;
                if (modelAccess.isPost(candidate)) {
                    collectPostForPrefetch(candidate, outCanonicalPosts, outQuotedCanonicalPosts, modelAccess);
                } else if (modelAccess.isModule(candidate)) {
                    collectModulePostsForPrefetch(
                            candidate,
                            outCanonicalPosts,
                            outQuotedCanonicalPosts,
                            maxPosts,
                            modelAccess,
                            0
                    );
                }
            } catch (RuntimeException ignored) {
            }
        }
    }

    private static void collectModulePostsForPrefetch(
            Object module,
            List<Object> outCanonicalPosts,
            List<Object> outQuotedCanonicalPosts,
            int maxPosts,
            TimelineModelAccess modelAccess,
            int depth
    ) {
        if (depth > 2) return;
        List<?> children = modelAccess.getModuleChildren(module);
        if (children == null || children.isEmpty()) return;
        for (Object child : children) {
            if (outCanonicalPosts.size() >= maxPosts) break;
            if (child == null) continue;
            try {
                Object childItem = modelAccess.isModuleItem(child) ? modelAccess.getModuleItem(child) : child;
                if (childItem == null) continue;
                if (modelAccess.isPost(childItem)) {
                    collectPostForPrefetch(childItem, outCanonicalPosts, outQuotedCanonicalPosts, modelAccess);
                } else if (modelAccess.isModule(childItem)) {
                    collectModulePostsForPrefetch(
                            childItem,
                            outCanonicalPosts,
                            outQuotedCanonicalPosts,
                            maxPosts,
                            modelAccess,
                            depth + 1
                    );
                }
            } catch (RuntimeException ignored) {
            }
        }
    }

    private static void collectPostForPrefetch(
            Object postItem,
            List<Object> outCanonicalPosts,
            List<Object> outQuotedCanonicalPosts,
            TimelineModelAccess modelAccess
    ) {
        Object effective = modelAccess.getEffectiveCanonicalPost(postItem);
        if (effective != null) {
            outCanonicalPosts.add(effective);
        }
        if (outQuotedCanonicalPosts != null) {
            Object quoted = modelAccess.getQuotedCanonicalPost(postItem);
            if (quoted != null) {
                outQuotedCanonicalPosts.add(quoted);
            }
            if (QuotedPostTranslator.isNestedEnabled()) {
                Object nestedQuoted = modelAccess.getNestedQuotedCanonicalPost(postItem);
                if (nestedQuoted != null) {
                    outQuotedCanonicalPosts.add(nestedQuoted);
                }
            }
        }
    }

    private static Set<String> readVerifiedTypesToHide() {
        Set<String> types = new HashSet<>(parseVerifiedTypes(readStringSetSetting(
                "newx.content.hide_verified_account_types"
        )));
        if (readBooleanSetting("newx.content.verified_account_filtering.hide_blue", false)) {
            types.add(VERIFIED_TYPE_USER);
        }
        if (readBooleanSetting("newx.content.verified_account_filtering.hide_business", false)) {
            types.add(VERIFIED_TYPE_BUSINESS);
        }
        if (readBooleanSetting("newx.content.verified_account_filtering.hide_government", false)) {
            types.add(VERIFIED_TYPE_GOVERNMENT);
        }
        return types.isEmpty() ? Collections.emptySet() : types;
    }

    private static boolean readBooleanSetting(String key, boolean defaultValue) {
        return readSetting(key, defaultValue, () -> SettingsRegistry.getBooleanOrDefault(key, defaultValue));
    }

    private static String readStringSetting(String key, String defaultValue) {
        return readSetting(key, defaultValue, () -> SettingsRegistry.getStringOrDefault(key, defaultValue));
    }

    private static Set<String> readStringSetSetting(String key) {
        return readSetting(key, Collections.emptySet(), () -> SettingsRegistry.getStringSetOrDefault(key));
    }

    private static <T> T readSetting(String key, T defaultValue, Supplier<T> reader) {
        if (!SettingsRegistry.isRegistered(key)) return defaultValue;
        try {
            return reader.get();
        } catch (RuntimeException exception) {
            logFailure("timeline filter setting " + key, exception);
            return defaultValue;
        }
    }

    public static Object filterPromotedItems(Object timelineItems) {
        boolean enabled = SettingsRegistry.getBooleanOrDefault("newx.content.filter_promoted_posts", true);
        return filterPromotedItems(timelineItems, enabled);
    }

    public static Object filterPromotedItems(Object timelineItems, boolean enabled) {
        return filterPromotedItems(timelineItems, enabled, PRODUCTION_MODEL_ACCESS);
    }

    static Object filterPromotedItems(Object timelineItems, boolean enabled, TimelineModelAccess modelAccess) {
        if (!enabled) return timelineItems;
        return filterTimelineItems(timelineItems, FilterConfig.builder(modelAccess).filterPromotedItems(true).build(), null);
    }

    public static Object filterDiscoverMore(Object timelineItems) {
        boolean enabled = SettingsRegistry.getBooleanOrDefault("newx.content.hide_discover_more", false);
        return filterDiscoverMore(timelineItems, enabled);
    }

    public static Object filterDiscoverMore(Object timelineItems, boolean enabled) {
        return filterDiscoverMore(timelineItems, enabled, PRODUCTION_MODEL_ACCESS);
    }

    static Object filterDiscoverMore(Object timelineItems, boolean enabled, TimelineModelAccess modelAccess) {
        if (!enabled) return timelineItems;
        return filterTimelineItems(timelineItems, FilterConfig.builder(modelAccess).hideDiscoverMore(true).build(), null);
    }

    public static Object filterVideosForYou(Object timelineItems) {
        boolean enabled = SettingsRegistry.getBooleanOrDefault("newx.content.hide_videos_for_you", false);
        return filterVideosForYou(timelineItems, enabled);
    }

    public static Object filterVideosForYou(Object timelineItems, boolean enabled) {
        return filterVideosForYou(timelineItems, enabled, PRODUCTION_MODEL_ACCESS);
    }

    static Object filterVideosForYou(Object timelineItems, boolean enabled, TimelineModelAccess modelAccess) {
        if (!enabled) return timelineItems;
        return filterTimelineItems(timelineItems, FilterConfig.builder(modelAccess).hideVideosForYou(true).build(), null);
    }

    public static Object filterWhoToFollow(Object timelineItems) {
        boolean enabled = SettingsRegistry.getBooleanOrDefault("newx.content.hide_who_to_follow", false);
        return filterWhoToFollow(timelineItems, enabled);
    }

    public static Object filterWhoToFollow(Object timelineItems, boolean enabled) {
        return filterWhoToFollow(timelineItems, enabled, PRODUCTION_MODEL_ACCESS);
    }

    static Object filterWhoToFollow(Object timelineItems, boolean enabled, TimelineModelAccess modelAccess) {
        if (!enabled) return timelineItems;
        return filterTimelineItems(timelineItems, FilterConfig.builder(modelAccess).hideWhoToFollow(true).build(), null);
    }

    static Object filterRecommendationModules(
            Object timelineItems,
            Set<String> hiddenModules,
            TimelineModelAccess modelAccess
    ) {
        Set<String> parsed = parseRecommendationModules(hiddenModules);
        if (parsed.isEmpty()) return timelineItems;
        return filterTimelineItems(
                timelineItems,
                FilterConfig.builder(modelAccess).hiddenRecommendationModules(parsed).build(),
                null
        );
    }

    static Object filterPostTypes(
            Object timelineItems,
            String hideRepostsMode,
            boolean hideQuoteTweets,
            boolean hideSocialProof,
            TimelineModelAccess modelAccess
    ) {
        String normalizedReposts = normalizeHideRepostsMode(hideRepostsMode);
        if (HIDE_REPOSTS_OFF.equals(normalizedReposts) && !hideQuoteTweets && !hideSocialProof) {
            return timelineItems;
        }
        FilterConfig config = FilterConfig.builder(modelAccess)
                .hideRepostsMode(normalizedReposts)
                .hideQuoteTweets(hideQuoteTweets)
                .hideSocialProof(hideSocialProof)
                .build();
        return filterTimelineItems(timelineItems, config, null);
    }

    public static Object filterPostsByKeyword(Object timelineItems) {
        try {
            PostFilterRuleStore store = PostFilterRuleStore.shared();
            if (!store.isEnabled()) return timelineItems;
            return filterPostsByKeyword(timelineItems, true, store.snapshot(), PRODUCTION_MODEL_ACCESS);
        } catch (RuntimeException exception) {
            logFailure("post-filter rule loading", exception);
            return timelineItems;
        }
    }

    public static Object filterPostsByKeyword(
            Object timelineItems,
            boolean enabled,
            PostFilterRuleStore.Snapshot snapshot
    ) {
        return filterPostsByKeyword(timelineItems, enabled, snapshot, PRODUCTION_MODEL_ACCESS);
    }

    static Object filterPostsByKeyword(
            Object timelineItems,
            boolean enabled,
            PostFilterRuleStore.Snapshot snapshot,
            TimelineModelAccess modelAccess
    ) {
        if (!enabled) return timelineItems;
        return filterTimelineItems(timelineItems, FilterConfig.builder(modelAccess).ruleSnapshot(snapshot).build(), null);
    }

    public static Object filterPostsByVerifiedType(Object timelineItems) {
        boolean filterTimeline = readBooleanSetting("newx.content.verified_account_filtering.timeline", false);
        boolean filterThread = readBooleanSetting("newx.content.verified_account_filtering.thread", false);
        Set<String> types = readVerifiedTypesToHide();
        boolean allowFollowed = readBooleanSetting("newx.content.hide_verified_allow_followed", true);
        return filterPostsByVerifiedType(timelineItems, types, filterTimeline, filterThread, allowFollowed);
    }

    public static Object filterPostsByVerifiedType(Object timelineItems, Set<String> typesToHide) {
        return filterPostsByVerifiedType(timelineItems, typesToHide, true, true);
    }

    public static Object filterPostsByVerifiedType(
            Object timelineItems,
            Set<String> typesToHide,
            boolean filterTimeline,
            boolean filterThread
    ) {
        return filterPostsByVerifiedType(timelineItems, typesToHide, filterTimeline, filterThread, true);
    }

    private static Object filterPostsByVerifiedType(
            Object timelineItems,
            Set<String> typesToHide,
            boolean filterTimeline,
            boolean filterThread,
            boolean allowFollowed
    ) {
        try {
            Set<String> types = parseVerifiedTypes(typesToHide);
            if (types.isEmpty() || (!filterTimeline && !filterThread)) return timelineItems;
            return filterPostsByVerifiedType(
                    timelineItems,
                    types,
                    filterTimeline,
                    filterThread,
                    VerifiedAccountWhitelistStore.shared().snapshot(),
                    allowFollowed,
                    PRODUCTION_MODEL_ACCESS
            );
        } catch (RuntimeException exception) {
            logFailure("verified-account filter loading", exception);
            return timelineItems;
        }
    }

    static Object filterPostsByVerifiedType(
            Object timelineItems,
            Set<String> typesToHide,
            Set<String> whitelist,
            TimelineModelAccess modelAccess
    ) {
        return filterPostsByVerifiedType(timelineItems, typesToHide, true, true, whitelist, true, modelAccess);
    }

    static Object filterPostsByVerifiedType(
            Object timelineItems,
            Set<String> typesToHide,
            boolean filterTimeline,
            boolean filterThread,
            Set<String> whitelist,
            TimelineModelAccess modelAccess
    ) {
        return filterPostsByVerifiedType(timelineItems, typesToHide, filterTimeline, filterThread, whitelist, true, modelAccess);
    }

    static Object filterPostsByVerifiedType(
            Object timelineItems,
            Set<String> typesToHide,
            boolean filterTimeline,
            boolean filterThread,
            Set<String> whitelist,
            boolean allowFollowed,
            TimelineModelAccess modelAccess
    ) {
        Set<String> types = parseVerifiedTypes(typesToHide);
        if (types.isEmpty() || (!filterTimeline && !filterThread)) return timelineItems;
        FilterConfig config = FilterConfig.builder(modelAccess)
                .verifiedTypesToHide(types)
                .whitelist(whitelist)
                .allowFollowedVerified(allowFollowed)
                .filterTimeline(filterTimeline)
                .filterThread(filterThread)
                .build();
        return filterTimelineItems(timelineItems, config, null);
    }

    private static Set<String> parseVerifiedTypes(Set<String> typesToHide) {
        return filterSupported(typesToHide, SUPPORTED_VERIFIED_TYPES);
    }

    public static Object filterAiGeneratedPosts(Object timelineItems) {
        Set<String> sources = SettingsRegistry.getStringSetOrDefault("newx.content.hide_ai_generated_posts");
        return filterAiGeneratedPosts(timelineItems, sources);
    }

    public static Object filterAiGeneratedPosts(Object timelineItems, Set<String> sourcesToHide) {
        return filterAiGeneratedPosts(timelineItems, sourcesToHide, PRODUCTION_MODEL_ACCESS);
    }

    static Object filterAiGeneratedPosts(
            Object timelineItems,
            Set<String> sourcesToHide,
            TimelineModelAccess modelAccess
    ) {
        Set<String> sources = parseAiSources(sourcesToHide);
        if (sources.isEmpty()) return timelineItems;
        return filterTimelineItems(timelineItems, FilterConfig.builder(modelAccess).aiSourcesToHide(sources).build(), null);
    }

    private static Set<String> parseAiSources(Set<String> sourcesToHide) {
        return filterSupported(sourcesToHide, SUPPORTED_AI_SOURCES);
    }

    private static Set<String> parseRecommendationModules(Set<String> configured) {
        return filterSupported(configured, SUPPORTED_REC_MODULES);
    }

    private static Set<String> filterSupported(Set<String> configured, Set<String> allowed) {
        if (configured == null || configured.isEmpty()) return Collections.emptySet();
        Set<String> parsed = new HashSet<>();
        for (String value : configured) {
            if (value != null && allowed.contains(value)) parsed.add(value);
        }
        return parsed.isEmpty() ? Collections.emptySet() : parsed;
    }

    private static String normalizeHideRepostsMode(String mode) {
        if (HIDE_REPOSTS_ALL.equals(mode)) return HIDE_REPOSTS_ALL;
        if (HIDE_REPOSTS_FOR_YOU.equals(mode)) return HIDE_REPOSTS_FOR_YOU;
        return HIDE_REPOSTS_OFF;
    }

    static Object filterTimelineItems(
            Object timelineItems,
            boolean filterPromotedItems,
            boolean hideWhoToFollow,
            PostFilterRuleStore.Snapshot ruleSnapshot,
            Set<String> aiSourcesToHide,
            boolean hideDiscoverMore,
            Set<String> verifiedTypesToHide,
            Set<String> whitelist,
            boolean filterTimeline,
            boolean filterThread,
            TimelineModelAccess modelAccess,
            ResultMemo memo
    ) {
        return filterTimelineItems(
                timelineItems, filterPromotedItems, hideWhoToFollow, ruleSnapshot,
                aiSourcesToHide, hideDiscoverMore, false, verifiedTypesToHide,
                whitelist, filterTimeline, filterThread, modelAccess, memo
        );
    }

    static Object filterTimelineItems(
            Object timelineItems,
            boolean filterPromotedItems,
            boolean hideWhoToFollow,
            PostFilterRuleStore.Snapshot ruleSnapshot,
            Set<String> aiSourcesToHide,
            boolean hideDiscoverMore,
            boolean hideVideosForYou,
            Set<String> verifiedTypesToHide,
            Set<String> whitelist,
            boolean filterTimeline,
            boolean filterThread,
            TimelineModelAccess modelAccess,
            ResultMemo memo
    ) {
        FilterConfig config = FilterConfig.builder(modelAccess)
                .filterPromotedItems(filterPromotedItems)
                .hideWhoToFollow(hideWhoToFollow)
                .ruleSnapshot(ruleSnapshot)
                .aiSourcesToHide(aiSourcesToHide)
                .hideDiscoverMore(hideDiscoverMore)
                .hideVideosForYou(hideVideosForYou)
                .verifiedTypesToHide(verifiedTypesToHide)
                .whitelist(whitelist)
                .filterTimeline(filterTimeline)
                .filterThread(filterThread)
                .build();
        return filterTimelineItems(timelineItems, config, memo);
    }

    private static Object filterTimelineItems(
            Object timelineItems,
            FilterConfig config,
            ResultMemo memo
    ) {
        if (timelineItems == null) return null;
        if (!config.hasActiveFilters()) return timelineItems;
        if (!(timelineItems instanceof Iterable<?> iterable)) return timelineItems;

        if (memo != null) {
            memo.beginPass(config);
        }
        try {
            List<Object> filtered = null;
            List<Object> unchangedPrefix = null;
            List<?> sourceList = timelineItems instanceof List<?> list ? list : null;
            int index = 0;
            for (Object original : iterable) {
                FilterResult result = evaluateTopLevel(original, memo, () -> filterObject(original, config));
                boolean changed = result.remove || result.item != original;
                if (!changed) {
                    if (filtered != null) filtered.add(original);
                    else if (sourceList == null) {
                        if (unchangedPrefix == null) unchangedPrefix = new ArrayList<>();
                        unchangedPrefix.add(original);
                    }
                    index++;
                    continue;
                }

                if (filtered == null) {
                    filtered = new ArrayList<>(sourceList != null ? sourceList.size() : index + 1);
                    if (sourceList != null) {
                        filtered.addAll(sourceList.subList(0, index));
                    } else if (unchangedPrefix != null) {
                        filtered.addAll(unchangedPrefix);
                        unchangedPrefix = null;
                    }
                }
                if (!result.remove) filtered.add(result.item);
                index++;
            }
            if (filtered == null) return timelineItems;
            return immutableList(filtered);
        } catch (RuntimeException exception) {
            logFailure("top-level timeline filtering", exception);
            return timelineItems;
        } finally {
            if (memo != null) memo.endPass();
        }
    }

    /**
     * Returns the memoized result for a top-level item seen in an earlier pass under the same
     * configuration, replaying its FilteredRepliesStore writes in place. X re-emits the whole
     * accumulated timeline on every page, so only new items are evaluated. Results that read
     * the store or swallowed a failure are never cached.
     */
    private static FilterResult evaluateTopLevel(
            Object original,
            ResultMemo memo,
            Supplier<FilterResult> filter
    ) {
        if (memo == null || original == null) return filter.get();
        MemoEntry cached = memo.lookup(original);
        if (cached != null) {
            FilterResult resolved = cached.resolve(original);
            if (resolved != null) {
                try {
                    for (Runnable effect : cached.effects) effect.run();
                    return resolved;
                } catch (RuntimeException exception) {
                    logFailure("replaying memoized timeline item", exception);
                    memo.forget(original);
                }
            } else {
                memo.forget(original);
            }
        }

        Evaluation evaluation = new Evaluation();
        CURRENT_EVALUATION.set(evaluation);
        FilterResult result;
        try {
            result = filter.get();
        } finally {
            CURRENT_EVALUATION.remove();
        }
        if (evaluation.cacheable) {
            memo.store(original, MemoEntry.from(original, result, evaluation.effects));
        }
        return result;
    }

    /** The current item's result depends on mutable state or a failure; don't memoize it. */
    private static void markUncacheable() {
        Evaluation evaluation = CURRENT_EVALUATION.get();
        if (evaluation != null) evaluation.cacheable = false;
    }

    /** Runs a FilteredRepliesStore write and records it for replay on memo hits. */
    private static void applyStoreEffect(Runnable effect) {
        effect.run();
        Evaluation evaluation = CURRENT_EVALUATION.get();
        if (evaluation != null) evaluation.effects.add(effect);
    }

    private static final class Evaluation {
        private boolean cacheable = true;
        private final List<Runnable> effects = new ArrayList<>(2);
    }

    private static final class MemoEntry {
        private static final int KIND_KEEP_ORIGINAL = 0;
        private static final int KIND_REMOVE = 1;
        private static final int KIND_REMOVE_VERIFIED = 2;
        private static final int KIND_REPLACE = 3;

        private final int kind;
        private final WeakReference<Object> replacementRef;
        private final List<Runnable> effects;

        private MemoEntry(int kind, WeakReference<Object> replacementRef, List<Runnable> effects) {
            this.kind = kind;
            this.replacementRef = replacementRef;
            this.effects = effects.isEmpty() ? Collections.emptyList() : effects;
        }

        private static MemoEntry from(Object original, FilterResult result, List<Runnable> effects) {
            if (result.remove) {
                return new MemoEntry(
                        result.verifiedAuthorFiltered ? KIND_REMOVE_VERIFIED : KIND_REMOVE,
                        null,
                        effects
                );
            }
            if (result.item == original) {
                return new MemoEntry(KIND_KEEP_ORIGINAL, null, effects);
            }
            return new MemoEntry(
                    KIND_REPLACE,
                    result.item != null ? new WeakReference<>(result.item) : null,
                    effects
            );
        }

        private FilterResult resolve(Object original) {
            switch (kind) {
                case KIND_KEEP_ORIGINAL:
                    return FilterResult.keep(original);
                case KIND_REMOVE:
                    return FilterResult.remove();
                case KIND_REMOVE_VERIFIED:
                    return FilterResult.removeVerified();
                case KIND_REPLACE:
                    if (replacementRef == null) return FilterResult.replace(null);
                    Object replaced = replacementRef.get();
                    return replaced != null ? FilterResult.replace(replaced) : null;
                default:
                    return null;
            }
        }
    }

    /** Inputs a memoized result was computed under; any change invalidates the memo. */
    private static final class FilterConfig {
        private final boolean filterPromotedItems;
        private final boolean hideWhoToFollow;
        private final PostFilterRuleStore.Snapshot ruleSnapshot;
        private final Set<String> aiSourcesToHide;
        private final boolean hideDiscoverMore;
        private final boolean hideVideosForYou;
        private final Set<String> hiddenRecommendationModules;
        private final String hideRepostsMode;
        private final boolean hideQuoteTweets;
        private final boolean hideSocialProof;
        private final Set<String> verifiedTypesToHide;
        private final Set<String> whitelist;
        private final boolean allowFollowedVerified;
        private final boolean filterTimeline;
        private final boolean filterThread;
        private final TimelineModelAccess modelAccess;

        private FilterConfig(Builder b) {
            this.filterPromotedItems = b.filterPromotedItems;
            this.hideWhoToFollow = b.hideWhoToFollow;
            this.ruleSnapshot = b.ruleSnapshot;
            this.aiSourcesToHide = b.aiSourcesToHide == null ? Collections.emptySet() : b.aiSourcesToHide;
            this.hideDiscoverMore = b.hideDiscoverMore;
            this.hideVideosForYou = b.hideVideosForYou;
            this.hiddenRecommendationModules =
                    b.hiddenRecommendationModules == null ? Collections.emptySet() : b.hiddenRecommendationModules;
            this.hideRepostsMode = normalizeHideRepostsMode(b.hideRepostsMode);
            this.hideQuoteTweets = b.hideQuoteTweets;
            this.hideSocialProof = b.hideSocialProof;
            this.verifiedTypesToHide = b.verifiedTypesToHide == null ? Collections.emptySet() : b.verifiedTypesToHide;
            this.whitelist = b.whitelist == null ? Collections.emptySet() : b.whitelist;
            this.allowFollowedVerified = b.allowFollowedVerified;
            this.filterTimeline = b.filterTimeline;
            this.filterThread = b.filterThread;
            this.modelAccess = b.modelAccess;
        }

        private static Builder builder(TimelineModelAccess modelAccess) {
            return new Builder(modelAccess);
        }

        private static final class Builder {
            private final TimelineModelAccess modelAccess;
            private boolean filterPromotedItems;
            private boolean hideWhoToFollow;
            private PostFilterRuleStore.Snapshot ruleSnapshot;
            private Set<String> aiSourcesToHide = Collections.emptySet();
            private boolean hideDiscoverMore;
            private boolean hideVideosForYou;
            private Set<String> hiddenRecommendationModules = Collections.emptySet();
            private String hideRepostsMode = HIDE_REPOSTS_OFF;
            private boolean hideQuoteTweets;
            private boolean hideSocialProof;
            private Set<String> verifiedTypesToHide = Collections.emptySet();
            private Set<String> whitelist = Collections.emptySet();
            private boolean allowFollowedVerified = true;
            private boolean filterTimeline;
            private boolean filterThread;

            private Builder(TimelineModelAccess modelAccess) { this.modelAccess = modelAccess; }
            private Builder filterPromotedItems(boolean v) { filterPromotedItems = v; return this; }
            private Builder hideWhoToFollow(boolean v) { hideWhoToFollow = v; return this; }
            private Builder ruleSnapshot(PostFilterRuleStore.Snapshot v) { ruleSnapshot = v; return this; }
            private Builder aiSourcesToHide(Set<String> v) { aiSourcesToHide = v; return this; }
            private Builder hideDiscoverMore(boolean v) { hideDiscoverMore = v; return this; }
            private Builder hideVideosForYou(boolean v) { hideVideosForYou = v; return this; }
            private Builder hiddenRecommendationModules(Set<String> v) { hiddenRecommendationModules = v; return this; }
            private Builder hideRepostsMode(String v) { hideRepostsMode = v; return this; }
            private Builder hideQuoteTweets(boolean v) { hideQuoteTweets = v; return this; }
            private Builder hideSocialProof(boolean v) { hideSocialProof = v; return this; }
            private Builder verifiedTypesToHide(Set<String> v) { verifiedTypesToHide = v; return this; }
            private Builder whitelist(Set<String> v) { whitelist = v; return this; }
            private Builder allowFollowedVerified(boolean v) { allowFollowedVerified = v; return this; }
            private Builder filterTimeline(boolean v) { filterTimeline = v; return this; }
            private Builder filterThread(boolean v) { filterThread = v; return this; }
            private FilterConfig build() { return new FilterConfig(this); }
        }

        private boolean hasActiveFilters() {
            return filterPromotedItems
                    || hideWhoToFollow
                    || (ruleSnapshot != null && ruleSnapshot.hasEnabledRules())
                    || !aiSourcesToHide.isEmpty()
                    || ((filterTimeline || filterThread) && !verifiedTypesToHide.isEmpty())
                    || hideDiscoverMore
                    || hideVideosForYou
                    || !hiddenRecommendationModules.isEmpty()
                    || !HIDE_REPOSTS_OFF.equals(hideRepostsMode)
                    || hideQuoteTweets
                    || hideSocialProof;
        }

        private boolean sameAs(FilterConfig other) {
            // The rule store caches its snapshot, so identity tracks rule edits.
            return other != null
                    && filterPromotedItems == other.filterPromotedItems
                    && hideWhoToFollow == other.hideWhoToFollow
                    && ruleSnapshot == other.ruleSnapshot
                    && Objects.equals(aiSourcesToHide, other.aiSourcesToHide)
                    && hideDiscoverMore == other.hideDiscoverMore
                    && hideVideosForYou == other.hideVideosForYou
                    && Objects.equals(hiddenRecommendationModules, other.hiddenRecommendationModules)
                    && Objects.equals(hideRepostsMode, other.hideRepostsMode)
                    && hideQuoteTweets == other.hideQuoteTweets
                    && hideSocialProof == other.hideSocialProof
                    && Objects.equals(verifiedTypesToHide, other.verifiedTypesToHide)
                    && Objects.equals(whitelist, other.whitelist)
                    && allowFollowedVerified == other.allowFollowedVerified
                    && filterTimeline == other.filterTimeline
                    && filterThread == other.filterThread
                    && modelAccess == other.modelAccess;
        }
    }

    private static final class WeakIdentityKey extends WeakReference<Object> {
        private final int identityHash;

        private WeakIdentityKey(Object referent, ReferenceQueue<Object> queue) {
            super(referent, queue);
            this.identityHash = System.identityHashCode(referent);
        }

        private WeakIdentityKey(Object referent) {
            super(referent);
            this.identityHash = System.identityHashCode(referent);
        }

        @Override
        public int hashCode() {
            return identityHash;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof WeakIdentityKey other)) return false;
            if (identityHash != other.identityHash) return false;
            Object mine = get();
            return mine != null && mine == other.get();
        }
    }

    /**
     * Weakly identity-keyed results for top-level timeline items so discarded timeline object
     * graphs are never pinned in memory. Holds the lock for a whole pass so concurrent passes
     * replay store writes in list order, and bounds retained entries at {@link #MAX_ENTRIES}.
     */
    static final class ResultMemo {
        private static final int MAX_ENTRIES = 512;

        private final ReentrantLock lock = new ReentrantLock();
        private final ReferenceQueue<Object> staleKeys = new ReferenceQueue<>();
        private final Map<WeakIdentityKey, MemoEntry> entries = new HashMap<>();
        private final Set<Object> seenThisPass = Collections.newSetFromMap(new IdentityHashMap<>());
        private FilterConfig config;

        private void beginPass(FilterConfig passConfig) {
            lock.lock();
            expungeStaleEntries();
            if (!passConfig.sameAs(config)) entries.clear();
            config = passConfig;
            seenThisPass.clear();
        }

        private void endPass() {
            try {
                expungeStaleEntries();
                if (entries.size() > MAX_ENTRIES) {
                    Iterator<Map.Entry<WeakIdentityKey, MemoEntry>> it = entries.entrySet().iterator();
                    while (it.hasNext()) {
                        Object referent = it.next().getKey().get();
                        if (referent == null || !seenThisPass.contains(referent)) {
                            it.remove();
                        }
                    }
                    if (entries.size() > MAX_ENTRIES) {
                        Iterator<WeakIdentityKey> trimIt = entries.keySet().iterator();
                        while (entries.size() > MAX_ENTRIES && trimIt.hasNext()) {
                            trimIt.next();
                            trimIt.remove();
                        }
                    }
                }
                seenThisPass.clear();
            } finally {
                lock.unlock();
            }
        }

        private MemoEntry lookup(Object item) {
            seenThisPass.add(item);
            return entries.get(new WeakIdentityKey(item));
        }

        private void store(Object item, MemoEntry entry) {
            if (entries.size() >= MAX_ENTRIES) {
                expungeStaleEntries();
            }
            entries.put(new WeakIdentityKey(item, staleKeys), entry);
        }

        private void forget(Object item) {
            entries.remove(new WeakIdentityKey(item));
        }

        private void expungeStaleEntries() {
            WeakIdentityKey stale;
            while ((stale = (WeakIdentityKey) staleKeys.poll()) != null) {
                entries.remove(stale);
            }
        }

        int size() {
            lock.lock();
            try {
                expungeStaleEntries();
                return entries.size();
            } finally {
                lock.unlock();
            }
        }
    }

    private static FilterResult filterObject(Object original, FilterConfig config) {
        if (original == null) return FilterResult.keep(null);
        try {
            if (config.modelAccess.isModuleItem(original)) {
                return filterModuleItem(original, config);
            }
            return filterItem(
                    original,
                    config,
                    config.filterTimeline,
                    false,
                    false,
                    false
            );
        } catch (RuntimeException exception) {
            markUncacheable();
            logFailure("timeline item " + original.getClass().getSimpleName(), exception);
            return FilterResult.keep(original);
        }
    }

    private static FilterResult filterModuleItem(Object wrapper, FilterConfig config) {
        TimelineModelAccess modelAccess = config.modelAccess;
        Object originalItem = modelAccess.getModuleItem(wrapper);
        FilterResult result = filterItem(
                originalItem,
                config,
                config.filterTimeline,
                false,
                false,
                false
        );
        if (result.remove) return result;
        if (result.item == originalItem) return FilterResult.keep(wrapper);
        return FilterResult.replace(modelAccess.copyModuleItem(
                wrapper,
                result.item,
                modelAccess.isModuleItemDispensable(wrapper)
        ));
    }

    private static FilterResult filterItem(
            Object item,
            FilterConfig config,
            boolean filterVerified,
            boolean authorshipAlreadyRecorded,
            boolean insideNonConversationModule,
            boolean insideConversationModule
    ) {
        if (item == null) return FilterResult.keep(null);
        TimelineModelAccess modelAccess = config.modelAccess;

        if (config.filterPromotedItems) {
            try {
                if (isPromoted(item, modelAccess)) return FilterResult.remove();
            } catch (RuntimeException exception) {
                throw rethrowDiagnostic("promoted-item check", exception, "item", item);
            }
        }

        if (modelAccess.isPrompt(item) && !config.hiddenRecommendationModules.isEmpty()) {
            String promptEntryId = modelAccess.getPromptEntryId(item);
            if (isHiddenRecommendationEntryId(promptEntryId, config.hiddenRecommendationModules)) {
                return FilterResult.remove();
            }
        }

        if (modelAccess.isPost(item)) {
            // 1. Timeline post-type filters (reposts / quote tweets / social proof).
            if (shouldHideByPostType(item, config)) {
                return FilterResult.remove();
            }

            // 2. Keyword / username / display name / URL / hashtag / media / language / timeline-scoped
            // rules run BEFORE verified checks and FilteredRepliesStore writes, and inspect effective,
            // repost wrapper, and quoted posts.
            PostFilterRuleStore.Snapshot ruleSnapshot = config.ruleSnapshot;
            if (ruleSnapshot != null && ruleSnapshot.hasEnabledRules()) {
                try {
                    if (matchesPostFilterRules(item, insideConversationModule, ruleSnapshot, modelAccess)) {
                        return FilterResult.remove();
                    }
                } catch (RuntimeException exception) {
                    throw rethrowDiagnostic("post keyword check", exception, "post", item);
                }
            }

            // 3. AI-generated disclosure checks run BEFORE verified checks / FilteredRepliesStore,
            // inspecting effective, wrapper, and quoted posts.
            if (isAiGenerated(item, config.aiSourcesToHide, modelAccess)) {
                return FilterResult.remove();
            }

            // 4. Record authorship only when verified filtering actually needs parent-chain lookup.
            boolean hasVerifiedTypes = !config.verifiedTypesToHide.isEmpty();
            if (!authorshipAlreadyRecorded
                    && hasVerifiedTypes
                    && (filterVerified || (config.filterThread && !insideNonConversationModule))) {
                notePostAuthorship(item, modelAccess);
            }

            // 5. Verified account filtering (checking effective post AND repost wrapper).
            if (filterVerified && hasVerifiedTypes) {
                try {
                    if (isVerifiedAuthorToHide(
                            item,
                            config.verifiedTypesToHide,
                            config.whitelist,
                            config.allowFollowedVerified,
                            modelAccess
                    )) {
                        return FilterResult.removeVerified();
                    }
                } catch (RuntimeException exception) {
                    throw rethrowDiagnostic("verified-author check", exception, "post", item);
                }
            }
        }

        if (modelAccess.isModule(item)) {
            return filterModule(item, config);
        }
        return FilterResult.keep(item);
    }

    private static boolean shouldHideByPostType(Object post, FilterConfig config) {
        TimelineModelAccess modelAccess = config.modelAccess;
        if (!HIDE_REPOSTS_OFF.equals(config.hideRepostsMode) && modelAccess.isPostRepost(post)) {
            if (HIDE_REPOSTS_ALL.equals(config.hideRepostsMode)) {
                return true;
            }
            if (HIDE_REPOSTS_FOR_YOU.equals(config.hideRepostsMode) && isForYouPost(post, modelAccess)) {
                return true;
            }
        }
        if (config.hideQuoteTweets && modelAccess.isPostQuote(post)) {
            return true;
        }
        return config.hideSocialProof && modelAccess.isPostSocialProof(post);
    }

    private static boolean isForYouPost(Object post, TimelineModelAccess modelAccess) {
        String entryId = modelAccess.getPostEntryId(post);
        if (entryId != null && startsWithAny(
                entryId.toLowerCase(Locale.ROOT),
                "profile-", "conversationthread-", "conversation-", "list-"
        )) {
            return false;
        }
        Object eventInfo = modelAccess.getPostClientEventInfo(post);
        if (eventInfo == null) return false;
        String info = eventInfo.toString().toLowerCase(Locale.ROOT);
        if (containsAny(info, "following", "latest", "chronological", "profile", "search", "bookmark", "list")) {
            return false;
        }
        return containsAny(info, "for_you", "foryou", "suggest_", "home");
    }

    static PostFilterRule.TimelineScope resolveTimelineScope(
            Object post,
            boolean insideConversationModule,
            TimelineModelAccess modelAccess
    ) {
        String entryId = modelAccess.getPostEntryId(post);
        String lowerEntry = entryId == null ? "" : entryId.toLowerCase(Locale.ROOT);
        Object eventInfo = modelAccess.getPostClientEventInfo(post);
        String info = eventInfo == null ? "" : eventInfo.toString().toLowerCase(Locale.ROOT);

        if (startsWithAny(lowerEntry, "search-", "tweet-search-") || info.contains("search")) {
            return PostFilterRule.TimelineScope.SEARCH;
        }
        if (insideConversationModule
                || startsWithAny(lowerEntry, "conversationthread-", "conversation-")
                || containsAny(info, "tweet_detail", "tweetdetail", "conversation", "replies")) {
            return PostFilterRule.TimelineScope.REPLIES;
        }
        if (startsWithAny(lowerEntry, "profile-", "list-") || containsAny(info, "profile", "bookmark", "list")) {
            return null;
        }
        if (containsAny(info, "following", "latest", "chronological")) {
            return PostFilterRule.TimelineScope.FOLLOWING;
        }
        if (containsAny(info, "for_you", "foryou", "suggest_", "home")) {
            return PostFilterRule.TimelineScope.FOR_YOU;
        }
        if (modelAccess.getPostRepliedPostId(post) != null) {
            return PostFilterRule.TimelineScope.REPLIES;
        }
        return null;
    }

    private static boolean startsWithAny(String value, String... prefixes) {
        for (String prefix : prefixes) {
            if (value.startsWith(prefix)) return true;
        }
        return false;
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) return true;
        }
        return false;
    }

    private static boolean matchesPostFilterRules(
            Object post,
            boolean insideConversationModule,
            PostFilterRuleStore.Snapshot ruleSnapshot,
            TimelineModelAccess modelAccess
    ) {
        if (!ruleSnapshot.hasEnabledRules()) return false;
        boolean needContent = ruleSnapshot.hasContentRules();
        boolean needUsername = ruleSnapshot.hasUsernameRules();
        boolean needDisplayName = ruleSnapshot.hasDisplayNameRules();
        boolean needUrl = ruleSnapshot.hasUrlRules();
        boolean needHashtags = ruleSnapshot.hasHashtagRules();
        boolean needMedia = ruleSnapshot.hasMediaFilterRules();
        boolean needLanguage = ruleSnapshot.hasLanguageFilterRules();
        boolean needTimelineScope = ruleSnapshot.hasTimelineScopeRules();

        long nowMs = 0L;
        if (ruleSnapshot.hasExpiringRules()) {
            markUncacheable();
            nowMs = System.currentTimeMillis();
        }

        PostFilterRule.TimelineScope activeScope = needTimelineScope
                ? resolveTimelineScope(post, insideConversationModule, modelAccess)
                : null;

        String textForFilter = (needContent || needUrl || needHashtags || needMedia)
                ? modelAccess.getPostTextForFilter(post)
                : null;
        String authorScreenName = needUsername ? modelAccess.getPostAuthorScreenName(post) : null;
        String authorDisplayName = needDisplayName ? modelAccess.getPostAuthorName(post) : null;
        List<String> urls = (needUrl || needMedia) ? modelAccess.getPostUrls(post) : null;
        List<String> hashtags = needHashtags ? modelAccess.getPostHashtags(post) : null;
        String postLang = needLanguage ? modelAccess.postLang(post) : null;

        Object quoted = null;
        boolean quotedLoaded = false;
        int mediaFlags = PostFilterMatcher.MEDIA_NONE;
        if (needMedia) {
            Object effective = modelAccess.getEffectiveCanonicalPost(post);
            mediaFlags = effective != null
                    ? modelAccess.getCanonicalPostMediaFlags(effective, urls, textForFilter)
                    : PostFilterMatcher.computeMediaFlags(null, urls, textForFilter, false);
            quoted = modelAccess.getQuotedCanonicalPost(post);
            quotedLoaded = true;
            if (quoted != null) {
                List<String> quotedUrls = modelAccess.extractCanonicalPostUrls(quoted);
                String quotedText = modelAccess.getCanonicalPostText(quoted);
                mediaFlags |= modelAccess.getCanonicalPostMediaFlags(quoted, quotedUrls, quotedText);
            }
        }

        if (PostFilterMatcher.findMatchReason(
                textForFilter,
                authorScreenName,
                authorDisplayName,
                urls,
                hashtags,
                mediaFlags,
                postLang,
                activeScope,
                nowMs,
                ruleSnapshot
        ) != null) {
            return true;
        }

        // Also inspect the outer repost wrapper and quoted post so reposts/quotes cannot bypass.
        Object wrapper = modelAccess.getWrapperCanonicalPost(post);
        if (wrapper != null && matchesCanonicalPost(
                wrapper,
                needContent,
                needUsername,
                needDisplayName,
                needUrl,
                needHashtags,
                mediaFlags,
                postLang,
                activeScope,
                nowMs,
                ruleSnapshot,
                modelAccess
        )) {
            return true;
        }

        if (!quotedLoaded) {
            quoted = modelAccess.getQuotedCanonicalPost(post);
        }
        if (quoted == null) return false;

        String quotedLang = postLang;
        if (needLanguage) {
            String directQuotedLang = modelAccess.getCanonicalPostLang(quoted);
            if (directQuotedLang != null && !directQuotedLang.isEmpty()) {
                quotedLang = directQuotedLang;
            }
        }
        return matchesCanonicalPost(
                quoted,
                needContent,
                needUsername,
                needDisplayName,
                needUrl,
                needHashtags,
                mediaFlags,
                quotedLang,
                activeScope,
                nowMs,
                ruleSnapshot,
                modelAccess
        );
    }

    private static boolean matchesCanonicalPost(
            Object canonicalPost,
            boolean needContent,
            boolean needUsername,
            boolean needDisplayName,
            boolean needUrl,
            boolean needHashtags,
            int mediaFlags,
            String lang,
            PostFilterRule.TimelineScope activeScope,
            long nowMs,
            PostFilterRuleStore.Snapshot ruleSnapshot,
            TimelineModelAccess modelAccess
    ) {
        String text = (needContent || needUrl || needHashtags)
                ? modelAccess.getCanonicalPostText(canonicalPost)
                : null;
        String screenName = needUsername ? modelAccess.getCanonicalPostAuthorScreenName(canonicalPost) : null;
        String displayName = needDisplayName ? modelAccess.getCanonicalPostAuthorName(canonicalPost) : null;
        List<String> urls = needUrl ? modelAccess.extractCanonicalPostUrls(canonicalPost) : null;
        List<String> hashtags = needHashtags ? modelAccess.extractCanonicalPostHashtags(canonicalPost) : null;
        return PostFilterMatcher.findMatchReason(
                text,
                screenName,
                displayName,
                urls,
                hashtags,
                mediaFlags,
                lang,
                activeScope,
                nowMs,
                ruleSnapshot
        ) != null;
    }

    private static boolean isVerifiedAuthorToHide(
            Object post,
            Set<String> verifiedTypesToHide,
            Set<String> whitelist,
            boolean allowFollowedVerified,
            TimelineModelAccess modelAccess
    ) {
        if (verifiedTypesToHide == null || verifiedTypesToHide.isEmpty()) return false;

        Object verifiedType = modelAccess.getPostAuthorVerifiedType(post);
        if (verifiedType instanceof Enum<?> enumType && verifiedTypesToHide.contains(enumType.name())) {
            boolean exempt = isVerifiedAuthorExempt(
                    allowFollowedVerified && modelAccess.isPostAuthorFollowed(post),
                    whitelist,
                    () -> modelAccess.getPostAuthorId(post),
                    () -> modelAccess.getPostAuthorScreenName(post)
            );
            if (!exempt && !isOwnThreadReply(post, modelAccess)) {
                return true;
            }
        }

        // Also check repost wrapper author so verified reposters cannot bypass verified filtering.
        Object wrapper = modelAccess.getWrapperCanonicalPost(post);
        if (wrapper != null) {
            Object wrapperVerifiedType = modelAccess.getCanonicalPostAuthorVerifiedType(wrapper);
            if (wrapperVerifiedType instanceof Enum<?> enumType
                    && verifiedTypesToHide.contains(enumType.name())) {
                return !isVerifiedAuthorExempt(
                        allowFollowedVerified && modelAccess.isCanonicalPostAuthorFollowed(wrapper),
                        whitelist,
                        () -> modelAccess.getCanonicalPostAuthorId(wrapper),
                        () -> modelAccess.getCanonicalPostAuthorScreenName(wrapper)
                );
            }
        }

        return false;
    }

    private static boolean isVerifiedAuthorExempt(
            boolean followedAndAllowed,
            Set<String> whitelist,
            Supplier<String> authorIdSupplier,
            Supplier<String> screenNameSupplier
    ) {
        if (followedAndAllowed) return true;
        if (whitelist == null || whitelist.isEmpty()) return false;
        return VerifiedAccountWhitelistStore.matches(whitelist, authorIdSupplier.get(), screenNameSupplier.get());
    }

    /**
     * True when the post is its thread owner's own reply: walking replied-to links
     * reaches a head post by the same author. A missing parent link fails closed to
     * hidden; the reply still lands in Filtered Replies.
     */
    private static boolean isOwnThreadReply(Object post, TimelineModelAccess modelAccess) {
        String authorId = modelAccess.getPostAuthorId(post);
        if (authorId == null || authorId.isEmpty()) return false;
        String postId = NewXUtils.identifierToString(modelAccess.getPostId(post));
        String parentId = NewXUtils.identifierToString(modelAccess.getPostRepliedPostId(post));
        if (parentId == null || parentId.isEmpty() || parentId.equals(postId)) return false;

        // Reads authorship other items recorded; the answer can change as parents load.
        markUncacheable();
        FilteredRepliesStore store = FilteredRepliesStore.shared();
        String current = parentId;
        for (int hop = 0; hop < MAX_PARENT_HOPS; hop++) {
            String currentAuthor = store.authorIdFor(current);
            if (currentAuthor == null || currentAuthor.isEmpty()) return false;
            String grandparent = store.parentIdFor(current);
            if (grandparent == null || grandparent.isEmpty() || grandparent.equals(current)) {
                return authorId.equals(currentAuthor);
            }
            current = grandparent;
        }
        return false;
    }

    private static boolean isAiGenerated(
            Object post,
            Set<String> aiSourcesToHide,
            TimelineModelAccess modelAccess
    ) {
        if (aiSourcesToHide == null || aiSourcesToHide.isEmpty()) return false;
        for (int target = 0; target < 3; target++) {
            if (matchesAiDisclosure(post, readDisclosure(post, modelAccess, target), aiSourcesToHide, modelAccess)) {
                return true;
            }
        }
        return false;
    }

    private static Object readDisclosure(Object post, TimelineModelAccess modelAccess, int target) {
        try {
            switch (target) {
                case 0: return modelAccess.getContentDisclosure(post);
                case 1: return modelAccess.getWrapperContentDisclosure(post);
                case 2: return modelAccess.getQuotedContentDisclosure(post);
                default: return null;
            }
        } catch (RuntimeException exception) {
            throw rethrowDiagnostic("AI disclosure read", exception, "post", post);
        }
    }

    private static boolean matchesAiDisclosure(
            Object post,
            Object disclosure,
            Set<String> aiSourcesToHide,
            TimelineModelAccess modelAccess
    ) {
        if (disclosure == null) return false;
        try {
            if (!modelAccess.hasAiGeneratedDisclosure(disclosure)) return false;
            Object source = modelAccess.getAiDetectionSource(disclosure);
            if (source == null) return aiSourcesToHide.contains(AI_SOURCE_NOT_IDENTIFIED);
            if (!(source instanceof Enum<?> enumSource)) return false;
            return aiSourcesToHide.contains(enumSource.name());
        } catch (RuntimeException exception) {
            if (NewXLogger.isLoggingEnabled()) {
                logDiagnostic(
                        "AI disclosure classification",
                        exception,
                        "post=" + describeValue(post),
                        "disclosure=" + describeValue(disclosure)
                );
            }
            throw exception;
        }
    }

    private static Object getContentDisclosure(Object post) {
        return null;
    }

    private static Object getWrapperContentDisclosure(Object post) {
        return null;
    }

    private static Object getQuotedContentDisclosure(Object post) {
        return null;
    }

    private static boolean hasAiGeneratedDisclosure(Object disclosure) {
        return false;
    }

    private static Object getAiDetectionSource(Object disclosure) {
        return null;
    }

    private static FilterResult filterModule(Object module, FilterConfig config) {
        TimelineModelAccess modelAccess = config.modelAccess;
        boolean needEntryId = config.hideWhoToFollow
                || config.hideDiscoverMore
                || config.hideVideosForYou
                || !config.hiddenRecommendationModules.isEmpty()
                || ((config.filterTimeline || config.filterThread) && !config.verifiedTypesToHide.isEmpty())
                || (config.ruleSnapshot != null && config.ruleSnapshot.hasTimelineScopeRules());
        String entryId = needEntryId ? modelAccess.getModuleEntryId(module) : null;
        if (config.hideWhoToFollow && isWhoToFollowEntryId(entryId)) {
            return FilterResult.remove();
        }
        if (config.hideDiscoverMore && isDiscoverMoreEntryId(entryId)) {
            return FilterResult.remove();
        }
        if (config.hideVideosForYou && isVideosForYouEntryId(entryId)) {
            return FilterResult.remove();
        }
        if (isHiddenRecommendationEntryId(entryId, config.hiddenRecommendationModules)) {
            return FilterResult.remove();
        }

        String conversationRootId = needEntryId ? extractConversationRootPostId(entryId) : null;
        boolean filterVerified = conversationRootId != null ? config.filterThread : config.filterTimeline;

        List<?> originalChildren = modelAccess.getModuleChildren(module);
        if (originalChildren == null || originalChildren.isEmpty()) {
            return FilterResult.keep(module);
        }

        boolean authorshipPrepassComplete = false;
        if (conversationRootId != null && filterVerified && !config.verifiedTypesToHide.isEmpty()) {
            authorshipPrepassComplete = noteModuleAuthorship(originalChildren, modelAccess);
        }

        List<Object> filteredChildren = null;
        Set<Object> removedPostIds = null;
        boolean changed = false;
        for (int childIndex = 0; childIndex < originalChildren.size(); childIndex++) {
            Object originalChild = originalChildren.get(childIndex);
            if (originalChild == null) {
                if (filteredChildren != null) filteredChildren.add(null);
                continue;
            }

            Object originalItem = null;
            FilterResult result;
            try {
                originalItem = modelAccess.getModuleItem(originalChild);
                result = filterItem(
                        originalItem,
                        config,
                        filterVerified,
                        authorshipPrepassComplete,
                        conversationRootId == null,
                        conversationRootId != null
                );
            } catch (RuntimeException exception) {
                markUncacheable();
                logChildFailure("timeline module child", exception, module, childIndex, originalChild, originalItem, config);
                if (filteredChildren != null) filteredChildren.add(originalChild);
                continue;
            }

            if (conversationRootId != null
                    && filterVerified
                    && !config.verifiedTypesToHide.isEmpty()
                    && (!result.remove || result.verifiedAuthorFiltered)
                    && modelAccess.isPost(originalItem)) {
                associatePostWithConversation(conversationRootId, originalItem, modelAccess);
            }

            if (result.remove) {
                if (filteredChildren == null) {
                    filteredChildren = copyChildrenPrefix(originalChildren, childIndex);
                }
                changed = true;
                if (modelAccess.isPost(originalItem)) {
                    Object postId = modelAccess.getPostId(originalItem);
                    if (postId != null) {
                        if (removedPostIds == null) removedPostIds = new HashSet<>();
                        removedPostIds.add(postId);
                    }
                    if (result.verifiedAuthorFiltered && conversationRootId != null) {
                        recordFilteredReply(conversationRootId, originalItem, modelAccess);
                    }
                }
                continue;
            }
            if (result.item == originalItem) {
                if (filteredChildren != null) filteredChildren.add(originalChild);
                continue;
            }

            try {
                Object replacement = modelAccess.copyModuleItem(
                        originalChild,
                        result.item,
                        modelAccess.isModuleItemDispensable(originalChild)
                );
                if (filteredChildren == null) {
                    filteredChildren = copyChildrenPrefix(originalChildren, childIndex);
                }
                filteredChildren.add(replacement);
                changed = true;
            } catch (RuntimeException exception) {
                markUncacheable();
                logChildFailure("timeline module child reconstruction", exception, module, childIndex, originalChild, result.item, config);
                if (filteredChildren != null) filteredChildren.add(originalChild);
            }
        }

        if (!changed) return FilterResult.keep(module);
        if (filteredChildren == null || filteredChildren.isEmpty()) return FilterResult.remove();

        try {
            Object displayType = repairDisplayType(
                    modelAccess.getModuleDisplayType(module),
                    removedPostIds == null ? Collections.emptySet() : removedPostIds,
                    modelAccess
            );
            return FilterResult.replace(modelAccess.copyModule(module, filteredChildren, displayType));
        } catch (RuntimeException exception) {
            markUncacheable();
            logFailure("timeline module reconstruction", exception);
            return FilterResult.keep(module);
        }
    }

    /**
     * Records authorship for every child before any filter decision, so the
     * own-thread-reply walk sees siblings regardless of child order. Returns
     * false after any child read or recording failure so the filter pass retries.
     */
    private static boolean noteModuleAuthorship(List<?> children, TimelineModelAccess modelAccess) {
        boolean complete = true;
        for (Object child : children) {
            try {
                if (child == null) continue;
                Object item = modelAccess.getModuleItem(child);
                if (modelAccess.isPost(item) && !notePostAuthorship(item, modelAccess)) {
                    complete = false;
                }
            } catch (RuntimeException exception) {
                markUncacheable();
                logFailure("recording conversation authorship", exception);
                complete = false;
            }
        }
        return complete;
    }

    private static boolean notePostAuthorship(Object post, TimelineModelAccess modelAccess) {
        if (post == null) return false;
        try {
            String postId = NewXUtils.identifierToString(modelAccess.getPostId(post));
            if (postId == null || postId.isEmpty()) return false;
            String authorId = modelAccess.getPostAuthorId(post);
            String parentId = NewXUtils.identifierToString(modelAccess.getPostRepliedPostId(post));
            applyStoreEffect(() -> FilteredRepliesStore.shared().notePostAuthorship(postId, authorId, parentId));
            return true;
        } catch (RuntimeException exception) {
            markUncacheable();
            logFailure("recording post authorship", exception);
            return false;
        }
    }

    private static void associatePostWithConversation(
            String conversationRootId,
            Object post,
            TimelineModelAccess modelAccess
    ) {
        if (conversationRootId == null || post == null) return;
        try {
            String postId = NewXUtils.identifierToString(modelAccess.getPostId(post));
            if (postId != null && !postId.isEmpty()) {
                applyStoreEffect(() -> FilteredRepliesStore.shared()
                        .associatePostWithRoot(conversationRootId, postId));
                String parentPostId = NewXUtils.identifierToString(
                        modelAccess.getPostRepliedPostId(post)
                );
                if (parentPostId != null && !parentPostId.isEmpty()) {
                    applyStoreEffect(() -> FilteredRepliesStore.shared()
                            .associatePostWithParent(postId, parentPostId));
                }
            }
        } catch (RuntimeException exception) {
            markUncacheable();
            logFailure("associating post with conversation", exception);
        }
    }

    private static List<Object> copyChildrenPrefix(List<?> children, int endExclusive) {
        List<Object> prefix = new ArrayList<>(children.size());
        prefix.addAll(children.subList(0, endExclusive));
        return prefix;
    }

    private static Object repairDisplayType(
            Object displayType,
            Set<Object> removedPostIds,
            TimelineModelAccess modelAccess
    ) {
        if (removedPostIds.isEmpty() || !modelAccess.isVerticalConversation(displayType)) return displayType;

        List<?> originalIds = modelAccess.getVerticalConversationPostIds(displayType);
        if (originalIds == null || originalIds.isEmpty()) return displayType;

        List<Object> filteredIds = new ArrayList<>(originalIds.size());
        for (Object id : originalIds) {
            if (!removedPostIds.contains(id)) filteredIds.add(id);
        }
        if (filteredIds.size() == originalIds.size()) return displayType;
        return modelAccess.copyVerticalConversation(displayType, filteredIds);
    }

    static String extractConversationRootPostId(String entryId) {
        if (entryId == null) return null;
        String prefix = null;
        if (entryId.startsWith("conversationthread-")) {
            prefix = "conversationthread-";
        } else if (entryId.startsWith("conversation-")) {
            prefix = "conversation-";
        } else if (entryId.startsWith("home-conversation-")) {
            prefix = "home-conversation-";
        } else if (entryId.startsWith("profile-conversation-")) {
            prefix = "profile-conversation-";
        }
        if (prefix == null) return null;

        String rest = entryId.substring(prefix.length());
        int dash = rest.indexOf('-');
        String rootId = dash >= 0 ? rest.substring(0, dash) : rest;
        return rootId.trim().isEmpty() ? null : rootId.trim();
    }

    private static void recordFilteredReply(
            String conversationRootId,
            Object post,
            TimelineModelAccess modelAccess
    ) {
        try {
            String replyId = NewXUtils.identifierToString(modelAccess.getPostId(post));
            String screenName = modelAccess.getPostAuthorScreenName(post);
            String authorId = modelAccess.getPostAuthorId(post);
            Object verifiedTypeObj = modelAccess.getPostAuthorVerifiedType(post);
            String verifiedType = verifiedTypeObj != null ? verifiedTypeObj.toString() : "";
            String text = modelAccess.getPostText(post);
            applyStoreEffect(() -> FilteredRepliesStore.shared().record(
                    conversationRootId,
                    new FilteredRepliesStore.FilteredReply(
                            replyId != null ? replyId : "",
                            screenName != null ? screenName : "",
                            authorId != null ? authorId : "",
                            verifiedType,
                            text != null ? text : "",
                            System.currentTimeMillis()
                    )
            ));
        } catch (RuntimeException exception) {
            markUncacheable();
            logFailure("recording filtered reply", exception);
        }
    }

    private static boolean isWhoToFollowEntryId(String entryId) {
        return entryId != null && entryId.startsWith("who-to-follow");
    }

    private static boolean isDiscoverMoreEntryId(String entryId) {
        return entryId != null
                && (DISCOVER_MORE_ENTRY_ID.equals(entryId)
                || entryId.startsWith(DISCOVER_MORE_ENTRY_ID + "-"));
    }

    private static boolean isVideosForYouEntryId(String entryId) {
        return entryId != null && entryId.startsWith(VIDEOS_FOR_YOU_ENTRY_ID_PREFIX);
    }

    static boolean isHiddenRecommendationEntryId(String entryId, Set<String> hiddenModules) {
        if (entryId == null || entryId.isEmpty() || hiddenModules == null || hiddenModules.isEmpty()) {
            return false;
        }
        String lower = entryId.toLowerCase(Locale.ROOT);
        if (hiddenModules.contains(REC_MODULE_STORIES) && lower.startsWith("stories")) {
            return true;
        }
        if (hiddenModules.contains(REC_MODULE_COMMUNITY_TO_JOIN) && lower.startsWith("community-to-join")) {
            return true;
        }
        if (hiddenModules.contains(REC_MODULE_WHO_TO_SUBSCRIBE) && lower.startsWith("who-to-subscribe")) {
            return true;
        }
        if (hiddenModules.contains(REC_MODULE_BOOKMARKED) && lower.startsWith("bookmarked")) {
            return true;
        }
        if (hiddenModules.contains(REC_MODULE_PINNED_TWEETS) && lower.startsWith("pinned-tweets")) {
            return true;
        }
        if (hiddenModules.contains(REC_MODULE_MESSAGE_PROMPT) && lower.startsWith("messageprompt-")) {
            return true;
        }
        return hiddenModules.contains(REC_MODULE_TOP_PEOPLE_SEARCH)
                && lower.startsWith("toptabsrpusermodule");
    }

    private static boolean isPromoted(Object item, TimelineModelAccess modelAccess) {
        if (modelAccess.isRtbImageAd(item)) return true;
        String entryId = null;
        Object eventInfo = null;
        if (modelAccess.isPost(item)) {
            entryId = modelAccess.getPostEntryId(item);
            eventInfo = modelAccess.getPostClientEventInfo(item);
            if (modelAccess.getPostPromotedMetadata(item) != null) return true;
        } else if (modelAccess.isModule(item)) {
            entryId = modelAccess.getModuleEntryId(item);
            eventInfo = modelAccess.getModuleClientEventInfo(item);
        } else if (modelAccess.isTrend(item)) {
            entryId = modelAccess.getTrendEntryId(item);
            eventInfo = modelAccess.getTrendClientEventInfo(item);
            if (modelAccess.getTrendPromotedMetadata(item) != null) return true;
            String desc = modelAccess.getTrendPromotedDescription(item);
            if (desc != null && !desc.trim().isEmpty()) return true;
        } else if (modelAccess.isEventSummary(item)) {
            entryId = modelAccess.getEventSummaryEntryId(item);
            eventInfo = modelAccess.getEventSummaryClientEventInfo(item);
            if (modelAccess.getEventSummaryPromotedMetadata(item) != null) return true;
        } else if (modelAccess.isUser(item)) {
            entryId = modelAccess.getUserEntryId(item);
            eventInfo = modelAccess.getUserClientEventInfo(item);
            if (modelAccess.getUserPromotedMetadata(item) != null) return true;
        } else if (modelAccess.isPrompt(item)) {
            entryId = modelAccess.getPromptEntryId(item);
            eventInfo = modelAccess.getPromptClientEventInfo(item);
        }
        if (isPromotedEntryId(entryId)) return true;

        return eventInfo != null && modelAccess.isPromotedClientEventInfo(eventInfo);
    }

    static boolean isPromotedEntryId(String entryId) {
        if (entryId == null || entryId.isEmpty()) return false;
        String lower = entryId.toLowerCase(Locale.ROOT);
        if (hasTokenPrefix(lower, "promoted")) return true;
        if (hasTokenPrefix(lower, "superhero")) return true;
        if (hasBoundaryToken(lower, "rtb")) return true;
        return hasBoundaryToken(lower, "ad");
    }

    private static boolean hasTokenPrefix(String lower, String token) {
        int idx = lower.indexOf(token);
        while (idx >= 0) {
            if (idx == 0 || isTokenDelimiter(lower.charAt(idx - 1))) return true;
            idx = lower.indexOf(token, idx + 1);
        }
        return false;
    }

    private static boolean hasBoundaryToken(String lower, String token) {
        int tokenLen = token.length();
        int idx = lower.indexOf(token);
        while (idx >= 0) {
            boolean leftOk = idx == 0 || isTokenDelimiter(lower.charAt(idx - 1));
            int end = idx + tokenLen;
            boolean rightOk = end == lower.length() || isTokenDelimiter(lower.charAt(end));
            if (leftOk && rightOk) return true;
            idx = lower.indexOf(token, idx + 1);
        }
        return false;
    }

    private static boolean isTokenDelimiter(char ch) {
        return ch == '-' || ch == '_' || ch == ':' || ch == '/' || ch == '.';
    }

    private static boolean isTimelineTrend(Object value) {
        return false;
    }

    private static String getTrendEntryId(Object trend) {
        return null;
    }

    private static Object getTrendClientEventInfo(Object trend) {
        return null;
    }

    private static Object getTrendPromotedMetadata(Object trend) {
        return null;
    }

    private static String getTrendPromotedDescription(Object trend) {
        return null;
    }

    private static boolean isTimelineEventSummary(Object value) {
        return false;
    }

    private static String getEventSummaryEntryId(Object eventSummary) {
        return null;
    }

    private static Object getEventSummaryClientEventInfo(Object eventSummary) {
        return null;
    }

    private static Object getEventSummaryPromotedMetadata(Object eventSummary) {
        return null;
    }

    private static boolean isTimelineUser(Object value) {
        return false;
    }

    private static String getUserEntryId(Object user) {
        return null;
    }

    private static Object getUserClientEventInfo(Object user) {
        return null;
    }

    private static Object getUserPromotedMetadata(Object user) {
        return null;
    }

    private static boolean isTimelinePrompt(Object value) {
        return false;
    }

    private static String getPromptEntryId(Object prompt) {
        return null;
    }

    private static Object getPromptClientEventInfo(Object prompt) {
        return null;
    }

    private static boolean isTimelineModuleItem(Object value) {
        return false;
    }

    private static boolean isTimelinePost(Object value) {
        return false;
    }

    private static boolean isTimelineModule(Object value) {
        return false;
    }

    private static boolean isTimelineRtbImageAd(Object value) {
        return false;
    }

    private static Object getModuleItem(Object wrapper) {
        return null;
    }

    private static boolean isModuleItemDispensable(Object wrapper) {
        return false;
    }

    private static Object copyModuleItem(Object ignoredWrapper, Object item, boolean dispensable) {
        return ignoredWrapper;
    }

    private static List<?> getModuleInnerContent(Object module) {
        return null;
    }

    private static Object getModuleHeader(Object module) {
        return null;
    }

    private static Object getModuleFooter(Object module) {
        return null;
    }

    private static Object getModuleDisplayType(Object module) {
        return null;
    }

    private static long getModuleSortIndex(Object module) {
        return 0L;
    }

    private static String getModuleEntryId(Object module) {
        return null;
    }

    private static Object getModuleClientEventInfo(Object module) {
        return null;
    }

    private static String getPostEntryId(Object post) {
        return null;
    }

    private static Object getPostClientEventInfo(Object post) {
        return null;
    }

    private static Object getPostPromotedMetadata(Object post) {
        return null;
    }

    private static boolean isPromotedClientEventInfo(Object eventInfo) {
        return false;
    }

    private static boolean hasPromotedClientEventInfoComponent(String component) {
        // Runs in production via the patch-time bridge; avoid the lowered-copy alloc.
        // Non-ASCII input keeps the exact toLowerCase semantics.
        if (component == null) return false;
        return NewXUtils.isAscii(component)
                ? NewXUtils.containsIgnoreCaseAscii(component, "promoted")
                : component.toLowerCase(Locale.ROOT).contains("promoted");
    }

    private static Object getPostId(Object post) {
        return null;
    }

    private static Object getPostRepliedPostId(Object post) {
        return null;
    }

    private static boolean isVerticalConversation(Object displayType) {
        return false;
    }

    private static List<?> getVerticalConversationPostIds(Object displayType) {
        return null;
    }

    private static Object copyVerticalConversation(Object ignoredDisplayType, List<?> postIds) {
        return ignoredDisplayType;
    }

    private static String getPostText(Object post) {
        return null;
    }

    private static List<?> getPostMentions(Object post) {
        return null;
    }

    private static int getMentionStartIdx(Object mention) {
        return 0;
    }

    private static int getMentionEndIdx(Object mention) {
        return 0;
    }

    private static String getMentionScreenName(Object mention) {
        return null;
    }

    private static String getPostAuthorScreenName(Object post) {
        return null;
    }

    private static Object getPostAuthorVerifiedType(Object post) {
        return null;
    }

    private static String getPostAuthorId(Object post) {
        return null;
    }

    private static Object getEffectiveCanonicalPost(Object post) {
        return null;
    }

    private static Object getWrapperCanonicalPost(Object post) {
        return null;
    }

    private static Object getQuotedCanonicalPost(Object post) {
        return null;
    }

    private static Object getNestedQuotedCanonicalPost(Object post) {
        return null;
    }

    private static String getCanonicalPostText(Object canonicalPost) {
        return null;
    }

    private static String getCanonicalPostAuthorScreenName(Object canonicalPost) {
        return null;
    }

    private static String getCanonicalPostAuthorName(Object canonicalPost) {
        return null;
    }

    private static Object getCanonicalPostAuthorVerifiedType(Object canonicalPost) {
        return null;
    }

    private static String getCanonicalPostAuthorId(Object canonicalPost) {
        return null;
    }

    private static boolean isCanonicalPostAuthorFollowed(Object canonicalPost) {
        return false;
    }

    private static List<?> getCanonicalPostUrls(Object canonicalPost) {
        return null;
    }

    private static String getUrlEntityExpandedUrl(Object urlEntity) {
        return null;
    }

    private static String getUrlEntityDisplayUrl(Object urlEntity) {
        return null;
    }

    private static Iterable<?> getCanonicalPostMedia(Object canonicalPost) {
        return null;
    }

    private static int getMediaItemKind(Object mediaItem) {
        return 0;
    }

    private static boolean hasCanonicalPostLegacyCard(Object canonicalPost) {
        return false;
    }

    private static String getCanonicalPostLang(Object canonicalPost) {
        return parseLangFromToString(canonicalPost);
    }

    private static String parseLangFromToString(Object canonicalPost) {
        if (canonicalPost == null) return null;
        String repr = canonicalPost.toString();
        if (repr == null || !repr.contains(", lang=")) return null;
        String value = ToStringParser.fieldValue(repr, "lang");
        return PostFilterRule.isValidLanguageCode(value) ? value : null;
    }

    private static List<?> getCanonicalPostHashtags(Object canonicalPost) {
        return null;
    }

    private static String getHashtagEntityText(Object hashtagEntity) {
        return null;
    }

    private static boolean isPostRepost(Object post) {
        return false;
    }

    private static boolean isPostQuote(Object post) {
        return false;
    }

    private static boolean isPostSocialProof(Object post) {
        return false;
    }

    private static Object copyModule(
            Object ignoredModule,
            List<?> children,
            Object header,
            Object footer,
            Object displayType,
            long sortIndex,
            String entryId,
            Object clientEventInfo
    ) {
        return null;
    }

    /**
     * The timeline adapter replaces this body with NewX's immutable-list converter at patch time.
     * Keep a Java-list fallback so host-side filtering tests can run without a patched APK.
     */
    private static Object immutableList(List<Object> filtered) {
        return Collections.unmodifiableList(filtered);
    }

    private static RuntimeException rethrowDiagnostic(String operation, RuntimeException exception, String key, Object value) {
        if (NewXLogger.isLoggingEnabled()) {
            logDiagnostic(operation, exception, key + "=" + describeValue(value));
        }
        return exception;
    }

    private static void logChildFailure(
            String operation,
            RuntimeException exception,
            Object module,
            int childIndex,
            Object child,
            Object item,
            FilterConfig config
    ) {
        if (NewXLogger.isLoggingEnabled()) {
            logFailure(
                    operation,
                    exception,
                    childContext(
                            module, childIndex, child, item,
                            config.filterPromotedItems, config.hideWhoToFollow,
                            config.ruleSnapshot, config.aiSourcesToHide
                    )
            );
        }
    }

    private static String childContext(
            Object module,
            int childIndex,
            Object child,
            Object item,
            boolean filterPromotedItems,
            boolean hideWhoToFollow,
            PostFilterRuleStore.Snapshot ruleSnapshot,
            Set<String> aiSourcesToHide
    ) {
        return "module=" + describeValue(module)
                + ", childIndex=" + childIndex
                + ", child=" + describeValue(child)
                + ", item=" + describeValue(item)
                + ", filters={promoted=" + filterPromotedItems
                + ", whoToFollow=" + hideWhoToFollow
                + ", keywordRules=" + hasEnabledRules(ruleSnapshot)
                + ", aiSources=" + aiSourcesToHide + "}";
    }

    private static boolean hasEnabledRules(PostFilterRuleStore.Snapshot snapshot) {
        return snapshot != null && snapshot.hasEnabledRules();
    }

    private static String describeValue(Object value) {
        if (value == null) return "null";
        String description;
        try {
            description = value.toString();
        } catch (RuntimeException exception) {
            description = "<toString failed: " + exception.getClass().getSimpleName() + ">";
        }
        if (description.length() > 400) description = description.substring(0, 400) + "…";
        return value.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(value))
                + "=" + description;
    }

    private static void logFailure(String operation, Exception exception, String... context) {
        String details = context.length == 0 ? "" : " [" + String.join(", ", context) + "]";
        // Keep the toast as a visible repro signal while detailed context remains in the log.
        NewXLogger.printException(() -> DEBUG_LOG_PREFIX + "Failed NewX " + operation + details, exception);
    }

    private static void logDiagnostic(String operation, Exception exception, String... context) {
        String details = context.length == 0 ? "" : " [" + String.join(", ", context) + "]";
        NewXLogger.printInfo(() -> DEBUG_LOG_PREFIX + "Failed NewX " + operation + details, exception);
    }

    private static final class FilterResult {
        private final Object item;
        private final boolean remove;
        private final boolean verifiedAuthorFiltered;

        private FilterResult(Object item, boolean remove, boolean verifiedAuthorFiltered) {
            this.item = item;
            this.remove = remove;
            this.verifiedAuthorFiltered = verifiedAuthorFiltered;
        }

        private static FilterResult keep(Object item) {
            return new FilterResult(item, false, false);
        }

        private static FilterResult replace(Object item) {
            return new FilterResult(item, false, false);
        }

        private static FilterResult remove() {
            return new FilterResult(null, true, false);
        }

        private static FilterResult removeVerified() {
            return new FilterResult(null, true, true);
        }
    }
}
