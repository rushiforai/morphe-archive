import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.view.InputQueue;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * System navigation bar's hook on ART, through the patched APK's real extension, on a stand-in window that records
 * what it is asked. Usage: SystemBarsProbe <patched.apk>; bin/test-kick runs it.
 *
 * Kick's own choice, and a value Lurk doesn't know, leave the window as React Native set it up. Transparent turns
 * the bar's contrast protection off, Black translucent keeps it on, and both ask for light buttons. The hook's two
 * places in Kick's code are checked in the emitted smali (verify_system_bars.py); how the bar looks needs a screen.
 */
public final class SystemBarsProbe {
    private static final String KEY = "system_navigation_bar";
    private static final int LIGHT_BAR = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
    private static final Map<String, String> choices = new HashMap<>();

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        try {
            run();
        } catch (Throwable failure) {
            failure.printStackTrace(System.out);
            System.out.println("FAIL: System navigation bar");
            System.out.flush();
            System.exit(1);
        }
        System.out.flush();
        System.exit(0);
    }

    private static void run() throws Exception {
        Looper.prepareMainLooper();
        Object thread = Class.forName("android.app.ActivityThread").getMethod("systemMain").invoke(null);
        Context system = (Context) thread.getClass().getMethod("getSystemContext").invoke(thread);
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (proxy, method, values) -> {
                if (method.getName().equals("getBoolean")) return values[1];
                if (method.getName().equals("getString")) {
                    return choices.getOrDefault((String) values[0], (String) values[1]);
                }
                if (method.getName().equals("getAll")) return new HashMap<String, Object>();
                if (method.getName().equals("contains")) return choices.containsKey((String) values[0]);
                if (method.getName().startsWith("registerOn") || method.getName().startsWith("unregisterOn")) return null;
                throw new UnsupportedOperationException(method.getName());
            });
        Context context = new ContextWrapper(system) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
        };
        Class<?> settings = Class.forName("io.github.jordanwoodson.extension.shared.settings.Settings");
        Field contextField = settings.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(null, context);
        Method registryJson = settings.getDeclaredMethod("registryJson");
        registryJson.setAccessible(true);
        if (!String.valueOf(registryJson.invoke(null)).contains("\"" + KEY + "\"")) {
            System.out.println("SKIP: System navigation bar (not in this APK)");
            return;
        }
        Method hook = Class.forName("io.github.jordanwoodson.extension.shared.kick.KickSystemBars")
            .getMethod("navigationBar", Window.class);
        Bar window = new Bar(system);
        WindowInsetsController controller = window.getInsetsController();

        // As React Native leaves a window that started in the light theme: contrast enforced, dark buttons.
        for (String own : new String[]{null, "0", "7", "x"}) {
            for (boolean enforced : new boolean[]{true, false}) {
                set(own);
                window.setNavigationBarContrastEnforced(enforced);
                controller.setSystemBarsAppearance(LIGHT_BAR, LIGHT_BAR);
                hook.invoke(null, window);
                check(window.isNavigationBarContrastEnforced() == enforced && lightBar(controller),
                    "choice " + own + " leaves the window alone");
            }
        }
        set("1");
        window.setNavigationBarContrastEnforced(true);
        controller.setSystemBarsAppearance(LIGHT_BAR, LIGHT_BAR);
        hook.invoke(null, window);
        check(!window.isNavigationBarContrastEnforced(), "Transparent turns the contrast protection off");
        check(!lightBar(controller), "Transparent asks for light buttons");

        set("2");
        window.setNavigationBarContrastEnforced(false);
        controller.setSystemBarsAppearance(LIGHT_BAR, LIGHT_BAR);
        hook.invoke(null, window);
        check(window.isNavigationBarContrastEnforced(), "Black translucent keeps the contrast protection on");
        check(!lightBar(controller), "Black translucent asks for light buttons");

        // The other appearance bits are the app's.
        int statusBar = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
        controller.setSystemBarsAppearance(statusBar | LIGHT_BAR, statusBar | LIGHT_BAR);
        hook.invoke(null, window);
        check((controller.getSystemBarsAppearance() & (statusBar | LIGHT_BAR)) == statusBar,
            "only the navigation bar's appearance changes");
        hook.invoke(null, (Object) null);

        // Something put the bar back: the window is styled again when it comes to the front, unless the choice went.
        Method front = hook.getDeclaringClass().getDeclaredMethod("again", Window.class);
        front.setAccessible(true);
        for (String choice : new String[]{"1", "2", "0"}) {
            set(choice);
            window.setNavigationBarContrastEnforced(!choice.equals("2"));
            window.setNavigationBarColor(0xFFFFFFFF);
            controller.setSystemBarsAppearance(LIGHT_BAR, LIGHT_BAR);
            front.invoke(null, window);
            if (choice.equals("0")) {
                check(window.isNavigationBarContrastEnforced() && window.color == 0xFFFFFFFF && lightBar(controller),
                    "Kick's own choice leaves a window that comes to the front alone");
            } else {
                check(window.isNavigationBarContrastEnforced() == choice.equals("2") && window.color == 0 && !lightBar(controller),
                    "choice " + choice + " is applied again when the window comes to the front");
            }
        }
        Field watched = hook.getDeclaringClass().getDeclaredField("WATCHED");
        watched.setAccessible(true);
        check(((java.util.Set<?>) watched.get(null)).size() == 1, "one window, one listener");
        System.out.println("PASS: System navigation bar keeps Kick's window for Kick's own choice, turns the "
            + "contrast protection off for Transparent and on for Black translucent, with light buttons, and again "
            + "when the window comes to the front");
    }

    /** A window that keeps what the hook asks of it; everything else a window does is left out. */
    private static final class Bar extends Window {
        private boolean enforced;
        private int appearance;
        private int color = 0xFFFFFFFF;
        private final View decor;
        private final WindowInsetsController controller = (WindowInsetsController) Proxy.newProxyInstance(
            WindowInsetsController.class.getClassLoader(), new Class<?>[]{WindowInsetsController.class},
            (proxy, method, values) -> {
                if (method.getName().equals("getSystemBarsAppearance")) return appearance;
                if (method.getName().equals("setSystemBarsAppearance")) {
                    appearance = appearance & ~(Integer) values[1] | (Integer) values[0] & (Integer) values[1];
                    return null;
                }
                throw new UnsupportedOperationException(method.getName());
            });

        Bar(Context context) { super(context); decor = new View(context); }

        @Override public void setNavigationBarContrastEnforced(boolean enforce) { enforced = enforce; }
        @Override public boolean isNavigationBarContrastEnforced() { return enforced; }
        @Override public WindowInsetsController getInsetsController() { return controller; }

        private static UnsupportedOperationException none() { return new UnsupportedOperationException(); }
        @Override public void takeSurface(SurfaceHolder.Callback2 callback) { throw none(); }
        @Override public void takeInputQueue(InputQueue.Callback callback) { throw none(); }
        @Override public boolean isFloating() { throw none(); }
        @Override public void setContentView(int layout) { throw none(); }
        @Override public void setContentView(View view) { throw none(); }
        @Override public void setContentView(View view, ViewGroup.LayoutParams params) { throw none(); }
        @Override public void addContentView(View view, ViewGroup.LayoutParams params) { throw none(); }
        @Override public View getCurrentFocus() { throw none(); }
        @Override public LayoutInflater getLayoutInflater() { throw none(); }
        @Override public void setTitle(CharSequence title) { throw none(); }
        @Override public void setTitleColor(int color) { throw none(); }
        @Override public void openPanel(int feature, KeyEvent event) { throw none(); }
        @Override public void closePanel(int feature) { throw none(); }
        @Override public void togglePanel(int feature, KeyEvent event) { throw none(); }
        @Override public void invalidatePanelMenu(int feature) { throw none(); }
        @Override public boolean performPanelShortcut(int feature, int key, KeyEvent event, int flags) { throw none(); }
        @Override public boolean performPanelIdentifierAction(int feature, int id, int flags) { throw none(); }
        @Override public void closeAllPanels() { throw none(); }
        @Override public boolean performContextMenuIdentifierAction(int id, int flags) { throw none(); }
        @Override public void onConfigurationChanged(Configuration configuration) { throw none(); }
        @Override public void setBackgroundDrawable(Drawable drawable) { throw none(); }
        @Override public void setFeatureDrawableResource(int feature, int resource) { throw none(); }
        @Override public void setFeatureDrawableUri(int feature, Uri uri) { throw none(); }
        @Override public void setFeatureDrawable(int feature, Drawable drawable) { throw none(); }
        @Override public void setFeatureDrawableAlpha(int feature, int alpha) { throw none(); }
        @Override public void setFeatureInt(int feature, int value) { throw none(); }
        @Override public void takeKeyEvents(boolean get) { throw none(); }
        @Override public boolean superDispatchKeyEvent(KeyEvent event) { throw none(); }
        @Override public boolean superDispatchKeyShortcutEvent(KeyEvent event) { throw none(); }
        @Override public boolean superDispatchTouchEvent(MotionEvent event) { throw none(); }
        @Override public boolean superDispatchTrackballEvent(MotionEvent event) { throw none(); }
        @Override public boolean superDispatchGenericMotionEvent(MotionEvent event) { throw none(); }
        @Override public View getDecorView() { throw none(); }
        @Override public View peekDecorView() { return decor; }
        @Override public Bundle saveHierarchyState() { throw none(); }
        @Override public void restoreHierarchyState(Bundle state) { throw none(); }
        @Override protected void onActive() { throw none(); }
        @Override public void setChildDrawable(int feature, Drawable drawable) { throw none(); }
        @Override public void setChildInt(int feature, int value) { throw none(); }
        @Override public boolean isShortcutKey(int key, KeyEvent event) { throw none(); }
        @Override public void setVolumeControlStream(int stream) { throw none(); }
        @Override public int getVolumeControlStream() { throw none(); }
        @Override public int getStatusBarColor() { throw none(); }
        @Override public void setStatusBarColor(int color) { throw none(); }
        @Override public int getNavigationBarColor() { return color; }
        @Override public void setNavigationBarColor(int color) { this.color = color; }
        @Override public void setDecorCaptionShade(int shade) { throw none(); }
        @Override public void setResizingCaptionDrawable(Drawable drawable) { throw none(); }
    }

    private static void set(String choice) {
        if (choice == null) choices.remove(KEY);
        else choices.put(KEY, choice);
    }

    private static boolean lightBar(WindowInsetsController controller) {
        return (controller.getSystemBarsAppearance() & LIGHT_BAR) != 0;
    }
}
