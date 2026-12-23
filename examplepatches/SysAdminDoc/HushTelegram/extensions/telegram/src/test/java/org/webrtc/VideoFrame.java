/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.webrtc;

/** Test stand-in for one frame of a call's video, which counts how often it's held. */
public class VideoFrame {
    private final int width;
    private final int height;
    public int holds = 1;

    public VideoFrame(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void retain() {
        holds++;
    }

    public void release() {
        holds--;
    }

    public int getRotatedWidth() {
        return width;
    }

    public int getRotatedHeight() {
        return height;
    }
}
