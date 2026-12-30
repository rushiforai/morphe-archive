package app.morphe.extension.newx.timeline;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.newx.postfilter.PostFilterMatcher;

abstract class TimelineModelAccess {
    boolean isModuleItem(Object value) {
        return false;
    }

    boolean isPost(Object value) {
        return false;
    }

    boolean isModule(Object value) {
        return false;
    }

    boolean isRtbImageAd(Object value) {
        return false;
    }

    Object getModuleItem(Object wrapper) {
        return null;
    }

    boolean isModuleItemDispensable(Object wrapper) {
        return false;
    }

    Object copyModuleItem(Object wrapper, Object item, boolean dispensable) {
        return wrapper;
    }

    List<?> getModuleChildren(Object module) {
        return null;
    }

    Object getModuleDisplayType(Object module) {
        return null;
    }

    Object copyModule(Object module, List<?> children, Object displayType) {
        return module;
    }

    Object getPostId(Object post) {
        return null;
    }

    Object getPostRepliedPostId(Object post) {
        return null;
    }

    boolean isVerticalConversation(Object displayType) {
        return false;
    }

    List<?> getVerticalConversationPostIds(Object displayType) {
        return null;
    }

    Object copyVerticalConversation(Object displayType, List<?> postIds) {
        return displayType;
    }

    String getModuleEntryId(Object module) {
        return null;
    }

    Object getModuleClientEventInfo(Object module) {
        return null;
    }

    String getPostEntryId(Object post) {
        return null;
    }

    Object getPostClientEventInfo(Object post) {
        return null;
    }

    Object getPostPromotedMetadata(Object post) {
        return null;
    }

    boolean isTrend(Object value) {
        return false;
    }

    String getTrendEntryId(Object trend) {
        return null;
    }

    Object getTrendClientEventInfo(Object trend) {
        return null;
    }

    Object getTrendPromotedMetadata(Object trend) {
        return null;
    }

    String getTrendPromotedDescription(Object trend) {
        return null;
    }

    boolean isEventSummary(Object value) {
        return false;
    }

    String getEventSummaryEntryId(Object eventSummary) {
        return null;
    }

    Object getEventSummaryClientEventInfo(Object eventSummary) {
        return null;
    }

    Object getEventSummaryPromotedMetadata(Object eventSummary) {
        return null;
    }

    boolean isUser(Object value) {
        return false;
    }

    String getUserEntryId(Object user) {
        return null;
    }

    Object getUserClientEventInfo(Object user) {
        return null;
    }

    Object getUserPromotedMetadata(Object user) {
        return null;
    }

    boolean isPrompt(Object value) {
        return false;
    }

    String getPromptEntryId(Object prompt) {
        return null;
    }

    Object getPromptClientEventInfo(Object prompt) {
        return null;
    }

    boolean isPromotedClientEventInfo(Object eventInfo) {
        return eventInfo != null
                && eventInfo.toString().toLowerCase(Locale.ROOT).contains("promoted");
    }

    String getPostText(Object post) {
        return null;
    }

    List<?> getPostMentions(Object post) {
        return null;
    }

    int getMentionStartIdx(Object mention) {
        return 0;
    }

    int getMentionEndIdx(Object mention) {
        return 0;
    }

    String getMentionScreenName(Object mention) {
        return null;
    }

    String getPostAuthorScreenName(Object post) {
        return null;
    }

    Object getPostAuthorVerifiedType(Object post) {
        return null;
    }

    String getPostAuthorId(Object post) {
        return null;
    }

    String getPostAuthorName(Object post) {
        Object canonical = getEffectiveCanonicalPost(post);
        return canonical != null ? getCanonicalPostAuthorName(canonical) : null;
    }

    boolean isPostAuthorFollowed(Object post) {
        Object canonical = getEffectiveCanonicalPost(post);
        return canonical != null && isCanonicalPostAuthorFollowed(canonical);
    }

    List<String> getPostUrls(Object post) {
        Object canonical = getEffectiveCanonicalPost(post);
        return canonical != null ? extractCanonicalPostUrls(canonical) : null;
    }

    List<String> getPostHashtags(Object post) {
        Object canonical = getEffectiveCanonicalPost(post);
        return canonical != null ? extractCanonicalPostHashtags(canonical) : null;
    }

    String postLang(Object post) {
        Object canonical = getEffectiveCanonicalPost(post);
        return canonical != null ? getCanonicalPostLang(canonical) : null;
    }

    Object getEffectiveCanonicalPost(Object post) {
        return null;
    }

    Object getWrapperCanonicalPost(Object post) {
        return null;
    }

    Object getQuotedCanonicalPost(Object post) {
        return null;
    }

    Object getNestedQuotedCanonicalPost(Object post) {
        return null;
    }

    String getCanonicalPostText(Object canonicalPost) {
        return null;
    }

    String getCanonicalPostAuthorScreenName(Object canonicalPost) {
        return null;
    }

    String getCanonicalPostAuthorName(Object canonicalPost) {
        return null;
    }

    Object getCanonicalPostAuthorVerifiedType(Object canonicalPost) {
        return null;
    }

    String getCanonicalPostAuthorId(Object canonicalPost) {
        return null;
    }

    boolean isCanonicalPostAuthorFollowed(Object canonicalPost) {
        return false;
    }

    List<?> getCanonicalPostUrls(Object canonicalPost) {
        return null;
    }

    String getUrlEntityExpandedUrl(Object urlEntity) {
        return null;
    }

