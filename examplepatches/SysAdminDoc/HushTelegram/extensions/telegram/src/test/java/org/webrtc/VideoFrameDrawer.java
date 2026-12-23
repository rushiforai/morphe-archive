/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.webrtc;

import android.graphics.Matrix;

/** Test stand-in for the class that draws a frame, whatever kind it is. */
public class VideoFrameDrawer {
    public void drawFrame(VideoFrame frame, RendererCommon.GlDrawer drawer, Matrix more, int x, int y, int width, int height) {
        EglBase.asked.add("draw " + frame.getRotatedWidth() + "x" + frame.getRotatedHeight() + " in " + x + "," + y + " " + width + "x" + height);
    }

    public void release() {
        EglBase.asked.add("release frames");
    }
}
