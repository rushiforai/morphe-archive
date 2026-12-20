/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavinhoque33, 2026-12-10, 2026-12-11, 2026-12-18.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;


import androidx.annotation.Nullable;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.WireFormat;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

import app.morphe.extension.shared.patches.components.ByteArrayFilterGroup;
import app.morphe.extension.shared.patches.components.ByteArrayFilterGroupList;
import app.morphe.extension.shared.patches.components.LazyBufferFilter;
import app.morphe.extension.shared.patches.components.BufferAsciiStrings;
import app.morphe.extension.shared.patches.components.FilterGroup.FilterGroupResult;
import app.morphe.extension.youtube.patches.UnwatchedVideosButton;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.StringTrieSearch;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.BrowseEndpoint;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ComponentType;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.Element;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ElementModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ElementType;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.HorizontalShelfData;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.HorizontalShelfModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.InnertubeCommandHolder;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ShelfHeaderData;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.EngagementPanel;
import app.morphe.extension.youtube.shared.NavigationBar;
import app.morphe.extension.youtube.shared.NavigationBar.NavigationButton;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.RootView;
import app.morphe.extension.youtube.utils.ExtendedUtils;

@SuppressWarnings({"deprecation", "unused", "FieldCanBeLocal"})
public final class FeedComponentsFilter extends LazyBufferFilter {
    /**
     * Browse id of the community page of a channel, which shows only community posts.
     */
    private static final String COMMUNITY_PAGE_BROWSE_ID = "FEcommunity_page";
    private static final String POST_DETAIL_BROWSE_ID = "FEpost_detail";
    private static final String LOCKUP_ROOT_SUFFIX = "|CellType|";

    /**
     * Path of the first container below the root of an element: {@code identifier|CellType|ContainerType|}.
     */
    private static final String FIRST_CONTAINER_PATH = "|CellType|ContainerType|";

    /**
     * Icon of the 'Members only' badge of the videos of channel memberships.
     */
    private static final String MEMBERS_ONLY_BADGE_ICON = "yt_fill_experimental_star_circle";

    /**
     * Icon of the 'Members only' badge in older app versions. The root of their videos has no icon,
     * only the localized text.
     */
    private static final String MEMBERS_ONLY_BADGE_LEGACY_ICON = "yt_fill_memberships_black";

    /**
     * Template of the cards of the grid of the channel Videos tab: the cards are the children of a
     * {@code rich_grid_row} element, which reports its own identifier while they are converted.
     * {@link ChannelGridReflow} regroups the cards that stay, so the cards are hidden here only as a fallback
     * where the regrouping is not available.
     */
    private static final String MEMBERS_ONLY_GRID_ROW = "rich_grid_row.e";

    /**
     * Template of a video card, such as {@code video_lockup.eml-js-fe} or {@code lockup.eml-fe}.
     * The buffer of a grid row holds one of them for each card of the row.
     */
    private static final String VIDEO_CARD_TEMPLATE = "lockup.e";

    /**
     * ID of the 'Members only' chip of the channel filter bar.
     */
    private static final String MEMBERS_ONLY_CHIP_ID = "EhAKDgoD6gEACgcaBQoDggEA";

    /**
     * Browse ID prefix of the playlist of the members only videos of a channel ('VL' + 'UUMO').
     * The header of the 'Members-only videos' shelf of the channel home tab links to it.
     */
    private static final String MEMBERS_ONLY_PLAYLIST_BROWSE_ID_PREFIX = "VLUUMO";

    /**
     * Browse id of the page that is shown, or empty for the search feed.
     */
    private static volatile String browseId = "";

    /**
     * Injection point.
     */
    public static void setBrowseId(@Nullable String id) {
        browseId = id == null ? "" : id;
        UnwatchedVideosButton.refresh();
    }

    /**
     * Injection point.
     * <p>
     * The search feed is not a browse page.
     */
    public static void clearBrowseId() {
        browseId = "";
        UnwatchedVideosButton.refresh();
    }

    /**
     * @return The browse id of the page that was opened last, or empty for the search feed.
     */
    public static String getBrowseId() {
        return browseId;
    }

    /**
     * Browse id of the Movies page of the Explore menu.
     */
    private static final String MOVIES_PAGE_BROWSE_ID = "FEstorefront";

    private static final ByteArrayFilterGroup MOVIE_CARD_BUFFER = new ByteArrayFilterGroup(null, "movie_card.e");

    /**
     * Browse id that the post lockups open.
     */
    private static final String POST_HOME_BROWSE_ID = "FEpost_home";

    /**
     * Pages of the Explore menu, other than the pages ending with {@link #EXPLORE_PAGE_BROWSE_ID_SUFFIX},
     * such as Podcasts. Music, Live, Gaming, Sports, News, Fashion &amp; beauty and Learning are
     * channels of YouTube.
     */
    private static final Set<String> EXPLORE_PAGE_BROWSE_IDS = Set.of(
            MOVIES_PAGE_BROWSE_ID,
            "FEchannel_memberships",
            "FEhype_leaderboard",
            "UC-9-kyTW8ZkZNDHQJ6FgpwQ",
            "UC4R8DWoMoI7CAwX8_LjQHig",
            "UCOpNcN46UbXVtpKMrmU4Abg",
            "UCEgdi0XIXXZ-qJOFPf4JSKw",
            "UCYfdidRxbB8Qhf0Nx7ioOYw",
            "UCrpQ4p1Ql_hG8rKXIKM1MOQ",
            "UCtFRv9O2AHqOZjjynzrv-xg"
    );

    private static final String EXPLORE_PAGE_BROWSE_ID_SUFFIX = "_destination";

    private final String BROWSE_ID_CLIP = "FEclips";
    private final String BROWSE_ID_COURSES = "FEcourses_destination";
    private final String BROWSE_ID_HISTORY = "FEhistory";
    private final String BROWSE_ID_HOME = "FEwhat_to_watch";
    private final String BROWSE_ID_LIBRARY = "FElibrary";
    private final String BROWSE_ID_LIBRARY_PLAYLIST = "FEplaylist_aggregation";
    private final String BROWSE_ID_NEWS = "FEnews_destination";
    private final String BROWSE_ID_NOTIFICATION = "FEactivity";
    private final String BROWSE_ID_NOTIFICATION_INBOX = "FEnotifications_inbox";
    private final String BROWSE_ID_PLAYLIST = "VLPL";
    private final String BROWSE_ID_PODCASTS = "FEpodcasts_destination";
    private final String BROWSE_ID_PREMIUM = "SPunlimited";
    private final String BROWSE_ID_SUBSCRIPTION = "FEsubscriptions";

