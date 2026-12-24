package io.github.jordanwoodson.extension.shared.settings;

import android.app.Activity;
import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.widget.Toast;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.SleepTimer;
import io.github.jordanwoodson.extension.shared.Strings;

/**
 * Runtime switches for the patches in a patched app. A patch that can be switched off asks
 * {@link #isEnabled(String)} before it changes anything. The switches are on the Lurk settings screen
 * ({@link SettingsActivity}); each keeps its patch-time default until it is changed there.
 *
 * <p>Lurk fails closed: a key no included patch registered is off, and when the registry can't be read
 * every key is. "Pause Lurk" turns every switch off from the next start, except the ones a patch marked to
 * keep (lockout protection such as Block update prompts), and makes every choice and text read as if its
 * patch weren't included (the app's own behavior), without changing what is stored. Lurk pauses itself when
 * the app crashes within a minute of starting three times in a row, and says so when the app is opened next.
 */
@SuppressWarnings("unused")
public final class Settings {
    private static final String PREFERENCES = "lurk_settings";
    /** Lurk's own state, apart from the settings so exports and resets of settings never carry it. */
    private static final String STATE = "lurk_state";
    static final String PAUSED = "paused";
    static final String AUTO_PAUSED = "auto_paused";
    static final String CRASH_STREAK = "crash_streak";
    /** The switch Lurk turned off itself after crashes, and whether the user has yet to be told. */
    static final String TURNED_OFF = "turned_off";
    static final String TURNED_OFF_NEWS = "turned_off_news";
    /** With the switch's key after it: the crashes in a row while that switch was on trial. */
    static final String TRIAL_STREAK = "trial_streak_";
    private static final String SHORTCUT_STAMP = "shortcut";
    /** The Lurk version whose changes the user has seen, or that was there first. */
    private static final String NOTES_VERSION = "notes_version";
    /** Never changes: launchers keep pinned shortcuts by ID. */
    private static final String SHORTCUT_ID = "lurk_settings";
    /**
     * The link a patched app's JavaScript passes to React Native's Linking.openURL for its Lurk row (Kick's account
     * menu). Only the app's own openURL looks for it ({@link #openLink(String)}); no activity declares it.
     */
    static final String LINK = "lurk://settings";
    /** A crash this soon after the process started counts towards pausing Lurk. */
    static final long EARLY_CRASH_MS = 60_000;
    /** Early crashes in a row that pause Lurk. */
    static final int CRASHES_TO_PAUSE = 3;
    /** Crashes in a row that turn off a switch on trial: before the pause, which would turn everything off. */
    static final int CRASHES_TO_TURN_OFF = 2;
    /** The switch on trial ({@link #onTrial(String)}), and until when. */
    private static volatile String trial;
    private static volatile long trialEnd;

    private static volatile Context context;
    private static volatile Registry registry;
    /** {@link #openAction(Class)}'s proxies, by the function interface they implement. */
    private static final Map<Class<?>, Object> OPEN_ACTIONS = new HashMap<>();
    private static volatile Class<?> kotlinFunction0;
    private static boolean initialized;

    /** Whether this process runs paused, read once: pausing applies from the next start. Null until read. */
    private static volatile Boolean pausedAtStart;
    /** The values the restart-flagged settings had when this process started, or null until taken. */
    private static volatile Map<String, String> startValues;

    private static final AtomicLong CHANGES = new AtomicLong();
    /** SharedPreferences keeps its listeners weakly, so this one lives here. */
    private static final SharedPreferences.OnSharedPreferenceChangeListener WATCHER =
            (preferences, key) -> changed(key);
    /** Things the screen should tell the user about this process (title, summary), in the order they came up. */
    private static final List<String[]> PROBLEMS = Collections.synchronizedList(new ArrayList<>());
    /** What features asked to be told about: {@link #onChange}. */
    private static final List<Runnable> LISTENERS = new java.util.concurrent.CopyOnWriteArrayList<>();
    private static volatile boolean pauseAnnounced;
    private static volatile boolean noShortcutLogged;
    private static volatile SharedPreferences watched;
    private static volatile SharedPreferences unwatchable;

    private Settings() {
    }

