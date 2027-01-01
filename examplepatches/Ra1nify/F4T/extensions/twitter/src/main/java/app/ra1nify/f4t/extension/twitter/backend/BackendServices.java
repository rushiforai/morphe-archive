package app.ra1nify.f4t.extension.twitter.backend;

import app.ra1nify.f4t.extension.twitter.CommunityModel;
import app.ra1nify.f4t.extension.twitter.ListModel;
import app.ra1nify.f4t.extension.twitter.MessagesModel;
import app.ra1nify.f4t.extension.twitter.TweetModel;
import app.ra1nify.f4t.extension.twitter.UserModel;

import java.io.File;
import java.util.List;

/** Domain service interfaces between the Harpy UI and the data backend. */
public final class BackendServices {

    private BackendServices() {
    }

    public enum TimelineKind {
        HOME_FOR_YOU,
        HOME_FOLLOWING,
        BOOKMARKS,
        NOTIFICATIONS_ALL,
        NOTIFICATIONS_MENTIONS,
        NOTIFICATIONS_PRIORITY,
        NOTIFICATIONS_SUPER_FOLLOWERS,
        USER_TWEETS,
        USER_MEDIA,
        USER_PHOTOS,
        USER_VIDEOS,
        USER_LIVE,
        USER_LIKES,
        USER_SUPER_FOLLOWERS,
        USER_REPLIES,
        USER_REPOSTS,
        USER_HIGHLIGHTS,
        USER_ARTICLES,
        LIST_TIMELINE,
        COMMUNITIES_HOME,
        COMMUNITIES_RANKED,
        COMMUNITIES_EXPLORE,
        COMMUNITY_DETAIL,
        COMMUNITY_MEDIA,
        COMMUNITY_SEARCH
    }

    public enum CommunityRankingMode {
        RELEVANCE,
        RECENCY,
        LIKES
    }

    public enum CommunityTimeFilter {
        ALL,
        DAY,
        WEEK,
        MONTH,
        YEAR
    }

    public enum SearchProduct {
        TOP,
        LATEST,
        PEOPLE,
        MEDIA
    }

    public enum ConnectionKind {
        FOLLOWING,
        FOLLOWERS,
        FOLLOWERS_YOU_FOLLOW,
        VERIFIED_FOLLOWERS,
        SUBSCRIBERS,
        SUBSCRIPTIONS
    }

    public interface TimelineService {
        void fetchTimeline(TimelineKind kind, String targetId, String cursor,
                           BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback);

        void fetchConversation(long tweetId, String cursor,
                               BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback);
    }

    public interface TweetService {
        void setLiked(long tweetId, boolean liked, BackendTypes.Callback<Boolean> callback);