    private final String INLINE_EXPANSION_PATH = "inline_expansion";
    private final String FEED_VIDEO_PATH = "video_lockup_with_attachment";

    private final StringFilterGroup channelProfileSubscribeButton;
    private final ByteArrayFilterGroup channelProfileSubscribeButtonBuffer;
    private final ByteArrayFilterGroup buttonComponentBuffer;
    private final StringFilterGroup carouselShelves;
    private final StringFilterGroup forYouShelf;
    private final StringFilterGroup playables;
    private final StringFilterGroup chipBar;
    private final StringFilterGroup chipsShelf;
    private final StringFilterGroup compactChannel;
    private final StringFilterGroup compactChannelMusicBanner;
    private final ByteArrayFilterGroup youtubeMusicChannelLink;
    private final StringFilterGroup communityPosts;
    private final StringFilterGroup communityPostLockup;
    private final ByteArrayFilterGroup communityPostLockupBuffer;
    private final StringFilterGroup expandableCard;
    private final ByteArrayFilterGroup productCardBuffer;
    private final ByteArrayFilterGroup summaryCardBuffer;
    private final ByteArrayFilterGroup playablesBuffer;
    private final ByteArrayFilterGroup ticketShelfBuffer;
    private final StringFilterGroup inviteToMessageCard;
    private final ByteArrayFilterGroup inviteToMessageCardBuffer;
    // modified by lavinhoque33, 2026-10-16: Hide History shelf and subscribed channels bar names (ported from Morphe).
    private final ByteArrayFilterGroup historyShelfBuffer;
    private final StringFilterGroup subscribedChannelsBarName;
    private final StringFilterGroup liveStream;
    private final ByteArrayFilterGroup liveStreamBuffer;
    private final StringFilterGroup membersOnlyShelfHeader;
    private final ByteArrayFilterGroup membersOnlyShelfHeaderBuffer;
    private final StringFilterGroup membersOnlyVideo;
    private final ByteArrayFilterGroup membersOnlyVideoBuffer;
    private final StringFilterGroup membersOnlyGridCard;
    private final ByteArrayFilterGroup videoCardBuffer;
    private final StringFilterGroup videoLabels;
    private final StringFilterGroup videoMetadataLabels;
    private final ByteArrayFilterGroupList videoLabelsGroupList = new ByteArrayFilterGroupList();
    private final StringFilterGroup videoRecommendationLabels;

    private final Supplier<Stream<String>> knownBrowseId = () -> Stream.of(
            BROWSE_ID_HOME,
            BROWSE_ID_NOTIFICATION,
            BROWSE_ID_PLAYLIST
    );

    private final Supplier<Stream<String>> whitelistBrowseId = () -> Stream.of(
            BROWSE_ID_CLIP,
            BROWSE_ID_COURSES,
            BROWSE_ID_LIBRARY,
            BROWSE_ID_LIBRARY_PLAYLIST,
            MOVIES_PAGE_BROWSE_ID,
            BROWSE_ID_NEWS,
            BROWSE_ID_NOTIFICATION_INBOX,
            BROWSE_ID_PODCASTS,
            BROWSE_ID_PREMIUM
    );

    private final StringTrieSearch carouselShelfExceptions = new StringTrieSearch();

    private static final ByteArrayFilterGroup mixPlaylistsBufferExceptions = new ByteArrayFilterGroup(
            null,
            "cell_description_body",
            "channel_profile"
    );
    private static final ByteArrayFilterGroup mixPlaylistUrlBuffer = new ByteArrayFilterGroup(
            null,
            "?list=RD",
            "&list=RD"
    );

    public enum ExpandableCardStyle {
        SHOW_ALL,
        HIDE_PRODUCT_ONLY,
        HIDE_SUMMARY_ONLY,
        HIDE_PRODUCT_AND_SUMMARY,
        HIDE_ALL
    }

