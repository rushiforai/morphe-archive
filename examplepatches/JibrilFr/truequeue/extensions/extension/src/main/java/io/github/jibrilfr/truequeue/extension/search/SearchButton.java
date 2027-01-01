package io.github.jibrilfr.truequeue.extension.search;

import android.content.Context;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;

import io.github.jibrilfr.truequeue.extension.app.AppContext;
import io.github.jibrilfr.truequeue.extension.app.AppResources;
import io.github.jibrilfr.truequeue.extension.app.Log;
import io.github.jibrilfr.truequeue.extension.settings.Feature;

/** Shows a search button at the top of playlists. Everything runs on the main thread. */
@SuppressWarnings("unused")
public final class SearchButton {

    /** The button that made room for the search, by playlist. */
    private static final Map<String, MovedButton> MOVED = new HashMap<>();

    private SearchButton() {
    }

    /**
     * Hook: the app is about to show the header of a page.
     *
     * @return The data to use instead, or null to change nothing.
     */
    @Nullable
    public static byte[] changeHeader(byte[] data) {
        try {
            Context context = AppContext.get();
            if (context == null || !Feature.PLAYLIST_SEARCH_BUTTON.isOn()) return null;
            // The app has this text in all its languages.
            String label = AppResources.textOfApp(context, "search_hint_find_on_this_page");
            PlaylistHeader.Changed changed = PlaylistHeader.addSearch(data, label);
            if (changed == null) return null;
            if (changed.moved() == null) {
                MOVED.remove(changed.playlistId());
            } else {
                MOVED.put(changed.playlistId(), changed.moved());
            }
            return changed.data();
        } catch (Exception ex) {
            Log.error("changeHeader failed", ex);
            return null;
        }
    }

    /**
     * Hook: the app is about to open a menu.
     *
     * @return The data to use instead, or null to change nothing.
     */
    @Nullable
    public static byte[] changeMenu(byte[] data) {
        try {
            if (MOVED.isEmpty() || !Feature.PLAYLIST_SEARCH_BUTTON.isOn()) return null;
            return PlaylistMenu.replaceSearch(data, MOVED::get);
        } catch (Exception ex) {
            Log.error("changeMenu failed", ex);
            return null;
        }
    }
}
