package app.ra1nify.f4t.extension.twitter.backend;

import app.ra1nify.f4t.extension.twitter.UserModel;

import java.util.Collections;
import java.util.List;

/** Host-agnostic DTOs and callback contracts. */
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
        public String countryCode = "";
        public boolean isProtected;
        public boolean displaySensitiveMedia;
        public boolean discoverableByEmail;
        public boolean discoverableByPhone;
        public boolean allowAdsPersonalization;
        public boolean allowLocationHistory;
        public String allowDmsFrom = "";
        public String dmReceiptSetting = "";
        public String allowMediaTagging = "";
        public boolean universalQualityFiltering;
        public boolean nsfwUser;
        public boolean allowSharingDataForThirdParty;
        public boolean allowLoggedOutDevicePersonalization;
        public boolean altTextComposeEnabled;
        public boolean protectPasswordReset;
        public final java.util.List<SsoConnectionItem> ssoConnections =
                new java.util.ArrayList<SsoConnectionItem>();
    }

    /** Connected SSO provider entry from /1.1/account/settings.json ext_sso_connections. */
    public static final class SsoConnectionItem {
        public String provider = "";
        public String idHash = "";

        public SsoConnectionItem() {
        }

        public SsoConnectionItem(String provider, String idHash) {
            this.provider = provider != null ? provider : "";
            this.idHash = idHash != null ? idHash : "";
        }
    }

    /** Email and phone summary returned by /1.1/users/email_phone_info.json. */
    public static final class AccountEmailPhoneInfo {
        public String email = "";
        public boolean emailVerified;
        public String phoneNumber = "";
        public boolean phoneVerified;

        public AccountEmailPhoneInfo() {
        }
    }

    /** Two-factor authentication status returned by TwoFactorAuthSettingsQuery. */
    public static final class TwoFactorAuthStatus {
        public boolean enabled;
        public final java.util.List<String> enabledMethods =
                new java.util.ArrayList<String>();

        public TwoFactorAuthStatus() {
        }
    }

    /** Registered passkey entry returned by GetPasskeysQuery. */
    public static final class PasskeyItem {
        public String id = "";
        public String clientType = "";
        public long createdAtMs;

        public PasskeyItem() {
        }
    }

    public static final class TranslationResult {
        public final String text;
        public final String sourceLanguage;
        public final boolean handledExternally;

        public TranslationResult(String text, String sourceLanguage) {
            this(text, sourceLanguage, false);
        }

        public TranslationResult(String text, String sourceLanguage, boolean handledExternally) {
            this.text = text != null ? text : "";
            this.sourceLanguage = sourceLanguage != null ? sourceLanguage : "";
            this.handledExternally = handledExternally;
        }

        public static TranslationResult external() {
            return new TranslationResult("", "", true);
        }
    }

    public static final class TrendItem {
        public final String name;
        public final String query;
        public final String domainContext;
        public final String metaDescription;
        /** Whether the trend is an AI trend. */
        public boolean aiTrend;
        /** Trend rest id. */
        public String trendId = "";
        /** Landing timeline id. */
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

    /** Per-media metadata for post creation. */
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

    /** One pinnable/pinned timeline entry (kind is the host pinned_timeline_type). */
    public static final class PinnedTimelineItem {
        public String kind = "";
        public String id = "";
        public String name = "";

        public PinnedTimelineItem() {
        }

        public PinnedTimelineItem(String kind, String id, String name) {
            this.kind = kind != null ? kind : "";
            this.id = id != null ? id : "";
            this.name = name != null ? name : "";
        }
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

    /** Link safety warning for DM URLs. */
    public static final class DmLinkWarning {
        public static final String REASON_LISTED = "listed_domain";
        public static final String REASON_UNRECOGNIZED = "unrecognized_host";
        public static final String REASON_NEW_CONV = "new_conversation";
        public final String reason;
        public final String host;

        public DmLinkWarning(String reason, String host) {
            this.reason = reason != null ? reason : "";
            this.host = host != null ? host : "";
        }
    }

    /** Preview metadata returned by GroupInviteDetailsQuery. */
    public static final class GroupInviteDetails {
        public String conversationId = "";
        public String token = "";
        public String groupName = "";
        public int memberCount;
        public String joinState = "";
        public String welcomeMessage = "";
        public String inviteUrl = "";
        public String groupAvatarUrl = "";
        public boolean ok;
        public String error = "";
    }

    /** Result of RequestToJoinGroupMutation or RedeemXChatInviteLinkMutation. */
    public static final class RedeemInviteResult {
        public boolean ok;
        public String conversationId = "";
        public String inviterUserId = "";
        public String errorCode = "";
        public String error = "";
    }

    /** XChat Number metadata returned by Get/Update/Rotate XChat Number GraphQL ops. */
    public static final class XChatNumberInfo {
        public static final String VIS_TRUSTED = "VISIBLE_FOR_TRUSTED";
        public static final String VIS_NONE = "VISIBLE_FOR_NONE";

        public String number = "";
        public boolean enabled;
        public String privilege = "";
        public String visibility = "";

        public XChatNumberInfo() {
        }
    }

    /** Email notification preference flags returned by EmailNotificationSettingsQuery. */
    public static final class EmailNotificationSettings {
        public boolean sendTwitterEmails = true;
        public boolean sendNewDirectTextEmail;
        public boolean sendNetworkActivityEmail;
        public boolean sendSharedTweetEmail;
        public boolean sendLoginNotificationEmail;
        public boolean sendAccountUpdatesEmail;
        public boolean sendFollowRecsEmail;
        public boolean sendEmailNewsletter;
        public boolean sendPartnerEmail;

        public EmailNotificationSettings() {
        }
    }

    /** Advanced muted notification filter flags from /1.1/mutes/advanced_filters.json. */
    public static final class MutedNotificationFilters {
        public boolean filterNotFollowing;
        public boolean filterNotFollowedBy;
        public boolean filterNewUsers;
        public boolean filterDefaultProfileImage;
        public boolean filterNoConfirmedEmail;
        public boolean filterNoConfirmedPhone;

        public MutedNotificationFilters() {
        }
    }

    /** Single entry inside a server-driven push/SMS notification settings section. */
    public static final class NotificationSettingEntry {
        public String id = "";
        public String name = "";
        public String description = "";
        public String offDescription = "";
        public String disabledDescription = "";
        public String controlType = "";
        public boolean allowMultipleSelections;
        public final java.util.List<String> selectionKeys = new java.util.ArrayList<String>();
        public final java.util.List<String> selectionLabels = new java.util.ArrayList<String>();
        public final java.util.List<String> defaultSelections = new java.util.ArrayList<String>();

        public NotificationSettingEntry() {
        }
    }

    /** Section grouping server-driven push/SMS notification setting entries. */
    public static final class NotificationSettingSection {
        public String header = "";
        public String type = "";
        public final java.util.List<NotificationSettingEntry> entries =
                new java.util.ArrayList<NotificationSettingEntry>();

        public NotificationSettingSection() {
        }
    }

    /** Server-driven template + current value map for push or SMS notifications. */
    public static final class NotificationChannelSettings {
        public boolean isSms;
        public boolean available = true;
        public String unavailableReason = "";
        public String checksum = "";
        public final java.util.List<NotificationSettingSection> sections =
                new java.util.ArrayList<NotificationSettingSection>();
        public final java.util.Map<String, String> values =
                new java.util.LinkedHashMap<String, String>();

        public NotificationChannelSettings() {
        }
    }
}