    public FeedComponentsFilter() {
        carouselShelfExceptions.addPattern("library_recent_shelf.");

        // Identifiers.

        chipsShelf = new StringFilterGroup(
                Settings.HIDE_CHIPS_SHELF,
                "chips_shelf"
        );

        communityPosts = new StringFilterGroup(null, HorizontalShelfHeader.COMMUNITY_POST_TEMPLATES);

        // New community posts use a shared lockup instead of a post-specific template.
        // The path names the actual template even when the conversion inherits a different identifier.
        communityPostLockup = new StringFilterGroup(null, "lockup.e");
        communityPostLockupBuffer = new ByteArrayFilterGroup(null, POST_HOME_BROWSE_ID);

        final StringFilterGroup expandableShelf = new StringFilterGroup(
                Settings.HIDE_EXPANDABLE_SHELF,
                "expandable_section"
        );

        final StringFilterGroup feedSearchBar = new StringFilterGroup(
                Settings.HIDE_FEED_SEARCH_BAR,
                "search_bar_entry_point"
        );

        final StringFilterGroup movieShelfIdentifier = new StringFilterGroup(
                Settings.HIDE_MOVIE_SHELF,
                "tvfilm_attachment"
        );

        final StringFilterGroup ticketShelfIdentifier = new StringFilterGroup(
                Settings.HIDE_TICKET_SHELF,
                "ticket_"
        );

        // The 'Invite others to message' card of the Messages section shown at the top of
        // the Notifications tab, wrapped in a linear layout and identified by a unique,
        // language independent buffer string.
        //
        // The 'Messages' shelf header above the card is deliberately not hidden: every
        // section header of the Notifications tab ('Messages', 'Notifications', 'Today',
        // 'This week', 'Older') uses the exact same identifier and an otherwise byte
        // identical buffer, and the title is localized by the server without an app string
        // resource, so there is no language independent way to match it.
        inviteToMessageCard = new StringFilterGroup(
                Settings.HIDE_INVITE_TO_MESSAGE_CARD,
                "linear_layout.e"
        );

        inviteToMessageCardBuffer = new ByteArrayFilterGroup(
                null,
                "connections_inbox_zero_state"
        );

        // Feed and search result items.
        liveStream = new StringFilterGroup(
                Settings.HIDE_LIVE_STREAMS,
                "video_lockup_with_attachment.e"
        );

        // Icon of the 'LIVE' thumbnail badge. Only videos that are live now have it,
        // past streams ('Streamed 2 months ago') do not.
        liveStreamBuffer = new ByteArrayFilterGroup(
                null,
                "yt_outline_live_black",
                "yt_outline_experimental_live_black"
        );

        // Feed, channel page and related video items. The feed cards of the newer layout are lockups,
        // the videos of the channel tabs are compact videos, and the videos of the shelves of
        // the channel home tab are grid videos.
        membersOnlyVideo = new StringFilterGroup(
                Settings.HIDE_MEMBERS_ONLY_VIDEOS,
                "compact_video.e",
                "grid_video_wrapper.e",
                "lockup.e",
                "video_lockup_with_attachment.e"
        );

        membersOnlyVideoBuffer = new ByteArrayFilterGroup(
                null,
                MEMBERS_ONLY_BADGE_ICON,
                MEMBERS_ONLY_BADGE_LEGACY_ICON
        );

        // The cards of a row of the grid layout of the channel Videos tab, which is shown on wide windows.
        // The row is one component that holds two or more cards, so only the card is hidden, never the row,
        // except for a row that ChannelGridReflow left without cards.
        membersOnlyGridCard = new StringFilterGroup(
                null, // Also on if only 'Hide watched videos' drops cards, so the setting is checked in the filter.
                MEMBERS_ONLY_GRID_ROW
        );

        videoCardBuffer = new ByteArrayFilterGroup(
                null,
                VIDEO_CARD_TEMPLATE
        );

        // Header of the 'Members-only videos' shelf of the channel home tab.
        membersOnlyShelfHeader = new StringFilterGroup(
                Settings.HIDE_MEMBERS_ONLY_VIDEOS,
                "shelf_header.e"
        );

        membersOnlyShelfHeaderBuffer = new ByteArrayFilterGroup(
                null,
                MEMBERS_ONLY_PLAYLIST_BROWSE_ID_PREFIX
        );

        addIdentifierCallbacks(
                chipsShelf,
                communityPosts,
                expandableShelf,
                feedSearchBar,
                movieShelfIdentifier,
                ticketShelfIdentifier,
                inviteToMessageCard,
                liveStream,
                membersOnlyShelfHeader,
                membersOnlyGridCard,
                membersOnlyVideo
        );

        // Paths.

        final StringFilterGroup albumCard = new StringFilterGroup(
                Settings.HIDE_ALBUM_CARDS,
                "browsy_bar",
                "official_card"
        );

        channelProfileSubscribeButton = new StringFilterGroup(
                Settings.HIDE_SUBSCRIBE_BUTTON_IN_CHANNEL_PAGE,
                "channel_action_buttons_phone.e"
        );
        channelProfileSubscribeButtonBuffer = new ByteArrayFilterGroup(
                null,
                "subscribe_button.e"
        );
        buttonComponentBuffer = new ByteArrayFilterGroup(
                null,
                "button.e"
        );

        compactChannel = new StringFilterGroup(
                Settings.HIDE_CHANNEL_BUTTONS,
                "compact_channel.e"
        );

        // With some device layouts, such as Automotive, the YouTube Music button of a channel
        // in the search results is a banner below the channel instead of a button of the channel.
        compactChannelMusicBanner = new StringFilterGroup(
                Settings.HIDE_CHANNEL_BUTTONS,
                "button_banner.e"
        );

        youtubeMusicChannelLink = new ByteArrayFilterGroup(
                null,
                "vnd.youtube.music://music.youtube.com/channel/"
        );

        final StringFilterGroup membersShelf = new StringFilterGroup(
                Settings.HIDE_MEMBERS_SHELF,
                "member_recognition_shelf"
        );

        final StringFilterGroup linksPreview = new StringFilterGroup(
                Settings.HIDE_LINKS_PREVIEW,
                "channel_header_links",
                "attribution.e" // new layout
        );

        expandableCard = new StringFilterGroup(
                null,
                INLINE_EXPANSION_PATH,
                "inline_expander",
                "expandable_metadata."
        );

        productCardBuffer = new ByteArrayFilterGroup(
                null,
                "gstatic.com/shopping"
        );

        summaryCardBuffer = new ByteArrayFilterGroup(
                null,
                "PAfeedback_genai"
        );

        final StringFilterGroup surveys = new StringFilterGroup(
                Settings.HIDE_SURVEYS,
                "in_feed_survey",
                "slimline_survey",
                "feed_nudge",
                "in_short_survey"
        );

        // It appears YouTube no longer uses this keyword.
        // Just in case, I won't remove this filter until 2025.
        forYouShelf = new StringFilterGroup(
                null,
                "mixed_content_shelf.e"
        );

        final StringFilterGroup imageShelf = new StringFilterGroup(
                Settings.HIDE_IMAGE_SHELF,
                "image_shelf"
        );

        final StringFilterGroup latestPosts = new StringFilterGroup(
                Settings.HIDE_LATEST_POSTS,
                "post_shelf"
        );

        final StringFilterGroup movieShelf = new StringFilterGroup(
                Settings.HIDE_MOVIE_SHELF,
                "compact_movie",
                "horizontal_movie_shelf",
                "movie_and_show_upsell_card",
                "compact_tvfilm_item",
                "offer_module"
        );

        final StringFilterGroup notifyMe = new StringFilterGroup(
                Settings.HIDE_NOTIFY_ME_BUTTON,
                "set_reminder_button"
        );

        playables = new StringFilterGroup(
                Settings.HIDE_PLAYABLES,
                "horizontal_gaming_shelf.e",
                "mini_game_card.e"
        );

        final StringFilterGroup subscribedChannelsBar = new StringFilterGroup(
                Settings.HIDE_SUBSCRIBED_CHANNELS_BAR,
                "subscriptions_channel_bar"
        );

        // modified by lavinhoque33, 2026-10-16: Hide channel names in subscribed channels bar (ported from Morphe).
        // The name under each channel avatar of the bar is the only text of the channel.
        subscribedChannelsBarName = new StringFilterGroup(
                Settings.HIDE_SUBSCRIBED_CHANNELS_BAR_NAMES,
                "subscriptions_channel_bar_channel.e"
        );

        final StringFilterGroup subscriptionsCategoryBar = new StringFilterGroup(
                Settings.HIDE_CATEGORY_BAR_IN_FEED,
                "subscriptions_chip_bar"
        );

        final StringFilterGroup subscriptionsSectionHeader = new StringFilterGroup(
                Settings.HIDE_SECTION_HEADER_IN_FEED,
                "subscriptions_section_header"
        );

        videoRecommendationLabels = new StringFilterGroup(
                Settings.HIDE_VIDEO_RECOMMENDATION_LABELS,
                "endorsement_header_footer."
        );

        videoLabels = new StringFilterGroup(
                null,
                "|badge.e"
        );
        // Labels such as 'Auto-dubbed' or 'Hyped' in the metadata of the feed cards of a newer A/B test.
        videoMetadataLabels = new StringFilterGroup(
                null,
                "content_metadata.e"
        );

        videoLabelsGroupList.addAll(
                new ByteArrayFilterGroup(
                        Settings.HIDE_AUTO_DUBBED_LABEL,
                        "yt_outline_person_radar",
                        "yt_outline_experimental_person_waves"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_HYPED_LABEL,
                        "yt_fill_star_shooting",
                        "yt_fill_experimental_hype"
                )
        );

        carouselShelves = new StringFilterGroup(
                null,
                "horizontal_video_shelf.",
                "horizontal_shelf.",
                "horizontal_shelf_slots.e",
                "horizontal_shelf_inline.",
                "horizontal_tile_shelf."
        );

        chipBar = new StringFilterGroup(
                null,
                "chip_bar"
        );

        final StringFilterGroup ticketShelfPath = new StringFilterGroup(
                Settings.HIDE_TICKET_SHELF,
                "ticket_horizontal_shelf",
                "ticket_shelf"
        );

        playablesBuffer = new ByteArrayFilterGroup(
                Settings.HIDE_PLAYABLES,
                "FEmini_app_destination"
        );

        ticketShelfBuffer = new ByteArrayFilterGroup(
                Settings.HIDE_TICKET_SHELF,
                "ticket_item"
        );

        // modified by lavinhoque33, 2026-10-16: Hide History shelf (ported from Morphe).
        // Browse id of the History page, opened by the header of the shelf.
        historyShelfBuffer = new ByteArrayFilterGroup(
                Settings.HIDE_HISTORY_SHELF,
                "FEhistory"
        );

        addPathCallbacks(
                albumCard,
                carouselShelves,
                channelProfileSubscribeButton,
                chipBar,
                compactChannel,
                compactChannelMusicBanner,
                communityPostLockup,
                expandableCard,
                forYouShelf,
                imageShelf,
                latestPosts,
                linksPreview,
                membersShelf,
                movieShelf,
                notifyMe,
                playables,
                subscribedChannelsBar,
                subscribedChannelsBarName,
                subscriptionsCategoryBar,
                subscriptionsSectionHeader,
                surveys,
                ticketShelfPath,
                videoLabels,
                videoMetadataLabels,
                videoRecommendationLabels
        );
    }

