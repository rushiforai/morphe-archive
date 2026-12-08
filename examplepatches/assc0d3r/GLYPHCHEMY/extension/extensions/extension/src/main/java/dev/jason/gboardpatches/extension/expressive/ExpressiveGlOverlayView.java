package dev.jason.gboardpatches.extension.expressive;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.os.SystemClock;
import android.view.TextureView;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** OpenGL ES 2.0 TextureView shader layer ported from Expressive Keyboard's GlLayer. */
public final class ExpressiveGlOverlayView extends TextureView
        implements TextureView.SurfaceTextureListener {
    private static final String VERTEX_SHADER =
            "attribute vec2 aPos;\n"
            + "varying vec2 vUv;\n"
            + "void main() {\n"
            + "  vUv = aPos * 0.5 + 0.5;\n"
            + "  gl_Position = vec4(aPos, 0.0, 1.0);\n"
            + "}\n";

    private static final String FRAGMENT_SHADER =
            "precision mediump float;\n"
            + "varying vec2 vUv;\n"
            + "uniform float uTime;\n"
            + "uniform vec2 uTouch;\n"
            + "uniform vec3 uColor;\n"
            + "void main() {\n"
            + "  float d = length(vUv - uTouch);\n"
            + "  float ripple = sin(d * 24.0 - uTime * 5.0) * exp(-d * 4.5);\n"
            + "  float orb = exp(-d * 3.8) * 0.28;\n"
            + "  float alpha = clamp(orb + max(0.0, ripple) * 0.18, 0.0, 0.42);\n"
            + "  gl_FragColor = vec4(uColor * alpha, alpha);\n"
            + "}\n";

    private volatile int targetFps = 60;
    private volatile float touchU = 0.5f;
    private volatile float touchV = 0.5f;
    private volatile int accentColor = 0xFF6750A4;
    private volatile boolean running;
    private RenderThread renderThread;
    private final Context appContext;

    public ExpressiveGlOverlayView(Context context) {
        super(context);
        Context application = context.getApplicationContext();
        appContext = application != null ? application : context;
        setOpaque(false);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setSurfaceTextureListener(this);
    }

    public void configure(int fps, int color) {
        this.targetFps = Math.max(24, Math.min(120, fps));
        this.accentColor = color;
    }

    public void setTouchNormalized(float u, float v) {
        this.touchU = Math.max(0f, Math.min(1f, u));
        this.touchV = Math.max(0f, Math.min(1f, v));
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        stopThread();
        running = true;
        renderThread = new RenderThread(surface, width, height, appContext);
        renderThread.start();
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
        if (renderThread != null) {
            renderThread.resize(width, height);
        }
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        stopThread();
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture surface) {
    }

    private void stopThread() {
        running = false;
        if (renderThread != null) {
            renderThread.interrupt();
            renderThread = null;
        }
    }

    private final class RenderThread extends Thread {
        private final SurfaceTexture surfaceTexture;
        private final Context context;
        private volatile int width;
        private volatile int height;

        RenderThread(SurfaceTexture surfaceTexture, int width, int height, Context context) {
            super("ExpressiveGL");
            this.surfaceTexture = surfaceTexture;
            this.context = context;
            this.width = Math.max(1, width);
            this.height = Math.max(1, height);
        }

        void resize(int w, int h) {
            this.width = Math.max(1, w);
            this.height = Math.max(1, h);
        }

        @Override
        public void run() {
            EGLDisplay display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
            if (display == EGL14.EGL_NO_DISPLAY) return;
            int[] ver = new int[2];
            if (!EGL14.eglInitialize(display, ver, 0, ver, 1)) return;

            int[] attribs = new int[]{
                    EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                    EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8,
                    EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8,
                    EGL14.EGL_NONE
            };
            EGLConfig[] configs = new EGLConfig[1];
            int[] numCfg = new int[1];
            if (!EGL14.eglChooseConfig(display, attribs, 0, configs, 0, 1, numCfg, 0)
                    || numCfg[0] == 0) {
                EGL14.eglTerminate(display);
                return;
            }
            EGLContext ctx = EGL14.eglCreateContext(display, configs[0], EGL14.EGL_NO_CONTEXT,
                    new int[]{EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE}, 0);
            EGLSurface surf = EGL14.eglCreateWindowSurface(display, configs[0], surfaceTexture,
                    new int[]{EGL14.EGL_NONE}, 0);
            if (ctx == EGL14.EGL_NO_CONTEXT || surf == EGL14.EGL_NO_SURFACE) {
                EGL14.eglTerminate(display);
                return;
            }
            EGL14.eglMakeCurrent(display, surf, surf, ctx);

            int prog = compileProgram(VERTEX_SHADER, FRAGMENT_SHADER);
            FloatBuffer quad = ByteBuffer.allocateDirect(8 * 4).order(ByteOrder.nativeOrder())
                    .asFloatBuffer().put(new float[]{-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f});
            quad.position(0);

            int aPos = GLES20.glGetAttribLocation(prog, "aPos");
            int uTime = GLES20.glGetUniformLocation(prog, "uTime");
            int uTouch = GLES20.glGetUniformLocation(prog, "uTouch");
            int uColor = GLES20.glGetUniformLocation(prog, "uColor");

            long start = SystemClock.uptimeMillis();
            GLES20.glEnable(GLES20.GL_BLEND);
            GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA);

            boolean pausedFrameCleared = false;
            while (running && !isInterrupted()) {
                long frameStart = SystemClock.uptimeMillis();
                ExpressiveThermalGuard.Tier thermal = ExpressiveThermalGuard.poll(context);
                if (thermal == ExpressiveThermalGuard.Tier.PAUSED) {
                    // Clear the last shader frame once, then leave the surface untouched.
                    if (!pausedFrameCleared) {
                        GLES20.glViewport(0, 0, width, height);
                        GLES20.glClearColor(0f, 0f, 0f, 0f);
                        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
                        EGL14.eglSwapBuffers(display, surf);
                        pausedFrameCleared = true;
                    }
                    try {
                        Thread.sleep(250L);
                    } catch (InterruptedException e) {
                        break;
                    }
                    continue;
                }
                pausedFrameCleared = false;
                int fps = Math.min(targetFps, ExpressiveThermalGuard.targetFps(thermal));
                GLES20.glViewport(0, 0, width, height);
                GLES20.glClearColor(0f, 0f, 0f, 0f);
                GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

                if (prog != 0) {
                    GLES20.glUseProgram(prog);
                    GLES20.glUniform1f(uTime, (frameStart - start) / 1000f);
                    GLES20.glUniform2f(uTouch, touchU, 1f - touchV);
                    int c = accentColor;
                    GLES20.glUniform3f(uColor,
                            ((c >> 16) & 0xFF) / 255f,
                            ((c >> 8) & 0xFF) / 255f,
                            (c & 0xFF) / 255f);
                    GLES20.glEnableVertexAttribArray(aPos);
                    GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 0, quad);
                    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
                }

                EGL14.eglSwapBuffers(display, surf);
                long frameMs = 1000L / Math.max(1, fps);
                long spent = SystemClock.uptimeMillis() - frameStart;
                if (spent < frameMs) {
                    try {
                        Thread.sleep(frameMs - spent);
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }

            if (prog != 0) GLES20.glDeleteProgram(prog);
            EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_CONTEXT);
            EGL14.eglDestroySurface(display, surf);
            EGL14.eglDestroyContext(display, ctx);
            EGL14.eglTerminate(display);
        }

        private int compileProgram(String vsSrc, String fsSrc) {
            int vs = loadShader(GLES20.GL_VERTEX_SHADER, vsSrc);
            int fs = loadShader(GLES20.GL_FRAGMENT_SHADER, fsSrc);
            if (vs == 0 || fs == 0) return 0;
            int p = GLES20.glCreateProgram();
            GLES20.glAttachShader(p, vs);
            GLES20.glAttachShader(p, fs);
            GLES20.glLinkProgram(p);
            GLES20.glDeleteShader(vs);
            GLES20.glDeleteShader(fs);
            return p;
        }

        private int loadShader(int type, String src) {
            int s = GLES20.glCreateShader(type);
            GLES20.glShaderSource(s, src);
            GLES20.glCompileShader(s);
            return s;
        }
    }
}
