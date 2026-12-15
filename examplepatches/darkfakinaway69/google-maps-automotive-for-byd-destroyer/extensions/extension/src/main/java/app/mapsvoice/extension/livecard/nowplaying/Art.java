package app.mapsvoice.extension.livecard.nowplaying;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadata;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** The song's picture: from the player's metadata, or loaded from the address it gives. */
final class Art {
    private static final int SIZE_PX = 320;
    private static String lastUri;
    private static Bitmap lastBitmap;

    private Art() {
    }

    static Bitmap bitmapOf(MediaMetadata m) {
        if (m == null) return null;
        for (String k : new String[]{MediaMetadata.METADATA_KEY_ALBUM_ART, MediaMetadata.METADATA_KEY_ART,
                MediaMetadata.METADATA_KEY_DISPLAY_ICON}) {
            Bitmap b = m.getBitmap(k);
            if (b != null) return b;
        }
        return null;
    }

    static String uriOf(MediaMetadata m) {
        if (m == null) return null;
        for (String k : new String[]{MediaMetadata.METADATA_KEY_ALBUM_ART_URI, MediaMetadata.METADATA_KEY_ART_URI,
                MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI}) {
            String u = m.getString(k);
            if (!TextUtils.isEmpty(u)) return u;
        }
        return null;
    }

    static synchronized Bitmap cached(String uri) {
        return uri != null && uri.equals(lastUri) ? lastBitmap : null;
    }

    /** Off the main thread. */
    static Bitmap load(Context context, String uri) {
        try {
            byte[] data;
            Uri u = Uri.parse(uri);
            String scheme = u.getScheme();
            if ("http".equals(scheme) || "https".equals(scheme)) {
                HttpURLConnection c = (HttpURLConnection) new URL(uri).openConnection();
                try {
                    c.setConnectTimeout(8000);
                    c.setReadTimeout(8000);
                    try (InputStream in = c.getInputStream()) {
                        data = read(in);
                    }
                } finally {
                    c.disconnect();
                }
            } else {
                try (InputStream in = context.getContentResolver().openInputStream(u)) {
                    if (in == null) return null;
                    data = read(in);
                }
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
            BitmapFactory.Options options = new BitmapFactory.Options();
            int sample = 1;
            while (Math.min(bounds.outWidth, bounds.outHeight) / (sample * 2) >= SIZE_PX) sample *= 2;
            options.inSampleSize = sample;
            Bitmap b = BitmapFactory.decodeByteArray(data, 0, data.length, options);
            if (b != null) {
                synchronized (Art.class) {
                    lastUri = uri;
                    lastBitmap = b;
                }
            }
            return b;
        } catch (Throwable t) {
            Log.w(NowPlaying.TAG, "could not load the song's picture", t);
            return null;
        }
    }

    private static byte[] read(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        return out.toByteArray();
    }
}
