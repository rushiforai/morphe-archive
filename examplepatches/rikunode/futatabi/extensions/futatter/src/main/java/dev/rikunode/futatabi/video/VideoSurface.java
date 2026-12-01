package dev.rikunode.futatabi.video;

import android.graphics.SurfaceTexture;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLExt;
import android.opengl.EGLSurface;
import android.opengl.GLES11Ext;
import android.opengl.GLES20;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.view.Surface;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** Private, synchronous decoder-to-encoder texture pipeline. */
final class VideoSurface implements AutoCloseable {
    private static final String VERTEX = "attribute vec4 p; attribute vec4 uv; uniform mat4 m; varying vec2 t; void main(){gl_Position=p;t=(m*uv).xy;}";
    private static final String FRAGMENT = "#extension GL_OES_EGL_image_external : require\nprecision mediump float; varying vec2 t; uniform samplerExternalOES tex; void main(){gl_FragColor=texture2D(tex,t);}";
    private final Object lock = new Object();
    private final FloatBuffer vertices = buffer(-1,-1, 1,-1, -1,1, 1,1);
    private final FloatBuffer coordinates = buffer(0,0, 1,0, 0,1, 1,1);
    private final float[] matrix = new float[16];
    private final int width, height;
    private EGLDisplay display = EGL14.EGL_NO_DISPLAY;
    private EGLContext context = EGL14.EGL_NO_CONTEXT;
    private EGLSurface eglSurface = EGL14.EGL_NO_SURFACE;
    private HandlerThread callback;
    private SurfaceTexture texture;
    private Surface decoder;
    private int program, textureId;
    private boolean pending;

