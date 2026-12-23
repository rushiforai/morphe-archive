import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.os.Bundle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Integration test on ART: Twitch's real enum, state constructors and button builders with the production helper.
 * The classes the patches matched come from the patched APK's locators. The ones no patch names are found by what
 * they are: a NoDiscount object by its type and text, Twitch's merged button builders by the case that builds
 * buttons from the located state, the profile tab enum by its constants.
 * CLASSPATH=probe.jar:app.apk app_process / InterfaceArtProbe patched|stock <patched.apk>
 * With "stock", app.apk is the unpatched app (the negative control) and the patched APK only gives the names.
 */
public final class InterfaceArtProbe {
    private static final Map<String, Boolean> switches = new HashMap<>();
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
    private static List<String> names(List<?> values) {
        List<String> names = new ArrayList<>();
        for (Object value : values) names.add(((Enum<?>) value).name());
        return names;
    }
    /** A state with every boolean [stockFlag], the first constant of every enum and a stateless object for other types. */
    private static Object state(Class<?> type, boolean stockFlag) throws Exception {
        Constructor<?> constructor = type.getConstructors()[0];
        Class<?>[] types = constructor.getParameterTypes();
        Object[] arguments = new Object[types.length];
        for (int index = 0; index < types.length; index++) {
            if (types[index] == boolean.class) arguments[index] = stockFlag;
            else if (types[index].isEnum()) arguments[index] = types[index].getEnumConstants()[0];
            else if (!types[index].isPrimitive() && !types[index].getName().contains(".")) {
                // A sealed type of Twitch's: the constructor may check it for null, so give it its first object.
                List<Object> objects = ProbeLocators.singletons(types[index]);
                if (!objects.isEmpty()) arguments[index] = objects.get(0);
            }
        }
        return constructor.newInstance(arguments);
    }
    /**
     * The state's boolean fields: the ones the located UI flags name must be [expected], every other [initial].
     */
    private static void flags(Object state, boolean expected, boolean initial, String... keys) throws Exception {
        List<String> filtered = new ArrayList<>();
        for (String key : keys) {
            check(ProbeLocators.typeClass(key) == state.getClass(), key + " is a flag of another class than " + state.getClass().getName());
            filtered.add(ProbeLocators.field(key));
        }
        int others = 0;
        for (Field field : state.getClass().getDeclaredFields()) {
            if (field.getType() != boolean.class || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            boolean hidden = filtered.contains(field.getName());
            check(field.getBoolean(state) == (hidden ? expected : initial),
                (hidden ? "Filtered flag " : "Unfiltered flag ") + state.getClass().getName() + "." + field.getName() + " is " + field.getBoolean(state));
            if (!hidden) others++;
        }
        check(others > 0, state.getClass().getName() + " has no flag the patch leaves alone");
    }
    /** The stateless object of [type] that prints as "NoDiscount": no promotion on a subscription. */
    private static Object noDiscount(Class<?> type) {
        Object found = null;
        for (Object candidate : ProbeLocators.singletons(type)) {
            if (!candidate.toString().equals("NoDiscount")) continue;
            check(found == null, "Two NoDiscount objects of " + type.getName());
            found = candidate;
        }
        check(found != null, "No NoDiscount object of " + type.getName());
        return found;
    }
    /** The chat header's follow state for a channel that is followed or not. */
    private static Object follow(Class<?> type, boolean following) throws Exception {
        Object never = Class.forName("tv.twitch.android.models.NotificationsSettingsState$Never").getField("INSTANCE").get(null);
        Object tuid = Class.forName("tv.twitch.android.models.Tuid").getConstructor(String.class).newInstance("12826");
        Object follow = null;
        for (Constructor<?> candidate : type.getConstructors()) {
            if (candidate.getParameterCount() == 5 && candidate.getParameterTypes()[0] == boolean.class)
                follow = candidate.newInstance(true, following, false, never, tuid);
        }
        check(follow != null, "No follow state constructor in " + type.getName());
        return follow;
    }
    private static Class<?> headerStateType() {
        return ProbeLocators.typeClass("twitch.match.chat_header_buttons_state");
    }
    private static Object headerMapper;
    /**
     * Twitch's mapper from the chat header's buttons state to its buttons: R8 merged it with other lambdas into a
     * Function1 made from a case number. It is the one class with a case that turns [sample] into the header's
     * Visible or Hidden state; every other lambda rejects the state by its cast, or returns something else.
     */
    private static Object headerMapper(Object sample) throws Exception {
        if (headerMapper != null) return headerMapper;
        Class<?> function = Class.forName("kotlin.jvm.functions.Function1");
        Method invoke = function.getMethod("invoke", Object.class);
        List<Object> found = new ArrayList<>();
        for (Class<?> type : ProbeLocators.all(type -> function.isAssignableFrom(type) && ProbeLocators.constructs(type, int.class))) {
            Constructor<?> create = type.getDeclaredConstructor(int.class);
            create.setAccessible(true);
            for (int which = 0; which < 96; which++) {
                Object candidate;
                try {
                    candidate = create.newInstance(which);
                    String mapped = String.valueOf(invoke.invoke(candidate, sample));
                    if (!mapped.equals("Hidden") && !(mapped.startsWith("Visible(buttons=[") && mapped.contains("isViewerFollowing="))) continue;
                } catch (Throwable otherLambda) {
                    continue;
                }
                // Case numbers past a class's last one fall into its default case: one hit per class is enough.
                found.add(candidate);
                break;
            }
        }
        check(found.size() == 1, "Expected one chat header buttons mapper, found " + found.size());
        return headerMapper = found.get(0);
    }
    /**
     * The chat header's buttons (issue 45: "Get Bits" and "Gift A Sub" beside the extensions): the real buttons
     * state, built with the given inputs, and Twitch's own mapper from it to the buttons, as its toString
     * ("Visible(buttons=[GiftASubButton, BitsButton], isViewerFollowing=true)" or "Hidden").
     */
    private static String chatHeader(boolean following, String subscription, boolean bits, boolean upgrade) throws Exception {
        Class<?> stateType = headerStateType();
        Constructor<?> constructor = stateType.getConstructors()[0];
        Class<?>[] types = constructor.getParameterTypes();
        check(types.length == 5 && types[1].isEnum() && types[3] == boolean.class && types[4] == boolean.class,
            "Unexpected chat header buttons state constructor");
        @SuppressWarnings({"unchecked", "rawtypes"})
        Object state = Enum.valueOf((Class) types[1], subscription);
        Object eligibility = constructor.newInstance(follow(types[0], following), state, noDiscount(types[2]), bits, upgrade);
        check(eligibility.toString().startsWith("ButtonsEligibilityState(followState="), "Not the chat header buttons state");
        Object mapper = headerMapper(eligibility);
        return String.valueOf(mapper.getClass().getMethod("invoke", Object.class).invoke(mapper, eligibility));
    }
    private static void chatHeaders(boolean stock) throws Exception {
        String reporter = "Visible(buttons=[GiftASubButton, BitsButton], isViewerFollowing=true)";
        String newViewer = "Visible(buttons=[FollowButton, SubscribeButton, BitsIconButton], isViewerFollowing=false)";
        String upgrade = "Visible(buttons=[GiftASubButton, UpgradeSubButton, BitsIconButton], isViewerFollowing=true)";
        for (boolean tipping : new boolean[]{false, true}) {
            for (boolean upsells : new boolean[]{false, true}) {
                switches.put("hide_tipping", tipping);
                switches.put("hide_subscription_upsells", upsells);
                boolean bits = stock || !tipping, offers = stock || !upsells;
                // A follower who subscribes (the issue's screenshot): Gift A Sub and Get Bits.
                String expected = bits && offers ? reporter : bits ? "Visible(buttons=[BitsButton], isViewerFollowing=true)"
                    : offers ? "Visible(buttons=[GiftASubButton], isViewerFollowing=true)" : "Hidden";
                check(chatHeader(true, "GIFTING_ENABLED", true, false).equals(expected), "Subscriber's chat header: " + tipping + "/" + upsells);
                // Neither following nor subscribed: Follow always stays.
                expected = bits && offers ? newViewer : bits ? "Visible(buttons=[FollowButton, BitsButton], isViewerFollowing=false)"
                    : offers ? "Visible(buttons=[FollowButton, SubscribeButton], isViewerFollowing=false)"
                    : "Visible(buttons=[FollowButton], isViewerFollowing=false)";
                check(chatHeader(false, "NOT_SUBSCRIBED", true, false).equals(expected), "New viewer's chat header: " + tipping + "/" + upsells);
                // A subscriber who could upgrade their tier.
                expected = bits && offers ? upgrade : bits ? "Visible(buttons=[BitsButton], isViewerFollowing=true)"
                    : offers ? "Visible(buttons=[GiftASubButton, UpgradeSubButton], isViewerFollowing=true)" : "Hidden";
                check(chatHeader(true, "GIFTING_ENABLED", true, true).equals(expected), "Upgrade chat header: " + tipping + "/" + upsells);
                // Without Bits for sale (signed out, no Play billing) the switches change nothing Bits-wise.
                check(chatHeader(false, "DISABLED", false, false).equals("Visible(buttons=[FollowButton], isViewerFollowing=false)"), "Signed-out chat header");
            }
        }
        switches.remove("hide_subscription_upsells");
    }
    /**
     * The row under the stream title (issue 92: Gift a Sub and Subscribe beside Follow and notifications): Twitch's own
     * builder from the follow state, a discount, the subscription state and the Upgrade flag, as its buttons
     * ("[SubscribeButton, GiftASubButton, NoneNotificationsIconButton, UnfollowIconButton]").
     */
    private static String streamInfo(boolean following, String subscription, boolean upgrade) throws Exception {
        String key = "twitch.hide_subscription_upsells.stream_info_buttons";
        Class<?> builderType = ProbeLocators.typeClass(key);
        // The follow state and the subscription state are the chat header's; the discount is the row's own type, so
        // its NoDiscount is the one that isn't the chat header's.
        Class<?>[] header = headerStateType().getConstructors()[0].getParameterTypes();
        Object follow = follow(header[0], following);
        Object headerDiscount = noDiscount(header[2]);
        Object noDiscount = null;
        for (Class<?> type : ProbeLocators.all(type -> !header[2].isAssignableFrom(type) && ProbeLocators.declares(type, "toString")
                && type.getSuperclass() != Object.class && type.getSuperclass() != null)) {
            Object candidate = ProbeLocators.singleton(type);
            if (candidate == null || candidate == headerDiscount || !candidate.toString().equals("NoDiscount")) continue;
            check(noDiscount == null, "Several NoDiscount objects beside the chat header's");
            noDiscount = candidate;
        }
        check(noDiscount != null, "No NoDiscount object for the stream info row");
        Object pair = Class.forName("kotlin.Pair").getConstructor(Object.class, Object.class).newInstance(follow, noDiscount);
        @SuppressWarnings({"unchecked", "rawtypes"})
        Object state = Enum.valueOf((Class) header[1], subscription);
        Object empty = Class.forName("tv.twitch.android.util.Optional").getConstructor(Object.class).newInstance((Object) null);
        Method build = builderType.getMethod(ProbeLocators.method(key), Object.class, Object.class, Object.class, Object.class);
        // R8 merged the builder with other four-argument lambdas: (captured presenter, case). The row's case is the
        // one that builds a row from these arguments; it only stores its presenter, in the row's notification callback.
        Constructor<?> create = builderType.getConstructor(Object.class, int.class);
        String row = null;
        for (int which = 0; which < 96 && row == null; which++) {
            try {
                String built = String.valueOf(build.invoke(create.newInstance(null, which), pair, state, empty, upgrade));
                if (built.startsWith("Visible(buttons=[") && built.contains("], onNotificationSettingSelected=")) row = built;
            } catch (java.lang.reflect.InvocationTargetException otherCase) {
                // Another lambda of the merged class, which casts its arguments to its own types.
            }
        }
        check(row != null, "No case of " + builderType.getName() + " builds the stream info row");
        return row.substring("Visible(buttons=".length(), row.indexOf(", onNotificationSettingSelected="));
    }
    private static void streamInfoRows(boolean stock) throws Exception {
        String[] upsells = {"SubscribeButton", "GiftASubButton", "UpgradeSubButton"};
        for (boolean hide : new boolean[]{false, true}) {
            switches.put("hide_subscription_upsells", hide);
            boolean offers = stock || !hide;
            // The reporter's row: a follower, not subscribed.
            String reporter = streamInfo(true, "NOT_SUBSCRIBED", false);
            check(reporter.contains("UnfollowIconButton"), "Follower's row lost Unfollow: " + reporter);
            check(reporter.contains("SubscribeButton") == offers && reporter.contains("GiftASubButton") == offers, "Follower's row: " + hide + " " + reporter);
            // A new viewer keeps Follow.
            String viewer = streamInfo(false, "NOT_SUBSCRIBED", false);
            check(viewer.startsWith("[FollowButton"), "New viewer's row lost Follow: " + viewer);
            check(viewer.contains("SubscribeButton") == offers, "New viewer's row: " + hide + " " + viewer);
            // A subscriber who could upgrade: Twitch shows the subscription details button only without Upgrade.
            String subscriber = streamInfo(true, "GIFTING_ENABLED", true);
            check(subscriber.contains("UpgradeSubButton") == offers && subscriber.contains("GiftASubButton") == offers, "Subscriber's row: " + hide + " " + subscriber);
            check(subscriber.contains("SubscriptionDetailsIconButton") == !offers, "Subscriber's details button: " + hide + " " + subscriber);
            if (!offers) for (String upsell : upsells) {
                check(!reporter.contains(upsell) && !viewer.contains(upsell) && !subscriber.contains(upsell), "Upsell left: " + upsell);
            }
        }
        switches.remove("hide_subscription_upsells");
    }
    /** Twitch's Turbo offer ("Try Ad-Free"): the Visible state turboIngress gets, and the hidden one it hands back. */
    private static void turboOffer() throws Exception {
        Class<?> visibleType = ProbeLocators.typeClass("twitch.match.turbo_ingress_visible");
        Constructor<?> constructor = visibleType.getConstructors()[0];
        check(constructor.getParameterCount() == 1 && constructor.getParameterTypes()[0].isEnum(), "Unexpected Turbo offer constructor");
        Object visible = constructor.newInstance(constructor.getParameterTypes()[0].getEnumConstants()[0]);
        check(visible.toString().startsWith("Visible(ingressType="), "Not the Turbo offer: " + visible);
        Method swap = Class.forName("io.github.jordanwoodson.extension.shared.twitch.TwitchInterface").getMethod("turboIngress", Object.class);
        switches.put("hide_subscription_upsells", false);
        check(swap.invoke(null, visible) == visible, "Turbo offer changed with the switch off");
        switches.put("hide_subscription_upsells", true);
        Object hidden = swap.invoke(null, visible);
        check(hidden != null && !visibleType.isInstance(hidden) && visibleType.getSuperclass().isInstance(hidden), "Turbo offer not hidden: " + hidden);
        boolean singleton = false;
        for (Field field : hidden.getClass().getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) && field.getType() == hidden.getClass()) {
                field.setAccessible(true);
                singleton |= field.get(null) == hidden;
            }
        }
        check(singleton, "Hidden Turbo offer isn't Twitch's own instance");
        switches.remove("hide_subscription_upsells");
    }
    /**
     * The state of the row under the player that Twitch's presenter makes from a stream's guests and the channels
     * sharing its chat: a CollaborationPill with a label, or with Hide shared chat label nothing for a shared chat.
     */
    private static void sharedChatLabel(boolean stock) throws Exception {
        Class<?> tuid = Class.forName("tv.twitch.android.models.Tuid");
        Class<?> guest = Class.forName("tv.twitch.android.models.streams.StreamGuestStarGuestDetailsModel");
        Constructor<?> channel = null;
        for (Constructor<?> made : ProbeLocators.find("shared chat channel", type -> channelOf(type, tuid) != null).getDeclaredConstructors()) {
            if (made.getParameterCount() == 6) channel = made;
        }
        Class<?> streamModel = Class.forName("tv.twitch.android.models.streams.StreamModel");
        Class<?> presenterState = Class.forName("tv.twitch.android.core.mvp.presenter.PresenterState");
        Class<?> stateType = ProbeLocators.find("collaboration state", type -> presenterState.isAssignableFrom(type)
            && ProbeLocators.fieldsOfType(type, List.class).size() == 2 && ProbeLocators.fieldsOfType(type, streamModel).size() == 1
            && ProbeLocators.fieldsOfType(type, boolean.class).size() == 3 && ProbeLocators.fieldsOfType(type, String.class).size() == 1);
        List<Object> guests = new ArrayList<>(), channels = new ArrayList<>();
        guests.add(guest.getConstructor(String.class, String.class, String.class, String.class, Boolean.class, String.class, Boolean.class, Integer.class, Integer.class)
            .newInstance("3", "guest", "Guest", "https://example.com/3.png", false, null, false, 1, 1));
        channels.add(channel.newInstance("p", tuid.getConstructor(String.class).newInstance("3"), "guest", "Guest", channel.getParameterTypes()[4].getEnumConstants()[0], "https://example.com/3.png"));
        Class<?> pill = ProbeLocators.typeClass("twitch.match.collaboration_pill");
        // Guests and channels, and whether that is a shared chat; its label is the switch's.
        Object[][] cases = {{guests, new ArrayList<>(), false}, {new ArrayList<>(), channels, true}, {guests, channels, true}};
        List<String> labels = new ArrayList<>();
        for (boolean on : new boolean[]{false, true}) {
            switches.put("hide_shared_chat_label", on);
            for (Object[] one : cases) {
                Object state = ProbeLocators.allocate(stateType);
                List<Field> lists = ProbeLocators.fieldsOfType(stateType, List.class);
                lists.get(0).set(state, one[0]);
                lists.get(1).set(state, one[1]);
                Object row = collaborationRow(state);
                boolean hidden = on && !stock && (boolean) one[2];
                check((row.getClass() == pill) != hidden, "Shared chat label " + (on ? "on" : "off") + ": " + row);
                if (!on) labels.add(row.toString().replaceAll("^CollaborationPill\\(users=.*?\\], message=|, contentDescription=.*", ""));
            }
        }
        check(new java.util.HashSet<>(labels).size() == 3, "The three rows don't have three labels: " + labels);
        switches.remove("hide_shared_chat_label");
    }
    /** The constructor of the class for a channel in a shared chat (participant and channel ID, names, status, picture), or null. */
    private static Constructor<?> channelOf(Class<?> type, Class<?> tuid) {
        for (Constructor<?> made : type.getDeclaredConstructors()) {
            Class<?>[] types = made.getParameterTypes();
            if (types.length == 6 && types[0] == String.class && types[1] == tuid && types[2] == String.class && types[3] == String.class
                && types[4].isEnum() && types[5] == String.class) return made;
        }
        return null;
    }
    /** What Twitch's merged function for the row makes of [state], under the case that takes a view and this state. */
    private static Object collaborationRow(Object state) throws Exception {
        Object viewAndState = ProbeLocators.allocate(Class.forName("tv.twitch.android.core.mvp.presenter.ViewAndState"));
        ProbeLocators.fieldOfType(viewAndState.getClass(), Class.forName("tv.twitch.android.core.mvp.presenter.PresenterState")).set(viewAndState, state);
        Class<?> type = ProbeLocators.typeClass("twitch.match.shared_chat_label");
        Constructor<?> constructor = type.getConstructor(int.class);
        Method invoke = type.getMethod(ProbeLocators.method("twitch.match.shared_chat_label"), Object.class);
        for (int which = 0; which < 40; which++) {
            Object made;
            try { made = invoke.invoke(constructor.newInstance(which), viewAndState); }
            catch (java.lang.reflect.InvocationTargetException other) { continue; }
            if (made == null || !made.getClass().getName().equals("kotlin.Pair")) continue;
            // Its second value; R8 renamed the getters.
            Field[] halves = made.getClass().getDeclaredFields();
            Object update = null;
            for (Field half : halves) {
                if (Modifier.isStatic(half.getModifiers())) continue;
                half.setAccessible(true);
                update = half.get(made);
            }
            if (update == null) continue;
            for (Field field : update.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != ProbeLocators.typeClass("twitch.match.collaboration_pill").getSuperclass()) continue;
                field.setAccessible(true);
                return field.get(update);
            }
        }
        throw new AssertionError("No case makes the row");
    }
    public static void main(String[] args) throws Exception {
        boolean stock = args[0].equals("stock");
        ProbeLocators.load(args[1]);
        if (!stock) settings();
        chatHeaders(stock);
        streamInfoRows(stock);
        sharedChatLabel(stock);
        if (!stock) turboOffer();
        // The profile's tabs: the one enum with exactly these constants.
        List<String> original = Arrays.asList("HOME", "ABOUT", "CLIPS", "VIDEOS", "SCHEDULE", "CHAT");
        Class<?> tabType = ProbeLocators.find("profile tab enum", type -> type.isEnum() && new java.util.HashSet<>(ProbeLocators.enumNames(type)).equals(new java.util.HashSet<>(original)));
        Object entries = tabType.getMethod("getEntries").invoke(null);
        check(names((List<?>) entries).equals(original), "Unexpected stock profile tab list");
        if (!stock) {
            Method filter = Class.forName("io.github.jordanwoodson.extension.shared.twitch.TwitchInterface").getMethod("clipTabs", Object.class);
            Method contextualFilter = filter.getDeclaringClass().getMethod("clipTabs", Object.class, Bundle.class);
            Class<?> marker = Class.forName("kotlin.enums.EnumEntries");
            for (boolean enabled : new boolean[]{false, true, false}) {
                switches.put("hide_clips", enabled);
                Object output = filter.invoke(null, entries);
                check(marker.isInstance(output), "Result lost Twitch's EnumEntries runtime ABI");
                check(names((List<?>) output).equals(enabled ? Arrays.asList("HOME", "ABOUT", "VIDEOS", "SCHEDULE", "CHAT") : original), "Incorrect filtered tab order");
                check(names((List<?>) entries).equals(original), "Global enum entries changed");
                if (!enabled) check(output == entries, "Disabled filter must preserve identity");
                else {
                    List<?> tabs = (List<?>) output;
                    check(tabs.indexOf(tabType.getField("VIDEOS").get(null)) == 2, "Pager index does not match visible tabs");
                    check(tabs.toArray().length == 5, "EnumEntries array bridge failed");
                    try { tabs.clear(); throw new AssertionError("Filtered entries are mutable"); }
                    catch (UnsupportedOperationException expected) { }
                }
                // Issue 93: Keep Clips on channel pages leaves the tab list as it is.
                switches.put("hide_clips_keep_channel", true);
                check(filter.invoke(null, entries) == entries, "Keep Clips on channel pages must keep the Clips tab");
                switches.remove("hide_clips_keep_channel");
                for (String key : new String[]{"clipId", "contentType", "profileScope", "profileScopeLower"}) {
                    Bundle explicit = new Bundle();
                    explicit.putString(key.equals("profileScopeLower") ? "profileScope" : key, key.equals("clipId") ? "shared-clip" : key.equals("contentType") ? "clips_content" : key.equals("profileScopeLower") ? "clips" : "CLIPS");
                    check(contextualFilter.invoke(null, entries, explicit) == entries, "Explicit clip profile must preserve full enum: " + key);
                }
            }
        }
        for (boolean enabled : new boolean[]{false, true, false}) {
            switches.put("hide_tipping", enabled);
            for (boolean initial : new boolean[]{false, true}) {
                boolean expected = initial && (stock || !enabled);
                // The chat toolbar's Bits button and spending tray, and one-chat's Bits button and one-tap cheer: the
                // flags the patch filters. Everything else (typed cheers, shared chat, visibility) stays as given.
                String toolbarFlags = "twitch.ui_flag.chat_toolbar_state.", oneChatFlags = "twitch.ui_flag.one_chat_state.";
                flags(state(ProbeLocators.typeClass(toolbarFlags + "is_bits_button_visible"), initial), expected, initial,
                    toolbarFlags + "is_bits_button_visible", toolbarFlags + "is_bits_spending_tray_visible_based_on_input");
                flags(state(ProbeLocators.typeClass(oneChatFlags + "is_bits_button_visible"), initial), expected, initial,
                    oneChatFlags + "is_bits_button_visible", oneChatFlags + "is_one_tap_enabled");
            }
        }
        System.out.println(stock ? "PASS: original ART enum, chat flag, chat header and stream info negative controls" : "PASS: real ART EnumEntries ABI/order/immutability/off identity, Keep Clips on channel pages, native Bits constructors on/off without chat changes, chat header and stream info buttons through Twitch's builders, the shared chat label, and the Turbo offer swap");
    }
}
