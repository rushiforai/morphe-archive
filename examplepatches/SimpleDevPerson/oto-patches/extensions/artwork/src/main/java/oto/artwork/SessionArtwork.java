package oto.artwork;

import android.graphics.Bitmap;

public final class SessionArtwork {
    private static volatile Cover current;

    private SessionArtwork() {}

    public static void remember(Bitmap cover, long songId) {
        current = new Cover(songId, cover);
    }

    public static void clearIfMissing(Bitmap cover) {
        if (cover == null) current = null;
    }

    public static Bitmap forNotification(Bitmap original, long songId) {
        Cover cover = current;
        return original == null && cover != null && cover.songId == songId ? cover.bitmap : original;
    }

    private static final class Cover {
        final long songId;
        final Bitmap bitmap;

        Cover(long songId, Bitmap bitmap) {
            this.songId = songId;
            this.bitmap = bitmap;
        }
    }
}
