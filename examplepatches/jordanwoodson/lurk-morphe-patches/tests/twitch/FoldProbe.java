import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.content.res.Resources;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tabletop mode on ART: Twitch's own "is the device upright" helper, through the injected hook. Outside tabletop
 * mode it answers from the context's configuration, as Twitch wrote it; in tabletop mode, set up for a stand-in
 * activity as Tabletop keeps it, it answers upright for a context that is on its side. Tabletop mode itself (a
 * fold, a window, a player) needs a device and is not probed.
 * Usage: ProbeRunner FoldProbe <patched.apk>; bin/test-twitch-fold runs it.
 */
public final class FoldProbe {
    private static final String FOLD = "io.github.jordanwoodson.extension.shared.twitch.TwitchFold";
    private static final String TABLETOP = "io.github.jordanwoodson.extension.shared.Tabletop";

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static Field field(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    /** A context whose configuration has this orientation and nothing else. */
    private static Context context(int orientation) {
        Resources system = Resources.getSystem();
        Configuration configuration = new Configuration(system.getConfiguration());
        configuration.orientation = orientation;
        Resources resources = new Resources(system.getAssets(), system.getDisplayMetrics(), configuration) {
            @Override
            public Configuration getConfiguration() {
                return configuration;
            }
        };
        return new ContextWrapper(null) {
            @Override
            public Resources getResources() {
                return resources;
            }
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes", "deprecation"})
    public static void main(String[] args) throws Exception {
        ProbeLocators.load(args[0]);
        if (!ProbeLocators.has("twitch.match.is_portrait")) {
            System.out.println("SKIP: Tabletop mode (not in this APK)");
            System.exit(77);
        }
        Method upright = ProbeLocators.typeClass("twitch.match.is_portrait")
                .getDeclaredMethod(ProbeLocators.method("twitch.match.is_portrait"), Context.class);
        upright.setAccessible(true);
        Context standing = context(Configuration.ORIENTATION_PORTRAIT);
        Context sideways = context(Configuration.ORIENTATION_LANDSCAPE);

        check((boolean) upright.invoke(null, standing), "stock: a portrait context is upright");
        check(!(boolean) upright.invoke(null, sideways), "stock: a landscape context is not");
        check((boolean) upright.invoke(null, (Object) null), "stock: no context counts as upright");

        Activity activity = (Activity) ProbeLocators.allocate(Activity.class);
        Object state = ProbeLocators.allocate(Class.forName(TABLETOP + "$State"));
        field(state.getClass(), "margin").set(state, 274);
        Map states = (Map) field(Class.forName(TABLETOP), "STATES").get(null);
        field(Class.forName(FOLD), "main").set(null, new WeakReference<>(activity));
        check(!(boolean) upright.invoke(null, sideways), "an attached activity outside tabletop mode changes nothing");
        states.put(activity, new WeakReference<>(state));
        try {
            check((boolean) upright.invoke(null, sideways), "tabletop mode: a landscape context counts as upright");
            check((boolean) upright.invoke(null, standing), "tabletop mode: a portrait context still does");
        } finally {
            states.remove(activity);
        }
        check(!(boolean) upright.invoke(null, sideways), "and landscape is landscape again after it");
        System.out.println("PASS: Tabletop mode answers upright through Twitch's helper only while it is active");
    }
}
