import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Third-party emotes in the emote picker and autocomplete, on ART with the real Twitch classes. Signed out,
 * Twitch shows "Login to Chat" instead of the chat input, so neither can be opened in the app; this calls
 * the code behind them instead:
 *
 * <ul>
 *   <li>the picker presenter's function that turns the user's emote sets into sections (the hooked Function3
 *   case), which with the switch on must build a section per service, headed by the service's name, holding
 *   the channel's and the global emotes as picker items, and with it off nothing of Lurk's;</li>
 *   <li>the chat input's autocomplete filter over Twitch's emote source, which must list the services' emotes
 *   for a prefix in Twitch's order, without codes Twitch already has, and nothing for other sources.</li>
 * </ul>
 *
 * The emote lists are put in Lurk's cache as if the services had answered, so nothing is fetched.
 * Obfuscated names come from the APK's locators.
 */
public final class EmotePickerArtProbe {
    private static final Map<String, Object> settings = new HashMap<>();
    private static final String EMOTES = "io.github.jordanwoodson.extension.shared.twitch.TwitchEmotes";
    private static final int CHANNEL = 12345;
    private static Object unsafe;
    private static int failures;

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void install() throws Exception {
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (proxy, method, values) -> {
                Object value = settings.getOrDefault((String) values[0], values[1]);
                if (method.getName().equals("getBoolean") || method.getName().equals("getString")) return value;
                throw new UnsupportedOperationException(method.getName());
            });
        Context context = new ContextWrapper(null) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
        };
        Field field = Class.forName("io.github.jordanwoodson.extension.shared.settings.Settings").getDeclaredField("context");
        field.setAccessible(true);
        field.set(null, context);
        Field theUnsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        unsafe = theUnsafe.get(null);
    }

    private static Object allocate(Class<?> type) throws Exception {
        return unsafe.getClass().getMethod("allocateInstance", Class.class).invoke(unsafe, type);
    }

    private static Method method(Class<?> owner, String name, Class<?>... types) throws Exception {
        Method method = owner.getDeclaredMethod(name, types);
        method.setAccessible(true);
        return method;
    }

    /** Puts a provider list into Lurk's cache, as a finished request would. [code, id] pairs. */
    private static void cache(String key, String... pairs) throws Exception {
        Class<?> emote = Class.forName(EMOTES + "$Emote");
        // (code, ID, owner): the owner is only shown by Emote and badge info.
        Constructor<?> make = emote.getDeclaredConstructor(String.class, String.class, String.class);
        make.setAccessible(true);
        Object emotes = Array.newInstance(emote, pairs.length / 2);
        for (int i = 0; i < pairs.length; i += 2) Array.set(emotes, i / 2, make.newInstance(pairs[i], pairs[i + 1], null));
        method(Class.forName(EMOTES), "put", String.class, emotes.getClass(), long.class).invoke(null, key, emotes, 3_600_000L);
    }

    private static Object tuid(int id) throws Exception {
        return Class.forName("tv.twitch.android.models.Tuid").getConstructor(int.class).newInstance(id);
    }

    /** Every String field of [value], in declaration order. */
    private static List<String> strings(Object value) throws Exception {
        List<String> out = new ArrayList<>();
        for (Field field : value.getClass().getDeclaredFields()) {
            if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            out.add((String) field.get(value));
        }
        return out;
    }

    private static Object fieldOf(Object target, Class<?> type) throws Exception {
        for (Field field : target.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !type.isAssignableFrom(field.getType())) continue;
            field.setAccessible(true);
            return field.get(target);
        }
        throw new AssertionError("No " + type + " in " + target.getClass());
    }

    private static Object fieldNotOf(Object target, Class<?> type) throws Exception {
        for (Field field : target.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || type.isAssignableFrom(field.getType())) continue;
            field.setAccessible(true);
            return field.get(target);
        }
        throw new AssertionError("Only " + type + " in " + target.getClass());
    }

    // ---------------------------------------------------------------------------------------------
    // Picker

    private static Method sets;
    private static Constructor<?> setsCase;
    private static int pickerCase = -1;
    private static Object presenter;
    private static Object surface;

    private static void pickerSetup() throws Exception {
        Class<?> picker = Class.forName(ProbeLocators.type("twitch.match.emote_picker"));
        Method section = null;
        String sectionName = ProbeLocators.method("twitch.emote_picker.section");
        for (Method candidate : picker.getDeclaredMethods()) {
            if (candidate.getName().equals(sectionName) && candidate.getParameterTypes().length == 3) section = candidate;
        }
        check(section != null, "No section builder " + sectionName);
        surface = enumValue(section.getParameterTypes()[2], "Chat");
        // The emote class's asset type decides whether the presenter asks its animation setting.
        Class<?> emote = Class.forName(ProbeLocators.type("twitch.match.client_emote"));
        Class<?> assetType = null;
        for (Constructor<?> constructor : emote.getDeclaredConstructors()) {
            if (constructor.getParameterTypes().length == 6) assetType = constructor.getParameterTypes()[3];
        }
        presenter = allocate(picker);
        // Static emotes only ask the animation helper's type check, so an empty helper is enough.
        for (Field field : picker.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            for (Method candidate : field.getType().getDeclaredMethods()) {
                if (candidate.getReturnType() == boolean.class && candidate.getParameterTypes().length == 1 &&
                    candidate.getParameterTypes()[0] == assetType) {
                    field.setAccessible(true);
                    field.set(presenter, allocate(field.getType()));
                }
            }
        }
        Class<?> lambda = Class.forName(ProbeLocators.type("twitch.match.emote_picker_sets"));
        sets = lambda.getMethod("invoke", Object.class, Object.class, Object.class);
        setsCase = lambda.getDeclaredConstructor(int.class, Object.class, Object.class, Object.class);
        setsCase.setAccessible(true);
        // R8 merged the presenter's Function3 into a class with a case number; the one that takes the sets
        // answers the arguments with a Pair, every other one fails on them.
        settings.put("emotes_picker", false);
        List<Integer> found = new ArrayList<>();
        for (int i = 0; i < 64; i++) {
            try {
                Object result = sets.invoke(setsCase.newInstance(i, presenter, tuid(CHANNEL), surface),
                    new ArrayList<>(), optional(), optional());
                if (result != null && result.getClass().getName().equals("kotlin.Pair")) found.add(i);
            } catch (InvocationTargetException | RuntimeException e) {
                // Not this case.
            }
        }
        check(found.size() == 1, "Expected one sets case, found " + found);
        pickerCase = found.get(0);
    }

    private static Object enumValue(Class<?> type, String name) {
        for (Object constant : type.getEnumConstants()) {
            if (((Enum<?>) constant).name().equals(name)) return constant;
        }
        throw new AssertionError("No " + name + " in " + type);
    }

    private static Object optional() throws Exception {
        return allocate(Class.forName("tv.twitch.android.util.Optional"));
    }

    /** One value of a kotlin.Pair, which keeps them in two fields, first then second (R8 renamed its getters). */
    private static Object half(Object pair, int which) throws Exception {
        List<Object> values = new ArrayList<>();
        for (Field field : pair.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            values.add(field.get(pair));
        }
        return values.get(which);
    }

    /** The presenter's sections after the channel's own, for no sets of the user's own. */
    private static List<?> rawSections() throws Exception {
        return (List<?>) half(sets.invoke(setsCase.newInstance(pickerCase, presenter, tuid(CHANNEL), surface),
            new ArrayList<>(), optional(), optional()), 1);
    }

    /** Those sections as header strings to item IDs. */
    private static Map<String, List<String>> sections() throws Exception {
        Map<String, List<String>> out = new LinkedHashMap<>();
        for (Object section : rawSections()) {
            List<?> items = (List<?>) fieldOf(section, List.class);
            Object header = fieldNotOf(section, List.class);
            List<String> ids = new ArrayList<>();
            for (Object item : items) ids.add(strings(item).get(0));
            // The presenter sorts a section's emotes its own way; compare the contents.
            Collections.sort(ids);
            out.put(String.join("|", strings(header).subList(0, 2)), ids);
        }
        return out;
    }

    private static void picker() throws Exception {
        pickerSetup();
        settings.put("emotes_picker", true);
        Map<String, List<String>> on = sections();
        check(on.equals(Map.of(
            "7TV|7TV", List.of("lurk7s_chan1", "lurk7s_dup", "lurk7s_glob1", "lurk7s_peepo"),
            "BetterTTV|BetterTTV", List.of("lurkbs_laugh"))), "Sections with the switch on: " + on);
        settings.put("emotes_picker", false);
        check(sections().isEmpty(), "The switch off must leave the sets alone");
        settings.put("emotes_picker", true);
        settings.put("emotes_7tv", false);
        settings.put("emotes_bttv", false);
        check(sections().isEmpty(), "No section without a service");
        settings.put("emotes_7tv", true);
        settings.put("emotes_bttv", true);
    }

    // ---------------------------------------------------------------------------------------------
    // Autocomplete

    private static Method filter;
    private static Object kv1;
    private static Field current;
    private static Object twitchSource;

    private static void autocompleteSetup() throws Exception {
        Class<?> filterClass = Class.forName(ProbeLocators.type("twitch.match.autocomplete_filter"));
        filter = filterClass.getDeclaredMethod("performFiltering", CharSequence.class);
        filter.setAccessible(true);
        // The filter's constructor that takes its adapter (R8 merges the filter class with others since 32.1.0).
        Constructor<?> make = null;
        for (Constructor<?> constructor : filterClass.getDeclaredConstructors()) {
            if (constructor.getParameterTypes().length == 1) make = constructor;
        }
        check(make != null, "No autocomplete filter constructor with its adapter");
        Class<?> adapter = make.getParameterTypes()[0];
        kv1 = allocate(adapter);
        Class<?> sourceType = Class.forName(ProbeLocators.type("twitch.match.emote_autocomplete"));
        for (Field field : adapter.getDeclaredFields()) {
            if (field.getType().isInterface() && field.getType().isAssignableFrom(sourceType)) current = field;
        }
        check(current != null, "No source field in the autocomplete adapter");
        current.setAccessible(true);
        // Twitch's emote source with one emote of its own: its code-to-emote map, and a sort order that is
        // never asked (a group of one isn't sorted).
        twitchSource = allocate(sourceType);
        Field order = sourceType.getDeclaredField(ProbeLocators.field("twitch.emote_picker.autocomplete_order"));
        order.setAccessible(true);
        order.set(twitchSource, allocate(Class.forName(ProbeLocators.type("twitch.emote_picker.autocomplete_order_type"))));
        Class<?> emote = Class.forName(ProbeLocators.type("twitch.match.client_emote"));
        Constructor<?> emoteInit = null;
        for (Constructor<?> constructor : emote.getDeclaredConstructors()) {
            if (constructor.getParameterTypes().length == 6) emoteInit = constructor;
        }
        Class<?>[] types = emoteInit.getParameterTypes();
        Object own = emoteInit.newInstance("1001", "peepoTwitch", tuid(CHANNEL), enumValue(types[3], "STATIC"),
            Collections.emptyList(), enumValue(types[5], "OTHER"));
        LinkedHashMap<String, Object> byCode = new LinkedHashMap<>();
        byCode.put("peepoTwitch", own);
        Field map = sourceType.getDeclaredField(ProbeLocators.field("twitch.emote_picker.autocomplete_map"));
        map.setAccessible(true);
        map.set(twitchSource, byCode);
        filterInstance = make.newInstance(kv1);
    }

    private static Object filterInstance;

    private static List<String> complete(Object source, String typed) throws Exception {
        current.set(kv1, source);
        Object results = filter.invoke(filterInstance, typed);
        List<?> values = (List<?>) results.getClass().getField("values").get(results);
        List<String> out = new ArrayList<>();
        if (values == null) return out;
        for (Object value : values) {
            if (value instanceof String) {
                out.add((String) value);
            } else {
                String text = value.toString();
                int token = text.indexOf("token=");
                out.add(text.substring(token + 6, text.indexOf(',', token)));
            }
        }
        return out;
    }

    private static void autocomplete() throws Exception {
        autocompleteSetup();
        settings.put("emotes_picker", true);
        List<String> on = complete(twitchSource, ":pe");
        check(on.equals(List.of("peepoTwitch", "peepoClap", "pepeLaugh", "WidepeepoHappy")),
            "Autocomplete with the switch on: " + on);
        check(complete(twitchSource, "pepel").equals(List.of("pepeLaugh")), "Case-insensitive prefix");
        settings.put("emotes_picker", false);
        check(complete(twitchSource, ":pe").equals(List.of("peepoTwitch")), "The switch off must leave Twitch's answer");
        settings.put("emotes_picker", true);
        // Another source (chatters, commands) keeps its own answer.
        Object users = Proxy.newProxyInstance(current.getType().getClassLoader(), new Class<?>[]{current.getType()},
            (proxy, method, values) -> {
                if (method.getReturnType() == ArrayList.class) return new ArrayList<>(List.of("pepega_viewer"));
                if (method.getReturnType() == boolean.class) return false;
                return null;
            });
        check(complete(users, "pe").equals(List.of("pepega_viewer")), "Other sources must keep their answer");
    }

    /** The real chat input tokenizer: where the token to complete starts in {@code text}, cursor at its end. */
    private static int tokenStart(String text) throws Exception {
        Class<?> type = Class.forName(ProbeLocators.type("twitch.emote_picker.tokenizer"));
        Constructor<?> make = type.getDeclaredConstructors()[0];
        Class<?>[] parameters = make.getParameterTypes();
        check(parameters.length == 3 && parameters[0] == parameters[2], "Unexpected tokenizer constructor");
        // The two detectors ('@' and ':'); the tokenizer takes the larger of their answers, so their order is moot.
        Constructor<?> detector = parameters[0].getDeclaredConstructor(int.class);
        detector.setAccessible(true);
        // The input view: only its commands helper is read, which with nothing set knows no commands.
        Object view = allocate(parameters[1]);
        for (Field field : parameters[1].getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive() || field.getType().isInterface()) continue;
            for (Method method : field.getType().getDeclaredMethods()) {
                if (method.getReturnType() == boolean.class && method.getParameterTypes().length == 1
                        && method.getParameterTypes()[0] == List.class) {
                    field.setAccessible(true);
                    field.set(view, allocate(field.getType()));
                }
            }
        }
        make.setAccessible(true);
        Object tokenizer = make.newInstance(detector.newInstance(1), view, detector.newInstance(0));
        Method start = type.getMethod("findTokenStart", CharSequence.class, int.class);
        return (int) start.invoke(tokenizer, text, text.length());
    }

    private static void bareAutocomplete() throws Exception {
        autocompleteSetup();
        settings.put("emotes_picker", true);
        settings.put("emotes_autocomplete_bare", false);
        check(complete(twitchSource, "pee").equals(List.of("peepoTwitch", "peepoClap", "WidepeepoHappy")),
            "Off: Twitch's matching, contains included: " + complete(twitchSource, "pee"));
        check(tokenStart("say pepe") == 0 && tokenStart("hi :pe") == 3 && tokenStart("@vie") == 1, "Off: Twitch's tokens");
        Method trigger = Class.forName(EMOTES).getMethod("bareTrigger", boolean.class, CharSequence.class);
        check(!(boolean) trigger.invoke(null, false, "say pepe") && (boolean) trigger.invoke(null, true, "hi :pe"), "Off: Twitch's ':' check");

        settings.put("emotes_autocomplete_bare", true);
        check(complete(twitchSource, "pee").equals(List.of("peepoTwitch", "peepoClap")),
            "On: a plain word gets prefix matches only: " + complete(twitchSource, "pee"));
        check(complete(twitchSource, ":pee").equals(List.of("peepoTwitch", "peepoClap", "WidepeepoHappy")), "':' unchanged");
        check(complete(twitchSource, "PEPEL").equals(List.of("pepeLaugh")), "Any case");
        settings.put("emotes_picker", false);
        check(complete(twitchSource, "pee").equals(List.of("peepoTwitch", "peepoClap")),
            "Bare autocomplete includes providers independently of the picker");
        check(complete(twitchSource, ":pee").equals(List.of("peepoTwitch")),
            "Bare autocomplete does not enable provider colon matches without the picker");
        settings.put("emotes_autocomplete_bare_match", "1");
        check(complete(twitchSource, "pee").equals(List.of("peepoTwitch", "peepoClap", "WidepeepoHappy")),
            "Without the picker, Anywhere includes providers too");
        settings.put("emotes_autocomplete_bare_match", "0");
        settings.put("emotes_picker", true);
        check(tokenStart("say pepe") == 4 && tokenStart("pepe") == 0, "On: the plain word is the token");
        check(tokenStart("say pe") == 0, "Two characters aren't enough");
        check(tokenStart("hi :pe") == 3 && tokenStart("@vie") == 1 && tokenStart("hi @vie") == 4, "':' and '@' unchanged");
        check(tokenStart("/ban pepe") == 0 && tokenStart("say !cmd") == 0, "Commands and symbols aren't emotes");
        check((boolean) trigger.invoke(null, false, "say Kappa") && !(boolean) trigger.invoke(null, false, "say Ka")
            && !(boolean) trigger.invoke(null, false, "say Kappa ") && !(boolean) trigger.invoke(null, false, "/me Kappa"),
            "On: the trigger follows the same rule");
        // The choices under the switch (issue 65): matches anywhere in the name, and fewer characters.
        settings.put("emotes_autocomplete_bare_match", "1");
        check(complete(twitchSource, "pee").equals(List.of("peepoTwitch", "peepoClap", "WidepeepoHappy")),
            "Anywhere: a plain word matches like ':', prefixes first: " + complete(twitchSource, "pee"));
        settings.put("emotes_autocomplete_bare_match", "0");
        settings.put("emotes_autocomplete_bare_min", "2");
        check(tokenStart("say pe") == 4 && (boolean) trigger.invoke(null, false, "say Ka") && tokenStart("say p") == 0,
            "Two characters: enough, one isn't");
        settings.put("emotes_autocomplete_bare_min", "4");
        check(tokenStart("say pep") == 0 && tokenStart("say pepe") == 4, "Four characters");
        settings.remove("emotes_autocomplete_bare_min");
        settings.remove("emotes_autocomplete_bare_match");
        settings.put("emotes_autocomplete_bare", false);
    }

    private static final String FAVORITES = "io.github.jordanwoodson.extension.shared.twitch.TwitchEmoteFavorites";

    /** A picker item for {@code emote}, made by the presenter's own item builder. */
    private static Object item(Object emote) throws Exception {
        for (Method method : presenter.getClass().getDeclaredMethods()) {
            Class<?>[] p = method.getParameterTypes();
            if (p.length == 5 && p[0] == emote.getClass() && p[1] == String.class && p[4] == boolean.class) {
                method.setAccessible(true);
                return method.invoke(presenter, emote, "set", tuid(CHANNEL), surface, false);
            }
        }
        throw new AssertionError("No item builder");
    }

    private static Object emote(String id, String code, boolean variants) throws Exception {
        Class<?> type = Class.forName(ProbeLocators.type("twitch.match.client_emote"));
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length != 6) continue;
            List<Object> modified = new ArrayList<>();
            if (variants) modified.add(constructor.newInstance(id + "_SG", code + "_SG", tuid(CHANNEL),
                enumValue(types[3], "STATIC"), Collections.emptyList(), enumValue(types[5], "OTHER")));
            return constructor.newInstance(id, code, tuid(CHANNEL), enumValue(types[3], "STATIC"), modified,
                enumValue(types[5], "OTHER"));
        }
        throw new AssertionError("No emote constructor");
    }

    private static boolean press(Object item) throws Exception {
        return (boolean) method(Class.forName(FAVORITES), "pressed", Context.class, Object.class).invoke(null, null, item);
    }

    private static void favorites() throws Exception {
        if (pickerCase < 0) pickerSetup();
        Map<String, Object> stored = new HashMap<>();
        SharedPreferences.Editor[] editor = new SharedPreferences.Editor[1];
        editor[0] = (SharedPreferences.Editor) Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(),
            new Class<?>[]{SharedPreferences.Editor.class}, (proxy, method, values) -> {
                if (method.getName().equals("putString")) { stored.put((String) values[0], values[1]); return editor[0]; }
                if (method.getName().equals("commit")) return true;
                return null;
            });
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(),
            new Class<?>[]{SharedPreferences.class}, (proxy, method, values) -> {
                if (method.getName().equals("getString")) return stored.getOrDefault((String) values[0], values[1]);
                if (method.getName().equals("edit")) return editor[0];
                throw new UnsupportedOperationException(method.getName());
            });
        Field store = Class.forName(FAVORITES).getDeclaredField("preferences");
        store.setAccessible(true);
        store.set(null, preferences);
        Method forget = method(Class.forName(FAVORITES), "forget");
        forget.invoke(null);
        settings.put("emotes_picker", false);
        settings.put("emotes_favorites", false);
        Object twitch = item(emote("1001", "peepoTwitch", false));
        check(!press(twitch) && stored.isEmpty(), "Off: a long press is Twitch's");
        settings.put("emotes_favorites", true);
        check(sections().isEmpty(), "No favorites, no section");
        check(press(twitch), "A long press on a Twitch emote adds it");
        check(press(item(emote("lurk7a_peepo", "peepoClap", false))), "And on a 7TV one");
        check(!press(item(emote("1002", "subHype", true))), "An emote with Twitch's variants keeps Twitch's long press");
        Map<String, List<String>> sections = sections();
        check(sections.keySet().iterator().next().equals("Favorites|Favorites")
            && sections.get("Favorites|Favorites").equals(List.of("1001", "lurk7a_peepo")), "The Favorites section: " + sections);
        settings.put("emotes_picker", true);
        List<String> order = new ArrayList<>(sections().keySet());
        check(order.equals(List.of("Favorites|Favorites", "7TV|7TV", "BetterTTV|BetterTTV")), "Favorites go first: " + order);
        // A new process reads the same list back.
        String line = String.valueOf(stored.get("favorites"));
        check(line.equals("1001\tpeepoTwitch\tSTATIC\tOTHER\nlurk7a_peepo\tpeepoClap\tSTATIC\tOTHER"), "Stored: " + line);
        forget.invoke(null);
        check(sections().get("Favorites|Favorites").equals(List.of("1001", "lurk7a_peepo")), "Read back after a restart");
        // A long press on a favorite (in its section or anywhere) removes it.
        check(press(twitch) && sections().get("Favorites|Favorites").equals(List.of("lurk7a_peepo")), "Removed");
        settings.put("emotes_favorites", false);
        check(!sections().containsKey("Favorites|Favorites"), "Off: no section, the list kept");
        settings.put("emotes_favorites", true);
        check(press(item(emote("lurk7a_peepo", "peepoClap", false))) && !sections().containsKey("Favorites|Favorites"), "Last one removed");
        settings.put("emotes_favorites", false);
    }

    private static Object construct(Class<?> type, Object... arguments) throws Exception {
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (constructor.getParameterTypes().length != arguments.length) continue;
            constructor.setAccessible(true);
            try { return constructor.newInstance(arguments); } catch (IllegalArgumentException other) { /* Not this one. */ }
        }
        throw new AssertionError("No constructor of " + type + " for " + arguments.length + " arguments");
    }

    private static void set(Field field, Object target, Object value) throws Exception {
        field.setAccessible(true);
        field.set(target, value);
    }

    /** The login in each section's header, null for one of Twitch's own (Frequently used, Global). */
    private static List<String> logins(List<?> sections) throws Exception {
        List<String> out = new ArrayList<>();
        for (Object section : sections) {
            Object header = fieldNotOf(section, List.class);
            out.add(header.getClass() == ProbeLocators.typeClass("twitch.match.emote_header") ? strings(header).get(0) : null);
        }
        return out;
    }

    /** The scroll position Twitch's state machine gives for a tap on [tab], with [sections] shown. */
    private static int tapped(String tab, List<?> sections) throws Exception {
        String[] list = {ProbeLocators.type("twitch.emote_picker.adapter_sections"), ProbeLocators.field("twitch.emote_picker.adapter_sections")};
        String[] header = {ProbeLocators.type("twitch.emote_picker.adapter_header"), ProbeLocators.field("twitch.emote_picker.adapter_header")};
        // The adapter's sections, as Twitch fills it from the state's: an item per emote and one for the header.
        ArrayList<Object> shown = new ArrayList<>();
        for (Object section : sections) {
            Class<?> type = Class.forName(header[0]);
            Object made = allocate(type);
            set(type.getDeclaredField(header[1]), made, fieldNotOf(section, List.class));
            for (Field field : type.getSuperclass().getDeclaredFields()) {
                if (field.getType() == List.class) set(field, made, fieldOf(section, List.class));
                if (field.getType().isEnum()) set(field, made, enumValue(field.getType(), "ALWAYS_SHOW"));
            }
            shown.add(made);
        }
        Object adapter = allocate(Class.forName(list[0]));
        set(Class.forName(list[0]).getDeclaredField(list[1]), adapter, shown);
        // The presenter reaches it through a holder that R8 gave fields of type Object.
        for (Field field : presenter.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            List<Field> untyped = new ArrayList<>();
            for (Field held : field.getType().getDeclaredFields()) {
                if (held.getType() == Object.class && !Modifier.isStatic(held.getModifiers())) untyped.add(held);
            }
            if (untyped.size() < 4) continue;
            Object holder = allocate(field.getType());
            for (Field held : untyped) set(held, holder, adapter);
            set(field, presenter, holder);
        }
        Class<?> tap = Class.forName(ProbeLocators.type("twitch.emote_picker.tapped_tab"));
        Class<?> tabs = tap.getDeclaredField(ProbeLocators.field("twitch.emote_picker.tapped_tab")).getType();
        Class<?> stateType = ProbeLocators.typeClass("twitch.match.emote_picker_state");
        Object state = construct(stateType, true, null, true, enumValue(tabs, "ALL"), sections, false);
        Class<?> machine = ProbeLocators.typeClass("twitch.match.emote_picker_tabs");
        Method invoke = machine.getMethod("invoke", Object.class, Object.class);
        List<Integer> positions = new ArrayList<>();
        for (int which = 0; which < 64; which++) {
            try {
                Object made = invoke.invoke(construct(machine, 2, presenter, presenter.getClass(), "", "", 0, which),
                    state, construct(tap, enumValue(tabs, tab)));
                for (Field field : made.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) continue;
                    field.setAccessible(true);
                    Object value = field.get(made);
                    if (value != null && value.getClass() == stateType) positions.add((Integer) fieldOf(value, Integer.class));
                }
            } catch (InvocationTargetException | RuntimeException e) {
                // Not this case.
            }
        }
        check(positions.size() == 1, "Expected one state machine for the picker, found " + positions);
        return positions.get(0);
    }

    /** Issue 131: Favorites above Frequently used and the channel's emotes, and the tabs still going to their sections. */
    private static void favoritesFirst() throws Exception {
        if (pickerCase < 0) pickerSetup();
        settings.put("emotes_picker", true);
        Class<?> sectionType = ProbeLocators.typeClass("twitch.match.emote_ui_set");
        Class<?> named = ProbeLocators.typeClass("twitch.match.emote_header");
        Class<?> tabs = Class.forName(ProbeLocators.type("twitch.emote_picker.tapped_tab"))
            .getDeclaredField(ProbeLocators.field("twitch.emote_picker.tapped_tab")).getType();
        Class<?> plain = ProbeLocators.find("a header of Twitch's own", type -> type != named
            && type.getSuperclass() == named.getSuperclass() && ProbeLocators.fieldsOfType(type, tabs).size() == 1);
        List<Object> five = new ArrayList<>(Collections.nCopies(5, new Object()));
        Object frequent = construct(sectionType, allocate(plain), five);
        Object channel = construct(sectionType, construct(named, "streamer", "Streamer", "https://example.com/a.png", false), five.subList(0, 3));
        Object global = construct(sectionType, allocate(plain), five.subList(0, 2));
        Class<?> join = ProbeLocators.typeClass("twitch.match.emote_picker_sections");
        Class<?> pairType = Class.forName("kotlin.Pair");
        for (boolean on : new boolean[]{false, true}) {
            settings.put("emotes_favorites", true);
            Object twitch = item(emote("1001", "peepoTwitch", false));
            if (on) check(press(twitch), "Added");
            settings.put("emotes_favorites", on);
            List<Object> rest = new ArrayList<>(rawSections());
            rest.add(global);
            for (boolean withChannel : new boolean[]{true, false}) {
                Object pair = construct(pairType, withChannel ? channel : null, rest);
                Object joined = join.getMethod("invoke", Object.class, Object.class).invoke(construct(join, presenter), frequent, pair);
                List<?> sections = (List<?>) half(joined, 0);
                check(half(joined, 1).equals(withChannel), "Whether the channel has emotes changed");
                List<String> expected = new ArrayList<>();
                if (on) expected.add("Favorites");
                expected.add(null);
                if (withChannel) expected.add("streamer");
                Collections.addAll(expected, "7TV", "BetterTTV", null);
                check(logins(sections).equals(expected), "Sections, favorites " + on + ": " + logins(sections));
                // Where each section starts: what a tab has to scroll to.
                Map<Object, Integer> starts = new java.util.IdentityHashMap<>();
                int at = 0;
                for (Object section : sections) {
                    starts.put(section, at);
                    at += ((List<?>) fieldOf(section, List.class)).size() + 1;
                }
                check(tapped("FREQUENTLY_USED", sections) == starts.get(frequent), "Frequently used tab, favorites " + on);
                if (withChannel) check(tapped("CHANNEL", sections) == starts.get(channel), "Channel tab, favorites " + on);
                check(tapped("ALL", sections) == starts.get(global), "All tab, favorites " + on + ": " + tapped("ALL", sections) + " for " + starts.get(global));
            }
        }
        settings.put("emotes_favorites", true);
        check(press(item(emote("1001", "peepoTwitch", false))), "Removed again");
        settings.put("emotes_favorites", false);
    }

    // ---------------------------------------------------------------------------------------------
    // Follower emotes (issue 80)

    private static Object chatSource;
    private static Field chatFlow;
    private static Constructor<?> chatCase;

    /** Twitch's holder of the chat input's state, with nothing in it but the state flow, and its merged callbacks. */
    private static void followSetup() throws Exception {
        Class<?> dates = Class.forName("tv.twitch.android.util.CoreDateUtil");
        Class<?> source = ProbeLocators.find("chat input state source", type -> {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                List<Class<?>> types = List.of(constructor.getParameterTypes());
                if (types.size() >= 14 && types.contains(dates) && types.get(types.size() - 1) == String.class) return true;
            }
            return false;
        });
        Class<?> state = ProbeLocators.typeClass("twitch.follower_emotes.state");
        chatSource = allocate(source);
        for (Field field : source.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !Modifier.isFinal(field.getType().getModifiers())) continue;
            Class<?> type = field.getType();
            boolean flow = false;
            for (Method method : type.getMethods()) flow |= method.getName().equals("getValue") && method.getParameterTypes().length == 0;
            if (flow) chatFlow = field;
        }
        check(chatFlow != null, "No state flow in " + source);
        chatFlow.setAccessible(true);
        Class<?> flowType = chatFlow.getType();
        for (Class<?> type : ProbeLocators.all(type -> true)) {
            Method[] methods;
            try { methods = type.getDeclaredMethods(); } catch (Throwable uninspectable) { continue; }
            for (Method method : methods) {
                if (!Modifier.isStatic(method.getModifiers()) || method.getReturnType() != flowType
                    || method.getParameterTypes().length != 1 || method.getParameterTypes()[0] != Object.class) continue;
                method.setAccessible(true);
                chatFlow.set(chatSource, method.invoke(null, state.getConstructor().newInstance()));
            }
        }
        check(chatFlow.get(chatSource) != null, "No factory of " + flowType);
        Class<?> callbacks = ProbeLocators.find("callbacks of the chat input state source", type ->
            type.getInterfaces().length == 1 && ProbeLocators.constructs(type, source, int.class)
                || ProbeLocators.constructs(type, int.class, source));
        for (Constructor<?> constructor : callbacks.getDeclaredConstructors()) {
            if (constructor.getParameterTypes().length == 2) chatCase = constructor;
        }
        chatCase.setAccessible(true);
    }

    private static Object chatState() throws Exception {
        Method value = chatFlow.getType().getMethod("getValue");
        value.setAccessible(true);
        return value.invoke(chatFlow.get(chatSource));
    }

    private static boolean chatFollows() throws Exception {
        return (boolean) chatState().getClass().getMethod("getUserIsFollowing").invoke(chatState());
    }

    /** Gives [event] to the one callback of Twitch's that takes it, as its answer or PubSub would. */
    private static void tellChat(Object event) throws Exception {
        List<Integer> took = new ArrayList<>();
        for (int which = 0; which < 32; which++) {
            Class<?>[] types = chatCase.getParameterTypes();
            Object callback = types[0] == int.class ? chatCase.newInstance(which, chatSource) : chatCase.newInstance(chatSource, which);
            Object before = chatState();
            try {
                callback.getClass().getMethod("invoke", Object.class).invoke(callback, event);
            } catch (InvocationTargetException other) {
                continue;
            }
            if (chatState() != before) took.add(which);
        }
        check(took.size() == 1, "Callbacks that took " + event.getClass() + ": " + took);
    }

    /** The chat input moves to [channel]: Twitch's copy of its state with only the channel changed. */
    private static void openChat(int channel) throws Exception {
        Object state = chatState();
        Class<?> info = Class.forName("tv.twitch.android.models.channel.ChannelInfo");
        Object opened = Proxy.newProxyInstance(info.getClassLoader(), new Class<?>[]{info}, (proxy, method, values) ->
            method.getName().equals("getTuid") ? tuid(channel) : method.getReturnType() == boolean.class ? (Object) false : null);
        Method copy = null;
        for (Method method : state.getClass().getDeclaredMethods()) if (method.getName().equals("copy")) copy = method;
        Object[] values = new Object[copy.getParameterTypes().length];
        for (int i = 0; i < values.length; i++) {
            values[i] = copy.getParameterTypes()[i] == info ? opened
                : state.getClass().getMethod("component" + (i + 1)).invoke(state);
        }
        Object moved = copy.invoke(state, values);
        Object flow = chatFlow.get(chatSource);
        boolean set = false;
        for (Method method : flow.getClass().getDeclaredMethods()) {
            if (method.getReturnType() != boolean.class || method.getParameterTypes().length != 2 || Modifier.isStatic(method.getModifiers())) continue;
            method.setAccessible(true);
            try { set |= (boolean) method.invoke(flow, state, moved) && chatState() == moved; } catch (InvocationTargetException other) { /* Not it. */ }
            if (set) break;
        }
        check(set, "The chat input's state wasn't changed");
    }

    /** Twitch's answer to "does the viewer follow", with the time they did. */
    private static Object followAnswer(boolean following, long since) throws Exception {
        Class<?> type = Class.forName("tv.twitch.android.models.FollowModelResponse");
        for (Constructor<?> constructor : type.getConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length != 6) continue;
            Object[] values = {following, false, ProbeLocators.allocate(Class.forName("tv.twitch.android.models.NotificationsSettingsState$Never")),
                types[3].getEnumConstants()[0], true, following ? new java.util.Date(since) : null};
            return constructor.newInstance(values);
        }
        throw new AssertionError("No constructor of " + type);
    }

    /** The PubSub message of a follow or an unfollow, from any of the viewer's devices. */
    private static Object followEvent(int channel, boolean following) throws Exception {
        for (Class<?> type : ProbeLocators.all(type -> ProbeLocators.constructs(type, String.class, boolean.class)
                && type.getDeclaredFields().length == 2)) {
            Constructor<?> constructor = type.getDeclaredConstructor(String.class, boolean.class);
            constructor.setAccessible(true);
            Object made;
            try { made = constructor.newInstance(String.valueOf(channel), following); } catch (InvocationTargetException other) { continue; }
            if (String.valueOf(made).startsWith("ChannelFollowPubSubEvent(")) return made;
        }
        throw new AssertionError("No follow event class");
    }

    private static Object followerEmote(int channel, String id, String type) throws Exception {
        for (Constructor<?> constructor : ProbeLocators.typeClass("twitch.match.client_emote").getDeclaredConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length == 6) return constructor.newInstance(id, "code" + id, tuid(channel), enumValue(types[3], "STATIC"),
                Collections.emptyList(), enumValue(types[5], type));
        }
        throw new AssertionError("No emote constructor");
    }

    private static Object ownerSet(int channel, String id, Object... emotes) throws Exception {
        return method(Class.forName(EMOTES), "ownerSet", int.class, String.class, String.class, String.class, String.class, List.class)
            .invoke(null, channel, "streamer", "Streamer", null, id, List.of(emotes));
    }

    private static Object optional(Object held) throws Exception {
        return Class.forName("tv.twitch.android.util.Optional").getConstructor(Object.class).newInstance(held);
    }

    private static Object followerSet(int channel) throws Exception {
        return ownerSet(channel, "300", followerEmote(channel, "f1", "FOLLOWER"), followerEmote(channel, "f2", "FOLLOWER"));
    }

    private static Object subscriberSet(int channel) throws Exception {
        return ownerSet(channel, "400", followerEmote(channel, "s1", "SUBSCRIPTIONS"));
    }

    /** What the picker shows on [channel] when the viewer has no set of their own. */
    private static Map<String, Boolean> channelSection(int channel) throws Exception {
        return channelSection(channel, List.of(), followerSet(channel), subscriberSet(channel));
    }

    /** The channel's section from Twitch's presenter: emote ID to whether a tap inserts it. */
    private static Map<String, Boolean> channelSection(int channel, List<Object> owned, Object follower, Object subscriber) throws Exception {
        Object pair = sets.invoke(setsCase.newInstance(pickerCase, presenter, tuid(channel), surface),
            new ArrayList<>(owned), optional(follower), optional(List.of(subscriber)));
        Map<String, Boolean> out = new java.util.TreeMap<>();
        for (Object item : (List<?>) fieldOf(half(pair, 0), List.class)) {
            check(out.put(strings(item).get(0), item.toString().contains("clickedEmote=Unlocked(")) == null, "An emote is listed twice");
        }
        return out;
    }

    private static void followerEmotes() throws Exception {
        if (!ProbeLocators.has("twitch.follower_emotes.state")) {
            System.out.println("SKIPPED follower emotes: built without Use native player");
            return;
        }
        if (pickerCase < 0) pickerSetup();
        settings.put("emotes_picker", false);
        settings.put("emotes_favorites", false);
        settings.put("native_player", true);
        followSetup();
        Object follower = followerSet(CHANNEL);
        Object subscriber = subscriberSet(CHANNEL);
        Map<String, Boolean> locked = Map.of("f1", false, "f2", false, "s1", false);
        Map<String, Boolean> unlocked = Map.of("f1", true, "f2", true, "s1", false);
        List<Object> none = List.of();
        check(channelSection(CHANNEL).equals(locked), "Before the chat knows: Twitch's locks");

        openChat(CHANNEL);
        check(channelSection(CHANNEL).equals(locked), "Before Twitch answered: Twitch's locks");
        tellChat(followAnswer(false, 0));
        check(channelSection(CHANNEL).equals(locked), "Someone who doesn't follow keeps the locks");
        long since = 1_600_000_000_000L;
        tellChat(followAnswer(true, since));
        check(chatFollows(), "Twitch's own state follows");
        Map<String, Boolean> shown = channelSection(CHANNEL);
        check(shown.equals(unlocked), "A follower gets the follower emotes, not the subscriber ones: " + shown);
        check(channelSection(CHANNEL, List.of(follower), follower, subscriber).equals(unlocked), "Listed by Twitch too: once");

        // Another channel, and a set in the follower place that isn't one.
        check(channelSection(CHANNEL + 1).equals(locked), "Another channel's picker stays locked");
        check(channelSection(CHANNEL, none, subscriber, follower).equals(locked), "Subscriber emotes never unlock");
        Object mixed = ownerSet(CHANNEL, "500",
            followerEmote(CHANNEL, "m1", "FOLLOWER"), followerEmote(CHANNEL, "m2", "SUBSCRIPTIONS"));
        check(channelSection(CHANNEL, none, mixed, subscriber).equals(Map.of("m1", false, "m2", false, "s1", false)), "Nor a set that has any");

        // Off, or paused, is Twitch's own picker.
        settings.put("native_player", false);
        check(channelSection(CHANNEL).equals(locked), "Off: Twitch's locks");
        settings.put("native_player", true);

        // The Unfollow and Follow buttons, here or on another device.
        tellChat(followEvent(CHANNEL, false));
        check(channelSection(CHANNEL).equals(locked), "Unfollowed: locked again");
        tellChat(followEvent(CHANNEL, true));
        check(channelSection(CHANNEL).equals(unlocked), "Followed: unlocked at once");

        // The next channel's chat starts with the last one's answer, which must not count for it.
        openChat(CHANNEL + 1);
        check(chatFollows(), "Twitch carries the answer over until the next one");
        check(channelSection(CHANNEL + 1).equals(locked), "Carried over: locked");
        check(channelSection(CHANNEL).equals(unlocked), "The channel it was for keeps it");
        tellChat(followAnswer(false, 0));
        check(channelSection(CHANNEL + 1).equals(locked), "Not followed: locked");
        openChat(CHANNEL + 2);
        tellChat(followAnswer(true, since + 5000));
        check(channelSection(CHANNEL + 2).equals(unlocked), "Followed: unlocked");
        settings.put("native_player", false);
    }

    private interface Section {
        void run() throws Exception;
    }

    private static void section(String name, Section section) {
        try {
            section.run();
            System.out.println("ok   " + name);
        } catch (Throwable failure) {
            Throwable cause = failure instanceof InvocationTargetException ? failure.getCause() : failure;
            System.out.println("FAIL " + name + ": " + cause);
            if (cause != null) cause.printStackTrace(System.out);
            failures++;
        }
        System.out.flush();
    }

    public static void main(String[] args) throws Exception {
        ProbeLocators.load(args[0]);
        install();
        android.os.Looper.prepare();
        settings.put("emotes_7tv", true);
        settings.put("emotes_bttv", true);
        settings.put("emotes_ffz", false);
        String channel = String.valueOf(CHANNEL);
        // 7TV: the channel's set, then global. "peepoTwitch" is also Twitch's own code in the autocomplete.
        cache("7:" + channel, "chanEmote", "lurk7s_chan1", "peepoClap", "lurk7s_peepo", "peepoTwitch", "lurk7s_dup");
        cache("7:global", "WidepeepoHappy", "lurk7s_glob1");
        cache("b:" + channel, "pepeLaugh", "lurkbs_laugh");
        cache("b:global");
        // The channel whose chat connected, as the chat connect hook reports it.
        Class.forName(EMOTES).getMethod("onChatChannel", Object.class).invoke(null, tuid(CHANNEL));
        section("emote picker: a section per service from Twitch's presenter", EmotePickerArtProbe::picker);
        section("autocomplete: Twitch's emote source lists the services' emotes", EmotePickerArtProbe::autocomplete);
        section("autocomplete without ':': trigger, Twitch's tokenizer, prefix matches", EmotePickerArtProbe::bareAutocomplete);
        section("favorite emotes: long press, the Favorites section first, stored list", EmotePickerArtProbe::favorites);
        section("favorite emotes: above Frequently used and the channel's, and the tabs", EmotePickerArtProbe::favoritesFirst);
        section("follower emotes: unlocked for a confirmed follower only", EmotePickerArtProbe::followerEmotes);
        if (failures > 0) {
            System.out.println("FAILED: " + failures + " section(s)");
            System.exit(1);
        }
        System.out.println("PASS: emote picker and autocomplete with the switch on and off");
    }
}
