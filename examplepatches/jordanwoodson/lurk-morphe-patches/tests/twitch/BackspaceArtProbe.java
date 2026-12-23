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
 * Hold backspace, on ART with Twitch's real emote picker view delegate. Signed out, Twitch asks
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
 *
 * <p>Delete whole emotes: Twitch's two handlers of the picker's delete (chat's and whispers') run with their real
 * message field class behind them, blank objects in between, after Twitch's own picker entry was made for an emote.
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

    /** What [key] recorded in assets/lurk/locators.json. */
    private static String located(String apk, String key) throws Exception {
        try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(apk);
             java.io.InputStream input = zip.getInputStream(zip.getEntry("assets/lurk/locators.json"))) {
            String value = new org.json.JSONObject(new String(input.readAllBytes(), "UTF-8")).optString(key, "");
            check(!value.isEmpty(), "No locator " + key + " in the APK");
            return value;
        }
    }

    private static Class<?> type(String descriptor) throws Exception {
        return Class.forName(descriptor.substring(1, descriptor.length() - 1).replace('/', '.'));
    }

    private static Object blank(Class<?> type) throws Exception {
        Field theUnsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        return unsafe.getClass().getMethod("allocateInstance", Class.class).invoke(unsafe, type);
    }

    private static android.widget.MultiAutoCompleteTextView field;
    private static Object handler;
    private static Object event;

    /** Twitch's handler of the picker's delete, with [field] at the end of the fields it walks. */
    private static void connect(String site) throws Exception {
        String[] parts = site.split(" ");
        check(parts.length == 6, "Unexpected delete handler: " + site);
        Object next = field;
        for (int i = parts.length - 1; i >= 2; i--) {
            String[] reference = parts[i].split("->|:");
            Object owner = blank(type(reference[0]));
            Field link = owner.getClass().getDeclaredField(reference[1]);
            link.setAccessible(true);
            link.set(owner, next);
            next = owner;
        }
        event = null;
        for (Field candidate : type(parts[1]).getDeclaredFields()) {
            if (candidate.getType() == type(parts[1]) && Modifier.isStatic(candidate.getModifiers())) {
                candidate.setAccessible(true);
                event = candidate.get(null);
            }
        }
        check(event != null, "The delete event " + parts[1] + " has no instance");
        // R8 shares the class with other lambdas and tells them apart by a number: the one that deletes is ours.
        settings.put("emotes_picker_delete_whole", false);
        Class<?> lambda = type(parts[0]);
        StringBuilder others = new StringBuilder();
        for (int number = 0; number < 40; number++) {
            handler = blank(lambda);
            for (Field candidate : lambda.getDeclaredFields()) {
                if (Modifier.isStatic(candidate.getModifiers())) continue;
                candidate.setAccessible(true);
                if (candidate.getType() == int.class) candidate.setInt(handler, number);
                else if (candidate.getType().isInstance(next)) candidate.set(handler, next);
            }
            text("ab", 2);
            try {
                tap();
            } catch (InvocationTargetException other) {
                others.append("\n  ").append(number).append(": ").append(other.getCause());
                continue;
            }
            if (field.getText().toString().equals("a")) return;
        }
        throw new AssertionError("No case of " + lambda + " deletes from the message field; the ones that failed:" + others);
    }

    private static void text(String text, int cursor) {
        field.setText(text);
        field.setSelection(cursor);
    }

    private static void tap() throws Exception {
        Method invoke = handler.getClass().getMethod("invoke", Object.class);
        invoke.setAccessible(true);
        invoke.invoke(handler, event);
    }

    /** One tap with the cursor at the | of [before] leaves [after]. */
    private static void deletes(String before, String after) throws Exception {
        text(before.replace("|", ""), before.indexOf('|'));
        tap();
        String now = new StringBuilder(field.getText()).insert(field.getSelectionStart(), '|').toString();
        check(now.equals(after), "One tap on \"" + before + "\" left \"" + now + "\", not \"" + after + "\"");
    }

    private static void wholeEmotes(Context context, String apk) throws Exception {
        ProbeFonts.install();
        // A text field reads the system's feature flags, which this process may not ask for: a provider without any.
        Class<?> provider = Class.forName("android.content.IContentProvider");
        Field holder = Class.forName("android.provider.Settings$Config").getDeclaredField("sProviderHolder");
        holder.setAccessible(true);
        Field asked = Class.forName("android.provider.Settings$ContentProviderHolder").getDeclaredField("mContentProvider");
        asked.setAccessible(true);
        asked.set(holder.get(null), Proxy.newProxyInstance(provider.getClassLoader(), new Class<?>[]{provider},
            (proxy, method, values) -> null));
        field = new android.widget.MultiAutoCompleteTextView(context);
        // The delete key as every text field handles it, without the system's auto-text settings.
        field.setKeyListener(new android.text.method.BaseKeyListener() {
            @Override public int getInputType() { return android.text.InputType.TYPE_CLASS_TEXT; }
        });
        field.setTokenizer(new android.widget.MultiAutoCompleteTextView.CommaTokenizer());
        String entry = located(apk, "twitch.emote_backspace.entry");
        Constructor<?> made = type(entry.substring(0, entry.indexOf("->"))).getConstructor(String.class, String.class, boolean.class);
        for (int site = 0; site < 2; site++) {
            connect(located(apk, "twitch.emote_backspace.site_" + site));
            made.newInstance("LurkKappa", "25", false);
            made.newInstance(":)", "1", true);
            settings.put("emotes_picker_delete_whole", false);
            deletes("hi LurkKappa|", "hi LurkKapp|");
            settings.put("emotes_picker_delete_whole", true);
            deletes("hi LurkKappa|", "hi |");
            deletes("LurkKappa|", "|");
            deletes("LurkKappa LurkKappa|", "LurkKappa |");
            deletes("LurkKappa |", "|");
            deletes("hi LurkKappa |you", "hi |you");
            deletes("a :)|", "a |");
            // Anything that is not a whole emote loses one character, as in Twitch.
            deletes("hello|", "hell|");
            deletes("hello |", "hello|");
            deletes("LurkKapp|a", "LurkKap|a");
            deletes("LurkKappa|s", "LurkKapp|s");
            deletes("xLurkKappa|", "xLurkKapp|");
            deletes("LurkKappa  |", "LurkKappa |");
            deletes("|LurkKappa", "|LurkKappa");
            text("LurkKappa", 0);
            field.setSelection(0, 9);
            tap();
            check(field.getText().length() == 0, "A selection is Twitch's to delete: " + field.getText());
        }
        System.out.println("PASS: in chat and in whispers, Twitch's own handler of the picker's delete removes a whole emote with "
            + "the switch on, one character of anything else, and one character of an emote with the switch off");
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
        wholeEmotes(context, apk);
    }
}
