/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.apng;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Plays animated PNGs in Sync's image viewer. The viewer shows a PNG with its still-image view, so an
 * animated one is moved to the zoomable view it shows GIFs with.
 */
@SuppressWarnings("unused")
public final class ApngViewer {
    private static final int MAX_BYTES = 16 << 20;
    // The longer side frames are shown at, about a phone screen's width.
    private static final int MAX_SIDE = 1080;
    private static final ExecutorService DECODER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ApngViewer() {
    }

    /** Called as the viewer [fragment] shows the downloaded [file] as a still image. */
    public static void open(Object fragment, File file) {
        if (file == null || file.length() > MAX_BYTES) return;
        DECODER.execute(() -> {
            try {
                byte[] data = read(file);
                if (!Apng.animated(data, Math.min(data.length, Apng.HEAD_BYTES))) return;
                Apng.Animation animation = Apng.parse(data);
                if (animation == null) return;
                // The first frame is drawn before switching views, so the viewer never shows blank.
                Apng.Player player = new Apng.Player(animation, MAX_SIDE, false);
                android.graphics.Bitmap first = player.render();
                if (first == null) return;
                MAIN.post(() -> {
                    Drawable image = new AnimatedApng(animation, player, first, true);
                    // Sync's views only draw a few drawable types, among them a transition.
                    showNative(fragment, new TransitionDrawable(new Drawable[]{image, image}));
                });
            } catch (IOException | RuntimeException error) {
                Log.w("MixSync", "Animated image unavailable: " + error.getClass().getSimpleName());
            }
        });
    }

    private static byte[] read(File file) throws IOException {
        byte[] data = new byte[(int) file.length()];
        try (FileInputStream input = new FileInputStream(file)) {
            int at = 0;
            while (at < data.length) {
                int read = input.read(data, at, data.length - at);
                if (read < 0) break;
                at += read;
            }
        }
        return data;
    }

    // Bridge to Sync, written during patching.

    /** Shows [image] in the viewer [fragment]'s zoomable view instead of its still-image view, if still open. */
    public static void showNative(Object fragment, Drawable image) {
        throw new UnsupportedOperationException();
    }
}
