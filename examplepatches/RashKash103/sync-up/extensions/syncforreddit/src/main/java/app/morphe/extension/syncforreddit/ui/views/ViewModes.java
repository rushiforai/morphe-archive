package app.morphe.extension.syncforreddit.ui.views;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.SystemClock;

import androidx.annotation.Nullable;
import androidx.preference.Preference;

import com.laurencedawson.reddit_sync.ui.fragments.posts.VerticalPostsFragment;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen;

/**
 * The view a feed is drawn in, and a feed's own view, made plain.
 *
 * <p>Sync keeps a default view and, for any feed given one, a view of its own
 * (`PerSubViewModeHelper`, `Lb8/c;`). Its *Change view* sheet knew nothing of the second: it
 * showed the default as chosen even on a feed with a view of its own, and a pick there changed
 * the default for every other feed. Its *Customize view* opened the default view's settings
 * only, so changing another view's meant making it the default first.
 *
 * <p>Here the sheet is about the feed it was opened on: a feed with a view of its own shows that
 * view, says so, and a pick changes that view alone. *Customize view* opens the view the feed is
 * drawn in, and its page begins with which view's settings it is showing (any of the six,
 * without changing anything else), the default view, this feed's own, and every feed with one.
 */
public final class ViewModes {
    private static final String[] NAMES = {
            "List", "Compact", "Smaller cards", "Small cards", "Cards", "Slides",
    };

    /** The feed the sheet was last opened on, and when. */
    @Nullable
    private static String feed;
    private static WeakReference<VerticalPostsFragment> feedView = new WeakReference<>(null);
    private static long feedAt;

    /** Which view's settings the customization page is showing, or -1 for the feed's own. */
    private static int editing = -1;

    /** How long the feed the sheet was opened on is what the settings page is about. */
    private static final long FEED_MS = 30 * 60 * 1000;

    private ViewModes() {}

    // ------------------------------------------------------------------------------------------
    // The Change view sheet.

