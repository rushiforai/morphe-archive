package software.santodan.extension.redditactivity;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceCategory;
import android.preference.SwitchPreference;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fills the Posts and Comments tabs of a profile whose owner has hidden them.
 *
 * <p>Reddit answers those tabs with a "likes to keep their posts hidden" banner, while its own search
 * still returns the author's activity. When the banner arrives, the same search is run with the
 * signed-in session and the results are returned as native feed elements, page by page.
 *
 * <p>Every obfuscated name here belongs to Reddit 2026.52.0, the only version the patch accepts.
 */
@SuppressWarnings("unused")
public final class RedditHiddenActivity {
    private static final String TAG = "SantoDanActivity";
    private static final String POSTS = "com.reddit.profile.submittedpostsfeed.data.b";
    private static final String POSTS_STATE =
        "com.reddit.profile.submittedpostsfeed.data.SubmittedPostsFeedPagingDataSource$getPagedData$1";
    private static final String COMMENTS_STATE =
        "com.reddit.profile.submittedcommentsfeed.data.SubmittedCommentsFeedPagingDataSource$getPagedData$1";
    private static final String SEARCH = "com.reddit.search.remote.RedditRemoteSearchGqlDataSource";
    private static final String MAPPER_STATE =
        "com.reddit.feeds.impl.data.mapper.link.RedditListingFeedElementMapper$getFeedElements$1";
    /** Marks page keys made here: {@code santodan:<name>:<search cursor>}. */
    private static final String KEY = "santodan:";
    private static final int PAGE_SIZE = 25;
    private static final String PREFERENCES = "santodan_hidden_activity";
    /** On by default: selecting the patch is already a choice. */
    private static final String ENABLED = "show_hidden_activity";
    /** Keeps Reddit's "posts hidden" notice above the results, so a hidden profile can still be told apart. */
    private static final String NOTICE = "show_hidden_notice";

    private static volatile Object mapperProvider;
    private static volatile Object searchProvider;
    /** The first page Reddit returned for a name, which later pages copy their sort settings from. */
    private static final Map<String, Object> FIRST_PAGES = new ConcurrentHashMap<>();

    private RedditHiddenActivity() {}

    /** Adds the switch to Morphe's Feed (or Layout) settings. */
    @SuppressWarnings("deprecation")
    public static void addSetting(Object category, Context context) {
        if (!(category instanceof PreferenceCategory) || context == null) return;
        PreferenceCategory section = (PreferenceCategory) category;
        if (section.findPreference(ENABLED) != null) return;
        addSwitch(section, context, ENABLED, "Show hidden profile activity",
            "Fill hidden Posts and Comments tabs using Reddit search.");
        addSwitch(section, context, NOTICE, "Say when a profile is hidden",
            "Keep Reddit's hidden notice above the recovered posts and comments.");
    }

