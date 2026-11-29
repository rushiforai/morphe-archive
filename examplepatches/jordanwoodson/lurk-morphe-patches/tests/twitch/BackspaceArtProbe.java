import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * Hold to delete in emote picker, on ART with Twitch's real emote picker view delegate. Signed out, Twitch asks
 * to log in instead of opening the picker, so this makes the delegate itself: its patched constructor gets a
 * picker made of framework views with the layout's IDs, finds its backspace button, hands it to Lurk and sets
 * Twitch's own click listener, which sends the delegate's delete event. Then the button is pressed and held:
 *
 * <ul>
 *   <li>switch on: the hold clicks the button again and again through Twitch's listener, the repeats stop with
 *   the release, and the release adds no click of its own;</li>
 *   <li>switch on, a short press: one click, on release, as in the stock app;</li>
 *   <li>switch off: a hold of the same length is one click on release, and the press is the button's own.</li>
 * </ul>
 *
 * Each runs twice: with the press shown after the tap timeout, as inside a scrolling container (the picker's
 * ConstraintLayout counts as one), and with the press shown at once. The delegate's class comes from the APK's
 * locators, the view IDs from its resource table.
 */
public final class BackspaceArtProbe {
    private static final Map<String, Object> settings = new HashMap<>();
    private static Resources resources;
    private static String packageName;
    private static boolean delayed;
    private static int clicks;

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    /** A view ID of Twitch's, from the APK's resource table (R8 leaves no R class to ask). */
    private static int id(String name) {
        int id = resources.getIdentifier(name, "id", packageName);
        check(id != 0, "Twitch has no view ID " + name);
        return id;
    }

    /** Runs the main looper's messages for [millis]. */
    private static void spin(long millis) {
        new Handler(Looper.getMainLooper()).postDelayed(() -> { throw new Done(); }, millis);
        try {
            Looper.loop();
        } catch (Done done) {
            // The time is up.
        }
    }

    private static final class Done extends RuntimeException { }