    VideoSurface(Surface encoder, int w, int h) throws IOException {
        width = w; height = h;
        boolean success = false;
        try {
            display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
            if (display == EGL14.EGL_NO_DISPLAY) throw new IOException("No EGL display");
            int[] versions = new int[2];
            require(EGL14.eglInitialize(display, versions, 0, versions, 1), "EGL init");
            int[] attrs = { EGL14.EGL_RED_SIZE,8, EGL14.EGL_GREEN_SIZE,8,
                    EGL14.EGL_BLUE_SIZE,8, EGL14.EGL_ALPHA_SIZE,8,
                    EGL14.EGL_RENDERABLE_TYPE,EGL14.EGL_OPENGL_ES2_BIT,
                    EGL14.EGL_SURFACE_TYPE,EGL14.EGL_WINDOW_BIT, 0x3142,1, EGL14.EGL_NONE };
            EGLConfig[] configs = new EGLConfig[1];
            int[] count = new int[1];
            require(EGL14.eglChooseConfig(display,attrs,0,configs,0,1,count,0)
                    && count[0] == 1, "EGL config");
            context = EGL14.eglCreateContext(display, configs[0], EGL14.EGL_NO_CONTEXT,
                    new int[]{EGL14.EGL_CONTEXT_CLIENT_VERSION,2,EGL14.EGL_NONE},0);
            require(context != EGL14.EGL_NO_CONTEXT, "EGL context");
            eglSurface = EGL14.eglCreateWindowSurface(display, configs[0], encoder,
                    new int[]{EGL14.EGL_NONE},0);
            require(eglSurface != EGL14.EGL_NO_SURFACE, "EGL surface");
            require(EGL14.eglMakeCurrent(display, eglSurface, eglSurface, context), "EGL current");
            int[] ids = new int[1];
            GLES20.glGenTextures(1, ids, 0); textureId = ids[0];
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, textureId);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_WRAP_S,GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_WRAP_T,GLES20.GL_CLAMP_TO_EDGE);
            int vs = shader(GLES20.GL_VERTEX_SHADER, VERTEX);
            int fs = shader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT);
            program = GLES20.glCreateProgram();
            GLES20.glAttachShader(program,vs); GLES20.glAttachShader(program,fs);
            GLES20.glLinkProgram(program);
            GLES20.glDeleteShader(vs); GLES20.glDeleteShader(fs);
            GLES20.glGetProgramiv(program,GLES20.GL_LINK_STATUS,count,0);
            require(count[0] != 0, "GL link");
            require(GLES20.glGetError() == GLES20.GL_NO_ERROR, "GL setup");
            texture = new SurfaceTexture(textureId);
            callback = new HandlerThread("futatabi-video-frame");
            callback.start();
            texture.setOnFrameAvailableListener(ignored -> {
                synchronized (lock) { pending = true; lock.notifyAll(); }
            }, new Handler(callback.getLooper()));
            decoder = new Surface(texture);
            success = true;
        } finally { if (!success) close(); }
    }

    Surface decoderSurface() { return decoder; }

    void draw(long timeUs, long deadline) throws IOException {
        synchronized (lock) {
            long until = Math.min(deadline, SystemClock.elapsedRealtime() + 3000);
            while (!pending) {
                long left = until - SystemClock.elapsedRealtime();
                if (left <= 0) throw new IOException("Decoded frame unavailable");
                try { lock.wait(left); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); throw new IOException("Video compression interrupted");
                }
            }
            pending = false;
        }
        texture.updateTexImage();
        texture.getTransformMatrix(matrix);
        GLES20.glViewport(0,0,width,height);
        GLES20.glUseProgram(program);
        int p = GLES20.glGetAttribLocation(program,"p"), uv = GLES20.glGetAttribLocation(program,"uv");
        GLES20.glEnableVertexAttribArray(p); GLES20.glEnableVertexAttribArray(uv);
        vertices.position(0); coordinates.position(0);
        GLES20.glVertexAttribPointer(p,2,GLES20.GL_FLOAT,false,0,vertices);
        GLES20.glVertexAttribPointer(uv,2,GLES20.GL_FLOAT,false,0,coordinates);
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(program,"m"),1,false,matrix,0);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,textureId);
        GLES20.glUniform1i(GLES20.glGetUniformLocation(program,"tex"),0);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4);
        require(GLES20.glGetError() == GLES20.GL_NO_ERROR, "GL draw");
        require(EGLExt.eglPresentationTimeANDROID(display,eglSurface,timeUs * 1000L),"EGL timestamp");
        require(EGL14.eglSwapBuffers(display,eglSurface),"EGL swap");
    }

    private static FloatBuffer buffer(float... values) {
        FloatBuffer b = ByteBuffer.allocateDirect(values.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        b.put(values); b.position(0); return b;
    }

    private static int shader(int type, String code) throws IOException {
        int id = GLES20.glCreateShader(type);
        GLES20.glShaderSource(id,code); GLES20.glCompileShader(id);
        int[] status = new int[1];
        GLES20.glGetShaderiv(id,GLES20.GL_COMPILE_STATUS,status,0);
        if (status[0] == 0) { GLES20.glDeleteShader(id); throw new IOException("GL shader compile"); }
        return id;
    }

    private static void require(boolean condition, String error) throws IOException {
        if (!condition) throw new IOException(error);
    }

    @Override public void close() {
        if (decoder != null) decoder.release();
        if (texture != null) texture.release();
        if (callback != null) callback.quitSafely();
        if (display != EGL14.EGL_NO_DISPLAY) {
            if (context != EGL14.EGL_NO_CONTEXT) {
                if (program != 0) GLES20.glDeleteProgram(program);
                if (textureId != 0) GLES20.glDeleteTextures(1,new int[]{textureId},0);
            }
            EGL14.eglMakeCurrent(display,EGL14.EGL_NO_SURFACE,EGL14.EGL_NO_SURFACE,EGL14.EGL_NO_CONTEXT);
            if (eglSurface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display,eglSurface);
            if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display,context);
            EGL14.eglReleaseThread();
            EGL14.eglTerminate(display);
        }
    }
}
