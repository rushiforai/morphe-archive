package app.voidhack.extension.applemusic.auto;

import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import java.util.List;

public final class LibraryLists {
    private LibraryLists() {}

    private static boolean enabled() {
        return false;
    }

    public static boolean isAllSongs(List<?> path) {
        return enabled() && isLibrary(path) && path.size() == 3
                && "all_songs".equals(path.get(2));
    }

    private static boolean isLibrary(List<?> path) {
        return path != null && path.size() >= 3 && "__AUTO_ROOT__".equals(path.get(0))
                && "library".equals(path.get(1));
    }

    public static Bundle platformRootHints(String clientPackage, Bundle hints) {
        if (hints == null || !"com.google.android.projection.gearhead".equals(clientPackage)
                || !hints.containsKey("extra_client_version")) return hints;
        // Use the framework's sliced result transport instead of a single compat Messenger parcel.
        Bundle platformHints = new Bundle(hints);
        platformHints.remove("extra_client_version");
        return platformHints;
    }

    public static boolean sendCompleteList(Object parentId) {
        if (!(parentId instanceof String id) || !id.startsWith("__AUTO_ROOT__/library/")) return false;
        return enabled() || LibraryBrowse.enabled() && LibraryBrowse.typeOf(id.substring(id.lastIndexOf('/') + 1)) != 0;
    }

    // Android Auto renders a named section as one scrollable list without its alphabet picker.
    public static String groupTitle(Context context, List<?> path, String title) {
        if (title != null || !isLibrary(path)) return title;
        if (!enabled() && !(LibraryBrowse.enabled() && LibraryBrowse.collectionType(path) != 0)) return null;
        Object section = path.get(path.size() - 1);
        if ("albums".equals(section)) return label(context, "library_filter_all_albums", "All Albums");
        if ("artists".equals(section)) return label(context, "library_filter_all_artists", "All Artists");
        if ("playlists".equals(section)) return label(context, "all_playlists", "All Playlists");
        return label(context, "library_filter_all_songs", "All Songs");
    }

    public static String songsLabel(Context context) {
        return label(context, "songs", "Songs");
    }

    private static String label(Context context, String name, String fallback) {
        Resources resources = context.getResources();
        int id = resources.getIdentifier(name, "string", context.getPackageName());
        if (id == 0) id = resources.getIdentifier(name, "string", "com.apple.android.music");
        return id == 0 ? fallback : resources.getString(id);
    }
}
