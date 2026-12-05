import android.app.Activity;
import android.os.Bundle;
import android.util.DisplayMetrics;
import java.io.DataInputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.json.JSONObject;

/**
 * Tabletop mode's hooks on ART, through the patched APK's real classes. Usage: FoldProbe <patched.apk>;
 * bin/test-kick runs it.
 *
 * Outside tabletop mode each hook leaves Kick's values alone: React Native's window metrics, the device motion
 * event and the orientation module's own answer (UNKNOWN for an activity without a display). In tabletop mode, set up for a stand-in activity as Tabletop keeps it, the window is
 * narrower by both margins, the motion event says upright and the orientation module answers PORTRAIT_UP without
 * asking the display. Tabletop mode itself (a fold, a window, a player) needs a device and is not probed.
 */
public final class FoldProbe {
    private static final String FOLD = "io.github.jordanwoodson.extension.shared.kick.KickFold";
    private static final String TABLETOP = "io.github.jordanwoodson.extension.shared.Tabletop";
    private static final int MARGIN = 274;

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static Object allocate(Class<?> type) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field singleton = unsafeClass.getDeclaredField("theUnsafe");
        singleton.setAccessible(true);
        return unsafeClass.getMethod("allocateInstance", Class.class).invoke(singleton.get(null), type);
    }

    private static Field field(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    public static void main(String[] args) {
        try {
            run(args[0]);
        } catch (Throwable failure) {
            failure.printStackTrace(System.out);
            System.out.println("FAIL: Tabletop mode");
            System.exit(1);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void run(String apk) throws Exception {
        JSONObject locators = new JSONObject();
        try (ZipFile zip = new ZipFile(apk)) {
            ZipEntry entry = zip.getEntry("assets/lurk/locators.json");
            if (entry != null) {
                byte[] bytes = new byte[(int) entry.getSize()];
                try (DataInputStream in = new DataInputStream(zip.getInputStream(entry))) {
                    in.readFully(bytes);
                }
                locators = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            }
        }
        if (!locators.has("kick.match.screen_orientation")) {
            System.out.println("SKIP: Tabletop mode (not in this APK)");
            return;
        }
        Class<?> fold = Class.forName(FOLD);
        Method metricsHook = fold.getMethod("windowMetrics", DisplayMetrics.class);
        Method motionHook = fold.getMethod("motion", Bundle.class);
        Class<?> moduleType = Class.forName("expo.modules.screenorientation.ScreenOrientationModule");
        Method orientation = moduleType.getDeclaredMethod("getScreenOrientation", Activity.class);
        orientation.setAccessible(true);
        Object module = allocate(moduleType);
        Activity activity = (Activity) allocate(Activity.class);

        // Outside tabletop mode.
        field(fold, "main").set(null, new WeakReference<>(activity));
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.widthPixels = 2152;
        metrics.heightPixels = 2076;
        metricsHook.invoke(null, metrics);
        check(metrics.widthPixels == 2152 && metrics.heightPixels == 2076, "outside tabletop mode the window keeps its size");
        Bundle event = motion(0.1, 1.4);
        motionHook.invoke(null, event);
        check(event.getBundle("rotation").getDouble("beta") == 0.1 && event.getBundle("rotation").getDouble("gamma") == 1.4,
                "outside tabletop mode the motion event is Kick's");
        Object stock = orientation.invoke(module, activity);
        check(stock instanceof Enum && ((Enum<?>) stock).name().equals("UNKNOWN"),
                "outside tabletop mode Kick's own code answers (UNKNOWN without a display), got " + stock);

        // Tabletop mode: a state with a margin for the activity, as Tabletop keeps it.
        Object state = allocate(Class.forName(TABLETOP + "$State"));
        field(state.getClass(), "margin").set(state, MARGIN);
        Map states = (Map) field(Class.forName(TABLETOP), "STATES").get(null);
        states.put(activity, new WeakReference<>(state));
        try {
            metricsHook.invoke(null, metrics);
            check(metrics.widthPixels == 2152 - 2 * MARGIN && metrics.heightPixels == 2076,
                    "tabletop mode takes both margins off the window's width: " + metrics.widthPixels);
            motionHook.invoke(null, event);
            Bundle rotation = event.getBundle("rotation");
            check(Math.abs(rotation.getDouble("beta") - Math.PI / 2) < 1e-9 && rotation.getDouble("gamma") == 0,
                    "tabletop mode makes the motion event upright");
            Bundle bare = new Bundle();
            motionHook.invoke(null, bare);
            check(bare.isEmpty(), "an event without a rotation stays as it is");
            Object answer = orientation.invoke(module, activity);
            check(answer instanceof Enum && ((Enum<?>) answer).name().equals("PORTRAIT_UP"),
                    "tabletop mode answers PORTRAIT_UP, got " + answer);
        } finally {
            states.remove(activity);
        }
        metrics.widthPixels = 2152;
        metricsHook.invoke(null, metrics);
        check(metrics.widthPixels == 2152, "and the window is whole again after it");
        System.out.println("PASS: Tabletop mode");
    }

    private static Bundle motion(double beta, double gamma) {
        Bundle rotation = new Bundle();
        rotation.putDouble("alpha", 0);
        rotation.putDouble("beta", beta);
        rotation.putDouble("gamma", gamma);
        Bundle event = new Bundle();
        event.putBundle("rotation", rotation);
        return event;
    }
}
