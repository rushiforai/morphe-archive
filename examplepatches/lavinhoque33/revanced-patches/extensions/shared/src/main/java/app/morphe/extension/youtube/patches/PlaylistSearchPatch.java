/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5200
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.Drawable;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.innertube.utils.AuthUtils;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.SearchResultsSheet;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistSearchRequest;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.utils.ThemeUtils;
import app.morphe.extension.youtube.utils.VideoUtils;

/**
 * Adds a search button to the action bar of a playlist page, which searches only that playlist.
 * The results are shown in the same list as {@link ChannelSearchPatch}.
 * Except for the results, everything is used only on the main thread.
 */
@SuppressWarnings("unused")
public final class PlaylistSearchPatch {

    /**
     * Playlist pages use the playlist id with this prefix as their browse id.
     */
    private static final String PLAYLIST_BROWSE_ID_PREFIX = "VL";

    private static final int MENU_SEARCH_ID = ResourceUtils.getIdIdentifier("menu_search");

    private static final int MENU_PLAYLIST_SEARCH_ID = View.generateViewId();

    /**
     * Browse id of the page the user is on.
     */
    private static String currentBrowseId = "";

    /**
     * Playlist search item of the action bar menu that was created last.
     */
    private static WeakReference<MenuItem> menuItemRef = new WeakReference<>(null);

    /**
     * Injection point.
     */
    public static void setBrowseId(@Nullable String browseId) {
        currentBrowseId = browseId == null ? "" : browseId;
        updateMenuItem();
    }

    /**
     * Injection point.
     * The search feed is not a browse page, and returning to it from a playlist sets no browse id.
     */
    public static void clearBrowseId() {
        setBrowseId(null);
    }

    /**
     * Injection point.
     * Called after the menu of the action bar of a page is created, which happens again whenever the
     * color of its icons changes, such as while a playlist page scrolls. Only pages with a search item
     * get the playlist search item, and it is shown only while a playlist is open.
     *
     * @param tinter    Null if YouTube leaves the icons in their own color.
     * @param iconColor Color YouTube tints the icons with.
     */
    public static void onActionBarMenuCreated(Menu menu, @Nullable Object tinter, int iconColor) {
        try {
            if (!Settings.PLAYLIST_SEARCH.get()) {
                return;
            }

            MenuItem searchItem = menu.findItem(MENU_SEARCH_ID);
            if (searchItem == null || menu.findItem(MENU_PLAYLIST_SEARCH_ID) != null) {
                return;
            }

            Drawable icon = ResourceUtils.getDrawable("morphe_playlist_search_button");
            if (icon == null) {
                Logger.printException(() -> "onActionBarMenuCreated drawable not found");
                return;
            }
            icon.mutate().setTint(tinter == null ? ThemeUtils.getAppForegroundColor() : iconColor);

            // Placed before the search item of YouTube.
            MenuItem menuItem = menu.add(Menu.NONE, MENU_PLAYLIST_SEARCH_ID, searchItem.getOrder() - 1,
                    str("morphe_playlist_search_hint"));
            menuItem.setIcon(icon);
            // Next to the search and Cast icons there is no room, which would put it in the overflow menu.
            menuItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
            menuItem.setOnMenuItemClickListener(item -> {
                showSearchDialog();
                return true;
            });

            menuItemRef = new WeakReference<>(menuItem);
            updateMenuItem();
        } catch (Exception ex) {
            Logger.printException(() -> "onActionBarMenuCreated failure", ex);
        }
    }

    private static void updateMenuItem() {
        MenuItem menuItem = menuItemRef.get();
        if (menuItem != null) {
            menuItem.setVisible(getPlaylistId(currentBrowseId) != null);
        }
    }

    /**
     * @return The id of the playlist of the page, or null if the page is not a playlist.
     */
    @Nullable
    private static String getPlaylistId(String browseId) {
        return browseId.length() > PLAYLIST_BROWSE_ID_PREFIX.length()
                && browseId.startsWith(PLAYLIST_BROWSE_ID_PREFIX)
                ? browseId.substring(PLAYLIST_BROWSE_ID_PREFIX.length())
                : null;
    }

    private static void showSearchDialog() {
        try {
            String playlistId = getPlaylistId(currentBrowseId);
            Activity activity = Utils.getActivity();
            if (playlistId == null || activity == null) {
                return;
            }

            EditText editText = CustomDialog.createEditText(activity);
            editText.setHint(str("morphe_playlist_search_hint"));
            editText.setSingleLine(true);
            editText.setInputType(InputType.TYPE_CLASS_TEXT);

            Dialog dialog = CustomDialog.create(
                    activity,
                    str("morphe_playlist_search_hint"),
                    null,
                    editText,
                    str("revanced_change_start_page_entry_search"),
                    () -> {
                        String query = editText.getText().toString().trim();
                        if (!query.isEmpty()) {
                            search(activity, playlistId, query);
                        }
                    },
                    () -> {},
                    null,
                    null,
                    true
            ).first;

            Window window = dialog.getWindow();
            if (window != null) {
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            }
            editText.requestFocus();
            dialog.show();
        } catch (Exception ex) {
            Logger.printException(() -> "showSearchDialog failure", ex);
        }
    }

    private static void search(Activity activity, String playlistId, String query) {
        Logger.printDebug(() -> "Searching playlist: " + playlistId + " for: " + query);

        SearchController controller = new SearchController(activity, playlistId, query);
        PlaylistSearchRequest.fetch(playlistId, query, AuthUtils.getRequestHeader(),
                controller::isCancelled, controller);
    }

    private static final class SearchController implements PlaylistSearchRequest.Callback {
        private final SearchResultsSheet sheet;
        private volatile boolean isCancelled;

        private SearchController(Activity activity, String playlistId, String query) {
            sheet = new SearchResultsSheet(activity, query, str("morphe_playlist_search_results"), null,
                    videoId -> VideoUtils.openPlaylist(playlistId, videoId), () -> isCancelled = true);
        }

        private boolean isCancelled() {
            return isCancelled || !sheet.isShowing();
        }

        @Override
        public void onResults(@Nullable PlaylistSearchRequest.Results results, boolean isComplete) {
            Utils.runOnMainThreadNowOrLater(() -> {
                if (isCancelled()) {
                    return;
                }
                if (results == null) {
                    sheet.showState(str("morphe_playlist_search_failed"));
                    return;
                }

                sheet.setScopeName(results.playlistTitle);
                if (!results.matches.isEmpty()) {
                    // The rest of the playlist can still be searched.
                    sheet.showVideos(results.matches, !isComplete);
                } else if (isComplete) {
                    sheet.showState(str("morphe_playlist_search_no_results"));
                }
            });
        }
    }
}
