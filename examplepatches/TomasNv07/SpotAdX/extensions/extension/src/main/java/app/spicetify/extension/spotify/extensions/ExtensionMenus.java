package app.spicetify.extension.spotify.extensions;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.Toast;
import app.spicetify.extension.spotify.settings.SpotifySheet;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * The Java side of the track, artist and playlist menu hooks. The patch's {@code MenuBridge} and
 * {@code PlaylistMenuProvider} smali ask which items to add and build Spotify's own menu items from
 * them, and its {@code MenuAction} calls back here on a tap. Only plain strings cross: each item is
 * {id, title}, and the bridge gives a track or artist item the trash icon, a playlist item the
 * shuffle icon, and the Spicetify item the tune icon.
 * <p>
 * The Spicetify item, there when a {@link Port} that is on has an action for the menu's song, artist
 * or list, opens a sheet with those actions.
 * <p>
 * The track and artist menus pass Spotify's protobuf {@code CollectionTrack} or
 * {@code CollectionArtist}. R8 renamed their metadata getters, so the URI comes from the metadata
 * field, whose name protobuf-lite needs at runtime, and then the metadata's kept {@code getLink()}.
 * The playlist menu passes the list's URI.
 * <p>
 * The track and artist items are built on an Rx thread. Building any item only reads the switches,
 * the trash sets and the ports' action lists, so any thread will do. Taps come on the main thread.
 * Nothing here throws.
 */
