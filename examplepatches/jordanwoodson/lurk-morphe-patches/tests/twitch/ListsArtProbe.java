import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;

/**
 * Hide streams on ART with Twitch's own HTTP client classes: a response made of them goes through the hook, and the one
 * that comes back is read with the client's own methods. Covers the patch's access to those renamed classes, on which
 * every answer to Twitch's server depends while the switch is on. Then No automatic feed refresh with Twitch's own list timer.
 * Usage: ProbeRunner ListsArtProbe &lt;patched.apk&gt;; bin/test-twitch-lists runs it.
 */
public final class ListsArtProbe {
    private static final Map<String, Object> stored = new HashMap<>();
    private static final String ANSWER = "{\"data\":{\"streams\":{\"edges\":["
        + "{\"cursor\":\"1\",\"node\":{\"id\":\"a\",\"broadcaster\":{\"login\":\"anna\"}}},"
        + "{\"cursor\":\"2\",\"node\":{\"id\":\"b\",\"broadcaster\":{\"login\":\"bert\"}}}]}}}";

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void settings() throws Exception {
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (proxy, method, values) -> {
                if (method.getName().equals("getBoolean") || method.getName().equals("getString")) {
                    return stored.getOrDefault((String) values[0], values[1]);
                }
                if (method.getName().equals("contains")) return stored.containsKey((String) values[0]);
                if (method.getName().endsWith("OnSharedPreferenceChangeListener")) return null;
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

    /** Saves a setting; the filter reads its lists again, which in the app a preference listener makes it do. */
    private static void set(String key, Object value) throws Exception {
        stored.put(key, value);
        Field lists = Class.forName("io.github.jordanwoodson.extension.shared.StreamFilter").getDeclaredField("lists");
        lists.setAccessible(true);
        lists.set(null, null);
    }

    /** A body as the client's own copy of one: a type (none here), a length and a buffer. */
    private static Object body(String type, String text) throws Exception {
        Object buffer = ProbeLocators.allocate(ProbeLocators.typeClass("twitch.lists.buffer"));
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        for (Method write : buffer.getClass().getMethods()) {
            if (write.getName().equals("write") && !write.isBridge() && write.getParameterCount() == 1
                    && write.getParameterTypes()[0] == byte[].class) {
                write.invoke(buffer, (Object) bytes);
            }
        }
        Constructor<?> constructor = ProbeLocators.typeClass("twitch.lists.copied_body").getDeclaredConstructors()[0];
        constructor.setAccessible(true);
        Object media = ProbeLocators.allocate(constructor.getParameterTypes()[0]);
        for (Field field : media.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType() != String.class) continue;
            field.setAccessible(true);
            field.set(media, type);
        }
        return constructor.newInstance(media, (long) bytes.length, buffer);
    }

    private static Object response(String url, String type) throws Exception {
        Field requestField = ProbeLocators.fieldOf("twitch.lists.request");
        Field addressField = ProbeLocators.fieldOf("twitch.lists.address");
        Object address = ProbeLocators.allocate(addressField.getType());
        for (Field field : address.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType() != String.class) continue;
            field.setAccessible(true);
            field.set(address, url);
        }
        Object request = ProbeLocators.allocate(requestField.getType());
        addressField.set(request, address);
        Object response = ProbeLocators.allocate(requestField.getDeclaringClass());
        for (Field field : response.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            if (field.getType() == String.class) field.set(response, "OK");
            else if (field.getType() == int.class) field.set(response, 200);
            else if (field.getType().isEnum()) field.set(response, field.getType().getEnumConstants()[0]);
            else if (field.getType().isInterface()) {
                field.set(response, Proxy.newProxyInstance(ListsArtProbe.class.getClassLoader(), new Class<?>[]{field.getType()},
                        (proxy, method, values) -> null));
            }
            else {
                // The headers, a list of names and values: none.
                for (Field list : field.getType().getDeclaredFields()) {
                    if (Modifier.isStatic(list.getModifiers()) || list.getType() != String[].class) continue;
                    Object headers = ProbeLocators.allocate(field.getType());
                    list.setAccessible(true);
                    list.set(headers, new String[0]);
                    field.set(response, headers);
                }
            }
        }
        requestField.set(response, request);
        ProbeLocators.fieldOf("twitch.lists.body").set(response, body(type, ANSWER));
        return response;
    }

    private static String read(Object response) throws Exception {
        Field body = ProbeLocators.fieldOf("twitch.lists.body");
        for (Method bytes : body.getType().getDeclaredMethods()) {
            if (bytes.getReturnType() == byte[].class && bytes.getParameterCount() == 0) {
                return new String((byte[]) bytes.invoke(body.get(response)), StandardCharsets.UTF_8);
            }
        }
        throw new AssertionError("a body can't be read");
    }