        /** Downvotes (dislike) or undoes the downvote via DislikePost/UndoDislikePost. */
        default void setDisliked(long tweetId, boolean disliked,
                                 BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        void setRetweeted(long tweetId, boolean retweeted, BackendTypes.Callback<Boolean> callback);

        void setBookmarked(long tweetId, boolean bookmarked, BackendTypes.Callback<Boolean> callback);

        void deleteTweet(long tweetId, BackendTypes.Callback<Boolean> callback);

        void translateTweet(long tweetId, String destinationLang,
                            BackendTypes.Callback<BackendTypes.TranslationResult> callback);

        /** Translates free text (no tweet id) via the backend text-translation provider. */
        void translateText(String text, String destinationLang,
                           BackendTypes.Callback<BackendTypes.TranslationResult> callback);

        /** Translates free text using the requested provider id (google/microsoft/lingva). */
        default void translateText(String text, String destinationLang, String provider,
                                   BackendTypes.Callback<BackendTypes.TranslationResult> callback) {
            translateText(text, destinationLang, callback);
        }

        void fetchReposters(long tweetId, String cursor,
                            BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback);

        void fetchLikers(long tweetId, String cursor,
                         BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback);

        /** Pins (highlight semantics in host) or unpins own post via PinPost/UnpinPost mutations. */
        default void setPinned(long tweetId, boolean pinned,
                               BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Adds or removes own post from profile highlights. */
        default void setHighlighted(long tweetId, boolean highlighted,
                                    BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Checks whether a post is currently highlighted via IsPostHighlighted. */
        default void isHighlighted(long tweetId, BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Removes every bookmark server-side via BookmarkAllDeleteMutation. */
        default void clearAllBookmarks(BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Submits a poll vote via caps.twitter.com/v2/capi/passthrough/1 (0-based index). */
        default void votePoll(long tweetId, String cardUri, String cardName,
                              int choiceIndexZeroBased,
                              BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Submits negative timeline feedback. */
        default void submitNegativeFeedback(String encodedFeedbackRequest,
                                            String feedbackUrl,
                                            String feedbackMetadata,
                                            BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        default void fetchBookmarkCollections(
                String cursor, String tweetId,
                BackendTypes.Callback<BackendTypes.PageResult<BackendTypes.BookmarkCollection>> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        default void createBookmarkCollection(
                String name,
                BackendTypes.Callback<BackendTypes.BookmarkCollection> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        default void renameBookmarkCollection(
                String collectionId, String name,
                BackendTypes.Callback<BackendTypes.BookmarkCollection> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        default void deleteBookmarkCollection(String collectionId,
                                              BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        default void addTweetToBookmarkCollection(String collectionId, long tweetId,
                                                  BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        default void removeTweetFromBookmarkCollection(String collectionId, long tweetId,
                                                       BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        default void fetchBookmarkCollectionTimeline(
                String collectionId, String cursor,
                BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }
    }

    public interface UserService {
        void fetchByScreenName(String screenName, BackendTypes.Callback<UserModel> callback);

        void fetchByUserId(String userId, BackendTypes.Callback<UserModel> callback);

        void setFollowing(String userId, boolean follow, BackendTypes.Callback<Boolean> callback);

        /** Sets server-side retweet visibility. */
        default void setFollowRetweets(String userId, boolean show,
                                       BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        void setMuting(String userId, boolean mute, BackendTypes.Callback<Boolean> callback);

        void setBlocking(String userId, boolean block, BackendTypes.Callback<Boolean> callback);

        void fetchConnections(String screenName, ConnectionKind kind, String cursor,
                              BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback);

        void fetchBlockedUsers(String cursor,
                               BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback);

        void fetchMutedUsers(String cursor,
                             BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback);

        void fetchConnectionTabs(String screenName,
                                 BackendTypes.Callback<List<BackendTypes.ConnectionTab>> callback);

        void fetchAboutProfile(String screenName,
                               BackendTypes.Callback<BackendTypes.AboutProfile> callback);

        void fetchFollowRequests(String cursor,
                                 BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback);

        void acceptFollowRequest(String userId, BackendTypes.Callback<Boolean> callback);

        void denyFollowRequest(String userId, BackendTypes.Callback<Boolean> callback);

        void cancelFollowRequest(String userId, BackendTypes.Callback<Boolean> callback);

        void fetchMutedKeywords(BackendTypes.Callback<List<BackendTypes.MutedKeyword>> callback);

        void createMutedKeyword(String keyword, String muteSurfaces, String muteOptions,
                                String duration, BackendTypes.Callback<Boolean> callback);

        void updateMutedKeyword(String id, String muteSurfaces, String muteOptions,
                                String validFrom, String duration,
                                BackendTypes.Callback<Boolean> callback);

        void deleteMutedKeyword(String id, BackendTypes.Callback<Boolean> callback);

        void updateProfile(String name, String description, String location, String url,
                           BackendTypes.Callback<Boolean> callback);

        void updateProfileImage(java.io.File imageFile, BackendTypes.Callback<Boolean> callback);

        void updateProfileBanner(java.io.File bannerFile, BackendTypes.Callback<Boolean> callback);

        void removeProfileBanner(BackendTypes.Callback<Boolean> callback);

        /** Fetches profile analytics. */
        default void fetchProfileAnalytics(
                int windowDays,
                BackendTypes.Callback<BackendTypes.ProfileAnalyticsResult> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Fetches email notification flags via EmailNotificationSettingsQuery. */
        default void fetchEmailNotificationSettings(
                BackendTypes.Callback<BackendTypes.EmailNotificationSettings> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Updates one email notification flag via UpdateEmailNotificationSettingsMutation. */
        default void updateEmailNotificationSetting(
                String fieldKey, boolean enabled,
                BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Toggles For You recommendations via UpdateUserPreferencesForYouRecommendations. */
        default void setForYouRecommendationsEnabled(
                boolean enabled,
                BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Fetches advanced muted notification filter flags. */
        default void fetchMutedNotificationFilters(
                BackendTypes.Callback<BackendTypes.MutedNotificationFilters> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Updates one advanced muted notification filter flag. */
        default void updateMutedNotificationFilter(
                String filterKey, boolean enabled,
                BackendTypes.Callback<BackendTypes.MutedNotificationFilters> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Fetches push or SMS notification settings template and current selections. */
        default void fetchNotificationChannelSettings(
                android.content.Context context, boolean isSms,
                BackendTypes.Callback<BackendTypes.NotificationChannelSettings> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Saves updated push or SMS notification setting values to the server. */
        default void saveNotificationChannelSettings(
                android.content.Context context, boolean isSms, String checksum,
                java.util.Map<String, String> values,
                BackendTypes.Callback<BackendTypes.NotificationChannelSettings> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }
    }

    public interface SearchService {
        void searchTweets(String query, SearchProduct product, String cursor,
                          BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback);

        void searchUsers(String query, String cursor,
                         BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback);

        /** Searches the active user's bookmarks through the dedicated timeline. */
        void searchBookmarks(String query, String cursor,
                             BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback);

        /** Trends for a WOEID place (1 = worldwide). */
        void fetchTrendsByWoeid(int woeid, BackendTypes.Callback<List<BackendTypes.TrendItem>> callback);

        /** Loads the server-driven Explore tabs (label + backing timeline id). */
        void fetchExploreTabs(BackendTypes.Callback<List<ExploreTypes.ExploreTab>> callback);

        /** Loads one Explore tab timeline (tweets + trend entries + cursor). */
        void fetchExploreTimeline(String timelineId, String cursor,
                                  BackendTypes.Callback<ExploreTypes.ExploreFeed> callback);

        /** Loads an AI trend landing page by trend id (GetAiTrendById + post timeline). */
        default void fetchAiTrend(String trendId,
                                  BackendTypes.Callback<ExploreTypes.ExploreFeed> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Loads a topic landing page by topic/timeline id (GetTopicPage + timeline). */
        default void fetchTopicPage(String timelineId,
                                    BackendTypes.Callback<ExploreTypes.ExploreFeed> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Fetches sports leagues. */
        default void fetchSportsLeagues(
                BackendTypes.Callback<List<ExploreTypes.SportsLeagueItem>> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Loads the notification detail timeline (NotificationDetailTimelineQuery). */
        default void fetchNotificationDetailTimeline(
                String notificationId, String cursor,
                BackendTypes.Callback<ExploreTypes.ExploreFeed> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Lists timelines the user may pin (PinnableTimelinesQuery). */
        default void fetchPinnableTimelines(
                BackendTypes.Callback<List<BackendTypes.PinnedTimelineItem>> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Lists the user's currently pinned timelines (PinnedTimelinesQuery). */
        default void fetchPinnedTimelines(
                BackendTypes.Callback<List<BackendTypes.PinnedTimelineItem>> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Updates pinned timelines. */
        default void updatePinnedTimelines(
                List<BackendTypes.PinnedTimelineItem> items,
                BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        void suggestTypeahead(String query, int count,
                              BackendTypes.Callback<List<BackendTypes.SearchSuggestion>> callback);
    }

    public interface ListService {
        void fetchListById(String listId, BackendTypes.Callback<ListModel> callback);

        void fetchSubscribedLists(String cursor,
                                  BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback);

        void fetchListMembers(String listId, String cursor,
                              BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback);

        void fetchSubscribedListsForUser(String userId, String cursor,
                                         BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback);

        void fetchListManagement(String cursor,
                                 BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback);

        void fetchSuggestedLists(String cursor,
                                 BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback);

        void fetchListSubscribers(String listId, String cursor,
                                  BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback);

        void fetchListMemberships(String userId, String cursor,
                                  BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback);

        void createList(String name, String description, boolean isPrivate,
                        BackendTypes.Callback<ListModel> callback);

        void updateList(String listId, String name, String description, Boolean isPrivate,
                        BackendTypes.Callback<Boolean> callback);

        void deleteList(String listId, BackendTypes.Callback<Boolean> callback);

        void addListMember(String listId, String userId, BackendTypes.Callback<Boolean> callback);

        void removeListMember(String listId, String userId, BackendTypes.Callback<Boolean> callback);

        void setListMuted(String listId, boolean muted, BackendTypes.Callback<Boolean> callback);

        void setListSubscribed(String listId, boolean subscribed,
                               BackendTypes.Callback<Boolean> callback);

        /** Sets the list banner from an already-uploaded media id. */
        default void setListBanner(String listId, String mediaId,
                                   BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Removes the list banner image. */
        default void removeListBanner(String listId,
                                      BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }
    }

    public interface ComposeService {
        void uploadMedia(File file, String mimeType, String mediaCategory, String altText,
                         BackendTypes.UploadProgressListener progress,
                         BackendTypes.Callback<BackendTypes.MediaUploadResult> callback);

        void createPost(String text, long replyToTweetId, String quoteUrl, List<String> mediaIds,
                        String cardUri, BackendTypes.Callback<Long> callback);

        void createPostInCommunity(String text, long replyToTweetId, String quoteUrl,
                                   List<String> mediaIds, String cardUri,
                                   String communityId, boolean broadcastToFollowers,
                                   BackendTypes.Callback<Long> callback);

        void createPostEx(BackendTypes.ComposeRequest request,
                          BackendTypes.Callback<Long> callback);

        void createThread(List<BackendTypes.ComposeRequest> posts,
                          BackendTypes.Callback<List<Long>> callback);

        void fetchEditHistory(long tweetId,
                              BackendTypes.Callback<List<TweetModel>> callback);

        void fetchTrendingGifs(BackendTypes.Callback<List<BackendTypes.GifItem>> callback);

        void searchGifs(String query,
                        BackendTypes.Callback<List<BackendTypes.GifItem>> callback);

        void searchPlaces(String query,
                          BackendTypes.Callback<List<BackendTypes.PlaceItem>> callback);

        void attachMediaMetadata(String mediaId, String altText,
                                 List<String> sensitiveWarnings,
                                 BackendTypes.Callback<Boolean> callback);

        void createPollCard(List<String> choices, List<String> choiceImageMediaIds,
                            int durationMinutes, BackendTypes.Callback<String> callback);

        void fetchDraftPosts(BackendTypes.Callback<List<BackendTypes.DraftPostItem>> callback);

        /** Drafts created on other devices that are not synced locally yet. */
        default void fetchUnsyncedDrafts(
                BackendTypes.Callback<List<BackendTypes.DraftPostItem>> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        void createDraftPost(String text, long replyToTweetId, String quoteUrl,
                             List<String> mediaIds, BackendTypes.Callback<String> callback);

        void editDraftPost(String draftId, String text, long replyToTweetId, String quoteUrl,
                           List<String> mediaIds, BackendTypes.Callback<Boolean> callback);

        void deleteDraftPosts(List<String> ids, BackendTypes.Callback<Boolean> callback);

        void fetchScheduledPosts(
                BackendTypes.Callback<List<BackendTypes.ScheduledPostItem>> callback);

        void createScheduledPost(String text, long replyToTweetId, String quoteUrl,
                                 List<String> mediaIds, long executeAtMs,
                                 BackendTypes.Callback<String> callback);

        void editScheduledPost(String scheduledId, String text, long replyToTweetId,
                               String quoteUrl, List<String> mediaIds, long executeAtMs,
                               BackendTypes.Callback<Boolean> callback);

        void deleteScheduledPost(String scheduledId, BackendTypes.Callback<Boolean> callback);
    }

    public interface ArticleService {
        void fetchArticles(String lifecycle, String cursor, int count,
                           BackendTypes.Callback<BackendTypes.PageResult<BackendTypes.ArticleEntityItem>> callback);

        void fetchArticleById(String articleId,
                              BackendTypes.Callback<BackendTypes.ArticleEntityItem> callback);

        void createDraft(String title, List<String> blockTypes, List<String> blockTexts,
                         String coverMediaId,
                         BackendTypes.Callback<BackendTypes.ArticleEntityItem> callback);

        void updateTitle(String articleId, String title,
                         BackendTypes.Callback<Boolean> callback);

        void updateContent(String articleId, List<String> blockTypes, List<String> blockTexts,
                           BackendTypes.Callback<Boolean> callback);

        void updateCoverMedia(String articleId, String coverMediaId,
                              BackendTypes.Callback<Boolean> callback);

        void publish(String articleId, String conversationControl, String tweetText,
                     BackendTypes.Callback<String> callback);

        void unpublish(String articleId, BackendTypes.Callback<Boolean> callback);

        void deleteArticle(String articleId, BackendTypes.Callback<Boolean> callback);

        /** Creates a draft with full DraftJS inline styles and link entities. */
        default void createDraftRich(
                String title, List<BackendTypes.ArticleBlock> blocks, String coverMediaId,
                BackendTypes.Callback<BackendTypes.ArticleEntityItem> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Updates article content state with full DraftJS inline styles and link entities. */
        default void updateContentRich(String articleId,
                                       List<BackendTypes.ArticleBlock> blocks,
                                       BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }
    }

    public interface MediaService {
        void downloadToFile(String url, File dest,
                            BackendTypes.Callback<BackendTypes.BinaryDownloadResult> callback);

        /** Fetches unsigned bytes from a URL on a background thread. */
        byte[] fetchBytesSync(String url);
    }

    public interface AccountSettingsService {
        void fetchSettings(BackendTypes.Callback<BackendTypes.AccountSettings> callback);

        void updateBooleanSetting(String key, boolean value,
                                  BackendTypes.Callback<BackendTypes.AccountSettings> callback);

        void updateStringSetting(String key, String value,
                                 BackendTypes.Callback<BackendTypes.AccountSettings> callback);

        /** Updates multiple /1.1/account/settings.json fields in one form POST. */
        default void updateSettings(java.util.Map<String, String> params,
                                    BackendTypes.Callback<BackendTypes.AccountSettings> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Fetches email and phone info via GET /1.1/users/email_phone_info.json. */
        default void fetchEmailPhoneInfo(
                BackendTypes.Callback<BackendTypes.AccountEmailPhoneInfo> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Removes the bound phone number via POST /1.1/device/unregister.json. */
        default void deletePhoneNumber(BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Updates account password via POST /i/account/change_password.json. */
        default void changePassword(String currentPassword, String newPassword,
                                    String confirmPassword,
                                    BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Fetches two-factor authentication status via TwoFactorAuthSettingsQuery. */
        default void fetchTwoFactorStatus(
                BackendTypes.Callback<BackendTypes.TwoFactorAuthStatus> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Fetches the active backup code via GET /1.1/account/backup_code.json. */
        default void fetchBackupCode(BackendTypes.Callback<String> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Generates a new backup code via POST /1.1/account/backup_code.json. */
        default void regenerateBackupCode(BackendTypes.Callback<String> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Fetches registered passkeys via GetPasskeysQuery. */
        default void fetchPasskeys(
                BackendTypes.Callback<List<BackendTypes.PasskeyItem>> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }
    }

    public interface CommunityService {
        void fetchJoined(String cursor,
                         BackendTypes.Callback<BackendTypes.PageResult<CommunityModel>> callback);

        void fetchById(String communityId, BackendTypes.Callback<CommunityModel> callback);

        void fetchTimeline(String communityId, CommunityRankingMode ranking,
                           CommunityTimeFilter timeFilter, String cursor,
                           BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback);

        void fetchMedia(String communityId, String cursor,
                        BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback);

        void searchCommunities(String query, String cursor,
                               BackendTypes.Callback<BackendTypes.PageResult<CommunityModel>> callback);

        void searchPosts(String communityId, String query, List<String> hashtags,
                         CommunityRankingMode ranking, String cursor,
                         BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback);

        void fetchTopics(BackendTypes.Callback<List<CommunityModel.Topic>> callback);

        void fetchPopularByTopic(String topicId, String cursor,
                                 BackendTypes.Callback<BackendTypes.PageResult<CommunityModel>> callback);

        void join(String communityId, BackendTypes.Callback<CommunityModel> callback);

        void leave(String communityId, BackendTypes.Callback<CommunityModel> callback);
    }

    public interface DmService {

        interface ConversationsListener {
            void onConversationsChanged(List<MessagesModel.Conversation> conversations);

            /** Load failure from the local store; reason is a short non-secret code. */
            default void onLoadError(String reason) {
            }
        }

        boolean isReady();

        void triggerSync();

        /** Snapshot of currently loaded conversations (empty before first load). */
        List<MessagesModel.Conversation> getConversations();

        /** Snapshot of archived conversations (empty before first load). */
        default List<MessagesModel.Conversation> getArchivedConversations() {
            return java.util.Collections.emptyList();
        }

        void addConversationsListener(ConversationsListener listener);

        void removeConversationsListener(ConversationsListener listener);

        void markRead(String conversationId);

        void appendOptimisticMessage(String conversationId, MessagesModel.Message message);

        MessagesModel.Conversation ensureConversation(MessagesModel.Conversation seed);

        void clearConversations();

        /** Loads older history strictly before {@code beforeTimestampMs} (ascending). */
        void loadOlderMessages(android.content.Context context, String conversationId,
                               long beforeTimestampMs,
                               BackendTypes.Callback<List<MessagesModel.Message>> callback);

        /** Keyset-paginated load strictly before {@code (beforeTimestampMs, beforeSequenceNumber)}. */
        void loadOlderMessages(android.content.Context context, String conversationId,
                               long beforeTimestampMs, long beforeSequenceNumber,
                               BackendTypes.Callback<List<MessagesModel.Message>> callback);

        /** Reloads conversations/messages from the host DM store and publishes them. */
        void refresh(android.content.Context context);

        String resolveUserId(android.content.Context context);

        String canonicalOneToOneId(String myUserId, String peerUserId);

        /** Downloads/decrypts an E2EE attachment; callback succeeds with the local path. */
        void resolveEncryptedMedia(android.content.Context context, String conversationId,
                                   MessagesModel.Message message, MessagesModel.Attachment attachment,
                                   BackendTypes.Callback<String> callback);

        void sendText(String conversationId, String text, BackendTypes.Callback<Boolean> callback);

        void sendMedia(android.content.Context context, String conversationId,
                       android.net.Uri uri, String mimeType, String caption,
                       BackendTypes.Callback<Boolean> callback);

        void markRead(String conversationId, long sequenceNumber);

        /** Reads local XChat keypair/PIN/verified snapshot (no secret bytes exposed). */
        void fetchSecurityStatus(android.content.Context context,
                                 BackendTypes.Callback<MessagesModel.SecurityStatus> callback);

        /** Recovers keys with PIN or recovery code. */
        void recoverKeyWithPin(String pin,
                               BackendTypes.Callback<MessagesModel.KeyRecoveryResult> callback);

        /** Fetches safety number blocks and verified flag. */
        void fetchSafetyNumber(android.content.Context context, String peerUserId,
                               BackendTypes.Callback<MessagesModel.SafetyNumberResult> callback);

        /** Updates peer verified flag. */
        void setPeerVerified(String peerUserId, boolean verified,
                             BackendTypes.Callback<Boolean> callback);

        /** Starts a 1:1 audio or video call via the host calling navigator. */
        void startCall(String conversationId, String peerUserId, boolean audioOnly,
                       BackendTypes.Callback<Boolean> callback);

        /** Starts a group audio or video call via the host calling navigator. */
        default void startGroupCall(String conversationId, String groupTitle, boolean audioOnly,
                                    BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Joins a call link via the host calling navigator. */
        default void joinCallLink(String url, BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Accepts a 1:1 incoming message request on the server (XChat l7.b). */
        void acceptMessageRequest(String conversationId, BackendTypes.Callback<Boolean> callback);

        /** Deletes/declines a 1:1 message request on the server (XChat l7.a). */
        void deleteMessageRequest(String conversationId, BackendTypes.Callback<Boolean> callback);

        /** Blocks a 1:1 message request on the server (XChat l7.c). */
        void blockMessageRequest(String conversationId, BackendTypes.Callback<Boolean> callback);

        /** Pins or edits a pinned message on the server (XChat y1.c). */
        void pinMessage(String conversationId, long sequenceNumber, boolean isEdit,
                        BackendTypes.Callback<Boolean> callback);

        /** Unpins a message on the server (XChat n3.h). */
        void unpinMessage(String conversationId, long sequenceNumber,
                          BackendTypes.Callback<Boolean> callback);

        /** Adds an emoji reaction to a message on the server (XChat d2.a). */
        void addReaction(String conversationId, long sequenceNumber, String emoji,
                         BackendTypes.Callback<Boolean> callback);

        /** Removes an emoji reaction from a message on the server (XChat c2). */
        void removeReaction(String conversationId, long sequenceNumber, String emoji,
                            BackendTypes.Callback<Boolean> callback);

        /** Sends a reply referencing a message. */
        void sendReplyText(String conversationId, String text, MessagesModel.Message replyTarget,
                           BackendTypes.Callback<Boolean> callback);

        /** Forwards a message. */
        void forwardMessage(android.content.Context context, String targetConversationId,
                            MessagesModel.Message message,
                            BackendTypes.Callback<Boolean> callback);

        /** Forwards a message (decrypting media with sourceConversationId) to up to 5 targets. */
        default void forwardMessage(android.content.Context context,
                                    String sourceConversationId,
                                    List<String> targetConversationIds,
                                    MessagesModel.Message message,
                                    BackendTypes.Callback<Boolean> callback) {
            if (targetConversationIds == null || targetConversationIds.isEmpty()) {
                if (callback != null) {
                    callback.onError(BackendTypes.Error.of(
                            BackendTypes.ErrorKind.UNKNOWN, "invalid_forward"));
                }
                return;
            }
            forwardMessage(context, targetConversationIds.get(0), message, callback);
        }

        /** Fetches message read receipts via GraphQL GetMessageReadTimestampsQuery. */
        void fetchReadReceipts(String conversationId, long sequenceNumber,
                               BackendTypes.Callback<List<BackendTypes.DmReadReceipt>> callback);

        /** Mutes or unmutes a conversation via GraphQL Mute/UnmuteConversationMutation. */
        void setConversationMuted(String conversationId, boolean muted,
                                  BackendTypes.Callback<Boolean> callback);

        /** Fetches selectable server chat themes via GraphQL GetChatThemesQuery. */
        void fetchChatThemes(BackendTypes.Callback<List<BackendTypes.ChatThemeItem>> callback);

        /** Sets the conversation chat theme via GraphQL SetChatThemeMutation. */
        void setChatTheme(String conversationId, String themeId,
                          BackendTypes.Callback<Boolean> callback);

        /** Sets disappearing message TTL (seconds <= 0 removes TTL) via GraphQL. */
        void setDisappearingTimer(String conversationId, int ttlSeconds,
                                  BackendTypes.Callback<Boolean> callback);

        /** Creates a shareable XChat invite link via GraphQL CreateXChatInviteLinkMutation. */
        void createInviteLink(BackendTypes.Callback<String> callback);

        /** Disables a group invite link via GraphQL DisableGroupInviteMutation. */
        void disableGroupInvite(String conversationId, BackendTypes.Callback<Boolean> callback);

        /** Fetches the user's XChat Number and visibility settings. */
        default void fetchXChatNumber(
                BackendTypes.Callback<BackendTypes.XChatNumberInfo> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Updates XChat Number enabled flag and visibility setting. */
        default void updateXChatNumberPermissions(
                boolean enabled, String visibility,
                BackendTypes.Callback<BackendTypes.XChatNumberInfo> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Rotates the user's XChat Number to a new value. */
        default void rotateXChatNumber(
                BackendTypes.Callback<BackendTypes.XChatNumberInfo> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Deletes a message. */
        void deleteMessage(String conversationId, long sequenceNumber, boolean forAll,
                           BackendTypes.Callback<Boolean> callback);

        /** Deletes a conversation. */
        void deleteConversation(String conversationId, BackendTypes.Callback<Boolean> callback);

        /** Leaves a group by removing the active user via GraphQL RemoveFromGroupMutation. */
        void leaveGroup(String conversationId, BackendTypes.Callback<Boolean> callback);

        /** Creates a custom XChat passcode and backs up local keys via the host keypair manager. */
        void createPasscode(String pin, BackendTypes.Callback<Boolean> callback);

        /** Resets the server XChat passcode backup. */
        void resetPasscode(BackendTypes.Callback<Boolean> callback);

        /** Deletes local XChat key material only. */
        void deleteLocalKeys(BackendTypes.Callback<Boolean> callback);

        /** Archives or unarchives a conversation via GraphQL (host keeps archived rows). */
        default void setConversationArchived(String conversationId, boolean archived,
                                             BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Searches decrypted message text inside a single conversation. */
        default void searchMessages(android.content.Context context, String conversationId,
                                    String query, int limit,
                                    BackendTypes.Callback<List<MessagesModel.Message>> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Returns a warning for unsafe DM links, or null. */
        default BackendTypes.DmLinkWarning checkLinkSafety(
                android.content.Context context, String conversationId,
                boolean isRequest, long earliestConvTimestampMs, String url) {
            return null;
        }

        /** Pins or unpins a conversation in the inbox. */
        default void setConversationPinned(String conversationId, boolean pinned,
                                           BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Sets or updates a nickname for a DM peer. */
        default void setUserNickname(String peerUserId, String newNickname,
                                     String originalNickname,
                                     BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Fetches the peer nickname. */
        default void getUserNickname(String peerUserId,
                                     BackendTypes.Callback<String> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Edits a previously sent E2EE message on the server (XChat handler.q0). */
        default void editMessage(String conversationId, long sequenceNumber, String newText,
                                 BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Creates a new E2EE group conversation and returns its conversationId. */
        default void createGroup(String name, List<String> memberUserIds,
                                 BackendTypes.Callback<String> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Adds members to an E2EE group conversation (XChat r6). */
        default void addGroupMembers(String conversationId, List<String> memberUserIds,
                                     BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Removes members from an E2EE group conversation (XChat x7). */
        default void removeGroupMembers(String conversationId, List<String> memberUserIds,
                                        BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Updates group title and/or description (pass null to leave unchanged). */
        default void updateGroupInfo(String conversationId, String newTitle,
                                     String newDescription,
                                     BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Updates or removes the E2EE group avatar via host XChat q8.q (o1 = l1 / n1.a). */
        default void updateGroupAvatar(android.content.Context context,
                                       String conversationId,
                                       android.net.Uri avatarUri,
                                       boolean remove,
                                       BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Updates E2EE group admin permission flags (host XChat m8 SuspendLambda). */
        default void updateGroupAdminSettings(String conversationId,
                                              boolean addMembers,
                                              boolean editGroupInfo,
                                              boolean sendMessages,
                                              boolean startGroupCall,
                                              boolean disappearingMessages,
                                              boolean blockScreenshots,
                                              BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Promotes or demotes a group member admin (host XChat q6 byte 0/1). */
        default void setGroupMemberAdmin(String conversationId,
                                         String targetUserId,
                                         boolean grantAdmin,
                                         BackendTypes.Callback<Boolean> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Fetches group invite metadata preview (GroupInviteDetailsQuery). */
        default void fetchGroupInviteDetails(
                String conversationId, String token,
                BackendTypes.Callback<BackendTypes.GroupInviteDetails> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Joins or requests to join a group via invite token (RequestToJoinGroupMutation). */
        default void requestToJoinGroup(
                String conversationId, String token,
                BackendTypes.Callback<BackendTypes.RedeemInviteResult> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }

        /** Redeems a 1:1 XChat invite link (RedeemXChatInviteLinkMutation). */
        default void redeemInviteLink(
                String inviteId,
                BackendTypes.Callback<BackendTypes.RedeemInviteResult> callback) {
            if (callback != null) {
                callback.onError(BackendTypes.Error.of(
                        BackendTypes.ErrorKind.UNKNOWN, "unimplemented"));
            }
        }
    }
}