    private static void touch(View view, int action, long down) {
        MotionEvent event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, 10, 10, 0);
        view.dispatchTouchEvent(event);
        event.recycle();
    }

    /**
     * What a view outside a window queues for its window to run (the delayed press, the click of a release),
     * handed to the main looper as a window would.
     */
    private static void flush(View view) throws Exception {
        Field queue = View.class.getDeclaredField("mRunQueue");
        queue.setAccessible(true);
        Object actions = queue.get(view);
        if (actions != null) {
            actions.getClass().getMethod("executeActions", Handler.class).invoke(actions, new Handler(Looper.getMainLooper()));
        }
    }

    /** Presses the button, holds it for [millis] and releases: the clicks while it was held, and after the release. */
    private static int[] hold(View button, long millis) throws Exception {
        clicks = 0;
        long down = SystemClock.uptimeMillis();
        touch(button, MotionEvent.ACTION_DOWN, down);
        flush(button);
        spin(130);
        check(button.isPressed(), "The press is the button's own: Lurk's touch listener doesn't take it");
        spin(millis - 130);
        int held = clicks;
        touch(button, MotionEvent.ACTION_UP, down);
        flush(button);
        spin(400);
        return new int[]{held, clicks - held};
    }

    /** The four presses; the repeats of the hold with the switch on. */
    private static int presses(View button) throws Exception {
        String how = delayed ? " (delayed press)" : " (immediate press)";
        settings.put("emotes_picker_hold_delete", false);
        int[] off = hold(button, 1300);
        check(off[0] == 0 && off[1] == 1, "Switch off: a hold clicked " + off[0] + " times, its release " + off[1] + how);

        settings.put("emotes_picker_hold_delete", true);
        int[] tap = hold(button, 150);
        check(tap[0] == 0 && tap[1] == 1, "Switch on: a short press clicked " + tap[0] + " times, its release " + tap[1] + how);
        int[] on = hold(button, 1300);
        // The repeat starts after the long-press timeout (400 ms by default), then every 60 ms.
        check(on[0] >= 5 && on[0] <= 20, "Switch on: a 1.3 s hold clicked " + on[0] + " times" + how);
        check(on[1] == 0, "Switch on: the release after a hold clicked " + on[1] + " times more" + how);
        check(!button.isPressed(), "The button is still pressed after the hold" + how);

        settings.put("emotes_picker_hold_delete", false);
        int[] again = hold(button, 1300);
        check(again[0] == 0 && again[1] == 1, "Switched off again: " + again[0] + " repeats, release " + again[1] + how);
        return on[0];
    }

    public static void main(String[] args) {
        try {
            run(args[0]);
            System.exit(0);
        } catch (Throwable e) {
            Throwable cause = e instanceof InvocationTargetException && e.getCause() != null ? e.getCause() : e;
            System.out.println("FAIL: " + cause);
            cause.printStackTrace(System.out);
            System.exit(1);
        }
    }

    /**
     * The Java name of the class the patch recorded under [key] in the APK's assets/lurk/locators.json (a method
     * descriptor like Lzqf;-><init>(...)V, or a type).
     */
    private static String locatedClass(String apk, String key) throws Exception {
        try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(apk)) {
            java.util.zip.ZipEntry entry = zip.getEntry("assets/lurk/locators.json");
            check(entry != null, "The APK has no assets/lurk/locators.json");
            try (java.io.InputStream input = zip.getInputStream(entry)) {
                String value = new org.json.JSONObject(new String(input.readAllBytes(), "UTF-8")).optString(key, "");
                check(value.startsWith("L") && value.indexOf(';') > 1, "No locator " + key + " in the APK: " + value);
                return value.substring(1, value.indexOf(';')).replace('/', '.');
            }
        }
    }

    private static void run(String apk) throws Exception {
        if (Looper.getMainLooper() == null) Looper.prepareMainLooper();
        Object thread = Class.forName("android.app.ActivityThread").getMethod("systemMain").invoke(null);
        Context system = (Context) thread.getClass().getMethod("getSystemContext").invoke(thread);
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (proxy, method, values) -> settings.getOrDefault((String) values[0], values[1]));
        Context context = new ContextWrapper(system.createPackageContext("com.android.shell", 0)) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
        };
        Field field = Class.forName("io.github.jordanwoodson.extension.shared.settings.Settings").getDeclaredField("context");
        field.setAccessible(true);
        field.set(null, context);
        PackageInfo app = context.getPackageManager().getPackageArchiveInfo(apk, 0);
        check(app != null && app.applicationInfo != null, "Unreadable APK " + apk);
        app.applicationInfo.sourceDir = app.applicationInfo.publicSourceDir = apk;
        resources = context.getPackageManager().getResourcesForApplication(app.applicationInfo);
        packageName = app.packageName;

        // The picker's layout as far as the delegate reads it: five buttons and the upsell container.
        FrameLayout picker = new FrameLayout(context) {
            @Override public boolean shouldDelayChildPressedState() { return delayed; }
        };
        for (String name : new String[]{"show_keyboard_button", "frequent_emotes_button", "channel_emotes_button",
                "all_emotes_button", "delete_emote_button"}) {
            ImageView button = new ImageView(context);
            button.setId(id(name));
            picker.addView(button, new FrameLayout.LayoutParams(100, 100));
        }
        FrameLayout upsell = new FrameLayout(context);
        upsell.setId(id("locked_emote_upsell_container"));
        picker.addView(upsell);
        picker.measure(View.MeasureSpec.makeMeasureSpec(500, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.EXACTLY));
        picker.layout(0, 0, 500, 200);

        Class<?> delegate = Class.forName(locatedClass(apk, "twitch.match.emote_picker_bar"));
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : delegate.getDeclaredConstructors()) {
            Class<?>[] types = candidate.getParameterTypes();
            if (types.length == 4 && types[0] == Context.class && types[1] == View.class) constructor = candidate;
        }
        check(constructor != null, "The emote picker delegate has no (Context, View, mode, list) constructor");
        Class<?>[] types = constructor.getParameterTypes();
        check(types[2].isEnum(), "The delegate's mode isn't an enum");
        // The emote list's delegate, of which the constructor only reads the RecyclerView.
        Field theUnsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Object list = unsafe.getClass().getMethod("allocateInstance", Class.class).invoke(unsafe, types[3]);
        Class<?> recycler = Class.forName("androidx.recyclerview.widget.RecyclerView");
        boolean set = false;
        for (Field candidate : types[3].getDeclaredFields()) {
            if (candidate.getType() == recycler && !Modifier.isStatic(candidate.getModifiers())) {
                candidate.setAccessible(true);
                candidate.set(list, recycler.getConstructor(Context.class).newInstance(context));
                set = true;
            }
        }
        check(set, "The emote list delegate has no RecyclerView");
        Object mode = null;
        for (Object constant : types[2].getEnumConstants()) {
            if (((Enum<?>) constant).name().equals("WITH_KEYBOARD")) mode = constant;
        }
        check(mode != null, "No WITH_KEYBOARD picker mode");
        constructor.setAccessible(true);
        constructor.newInstance(context, picker, mode, list);

        // The patched constructor gave the button Lurk's touch listener and Twitch's click listener. Count the
        // clicks that reach Twitch's, and let it run.
        View button = picker.findViewById(id("delete_emote_button"));
        Method info = View.class.getDeclaredMethod("getListenerInfo");
        info.setAccessible(true);
        Object listeners = info.invoke(button);
        Field touch = listeners.getClass().getDeclaredField("mOnTouchListener");
        touch.setAccessible(true);
        Object lurk = touch.get(listeners);
        check(lurk != null && lurk.getClass().getName().startsWith("io.github.jordanwoodson.extension.shared.twitch.TwitchEmoteBackspace"),
            "The patched constructor didn't hand the backspace button to Lurk: " + lurk);
        Field click = listeners.getClass().getDeclaredField("mOnClickListener");
        click.setAccessible(true);
        View.OnClickListener twitch = (View.OnClickListener) click.get(listeners);
        check(twitch != null, "The button has no click listener of Twitch's");
        button.setOnClickListener(view -> {
            clicks++;
            twitch.onClick(view);
        });

        delayed = true;
        int repeats = presses(button);
        delayed = false;
        presses(button);
        System.out.println("PASS: Twitch's emote picker delegate hands its backspace button to Lurk; held, it clicks "
            + repeats + " times in 1.3 s through Twitch's listener with the switch on and its release adds none; a short "
            + "press is one click, and with the switch off a hold is one click on release");
    }
}
