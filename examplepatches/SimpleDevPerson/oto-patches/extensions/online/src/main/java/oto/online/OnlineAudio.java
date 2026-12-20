package oto.online;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import java.io.IOException;
import java.util.Collections;

public final class OnlineAudio {
    private OnlineAudio() {}

    public static boolean isOnline(Uri source) {
        return source != null && OnlineSearch.streamUri(source.toString()) != null;
    }

    public static boolean warmIfOnline(String path) {
        Uri source = OnlineSearch.streamUri(path);
        if (source == null) return false;
        // Resolve on a network worker and let the native engine clear its speculative next source.
        YouTubeAudioProvider.warm(source);
        return true;
    }

    public static void prepare(MediaPlayer player, Context context, Uri source, AudioAttributes attributes)
            throws IOException {
        try {
            player.setDataSource(context, source);
            player.setAudioAttributes(attributes);
            player.prepare();
            return;
        } catch (IOException | RuntimeException error) {
            player.reset();
        }
        try {
            for (AudioStreamInfo stream : YouTubeAudioProvider.sources(source)) {
                try {
                    player.setDataSource(context, Uri.parse(stream.url),
                            Collections.singletonMap("android-allow-cross-domain-redirect", "0"));
                    player.setAudioAttributes(attributes);
                    player.prepare();
                    OnlineAudioInfo.selected(source, stream);
                    return;
                } catch (IOException | RuntimeException error) {
                    player.reset();
                }
            }
        } catch (IOException ignored) {
            YouTubeAudioProvider.invalidate(source);
            throw ignored;
        }
        YouTubeAudioProvider.invalidate(source);
        throw new IOException("L’audio di YouTube non è disponibile");
    }
}
