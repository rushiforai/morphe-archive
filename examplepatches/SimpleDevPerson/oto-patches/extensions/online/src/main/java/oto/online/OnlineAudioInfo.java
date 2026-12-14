package oto.online;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.TextView;
import java.util.Map;
import java.util.WeakHashMap;
import oto.catalog.OnlineSource;

public final class OnlineAudioInfo {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, AudioStreamInfo> SELECTED = new LruCache<>(24);
    private static final Map<TextView, String> VIEWS = new WeakHashMap<>();

    private OnlineAudioInfo() {}

    public static boolean bind(TextView view, String path) {
        String video = OnlineSource.videoId(path);
        if (video == null) {
            VIEWS.remove(view);
            return false;
        }
        VIEWS.put(view, video);
        view.setText(label(video));
        return true;
    }

    static void selected(Uri uri, AudioStreamInfo stream) {
        String video = OnlineSource.videoId(uri.toString());
        if (video == null) return;
        if (stream == null) SELECTED.remove(video);
        else SELECTED.put(video, stream);
        MAIN.post(() -> {
            for (Map.Entry<TextView, String> view : VIEWS.entrySet()) {
                TextView text = view.getKey();
                if (text != null && video.equals(view.getValue())) text.setText(label(video));
            }
        });
    }

    private static String label(String video) {
        AudioStreamInfo stream = SELECTED.get(video);
        return stream == null ? AudioStreamInfo.FORMAT : stream.label();
    }
}
