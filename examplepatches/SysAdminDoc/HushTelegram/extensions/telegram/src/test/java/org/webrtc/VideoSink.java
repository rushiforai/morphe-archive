/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.webrtc;

/** Test stand-in for the receiver WebRTC hands a call's video frames to. */
public interface VideoSink {
    void onFrame(VideoFrame frame);
}
