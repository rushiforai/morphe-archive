/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6056
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Dialog;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.components.SaveToPlaylistFilter;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Adds a search field to the Save to playlist menu, which shows only the playlists whose name
 * contains the searched text. Other rows of the menu are always shown.
 * <p>
 * The menu is a bottom sheet with a list of Litho elements. {@link SaveToPlaylistFilter} finds the
 * names of the playlists, and the row of a playlist is the item of the list that draws its name.
 * The description of a row has the name too, but only while an accessibility service is on.
 * The rows that are filtered out are measured with no height.
 * All methods except {@link #onPlaylistRow(String)} are used on the main thread.
 */
@SuppressWarnings("unused")
public final class SaveToPlaylistSearchPatch {

    private static final int BOTTOM_SHEET_LIST_ID = ResourceUtils.getIdIdentifier("bottom_sheet_list");

    /**
     * Names of the playlists of the menu, as the menu shows them.
     */
    private static final List<String> playlistNames = new ArrayList<>();

    /**
     * Names of the playlists of the rows. A row that is filtered out can stop drawing its name,
     * so the name is kept until the list removes the row to use it for another playlist.
     */
    private static final Map<View, String> rowNames = new WeakHashMap<>();

    private static final View.OnAttachStateChangeListener ROW_REMOVED_LISTENER =
            new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View row) {
                }

                @Override
                public void onViewDetachedFromWindow(View row) {
                    row.removeOnAttachStateChangeListener(this);
                    rowNames.remove(row);
                    setRowHidden(row, false);
                }
            };

    /**
     * Rows that are filtered out, which are measured with no height.
     */
    private static final Set<View> hiddenRows = Collections.newSetFromMap(new WeakHashMap<>());

    /**
     * The bottom sheet that was created last.
     */
    private static WeakReference<Dialog> bottomSheetRef = new WeakReference<>(null);

    /**
     * Search field of the menu that is shown now.
     */
    private static WeakReference<EditText> searchFieldRef = new WeakReference<>(null);

    /**
     * Lowercase text that is searched now.
     */
    private static String query = "";

    /**
     * Injection point.
     * Called on the main thread when a Litho view is measured. The rows of the list measure
     * themselves with the size of their elements, whatever their layout parameters are.
     * No rows are hidden while the search is off.
     *
     * @return If the view is a row that is filtered out, and is measured with no height.
     */
    public static boolean isRowHidden(View view) {
        return !hiddenRows.isEmpty() && hiddenRows.contains(view);
    }

    /**
     * Injection point.
     * Called when a bottom sheet dialog is created.
     */
    public static void onBottomSheetCreated(@Nullable Dialog dialog) {
        if (!Settings.SAVE_TO_PLAYLIST_SEARCH.get() || dialog == null) {
            return;
        }

        bottomSheetRef = new WeakReference<>(dialog);
        searchFieldRef = new WeakReference<>(null);
        // The names of the playlists are kept, as the rows can be created before the sheet.
        query = "";
        hiddenRows.clear();
    }

    /**
     * Called on any thread when the row of a playlist of the menu is created.
     */
    public static void onPlaylistRow(String name) {
        synchronized (playlistNames) {
            if (!playlistNames.contains(name)) {
                playlistNames.add(name);
            }
        }
        Utils.runOnMainThread(SaveToPlaylistSearchPatch::addSearchField);
    }

    private static void addSearchField() {
        try {
            if (searchFieldRef.get() != null) {
                return;
            }
            Dialog dialog = bottomSheetRef.get();
            Window window = dialog == null ? null : dialog.getWindow();
            if (window == null) {
                return;
            }
            View list = window.getDecorView().findViewById(BOTTOM_SHEET_LIST_ID);
            if (!(list instanceof ViewGroup listGroup) || !(list.getParent() instanceof LinearLayout sheetLayout)) {
                Logger.printDebug(() -> "Save to playlist list not found");
                return;
            }

            EditText searchField = CustomDialog.createSearchBar(list.getContext(),
                    str("morphe_save_to_playlist_search_hint"), text -> {
                        query = text.trim().toLowerCase(Locale.ROOT);
                        filterRows(listGroup);
                    });
            searchField.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(Dim.dp16, Dim.dp8, Dim.dp16, Dim.dp8);
            sheetLayout.addView(searchField, sheetLayout.indexOfChild(list), params);

            // The list binds its rows again when it scrolls, and a row draws its name after it is added.
            // So the rows are checked before each frame, while the list is in the window.
            ViewTreeObserver.OnPreDrawListener preDrawListener = () -> !filterRows(listGroup);
            list.getViewTreeObserver().addOnPreDrawListener(preDrawListener);
            list.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View view) {
                }

                @Override
                public void onViewDetachedFromWindow(View view) {
                    view.getViewTreeObserver().removeOnPreDrawListener(preDrawListener);
                    view.removeOnAttachStateChangeListener(this);
                }
            });

            searchFieldRef = new WeakReference<>(searchField);
        } catch (Exception ex) {
            Logger.printException(() -> "addSearchField failure", ex);
        }
    }

    /**
     * @return If a row was shown or filtered out, and the list is laid out again.
     */
    private static boolean filterRows(ViewGroup list) {
        if (query.isEmpty() && hiddenRows.isEmpty()) {
            return false;
        }

        try {
            boolean changed = false;
            for (int i = 0, count = list.getChildCount(); i < count; i++) {
                View row = list.getChildAt(i);
                String name = getPlaylistName(row);
                final boolean hide = name != null && !query.isEmpty()
                        && !name.toLowerCase(Locale.ROOT).contains(query);
                changed |= setRowHidden(row, hide);
            }
            if (changed) {
                list.requestLayout();
            }
            return changed;
        } catch (Exception ex) {
            Logger.printException(() -> "filterRows failure", ex);
            return false;
        }
    }

    /**
     * @return The name of the playlist of the row, or null if the row is not a playlist.
     */
    @Nullable
    private static String getPlaylistName(View row) {
        String name = findDrawnName(row);
        if (name == null) {
            return rowNames.get(row);
        }

        if (rowNames.put(row, name) == null) {
            row.addOnAttachStateChangeListener(ROW_REMOVED_LISTENER);
        }
        return name;
    }

    /**
     * @return The first text drawn by the view or by the views in it that is the name of a playlist.
     */
    @Nullable
    private static String findDrawnName(View view) {
        if (view instanceof ComponentHost host) {
            TextContent textContent = host.getTextContent();
            if (textContent != null) {
                synchronized (playlistNames) {
                    for (CharSequence text : textContent.getTextItems()) {
                        if (text != null && playlistNames.contains(text.toString())) {
                            return text.toString();
                        }
                    }
                }
            }
        }

        if (view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                String name = findDrawnName(group.getChildAt(i));
                if (name != null) {
                    return name;
                }
            }
        }
        return null;
    }

    /**
     * @return If the row was changed.
     */
    private static boolean setRowHidden(View row, boolean hide) {
        if (hide == hiddenRows.contains(row)) {
            return false;
        }
        if (hide) {
            hiddenRows.add(row);
        } else {
            hiddenRows.remove(row);
        }
        row.setVisibility(hide ? View.INVISIBLE : View.VISIBLE);
        // The list measures the row again only if the row asks for it.
        row.requestLayout();
        return true;
    }
}
