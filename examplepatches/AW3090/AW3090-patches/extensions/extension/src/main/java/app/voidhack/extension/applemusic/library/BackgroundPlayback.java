package app.voidhack.extension.applemusic.library;

import android.content.Context;
import java.util.Locale;

/** Công tắc giữ nhạc phát tiếp khi vuốt tắt app khỏi danh sách gần đây. */
public final class BackgroundPlayback {
    private BackgroundPlayback() {}

    public static boolean keepPlaying(Context c) {
        return c.getSharedPreferences("voidhack_background", Context.MODE_PRIVATE).getBoolean("keep", true);
    }

    static void set(Context c, boolean on) {
        c.getSharedPreferences("voidhack_background", Context.MODE_PRIVATE).edit().putBoolean("keep", on).apply();
    }

    static String title() {
        return pick("Phát nhạc khi tắt app", "Keep playing after closing", "アプリを閉じても再生を続ける",
            "앱을 닫아도 계속 재생", "关闭应用后继续播放", "關閉應用程式後繼續播放");
    }

    static String summary() {
        return pick("Vuốt app khỏi danh sách gần đây, nhạc vẫn chạy nền",
            "Music continues after you swipe the app away",
            "最近のアプリから消しても音楽は再生され続けます",
            "최근 앱에서 밀어 내도 음악이 계속 재생됩니다",
            "从最近任务划掉应用后音乐仍会继续播放",
            "從最近工作滑掉應用程式後音樂仍會繼續播放");
    }

    private static String pick(String vi, String en, String ja, String ko, String zhCn, String zhTw) {
        Locale locale = Locale.getDefault();
        switch (locale.getLanguage()) {
            case "vi": return vi;
            case "ja": return ja;
            case "ko": return ko;
            case "zh":
                return "Hant".equals(locale.getScript()) || "TW".equals(locale.getCountry())
                    || "HK".equals(locale.getCountry()) ? zhTw : zhCn;
            default: return en;
        }
    }
}
