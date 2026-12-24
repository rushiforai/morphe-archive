package app.tweakbox.extension.reddit;

import android.content.Context;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Hooks of the navigation bar patch: lays out the tab list Reddit built as the viewer saved it. */
@SuppressWarnings("unused")
public final class Dock {
    private static final String TAG = "Tweakbox";
    private static final String BOTTOM_NAV_SCREEN = "com.reddit.launch.bottomnav.BottomNavScreen";
    private static volatile WeakReference<Object> builder = new WeakReference<>(null);

    /** Whether the bar holds our Chat tab. Null until Reddit has built its first bar. */
    private static volatile Boolean chat;

    private Dock() {}

    /**
     * The tab Reddit's chat list belongs to. Reddit files it under Notifications, where it has no tab of its own, and
     * a restored bar links each tab to the screen that names it: Notifications would then open Chat.
     */
    public static Object chatTab(Object reddit) {
        return reddit instanceof Enum && hasChat() ? named((Enum<?>) reddit, "Chat") : reddit;
    }

    /** Discover, opened from the chat list, must not take the Chat tab over from it. */
    public static Object nestedChatTab(Object reddit) {
        return hasChat() ? null : reddit;
    }

    static Object named(Enum<?> tab, String name) {
        for (Object other : tab.getDeclaringClass().getEnumConstants()) {
            if (((Enum<?>) other).name().equals(name)) return other;
        }
        return tab;
    }

    private static boolean hasChat() {
        Boolean built = chat;
        if (built != null) return built;
        try {
            // A restored screen can ask before the first bar is built.
            Context context = AppContext.get();
            return context != null && ExtraFeatures.enabled(context, ExtraFeatures.DOCK)
                    && DockSettings.customized(context) && DockSettings.shown(context).contains("Chat");
        } catch (RuntimeException unreadable) {
            return false;
        }
    }

    /** Reddit starts building the list. Its builder holds a model for every tab it may show. */
    public static void begin(Object owner) {
        builder = new WeakReference<>(owner);
    }

    /** Handles a bottom bar tab tap, returning true when a Tweakbox shortcut consumed the click. */
    public static boolean handleTap(Object clickLambda) {
        if (!DockTabs.hasShortcuts() || clickLambda == null) return false;
        boolean matchedShortcut = false;
        try {
            String shortcut = null;
            Object bottomNavScreen = null;
            for (Field field : clickLambda.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                Object value = field.get(clickLambda);
                if (value == null) continue;
                if (shortcut == null) {
                    String name = DockTabs.shortcutName(value);
                    if (name != null) {
                        shortcut = name;
                        matchedShortcut = true;
                    }
                }
                if (bottomNavScreen == null && BOTTOM_NAV_SCREEN.equals(value.getClass().getName())) {
                    bottomNavScreen = value;
                }
                if (shortcut != null && bottomNavScreen != null) break;
            }
            if (shortcut == null) return false;
            if (bottomNavScreen == null) {
                Log.w(TAG, "Missing BottomNavScreen for navigation shortcut " + shortcut);
                return true;
            }
            DockShortcuts.open(bottomNavScreen, shortcut);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            Log.w(TAG, "Could not open navigation shortcut", failure);
            return matchedShortcut;
        }
    }

    /** Reddit's list, just before Reddit freezes it. */
    public static void arrange(List<Object> tabs) {
        boolean ownChat = false;
        try {
            if (tabs.isEmpty()) return;
            List<String> reddit = new ArrayList<>();
            for (Object model : tabs) reddit.add(nameOf(model));
            DockSettings.reddit = reddit;
            Context context = AppContext.get();
            if (context == null || !ExtraFeatures.enabled(context, ExtraFeatures.DOCK)
                    || !DockSettings.customized(context)) return;
            List<String> wanted = DockSettings.shown(context);
            Map<String, Object> models = models(tabs, wanted, context);
            List<Object> arranged = new ArrayList<>();
            boolean reachable = false, placedChat = false;
            for (String name : wanted) {
                Object model = models.get(name);
                if (model != null && arranged.size() < DockSettings.MAX_SHOWN) {
                    arranged.add(model);
                    reachable |= DockSettings.route(name);
                    placedChat |= "Chat".equals(name);
                }
            }
            if (!reachable) return;
            tabs.clear();
            tabs.addAll(arranged);
            ownChat = placedChat;
            if (Diagnostics.RECORDING) Diagnostics.event("navigation delegated tabs=" + arranged.size());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            Log.w(TAG, "Could not arrange the navigation bar", failure);
        } finally {
            chat = ownChat;
        }
    }

    private static String nameOf(Object model) throws IllegalAccessException {
        String shortcut = DockTabs.shortcutName(model);
        return shortcut != null ? shortcut : DockTabs.tab(model).name();
    }

    /** Reddit's chosen models first, then the builder's other models, then Chat and requested shortcuts. */
    private static Map<String, Object> models(List<Object> tabs, List<String> wanted,
                                              Context context) throws ReflectiveOperationException {
        Map<String, Object> models = new LinkedHashMap<>();
        Object sample = tabs.get(0);
        Class<?> type = sample.getClass();
        for (Object model : tabs) models.put(nameOf(model), model);
        Object owner = builder.get();
        if (owner != null) {
            for (Field field : owner.getClass().getDeclaredFields()) {
                if (field.getType() != type) continue;
                field.setAccessible(true);
                Object model = field.get(owner);
                if (model == null) continue;
                String name = nameOf(model);
                if (!models.containsKey(name)) models.put(name, model);
            }
        }
        if (wanted.contains("Chat") && !models.containsKey("Chat")) {
            models.put("Chat", DockTabs.chat(context, sample));
        }
        for (String name : wanted) {
            if (models.containsKey(name) || DockShortcuts.shortcut(name) == null) continue;
            models.put(name, DockTabs.shortcut(context, sample, name));
        }
        return models;
    }
}