    @SuppressWarnings("deprecation")
    private static void addSwitch(PreferenceCategory section, Context context, String key, String title,
                                  String summary) {
        SwitchPreference preference = new SwitchPreference(context);
        preference.setKey(key);
        preference.setPersistent(false);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setChecked(preferences(context).getBoolean(key, true));
        preference.setOnPreferenceChangeListener((ignored, value) -> {
            preferences(context).edit().putBoolean(key, (Boolean) value).apply();
            return true;
        });
        section.addPreference(preference);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    /** Both switches are on until turned off. */
    private static boolean enabled(String key) {
        try {
            Object application = Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
            return preferences((Context) application).getBoolean(key, true);
        } catch (Throwable error) {
            Log.w(TAG, "Could not read the setting", error);
            return true;
        }
    }

    /** Receives the app's lazy link-to-feed-element mapper when a profile tab is created. */
    public static void mapper(Object provider) {
        mapperProvider = provider;
    }

    /** Receives the app's lazy search data source when a profile tab is created. */
    public static void search(Object provider) {
        searchProvider = provider;
    }

    /**
     * Runs at the start of both tab loaders.
     *
     * @return null to let the native method run, otherwise the value it must return
     */
    public static Object intercept(Object source, Object params, Object continuation) {
        String state = continuation.getClass().getName();
        // Resumption of a suspended load, and the call made below, go straight to the native code.
        if (POSTS_STATE.equals(state) || COMMENTS_STATE.equals(state) || ours(continuation)) return null;

        boolean posts = POSTS.equals(source.getClass().getName());
        Object key;
        Object context;
        Method load;
        try {
            key = field(params, "a");
            context = call(continuation, "getContext");
            load = method(source.getClass(), "j", 2);
        } catch (Throwable error) {
            Log.w(TAG, "Profile tab left unchanged", error);
            return null;
        }

        // A list that is already showing search results keeps paging after the switch is turned off.
        boolean ourPage = key instanceof String && ((String) key).startsWith(KEY);
        if (!ourPage && !enabled(ENABLED)) return null;

        Completion completion = new Completion(continuation);
        if (ourPage) {
            String[] parts = ((String) key).split(":", 3);
            Object template = FIRST_PAGES.get(parts[1]);
            activity(posts, parts[1], parts[2], context, template, null, completion);
            return completion.result();
        }

        Object result;
        try {
            result = load.invoke(source, params, continuation(context, value -> loaded(posts, value, context, completion)));
        } catch (InvocationTargetException error) {
            throw RedditHiddenActivity.<RuntimeException>sneaky(error.getCause());
        } catch (IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
        if (!suspended(result)) loaded(posts, result, context, completion);
        return completion.result();
    }

    /** Replaces a page holding the "hidden" banner; anything else, including failures, passes through. */
    private static void loaded(boolean posts, Object page, Object context, Completion completion) {
        try {
            String name = hiddenName(page);
            if (name != null) {
                FIRST_PAGES.put(name, page);
                activity(posts, name, null, context, page, page, completion);
                return;
            }
        } catch (Throwable error) {
            Log.w(TAG, "Could not inspect the profile tab", error);
        }
        completion.finish(page);
    }

    /** The profile's name when the page is Reddit's banner for another user's withheld content. */
    static String hiddenName(Object page) throws Exception {
        if (page == null || !"cm20".equals(page.getClass().getName())) return null;
        for (Object element : (List<?>) field(page, "a")) {
            if (element == null || !"hg80".equals(element.getClass().getName())) continue;
            Object type = field(element, "f");
            Object name = field(element, "g");
            if (String.valueOf(type).contains("_VISITOR_") && name instanceof String
                && ((String) name).matches("[A-Za-z0-9_-]{1,32}")) return (String) name;
        }
        return null;
    }

    /**
     * Finishes with one page of the author's activity.
     *
     * @param fallback what to finish with when nothing can be shown, or null for an empty last page
     */
    private static void activity(boolean posts, String name, String cursor, Object context, Object template,
                                 Object fallback, Completion completion) {
        Callback failed = ignored -> {
            try {
                completion.finish(fallback != null ? fallback
                    : page(new ArrayList<>(), null, template));
            } catch (Throwable error) {
                Log.w(TAG, "Could not end the activity list", error);
                completion.finish(fallback);
            }
        };
        try {
            Object data = call(searchProvider, "getValue");
            String query = "author:\"" + name + "\"";
            Object[] arguments = posts
                ? new Object[] {query, searchContext(), filters(query), cursor, PAGE_SIZE, null}
                : new Object[] {query, searchContext(), filters(query), cursor, null};
            Method search = method(data.getClass(), posts ? "o" : "m", arguments.length);
            suspend(SEARCH + (posts ? "$searchPosts$1" : "$searchComments$1"), data, context, search, arguments,
                value -> {
                    try {
                        if (value == null || !"rbl0".equals(value.getClass().getName())) {
                            Log.w(TAG, "Reddit search failed: " + (value == null ? "no result" : value.getClass().getName()));
                            failed.done(null);
                            return;
                        }
                        Object results = call(value, "a");
                        Object next = field(results, "b");
                        String key = next instanceof String && !((String) next).isEmpty() && !next.equals(cursor)
                            ? KEY + name + ":" + next : null;
                        List<?> found = (List<?>) field(results, "a");
                        Log.i(TAG, (posts ? "Posts" : "Comments") + " found: " + found.size() + (key == null ? ", last page" : ", more available"));
                        // An empty first page keeps Reddit's banner.
                        if (found.isEmpty() && fallback != null) {
                            completion.finish(fallback);
                            return;
                        }
                        // Only the first page has a fallback, so the notice appears once, at the top.
                        List<?> notice = fallback != null && enabled(NOTICE)
                            ? notice((List<?>) field(fallback, "a")) : Collections.emptyList();
                        if (posts) posts(found, key, context, template, notice, failed, completion);
                        else completion.finish(page(below(notice, comments(found)), key, template));
                    } catch (Throwable error) {
                        Log.w(TAG, "Could not show the search results", error);
                        failed.done(null);
                    }
                });
        } catch (Throwable error) {
            Log.w(TAG, "Could not search for hidden activity", error);
            failed.done(null);
        }
    }

    /** Turns search hits into the same post cards other feeds use. */
    private static void posts(List<?> found, String key, Object context, Object template, List<?> notice,
                              Callback failed, Completion completion) throws Exception {
        List<Object> links = new ArrayList<>();
        for (Object hit : found) {
            Object post = find(hit, "com.reddit.domain.model.SearchPost", 3);
            if (post != null) links.add(call(post, "getLink"));
        }
        Object mapper = call(mapperProvider, "getValue");
        Method map = method(mapper.getClass(), "a", 3);
        Object layout = constant("com.reddit.type.FeedLayout", "CARD");
        suspend(MAPPER_STATE, mapper, context, map, new Object[] {links, layout, null}, value -> {
            try {
                if (!(value instanceof List)) failed.done(null);
                else completion.finish(page(below(notice, (List<?>) value), key, template));
            } catch (Throwable error) {
                Log.w(TAG, "Could not build the post cards", error);
                failed.done(null);
            }
        });
    }

    /** Reddit's own banner elements from a page. */
    static List<Object> notice(List<?> elements) {
        List<Object> notice = new ArrayList<>();
        for (Object element : elements)
            if (element != null && "hg80".equals(element.getClass().getName())) notice.add(element);
        return notice;
    }

    private static List<Object> below(List<?> notice, List<?> results) {
        List<Object> elements = new ArrayList<Object>(notice);
        elements.addAll(results);
        return elements;
    }

    private static List<Object> comments(List<?> found) throws Exception {
        List<Object> elements = new ArrayList<>();
        Constructor<?> body = constructor("m280", 10);
        Constructor<?> holder = constructor("laa", 3);
        Method commentIdentifier = staticMethod("com.reddit.common.identity.c", "d");
        Method postIdentifier = staticMethod("com.reddit.common.identity.f", "a");
        Object noVote = constant("com.reddit.type.VoteState", "NONE");
        for (Object hit : found) {
            Object comment = find(hit, "tlf0", 3);
            if (comment == null) continue;
            Object post = field(comment, "l");
            Object content = field(comment, "i");
            String id = prefixed((String) field(comment, "b"), "t1_");
            String postId = prefixed((String) field(post, "b"), "t3_");
            String identifier = (String) commentIdentifier.invoke(null, id);
            Object element = body.newInstance(identifier,
                Instant.ofEpochSecond((Long) field(comment, "e")),
                (Boolean) field(comment, "h") ? null : Float.valueOf((Integer) field(comment, "g")),
                content == null ? null : field(content, "a"),
                field(post, "z"), postIdentifier.invoke(null, postId), field(post, "d"),
                noVote, false, null);
            elements.add(holder.newInstance(identifier, element, null));
        }
        return elements;
    }

    static String prefixed(String id, String prefix) {
        return id.startsWith(prefix) ? id : prefix + id;
    }

    private static Object page(List<?> elements, String key, Object template) throws Exception {
        return constructor("cm20", 6).newInstance(elements, key,
            template == null ? null : field(template, "c"),
            template == null ? null : field(template, "d"),
            template == null ? null : field(template, "e"),
            Collections.emptyList());
    }

    private static Object searchContext() throws Exception {
        // Kotlin's defaults constructor: every argument absent.
        Object[] arguments = new Object[15];
        arguments[10] = correlation();
        arguments[14] = -1;
        return constructor("arf0", 15).newInstance(arguments);
    }

    /** The search request reports where it came from, so this cannot be left out. */
    private static Object correlation() throws Exception {
        String search = "com.reddit.domain.model.search.";
        String id = UUID.randomUUID().toString();
        Constructor<?> source = type(search + "SearchSource").getDeclaredConstructor(String.class);
        source.setAccessible(true);
        Constructor<?> create = type(search + "SearchCorrelation").getDeclaredConstructor(String.class,
            type(search + "OriginElement"), type(search + "OriginPageType"), type(search + "SearchSource"),
            String.class, String.class, String.class, type(search + "CommentHighlightSearchReferrer"));
        create.setAccessible(true);
        return create.newInstance(id, type(search + "OriginElement").getEnumConstants()[0],
            type(search + "OriginPageType").getEnumConstants()[0], source.newInstance("search"), id, id, null, null);
    }

    private static Object filters(String text) throws Exception {
        Constructor<?> withDefaults = null;
        for (Constructor<?> candidate : type("com.reddit.domain.model.search.Query").getDeclaredConstructors()) {
            Class<?>[] types = candidate.getParameterTypes();
            if (types.length > 2 && types[types.length - 2] == int.class
                && types[types.length - 1].getName().endsWith("DefaultConstructorMarker")) withDefaults = candidate;
        }
        if (withDefaults == null) throw new NoSuchMethodException("Query defaults constructor");
        Class<?>[] types = withDefaults.getParameterTypes();
        Object[] arguments = new Object[types.length];
        for (int i = 0; i < types.length - 2; i++) if (types[i] == boolean.class) arguments[i] = false;
        arguments[0] = text;
        arguments[types.length - 2] = ~1;
        withDefaults.setAccessible(true);
        Object query = withDefaults.newInstance(arguments);
        return constructor("com.reddit.search.domain.model.FilterValues", 9).newInstance(query,
            constant("com.reddit.search.domain.model.SearchSortType", "NEW"), null, false,
            Collections.emptyList(), Collections.emptyList(), null, Collections.emptyMap(), Collections.emptyList());
    }

    // Coroutine plumbing.

    private interface Callback {
        void done(Object value);
    }

    /**
     * Calls a native suspend method. Its own state object is supplied so that its result, whether
     * immediate or resumed later, reaches {@code callback}.
     */
    private static void suspend(String stateName, Object owner, Object context, Method method, Object[] arguments,
                                Callback callback) throws Exception {
        Constructor<?> create = constructor(stateName, 2);
        Object state = create.newInstance(owner, continuation(context, callback));
        // The high bit is how a state machine recognises the state it is meant to use.
        Field label = declared(state.getClass(), "label");
        label.setInt(state, Integer.MIN_VALUE);
        arguments[arguments.length - 1] = state;
        Object result;
        try {
            result = method.invoke(owner, arguments);
        } catch (InvocationTargetException error) {
            Log.w(TAG, "Native call failed", error.getCause());
            callback.done(null);
            return;
        }
        if (!suspended(result)) callback.done(result);
    }

    private static boolean suspended(Object result) {
        return result != null
            && "kotlin.coroutines.intrinsics.CoroutineSingletons".equals(result.getClass().getName());
    }

    private static final class Handler implements InvocationHandler {
        private final Object context;
        private final Callback callback;

        Handler(Object context, Callback callback) {
            this.context = context;
            this.callback = callback;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] arguments) {
            switch (method.getName()) {
                case "getContext": return context;
                case "resumeWith": callback.done(arguments[0]); return null;
                case "hashCode": return System.identityHashCode(proxy);
                case "equals": return proxy == arguments[0];
                default: return "RedditHiddenActivity continuation";
            }
        }
    }

    private static Object continuation(Object context, Callback callback) {
        try {
            Class<?> type = type("r7d");
            return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, new Handler(context, callback));
        } catch (ClassNotFoundException error) {
            throw new IllegalStateException(error);
        }
    }

