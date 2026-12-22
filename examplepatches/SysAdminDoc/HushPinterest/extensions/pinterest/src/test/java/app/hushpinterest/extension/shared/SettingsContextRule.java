/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Modified for Hushfacebook (Facebook), 2026.
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.hushpinterest.extension.shared;

import android.content.Context;

import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.Setting;
import app.hushpinterest.extension.shared.settings.preference.SharedPrefCategory;

import java.lang.reflect.Field;

import org.junit.rules.ExternalResource;
import org.robolectric.RuntimeEnvironment;

/**
 * Installs the application context before each test, and again after it.
 *
 * <p>{@code Setting}'s static initialiser reads {@link Utils#getContext()}. A test class that
 * touches the settings registry without one poisons {@code BaseSettings} for every later class
 * in the same Robolectric sandbox, and nothing in the failure says which class did it: the
 * classes that follow report {@code NoClassDefFoundError} and the class at fault passes. Whether
 * a given class got away with it therefore depended on an earlier class having set a context,
 * which is to say on the order Gradle happened to scan the tree in. Adding three test classes on
 * 2026-09-08 changed that order and 419 of 736 tests failed at once.
 *
 * <p>Declare it as a {@code @Rule} in any test class that reads or writes a {@code Setting}:
 *
 * <pre>{@code @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();}</pre>
 *
 * <p>An {@code @Before} method that calls {@code Utils.setContext} itself does the same job. What
 * neither of them is, is a call in {@code @After}: by the time that runs the registry has already
 * been touched. ColdStartHooksTest declares neither on purpose.
 */
public final class SettingsContextRule extends ExternalResource {
    @Override
    protected void before() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        // Robolectric hands every test method a fresh application and preference cache, but
        // Setting's store is a static captured when its class first loaded in this sandbox,
        // which is whichever class ran first. A fragment resolves its own store from the
        // activity, so after the first class the two are different objects and a value
        // written through one is invisible through the other: that was the [23] recovery
        // flake. Point the static one at this test's store.
        try {
            Field store = SharedPrefCategory.class.getDeclaredField("preferences");
            store.setAccessible(true);
            store.set(Setting.preferences, RuntimeEnvironment.getApplication()
                    .getSharedPreferences(Setting.preferences.name, Context.MODE_PRIVATE));
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not re-point Setting's store", exception);
        }
        // The language picked for HushPinterest's own text is process-wide as well: left on English
        // by one test, every test after it would read English whatever language it asked for.
        app.hushpinterest.extension.shared.settings.BaseSettings.HUSH_LANGUAGE.resetToDefault();
        // So is whether the notice about your account was put away, which every main page count reads.
        app.hushpinterest.extension.shared.settings.BaseSettings.RISK_NOTICE_DISMISSED.resetToDefault();
        // The restart debt is process-wide by design, and the test JVM is one process: a
        // restart-gated toggle in one class would pin the row on every page captured after it.
        app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment
                .restartPending.clear();
        // The debt is measured against the value each setting first ran with, which is just as
        // process-wide: a test that ran with safe mode on left the next test owing a restart for
        // a switch it never touched.
        try {
            Field running = app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment
                    .class.getDeclaredField("runningValues");
            running.setAccessible(true);
            ((java.util.Map<?, ?>) running.get(null)).clear();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not clear the running values", exception);
        }
        // A settings screen a test left open keeps the restart toast off every screen after it.
        app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment
                .setRestartFeedbackPresenter(null);
        // The restart row's real restart ends the process, which here is the whole test run.
        app.hushpinterest.extension.shared.settings.preference.ReopenSettingsAfterRestart
                .setRestarterForTests(ignored -> { });
        // PinMedia remembers the best image seen per (pin id, hash) across feed and closeup (#71);
        // clear it between tests so fixture pins reusing the same id and hash stay isolated.
        try {
            java.lang.reflect.Method forget = Class.forName("app.hushpinterest.extension.pinterest.actions.PinMedia")
                    .getDeclaredMethod("forget");
            forget.setAccessible(true);
            forget.invoke(null);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not clear remembered pin media", exception);
        }
    }

    /**
     * Runs [body] the way a hook runs when Pinterest calls it before its application's onCreate:
     * with no context set. The context comes back afterwards, whatever [body] does.
     */
    public static void withoutContext(Runnable body) {
        Context saved = Utils.context;
        boolean ready = Utils.settingsReady;
        Utils.context = null;
        Utils.settingsReady = false;
        try {
            body.run();
        } finally {
            Utils.context = saved;
            Utils.settingsReady = ready;
        }
    }

    /**
     * Runs [body] with the settings ready and Utils' context swapped for [stand] (null allowed),
     * as when Android hands a hook a context that fails it. The real one comes back afterwards.
     */
    public static void withContext(Context stand, Runnable body) {
        Context saved = Utils.context;
        Utils.context = stand;
        try {
            body.run();
        } finally {
            Utils.context = saved;
        }
    }

    /**
     * Runs [body] the way a hook runs inside setContext's window: the context is set, and whether
     * this process runs paused isn't decided yet. The flag comes back afterwards.
     */
    public static void beforeThePauseIsDecided(Runnable body) {
        boolean ready = Utils.settingsReady;
        Utils.settingsReady = false;
        try {
            body.run();
        } finally {
            Utils.settingsReady = ready;
        }
    }

    /**
     * setContext's last step, for a body inside {@link #beforeThePauseIsDecided} that needs the
     * pause decided partway through. The outer call still restores the flag.
     */
    public static void finishSetContext() {
        Utils.settingsReady = true;
    }

    @Override
    protected void after() {
        // The sandbox is shared with whatever runs next, and a test is free to swap the context
        // for one of its own.
        Utils.setContext(RuntimeEnvironment.getApplication());
    }
}
