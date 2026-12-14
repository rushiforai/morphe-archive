package net.holcroft.reader;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.preference.PreferenceFragment;
import android.preference.SwitchPreference;
import android.util.Log;
import android.widget.ImageView;
import java.lang.ref.WeakReference;
import java.util.ArrayList;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function0;

/** Entry points from 2640091. Paging hooks also run on Reddit's worker threads. */
@SuppressWarnings({"deprecation", "unchecked"})
public final class Reader {
    static final String TAG = "ReaderViews";
    private static final String FEED = "feed", COMMENTS = "comments";
    private static volatile SharedPreferences prefs;
    private static volatile Context application;
    private static final Set<String> reported = new HashSet<>();
    private static final Map<String,Field> fields = new HashMap<>();
    private static final Map<String,Constructor<?>> constructors = new HashMap<>();

    static synchronized void report(String msg) {
        if (reported.size() < 20 && reported.add(msg)) Log.i(TAG, msg);
    }

    private static SharedPreferences settings(Context context) {
        application = context.getApplicationContext();
        return context.getSharedPreferences("reader_views", Context.MODE_PRIVATE);
    }

    private static boolean enabled(String key) throws Exception {
        if (prefs == null) {
            Context context = (Context) Class.forName("app.morphe.extension.shared.Utils")
                    .getMethod("getContext").invoke(null);
            if (context == null) return false;
            prefs = settings(context);
        }
        return prefs.getBoolean(key, false);
    }

    public static void preferences(PreferenceFragment owner) {
        Context context = owner.getActivity();
        prefs = settings(context);
        for (String key : new String[]{FEED, COMMENTS}) {
            SwitchPreference item = new SwitchPreference(context);
            item.setPersistent(false);
            item.setTitle(key.equals(FEED) ? "RIF feed" : "RIF comments");
            item.setSummary(key.equals(FEED) ? "Tap a title for the post, or the count for comments. Hold a title for actions."
                    : "Indented comments with tap-to-show actions. Reopen the thread.");
            item.setChecked(prefs.getBoolean(key, false));
            item.setOnPreferenceChangeListener((p, value) -> {
                prefs.edit().putBoolean(key, (Boolean) value).apply();
                if (key.equals(FEED) && Boolean.FALSE.equals(value)) HomeSort.reset();
                return true;
            });
            owner.getPreferenceScreen().addPreference(item);
        }
    }

    static synchronized Object field(Object target, String key) throws Exception {
        if (target == null) return null;
        Class<?> type = target.getClass();
        String id = type.getName() + "." + key;
        Field f = fields.get(id);
        if (f == null) {
            f = type.getDeclaredField(key);
            f.setAccessible(true);
            fields.put(id, f);
        }
        return f.get(target);
    }

    static String str(Object obj, String key) throws Exception {
        Object value = field(obj, key);
        return value == null ? "" : value.toString();
    }

    static boolean flag(Object obj, String key) throws Exception {
        return Boolean.TRUE.equals(field(obj, key));
    }

    static Object constant(String type, String name) throws ReflectiveOperationException {
        return Class.forName(type).getField(name).get(null);
    }

    static Object event(String type, Object... args) throws Exception {
        String key = type + args.length;
        Constructor<?> ctor = constructors.get(key);
        if (ctor == null) {
            for (Constructor<?> candidate : Class.forName(type).getDeclaredConstructors()) {
                if (candidate.getParameterTypes().length == args.length) {
                    if (ctor != null) throw new IllegalStateException(type);
                    ctor = candidate;
                }
            }
            if (ctor == null) throw new NoSuchMethodException(type);
            ctor.setAccessible(true);
            constructors.put(key, ctor);
        }
        return ctor.newInstance(args);
    }

    public static boolean feedEnabled() {
        try { return enabled(FEED); }
        catch (Exception e) { return false; }
    }

    private static boolean commentsEnabled() {
        try { return enabled(COMMENTS); }
        catch (Exception e) { return false; }
    }

    // RifViewsPatch connects this to Morphe's existing colour setting and palette.
    public static long guideColor(int level, long original) {
        return original;
    }

