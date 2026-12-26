/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Portions of this file are modified by anddea:
 * Copyright (C) 2026 anddea
 * https://github.com/anddea/revanced-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-17
 * Modified by lavinhoque33, 2026-11-25.
 * Modified by lavinhoque33, 2026-12-05.
 * Modified by lavinhoque33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.utils;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.settings.YouTubeActivityHook.useBoldFlyoutIcons;
import static app.morphe.extension.youtube.shared.RootView.isShortsActive;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.patches.VideoEffectsPatch;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.AddToQueuePatch;
import app.morphe.extension.youtube.patches.LocalQueuePatch;
import app.morphe.extension.youtube.patches.MarkAsWatchedFlyoutButton;
import app.morphe.extension.youtube.patches.SaveToWatchLaterPatch;
import app.morphe.extension.youtube.patches.transcript.TranscriptToolsPatch;
import app.morphe.extension.youtube.patches.FeedVideoActionsPatch;
import app.morphe.extension.youtube.patches.PictureinPictureButtonPatch;
import app.morphe.extension.youtube.patches.PostImageDownloadPatch;
import app.morphe.extension.youtube.videoplayer.PictureinPictureButton;
import app.morphe.extension.youtube.patches.VideoDelayPatch;
import app.morphe.extension.youtube.videoplayer.VideoCodecFlyoutButton;
import app.morphe.extension.youtube.videoplayer.VideoDelayDialogButton;
import app.morphe.extension.youtube.videoplayer.VideoEffectFlyoutButton;
import app.morphe.extension.youtube.patches.components.PlayerFlyoutMenuFilter;
import app.morphe.extension.youtube.patches.general.DownloadActionsPatch;
import app.morphe.extension.youtube.patches.ghostplay.GhostPlayPatch;
import app.morphe.extension.youtube.patches.videocodec.VideoCodecPatch;
import app.morphe.extension.youtube.patches.shorts.CustomActionsPatch;
import app.morphe.extension.youtube.patches.shorts.ShortsMenuOrigin;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.utils.ThemeUtils;

@SuppressWarnings("unused")
public final class FlyoutUtils {

    public record FlyoutMenuInfo(
            LinearLayout menuContainer,
            int adjustedIndex,
            boolean isPopupWindow,
            @Nullable PopupWindow popupWindow
    ) {}

    /**
     * The icon names of the Save to playlist item, by preference.
     * The item uses the icon of a playlist or of a bookmark, depending on the app version.
     */
    private static final String[] SAVE_TO_PLAYLIST_ICON_NAMES = {"PLAYLIST_ADD", "ADD_TO_PLAYLIST", "BOOKMARK", "SAVE"};
    private static final Pattern APP_SAVE_BUTTON_PATTERN =
            Pattern.compile("WATCH_LATER|" + String.join("|", SAVE_TO_PLAYLIST_ICON_NAMES));
    /**
     * If the app menu has a save item, also if the item is hidden by a Morphe setting.
     */
    private static boolean flyoutHasAppSaveButton;
    /**
     * Injected save item. The app menu can bind its items after the injected items are added.
     */
    private static WeakReference<View> injectedSaveButtonRef = new WeakReference<>(null);
    private static WeakReference<LinearLayout> injectedSaveContainerRef = new WeakReference<>(null);

    private static final List<byte[]> SHORTS_VIDEO_ELEMENTS_BYTES = List.of(
            getAsciiBytes("shorts_pivot_item.e"),
            getAsciiBytes("shorts_shelf.e"),
            getAsciiBytes("shorts_video_cell.e")
    );

    private static final int SECONDARY_CONTAINER_ID =
            ResourceUtils.getIdentifier("list_item_secondary_container", ResourceType.ID);
    private static final int ITEM_TEXT_ID =
            ResourceUtils.getIdentifier("list_item_text", ResourceType.ID);
    private static final String saveToWatchLaterButtonName =
            str("morphe_save_to_watch_later_flyout_title");
    private static final Drawable saveToWatchLaterDrawable = getSaveToWatchLaterDrawable();
    private static final Drawable aiSListSubmitDrawable = getAiSListSubmitDrawable();
    private static final String aiSListSubmitButtonName = str("morphe_aislist_submit_title");

    private static final List<WeakReference<TextView>> customItemTextRefs = new ArrayList<>();

    /**
     * If the elements were added to the open menu. Menus opened on top of it stay as they are.
     */
    private static boolean flyoutElementsAdded;
    private static Dialog flyoutDialog;
    private static PopupWindow flyoutPopupWindow;
    private static final ShortsPopupShows shortsPopupShows = new ShortsPopupShows();
    private static boolean videoMarkedAsShorts;

    private FlyoutUtils() {
    }

    private static byte[] getAsciiBytes(String string) {
        return string.getBytes(StandardCharsets.US_ASCII);
    }

