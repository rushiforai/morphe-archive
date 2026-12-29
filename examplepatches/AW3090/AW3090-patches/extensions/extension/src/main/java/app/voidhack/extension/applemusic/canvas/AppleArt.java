package app.voidhack.extension.applemusic.canvas;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import app.voidhack.extension.applemusic.library.AppleLyricsSource;

/** Bài có Animated art của Apple Music thì không dùng Spotify Canvas. */
final class AppleArt {
    private static final long DAY = 24L * 60 * 60 * 1000;

    /** Kết quả đã lưu: 1 là có, -1 là chắc chắn không, 0 là chưa biết. */
    static int known(Context c, String title, String artist) {
        return Long.signum(c.getSharedPreferences("voidhack_apple_art", Context.MODE_PRIVATE)
                .getLong(title + "\n" + artist, 0));
    }

    /** Gọi ngoài main thread. Lỗi hoặc mất mạng thì coi như không có. */
    static boolean has(Context c, String mediaId, String title, String artist, long durationMs) {
        SharedPreferences seen = c.getSharedPreferences("voidhack_apple_art", Context.MODE_PRIVATE);
        String key = title + "\n" + artist;
        // Số dương là "có", số âm là "không"; trị tuyệt đối là lúc kiểm tra.
        long saved = seen.getLong(key, 0);
        if (saved != 0 && System.currentTimeMillis() - Math.abs(saved) < (saved > 0 ? 30 : 7) * DAY)
            return saved > 0;
        ConnectivityManager network = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (network.getActiveNetwork() == null) return saved > 0;
        try {
            Boolean found = AppleLyricsSource.hasAnimatedArt(mediaId, title, artist, durationMs);
            if (found == null) return false;
            seen.edit().putLong(key, found ? System.currentTimeMillis() : -System.currentTimeMillis()).apply();
            return found;
        } catch (Exception e) {
            android.util.Log.w("Canvas", "animated art check failed", e);
            return saved > 0;
        }
    }
}