    /** Injection point: the start of the app's Application.onCreate(). Once per process. */
    public static void init(Context appContext) {
        synchronized (Settings.class) {
            if (appContext == null || initialized) return;
            initialized = true;
            context = appContext;
        }
        if (appContext instanceof Application) {
            ((Application) appContext).registerActivityLifecycleCallbacks(new ResumedActivityTracker());
        }
        // Watch for changes from here on, so Debug logging and cached lists follow the screen.
        changes();
        // What this process starts with: pause, and the settings that are read once.
        pausedNow();
        startValues();
        guardCrashes();
        new Thread(() -> {
            // The launcher entry first (Lurk icon's App icon choice), so the shortcut goes to the one that stays.
            AppIcon.apply(appContext);
            publishShortcut();
        }, "lurk-shortcut").start();
    }

    /**
     * Runs {@code listener} after any setting changes, on the thread that changed it. For a feature that draws
     * only when something else wakes it, so a switch turned on while nothing moves still shows.
     */
    public static void onChange(Runnable listener) {
        if (listener != null) LISTENERS.add(listener);
    }

    /**
     * What follows a changed setting ({@code key} null: all of them). The listener calls it, and so does
     * {@link #reset()}, because clearing the preferences tells listeners nothing before Android 11.
     */
    private static void changed(String key) {
        CHANGES.incrementAndGet();
        Logger.refresh();
        AppIcon.changed(key);
        if (key == null || Strings.KEY.equals(key)) {
            Strings.refresh();
            // The launcher shortcut's label is in Lurk's language too.
            if (context != null) AppIcon.background.execute(Settings::publishShortcut);
        }
        // The timer follows the screen: a time chosen while something plays counts from now, Off cancels.
        if (key == null || SleepTimer.KEY.equals(key)) SleepTimer.settingChanged();
        for (Runnable listener : LISTENERS) {
            try {
                listener.run();
            } catch (Throwable t) {
                Logger.d("settings: a listener failed: " + t);
            }
        }
    }

    /**
     * Injection point. Whether the switch {@code key} is on. A key no included patch registered counts as
     * off, and so does every key when the registry can't be read: Lurk fails closed, so a broken registry
     * turns every patch off instead of turning default-off ones on. While Lurk is paused every switch is off
     * except the ones marked to keep.
     */
    public static boolean isEnabled(String key) {
        Registry.Entry entry = registry().get(key);
        if (entry == null) return false;
        if (!entry.keepWhenPaused && pausedNow()) return false;
        return storedBoolean(entry);
    }

    /**
     * Whether a patch registered {@code key}, so it was included. {@link #isEnabled(String)} already counts an
     * unregistered key as off; a choice or text reads as its stub value ("", or 0 as a number) without one.
     */
    public static boolean isRegistered(String key) {
        return registry().get(key) != null;
    }

    /** The application context, or null before the app has one. */
    public static Context appContext() {
        return context();
    }

    /** The current host for a dialog requested by a React Native callback without a view. */
    public static Activity resumedActivity() {
        return ResumedActivityTracker.current();
    }

    /** Whether the settings can be read yet (the app has a context), without looking for one. */
    public static boolean hasContext() {
        return context != null;
    }

    /**
     * Whether stored values can be read now: there is a context and its storage is unlocked. False before the
     * first unlock after the device restarted, when a push message can start the app; defaults apply until then,
     * and nothing read in that state is kept.
     */
    public static boolean ready() {
        return context != null && preferences() != null;
    }

    /** Whether this process runs with Lurk paused, for Lurk's own additions to the app's screens. */
    public static boolean isPaused() {
        return pausedNow();
    }

    /**
     * Something this process couldn't do that changes what the settings mean (a JavaScript bundle that couldn't
     * be prepared, so its switches don't apply). The settings screen shows it at the top.
     */
    public static void report(String title, String summary) {
        synchronized (PROBLEMS) {
            for (String[] problem : PROBLEMS) if (problem[0].equals(title)) return;
            if (PROBLEMS.size() < 8) PROBLEMS.add(new String[]{title, summary});
        }
    }

    static List<String[]> problems() {
        synchronized (PROBLEMS) {
            return new ArrayList<>(PROBLEMS);
        }
    }

    /**
     * A number that changes whenever a Lurk setting changes in this process, so code that turns settings into
     * something costly (patterns, lists) can keep the result until then. -1 when changes can't be watched
     * (no context yet, or preferences that take no listeners): read the settings every time.
     */
    public static long changes() {
        SharedPreferences preferences = preferences();
        if (preferences == null) return -1;
        if (watched != preferences) {
            synchronized (CHANGES) {
                if (watched != preferences) {
                    if (unwatchable == preferences) return -1;
                    try {
                        preferences.registerOnSharedPreferenceChangeListener(WATCHER);
                    } catch (RuntimeException e) {
                        unwatchable = preferences;
                        return -1;
                    }
                    CHANGES.incrementAndGet();
                    watched = preferences;
                }
            }
        }
        return CHANGES.get();
    }

