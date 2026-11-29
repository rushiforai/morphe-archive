import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Parcelable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Integration test for Hide chat highlights, Hide player buttons, Hide Home sections, Hide mature content warning
 * and the native Hide Clips Home tabs: Twitch's real classes from the patched APK, with the production extension,
 * on ART. A switch that is on returns before the original code; a switch that is off reaches the original code,
 * which then fails on the deliberately empty (allocated, never constructed) objects. Obfuscated names come from the
 * APK's locators; what no patch matches is found by structure: enums by a constant, the signed-out Home tab source
 * by the tabs it gives, the Following sections as the subtypes of the located one, merged lambdas by the case that
 * takes the located model. Fields are found by type or through the UI flag locators.
 */
public final class HighlightsArtProbe {
    private static final Map<String, Boolean> switches = new HashMap<>();
    private static Object unsafe;

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void settings() throws Exception {
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (proxy, method, values) -> {
                if (method.getName().equals("getBoolean")) return switches.getOrDefault((String) values[0], (Boolean) values[1]);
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

    private static Object allocate(Class<?> type) throws Exception {
        if (unsafe == null) {
            Field field = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
            field.setAccessible(true);
            unsafe = field.get(null);
        }
        return unsafe.getClass().getMethod("allocateInstance", Class.class).invoke(unsafe, type);
    }

    private static Object allocate(String key) throws Exception {
        return allocate(ProbeLocators.typeClass(key));
    }

    private static void set(Object target, Class<?> owner, String name, Object value) throws Exception {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    /** The one instance field of {@code owner} whose type is {@code type}, set to {@code value}: no R8 field name. */
    private static void setTyped(Object target, Class<?> owner, Class<?> type, Object value) throws Exception {
        Field found = null;
        for (Field field : owner.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) || field.getType() != type) continue;
            if (found != null) throw new AssertionError("Several " + type.getName() + " fields in " + owner.getName());
            found = field;
        }
        if (found == null) throw new AssertionError("No " + type.getName() + " field in " + owner.getName());
        found.setAccessible(true);
        found.set(target, value);
    }

    /** Runs a real method: true if it returned, false if it failed inside the original code. */
    private static boolean returns(Method method, Object target, Object... arguments) throws Exception {
        try {
            method.invoke(target, arguments);
            return true;
        } catch (InvocationTargetException failure) {
            if (failure.getCause() instanceof NullPointerException) return false;
            throw failure;
        }
    }

    /** The method the method locator [key] names, whatever it takes. */
    private static Method method(String key) throws Exception {
        String name = ProbeLocators.method(key);
        for (Method method : ProbeLocators.typeClass(key).getDeclaredMethods()) {
            if (method.getName().equals(name) && !method.isSynthetic()) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new AssertionError("No method for " + key);
    }

    private static Object staticOfOwnType(Class<?> type) throws Exception {
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == type) {
                field.setAccessible(true);
                return field.get(null);
            }
        }
        return null;
    }

    /** The located state, built with every boolean [flag], empty lists and a constant of each of Twitch's own types. */
    private static Object construct(String key, boolean flag) throws Exception {
        Constructor<?> constructor = ProbeLocators.typeClass(key).getDeclaredConstructors()[0];
        Class<?>[] types = constructor.getParameterTypes();
        Object[] arguments = new Object[types.length];
        for (int index = 0; index < types.length; index++) {
            if (types[index] == boolean.class) arguments[index] = flag;
            else if (types[index] == List.class) arguments[index] = Collections.emptyList();
            else if (!types[index].getName().contains(".") && !types[index].isInterface() && !types[index].isPrimitive()) {
                arguments[index] = staticOfOwnType(types[index]);
            }
        }
        constructor.setAccessible(true);
        return constructor.newInstance(arguments);
    }

    /** The boolean a UI flag locator names, in [state]. */
    private static boolean flag(Object state, String key) throws Exception {
        check(ProbeLocators.typeClass(key) == state.getClass(), key + " is no flag of " + state.getClass().getName());
        return ProbeLocators.fieldOf(key).getBoolean(state);
    }

