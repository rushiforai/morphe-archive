package me.toidicakhia.extension.locket.camera;

import android.graphics.SurfaceTexture;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Size;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Live Fisheye preview: wraps the CameraX PreviewView surface provider
 * (via a reflective {@link Proxy}, since the app's CameraX classes are
 * R8-obfuscated) so that while the Fisheye style is selected at
 * surface-request time, camera frames are routed through a small
 * GLES2 renderer that applies the recovered lens warp (k = 0.35,
 * ca = 1/240) and the mode-12 color grade with the recovered tone
 * curve, then presented on an overlay TextureView inside the
 * PreviewView.
 *
 * <p>Every failure path before the surface is provided delegates to
 * the stock provider, so a GPU init failure leaves the stock preview
 * untouched. While a warp session is engaged, switching the style
 * re-reads the current preset per frame: non-Fisheye styles render an
 * identity copy until the next surface request restores the stock path.
 */
public final class LocketPreviewWarp {

    private static final Object OVERLAY_TAG = new Object();
    private static final String TAG = "LocketPreviewWarp";
    /**
     * GL_TEXTURE_EXTERNAL_OES.
     */
    private static final int GL_TEXTURE_EXTERNAL_OES = 0x8D65;

    private static final WeakHashMap<Object, WeakReference<Object>> WRAPPED = new WeakHashMap<>();
    private static final ExecutorService CALLBACK_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "LocketPreviewWarpCb");
        thread.setDaemon(true);
        return thread;
    });
    private static final AtomicBoolean GL_UNAVAILABLE = new AtomicBoolean(false);

    private static Renderer renderer;

    private LocketPreviewWarp() {}

    /**
     * Entry point called from the patched provider-fetch site with
     * (previewView, stockProvider). Returns a proxy that intercepts
     * surface requests while Fisheye is selected, or the stock
     * provider unchanged when wrapping is not possible.
     */
    public static Object wrapPreviewSurfaceProvider(Object previewView, Object provider) {
        if (previewView == null || provider == null || GL_UNAVAILABLE.get()) {
            return provider;
        }
        try {
            Class<?> providerInterface = findProviderInterface(previewView, provider);
            if (providerInterface == null) {
                return provider;
            }
            synchronized (WRAPPED) {
                WeakReference<Object> existingRef = WRAPPED.get(provider);
                Object existing = existingRef != null ? existingRef.get() : null;
                if (existing != null) {
                    return existing;
                }
                WeakReference<Object> viewRef = new WeakReference<>(previewView);
                WeakReference<Object> providerRef = new WeakReference<>(provider);
                InvocationHandler handler = (proxy, method, args) -> {
                    String name = method.getName();
                    Object currentProvider = providerRef.get();
                    if (args == null || args.length == 0) {
                        if ("toString".equals(name)) {
                            return "LocketPreviewWarpProxy(" + currentProvider + ")";
                        }
                        if ("hashCode".equals(name)) {
                            return System.identityHashCode(proxy);
                        }
                        if (currentProvider == null) {
                            return null;
                        }
                        try {
                            return method.invoke(currentProvider, args);
                        } catch (InvocationTargetException error) {
                            throw error.getCause() != null ? error.getCause() : error;
                        }
                    }
                    if ("equals".equals(name)) {
                        return proxy == args[0];
                    }
                    if (args.length == 1 && isSurfaceRequestMethod(providerInterface, method)) {
                        if (currentProvider == null) {
                            return null;
                        }
                        Object currentView = viewRef.get();
                        if (currentView == null) {
                            return delegate(currentProvider, method, args[0]);
                        }
                        return handleRequest(currentView, currentProvider, method, args[0]);
                    }
                    if (currentProvider == null) {
                        return null;
                    }
                    try {
                        return method.invoke(currentProvider, args);
                    } catch (InvocationTargetException error) {
                        throw error.getCause() != null ? error.getCause() : error;
                    }
                };
                Object proxy = Proxy.newProxyInstance(
                        providerInterface.getClassLoader(), new Class<?>[] {providerInterface}, handler);
                WRAPPED.put(provider, new WeakReference<>(proxy));
                return proxy;
            }
        } catch (Throwable error) {
            LocketLogger.e(TAG, "Could not wrap preview surface provider", error);
            return provider;
        }
    }

    /**
     * Hook on {@code PreviewView.setImplementationMode}. Locket asks for PERFORMANCE, a SurfaceView
     * that is composited outside the window: a RenderEffect then samples an empty hole and paints a
     * flat sheet over the camera. COMPATIBLE is a TextureView, which effects can read. The mode is
     * fixed before the camera binds, so it cannot wait until a style is picked.
     */
    public static Object previewMode(Object mode) {
        return textureMode(mode, android.os.Build.VERSION.SDK_INT >= 31 && !LocketSettings.isPaused());
    }

    static Object textureMode(Object mode, boolean wanted) {
        if (!wanted || !(mode instanceof Enum)) {
            return mode;
        }
        for (Object candidate : ((Enum<?>) mode).getDeclaringClass().getEnumConstants()) {
            if ("COMPATIBLE".equals(((Enum<?>) candidate).name())) {
                return candidate;
            }
        }
        return mode;
    }

    /**
     * Radial fisheye scale from the recovered lens equation.
     */
    static float fisheyeScale(float k, float radiusSquared) {
        float clamped = Math.max(k, -0.45f);
        return (1.0f + clamped * radiusSquared) / (1.0f + 2.0f * clamped);
    }

    private static Class<?> findProviderInterface(Object previewView, Object provider) {
        try {
            Method getter = previewView.getClass().getMethod("getSurfaceProvider");
            Class<?> returnType = getter.getReturnType();
            if (returnType != null && returnType.isInterface()) {
                return returnType;
            }
        } catch (Throwable ignored) {
            // fall through to interface scan
        }
        for (Class<?> iface : provider.getClass().getInterfaces()) {
            if (isSurfaceProviderInterface(iface)) {
                return iface;
            }
        }
        return null;
    }

    private static boolean isSurfaceProviderInterface(Class<?> iface) {
        if (!iface.isInterface()) {
            return false;
        }
        for (Method method : iface.getMethods()) {
            if (method.getParameterCount() == 1) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSurfaceRequestMethod(Class<?> providerInterface, Method method) {
        for (Method candidate : providerInterface.getMethods()) {
            if (candidate.getName().equals(method.getName())
                    && candidate.getParameterCount() == method.getParameterCount()) {
                return true;
            }
        }
        return false;
    }

    private static Object handleRequest(Object previewView, Object provider, Method method, Object request) {
        try {
            // On API 33+ the live Fisheye preview is handled by a
            // RenderEffect RuntimeShader on the stock TextureView (see
            // LocketFilmStyle); engaging the surface warp there would
            // double-warp and churn sessions, so delegate to stock.
            if (android.os.Build.VERSION.SDK_INT >= 33
                    || !LocketSettings.isCameraFilmStyleActive()
                    || !"fisheye".equals(LocketSettings.getCameraFilmStyle())
                    || GL_UNAVAILABLE.get()
                    || !(previewView instanceof ViewGroup)) {
                return delegate(provider, method, request);
            }
            View preview = (View) previewView;
            if (preview.getWidth() == 0 || preview.getHeight() == 0) {
                return delegate(provider, method, request);
            }
            Renderer current = renderer();
            if (current == null) {
                return delegate(provider, method, request);
            }
            Session session = new Session(previewView, provider, method, request);
            LocketLogger.d(TAG, "Fisheye preview surface requested");
            ensureOverlay((ViewGroup) previewView, session);
            current.engage(session);
            return null;
        } catch (Throwable error) {
            LocketLogger.e(TAG, "Preview warp engage failed; using stock provider", error);
            try {
                return delegate(provider, method, request);
            } catch (Throwable delegateError) {
                throw new RuntimeException(delegateError);
            }
        }
    }

    private static Object delegate(Object provider, Method method, Object request) {
        try {
            method.invoke(provider, request);
            return null;
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause() != null ? error.getCause() : error;
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw new RuntimeException(cause);
        } catch (IllegalAccessException error) {
            throw new RuntimeException(error);
        }
    }

    private static synchronized Renderer renderer() {
        if (renderer == null) {
            renderer = new Renderer();
        }
        return renderer;
    }

    // ------------------------------------------------------------------
    // Overlay TextureView inside the PreviewView (main thread)
    // ------------------------------------------------------------------

    private static void ensureOverlay(ViewGroup previewView, Session session) {
        View existing = findOverlay(previewView);
        if (existing != null) {
            previewView.post(() -> {
                if (!previewView.isAttachedToWindow()) {
                    session.failEngage();
                    return;
                }
                existing.setVisibility(View.VISIBLE);
                session.overlayReady(existing);
            });
            return;
        }
        previewView.post(() -> {
            if (previewView.getWidth() == 0 || !previewView.isAttachedToWindow()) {
                session.failEngage();
                return;
            }
            View overlay = findOverlay(previewView);
            if (overlay == null) {
                TextureView textureView = new TextureView(previewView.getContext());
                textureView.setTag(OVERLAY_TAG);
                textureView.setClickable(false);
                textureView.setFocusable(false);
                textureView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                textureView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
                    @Override
                    public void onSurfaceTextureAvailable(SurfaceTexture surfaceTexture, int width, int height) {
                        Renderer current = renderer;
                        if (current != null) {
                            current.attachDisplay(textureView, surfaceTexture, width, height);
                        }
                    }

                    @Override
                    public void onSurfaceTextureSizeChanged(SurfaceTexture surfaceTexture, int width, int height) {
                        Renderer current = renderer;
                        if (current != null) {
                            current.resizeDisplay(textureView, surfaceTexture, width, height);
                        }
                    }

                    @Override
                    public boolean onSurfaceTextureDestroyed(SurfaceTexture surfaceTexture) {
                        Renderer current = renderer;
                        if (current != null) {
                            current.displayDestroyed(textureView, surfaceTexture);
                        }
                        return true;
                    }

                    @Override
                    public void onSurfaceTextureUpdated(SurfaceTexture surfaceTexture) {}
                });
                previewView.addView(
                        textureView,
                        new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                overlay = textureView;
            }
            session.overlayReady(overlay);
        });
    }

    private static View findOverlay(ViewGroup previewView) {
        for (int i = 0; i < previewView.getChildCount(); i++) {
            View child = previewView.getChildAt(i);
            if (child.getTag() == OVERLAY_TAG) {
                return child;
            }
        }
        return null;
    }

    /**
     * Hides (never removes) the overlay for a PreviewView with no active
     * warp session. Removing/recreating the view racy against a new
     * engage can strand a surface request unprovided; a GONE overlay is
     * transparent to the stock preview underneath and is reused by the
     * next Fisheye engage.
     */
    private static void hideOverlay(View previewView) {
        if (!(previewView instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) previewView;
        group.post(() -> {
            Renderer currentRenderer = renderer;
            if (currentRenderer != null) {
                Session active = currentRenderer.current;
                if (active == null) {
                    active = currentRenderer.pending;
                }
                if (active != null && active.previewView() == previewView) {
                    return;
                }
            }
            View overlay = findOverlay(group);
            if (overlay != null) {
                overlay.setVisibility(View.GONE);
            }
        });
    }

    // ------------------------------------------------------------------
    // Session state
    // ------------------------------------------------------------------

    static final class Session {
        final WeakReference<Object> previewViewRef;
        final Object provider;
        final Method method;
        final Object request;
        private boolean provided;
        private boolean failed;
        private boolean delegated;
        // Renderer-thread confined below.
        SurfaceTexture inputTexture;
        Surface inputSurface;
        int inputTextureId;
        int streamWidth;
        int streamHeight;
        int displayWidth;
        int displayHeight;

        Session(Object previewView, Object provider, Method method, Object request) {
            this.previewViewRef = new WeakReference<>(previewView);
            this.provider = provider;
            this.method = method;
            this.request = request;
        }

        synchronized boolean isProvided() {
            return provided;
        }

        synchronized boolean isFailed() {
            return failed;
        }

        synchronized boolean isTerminated() {
            return failed || provided;
        }

        synchronized void markFailed() {
            failed = true;
        }

        boolean provideOnce(Runnable provideAction) {
            synchronized (this) {
                if (failed || provided || delegated) {
                    return false;
                }
                provideAction.run();
                provided = true;
                return true;
            }
        }

        void overlayReady(View overlay) {
            Renderer current = renderer;
            if (current != null) {
                current.onOverlayReady(this);
            }
        }

        boolean failEngage() {
            synchronized (this) {
                if (provided || delegated) {
                    return false;
                }
                failed = true;
                delegated = true;
            }
            try {
                delegate(provider, method, request);
            } catch (Throwable error) {
                LocketLogger.e(TAG, "Stock delegate after engage failure failed", error);
            }
            return true;
        }

        Object previewView() {
            return previewViewRef.get();
        }
    }

    // ------------------------------------------------------------------
    // GLES renderer thread
    // ------------------------------------------------------------------

    private static final class Renderer {
        private final HandlerThread thread = new HandlerThread(TAG);
        private final Handler handler;

        // EGL/GL state (renderer thread only).
        private EGLDisplay eglDisplay = EGL14.EGL_NO_DISPLAY;
        private EGLContext eglContext = EGL14.EGL_NO_CONTEXT;
        private EGLConfig eglConfig;
        private EGLSurface eglSurface = EGL14.EGL_NO_SURFACE;
        private Surface displaySurface;
        private Session displaySurfaceOwner;
        private EGLSurface pbufferSurface = EGL14.EGL_NO_SURFACE;
        private int programOrient;
        private int programWarp;
        private int fboId;
        private int fboTextureId;
        private int fboWidth;
        private int fboHeight;
        private FloatBuffer quadBuffer;

        private volatile Session current;
        private volatile Session pending;
        // Sessions whose input surface was retired from drawing but not
        // yet released. Releasing a camera Surface immediately on
        // cleanup lets the still-closing CameraX graph fail with "Could
        // not retrieve native Surface" / GRAPH_ERROR, so release is
        // deferred (renderer thread) and capped.
        private final List<Session> retired = new ArrayList<>();
        private static final int DRAW_ERROR_INITIAL_BURST = 3;
        private static final long DRAW_ERROR_LOG_INTERVAL_MS = 10_000L;

        private WeakReference<View> displayViewRef;
        private SurfaceTexture displayTexture;
        private int displayTextureWidth;
        private int displayTextureHeight;
        private int drawErrorCount;
        private long lastDrawErrorLogMs;
        private int suppressedDrawErrors;

        Renderer() {
            thread.start();
            handler = new Handler(thread.getLooper());
        }

        void engage(Session session) {
            handler.post(() -> engageOnThread(session));
        }

        void onOverlayReady(Session session) {
            handler.post(() -> {
                if (pending == session) {
                    maybeStart(session);
                }
            });
        }

        void attachDisplay(View view, SurfaceTexture surfaceTexture, int width, int height) {
            handler.post(() -> updateDisplayOnThread(view, surfaceTexture, width, height));
        }

        void resizeDisplay(View view, SurfaceTexture surfaceTexture, int width, int height) {
            handler.post(() -> updateDisplayOnThread(view, surfaceTexture, width, height));
        }

        private void updateDisplayOnThread(View view, SurfaceTexture surfaceTexture, int width, int height) {
            boolean textureChanged = (displayTexture != surfaceTexture);
            displayViewRef = new WeakReference<>(view);
            displayTexture = surfaceTexture;
            if (width > 0 && height > 0) {
                displayTextureWidth = width;
                displayTextureHeight = height;
            }
            Session active = current;
            if (active != null && !active.isFailed() && active.isProvided()) {
                Object preview = active.previewView();
                if (preview instanceof View && isDescendant(view, (View) preview)) {
                    try {
                        if ((textureChanged || eglSurface == EGL14.EGL_NO_SURFACE) && ensureGlReady()) {
                            createDisplaySurface(active);
                        }
                        if (width > 0 && height > 0) {
                            active.displayWidth = width;
                            active.displayHeight = height;
                        } else if (eglSurface != EGL14.EGL_NO_SURFACE && eglDisplay != EGL14.EGL_NO_DISPLAY) {
                            int[] queriedWidth = new int[1];
                            int[] queriedHeight = new int[1];
                            EGL14.eglQuerySurface(eglDisplay, eglSurface, EGL14.EGL_WIDTH, queriedWidth, 0);
                            EGL14.eglQuerySurface(eglDisplay, eglSurface, EGL14.EGL_HEIGHT, queriedHeight, 0);
                            if (queriedWidth[0] > 0 && queriedHeight[0] > 0) {
                                active.displayWidth = queriedWidth[0];
                                active.displayHeight = queriedHeight[0];
                            }
                        }
                        drawFrame(active);
                    } catch (Throwable error) {
                        LocketLogger.e(TAG, "Preview warp display update failed", error);
                    }
                }
                return;
            }
            Session target = active != null ? active : pending;
            if (target != null) {
                maybeStart(target);
            }
        }

        void displayDestroyed(View view, SurfaceTexture surfaceTexture) {
            handler.post(() -> {
                boolean wasActiveTexture = (displayTexture == surfaceTexture);
                if (wasActiveTexture) {
                    displayTexture = null;
                    displayTextureWidth = 0;
                    displayTextureHeight = 0;
                    destroyDisplaySurface();
                }
                if (current != null) {
                    Object preview = current.previewView();
                    if (wasActiveTexture || (preview instanceof View && isDescendant(view, (View) preview))) {
                        cleanupSession(current);
                    }
                }
            });
        }

        private static boolean isDescendant(View view, View ancestor) {
            for (ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
                if (parent == ancestor) {
                    return true;
                }
            }
            return false;
        }

        private void engageOnThread(Session session) {
            if (session.isTerminated()) {
                return;
            }
            if (GL_UNAVAILABLE.get()) {
                session.failEngage();
                return;
            }
            if (pending != null && pending != session) {
                pending.failEngage();
                pending = null;
            }
            if (current != null && current != session) {
                cleanupSession(current);
                current = null;
            }
            Size size = findRequestSize(session.request);
            if (size == null || size.getWidth() <= 0 || size.getHeight() <= 0) {
                LocketLogger.w(TAG, "No stream size on preview request; stock preview");
                session.failEngage();
                return;
            }
            session.streamWidth = size.getWidth();
            session.streamHeight = size.getHeight();
            pending = session;
            maybeStart(session);
        }

        private void maybeStart(Session session) {
            if (session.isTerminated()) {
                return;
            }
            if (displayTexture == null || displayViewRef == null || displayViewRef.get() == null) {
                return;
            }
            Object preview = session.previewView();
            View displayView = displayViewRef.get();
            if (preview == null || !(preview instanceof View) || !isDescendant(displayView, (View) preview)) {
                return;
            }
            try {
                if (!ensureGlReady()) {
                    markUnavailable(session);
                    return;
                }
                createInputSurface(session);
                createDisplaySurface(session);
                registerClosedCallback(session);
                if (!session.provideOnce(() -> provideSurface(session))) {
                    cleanupSession(session);
                    if (pending == session) {
                        pending = null;
                    }
                    return;
                }
                pending = null;
                current = session;
                drawErrorCount = 0;
                suppressedDrawErrors = 0;
                lastDrawErrorLogMs = 0L;
                LocketLogger.d(TAG,
                        "Fisheye live preview engaged (" + session.streamWidth + "x" + session.streamHeight + ")");
            } catch (Throwable error) {
                LocketLogger.e(TAG, "Preview warp start failed; stock preview", error);
                cleanupSession(session);
                if (pending == session) {
                    pending = null;
                }
                session.failEngage();
            }
        }

        private void markUnavailable(Session session) {
            GL_UNAVAILABLE.set(true);
            cleanupSession(session);
            if (pending == session) {
                pending = null;
            }
            session.failEngage();
        }

        private boolean ensureGlReady() {
            if (eglDisplay != EGL14.EGL_NO_DISPLAY && programWarp != 0) {
                return true;
            }
            EGLDisplay display = EGL14.EGL_NO_DISPLAY;
            EGLContext context = EGL14.EGL_NO_CONTEXT;
            EGLSurface pbuffer = EGL14.EGL_NO_SURFACE;
            int orientProgram = 0;
            int warpProgram = 0;
            boolean displayInitialized = false;
            boolean madeCurrent = false;
            try {
                display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
                if (display == EGL14.EGL_NO_DISPLAY) {
                    return false;
                }
                int[] version = new int[2];
                if (!EGL14.eglInitialize(display, version, 0, version, 1)) {
                    return false;
                }
                displayInitialized = true;
                int[] configAttribs = {
                    EGL14.EGL_RED_SIZE,
                    8,
                    EGL14.EGL_GREEN_SIZE,
                    8,
                    EGL14.EGL_BLUE_SIZE,
                    8,
                    EGL14.EGL_ALPHA_SIZE,
                    8,
                    EGL14.EGL_RENDERABLE_TYPE,
                    EGL14.EGL_OPENGL_ES2_BIT,
                    EGL14.EGL_NONE
                };
                EGLConfig[] configs = new EGLConfig[1];
                int[] numConfigs = new int[1];
                if (!EGL14.eglChooseConfig(display, configAttribs, 0, configs, 0, 1, numConfigs, 0)
                        || numConfigs[0] == 0) {
                    return false;
                }
                EGLConfig config = configs[0];
                int[] contextAttribs = {EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE};
                context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, contextAttribs, 0);
                if (context == EGL14.EGL_NO_CONTEXT) {
                    return false;
                }
                int[] pbufferAttribs = {EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE};
                pbuffer = EGL14.eglCreatePbufferSurface(display, config, pbufferAttribs, 0);
                if (pbuffer == EGL14.EGL_NO_SURFACE) {
                    return false;
                }
                if (!EGL14.eglMakeCurrent(display, pbuffer, pbuffer, context)) {
                    return false;
                }
                madeCurrent = true;
                orientProgram = createProgram(QUAD_VERTEX, ORIENT_FRAGMENT);
                if (orientProgram == 0) {
                    return false;
                }
                warpProgram = createProgram(QUAD_VERTEX, WARP_FRAGMENT);
                if (warpProgram == 0) {
                    return false;
                }
                FloatBuffer quad = makeQuadBuffer();
                if (!checkGlError("init")) {
                    return false;
                }
                eglDisplay = display;
                eglConfig = config;
                eglContext = context;
                pbufferSurface = pbuffer;
                programOrient = orientProgram;
                programWarp = warpProgram;
                quadBuffer = quad;
                display = EGL14.EGL_NO_DISPLAY;
                context = EGL14.EGL_NO_CONTEXT;
                pbuffer = EGL14.EGL_NO_SURFACE;
                orientProgram = 0;
                warpProgram = 0;
                displayInitialized = false;
                madeCurrent = false;
                return true;
            } finally {
                if (orientProgram != 0) {
                    GLES20.glDeleteProgram(orientProgram);
                }
                if (warpProgram != 0) {
                    GLES20.glDeleteProgram(warpProgram);
                }
                if (display != EGL14.EGL_NO_DISPLAY) {
                    if (madeCurrent) {
                        EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
                    }
                    if (pbuffer != EGL14.EGL_NO_SURFACE) {
                        EGL14.eglDestroySurface(display, pbuffer);
                    }
                    if (context != EGL14.EGL_NO_CONTEXT) {
                        EGL14.eglDestroyContext(display, context);
                    }
                    if (displayInitialized) {
                        EGL14.eglTerminate(display);
                    }
                }
            }
        }

        private void createInputSurface(Session session) {
            int[] textures = new int[1];
            GLES20.glGenTextures(1, textures, 0);
            session.inputTextureId = textures[0];
            GLES20.glBindTexture(GL_TEXTURE_EXTERNAL_OES, session.inputTextureId);
            GLES20.glTexParameteri(GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);

            session.inputTexture = new SurfaceTexture(session.inputTextureId);
            session.inputTexture.setDefaultBufferSize(session.streamWidth, session.streamHeight);
            session.inputSurface = new Surface(session.inputTexture);
            SurfaceTexture.OnFrameAvailableListener listener = surfaceTexture -> {
                final Session captured = session;
                handler.post(() -> drawFrame(captured));
            };
            if (Build.VERSION.SDK_INT >= 29) {
                session.inputTexture.setOnFrameAvailableListener(listener, handler);
            } else {
                session.inputTexture.setOnFrameAvailableListener(listener);
            }
        }

        private void createDisplaySurface(Session session) {
            destroyDisplaySurface();
            Surface surfaceObj = new Surface(displayTexture);
            EGLSurface surface =
                    EGL14.eglCreateWindowSurface(eglDisplay, eglConfig, surfaceObj, new int[] {EGL14.EGL_NONE}, 0);
            if (surface == EGL14.EGL_NO_SURFACE) {
                surfaceObj.release();
                throw new IllegalStateException("EGL window surface creation failed");
            }
            displaySurface = surfaceObj;
            eglSurface = surface;
            displaySurfaceOwner = session;
            int[] width = new int[1];
            int[] height = new int[1];
            EGL14.eglQuerySurface(eglDisplay, surface, EGL14.EGL_WIDTH, width, 0);
            EGL14.eglQuerySurface(eglDisplay, surface, EGL14.EGL_HEIGHT, height, 0);
            int[] viewSize = displayViewSize();
            session.displayWidth =
                    width[0] > 0 ? width[0] : (displayTextureWidth > 0 ? displayTextureWidth : viewSize[0]);
            session.displayHeight =
                    height[0] > 0 ? height[0] : (displayTextureHeight > 0 ? displayTextureHeight : viewSize[1]);
            if (session.displayWidth <= 0 || session.displayHeight <= 0) {
                destroyDisplaySurface();
                throw new IllegalStateException("Display surface has no size");
            }
            if (!EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
                destroyDisplaySurface();
                throw new IllegalStateException("eglMakeCurrent(display) failed");
            }
        }

        private void destroyDisplaySurface() {
            if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
                if (pbufferSurface != EGL14.EGL_NO_SURFACE && eglContext != EGL14.EGL_NO_CONTEXT) {
                    EGL14.eglMakeCurrent(eglDisplay, pbufferSurface, pbufferSurface, eglContext);
                } else {
                    EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
                }
                if (eglSurface != EGL14.EGL_NO_SURFACE) {
                    EGL14.eglDestroySurface(eglDisplay, eglSurface);
                    eglSurface = EGL14.EGL_NO_SURFACE;
                }
            } else {
                eglSurface = EGL14.EGL_NO_SURFACE;
            }
            if (displaySurface != null) {
                displaySurface.release();
                displaySurface = null;
            }
            displaySurfaceOwner = null;
        }

        private int[] displayViewSize() {
            View view = displayViewRef != null ? displayViewRef.get() : null;
            if (view == null) {
                return new int[] {0, 0};
            }
            return new int[] {view.getWidth(), view.getHeight()};
        }

        private void registerClosedCallback(Session session) {
            try {
                Method setter = findSurfaceClosedSetter(session.request);
                if (setter == null) {
                    return;
                }
                Class<?> callbackType = setter.getParameterTypes()[1];
                InvocationHandler callbackHandler = (proxy, method, args) -> {
                    String name = method.getName();
                    if (method.getDeclaringClass() == Object.class) {
                        if ("toString".equals(name)) {
                            return "LocketPreviewWarpClosedCallback";
                        }
                        if ("hashCode".equals(name)) {
                            return System.identityHashCode(proxy);
                        }
                        if ("equals".equals(name)) {
                            return proxy == (args != null && args.length > 0 ? args[0] : null);
                        }
                    }
                    handler.post(() -> {
                        if (current == session) {
                            cleanupSession(session);
                            current = null;
                        }
                    });
                    return null;
                };
                Object callback = Proxy.newProxyInstance(
                        callbackType.getClassLoader(), new Class<?>[] {callbackType}, callbackHandler);
                setter.invoke(session.request, CALLBACK_EXECUTOR, callback);
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Could not register surface-closed callback", error);
            }
        }

        private void provideSurface(Session session) {
            Method provide = findProvideSurface(session.request);
            if (provide == null) {
                throw new IllegalStateException("provideSurface not found on request");
            }
            Class<?> consumerType = provide.getParameterTypes()[2];
            InvocationHandler consumerHandler = (proxy, method, args) -> {
                String name = method.getName();
                if (method.getDeclaringClass() == Object.class) {
                    if ("toString".equals(name)) {
                        return "LocketPreviewWarpSurfaceConsumer";
                    }
                    if ("hashCode".equals(name)) {
                        return System.identityHashCode(proxy);
                    }
                    if ("equals".equals(name)) {
                        return proxy == (args != null && args.length > 0 ? args[0] : null);
                    }
                }
                return null;
            };
            Object consumer = Proxy.newProxyInstance(
                    consumerType.getClassLoader(), new Class<?>[] {consumerType}, consumerHandler);
            try {
                provide.invoke(session.request, session.inputSurface, CALLBACK_EXECUTOR, consumer);
            } catch (InvocationTargetException error) {
                throw new RuntimeException(error.getCause() != null ? error.getCause() : error);
            } catch (IllegalAccessException error) {
                throw new RuntimeException(error);
            }
        }

        private void drawFrame(Session session) {
            if (current != session) {
                // Superseded/retired session: drain the latest frame so
                // the camera producer does not stall while its graph
                // closes, but render nothing.
                if (session.inputTexture != null
                        && eglSurface != EGL14.EGL_NO_SURFACE
                        && eglDisplay != EGL14.EGL_NO_DISPLAY
                        && EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
                    try {
                        GLES20.glBindTexture(GL_TEXTURE_EXTERNAL_OES, session.inputTextureId);
                        session.inputTexture.updateTexImage();
                    } catch (Throwable ignored) {
                    }
                }
                return;
            }
            if (session.isFailed() || eglSurface == EGL14.EGL_NO_SURFACE || session.inputTexture == null) {
                return;
            }
            try {
                if (!EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
                    return;
                }
                session.inputTexture.updateTexImage();
                float[] matrix = new float[16];
                session.inputTexture.getTransformMatrix(matrix);
                int[] oriented = orientedSize(matrix, session.streamWidth, session.streamHeight);
                ensureFbo(oriented[0], oriented[1]);

                // Pass 1: resolve camera texture (with stream transform)
                // into an oriented 2D framebuffer texture.
                GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fboId);
                GLES20.glViewport(0, 0, fboWidth, fboHeight);
                GLES20.glUseProgram(programOrient);
                GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
                GLES20.glBindTexture(GL_TEXTURE_EXTERNAL_OES, session.inputTextureId);
                GLES20.glUniform1i(GLES20.glGetUniformLocation(programOrient, "uTex"), 0);
                GLES20.glUniformMatrix3fv(GLES20.glGetUniformLocation(programOrient, "uTexMatrix"), 1, false,
                        toMat3(matrix), 0);
                drawQuad(GLES20.glGetAttribLocation(programOrient, "aPos"));

                // Pass 2: fisheye warp + mode-12 grade to the display.
                GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
                GLES20.glViewport(0, 0, session.displayWidth, session.displayHeight);
                GLES20.glUseProgram(programWarp);
                GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, fboTextureId);
                GLES20.glUniform1i(GLES20.glGetUniformLocation(programWarp, "uTex"), 0);
                GLES20.glUniform2f(GLES20.glGetUniformLocation(programWarp, "uOutSize"),
                        session.displayWidth, session.displayHeight);
                GLES20.glUniform2f(GLES20.glGetUniformLocation(programWarp, "uInSize"), fboWidth, fboHeight);
                PresetValues values = currentPresetValues();
                GLES20.glUniform1f(GLES20.glGetUniformLocation(programWarp, "uFisheyeK"), values.k);
                GLES20.glUniform1f(GLES20.glGetUniformLocation(programWarp, "uCA"), values.ca);
                GLES20.glUniform1f(GLES20.glGetUniformLocation(programWarp, "uSaturation"), values.saturation);
                GLES20.glUniform1f(GLES20.glGetUniformLocation(programWarp, "uGrade"), values.grade);
                drawQuad(GLES20.glGetAttribLocation(programWarp, "aPos"));
                EGL14.eglSwapBuffers(eglDisplay, eglSurface);
            } catch (Throwable error) {
                logDrawError(error);
            }
        }

        private void logDrawError(Throwable error) {
            long nowMs = System.nanoTime() / 1_000_000L;
            drawErrorCount++;
            if (drawErrorCount <= DRAW_ERROR_INITIAL_BURST
                    || nowMs - lastDrawErrorLogMs >= DRAW_ERROR_LOG_INTERVAL_MS) {
                int suppressed = suppressedDrawErrors;
                suppressedDrawErrors = 0;
                lastDrawErrorLogMs = nowMs;
                String msg = suppressed > 0
                        ? "Preview warp draw failed (" + suppressed + " similar errors suppressed)"
                        : "Preview warp draw failed";
                LocketLogger.e(TAG, msg, error);
            } else {
                suppressedDrawErrors++;
            }
        }

        private void ensureFbo(int width, int height) {
            if (width == fboWidth && height == fboHeight && fboId != 0) {
                return;
            }
            if (fboTextureId != 0) {
                int[] delete = {fboTextureId};
                GLES20.glDeleteTextures(1, delete, 0);
                fboTextureId = 0;
            }
            if (fboId != 0) {
                int[] delete = {fboId};
                GLES20.glDeleteFramebuffers(1, delete, 0);
                fboId = 0;
            }
            int[] texture = new int[1];
            GLES20.glGenTextures(1, texture, 0);
            fboTextureId = texture[0];
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, fboTextureId);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, width, height, 0, GLES20.GL_RGBA,
                    GLES20.GL_UNSIGNED_BYTE, null);
            int[] framebuffer = new int[1];
            GLES20.glGenFramebuffers(1, framebuffer, 0);
            fboId = framebuffer[0];
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fboId);
            GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D,
                    fboTextureId, 0);
            int status = GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER);
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
            if (status != GLES20.GL_FRAMEBUFFER_COMPLETE) {
                throw new IllegalStateException("FBO incomplete: " + status);
            }
            fboWidth = width;
            fboHeight = height;
        }

        private void drawQuad(int posLoc) {
            GLES20.glEnableVertexAttribArray(posLoc);
            GLES20.glVertexAttribPointer(posLoc, 2, GLES20.GL_FLOAT, false, 0, quadBuffer);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
            GLES20.glDisableVertexAttribArray(posLoc);
        }

        private void cleanupSession(Session session) {
            if (session == null) {
                return;
            }
            Object preview = session.previewView();
            LocketLogger.d(
                    TAG,
                    "Ending preview warp session (stream " + session.streamWidth + "x" + session.streamHeight
                            + ", provided=" + session.isProvided() + ")");
            if (displaySurfaceOwner == session || current == session) {
                destroyDisplaySurface();
            }
            session.markFailed();
            if (pending == session) {
                pending = null;
            }
            if (current == session) {
                current = null;
            }
            // Deferred release: the old CameraX graph may still submit
            // requests against this surface while it closes.
            retireInput(session);
            if (preview instanceof View) {
                hideOverlay((View) preview);
            }
        }

        private void retireInput(Session session) {
            if (session.inputTexture == null && session.inputSurface == null && session.inputTextureId == 0) {
                return;
            }
            if (!retired.contains(session)) {
                retired.add(session);
            }
            while (retired.size() > 8) {
                releaseInput(retired.remove(0));
            }
            handler.postDelayed(() -> releaseInput(session), 4000);
        }

        private void releaseInput(Session session) {
            if (session.isProvided() && current == session) {
                return;
            }
            retired.remove(session);
            if (session.inputSurface != null) {
                session.inputSurface.release();
                session.inputSurface = null;
            }
            if (session.inputTexture != null) {
                session.inputTexture.release();
                session.inputTexture = null;
            }
            if (session.inputTextureId != 0) {
                if (eglDisplay != EGL14.EGL_NO_DISPLAY && eglContext != EGL14.EGL_NO_CONTEXT) {
                    EGLSurface targetSurface = pbufferSurface != EGL14.EGL_NO_SURFACE ? pbufferSurface : eglSurface;
                    if (targetSurface != EGL14.EGL_NO_SURFACE) {
                        EGL14.eglMakeCurrent(eglDisplay, targetSurface, targetSurface, eglContext);
                    }
                    int[] delete = {session.inputTextureId};
                    GLES20.glDeleteTextures(1, delete, 0);
                    if (eglSurface != EGL14.EGL_NO_SURFACE && targetSurface != eglSurface) {
                        EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext);
                    }
                }
                session.inputTextureId = 0;
            }
        }

        private PresetValues currentPresetValues() {
            PresetValues values = new PresetValues();
            if (LocketSettings.isCameraFilmStyleActive() && "fisheye".equals(LocketSettings.getCameraFilmStyle())) {
                LocketFilmStyle.Preset preset = LocketFilmStyle.presetFor("fisheye");
                values.k = (float) preset.fisheyeK;
                values.ca = preset.previewChromaticAberration ? (float) preset.ca : 0f;
                values.saturation = (float) preset.saturation;
                values.grade = 1f;
            }
            return values;
        }
    }

    private static final class PresetValues {
        float k;
        float ca;
        float saturation = 1f;
        float grade;
    }

    // ------------------------------------------------------------------
    // GL helpers
    // ------------------------------------------------------------------

    private static FloatBuffer makeQuadBuffer() {
        float[] quad = {-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f};
        ByteBuffer buffer = ByteBuffer.allocateDirect(quad.length * 4);
        buffer.order(ByteOrder.nativeOrder());
        FloatBuffer result = buffer.asFloatBuffer();
        result.put(quad);
        result.position(0);
        return result;
    }

    private static int createProgram(String vertexSource, String fragmentSource) {
        int vertex = loadShader(GLES20.GL_VERTEX_SHADER, vertexSource);
        if (vertex == 0) {
            return 0;
        }
        int fragment = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource);
        if (fragment == 0) {
            GLES20.glDeleteShader(vertex);
            return 0;
        }
        int program = GLES20.glCreateProgram();
        if (program == 0) {
            GLES20.glDeleteShader(vertex);
            GLES20.glDeleteShader(fragment);
            return 0;
        }
        GLES20.glAttachShader(program, vertex);
        GLES20.glAttachShader(program, fragment);
        GLES20.glLinkProgram(program);
        int[] linked = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linked, 0);
        GLES20.glDeleteShader(vertex);
        GLES20.glDeleteShader(fragment);
        if (linked[0] == 0) {
            LocketLogger.e(TAG, "Shader link failed: " + GLES20.glGetProgramInfoLog(program));
            GLES20.glDeleteProgram(program);
            return 0;
        }
        return program;
    }

    private static int loadShader(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        int[] compiled = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0);
        if (compiled[0] == 0) {
            LocketLogger.e(TAG, "Shader compile failed: " + GLES20.glGetShaderInfoLog(shader));
            GLES20.glDeleteShader(shader);
            return 0;
        }
        return shader;
    }

    private static boolean checkGlError(String where) {
        int error = GLES20.glGetError();
        if (error != GLES20.GL_NO_ERROR) {
            LocketLogger.e(TAG, "GL error at " + where + ": " + error);
            return false;
        }
        return true;
    }

    /**
     * Converts a column-major mat4 to the 3x3 texture matrix (column-major).
     */
    static float[] toMat3(float[] m) {
        return new float[] {
            m[0], m[1], 0f,
            m[4], m[5], 0f,
            m[12], m[13], 1f
        };
    }

    /**
     * Oriented (post-transform) frame size for a stream of w x h.
     */
    static int[] orientedSize(float[] m, int width, int height) {
        boolean rotated90 = Math.abs(m[1]) > Math.abs(m[0]);
        int orientedWidth = Math.max(2, rotated90 ? height : width);
        int orientedHeight = Math.max(2, rotated90 ? width : height);
        return new int[] {orientedWidth, orientedHeight};
    }

    // ------------------------------------------------------------------
    // Reflective request discovery (shapes, never obfuscated names)
    // ------------------------------------------------------------------

    private static Size findRequestSize(Object request) {
        for (Class<?> type = request.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() == Size.class) {
                    try {
                        field.setAccessible(true);
                        Object value = field.get(request);
                        if (value instanceof Size) {
                            return (Size) value;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return null;
    }

    private static Method findProvideSurface(Object request) {
        List<Method> candidates = new ArrayList<>();
        for (Method method : request.getClass().getMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (params.length == 3
                    && params[0] == Surface.class
                    && Executor.class.isAssignableFrom(params[1])
                    && params[2].isInterface()) {
                candidates.add(method);
            }
        }
        return candidates.size() == 1 ? candidates.get(0) : null;
    }

    private static Method findSurfaceClosedSetter(Object request) {
        List<Method> candidates = new ArrayList<>();
        for (Method method : request.getClass().getMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (params.length == 2 && Executor.class.isAssignableFrom(params[0]) && params[1].isInterface()) {
                candidates.add(method);
            }
        }
        return candidates.size() == 1 ? candidates.get(0) : null;
    }

    // ------------------------------------------------------------------
    // Shaders (GLES2). Pass 1 resolves the external camera texture
    // through its stream transform; pass 2 applies the recovered lens
    // warp in output-frame space plus the Fisheye mode-12 grade.
    // ------------------------------------------------------------------

    private static final String QUAD_VERTEX = "attribute vec4 aPos;\n"
            + "varying vec2 vUv;\n"
            + "void main() {\n"
            + "  vUv = aPos.xy * 0.5 + 0.5;\n"
            + "  gl_Position = vec4(aPos.xy, 0.0, 1.0);\n"
            + "}\n";

    private static final String ORIENT_FRAGMENT = "#extension GL_OES_EGL_image_external : require\n"
            + "precision mediump float;\n"
            + "varying vec2 vUv;\n"
            + "uniform samplerExternalOES uTex;\n"
            + "uniform mat3 uTexMatrix;\n"
            + "void main() {\n"
            + "  vec3 uv = uTexMatrix * vec3(vUv, 1.0);\n"
            + "  gl_FragColor = texture2D(uTex, uv.xy);\n"
            + "}\n";

    private static final String WARP_FRAGMENT = "precision highp float;\n"
            + "uniform sampler2D uTex;\n"
            + "uniform vec2 uOutSize;\n"
            + "uniform vec2 uInSize;\n"
            + "uniform float uFisheyeK;\n"
            + "uniform float uCA;\n"
            + "uniform float uSaturation;\n"
            + "uniform float uGrade;\n"
            + "float toneCurve(float v) {\n"
            + "  if (v <= 0.25) return mix(0.0, 0.23, v / 0.25);\n"
            + "  if (v <= 0.50) return mix(0.23, 0.50, (v - 0.25) / 0.25);\n"
            + "  if (v <= 0.75) return mix(0.50, 0.78, (v - 0.50) / 0.25);\n"
            + "  return mix(0.78, 1.0, clamp((v - 0.75) / 0.25, 0.0, 1.0));\n"
            + "}\n"
            + "void main() {\n"
            + "  vec2 delta = gl_FragCoord.xy - 0.5 * uOutSize;\n"
            + "  vec2 centered = delta / min(uOutSize.x, uOutSize.y);\n"
            + "  float r2 = 4.0 * dot(centered, centered);\n"
            + "  float k = max(uFisheyeK, -0.45);\n"
            + "  float scale = (1.0 + k * r2) / (1.0 + 2.0 * k);\n"
            + "  float cover = max(uOutSize.x / uInSize.x, uOutSize.y / uInSize.y);\n"
            + "  vec2 denom = cover * uInSize;\n"
            + "  vec2 baseUv = 0.5 + (delta * scale) / denom;\n"
            + "  vec2 shiftUv = uCA * (delta / cover) / uInSize;\n"
            + "  vec3 col = vec3(texture2D(uTex, baseUv + shiftUv).r,\n"
            + "                  texture2D(uTex, baseUv).g,\n"
            + "                  texture2D(uTex, baseUv - shiftUv).b);\n"
            + "  if (uGrade > 0.5) {\n"
            + "    float y = dot(col, vec3(0.2126, 0.7152, 0.0722));\n"
            + "    vec3 c = mix(vec3(y), col, uSaturation);\n"
            + "    float blue = max(0.0, c.b - max(c.r, c.g));\n"
            + "    col = (c - 0.5) * 1.06 + 0.5 + blue * vec3(-0.01, 0.0, 0.02);\n"
            + "    col = vec3(toneCurve(col.r), toneCurve(col.g), toneCurve(col.b));\n"
            + "  }\n"
            + "  gl_FragColor = vec4(clamp(col, 0.0, 1.0), 1.0);\n"
            + "}\n";
}