    /**
     * Injection point.
     * <p>
     * Called from a different place then the other filters.
     */
    public static boolean filterMixPlaylists(@Nullable final byte[] bytes) {
        try {
            if (!Settings.HIDE_MIX_PLAYLISTS.get()) {
                return false;
            }

            if (bytes == null) {
                Logger.printDebug(() -> "buffer is null");
                return false;
            }

            if (!mixPlaylistsBufferExceptions.check(bytes).isFiltered()
                    && mixPlaylistUrlBuffer.check(bytes).isFiltered()) {
                Logger.printDebug(() -> "Filtered mix playlist");
                return true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "filterMixPlaylists failure", ex);
        }

        return false;
    }

    private boolean hideCategoryBar(int contentIndex) {
        if (contentIndex != 0) {
            return false;
        }

        final boolean hideHistory = Settings.HIDE_CATEGORY_BAR_IN_HISTORY.get();
        final boolean hidePlaylist = Settings.HIDE_CATEGORY_BAR_IN_PLAYLIST.get();

        if (hideHistory && hidePlaylist) {
            return true;
        }

        if (!hideHistory && !hidePlaylist) {
            return false;
        }

        // Must check player type first, as search bar can be active behind the player.
        if (RootView.isPlayerActive()) {
            return false;
        }

        // Must check second, as search can be from any tab.
        if (RootView.isSearchBarActive()) {
            return false;
        }

        String browseId = RootView.getBrowseId();
        return (browseId.equals(BROWSE_ID_HISTORY) && hideHistory) || hidePlaylist;
    }

    private boolean hideMovieShelf(String path, Buffer buffer) {
        // The shelves on the Movies destination are its content, not recommendations.
        if (!Settings.HIDE_MOVIE_SHELF.get() || MOVIES_PAGE_BROWSE_ID.equals(browseId)) {
            return false;
        }

        byte[] bytes = buffer.get();
        return MOVIE_CARD_BUFFER.check(bytes).isFiltered()
                || (isElementRoot(path) && HorizontalShelfHeader.linksToMovieStorefront(bytes));
    }

    /**
     * Hides a whole shelf of community posts: the shelf of a channel, which opens the community page from its
     * header and has a 'Create a post' card, and the shelf 'Communities you may like', whose header has no link.
     * Hiding only the post cards leaves the header and the space of the shelf.
     */
    private boolean hideCommunitiesShelf(String path, Buffer buffer) {
        if (!Settings.HIDE_COMMUNITY_POSTS_SUBSCRIPTIONS.get()
                || !BROWSE_ID_SUBSCRIPTION.equals(browseId)
                || !isElementRoot(path)
                || RootView.isPlayerActive()
                || RootView.isSearchBarActive()) {
            return false;
        }

        final byte[] bytes = buffer.get();
        final boolean hide = HorizontalShelfHeader.linksToCommunities(bytes)
                || HorizontalShelfHeader.holdsCommunityPosts(bytes);
        if (hide) {
            Logger.printDebug(() -> "Hiding the community posts shelf: " + path);
        }

        return hide;
    }

    static final class HorizontalShelfHeader {
        /**
         * Templates of the community posts, which are the cards of a shelf of community posts.
         */
        static final String[] COMMUNITY_POST_TEMPLATES = {
                "images_post_responsive",
                "images_post_root",
                "images_post_slim",
                "options_post_responsive_root",
                "options_post_root",
                "poll_post_responsive_root",
                "poll_post_root",
                "post_base_wrapper",
                "post_responsive_root",
                "post_shelf_slim",
                "shared_post_responsive_root",
                "shared_post_root",
                "text_post_responsive_root",
                "text_post_root",
                "videos_post_responsive_root",
                "videos_post_root"
        };

        // Params for the Browse tab, not a series or curated collection within the Movies storefront.
        private static final String MOVIES_PAGE_BROWSE_TAB_PARAMS = "ogUCKAU%3D";
        private static final ByteArrayFilterGroup MOVIES_PAGE_BUFFER =
                new ByteArrayFilterGroup(null, MOVIES_PAGE_BROWSE_ID);
        private static final ByteArrayFilterGroup COMMUNITY_PAGE_BUFFER =
                new ByteArrayFilterGroup(null, COMMUNITY_PAGE_BROWSE_ID);
        private static final ByteArrayFilterGroup COMMUNITY_POSTS_BUFFER =
                new ByteArrayFilterGroup(null, COMMUNITY_POST_TEMPLATES, POST_HOME_BROWSE_ID.getBytes());

