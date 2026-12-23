package dexdiff;

import com.android.tools.smali.dexlib2.iface.ClassDef;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static dexdiff.Registers.*;
import static dexdiff.Support.*;

/** The classes, hooks and notes the feature contracts name. */
final class Names {
    static final String STATUS = "Lapp/morphe/extension/hushthreads/settings/SettingsStatus;->";
    static final String FEED = "Lcom/instagram/barcelona/feed/data/cache/BarcelonaFeedCache;";
    /**
     * The type names the live tree models of a post and of a user answer. 458 renamed both model
     * classes, so the contracts find them by these and by their constructor, as the patches do.
     */
    static final String POST_TYPE_NAME = "XDTMediaDict", USER_TYPE_NAME = "XDTUserDict";
    /** What every live tree model's constructor takes first, ahead of the object holding its data. */
    static final List<String> TREE_MODEL_PARAMETERS = List.of("Lcom/facebook/pando/NodeViewScope;",
            "Lcom/facebook/pando/TreeJNI;", "Lcom/instagram/common/session/UserSession;");
    static final String ADS = "Lapp/morphe/extension/hushthreads/ads/FeedAds;->";
    /** Filter comments: its own class, the opened post's reply parser, and the schema interfaces it reads. */
    static final String COMMENTS = "Lapp/morphe/extension/hushthreads/comments/CommentFilter;->";
    static final String CAPTURE_REPLIES = COMMENTS + "captureResponse(Ljava/lang/Object;Ljava/lang/Object;)V";
    // Older bundles passed only the response. Keep verifying them against their own contract file.
    static final String LEGACY_CAPTURE_REPLIES = COMMENTS + "captureResponse(Ljava/lang/Object;)V";
    /** The kept class that loads an opened post's replies and hands its own function to the parse. 459 renamed PermalinkScreenCoordinator to RepliesListLoader. */
    static final String PERMALINK_SCREEN = "Lcom/instagram/barcelona/permalink/data/repository/RepliesListLoader;";
    static final String REPLIES_RESPONSE = "Lcom/instagram/api/schemas/TextAppRepliesResponseIntf;";
    /** The function the parser calls for the next page, which is the loader's own. */
    static final String REPLIES_SOURCE = "Lkotlin/jvm/functions/Function0;";
    static final String THREAD = "Lcom/instagram/api/schemas/ThreadIntf;";
    static final String THREAD_ITEM = "Lcom/instagram/api/schemas/ThreadItemIntf;";
    /** A post's own text with its entities, the schema interface its data keeps it as. */
    static final String TEXT_WITH_ENTITIES = "Lcom/instagram/api/schemas/TextWithEntitiesIntf;";
    /** The link preview a post carries, a kept schema interface whose getUrl() keeps its name. */
    static final String LINK_PREVIEW = "Lcom/instagram/api/schemas/LinkPreviewAttachmentIntf;";
    static final String FILTER_PAGE = ADS + "filter(Ljava/util/List;)Ljava/util/List;";
    static final String PERMALINK_ADS = ADS + "permalinkAds(Ljava/util/List;)Ljava/util/List;";
    static final String PERMALINK_ADS_SOURCE = "Lcom/instagram/barcelona/sponsored/permalink/data/remote/RestPermalinkAdsRemoteDataSource;";
    static final String CLEAN_LINK = "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->sanitizeShared(Ljava/lang/String;)Ljava/lang/String;";
    static final String POST_LINK = "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->postLink(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;";
    /** The link hook where the link stays inside Meta's apps, so no website of the person's own goes in it. */
    static final String IN_APP_LINK = "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->inAppLink(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;";
    /** The link of a post opened in an Instagram story, built from the post ID kept for the coroutine. */
    static final String STORY_LINK = "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->storyLink(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;";
    /** The address of the link request, with the post's ID in it. One method in the app builds it. */
    static final String LINK_REQUEST = "media/%s/permalink/";
    static final String REMEMBER_POST = "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->rememberPost(Ljava/lang/Object;Ljava/lang/Object;)V";
    static final String REMEMBERED_POST = "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->rememberedPost(Ljava/lang/Object;)Ljava/lang/Object;";
    static final String OPEN_LINK = "Lapp/morphe/extension/hushthreads/misc/ExternalBrowser;->open(Landroid/content/Context;Ljava/lang/String;)Z";
    /** What only Threads' browser launcher logs, the string Open links in browser finds it by. */
    static final String LAUNCHER_MESSAGE = "ThreadsBrowserLauncher: cookie injection failed; system WebView unavailable";
    /** The repository whose fetch reads a post's link. 458 renamed it from PermalinkRepository. */
    static final String PERMALINK_REPOSITORY = "Lcom/instagram/barcelona/share/permalink/data/PermalinkUrlRepository;";
    /** Each class's interfaces, filled in with the superclasses when featureMethods is asked for them. */
    static final Map<String, List<String>> INTERFACES = new HashMap<>();
    /** The clean build's classes by type, duplicates kept, filled in beside INTERFACES. */
    static final Map<String, List<ClassDef>> CLEAN_CLASSES = new HashMap<>();
    static final String ENDPOINT = "Lapp/morphe/extension/hushthreads/misc/Analytics;->endpoint(Ljava/lang/String;)Ljava/lang/String;";
    static final String APP_UPLOADER = "Lapp/morphe/extension/hushthreads/misc/Analytics;->appUploader(I)Z";
    static final String NATIVE_UPLOADS = "Lapp/morphe/extension/hushthreads/misc/Analytics;->nativeUploads()Z";
    /** What tells Meta's native event queue to send by itself, and the class whose uploader it sends through otherwise. */
    static final String NATIVE_UPLOAD_SWITCH = "Lcom/facebook/falco/fabric/FFSingletonJNILogger;->setOneFabricV2Upload()V";
    static final String UPLOAD_BRIDGE = "Lcom/facebook/falco/sampling/FFSamplingBridgeJava;";
    static final String SKIP_BATCH_ALARM = "Lapp/morphe/extension/hushthreads/misc/Analytics;->skipBatchAlarm(Z)Z";
    static final String SIGNERS = "Lapp/morphe/extension/hushthreads/misc/ThreadsSignature;->originalSigners(Landroid/content/pm/PackageInfo;)Ljava/util/List;";
    static final String OPEN_REFUSED_TILE = "Lapp/morphe/extension/hushthreads/coexist/ShareTiles;->openRefused(ZLandroid/content/Context;Landroid/content/Intent;)Z";
    /** The share actions and the link the tiles for Instagram, Facebook and WhatsApp start their apps with. */
    static final List<String> SHARE_TILE_ACTIONS = List.of("com.instagram.share.ADD_TO_FEED",
            "com.instagram.share.ADD_TO_REEL_THREAD", "com.facebook.reels.SHARE_TO_REEL", "https://wa.me/status");
    static final String MESSENGER = "com.facebook.orca";
    /** Facebook's share entry, which names Messenger's tile where Redex outlined Messenger's package name. */
    static final String FACEBOOK_SHARE_ALIAS = "com.facebook.composer.shareintent.ImplicitShareIntentHandlerDefaultAlias";
    static final String LOGGING_URL = "https://graph.facebook.com/logging_client_events";
    static final String RETURN_REFRESH = "Lapp/morphe/extension/hushthreads/feed/ReturnRefresh;->";
    static final String HOLD_HOT_START = RETURN_REFRESH + "holdHotStart()Z";
    static final String RESET_TO_FEED = RETURN_REFRESH + "resetToFeed(Z)Z";
    static final String WARM_START = RETURN_REFRESH + "warmStart(Z)Z";
    static final String CACHED_POSTS = RETURN_REFRESH + "cachedPosts(Z)Z";
    /** The activity every Threads screen lives in, a kept name, and the strings its return checks log. */
    static final String BARCELONA_ACTIVITY = "Lcom/instagram/barcelona/mainactivity/BarcelonaActivity;";
    static final String TOO_SHORT = "background_time_too_short_for_hot_start_feed_refresh";
    static final String WALL_CLOCK = "hot_start_wall_clock_bg_elapsed_ms";
    static final String RESET_TO_MAIN_FEED = "RESET_TO_MAIN_FEED";
    static final String RESET_TO_HOME_FEED = "reset_to_home_feed";
    static final String BADGE_DECISION = "badge_decision";
    static final String HOLD_VIDEO = "Lapp/morphe/extension/hushthreads/feed/VideoAutoplay;->play(Z)Z";
    static final String SKIP_PREFETCH = "Lapp/morphe/extension/hushthreads/feed/VideoAutoplay;->skipPrefetch(Z)Z";
    /** The key Instagram's data saver setting is stored under, and the string the video prefetch dispatcher queues under. */
    static final String DATA_SAVER = "data_saver_mode_on";
    static final String PREFETCH_DISPATCHER = "VideoPrefetchDispatcher.queue";
    /** Compose's notes naming Threads' video in a post and the effect that starts its player. They name the source file, so they survive Redex. */
    static final String POST_VIDEO_NOTE = "com.instagram.barcelona.feed.post.video.PostVideo (PostVideo.kt:";
    static final String PLAYBACK_EFFECT_NOTE = "com.instagram.video.player.compose.VideoPlaybackEffect (VideoPlaybackEffect.kt:";
    /** And Instagram's video player composable, which runs that effect. Since 455 PostVideo reaches it through a lambda. */
    static final String VIDEO_PLAYER_NOTE = "com.instagram.video.player.compose.IgComposeVideoPlayer (IgComposeVideoPlayer.kt:";
    /** The notes of the feed post composables that put a video in a post: one on its own, and one in a carousel. */
    static final List<String> FEED_POST_NOTES = List.of("com.instagram.barcelona.feed.post.ui.PostSingleMedia",
            "com.instagram.barcelona.feed.post.ui.PostCarousel");
    /** The notes of the composables that show a video inside a post: an Instagram post shown in a thread, a trend's preview and an ad card. */
    static final List<String> EMBED_NOTES = List.of("com.instagram.barcelona.igmedia.InlineIgVideo",
            "com.instagram.barcelona.common.ui.mediahighlights.AutoplayingMediaHighlightVideo (TrendMediaHighlightsPreview.kt:",
            "com.instagram.barcelona.sponsored.ui.AdCard (AdCard.kt:");
    /** The note of the full-screen viewer's video composable, which plays by PostVideo's default and has to stay as Threads wrote it. */
    static final String MEDIA_VIEWER_NOTE = "com.instagram.barcelona.feed.mediaviewer.ui.MediaViewerVideo";
    static final String PURE_BLACK = "Lapp/morphe/extension/hushthreads/theme/PureBlack;->";
    static final String PURE_ARGB = PURE_BLACK + "argb(J)J";
    static final String PURE_COLOR = PURE_BLACK + "color(J)J";
    /** Compose's note in Threads' theme, the lambda that builds its colors for dark or light mode. It names the source file, so it survives Redex. */
    static final String BDS_THEME_NOTE = "com.instagram.barcelona.bds.theme.BdsTheme.<anonymous> (BdsTheme.kt:";
    static final String IG_PALETTE_NOTE = "com.instagram.compose.core.theme.IgTheme.<get-colors> (IgTheme.kt:";
    /** Threads' dark mode background, #101010, and white, as the ARGB literals its theme and color schemes load. */
    static final long THREADS_DARK = 0xff101010L, THREADS_WHITE = 0xffffffffL;
    /** A color scheme's constructor takes at least this many colors and nothing else. Threads' takes 39. */
    static final int SCHEME_COLORS = 20;
    static final String SETTINGS_ROW = "Lapp/morphe/extension/hushthreads/settings/ThreadsSettingsRow;";
    static final String ADD_ROW = SETTINGS_ROW + "->add(Ljava/lang/Object;)V";
    static final String SHOW_ROW = SETTINGS_ROW + "->showRow(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;I)V";
    static final String ROW_CLICK = "Lapp/morphe/extension/hushthreads/settings/ThreadsSettingsRow$Click;";
    static final String FUNCTION0 = "Lkotlin/jvm/functions/Function0;";
    /**
     * Compose's notes in Threads' settings row, in the row it draws Accounts Center with, and in the
     * lambda that draws each entry of its settings list. They name the source file, so they survive Redex.
     */
    static final String SETTINGS_ROW_NOTE = "com.instagram.barcelona.settings.SettingsRow (SettingsScreen.kt:";
    static final String ACCOUNTS_ROW_NOTE = "com.instagram.barcelona.settings.AccountsCenterRow (SettingsScreen.kt:";
    static final String SETTINGS_LIST_NOTE = "com.instagram.barcelona.settings.SettingsScreen.<anonymous>";
    /** The settings entry the HushThreads row goes above. Redex keeps an enum constant's name. */
    static final String MORE_ENTRY = "MORE";
    /** Copy text on long press, which the settings patch depends on and brings into every build it's in. */
    static final String COPY_TEXT = "Lapp/morphe/extension/hushthreads/feed/CopyText;";
    static final String COPY_LONG_PRESS = COPY_TEXT + "->longPress(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;";
    static final String COPY_SELECTION = COPY_TEXT + "->selection(Z)Z";
    /**
     * Compose's notes on the post row's lambdas that lay out a post's text and its link preview, and
     * on PostText remembering its text selection, inlined into PostText. They name the source file.
     */
    static final String POST_ROW_NOTE = "com.instagram.barcelona.feed.post.ui.FeedPostRow.<anonymous>.<anonymous> (FeedPostRow.kt:";
    static final String SELECTION_NOTE = "com.instagram.barcelona.feed.post.ui.rememberPostTextSelectionState (PostTextSelectionMode.kt:";
    /** Save photos and videos' extension: the row it puts below Copy link, its click, and the bridges to Instagram's post model. */
    static final String SAVE_ROW = "Lapp/morphe/extension/hushthreads/download/SaveMediaRow;";
    static final String ADD_SAVE_ROW = SAVE_ROW + "->add(Ljava/lang/Object;Ljava/lang/Object;)V";
    static final String SAVE_SHOW_ROW = SAVE_ROW + "->showRow(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;I)V";
    static final String SAVE_MEDIA_OF = SAVE_ROW + "->media(Ljava/lang/Object;)Ljava/lang/Object;";
    static final String SAVE_ACTIVITY_OF = SAVE_ROW + "->activity(Ljava/lang/Object;)Landroid/app/Activity;";
    static final String SAVE_DISMISS = SAVE_ROW + "->dismiss(Ljava/lang/Object;)V";
    static final String SAVE_CLICK = "Lapp/morphe/extension/hushthreads/download/SaveMediaRow$Click;";
    /** The bridges to Instagram's post model: every static method it has, shipped as an empty stub only the Save patch writes. */
    static final String INSTAGRAM_MEDIA = "Lapp/morphe/extension/hushthreads/download/InstagramMedia;";
    /** Compose's note in the lambda that draws the rows of a post's menu. It names the source file, so it survives Redex. */
    static final String MENU_NOTE = "com.instagram.barcelona.feed.post.actionmenu.PostActionMenuSheet.<anonymous> (PostActionMenuSheet.kt:";
    /** What the menu's Copy link item says it is. A Kotlin data object's toString keeps its source name. */
    static final String COPY_LINK = "CopyLinkAction";
    static final String FEATURE_OBJECT = "Ljava/lang/Object;";
    static final String ANDROID_ACTIVITY = "Landroid/app/Activity;";
    /** The models the bridges read past Media and User, which keep their names: a video's versions, a picture's sizes and one size. */
    static final String VIDEO_VERSION = "Lcom/instagram/api/schemas/VideoVersionIntf;";
    static final String PANDO_VIDEO_VERSION = "Lcom/instagram/api/schemas/ImmutablePandoVideoVersion;";
    static final String IMAGE_INFO = "Lcom/instagram/model/mediasize/ImageInfo;";
    static final String PANDO_IMAGE_INFO = "Lcom/instagram/model/mediasize/ImmutablePandoImageInfo;";
    static final String IMAGE_URL = "Lcom/instagram/common/typedurl/ImageUrl;";
    static final String GIPHY_INFO = "Lcom/instagram/api/schemas/CommentGiphyMediaInfoIntf;";
    static final String PANDO_GIPHY_INFO = "Lcom/instagram/api/schemas/ImmutablePandoCommentGiphyMediaInfo;";
    static final String GIPHY_IMAGES = "Lcom/instagram/api/schemas/CommentGiphyMediaImagesIntf;";
    static final String PANDO_GIPHY_IMAGES = "Lcom/instagram/api/schemas/ImmutablePandoCommentGiphyMediaImages;";
    static final String GIPHY_RENDITION = "Lcom/instagram/api/schemas/CommentGiphyMediaFixedHeightImages;";
    static final String PANDO_GIPHY_RENDITION = "Lcom/instagram/api/schemas/ImmutablePandoCommentGiphyMediaFixedHeightImages;";
}
