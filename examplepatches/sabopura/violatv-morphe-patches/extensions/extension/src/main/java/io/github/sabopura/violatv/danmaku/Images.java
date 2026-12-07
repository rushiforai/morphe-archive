package io.github.sabopura.violatv.danmaku;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.emotes.Emotes;

/**
 * The emote images danmaku draws, and chat.layers' strip: read in the background the first time a message names
 * them, then kept (the least used let go first) up to [BUDGET] bytes. An emote flies as its name until its image is
 * here; an animated one flies as its first frame. An error that is no failure of the network or of the server stops
 * the feature that asked for the image ([Retry]).
 */
public final class Images {
    static final long BUDGET = 6L * 1024 * 1024;
    /** Kept images by address, the least used first. */
    private static final LinkedHashMap<String, Bitmap> KEPT = new LinkedHashMap<>(64, 0.75f, true);
    /**
     * Which address is being read, on one thread, and when one that failed in a way that may pass (the network, a busy
     * server, a Wi-Fi's login page) is read again; one the server refused (gone, too big) never (QA 1.1.0, Q6-R2-55,
     * Q13). A read that waited past [STALE_MILLIS] for its turn (its message flew long ago), or till the stream was left,
     * is let go: the image is asked for again when a message names it again.
     */
    static final Retry NETWORK = new Retry(1);
    static final long STALE_MILLIS = 30_000;
    private static long bytes;

    private Images() {
    }

    /** The image at [url] for danmaku, or null while it isn't here (and then it is asked for, once). */
    static Bitmap get(String url) {
        return get(url, Features.DANMAKU_CHAT);
    }

    /** The image at [url] for [feature], or null while it isn't here (and then it is asked for, once). */
    public static synchronized Bitmap get(String url, int feature) {
        Bitmap known = KEPT.get(url);
        if (known == null) {
            long asked = Retry.clock.getAsLong();
            NETWORK.read(url, feature, () -> Retry.clock.getAsLong() - asked <= STALE_MILLIS, () -> load(url));
        }
        return known;
    }

    static void load(String url) throws IOException {
        byte[] read = Emotes.fetch(url);
        Bitmap image = BitmapFactory.decodeByteArray(read, 0, read.length);
        // A whole answer that is no image may be a Wi-Fi's login page: asked again after a wait. The emote shows as its name meanwhile.
        if (image == null) throw new Retry.Unexpected(url + " is no image");
        keep(url, image);
    }

    static synchronized void keep(String url, Bitmap image) {
        KEPT.put(url, image);
        bytes += image.getByteCount();
        for (Iterator<Map.Entry<String, Bitmap>> it = KEPT.entrySet().iterator(); bytes > BUDGET && it.hasNext(); ) {
            Map.Entry<String, Bitmap> eldest = it.next();
            if (eldest.getKey().equals(url)) continue;
            bytes -= eldest.getValue().getByteCount();
            it.remove();
        }
    }
}
