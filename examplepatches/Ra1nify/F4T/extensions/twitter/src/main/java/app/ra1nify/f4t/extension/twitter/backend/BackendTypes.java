package app.ra1nify.f4t.extension.twitter.backend;

import app.ra1nify.f4t.extension.twitter.UserModel;

import java.util.Collections;
import java.util.List;

/**
 * Pure, host-agnostic DTOs and callback contracts shared between the Harpy UI shell
 * and any backend implementation (Stock X wrapper, mock, or future API backend).
 */
public final class BackendTypes {

    private BackendTypes() {
    }

    public interface Callback<T> {
        void onSuccess(T result);

        void onError(Error error);
    }

    public interface UploadProgressListener {
        void onProgress(int percent);
    }

    public enum ErrorKind {
        NETWORK,
        AUTH,
        SUSPENDED,
        RATE_LIMIT,
        NOT_FOUND,
        UNSUPPORTED,
        SERVER,
        UNKNOWN
    }

    public static final class Error {
        public final ErrorKind kind;
        public final int httpCode;
        public final int apiCode;
        public final String message;

        public Error(ErrorKind kind, int httpCode, int apiCode, String message) {
            this.kind = kind != null ? kind : ErrorKind.UNKNOWN;
            this.httpCode = httpCode;
            this.apiCode = apiCode;
            this.message = message != null ? message : "";
        }

        public static Error of(ErrorKind kind, String message) {
            return new Error(kind, 0, 0, message);
        }

        @Override
        public String toString() {
            return kind + "(http=" + httpCode + ", api=" + apiCode + "): " + message;
        }
    }

    public static final class PageResult<T> {
        public final List<T> items;
        public final String bottomCursor;
        public final String topCursor;

        public PageResult(List<T> items, String bottomCursor, String topCursor) {
            this.items = items != null ? items : Collections.<T>emptyList();
            this.bottomCursor = bottomCursor != null ? bottomCursor : "";
            this.topCursor = topCursor != null ? topCursor : "";
        }

        public boolean hasMore() {
            return bottomCursor != null && !bottomCursor.isEmpty();
        }
    }

    public static final class AccountSettings {
        public String screenName = "";
        public String language = "";
        public boolean isProtected;
        public boolean displaySensitiveMedia;
        public boolean discoverableByEmail;
        public boolean discoverableByPhone;
        public boolean allowAdsPersonalization;
        public boolean allowLocationHistory;
        public String allowDmsFrom = "";
        public String dmReceiptSetting = "";
        public String allowMediaTagging = "";
    }

    public static final class TranslationResult {
        public final String text;
        public final String sourceLanguage;

        public TranslationResult(String text, String sourceLanguage) {
            this.text = text != null ? text : "";
            this.sourceLanguage = sourceLanguage != null ? sourceLanguage : "";
        }
    }

    public static final class TrendItem {
        public final String name;
        public final String query;
        public final String domainContext;
        public final String metaDescription;
        /** True when the host marks this as an AI trend (TimelineTrendFragment). */
        public boolean aiTrend;
        /** Host trend rest id when available. */
        public String trendId = "";
        /** Landing timeline id for topic/AI trend pages, when available. */
        public String landingTimelineId = "";

        public TrendItem(String name, String query, String domainContext, String metaDescription) {
            this.name = name != null ? name : "";
            this.query = query != null && !query.isEmpty() ? query : this.name;
            this.domainContext = domainContext != null ? domainContext : "";
            this.metaDescription = metaDescription != null ? metaDescription : "";
        }
    }

    public static final class BinaryDownloadResult {
        public final int code;
        public final String contentType;
        public final long bytesWritten;
        public final String error;

        public BinaryDownloadResult(int code, String contentType, long bytesWritten, String error) {
            this.code = code;
            this.contentType = contentType != null ? contentType : "";
            this.bytesWritten = bytesWritten;
            this.error = error;
        }
    }

