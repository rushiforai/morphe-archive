/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.graphics.Matrix;
import android.opengl.EGLContext;
import android.opengl.GLES20;
import android.view.Surface;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Draws a call's video frames on the encoder's surface with WebRTC's own drawing, the same classes
 * Telegram's screens draw them with, so a frame that's a texture stays one and a turned picture
 * comes out upright. All of it runs on {@link CallFilm}'s thread.
 */
final class CallVideoGl {
    private static final String BASE = "org.webrtc.EglBase";
    private static final String BASE_14 = "org.webrtc.EglBase14Impl";
    private static final String FRAME = "org.webrtc.VideoFrame";
    private static final String FRAME_DRAWER = "org.webrtc.VideoFrameDrawer";
    private static final String DRAWER = "org.webrtc.RendererCommon$GlDrawer";
    private static final String RECT_DRAWER = "org.webrtc.GlRectDrawer";

    private final Object base;
    private final Object frames;
    private final Object rects;
    private final Method draw;
    private final Method swap;

    CallVideoGl(Surface surface, Object shared) throws ReflectiveOperationException {
        ClassLoader loader = CallVideoGl.class.getClassLoader();
        Class<?> impl = Class.forName(BASE_14, true, loader);
        Object recordable = Class.forName(BASE, true, loader).getField("CONFIG_RECORDABLE").get(null);
        swap = open(impl.getMethod("swapBuffers", long.class));
        Class<?> frameDrawer = Class.forName(FRAME_DRAWER, true, loader);
        draw = open(frameDrawer.getMethod("drawFrame", Class.forName(FRAME, false, loader), Class.forName(DRAWER, false, loader),
                Matrix.class, int.class, int.class, int.class, int.class));
        base = open(impl.getConstructor(EGLContext.class, int[].class)).newInstance(shared, recordable);
        try {
            open(impl.getMethod("createSurface", Surface.class)).invoke(base, surface);
            open(impl.getMethod("makeCurrent")).invoke(base);
            frames = frameDrawer.getConstructor().newInstance();
            rects = Class.forName(RECT_DRAWER, true, loader).getConstructor().newInstance();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            quietly(base, "release");
            throw failure;
        }
    }

    void black() {
        GLES20.glClearColor(0, 0, 0, 1);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
    }

    /** Draws [frame] in [box] and waits until it's drawn, so the frame can be let go. */
    void draw(Object frame, int[] box) throws ReflectiveOperationException {
        draw.invoke(frames, frame, rects, null, box[0], box[1], box[2], box[3]);
        GLES20.glFinish();
    }

    /** Hands what's drawn to the encoder as the picture at [ns]. */
    void show(long ns) throws ReflectiveOperationException {
        swap.invoke(base, ns);
    }

    void release() {
        quietly(rects, "release");
        quietly(frames, "release");
        quietly(base, "release");
    }

    /** WebRTC keeps its context, and the class its drawer gets release() from, to its own package. */
    private static <T extends AccessibleObject> T open(T member) {
        member.setAccessible(true);
        return member;
    }

    private static void quietly(Object owner, String method) {
        try {
            open(owner.getClass().getMethod(method)).invoke(owner);
        } catch (InvocationTargetException | RuntimeException dead) {
            // The graphics context went first, and what it held went with it.
        } catch (ReflectiveOperationException unreadable) {
            // The same classes were just used, so there's no such build.
        }
    }
}
