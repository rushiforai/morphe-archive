import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/** Executes the real native recommendation OFF path on Android ART.
 * A sentinel ProgressBar stops at the first original countdown operation, before creating a timer.
 * Unsafe allocation avoids unrelated view constructors; the actual app method and model getters run.
 * The countdown view, its bind method and its state type come from the patched APK's locators
 * (twitch.match.recommendation_countdown); the state for a next video is the one subtype with a Playable constructor,
 * and the view's fields are found by their types.
 * CLASSPATH=probe.jar:app.apk app_process / PlaybackArtProbe <patched.apk> [stock]
 * With "stock", app.apk is the unpatched app (the negative control) and the patched APK only gives the names.
 */
public final class PlaybackArtProbe {
    private static final ReachedProgress REACHED_PROGRESS = new ReachedProgress();
    public static final class ReachedProgress extends Error {}
    public static final class ProgressSentinel extends ProgressBar {
        public ProgressSentinel(Context context) { super(context); }
        @Override public synchronized void setProgress(int value) { throw REACHED_PROGRESS; }
    }
    public static final class TextSink extends TextView {
        CharSequence bound;
        public TextSink(Context context) { super(context); }
        @Override public void setText(CharSequence value, BufferType type) { bound = value; }
    }
    private static Object allocate(Class<?> type) throws Exception {
        Class<?> unsafe = Class.forName("sun.misc.Unsafe");
        Object instance = unsafe.getMethod("getUnsafe").invoke(null);
        return unsafe.getMethod("allocateInstance", Class.class).invoke(instance, type);
    }
    private static void set(Object owner, String name, Object value) throws Exception {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(owner, value);
    }
    private static void disablePatch() throws Exception {
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (proxy, method, args) -> {
                if (method.getName().equals("getBoolean")) return false;
                throw new UnsupportedOperationException(method.getName());
            });
        Context context = new ContextWrapper(null) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
        };
        Field field = Class.forName("io.github.jordanwoodson.extension.shared.settings.Settings").getDeclaredField("context");
        field.setAccessible(true);
        field.set(null, context);
    }
    public static void main(String[] args) throws Exception {
        boolean stock = args.length > 1 && args[1].equals("stock");
        ProbeLocators.load(args[0]);
        if (!stock) disablePatch();
        String countdown = "twitch.match.recommendation_countdown";
        Class<?> viewType = ProbeLocators.typeClass(countdown);
        Class<?> stateType = ProbeLocators.parameterClass(countdown, 0);
        Object view = allocate(viewType);
        // Every TextView of the view is a sink (two of them get the title and the channel), its ProgressBar the sentinel.
        List<TextSink> sinks = new ArrayList<>();
        for (Field field : ProbeLocators.fieldsOfType(viewType, TextView.class)) {
            TextSink sink = (TextSink) allocate(TextSink.class);
            field.set(view, sink);
            sinks.add(sink);
        }
        if (sinks.size() < 2) throw new AssertionError("The countdown view has " + sinks.size() + " TextViews");
        ProbeLocators.fieldOfType(viewType, ProgressBar.class).set(view, allocate(ProgressSentinel.class));
        // The view's container may remain null: with the patch off, the helper returns before touching it.
        Object channel = allocate(Class.forName("tv.twitch.android.models.channel.ChannelModel"));
        set(channel, "name", "regression-channel");
        Class<?> vodType = Class.forName("tv.twitch.android.models.videos.VodModel");
        Object vod = allocate(vodType);
        set(vod, "title", "regression-title");
        set(vod, "channel", channel);
        Class<?> playable = Class.forName("tv.twitch.android.models.Playable");
        Class<?> next = ProbeLocators.subtype("countdown state made from a Playable", stateType, type -> ProbeLocators.constructs(type, playable));
        Object state = next.getDeclaredConstructor(playable).newInstance(vod);
        try {
            viewType.getMethod(ProbeLocators.method(countdown), stateType).invoke(view, state);
            throw new AssertionError("Recommendation OFF path did not reach the original ProgressBar");
        } catch (InvocationTargetException expected) {
            if (expected.getCause() != REACHED_PROGRESS) throw new AssertionError(
                "Recommendation OFF path failed before original ProgressBar.setProgress", expected.getCause());
        }
        List<String> bound = new ArrayList<>();
        for (TextSink sink : sinks) if (sink.bound != null) bound.add(sink.bound.toString());
        if (!bound.contains("regression-title") || !bound.contains("regression-channel")) {
            throw new AssertionError("Actual VOD title/channel binding did not run before countdown continuation: " + bound);
        }
        System.out.println(stock ? "PASS: stock ART recommendation countdown negative control" :
            "PASS: real ART recommendation OFF path binds title/channel then reaches original ProgressBar.setProgress");
    }
}