    public static long guideBase(long original) {
        if (!commentsEnabled() || application == null) return original;
        int mode = application.getResources().getConfiguration().uiMode;
        return (long) CommentGuides.grey((mode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES) << 32;
    }

    public static float guideAlpha(float original) {
        return commentsEnabled() ? 1f : original;
    }

    public static int guideDepth(int depth) {
        return commentsEnabled() ? CommentGuides.depth(depth) : depth;
    }

    // The native 2640091 modifiers compute 17dp * level before conversion to pixels.
    public static float guidePosition(float original) {
        if (!commentsEnabled() || original <= 0) return original;
        return CommentGuides.center(CommentGuides.depth((int) original / 17));
    }

    public static float guideInset(float original) {
        if (!commentsEnabled()) return original;
        return CommentGuides.depth((int) original / 17) * CommentGuides.STEP;
    }

    public static float commentMargin(float original) {
        return commentsEnabled() ? CommentGuides.START : original;
    }

    public static boolean feed(Object section, Object context, Object composer) {
        try {
            if (!enabled(FEED)) return false;
            Row row = Reddit.post(section, context);
            if (row == null) return false;
            return mount(composer, row);
        } catch (MountFailure e) {
            throw e;
        } catch (Exception | LinkageError e) {
            report("Feed fallback " + e.getClass().getSimpleName());
            return false;
        }
    }

    // Match by object identity, never by title or adapter position. Keep only
    // weak references to Reddit's models, including while a thread is offscreen.
    private static final class Header {
        final WeakReference<Object> metadata, title;
        final Row snapshot;
        boolean mounted;
        Header(Object state) throws Exception {
            metadata = new WeakReference<>(field(state,"a"));
            title = new WeakReference<>(field(state,"c"));
            snapshot = Reddit.header(state);
        }
    }
    private static final ArrayList<Header> headers = new ArrayList<>();

    public static synchronized void rememberHeader(Object state) {
        try {
            if (!enabled(COMMENTS)) return;
            Header next = new Header(state);
            if (next.snapshot == null) return;
            headers.removeIf(h -> h.metadata.get() == null || h.metadata.get() == next.metadata.get());
            if (headers.size() >= 16) headers.remove(0);
            headers.add(next);
        } catch (Exception e) { report("Header mapping " + e.getClass().getSimpleName()); }
    }

    public static synchronized boolean header(Object element, Object props, Object modifier, Object composer) {
        try {
            if (!enabled(COMMENTS)) return false;
            Object metadata = field(props,"a");
            for (Header h : headers) {
                if (metadata != null && h.metadata.get() == metadata) {
                    Row row = h.snapshot.copyHeader();
                    Reddit.threadActions(row,element);
                    h.mounted = mount(composer,row);
                    return h.mounted;
                }
            }
        } catch (MountFailure e) {
            throw e;
        } catch (Exception e) { report("Header fallback " + e.getClass().getSimpleName()); }
        return false;
    }

    public static String threadColor(String original) {
        try { return enabled(COMMENTS) ? "#cde3f9" : original; }
        catch (Exception e) { return original; }
    }

    public static Object toolbar(Object modifier) {
        if (!feedEnabled()) return modifier;
        try {
            Context context = (Context) Class.forName("app.morphe.extension.shared.Utils")
                    .getMethod("getContext").invoke(null);
            boolean dark = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
            long color = dark ? 0xff30303000000000L : 0xffcde3f900000000L;
            return Class.forName("o6e").getMethod("c",Class.forName("jax"),long.class,Class.forName("i2f0"))
                    .invoke(null,modifier,color,constant("x1q0","f"));
        } catch (Exception e) {
            report("Toolbar tint fallback " + e.getClass().getSimpleName());
            return modifier;
        }
    }

    // The home paging coroutine reads the selected sort on its worker thread.
    public static Object homeSort(Object original) {
        return HomeSort.selected(original);
    }

    public static boolean useBestPreload(boolean valid) {
        return valid && HomeSort.selected(null) == null;
    }

    public static Object feedInset(Object modifier) {
        if (!feedEnabled()) return modifier;
        try {
            return HomeSort.padding(modifier, HomeSort.HEIGHT);
        } catch (ReflectiveOperationException e) {
            report("Feed inset fallback " + e.getClass().getSimpleName());
            return modifier;
        }
    }

    public static float homeInset(float top) {
        return feedEnabled() ? top + HomeSort.HEIGHT : top;
    }

    public static void homeBar(Object send, float inset, Object composer, Object state, Object transition) {
        if (!feedEnabled()) return;
        sortBar(send, inset - HomeSort.HEIGHT, composer, state, 0, transition);
    }

    public static void sortBar(Object send, float top, Object composer, Object state, int kind) {
        sortBar(send, top, composer, state, kind, null);
    }

    private static void sortBar(Object send, float top, Object composer, Object state, int kind, Object transition) {
        if (!feedEnabled() || !(send instanceof Function1)) return;
        try {
            Row row = new Row();
            row.id = "home-sort";
            row.sortEvents = (Function1<Object,Object>) send;
            row.feedState = state;
            row.feedKind = kind;
            row.transition = transition;
            if (transition != null) top = Math.max(0, top - HomeSort.TOOLBAR_HEIGHT);
            mount(composer, row, HomeSort.modifier(top));
        } catch (ReflectiveOperationException e) {
            report("Sort bar fallback " + e.getClass().getSimpleName());
        }
    }

    public static Object popularSort(Object original) {
        return HomeSort.popular(original, false);
    }

    public static Object popularRange(Object original) {
        return HomeSort.popular(original, true);
    }

    public static boolean home(Object search, Object modifier, Object composer) {
        if (!feedEnabled() || !(search instanceof Function0)) return false;
        Row row = new Row();
        row.id = "home";
        row.search = () -> ((Function0<?>)search).invoke();
        try {
            return mount(composer,row,modifier);
        } catch (ReflectiveOperationException e) {
            report("Toolbar fallback " + e.getClass().getSimpleName());
            return false;
        }
    }

    public static synchronized boolean titleIncluded(Object section) {
        try {
            if (!enabled(COMMENTS)) return false;
            Object title = field(section,"a");
            for (Header h : headers) {
                if (title != null && h.mounted && h.title.get() == title) return true;
            }
        } catch (Exception e) { report("Title fallback"); }
        return false;
    }

    public static boolean comment(Object content, Object composer) {
        try {
            if (!enabled(COMMENTS)) return false;
            Row row = Reddit.comment(field(content,"a"), field(content,"e"));
            if (row == null) return false;
            return mount(composer, row);
        } catch (MountFailure e) {
            throw e;
        } catch (Exception | LinkageError e) {
            report("Comment fallback " + e.getClass().getSimpleName());
            return false;
        }
    }

    private static final class MountFailure extends IllegalStateException {
        MountFailure(Throwable cause) { super("AndroidView failed", cause); }
    }
    private static Method androidView;
    private static Object unit;
    private static final Function1<Context, ReaderView> factory = context -> new ReaderView(context);

    private static boolean mount(Object composer, Row row) throws ReflectiveOperationException {
        return mount(composer,row,null);
    }

    private static boolean mount(Object composer, Row row, Object modifier) throws ReflectiveOperationException {
        if (androidView == null) {
            unit = constant("kotlin.Unit","a");
            androidView = Class.forName("androidx.compose.ui.viewinterop.d").getMethod("a",
                    Function1.class, Class.forName("jax"), Function1.class, Class.forName("i7c"),
                    int.class, int.class);
        }
        Function1<ReaderView,Object> update = view -> {
            view.bind(row);
            return unit;
        };
        // AndroidView(factory, default Modifier, update, composer, changed, defaults).
        // Once Compose has entered the group it is unsafe to start another renderer.
        try {
            androidView.invoke(null, factory, modifier, update, composer, 0, modifier == null ? 2 : 0);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new MountFailure(e.getCause());
        }
        report(row.sortEvents != null ? "Mounted home sorts" : row.search != null ? "Mounted home toolbar" : row.header ? "Mounted thread header" :
                row.comment ? "Mounted comment" : "Mounted post");
        return true;
    }

    static void loadImage(ImageView image, String path) {
        try {
            // The app's own Glide RequestManager and ImageView target.
            Object manager = Class.forName("com.bumptech.glide.a").getMethod("d", Context.class)
                    .invoke(null, image.getContext());
            Object request = Class.forName("s7a0").getMethod("p", String.class).invoke(manager, path);
            Class.forName("b6a0").getMethod("K", ImageView.class).invoke(request, image);
        } catch (Exception e) {
            report("Thumbnail fallback " + e.getClass().getSimpleName());
        }
    }
}
