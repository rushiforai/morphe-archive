/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;

import android.graphics.SurfaceTexture;
import android.opengl.EGL14;
import android.view.Surface;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.webrtc.EglBase;
import org.webrtc.VideoFrame;

import java.util.Arrays;

/** The film is drawn with WebRTC's own classes, two of which it keeps to its own package. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CallVideoGlTest {
    @Before @After public void forget() {
        EglBase.asked.clear();
    }

    @Test public void aFrameIsDrawnAndShownThroughWebRtcsOwnClasses() throws Exception {
        CallVideoGl gl = new CallVideoGl(new Surface(new SurfaceTexture(0)), EGL14.EGL_NO_CONTEXT);
        gl.black();
        gl.draw(new VideoFrame(640, 360), new int[]{0, 140, 640, 360});
        gl.show(33_000_000L);
        gl.release();
        assertEquals(Arrays.asList("context true", "surface", "current", "draw 640x360 in 0,140 640x360", "show 33000000",
                "release drawer", "release frames", "release context"), EglBase.asked);
    }
}