    private static Drawable getSaveToWatchLaterDrawable() {
        final boolean bold = useBoldFlyoutIcons();
        Drawable drawable = ResourceUtils.getDrawable(bold
                ? "yt_outline_experimental_clock_vd_theme_24"
                : "yt_outline_clock_black_24");
        return drawable != null
                ? drawable
                : ResourceUtils.getDrawable(bold
                        ? "morphe_save_to_watch_later_button_bold"
                        : "morphe_save_to_watch_later_button");
    }

    private static Drawable getAiSListSubmitDrawable() {
        Drawable drawable = ResourceUtils.getDrawable(useBoldFlyoutIcons()
                ? "yt_outline_experimental_flag_vd_theme_24"
                : "yt_outline_flag_black_24");
        return drawable != null
                ? drawable
                : ResourceUtils.getDrawable("yt_outline_flag_black_24");
    }

    /**
     * Marks the current feed flyout payload as a Shorts item.
     *
     * @param bytes the serialized feed endpoint payload, or null when no payload is available
     */
    public static void setVideoMarkedAsShorts(@Nullable byte[] bytes) {
        // The call without bytes starts the payload of a feed button, the call with bytes is the feed element.
        if (bytes == null) {
            MarkAsWatchedFlyoutButton.onPayloadStart();
        } else {
            MarkAsWatchedFlyoutButton.onPayloadBuffer();
        }
        videoMarkedAsShorts = !byteIndexesOf(bytes, SHORTS_VIDEO_ELEMENTS_BYTES).isEmpty();
    }

    /**
     * Injection point.
     */
    public static void setBottomSheetFlyout(@Nullable Dialog dialog) {
        try {
            if (dialog == null) {
                return;
            }
            FeedVideoActionsPatch.onFlyoutCreated();
            MarkAsWatchedFlyoutButton.onFlyoutCreated(dialog);
            flyoutDialog = dialog;

            Window window = dialog.getWindow();
            if (window == null) {
                Logger.printDebug(() -> "Cannot set flyout, window is null: " + dialog);
                return;
            }

            addFlyoutElementsWhenShown(dialog, window.getDecorView());

            WeakReference<Dialog> dialogRef = new WeakReference<>(dialog);
            ViewTreeObserver viewTreeObserver = window.getDecorView().getViewTreeObserver();
            viewTreeObserver.addOnPreDrawListener(
                    new ViewTreeObserver.OnPreDrawListener() {
                        @Override
                        public boolean onPreDraw() {
                            try {
                                Dialog dialog = dialogRef.get();
                                if (dialog == null) {
                                    Logger.printDebug(() -> "Removing flyout listener");
                                    viewTreeObserver.removeOnPreDrawListener(this);
                                    return true;
                                }

                                if (dialog.isShowing()) {
                                    FlyoutMenuInfo menuInfo = getFlyoutMenuInfo(dialog, 0);
                                    if (menuInfo == null) {
                                        return true;
                                    }
                                    onFlyoutListBound(dialog);
                                    // Do not draw the old measurements while custom rows or the
                                    // native list spacing still require another layout pass.
                                    return !menuInfo.menuContainer().isLayoutRequested();
                                }
                            } catch (Exception ex) {
                                Logger.printException(() -> "setBottomSheetFlyout onPreDraw failure", ex);
                            }
                            return true;
                        }
                    }
            );
        } catch (Exception ex) {
            Logger.printException(() -> "setBottomSheetFlyout failure", ex);
        }
    }

    /** A popup can be rebound before a callback posted for its previous show runs. */
    static final class ShortsPopupShows {
        private final WeakHashMap<PopupWindow, Object> pending = new WeakHashMap<>();

        void begin(PopupWindow popup, boolean playerMenu) {
            if (playerMenu) {
                pending.put(popup, new Object());
            } else {
                pending.remove(popup);
            }
        }

        @Nullable
        Object get(PopupWindow popup) {
            return pending.get(popup);
        }

        boolean take(PopupWindow popup, Object show) {
            return pending.remove(popup, show);
        }
    }

    /** Injection point. Capture the anchor of the impending show, even if the window object is reused. */
    public static void setPopupWindowAnchor(PopupWindow popupWindow, View anchor) {
        if (!popupWindow.isShowing()) {
            boolean playerMenu = isShortsActive() && ShortsMenuOrigin.isPlayerAnchor(anchor);
            shortsPopupShows.begin(popupWindow, playerMenu);
            Logger.printDebug(() -> "Shorts popup: player=" + playerMenu
                    + ", anchor=" + (anchor == null ? "absent" : anchor.getId()));
        }
    }

