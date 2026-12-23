/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.webrtc;

/** Test stand-in for the drawer of plain rectangles, whose release() sits in a class WebRTC keeps to its own package. */
public class GlRectDrawer extends GlGenericDrawer {
}

class GlGenericDrawer implements RendererCommon.GlDrawer {
    public void release() {
        EglBase.asked.add("release drawer");
    }
}
