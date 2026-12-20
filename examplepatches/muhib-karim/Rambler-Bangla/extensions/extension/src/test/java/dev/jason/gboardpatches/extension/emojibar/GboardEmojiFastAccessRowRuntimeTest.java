package dev.jason.gboardpatches.extension.emojibar;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.*;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.FrameLayout;
import org.junit.*;
import org.junit.runner.RunWith;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import java.lang.ref.SoftReference;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk = 33, manifest = Config.NONE) @ConscryptMode(ConscryptMode.Mode.OFF) @SuppressWarnings("deprecation") public final class GboardEmojiFastAccessRowRuntimeTest {
    private Application app;
    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication(); setUserUnlocked(app, true); QvtBridge.reset(); GboardEmojiFastAccessRowRuntime.resetCacheForTest();
        PreferenceManager.getDefaultSharedPreferences(app).edit().clear().commit();
    }
    @After public void tearDown() {
        setUserUnlocked(app, true); QvtBridge.reset(); GboardEmojiFastAccessRowRuntime.resetCacheForTest();
        PreferenceManager.getDefaultSharedPreferences(app).edit().clear().commit();
    }
    @Test public void isKeyboardShownAndCloseUnlessKeyboardVisibleCoverAllViewStates() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        try {
            Activity activity = controller.get(); FrameLayout root = new FrameLayout(activity);
            ControllableWindowView keyboardView = new ControllableWindowView(activity); root.addView(keyboardView); activity.setContentView(root);
            assertTrue(GboardEmojiFastAccessRowRuntime.isKeyboardShown(keyboardView)); assertFalse(GboardEmojiFastAccessRowRuntime.isKeyboardShown(null));
            AtomicInteger closes = new AtomicInteger(); AutoCloseable controllerSpy = closes::incrementAndGet;
            // Null controller is a no-op.
            GboardEmojiFastAccessRowRuntime.closeUnlessKeyboardVisible(null, null);
            // Shown keyboard keeps row controller open.
            GboardEmojiFastAccessRowRuntime.closeUnlessKeyboardVisible(controllerSpy, keyboardView); assertEquals(0, closes.get());
            // Non-AutoCloseable controller is ignored safely even when hidden.
            GboardEmojiFastAccessRowRuntime.closeUnlessKeyboardVisible(new Object(), null);
            // Null view closes controller.
            GboardEmojiFastAccessRowRuntime.closeUnlessKeyboardVisible(controllerSpy, null); assertEquals(1, closes.get());
            // Window not visible closes controller.
            keyboardView.windowVisibility = View.GONE; assertFalse(GboardEmojiFastAccessRowRuntime.isKeyboardShown(keyboardView));
            GboardEmojiFastAccessRowRuntime.closeUnlessKeyboardVisible(controllerSpy, keyboardView); assertEquals(2, closes.get());
            // View visibility GONE closes controller even when window is visible.
            keyboardView.windowVisibility = View.VISIBLE; keyboardView.setVisibility(View.GONE);
            assertFalse(GboardEmojiFastAccessRowRuntime.isKeyboardShown(keyboardView));
            GboardEmojiFastAccessRowRuntime.closeUnlessKeyboardVisible(controllerSpy, keyboardView); assertEquals(3, closes.get());
            // Detached view closes controller even when view itself is VISIBLE.
            keyboardView.setVisibility(View.VISIBLE); root.removeView(keyboardView); assertFalse(keyboardView.isAttachedToWindow());
            assertFalse(GboardEmojiFastAccessRowRuntime.isKeyboardShown(keyboardView));
            GboardEmojiFastAccessRowRuntime.closeUnlessKeyboardVisible(controllerSpy, keyboardView); assertEquals(4, closes.get());
        } finally { controller.pause().stop().destroy(); }
    }
    @Test public void closeUnlessKeyboardVisibleContainsCheckedExceptionAndError() {
        AutoCloseable throwingException = () -> {
            throw new Exception("collapse failed");
        };
        AutoCloseable throwingError = () -> {
            throw new AssertionError("fatal collapse error");
        };
        GboardEmojiFastAccessRowRuntime.closeUnlessKeyboardVisible(throwingException, null);
        GboardEmojiFastAccessRowRuntime.closeUnlessKeyboardVisible(throwingError, null);
    }
    @Test public void whitelistOrAllAppsShortCircuitsWhenStockWhitelisted() {
        QvtClassLoader loader = new QvtClassLoader(getClass().getClassLoader(), buildQvtClass(true)); Context context = loaderContext(app, loader);
        assertTrue(GboardEmojiFastAccessRowRuntime.whitelistOrAllApps(true, null));
        assertTrue(GboardEmojiFastAccessRowRuntime.whitelistOrAllApps(true, context)); assertEquals(0, QvtBridge.getInstanceCalls);
        assertEquals(0, loader.qvtLoadAttempts); assertFalse(GboardEmojiFastAccessRowRuntime.whitelistOrAllApps(false, null));
        QvtBridge.readResult = Boolean.TRUE; assertTrue(GboardEmojiFastAccessRowRuntime.whitelistOrAllApps(false, context));
        QvtBridge.readResult = Boolean.FALSE; assertFalse(GboardEmojiFastAccessRowRuntime.whitelistOrAllApps(false, context));
    }
    @Test public void qvtBooleanHitAndExplicitFalseOverrideFallbackAndCacheHandlesPerClassLoader() {
        PreferenceManager.getDefaultSharedPreferences(app).edit().putBoolean(GboardEmojiFastAccessRowRuntime.ALL_APPS_PREFERENCE_KEY, true).commit();
        QvtClassLoader loader = new QvtClassLoader(getClass().getClassLoader(), buildQvtClass(true)); Context context = loaderContext(app, loader);
        QvtBridge.readResult = Boolean.TRUE; assertTrue(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(context));
        assertEquals(GboardEmojiFastAccessRowRuntime.ALL_APPS_PREFERENCE_KEY, QvtBridge.lastKey); assertFalse(QvtBridge.lastDefaultValue);
        // Explicit false from qvt must override true in default SharedPreferences fallback.
        QvtBridge.readResult = Boolean.FALSE; assertFalse(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(context));
        assertEquals("qvt class should be resolved once per ClassLoader", 1, loader.qvtLoadAttempts); assertEquals(2, QvtBridge.getInstanceCalls);
        assertEquals(2, QvtBridge.readCalls);
    }
    @Test public void qvtNullInstanceNonBooleanAndExceptionsFallBackToDefaultSharedPreferences() {
        PreferenceManager.getDefaultSharedPreferences(app).edit().putBoolean(GboardEmojiFastAccessRowRuntime.ALL_APPS_PREFERENCE_KEY, true).commit();
        QvtClassLoader booleanLoader = new QvtClassLoader(getClass().getClassLoader(), buildQvtClass(true));
        Context booleanContext = loaderContext(app, booleanLoader);
        // qvt.I(context) returning null falls back to PreferenceManager.
        QvtBridge.returnNullInstance = true; assertTrue(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(booleanContext));
        assertEquals(0, QvtBridge.readCalls);
        // qvt.I(context) throwing falls back to PreferenceManager.
        QvtBridge.reset(); QvtBridge.throwOnGetInstance = true; assertTrue(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(booleanContext));
        // qvt.k(...) throwing falls back to PreferenceManager.
        QvtBridge.reset(); QvtBridge.throwOnRead = true; assertTrue(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(booleanContext));
        // qvt.k(...) returning a non-Boolean object falls back to PreferenceManager.
        QvtBridge.reset(); QvtBridge.readResult = "not-a-boolean";
        QvtClassLoader objectLoader = new QvtClassLoader(getClass().getClassLoader(), buildQvtClass(false));
        Context objectContext = loaderContext(app, objectLoader); assertTrue(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(objectContext));
        PreferenceManager.getDefaultSharedPreferences(app).edit().putBoolean(GboardEmojiFastAccessRowRuntime.ALL_APPS_PREFERENCE_KEY, false).commit();
        assertFalse(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(objectContext));
    }
    @Test public void missingQvtClassCachesNegativeSentinelAndNullClassLoaderFallsBackSafely() {
        PreferenceManager.getDefaultSharedPreferences(app).edit().putBoolean(GboardEmojiFastAccessRowRuntime.ALL_APPS_PREFERENCE_KEY, true).commit();
        QvtClassLoader missingLoader = new QvtClassLoader(getClass().getClassLoader(), null); Context missingContext = loaderContext(app, missingLoader);
        assertTrue(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(missingContext));
        assertTrue(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(missingContext));
        assertEquals("Missing qvt must be negatively cached per ClassLoader", 1, missingLoader.qvtLoadAttempts);
        GboardEmojiFastAccessRowRuntime.resetCacheForTest(); assertTrue(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(missingContext));
        assertEquals(2, missingLoader.qvtLoadAttempts);
        // Null context.getClassLoader() falls back to Class.forName(GBOARD_PREFERENCES_CLASS).
        Context nullLoaderContext = loaderContext(app, null); assertTrue(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(nullLoaderContext));
    }
    @Test public void directBootLockedSkipsDefaultSharedPreferencesFallbackAndReturnsFalse() {
        PreferenceManager.getDefaultSharedPreferences(app).edit().putBoolean(GboardEmojiFastAccessRowRuntime.ALL_APPS_PREFERENCE_KEY, true).commit();
        QvtClassLoader missingLoader = new QvtClassLoader(getClass().getClassLoader(), null); AtomicInteger sharedPrefReads = new AtomicInteger();
        Context guardedContext = new ContextWrapper(app) {
            @Override public ClassLoader getClassLoader() { return missingLoader; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) {
                sharedPrefReads.incrementAndGet(); return super.getSharedPreferences(name, mode);
            }
        };
        setUserUnlocked(app, false); assertFalse(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(guardedContext));
        assertEquals("CE default SharedPreferences must not be opened while Direct Boot locked", 0, sharedPrefReads.get()); setUserUnlocked(app, true);
        assertTrue(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(guardedContext)); assertTrue(sharedPrefReads.get() > 0);
    }
    @Test public void nullContextReturnsFalseAndThrowingFallbackSharedPreferencesIsContained() {
        assertFalse(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(null));
        QvtClassLoader missingLoader = new QvtClassLoader(getClass().getClassLoader(), null);
        Context throwingPrefsContext = new ContextWrapper(app) {
            @Override public ClassLoader getClassLoader() { return missingLoader; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { throw new IllegalStateException("storage unavailable"); }
        };
        assertFalse(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(throwingPrefsContext));
    }
    @Test public void handlesCacheUsesSoftReferencesAndReResolvesAfterReferenceCleared() throws Exception {
        QvtClassLoader loader = new QvtClassLoader(getClass().getClassLoader(), buildQvtClass(true)); Context context = loaderContext(app, loader);
        QvtBridge.readResult = Boolean.TRUE; assertTrue(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(context));
        Field cacheField = GboardEmojiFastAccessRowRuntime.class.getDeclaredField("HANDLES_BY_LOADER"); cacheField.setAccessible(true);
        Map<?, ?> cache = (Map<?, ?>) cacheField.get(null); Object rawEntry = cache.get(loader);
        assertTrue("Cache values must be SoftReference to avoid pinning ClassLoader", rawEntry instanceof SoftReference<?>);
        SoftReference<?> firstRef = (SoftReference<?>) rawEntry; assertNotNull(firstRef.get());
        // Simulate GC clearing the soft reference and confirm transparent cache-miss recovery.
        firstRef.clear(); assertNull(firstRef.get()); QvtBridge.readResult = Boolean.FALSE;
        assertFalse(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(context)); Object refreshedEntry = cache.get(loader);
        assertTrue(refreshedEntry instanceof SoftReference<?>); assertNotNull(((SoftReference<?>) refreshedEntry).get());
        // Missing sentinel is also wrapped in a SoftReference without pinning any ClassLoader.
        QvtClassLoader missingLoader = new QvtClassLoader(getClass().getClassLoader(), null); Context missingContext = loaderContext(app, missingLoader);
        assertFalse(GboardEmojiFastAccessRowRuntime.isAllAppsEnabled(missingContext)); Object missingEntry = cache.get(missingLoader);
        assertTrue(missingEntry instanceof SoftReference<?>); assertNotNull(((SoftReference<?>) missingEntry).get());
    }
    private static byte[] buildQvtClass(boolean booleanReturn) {
        String bridge = Type.getInternalName(QvtBridge.class);
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES) {
            @Override protected String getCommonSuperClass(String left, String right) { return "java/lang/Object"; }
        };
        cw.visit(Opcodes.V17, Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL, "qvt", null, "java/lang/Object", null);
        MethodVisitor init = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null); init.visitCode(); init.visitVarInsn(Opcodes.ALOAD, 0);
        init.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false); init.visitInsn(Opcodes.RETURN); init.visitMaxs(0, 0);
        init.visitEnd();
        MethodVisitor getInstance = cw.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "I", "(Landroid/content/Context;)Lqvt;", null, null);
        getInstance.visitCode(); getInstance.visitVarInsn(Opcodes.ALOAD, 0);
        getInstance.visitMethodInsn(Opcodes.INVOKESTATIC, bridge, "shouldCreateInstance", "(Landroid/content/Context;)Z", false);
        Label returnNull = new Label(); getInstance.visitJumpInsn(Opcodes.IFEQ, returnNull); getInstance.visitTypeInsn(Opcodes.NEW, "qvt");
        getInstance.visitInsn(Opcodes.DUP); getInstance.visitMethodInsn(Opcodes.INVOKESPECIAL, "qvt", "<init>", "()V", false);
        getInstance.visitInsn(Opcodes.ARETURN); getInstance.visitLabel(returnNull); getInstance.visitInsn(Opcodes.ACONST_NULL);
        getInstance.visitInsn(Opcodes.ARETURN); getInstance.visitMaxs(0, 0); getInstance.visitEnd();
        if (booleanReturn) {
            MethodVisitor read = cw.visitMethod(Opcodes.ACC_PUBLIC, "k", "(Ljava/lang/String;Z)Z", null, null); read.visitCode();
            read.visitVarInsn(Opcodes.ALOAD, 1); read.visitVarInsn(Opcodes.ILOAD, 2);
            read.visitMethodInsn(Opcodes.INVOKESTATIC, bridge, "readBoolean", "(Ljava/lang/String;Z)Z", false); read.visitInsn(Opcodes.IRETURN);
            read.visitMaxs(0, 0); read.visitEnd();
        } else {
            MethodVisitor read = cw.visitMethod(Opcodes.ACC_PUBLIC, "k", "(Ljava/lang/String;Z)Ljava/lang/Object;", null, null); read.visitCode();
            read.visitVarInsn(Opcodes.ALOAD, 1); read.visitVarInsn(Opcodes.ILOAD, 2);
            read.visitMethodInsn(Opcodes.INVOKESTATIC, bridge, "readObject", "(Ljava/lang/String;Z)Ljava/lang/Object;", false);
            read.visitInsn(Opcodes.ARETURN); read.visitMaxs(0, 0); read.visitEnd();
        }
        cw.visitEnd(); return cw.toByteArray();
    }
    private static final class ControllableWindowView extends View {
        int windowVisibility = View.VISIBLE;
        ControllableWindowView(Context context) { super(context); }
        @Override public int getWindowVisibility() { return windowVisibility; }
    }
    private static final class QvtClassLoader extends ClassLoader {
        private final byte[] qvtBytes; int qvtLoadAttempts;
        QvtClassLoader(ClassLoader parent, byte[] qvtBytes) { super(parent); this.qvtBytes = qvtBytes; }
        @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if ("qvt".equals(name)) {
                synchronized (this) {
                    Class<?> loaded = findLoadedClass(name);
                    if (loaded == null) {
                        qvtLoadAttempts++;
                        if (qvtBytes == null) { throw new ClassNotFoundException("qvt"); }
                        loaded = defineClass(name, qvtBytes, 0, qvtBytes.length);
                    }
                    if (resolve) { resolveClass(loaded); }
                    return loaded;
                }
            }
            return super.loadClass(name, resolve);
        }
    }
    public static final class QvtBridge {
        public static volatile boolean returnNullInstance; public static volatile boolean throwOnGetInstance; public static volatile boolean throwOnRead;
        public static volatile Object readResult = Boolean.FALSE; public static volatile String lastKey; public static volatile boolean lastDefaultValue;
        public static volatile int getInstanceCalls; public static volatile int readCalls;
        private QvtBridge() { }
        public static void reset() {
            returnNullInstance = false; throwOnGetInstance = false; throwOnRead = false; readResult = Boolean.FALSE; lastKey = null;
            lastDefaultValue = false; getInstanceCalls = 0; readCalls = 0;
        }
        public static boolean shouldCreateInstance(Context context) {
            getInstanceCalls++;
            if (throwOnGetInstance) { throw new IllegalStateException("qvt.I failed"); }
            return context != null && !returnNullInstance;
        }
        public static boolean readBoolean(String key, boolean defaultValue) {
            readCalls++; lastKey = key; lastDefaultValue = defaultValue;
            if (throwOnRead) { throw new IllegalStateException("qvt.k failed"); }
            return readResult instanceof Boolean ? ((Boolean) readResult).booleanValue() : defaultValue;
        }
        public static Object readObject(String key, boolean defaultValue) {
            readCalls++; lastKey = key; lastDefaultValue = defaultValue;
            if (throwOnRead) { throw new IllegalStateException("qvt.k failed"); }
            return readResult;
        }
    }
}