    /** Injection point. */
    public static void setPopupWindowFlyout(@Nullable PopupWindow popupWindow) {
        try {
            if (popupWindow == null) {
                return;
            }
            FeedVideoActionsPatch.onFlyoutCreated();
            MarkAsWatchedFlyoutButton.onFlyoutCreated(popupWindow);
            flyoutPopupWindow = popupWindow;
            // Depending on the renderer, the native show falls before or after dismissal listener setup.
            Utils.runOnMainThreadDelayed(() -> {
                Object shortsShow = popupWindow.isShowing() ? shortsPopupShows.get(popupWindow) : null;
                View content = popupWindow.getContentView();
                if (content != null) {
                    addFlyoutElementsWhenShown(popupWindow, content, shortsShow);
                }
            }, 0);
        } catch (Exception ex) {
            Logger.printException(() -> "setPopupWindowFlyout failure", ex);
        }
    }

    public static void dismissFlyout() {
        if (flyoutDialog != null) {
            flyoutDialog.dismiss();
            flyoutDialog = null;
        }

        if (flyoutPopupWindow != null) {
            flyoutPopupWindow.dismiss();
            flyoutPopupWindow = null;
        }
    }

    private static int addFlyoutElements(Object flyoutPanel, int nextButtonIndex) {
        final String flyoutVideoId = DownloadActionsPatch.getFlyoutVideoId();

        String queueVideoId = getSubmittableVideoId();
        boolean localQueueHistoryFlyout = DownloadActionsPatch.isMyTabHistoryFlyout() && LocalQueuePatch.isEnabled();
        if (!queueVideoId.isEmpty() && !localQueueHistoryFlyout) {
            nextButtonIndex = AddToQueuePatch.addFlyoutButton(flyoutPanel, nextButtonIndex, queueVideoId);
        }

        // Only added to the menus of posts with images.
        if (PostImageDownloadPatch.ENABLED) {
            nextButtonIndex = PostImageDownloadPatch.addFlyoutButton(
                    flyoutPanel,
                    nextButtonIndex,
                    DownloadActionsPatch.getSenderView()
            );
        }

        // Only if the menu has no save item of the app, otherwise there are two items for the same action.
        // The menus of playlists have no video to save.
        if (!flyoutVideoId.isEmpty() && !hasAppSaveButton()
                && DownloadActionsPatch.getFlyoutPlaylistId().isEmpty()
                && SaveToWatchLaterPatch.shouldAddFeedMenuItem(saveToWatchLaterButtonName)) {
            nextButtonIndex = addFlyoutSaveButton(
                    flyoutPanel,
                    saveToWatchLaterDrawable,
                    saveToWatchLaterButtonName,
                    v -> {
                        SaveToWatchLaterPatch.saveVideo(flyoutVideoId);

                        dismissFlyout(); // Must dismiss after showing dialog.
                    },
                    nextButtonIndex
            );
        }

        if (MarkAsWatchedFlyoutButton.isEnabled()) {
            nextButtonIndex = MarkAsWatchedFlyoutButton.addFlyoutButton(
                    flyoutPanel,
                    nextButtonIndex,
                    videoMarkedAsShorts
            );
        }

        if (Settings.AISLIST_SUBMIT_FLYOUT_MENU.get()) {
            String videoId = getSubmittableVideoId();
            if (!videoId.isEmpty()) {
                nextButtonIndex = addFlyoutButton(
                        flyoutPanel,
                        aiSListSubmitDrawable,
                        aiSListSubmitButtonName,
                        v -> {
                            AiSListSubmitDialog.show(videoId);

                            dismissFlyout();
                        },
                        nextButtonIndex
                );
            }
        }

        if (PictureinPictureButtonPatch.isPatchIncluded()) {
            nextButtonIndex = PictureinPictureButton.addFlyoutButton(
                    flyoutPanel,
                    nextButtonIndex,
                    PlayerFlyoutMenuFilter.getTopFlyoutMenuVisible(),
                    videoMarkedAsShorts
            );
        }

        if (VideoDelayPatch.isPatchIncluded()) {
            nextButtonIndex = VideoDelayDialogButton.addFlyoutButton(
                    flyoutPanel,
                    nextButtonIndex,
                    PlayerFlyoutMenuFilter.getTopFlyoutMenuVisible()
            );
        }

        if (VideoEffectsPatch.isPatchIncluded()) {
            nextButtonIndex = VideoEffectFlyoutButton.addFlyoutButton(
                    flyoutPanel,
                    nextButtonIndex,
                    PlayerFlyoutMenuFilter.getTopFlyoutMenuVisible()
            );
        }

        if (VideoCodecPatch.isPatchIncluded()) {
            nextButtonIndex = VideoCodecFlyoutButton.addFlyoutButton(
                    flyoutPanel,
                    nextButtonIndex,
                    PlayerFlyoutMenuFilter.getTopFlyoutMenuVisible()
            );
        }

        if (TranscriptToolsPatch.isPatchIncluded()) {
            boolean isShortsMenu = videoMarkedAsShorts || isShortsActive();
            nextButtonIndex = TranscriptToolsPatch.addFlyoutButtons(
                    flyoutPanel,
                    nextButtonIndex,
                    PlayerFlyoutMenuFilter.getTopFlyoutMenuVisible(),
                    isShortsMenu ? getSubmittableVideoId() : ""
            );
        }

        if (GhostPlayPatch.isPatchIncluded()) {
            boolean playerMenu = PlayerFlyoutMenuFilter.getTopFlyoutMenuVisible();
            String ghostVideoId = playerMenu ? VideoInformation.getVideoId() : flyoutVideoId;
            nextButtonIndex = GhostPlayPatch.addFlyoutButton(flyoutPanel, nextButtonIndex, ghostVideoId, playerMenu);
        }

        // Reset 'topFlyoutMenuVisible' field, once the buttons have been injected into the player's
        // overlay settings, to prevent them from also being added into nested menus.
        PlayerFlyoutMenuFilter.resetTopFlyoutMenuVisible();
        return nextButtonIndex;
    }