    /**
     * Why {@code text} can't be used for this text setting, in English, or null when it can: asked of the
     * entry's check, a method of the patch that reads the setting. Any trouble asking counts as no objection,
     * since the reader ignores what it can't use anyway.
     */
    static String problem(Registry.Entry entry, String text) {
        String check = entry.check;
        int at = check == null ? -1 : check.indexOf('#');
        if (at <= 0) return null;
        try {
            Object answer = Class.forName(check.substring(0, at))
                    .getMethod(check.substring(at + 1), String.class).invoke(null, text);
            return answer instanceof String ? (String) answer : null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            Logger.d("settings: " + entry.key + " could not be checked: " + e);
            return null;
        }
    }

    /**
     * Injection point. The value picked for the choice {@code key} as a number, or 0 if it isn't one. While Lurk
     * is paused it is 0, as for a key no patch registered: every hook takes that as the app's own behavior.
     */
    public static int getInt(String key) {
        return getInt(key, 0);
    }

    /**
     * Injection point. As {@link #getInt(String)}, for a choice whose 0 is a choice of its own: {@code fallback}
     * is the value the hook takes as the app's own behavior, and what this is while Lurk is paused.
     */
    public static int getInt(String key, int fallback) {
        try {
            return Integer.parseInt(getString(key));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /**
     * The text typed for the text setting {@code key}, or its patch-time default (usually empty). Never null.
     * Empty while Lurk is paused.
     */
    public static String getText(String key) {
        String text = getString(key);
        return text == null ? "" : text;
    }

    /**
     * Injection point. A {@code kotlin.jvm.functions.Function0} that opens the settings screen, for use as
     * a Compose onClick. Made through a proxy, since the extension doesn't compile against Kotlin.
     */
    public static Object openAction() {
        Class<?> function0 = kotlinFunction0;
        if (function0 == null) {
            try {
                kotlinFunction0 = function0 = Class.forName("kotlin.jvm.functions.Function0", false,
                        Settings.class.getClassLoader());
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("Lurk: no Kotlin Function0 in this app", e);
            }
        }
        return openAction(function0);
    }

    /**
     * Injection point. Like {@link #openAction()}, for an app whose R8 renamed Kotlin's Function0: an object of
     * {@code function0}, an interface whose one method is {@code invoke()}, that opens the settings screen.
     */
    public static synchronized Object openAction(Class<?> function0) {
        Object action = OPEN_ACTIONS.get(function0);
        if (action == null) {
            action = Proxy.newProxyInstance(function0.getClassLoader(), new Class<?>[]{function0},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "invoke":
                                openScreen();
                                return null;
                            case "equals":
                                return proxy == args[0];
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            default:
                                return "Lurk settings";
                        }
                    });
            OPEN_ACTIONS.put(function0, action);
        }
        return action;
    }

    /**
     * Injection point. Opens the settings screen over the app's resumed activity, in its task, or in a task of
     * its own when no activity is resumed. For a row the patches add to the app's own screens.
     */
    public static void openScreen() {
        Activity activity = ResumedActivityTracker.current();
        open(activity != null ? activity : context());
    }

    /**
     * Injection point, at the start of React Native's Linking.openURL. Whether {@code url} is Lurk's own link
     * ({@link #LINK}), which the patched JavaScript opens from the app's menu; if so the settings screen opens
     * and the app's openURL does nothing else.
     */
    public static boolean openLink(String url) {
        if (!LINK.equals(url)) return false;
        openScreen();
        return true;
    }

    /**
     * The value of the choice or text {@code key} as patched code reads it: as changed on the screen, its
     * patch-time default, or "" for a key no patch registered. While Lurk is paused it is "" too, so a paused
     * Lurk leaves quality, tabs, timers, lists and the rest to the app, as it does with every switch. The one
     * exception is Lurk icon's App icon, which names a launcher entry rather than a behavior: the app's icon
     * must not change because Lurk was paused.
     */
    static String getString(String key) {
        Registry.Entry entry = registry().get(key);
        if (entry == null) return "";
        if (!entry.keepWhenPaused && !AppIcon.KEY.equals(entry.key) && pausedNow()) return "";
        return storedString(entry);
    }

