/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.webrtc;

import android.opengl.EGLContext;
import android.view.Surface;

import java.util.ArrayList;
import java.util.List;

/** Test stand-in for WebRTC's graphics context, with what's asked of any of them in {@link #asked}. */
public interface EglBase {
    int[] CONFIG_RECORDABLE = {0x3142, 1};

    List<String> asked = new ArrayList<>();
}

/** The one that shares Android's own kind of context. WebRTC keeps the class to its own package. */
class EglBase14Impl implements EglBase {
    public EglBase14Impl(EGLContext shared, int[] config) {
        asked.add("context " + (config == CONFIG_RECORDABLE));
    }

    public void createSurface(Surface surface) {
        asked.add("surface");
    }

    public void makeCurrent() {
        asked.add("current");
    }

    public void swapBuffers(long ns) {
        asked.add("show " + ns);
    }

    public void release() {
        asked.add("release context");
    }
}