    public static final class MediaUploadResult {
        public final String mediaId;
        public final String mediaKey;

        public MediaUploadResult(String mediaId, String mediaKey) {
            this.mediaId = mediaId != null ? mediaId : "";
            this.mediaKey = mediaKey != null ? mediaKey : "";
        }
    }

    public static final class ConnectionTab {
        public final String kind;
        public final String title;
        public final String timelineId;

        public ConnectionTab(String kind, String title, String timelineId) {
            this.kind = kind != null ? kind : "";
            this.title = title != null ? title : "";
            this.timelineId = timelineId != null ? timelineId : "";
        }
    }

    public static final class AboutProfile {
        public String accountBasedIn = "";
        public String createdCountry = "";
        public boolean createdCountryAccurate;
        public String source = "";
        public long verifiedSinceMsec;
        public int usernameChangesCount;
        public long usernameLastChangedMsec;
        public String affiliateUrl = "";
        public String affiliateUsername = "";
        public String learnMoreUrl = "";
        public String reportProblemUrl = "";
        public boolean locationAccurate;
        public boolean protectedAccount;
        public boolean suspended;
        public boolean blueVerified;
        public String verificationInfo = "";
    }

    public static final class SearchSuggestion {
        public static final int TYPE_USER = 1;
        public static final int TYPE_QUERY = 2;

        public final int type;
        public final String text;
        public final String subtitle;
        public final UserModel user;

        public SearchSuggestion(int type, String text, String subtitle, UserModel user) {
            this.type = type;
            this.text = text != null ? text : "";
            this.subtitle = subtitle != null ? subtitle : "";
            this.user = user;
        }
    }

    public static final class MutedKeyword {
        public String id = "";
        public String keyword = "";
        public String muteSurfaces = "";
        public String muteOptions = "";
        public String duration = "";
        public String validFrom = "";
        public String timeLeftDescription = "";
        public String rawJson = "";
    }

    public static final class DraftPostItem {
        public String id = "";
        public String restId = "";
        public String text = "";
        public String rawJson = "";
        public long createdAtMs;
        public java.util.List<String> mediaUrls = new java.util.ArrayList<String>();
        public java.util.List<String> mediaIds = new java.util.ArrayList<String>();
        public String cardUri = "";
        public String placeId = "";
        public String conversationControl = "";
        public boolean possiblySensitive;
        public long replyToTweetId;
        public String quoteUrl = "";
    }

    public static final class ScheduledPostItem {
        public String id = "";
        public String restId = "";
        public String text = "";
        public String state = "";
        public String rawJson = "";
        public long executeAtMs;
        public java.util.List<String> mediaUrls = new java.util.ArrayList<String>();
        public java.util.List<String> mediaIds = new java.util.ArrayList<String>();
        public long replyToTweetId;
        public String quoteUrl = "";
        public String cardUri = "";
        public String placeId = "";
        public String conversationControl = "";
        public boolean possiblySensitive;
    }

    /** Per-media metadata sent with CreatePost/CreateNotePost. */
    public static final class MediaEntitySpec {
        public String mediaId = "";
        public java.util.List<String> taggedUserIds = new java.util.ArrayList<String>();
        public java.util.List<String> sensitiveWarnings = new java.util.ArrayList<String>();
        public String altText = "";

        public MediaEntitySpec(String mediaId) {
            this.mediaId = mediaId != null ? mediaId : "";
        }
    }

    /** Full compose request covering standard posts, NoteTweets, edits, threads, geo, and controls. */
    public static final class ComposeRequest {
        public String text = "";
        public long replyToTweetId;
        public String quoteUrl = "";
        public String cardUri = "";
        public String communityId = "";
        public boolean broadcastToFollowers;
        /** Wire values from ConversationControlMode: "", "ByInvitation", "Community", "Subscribers", "Verified". */
        public String conversationControl = "";
        public boolean isNoteTweet;
        public boolean paidPartnership;
        public boolean madeWithAi;
        public String editPreviousTweetId = "";
        public String placeId = "";
        public boolean possiblySensitive;
        public java.util.List<String> mediaIds = new java.util.ArrayList<String>();
        public java.util.List<MediaEntitySpec> mediaEntities = new java.util.ArrayList<MediaEntitySpec>();
    }

