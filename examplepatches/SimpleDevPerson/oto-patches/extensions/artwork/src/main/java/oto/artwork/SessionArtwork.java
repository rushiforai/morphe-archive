package oto.artwork;

import android.graphics.Bitmap;
import android.net.Uri;

public final class SessionArtwork {
    private static volatile Cover current;

    private SessionArtwork() {}

    public static synchronized String remember(Bitmap cover, long songId) {
        Cover previous = current;
        if (previous != null && previous.songId == songId && previous.bitmap == cover) {
            return previous.uri == null ? null : previous.uri.toString();
        }
        Uri uri = SessionArtworkProvider.newCoverUri();
        current = new Cover(songId, cover, uri);
        SessionArtworkProvider.updateGrants(previous == null ? null : previous.uri, uri);
        return uri == null ? null : uri.toString();
    }

    public static synchronized void clearIfMissing(Bitmap cover) {
        if (cover != null || current == null) return;
        Uri previous = current.uri;
        current = null;
        SessionArtworkProvider.updateGrants(previous, null);
    }

    static Bitmap forUri(Uri uri) {
        Cover cover = current;
        return cover != null && uri.equals(cover.uri) ? cover.bitmap : null;
    }

    public static Bitmap forNotification(Bitmap original, long songId) {
        Cover cover = current;
        if (cover == null || cover.songId != songId) return original;
        if (original == null || shortestEdge(cover.bitmap) >= shortestEdge(original)) return cover.bitmap;
        return original;
    }

    public static String notificationUri(Object bitmap) {
        Cover cover = current;
        return cover != null && cover.bitmap == bitmap && cover.uri != null ? cover.uri.toString() : null;
    }

    private static int shortestEdge(Bitmap bitmap) {
        return Math.min(bitmap.getWidth(), bitmap.getHeight());
    }

    private static final class Cover {
        final long songId;
        final Bitmap bitmap;
        final Uri uri;

        Cover(long songId, Bitmap bitmap, Uri uri) {
            this.songId = songId;
            this.bitmap = bitmap;
            this.uri = uri;
        }
    }
}
