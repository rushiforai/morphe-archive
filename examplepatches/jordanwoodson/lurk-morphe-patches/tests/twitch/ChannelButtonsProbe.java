import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hide follow and notification buttons on ART, with Twitch's real button objects and the two state classes the
 * rows are drawn from: each state is made through its own constructor, where the patch filters the list, and the
 * list it keeps is read back. Covers what an emulator without an account can't show: the heart that unfollows
 * and the four notification bells only exist for a channel the viewer follows.
 * Usage: ProbeRunner ChannelButtonsProbe <patched.apk>; bin/test-twitch-channel-buttons runs it.
 */
public final class ChannelButtonsProbe {
    private static final String[] BELLS = {"personalizednotificationsiconbutton", "liveonlynotificationsiconbutton",
            "allnotificationsiconbutton", "nonenotificationsiconbutton"};
    private static final Map<String, Object> stored = new HashMap<>();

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

    private static Object button(String name) {
        Object button = ProbeLocators.singleton(ProbeLocators.typeClass("twitch.channel_buttons." + name));
        check(button != null, name + " is no longer a stateless object");
        return button;
    }

    /** The list a state made from {@code buttons} keeps: what its row draws. */
    private static List<?> kept(Class<?> state, Class<?> listType, List<Object> buttons) throws Exception {
        Constructor<?> constructor = state.getDeclaredConstructors()[0];
        constructor.setAccessible(true);
        Object[] arguments = new Object[constructor.getParameterCount()];
        arguments[0] = buttons;
        for (int i = 1; i < arguments.length; i++) {
            if (constructor.getParameterTypes()[i] == boolean.class) arguments[i] = false;
        }
        Object made = constructor.newInstance(arguments);
        Field list = ProbeLocators.fieldOfType(state, listType);
        list.setAccessible(true);
        return (List<?>) list.get(made);
    }

    public static void main(String[] args) throws Exception {
        ProbeLocators.load(args[0]);
        if (!ProbeLocators.has("twitch.match.stream_info_buttons")) {
            System.out.println("SKIP: Hide follow and notification buttons (not in this APK)");
            System.exit(77);
        }
        settings();
        Class<?> bar = ProbeLocators.typeClass("twitch.match.stream_info_buttons");
        Class<?> header = ProbeLocators.typeClass("twitch.match.chat_header_buttons");
        Object follow1 = button("followbutton_1");
        Object follow2 = button("followbutton_2");
        Object unfollow = button("unfollowiconbutton_1");
        check("FollowButton".equals(follow1.toString()) && "FollowButton".equals(follow2.toString())
                && "UnfollowIconButton".equals(unfollow.toString()), "the buttons' names");
        List<Object> bells = new ArrayList<>();
        for (String bell : BELLS) bells.add(button(bell + "_1"));
        // Anything Lurk doesn't know stays, whatever the switches say.
        Object other = "SubscribeButton";

        ArrayList<Object> all = new ArrayList<>();
        all.add(follow1);
        all.add(other);
        all.addAll(bells);
        all.add(unfollow);
        List<Object> inHeader = new ArrayList<>(List.of(follow2, other));

        check(kept(bar, ArrayList.class, all) == all && kept(header, List.class, inHeader) == inHeader,
                "everything off: Twitch's own lists");

        stored.put("hide_follow_button", "1");
        List<Object> expected = new ArrayList<>(all);
        expected.remove(unfollow);
        check(kept(bar, ArrayList.class, all).equals(expected), "on channels you follow: only the heart goes");
        check(kept(header, List.class, inHeader) == inHeader, "on channels you follow: chat's Follow stays");

        stored.put("hide_follow_button", "2");
        expected.remove(follow1);
        check(kept(bar, ArrayList.class, all).equals(expected), "always: Follow and the heart go");
        check(kept(header, List.class, inHeader).equals(List.of(other)), "always: chat's Follow goes");
        check(all.size() == 7 && inHeader.size() == 2, "Twitch's lists themselves are not changed");

        stored.put("hide_notification_button", true);
        check(kept(bar, ArrayList.class, all).equals(List.of(other)), "with the bell hidden too only the rest is left");

        stored.put("hide_follow_button", "0");
        expected = new ArrayList<>(all);
        expected.removeAll(bells);
        check(kept(bar, ArrayList.class, all).equals(expected), "bell only: the four notification buttons go");
        check(kept(header, List.class, inHeader) == inHeader, "bell only: chat's header is Twitch's");

        stored.put("hide_follow_button", "2");
        ArrayList<Object> onlyFollow = new ArrayList<>(List.of(follow1));
        check(kept(bar, ArrayList.class, onlyFollow).isEmpty(), "a row of only hidden buttons is empty");
        ArrayList<Object> none = new ArrayList<>();
        check(kept(bar, ArrayList.class, none) == none, "an empty list passes through");

        stored.clear();
        check(kept(bar, ArrayList.class, all) == all, "and off again: Twitch's own list");
        System.out.println("PASS: Follow, the heart and the four notification buttons leave both rows only as the "
                + "settings say, through Twitch's own state constructors");
    }
}