        private static final int[] HEADER_FIELDS = {
                Element.TYPE_FIELD_NUMBER,
                ElementType.COMPONENTTYPE_FIELD_NUMBER,
                ComponentType.MODEL_FIELD_NUMBER,
                ElementModel.HORIZONTALSHELFMODEL_FIELD_NUMBER,
                HorizontalShelfModel.DATA_FIELD_NUMBER,
                HorizontalShelfData.HEADER_FIELD_NUMBER
        };

        static boolean linksToMovieStorefront(byte[] bytes) {
            if (!MOVIES_PAGE_BUFFER.check(bytes).isFiltered()) return false;

            ShelfHeaderData header = readHeader(bytes);
            return header != null
                    && (opensMovieStorefront(header.getOnTap()) || opensMovieStorefront(header.getButton().getOnTap()));
        }

        /**
         * The buffer of the shelf holds the templates of its cards, so a shelf of community posts is found even if
         * its header has no link, such as the header 'Communities you may like'.
         */
        static boolean holdsCommunityPosts(byte[] bytes) {
            return COMMUNITY_POSTS_BUFFER.check(bytes).isFiltered();
        }

        static boolean linksToCommunities(byte[] bytes) {
            if (!COMMUNITY_PAGE_BUFFER.check(bytes).isFiltered()) return false;

            ShelfHeaderData header = readHeader(bytes);
            return header != null
                    && (opensCommunityPage(header.getOnTap()) || opensCommunityPage(header.getButton().getOnTap()));
        }

        private static BrowseEndpoint getBrowseEndpoint(InnertubeCommandHolder command) {
            return command.getInnertubeCommand().getBrowseEndpoint();
        }

        private static boolean opensCommunityPage(InnertubeCommandHolder command) {
            return COMMUNITY_PAGE_BROWSE_ID.equals(getBrowseEndpoint(command).getBrowseId());
        }

        private static boolean opensMovieStorefront(InnertubeCommandHolder command) {
            BrowseEndpoint endpoint = getBrowseEndpoint(command);
            String params = endpoint.getParams();
            return MOVIES_PAGE_BROWSE_ID.equals(endpoint.getBrowseId())
                    && (params.isEmpty() || MOVIES_PAGE_BROWSE_TAB_PARAMS.equals(params));
        }

        @Nullable
        private static ShelfHeaderData readHeader(byte[] bytes) {
            // Cards may link to the same destination. Inspect only the shelf's own header.
            CodedInputStream input = CodedInputStream.newInstance(bytes);
            try {
                for (int field : HEADER_FIELDS) {
                    if (!enterShelfMessage(input, field)) return null;
                }

                return ShelfHeaderData.parseFrom(input);
            } catch (IOException ignored) {
                return null;
            }
        }

        private static boolean enterShelfMessage(CodedInputStream input, int field) throws IOException {
            int wantedTag = (field << 3) | WireFormat.WIRETYPE_LENGTH_DELIMITED;
            for (int tag; (tag = input.readTag()) != 0; ) {
                if (tag == wantedTag) {
                    input.pushLimit(input.readRawVarint32());
                    return true;
                }

                if (!input.skipField(tag)) {
                    break;
                }
            }

            return false;
        }
    }

    private boolean hideShelves() {
        final boolean hideHomeAndOthers = Settings.HIDE_CAROUSEL_SHELF_HOME.get();
        final boolean hideSearch = Settings.HIDE_CAROUSEL_SHELF_SEARCH.get();
        final boolean hideSubscriptions = Settings.HIDE_CAROUSEL_SHELF_SUBSCRIPTIONS.get();

        if (!hideHomeAndOthers && !hideSearch && !hideSubscriptions) {
            return false;
        }

        // Must check player type first, as search bar can be active behind the player.
        if (RootView.isPlayerActive()) {
            return hideHomeAndOthers
                    && !EngagementPanel.isDescription()
                    && NavigationButton.getSelectedNavigationButton() != NavigationButton.LIBRARY;
        }

        // Must check second, as search can be from any tab.
        if (RootView.isSearchBarActive()) {
            return hideSearch;
        }

        final String currentBrowseId = browseId;
        // The fragment endpoint is updated before its shelves are filtered. The selected
        // navigation button and RootView browse id can still belong to the previous tab,
        // especially with the additional Watch later tab. Preserve Library shelves on first open.
        if (StringUtils.equalsAny(currentBrowseId, BROWSE_ID_LIBRARY, BROWSE_ID_LIBRARY_PLAYLIST)) {
            return false;
        }
        // The pages of the Explore menu show their videos in horizontal shelves, so hiding the shelves
        // left them empty (https://github.com/MorpheApp/morphe-patches/issues/1362).
        if (EXPLORE_PAGE_BROWSE_IDS.contains(currentBrowseId)
                || currentBrowseId.endsWith(EXPLORE_PAGE_BROWSE_ID_SUFFIX)) {
            return false;
        }

        NavigationButton selectedNavButton = NavigationButton.getSelectedNavigationButton();
        // Unknown tab, treat the same as home.
        if (selectedNavButton == null) {
            return hideHomeAndOthers;
        }

        String browseId = RootView.getBrowseId();
        // Fixes a very rare bug in home.
        if (selectedNavButton == NavigationButton.HOME
                && StringUtils.equalsAny(browseId, BROWSE_ID_LIBRARY, BROWSE_ID_NOTIFICATION_INBOX)) {
            return hideHomeAndOthers;
        }
        boolean isNotWhiteListBrowseId = whitelistBrowseId.get().noneMatch(browseId::equals);
        // Fixes a very rare bug in library.
        if (selectedNavButton == NavigationButton.LIBRARY) {
            return hideHomeAndOthers && isNotWhiteListBrowseId;
        }
        if (BROWSE_ID_SUBSCRIPTION.equals(browseId)) {
            return hideSubscriptions && isNotWhiteListBrowseId;
        }

        return hideHomeAndOthers && (knownBrowseId.get().anyMatch(browseId::equals) || isNotWhiteListBrowseId);
    }

    /**
     * The subscribe button can't be removed from the data of the page header like the other buttons,
     * as the header keeps its space. Hide the button and the container that wraps it instead.
     *
     * @param path         Path of an element of the channel page header action buttons.
     * @param buffer       Buffer of the element.
     * @param asciiStrings Texts of the buffer.
     */
    private boolean isChannelProfileSubscribeButtonHidden(CharSequence path, byte[] buffer,
                                                          BufferAsciiStrings asciiStrings) {
        if (!buttonComponentBuffer.check(buffer).isFiltered()) {
            // The spacers between the buttons are the elements without texts outside the buttons.
            return hideChannelProfileHeaderSpacers
                    && !StringUtils.contains(path, "button.e")
                    && asciiStrings.getStrings().isEmpty();
        }

        return isSingleButton(buffer) && channelProfileSubscribeButtonBuffer.check(buffer).isFiltered();
    }

