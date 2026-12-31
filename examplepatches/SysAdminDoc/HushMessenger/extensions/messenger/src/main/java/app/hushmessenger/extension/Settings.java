package app.hushmessenger.extension;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.graphics.drawable.shapes.RectShape;
import android.graphics.drawable.shapes.RoundRectShape;
import android.graphics.drawable.shapes.Shape;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/** Runtime switches default to the original Messenger behavior. */
public final class Settings {
    static volatile SharedPreferences preferences;
    static volatile Context appContext;
    static volatile Set<String> installed = Collections.emptySet();
    static volatile boolean preview;
    static volatile boolean bubbleRoutes;
    static final String BUBBLE_CHAT_HEADS = "bubble_chat_heads";
    static final ConcurrentHashMap<String, Long> activeAt = new ConcurrentHashMap<>();

    public static void initialize(Context context) {
        Context app = context.getApplicationContext();
        // Messenger's Application has no application context of its own until Android finishes attaching it.
        appContext = app != null ? app : context;
        Set<String> features = new HashSet<>();
        // Worked out in locals: the settings and restart screens run this again, and a notification built on another
        // thread meanwhile must not see the bubble routes drop out and back.
        boolean previewNow = false, bubbleRoutesNow = false, listed = false;
        try {
            Bundle metadata = context.getPackageManager().getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA).metaData;
            listed = true;
            previewNow = metadata != null && metadata.getBoolean("hush.preview", false);
            bubbleRoutesNow = previewNow || HostScreens.nativeBubbleRoutes() ||
                    (metadata != null && metadata.getBoolean("hush.native_bubble_routes", false));
            if (metadata != null) for (String name : metadata.keySet()) {
                if (name.startsWith("hush.feature.") && metadata.getBoolean(name, false)) features.add(name.substring(13));
            }
        } catch (PackageManager.NameNotFoundException error) {
            android.util.Log.e("HushMessenger", "Can't read installed controls", error);
        }
        // A Root Mount install keeps the stock manifest, so the controls come from the patched code instead.
        features.addAll(bundled(HostScreens.bundledControls()));
        preview = previewNow;
        bubbleRoutes = bubbleRoutesNow;
        installed = Collections.unmodifiableSet(features);
        // A fresh start logs each failure's stack again.
        hookErrorLogged.clear();
        // Set last: a hook that sees preferences also sees the installed controls.
        preferences = appContext.getSharedPreferences("hushmessenger", Context.MODE_PRIVATE);
        // Only the main process writes the log; its lock doesn't reach other processes.
        if (appContext.getPackageName().equals(android.app.Application.getProcessName())) {
            if (installed.contains(MessageLog.KEY)) MessageLog.scheduleExpiry();
            // Only when the installed list was read for sure, so a failed read can't cost a log the control still has.
            else if (listed && !preview) MessageLog.dropLeftovers(appContext);
            // The alarm for a scheduled message, again after Messenger was force stopped, which takes it away.
            if (installed.contains(ScheduledMessages.KEY)) ScheduledMessages.armLater(appContext);
        }
    }

    static Set<String> bundled(String list) {
        Set<String> keys = new HashSet<>();
        if (list != null) for (String key : list.split(",")) if (!key.isEmpty()) keys.add(key);
        return keys;
    }

    public static boolean enabled(String key) {
        boolean on = wouldUse(key);
        if (on) {
            // Per-draw hooks call this constantly, so a healthy control's time moves once a second. One that failed this
            // run keeps the exact time, which is what tells a use after the failure from the failure.
            long now = System.currentTimeMillis();
            Long last = activeAt.get(key);
            if (last == null || now - last >= 1000 || now < last || hookErrors.containsKey(key)) activeAt.put(key, now);
        }
        return on;
    }

    /** Whether a control is in effect right now, without counting it as a use. */
    static boolean wouldUse(String key) {
        if (!HostScreens.started) HostScreens.initializeLate();
        if (HostScreens.failed) return false;
        SharedPreferences prefs = preferences;
        return installed.contains(key) && prefs != null && !prefs.getBoolean("paused", false)
                && !CrashGuard.isSafeMode() && prefs.getBoolean(key, false);
    }

    /** Whether Hush is on at all: not paused, not in safe mode. For a fix that has no switch of its own. */
    static boolean running() {
        if (!HostScreens.started) HostScreens.initializeLate();
        if (HostScreens.failed) return false;
        SharedPreferences prefs = preferences;
        return prefs != null && !prefs.getBoolean("paused", false) && !CrashGuard.isSafeMode();
    }

    public static long lastActive(String key) {
        Long ts = activeAt.get(key);
        return ts != null ? ts : 0;
    }

    /**
     * Each control's last caught hook failure as "<exception class> at <first HushMessenger frame>|<time>".
     * The exception's message is never kept, since it could hold chat content.
     */
    static final ConcurrentHashMap<String, String> hookErrors = new ConcurrentHashMap<>();
    private static final String HOOK_ERROR = "hook_error_";
    /** The patched build that saved the failures. Outside HOOK_ERROR, so it never reads as a control's failure. */
    static final String HOOK_ERRORS_BUILD = "failed_hooks_build";
    /** When each control's failure, by kind, last went to the log. */
    static final ConcurrentHashMap<String, Long> hookErrorLogged = new ConcurrentHashMap<>();

    // Logged before it's recorded, so the log still has it if saving the record fails.
    static void hookFailed(String key, String what, Throwable error) {
        String failure = describeHookError(error);
        if (logDue(key, failure)) android.util.Log.e("HushMessenger", what, error);
        recordHookError(key, failure);
    }

    /** For hooks that handle file paths or chat content: logs only the error's type and where it happened. */
    static void hookFailedPrivately(String key, String what, Throwable error) {
        String failure = describeHookError(error);
        if (logDue(key, failure)) android.util.Log.e("HushMessenger", what + ": " + failure);
        recordHookError(key, failure);
    }

    /** The longest search note kept as a control's failure, so Report a problem still has room for it. */
    static final int MAX_SEARCH_NOTE = 180;

    /**
     * For a control that ran but couldn't find what it needed in Messenger's objects: keeps [what], counts and class names
     * only and never chat content, as its failure, so its settings row and Report a problem say where the search stopped.
     */
    static void searchMissed(String key, String what) {
        String failure = what.replace('|', '/');
        if (failure.length() > MAX_SEARCH_NOTE) failure = failure.substring(0, MAX_SEARCH_NOTE);
        if (logDue(key, failure)) android.util.Log.i("HushMessenger", key + ": " + failure);
        recordHookError(key, failure);
    }

    /** A hook can fail on every screen draw, so each kind of failure goes to the log once a minute. */
    private static synchronized boolean logDue(String key, String failure) {
        long now = System.currentTimeMillis();
        Long last = hookErrorLogged.get(key + "|" + failure);
        if (last != null && now - last < 60_000 && now >= last) return false;
        hookErrorLogged.put(key + "|" + failure, now);
        return true;
    }

    /** "<exception class> at <first HushMessenger frame>", with no message. */
    private static String describeHookError(Throwable error) {
        StackTraceElement[] stack = error.getStackTrace();
        StackTraceElement frame = stack.length == 0 ? null : stack[0];
        for (StackTraceElement element : stack) {
            if (element.getClassName().startsWith("app.hushmessenger.")) { frame = element; break; }
        }
        String where = frame == null ? "unknown" : frame.getClassName().substring(frame.getClassName().lastIndexOf('.') + 1)
            + "." + frame.getMethodName() + (frame.getLineNumber() >= 0 ? ":" + frame.getLineNumber() : "");
        return error.getClass().getName() + " at " + where;
    }

    private static synchronized void recordHookError(String key, String failure) {
        long now = System.currentTimeMillis();
        hookErrors.put(key, failure + "|" + now);
        SharedPreferences prefs = preferences;
        if (prefs != null) {
            String build = patchedBuild(appContext);
            boolean olderBuild = build != null && !build.equals(prefs.getString(HOOK_ERRORS_BUILD, null));
            // A hook can fail on every screen draw, and two failures can take turns, so the saved copy changes at most
            // once a minute.
            String previous = olderBuild ? null : prefs.getString(HOOK_ERROR + key, null);
            if (previous == null || now - hookErrorTime(previous) >= 60_000 || now < hookErrorTime(previous)) {
                SharedPreferences.Editor edit = prefs.edit();
                // Failures an older build saved went with the update, so this build's first one starts the list again.
                if (olderBuild) {
                    for (String saved : prefs.getAll().keySet()) if (saved.startsWith(HOOK_ERROR)) edit.remove(saved);
                    edit.putString(HOOK_ERRORS_BUILD, build);
                }
                edit.putString(HOOK_ERROR + key, failure + "|" + now).apply();
            }
        }
    }

    /** The control's failure an earlier run saved, unless an older build saved it. */
    private static String savedHookError(SharedPreferences prefs, String key) {
        return savedHookErrorsCurrent(prefs) ? prefs.getString(HOOK_ERROR + key, null) : null;
    }

    /** Whether this patched build saved the failures. When the build can't be told, they're kept. */
    private static boolean savedHookErrorsCurrent(SharedPreferences prefs) {
        String build = patchedBuild(appContext);
        return build == null || build.equals(prefs.getString(HOOK_ERRORS_BUILD, null));
    }

    static long hookErrorTime(String record) {
        try {
            return Long.parseLong(record.substring(record.lastIndexOf('|') + 1));
        } catch (RuntimeException malformed) {
            return 0;
        }
    }

    /** When the control's hook last failed, this run or an earlier one, or 0 if it never did. */
    static long hookErrorAt(String key) {
        String record = hookErrors.get(key);
        SharedPreferences prefs = preferences;
        if (record == null && prefs != null) record = savedHookError(prefs, key);
        return record == null ? 0 : hookErrorTime(record);
    }

    /** Control key to its last failure record, with this run's failures over the saved ones. */
    static Map<String, String> lastHookErrors() {
        Map<String, String> errors = new java.util.TreeMap<>();
        SharedPreferences prefs = preferences;
        if (prefs != null && savedHookErrorsCurrent(prefs)) for (Map.Entry<String, ?> saved : prefs.getAll().entrySet()) {
            if (saved.getKey().startsWith(HOOK_ERROR) && saved.getValue() instanceof String)
                errors.put(saved.getKey().substring(HOOK_ERROR.length()), (String) saved.getValue());
        }
        errors.putAll(hookErrors);
        return errors;
    }

    public static boolean hideStories() { return enabled("stories"); }
    /** Asked each time the chat list would attach the Instants + button; true leaves it out. */
    public static boolean hideInstantsButton() { return enabled("instants_button"); }
    public static boolean hideFacebook() { return enabled("facebook"); }

    /** Under Hide Facebook shortcuts: leaves the Profile button on a chat's details page while the rest stays hidden. */
    static final String KEEP_FACEBOOK_PROFILE = "facebook_keep_profile";

    /** Asked by the gates that create only the chat details Profile button, and by the empty chat header's View profile. */
    public static boolean hideFacebookProfile() { return hideFacebook() && !preferences.getBoolean(KEEP_FACEBOOK_PROFILE, false); }

    /**
     * An empty chat's header builds its button row from a list of action constants, and View profile opens the person's
     * Facebook profile. Asked right after the row reads that list, this hands back a copy without View profile while the
     * Profile button is hidden, so the row draws no View profile button. Anything else comes back as it was.
     */
    public static List<?> withoutViewProfile(List<?> actions) {
        try {
            if (actions == null || !hideFacebookProfile()) return actions;
            List<Object> kept = new ArrayList<>(actions.size());
            for (Object action : actions) {
                if (!(action instanceof Enum && "VIEW_PROFILE".equals(((Enum<?>) action).name()))) kept.add(action);
            }
            return kept.size() == actions.size() ? actions : kept;
        } catch (RuntimeException error) {
            hookFailed("facebook", "Can't hide View profile on an empty chat", error);
            return actions;
        }
    }

    public static boolean hideMetaAi() { return enabled("meta_ai"); }

    /**
     * The @ suggestion list asks a cached plugin state before it adds the Meta AI or imagine row, and skips the row when
     * that state is Messenger's own disabled marker. With the switch on the state reads as that marker. The cache itself
     * isn't written, so Off, Pause and safe mode bring the rows back on the next keystroke.
     */
    public static Object hideMetaAiRow(Object state, Object disabled) {
        try {
            return hideMetaAi() ? disabled : state;
        } catch (RuntimeException error) {
            hookFailed("meta_ai", "Can't hide Meta AI in @ suggestions", error);
            return state;
        }
    }

    /**
     * 588's @ list renders ask a server flag before they build the imagine yourself row, and skip the row on no. They
     * ask this with that answer (non-zero for yes) first, so with the switch on the row isn't built, as for an account
     * without the feature.
     */
    public static boolean metaAiRowShown(int shown) {
        if (shown == 0) return false;
        try {
            return !hideMetaAi();
        } catch (RuntimeException error) {
            hookFailed("meta_ai", "Can't hide Meta AI in @ suggestions", error);
            return true;
        }
    }

    /**
     * The inbox search bar, and the search screen it opens, read "Ask Meta AI or search" when Messenger's Meta AI search
     * check is true. With the switch on the check reads false, the answer accounts without Meta AI in search get, so both
     * boxes show the plain hint.
     */
    public static boolean metaAiSearchHint(boolean original) {
        if (!original) return false;
        try {
            return !hideMetaAi();
        } catch (RuntimeException error) {
            hookFailed("meta_ai", "Can't change the search hint", error);
            return true;
        }
    }

    /** First answer this process gave for the Meta AI tab, or null before the bottom bar asked. */
    static volatile Boolean metaAiTab;

    /**
     * The bottom bar keeps the tab list it counted first, but checks each tab again when it draws, the way Messenger's own
     * kill switch never changes while it runs. So the tab keeps its first answer until a restart instead of following the
     * switch mid-session and leaving the bar and its list out of step.
     */
    public static boolean hideMetaAiTab() {
        Boolean hidden = metaAiTab;
        if (hidden != null) return hidden;
        // Started before the lock below, so nothing waits on HostScreens' startup lock while holding it.
        if (!HostScreens.started) HostScreens.initializeLate();
        // Its own lock, so two first askers can't get different answers if the switch flips between them.
        synchronized (META_AI_TAB) {
            if (metaAiTab == null) metaAiTab = hideMetaAi();
            return metaAiTab;
        }
    }

    private static final Object META_AI_TAB = new Object();

    /** Puts the People tab back in the bar on accounts where Messenger no longer builds it. */
    static final String SHOW_PEOPLE_TAB = "tab_people_show";
    /** Puts Messenger's own settings tab in the bar on accounts whose gate for it says no. */
    static final String SHOW_SETTINGS_TAB = "tab_settings_show";
    /** Puts Messenger's creation tab, the one Instants lives in, in the bar on accounts whose layout leaves it out. */
    static final String SHOW_INSTANTS_TAB = "tab_instants_show";
    /** Gives an account that gets the side menu Messenger's own Menu tab, the way it lays out accounts it gives the tab (#207). */
    static final String SHOW_MENU_TAB = "tab_menu_show";
    /**
     * Puts Messenger's own Search tab in the bar, the layout some accounts get from Meta's search icon test, and takes the
     * search bar off the top of the chat list (#435).
     */
    static final String SHOW_SEARCH_TAB = "tab_search_show";
    /** Bottom tabs with a switch of their own, held for the run like the Meta AI tab. */
    static final List<String> BOTTOM_TABS = Collections.unmodifiableList(Arrays.asList("tab_people", "tab_notifications", "tab_stories", "tab_instants", SHOW_PEOPLE_TAB, SHOW_SETTINGS_TAB, SHOW_INSTANTS_TAB, SHOW_MENU_TAB, SHOW_SEARCH_TAB));
    /** First answer this process gave for each of {@link #BOTTOM_TABS}, by key, once the bottom bar asked. */
    static final ConcurrentHashMap<String, Boolean> bottomTabs = new ConcurrentHashMap<>();

    public static boolean hidePeopleTab() { return hideBottomTab("tab_people"); }
    public static boolean hideNotificationsTab() { return hideBottomTab("tab_notifications"); }

    private static boolean hideBottomTab(String key) {
        boolean hidden = heldBottomTab(key);
        if (hidden) activeAt.put(key, System.currentTimeMillis());
        return hidden;
    }

    /**
     * Messenger's answer to whether this account gets the Menu tab instead of the side menu, as its check is about to hand
     * it back. Show Menu tab turns a no into a yes, held for the run like the other tabs, so the tab bar, the side menu and
     * the Menu screen all see the same layout until a restart. A yes from Messenger stays a yes. Asked before settings are
     * up, the answer stays Messenger's and nothing is held yet.
     */
    public static boolean menuTab(int stock) {
        if (stock != 0) return true;
        try {
            if (!HostScreens.started) HostScreens.initializeLate();
            if (preferences == null) return false;
            boolean shown = heldBottomTab(SHOW_MENU_TAB);
            if (shown) activeAt.put(SHOW_MENU_TAB, System.currentTimeMillis());
            return shown;
        } catch (Throwable error) {
            hookFailed(SHOW_MENU_TAB, "Can't show the Menu tab", error);
            return false;
        }
    }

    static boolean heldBottomTab(String key) {
        // putIfAbsent keeps whichever answer landed first, so two first askers can't get different answers. wouldUse runs
        // outside the map's lock because it can reach HostScreens.initializeLate, which takes a lock of its own.
        Boolean held = bottomTabs.get(key);
        if (held == null) {
            boolean answer = wouldUse(key);
            held = bottomTabs.putIfAbsent(key, answer);
            if (held == null) held = answer;
        }
        return held;
    }

    /**
     * Messenger's tab list for the bottom bar as it's built. The bar draws only the tabs whose gate let them in, but it
     * marks the open tab by its place in this full list, so a hidden tab ahead of it lit up its neighbor (with People
     * hidden, opening Notifications showed Menu as open). Dropping the hidden tabs here keeps the two in step; every other
     * tab and its order stay as Messenger built them. Show People tab puts People back right after Chats when the server
     * left it out, unless Hide People tab is on too, Show settings tab puts Messenger's settings tab at the end, Show Menu
     * tab puts Menu ahead of it when Messenger's builder still left Menu out, Show Instants tab puts Instants in the
     * middle once the others have had their say, unless Hide Instants tab is on too, and Show Search tab puts Search last,
     * ahead of Menu and the settings tab, the way Messenger's own builder does.
     */
    public static <T> List<T> visibleTabs(List<T> tabs) {
        try {
            List<T> kept = new ArrayList<>(tabs.size() + 5);
            boolean hasPeople = false, hasSettings = false, hasInstants = false, hasMenu = false, hasSearch = false;
            for (T tab : tabs) {
                String name = tab instanceof Enum ? ((Enum<?>) tab).name() : null;
                if ("PEOPLE".equals(name)) hasPeople = true;
                else if (SETTINGS_TAB.equals(name)) hasSettings = true;
                else if (INSTANTS_TAB.equals(name)) hasInstants = true;
                else if (MENU_TAB.equals(name)) hasMenu = true;
                else if (SEARCH_TAB.equals(name)) hasSearch = true;
                String key = name == null ? null : barTabKey(name);
                if (key == null || !("meta_ai".equals(key) ? hideMetaAiTab() : hideBottomTab(key))) kept.add(tab);
            }
            boolean added = !hasPeople && heldBottomTab(SHOW_PEOPLE_TAB) && !heldBottomTab("tab_people") && addPeopleTab(kept);
            if (added) activeAt.put(SHOW_PEOPLE_TAB, System.currentTimeMillis());
            if (!hasSettings && heldBottomTab(SHOW_SETTINGS_TAB) && addSettingsTab(kept)) {
                activeAt.put(SHOW_SETTINGS_TAB, System.currentTimeMillis());
                added = true;
            }
            // Messenger's own builder adds Menu once the check says yes, except on accounts whose settings tab takes its place.
            if (!hasMenu && heldBottomTab(SHOW_MENU_TAB) && addMenuTab(kept)) {
                activeAt.put(SHOW_MENU_TAB, System.currentTimeMillis());
                added = true;
            }
            if (!hasInstants && heldBottomTab(SHOW_INSTANTS_TAB) && !heldBottomTab("tab_instants") && addInstantsTab(kept)) {
                activeAt.put(SHOW_INSTANTS_TAB, System.currentTimeMillis());
                added = true;
            }
            // Messenger's builder adds Search after Instants, so Search doesn't move where Instants lands.
            if (!hasSearch && heldBottomTab(SHOW_SEARCH_TAB) && addSearchTab(kept)) {
                activeAt.put(SHOW_SEARCH_TAB, System.currentTimeMillis());
                added = true;
            }
            return added || kept.size() != tabs.size() ? kept : tabs;
        } catch (RuntimeException error) {
            // The one list serves every tab switch, so the failure goes on each switch that's on, never on one that's off.
            boolean blamed = false;
            for (String control : TAB_CONTROLS) {
                if (wouldUse(control)) { hookFailed(control, "Can't line up the tab bar", error); blamed = true; }
            }
            if (!blamed) android.util.Log.e("HushMessenger", "Can't line up the tab bar", error);
            return tabs;
        }
    }

    /**
     * Puts the People constant of the list's own tab enum right after Chats. False, with the list untouched, when the list
     * has no Chats tab to stand next to or the enum has no People constant.
     */
    private static <T> boolean addPeopleTab(List<T> tabs) {
        for (int i = 0; i < tabs.size(); i++) {
            T tab = tabs.get(i);
            if (!(tab instanceof Enum) || !"INBOX".equals(((Enum<?>) tab).name())) continue;
            for (Object constant : ((Enum<?>) tab).getDeclaringClass().getEnumConstants()) {
                if (!"PEOPLE".equals(((Enum<?>) constant).name())) continue;
                @SuppressWarnings("unchecked") T people = (T) constant;
                tabs.add(i + 1, people);
                return true;
            }
            break;
        }
        hookFailed(SHOW_PEOPLE_TAB, "Can't find the People tab", new IllegalStateException("no INBOX and PEOPLE tabs"));
        return false;
    }

    /** Messenger's own name for the settings tab in its bottom-bar tab enum, the one that carries the account picture. */
    static final String SETTINGS_TAB = "ME_SETTING";

    /**
     * Puts the settings constant of the list's own tab enum at the end, where Messenger puts it on the accounts its own
     * gate lets it through for. False, with the list untouched, when the list holds no tab of that enum or the enum has no
     * settings constant.
     */
    private static <T> boolean addSettingsTab(List<T> tabs) {
        for (T tab : tabs) {
            if (!(tab instanceof Enum)) continue;
            for (Object constant : ((Enum<?>) tab).getDeclaringClass().getEnumConstants()) {
                if (!SETTINGS_TAB.equals(((Enum<?>) constant).name())) continue;
                @SuppressWarnings("unchecked") T settings = (T) constant;
                tabs.add(settings);
                return true;
            }
            break;
        }
        hookFailed(SHOW_SETTINGS_TAB, "Can't find the settings tab", new IllegalStateException("no " + SETTINGS_TAB + " tab"));
        return false;
    }

    /** Messenger's own name for the Menu tab in its bottom-bar tab enum. */
    static final String MENU_TAB = "MORE";

    /**
     * Puts the Menu constant of the list's own tab enum at the end, or right ahead of the settings tab when the bar has
     * one, so the tab with the account picture stays last. False, with the list untouched, when the list holds no tab of
     * that enum or the enum has no Menu constant.
     */
    private static <T> boolean addMenuTab(List<T> tabs) {
        for (T tab : tabs) {
            if (!(tab instanceof Enum)) continue;
            for (Object constant : ((Enum<?>) tab).getDeclaringClass().getEnumConstants()) {
                if (!MENU_TAB.equals(((Enum<?>) constant).name())) continue;
                @SuppressWarnings("unchecked") T menu = (T) constant;
                int at = tabs.size();
                for (int i = 0; i < tabs.size(); i++) {
                    T held = tabs.get(i);
                    if (held instanceof Enum && SETTINGS_TAB.equals(((Enum<?>) held).name())) { at = i; break; }
                }
                tabs.add(at, menu);
                return true;
            }
            break;
        }
        hookFailed(SHOW_MENU_TAB, "Can't find the Menu tab", new IllegalStateException("no " + MENU_TAB + " tab"));
        return false;
    }

    /** Messenger's own name for the tab Instants lives in, in its bottom-bar tab enum. */
    static final String INSTANTS_TAB = "CREATION";

    /**
     * Puts the creation constant of the list's own tab enum in the middle of the bar. Messenger's own layouts with that tab
     * put it third, after Chats and one more tab (Chats, Meta AI, Instants, Notifications, or Chats, Friends, Instants,
     * Meta AI, Notifications), and the middle gives that place on both. False, with the list untouched, when the list
     * holds no tab of that enum or the enum has no creation constant.
     */
    private static <T> boolean addInstantsTab(List<T> tabs) {
        for (T tab : tabs) {
            if (!(tab instanceof Enum)) continue;
            for (Object constant : ((Enum<?>) tab).getDeclaringClass().getEnumConstants()) {
                if (!INSTANTS_TAB.equals(((Enum<?>) constant).name())) continue;
                @SuppressWarnings("unchecked") T instants = (T) constant;
                tabs.add((tabs.size() + 1) / 2, instants);
                return true;
            }
            break;
        }
        hookFailed(SHOW_INSTANTS_TAB, "Can't find the Instants tab", new IllegalStateException("no " + INSTANTS_TAB + " tab"));
        return false;
    }

    /**
     * Messenger's own name for the Search tab in its bottom-bar tab enum. Its button opens Messenger's search screen and
     * the tab itself never opens, so a swipe or a slide along the bar steps over it.
     */
    static final String SEARCH_TAB = "SEARCH";

    /**
     * Puts the Search constant of the list's own tab enum right ahead of the first Menu or settings tab, or at the end
     * when the bar has neither, where Messenger's builder puts it for the accounts Meta's test gives the tab. False, with
     * the list untouched, when the list holds no tab of that enum or the enum has no Search constant.
     */
    private static <T> boolean addSearchTab(List<T> tabs) {
        for (T tab : tabs) {
            if (!(tab instanceof Enum)) continue;
            for (Object constant : ((Enum<?>) tab).getDeclaringClass().getEnumConstants()) {
                if (!SEARCH_TAB.equals(((Enum<?>) constant).name())) continue;
                @SuppressWarnings("unchecked") T search = (T) constant;
                int at = tabs.size();
                for (int i = 0; i < tabs.size(); i++) {
                    T held = tabs.get(i);
                    String name = held instanceof Enum ? ((Enum<?>) held).name() : null;
                    if (MENU_TAB.equals(name) || SETTINGS_TAB.equals(name)) { at = i; break; }
                }
                tabs.add(at, search);
                return true;
            }
            break;
        }
        hookFailed(SHOW_SEARCH_TAB, "Can't find the Search tab", new IllegalStateException("no " + SEARCH_TAB + " tab"));
        return false;
    }

    /** Whether [tab] is Messenger's Search tab, whose button opens the search screen instead of a page. */
    static boolean opensSearch(Object tab) {
        return tab instanceof Enum && SEARCH_TAB.equals(((Enum<?>) tab).name());
    }

    /** Every switch that changes the bottom bar's tabs, so each one's list goes through {@link #visibleTabs}. */
    static final List<String> TAB_CONTROLS = Collections.unmodifiableList(Arrays.asList("tab_people", "tab_notifications", "tab_stories", "tab_instants", "meta_ai", SHOW_PEOPLE_TAB, SHOW_SETTINGS_TAB, SHOW_INSTANTS_TAB, SHOW_MENU_TAB, SHOW_SEARCH_TAB));

    /**
     * The switch that hides a bottom tab, by the tab's constant in Messenger's tab enum, or null for a tab with none. MUSE
     * is the AI agent tab some accounts get in Meta AI's place, so Hide Meta AI takes it too. MONTAGE is the Stories tab,
     * and CREATION the Instants tab some accounts get in the middle of the bar (#383).
     */
    static String barTabKey(String name) {
        switch (name) {
            case "PEOPLE": return "tab_people";
            case "JEWEL": return "tab_notifications";
            case "MONTAGE": return "tab_stories";
            case "CREATION": return "tab_instants";
            case "AI":
            case "MUSE": return "meta_ai";
            default: return null;
        }
    }

    static final String TAB_BADGES = "tab_badges";
    /**
     * Under Hide tab badges: each badge's Keep switch, by the tab id Messenger's bottom bar asks its badge for. The
     * Facebook button at the top of Chats goes by "facebook". Menu is the "more" tab; "me_setting" never has a badge.
     */
    static final Map<String, String> KEEP_BADGES;
    static {
        Map<String, String> keep = new LinkedHashMap<>();
        keep.put("inbox", "tab_badges_keep_chats");
        keep.put("people", "tab_badges_keep_people");
        keep.put("jewel", "tab_badges_keep_notifications");
        keep.put("more", "tab_badges_keep_menu");
        keep.put("facebook", "tab_badges_keep_facebook");
        KEEP_BADGES = Collections.unmodifiableMap(keep);
    }

    /** Switches shown under a control's row, by the control that has to be in the bundle for them to mean anything. */
    static final Map<String, String> SUB_SWITCHES;
    static {
        Map<String, String> owners = new LinkedHashMap<>();
        owners.put(BUBBLE_CHAT_HEADS, "bubbles");
        owners.put(KEEP_FACEBOOK_PROFILE, "facebook");
        owners.put(Settings.AVATAR_ROUNDED, Settings.AVATAR_SHAPE);
        for (String keep : KEEP_BADGES.values()) owners.put(keep, TAB_BADGES);
        owners.put(QuietCalls.CHOSEN_ONLY, QuietCalls.KEY);
        owners.put(QuietMode.DAILY, QuietMode.KEY);
        owners.put(CameraActivity.ASK, CameraActivity.KEY);
        owners.put(MessageLog.SAVE_EXPIRING, MessageLog.KEY);
        owners.put(MessageLog.KEEP_VOICE, MessageLog.KEY);
        owners.put(MessageLog.KEEP_PHOTOS, MessageLog.KEY);
        owners.put(MessageLog.KEEP_VIDEOS, MessageLog.KEY);
        owners.put(QuietChats.KEY, MessageLog.KEY);
        owners.put(MessageLogSent.KEY, MessageLog.KEY);
        owners.put(MessageLogButton.KEY, MessageLog.KEY);
        owners.put(MessageLogButton.MENU_KEY, MessageLog.KEY);
        owners.put(MessageLogButton.CHAT_KEY, MessageLog.KEY);
        owners.put(HomeHeader.CENTER, HomeHeader.KEY);
        owners.put(StoryEye.KEY, StoryEye.OWNER);
        owners.put(CallRecordings.HIDE_BUTTONS, CallRecording.KEY);
        owners.put(CallRecordings.FOLD_BUTTONS, CallRecording.KEY);
        owners.put(CallRecordings.VIDEO, CallRecording.KEY);
        owners.put(CallRecordings.LISTS, CallRecording.KEY);
        owners.put(CallRecordings.HEVC, CallRecording.KEY);
        owners.put(CallCaptions.SPEAK, CallCaptions.KEY);
        owners.put(CallCaptions.DUCK, CallCaptions.KEY);
        owners.put(ViewOnceSave.KEY, "allow_screenshot");
        owners.put(FloatingMenu.KEY, MenuBlur.KEY);
        owners.put(Settings.HIDE_DELIVERED, "hide_read_receipts");
        owners.put(Settings.KEEP_SEEN_REPLY, "hide_read_receipts");
        owners.put(Settings.KEEP_SEEN_REACT, "hide_read_receipts");
        owners.put(ChatJump.PAGES, ChatJump.KEY);
        owners.put(InvisibleButtonsPick.KEY, InvisibleButtons.KEY);
        owners.put(TabSlide.KEY, TabSwipe.KEY);
        owners.put(TabFollow.KEY, TabSwipe.KEY);
        owners.put(LocalPins.SORT, LocalPins.KEY);
        owners.put(ExactTime.FULL, ExactTime.KEY);
        owners.put(FolderChips.KEY, ChatFolders.KEY);
        owners.put(ChatTags.IN_PLACE, ChatTags.KEY);
        owners.put(ChatTags.AS_FOLDERS, ChatTags.KEY);
        owners.put(InstantGalleryButton.KEY, InstantGallery.KEY);
        SUB_SWITCHES = Collections.unmodifiableMap(owners);
    }

    /** The badges hidden this run, by the tab ids KEEP_BADGES lists, or null before Messenger asked for one. */
    static volatile Set<String> hiddenBadges;
    private static final Object HIDDEN_BADGES = new Object();

    /** The badges the saved switches, Pause and safe mode hide now. */
    static Set<String> badgesToHide() {
        if (!wouldUse(TAB_BADGES)) return Collections.emptySet();
        SharedPreferences prefs = preferences;
        Set<String> hidden = new HashSet<>();
        for (Map.Entry<String, String> badge : KEEP_BADGES.entrySet())
            if (!prefs.getBoolean(badge.getValue(), false)) hidden.add(badge.getKey());
        return Collections.unmodifiableSet(hidden);
    }

    /**
     * Messenger's bottom bar and the Facebook button take a badge controller as they're built and keep listening to it,
     * so a badge doesn't come back or go away mid-run. Every asker gets the first answer until a restart, like the tabs.
     */
    private static Set<String> hiddenBadges() {
        Set<String> held = hiddenBadges;
        if (held != null) return held;
        if (!HostScreens.started) HostScreens.initializeLate();
        synchronized (HIDDEN_BADGES) {
            if (hiddenBadges == null) hiddenBadges = badgesToHide();
            return hiddenBadges;
        }
    }

    /**
     * Asked by the bottom bar for each tab's badge controller. True hands the tab the controller Messenger itself uses for
     * a tab whose badge is turned off, so the tab shows no dot or count and opens as usual.
     */
    public static boolean hideTabBadge(String tab) {
        try {
            if (tab == null || !hiddenBadges().contains(tab)) return false;
            activeAt.put(TAB_BADGES, System.currentTimeMillis());
            return true;
        } catch (RuntimeException error) {
            hookFailed(TAB_BADGES, "Can't hide a tab badge", error);
            return false;
        }
    }

    /** Whether the Facebook button at the top of Chats gets its badge. Without one Messenger draws the plain button. */
    public static boolean facebookButtonBadge(boolean original) {
        return original && !hideTabBadge("facebook");
    }

    /** Takes the words off the tabs at the bottom and leaves the icons on their own. */
    static final String HIDE_TAB_LABELS = "hide_tab_labels";

    /**
     * Asked once per tab as the bar builds its descriptions. True puts an empty title where the tab's word goes, so the
     * bar draws the icon alone. The content description is left as Messenger wrote it, so TalkBack still names the tab.
     */
    public static boolean hideTabLabels() {
        try {
            if (!enabled(HIDE_TAB_LABELS)) return false;
            activeAt.put(HIDE_TAB_LABELS, System.currentTimeMillis());
            return true;
        } catch (RuntimeException error) {
            hookFailed(HIDE_TAB_LABELS, "Can't hide a tab label", error);
            return false;
        }
    }

    /** First answer this process gave for the emoji drawer, or null before Messenger asked. */
    static volatile Boolean oldEmojiDrawer;
    private static final Object EMOJI_DRAWER = new Object();

    /**
     * Messenger reads its redesigned emoji drawer flag in each part of the drawer as it builds it, and the parts have to
     * agree, the way Meta's server flag never changes while Messenger runs. So the first answer holds until a restart,
     * and a switch, Pause or safe-mode change can't leave half the drawer redesigned. This only ever turns a yes into a no.
     */
    public static boolean redesignedEmojiDrawer(boolean original) {
        // Without the redesign there's nothing to hold, so the settings row doesn't wait for a restart that changes nothing.
        if (!original) return false;
        Boolean old = oldEmojiDrawer;
        if (old == null) {
            if (!HostScreens.started) HostScreens.initializeLate();
            synchronized (EMOJI_DRAWER) {
                if (oldEmojiDrawer == null) oldEmojiDrawer = wouldUse("emoji_drawer");
                old = oldEmojiDrawer;
            }
        }
        if (!old) return true;
        activeAt.put("emoji_drawer", System.currentTimeMillis());
        return false;
    }

    static final String SEARCH_BAR = "inbox_search_bar";
    /** First answer this process gave for the chat list's search bar, or null before Messenger asked. */
    static volatile Boolean keptSearchBar;
    private static final Object SEARCH_BAR_LOCK = new Object();

    /**
     * Messenger reads Meta's search icon test in each part of the chat list it builds: the search icon, the search bar
     * above the list and the list's padding. The parts have to agree, so the first answer holds until a restart, like
     * the emoji drawer's. Messenger's own check runs first. Keep the search bar only ever turns a yes into a no, and Show
     * Search tab only ever turns a no into a yes, which takes the bar off the top of the chat list the way Messenger does
     * for the accounts whose Search sits in the bar at the bottom. With both on, the bar stays and the tab shows too.
     */
    public static boolean inboxSearchIcon(Object config, long flag) {
        return searchIcon(searchIconFlag(config, flag));
    }

    /** The search icon answer Messenger gets, given its own. */
    static boolean searchIcon(boolean original) {
        boolean tab = !original && searchTab();
        // Without the icon or the tab there's nothing to hold, so the settings row doesn't wait for a restart that changes nothing.
        if (!original && !tab) return false;
        Boolean kept = keptSearchBar;
        if (kept == null) {
            if (!HostScreens.started) HostScreens.initializeLate();
            synchronized (SEARCH_BAR_LOCK) {
                if (keptSearchBar == null) keptSearchBar = wouldUse(SEARCH_BAR);
                kept = keptSearchBar;
            }
        }
        if (kept) {
            // Messenger's own no needs no keeping, so only a yes turned into a no counts as a use.
            if (original) activeAt.put(SEARCH_BAR, System.currentTimeMillis());
            return false;
        }
        if (tab) activeAt.put(SHOW_SEARCH_TAB, System.currentTimeMillis());
        return true;
    }

    /** Show Search tab's answer for the run, the same one the tab list holds. False before settings are up, with nothing held. */
    private static boolean searchTab() {
        if (!HostScreens.started) HostScreens.initializeLate();
        return preferences != null && heldBottomTab(SHOW_SEARCH_TAB);
    }

    /** Messenger's own check of a server flag. The patch writes its body with this build's check. */
    static boolean searchIconFlag(Object config, long flag) { return false; }

    static final String LANDSCAPE = "landscape";
    /** First answer this process gave for landscape, or null before Messenger asked. */
    static volatile Boolean landscape;
    private static final Object LANDSCAPE_LOCK = new Object();
    /** Screens that opt into Messenger's portrait lock and stay upright anyway: the Quicksnap camera and the backup QR scanner. */
    private static final Set<String> UPRIGHT_SCREENS = Set.of(
            "com.facebook.messaging.quicksnap.QuicksnapActivity",
            "com.facebook.messaging.encryptedbackups.networkverification.qrcode.scanqrcode.scanner.NetworkVerificationQrCodeScannerActivity");

    /**
     * Every screen is locked or not as it's created, so a switch, Pause or safe-mode change mid-run would leave some
     * screens turning and some not. The first answer holds until a restart.
     */
    private static boolean landscapeHeld() {
        Boolean held = landscape;
        if (held == null) {
            if (!HostScreens.started) HostScreens.initializeLate();
            synchronized (LANDSCAPE_LOCK) {
                if (landscape == null) landscape = wouldUse(LANDSCAPE);
                held = landscape;
            }
        }
        if (held) activeAt.put(LANDSCAPE, System.currentTimeMillis());
        return held;
    }

    static boolean keepsUpright(String screen) {
        return UPRIGHT_SCREENS.contains(screen);
    }

    /**
     * Messenger's answer to whether a screen locks to portrait, as it's created and on each orientation change it asks
     * for later. With landscape on, a yes becomes a no, except on the cameras. A no stays a no, so a phone whose server
     * flag is off sees nothing change and the settings row doesn't wait for a restart.
     */
    public static boolean portraitLock(boolean original, android.app.Activity screen) {
        if (!original) return false;
        try {
            if (screen != null && keepsUpright(screen.getClass().getName())) return true;
            return !landscapeHeld();
        } catch (RuntimeException error) {
            hookFailed(LANDSCAPE, "Can't let Messenger turn sideways", error);
            return true;
        }
    }

    /**
     * The orientation a photo or video viewer puts back as it closes. With landscape on, portrait becomes unlocked, the
     * way it is with Meta's flag off. Every other orientation passes through.
     */
    public static int mediaOrientation(int requested) {
        if (requested != android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) return requested;
        try {
            return landscapeHeld() ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED : requested;
        } catch (RuntimeException error) {
            hookFailed(LANDSCAPE, "Can't keep a viewer from locking portrait", error);
            return requested;
        }
    }

    /**
     * The answer a control that holds its first answer for the run is still giving, when the saved switch, Pause or
     * safe mode now says otherwise. Null when the control doesn't hold one, Messenger hasn't asked yet, or they agree.
     */
    static Boolean heldUntilRestart(String key) {
        if (TAB_BADGES.equals(key)) {
            Set<String> badges = hiddenBadges;
            if (badges == null) return null;
            Set<String> now = badgesToHide();
            // Still hiding what a restart would show again reads as held on; any other change is waiting to take effect.
            return badges.equals(now) ? null : !badges.isEmpty() && now.isEmpty();
        }
        if (AVATAR_SHAPE.equals(key)) {
            int shape = avatarShape, now = avatarShapeNow();
            // Square to rounded and back takes effect after a restart; only going back to circles stays in effect.
            return shape < 0 || shape == now ? null : now == AVATAR_CIRCLE;
        }
        // Record calls and Live captions share the one audio choice native makes per run.
        if (CallRecording.KEY.equals(key) || CallCaptions.KEY.equals(key)) return CallRecording.heldPlayout(key);
        if (TabSwipe.KEY.equals(key)) {
            // The frame asks on every touch, so only a home screen built before the switch went on waits for a restart.
            Boolean swiping = tabSwiping;
            return swiping == null || swiping || !wouldUse(key) ? null : false;
        }
        Boolean held = "meta_ai".equals(key) ? metaAiTab : "emoji_drawer".equals(key) ? oldEmojiDrawer
            : SEARCH_BAR.equals(key) ? keptSearchBar : LANDSCAPE.equals(key) ? landscape : OwnFont.KEY.equals(key) ? customFont
            : FLOATING_TAB_BAR.equals(key) ? floatingBar : TAB_BAR_SCROLL_AWAY.equals(key) ? scrollAwayBar
            : BOTTOM_TABS.contains(key) ? bottomTabs.get(key) : BubbleCorners.KEYS.contains(key) ? BubbleCorners.held.get(key)
            : PluginGate.held.get(key);
        return held == null || held == wouldUse(key) ? null : held;
    }

    /**
     * The mode Messenger asks its emoji and sticker tray for after each edit in the composer, right before the tray hears
     * it. With the switch on, the sticker search mode becomes the plain emoji mode, so typing keeps the tray on emoji.
     * Every other mode, and every mode while the switch is off, paused or in safe mode, passes through unchanged.
     */
    public static String emojiSearchMode(String original) {
        if (!"expression_search".equals(original)) return original;
        try {
            return enabled("emoji_search") ? "expression" : original;
        } catch (RuntimeException error) {
            hookFailed("emoji_search", "Can't keep emoji search on emoji", error);
            return original;
        }
    }

    public static boolean showSubtabs(boolean original) { return original && !enabled("subtabs"); }
    public static boolean hidePeopleSection(boolean original) { return original || enabled("people"); }
    public static boolean keepPeopleSection(boolean original) { return original && !enabled("people"); }
    public static boolean suppressTyping() { return enabled("typing"); }
    /**
     * Every analytics upload service, job and retry asks this as it starts, so a change applies to the next upload. A
     * skipped start also trims the batches that pile up with no upload to delete them (#427).
     */
    public static boolean stopAnalyticsUploads() {
        boolean stop = enabled("analytics_uploads");
        if (stop) AnalyticsStore.trimSoon(appContext);
        return stop;
    }
    /** The extra holding the Messenger that the analytics logger's upload starter waits on. */
    static final String UPLOAD_STARTER = "_messenger";
    /**
     * Run before a skipped upload service start stops. The logger that starts the service holds a wakelock for up to 90
     * seconds and keeps a handler until the service sends one empty message back, which Messenger's own service does as
     * soon as it holds its own wakelock. Without this answer every skipped start kept the phone awake for the full 90
     * seconds (#37). A start from an alarm carries no starter, so it has nothing to answer.
     */
    public static void releaseUploadStarter(android.content.Intent intent) {
        if (intent == null) return;
        try {
            android.os.Bundle extras = intent.getExtras();
            Object starter = extras == null ? null : extras.get(UPLOAD_STARTER);
            if (starter instanceof android.os.Messenger) ((android.os.Messenger) starter).send(android.os.Message.obtain());
        } catch (android.os.DeadObjectException gone) {
            // The starter's process has died, and its wakelock went with it.
        } catch (android.os.RemoteException | RuntimeException error) {
            hookFailed("analytics_uploads", "Couldn't answer the analytics upload starter", error);
        }
    }
    /** Asked each time the ad attribution job runs, before it reads the Advertising ID; true skips that run. */
    public static boolean stopAttributionUploads() { return enabled("attribution_uploads"); }
    /** Asked before the inbox visibility event and the ad deep link's entry event are logged; true drops that one event. */
    public static boolean stopAdEvents() { return enabled("ad_events"); }

    static final String DWELL_TRACKING = "dwell_tracking";
    /**
     * Messenger's own yes or no on filing an attention report (and, on a build that still makes one, on copying its
     * timestamps onto the journey log), answered no while the switch is on. The session's own bookkeeping and map cleanup run either way, and a failure
     * here hands back the answer Messenger gave.
     */
    public static boolean dwellLogged(boolean would) {
        try {
            return would && !enabled(DWELL_TRACKING);
        } catch (RuntimeException error) {
            hookFailed(DWELL_TRACKING, "Can't drop the attention report", error);
            return would;
        }
    }

    /**
     * Asked as a link is about to open, with the screen it was tapped on and the link itself. True means Hush has it
     * playing in the chat and Messenger's opener stops there. Everything else, a link that isn't a video page and any
     * failure included, answers false and the link opens the way it always did, so a tap is never swallowed.
     */
    public static boolean playVideoLink(android.content.Context context, android.net.Uri link) {
        try {
            return enabled(LinkPlayer.KEY) && LinkPlayer.play(context, link);
        } catch (RuntimeException | LinkageError error) {
            hookFailedPrivately(LinkPlayer.KEY, "Can't play that link in the chat", error);
            return false;
        }
    }

    static final String MQTT_TELEMETRY = "mqtt_telemetry";
    /** The topics Messenger publishes its own connection logging on. Messages, typing and presence use other topics. */
    static final Set<String> MQTT_TELEMETRY_TOPICS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("/mqtt_health_stats", "/fbns_exp_logging")));
    /**
     * Asked before every publish on Messenger's MQTT connection. True drops a logging publish as if the connection were
     * down, which the health report's senders shrug off. Every other topic, and every topic while the switch is off,
     * goes out as before. A failure here sends the publish, since this sits in front of every message too.
     */
    public static boolean dropMqttPublish(String topic) {
        try {
            return topic != null && MQTT_TELEMETRY_TOPICS.contains(topic) && enabled(MQTT_TELEMETRY);
        } catch (RuntimeException error) {
            hookFailed(MQTT_TELEMETRY, "Can't check an MQTT publish", error);
            return false;
        }
    }
    /**
     * Messenger's config can make the keepalive send the health report instead of a plain ping. With the switch on the
     * keepalive keeps to the plain ping, so the connection stays up without the report.
     */
    public static boolean mqttHealthKeepalive(boolean healthReport) {
        try {
            return healthReport && !enabled(MQTT_TELEMETRY);
        } catch (RuntimeException error) {
            hookFailed(MQTT_TELEMETRY, "Can't check the MQTT keepalive", error);
            return healthReport;
        }
    }
    /**
     * Asked each time Messenger is about to queue its foreground location task, the one that requests a location and
     * starts its Wi-Fi and Bluetooth scans. True keeps the task from being queued.
     */
    public static boolean stopNearbyScans() { return enabled("nearby_scans"); }

    /**
     * Asked when Messenger is about to list the installed apps to find other Meta apps, and when it's about to ask them
     * for their family device ID. True gives it an empty list and skips the request.
     */
    public static boolean stopPhoneIdSync() { return enabled("phone_id_sync"); }

    /** Skip passkey sign-in, which answers the credential providers' availability check with a no. */
    static final String PASSKEY_LOGIN = "passkey_login";

    /**
     * Asked by each of the credential providers the sign-in reaches passkeys through, when something wants to know
     * whether this phone has a credential manager to ask. True answers no, which leaves the sign-in with no passkey to
     * offer and sends it down the route it takes for an account that has none.
     */
    public static boolean skipPasskeySignIn() { return enabled(PASSKEY_LOGIN); }

    /**
     * Asked when a story card ends on its own, from its timer, its video or a failed load, just before Messenger moves to
     * the next card. True keeps the card on screen. Taps and swipes never ask.
     */
    public static boolean holdStoryAtEnd() { return enabled("story_hold"); }

    /**
     * Asked with each of Meta's answers when a chat is pressed and held in the chat list: whether to open Messenger's
     * preview, and for an encrypted chat whether its preview is allowed. True opens the preview. Off, Pause and safe mode
     * keep Meta's answer.
     */
    public static boolean chatPreview(boolean stock) { return enabled("chat_preview") || stock; }

    /**
     * Asked with Meta's answer, non-zero for yes, wherever the chat list asks one of the two flags that hold the
     * preview back until a chat has opened since Messenger started. False lets the first long press after a restart
     * open the preview too. Off, Pause and safe mode keep Meta's answer.
     */
    public static boolean chatPreviewCold(int stock) { return !enabled("chat_preview") && stock != 0; }

    private static volatile boolean chatPreviewPressLogged;

    /**
     * Asked with Meta's answer, non-zero for yes, wherever the chat list asks the flag that keeps a press from readying
     * the preview: the press tracker's check on touch-down and the press lambda that readies it. False lets the press
     * ready the preview and start loading the chat, so the first long press on a chat opens its preview too (#294).
     * Off, Pause and safe mode keep Meta's answer.
     */
    public static boolean chatPreviewPress(int stock) {
        if (stock == 0 || !enabled("chat_preview")) return stock != 0;
        if (!chatPreviewPressLogged) {
            chatPreviewPressLogged = true;
            android.util.Log.i("HushMessenger", "chat_preview: Messenger held back readying the preview on a press, let through");
        }
        return false;
    }

    /**
     * Asked with Meta's answer wherever one of the chat list's four typing plugins reads its flag: the inbox loader,
     * the store, the teardown and the thread snippet. True runs them all, so a chat in the list says typing while the
     * other person types. Off, Pause and safe mode keep Meta's answer, which is no on the builds we patch.
     */
    public static boolean inboxTyping(boolean stock) { return enabled("inbox_typing") || stock; }

    /**
     * Asked with Meta's answer wherever Messenger reads the flag that picks its redrawn icon set (#386): both icon
     * lookups, the tab bar, the colors that go with the new icons, and the getter Redex kept for the other callers.
     * False keeps the icons people know. Off, Pause and safe mode keep Meta's answer.
     */
    public static boolean redrawnIcons(boolean stock) { return stock && !enabled("keep_old_icons"); }

    /**
     * Asked by the composer's send when something is attached, with the words that were typed. True sends those words
     * first, as their own message, and the attachment goes out under them with no caption. Nothing typed means false,
     * so a plain photo send is untouched, and so are Off, Pause and safe mode.
     */
    public static boolean captionBeforeMedia(String typed) {
        return typed != null && !typed.trim().isEmpty() && enabled("media_caption");
    }

    /**
     * Asked when a call starts ringing, before Messenger decides to ring and vibrate, and again for the call's
     * notification. True takes Messenger's own ringtone-off path and posts the notification without the pop-up. With
     * Only chosen chats on, only a call from a chosen chat gets true.
     */
    public static boolean quietIncomingCalls() {
        return (QuietCalls.chosen() && enabled(QuietCalls.KEY)) || QuietMode.call();
    }

    /** What Android tells an app that can't see the phone's location about the Wi-Fi network it's on. */
    static final String HIDDEN_WIFI_NAME = "<unknown ssid>";
    static final String HIDDEN_WIFI_BSSID = "02:00:00:00:00:00";

    /**
     * Asked each time Messenger reads the name of the Wi-Fi network the phone is connected to. With Stop nearby scans on
     * it gets Android's answer for an app without location access. No name stays no name.
     */
    public static String wifiName(String name) { return hideWifi(name, HIDDEN_WIFI_NAME); }

    /** The same for the network's BSSID, the access point's hardware address, which can place the phone on a map. */
    public static String wifiBssid(String bssid) { return hideWifi(bssid, HIDDEN_WIFI_BSSID); }

    private static String hideWifi(String value, String hidden) {
        if (value == null) return null;
        try {
            return enabled("nearby_scans") ? hidden : value;
        } catch (RuntimeException error) {
            hookFailed("nearby_scans", "Can't check Stop nearby scans", error);
            return value;
        }
    }

    static final String PINNED_CHATS = "pinned_chats";
    /** How many chats can be pinned with the switch on. Messenger's own limit is three. */
    static final int PINNED_CHAT_LIMIT = 20;
    /**
     * Asked each time Messenger reads how many chats can be pinned. With the switch on the answer is 20, or Messenger's
     * own number if that's ever higher. Off, Pause and safe mode give Messenger's number back.
     */
    public static int pinnedChatLimit(int stock) {
        try {
            return enabled(PINNED_CHATS) ? Math.max(stock, PINNED_CHAT_LIMIT) : stock;
        } catch (RuntimeException error) {
            hookFailed(PINNED_CHATS, "Can't check the pinned chat limit", error);
            return stock;
        }
    }
    static final String HIDDEN_CHATS = "hidden_chats";
    /** Asked each time a chat's swipe up for disappearing messages could start; true keeps the gesture from starting. */
    public static boolean blockDisappearingSwipe() { return enabled("disappearing_swipe"); }
    /** Asked each time a chat looks for a photo or video taken just before it opened; true shows no card for it. */
    public static boolean hideRecentMedia() { return enabled("recent_media"); }
    /**
     * The gallery in the message box asks whether to offer View once, handing in the answer Messenger's own capability
     * vector gave. True offers it. Off, Pause and safe mode give Messenger's answer back, so the toggle shows up exactly
     * where it always did.
     */
    public static boolean viewOnceOffered(boolean offered) { return offered || enabled("view_once_anywhere"); }
    static final String SHARE_STORY = "share_story";
    /** The Send to list's more-ways-to-share loader asks whether to add Your story; false leaves it out. */
    public static boolean keepShareStory(boolean shown) { return shown && !enabled(SHARE_STORY); }
    /**
     * The Send to list's story-only section compares its run state with its skip marker. Handing the marker back skips
     * the section, the same path Messenger takes when it turns the section off. Off, Pause and safe mode keep the state.
     */
    public static Object shareStorySection(Object state, Object skip) {
        return state != skip && enabled(SHARE_STORY) ? skip : state;
    }
    /** The activity behind Messenger's Your story choice in other apps' share sheets, beside its Chats one. */
    static final String STORY_SHARE_ACTIVITY = "com.facebook.messenger.intents.MediaEditShareIntentHandler";
    /** Messenger's own last answer for that share target in this process, or null before the chat list has given one. */
    static volatile Boolean storyTargetWanted;
    /**
     * Each time the chat list opens, Messenger turns its Your story share target on or off with this answer, non-zero
     * meaning on. With the switch on the answer is off, so a share from the gallery goes straight to Chats instead of
     * asking which one. Off, Pause and safe mode give Messenger's answer back.
     */
    public static boolean storyShareTarget(int wanted) {
        storyTargetWanted = wanted != 0;
        return wanted != 0 && !enabled(SHARE_STORY);
    }

    /**
     * Puts the Your story share target where the switch wants it now, without waiting for the chat list: off while the
     * switch is in effect, otherwise Messenger's own last answer. Before Messenger has given one, its next answer
     * settles it.
     */
    static void syncStoryShareTarget(Context context) {
        if (!installed.contains(SHARE_STORY)) return;
        Boolean wanted = wouldUse(SHARE_STORY) ? Boolean.FALSE : storyTargetWanted;
        if (wanted == null) return;
        PackageManager packages = context.getPackageManager();
        android.content.ComponentName target = new android.content.ComponentName(context, STORY_SHARE_ACTIVITY);
        int state = wanted ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
        try {
            if (packages.getComponentEnabledSetting(target) != state) {
                packages.setComponentEnabledSetting(target, state, PackageManager.DONT_KILL_APP);
            }
        } catch (IllegalArgumentException | SecurityException error) {
            hookFailed(SHARE_STORY, "Can't change the Your story share target", error);
        }
    }
    static final String FLOATING_TAB_BAR = "floating_tab_bar";
    static final String TAB_BAR_SCROLL_AWAY = "tab_bar_scroll_away";
    /** First answers this process gave for the two tab bar switches, or null before the home screen asked. */
    static volatile Boolean floatingBar, scrollAwayBar;
    private static final Object TAB_BAR_LOCK = new Object();

    /** A switch's first answer for this run, so every home screen built before a restart lays the tab bar out alike. */
    private static boolean heldTabBar(String key) {
        Boolean held = FLOATING_TAB_BAR.equals(key) ? floatingBar : scrollAwayBar;
        if (held == null) {
            if (!HostScreens.started) HostScreens.initializeLate();
            synchronized (TAB_BAR_LOCK) {
                if (FLOATING_TAB_BAR.equals(key)) {
                    if (floatingBar == null) floatingBar = wouldUse(key);
                    held = floatingBar;
                } else {
                    if (scrollAwayBar == null) scrollAwayBar = wouldUse(key);
                    held = scrollAwayBar;
                }
            }
        }
        if (held) activeAt.put(key, System.currentTimeMillis());
        return held;
    }

    /**
     * The home screen asks Messenger's floating tab bar flag as it builds its frame, non-zero meaning yes. With the switch
     * on the answer is yes, so the bar takes Messenger's floating style. Messenger's own yes has nothing to hold. Off,
     * Pause and safe mode keep Messenger's answer from the next restart on.
     */
    public static boolean floatingTabBar(int stock) { return stock != 0 || heldTabBar(FLOATING_TAB_BAR); }

    /**
     * Then it asks whether to lay the tab bar over the page, where it can slide away, instead of under it. With Hide the
     * tab bar while scrolling on the answer is yes, held for the run like the floating one.
     */
    public static boolean tabBarOverlay(int stock) { return stock != 0 || heldTabBar(TAB_BAR_SCROLL_AWAY); }

    /**
     * The Chats page's two answers on the tab bar sliding away (how far it may go, and whether a scroll may move it at
     * all), and the bar's own check as each scroll starts, which Messenger only fills in for the floating pill, from its
     * own overlay flag. Each follows the overlay's held answer, or the switch itself when Messenger chose the overlay on
     * its own and never asked.
     */
    public static boolean tabBarScrollAway(int stock) {
        if (stock != 0) return true;
        Boolean held = scrollAwayBar;
        if (held == null) return enabled(TAB_BAR_SCROLL_AWAY);
        if (held) activeAt.put(TAB_BAR_SCROLL_AWAY, System.currentTimeMillis());
        return held;
    }

    /** First answer this process gave on the home screen's swipe frame, or null before a home screen was built. */
    static volatile Boolean tabSwiping;
    private static final Object TAB_SWIPE_LOCK = new Object();

    /**
     * Whether the home screen's view goes inside the frame that watches for a sideways drag. Held for the run, so the
     * hierarchy Messenger built with the switch off stays as it was until a restart. The frame asks the switch again on
     * every touch, so turning the swipe off takes effect at once and only turning it on waits.
     */
    public static boolean tabSwipe() {
        Boolean held = tabSwiping;
        if (held == null) {
            // Started before the lock, so nothing waits on HostScreens' startup lock while holding this one.
            if (!HostScreens.started) HostScreens.initializeLate();
            synchronized (TAB_SWIPE_LOCK) {
                if (tabSwiping == null) tabSwiping = wouldUse(TabSwipe.KEY);
                held = tabSwiping;
            }
        }
        return held;
    }
    static final String BLOCKED_LIST_PICTURES = "blocked_list_pictures";
    /**
     * The blocked people list hands over each blocked person's picture before it goes on their row. Null gives the row
     * Messenger builds for someone it can't look up, with no picture. Off, Pause and safe mode keep the picture.
     */
    public static Object blockedListPicture(Object picture) { return enabled(BLOCKED_LIST_PICTURES) ? null : picture; }
    static final String RESTRICTED_NOTIFY = "restricted_notify";
    /** The folder enum's INBOX constant, found once per folder type. */
    private static volatile Enum<?> inboxFolder;
    /**
     * The new-message notification check reads the chat's folder before it decides. With Notify for restricted chats on,
     * a RESTRICTED folder comes back as INBOX, so the chat gets the same mute and status checks as any other chat. With it
     * off and Log chats that don't notify on, it comes back as INBOX too, marked so the message goes to the log with no
     * notification. Only that local read changes: the chat stays in Restricted. With Notify for message requests on, a
     * PENDING or OTHER folder comes back as INBOX the same way. Off, Pause and safe mode, and every other folder, keep the
     * folder.
     */
    public static Object notificationFolder(Object folder) {
        String name = folder instanceof Enum ? ((Enum<?>) folder).name() : null;
        boolean restricted = "RESTRICTED".equals(name);
        boolean notify = restricted && enabled(RESTRICTED_NOTIFY);
        boolean request = RequestNotify.notifies(name);
        boolean forLog = restricted && !notify && QuietChats.wanted();
        QuietChats.restrictedForLog(forLog);
        if (!notify && !forLog && !request) return folder;
        try {
            Class<?> type = ((Enum<?>) folder).getDeclaringClass();
            Enum<?> inbox = inboxFolder;
            if (inbox == null || inbox.getDeclaringClass() != type) {
                inbox = null;
                for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                    if (!field.isEnumConstant() || field.getType() != type) continue;
                    field.setAccessible(true);
                    Enum<?> constant = (Enum<?>) field.get(null);
                    if ("INBOX".equals(constant.name())) inbox = constant;
                }
                if (inbox == null) throw new IllegalStateException("No INBOX folder in " + type.getName());
                inboxFolder = inbox;
            }
            if (request) RequestNotify.passed();
            return inbox;
        } catch (ReflectiveOperationException | RuntimeException error) {
            QuietChats.restrictedForLog(false);
            if (request) hookFailed(RequestNotify.KEY, "Can't notify for a message request", error);
            else if (notify) hookFailed(RESTRICTED_NOTIFY, "Can't notify for a restricted chat", error);
            else hookFailed(MessageLog.KEY, "Can't log a restricted chat", error);
            return folder;
        }
    }

    /**
     * The notification check's mute check, for a muted chat. With Log chats that don't notify on, the message goes on as
     * if the chat notified, so the log gets it, and its notification is dropped before it goes up. Off, Pause and safe
     * mode keep Messenger's: the message stops here.
     */
    public static boolean quietChat(Object thread) { return QuietChats.muted(thread); }

    /** The same check for a chat that notifies. A restricted chat let on only for the log still counts as quiet. */
    public static void loudChat(Object thread) { QuietChats.notifies(thread); }

    /**
     * The notification manager asks this before it reads anything off a new message. Hide messages with your words
     * reads the same message, to keep a hidden one's notification down, so either switch brings it through.
     */
    public static boolean logQuietChats() { return QuietChats.wanted() || HiddenWords.wanted(); }

    /**
     * The notification manager's first question about a new message: whether anything here wants to see it. The log
     * needs its unsends (see {@link #unsentNotified}), and the two switches above need the rest.
     */
    public static boolean watchNewMessages() { return wouldUse(MessageLog.KEY) || logQuietChats(); }

    /**
     * An unsend reached the notification manager (#377). Messenger only takes a message out of its notification when it
     * finds one still showing it, so a message from a chat that doesn't notify, or one whose notification Android
     * blocked or was swiped away, never reaches {@link #unsentRecall}. The log marks it from here instead, before
     * Messenger looks, while a notification that does show it can still be read.
     */
    public static void unsentNotified(String messageId) {
        try {
            if (wouldUse(MessageLog.KEY)) MessageLog.markUnsent(messageId);
        } catch (Throwable failure) {
            hookFailedPrivately(MessageLog.KEY, "Can't mark an unsent message in the log", failure);
        }
    }

    /** The push token registration's answer to whether Android shows Messenger's notifications, on its way to Facebook. */
    public static boolean pushShown(boolean shown) { return QuietChats.pushShown(shown); }

    /** The same registration's importance for Messenger's messages channel. */
    public static int pushImportance(int importance) { return QuietChats.pushImportance(importance); }

    /**
     * A new message's notification, right before it goes up. True drops it, since its chat was let on only for the log.
     * The sender's name goes to the log now: there's no notification to read it from later.
     */
    public static boolean dropQuiet(Object thread, String id, String sender) {
        // A message holding one of your hidden words goes nowhere, whatever its chat does about notifications.
        if (HiddenWords.marked(id)) return true;
        if (!QuietChats.isQuiet(thread)) return false;
        MessageLog.noteSender(String.valueOf(thread), id, sender);
        return true;
    }
    static final String AVATAR_SHAPE = "avatar_shape";
    /** Under Square profile pictures: rounds the square's corners. */
    static final String AVATAR_ROUNDED = "avatar_shape_rounded";
    /** Neither hook knows how big the picture is, so every size gets the same corners. */
    static final float AVATAR_CORNER_DP = 8f;
    static final int AVATAR_CIRCLE = 0, AVATAR_SQUARE = 1, AVATAR_ROUNDED_SQUARE = 2;
    /** First shape this process gave, or -1 before Messenger built a rounded picture. */
    static volatile int avatarShape = -1;
    private static final Object AVATAR_SHAPE_LOCK = new Object();

    /** The shape the saved switches, Pause and safe mode ask for now. */
    static int avatarShapeNow() {
        if (!wouldUse(AVATAR_SHAPE)) return AVATAR_CIRCLE;
        SharedPreferences prefs = preferences;
        return prefs != null && prefs.getBoolean(AVATAR_ROUNDED, false) ? AVATAR_ROUNDED_SQUARE : AVATAR_SQUARE;
    }

    /**
     * Held for the run: Vito builds its two circle presets once, in a static initializer, so a shape that followed the
     * switch would leave those on the old shape and everything else on the new one until a restart anyway.
     */
    static int avatarShape() {
        int held = avatarShape;
        if (held < 0) {
            // Started before the lock below, so nothing waits on HostScreens' startup lock while holding it.
            if (!HostScreens.started) HostScreens.initializeLate();
            synchronized (AVATAR_SHAPE_LOCK) {
                if (avatarShape < 0) avatarShape = avatarShapeNow();
                held = avatarShape;
            }
        }
        if (held != AVATAR_CIRCLE) activeAt.put(AVATAR_SHAPE, System.currentTimeMillis());
        return held;
    }

    static float avatarCornerPx() {
        return AVATAR_CORNER_DP * android.content.res.Resources.getSystem().getDisplayMetrics().density;
    }

    /** Asked as each Vito picture's rounding and each legacy rounded layer is set up; false makes a circle a rectangle. */
    public static boolean avatarCircle(boolean circle) {
        if (!circle) return false;
        try {
            return avatarShape() == AVATAR_CIRCLE;
        } catch (RuntimeException error) {
            hookFailed(AVATAR_SHAPE, "Can't change the profile picture shape", error);
            return true;
        }
    }

    /** Vito's corner radius: 0 for a square, the fixed corner for a rounded one, Messenger's own for anything else. */
    public static float avatarRadius(boolean circle, float radius) {
        if (!circle) return radius;
        try {
            int shape = avatarShape();
            return shape == AVATAR_CIRCLE ? radius : shape == AVATAR_SQUARE ? 0f : avatarCornerPx();
        } catch (RuntimeException error) {
            hookFailed(AVATAR_SHAPE, "Can't change the profile picture shape", error);
            return radius;
        }
    }

    /** Vito's corner radii, which win over the radius, so a former circle drops them and the radius decides. */
    public static float[] avatarVitoRadii(boolean circle, float[] radii) {
        if (!circle) return radii;
        try {
            return avatarShape() == AVATAR_CIRCLE ? radii : null;
        } catch (RuntimeException error) {
            hookFailed(AVATAR_SHAPE, "Can't change the profile picture shape", error);
            return radii;
        }
    }

    /** The legacy layer's corner radii, top left to bottom left, two per corner. */
    public static float[] avatarRadii(float[] radii, boolean circle) {
        if (!circle) return radii;
        try {
            int shape = avatarShape();
            if (shape == AVATAR_CIRCLE) return radii;
            float[] corners = new float[8];
            if (shape == AVATAR_ROUNDED_SQUARE) Arrays.fill(corners, avatarCornerPx());
            return corners;
        } catch (RuntimeException error) {
            hookFailed(AVATAR_SHAPE, "Can't change the profile picture shape", error);
            return radii;
        }
    }

    /**
     * A user tile's clip path, an oval cut away where a badge sits: a square (or rounded square) of the same bounds
     * instead, so the photo and the placeholder letters fill it. The badge then sits on the picture's corner.
     */
    public static Path avatarPath(Path path) {
        if (path == null) return null;
        try {
            int shape = avatarShape();
            if (shape == AVATAR_CIRCLE) return path;
            RectF bounds = coveredBounds(path);
            Path square = new Path();
            if (shape == AVATAR_SQUARE) {
                square.addRect(bounds, Path.Direction.CW);
            } else {
                float corner = Math.min(avatarCornerPx(), Math.min(bounds.width(), bounds.height()) / 2f);
                square.addRoundRect(bounds, corner, corner, Path.Direction.CW);
            }
            return square;
        } catch (RuntimeException error) {
            hookFailed(AVATAR_SHAPE, "Can't change the profile picture shape", error);
            return path;
        }
    }

    /**
     * A user tile's photo mask as Messenger sets it. A tile with no badge to cut around, like your picture on the Menu
     * tab, gets no clip path, just an oval, so here the oval becomes a square or rounded square too (#207). Any other
     * shape was Messenger's own pick and stays.
     */
    public static void avatarTileShape(ShapeDrawable tile, Shape shape) {
        tile.setShape(avatarTileMask(shape));
    }

    static Shape avatarTileMask(Shape shape) {
        if (!(shape instanceof OvalShape)) return shape;
        try {
            int held = avatarShape();
            if (held == AVATAR_CIRCLE) return shape;
            if (held == AVATAR_SQUARE) return new RectShape();
            float[] corners = new float[8];
            Arrays.fill(corners, avatarCornerPx());
            return new RoundRectShape(corners, null, null);
        } catch (RuntimeException error) {
            hookFailed(AVATAR_SHAPE, "Can't change the profile picture shape", error);
            return shape;
        }
    }

    /**
     * The area a clip path covers. computeBounds measures curve control points, which for a plain oval is the oval's box,
     * but the arcs around a badge cutout (online people in the story tray) push it about a fifth past the tile on each side.
     */
    static RectF coveredBounds(Path path) {
        RectF bounds = new RectF();
        path.computeBounds(bounds, true);
        if (path.isConvex()) return bounds;
        Region clip = new Region((int) Math.floor(bounds.left), (int) Math.floor(bounds.top),
                (int) Math.ceil(bounds.right), (int) Math.ceil(bounds.bottom));
        Region covered = new Region();
        return covered.setPath(path, clip) ? new RectF(covered.getBounds()) : bounds;
    }

    /** The placeholder tile's background and outline, which Messenger draws as an oval behind the initials. */
    public static void avatarOval(Canvas canvas, RectF oval, Paint paint) {
        int shape;
        try {
            shape = avatarShape();
        } catch (RuntimeException error) {
            hookFailed(AVATAR_SHAPE, "Can't change the profile picture shape", error);
            shape = AVATAR_CIRCLE;
        }
        if (shape == AVATAR_CIRCLE) {
            canvas.drawOval(oval, paint);
        } else if (shape == AVATAR_SQUARE) {
            canvas.drawRect(oval, paint);
        } else {
            float corner = Math.min(avatarCornerPx(), Math.min(oval.width(), oval.height()) / 2f);
            canvas.drawRoundRect(oval, corner, corner, paint);
        }
    }

    /** The story rings Messenger made. The same drawable class also draws the chat's overscroll indicator, which stays. */
    private static final Set<Object> ringDrawables = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    /** Told about each story ring drawable as Messenger makes it, so the arc below knows which arcs are rings. */
    public static void storyRingMade(Object ring) {
        if (ring != null) ringDrawables.add(ring);
    }

    /**
     * The story ring around a profile picture, which Messenger draws as an arc of the circle around it (a part of one
     * while it animates). Hide stories and notes leaves it out (#118). Around a square picture it follows the square
     * instead, from the same angle and as far round (#116).
     */
    public static void storyRingArc(Canvas canvas, RectF oval, float start, float sweep, boolean center, Paint paint, Object owner) {
        boolean ring = !center && ringDrawables.contains(owner);
        if (ring && hideStories()) return;
        int shape;
        try {
            shape = ring ? avatarShape() : AVATAR_CIRCLE;
        } catch (RuntimeException error) {
            hookFailed(AVATAR_SHAPE, "Can't change the profile picture shape", error);
            shape = AVATAR_CIRCLE;
        }
        // Thinner on both sides of the same line, so the ring keeps its place around the picture (#215). The paint is the
        // ring's own, so its width goes back once the ring is drawn.
        float width = paint.getStrokeWidth();
        boolean thin = ring && width > 0 && paint.getStyle() == Paint.Style.STROKE && enabled(THIN_STORY_RINGS);
        if (thin) paint.setStrokeWidth(width * thinRing());
        try {
            if (shape == AVATAR_CIRCLE) {
                canvas.drawArc(oval, start, sweep, center, paint);
                return;
            }
            float corner = shape == AVATAR_SQUARE ? 0f : Math.min(avatarCornerPx(), Math.min(oval.width(), oval.height()) / 2f);
            canvas.drawPath(ringPath(oval, start, sweep, corner), paint);
        } finally {
            if (thin) paint.setStrokeWidth(width);
        }
    }

    /** Thin story rings (#215): the colored ring around a picture with a story, drawn at a share of Messenger's width. */
    static final String THIN_STORY_RINGS = "thin_story_rings";
    /** The share picked under the switch, in percent, one of [THIN_RING_LEVELS], the widest first. */
    static final String THIN_RING_LEVEL = "thin_story_rings_level";
    static final String[] THIN_RING_LEVELS = {"75", "60", "50"};
    /** Half, what the switch drew before there was a choice, so nothing saved keeps the ring it had. */
    static final String THIN_RING_STANDARD = "50";

    static String thinRingPicked() {
        String saved = preferences == null ? null : preferences.getString(THIN_RING_LEVEL, null);
        for (String level : THIN_RING_LEVELS) if (level.equals(saved)) return level;
        return THIN_RING_STANDARD;
    }

    static float thinRing() {
        return Integer.parseInt(thinRingPicked()) / 100f;
    }

    /** What ringPath draws with, kept per drawing thread so a ring that animates makes no new objects each frame. */
    private static final class RingScratch {
        final Path outline = new Path();
        final Path part = new Path();
        final RectF corner = new RectF();
        final PathMeasure measure = new PathMeasure();
    }

    private static final ThreadLocal<RingScratch> RING_SCRATCH = new ThreadLocal<RingScratch>() {
        @Override protected RingScratch initialValue() { return new RingScratch(); }
    };

    /**
     * The square (or rounded square) outline of an arc's box, clockwise from its top middle the way angles run from 270,
     * cut to the part an arc from start through sweep degrees would cover. Angles map to the same share of the outline.
     * The path is this thread's own and the next call on it reuses it, so draw it before asking for another.
     */
    static Path ringPath(RectF box, float start, float sweep, float corner) {
        float left = box.left, top = box.top, right = box.right, bottom = box.bottom, r = corner;
        RingScratch scratch = RING_SCRATCH.get();
        Path outline = scratch.outline;
        RectF arc = scratch.corner;
        outline.rewind();
        outline.moveTo(box.centerX(), top);
        outline.lineTo(right - r, top);
        if (r > 0) { arc.set(right - 2 * r, top, right, top + 2 * r); outline.arcTo(arc, 270, 90, false); }
        outline.lineTo(right, bottom - r);
        if (r > 0) { arc.set(right - 2 * r, bottom - 2 * r, right, bottom); outline.arcTo(arc, 0, 90, false); }
        outline.lineTo(left + r, bottom);
        if (r > 0) { arc.set(left, bottom - 2 * r, left + 2 * r, bottom); outline.arcTo(arc, 90, 90, false); }
        outline.lineTo(left, top + r);
        if (r > 0) { arc.set(left, top, left + 2 * r, top + 2 * r); outline.arcTo(arc, 180, 90, false); }
        outline.close();
        if (Math.abs(sweep) >= 360f) return outline;
        if (sweep < 0) {
            start += sweep;
            sweep = -sweep;
        }
        PathMeasure measure = scratch.measure;
        measure.setPath(outline, true);
        float length = measure.getLength();
        float from = ((start - 270f) % 360f + 360f) % 360f / 360f * length;
        float to = from + sweep / 360f * length;
        Path part = scratch.part;
        part.rewind();
        measure.getSegment(from, Math.min(to, length), part, true);
        // Past the top middle it carries on from where the outline started.
        if (to > length) measure.getSegment(0f, to - length, part, false);
        return part;
    }
    /** Messenger's own original-upload check allows 25 MB, so a bigger video keeps its re-encode. */
    static final long ORIGINAL_VIDEO_MAX_BYTES = 25L * 1024 * 1024;
    /**
     * The video transcoder's size check before it re-encodes. A negative answer sends the file through Messenger's own
     * passthrough. Off, Pause, safe mode and a file over 25 MB get Messenger's comparison back unchanged.
     */
    public static int videoPassthrough(int comparison, long bytes) {
        if (comparison < 0 || bytes <= 0 || bytes > ORIGINAL_VIDEO_MAX_BYTES) return comparison;
        return enabled("original_video") ? -1 : comparison;
    }

    /**
     * The notification hook asks this before it reads a message, so nothing is read when the switch is off or paused.
     * Hide messages with your words rides the same hook, so either switch brings the message through, and each path
     * below checks its own switch again.
     */
    public static boolean logReceivedMessages() { return wouldUse(MessageLog.KEY) || HiddenWords.wanted() || ChatTranslate.wanted(); }

    /**
     * The message's own id, which the notification hook hands over just before the text and thread (the constructor it
     * runs in has room for two values at a time). The sink right after takes it on the same thread.
     */
    private static final ThreadLocal<String> INCOMING_ID = new ThreadLocal<>();

    public static void incomingMessageId(String id) { INCOMING_ID.set(id); }

    static String takeIncomingMessageId() {
        String id = INCOMING_ID.get();
        INCOMING_ID.remove();
        return id;
    }

    /**
     * The message object itself, handed over right after its id and before its text, for the photo or voice clip its
     * attachment points at and the address it shared. Only addresses are read here, on Messenger's own thread; the
     * fetch happens off it.
     */
    private static final ThreadLocal<MessageLogAttachment.Found> INCOMING_MEDIA = new ThreadLocal<>();
    private static final ThreadLocal<String> INCOMING_LINK = new ThreadLocal<>();
    /** What the incoming message's attachments carry, in words, when none of it can be kept. */
    private static final ThreadLocal<String> INCOMING_SHAPE = new ThreadLocal<>();
    /** The times on an incoming message with nothing to keep, which pair it with Messenger's later lookup (#239). */
    private static final ThreadLocal<long[]> INCOMING_TIMES = new ThreadLocal<>();

    public static void incomingMessageMedia(Object message) {
        // Only the log keeps attachments and links. With the hook on for hidden words alone, nothing here is read.
        if (!wouldUse(MessageLog.KEY)) {
            INCOMING_MEDIA.remove();
            INCOMING_LINK.remove();
            INCOMING_SHAPE.remove();
            INCOMING_TIMES.remove();
            return;
        }
        MessageLogAttachment.Found found = MessageLogAttachment.found(message);
        if (found == null) INCOMING_MEDIA.remove();
        else INCOMING_MEDIA.set(found);
        // Said only if the message turns out to have no words, the way a photo or video comes (#239).
        if (found == null && (MessageLogAttachment.kept(MessageLogAttachment.PHOTO)
                || MessageLogAttachment.kept(MessageLogAttachment.VIDEO))) {
            INCOMING_SHAPE.set(MessageLogAttachment.shapeOf(message));
            INCOMING_TIMES.set(MessageLogAttachment.timesOf(message));
        } else {
            INCOMING_SHAPE.remove();
            INCOMING_TIMES.remove();
        }
        String link = MessageLogLink.shared(message);
        if (link == null) INCOMING_LINK.remove();
        else INCOMING_LINK.set(link);
    }

    /**
     * The encrypted chat translator's attachment, right before Messenger asks whether it's a picture, then that answer,
     * then the picture it built. Together they give a video or voice clip the log keeps the in-app address Messenger
     * builds only for a picture (#239). Off, Pause and safe mode answer as Messenger did and hand the picture back.
     */
    public static void encryptedMediaAttachment(Object attachment) {
        try {
            MessageLogAttachment.noteEncrypted(attachment);
        } catch (Throwable unreadable) {
            hookFailedPrivately(MessageLog.KEY, "Can't read an encrypted chat's attachment", unreadable);
        }
    }

    public static int encryptedMediaAddress(int answer) {
        try {
            return MessageLogAttachment.answerEncrypted(answer);
        } catch (Throwable unreadable) {
            hookFailedPrivately(MessageLog.KEY, "Can't answer for an encrypted chat's attachment", unreadable);
            return answer;
        }
    }

    public static Object encryptedMediaImage(Object image) {
        try {
            return MessageLogAttachment.pictureEncrypted(image);
        } catch (Throwable unreadable) {
            hookFailedPrivately(MessageLog.KEY, "Can't read an encrypted chat's picture", unreadable);
            return image;
        }
    }

    /**
     * The row Messenger's unread attachment fetcher just looked up for an encrypted chat's notification, and the in-app
     * address it built from it (#239). Most accounts get those notifications through the open sync, whose message has no
     * attachment on it, so this is where the log learns where that message's photo or video is.
     */
    public static void encryptedMediaLookedUp(Object row, Object address) {
        try {
            if (wouldUse(MessageLog.KEY)) MessageLogAttachment.lookedUp(row, address);
        } catch (Throwable unreadable) {
            hookFailedPrivately(MessageLog.KEY, "Can't read an encrypted chat's looked-up media", unreadable);
        }
    }

    /**
     * The lookup task Messenger's media prefetcher just queued for an encrypted chat's new attachment (#70). Its queue
     * holds the task until Messenger is next in use, so the log runs it now too, while the attachment is still there.
     */
    public static void encryptedMediaPrefetchQueued(Object task) {
        try {
            if (wouldUse(MessageLog.KEY)) MessageLogAttachment.prefetchQueued(task);
        } catch (Throwable unreadable) {
            hookFailedPrivately(MessageLog.KEY, "Can't look an encrypted chat's new media up", unreadable);
        }
    }

    /**
     * A chat's voice bubble, just built from its message's id, the time it was sent and the clip's address (#239). An
     * encrypted chat's notification names a voice message by its words alone, so this is where the log finds its file.
     */
    public static void encryptedVoiceBubble(Object bubble) {
        try {
            if (wouldUse(MessageLog.KEY)) MessageLogAttachment.voiceBubble(bubble);
        } catch (Throwable unreadable) {
            hookFailedPrivately(MessageLog.KEY, "Can't read a voice message's clip", unreadable);
        }
    }

    /**
     * An encrypted chat's notification, just handed to Messenger's translator, which holds the account it translates
     * for (#239). A voice clip's comes with no attachment on it, so this is where the log asks for that message's
     * attachments before the chat is ever opened.
     */
    public static void encryptedNotification(Object translator, Object participant, Object notification) {
        try {
            if (wouldUse(MessageLog.KEY)) MessageLogAttachment.notificationTranslated(translator, notification);
        } catch (Throwable unreadable) {
            hookFailedPrivately(MessageLog.KEY, "Can't ask for an encrypted chat's attachments", unreadable);
        }
    }

    /**
     * Replaced by the message log's patch (#239) with Messenger's media prefetcher, made for [session], asked for the
     * attachments of the message the crypto layer knows by [messageKey]. True once it asked; false as shipped.
     */
    public static boolean encryptedPrefetchAsk(Object session, String messageKey) {
        return false;
    }

    static MessageLogAttachment.Found takeIncomingMessageMedia() {
        MessageLogAttachment.Found found = INCOMING_MEDIA.get();
        INCOMING_MEDIA.remove();
        return found;
    }

    static String takeIncomingMessageLink() {
        String link = INCOMING_LINK.get();
        INCOMING_LINK.remove();
        return link;
    }

    /**
     * The notification hook hands the message here; the log stores it off this thread and swallows its own failures.
     * A message holding one of your hidden words is marked first, so its notification is dropped a moment later.
     */
    public static void recordReceivedMessage(String text, String thread) {
        String id = takeIncomingMessageId();
        MessageLogAttachment.Found media = takeIncomingMessageMedia();
        String link = takeIncomingMessageLink();
        String shape = INCOMING_SHAPE.get();
        INCOMING_SHAPE.remove();
        long[] times = INCOMING_TIMES.get();
        INCOMING_TIMES.remove();
        // Noted before the record, whose wait for a lookup reads them.
        if (media == null) MessageLogAttachment.noteTimes(id, times);
        if (media == null && shape != null && (text == null || !MessageLogAttachment.NO_ATTACHMENT.equals(shape))) {
            android.util.Log.i("HushMessenger", "message_log: a message " + (text == null ? "with no words" : "with words")
                + " came with nothing the log can keep (" + shape + "; its id is "
                + MessageLogAttachment.wordShape(id) + ")");
        }
        HiddenWords.received(text, id);
        ChatTranslate.received(text);
        if (wouldUse(MessageLog.KEY)) MessageLog.record(text, thread, id, media, link);
    }

    /** The same notification hook asks this for an auto reply: on, not paused, and with at least one reply written. */
    public static boolean autoReplyWanted() { return AutoReply.wanted(); }

    /**
     * Hands an incoming message to the auto reply, which answers it off this thread. A chat that doesn't notify gets no
     * answer: it only reaches here for the log, and auto reply answers through a notification it won't have.
     */
    public static void autoReplyTo(String text, String thread) {
        String id = takeIncomingMessageId();
        if (!QuietChats.isQuiet(thread)) AutoReply.received(text, thread, id);
    }

    /**
     * The chat camera button's intent, right before Messenger starts it. With the switch on it opens the capture screen,
     * which uses the phone's camera app. Off, Pause, safe mode and an install without the capture screen get Messenger's.
     */
    public static android.content.Intent systemCamera(android.content.Intent original) {
        try {
            Context context = appContext;
            if (original == null || context == null || !wouldUse(CameraActivity.KEY)) return original;
            android.content.Intent capture = CameraActivity.captureIntent(context);
            return capture != null && enabled(CameraActivity.KEY) ? capture : original;
        } catch (RuntimeException error) {
            hookFailed(CameraActivity.KEY, "Can't open the phone's camera app", error);
            return original;
        }
    }
    /** The chat reads a photo from another app back under its own request code, so the capture screen starts with that one. */
    public static int cameraRequestCode(android.content.Intent intent, int requestCode) {
        return GalleryPicker.isPick(appContext, intent) || CameraActivity.isCapture(appContext, intent)
            ? CameraActivity.EXTERNAL_MEDIA_REQUEST : requestCode;
    }
    /** Set on the extras the chat screen copies into its camera launcher. Edit opens its editor through that launcher too. */
    static final String CHAT_CAMERA_MARK = "app.hushmessenger.chat_camera";
    /** Set on one launch's own extras when the chat's camera button opens the camera, so Edit's launches go without it. */
    static final String CHAT_CAPTURE_MARK = "app.hushmessenger.chat_capture";
    /**
     * The chat camera's launcher factory hands over its copy of the camera screen's extras. Story and note replies build
     * the same kind of launcher for the same screen, and their extras never get the mark.
     */
    public static void markChatCamera(android.os.Bundle extras) {
        if (extras != null) extras.putBoolean(CHAT_CAMERA_MARK, true);
    }
    /** The camera button's ActivateCameraEvent handler hands over the extras of the launch it's about to make. */
    public static void markChatCapture(android.os.Bundle extras) {
        if (extras != null) extras.putBoolean(CHAT_CAPTURE_MARK, true);
    }
    /**
     * Every intent Messenger's activity launcher starts for a result comes past here. Only a capture from the chat's
     * camera button carries both marks, and that one goes to systemCamera. The marks come off either way, so Messenger's
     * camera and editor get their extras as they were.
     */
    public static android.content.Intent chatCamera(android.content.Intent intent) {
        try {
            if (intent == null) return null;
            boolean gallery = intent.getBooleanExtra(CHAT_GALLERY_MARK, false);
            boolean capture = intent.getBooleanExtra(CHAT_CAMERA_MARK, false)
                && intent.getBooleanExtra(CHAT_CAPTURE_MARK, false);
            intent.removeExtra(CHAT_GALLERY_MARK);
            intent.removeExtra(CHAT_CAMERA_MARK);
            intent.removeExtra(CHAT_CAPTURE_MARK);
            if (gallery) {
                android.content.Intent pick = GalleryPicker.screenIntent(appContext);
                if (pick != null) return pick;
            }
            if (!capture) return intent;
        } catch (RuntimeException error) {
            hookFailed(CameraActivity.KEY, "Couldn't read the chat camera's launch", error);
            return intent;
        }
        return systemCamera(intent);
    }
    /** Set on the extras the gallery button hands the chat camera's launcher, so its start opens the phone's gallery app. */
    static final String CHAT_GALLERY_MARK = "app.hushmessenger.chat_gallery";
    /**
     * The chat's gallery button asks this first. With the switch on and a gallery app on the phone, the button hands these
     * extras to the chat camera's launcher, whose start then opens that app. Null leaves the button to Messenger.
     */
    public static android.os.Bundle chatGallery() {
        try {
            Context context = appContext;
            if (context == null || !wouldUse(GalleryPicker.KEY) || GalleryPicker.screenIntent(context) == null ||
                !enabled(GalleryPicker.KEY)) return null;
            android.os.Bundle extras = new android.os.Bundle();
            extras.putBoolean(CHAT_GALLERY_MARK, true);
            return extras;
        } catch (RuntimeException error) {
            hookFailed(GalleryPicker.KEY, "Can't open your gallery app", error);
            return null;
        }
    }

    /**
     * Messenger's copy of an item it's handed asks here for its file. Messenger picks the folder from where the item sits
     * and dies if it can't make a file there (#124), so with Open your gallery app on the copy goes to another of its
     * folders. A folder that works gets the plain call.
     */
    public static java.io.File inboundTempFile(String prefix, String suffix, java.io.File folder) throws java.io.IOException {
        try {
            return java.io.File.createTempFile(prefix, suffix, folder);
        } catch (java.io.IOException refused) {
            java.io.File spare = GalleryPicker.spareTempFile(appContext, prefix, suffix, folder, refused);
            if (spare == null) throw refused;
            return spare;
        }
    }
    /**
     * Messenger's check of a temp folder asks here first. It throws on a folder that's there but can't be used, before the
     * copy gets as far as {@link #inboundTempFile}, and takes a folder it couldn't make without complaint. Answering true
     * treats this one the same way, so the copy can move and the provider's walk over its folders stays alive.
     */
    public static boolean inboundFolderRefused(java.io.File folder) {
        return folder != null && folder.exists() && !(folder.isDirectory() && folder.canRead() && folder.canWrite()) && enabled(GalleryPicker.KEY);
    }

    /**
     * The chat hands every result here before it reads one. A photo from another app comes back under 1112, and the chat
     * takes its type from the result and sends one without a type as a plain file. Gallery apps often hand back only the
     * picked item, so with the switch on a missing type comes from the item itself.
     */
    public static void externalMediaResult(int requestCode, int resultCode, android.content.Intent data) {
        try {
            if (requestCode != CameraActivity.EXTERNAL_MEDIA_REQUEST || resultCode != android.app.Activity.RESULT_OK || data == null ||
                data.getType() != null || data.getBooleanExtra(GalleryPicker.RESULT_PREPARED, false)) return;
            android.net.Uri picked = data.getData();
            Context context = appContext;
            if (picked == null || context == null || !"content".equals(picked.getScheme()) || !wouldUse(GalleryPicker.KEY) ||
                !enabled(GalleryPicker.KEY)) return;
            String type = context.getContentResolver().getType(picked);
            if (type != null) data.setDataAndType(picked, type);
        } catch (RuntimeException error) {
            hookFailed(GalleryPicker.KEY, "Couldn't read what your gallery app picked", error);
        }
    }
    /**
     * The chat's handler for a photo from another app asks this first, with the chat's thread and the result. It opens
     * only one item in the editor, so a pick of several from the pick screen goes to Messenger's Send to sheet with that
     * chat on top, and true tells the handler it's taken. False leaves the first item to the editor: one item, Off, Pause,
     * or a sheet that didn't open.
     */
    public static boolean galleryItems(Object thread, android.content.Intent data) {
        try {
            Context context = appContext;
            android.content.ClipData clip = data == null ? null : data.getClipData();
            if (context == null || clip == null || clip.getItemCount() < 2 || !data.getBooleanExtra(GalleryPicker.ITEMS_MARK, false) ||
                picksGoToChat(data) || !enabled(GalleryPicker.KEY)) return false;
            // Two callers hand the handler the same result, so the second only takes it and opens no second sheet.
            if (data.getBooleanExtra(GalleryPicker.ITEMS_SENT, false)) return true;
            context.startActivity(GalleryPicker.sendIntent(context, thread, clip));
            data.putExtra(GalleryPicker.ITEMS_SENT, true);
            return true;
        } catch (RuntimeException error) {
            hookFailedPrivately(GalleryPicker.KEY, "Couldn't send everything you picked", error);
            return false;
        }
    }
    /** A whole pick from the pick screen that Put gallery picks in the chat takes, rather than the Send to sheet. */
    private static boolean picksGoToChat(android.content.Intent data) {
        return data.getBooleanExtra(GalleryPicker.RESULT_PREPARED, false) && !data.getBooleanExtra(GalleryPicker.ONE_ITEM, false) &&
            chatTray && wouldUse(GalleryPicker.CHAT_KEY) && wouldUse(GalleryPicker.KEY);
    }
    /** The chat composer's last answer from {@link #galleryTray}: whether the chat has Messenger's tray to put picks in. */
    static volatile boolean chatTray;
    /**
     * A chat's composer asks this whether to build Messenger's tray above the message box, which the server turns on for
     * some accounts and not others (#101). With no tray a pick put in the chat lands nowhere, so with Put gallery picks in
     * the chat and Open your gallery app on, the answer is yes, and with Paste a photo into the chat on as well (#180).
     * A chat whose composer was built before the switch went on has no tray, so its picks keep the Send to sheet or the
     * editor until it's opened again.
     */
    public static boolean galleryTray(boolean stock) {
        boolean tray = stock;
        try {
            tray = stock || wouldUse(GalleryPicker.KEY) && enabled(GalleryPicker.CHAT_KEY) || wouldUse(PastePhoto.KEY);
        } catch (RuntimeException error) {
            hookFailedPrivately(GalleryPicker.CHAT_KEY, "Couldn't add the tray for what you pick", error);
        }
        chatTray = tray;
        trayForced = tray && !stock;
        return tray;
    }
    /** Whether the chat composer's last tray is there only because {@link #galleryTray} said yes where Messenger said no. */
    static volatile boolean trayForced;
    /**
     * #280: Messenger's gallery asks this before copying what you select there into the tray above the message box. The
     * tray sends those copies with View once and HD only on accounts the server set the tray up for, so on a tray Paste
     * a photo into the chat or Put gallery picks in the chat added, the gallery keeps its picks and sends them itself,
     * the way it does with no tray. What you paste or pick in your gallery app still goes in the tray.
     */
    public static boolean trayMirrorsGallery() {
        return !trayForced;
    }
    /**
     * The same handler asks this before anything else. With Put gallery picks in the chat on, a pick from the pick screen
     * comes back as one result per item for the handler to run on in turn, and an empty list for the second caller handed
     * the same pick. Null leaves the handler to the pick as it is: Off, Pause, a result from elsewhere, or one item it was
     * already handed.
     */
    public static android.content.Intent[] galleryToChat(android.content.Intent data) {
        try {
            if (data == null || data.getData() == null || !picksGoToChat(data)) return null;
            if (data.getBooleanExtra(GalleryPicker.IN_CHAT, false)) return new android.content.Intent[0];
            if (!enabled(GalleryPicker.CHAT_KEY)) return null;
            android.content.Intent[] items = GalleryPicker.chatItems(data);
            data.putExtra(GalleryPicker.IN_CHAT, true);
            return items;
        } catch (RuntimeException error) {
            hookFailedPrivately(GalleryPicker.CHAT_KEY, "Couldn't put what you picked in the chat", error);
            return null;
        }
    }
    /**
     * The chat's copy of one of those items asks this where it would open Messenger's editor. The list goes in the chat's
     * tray above the message box, as Messenger's own gallery puts a pick there, and null opens the editor as usual.
     */
    public static java.util.List<Object> galleryChatItem(android.content.Intent data, Object media) {
        try {
            if (data == null || media == null || !data.getBooleanExtra(GalleryPicker.ONE_ITEM, false)) return null;
            return java.util.Collections.singletonList(media);
        } catch (RuntimeException error) {
            hookFailedPrivately(GalleryPicker.CHAT_KEY, "Couldn't put what you picked in the chat", error);
            return null;
        }
    }
    /**
     * Messenger 582's chat asks this before it copies a picked photo, and only copies from apps outside Meta's. The capture
     * screen's photo comes from a provider inside Messenger, so the one it just handed back is let through while its file
     * is there. It doesn't follow the switch, because a photo already on its way back must not close Messenger, and
     * everything else, other names in the same folder included, gets Messenger's own answer.
     */
    public static boolean trustCapturedPhoto(android.net.Uri uri) {
        try {
            Context context = appContext;
            java.io.File photo = context == null ? null : CameraProvider.fileFor(context, uri);
            return photo != null && photo.getName().equals(CameraActivity.handedBack) && photo.isFile();
        } catch (RuntimeException error) {
            hookFailed(CameraActivity.KEY, "Couldn't check the camera photo", error);
            return false;
        }
    }
    /**
     * Messenger then opens the photo and refuses any file Messenger itself owns, which every file the capture screen's
     * provider serves is. Its own photo counts as outside, and every other file keeps Messenger's answer.
     */
    public static boolean internalFile(boolean internal, android.net.Uri uri) {
        return internal && !trustCapturedPhoto(uri);
    }
    /** Encrypted chats send typing through one mailbox call; "not typing" is always allowed through. */
    public static boolean outgoingTyping(boolean typing) { return typing && !enabled("typing"); }
    static boolean available(String key) {
        // Without the capture screen, as on a Root Mount install, the chat camera stays Messenger's own.
        if (CameraActivity.KEY.equals(key)) {
            Context context = appContext;
            return context == null || CameraActivity.captureIntent(context) != null;
        }
        // A Root Mount install keeps the stock manifest, with no pick screen and maybe no gallery app Messenger can see.
        if (GalleryPicker.KEY.equals(key) || GalleryPicker.CHAT_KEY.equals(key)) {
            Context context = appContext;
            return context == null || GalleryPicker.screenIntent(context) != null;
        }
        // The same for the Instants pick screen.
        if (InstantGallery.KEY.equals(key)) {
            Context context = appContext;
            return context == null || InstantGallery.screenIntent(context) != null;
        }
        // A Root Mount install keeps the stock manifest, with no search screen.
        if (LocalChatSearch.KEY.equals(key)) {
            Context context = appContext;
            return context == null || LocalSearchActivity.present(context);
        }
        if ("hide_menu_row".equals(key)) return menuRowCanHide();
        // A Messenger whose notification reply the patch couldn't find has nothing to send with.
        if (ScheduledMessages.KEY.equals(key)) return ScheduledMessages.ready();
        if (HIDE_ICON_SHORTCUTS.equals(key) || HIDE_LOGO_PRESS.equals(key)) return anotherWayIn(key);
        // Android 9 lets no app add to the shared Recordings or Music folders without the storage permission.
        if (VoiceMessages.KEY.equals(key) || SaveVoiceMenu.KEY.equals(key) || CallRecording.KEY.equals(key)) return Build.VERSION.SDK_INT >= 29;
        // Windows blur what's behind them from Android 12.
        if (MenuBlur.KEY.equals(key)) return Build.VERSION.SDK_INT >= 31;
        // An app can feed the phone's recognizer its own sound from Android 13.
        if (CallCaptions.KEY.equals(key)) return Build.VERSION.SDK_INT >= 33;
        if (!"bubbles".equals(key)) return true;
        if (Build.VERSION.SDK_INT < 30) return false;
        if (!HostScreens.started) HostScreens.initializeLate();
        return !HostScreens.failed && bubbleRoutes;
    }
    public static boolean enableBubbles() {
        return available("bubbles") && enabled("bubbles") && !preferences.getBoolean(BUBBLE_CHAT_HEADS, false);
    }
    public static boolean forceChatHeads() {
        return available("bubbles") && enabled("bubbles") && preferences.getBoolean(BUBBLE_CHAT_HEADS, false);
    }
    public static boolean nativeBubbleRollout(boolean original) {
        return original || enableBubbles();
    }
    static String selectedBubbleMode() {
        if (preferences == null || !preferences.getBoolean("bubbles", false)) return "stock";
        return preferences.getBoolean(BUBBLE_CHAT_HEADS, false) ? "chat_heads" : "native";
    }
    public static boolean allowScreenshot() { return enabled("allow_screenshot"); }
    public static void addScreenshotFlags(Window window, int flags) {
        window.addFlags(allowScreenshot() ? flags & ~WindowManager.LayoutParams.FLAG_SECURE : flags);
        ViewOnceSave.offer(window);
    }
    public static void setScreenshotFlags(Window window, int flags, int mask) {
        window.setFlags(allowScreenshot() ? flags & ~WindowManager.LayoutParams.FLAG_SECURE : flags, mask);
        ViewOnceSave.offer(window);
    }
    /**
     * Messenger's own helper that locks a protected viewer's window, the encrypted view-once viewer's included (#254).
     * True skips the lock. The viewer never reaches the flag setters above, so the Save button is offered here.
     */
    public static boolean protectedViewerWindow(Window window) {
        if (!allowScreenshot()) return false;
        ViewOnceSave.offer(window);
        return true;
    }
    /** How long after you send something the open chat may mark itself read, which shows Seen as stock Messenger does. */
    static final long REPLY_READ_MS = 5_000;
    static volatile ReplyMarker lastReply;

    static final class ReplyMarker {
        final WeakReference<Object> session;
        final WeakReference<Object> thread;
        final long sentAt;

        ReplyMarker(Object session, Object thread, long sentAt) {
            this.session = new WeakReference<>(session);
            this.thread = new WeakReference<>(thread);
            this.sentAt = sentAt;
        }
    }

    /**
     * Hide read receipts: whether the open chat skips the job that marks it read and sends Seen. Right after you send
     * something from it, only that chat in the same session may run the job, since a reply shows you read it anyway.
     * A chat the picked scope leaves out runs the job as Messenger does.
     */
    public static boolean hideChatSeen(Object session, Object thread) {
        if (!wouldUse("hide_read_receipts")) return false;
        ReplyMarker reply = lastReply;
        // #365: Stay unseen when I reply keeps the chat unseen after a reply too.
        if (session != null && thread != null && reply != null && reply.session.get() == session && !staysUnseen(KEEP_SEEN_REPLY)) {
            Object sentThread = reply.thread.get();
            long since = SystemClock.elapsedRealtime() - reply.sentAt;
            if (sentThread != null && since >= 0 && since < REPLY_READ_MS && sentThread.equals(thread)) return false;
        }
        if (!ReadReceiptChats.covers(thread)) return false;
        return enabled("hide_read_receipts");
    }

    /**
     * The read receipt hook's entry, with Messenger's read handler and the message it's marking. A Seen held back is kept
     * for the Mark as read button, and the button's own tap goes through.
     */
    public static boolean hideChatSeen(Object session, Object thread, Object handler, String messageId) {
        if (MarkReadButton.replaying()) return false;
        if (!hideChatSeen(session, thread)) return false;
        try {
            MarkReadButton.hold(session, thread, handler, messageId);
        } catch (RuntimeException error) {
            hookFailed(MarkReadButton.KEY, "Can't keep the chat's Seen for Mark as read", error);
        }
        markChatReadLocally(thread);
        return true;
    }

    /**
     * Hide read receipts: Messenger's reaction sender calls this first with the chat's key. A reaction shows you read
     * the chat, as a reply does, so the Seen held back for that chat goes out (#223).
     */
    public static void reactionSent(Object thread) {
        if (thread == null || MarkReadButton.replaying() || !enabled("hide_read_receipts") || staysUnseen(KEEP_SEEN_REACT)) return;
        try {
            MarkReadButton.reacted(thread);
        } catch (Throwable error) {
            hookFailed("hide_read_receipts", "Can't send Seen for the chat you reacted in", error);
        }
    }

    /**
     * Hide read receipts: the chat's reaction bar calls this first with its sender. Most reactions leave through the
     * Mailbox SDK and never reach the mutation sender [reactionSent] sits in (#287), so the chat comes from the sender,
     * and the Seen held back for it goes out. When the mutation sender sees the same reaction, nothing is left to send.
     */
    public static void reactionSentBy(Object sender) {
        if (sender == null || MarkReadButton.replaying() || !enabled("hide_read_receipts") || staysUnseen(KEEP_SEEN_REACT)) return;
        try {
            Object thread = MarkReadButton.threadOf(sender);
            if (thread == null) throw new IllegalStateException("No chat in " + sender.getClass().getName());
            MarkReadButton.reacted(thread);
        } catch (Throwable error) {
            hookFailed("hide_read_receipts", "Can't send Seen for the chat you reacted in", error);
        }
    }

    /**
     * #365, two more sub-options under Hide read receipts, off by default: a reply, or a reaction, lets the chat's held
     * Seen go out unless its switch keeps the chat unseen.
     */
    static final String KEEP_SEEN_REPLY = "keep_seen_on_reply", KEEP_SEEN_REACT = "keep_seen_on_react";

    /** Whether [key], one of the two above, keeps the chat unseen. Hide read receipts itself is checked by the caller. */
    static boolean staysUnseen(String key) {
        SharedPreferences prefs = preferences;
        return prefs != null && prefs.getBoolean(key, false);
    }

    /** Hide Delivered, the sub-option under Hide read receipts. */
    static final String HIDE_DELIVERED = "hide_delivered";

    /**
     * Whether the Delivered batch is dropped instead of sent. It rides on Hide read receipts, so turning that off
     * turns this off with it, and it only covers chats that go over this transport. Encrypted chats answer on their own.
     */
    public static boolean hideDeliveryReceipts() {
        if (!enabled("hide_read_receipts")) return false;
        SharedPreferences prefs = preferences;
        return prefs != null && prefs.getBoolean(HIDE_DELIVERED, false);
    }

    /** Appear offline: the switch that answers for Messenger's own active status, never for anyone else's. */
    static final String APPEAR_OFFLINE = "appear_offline";

    /**
     * The status Messenger reports for you. Both hooks ask before they report: a status Messenger was already holding
     * back stays held back, and with the switch on an available one turns into unavailable. What other people report
     * comes in the way it always did, so the active dots keep working.
     */
    public static boolean availableToOthers(boolean available) {
        if (!available) return false;
        try {
            return !enabled(APPEAR_OFFLINE);
        } catch (RuntimeException error) {
            hookFailed(APPEAR_OFFLINE, "Can't hold back your active status", error);
            return true;
        }
    }

    /**
     * The status Messenger's presence stream writes for you, one of its own PresenceStatus values (#243). Some accounts
     * report through that stream instead of the hooks above. With the switch on, ACTIVE goes out as IDLE, which is what
     * the stream writes itself once Messenger is in the background. Any other status, or the switch off, goes out as it
     * was.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object presenceToOthers(Object status) {
        if (!(status instanceof Enum) || !"ACTIVE".equals(((Enum<?>) status).name())) return status;
        if (availableToOthers(true)) return status;
        try {
            return Enum.valueOf((Class) ((Enum<?>) status).getDeclaringClass(), "IDLE");
        } catch (IllegalArgumentException error) {
            hookFailed(APPEAR_OFFLINE, "Can't hold back your active status", error);
            return status;
        }
    }

    /**
     * Mark chats read on this phone: chats opened while a Seen was held back, as "chat key:time read". Messenger
     * never hears about them, so the time is kept here and the chat list reads it back for a month.
     */
    static final String LOCAL_READ_KEY = "read_chats_locally";
    static final String LOCAL_READ_CHATS = "local_read_chats";
    static final long LOCAL_READ_TTL = 30L * 24 * 60 * 60 * 1000L;
    static final int LOCAL_READ_CHATS_MAX = 512;
    private static final Object LOCAL_READ_LOCK = new Object();
    /** Null until the first read, and set back to null by a test standing in for the next launch. */
    static volatile ConcurrentHashMap<String, Long> localReadChats;

    /** Read back once per launch, then kept in memory: the chat list asks this for every row it draws. */
    static ConcurrentHashMap<String, Long> localReadMarks() {
        ConcurrentHashMap<String, Long> marks = localReadChats;
        if (marks != null) return marks;
        synchronized (LOCAL_READ_LOCK) {
            if (localReadChats != null) return localReadChats;
            ConcurrentHashMap<String, Long> read = new ConcurrentHashMap<>();
            SharedPreferences prefs = preferences;
            if (prefs != null) {
                long now = System.currentTimeMillis();
                for (String entry : prefs.getStringSet(LOCAL_READ_CHATS, Collections.emptySet())) {
                    int at = entry.lastIndexOf(':');
                    if (at <= 0) continue;
                    try {
                        long marked = Long.parseLong(entry.substring(at + 1));
                        if (now - marked <= LOCAL_READ_TTL) read.put(entry.substring(0, at), marked);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            localReadChats = read;
            return read;
        }
    }

    /** The chat was just opened with its Seen held back, so it counts as read here from this moment on. */
    static void markChatReadLocally(Object chat) {
        if (chat == null) return;
        try {
            if (!enabled(LOCAL_READ_KEY)) return;
            String key = String.valueOf(chat);
            // #286: as with Mark as read here, Messenger's own data didn't change, so its chat list kept a row it drew
            // unread until the list was left and opened again. Only a row the list last drew unread needs that, which
            // keeps the read in an open chat, which runs again with each new message, from reloading the list each time.
            boolean drawnUnread = askedUnread(key);
            if (drawnUnread) markChanging(key);
            if (rememberChatRead(chat) && drawnUnread) ChatHiding.refreshLists();
        } catch (RuntimeException error) {
            hookFailed(LOCAL_READ_KEY, "Can't keep a chat read on this phone", error);
        }
    }

    /** Whether a row the chat list asked about lately for [key] got unread for an answer. */
    private static boolean askedUnread(String key) {
        Asked[] seen = askedLately.get(key);
        if (seen == null) return false;
        for (Asked asked : seen) if (!asked.read) return true;
        return false;
    }

    /** Keeps the chat as read here from this moment on. False for a chat with no key to keep it under. */
    private static boolean rememberChatRead(Object chat) {
        String key = String.valueOf(chat);
        if (key.isEmpty()) return false;
        long now = System.currentTimeMillis();
        ConcurrentHashMap<String, Long> marks = localReadMarks();
        Long already = marks.get(key);
        if (already != null && already >= now) return true;
        marks.put(key, now);
        storeLocalReads(marks, key, now);
        return true;
    }

    /** Saves the marks, newest first with the chat just read ahead of its ties, and drops the ones past the cap or too old. */
    private static void storeLocalReads(ConcurrentHashMap<String, Long> marks, String latest, long now) {
        synchronized (LOCAL_READ_LOCK) {
            List<Map.Entry<String, Long>> entries = new ArrayList<>(marks.entrySet());
            Collections.sort(entries, (first, second) -> {
                if (first.getKey().equals(second.getKey())) return 0;
                if (first.getKey().equals(latest)) return -1;
                if (second.getKey().equals(latest)) return 1;
                return Long.compare(second.getValue(), first.getValue());
            });
            Set<String> kept = new HashSet<>();
            for (Map.Entry<String, Long> entry : entries) {
                if (kept.size() >= LOCAL_READ_CHATS_MAX || now - entry.getValue() > LOCAL_READ_TTL) {
                    marks.remove(entry.getKey(), entry.getValue());
                    continue;
                }
                kept.add(entry.getKey() + ":" + entry.getValue());
            }
            SharedPreferences prefs = preferences;
            if (prefs != null) prefs.edit().putStringSet(LOCAL_READ_CHATS, kept).apply();
        }
    }

    /**
     * Mark as read stays on this phone. Messenger's own Mark as read asks right before it tells Messenger, which is
     * also what shows the other person Seen. With the switch on the chat is read here from this moment, and a yes
     * holds Messenger's call back, so nobody is told.
     */
    static final String LOCAL_MARK_KEY = "mark_read_locally";

    public static boolean markedReadHere(Object chat) {
        try {
            if (chat == null || !enabled(LOCAL_MARK_KEY)) return false;
            markChanging(String.valueOf(chat));
            if (!rememberChatRead(chat)) return false;
            // Messenger's own data didn't change, so its chat list wouldn't draw the row again by itself.
            ChatHiding.refreshLists();
            return true;
        } catch (RuntimeException error) {
            hookFailed(LOCAL_MARK_KEY, "Can't mark a chat read on this phone only", error);
            return false;
        }
    }

    /**
     * Messenger's own Mark as unread, on its way out. A chat read on this phone stops counting as read here, or the
     * chat list would go on showing it read whatever Messenger did.
     */
    public static void markedUnreadHere(Object chat) {
        try {
            if (chat == null) return;
            ConcurrentHashMap<String, Long> marks = localReadMarks();
            String key = String.valueOf(chat);
            if (!marks.containsKey(key)) return;
            markChanging(key);
            marks.remove(key);
            storeLocalReads(marks, "", System.currentTimeMillis());
            // Messenger already had this chat unread, so its own call changes nothing and the row wouldn't redraw.
            ChatHiding.refreshLists();
            // Nor would the badge count it again on its own.
            UnreadBadge.drop(key);
        } catch (RuntimeException error) {
            hookFailed(LOCAL_READ_KEY, "Can't turn a chat read on this phone back to unread", error);
        }
    }

    /**
     * The chat list's unread check, asked for the bold row, the "n new messages" line and the Chats badge alike. A
     * chat read on this phone answers read until a message newer than that moment lands in it.
     */
    static boolean chatReadLocally(Object chat, Object summary, long newestMessage) {
        try {
            if (chat == null || !readHereOn()) return false;
            String key = String.valueOf(chat);
            Boolean before = summary == null ? null : answeredBeforeTheMark(key, summary);
            if (before != null) return before;
            Long marked = localReadMarks().get(key);
            boolean read = marked != null && marked >= newestMessage;
            if (summary != null) noteAsked(key, summary, read);
            return read;
        } catch (RuntimeException error) {
            hookFailed(LOCAL_READ_KEY, "Can't tell whether a chat was read on this phone", error);
            return false;
        }
    }

    static boolean chatReadLocally(Object chat, long newestMessage) {
        return chatReadLocally(chat, null, newestMessage);
    }

    /** Whether either switch that keeps chats read on this phone is on. Off, Pause and safe mode answer no. */
    static boolean readHereOn() {
        return enabled(LOCAL_READ_KEY) || enabled(LOCAL_MARK_KEY);
    }

    /**
     * The unread check's own comparison, handed over with Messenger's answer: below zero for unread. A chat read on
     * this phone answers read (zero) until something newer lands in it, and every other chat keeps Messenger's
     * answer. A chat Messenger still counts unread but this phone read is noted for the badge (#222), which takes it
     * off Messenger's total.
     */
    public static int chatReadHere(Object chat, Object summary, long newestMessage, int stock) {
        boolean read = chatReadLocally(chat, summary, newestMessage);
        if (chat != null) {
            try {
                String key = String.valueOf(chat);
                Long marked = readHereOn() ? localReadMarks().get(key) : null;
                UnreadBadge.note(key, newestMessage, stock < 0 && marked != null && marked >= newestMessage);
            } catch (RuntimeException error) {
                hookFailed(LOCAL_READ_KEY, "Can't count a chat read on this phone off the badge", error);
            }
        }
        return read ? 0 : stock;
    }

    /**
     * Messenger keeps a row as drawn when the row it reads back compares equal to the one on screen, and that
     * comparison asks the unread check about both rows' summaries. Right after Mark as read or Mark as unread here
     * both would answer the same, so the row would never redraw. For a moment a summary asked about before the change
     * keeps the answer it got then, which makes the row read back differ from the one on screen.
     */
    static final long LOCAL_MARK_SETTLE_MILLIS = 5000L;
    private static final int ASKED_PER_CHAT = 4;
    /** The last few summaries asked about per chat, newest first, each with the answer it got. */
    private static final ConcurrentHashMap<String, Asked[]> askedLately = new ConcurrentHashMap<>();
    /** Per chat whose mark just changed: what its summaries got before the change, until the moment is up. */
    private static final ConcurrentHashMap<String, Settling> settling = new ConcurrentHashMap<>();

    private static final class Asked {
        final WeakReference<Object> summary;
        final boolean read;

        Asked(Object summary, boolean read) {
            this.summary = new WeakReference<>(summary);
            this.read = read;
        }
    }

    private static final class Settling {
        final Asked[] asked;
        final long until;

        Settling(Asked[] asked, long until) {
            this.asked = asked;
            this.until = until;
        }
    }

    private static void noteAsked(String key, Object summary, boolean read) {
        Asked[] seen = askedLately.get(key);
        if (seen != null && seen.length > 0 && seen[0].summary.get() == summary && seen[0].read == read) return;
        List<Asked> next = new ArrayList<>(ASKED_PER_CHAT);
        next.add(new Asked(summary, read));
        if (seen != null) {
            for (Asked old : seen) {
                Object kept = old.summary.get();
                if (next.size() < ASKED_PER_CHAT && kept != null && kept != summary) next.add(old);
            }
        }
        askedLately.put(key, next.toArray(new Asked[0]));
    }

    private static Boolean answeredBeforeTheMark(String key, Object summary) {
        Settling held = settling.get(key);
        if (held == null) return null;
        if (SystemClock.uptimeMillis() > held.until) {
            settling.remove(key, held);
            return null;
        }
        for (Asked asked : held.asked) {
            if (asked.summary.get() == summary) return asked.read;
        }
        return null;
    }

    /** Call right before the chat's mark changes, while what the list was told is still what it was told. */
    private static void markChanging(String key) {
        Asked[] seen = askedLately.remove(key);
        if (seen == null) settling.remove(key);
        else settling.put(key, new Settling(seen, SystemClock.uptimeMillis() + LOCAL_MARK_SETTLE_MILLIS));
    }

    static void resetLocalMarksForTests() {
        askedLately.clear();
        settling.clear();
    }

    /**
     * Record the account and thread only after the native composer dispatch returns. Hide the keyboard after you send
     * (#224) shares the hook, so ComposerBox hears of the message first.
     */
    public static void noteMessageSent(Object session, Object thread) {
        ComposerBox.messageSent();
        if (session != null && thread != null && wouldUse("hide_read_receipts")) {
            lastReply = new ReplyMarker(session, thread, SystemClock.elapsedRealtime());
        }
    }
    public static boolean keepUnsent() { return wouldUse("keep_unsent"); }
    public static boolean viewStoriesAnonymously() { return enabled("anonymous_stories"); }

    /**
     * View stories anonymously's gate in the story mark-read handler: true keeps the seen from going out. The card it
     * held goes to the Mark as seen button (#169), whose tap runs the same handler while this lets it through.
     */
    public static boolean holdStorySeen(Object handler, Object card, int flag) {
        if (StoryEye.replaying() || !viewStoriesAnonymously()) return false;
        try {
            StoryEye.hold(handler, card, flag != 0);
        } catch (RuntimeException error) {
            hookFailed("anonymous_stories", "Can't keep the story for the Mark as seen button", error);
        }
        return true;
    }
    public static boolean saveAnyStory() { return enabled("save_stories"); }

    /** Story cards read on this phone, as "account:card:time kept". A story is up for a day; each entry lasts two. */
    static final String SEEN_STORIES = "anonymous_seen_stories";
    static final long SEEN_STORY_TTL = 48 * 60 * 60 * 1000L;
    private static final Object SEEN_STORIES_LOCK = new Object();

    /** Messenger's session hashes its user ID, so an account keeps its key across restarts and never shares it. */
    static String storyAccount(Object session) { return session == null ? "-" : Integer.toHexString(session.hashCode()); }

    /**
     * Messenger just marked a story card read on this phone. With the switch on, the server never hears about it, so
     * the card is kept for its account until the next launch can hand it back.
     */
    public static void markStorySeen(Object session, String cardId) {
        if (cardId == null || cardId.isEmpty()) return;
        try {
            if (!enabled("anonymous_stories")) return;
            String card = storyAccount(session) + ":" + cardId + ":";
            long now = System.currentTimeMillis();
            synchronized (SEEN_STORIES_LOCK) {
                Set<String> kept = new HashSet<>();
                for (String entry : preferences.getStringSet(SEEN_STORIES, Collections.emptySet())) {
                    if (!entry.startsWith(card) && !seenStoryExpired(entry, now)) kept.add(entry);
                }
                kept.add(card + now);
                preferences.edit().putStringSet(SEEN_STORIES, kept).apply();
            }
            clearStoryRings(cardId);
        } catch (RuntimeException error) {
            hookFailed("anonymous_stories", "Can't keep a story marked seen", error);
        }
    }

    static final int STORY_RING_CARDS = 512;
    private static final int STORY_RING_COPIES = 8;
    /**
     * Story previews Messenger built while their card was still new, by card ID. Messenger keeps a preview in its
     * story cache once it's built, so opening the card has to clear the ring of the ones still around.
     */
    static final Map<String, List<WeakReference<Object>>> storyRings =
        new LinkedHashMap<String, List<WeakReference<Object>>>(16, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<String, List<WeakReference<Object>>> eldest) {
                return size() > STORY_RING_CARDS;
            }
        };
    /** The patch adds this static method to Messenger's story preview. It asks storyRingSeen, then clears the ring. */
    static final String STORY_RING_HELPER = "hushmessengerStoryRing";

    /**
     * Messenger built a story preview, and the new-story ring in the chat list reads it. Messenger sets that ring from
     * the server's seen state and never looks at the cards read on this phone, so with the switch on a card kept here
     * counts as seen. Card IDs don't depend on the account, so a card any account here opened counts.
     */
    public static boolean storyRingSeen(Object preview, String cardId) {
        if (preview == null || cardId == null || cardId.isEmpty()) return false;
        try {
            if (!wouldUse("anonymous_stories")) return false;
            if (storyKept(cardId, System.currentTimeMillis())) return enabled("anonymous_stories");
            synchronized (storyRings) {
                List<WeakReference<Object>> previews = storyRings.get(cardId);
                if (previews == null) storyRings.put(cardId, previews = new ArrayList<>());
                previews.removeIf(ref -> ref.get() == null || ref.get() == preview);
                if (previews.size() >= STORY_RING_COPIES) previews.remove(0);
                previews.add(new WeakReference<>(preview));
            }
            return false;
        } catch (RuntimeException error) {
            hookFailed("anonymous_stories", "Can't check a story ring", error);
            return false;
        }
    }

    static boolean storyKept(String cardId, long now) {
        for (String entry : preferences.getStringSet(SEEN_STORIES, Collections.emptySet())) {
            int card = entry.indexOf(':');
            int time = entry.lastIndexOf(':');
            if (card >= 0 && time > card && entry.substring(card + 1, time).equals(cardId) && !seenStoryExpired(entry, now)) return true;
        }
        return false;
    }

    /** Runs the preview's own helper again on each preview still around for a card that was just kept. */
    private static void clearStoryRings(String cardId) {
        List<WeakReference<Object>> previews;
        synchronized (storyRings) {
            previews = storyRings.remove(cardId);
        }
        if (previews == null) return;
        for (WeakReference<Object> ref : previews) {
            Object preview = ref.get();
            if (preview == null) continue;
            try {
                preview.getClass().getMethod(STORY_RING_HELPER, preview.getClass()).invoke(null, preview);
            } catch (ReflectiveOperationException | RuntimeException error) {
                hookFailed("anonymous_stories", "Can't clear a story ring", error);
            }
        }
    }

    /**
     * Each session starts Messenger's set of cards read on this phone empty, and its story lists count a card in it
     * as seen. This puts back the cards the session's account opened while the switch was on.
     */
    public static void seedSeenStories(Set<String> readOnPhone, Object session) {
        if (readOnPhone == null) return;
        try {
            if (!wouldUse("anonymous_stories")) return;
            String account = storyAccount(session) + ":";
            long now = System.currentTimeMillis();
            for (String entry : preferences.getStringSet(SEEN_STORIES, Collections.emptySet())) {
                int time = entry.lastIndexOf(':');
                if (entry.startsWith(account) && time > account.length() && !seenStoryExpired(entry, now)) {
                    readOnPhone.add(entry.substring(account.length(), time));
                }
            }
        } catch (RuntimeException error) {
            hookFailed("anonymous_stories", "Can't restore stories marked seen", error);
        }
    }

    static boolean seenStoryExpired(String entry, long now) {
        int time = entry.lastIndexOf(':');
        if (time < 0) return true;
        try {
            return now - Long.parseLong(entry.substring(time + 1)) > SEEN_STORY_TTL;
        } catch (NumberFormatException error) {
            return true;
        }
    }

    /** The icon stays hidden only while the Menu row that replaces it exists. */
    static boolean drawerIconHidden() {
        SharedPreferences prefs = preferences;
        return installed.contains("menu_row") && prefs != null && prefs.getBoolean("hide_drawer_icon", false);
    }

    /** Set the first time settings open from the long-press shortcut, which proves that way in works on this phone. */
    static final String SHORTCUT_USED = "shortcut_used";

    static void noteShortcutUsed() {
        SharedPreferences prefs = preferences;
        if (prefs != null && !prefs.getBoolean(SHORTCUT_USED, false)) prefs.edit().putBoolean(SHORTCUT_USED, true).apply();
    }

    /**
     * The patched build a long press on the logo last opened settings on, the same proof for that way in. It holds for
     * that build only: after an update or a repatch the patch can still find the logo's handler while Messenger never
     * calls it, so one press has to work again.
     */
    static final String LOGO_USED = "logo_used_build";

    static boolean logoPressProven(Context context) {
        SharedPreferences prefs = preferences;
        String build = patchedBuild(context);
        return prefs != null && build != null && build.equals(prefs.getString(LOGO_USED, null));
    }

    /**
     * This Messenger install and the HushMessenger version patched into it. A Root Mount repatch keeps Messenger's
     * install time, so the version is what tells a new patch apart. Null when the install time is unknown.
     */
    static String patchedBuild(Context context) {
        Long install = installedAt(context);
        return install == null ? null : install + "/" + BuildConfig.VERSION_NAME;
    }

    private static volatile Long installedAt;

    /** When this Messenger install went in, read once: an update or a repatch ends the process. Null when unknown. */
    static Long installedAt(Context context) {
        Long known = installedAt;
        if (known != null || context == null) return known;
        try {
            known = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).lastUpdateTime;
        } catch (android.content.pm.PackageManager.NameNotFoundException | RuntimeException error) {
            return null;
        }
        installedAt = known;
        return known;
    }

    /**
     * The Menu row can stay out only once another way in has opened settings here and is still on: the logo long press,
     * or the long-press shortcut while it's published. If neither is left, as after a Root Mount start that couldn't
     * publish the shortcut, the row comes back.
     */
    static boolean menuRowCanHide() {
        SharedPreferences prefs = preferences;
        if (prefs == null) return false;
        if (logoPressOn() && logoPressProven(appContext)) return true;
        return !prefs.getBoolean(HIDE_ICON_SHORTCUTS, false) && prefs.getBoolean(SHORTCUT_USED, false)
            && HostScreens.controlsShortcutPresent(appContext);
    }

    static boolean menuRowHidden() {
        SharedPreferences prefs = preferences;
        return prefs != null && prefs.getBoolean("hide_menu_row", false) && menuRowCanHide();
    }

    /** Recorded with the Menu row only when the long press on the Messenger logo at the top of Chats went in too. */
    static final String LOGO_LONG_PRESS = "logo_long_press";

    static boolean logoOpensSettings() {
        return installed.contains(LOGO_LONG_PRESS);
    }

    /**
     * The ways back into settings each have a switch (HushFacebook#146): these two, Hide the Menu row and Hide app
     * drawer icon. They aren't controls, so Pause and safe mode leave them as they are, since each is a way back in to
     * undo either.
     */
    static final String HIDE_ICON_SHORTCUTS = "hide_icon_shortcuts";
    static final String HIDE_LOGO_PRESS = "hide_logo_press";

    /** Whether a long press on the Messenger logo opens settings: patched in and not switched off. */
    static boolean logoPressOn() {
        SharedPreferences prefs = preferences;
        return logoOpensSettings() && (prefs == null || !prefs.getBoolean(HIDE_LOGO_PRESS, false));
    }

    /** Whether the settings icon in the app drawer is there to tap, which a Root Mount install never has. */
    static boolean drawerIconShown(Context context) {
        if (context == null || drawerIconHidden()) return false;
        try {
            android.content.pm.PackageManager packages = context.getPackageManager();
            android.content.ComponentName alias = new android.content.ComponentName(context, SettingsActivity.DRAWER_ALIAS);
            packages.getActivityInfo(alias, android.content.pm.PackageManager.MATCH_DISABLED_COMPONENTS);
            return !HostScreens.hosted(context);
        } catch (android.content.pm.PackageManager.NameNotFoundException | RuntimeException missing) {
            return false;
        }
    }

    /**
     * Whether Patch controls and Restart Messenger belong on the app icon's long-press menu: their switch, or on anyway
     * when no other way back in is left. The Menu row counts whenever it's patched in, since it comes back by itself
     * once the shortcut and the logo press are both gone.
     */
    static boolean iconShortcutsShown(Context context) {
        SharedPreferences prefs = preferences;
        if (prefs == null || !prefs.getBoolean(HIDE_ICON_SHORTCUTS, false)) return true;
        return !(logoPressOn() || installed.contains("menu_row") || drawerIconShown(context));
    }

    /**
     * Whether [key], one of the hide switches for a way back in, can be turned on: only while another way stays. One
     * already on can always be turned off.
     */
    private static boolean anotherWayIn(String key) {
        SharedPreferences prefs = preferences;
        if (prefs == null || prefs.getBoolean(key, false)) return true;
        Context context = appContext;
        boolean menuRow = installed.contains("menu_row") && !menuRowHidden();
        if (HIDE_ICON_SHORTCUTS.equals(key)) return logoPressOn() || menuRow || drawerIconShown(context);
        return iconShortcutsShown(context) || menuRow || drawerIconShown(context);
    }

    private static final String KEPT_UNSENT_KEY = "kept_unsent_ids";
    /** The same ids, oldest first, one per line. The set has no order, so this one says which go first at the limit. */
    private static final String KEPT_UNSENT_ORDER_KEY = "kept_unsent_order";
    static final int KEPT_UNSENT_LIMIT = 4096;
    private static final Object KEPT_UNSENT_LOCK = new Object();

    public static void recordUnsent(String messageId) {
        if (messageId == null || messageId.isEmpty() || !wouldUse("keep_unsent")) return;
        SharedPreferences prefs = preferences;
        if (prefs == null) return;
        synchronized (KEPT_UNSENT_LOCK) {
            Set<String> previous = prefs.getStringSet(KEPT_UNSENT_KEY, Collections.emptySet());
            if (previous.size() > KEPT_UNSENT_LIMIT || !previous.contains(messageId)) {
                String[] order = prefs.getString(KEPT_UNSENT_ORDER_KEY, "").split("\n");
                Set<String> ordered = new HashSet<>(Arrays.asList(order));
                // Ids kept before the order was written have no known age, so they count as the oldest.
                LinkedHashSet<String> ids = new LinkedHashSet<>();
                for (String id : previous) if (!ordered.contains(id)) ids.add(id);
                for (String id : order) if (previous.contains(id)) ids.add(id);
                ids.remove(messageId);
                ids.add(messageId);
                Iterator<String> oldest = ids.iterator();
                for (int extra = ids.size() - KEPT_UNSENT_LIMIT; extra > 0; extra--) {
                    oldest.next();
                    oldest.remove();
                }
                prefs.edit().putStringSet(KEPT_UNSENT_KEY, new HashSet<>(ids))
                    .putString(KEPT_UNSENT_ORDER_KEY, String.join("\n", ids)).apply();
            }
        }
        activeAt.put("keep_unsent", System.currentTimeMillis());
    }

    public static boolean isKeptUnsent(String messageId) {
        if (messageId == null) return false;
        SharedPreferences prefs = preferences;
        if (prefs == null) return false;
        return prefs.getStringSet(KEPT_UNSENT_KEY, Collections.emptySet()).contains(messageId);
    }

    public static String labelKeptUnsent(String text, String messageId) {
        if (text == null) return text;
        if (wouldUse("keep_unsent") && isKeptUnsent(messageId)) return HiddenWords.mask("[unsent] " + text);
        return ChatTranslate.show(HiddenWords.mask(text));
    }

    public static boolean suppressUnsent(boolean original, String messageId) {
        if (original && wouldUse("keep_unsent") && isKeptUnsent(messageId)) return false;
        return original;
    }

    static final int ROW_TEXT_LIMIT = 1024;
    /**
     * The words encrypted chat rows showed, newest use last: by threading id (else message id), and by the time and
     * sender the row was sent with ({@link #rowStamp}). An unsent message's row comes back with no text, or is swapped
     * for a "deleted a message" row at the same time and sender, so this is where its words come from while Messenger
     * keeps running.
     */
    static final Map<String, String> ROW_TEXT = Collections.synchronizedMap(new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > ROW_TEXT_LIMIT;
        }
    });

    /**
     * Whether an encrypted chat's rows go through {@link #labelKeptUnsentRow} at all. Hide messages with your words
     * reads the same rows, to show {@link HiddenWords#MASK} instead of a message's words, so either switch sends them
     * through and each path inside checks its own switch again.
     */
    public static boolean watchesUnsentRows() {
        boolean unsent = wouldUse("keep_unsent");
        // Reads the words kept by an earlier run, on its own thread, before the first row asks for them.
        if (unsent) UnsentWords.warmUp();
        return unsent || HiddenWords.wanted();
    }

    /**
     * The words kept for [key], from this run or an earlier one. {@link #ROW_TEXT} empties when Messenger is swiped
     * away, so an unsend seen before that reads its words back from {@link UnsentWords} instead (#70, #172).
     */
    private static String keptWords(String key) {
        if (key == null) return null;
        String words = ROW_TEXT.get(key);
        return words != null ? words : UnsentWords.words(key);
    }

    /**
     * The message_content_type and subtype of the row 587 puts in an encrypted chat when a message there is unsent: "X
     * deleted a message", with the unsent message's time and sender but ids of its own, while the message's own row is
     * hidden.
     */
    static final int UNSENT_PLACEHOLDER_TYPE = 5;
    static final int UNSENT_PLACEHOLDER_SUBTYPE = 1;

    /**
     * Which row or notification line put each stamp's words in {@link #ROW_TEXT}. Two messages from one sender in the same
     * millisecond share a stamp, so it holds {@link #SHARED_STAMP} from then on and neither one's words are used for it.
     */
    static final Map<String, String> STAMP_OWNER = Collections.synchronizedMap(new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > ROW_TEXT_LIMIT;
        }
    });
    /** No row or line key is empty, so an empty owner marks a stamp two messages share. */
    static final String SHARED_STAMP = "";

    /** The key a row's words are kept under by when and by whom it was sent. Null when the row has no time. */
    static String rowStamp(long timestamp, long senderId) {
        return timestamp > 0 ? "at:" + timestamp + ":" + senderId : null;
    }

    /** The key a notification line's words are kept under by when it was sent, its sender being unknown there. */
    static String lineStamp(long timestamp) {
        return timestamp > 0 ? "at:" + timestamp : null;
    }

    /** Keeps [text] under [stamp] for the message [owner], unless another message already has that stamp. */
    static void rememberStamp(String stamp, String owner, String text) {
        if (stamp == null) return;
        synchronized (STAMP_OWNER) {
            String had = STAMP_OWNER.get(stamp);
            if (had == null || had.equals(owner)) {
                STAMP_OWNER.put(stamp, owner);
                ROW_TEXT.put(stamp, text);
            } else if (!had.equals(SHARED_STAMP)) {
                STAMP_OWNER.put(stamp, SHARED_STAMP);
                ROW_TEXT.remove(stamp);
            }
        }
    }

    /**
     * The text an encrypted chat's row shows. A row whose message was unsent while Keep unsent messages was on shows the
     * words it had, marked [unsent], and so does the "deleted a message" row Messenger shows in its place; any other
     * row's text is remembered for the day its message is unsent.
     */
    public static String labelKeptUnsentRow(String text, String messageId, String threadingId, long timestamp, long senderId,
                                            int contentType, int contentSubtype) {
        return ChatTranslate.show(HiddenWords.mask(keptUnsentRowText(text, messageId, threadingId, timestamp, senderId, contentType,
            contentSubtype)));
    }

    /** The same row's text, before hidden words are taken out of it. Keep unsent messages' own half. */
    private static String keptUnsentRowText(String text, String messageId, String threadingId, long timestamp, long senderId,
                                            int contentType, int contentSubtype) {
        try {
            // Rows reach here for hidden words alone, and nothing below is this control's business then.
            if (!wouldUse("keep_unsent")) return text;
            String key = threadingId != null && !threadingId.isEmpty() ? threadingId : messageId;
            if (key == null || key.isEmpty()) return text;
            boolean hasText = text != null && !text.isEmpty();
            String stamp = rowStamp(timestamp, senderId);
            if (contentType == UNSENT_PLACEHOLDER_TYPE && contentSubtype == UNSENT_PLACEHOLDER_SUBTYPE) {
                String words = stamp == null ? null : keptWords(stamp);
                String under = stamp;
                if (words == null && stamp != null) {
                    under = lineStamp(timestamp);
                    words = keptWords(under);
                }
                if (words == null) return text;
                // This row is the unsend, so its words are worth keeping for the next run of Messenger.
                UnsentWords.keep(under, words);
                return "[unsent] " + words;
            }
            if (!isKeptUnsent(threadingId) && !isKeptUnsent(messageId)) {
                if (hasText) {
                    ROW_TEXT.put(key, text);
                    rememberStamp(stamp, key, text);
                }
                return text;
            }
            String original = hasText ? text : keptWords(key);
            String under = key;
            // A notification keeps its words under the message id, and the row may have been keyed by its threading id.
            if (original == null && messageId != null && !messageId.equals(key)) {
                under = messageId;
                original = keptWords(under);
            }
            if (original == null) return text;
            UnsentWords.keep(under, original);
            return "[unsent] " + original;
        } catch (Throwable failure) {
            hookFailedPrivately("keep_unsent", "Can't show an unsent message", failure);
            return text;
        }
    }

    /**
     * Messenger is about to take [messageId] out of its notification because it was unsent. The message log marks it
     * Unsent, and with Keep unsent messages on the answer is true, so Messenger leaves the notification showing it. The
     * words the notification shows are kept too, for the encrypted chat's row, which comes back with none.
     */
    public static boolean unsentRecall(String messageId) {
        try {
            if (wouldUse(MessageLog.KEY)) MessageLog.markUnsent(messageId);
            if (messageId == null || messageId.isEmpty() || !wouldUse("keep_unsent")) return false;
            if (!ROW_TEXT.containsKey(messageId)) {
                try {
                    ChatNotifications.Line shown = ChatNotifications.line(appContext, messageId);
                    if (shown != null && shown.text != null && !shown.text.isEmpty()) {
                        ROW_TEXT.put(messageId, shown.text);
                        // The chat's "deleted a message" row finds it by the line's time.
                        String stamp = lineStamp(shown.time);
                        rememberStamp(stamp, messageId, shown.text);
                        // Kept for the next run of Messenger too, under both keys the row looks under.
                        UnsentWords.keep(messageId, shown.text);
                        UnsentWords.keep(stamp, shown.text);
                    }
                } catch (RuntimeException unreadable) {
                    // The row's own earlier text can still answer.
                }
            }
            recordUnsent(messageId);
            return true;
        } catch (Throwable failure) {
            hookFailedPrivately("keep_unsent", "Can't keep an unsent message's notification", failure);
            return false;
        }
    }

    /** Android's standard color emoji font, used when the phone can't say which font it draws emoji with. */
    static final String NOTO_EMOJI_FONT = "/system/fonts/NotoColorEmoji.ttf";
    /** Null asks Android which font it draws emoji with. Tests point this at a missing file. */
    static volatile String systemEmojiFont;
    /** Read without a lock by every hook thread that draws emoji, and loaded once under Settings.class. */
    static volatile android.graphics.Typeface systemEmoji;
    static volatile boolean systemEmojiMissing;
    /** Which font the emoji typeface came from, for diagnostics and tests. */
    static volatile String systemEmojiSource;

    /**
     * #349: the address of Meta's own picture of an emoji, which Messenger draws over an emoji sent on its own (the big
     * one) a moment after drawing it in the font. While Use system emoji is in effect there's none, so the emoji stays
     * in your phone's style or your own font. Off, Pause, safe mode and a font that didn't load hand the address back.
     */
    public static String remoteEmojiPicture(String address) {
        if (address == null) return null;
        try {
            return systemEmojiTypeface() != null ? null : address;
        } catch (Throwable failure) {
            hookFailedPrivately("use_system_emoji", "Can't keep a big emoji in your emoji font", failure);
            return address;
        }
    }

    public static android.graphics.Typeface systemEmojiTypeface() {
        // Checked before enabled(), so a font that failed to load doesn't count as a use.
        if (systemEmojiMissing || !enabled("use_system_emoji")) return null;
        android.graphics.Typeface loaded = systemEmoji;
        if (loaded != null) return loaded;
        synchronized (Settings.class) {
            // Another thread may have loaded it, or failed to, while this one waited.
            if (systemEmojiMissing) return null;
            if (systemEmoji != null) return systemEmoji;
            try {
                // #255: an emoji font picked in settings takes the phone's place. One that won't load leaves the phone's.
                java.io.File own = OwnEmojiFont.picked(appContext);
                android.graphics.Typeface picked = own == null ? null : OwnEmojiFont.load(own);
                if (picked != null) {
                    systemEmojiShaped = null;
                    systemEmojiSource = own.getPath();
                    systemEmoji = picked;
                    logEmoji("your own emoji font, source " + own.getPath());
                    return picked;
                }
                if (own != null) android.util.Log.w("HushMessenger", "use_system_emoji: your own emoji font didn't load, using the phone's");
                // Samsung, many other phones and emoji modules draw emoji with a font other than NotoColorEmoji.ttf (#25).
                String font = systemEmojiFont;
                android.graphics.Typeface shaped = font == null ? shapedEmojiTypeface() : null;
                if (shaped != null) {
                    systemEmoji = shaped;
                } else {
                    String path = font != null ? font : NOTO_EMOJI_FONT;
                    android.graphics.Typeface typeface = android.graphics.Typeface.createFromFile(path);
                    systemEmojiSource = path;
                    systemEmoji = typeface;
                }
            } catch (Exception error) {
                // The font file won't appear later, so Messenger's own emoji stay without retrying on every draw.
                systemEmojiMissing = true;
                hookFailed("use_system_emoji", "Can't load the system emoji font", error);
            }
            return systemEmoji;
        }
    }

    /** Default emoji presentation, so Android picks its emoji font rather than a text symbol font. */
    static final String EMOJI_PROBE = "😀";

    /**
     * Android 12 and newer report the font they shape an emoji with, which is the phone's own emoji set. The typeface
     * keeps Android's usual fallback, so flags in a separate font still draw. Null means use the font file path instead.
     */
    static android.graphics.Typeface shapedEmojiTypeface() {
        if (android.os.Build.VERSION.SDK_INT < 31) return null;
        try {
            android.graphics.text.PositionedGlyphs glyphs = android.graphics.text.TextRunShaper.shapeTextRun(
                EMOJI_PROBE, 0, EMOJI_PROBE.length(), 0, EMOJI_PROBE.length(), 0f, 0f, false, new android.graphics.Paint());
            // Glyph 0 is the missing-glyph box: the phone has no emoji font, so Messenger's set should stay.
            if (glyphs.glyphCount() == 0 || glyphs.getGlyphId(0) == 0) return null;
            android.graphics.fonts.Font font = glyphs.getFont(0);
            systemEmojiShaped = font;
            java.io.File file = font.getFile();
            android.graphics.Typeface typeface;
            if (file != null && file.canRead()) {
                typeface = android.graphics.Typeface.createFromFile(file);
            } else {
                // Updated emoji fonts can live where the app can't open them; the shaped font is already loaded.
                typeface = new android.graphics.Typeface.CustomFallbackBuilder(
                    new android.graphics.fonts.FontFamily.Builder(font).build()).setSystemFallback("sans-serif").build();
            }
            systemEmojiSource = file != null ? file.getPath() : "shaped emoji font";
            return typeface;
        } catch (RuntimeException error) {
            android.util.Log.w("HushMessenger", "Can't find the phone's emoji font, using " + NOTO_EMOJI_FONT, error);
            return null;
        }
    }

    /** The android.graphics.fonts.Font Android shaped the emoji probe with; Object so Android 9 never resolves the type. */
    static volatile Object systemEmojiShaped;
    /** Messenger's downloaded FacebookEmoji.ttf, recorded as Messenger loads it. */
    static volatile java.io.File messengerEmojiFile;
    static java.io.File mergedEmojiFile;
    static android.graphics.Typeface mergedEmoji;
    static int mergeTries;

    /** Where Messenger's emoji font was the last time it loaded, kept across runs. */
    static final String EMOJI_FONT_PATH = "messenger_emoji_font";

    /** Messenger's emoji font holder hands over its font file as Messenger builds it. */
    public static void messengerEmojiFont(java.io.File file) {
        messengerEmojiFile = file;
        logEmoji("Messenger emoji font " + (file == null ? "null" : file.getName() + " " + file.length() + " bytes"));
        SharedPreferences prefs = preferences;
        if (file != null && prefs != null && !file.getPath().equals(prefs.getString(EMOJI_FONT_PATH, null)))
            prefs.edit().putString(EMOJI_FONT_PATH, file.getPath()).apply();
    }

    /** The font file Messenger loaded on an earlier run, while it's still there. */
    static java.io.File rememberedEmojiFont() {
        SharedPreferences prefs = preferences;
        String path = prefs == null ? null : prefs.getString(EMOJI_FONT_PATH, null);
        java.io.File file = path == null ? null : new java.io.File(path);
        return file != null && file.isFile() ? file : null;
    }

    static volatile String lastEmojiLog;

    /** One line per change, so a report's logcat shows which emoji path a phone took. */
    static void logEmoji(String state) {
        if (state.equals(lastEmojiLog)) return;
        lastEmojiLog = state;
        android.util.Log.i("HushMessenger", "use_system_emoji: " + state);
    }

    /**
     * Wraps every return of Messenger's emoji typeface getter. The phone's emoji font has no glyph for Messenger's own
     * Like (U+F0000) and similar private characters, so Android 10 and newer draw those from Messenger's font (#34).
     */
    public static android.graphics.Typeface systemEmojiTypeface(android.graphics.Typeface messenger) {
        android.graphics.Typeface system = systemEmojiTypeface();
        if (system == null) return messenger;
        java.io.File file = messengerEmojiFile;
        // After an update Messenger can ask before its font has loaded and keeps that first answer for the whole run, so
        // the chat list would lose the Like until the next restart. The font file from the last run stands in until then.
        if (file == null) file = rememberedEmojiFont();
        if (file == null || android.os.Build.VERSION.SDK_INT < 29) {
            logEmoji("phone emoji only (" + (file == null ? "no Messenger font file yet" : "Android " + android.os.Build.VERSION.SDK_INT)
                + "), source " + systemEmojiSource);
            likeWithoutFont = true;
            return system;
        }
        synchronized (Settings.class) {
            // A merge that failed gets a couple more tries on the same file, since a font still being written fails once.
            if (!file.equals(mergedEmojiFile) || (mergedEmoji == null && mergeTries < 3)) {
                if (!file.equals(mergedEmojiFile)) mergeTries = 0;
                mergeTries++;
                mergedEmojiFile = file;
                mergedEmoji = null;
                try {
                    mergedEmoji = withMessengerFallback(file);
                } catch (Exception error) {
                    // The phone's emoji still apply; only Messenger's private characters stay as boxes.
                    hookFailedPrivately("use_system_emoji", "Can't add Messenger's emoji font behind the phone's", error);
                }
            }
            logEmoji(mergedEmoji != null ? "phone emoji with Messenger's font behind it, source " + systemEmojiSource
                : "phone emoji only (merge failed), source " + systemEmojiSource);
            if (mergedEmoji == null) likeWithoutFont = true;
            return mergedEmoji != null ? mergedEmoji : system;
        }
    }

    /**
     * Set once this run hands Messenger an emoji typeface without Messenger's font behind it (Android 9, no font file
     * yet, or a failed merge). Messenger keeps its first answer, so the Like stays a box until the next start even if
     * the font turns up later.
     */
    static volatile boolean likeWithoutFont;

    private static final String LIKE = new String(Character.toChars(0xF0000));
    private static final String THUMBS_UP = new String(Character.toChars(0x1F44D));

    /**
     * The chat list's last-message snippet as Messenger builds it (#34 follow-up). A Like there is U+F0000, which only
     * Messenger's downloaded emoji font can draw. With Use system emoji on, the phone's own thumbs up stands in whenever
     * the typeface Messenger got this run can't draw it. Both are two chars long, so spans over the text stay where they
     * were.
     */
    public static CharSequence chatListSnippet(CharSequence text) {
        try {
            if (text == null || android.text.TextUtils.indexOf(text, LIKE) < 0 || !wouldUse("use_system_emoji")
                || likeDrawn()) return text;
            CharSequence swapped = withThumbsUp(text);
            if (swapped != text) enabled("use_system_emoji");
            return swapped;
        } catch (RuntimeException error) {
            hookFailedPrivately("use_system_emoji", "Can't show the Like in the chat list", error);
            return text;
        }
    }

    /** Whether this run's emoji typeface draws the Like, as far as Hush can tell before Messenger asks for one. */
    static boolean likeDrawn() {
        if (likeWithoutFont) return false;
        // Android 9 can't put Messenger's font behind the phone's, unless the phone's failed and Messenger's own is used.
        if (android.os.Build.VERSION.SDK_INT < 29 && !systemEmojiMissing) return false;
        return messengerEmojiFile != null || rememberedEmojiFont() != null;
    }

    /** The text with every Like swapped, as the same class so Messenger's own code sees what it built. */
    static CharSequence withThumbsUp(CharSequence text) {
        if (text instanceof String) return ((String) text).replace(LIKE, THUMBS_UP);
        Class<?> type = text.getClass();
        if (type != android.text.SpannableStringBuilder.class && type != android.text.SpannableString.class
            && type != android.text.SpannedString.class) return text;
        android.text.SpannableStringBuilder swapped = new android.text.SpannableStringBuilder(text);
        for (int at = android.text.TextUtils.indexOf(swapped, LIKE); at >= 0;
             at = android.text.TextUtils.indexOf(swapped, LIKE, at + THUMBS_UP.length())) {
            swapped.replace(at, at + LIKE.length(), THUMBS_UP);
        }
        if (type == android.text.SpannableString.class) return new android.text.SpannableString(swapped);
        if (type == android.text.SpannedString.class) return new android.text.SpannedString(swapped);
        return swapped;
    }

    @android.annotation.TargetApi(29)
    static android.graphics.Typeface withMessengerFallback(java.io.File messengerFont) throws java.io.IOException {
        android.graphics.fonts.Font system = systemEmojiShaped instanceof android.graphics.fonts.Font
            ? (android.graphics.fonts.Font) systemEmojiShaped
            : new android.graphics.fonts.Font.Builder(new java.io.File(systemEmojiSource)).build();
        return new android.graphics.Typeface.CustomFallbackBuilder(new android.graphics.fonts.FontFamily.Builder(system).build())
            .addCustomFallback(new android.graphics.fonts.FontFamily.Builder(
                new android.graphics.fonts.Font.Builder(messengerFont).build()).build())
            .setSystemFallback("sans-serif")
            .build();
    }

    /** First answer this process gave for the font switch, or null before Messenger asked for a typeface. */
    static volatile Boolean customFont;
    private static final Object CUSTOM_FONT = new Object();

    /**
     * Messenger keeps many typefaces it gets for the whole run, so the font switch holds its first answer until a restart
     * and a change can't leave half the screen in each font. Nothing is held before the settings load.
     */
    static boolean customFontOn() {
        Boolean on = customFont;
        if (on != null) return on;
        if (!HostScreens.started) HostScreens.initializeLate();
        if (preferences == null && !HostScreens.failed) return false;
        synchronized (CUSTOM_FONT) {
            if (customFont == null) customFont = wouldUse(OwnFont.KEY);
            return customFont;
        }
    }

    private static android.graphics.Typeface fontUsed(android.graphics.Typeface original, android.graphics.Typeface chosen) {
        if (chosen != original) activeAt.put(OwnFont.KEY, System.currentTimeMillis());
        return chosen;
    }

    /** Litho's text layouts hand over each typeface before laying text out. A picked file replaces the phone's font. */
    public static android.graphics.Typeface customFontLayout(android.graphics.Typeface original) {
        try {
            return customFontOn() ? fontUsed(original, OwnFont.replacePhoneFont(original)) : original;
        } catch (RuntimeException | LinkageError error) {
            hookFailed(OwnFont.KEY, "Can't change a text layout's font", error);
            return original;
        }
    }

    /**
     * Messenger's typeface repository hands over each font family it resolves, with the weight asked for. The Optimistic
     * families become the phone's font or the picked file. Roboto Mono and the rest stay Messenger's. 590's repository
     * reuses the family's register, so it hands over its cache key instead: the family's name, then the weight when one
     * was asked for.
     */
    public static android.graphics.Typeface customFontRepository(android.graphics.Typeface original, Object family, int weight) {
        try {
            if (!customFontOn()) return original;
            return fontUsed(original, OwnFont.replace(original, OwnFont.familyName(family, weight), weight));
        } catch (RuntimeException | LinkageError error) {
            hookFailed(OwnFont.KEY, "Can't change Messenger's font", error);
            return original;
        }
    }

    /** Messenger's Roboto builder hands over the phone's sans-serif at a text style's weight. A picked file replaces it. */
    public static android.graphics.Typeface customFontRoboto(android.graphics.Typeface original) {
        if (original == null) return null;
        try {
            return customFontOn() ? fontUsed(original, OwnFont.replacePhoneFont(original)) : original;
        } catch (RuntimeException | LinkageError error) {
            hookFailed(OwnFont.KEY, "Can't change the Roboto font", error);
            return original;
        }
    }

    /** MIG's typeface by name hands over what it found for [name]. A picked file replaces the phone's sans-serif. */
    public static android.graphics.Typeface customFontByName(android.graphics.Typeface original, String name) {
        if (original == null) return null;
        try {
            if (!customFontOn()) return original;
            boolean phone = OwnFont.isPhoneSans(name) || OwnFont.isPhoneTypeface(original);
            return fontUsed(original, phone ? OwnFont.pickedInstead(original) : original);
        } catch (RuntimeException | LinkageError error) {
            hookFailed(OwnFont.KEY, "Can't change a font picked by name", error);
            return original;
        }
    }

    /** Litho's text inputs set their typeface here. A picked file replaces the phone's font, and the style applies as usual. */
    public static void customFontInput(android.widget.TextView view, android.graphics.Typeface typeface, int style) {
        android.graphics.Typeface chosen = typeface;
        try {
            if (customFontOn()) chosen = fontUsed(typeface, OwnFont.replacePhoneFont(typeface));
        } catch (RuntimeException | LinkageError error) {
            hookFailed(OwnFont.KEY, "Can't change a text input's font", error);
        }
        view.setTypeface(chosen, style);
    }

    /** Only the section renderer receives a copy. The captured native snapshot is never changed. */
    public static List<?> filterJoinedCommunityInboxRows(List<?> items, Object callback, Object filter) {
        return filterJoinedCommunityInboxRows(items, () -> isAllChatsFilter(filter) && HostScreens.isMainInboxScope(callback, filter),
            HostScreens::isJoinedCommunityRow);
    }

    // Every chip except Message Requests keeps the INBOX folder, so Channels and Unread would otherwise count as the main list.
    static boolean isAllChatsFilter(Object filter) {
        return filter instanceof Enum && "ALL".equals(((Enum<?>) filter).name());
    }

    static List<?> filterJoinedCommunityInboxRows(List<?> items, java.util.function.BooleanSupplier mainInbox,
            java.util.function.Predicate<Object> joined) {
        if (items == null || items.isEmpty() || !enabled("community_inbox")) return items;
        try {
            if (!mainInbox.getAsBoolean()) return items;
            List<Object> kept = null;
            for (int at = 0; at < items.size(); at++) {
                Object item = items.get(at);
                boolean hide = item != null && joined.test(item);
                if (hide && kept == null) kept = new ArrayList<>(items.subList(0, at));
                if (!hide && kept != null) kept.add(item);
            }
            return kept == null ? items : Collections.unmodifiableList(kept);
        } catch (RuntimeException | LinkageError error) {
            hookFailedPrivately("community_inbox", "Can't filter joined community chats", error);
            return items;
        }
    }

    private static final String AVATAR_TAB_EVENT = "com.facebook.xapp.messaging.composer.avatar.composertab.event.ActivateAvatarSticker";

    /** The composer factory passes its local tab list here just before copying it, so the list is ours to change. */
    public static void removeAvatarTabs(Iterable<?> tabs) {
        if (!(tabs instanceof java.util.Collection) || !enabled("avatar_stickers")) return;
        try {
            ((java.util.Collection<?>) tabs).removeIf(Settings::opensAvatarTab);
        } catch (RuntimeException | LinkageError error) {
            hookFailed("avatar_stickers", "Can't filter the sticker keyboard tabs", error);
        }
    }

    // Some builds keep the tab's event directly on the item, others on a config object the item holds.
    static boolean opensAvatarTab(Object tab) {
        return holdsAvatarEvent(tab, 2);
    }

    private static boolean holdsAvatarEvent(Object value, int depth) {
        if (value == null || depth == 0) return false;
        java.lang.reflect.Field[] fields;
        // Listing the fields resolves each field's type, and one that won't load says nothing about the avatar tab.
        try { fields = value.getClass().getDeclaredFields(); }
        catch (LinkageError unloadable) { return false; }
        for (java.lang.reflect.Field f : fields) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
            try {
                f.setAccessible(true);
                Object field = f.get(value);
                if (field == null) continue;
                if (AVATAR_TAB_EVENT.equals(field.getClass().getName())) return true;
                // Only Messenger's own obfuscated classes are walked into, never strings or collections.
                if (field.getClass().getName().startsWith("X.") && holdsAvatarEvent(field, depth - 1)) return true;
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        return false;
    }

    /** Keep non-web routes and Messenger's surrounding link handling intact. */
    public static boolean preferExternalBrowser(boolean original, Uri uri) {
        if (uri == null || !enabled("external_browser")) return original;
        String scheme = uri.getScheme();
        return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) || original;
    }

    /**
     * #415: Messenger hands a tapped Facebook link to the Facebook app by name once that app's launcher says it takes the
     * link, which skips the browser check `Open web links externally` answers and the app choice Android keeps for
     * facebook.com links. {@code answer} is the launcher's yes. With the switch on, or with Facebook's "Open supported links"
     * turned off in Android, the yes becomes a no, so the link goes on to Messenger's browser path like any other link.
     */
    public static boolean facebookAppTakes(boolean answer) {
        if (!answer || !running()) return answer;
        String why = enabled("external_browser") ? "Open web links externally is on"
            : facebookLinksTurnedOff(appContext) ? "Facebook's Open supported links is off in Android" : null;
        if (why == null) return true;
        android.util.Log.i("HushMessenger", "facebook_app: kept a Facebook link out of the Facebook app, " + why);
        return false;
    }

    /**
     * Whether "Open supported links" is off in Android for every Facebook app on the phone (Android 12 and up). A
     * re-signed Facebook isn't verified for facebook.com, but its links are still allowed until someone turns them off,
     * so a patched Facebook keeps getting its links. Anything unknown answers no.
     */
    static boolean facebookLinksTurnedOff(Context context) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false;
        try {
            android.content.pm.verify.domain.DomainVerificationManager links =
                context.getSystemService(android.content.pm.verify.domain.DomainVerificationManager.class);
            if (links == null) return false;
            boolean seen = false;
            for (String app : new String[] {"com.facebook.katana", "com.facebook.wakizashi"}) {
                android.content.pm.verify.domain.DomainVerificationUserState state;
                try { state = links.getDomainVerificationUserState(app); } catch (PackageManager.NameNotFoundException absent) { continue; }
                if (state == null) continue;
                if (state.isLinkHandlingAllowed()) return false;
                seen = true;
            }
            return seen;
        } catch (RuntimeException unknown) {
            return false;
        }
    }

    private static Object legacyDrawerKey;

    /** Replaced by the menu patch with constructors from the validated host build. */
    public static Object legacyDrawerSection(Context context) {
        return null;
    }

    /**
     * Replaced by the auto reply patch when this Messenger's media send matched: builds the photo messages for [picture]
     * in the chat [thread] (a thread key string) and returns Messenger's future of them. Null means the build has no
     * bridge, so a reply goes out as text only.
     */
    public static Object autoReplyPictureMessages(Context context, String thread, Uri picture) {
        return null;
    }

    /** Replaced with the notification reply service's own send for one built message. Returns its future, or null. */
    public static Object autoReplySendMessage(Object message) {
        return null;
    }

    /** Replaced to return true when the two methods above were filled in. */
    public static boolean autoReplyPictures() {
        return false;
    }

    /**
     * Replaced by the Scheduled messages patch (#275) with the notification reply service's own reply: sends [text] to the
     * chat [reply] names in its thread key extra and returns Messenger's send future. Null means nothing was sent.
     */
    public static Object scheduledSendText(Context context, Intent reply, String text) {
        return null;
    }

    /** Replaced to return true when the method above was filled in. */
    public static boolean scheduledSends() {
        return false;
    }

    /** Only the independent folder identity survives refreshes, never a context or a row. */
    public static synchronized Object cachedLegacyDrawerKey(Object proposed) {
        if (proposed == null) return null;
        if (legacyDrawerKey == null) legacyDrawerKey = proposed;
        return legacyDrawerKey.getClass() == proposed.getClass() ? legacyDrawerKey : null;
    }

    /** The legacy drawer can omit Settings entirely, so construct a separate native section. */
    @SuppressWarnings("unchecked")
    public static List addLegacyDrawerEntry(Object fragment, List sections) {
        if (fragment == null || sections == null) return sections;
        try {
            // The rows picked under Menu rows leave the side menu too (#207).
            sections = MenuRows.drawer(sections);
            if (menuRowHidden()) return sections;
            java.lang.reflect.Method getContext = fragment.getClass().getMethod("getContext");
            getContext.setAccessible(true);
            Object current = getContext.invoke(fragment);
            if (!(current instanceof Context)) return sections;
            Context context = (Context) current;
            Object section = legacyDrawerSection(context);
            if (section == null) return sections;

            Class<?> sectionClass = section.getClass();
            java.lang.reflect.Field rowsField = sectionClass.getDeclaredField("A06");
            if (rowsField.getType() != List.class) throw new IllegalArgumentException("Drawer rows changed");
            rowsField.setAccessible(true);
            Object rows = rowsField.get(section);
            if (!(rows instanceof List) || ((List) rows).size() != 1)
                throw new IllegalArgumentException("Drawer factory rows changed");
            Object row = ((List) rows).get(0);
            if (row == null) throw new IllegalArgumentException("Drawer factory row missing");
            Class<?> rowClass = row.getClass();
            java.lang.reflect.Field title = rowClass.getDeclaredField("A06");
            java.lang.reflect.Field owner = rowClass.getDeclaredField("A00");
            java.lang.reflect.Field key = rowClass.getDeclaredField("A03");
            java.lang.reflect.Field metadata = rowClass.getDeclaredField("A04");
            if (title.getType() != String.class || owner.getType() != Context.class
                    || !key.getType().getName().endsWith("DrawerFolderKey")
                    || !metadata.getType().getName().endsWith("HeterogeneousMap"))
                throw new IllegalArgumentException("Drawer row fields changed");
            title.setAccessible(true);
            owner.setAccessible(true);
            key.setAccessible(true);
            metadata.setAccessible(true);
            Object ownKey = key.get(row);
            if (!"HushMessenger".equals(title.get(row)) || owner.get(row) != context
                    || ownKey == null || !ownKey.getClass().getName().endsWith("SettingsFolderKey")
                    || !key.getType().isInstance(ownKey) || metadata.get(row) == null
                    || !metadata.getType().isInstance(metadata.get(row)))
                throw new IllegalArgumentException("Drawer factory values changed");

            boolean present = false;
            // Validate the complete input even when an earlier section already contains our row.
            for (Object originalSection : sections) {
                if (originalSection == null || originalSection.getClass() != sectionClass)
                    throw new IllegalArgumentException("Drawer section changed");
                Object originalRows = rowsField.get(originalSection);
                if (!(originalRows instanceof List)) throw new IllegalArgumentException("Drawer rows missing");
                for (Object originalRow : (List) originalRows) {
                    if (originalRow == null || originalRow.getClass() != rowClass)
                        throw new IllegalArgumentException("Drawer row changed");
                    Object originalKey = key.get(originalRow);
                    Object originalMetadata = metadata.get(originalRow);
                    Object originalTitle = title.get(originalRow);
                    if (originalKey == null || !key.getType().isInstance(originalKey)
                            || originalTitle == null || !(originalTitle instanceof String)
                            || (originalMetadata != null && !metadata.getType().isInstance(originalMetadata)))
                        throw new IllegalArgumentException("Drawer row values changed");
                    if ("HushMessenger".equals(originalTitle) && originalKey.getClass() == ownKey.getClass())
                        present = true;
                }
            }
            if (present) return sections;
            ArrayList result = new ArrayList(sections);
            result.add(section);
            return result;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            hookFailedPrivately("menu_row", "Legacy drawer entry unavailable", error);
            return sections;
        }
    }

    /**
     * Puts a HushMessenger copy of the Menu tab's Settings folder row right after it (one title String per row), and a
     * Message log copy after that while its switch is on.
     */
    @SuppressWarnings("unchecked")
    public static void addMenuSettingsEntry(ArrayList list) {
        try {
            boolean settingsRow = !menuRowHidden();
            Context context = appContext;
            String logRow = MessageLogButton.inMenu() && context != null ? MessageLogButton.label(context) : null;
            String logOutRow = context != null && MenuRows.logOutInMenu() ? MenuRows.logOutLabel(context) : null;
            if (list == null || list.isEmpty()) return;
            // Every row the Menu tab shows, so settings can offer each one, and then out go the ones already picked.
            MenuRows.remember(list);
            MenuRows.hide(list);
            if (list.isEmpty() || !settingsRow && logRow == null && logOutRow == null) return;
            // Messenger builds its QR code row into the same list, so find Settings by its folder key.
            int at = -1;
            for (int i = 0; i < list.size() && at < 0; i++) if (holdsSettingsKey(list.get(i))) at = i;
            if (at < 0) return;
            Object original = list.get(at);
            if (settingsRow) {
                Object hush = menuRowCopy(original, "HushMessenger");
                if (hush == null) return;
                list.add(++at, hush);
            }
            if (logRow != null) {
                Object log = menuRowCopy(original, logRow);
                if (log != null) list.add(++at, log);
            }
            if (logOutRow != null) {
                Object out = menuRowCopy(original, logOutRow);
                if (out != null) list.add(++at, out);
            }
        } catch (Exception | LinkageError e) {
            hookFailed("menu_row", "addMenuSettingsEntry failed", e);
        }
    }

    /** A copy of the Settings folder row under [name], with its own folder key and no badge, or null if it can't be labeled. */
    private static Object menuRowCopy(Object original, String name) throws ReflectiveOperationException {
        Object clone = shallowClone(original);
        if (clone == null) return null;
        java.lang.reflect.Field title = null;
        for (java.lang.reflect.Field f : original.getClass().getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            f.setAccessible(true);
            if (f.getType() == String.class) {
                if (title != null) return null;
                title = f;
            } else if (f.getType() == Integer.class) {
                f.set(clone, null);
            } else if (f.getType().getName().endsWith("HeterogeneousMap")) {
                // Folder metadata, such as Settings' unseen badge count, belongs to the Settings row.
                Object metadata = f.get(original);
                if (metadata == null) continue;
                Object copy = shallowClone(metadata);
                if (copy == null) return null;
                for (java.lang.reflect.Field m : copy.getClass().getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(m.getModifiers()) || m.getType() != Map.class) continue;
                    m.setAccessible(true);
                    m.set(copy, new java.util.HashMap<>());
                }
                f.set(clone, copy);
            } else if (f.getType().getName().endsWith("DrawerFolderKey")) {
                // Folder keys compare by identity, so a copy keeps this row from acting as Settings.
                Object key = f.get(original);
                Object copy = key == null ? null : shallowClone(key);
                if (copy == null) return null;
                f.set(clone, copy);
            }
        }
        if (title == null) return null;
        title.set(clone, name);
        return clone;
    }

    /** Messenger's own Log out, from its Menu tab row. A build that doesn't hand it over says so instead. */
    private static void logOutFromMenu(Context context) {
        if (LogOut.start(context, HostScreens.logoutRoute())) return;
        android.widget.Toast.makeText(context, new SettingsText(context).get("log_out_failed"),
            android.widget.Toast.LENGTH_LONG).show();
    }

    private static boolean holdsSettingsKey(Object row) throws IllegalAccessException {
        if (row == null) return false;
        for (java.lang.reflect.Field f : row.getClass().getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            f.setAccessible(true);
            Object value = f.get(row);
            if (value != null && value.getClass().getName().endsWith("SettingsFolderKey")) return true;
        }
        return false;
    }

    /**
     * Opens settings for the HushMessenger folder row, or the message log for the Message log row, and returns null;
     * other rows come back unchanged.
     */
    public static Object drawerFolderClicked(Object item) {
        if (item == null) return null;
        boolean recognized = false;
        Context context = null;
        try {
            boolean settingsKey = false;
            List<String> titles = new ArrayList<>();
            for (java.lang.reflect.Field f : item.getClass().getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object value = f.get(item);
                if (value instanceof Context) context = (Context) value;
                else if (value instanceof String) titles.add((String) value);
                // Only our copies of the Settings row carry a Settings folder key with one of our titles.
                else if (value != null && value.getClass().getName().endsWith("SettingsFolderKey")) settingsKey = true;
            }
            if (!settingsKey || context == null) return item;
            boolean settings = titles.contains("HushMessenger");
            boolean logOut = !settings && MenuRows.logOutInMenu() && titles.contains(MenuRows.logOutLabel(context));
            if (!settings && !logOut && !titles.contains(MessageLogButton.label(context))) return item;
            recognized = true;
            if (settings) HostScreens.open(context, HostScreens.SETTINGS);
            else if (logOut) logOutFromMenu(context);
            else MessageLogButton.open(context);
            return null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            hookFailedPrivately("menu_row", "Opening the drawer entry failed", error);
            if (recognized) try {
                showOpenFailed(context);
            } catch (RuntimeException | LinkageError feedbackError) {
                hookFailedPrivately("menu_row", "Drawer entry feedback unavailable", feedbackError);
            }
            // Our independent row has no native dispatcher, including when Android rejects the launch.
            return recognized ? null : item;
        }
    }

    // The menu entry hooks don't ask Pause or safe mode first, on purpose: they're the way back into settings to undo either.
    // Only Hide the Menu row takes them out, and only while the long-press shortcut is a proven way back.
    @SuppressWarnings("unchecked")
    public static java.util.List addMenuDrawerEntry(java.util.List list) {
        try {
            if (list == null || list.size() < 2 || menuRowHidden()) return list;
            for (Object item : list) {
                try {
                    java.lang.reflect.Field f = item.getClass().getDeclaredField("A05");
                    f.setAccessible(true);
                    if ("HushMessenger".equals(f.get(item))) return list;
                } catch (NoSuchFieldException ignored) {}
            }
            Object template = list.get(0);
            Object clone = shallowClone(template);
            if (clone == null) return list;
            java.lang.reflect.Field label = clone.getClass().getDeclaredField("A05");
            if (label.getType() != String.class) return list;
            label.setAccessible(true);
            label.set(clone, "HushMessenger");
            try {
                java.lang.reflect.Field longPress = clone.getClass().getDeclaredField("A03");
                longPress.setAccessible(true);
                longPress.set(clone, null);
            } catch (NoSuchFieldException ignored) {}
            java.util.ArrayList result = new java.util.ArrayList(list);
            result.add(clone);
            return result;
        } catch (Exception | LinkageError e) {
            hookFailed("menu_row", "addMenuDrawerEntry failed", e);
            return list;
        }
    }

    /** Each menu holder class's text field and item view field, looked up once, or NO_MENU_FIELDS for other holders. */
    private static final ConcurrentHashMap<Class<?>, java.lang.reflect.Field[]> MENU_HOLDER_FIELDS = new ConcurrentHashMap<>();
    private static final java.lang.reflect.Field[] NO_MENU_FIELDS = new java.lang.reflect.Field[0];

    static java.lang.reflect.Field[] menuHolderFields(Class<?> holder) {
        java.lang.reflect.Field[] known = MENU_HOLDER_FIELDS.get(holder);
        if (known != null) return known;
        java.lang.reflect.Field[] found = NO_MENU_FIELDS;
        // The binder serves several holder types. Only the text row has this field; the others aren't failures.
        try {
            java.lang.reflect.Field text = holder.getDeclaredField("A06");
            java.lang.reflect.Field view = null;
            for (Class<?> c = holder; c != null && view == null; c = c.getSuperclass()) {
                try { view = c.getDeclaredField("A0I"); }
                catch (NoSuchFieldException ignored) {}
            }
            text.setAccessible(true);
            if (view != null) view.setAccessible(true);
            found = view != null ? new java.lang.reflect.Field[] {text, view} : new java.lang.reflect.Field[] {text};
        } catch (NoSuchFieldException otherHolder) { }
        MENU_HOLDER_FIELDS.put(holder, found);
        return found;
    }

    public static void handleMenuItemBound(Object viewHolder) {
        if (viewHolder == null) return;
        try {
            // Every row bound runs this, so the fields come from the cache instead of a lookup (and a thrown miss) each time.
            java.lang.reflect.Field[] fields = menuHolderFields(viewHolder.getClass());
            if (fields.length == 0) return;
            Object tv = fields[0].get(viewHolder);
            if (!(tv instanceof android.widget.TextView)) return;
            if (MenuRowClick.ours((android.widget.TextView) tv) == null) return;
            if (fields.length < 2) return;
            android.view.View itemView = (android.view.View) fields[1].get(viewHolder);
            if (itemView == null) return;
            android.view.View.OnClickListener stock = clickListenerOf(itemView);
            if (stock instanceof MenuRowClick) return;
            itemView.setOnClickListener(new MenuRowClick(stock, (android.widget.TextView) tv));
        } catch (Exception | LinkageError e) {
            hookFailed("menu_row", "handleMenuItemBound failed", e);
        }
    }

    /**
     * Messenger sets a row's listener once, when the holder is created, and reuses the holder for other rows as the menu
     * scrolls. So the row is read at tap time: ours opens settings, any other row gets the listener Messenger set.
     */
    static final class MenuRowClick implements android.view.View.OnClickListener {
        final android.view.View.OnClickListener stock;
        private final android.widget.TextView label;

        MenuRowClick(android.view.View.OnClickListener stock, android.widget.TextView label) {
            this.stock = stock;
            this.label = label;
        }

        /** Which of our rows [label] shows right now: HostScreens.SETTINGS, MessageLog.KEY, or null for Messenger's own. */
        static String ours(android.widget.TextView label) {
            CharSequence text = label.getText();
            String shown = text != null ? text.toString() : null;
            if ("HushMessenger".equals(shown)) return HostScreens.SETTINGS;
            return shown != null && shown.equals(MessageLogButton.label(label.getContext())) ? MessageLog.KEY : null;
        }

        @Override public void onClick(android.view.View v) {
            String row = ours(label);
            if (HostScreens.SETTINGS.equals(row)) {
                try {
                    HostScreens.open(v.getContext(), HostScreens.SETTINGS);
                } catch (RuntimeException e) {
                    hookFailed("menu_row", "Opening settings failed", e);
                }
            } else if (row != null) {
                MessageLogButton.open(v.getContext());
            } else if (stock != null) {
                stock.onClick(v);
            }
        }
    }

    /**
     * A long press on the Messenger logo at the top of Chats, or on the Menu tab's title, ends here, after Messenger's own
     * handling of that press. The patch calls this just before each title's long press handler returns, with the
     * toolbar's context. Messenger hands the press to a title shortcut plugin that only its internal builds have, so for
     * everyone else it did nothing but vibrate. Like the Menu rows, this doesn't ask Pause or safe mode first: it's a way back into settings to undo
     * either. A launch Android refuses gets the same toasts as the side menu row, pointing at the launcher shortcut.
     * Ignore the logo long press leaves the press to Messenger. Once Chat folders has folders, the press opens the sheet
     * that picks the folder to show, which has HushMessenger settings on it too.
     */
    public static void logoLongPressed(Context context) {
        // Only the switch counts here: a press can come before settings have read what the patch put in.
        SharedPreferences prefs = preferences;
        if (context == null || prefs != null && prefs.getBoolean(HIDE_LOGO_PRESS, false)) return;
        // #425: with folders, the press picks the folder to show, and the same sheet still opens settings.
        if (ChatFolders.logoPressed(context)) return;
        try {
            HostScreens.open(context, HostScreens.SETTINGS);
            String build = patchedBuild(context);
            if (prefs != null && build != null && !logoPressProven(context)) prefs.edit().putString(LOGO_USED, build).apply();
        } catch (RuntimeException | LinkageError error) {
            hookFailed("menu_row", "Opening settings from a tab title failed", error);
            try {
                showOpenFailed(context);
            } catch (RuntimeException | LinkageError feedbackError) {
                hookFailedPrivately("menu_row", "Tab title feedback unavailable", feedbackError);
            }
        }
    }

    /**
     * Android 12 and later show two lines of a toast, so one says settings didn't open and the next names the way in,
     * unless Hide the icon shortcuts took that way away.
     */
    private static void showOpenFailed(Context context) {
        SettingsText words = new SettingsText(context);
        android.widget.Toast.makeText(context, words.get("settings_open_failed"), android.widget.Toast.LENGTH_SHORT).show();
        if (iconShortcutsShown(context))
            android.widget.Toast.makeText(context, words.get("settings_open_instead"), android.widget.Toast.LENGTH_LONG).show();
    }

    private static final java.util.concurrent.atomic.AtomicBoolean MENU_LISTENER_LOGGED = new java.util.concurrent.atomic.AtomicBoolean();

    /** The listener already on [view], read from View's hidden ListenerInfo. Null when there's none or it can't be read. */
    // No public getter exists, and a field that moves only costs the delegation, logged privately once a run since
    // every bound row would hit the same failure.
    @android.annotation.SuppressLint("DiscouragedPrivateApi")
    private static android.view.View.OnClickListener clickListenerOf(android.view.View view) {
        try {
            java.lang.reflect.Field info = android.view.View.class.getDeclaredField("mListenerInfo");
            info.setAccessible(true);
            Object listeners = info.get(view);
            if (listeners == null) return null;
            java.lang.reflect.Field click = listeners.getClass().getDeclaredField("mOnClickListener");
            click.setAccessible(true);
            return (android.view.View.OnClickListener) click.get(listeners);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            if (MENU_LISTENER_LOGGED.compareAndSet(false, true))
                hookFailedPrivately("menu_row", "The menu row's own listener couldn't be read", error);
            return null;
        }
    }

    private static final Object UNSAFE_LOCK = new Object();
    private static volatile java.lang.reflect.Method allocateMethod;
    private static Object unsafeInstance;

    private static Object shallowClone(Object src) {
        try {
            java.lang.reflect.Method allocate = allocateMethod;
            if (allocate == null) {
                synchronized (UNSAFE_LOCK) {
                    allocate = allocateMethod;
                    if (allocate == null) {
                        Class<?> u = Class.forName("sun.misc.Unsafe");
                        java.lang.reflect.Field f = u.getDeclaredField("theUnsafe");
                        f.setAccessible(true);
                        unsafeInstance = f.get(null);
                        allocate = u.getMethod("allocateInstance", Class.class);
                        allocateMethod = allocate;
                    }
                }
            }
            Object dst = allocate.invoke(unsafeInstance, src.getClass());
            for (Class<?> c = src.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    f.set(dst, f.get(src));
                }
            }
            return dst;
        } catch (Exception | LinkageError e) {
            hookFailed("menu_row", "shallowClone failed", e);
            return null;
        }
    }

    /** Whether Show the 40-character code option is on. */
    public static boolean recoveryCodeRow() { return enabled("recovery_code_row"); }

    /** Whether Write longer notes is on. */
    public static boolean longerNotes() { return enabled("longer_notes"); }

    /** Whether Show Remove contact is on. */
    public static boolean removeContact() { return enabled("remove_contact"); }

    /** Whether Quiet the chat heads notice is on. */
    public static boolean quietChatHeadNotice() { return enabled("quiet_chat_head_notice"); }

    /** Whether Hide Add people in calls is on. */
    public static boolean hideCallInvite() { return enabled("hide_call_invite"); }

    private static volatile boolean callInviteLogged;

    /**
     * #304: asked with Messenger's answer to whether a connected call shows the button at the top right of the call
     * screen, which 591 only ever fills with Add people. Off, Pause and safe mode keep Messenger's answer.
     */
    public static boolean callInviteShown(int stock) {
        if (stock == 0 || !hideCallInvite()) return stock != 0;
        if (!callInviteLogged) {
            callInviteLogged = true;
            android.util.Log.i("HushMessenger", "hide_call_invite: the call's Add people button stays off the call screen");
        }
        return false;
    }

    /** Whether Play the next voice message is on. */
    public static boolean voiceAutoplay() { return enabled("voice_autoplay"); }

    /** Whether Keep voice messages playing is on. */
    public static boolean voiceKeepPlaying() { return enabled("voice_keep_playing"); }

    private Settings() { }
}
