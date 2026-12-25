import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import java.io.*;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

// The APK supplies GeminiHaptics. Only storage is isolated from the installed apps.
public final class HapticsProbe extends ContextWrapper {
    private final File root;
    private static final String G = "geminipatch_google_haptic_feedback";
    private static final String B = "geminipatch_haptic_feedback";
    private static final String AMOLED = "geminipatch_amoled_black";
    private static final String GOOGLE_AMOLED = "geminipatch_google_amoled_black";
    private static final String FEED = "geminipatch_hide_google_feed";
    private HapticsProbe(File root) { super(null); this.root = root; }
    public String getPackageName() { return "probe"; }
    public File getFileStreamPath(String name) { return new File(root, name); }
    public FileInputStream openFileInput(String name) throws FileNotFoundException {
        return new FileInputStream(getFileStreamPath(name));
    }
    public SharedPreferences getSharedPreferences(String name, int mode) {
        // No in-memory cache. A later process must read the real .state files.
        ClassLoader loader = getClass().getClassLoader();
        Object editor = Proxy.newProxyInstance(loader, new Class<?>[]{SharedPreferences.Editor.class},
                (p,m,a) -> m.getName().equals("putBoolean") ? p : null);
        return (SharedPreferences) Proxy.newProxyInstance(loader, new Class<?>[]{SharedPreferences.class},
                (p,m,a) -> m.getName().equals("edit") ? editor : a[1]);
    }
    private static Method method(String name, Class<?>... args) throws Exception {
        Method m = Class.forName("app.geminipatch.extension.GeminiHaptics").getDeclaredMethod(name, args);
        m.setAccessible(true);
        return m;
    }
    private void expect(boolean google, boolean gemini) throws Exception {
        Method read = method("isEnabled", Context.class, String.class);
        if (!Boolean.valueOf(google).equals(read.invoke(null, this, G)) ||
            !Boolean.valueOf(gemini).equals(read.invoke(null, this, B)))
            throw new AssertionError("Unexpected Google/Gemini vibration preference");
    }
    private void expectBlack(boolean google, boolean gemini) throws Exception {
        Method read = method("blackEnabled", Context.class, boolean.class);
        if (!Boolean.valueOf(google).equals(read.invoke(null, this, false)) ||
            !Boolean.valueOf(gemini).equals(read.invoke(null, this, true)))
            throw new AssertionError("Unexpected AMOLED preference");
    }
    private void expectFeed(boolean hidden) throws Exception {
        Method read = method("isEnabled", Context.class, String.class);
        if (!Boolean.valueOf(hidden).equals(read.invoke(null, this, FEED)))
            throw new AssertionError("Unexpected Discover feed preference");
    }
    private void write(String key, boolean value) throws Exception {
        Method save = method("saveEnabled", Context.class, String.class, boolean.class);
        if (!Boolean.TRUE.equals(save.invoke(null, this, key, value))) throw new AssertionError(key);
    }
    public static void main(String[] args) throws Exception {
        HapticsProbe probe = new HapticsProbe(new File(args[0]));
        if ("write".equals(args[1])) {
            probe.expect(true, true);
            probe.expectFeed(false);
            probe.expectBlack(false, false);
            probe.write(AMOLED, true);
            probe.expectBlack(false, true);
            probe.write(GOOGLE_AMOLED, true);
            probe.expectBlack(true, true);
            probe.expectFeed(false);
            probe.write(FEED, true);
            probe.expectFeed(true);
            probe.expect(true, true);
            probe.write(G, false);
            probe.expect(false, true);
            probe.write(B, false);
            probe.expect(false, false);
            probe.write(G, true);
        } else {
            probe.expect(true, false);
            probe.expectFeed(true);
            probe.expectBlack(true, true);
            probe.write(AMOLED, false);
            probe.expectBlack(true, false);
            probe.write(GOOGLE_AMOLED, false);
            probe.expectBlack(false, false);
            probe.expectFeed(true);
            probe.write(FEED, false);
            probe.expectFeed(false);
            probe.expect(true, false);
            probe.write(B, true);
            probe.expect(true, true);
        }
        System.out.println("PASS vibration " + args[1]);
    }
}