    /**
     * Hiding only the content of a button leaves the button and the container that wraps it,
     * and their flex style keeps the space of the button and shrinks the other buttons.
     * The buffer of a container holds the buffers of all its children,
     * so the elements to hide are the ones that hold a single button.
     */
    private boolean isSingleButton(byte[] buffer) {
        FilterGroupResult button = buttonComponentBuffer.check(buffer);
        return button.isFiltered() && !buttonComponentBuffer.check(buffer,
                button.getMatchedIndex() + button.getMatchedLength()).isFiltered();
    }

    /**
     * Only the root lockup holds the whole item buffer. Its nested components share
     * a common icon list that also contains the LIVE badge, so checking them would
     * cause false positives.
     *
     * @return If the path is the root of a feed item: {@code identifier|hash|CellType|}.
     */
    private static boolean isLockupRoot(CharSequence path) {
        return StringUtils.endsWith(path, LOCKUP_ROOT_SUFFIX);
    }

    /**
     * @return If the path ends with the first cell of the element, which is its root:
     *         {@code identifier|CellType|}. Unlike {@link #isLockupRoot(CharSequence)}, the cells of
     *         the components nested in the element are not roots.
     */
    private static boolean isElementRoot(String path) {
        final int index = path.indexOf(LOCKUP_ROOT_SUFFIX);
        return index >= 0 && index + LOCKUP_ROOT_SUFFIX.length() == path.length();
    }

    /**
     * @return If the path is the first container below the root of the element:
     *         {@code identifier|CellType|ContainerType|}.
     */
    private static boolean isFirstContainer(String path) {
        final int index = path.indexOf(FIRST_CONTAINER_PATH);
        return index >= 0 && index + FIRST_CONTAINER_PATH.length() == path.length();
    }

    /**
     * The grid row of the channel Videos tab is converted once for each of its cards, with the buffer of the card,
     * and once for its container, with the buffers of all the cards. Hiding the container would also hide the
     * public cards next to the members only one, so only the buffer of a single card is checked.
     *
     * @return If the buffer is the one of a single video card that has the 'Members only' badge.
     */
    private boolean isMembersOnlyGridCard(byte[] buffer) {
        FilterGroupResult card = videoCardBuffer.check(buffer);
        if (!card.isFiltered()) {
            return false;
        }

        final boolean isSingleCard = !videoCardBuffer.check(buffer,
                card.getMatchedIndex() + card.getMatchedLength()).isFiltered();
        return isSingleCard && membersOnlyVideoBuffer.check(buffer).isFiltered();
    }

    private static boolean isPostLockupRoot(String path, int contentIndex) {
        if (contentIndex != 0 || !isLockupRoot(path)) {
            return false;
        }

        final int templateEnd = path.indexOf('|');
        final int hashEnd = path.length() - LOCKUP_ROOT_SUFFIX.length();
        return hashEnd > templateEnd + 1 && path.indexOf('|', templateEnd + 1) == hashEnd;
    }

    private boolean hideCommunityPosts(boolean postLockup) {
        final String currentBrowseId = browseId;
        if (PlayerType.getCurrent().isMaximizedOrFullscreen()) {
            if (postLockup) {
                // Related videos cover the page below the player, regardless of the selected tab.
                return Settings.HIDE_COMMUNITY_POSTS_HOME_RELATED_VIDEOS.get();
            }
        } else {
            // A standalone community or post page needs its body to load. Keep the legacy
            // channel override for the old templates, but do not extend it to these lockups.
            if (postLockup && (COMMUNITY_PAGE_BROWSE_ID.equals(currentBrowseId)
                    || POST_DETAIL_BROWSE_ID.equals(currentBrowseId))) {
                return false;
            }

            if (currentBrowseId.startsWith("UC") || COMMUNITY_PAGE_BROWSE_ID.equals(currentBrowseId)) {
                return Settings.HIDE_COMMUNITY_POSTS_CHANNEL.get();
            }
        }

        if (BROWSE_ID_SUBSCRIPTION.equals(currentBrowseId)
                || NavigationButton.getSelectedNavigationButton() == NavigationButton.SUBSCRIPTIONS) {
            return Settings.HIDE_COMMUNITY_POSTS_SUBSCRIPTIONS.get();
        }

        return Settings.HIDE_COMMUNITY_POSTS_HOME_RELATED_VIDEOS.get();
    }