    /** The native list queries rename fields: every name they give a title, channel or tags must be one TwitchLists reads. */
    private static void names(String apk) throws Exception {
        List<String> known = Arrays.asList("streamBroadcaster", "streamTitle", "vodTitle", "streamTags");
        Set<String> queries = new TreeSet<>();
        Pattern query = Pattern.compile("query (PopularStreamsQuery|StreamsForGameQuery|GameVodsQuery|ClipsByGameQuery|TopClips"
            + "|FeedItems|PersonalSections|RecommendedStreamsForUser|TabletHomeRowChannelRecsQuery|SearchForQuery|SearchStreamsQuery"
            + "|SearchSuggestionsQuery)[( ][^\\x00]*");
        Pattern renamed = Pattern.compile("(\\w+): (?:title|broadcaster|owner|tags|freeformTags|contentTags|login|displayName|broadcastSettings)[ ({]");
        try (ZipFile zip = new ZipFile(apk)) {
            for (int i = 1; zip.getEntry("classes" + (i == 1 ? "" : i) + ".dex") != null; i++) {
                String dex;
                try (InputStream input = zip.getInputStream(zip.getEntry("classes" + (i == 1 ? "" : i) + ".dex"))) {
                    dex = new String(input.readAllBytes(), StandardCharsets.ISO_8859_1);
                }
                for (Matcher text = query.matcher(dex); text.find(); ) {
                    queries.add(text.group(1));
                    for (Matcher name = renamed.matcher(text.group()); name.find(); ) {
                        // A category's tags, which don't count.
                        if (name.group(1).equals("gameTags")) continue;
                        check(known.contains(name.group(1)), text.group(1) + " asks for " + name.group() + ", which Hide streams doesn't read");
                    }
                }
            }
        }
        check(queries.size() == 12, "Twitch's native list queries changed, only found " + queries);
    }

    /** A list that was filled an hour ago is due for Twitch, and with the switch on only one that was never filled is. */
    private static void refresh() throws Exception {
        Field loaded = ProbeLocators.fieldOf("twitch.refresh.loaded");
        Object timer = loaded.getDeclaringClass().getConstructor(long.class).newInstance(300_000L);
        Method due = Class.forName("io.github.jordanwoodson.extension.shared.twitch.TwitchFeedRefresh").getMethod("due", Object.class);
        for (boolean on : new boolean[]{false, true}) {
            stored.put("no_feed_refresh", on);
            loaded.set(timer, null);
            check((boolean) due.invoke(null, timer), "a list that was never filled doesn't load, switch " + on);
            loaded.set(timer, System.currentTimeMillis());
            check(!(boolean) due.invoke(null, timer), "a new list loads again, switch " + on);
            loaded.set(timer, System.currentTimeMillis() - 3_600_000L);
            check((boolean) due.invoke(null, timer) != on, "an old list " + (on ? "loads again" : "stays") + ", switch " + on);
        }
        System.out.println("PASS: No automatic feed refresh keeps a filled list however old it is, and only with the switch on");
    }

    public static void main(String[] args) throws Exception {
        ProbeLocators.load(args[0]);
        settings();
        if (ProbeLocators.has("twitch.refresh.loaded")) refresh();
        else System.out.println("SKIP: No automatic feed refresh (not in this APK)");
        if (!ProbeLocators.has("twitch.lists.body")) {
            System.out.println("SKIP: Hide streams (not in this APK)");
            return;
        }
        names(args[0]);
        Method filter = Class.forName("io.github.jordanwoodson.extension.shared.twitch.TwitchLists").getMethod("filter", Object.class);
        String gql = "https://gql.twitch.tv/gql";
        String json = "application/json; charset=utf-8";

        set("stream_blocked_channels", "bert");
        Object off = response(gql, json);
        check(filter.invoke(null, off) == off && read(off).equals(ANSWER), "off: Twitch's own response");

        set("stream_filter", true);
        Object given = response(gql, json);
        Object pruned = filter.invoke(null, given);
        check(pruned != given && pruned.getClass() == given.getClass(), "on: a new response");
        Field request = ProbeLocators.fieldOf("twitch.lists.request");
        check(request.get(pruned) == request.get(given), "of the same request");
        String left = read(pruned);
        check(left.contains("\"anna\"") && !left.contains("bert"), "without the hidden channel: " + left);

        set("stream_blocked_channels", "nobody");
        check(read(filter.invoke(null, response(gql, json))).equals(ANSWER), "nothing to hide: the same bytes, readable again");

        set("stream_blocked_channels", "bert");
        Object elsewhere = response("https://usher.ttvnw.net/api", json);
        check(filter.invoke(null, elsewhere) == elsewhere, "another server's response isn't read");
        Object stream = response(gql, "text/event-stream");
        check(filter.invoke(null, stream) == stream, "nor one that isn't JSON");
        System.out.println("PASS: Hide streams reads, changes and hands back a response of Twitch's own HTTP client, only from "
                + "Twitch's GraphQL server and only with the switch on");
    }
}