    /** The choice or text's own value, as changed on the screen or its default, whether or not Lurk is paused. */
    static String storedString(Registry.Entry entry) {
        String fallback = entry.defaultValue;
        SharedPreferences preferences = preferences();
        if (preferences == null) return fallback;
        try {
            return preferences.getString(entry.key, fallback);
        } catch (ClassCastException e) {
            return fallback;
        }
    }

    /** The switch's own value, as changed on the screen or its default, whether or not Lurk is paused. */
    static boolean storedBoolean(Registry.Entry entry) {
        boolean fallback = Boolean.parseBoolean(entry.defaultValue);
        SharedPreferences preferences = preferences();
        if (preferences == null) return fallback;
        try {
            return preferences.getBoolean(entry.key, fallback);
        } catch (ClassCastException e) {
            return fallback;
        }
    }

    /** The entry's value as text: "true"/"false" for a switch (whether or not Lurk is paused), else its value. */
    static String value(Registry.Entry entry) {
        return Registry.SWITCH.equals(entry.type) ? String.valueOf(storedBoolean(entry)) : storedString(entry);
    }

    /**
     * The Language choice as stored ({@link Strings#SYSTEM}, or a language tag such as "es"), whether or not
     * Lurk is paused: pausing turns the patches off, it doesn't change the language Lurk speaks.
     */
    public static String language() {
        Registry.Entry entry = registry().get(Strings.KEY);
        return entry == null ? Strings.SYSTEM : storedString(entry);
    }

    /** Every registered setting's value as text, in screen order. */
    static Map<String, String> values() {
        Map<String, String> values = new LinkedHashMap<>();
        for (Registry.Entry entry : registry().entries) values.put(entry.key, value(entry));
        return values;
    }

    /**
     * Sets the choice {@code key} to {@code value} from app UI that Lurk adds (the player's Sleep timer row).
     * Only a registered choice and one of its values are written; anything else is refused.
     */
    public static boolean setChoice(String key, String value) {
        Registry.Entry entry = registry().get(key);
        if (entry == null || !Registry.CHOICE.equals(entry.type) || value == null) return false;
        for (String allowed : entry.choiceValues) {
            if (allowed.equals(value)) {
                putString(key, value);
                return true;
            }
        }
        return false;
    }

    /** The labels of the choice {@code key}, in order; empty for any other key. */
    public static String[] choiceLabels(String key) {
        Registry.Entry entry = registry().get(key);
        return entry == null || !Registry.CHOICE.equals(entry.type) ? new String[0] : entry.choiceLabels.clone();
    }

    /** The values of the choice {@code key}, matching {@link #choiceLabels}; empty for any other key. */
    public static String[] choiceValues(String key) {
        Registry.Entry entry = registry().get(key);
        return entry == null || !Registry.CHOICE.equals(entry.type) ? new String[0] : entry.choiceValues.clone();
    }

    static void putBoolean(String key, boolean value) {
        SharedPreferences preferences = preferences();
        if (preferences != null) preferences.edit().putBoolean(key, value).apply();
        // The user decided about it: no longer a switch that Lurk turned off.
        SharedPreferences state = state();
        if (state != null && key.equals(state.getString(TURNED_OFF, null))) {
            state.edit().remove(TURNED_OFF).remove(TURNED_OFF_NEWS).apply();
        }
        Logger.refresh();
    }

    static void putString(String key, String value) {
        SharedPreferences preferences = preferences();
        if (preferences != null) preferences.edit().putString(key, value).apply();
        Logger.refresh();
        if (Strings.KEY.equals(key)) Strings.refresh();
    }

    /** Sets several values at once (key to "true"/"false" for a switch, the value otherwise). */
    static void putAll(Map<String, String> values) {
        SharedPreferences preferences = preferences();
        if (preferences == null) return;
        SharedPreferences.Editor editor = preferences.edit();
        Registry current = registry();
        for (Map.Entry<String, String> value : values.entrySet()) {
            Registry.Entry entry = current.get(value.getKey());
            if (entry == null) continue;
            if (Registry.SWITCH.equals(entry.type)) editor.putBoolean(entry.key, Boolean.parseBoolean(value.getValue()));
            else editor.putString(entry.key, value.getValue());
        }
        editor.apply();
        Logger.refresh();
        Strings.refresh();
    }

