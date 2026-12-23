import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.view.Window;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * What Lurk does as Kick's MainActivity starts, on ART with the patched APK's own classes and real intents and
 * windows. Startup tab turns a plain start from the launcher into Kick's link for Browse or Following and leaves
 * links, notifications and restored activities alone; Black theme paints the window behind Kick's screens black.
 * Usage: StartupProbe <patched.apk>; bin/test-kick runs it.
 */
public final class StartupProbe {
    private static final String KICK = "io.github.jordanwoodson.extension.shared.kick.";
    private static final Map<String, String> choices = new HashMap<>();

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
        System.out.println("ok  " + message);
    }

    /** An activity with the given window, which app_process has no window manager to make. */
    private static final class Screen extends Activity {
        Window window;

        @Override public Window getWindow() { return window; }
    }

    private static String launch(Method rewrite, Intent intent, Bundle state) throws Exception {
        Screen screen = new Screen();
        screen.setIntent(intent);
        rewrite.invoke(null, screen, state);
        Intent after = screen.getIntent();
        return after == null ? null : after.getAction() + " " + after.getData();
    }

    private static void startupTab(Class<?> startup) throws Exception {
        Method rewrite = startup.getMethod("rewriteLaunch", Activity.class, Bundle.class);
        String stock = Intent.ACTION_MAIN + " null";
        for (String[] tab : new String[][]{{"0", null}, {"1", "browse"}, {"2", "following"}, {"7", null}}) {
            choices.put("default_tab", tab[0]);
            String result = launch(rewrite, new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), null);
            String expected = tab[1] == null ? stock : Intent.ACTION_VIEW + " https://kick.com/" + tab[1];
            check(expected.equals(result), "Startup tab " + tab[0] + ", from the launcher: " + result);
        }
        choices.put("default_tab", "1");
        check((Intent.ACTION_VIEW + " https://kick.com/browse").equals(launch(rewrite, new Intent(), null)),
            "a start without an action counts as the launcher's");
        String link = Intent.ACTION_VIEW + " https://kick.com/xqc";
        check(link.equals(launch(rewrite, new Intent(Intent.ACTION_VIEW, Uri.parse("https://kick.com/xqc")), null)),
            "a link keeps its own address");
        check(stock.equals(launch(rewrite, new Intent(Intent.ACTION_MAIN), null)),
            "a start that isn't the launcher's is left alone");
        check(stock.equals(launch(rewrite, new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), new Bundle())),
            "a restored activity is left alone");
        check(launch(rewrite, null, null) == null, "an activity without an intent is left alone");
        System.out.println("PASS: Startup tab");
    }

    private static void blackWindow(Class<?> theme, Context context) throws Exception {
        Method apply = theme.getMethod("applyWindow", Activity.class);
        Class<?> type = Class.forName("com.android.internal.policy.PhoneWindow");
        Field background = type.getDeclaredField("mBackgroundDrawable");
        background.setAccessible(true);
        for (String value : new String[]{"0", "1", "2"}) {
            choices.put("amoled_black", value);
            Screen screen = new Screen();
            screen.window = (Window) type.getConstructor(Context.class).newInstance(context);
            ColorDrawable own = new ColorDrawable(0xFF141517);
            screen.window.setBackgroundDrawable(own);
            apply.invoke(null, screen);
            Object after = background.get(screen.window);
            check(value.equals("0") ? after == own : ((ColorDrawable) after).getColor() == 0xFF000000,
                "Black theme " + value + (value.equals("0") ? ": the window keeps Kick's background" : ": the window is black"));
        }
        System.out.println("PASS: Black theme's window");
    }

    public static void main(String[] args) throws Exception {
        Looper.prepareMainLooper();
        Object thread = Class.forName("android.app.ActivityThread").getMethod("systemMain").invoke(null);
        Context system = (Context) thread.getClass().getMethod("getSystemContext").invoke(thread);
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class}, (proxy, method, values) ->
                method.getName().equals("getString") ? choices.getOrDefault((String) values[0], (String) values[1])
                    : method.getName().equals("getBoolean") ? values[1] : null);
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
        String registry = String.valueOf(registryJson.invoke(null));
        if (registry.contains("\"default_tab\"")) startupTab(Class.forName(KICK + "KickStartup"));
        else System.out.println("SKIP: Startup tab (not in this APK)");
        if (registry.contains("\"amoled_black\"")) blackWindow(Class.forName(KICK + "KickTheme"), context);
        else System.out.println("SKIP: Black theme's window (not in this APK)");
    }
}
