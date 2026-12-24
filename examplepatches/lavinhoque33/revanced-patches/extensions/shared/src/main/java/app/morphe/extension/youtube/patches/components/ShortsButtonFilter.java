/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.youtube.patches.components;

import static app.morphe.extension.youtube.utils.ExtendedUtils.IS_20_22_OR_GREATER;

import org.apache.commons.lang3.StringUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.protobuf.MessageLite;
import java.util.List;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;
import app.morphe.extension.shared.utils.Logger;






import app.morphe.extension.shared.patches.components.ByteArrayFilterGroup;
import app.morphe.extension.shared.patches.components.ByteArrayFilterGroupList;
import app.morphe.extension.shared.patches.components.LazyBufferFilter;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.patches.components.StringFilterGroupList;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.ShortsPlayerState;

@SuppressWarnings({"deprecation", "unused"})
public final class ShortsButtonFilter extends LazyBufferFilter {
    private static volatile boolean shortShowsBottomActionBar;

    /**
     * Injection point, immediately before reading the Shorts page's navigation mode.
     */
    public static void setReelWatchConfig(@Nullable MessageLite config) {
        boolean showsBottomActionBar = false;
        if (Settings.HIDE_SHORTS_PREVIEW_COMMENT.get() && config != null) {
            try {
                List<ProtoNode> fields = ProtoNode.parse(config.toByteArray());
                if (fields != null) {
                    // Field 8 holds the bottom bar; its field 1 enables it.
                    ProtoNode enabled = ProtoNode.field(ProtoNode.message(fields, 8), 1);
                    showsBottomActionBar = enabled != null && Long.valueOf(1).equals(enabled.getVarint());
                }
            } catch (Exception ex) {
                Logger.printException(() -> "setReelWatchConfig failure", ex);
            }
        }
        shortShowsBottomActionBar = showsBottomActionBar;
    }

    /**
     * Keeps navigation below channel Shorts when their replacement comment bar is hidden.
     * Modes: 1 shows navigation, 2 hides it, 3 hides it when the Short fits without it.
     */
    public static int getNavigationBarMode(int original) {
        return shortShowsBottomActionBar && (original == 2 || original == 3) ? 1 : original;
    }