    @Override
    public boolean isFilteredLazy(String path, String accessibility, String allValue, Buffer buffer,
                              StringFilterGroup matchedGroup, FilterContentType contentType, int contentIndex) {
        if (matchedGroup == channelProfileSubscribeButton) {
            byte[] bytes = buffer.get();
            return isChannelProfileSubscribeButtonHidden(path, bytes, new BufferAsciiStrings(bytes));
        }

        if (matchedGroup == chipBar) {
            return hideCategoryBar(contentIndex);
        }

        if (matchedGroup == chipsShelf) {
            return NavigationButton.getSelectedNavigationButton() != NavigationButton.LIBRARY;
        }

        if (matchedGroup == compactChannel) {
            return StringUtils.contains(path, "button.e");
        }

        if (matchedGroup == compactChannelMusicBanner) {
            return youtubeMusicChannelLink.check(buffer.get()).isFiltered();
        }

        if (matchedGroup == communityPosts) {
            return hideCommunityPosts(false);
        }

        if (matchedGroup == communityPostLockup) {
            // The root owns the post endpoint. Do not remove a carousel child or a regular lockup.
            return isPostLockupRoot(path, contentIndex)
                    && hideCommunityPosts(true)
                    && communityPostLockupBuffer.check(buffer.get()).isFiltered();
        }

        if (matchedGroup == expandableCard) {
            if (!path.startsWith(FEED_VIDEO_PATH)) {
                return false;
            }

            ExpandableCardStyle style = Settings.HIDE_EXPANDABLE_CARD.get();
            return switch (style) {
                case HIDE_ALL -> true;
                case HIDE_PRODUCT_ONLY -> productCardBuffer.check(buffer.get()).isFiltered();
                case HIDE_SUMMARY_ONLY -> summaryCardBuffer.check(buffer.get()).isFiltered();
                case HIDE_PRODUCT_AND_SUMMARY ->
                        productCardBuffer.check(buffer.get()).isFiltered()
                                || summaryCardBuffer.check(buffer.get()).isFiltered();
                default -> false;
            };
        }

        if (matchedGroup == playables) {
            return !("FEmini_app_destination".equals(browseId));
        }

        // Both shelf types need the page exemptions in hideShelves().
        if (matchedGroup == carouselShelves || matchedGroup == forYouShelf) {
            if (contentIndex == 0) {
                // modified by lavinhoque33, 2026-10-16: Hide History shelf (ported from Morphe).
                // The History page itself is never hidden, only its shelf in the You tab.
                return (!BROWSE_ID_HISTORY.equals(RootView.getBrowseId())
                        && historyShelfBuffer.check(buffer.get()).isFiltered())
                        || playablesBuffer.check(buffer.get()).isFiltered()
                        || ticketShelfBuffer.check(buffer.get()).isFiltered()
                        || hideMovieShelf(path, buffer)
                        || (matchedGroup == carouselShelves && hideCommunitiesShelf(path, buffer))
                        || (!carouselShelfExceptions.matches(path) && hideShelves());
            }
            return false;
        }

        if (matchedGroup == inviteToMessageCard) {
            // The identifier is generic and used all over the app.
            if (contentIndex != 0) {
                return false;
            }

            if (!inviteToMessageCardBuffer.check(buffer.get()).isFiltered()) {
                return false;
            }

            // Check the navigation button last and only after all buffer checks pass.
            return NavigationButton.getSelectedNavigationButton() == NavigationButton.NOTIFICATIONS;
        }

        if (matchedGroup == liveStream) {
            // Only check the whole lockup. The buffers of its nested components include
            // a shared list of icon names that also has the 'LIVE' badge icon.
            return isLockupRoot(path) && liveStreamBuffer.check(buffer.get()).isFiltered();
        }

        if (matchedGroup == membersOnlyShelfHeader) {
            // The title of the shelf is localized, so the shelf is found by the playlist it links to.
            return isElementRoot(path) && membersOnlyShelfHeaderBuffer.check(buffer.get()).isFiltered();
        }

        if (matchedGroup == membersOnlyVideo) {
            // The text of the badge is localized, so the video is found by the icon of the badge.
            // Only newer app versions have the icon in the root of the video, but all have it
            // in the first container below the root, which holds the whole video.
            return (isElementRoot(path) || isFirstContainer(path))
                    && membersOnlyVideoBuffer.check(buffer.get()).isFiltered();
        }

        if (matchedGroup == membersOnlyGridCard) {
            if (isElementRoot(path)) {
                // A row that lost all its cards when the grid was reflowed would be an empty row.
                return ChannelGridReflow.isEmptiedRow(buffer.get());
            }
            return Settings.HIDE_MEMBERS_ONLY_VIDEOS.get()
                    && isFirstContainer(path)
                    && isMembersOnlyGridCard(buffer.get());
        }

        // modified by lavinhoque33, 2026-10-16: Hide channel names in subscribed channels bar (ported from Morphe).
        if (matchedGroup == subscribedChannelsBarName) {
            return path.endsWith("|TextType|");
        }

        if (matchedGroup == videoLabels) {
            return ExtendedUtils.IS_20_31_OR_GREATER && videoLabelsGroupList.check(buffer.get()).isFiltered();
        }

        if (matchedGroup == videoMetadataLabels) {
            // Only the label itself, and not a larger part of the metadata that contains a label.
            return new BufferAsciiStrings(buffer.get()).getStrings().startsWith("badge.e")
                    && videoLabelsGroupList.check(buffer.get()).isFiltered();
        }

        if (matchedGroup == videoRecommendationLabels) {
            return NavigationBar.isSearchBarActive();
        }

        return true;
    }
    /**
     * Field numbers of the view models of the buttons, in the proto of the elements.
     */
    private static final int BUTTON_VIEW_MODEL_FIELD = 461054335;
    private static final int SUBSCRIBE_BUTTON_VIEW_MODEL_FIELD = 518912898;

    /**
     * Templates of the page headers. The You tab of YouTube 21.45 uses 'page_header_slim' for its pill header,
     * which a search for 'page_header.e' does not find.
     */
    private static final ByteArrayFilterGroup pageHeaderBuffer = new ByteArrayFilterGroup(
            null,
            "page_header.e",
            "page_header_slim.e"
    );

    /**
     * Ids of the page header buttons: the accessibility ids (such as 'id.sponsor_button'),
     * or the browse id of the Premium page.
     */
    private static final StringFilterGroup[] pageHeaderButtonIds = {
            new StringFilterGroup(
                    Settings.HIDE_GET_PREMIUM_BUTTON,
                    "SPunlimited"
            ),
            new StringFilterGroup(
                    Settings.HIDE_COMMUNITY_BUTTON,
                    "header_community_button"
            ),
            new StringFilterGroup(
                    Settings.HIDE_JOIN_BUTTON_IN_CHANNEL_PAGE,
                    "sponsor_button"
            ),
            new StringFilterGroup(
                    Settings.HIDE_STORE_BUTTON,
                    "header_store_button"
            )
    };
    private static final ByteArrayFilterGroupList pageHeaderButtonIdsBufferGroupList = new ByteArrayFilterGroupList();

    static {
        for (StringFilterGroup buttonId : pageHeaderButtonIds) {
            pageHeaderButtonIdsBufferGroupList.addAll(
                    new ByteArrayFilterGroup(buttonId.setting, buttonId.filters[0].toString())
            );
        }
    }

    /**
     * If the spacers between the channel page header buttons are hidden with the subscribe button.
     */
    private static volatile boolean hideChannelProfileHeaderSpacers;

