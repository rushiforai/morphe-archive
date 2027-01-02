package app.template.extension;

import android.app.Activity;
import android.content.Intent;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Firefox's open tabs: read from its browser state, closed through its store. */
public final class Tabs {
    private Tabs() {}

    static final class Tab {
        String id, url, title;
        boolean isPrivate, selected;

        boolean home() {
            return url.isEmpty() || url.equals("about:home");
        }
    }

    private static final List<WeakReference<Object>> MADE = new ArrayList<>();
    private static Object browser;

    /** Called by the patch as each store is made, before it is filled in. */
    public static synchronized void store(Object made) {
        if (browser == null) MADE.add(new WeakReference<>(made));
    }

    /** The one store that holds the browser's tabs, or null. */
    private static synchronized Object store() {
        for (int i = MADE.size() - 1; browser == null && i >= 0; i--) {
            Object made = MADE.get(i).get();
            Object state = made == null ? null : Reflect.call(made, "getState");
            if (state != null && state.toString().startsWith("BrowserState(")) browser = made;
        }
        if (browser != null) MADE.clear();
        return browser;
    }

    private static Object useCases;

    /** Called by the patch with Firefox's own browser actions. */
    public static void useCases(Object made) {
        useCases = made;
    }

    /** Adds a real homepage tab, private if the current one is, and selects it. */
    static boolean create() {
        if (useCases == null) return false;
        List<Tab> tabs = visible();
        boolean isPrivate = !tabs.isEmpty() && tabs.get(0).isPrivate;
        try {
            useCases.getClass()
                    .getMethod("addNewHomepageTab", boolean.class, boolean.class, boolean.class)
                    .invoke(useCases, isPrivate, true, true);
            return true;
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not add a tab", e);
            return false;
        }
    }

    /** The patch writes the class name of Firefox's "remove tab" action here. */
    private static String removeAction() {
        return "";
    }

    private static Object current() {
        Object store = store();
        Object state = store == null ? null : Reflect.call(store, "getState");
        return state == null ? ShareRow.state : state;
    }

    // Printing the whole browser state grows with every tab, so each state is read only once.
    private static Object parsedState;
    private static List<Tab> parsed = new ArrayList<>();
    private static String parsedSelected;
    private static volatile Field selectedField;

    private static final Pattern SELECTED = Pattern.compile("selectedTabId=([\\w-]+)");
    private static final Pattern TAB = Pattern.compile(
            "(?<!Custom)TabSessionState\\(id=([\\w-]+), "
            + "content=ContentState\\(url=(.*?), private=(\\w+), title=(.*?), \\w+=",
            Pattern.DOTALL);

    private static synchronized void parse(Object state) {
        if (state == parsedState) return;
        String all = state == null ? "" : state.toString();
        Matcher m = SELECTED.matcher(all);
        parsedSelected = m.find() && !m.group(1).equals("null") ? m.group(1) : null;
        List<Tab> tabs = new ArrayList<>();
        m = TAB.matcher(all);
        while (m.find()) {
            Tab tab = new Tab();
            tab.id = m.group(1);
            tab.url = m.group(2);
            tab.isPrivate = Boolean.parseBoolean(m.group(3));
            tab.title = m.group(4);
            tab.selected = tab.id.equals(parsedSelected);
            tabs.add(tab);
        }
        parsed = tabs;
        parsedState = state;
        if (selectedField == null && parsedSelected != null) selectedField = find(state);
    }

    /** The one text field holding the selected id, so later calls can skip printing. */
    private static Field find(Object state) {
        Field found = null;
        try {
            for (Field field : state.getClass().getDeclaredFields()) {
                if (field.getType() != String.class
                        || Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                if (!parsedSelected.equals(field.get(state))) continue;
                if (found != null) return null;
                found = field;
            }
        } catch (IllegalAccessException e) {
            return null;
        }
        return found;
    }

    static String selectedId() {
        Object state = current();
        if (state == null) return null;
        Field field = selectedField;
        if (field != null && field.getDeclaringClass() == state.getClass()) {
            try {
                return (String) field.get(state);
            } catch (IllegalAccessException e) {
                selectedField = null;
            }
        }
        parse(state);
        return parsedSelected;
    }

    /** The tabs of the kind on screen (normal or private), in Firefox's order. */
    static synchronized List<Tab> visible() {
        parse(current());
        boolean isPrivate = false;
        for (Tab tab : parsed) if (tab.selected) isPrivate = tab.isPrivate;
        List<Tab> same = new ArrayList<>();
        for (Tab tab : parsed) if (tab.isPrivate == isPrivate) same.add(tab);
        return same;
    }

    /** The tab beside the selected one, or null. */
    static Tab neighbor(int step) {
        List<Tab> tabs = visible();
        for (int i = 0; i < tabs.size(); i++) {
            if (!tabs.get(i).selected) continue;
            int at = i + step;
            return at >= 0 && at < tabs.size() ? tabs.get(at) : null;
        }
        return null;
    }

    /** The same request Firefox's media notification uses to jump to a tab. */
    static void select(Activity activity, String id) {
        activity.startActivity(new Intent(activity, activity.getClass())
                .setAction("mozac.support.utils.SWITCH_TAB")
                .putExtra("mozac.support.utils.TAB_ID", id)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP));
    }

    static boolean close(String id) {
        Object store = store();
        if (store == null) return false;
        try {
            Class<?> type = Class.forName(removeAction(), true, store.getClass().getClassLoader());
            Object action = null;
            for (java.lang.reflect.Constructor<?> make : type.getConstructors()) {
                Class<?>[] p = make.getParameterTypes();
                if (p.length == 3 && p[1] == boolean.class) {
                    action = make.newInstance(id, true, Collections.emptySet());
                }
            }
            if (action == null) return false;
            for (Method method : store.getClass().getMethods()) {
                if (method.getName().equals("dispatch") && method.getParameterTypes().length == 1) {
                    method.invoke(store, action);
                    return true;
                }
            }
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not close the tab", e);
        }
        return false;
    }
}