public final class ExtensionMenus {
    private static final String TRASH_SONG = "trash_song";
    private static final String TRASH_ARTIST = "trash_artist";
    private static final String SHUFFLE_PLAYLIST = "shuffle_playlist";
    /** The one item for the ports' actions. MenuBridge gives it the tune icon by this id. */
    private static final String MORE = "more";
    private static final String MORE_TITLE = "Spicetify";
    private static final String SHUFFLE_TITLE = "Shuffle+ this playlist";
    private static final String TRACK_METADATA = "trackMetadata_";
    private static final String ARTIST_METADATA = "artistMetadata_";
    /** What the latest menus called their items: uri to {name, first artist or null}. Guarded by itself. */
    private static final Map<String, String[]> LABELS = new LinkedHashMap<String, String[]>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String[]> eldest) {
            return size() > 50;
        }
    };

    private ExtensionMenus() {}

    /**
     * The track menu's items for {@code collectionTrack}: the Trash item, when Trash Bin is on, and the
     * Spicetify item, when a port has an action for the song. Both need a URI.
     */
    public static List<String[]> trackItems(Object collectionTrack) {
        List<String[]> items = new ArrayList<>();
        try {
            Context context = Extensions.appContext();
            if (context == null || Extensions.enabled(context).isEmpty()) return items;
            String uri = link(collectionTrack, TRACK_METADATA);
            if (uri == null) return items;
            if (Extensions.isOn(context, Extensions.TRASH_BIN)) {
                items.add(new String[] {TRASH_SONG,
                        TrashBin.isSongTrashed(uri) ? "Take song out of trash" : "Throw song to trash"});
            }
            if (!actions(context, port -> port.trackActions(uri)).isEmpty()) items.add(new String[] {MORE, MORE_TITLE});
            return items;
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't list the track menu items", e);
            return new ArrayList<>();
        }
    }

    /** The artist menu's items for {@code collectionArtist}, as {@link #trackItems} does the track menu's. */
    public static List<String[]> artistItems(Object collectionArtist) {
        List<String[]> items = new ArrayList<>();
        try {
            Context context = Extensions.appContext();
            if (context == null || Extensions.enabled(context).isEmpty()) return items;
            String uri = link(collectionArtist, ARTIST_METADATA);
            if (uri == null) return items;
            if (Extensions.isOn(context, Extensions.TRASH_BIN)) {
                items.add(new String[] {TRASH_ARTIST,
                        TrashBin.isArtistTrashed(uri) ? "Take artist out of trash" : "Throw artist to trash"});
            }
            if (!actions(context, port -> port.artistActions(uri)).isEmpty()) items.add(new String[] {MORE, MORE_TITLE});
            return items;
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't list the artist menu items", e);
            return new ArrayList<>();
        }
    }

    /**
     * A tap on track menu item {@code id}: {@code trash_song} toggles the menu's song, {@code more}
     * opens the sheet of its actions, and any other id does nothing.
     */
    public static void onTrackItem(String id, Object collectionTrack) {
        try {
            Context context = Extensions.appContext();
            if (context == null || !(TRASH_SONG.equals(id) || MORE.equals(id))) return;
            String uri = link(collectionTrack, TRACK_METADATA);
            if (uri == null) return;
            if (MORE.equals(id)) choose(actions(context, port -> port.trackActions(uri)));
            else TrashBin.setSong(context, uri, !TrashBin.isSongTrashed(uri));
        } catch (Throwable e) {
            Log.w("Spicetify", "Track menu item " + id + " failed", e);
        }
    }

    /** A tap on artist menu item {@code id}, as {@link #onTrackItem}, with {@code trash_artist} for the artist. */
    public static void onArtistItem(String id, Object collectionArtist) {
        try {
            Context context = Extensions.appContext();
            if (context == null || !(TRASH_ARTIST.equals(id) || MORE.equals(id))) return;
            String uri = link(collectionArtist, ARTIST_METADATA);
            if (uri == null) return;
            if (MORE.equals(id)) choose(actions(context, port -> port.artistActions(uri)));
            else TrashBin.setArtist(context, uri, !TrashBin.isArtistTrashed(uri));
        } catch (Throwable e) {
            Log.w("Spicetify", "Artist menu item " + id + " failed", e);
        }
    }

    /**
     * The one item hook M1 adds to the menu of the list {@code uri}, a playlist or Liked Songs: the
     * Spicetify item when a port has an action for it, else Shuffle+ while it's on, else null. What's
     * playing doesn't matter.
     */
    public static String[] playlistItem(String uri) {
        try {
            Context context = Extensions.appContext();
            if (context == null || uri == null) return null;
            if (!uri.startsWith("spotify:playlist:") && !Esperanto.isLikedSongs(uri)) return null;
            if (!playlistActions(context, uri).isEmpty()) return new String[] {MORE, MORE_TITLE};
            if (!Extensions.isOn(context, Extensions.SHUFFLE_PLUS)) return null;
            return new String[] {SHUFFLE_PLAYLIST, SHUFFLE_TITLE};
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't make the playlist menu item", e);
            return null;
        }
    }

    /**
     * A tap on playlist menu item {@code id}: {@code shuffle_playlist} has Shuffle+ play the list
     * {@code uri}, even with nothing playing, {@code more} opens the sheet of the list's actions, and any
     * other id does nothing.
     */
    public static void onPlaylistItem(String id, Object uri) {
        try {
            Context context = Extensions.appContext();
            if (context == null || !(uri instanceof String)) return;
            String list = (String) uri;
            if (SHUFFLE_PLAYLIST.equals(id)) {
                ShufflePlus.shuffle(context, list);
            } else if (MORE.equals(id)) {
                // The menu takes one item, so Shuffle+ moves into the sheet beside the ports' actions.
                List<Port.Action> actions = new ArrayList<>();
                if (Extensions.isOn(context, Extensions.SHUFFLE_PLUS)) {
                    actions.add(new Port.Action(SHUFFLE_TITLE, activity -> ShufflePlus.shuffle(context, list)));
                }
                actions.addAll(playlistActions(context, list));
                choose(actions);
            }
        } catch (Throwable e) {
            Log.w("Spicetify", "Playlist menu item " + id + " failed", e);
        }
    }

    private static List<Port.Action> playlistActions(Context context, String uri) {
        String list = Esperanto.isLikedSongs(uri) ? Esperanto.LIKED_SONGS : uri;
        return actions(context, port -> port.playlistActions(list));
    }

    /**
     * The actions {@code of} every extension that is on, each wrapped to report its own failure. An
     * extension that can't list its actions is left out, with a status line.
     */
    private static List<Port.Action> actions(Context context, Function<Port, List<Port.Action>> of) {
        List<Port.Action> actions = new ArrayList<>();
        for (Port port : Extensions.PORTS) {
            if (!Extensions.isOn(context, port.id)) continue;
            try {
                for (Port.Action action : of.apply(port)) {
                    actions.add(new Port.Action(action.title, activity -> run(port, action, activity)));
                }
            } catch (Throwable e) {
                Log.w("Spicetify", port.title + " couldn't list its menu actions", e);
                Extensions.status(port.id, "Couldn't list its menu actions: " + e);
            }
        }
        return actions;
    }

    private static void run(Port port, Port.Action action, Activity activity) {
        try {
            action.run.accept(activity);
        } catch (Throwable e) {
            Log.w("Spicetify", port.title + " failed at " + action.title, e);
            RandomSong.tell(activity, port.id, action.title + " failed: " + e);
        }
    }

    /** The Spicetify item's sheet: a row for each action, over Spotify's Activity. Posted, so the tap returns first. */
    private static void choose(List<Port.Action> actions) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                if (actions.isEmpty()) return; // turned off since the menu opened
                Activity activity = ActivityTracker.resumed();
                if (activity == null) {
                    Toast.makeText(Extensions.appContext(), "Open the menu again and retry", Toast.LENGTH_LONG).show();
                    return;
                }
                SpotifySheet sheet = new SpotifySheet(activity, MORE_TITLE, null);
                LinearLayout rows = SpotifyStyle.column(sheet.getContext());
                for (Port.Action action : actions) {
                    SpotifyStyle.actionRow(rows, action.title, null, view -> {
                        sheet.dismiss();
                        action.run.accept(activity);
                    });
                }
                sheet.scrolling(rows).secondary("Cancel").show();
            } catch (Throwable e) {
                Log.w("Spicetify", "Couldn't show the Spicetify sheet", e);
            }
        });
    }

    /**
     * The link of the protobuf metadata in {@code target}'s field {@code field}, or null when the
     * field is unset, the link is empty or reflection fails. A reflection failure, such as a missing
     * field after Spotify's protobuf changed, also becomes Trash Bin's status.
     */
    private static String link(Object target, String field) {
        if (target == null) return null;
        try {
            Field metadataField = target.getClass().getDeclaredField(field);
            metadataField.setAccessible(true);
            Object metadata = metadataField.get(target);
            if (metadata == null) return null;
            Object link = metadata.getClass().getMethod("getLink").invoke(metadata);
            if (!(link instanceof String) || ((String) link).isEmpty()) return null;
            remember((String) link, metadata);
            return (String) link;
        } catch (Exception e) {
            Log.w("Spicetify", "Couldn't read the menu's " + field, e);
            Extensions.status(Extensions.TRASH_BIN, "Couldn't read the menu's " + field + ": " + e);
            return null;
        }
    }

    /**
     * What to call {@code uri} in what an extension saves, {name, first artist or null}: as its menu did,
     * which needs no request, or by the playing song's title.
     */
    static String[] label(String uri) {
        synchronized (LABELS) {
            String[] found = LABELS.get(uri);
            if (found != null) return found;
        }
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (state != null && uri.equals(state.trackUri) && state.title != null) {
            return new String[] {state.title, state.artistName};
        }
        return new String[] {uri.startsWith("spotify:artist:") ? "Unnamed artist" : "Unnamed song", null};
    }

    /**
     * Keeps the name in a menu's metadata for {@link #label}: {@code getName()}, and a track's first
     * artist from its {@code artist_} list. Without them only the label is poorer.
     */
    private static void remember(String uri, Object metadata) {
        try {
            Object name = metadata.getClass().getMethod("getName").invoke(metadata);
            if (!(name instanceof String) || ((String) name).isEmpty()) return;
            String by = null;
            if (uri.startsWith("spotify:track:")) {
                Field artists = metadata.getClass().getDeclaredField("artist_");
                artists.setAccessible(true);
                List<?> list = (List<?>) artists.get(metadata);
                if (list != null && !list.isEmpty()) {
                    by = (String) list.get(0).getClass().getMethod("getName").invoke(list.get(0));
                }
            }
            synchronized (LABELS) {
                LABELS.put(uri, new String[] {(String) name, by});
            }
        } catch (Exception e) {
            Log.w("Spicetify", "Couldn't read a name from the menu", e);
        }
    }
}
