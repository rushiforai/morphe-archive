package io.github.sabopura.violatv.danmaku;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.IOException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.emotes.Emotes;

/**
 * The emote images danmaku draws: read in the background the first time a message names them, then kept
 * (the least used let go first) up to [BUDGET] bytes. An emote flies as its name until its image is here; an
 * animated one flies as its first frame.
 */
final class Images {
    static final long BUDGET = 6L * 1024 * 1024;
    /** Kept images by address, the least used first. */
    private static final LinkedHashMap<String, Bitmap> KEPT = new LinkedHashMap<>(64, 0.75f, true);
    /** Addresses being read, or that couldn't be had this time the app runs; an image let go may be read again. */
    private static final Set<String> ASKED = new HashSet<>();
    private static long bytes;
    /** Where images are read: one thread of the app's own, made when first needed. */
    private static Executor io;

    private Images() {
    }

    /** The image at [url], or null while it isn't here (and then it is asked for, once). */
    static synchronized Bitmap get(String url) {
        Bitmap known = KEPT.get(url);
        if (known == null && ASKED.add(url)) {
            if (io == null) io = Executors.newSingleThreadExecutor();
            io.execute(() -> load(url));
        }
        return known;
    }

    static void load(String url) {
        try {
            byte[] read = Emotes.fetch(url);
            Bitmap image = BitmapFactory.decodeByteArray(read, 0, read.length);
            if (image != null) keep(url, image);
        } catch (IOException failed) {
            // No network, or gone: the emote flies as its name.
        } catch (Throwable error) {
            Guard.failed(Features.DANMAKU_CHAT, error);
        }
    }

    static synchronized void keep(String url, Bitmap image) {
        KEPT.put(url, image);
        bytes += image.getByteCount();
        for (Iterator<Map.Entry<String, Bitmap>> it = KEPT.entrySet().iterator(); bytes > BUDGET && it.hasNext(); ) {
            Map.Entry<String, Bitmap> eldest = it.next();
            if (eldest.getKey().equals(url)) continue;
            bytes -= eldest.getValue().getByteCount();
            ASKED.remove(eldest.getKey());
            it.remove();
        }
    }
}
