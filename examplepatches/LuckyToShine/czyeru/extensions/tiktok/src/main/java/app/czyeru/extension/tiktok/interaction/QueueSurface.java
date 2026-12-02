/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.extension.tiktok.interaction;

import android.graphics.ImageFormat;
import android.media.Image;
import android.media.ImageReader;
import android.os.Handler;
import android.os.HandlerThread;
import android.view.Surface;
import app.czyeru.extension.shared.Logger;

/**
 * A surface nobody sees, for the profile queue's videos off the screen (#292). The player draws
 * each frame into it and the frame is let go at once, so a video's sound keeps going with no page
 * to show it. One small reader serves every video, made the first time one asks.
 */
final class QueueSurface {
    private static ImageReader frames;

    private QueueSurface() { }

    static synchronized Surface get() {
        if (frames == null) {
            HandlerThread thread = new HandlerThread("hushfeed-queue-surface");
            thread.start();
            ImageReader reader = ImageReader.newInstance(64, 64, ImageFormat.PRIVATE, 2);
            reader.setOnImageAvailableListener(QueueSurface::letGo, new Handler(thread.getLooper()));
            frames = reader;
        }
        return frames.getSurface();
    }

    private static void letGo(ImageReader reader) {
        try {
            Image frame = reader.acquireLatestImage();
            if (frame != null) frame.close();
        } catch (Throwable error) {
            Logger.printException(() -> "Could not let a background queue frame go", error);
        }
    }
}