    /**
     * Injection point.
     * Removes the hidden buttons from the data of the page header (You tab and channel page),
     * so the header lays out the other buttons without the empty space of the hidden buttons.
     */
    public static byte[] hidePageHeaderButtons(byte[] bytes) {
        try {
            if (!pageHeaderBuffer.check(bytes).isFiltered()) {
                return bytes;
            }

            hideChannelProfileHeaderSpacers = false;
            if (!Settings.HIDE_SUBSCRIBE_BUTTON_IN_CHANNEL_PAGE.get()
                    && !pageHeaderButtonIdsBufferGroupList.check(bytes).isFiltered()) {
                Logger.printDebug(() -> "Page header has no enabled button id, bytes: " + bytes.length);
                return bytes;
            }

            List<ProtoNode> element = ProtoNode.parse(bytes);
            if (element == null) {
                return bytes;
            }

            boolean modified = false;
            int removedButtons = 0;
            int visibleTotal = 0;
            for (List<ProtoNode> buttons : findButtonLists(element)) {
                int visibleButtons = 0;
                boolean hasHiddenSubscribeButton = false;

                for (ProtoNode button : new ArrayList<>(buttons)) {
                    List<ProtoNode> fields = button.children;
                    if (fields == null) {
                        continue;
                    }

                    if (ProtoNode.field(fields, SUBSCRIBE_BUTTON_VIEW_MODEL_FIELD) != null) {
                        // The header keeps the space of the subscribe button if it's removed,
                        // so it's hidden by the Litho filter.
                        hasHiddenSubscribeButton = Settings.HIDE_SUBSCRIBE_BUTTON_IN_CHANNEL_PAGE.get();
                    } else {
                        if (ProtoNode.field(fields, BUTTON_VIEW_MODEL_FIELD) != null) {
                            if (isPageHeaderButtonHidden(fields)) {
                                Logger.printDebug(() -> "Page header button removed: " + ProtoNode.texts(fields));
                                button.remove();
                                modified = true;
                                removedButtons++;
                            } else {
                                Logger.printDebug(() -> "Page header button kept: " + ProtoNode.texts(fields));
                                visibleButtons++;
                            }
                        }
                    }
                }

                visibleTotal += visibleButtons;
                if (hasHiddenSubscribeButton) {
                    // The spacers are only needed with 2 or more visible buttons.
                    hideChannelProfileHeaderSpacers = visibleButtons < 2;
                }
            }

            final int removed = removedButtons;
            final int visible = visibleTotal;
            Logger.printDebug(() -> "Page header buttons removed: " + removed + ", kept: " + visible);
            return modified ? ProtoNode.write(element) : bytes;
        } catch (Exception ex) {
            Logger.printException(() -> "hidePageHeaderButtons failure", ex);
        }

        return bytes;
    }

    /**
     * @return The fields of the messages that hold the buttons,
     *         except the ones inside the buttons (such as menus).
     */
    private static List<List<ProtoNode>> findButtonLists(List<ProtoNode> element) {
        List<ProtoNode> buttonLists = new ArrayList<>();
        for (ProtoNode buttonViewModel : ProtoNode.findMessages(element, BUTTON_VIEW_MODEL_FIELD)) {
            ProtoNode button = buttonViewModel.getParent();
            ProtoNode buttons = button == null ? null : button.getParent();
            if (buttons != null && !buttonLists.contains(buttons)) {
                buttonLists.add(buttons);
            }
        }

        List<List<ProtoNode>> outerButtonLists = new ArrayList<>(buttonLists.size());
        for (ProtoNode buttons : buttonLists) {
            ProtoNode ancestor = buttons.getParent();
            while (ancestor != null && !buttonLists.contains(ancestor)) {
                ancestor = ancestor.getParent();
            }
            List<ProtoNode> fields = buttons.children;
            if (ancestor == null && fields != null) {
                outerButtonLists.add(fields);
            }
        }

        return outerButtonLists;
    }

    /**
     * @return If the button has the id of a hidden button, as the full text or after the id prefix.
     */
    private static boolean isPageHeaderButtonHidden(List<ProtoNode> button) {
        for (ProtoNode text : ProtoNode.textNodes(button)) {
            String value = text.getText();
            for (StringFilterGroup buttonId : pageHeaderButtonIds) {
                String id = buttonId.filters[0].toString();
                if (buttonId.isEnabled() && value.endsWith(id)
                        && (value.length() == id.length() || value.charAt(value.length() - id.length() - 1) == '.')) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Field numbers of the chips in the channel filter bar element,
     * and of the fields of a chip: its id and its text.
     */
    private static final int[] CHANNEL_CHIP_PATH = {37117, 1, 2222};
    private static final int CHANNEL_CHIP_ID_FIELD = 1;
    private static final int CHANNEL_CHIP_TEXT_FIELD = 7;
    private static final int CHANNEL_CHIP_TEXT_MODEL_FIELD = 515398970;
    private static final int CHANNEL_CHIP_TEXT_LABEL_FIELD = 1;

    private static final ByteArrayFilterGroup channelChipBarBuffer = new ByteArrayFilterGroup(
            null,
            "channels_chip_bar.e"
    );

    private static final ByteArrayFilterGroup membersOnlyChipIdBuffer = new ByteArrayFilterGroup(
            null,
            MEMBERS_ONLY_CHIP_ID
    );

    /**
     * Injection point.
     * Removes the 'Members only' chip from the data of the channel filter bar, so the filter bar lays out
     * the other chips without the empty space of the hidden chip. The chip would only show
     * an empty list when the members only videos are hidden.
     */
    public static byte[] hideMembersOnlyChip(byte[] bytes) {
        try {
            if (!Settings.HIDE_MEMBERS_ONLY_VIDEOS.get()
                    || !channelChipBarBuffer.check(bytes).isFiltered()
                    || !membersOnlyChipIdBuffer.check(bytes).isFiltered()) {
                return bytes;
            }

            List<ProtoNode> element = ProtoNode.parse(bytes);
            if (element == null) {
                return bytes;
            }

            ProtoNode membersOnlyItem = findMembersOnlyChipItem(element);
            if (membersOnlyItem == null) {
                return bytes;
            }

            membersOnlyItem.remove();
            Logger.printDebug(() -> "Removed 'Members only' chip");

            return ProtoNode.write(element);
        } catch (Exception ex) {
            Logger.printException(() -> "hideMembersOnlyChip failure", ex);
        }

        return bytes;
    }

    /**
     * @return The labels of the chips of a channel filter bar element, such as "Latest" and "Popular".
     *         The chip views have their label as the content description.
     */
    public static List<String> getChannelChipLabels(byte[] bytes) {
        List<String> labels = new ArrayList<>();
        List<ProtoNode> element = ProtoNode.parse(bytes);
        if (element == null) {
            return labels;
        }

        for (ProtoNode chip : ProtoNode.findMessages(element, CHANNEL_CHIP_PATH)) {
            ProtoNode labelField = ProtoNode.field(ProtoNode.message(chip.children,
                    CHANNEL_CHIP_TEXT_FIELD, CHANNEL_CHIP_TEXT_MODEL_FIELD), CHANNEL_CHIP_TEXT_LABEL_FIELD);
            String label = labelField == null ? null : labelField.decodeText();
            if (label != null && !label.isEmpty()) {
                labels.add(label);
            }
        }
        return labels;
    }

    /**
     * @return The list item of the 'Members only' chip, which holds only the chip,
     *         or null if the filter bar has no such chip.
     */
    @Nullable
    private static ProtoNode findMembersOnlyChipItem(List<ProtoNode> element) {
        for (ProtoNode chip : ProtoNode.findMessages(element, CHANNEL_CHIP_PATH)) {
            ProtoNode id = ProtoNode.field(chip.children, CHANNEL_CHIP_ID_FIELD);
            if (id != null && MEMBERS_ONLY_CHIP_ID.equals(id.decodeText())) {
                return chip.getParent();
            }
        }

        return null;
    }

}