    /** Forgets every change made on the screen, so each setting is back to its patch-time default, and unpauses. */
    static void reset() {
        SharedPreferences preferences = preferences();
        if (preferences != null) preferences.edit().clear().apply();
        setPaused(false);
        // Clearing notifies listeners (with a null key) only from Android 11 on. Before that, what is kept
        // until a setting changes (keyword lists, the launcher entry, the sleep timer) would stay as it was.
        changed(null);
    }

    // ---------------------------------------------------------------------------------------------
    // Pause Lurk

    /** Whether this process runs with Lurk paused. Read once per process, when the settings can first be read. */
    static boolean pausedNow() {
        Boolean paused = pausedAtStart;
        if (paused != null) return paused;
        SharedPreferences state = state();
        // No context yet: not known, and not kept, so the first read with a context decides.
        if (state == null) return false;
        boolean value;
        try {
            value = state.getBoolean(PAUSED, false);
        } catch (RuntimeException e) {
            value = false;
        }
        pausedAtStart = value;
        return value;
    }

    /** Whether Lurk is set to be paused from the next start. */
    static boolean pauseRequested() {
        return stateBoolean(PAUSED);
    }

    /** Whether Lurk paused itself after early crashes (and hasn't been unpaused since). */
    static boolean autoPaused() {
        return stateBoolean(AUTO_PAUSED) && pauseRequested();
    }

    /**
     * What tells the user that Lurk paused itself when the app is opened. Short: Android shows two lines of a
     * toast. The settings screen has the long version.
     */
    static String autoPauseNotice(Registry registry) {
        return Strings.format("%1$s paused itself after %2$d crashes. Turn it back on in %1$s settings.",
                registry.name, CRASHES_TO_PAUSE);
    }

    /**
     * The first screen of a start that runs paused because Lurk paused itself: says so, once per start. Without
     * it the only sign would be on the Lurk settings screen, while every protection is off. After Lurk turned one
     * switch off, the first screen says that, once.
     */
    static void announceAutoPause(Activity activity) {
        if (pauseAnnounced) return;
        pauseAnnounced = true;
        try {
            // The settings screen has the notice itself.
            if (activity == null || activity instanceof SettingsActivity) return;
            if (pausedNow() && autoPaused()) {
                Toast.makeText(activity, autoPauseNotice(registry()), Toast.LENGTH_LONG).show();
                return;
            }
            Registry.Entry off = turnedOff();
            if (off == null || !stateBoolean(TURNED_OFF_NEWS)) return;
            state().edit().remove(TURNED_OFF_NEWS).apply();
            Toast.makeText(activity, turnedOffNotice(registry(), off), Toast.LENGTH_LONG).show();
        } catch (RuntimeException e) {
            Logger.d("settings: auto-pause notice: " + e);
        }
    }

    /** The switch that Lurk turned off itself, until the user changes it; null when there is none. */
    static Registry.Entry turnedOff() {
        SharedPreferences state = state();
        String key = state == null ? null : state.getString(TURNED_OFF, null);
        Registry.Entry entry = key == null ? null : registry().get(key);
        return entry == null || storedBoolean(entry) ? null : entry;
    }

    static String turnedOffNotice(Registry registry, Registry.Entry off) {
        return Strings.format("%1$s turned off “%2$s” after %3$s crashed twice.",
                registry.name, Strings.t(off.title), registry.app);
    }

    /**
     * Whether Lurk was updated since the user last saw what a version changed, and this one changed something
     * for the app. The first version whose settings are opened only notes itself: nothing was updated yet.
     */
    static boolean hasNews(Registry registry) {
        SharedPreferences state = state();
        if (state == null || registry.version.isEmpty()) return false;
        try {
            String seen = state.getString(NOTES_VERSION, null);
            if (registry.version.equals(seen)) return false;
            if (seen != null && !registry.notes.isEmpty()) return true;
        } catch (RuntimeException e) {
            Logger.d("settings: notes version: " + e);
        }
        newsSeen(registry);
        return false;
    }

    /** The user has seen what this version changed. */
    static void newsSeen(Registry registry) {
        SharedPreferences state = state();
        if (state != null) state.edit().putString(NOTES_VERSION, registry.version).apply();
    }

    /** Pauses or unpauses Lurk from the next start. Either way, a pause Lurk made itself is forgotten. */
    static void setPaused(boolean paused) {
        SharedPreferences state = state();
        if (state == null) return;
        state.edit().putBoolean(PAUSED, paused).putBoolean(AUTO_PAUSED, false).putInt(CRASH_STREAK, 0).apply();
    }