    /**
     * @return The video the flyout belongs to. The player menu has no feed item to read the id
     *         from, so the video that is playing is used only for its top-level menu.
     */
    private static String getSubmittableVideoId() {
        String flyoutVideoId = DownloadActionsPatch.getFlyoutVideoId();
        if (!flyoutVideoId.isEmpty()) {
            return flyoutVideoId;
        }
        if (PlayerFlyoutMenuFilter.getTopFlyoutMenuVisible()) {
            return VideoInformation.getVideoId();
        }
        return "";
    }

    /**
     * Applies the changes that are only possible once the menu list has bound its items.
     * Idempotent, so it can run on every layout pass and reapply itself after the app
     * binds the list again.
     */
    private static void onFlyoutListBound(Object flyoutPanel) {
        try {
            FlyoutMenuInfo menuInfo = getFlyoutMenuInfo(flyoutPanel, 0);
            if (menuInfo == null) {
                return;
            }

            // The items are inside the list, which is the last view of the menu container.
            LinearLayout menuContainer = menuInfo.menuContainer();
            // Nested flyouts can open while another menu's custom rows are still referenced.
            final boolean hasCustomItems = customItemTextRefs.stream()
                    .anyMatch(ref -> isInMenu(ref.get(), menuContainer));
            View lastChild = menuContainer.getChildAt(menuContainer.getChildCount() - 1);
            if (lastChild instanceof InjectedItemsScrollView injectedItems && injectedItems.appList != null) {
                lastChild = injectedItems.appList;
            }
            if (!(lastChild instanceof ViewGroup itemList)) {
                return;
            }

            // Some flyouts wrap the actual list, so normalize the containers leading
            // to it as well. Never descend into the native rows themselves.
            ViewGroup nativeList = findNativeList(itemList);
            if (hasCustomItems) {
                View current = nativeList;
                while (true) {
                    removeNativeListTopSpacing(current);
                    if (current == itemList || !(current.getParent() instanceof View parent)) {
                        break;
                    }
                    current = parent;
                }
            }
            itemList = nativeList;

            if (itemList.getChildCount() == 0) {
                return;
            }

            copyListItemTypeface(itemList, menuContainer);
            AddToQueuePatch.onListBound(itemList);
        } catch (Exception ex) {
            Logger.printException(() -> "onFlyoutListBound failure", ex);
        }
    }

    /**
     * Nested flyouts can open while another menu's custom rows are still referenced.
     * Only rows attached to this container may replace its native header spacing.
     */
    private static boolean isInMenu(@Nullable View view, ViewGroup menuContainer) {
        while (view != null && view.getParent() instanceof View parent) {
            if (parent == menuContainer) return true;
            view = parent;
        }
        return false;
    }

    /**
     * Both RecyclerView and legacy ListView menus can be hosted inside a fragment wrapper.
     * Resource IDs keep spacing changes outside the menu rows and their touch targets.
     */
    private static ViewGroup findNativeList(ViewGroup container) {
        for (String name : new String[]{"bottom_sheet_list", "bottom_sheet_list_view"}) {
            int id = ResourceUtils.getIdentifier(name, ResourceType.ID);
            if (id != 0 && container.findViewById(id) instanceof ViewGroup list) {
                return list;
            }
        }
        return container;
    }

