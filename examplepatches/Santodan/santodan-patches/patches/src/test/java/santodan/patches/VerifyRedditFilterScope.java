package santodan.patches;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import com.reddit.domain.model.Link;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Checks keyword scopes and that a post opened by the user survives every list filter. */
public final class VerifyRedditFilterScope {
    private static final String GLOBAL = "redditplusplus_filter_keywords", COMMUNITY = "redditplusplus_filter_community_keywords";
    private static final Map<String, Object> SETTINGS = new HashMap<>();
    private static final SharedPreferences PREFERENCES = (SharedPreferences) Proxy.newProxyInstance(
        VerifyRedditFilterScope.class.getClassLoader(), new Class<?>[] { SharedPreferences.class }, (proxy, method, arguments) -> {
            if (method.getName().equals("contains")) return SETTINGS.containsKey(arguments[0]);
            if (method.getName().startsWith("get")) return SETTINGS.getOrDefault(arguments[0], arguments[1]);
            throw new AssertionError("Filtering must not write settings: " + method);
        });
    private static Class<?> runtime;

    /** Created without its constructor, because android.jar only contains stubs. */
    public static final class TestContext extends ContextWrapper {
        public TestContext() { super(null); }
        @Override public Context getApplicationContext() { return this; }
        @Override public SharedPreferences getSharedPreferences(String name, int mode) { return PREFERENCES; }
    }

    public static final class Element {
        final String id;
        Element(String id) { this.id = id; }
        public String getLinkId() { return id; }
        @Override public String toString() { return id; }
    }

    /** A rendered feed card; the runtime reads its post ID from "a". */
    public static final class Section {
        final String a;
        Section(String id) { a = id; }
    }

    private enum FeedType { HOME, SUBREDDIT, PDP, FBP, FBP_MEDIA }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static Object call(String name, Object... arguments) throws Exception {
        for (Method method : runtime.getDeclaredMethods())
            if (method.getName().equals(name) && method.getParameterCount() == arguments.length) {
                method.setAccessible(true);
                try { return method.invoke(null, arguments); }
                catch (InvocationTargetException error) { throw new AssertionError(name, error.getCause()); }
            }
        throw new AssertionError("Missing runtime method " + name);
    }

    private static Field field(String name) throws Exception {
        Field field = runtime.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static boolean hidden(String title, String community) throws Exception {
        return (Boolean) call("matches", new Link("x", title, community), call("keywordRules", PREFERENCES), Collections.emptyList());
    }

    @SuppressWarnings("unchecked")
    private static void post(String id, String title, String community) throws Exception {
        Constructor<?> constructor = Class.forName(runtime.getName() + "$PostInfo").getDeclaredConstructor(String.class,
            String.class, String.class, String.class, String.class, String.class, String.class);
        constructor.setAccessible(true);
        // A cached flair keeps the runtime from requesting the post.
        ((Map<String, Object>) field("POSTS").get(null)).put(id, constructor.newInstance(title, "", "", community, "News", "", ""));
    }

    private static String elements(FeedType type, List<Element> added, List<Element> existing) throws Exception {
        return String.valueOf(call("filterFeedElements", type, added, existing));
    }

    public static void main(String[] args) throws Exception {
        runtime = Class.forName("software.santodan.extension.redditfilter.RedditContentFilter");
        Field unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Object unsafe = unsafeField.get(null);
        field("applicationContext").set(null,
            unsafe.getClass().getMethod("allocateInstance", Class.class).invoke(unsafe, TestContext.class));

        SETTINGS.put(GLOBAL, "spoiler");
        SETTINGS.put(COMMUNITY, "pics::cat|dog\nr/Gaming::std::\\w+\nbroken::(\n::orphan");
        require(hidden("Big SPOILER", "pics") && hidden("Big spoiler", "other"), "Global rules apply everywhere");
        require(hidden("My cat", "Pics") && !hidden("My cat", "gaming"), "Community rules apply only there");
        require(hidden("Use std::move", "gaming") && !hidden("Use std::move", "pics"), "Expressions may contain the separator");
        require(!hidden("orphan (", "broken") && !hidden("orphan", ""), "Invalid rules are ignored");
        require(hidden("spoiler", "") && !hidden("cat", ""), "Only global rules apply without a community");

        String stored = (String) SETTINGS.get(COMMUNITY);
        require(call("communityKeywords", stored, "gaming").equals(List.of("std::\\w+")), "Rules of one community");
        String changed = (String) call("withCommunityKeywords", "a::one\nb::two\na::three", "a", List.of("four\nfive"));
        require(changed.equals("b::two\na::four\na::five"), "Saving replaces one community only: " + changed);
        require(call("withCommunityKeywords", changed, "a", List.of()).equals("b::two"), "Removing the last rule");

        // A notification opens its post as a listing with one entry; feed pages have more.
        Link match = new Link("a", "My cat", "pics"), other = new Link("b", "My cat", "gaming");
        require(call("filterListing", List.of(match)).equals(List.of(match)), "An opened post must stay in its listing");
        require(call("filterListing", List.of(match, other)).equals(List.of(other)), "Listing pages stay filtered");

        post("t3_open", "My cat", "pics");
        post("t3_cat", "Another cat", "pics");
        post("t3_game", "My cat", "gaming");
        Element open = new Element("t3_open"), openBody = new Element("t3_open"), cat = new Element("t3_cat"),
            game = new Element("t3_game"), comment = new Element("t1_comment");
        List<Element> page = Arrays.asList(comment, open, openBody, cat, game);
        for (FeedType feed : List.of(FeedType.HOME, FeedType.SUBREDDIT))
            require(elements(feed, page, List.of()).equals("[t1_comment, t3_game]"), feed + " " + elements(feed, page, List.of()));
        require((Boolean) call("hideFeedPost", new Section("t3_open")), "Cards in ordinary feeds stay filtered");
        for (FeedType detail : List.of(FeedType.PDP, FeedType.FBP, FeedType.FBP_MEDIA)) {
            require(elements(detail, page, List.of()).equals("[t1_comment, t3_open, t3_open, t3_game]"),
                detail + " must keep the opened post: " + elements(detail, page, List.of()));
            require(elements(detail, Arrays.asList(cat, open), List.of(open)).equals("[t3_open]"), detail + " next page");
        }
        require(!(Boolean) call("hideFeedPost", new Section("t3_open")), "The card of an opened post must be shown");
        require((Boolean) call("hideFeedPost", new Section("t3_cat")), "Cards of other posts stay filtered");
        require(elements(FeedType.HOME, page, List.of()).equals("[t1_comment, t3_game]"), "Opening a post must not unhide it in feeds");
        SETTINGS.replaceAll((key, value) -> "");
        require(call("filterFeedElements", FeedType.HOME, page, List.of()) == page, "No rules must leave the list untouched");
        System.out.println("PASS: global and community keywords, stored rules, opened posts in detail feeds");
    }
}