    private static boolean stateBoolean(String key) {
        SharedPreferences state = state();
        if (state == null) return false;
        try {
            return state.getBoolean(key, false);
        } catch (RuntimeException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Restart

    /** The restart-flagged settings' values as this process started with them (taken on first use). */
    private static Map<String, String> startValues() {
        Map<String, String> values = startValues;
        if (values != null) return values;
        if (preferences() == null) return Collections.emptyMap();
        values = new HashMap<>();
        for (Registry.Entry entry : registry().entries) {
            if (entry.restart) values.put(entry.key, value(entry));
        }
        startValues = values;
        return values;
    }

    /** Whether a setting that is only read at startup, or Pause Lurk, changed since this process started. */
    static boolean restartNeeded() {
        if (preferences() == null) return false;
        if (pauseRequested() != pausedNow()) return true;
        Registry current = registry();
        for (Map.Entry<String, String> start : startValues().entrySet()) {
            Registry.Entry entry = current.get(start.getKey());
            if (entry != null && !start.getValue().equals(value(entry))) return true;
        }
        return false;
    }

    /** Starts the app again from its launcher activity, for settings that are read once at startup. */
    static void restart(Context activity) {
        Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (launch == null || launch.getComponent() == null) return;
        // Changes are saved with apply(), which writes in the background; exit() doesn't wait for it.
        // A commit is queued behind those writes and returns once they're on disk.
        SharedPreferences preferences = preferences();
        if (preferences != null) preferences.edit().commit();
        SharedPreferences state = state();
        if (state != null) state.edit().commit();
        activity.startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
        Runtime.getRuntime().exit(0);
    }

    // ---------------------------------------------------------------------------------------------
    // Crash pause

    /**
     * Records crashes that end the process within {@link #EARLY_CRASH_MS} of its start, and passes them on
     * to the handler that was there before (the app's crash reporter, then Android's), so the app still
     * crashes as it would. A run that lasts that long ends the streak.
     */
    private static void guardCrashes() {
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        if (previous instanceof CrashGuard) return;
        Thread.setDefaultUncaughtExceptionHandler(new CrashGuard(previous));
        long left = EARLY_CRASH_MS - (SystemClock.elapsedRealtime() - processStart());
        new Handler(Looper.getMainLooper()).postDelayed(Settings::survivedStart, Math.max(0, left));
    }

    static long processStart() {
        return Process.getStartElapsedRealtime();
    }

    /** The app ran past the first minute: the next early crash starts a new count. */
    static void survivedStart() {
        SharedPreferences state = state();
        if (state == null) return;
        try {
            if (state.getInt(CRASH_STREAK, 0) != 0) state.edit().putInt(CRASH_STREAK, 0).apply();
        } catch (RuntimeException e) {
            Logger.d("settings: crash count: " + e);
        }
    }

    /**
     * The app is about to do something it wouldn't without the switch {@code key}, and that can crash it: open the
     * native player. A crash in the next minute counts against that switch, at any time after the start, and the
     * second in a row turns it off. Without this an app that crashes there does so until Lurk pauses itself, which
     * turns every other patch off too (issue 142).
     */
    public static void onTrial(String key) {
        trialEnd = SystemClock.elapsedRealtime() + EARLY_CRASH_MS;
        trial = key;
        new Handler(Looper.getMainLooper()).postDelayed(Settings::survivedTrial, EARLY_CRASH_MS);
    }

    /** A minute without a crash since the last trial began: the next crash starts a new count. */
    private static void survivedTrial() {
        String key = trial;
        SharedPreferences state = state();
        if (key == null || state == null || SystemClock.elapsedRealtime() < trialEnd) return;
        trial = null;
        if (state.contains(TRIAL_STREAK + key)) state.edit().remove(TRIAL_STREAK + key).apply();
    }

    /** Counts a crash against the switch on trial. Whether that turned the switch off. */
    private static boolean turnsOffTrial() {
        String key = trial;
        if (key == null || SystemClock.elapsedRealtime() >= trialEnd || !isEnabled(key)) return false;
        SharedPreferences state = state();
        SharedPreferences preferences = preferences();
        if (state == null || preferences == null) return false;
        int streak = state.getInt(TRIAL_STREAK + key, 0) + 1;
        if (streak < CRASHES_TO_TURN_OFF) {
            state.edit().putInt(TRIAL_STREAK + key, streak).commit();
            return false;
        }
        // The process ends right after this: write now. What crashed is gone, so the pause starts counting anew.
        preferences.edit().putBoolean(key, false).commit();
        state.edit().putString(TURNED_OFF, key).putBoolean(TURNED_OFF_NEWS, true).remove(TRIAL_STREAK + key)
                .putInt(CRASH_STREAK, 0).commit();
        Logger.w("Lurk turned " + key + " off: the app stopped " + streak + " times in a row within a minute of using it");
        return true;
    }

    /** An uncaught exception is about to end the process: count it if it came early. */
    static void onCrash() {
        if (turnsOffTrial()) return;
        if (SystemClock.elapsedRealtime() - processStart() >= EARLY_CRASH_MS) return;
        // Already running without the patches: pausing again would change nothing.
        if (pausedNow()) return;
        SharedPreferences state = state();
        if (state == null) return;
        int streak = state.getInt(CRASH_STREAK, 0) + 1;
        SharedPreferences.Editor editor = state.edit();
        if (streak >= CRASHES_TO_PAUSE) {
            editor.putBoolean(PAUSED, true).putBoolean(AUTO_PAUSED, true).putInt(CRASH_STREAK, 0);
            Logger.w("Lurk paused itself: the app stopped " + streak + " times in a row within a minute of starting");
        } else {
            editor.putInt(CRASH_STREAK, streak);
        }
        // The process ends right after this handler: write now.
        editor.commit();
    }

    static final class CrashGuard implements Thread.UncaughtExceptionHandler {
        private final Thread.UncaughtExceptionHandler previous;

        CrashGuard(Thread.UncaughtExceptionHandler previous) {
            this.previous = previous;
        }

        @Override
        public void uncaughtException(Thread thread, Throwable failure) {
            try {
                CrashReport.keep(failure);
            } catch (Throwable ignored) {
                // Never stand in the way of the crash itself.
            }
            try {
                onCrash();
            } catch (Throwable ignored) {
                // Nor here.
            }
            if (previous != null) {
                previous.uncaughtException(thread, failure);
            } else {
                Process.killProcess(Process.myPid());
                System.exit(10);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------

    static Registry registry() {
        Registry current = registry;
        if (current == null) {
            synchronized (Settings.class) {
                current = registry;
                if (current == null) registry = current = Registry.parse(registryJson());
            }
        }
        return current;
    }

    /**
     * Opens the screen as {@link SettingsActivity}, which the app's settings patch declares in the manifest.
     * Android only knows the manifest of the APK that was installed, so where the patched APK is mounted over
     * the original app (a root "mount" install) the activity doesn't exist for it: then the screen opens as
     * {@link SettingsDialog} over the app's own activity instead of crashing the app.
     */
    static void open(Context from) {
        if (from == null) return;
        Intent intent = new Intent(from, SettingsActivity.class);
        if (!(from instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            if (declared(from, intent)) {
                from.startActivity(intent);
                return;
            }
        } catch (ActivityNotFoundException e) {
            // Falls through to the dialog.
        }
        Activity host = from instanceof Activity ? (Activity) from : ResumedActivityTracker.current();
        Logger.w("settings: the installed app doesn't declare the settings activity, "
                + (host == null ? "and no activity is open" : "opening over " + host.getClass().getSimpleName()));
        if (host != null) SettingsDialog.show(host);
    }

    /** Whether the installed app's manifest has the activity {@code intent} names, and it is enabled. */
    private static boolean declared(Context from, Intent intent) {
        try {
            return from.getPackageManager().resolveActivity(intent, 0) != null;
        } catch (RuntimeException e) {
            // Let startActivity decide.
            return true;
        }
    }

    private static SharedPreferences preferences() {
        return file(PREFERENCES);
    }

    static SharedPreferences state() {
        return file(STATE);
    }

    /**
     * The preferences file {@code name}, or null when it can't be read: no context yet, or the device hasn't
     * been unlocked since it restarted. Android then refuses credential-protected preferences with an
     * IllegalStateException, and both Twitch and Kick have components (push messages) that can start the app
     * in that state. Null reads as the patch-time defaults, and nothing is kept from such a read.
     */
    private static SharedPreferences file(String name) {
        Context current = context();
        if (current == null) return null;
        try {
            return current.getSharedPreferences(name, Context.MODE_PRIVATE);
        } catch (IllegalStateException locked) {
            return null;
        }
    }

    static Context context() {
        Context current = context;
        if (current == null) {
            // Before Application.onCreate(), for instance in a content provider.
            try {
                current = (Context) Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                context = current;
            } catch (ReflectiveOperationException | RuntimeException e) {
                Logger.d("settings: no application context yet");
            }
        }
        return current;
    }

    /**
     * A launcher shortcut (long-press the app icon) to the settings screen, always with the same ID so pinned
     * copies keep working. Launchers show only the first few of an app's shortcuts, by rank, and an app that
     * posts conversation shortcuts (Twitch, one per whisper) pushes each new one to the top. So on Android 11
     * and newer the shortcut is pushed to the top again on every start, which also updates it; on older
     * versions, where the apps don't push, it is added once and updated once per app or Lurk version, or when
     * its label changed, so it never keeps an old label or icon. Android ties the shortcut to the launcher entry
     * that was enabled when it was published, so {@link AppIcon} publishes it again after switching entries.
     */
    static void publishShortcut() {
        Context current = context;
        if (current == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return;
        try {
            ShortcutManager manager = current.getSystemService(ShortcutManager.class);
            if (manager == null) return;
            Registry registry = registry();
            String shortLabel = registry.name;
            String longLabel = Strings.format("%s settings", registry.name);
            Intent intent = new Intent(Intent.ACTION_VIEW).setClassName(current, SettingsActivity.class.getName());
            if (!declared(current, intent)) {
                // A root mount install keeps the original manifest, which has no settings activity: the
                // shortcut would open nothing. One published by an earlier version goes.
                for (ShortcutInfo published : manager.getDynamicShortcuts()) {
                    if (SHORTCUT_ID.equals(published.getId())) {
                        manager.removeDynamicShortcuts(Collections.singletonList(SHORTCUT_ID));
                    }
                }
                if (!noShortcutLogged) {
                    noShortcutLogged = true;
                    Logger.i("settings: the installed app doesn't declare the settings activity (a root mount "
                            + "install keeps the original manifest), so there is no launcher shortcut");
                }
                return;
            }
            ShortcutInfo shortcut = new ShortcutInfo.Builder(current, SHORTCUT_ID)
                    .setShortLabel(shortLabel)
                    .setLongLabel(longLabel)
                    .setIcon(Icon.createWithResource(current, current.getApplicationInfo().icon))
                    .setIntent(intent)
                    .setRank(0)
                    .build();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // Not rate-limited, unlike add and update: rank 0, the app's other shortcuts move down one.
                manager.pushDynamicShortcut(shortcut);
                return;
            }
            ShortcutInfo existing = null;
            for (ShortcutInfo published : manager.getDynamicShortcuts()) {
                if (SHORTCUT_ID.equals(published.getId())) existing = published;
            }
            if (existing == null) {
                manager.addDynamicShortcuts(Collections.singletonList(shortcut));
                rememberShortcut(current, registry);
                return;
            }
            boolean sameLabels = shortLabel.contentEquals(String.valueOf(existing.getShortLabel()))
                    && longLabel.contentEquals(String.valueOf(existing.getLongLabel()));
            SharedPreferences state = state();
            String stamp = state == null ? "" : state.getString(SHORTCUT_STAMP, "");
            if (!sameLabels || !shortcutStamp(current, registry).equals(stamp)) {
                manager.updateShortcuts(Collections.singletonList(shortcut));
                rememberShortcut(current, registry);
            }
        } catch (RuntimeException e) {
            Logger.w("settings: no launcher shortcut: " + e);
        }
    }

    private static void rememberShortcut(Context current, Registry registry) {
        SharedPreferences state = state();
        if (state != null) state.edit().putString(SHORTCUT_STAMP, shortcutStamp(current, registry)).apply();
    }

    /** What the shortcut was made for: the app's version and Lurk's. */
    private static String shortcutStamp(Context current, Registry registry) {
        return appVersion(current) + "/" + registry.version;
    }

    /** The patched app's version name, or "" when it can't be read. */
    static String appVersion(Context current) {
        try {
            String name = current.getPackageManager().getPackageInfo(current.getPackageName(), 0).versionName;
            return name == null ? "" : name;
        } catch (Exception e) {
            return "";
        }
    }

    /** Replaced at patch time with the settings the included patches registered, as JSON. */
    private static String registryJson() {
        return null;
    }
}
