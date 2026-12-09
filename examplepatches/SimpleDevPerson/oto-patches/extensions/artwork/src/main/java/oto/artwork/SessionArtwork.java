package oto.artwork;

import android.graphics.Bitmap;

public final class SessionArtwork {
    private static final int MAX_THUMBNAIL_EDGE = 256;
    private static volatile Cover current;

    private SessionArtwork() {}

    public static Bitmap remember(Bitmap cover, long songId) {
        Bitmap thumbnail = thumbnail(cover);
        current = new Cover(songId, thumbnail);
        return thumbnail;
    }

    public static void clearIfMissing(Bitmap cover) {
        if (cover == null) current = null;
    }

    public static Bitmap forNotification(Bitmap original, long songId) {
        Cover cover = current;
        return original == null && cover != null && cover.songId == songId ? cover.bitmap : original;
    }

    private static Bitmap thumbnail(Bitmap cover) {
        int width = cover.getWidth();
        int height = cover.getHeight();
        int longest = Math.max(width, height);
        if (longest <= MAX_THUMBNAIL_EDGE) return cover;
        float scale = (float) MAX_THUMBNAIL_EDGE / longest;
        return Bitmap.createScaledBitmap(cover, Math.max(1, Math.round(width * scale)),
                Math.max(1, Math.round(height * scale)), true);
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