    /** Removes the native handle inset after custom rows have taken its place. */
    private static void removeNativeListTopSpacing(View view) {
        if (view.getPaddingTop() != 0) {
            view.setPaddingRelative(
                    view.getPaddingStart(), 0, view.getPaddingEnd(), view.getPaddingBottom());
        }
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams params
                && params.topMargin != 0) {
            params.topMargin = 0;
            view.setLayoutParams(params);
        }
    }

    /**
     * The app applies its own font weight to the menu items after they are bound,
     * so the custom item only matches them by taking the typeface of a bound item.
     */
    private static void copyListItemTypeface(ViewGroup itemList, ViewGroup menuContainer) {
        if (customItemTextRefs.isEmpty() || ITEM_TEXT_ID == 0) {
            return;
        }

        if (itemList.getChildAt(0).findViewById(ITEM_TEXT_ID) instanceof TextView itemText) {
            Typeface itemTypeface = itemText.getTypeface();

            for (WeakReference<TextView> customItemTextRef : customItemTextRefs) {
                TextView customItemText = customItemTextRef.get();
                // setTypeface always requests a layout, so only call it when the font really differs.
                if (isInMenu(customItemText, menuContainer) && customItemText.getTypeface() != itemTypeface) {
                    customItemText.setTypeface(itemTypeface);
                }
            }
        }
    }

    /**
     * @return The height of the bottom sheet drag handle, or zero if the menu has no handle.
     * The handle is drawn over the top of the menu instead of being laid out in it,
     * so the first item has to be pushed down by its height.
     */
    private static int getDragHandleHeight(ViewGroup menuContainer) {
        for (int i = 0, count = menuContainer.getChildCount(); i < count; i++) {
            // The handle is an ImageView, or a plain View on older app versions.
            View child = menuContainer.getChildAt(i);
            if (child instanceof ImageView || child.getClass() == View.class) {
                return child.getHeight();
            }
        }

        return 0;
    }

    @SuppressWarnings("SameParameterValue")
    public static int addFlyoutButton(
            Object flyoutPanel,
            Drawable icon,
            String text,
            View.OnClickListener clickListener,
            int index
    ) {
        return addFlyoutButton(flyoutPanel, icon, text, clickListener, null, index);
    }

    public static int addFlyoutButton(
            Object flyoutPanel,
            Drawable icon,
            String text,
            View.OnClickListener clickListener,
            @Nullable View.OnLongClickListener longClickListener,
            int index
    ) {
        return addFlyoutMenuItem(flyoutPanel, icon, text, clickListener, longClickListener, index, false);
    }

    /**
     * Adds a save item, which is removed if the app menu binds its own save item afterwards.
     */
    public static int addFlyoutSaveButton(
            Object flyoutPanel,
            Drawable icon,
            String text,
            View.OnClickListener clickListener,
            int index
    ) {
        final int nextIndex = addFlyoutButton(flyoutPanel, icon, text, clickListener, index);
        if (nextIndex >= 0 && !customItemTextRefs.isEmpty()) {
            View view = customItemTextRefs.get(customItemTextRefs.size() - 1).get();
            FlyoutMenuInfo menuInfo = getFlyoutMenuInfo(flyoutPanel, index);
            if (menuInfo != null) {
                InjectedItemsScrollView injectedItems = InjectedItemsScrollView.find(menuInfo.menuContainer());
                LinearLayout container = injectedItems == null
                        ? menuInfo.menuContainer()
                        : injectedItems.itemsContainer;
                while (view != null && view.getParent() instanceof ViewGroup parent && parent != container) {
                    view = parent;
                }
                injectedSaveButtonRef = new WeakReference<>(view);
                injectedSaveContainerRef = new WeakReference<>(container);
            }
        }
        return nextIndex;
    }

    /**
     * @return If the app menu has its own item to save the video. The name of the item does not depend on the language.
     */
    public static boolean hasAppSaveButton() {
        return flyoutHasAppSaveButton;
    }

    /** Clears the save-item state when the feed endpoint for a new menu is received. */
    public static void resetSaveButton() {
        flyoutHasAppSaveButton = false;
        injectedSaveButtonRef = new WeakReference<>(null);
        injectedSaveContainerRef = new WeakReference<>(null);
    }

    /**
     * Records native save items before hidden or empty entries are skipped.
     * The injected rows of a popup menu are direct children of the menu container,
     * and the ones of a bottom sheet are inside an {@link InjectedItemsScrollView}.
     */
    public static void setCurrentButtonInfo(@Nullable Enum<?> buttonEnum) {
        // Before the checks below, as a save item hidden by a Morphe setting must not be replaced by the injected one.
        if (buttonEnum != null && !flyoutHasAppSaveButton) {
            String name = buttonEnum.name();
            if (APP_SAVE_BUTTON_PATTERN.matcher(name).find() && !name.contains("REMOVE")) {
                flyoutHasAppSaveButton = true;

                View view = injectedSaveButtonRef.get();
                LinearLayout container = injectedSaveContainerRef.get();
                injectedSaveButtonRef = new WeakReference<>(null);
                injectedSaveContainerRef = new WeakReference<>(null);
                if (view != null && container != null && view.getParent() == container) {
                    customItemTextRefs.removeIf(ref -> ref.get() == null || view.findViewById(ITEM_TEXT_ID) == ref.get());
                    InjectedItemsScrollView injectedItems = InjectedItemsScrollView.of(view);
                    if (injectedItems != null) {
                        injectedItems.removeItem(view);
                    } else {
                        int index = container.indexOfChild(view);
                        container.removeView(view);
                        if (customItemTextRefs.isEmpty()) {
                            // The divider is right after the injected items.
                            View divider = container.getChildAt(index);
                            if (divider instanceof ViewGroup group && group.getChildCount() == 0) {
                                container.removeView(divider);
                            }
                        }
                    }
                    if (flyoutPopupWindow != null && flyoutPopupWindow.isShowing()) {
                        flyoutPopupWindow.update();
                    }
                }
            }
        }
    }

    private static int addDivider(Object flyoutPanel, int index) {
        return addFlyoutMenuItem(flyoutPanel, null, null, null, null, index, true);
    }

    private static int addFlyoutMenuItem(
            Object flyoutPanel,
            @Nullable Drawable icon,
            @Nullable String text,
            @Nullable View.OnClickListener clickListener,
            @Nullable View.OnLongClickListener longClickListener,
            int index,
            boolean isDivider
    ) {
        try {
            FlyoutMenuInfo menuInfo = getFlyoutMenuInfo(flyoutPanel, index);
            if (menuInfo == null) {
                return -1;
            }

            Context context = Utils.getActivity();
            if (context == null) {
                return -1;
            }

            if (!menuInfo.isPopupWindow()) {
                return addBottomSheetItem(context, menuInfo.menuContainer(), menuInfo.adjustedIndex() - index,
                        icon, text, clickListener, longClickListener, index, isDivider);
            }

            View view = isDivider
                    ? createFlyoutDivider(context)
                    : addFlyoutButton(context, menuInfo.menuContainer(), icon, text, clickListener);
            if (longClickListener != null) {
                view.setOnLongClickListener(longClickListener);
            }

            if (index == 0 && view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams marginParams) {
                marginParams.topMargin = getDragHandleHeight(menuInfo.menuContainer());
            }

            int fixedIndex = menuInfo.adjustedIndex();
            menuInfo.menuContainer().addView(view, fixedIndex);

            PopupWindow popupWindow = menuInfo.popupWindow();
            if (popupWindow != null) {
                popupWindow.update();
            }

            // For new layout only:
            // Skip an index to inject the next element after the current button.
            if (menuInfo.isPopupWindow()) {
                fixedIndex++;
            }

            return fixedIndex;
        } catch (Exception ex) {
            Logger.printException(() -> "addFlyoutMenuItem failure", ex);
        }

        return -1;
    }

    /**
     * Adds an item, or the divider after the items, to the injected items of a bottom sheet menu.
     * They scroll together with the items of the app, so all of them can be reached when the menu
     * is taller than the window, such as in landscape.
     *
     * @param listIndex Index of the app list in the menu container, where the injected items go.
     * @return The index of the next item, or -1 if nothing was added.
     */
    private static int addBottomSheetItem(
            Context context,
            LinearLayout menuContainer,
            int listIndex,
            @Nullable Drawable icon,
            @Nullable String text,
            @Nullable View.OnClickListener clickListener,
            @Nullable View.OnLongClickListener longClickListener,
            int index,
            boolean isDivider
    ) {
        InjectedItemsScrollView injectedItems = InjectedItemsScrollView.find(menuContainer);
        if (isDivider) {
            if (injectedItems == null) {
                return -1;
            }
            injectedItems.addDivider(createFlyoutDivider(context));
            return index + 1;
        }

        if (injectedItems == null) {
            // The injected items end up under the drag handle, so they have to clear it.
            injectedItems = InjectedItemsScrollView.addToMenu(
                    context, menuContainer, listIndex, getDragHandleHeight(menuContainer));
        }
        LinearLayout items = injectedItems.itemsContainer;
        View view = addFlyoutButton(context, items, icon, text, clickListener);
        if (longClickListener != null) {
            view.setOnLongClickListener(longClickListener);
        }
        items.addView(view, Math.min(index, items.getChildCount()));
        return index + 1;
    }

    /**
     * The menu is not shown yet when it is created. The show and dismiss listeners of the menu
     * are used by the app, while a view can have any number of attach listeners.
     *
     * @param flyoutView View that is attached to the window while the menu is open.
     */
    private static void addFlyoutElementsWhenShown(Object flyoutPanel, View flyoutView) {
        addFlyoutElementsWhenShown(flyoutPanel, flyoutView, null);
    }

    private static void addFlyoutElementsWhenShown(Object flyoutPanel, View flyoutView, @Nullable Object shortsShow) {
        View.OnAttachStateChangeListener listener = new View.OnAttachStateChangeListener() {
            private boolean handled;
            private List<View> shortsRows;
            private View shortsDivider;

            @Override
            public void onViewAttachedToWindow(@NonNull View view) {
                // After the current layout pass, that binds the items of the menu.
                view.post(() -> {
                    if (handled || !view.isAttachedToWindow()) {
                        return;
                    }
                    handled = true;

                    boolean addSharedActions = !flyoutElementsAdded;
                    if (addSharedActions) {
                        flyoutElementsAdded = true;
                        customItemTextRefs.clear();
                    }

                    int shortsCount = 0;
                    if (shortsShow != null && flyoutPanel instanceof PopupWindow popup
                            && popup.isShowing() && popup.getContentView() == view
                            && shortsPopupShows.take(popup, shortsShow)) {
                        shortsCount = CustomActionsPatch.addPopupMenuActions(popup);
                        if (shortsCount > 0) {
                            shortsRows = rememberShortsPopupRows(view, shortsCount);
                        }
                    }
                    int count = addSharedActions ? addFlyoutElements(flyoutPanel, shortsCount) : shortsCount;
                    if (count > 0 && addDivider(flyoutPanel, count) >= 0 && shortsCount > 0) {
                        shortsDivider = getPopupMenuContainer(view).getChildAt(count);
                    }
                    if (addSharedActions || shortsCount > 0) {
                        onFlyoutListBound(flyoutPanel);
                    }
                });
            }

            @Override
            public void onViewDetachedFromWindow(@NonNull View view) {
                handled = true;
                view.removeOnAttachStateChangeListener(this);

                if (shortsShow != null && flyoutPanel instanceof PopupWindow popup) {
                    shortsPopupShows.take(popup, shortsShow);
                }
                if (shortsRows != null) {
                    for (View row : shortsRows) {
                        if (row.getParent() instanceof ViewGroup parent) {
                            parent.removeView(row);
                        }
                    }
                    if (shortsDivider != null && shortsDivider.getParent() instanceof ViewGroup parent
                            && parent.indexOfChild(shortsDivider) == 0) {
                        parent.removeView(shortsDivider);
                    }
                }

                // A dialog is still showing while its window is removed.
                Utils.runOnMainThreadDelayed(() -> {
                    if ((flyoutDialog == null || !flyoutDialog.isShowing())
                            && (flyoutPopupWindow == null || !flyoutPopupWindow.isShowing())) {
                        resetFlyoutIds();
                    }
                }, 0);
            }
        };
        flyoutView.addOnAttachStateChangeListener(listener);

        // The app can show the menu before this call.
        if (flyoutView.isAttachedToWindow()) {
            listener.onViewAttachedToWindow(flyoutView);
        }
    }

    private static List<View> rememberShortsPopupRows(View content, int count) {
        LinearLayout container = getPopupMenuContainer(content);
        List<View> rows = new ArrayList<>(count);

        for (int index = 0; index < count; index++) {
            rows.add(container.getChildAt(index));
        }
        return rows;
    }

    /** Resets the menu state after the last flyout detaches, without replacing app listeners. */
    private static void resetFlyoutIds() {
        flyoutElementsAdded = false;
        resetSaveButton();
        videoMarkedAsShorts = false;
        DownloadActionsPatch.resetFlyoutIds();
        MarkAsWatchedFlyoutButton.onFlyoutsReset();
    }

    @Nullable
    private static FlyoutMenuInfo getFlyoutMenuInfo(Object flyoutPanel, int initialIndex) {
        LinearLayout menuContainer = null;
        PopupWindow popupWindow = null;
        boolean isPopupWindow = false;
        int adjustedIndex = initialIndex;

        if (flyoutPanel instanceof PopupWindow checkedPopupWindow) {
            popupWindow = checkedPopupWindow;
            menuContainer = getPopupMenuContainer(checkedPopupWindow.getContentView());
            isPopupWindow = true;
        } else if (flyoutPanel instanceof Dialog checkedDialog) {
            Window window = checkedDialog.getWindow();
            if (window != null) {
                View decorView = window.getDecorView();
                final int containerId = ResourceUtils.getIdentifier("container", ResourceType.ID);
                if (containerId != 0) {
                    View container = decorView.findViewById(containerId);
                    if (container instanceof FrameLayout frameLayout) {
                        if (frameLayout.getChildAt(0) instanceof ViewGroup coordinator
                                && coordinator.getChildAt(1) instanceof ViewGroup nestedFrame) {
                            View menuRoot = nestedFrame.getChildAt(0);
                            if (menuRoot instanceof ViewGroup group
                                    && group.getChildAt(0) instanceof LinearLayout linearLayout) {
                                menuContainer = linearLayout;
                                // Skip an index to inject the button after the bottom sheet handle,
                                // unless the handle is after the list, as in the menu of the additional
                                // player settings. The handle is drawn over the top of the menu either way.
                                final int childCount = linearLayout.getChildCount();
                                if (childCount < 2 || !(linearLayout.getChildAt(0) instanceof ViewGroup)
                                        || linearLayout.getChildAt(childCount - 1) instanceof ViewGroup) {
                                    adjustedIndex += 1;
                                }
                            }
                        }
                    }
                }
            }
        }

        if (menuContainer == null) {
            return null;
        }

        return new FlyoutMenuInfo(menuContainer, adjustedIndex, isPopupWindow, popupWindow);
    }

    /**
     * The menu container of a popup menu is the first LinearLayout found by following the first child
     * of the content view. Depending on the app version, the device and A/B tests, the content view is:
     * the container itself, a view that places the container next to its anchor (also wrapped
     * in a frame on phones), or a frame that sizes the popup window to the container.
     *
     * @return The menu container, or null if the content view is not a popup menu.
     */
    @Nullable
    private static LinearLayout getPopupMenuContainer(@Nullable View contentView) {
        View view = contentView;
        // The deepest container is in a frame, inside the view that places it.
        for (int depth = 0; depth < 3 && view != null; depth++) {
            if (view instanceof LinearLayout linearLayout) {
                return linearLayout;
            }
            view = view instanceof ViewGroup viewGroup ? viewGroup.getChildAt(0) : null;
        }
        return null;
    }

    @SuppressLint("ResourceType")
    private static View addFlyoutButton(
            Context context,
            ViewGroup parent,
            @Nullable Drawable icon,
            String text,
            View.OnClickListener clickListener
    ) {
        // Inflating the same layout the app uses for its own items keeps the row height,
        // paddings, font and icon size identical to them.
        // 20.21 has no modern layout and uses the older one for its own items.
        int layoutId = ResourceUtils.getIdentifier(
                "modern_bottom_sheet_enableable_list_item", ResourceType.LAYOUT);
        if (layoutId == 0) {
            layoutId = ResourceUtils.getIdentifier(
                    "bottom_sheet_enableable_list_item", ResourceType.LAYOUT);
        }

        View customButton = LayoutInflater.from(context).inflate(layoutId, parent, false);

        TextView textView = customButton.findViewById(ITEM_TEXT_ID);
        if (textView != null) {
            textView.setText(text);
            customItemTextRefs.add(new WeakReference<>(textView));
        }

        ImageView iconView = customButton.findViewById(
                ResourceUtils.getIdentifier("list_item_icon_primary", ResourceType.ID));
        if (iconView != null && icon != null) {
            iconView.setImageDrawable(icon);
            // The layout tints the icon with ytIconInactive, but the menu items themselves
            // are drawn with the text color.
            iconView.setImageTintList(ColorStateList.valueOf(textView != null
                    ? textView.getCurrentTextColor()
                    : ThemeUtils.getAppForegroundColor()));
        }

        // The layout reserves space for a secondary icon this item does not have.
        View secondaryContainer = customButton.findViewById(SECONDARY_CONTAINER_ID);
        if (secondaryContainer != null) {
            secondaryContainer.setVisibility(View.GONE);
        }

        int[] attrs = {android.R.attr.selectableItemBackground};
        try (TypedArray typedArray = context.obtainStyledAttributes(attrs)) {
            customButton.setForeground(typedArray.getDrawable(0));
        }

        customButton.setOnClickListener(clickListener);

        return customButton;
    }

    public static View createFlyoutDivider(Context context) {
        int height = ResourceUtils.getDimension("line_separator_height");
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                height > 0 ? height : Dim.dp(1)
        );

        // A plain View measures to the full available width and stretches the whole menu
        // when the menu is not measured with a fixed width. An empty ViewGroup measures to zero.
        LinearLayout divider = new LinearLayout(context);
        divider.setLayoutParams(dividerParams);
        // Same 20% of the foreground the app draws its own separators with.
        divider.setBackgroundColor((ThemeUtils.getAppForegroundColor() & 0xFFFFFF) | 0x33000000);

        return divider;
    }

    @SuppressWarnings("SameParameterValue")
    private static List<Integer> byteIndexesOf(byte[] haystack, List<byte[]> needles) {
        List<Integer> indices = new ArrayList<>();
        if (haystack == null || needles == null) {
            return indices;
        }

        final int haystackLen = haystack.length;
        final boolean[] found = new boolean[needles.size()];
        for (int i = 0; i < haystackLen; i++) {
            for (int k = 0; k < needles.size(); k++) {
                byte[] needle = needles.get(k);
                if (found[k] || needle == null) {
                    continue;
                }

                final int needleLen = needle.length;
                if (needleLen == 0 || i + needleLen > haystackLen) {
                    continue;
                }

                boolean match = true;
                for (int j = 0; j < needleLen; j++) {
                    if (haystack[i + j] != needle[j]) {
                        match = false;
                        break;
                    }
                }
                if (match) {
                    indices.add(i);
                    found[k] = true;
                }
            }
        }
        return indices;
    }
}
