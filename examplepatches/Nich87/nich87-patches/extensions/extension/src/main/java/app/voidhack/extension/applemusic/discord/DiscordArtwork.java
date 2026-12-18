package app.voidhack.extension.applemusic.discord;

import android.media.MediaMetadata;
import android.net.Uri;
import android.util.LruCache;

import java.util.List;

import static app.voidhack.extension.applemusic.library.UnavailableCatalog.isArtworkAuthority;
import static app.voidhack.extension.applemusic.library.UnavailableCatalog.normalizeArtworkUrl;

final class DiscordArtwork {
    private static final String[] KEYS = {MediaMetadata.METADATA_KEY_ALBUM_ART_URI,
            MediaMetadata.METADATA_KEY_ART_URI, MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI};
    private final LruCache<String, String> resolved = new LruCache<>(16);

    String from(MediaMetadata metadata, String packageName) {
        String previous = null;
        for (String key : KEYS) {
            String raw = metadata.getString(key);
            if (raw == null || raw.isEmpty() || raw.equals(previous)) continue;
            previous = raw;
            String image = resolved.get(raw);
            if (image != null) return image;
            image = normalizeArtworkUrl(raw.startsWith("content://") ? libraryUrl(Uri.parse(raw), packageName) : raw, 512);
            if (!image.isEmpty() && image.length() <= 300) {
                resolved.put(raw, image);
                return image;
            }
        }
        return null;
    }

    private static String libraryUrl(Uri uri, String packageName) {
        if (!isArtworkAuthority(packageName, uri.getAuthority())) return null;
        List<String> path = uri.getPathSegments();
        if (path.size() < 3 || !"library".equals(path.get(0))) return null;
        try {
            int type = Integer.parseInt(path.get(1));
            long id = Long.parseLong(path.get(2));
            String track = uri.getQueryParameter("trackPid");
            String token = uri.getQueryParameter("token");
            long trackId = track == null ? 0 : Long.parseLong(track);
            // The provider's database lookup can return early while the media library is opening.
            String cached = normalizeArtworkUrl(cachedArtwork(id, token), 512);
            if (cached.isEmpty() && trackId != 0) cached = normalizeArtworkUrl(cachedArtwork(trackId, token), 512);
            return cached.isEmpty() ? resolveLibraryArtwork(type, id, trackId, token) : cached;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    // Bound to ArtworkContentProvider's original URL lookup at patch time.
    private static String resolveLibraryArtwork(int type, long id, long track, String token) { return null; }

    private static String cachedArtwork(long id, String token) { return null; }
}