    private static boolean hasVisibleBottomAction(View view) {
        if (view.getVisibility() != View.VISIBLE) {
            return false;
        }
        if (view instanceof ComponentHost host) {
            TextContent text = host.getTextContent();
            if (text != null && !text.getTextItems().isEmpty()) {
                return true;
            }
        } else if (!(view instanceof ViewGroup)) {
            return true;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                if (hasVisibleBottomAction(group.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Injection point. A filtered bottom bar leaves an empty Litho host with its original height.
     */
    public static void hideEmptyBottomActionBar(View container) {
        if (!Settings.HIDE_SHORTS_PREVIEW_COMMENT.get() || container == null) {
            return;
        }

        ViewTreeObserver.OnPreDrawListener listener = () -> {
            try {
                if (container.getVisibility() == View.VISIBLE && !hasVisibleBottomAction(container)) {
                    container.setVisibility(View.GONE);
                    return false;
                }
            } catch (Exception ex) {
                Logger.printException(() -> "Bottom action bar check failure", ex);
            }
            return true;
        };
        container.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(@NonNull View view) {
                view.getViewTreeObserver().addOnPreDrawListener(listener);
            }

            @Override
            public void onViewDetachedFromWindow(@NonNull View view) {
                view.getViewTreeObserver().removeOnPreDrawListener(listener);
            }
        });
        if (container.isAttachedToWindow()) {
            container.getViewTreeObserver().addOnPreDrawListener(listener);
        }
    }

    private static final String REEL_CHANNEL_BAR_PATH = "reel_channel_bar.";
    private static final String REEL_LIVE_HEADER_PATH = "immersive_live_header.";
    /**
     * For paid promotion label and subscribe button that appears in the channel bar.
     */
    private static final String REEL_METAPANEL_PATH = "reel_metapanel.e";
    private static final String REEL_PLAYER_OVERLAY_PATH = "reel_player_overlay.e";

    private static final String SHORTS_PAUSED_STATE_BUTTON_PATH = "|ScrollableContainerType|ContainerType|button.e";

    /**
     * YouTube 21 shows each button of the paused state as its own element, a direct child of the scrolling
     * carousel that holds the row. The path of such a button ends with the carousel's scroller. The path of
     * the carousel itself and of the elements inside a button does not. The scroller path is also the path of
     * one more element, whose buffer holds every button: see {@link #holdsOnePausedStateButton(byte[])}.
     */
    private static final String SHORTS_PAUSED_STATE_CAROUSEL_PATH = "|reel_carousel.";
    private static final String SHORTS_PAUSED_STATE_SCROLLER_PATH_END = "|ScrollableContainerType|";

    private final StringFilterGroup autoDubbedLabel;
    private final StringFilterGroup subscribeButton;
    private final StringFilterGroup joinButton;
    private final StringFilterGroup pausedOverlayButtons;
    private final StringFilterGroup lensPausedState;
    private final StringFilterGroup metaPanelButton;
    private final ByteArrayFilterGroupList pausedOverlayButtonsGroupList = new ByteArrayFilterGroupList();
    private final ByteArrayFilterGroup pausedStateButtonElement = new ByteArrayFilterGroup(null, "button.e");

    private final StringFilterGroup suggestedAction;
    private final ByteArrayFilterGroupList suggestedActionsGroupList = new ByteArrayFilterGroupList();

    private final StringFilterGroup actionButton;
    private final ByteArrayFilterGroupList videoActionButtonGroupList = new ByteArrayFilterGroupList();
    private final StringFilterGroup shortsActionBar;
    private final StringFilterGroup shortsActionButton;
    private final StringFilterGroupList shortsActionButtonGroupList = new StringFilterGroupList();

    private final ByteArrayFilterGroup useThisSoundButton = new ByteArrayFilterGroup(
            Settings.HIDE_SHORTS_USE_THIS_SOUND_BUTTON,
            "yt_outline_experimental_camera_",
            "yt_outline_camera"
    );

    public ShortsButtonFilter() {
        StringFilterGroup floatingButton = new StringFilterGroup(
                Settings.HIDE_SHORTS_FLOATING_BUTTON,
                "floating_action_button"
        );

        addIdentifierCallbacks(floatingButton);

        pausedOverlayButtons = new StringFilterGroup(
                null,
                "shorts_paused_state"
        );

        // Newer versions show the Lens button as its own pill above the pause button.
        lensPausedState = new StringFilterGroup(
                null,
                "lens_paused_state"
        );

        StringFilterGroup channelBar = new StringFilterGroup(
                Settings.HIDE_SHORTS_CHANNEL_BAR,
                REEL_CHANNEL_BAR_PATH
        );

        StringFilterGroup videoLinkLabel = new StringFilterGroup(
                Settings.HIDE_SHORTS_VIDEO_LINK_LABEL,
                "reel_multi_format_link"
        );

        StringFilterGroup videoTitle = new StringFilterGroup(
                Settings.HIDE_SHORTS_VIDEO_TITLE,
                "shorts_video_title_item"
        );

        StringFilterGroup reelSoundMetadata = new StringFilterGroup(
                Settings.HIDE_SHORTS_SOUND_METADATA_LABEL,
                "reel_sound_metadata"
        );

        StringFilterGroup soundButton = new StringFilterGroup(
                Settings.HIDE_SHORTS_SOUND_BUTTON,
                "reel_pivot_button"
        );

        StringFilterGroup infoPanel = new StringFilterGroup(
                Settings.HIDE_SHORTS_INFO_PANEL,
                "shorts_info_panel_overview"
        );

        StringFilterGroup stickers = new StringFilterGroup(
                Settings.HIDE_SHORTS_STICKERS,
                "stickers_layer.",
                "product_sticker."
        );

        StringFilterGroup liveHeader = new StringFilterGroup(
                Settings.HIDE_SHORTS_LIVE_HEADER,
                "immersive_live_header"
        );

        StringFilterGroup livePreview = new StringFilterGroup(
                Settings.HIDE_SHORTS_LIVE_PREVIEW,
                // Can be removed in the future if a way to disable live Shorts is found.
                "live_preview_page_vm."
        );

        StringFilterGroup previewComment = new StringFilterGroup(
                Settings.HIDE_SHORTS_PREVIEW_COMMENT,
                // Comment box preview that appears on Shorts.
                "participation_bar."
        );

        StringFilterGroup shortsCommentsPanel = new StringFilterGroup(
                Settings.HIDE_SHORTS_COMMENTS_PANEL,
                "participation_composer"
        );

        StringFilterGroup likeButton = new StringFilterGroup(
                Settings.HIDE_SHORTS_LIKE_BUTTON,
                "shorts_like_button.",
                "reel_like_button.",
                "reel_like_toggled_button."
        );

        StringFilterGroup saveButton = new StringFilterGroup(
                Settings.HIDE_SHORTS_SAVE_BUTTON,
                "reel_save_button.e"
        );

        autoDubbedLabel = new StringFilterGroup(
                Settings.HIDE_SHORTS_AUTO_DUBBED_LABEL,
                "badge."
        );

        metaPanelButton = new StringFilterGroup(
                null,
                "|ContainerType|button."
        );

        joinButton = new StringFilterGroup(
                Settings.HIDE_SHORTS_JOIN_BUTTON,
                "sponsor_button"
        );

        subscribeButton = new StringFilterGroup(
                Settings.HIDE_SHORTS_SUBSCRIBE_BUTTON,
                "subscribe_button"
        );

        actionButton = new StringFilterGroup(
                null,
                "reel_action_button.",
                "shorts_video_action_button."
        );

        StringFilterGroup likeFountain = new StringFilterGroup(
                Settings.DISABLE_SHORTS_LIKE_BUTTON_FOUNTAIN_ANIMATION,
                "like_fountain."
        );

        shortsActionBar = new StringFilterGroup(
                null,
                "shorts_action_bar.",
                "reel_action_bar."
        );

        shortsActionButton = new StringFilterGroup(
                null,
                // Can be any of:
                // button.eml
                // shorts_video_action_button.eml
                // reel_action_button.eml
                // reel_pivot_button.eml
                "button.",
                "shorts_video_action_button.",
                "reel_action_button.",
                "reel_pivot_button."
        );

        suggestedAction = new StringFilterGroup(
                null,
                "suggested_action.e",
                "suggested_action_inner."
        );

        if (IS_20_22_OR_GREATER) {
            addPathCallbacks(
                    suggestedAction, joinButton, subscribeButton, metaPanelButton,
                    pausedOverlayButtons, lensPausedState, autoDubbedLabel, channelBar, videoLinkLabel,
                    videoTitle, reelSoundMetadata, infoPanel, liveHeader, livePreview,
                    previewComment, soundButton, stickers, likeButton, saveButton, shortsCommentsPanel,
                    likeFountain, shortsActionBar
            );
        } else {
            addPathCallbacks(
                    suggestedAction, actionButton, joinButton, subscribeButton, metaPanelButton,
                    pausedOverlayButtons, lensPausedState, autoDubbedLabel, channelBar, videoLinkLabel,
                    videoTitle, reelSoundMetadata, infoPanel, liveHeader, livePreview,
                    previewComment, soundButton, stickers, likeButton, saveButton, shortsCommentsPanel,
                    likeFountain, shortsActionBar
            );
        }

        //
        // Action buttons
        //
        if (!IS_20_22_OR_GREATER) {
            videoActionButtonGroupList.addAll(
                    new ByteArrayFilterGroup(
                            Settings.HIDE_SHORTS_COMMENTS_BUTTON,
                            "ic_right_comment",
                            "reel_comment_button",
                            "youtube_shorts_comment_outline"
                    ),
                    new ByteArrayFilterGroup(
                            Settings.HIDE_SHORTS_SHARE_BUTTON,
                            "ic_right_share",
                            "reel_share_button",
                            "youtube_shorts_share_outline"
                    ),
                    new ByteArrayFilterGroup(
                            Settings.HIDE_SHORTS_REMIX_BUTTON,
                            "ic_remix_filled",
                            "reel_remix_button",
                            "youtube_shorts_remix_outline"
                    ),
                    new ByteArrayFilterGroup(
                            Settings.DISABLE_SHORTS_LIKE_BUTTON_FOUNTAIN_ANIMATION,
                            "shorts_like_fountain"
                    )
            );
        }

        shortsActionButtonGroupList.addAll(
                new StringFilterGroup(
                        Settings.HIDE_SHORTS_COMMENTS_BUTTON,
                        "id.reel_comment_button"
                ),
                new StringFilterGroup(
                        Settings.HIDE_SHORTS_SHARE_BUTTON,
                        "id.reel_share_button"
                ),
                new StringFilterGroup(
                        Settings.HIDE_SHORTS_REMIX_BUTTON,
                        "id.reel_remix_button"
                )
        );

        //
        // Paused overlay buttons.
        //
        pausedOverlayButtonsGroupList.addAll(
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_TRENDS_BUTTON,
                        "id.ui.shorts_paused_state.trends_button",
                        "yt_outline_experimental_trending_",
                        "yt_outline_fire_"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_SHOPPING_BUTTON,
                        "yt_outline_experimental_bag_",
                        "yt_outline_bag_"
                ),
                // Lens is hidden by itself, independent of the setting that hides all paused overlay buttons.
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_LENS_BUTTON,
                        "id.ui.shorts_paused_state.lens_button",
                        "yt_outline_google_lens_",
                        "yt_outline_experimental_google_lens_",
                        "yt_outline_lens_"
                )
        );

        //
        // Suggested actions.
        //
        suggestedActionsGroupList.addAll(
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_TAGGED_PRODUCTS,
                        // This panel command is shared with regular video product cards.
                        "PAproduct_listZ"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_PREVIEW_COMMENT,
                        // Preview comment that can popup while a Short is playing.
                        // Uses no bundled icons, and instead the users profile photo is shown.
                        "shorts-comments-panel"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_SHOP_BUTTON,
                        "yt_outline_experimental_bag_",
                        "yt_outline_bag_"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_LOCATION_BUTTON,
                        "yt_outline_experimental_location_point_",
                        "yt_outline_location_point_"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_SAVE_MUSIC_BUTTON,
                        "yt_outline_experimental_list_add_",
                        "yt_outline_list_add_",
                        "yt_outline_experimental_bookmark_",
                        "yt_outline_bookmark_"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_SEARCH_SUGGESTIONS_BUTTON,
                        "yt_outline_experimental_search_",
                        "yt_outline_search_"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_BUY_SUPER_THANKS_BUTTON,
                        "yt_outline_experimental_dollar_sign_heart_",
                        "yt_outline_dollar_sign_heart_"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_USE_THIS_TEMPLATE_BUTTON,
                        "yt_outline_experimental_template_add",
                        "yt_outline_template_add"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_GREEN_SCREEN_BUTTON,
                        "greenscreen_temp",
                        "shorts_green_screen"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_HASHTAG_BUTTON,
                        "yt_outline_experimental_hashtag_",
                        "yt_outline_hashtag"
                ),
                new ByteArrayFilterGroup(
                        Settings.HIDE_SHORTS_NEW_POSTS_BUTTON,
                        "yt_outline_experimental_box_pencil",
                        "yt_outline_box_pencil"
                ),
                useThisSoundButton
        );
        instance = this;
    }

    private static volatile ShortsButtonFilter instance;
    private static final int[] OVERLAY = {1, 168777401, 5, 413471385, 1, 2041};
    private static final ByteArrayFilterGroup paidLabel = new ByteArrayFilterGroup(
            Settings.HIDE_PAID_PROMOTION_LABEL, "/youtube?p=ppp");

    /** RenderNext does not pass individual overlay controls to the Litho filters. */
    public static byte[] hidePlayerOverlayComponents(byte[] bytes) {
        ShortsButtonFilter filter = instance;
        if (filter == null || bytes == null || bytes.length == 0
                || !FeedVideoCardsPatch.getElementText(bytes).contains(REEL_PLAYER_OVERLAY_PATH)) return bytes;
        try {
            List<ProtoNode> element = ProtoNode.parseShallow(bytes);
            if (element == null) return bytes;
            ProtoNode nativeFlag = ProtoNode.field(element, 15);
            if (nativeFlag == null || !Long.valueOf(1).equals(nativeFlag.getVarint())) return bytes;
            List<ProtoNode> overlay = fields(element, OVERLAY);
            if (overlay.isEmpty()) return bytes;
            filter.filterItems(fields(overlay, 1, 1198), false);
            filter.filterItems(fields(overlay, 3, 1092), true);
            ProtoNode panel = ProtoNode.field(overlay, 2);
            if (panel != null && Settings.HIDE_SHORTS_INFO_PANEL.get()
                    && ProtoNode.field(panel.parseChildren(), 457100856) != null) panel.remove();
            return ProtoNode.isModified(element) ? ProtoNode.write(element) : bytes;
        } catch (java.io.IOException ex) {
            Logger.printException(() -> "Could not rewrite the Shorts player overlay", ex);
            return bytes;
        }
    }

    private static List<ProtoNode> fields(List<ProtoNode> nodes, int... path) {
        for (int number : path) {
            ProtoNode field = ProtoNode.field(nodes, number);
            if (field == null) return List.of();
            nodes = field.parseChildren();
        }
        return nodes;
    }

    private void filterItems(List<ProtoNode> items, boolean actionBar) {
        for (int i = items.size() - 1; i >= 0; i--) {
            ProtoNode item = items.get(i);
            if (item.getFieldNumber() != 1) continue;
            List<ProtoNode> model = item.parseChildren();
            if (actionBar ? hideAction(model) : hideMetadata(item, model)) item.remove();
        }
    }

    private boolean hideAction(List<ProtoNode> model) {
        if (ProtoNode.field(model, 484585818) != null) return Settings.HIDE_SHORTS_LIKE_BUTTON.get();
        if (ProtoNode.field(model, 479644279) != null) return Settings.HIDE_SHORTS_SAVE_BUTTON.get();
        if (ProtoNode.field(model, 462463609) != null) return Settings.HIDE_SHORTS_SOUND_BUTTON.get();
        ProtoNode id = ProtoNode.field(fields(model, 461054335), 17);
        return id != null && id.isLengthDelimited() && shortsActionButtonGroupList.check(id.decodeUtf8()).isFiltered();
    }

    private boolean hideMetadata(ProtoNode item, List<ProtoNode> model) {
        ProtoNode channel = ProtoNode.field(model, 1213);
        if (channel != null) {
            if (Settings.HIDE_SHORTS_CHANNEL_BAR.get()) return true;
            List<ProtoNode> bar = channel.parseChildren();
            ProtoNode subscribe = ProtoNode.field(bar, 3);
            if (subscribe != null && Settings.HIDE_SHORTS_SUBSCRIBE_BUTTON.get()) subscribe.remove();
            ProtoNode join = ProtoNode.field(bar, 4);
            if (join != null && Settings.HIDE_SHORTS_JOIN_BUTTON.get()) join.remove();
            return false;
        }
        if (ProtoNode.field(model, 1080) != null) return Settings.HIDE_SHORTS_VIDEO_TITLE.get();
        if (ProtoNode.field(model, 1147) != null) return Settings.HIDE_SHORTS_AUTO_DUBBED_LABEL.get();
        if (ProtoNode.field(model, 1478) != null) return Settings.HIDE_SHORTS_STICKERS.get();
        if (ProtoNode.field(model, 2225) != null || ProtoNode.field(model, 15346) != null) {
            return Settings.HIDE_PAID_PROMOTION_LABEL.get();
        }
        if (ProtoNode.field(model, 37040) != null) return Settings.HIDE_SHORTS_PREVIEW_COMMENT.get();
        if (ProtoNode.field(model, 1209) != null || ProtoNode.field(model, 461054335) != null) {
            return isEverySuggestedActionFilterEnabled()
                    || suggestedActionsGroupList.check(item.getPayload()).isFiltered();
        }
        ProtoNode carousel = ProtoNode.field(model, 2252);
        if (carousel == null) return false;
        List<ProtoNode> labels = carousel.parseChildren();
        int removed = 0;
        int remaining = 0;
        for (int i = labels.size() - 1; i >= 0; i--) {
            ProtoNode label = labels.get(i);
            if (label.getFieldNumber() != 1 || !label.isLengthDelimited()) continue;
            byte[] payload = label.getPayload();
            if (suggestedActionsGroupList.check(payload).isFiltered() || paidLabel.check(payload).isFiltered()) {
                label.remove();
                removed++;
            } else remaining++;
        }
        return removed > 0 && remaining == 0;
    }

    private boolean hideSuggestedAction(String path, Buffer buffer) {
        // A reel can be built before its player attaches. Standalone suggested actions, however,
        // also appear under regular videos and are only Shorts controls while that player is open.
        if (ShortsPlayerState.getCurrent().isClosed()
                && !StringUtils.startsWithAny(path, "reel_", "shorts_", REEL_LIVE_HEADER_PATH)) {
            return false;
        }
        return isEverySuggestedActionFilterEnabled() || suggestedActionsGroupList.check(buffer.get()).isFiltered();
    }

    private boolean isEverySuggestedActionFilterEnabled() {
        for (ByteArrayFilterGroup group : suggestedActionsGroupList)
            if (!group.isEnabled()) return false;

        return true;
    }

    private boolean isActionBarButtonFiltered(String path, String buttonIdentity) {
        return shortsActionButton.check(path).isFiltered()
                && shortsActionButtonGroupList.check(buttonIdentity).isFiltered();
    }

    /**
     * The Lens pill above the pause button is one element, so no buffer or path check is needed.
     */
    private static boolean isLensPausedStateFiltered() {
        return Settings.HIDE_SHORTS_LENS_BUTTON.get() || Settings.HIDE_SHORTS_PAUSED_OVERLAY_BUTTONS.get();
    }

    private static boolean isPausedStateScrollerPath(String path) {
        return StringUtils.contains(path, SHORTS_PAUSED_STATE_CAROUSEL_PATH)
                && StringUtils.endsWith(path, SHORTS_PAUSED_STATE_SCROLLER_PATH_END);
    }

    /**
     * One element of the scroller holds the buffer of every button, and filtering it hides the whole row.
     * Only the buffer of a single button, which has one button element, is searched.
     */
    private boolean holdsOnePausedStateButton(byte[] bytes) {
        int first = pausedStateButtonElement.check(bytes).getMatchedIndex();

        return first >= 0 && pausedStateButtonElement.check(bytes, first + 1).getMatchedIndex() < 0;
    }

    private boolean isPausedStateFiltered(String path, Buffer buffer) {
        if (Settings.HIDE_SHORTS_PAUSED_OVERLAY_BUTTONS.get()) {
            return true;
        }

        if (StringUtils.contains(path, SHORTS_PAUSED_STATE_BUTTON_PATH)) {
            return pausedOverlayButtonsGroupList.check(buffer.get()).isFiltered();
        }

        // The elements inside a button are already covered by the button.
        if (!isPausedStateScrollerPath(path)) {
            return false;
        }

        byte[] bytes = buffer.get();

        return holdsOnePausedStateButton(bytes) && pausedOverlayButtonsGroupList.check(bytes).isFiltered();
    }

    @Override
    public boolean isFilteredLazy(String path, String identifier, String allValue, Buffer buffer,
                              StringFilterGroup matchedGroup, FilterContentType contentType, int contentIndex) {
        if (matchedGroup == subscribeButton || matchedGroup == joinButton || matchedGroup == autoDubbedLabel) {
            // Selectively filter to avoid false positive filtering of other subscribe/join buttons.
            return StringUtils.startsWithAny(
                    path,
                    REEL_CHANNEL_BAR_PATH,
                    REEL_LIVE_HEADER_PATH,
                    REEL_METAPANEL_PATH,
                    REEL_PLAYER_OVERLAY_PATH
            );
        }

        if (matchedGroup == metaPanelButton) {
            return StringUtils.startsWithAny(path, REEL_METAPANEL_PATH, REEL_PLAYER_OVERLAY_PATH)
                    && useThisSoundButton.check(buffer.get()).isFiltered();
        }

        // Video action buttons (like, dislike, comment, share, remix) have the same path.
        if (matchedGroup == actionButton) {
            return videoActionButtonGroupList.check(buffer.get()).isFiltered();
        }

        if (matchedGroup == shortsActionBar) {
            return isActionBarButtonFiltered(path, identifier);
        }

        if (matchedGroup == suggestedAction) {
            return hideSuggestedAction(path, buffer);
        }

        if (matchedGroup == lensPausedState) {
            return isLensPausedStateFiltered();
        }

        if (matchedGroup == pausedOverlayButtons) {
            return isPausedStateFiltered(path, buffer);
        }

        return true;
    }

    @Override
    public boolean isFilteredLazy(Object contextSource, String identifier, String accessibility,
                                  String path, Buffer buffer,
                              StringFilterGroup matchedGroup, FilterContentType contentType, int contentIndex) {
        if (matchedGroup == subscribeButton || matchedGroup == joinButton || matchedGroup == autoDubbedLabel) {
            // Selectively filter to avoid false positive filtering of other subscribe/join buttons.
            return StringUtils.startsWithAny(
                    path,
                    REEL_CHANNEL_BAR_PATH,
                    REEL_LIVE_HEADER_PATH,
                    REEL_METAPANEL_PATH,
                    REEL_PLAYER_OVERLAY_PATH
            );
        }

        if (matchedGroup == metaPanelButton) {
            return StringUtils.startsWithAny(path, REEL_METAPANEL_PATH, REEL_PLAYER_OVERLAY_PATH)
                    && useThisSoundButton.check(buffer.get()).isFiltered();
        }

        if (matchedGroup == shortsActionBar) {
            return isActionBarButtonFiltered(path, accessibility);
        }

        if (matchedGroup == suggestedAction) {
            return hideSuggestedAction(path, buffer);
        }

        if (matchedGroup == lensPausedState) {
            return isLensPausedStateFiltered();
        }

        if (matchedGroup == pausedOverlayButtons) {
            return isPausedStateFiltered(path, buffer);
        }

        return true;
    }
}