    private static boolean ours(Object continuation) {
        return Proxy.isProxyClass(continuation.getClass())
            && Proxy.getInvocationHandler(continuation) instanceof Handler;
    }

    /** Hands a value back to the native caller, whether or not it has been told to wait yet. */
    private static final class Completion {
        private final Object caller;
        private Object value;
        private boolean done;
        private boolean waiting;

        Completion(Object caller) {
            this.caller = caller;
        }

        /** The value the intercepted method must return. */
        synchronized Object result() {
            if (done) return value;
            waiting = true;
            try {
                return constant("kotlin.coroutines.intrinsics.CoroutineSingletons", "COROUTINE_SUSPENDED");
            } catch (Exception error) {
                throw new IllegalStateException(error);
            }
        }

        void finish(Object result) {
            synchronized (this) {
                if (done) return;
                done = true;
                value = result;
                if (!waiting) return;
            }
            try {
                Object target = caller;
                // Resume on the caller's own dispatcher rather than on a network thread.
                for (Class<?> type = caller.getClass(); type != null; type = type.getSuperclass()) {
                    if ("kotlin.coroutines.jvm.internal.ContinuationImpl".equals(type.getName())) {
                        target = method(type, "intercepted", 0).invoke(caller);
                        break;
                    }
                }
                method(type("r7d"), "resumeWith", 1).invoke(target, result);
            } catch (Throwable error) {
                Log.e(TAG, "Could not resume the profile tab", error);
            }
        }
    }