    public static final class GifItem {
        public String id = "";
        public String title = "";
        public String previewUrl = "";
        public String mediaUrl = "";
        public String altText = "";
        public int width;
        public int height;
        public String source = "";
    }

    public static final class PlaceItem {
        public String id = "";
        public String name = "";
        public String fullName = "";
        public String country = "";
        public String placeType = "";
    }

    public static final class ArticleInlineStyleRange {
        public final int offset;
        public final int length;
        /** Wire values: "Bold", "Italic", "Strikethrough". */
        public final String style;

        public ArticleInlineStyleRange(int offset, int length, String style) {
            this.offset = Math.max(0, offset);
            this.length = Math.max(0, length);
            this.style = style != null ? style : "";
        }
    }

    public static final class ArticleLinkRange {
        public final int offset;
        public final int length;
        public final String url;

        public ArticleLinkRange(int offset, int length, String url) {
            this.offset = Math.max(0, offset);
            this.length = Math.max(0, length);
            this.url = url != null ? url : "";
        }
    }

    public static final class ArticleBlock {
        public String key = "";
        public String type = "unstyled";
        public String text = "";
        public final java.util.List<ArticleInlineStyleRange> inlineStyles =
                new java.util.ArrayList<ArticleInlineStyleRange>();
        public final java.util.List<ArticleLinkRange> links =
                new java.util.ArrayList<ArticleLinkRange>();

        public ArticleBlock() {
        }

        public ArticleBlock(String type, String text) {
            this.type = type != null && !type.isEmpty() ? type : "unstyled";
            this.text = text != null ? text : "";
        }
    }

    public static final class ArticleEntityItem {
        public String restId = "";
        public String title = "";
        public String previewText = "";
        public String bodyText = "";
        public String lifecycleState = "Draft";
        public String coverMediaUrl = "";
        public String coverMediaId = "";
        public String publishedTweetId = "";
        public long updatedAtMs;
        public java.util.List<String> blockTypes = new java.util.ArrayList<String>();
        public java.util.List<String> blockTexts = new java.util.ArrayList<String>();
        public final java.util.List<ArticleBlock> blocks =
                new java.util.ArrayList<ArticleBlock>();
    }

    public static final class BookmarkCollection {
        public String id = "";
        public String name = "";
        public boolean containsTweet;
        public String coverUrl = "";
    }

    public static final class AnalyticsMetric {
        public String metricType = "";
        public long value;

        public AnalyticsMetric() {
        }

        public AnalyticsMetric(String metricType, long value) {
            this.metricType = metricType != null ? metricType : "";
            this.value = value;
        }
    }

    public static final class ProfileAnalyticsResult {
        public String userId = "";
        public int windowDays = 7;
        public final java.util.List<AnalyticsMetric> metrics =
                new java.util.ArrayList<AnalyticsMetric>();
    }

    /** Group read receipt entry returned by GetMessageReadTimestampsQuery. */
    public static final class DmReadReceipt {
        public String userId = "";
        public long seenAtMs;

        public DmReadReceipt() {
        }

        public DmReadReceipt(String userId, long seenAtMs) {
            this.userId = userId != null ? userId : "";
            this.seenAtMs = seenAtMs;
        }
    }

    /** Server chat theme entry returned by GetChatThemesQuery. */
    public static final class ChatThemeItem {
        public String id = "";
        public String name = "";
        public boolean selectable = true;
        public String sentBubbleColor = "";
        public String receivedBubbleColor = "";
        public String tintColor = "";

        public ChatThemeItem() {
        }
    }
}