    /** Called as the Change view sheet builds its rows. */
    public static void opened(Object sheet) {
        try {
            editing = -1;
            Activity activity = activityOf(sheet);
            VerticalPostsFragment shown = activity == null ? null : feedOn(activity);
            feedView = new WeakReference<>(shown);
            String name = shown == null ? null : shown.B3();
            feed = name == null || name.isEmpty() ? null : name.toLowerCase(Locale.ENGLISH);
            feedAt = SystemClock.uptimeMillis();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "views: could not find the feed: " + ex);
        }
    }

    /** @return The view the sheet shows as chosen: the feed's own where it has one. */
    public static int shown(com.laurencedawson.reddit_sync.singleton.c ui) {
        if (feed != null && b8.c.c(feed)) return b8.c.b(feed);
        return ui.e();
    }

    /**
     * @return The sheet's title, naming the feed where the pick is about it alone. Sync asks for
     *         it before the rows are built, so the feed is found here as well.
     */
    public static String title(Object sheet, String title) {
        opened(sheet);
        if (feed != null && b8.c.c(feed)) return "View for " + called(feed);
        return title;
    }

    /**
     * Called as a view is picked in the sheet, before Sync makes it the default.
     *
     * @return Whether the pick was the feed's own and has been made, so Sync's is not.
     */
    public static boolean picked(Object fragment, Object event) {
        try {
            if (!(fragment instanceof VerticalPostsFragment)) return false;
            VerticalPostsFragment on = (VerticalPostsFragment) fragment;
            String name = on.B3();
            if (name == null || name.isEmpty() || !b8.c.c(name)) return false;
            int mode = intIn(event);
            if (mode < 0 || mode >= NAMES.length) return false;
            b8.c.h(name, mode);
            on.J3(mode);
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "views: could not keep the pick to the feed: " + ex);
            return false;
        }
    }

    // ------------------------------------------------------------------------------------------
    // The customization page.

    /** @return Which view's settings the customization page shows. */
    public static int editing(com.laurencedawson.reddit_sync.singleton.c ui) {
        if (editing >= 0) return editing;
        String about = recentFeed();
        return about != null ? b8.c.b(about) : ui.e();
    }

    /**
     * Called as one of Sync's View type chips on the customization page is tapped. Sync asked
     * whether to make it the default view; here it shows that view's settings instead, and the
     * default is its own row.
     */
    public static void customize(int mode) {
        if (mode < 0 || mode >= NAMES.length) return;
        editing = mode;
        rebuild();
    }

    /** Called as each settings screen finishes loading its rows. */
    public static void settle(pa.d screen) {
        try {
            Preference showing = screen.y("sync_up_view_editing");
            if (showing == null) return;
            com.laurencedawson.reddit_sync.singleton.c ui = com.laurencedawson.reddit_sync.singleton.c.a();
            int edited = editing(ui);
            int fallback = ui.e();
            String about = recentFeed();

            showing.D0(NAMES[edited] + usedBy(edited, fallback));
            showing.A0(tapped -> {
                choose(tapped.k(), "Customize which view", NAMES, edited, picked -> {
                    editing = picked;
                    rebuild();
                });
                return true;
            });

            Preference standard = screen.y("sync_up_view_default");
            if (standard != null) {
                standard.D0(NAMES[fallback] + ", for every feed without a view of its own");
                standard.A0(tapped -> {
                    choose(tapped.k(), "Default view", NAMES, fallback, picked -> {
                        ui.n(picked);
                        VerticalPostsFragment on = feedView.get();
                        if (on != null && about != null && !b8.c.c(about)) on.J3(picked);
                        rebuild();
                    });
                    return true;
                });
            }

            Preference own = screen.y("sync_up_view_feed");
            if (own != null) {
                own.H0(about != null);
                if (about != null) {
                    own.G0("View for " + called(about));
                    own.D0(b8.c.c(about) ? NAMES[b8.c.b(about)] + ", its own"
                            : "The default, " + NAMES[fallback]);
                    own.A0(tapped -> {
                        ownView(tapped.k(), about, fallback);
                        return true;
                    });
                }
            }

            Preference all = screen.y("sync_up_view_feeds");
            if (all != null) {
                Map<String, Integer> overrides = overrides();
                all.D0(overrides.isEmpty() ? "None yet" : summary(overrides));
                all.A0(tapped -> {
                    everyFeed(tapped.k(), fallback);
                    return true;
                });
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "views: could not settle the rows: " + ex);
        }
    }

    /** Offers a feed's own view, or the default. */
    private static void ownView(Context context, String name, int fallback) {
        String[] choices = new String[NAMES.length + 1];
        choices[0] = "The default (" + NAMES[fallback] + ")";
        System.arraycopy(NAMES, 0, choices, 1, NAMES.length);
        int now = b8.c.c(name) ? b8.c.b(name) + 1 : 0;
        choose(context, "View for " + called(name), choices, now, picked -> {
            if (picked == 0) b8.c.f(name);
            else b8.c.h(name, picked - 1);
            VerticalPostsFragment on = feedView.get();
            if (on != null && name.equals(lower(on.B3()))) on.J3(b8.c.b(name));
            rebuild();
        });
    }

    /** Lists every feed with a view of its own, each opening its choice. */
    private static void everyFeed(Context context, int fallback) {
        Map<String, Integer> overrides = overrides();
        if (overrides.isEmpty()) {
            OnScreen.show(new AlertDialog.Builder(context)
                    .setTitle("Feeds with their own view")
                    .setMessage("No feed has a view of its own yet. Open a feed, then Change view "
                            + "and Customize view, and choose one under View for it.")
                    .setPositiveButton("OK", null));
            return;
        }
        List<String> names = new ArrayList<>(overrides.keySet());
        String[] rows = new String[names.size()];
        for (int at = 0; at < rows.length; at++) {
            Integer mode = overrides.get(names.get(at));
            rows[at] = called(names.get(at)) + ": " + (mode == null ? "?" : NAMES[mode]);
        }
        OnScreen.show(new AlertDialog.Builder(context)
                .setTitle("Feeds with their own view")
                .setItems(rows, (dialog, which) -> ownView(context, names.get(which), fallback))
                .setNegativeButton("Close", null));
    }

    private interface Picked {
        void picked(int which);
    }

    private static void choose(Context context, String title, String[] choices, int now,
            Picked then) {
        AlertDialog[] dialog = new AlertDialog[1];
        dialog[0] = OnScreen.show(new AlertDialog.Builder(context)
                .setTitle(title)
                .setSingleChoiceItems(choices, now, (shown, which) -> {
                    shown.dismiss();
                    then.picked(which);
                })
                .setNegativeButton("Cancel", null));
    }

    /** @return Which feeds use a view, for the line under which view is being customized. */
    private static String usedBy(int mode, int fallback) {
        List<String> feeds = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : overrides().entrySet()) {
            if (entry.getValue() != null && entry.getValue() == mode) feeds.add(called(entry.getKey()));
        }
        String head = mode == fallback ? ", the default" : "";
        if (feeds.isEmpty()) return head;
        return head + ", and used by " + join(feeds);
    }

    private static String summary(Map<String, Integer> overrides) {
        List<String> rows = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : overrides.entrySet()) {
            Integer mode = entry.getValue();
            rows.add(called(entry.getKey()) + " (" + (mode == null ? "?" : NAMES[mode]) + ")");
        }
        return join(rows);
    }

    /** Joins names in a list, with the serial comma. */
    private static String join(List<String> items) {
        if (items.size() == 1) return items.get(0);
        if (items.size() == 2) return items.get(0) + " and " + items.get(1);
        StringBuilder out = new StringBuilder();
        for (int at = 0; at < items.size(); at++) {
            if (at > 0) out.append(at == items.size() - 1 ? ", and " : ", ");
            out.append(items.get(at));
        }
        return out.toString();
    }

    /** @return Every feed with a view of its own, as Sync keeps them. */
    private static Map<String, Integer> overrides() {
        Map<String, Integer> found = new TreeMap<>();
        try {
            for (Field field : b8.c.class.getDeclaredFields()) {
                if (!HashMap.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                Object map = field.get(null);
                if (!(map instanceof Map)) continue;
                for (Map.Entry<?, ?> entry : ((Map<?, ?>) map).entrySet()) {
                    if (entry.getKey() instanceof String && entry.getValue() instanceof Integer) {
                        int mode = (Integer) entry.getValue();
                        if (mode >= 0 && mode < NAMES.length) {
                            found.put((String) entry.getKey(), mode);
                        }
                    }
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "views: could not read the feeds' views: " + ex);
        }
        return found;
    }

    /** @return A feed's name as a reader knows it. */
    static String called(String name) {
        switch (name) {
            case "frontpage": return "Frontpage";
            case "all": return "r/all";
            case "popular": return "r/popular";
            default:
                return name.startsWith("multi_") || name.contains("/") ? name : "r/" + name;
        }
    }

    @Nullable
    private static String recentFeed() {
        return feed != null && SystemClock.uptimeMillis() - feedAt < FEED_MS ? feed : null;
    }

    private static String lower(@Nullable String name) {
        return name == null ? "" : name.toLowerCase(Locale.ENGLISH);
    }

    /** Has the customization page made again, through Sync's own event for it. */
    private static void rebuild() {
        try {
            Object bus = Class.forName("j9.a").getMethod("a").invoke(null);
            Object event = Class.forName("h7.i0").getConstructor().newInstance();
            bus.getClass().getMethod("i", Object.class).invoke(bus, event);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "views: could not redraw the page: " + ex);
        }
    }

    /** @return The int an event carries: the view picked. */
    private static int intIn(Object event) throws IllegalAccessException {
        for (Field field : event.getClass().getDeclaredFields()) {
            if (field.getType() == int.class) {
                field.setAccessible(true);
                return field.getInt(event);
            }
        }
        return -1;
    }

    /** @return The feed showing in a window: the one whose list is on the screen. */
    @Nullable
    private static VerticalPostsFragment feedOn(Activity activity) {
        VerticalPostsFragment any = null;
        for (Object fragment : fragmentsOf(activity, 3)) {
            if (!(fragment instanceof VerticalPostsFragment)) continue;
            if (any == null) any = (VerticalPostsFragment) fragment;
            try {
                Field list = fragment.getClass().getField("recyclerView");
                Object view = list.get(fragment);
                if (view instanceof android.view.View && ((android.view.View) view).isShown()) {
                    return (VerticalPostsFragment) fragment;
                }
            } catch (Throwable ignored) {
                // Measured by the first found instead.
            }
        }
        return any;
    }

    /** Every fragment in a window and in the fragments within it, a few levels down. */
    private static List<Object> fragmentsOf(Object owner, int depth) {
        List<Object> found = new ArrayList<>();
        Object manager = managerOf(owner);
        if (manager == null || depth == 0) return found;
        for (Method method : manager.getClass().getMethods()) {
            if (method.getParameterTypes().length != 0 || !List.class.equals(method.getReturnType())) {
                continue;
            }
            try {
                Object list = method.invoke(manager);
                if (!(list instanceof List)) continue;
                for (Object fragment : (List<?>) list) {
                    if (fragment == null) continue;
                    found.add(fragment);
                    found.addAll(fragmentsOf(fragment, depth - 1));
                }
                if (!found.isEmpty()) return found;
            } catch (Throwable ignored) {
                // Another of its lists.
            }
        }
        return found;
    }

    /** The fragment manager a window or a fragment holds its fragments in, found by type. */
    @Nullable
    private static Object managerOf(Object owner) {
        Class<?> managerType;
        try {
            managerType = Class.forName("androidx.fragment.app.FragmentManager");
        } catch (Throwable ex) {
            return null;
        }
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if (method.getParameterTypes().length != 0
                        || !managerType.isAssignableFrom(method.getReturnType())) {
                    continue;
                }
                try {
                    method.setAccessible(true);
                    Object manager = method.invoke(owner);
                    if (manager != null) return manager;
                } catch (Throwable ignored) {
                    // Another accessor, or not attached.
                }
            }
        }
        return null;
    }

    /** @return The window a fragment is in, found by shape: its accessor is renamed. */
    @Nullable
    private static Activity activityOf(Object fragment) {
        for (Class<?> type = fragment.getClass(); type != null; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if (method.getParameterTypes().length != 0
                        || !Activity.class.isAssignableFrom(method.getReturnType())) {
                    continue;
                }
                try {
                    method.setAccessible(true);
                    Object activity = method.invoke(fragment);
                    if (activity instanceof Activity) return (Activity) activity;
                } catch (Throwable ignored) {
                    // Throws where not attached; try the next.
                }
            }
        }
        return null;
    }

    @Nullable
    static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
