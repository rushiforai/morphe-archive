/*
 * Copyright (C) 2026 Melo
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Application;
import android.app.KeyguardManager;
import android.content.Context;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowKeyguardManager;
import org.robolectric.shadows.ShadowSystemClock;
import org.robolectric.util.ReflectionHelpers;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Set;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class AppLockTest {

    public static class TestActivity extends Activity {
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(new View(this));
        }
    }

    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        Utils.setContext(app);
        SharedPref.clearAll();
        resetAppLockState();
    }

    @After
    public void tearDown() {
        resetAppLockState();
        SharedPref.clearAll();
    }

    private static void resetAppLockState() {
        ReflectionHelpers.setStaticField(AppLock.class, "installed", false);
        ReflectionHelpers.setStaticField(AppLock.class, "mainProcess", null);
        ReflectionHelpers.setStaticField(AppLock.class, "away", true);
        ReflectionHelpers.setStaticField(AppLock.class, "leftAt", Long.MIN_VALUE);
        ReflectionHelpers.setStaticField(AppLock.class, "locked", false);
        ReflectionHelpers.setStaticField(AppLock.class, "declined", false);
        ReflectionHelpers.setStaticField(AppLock.class, "systemCancels", 0);
        ReflectionHelpers.setStaticField(AppLock.class, "toldNoScreenLock", false);
        Object none = Enum.valueOf(getAskingEnum(), "NONE");
        ReflectionHelpers.setStaticField(AppLock.class, "asking", none);
        ((Set<?>) ReflectionHelpers.getStaticField(AppLock.class, "started")).clear();
        ((Set<?>) ReflectionHelpers.getStaticField(AppLock.class, "covered")).clear();
        ((Set<?>) ReflectionHelpers.getStaticField(AppLock.class, "secured")).clear();
        ((Set<?>) ReflectionHelpers.getStaticField(AppLock.class, "unsnapped")).clear();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Class<Enum> getAskingEnum() {
        for (Class<?> c : AppLock.class.getDeclaredClasses()) {
            if (c.isEnum()) {
                return (Class<Enum>) c;
            }
        }
        throw new IllegalStateException("Asking enum not found");
    }

    private static void setDeviceSecure(boolean secure) {
        KeyguardManager km = (KeyguardManager) RuntimeEnvironment.getApplication()
                .getSystemService(Context.KEYGUARD_SERVICE);
        ShadowKeyguardManager shadow = Shadows.shadowOf(km);
        shadow.setIsDeviceSecure(secure);
    }

    private static View findCover(Activity activity) {
        ViewGroup decor = (ViewGroup) activity.getWindow().peekDecorView();
        if (decor == null) return null;
        for (int i = 0; i < decor.getChildCount(); i++) {
            View child = decor.getChildAt(i);
            if ("melo_app_lock".equals(child.getTag())) {
                return child;
            }
        }
        return null;
    }

    @Test
    public void timeoutParsingHandlesValidAndInvalidValues() {
        assertEquals(0L, AppLock.timeoutMillis());
        SharedPref.setStringPref(Settings.APP_LOCK_TIMEOUT.key, "5");
        assertEquals(300_000L, AppLock.timeoutMillis());
        SharedPref.setStringPref(Settings.APP_LOCK_TIMEOUT.key, "-3");
        assertEquals(0L, AppLock.timeoutMillis());
        SharedPref.setStringPref(Settings.APP_LOCK_TIMEOUT.key, "bad");
        assertEquals(0L, AppLock.timeoutMillis());
    }

    @Test
    public void coversColdStartWhenSecureAndEnabledAndSkipsWhenInsecure() throws Exception {
        SharedPref.setBooleanPref(Settings.APP_LOCK.key, true);
        AppLock.install(app);

        // No device screen lock -> never trap user.
        setDeviceSecure(false);
        var controller1 = Robolectric.buildActivity(TestActivity.class).create().start();
        assertNull(findCover(controller1.get()));
        controller1.stop();

        // Reset away/leftAt and enable device lock.
        resetAppLockState();
        AppLock.install(app);
        setDeviceSecure(true);
        var controller2 = Robolectric.buildActivity(TestActivity.class).create().start();
        Activity act2 = controller2.get();
        assertNotNull(findCover(act2));

        // Toggling App lock OFF clears cover immediately and clears FLAG_SECURE.
        Method hideMethod = AppLock.class.getDeclaredMethod("hideFromRecents", Activity.class);
        hideMethod.setAccessible(true);
        hideMethod.invoke(null, act2);
        assertTrue((act2.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0);

        SharedPref.setBooleanPref(Settings.APP_LOCK.key, false);
        AppLock.onEnabledChanged(false);
        assertNull(findCover(act2));
        assertFalse((act2.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0);
    }

    @Test
    public void respectsBackgroundTimeoutBeforeReLocking() throws Exception {
        SharedPref.setBooleanPref(Settings.APP_LOCK.key, true);
        SharedPref.setStringPref(Settings.APP_LOCK_TIMEOUT.key, "5");
        setDeviceSecure(true);
        AppLock.install(app);

        var controller = Robolectric.buildActivity(TestActivity.class).create().start().resume();
        Activity activity = controller.get();
        assertNotNull(findCover(activity));

        // Simulate user unlocking, then going away for less than 5 minutes.
        Method unlockMethod = AppLock.class.getDeclaredMethod("unlock");
        unlockMethod.setAccessible(true);
        unlockMethod.invoke(null);
        assertNull(findCover(activity));

        controller.pause().stop();
        // Stopped 10 seconds ago -> within 5-minute grace window.
        ShadowSystemClock.advanceBy(Duration.ofSeconds(10));
        controller.start().resume();
        assertNull(findCover(activity));

        // Stopped 6 minutes ago -> exceeds 5-minute timeout, locks again.
        controller.pause().stop();
        ShadowSystemClock.advanceBy(Duration.ofMinutes(6));
        controller.start().resume();
        assertNotNull(findCover(activity));
    }
}
