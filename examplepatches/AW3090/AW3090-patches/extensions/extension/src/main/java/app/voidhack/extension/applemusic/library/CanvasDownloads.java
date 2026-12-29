package app.voidhack.extension.applemusic.library;

import static app.voidhack.extension.applemusic.library.MusicReflection.call;
import static app.voidhack.extension.applemusic.library.MusicReflection.text;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/** Danh sách bài đã tải về: mỗi phần tử là {tên, nghệ sĩ, thời lượng ms}. */
public final class CanvasDownloads {
    public static List<String[]> downloaded() throws Exception {
        List<String[]> result = new ArrayList<>();
        for (Object song : MusicLibrary.readSongs(new AtomicBoolean())) {
            if (!(Boolean) call(song, "isDownloaded")) continue;
            long duration = ((Number) call(song, "getPlaybackDuration")).longValue();
            if (duration > 0 && duration < 10000) duration *= 1000; // phòng khi đơn vị là giây
            result.add(new String[] {text(song, "getTitle"), text(song, "getArtistName"), Long.toString(duration)});
        }
        return result;
    }

    private CanvasDownloads() {}
}