    /** Every boolean of [state] but the located flags [keys] is [value]: what the patches leave alone. */
    private static void untouched(Object state, boolean value, String... keys) throws Exception {
        List<String> filtered = new ArrayList<>();
        for (String key : keys) filtered.add(ProbeLocators.field(key));
        int others = 0;
        for (Field field : state.getClass().getDeclaredFields()) {
            if (field.getType() != boolean.class || Modifier.isStatic(field.getModifiers()) || filtered.contains(field.getName())) continue;
            field.setAccessible(true);
            check(field.getBoolean(state) == value, state.getClass().getName() + "." + field.getName() + " changed");
            others++;
        }
        check(others > 0, state.getClass().getName() + " has no other flag");
    }

    /** The one field of [owner] whose type is an enum with the constant [constant]: that enum. */
    private static Class<?> enumWith(Class<?> owner, String constant) {
        Class<?> found = null;
        for (Field field : owner.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !field.getType().isEnum() || !ProbeLocators.enumNames(field.getType()).contains(constant)) continue;
            check(found == null || found == field.getType(), "Several enums with " + constant + " in " + owner.getName());
            found = field.getType();
        }
        check(found != null, "No enum with " + constant + " in " + owner.getName());
        return found;
    }

    private static void highlights() throws Exception {
        // Community highlight dispatch: Add events by type id.
        Method dispatch = method("twitch.hide_chat_highlights.dispatch");
        check(dispatch.getDeclaringClass() == ProbeLocators.typeClass("twitch.match.highlight_presenter"), "The dispatch left the highlight presenter");
        Object presenter = allocate("twitch.match.highlight_presenter");
        // A highlight's type is a subclass of one base that holds its id; only the id decides. Twitch's own Hype
        // Train type, and two of that class with the ids of a gift (hidden) and a raid (kept).
        Field id = ProbeLocators.fieldOf("twitch.hide_chat_highlights.highlight_id");
        Class<?> hypeTrainType = ProbeLocators.typeClass("twitch.match.hype_train_highlight_type");
        Constructor<?> level = hypeTrainType.getDeclaredConstructors()[0];
        Object[] levelArguments = new Object[level.getParameterCount()];
        for (int index = 0; index < levelArguments.length; index++) {
            Class<?> type = level.getParameterTypes()[index];
            if (type == int.class) levelArguments[index] = 3; else if (type == boolean.class) levelArguments[index] = false;
        }
        level.setAccessible(true);
        Object hypeTrain = level.newInstance(levelArguments);
        check(String.valueOf(id.get(hypeTrain)).startsWith("hype_train"), "Twitch's Hype Train highlight has the id " + id.get(hypeTrain));
        Object raid = allocate(hypeTrainType);
        id.set(raid, "raid");
        Object gift = allocate(hypeTrainType);
        id.set(gift, "gift_sub");
        Class<?> modelType = Class.forName(ProbeLocators.fieldType("twitch.hide_chat_highlights.highlight_model"));
        check(ProbeLocators.typeClass("twitch.hide_chat_highlights.highlight_type") == modelType, "The highlight's type moved out of its model");
        for (boolean enabled : new boolean[]{true, false}) {
            switches.put("hide_hype_train", enabled);
            switches.put("hide_sub_notices", enabled);
            for (Object type : new Object[]{hypeTrain, gift, raid}) {
                Object model = allocate(modelType);
                ProbeLocators.fieldOf("twitch.hide_chat_highlights.highlight_type").set(model, type);
                Object add = ProbeLocators.typeClass("twitch.match.add_highlight").getConstructors()[0].newInstance(model);
                boolean hidden = enabled && type != raid;
                check(returns(dispatch, presenter, add) == hidden, "Highlight " + id.get(type) + " enabled=" + enabled);
            }
        }

        // Chat notice lines: subscription kinds, gift notices, watch streaks; charity always stays.
        Method notice = method("twitch.match.chat_notice_line");
        Object mapper = allocate("twitch.match.chat_notice_line");
        Class<?> kinds = enumWith(ProbeLocators.typeClass("twitch.match.subscription_notice"), "Charity");
        for (boolean enabled : new boolean[]{true, false}) {
            switches.put("hide_sub_notices", enabled);
            switches.put("hide_watch_streaks", enabled);
            for (String kind : new String[]{"Sub", "Resub", "SubGift", "SubMassGift", "ExtendSub", "Charity"}) {
                Object subscription = allocate("twitch.match.subscription_notice");
                setTyped(subscription, subscription.getClass(), kinds, kinds.getField(kind).get(null));
                Object event = allocate("twitch.match.subscription_notice_event");
                setTyped(event, event.getClass(), subscription.getClass(), subscription);
                boolean hidden = enabled && !kind.equals("Charity");
                if (hidden) check(notice.invoke(mapper, event, null) == null, "Hidden " + kind + " notice produced a line");
                else check(!returns(notice, mapper, event, null), kind + " notice skipped the original mapper");
            }
            for (String key : new String[]{"twitch.match.gift_sub_match_notice_event", "twitch.match.reward_gift_notice_event",
                    "twitch.match.viewer_milestone_notice_event"}) {
                if (enabled) check(notice.invoke(mapper, allocate(key), null) == null, "Hidden " + key + " produced a line");
                else check(!returns(notice, mapper, allocate(key), null), key + " skipped the original mapper");
            }
        }

        // Private pop-ups: watch streak and Hype Train rewards; others stay. R8 merged the dispatch with other
        // lambdas into (captured presenter, case): the case is the one that returns for a hidden pop-up while the
        // switches are on and goes on into the empty presenter while they are off.
        Method invoke = method("twitch.hide_chat_highlights.callout_dispatch");
        Class<?> modelClass = ProbeLocators.typeClass("twitch.match.private_callout_model");
        Class<?> calloutTypes = enumWith(modelClass, "WATCH_STREAK_REACHED");
        Constructor<?> lambda = null;
        for (Constructor<?> candidate : invoke.getDeclaringClass().getDeclaredConstructors()) {
            Class<?>[] types = candidate.getParameterTypes();
            if (types.length == 2 && types[1] == int.class && !types[0].isPrimitive()) lambda = candidate;
        }
        check(lambda != null, "The callout dispatch has no (captured, case) constructor");
        lambda.setAccessible(true);
        Object streak = allocate(modelClass);
        setTyped(streak, modelClass, calloutTypes, calloutTypes.getField("WATCH_STREAK_REACHED").get(null));
        // The captured object is the callout presenter, left empty.
        Class<?> capturedType = lambda.getParameterTypes()[0];
        check(capturedType != Object.class && !capturedType.isInterface() && !Modifier.isAbstract(capturedType.getModifiers()),
            "The callout dispatch captures " + capturedType.getName() + ", which the probe can't leave empty");
        Object callout = null;
        for (int which = 0; which < 96 && callout == null; which++) {
            Object candidate = lambda.newInstance(allocate(capturedType), which);
            try {
                switches.put("hide_watch_streaks", true);
                invoke.invoke(candidate, streak);
                switches.put("hide_watch_streaks", false);
                invoke.invoke(candidate, streak);
            } catch (InvocationTargetException failure) {
                // Hidden and returned, then shown and failed in the empty presenter: the case.
                if (!switches.get("hide_watch_streaks") && failure.getCause() instanceof NullPointerException) callout = candidate;
            }
        }
        check(callout != null, "No case of the callout dispatch takes a private callout");
        for (boolean enabled : new boolean[]{true, false}) {
            switches.put("hide_watch_streaks", enabled);
            switches.put("hide_hype_train", enabled);
            for (String type : new String[]{"WATCH_STREAK_REACHED", "HYPE_TRAIN_REWARD", "MOD_VIEW_AVAILABLE"}) {
                Object model = allocate(modelClass);
                setTyped(model, modelClass, calloutTypes, calloutTypes.getField(type).get(null));
                boolean hidden = enabled && !type.equals("MOD_VIEW_AVAILABLE");
                check(returns(invoke, callout, model) == hidden, "Callout " + type + " enabled=" + enabled);
            }
        }

        // Real state constructors: the flags the patches filter, through their locators, and the rest as given.
        String ui = "twitch.ui_flag.";
        for (boolean enabled : new boolean[]{true, false}) {
            switches.put("hide_leaderboards", enabled);
            switches.put("hide_pinned_cheers", enabled);
            switches.put("hide_celebrations", enabled);
            switches.put("hide_tipping", enabled);
            Object leaderboard = construct("twitch.match.leaderboard_settings", true);
            for (String flag : new String[]{"is_cheer_enabled", "is_gift_sub_enabled", "is_clip_enabled"}) {
                check(flag(leaderboard, ui + "leaderboard_settings." + flag) == !enabled, "Leaderboard " + flag + " enabled=" + enabled);
            }
            check(flag(construct("twitch.match.paid_pinned_chat_loaded", true), ui + "paid_pinned_chat_loaded.is_visible") == !enabled,
                "Pinned cheers enabled=" + enabled);
            String enable = ui + "celebration_enable_event.should_enable", update = ui + "celebration_enable_event.should_update_state";
            Object celebration = construct("twitch.match.celebration_enable_event", true);
            check(flag(celebration, enable) == !enabled && flag(celebration, update), "Celebrations enabled=" + enabled);
            Object unchanged = construct("twitch.match.celebration_enable_event", false);
            check(!flag(unchanged, enable) && flag(unchanged, update) == enabled, "Celebration update enabled=" + enabled);
            Object input = construct("twitch.match.message_input_config", true);
            check(flag(input, ui + "message_input_config.is_bits_picker_visible") == !enabled, "Chat input Bits picker enabled=" + enabled);
            untouched(input, true, ui + "message_input_config.is_bits_picker_visible");
        }
        for (boolean enabled : new boolean[]{true, false}) {
            switches.put("hide_clip_button", enabled);
            switches.put("hide_share_button", enabled);
            Object clip = construct("twitch.match.clip_button_state", true);
            check(flag(clip, ui + "clip_button_state.is_clip_button_visible") == !enabled, "Clip button state enabled=" + enabled);
            untouched(clip, true, ui + "clip_button_state.is_clip_button_visible");
            Object overlay = construct("twitch.match.player_overlay_options", true);
            String clipOption = ui + "player_overlay_options.is_clip_option_visible", share = ui + "player_overlay_options.is_share_option_visible";
            check(flag(overlay, clipOption) == !enabled && flag(overlay, share) == !enabled, "Player overlay options enabled=" + enabled);
            untouched(overlay, true, clipOption, share);
        }

        // Mature content: every label counts as acknowledged only while the switch is on.
        Method acknowledged = ProbeLocators.typeClass("twitch.match.mature_label_acknowledged")
            .getMethod(ProbeLocators.method("twitch.match.mature_label_acknowledged"), String.class);
        Object labels = allocate("twitch.match.mature_label_acknowledged");
        switches.put("hide_mature_warning", true);
        check((Boolean) acknowledged.invoke(labels, "MatureGame"), "Mature label not acknowledged");
        switches.put("hide_mature_warning", false);
        check(!returns(acknowledged, labels, "MatureGame"), "Mature check skipped the original code");
    }

    public static final class Fragment {
        private final Bundle arguments;
        Fragment(Bundle arguments) { this.arguments = arguments; }
        public Bundle getArguments() { return arguments; }
    }

    private static void home() throws Exception {
        Class<?> pageType = Class.forName("tv.twitch.android.models.feed.DiscoveryFeedPage$FeedLocationPage");
        Class<?> location = Class.forName("tv.twitch.android.models.feed.FeedLocation");
        Constructor<?> page = pageType.getConstructor(location);
        Object live = page.newInstance(Class.forName("tv.twitch.android.models.feed.FeedLocation$Live").getField("INSTANCE").get(null));
        Object clips = page.newInstance(Class.forName("tv.twitch.android.models.feed.FeedLocation$Clips").getField("INSTANCE").get(null));
        // The Home tab sources are Kotlin objects of the located type; the signed-out one gives Live and Clips.
        Class<?> sourceType = ProbeLocators.typeClass("twitch.hide_clips.home_tabs");
        Method tabs = sourceType.getMethod(ProbeLocators.method("twitch.hide_clips.home_tabs"), boolean.class);
        List<Object> sources = ProbeLocators.singletons(sourceType);
        Object own = ProbeLocators.singleton(sourceType);
        if (own != null) sources.add(own);
        List<?> stock = null;
        for (Object source : sources) {
            List<?> given;
            try { given = (List<?>) tabs.invoke(source, false); } catch (InvocationTargetException other) { continue; }
            if (!Arrays.asList(live, clips).equals(given)) continue;
            check(stock == null, "Two Home tab sources give Live and Clips");
            stock = given;
        }
        check(stock != null, "No Home tab source of " + sources.size() + " gives the signed-out tabs, Live and Clips");
        Method filter = Class.forName("io.github.jordanwoodson.extension.shared.twitch.TwitchInterface")
            .getMethod("homeTabs", List.class, Object.class);
        Bundle onLive = new Bundle();
        onLive.putParcelable("DiscoveryFeedPage", (Parcelable) live);
        Bundle onClips = new Bundle();
        onClips.putParcelable("DiscoveryFeedPage", (Parcelable) clips);
        for (boolean enabled : new boolean[]{true, false}) {
            switches.put("hide_clips", enabled);
            List<?> expected = enabled ? Collections.singletonList(live) : stock;
            check(filter.invoke(null, stock, live).equals(expected), "Home tabs for Live enabled=" + enabled);
            check(filter.invoke(null, stock, new Fragment(onLive)).equals(expected), "Pager tabs for Live enabled=" + enabled);
            check(filter.invoke(null, stock, Collections.singletonList(live)).equals(expected), "Rebuilt tabs enabled=" + enabled);
            check(filter.invoke(null, stock, clips) == stock, "Clip link lost its Clips tab");
            check(filter.invoke(null, stock, new Fragment(onClips)) == stock, "Clip link pager lost its Clips tab");
            check(filter.invoke(null, stock, stock) == stock, "Rebuild dropped an open Clips tab");
            if (!enabled) check(filter.invoke(null, stock, live) == stock, "Disabled filter must keep the list");
        }

        Method sections = Class.forName("io.github.jordanwoodson.extension.shared.twitch.TwitchHighlights")
            .getMethod("followingSections", List.class);
        // Every kind of Following section: the located Resume Watching and its sibling classes, one empty instance each.
        Class<?> resume = ProbeLocators.typeClass("twitch.match.resume_watching_section");
        List<Object> all = new ArrayList<>();
        List<Object> kept = new ArrayList<>();
        List<String> hiddenKinds = new ArrayList<>();
        for (Class<?> type : ProbeLocators.all(type -> resume.getSuperclass().isAssignableFrom(type) && !Modifier.isAbstract(type.getModifiers()))) {
            Object section = allocate(type);
            String text = String.valueOf(section);
            String kind = text.contains("(") ? text.substring(0, text.indexOf('(')) : text;
            all.add(section);
            if (Arrays.asList("ResumeWatching", "OfflineChannels", "RecommendedLiveChannels").contains(kind)) hiddenKinds.add(kind);
            else kept.add(section);
        }
        check(resume.getSuperclass() != Object.class && String.valueOf(allocate(resume)).startsWith("ResumeWatching("), "Not the Resume Watching section");
        check(hiddenKinds.size() == 3 && new java.util.HashSet<>(hiddenKinds).size() == 3 && !kept.isEmpty(),
            "Twitch's Following sections are no longer the three hidden kinds and others: hidden " + hiddenKinds + " of " + all.size());
        for (boolean enabled : new boolean[]{true, false}) {
            switches.put("hide_home_continue_watching", enabled);
            switches.put("hide_home_offline_channels", enabled);
            switches.put("hide_home_recommended", enabled);
            List<?> shown = (List<?>) sections.invoke(null, all);
            check(enabled ? shown.equals(kept) : shown == all, "Following sections enabled=" + enabled);
        }
        switches.put("hide_home_continue_watching", true);
        switches.put("hide_home_offline_channels", false);
        switches.put("hide_home_recommended", false);
        check(((List<?>) sections.invoke(null, all)).size() == all.size() - 1, "Continue watching alone");
    }

    public static void main(String[] args) throws Exception {
        ProbeLocators.load(args[0]);
        settings();
        highlights();
        home();
        System.out.println("PASS: real ART highlight dispatch, chat notices, callouts, state constructors, mature check, Home tabs and Following sections, on and off");
    }
}