    String getUrlEntityDisplayUrl(Object urlEntity) {
        return null;
    }

    Iterable<?> getCanonicalPostMedia(Object canonicalPost) {
        return null;
    }

    int getMediaItemKind(Object mediaItem) {
        return 0;
    }

    boolean hasCanonicalPostLegacyCard(Object canonicalPost) {
        return false;
    }

    String getCanonicalPostLang(Object canonicalPost) {
        return null;
    }

    List<?> getCanonicalPostHashtags(Object canonicalPost) {
        return null;
    }

    String getHashtagEntityText(Object hashtagEntity) {
        return null;
    }

    List<String> extractCanonicalPostHashtags(Object canonicalPost) {
        List<?> entities = getCanonicalPostHashtags(canonicalPost);
        if (entities == null || entities.isEmpty()) return null;
        List<String> tags = new ArrayList<>(entities.size());
        for (Object entity : entities) {
            if (entity == null) continue;
            if (entity instanceof String s) {
                if (!s.isEmpty()) tags.add(s);
                continue;
            }
            String text = getHashtagEntityText(entity);
            if (text != null && !text.isEmpty()) tags.add(text);
        }
        return tags.isEmpty() ? null : tags;
    }

    int getCanonicalPostMediaFlags(
            Object canonicalPost,
            List<String> urls,
            String postText
    ) {
        if (canonicalPost == null) return PostFilterMatcher.MEDIA_NONE;
        int flags = PostFilterMatcher.MEDIA_NONE;
        Iterable<?> media = getCanonicalPostMedia(canonicalPost);
        if (media != null) {
            for (Object item : media) {
                if (item == null) continue;
                int kind = getMediaItemKind(item);
                if (kind == 1) {
                    flags |= PostFilterMatcher.MEDIA_IMAGE;
                } else if (kind == 2) {
                    flags |= PostFilterMatcher.MEDIA_VIDEO;
                } else if (kind == 3) {
                    flags |= PostFilterMatcher.MEDIA_GIF;
                } else {
                    flags |= PostFilterMatcher.classifyMediaItem(item);
                }
            }
        }
        boolean hasVisualMedia = (flags & PostFilterMatcher.MEDIA_ANY_ATTACHMENT) != 0;
        if (hasCanonicalPostLegacyCard(canonicalPost)
                || (urls != null && !urls.isEmpty())
                || PostFilterMatcher.hasExternalInlineUrl(postText, hasVisualMedia)) {
            flags |= PostFilterMatcher.MEDIA_LINK_OR_CARD;
        }
        return flags;
    }

    List<String> extractCanonicalPostUrls(Object canonicalPost) {
        List<?> entities = getCanonicalPostUrls(canonicalPost);
        if (entities == null || entities.isEmpty()) return null;
        List<String> urls = new ArrayList<>(entities.size() * 2);
        for (Object entity : entities) {
            if (entity == null) continue;
            if (entity instanceof String s) {
                if (!s.isEmpty()) urls.add(s);
                continue;
            }
            String expanded = getUrlEntityExpandedUrl(entity);
            if (expanded != null && !expanded.isEmpty()) urls.add(expanded);
            String display = getUrlEntityDisplayUrl(entity);
            if (display != null && !display.isEmpty()) urls.add(display);
        }
        return urls.isEmpty() ? null : urls;
    }

    boolean isPostRepost(Object post) {
        return false;
    }

    boolean isPostQuote(Object post) {
        return false;
    }

    boolean isPostSocialProof(Object post) {
        return false;
    }

    String getPostTextForFilter(Object post) {
        String text = getPostText(post);
        if (text == null || text.isEmpty()) return text;

        // Only strip leading reply-prefix @mentions when the post is actually a reply.
        if (getPostRepliedPostId(post) == null) return text;

        List<?> mentions = getPostMentions(post);
        if (mentions == null || mentions.isEmpty()) return text;

        List<Object> sortedMentions = new ArrayList<>(mentions.size());
        for (Object mention : mentions) {
            if (mention != null) sortedMentions.add(mention);
        }
        if (sortedMentions.isEmpty()) return text;
        sortedMentions.sort(Comparator.comparingInt(this::getMentionStartIdx)
                .thenComparingInt(this::getMentionEndIdx));

        int cursor = 0;
        for (Object mention : sortedMentions) {
            int start = getMentionStartIdx(mention);
            int end = getMentionEndIdx(mention);
            if (start < cursor || end <= start || end > text.length()) break;
            if (start > cursor && !isWhitespaceRegion(text, cursor, start)) break;
            cursor = end;
        }
        if (cursor <= 0) return text;

        int bodyStart = cursor;
        while (bodyStart < text.length() && Character.isWhitespace(text.charAt(bodyStart))) {
            bodyStart++;
        }
        if (bodyStart >= text.length()) return "";
        return text.substring(bodyStart);
    }

    private static boolean isWhitespaceRegion(String text, int from, int to) {
        for (int index = from; index < to; index++) {
            if (!Character.isWhitespace(text.charAt(index))) return false;
        }
        return true;
    }

    Object getContentDisclosure(Object post) {
        return null;
    }

    Object getWrapperContentDisclosure(Object post) {
        return null;
    }

    Object getQuotedContentDisclosure(Object post) {
        return null;
    }

    boolean hasAiGeneratedDisclosure(Object disclosure) {
        return false;
    }

    Object getAiDetectionSource(Object disclosure) {
        return null;
    }
}