    // Reflection.

    private static Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName(name, false, RedditHiddenActivity.class.getClassLoader());
    }

    private static Field declared(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // Declared by a superclass.
            }
        }
        throw new NoSuchFieldException(type.getName() + "." + name);
    }

    private static Object field(Object owner, String name) throws Exception {
        return declared(owner.getClass(), name).get(owner);
    }

    private static Method method(Class<?> type, String name, int parameters) throws NoSuchMethodException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterTypes().length == parameters
                    && !method.isBridge()) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    private static Method staticMethod(String owner, String name) throws Exception {
        for (Method method : type(owner).getDeclaredMethods()) {
            if (method.getName().equals(name) && Modifier.isStatic(method.getModifiers())
                && method.getReturnType() == String.class && method.getParameterTypes().length == 1
                && method.getParameterTypes()[0] == String.class) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException(owner + "." + name);
    }

    private static Object call(Object owner, String name) throws Exception {
        return method(owner.getClass(), name, 0).invoke(owner);
    }

    private static Constructor<?> constructor(String owner, int parameters) throws Exception {
        for (Constructor<?> candidate : type(owner).getDeclaredConstructors()) {
            if (candidate.getParameterTypes().length == parameters) {
                candidate.setAccessible(true);
                return candidate;
            }
        }
        throw new NoSuchMethodException(owner + " constructor");
    }

    private static Object constant(String owner, String name) throws Exception {
        for (Object value : type(owner).getEnumConstants()) {
            if (((Enum<?>) value).name().equals(name)) return value;
        }
        throw new NoSuchFieldException(owner + "." + name);
    }

    /** The first object of the named class in a result wrapper, looking a few references deep. */
    static Object find(Object root, String className, int depth) throws IllegalAccessException {
        return find(root, className, depth, new IdentityHashMap<>());
    }

    private static Object find(Object root, String className, int depth, Map<Object, Boolean> seen)
        throws IllegalAccessException {
        if (root == null || seen.put(root, true) != null) return null;
        if (root.getClass().getName().equals(className)) return root;
        if (depth == 0) return null;
        for (Class<?> type = root.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().startsWith("java.") || type.getName().startsWith("android.")) break;
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                Object found = find(field.get(root), className, depth - 1, seen);
                if (found != null) return found;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> RuntimeException sneaky(Throwable error) throws T {
        throw (T) error;
    }
}
