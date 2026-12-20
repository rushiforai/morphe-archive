/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Unit tests for LocketUiKit dialog lifecycle tracking, LocketAvatarDialog onStop hygiene,
// and LocketOledTheme one-shot application.

package me.toidicakhia.extension.locket.ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.view.View;
import android.view.Window;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

class LocketDialogLifecycleTest {

    private static final class StubApplication extends Application {
        final AtomicInteger registerCount = new AtomicInteger(0);
        Application.ActivityLifecycleCallbacks lastCallbacks;

        @Override
        public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {
            registerCount.incrementAndGet();
            lastCallbacks = callback;
        }
    }

    private static final class StubActivity extends Activity {
        boolean finishing;
        boolean destroyed;

        @Override
        public boolean isFinishing() {
            return finishing;
        }

        @Override
        public boolean isDestroyed() {
            return destroyed;
        }
    }

    private static final class StubDialog extends Dialog {
        boolean showing = true;
        int dismissCount;
        boolean throwOnDismiss;

        StubDialog() {
            super(null);
        }

        @Override
        public boolean isShowing() {
            return showing;
        }

        @Override
        public void dismiss() {
            dismissCount++;
            showing = false;
            if (throwOnDismiss) {
                throw new IllegalStateException("detached window");
            }
        }
    }

    private static <T> T allocate(Class<T> type) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        return type.cast(allocateInstance.invoke(unsafe, type));
    }

    private static StubApplication newStubApplication() throws Exception {
        StubApplication app = allocate(StubApplication.class);
        Field countField = StubApplication.class.getDeclaredField("registerCount");
        countField.setAccessible(true);
        countField.set(app, new AtomicInteger(0));
        return app;
    }

    private static StubActivity newStubActivity() throws Exception {
        return allocate(StubActivity.class);
    }

    private static StubDialog newStubDialog(boolean showing, boolean throwOnDismiss) throws Exception {
        StubDialog dialog = allocate(StubDialog.class);
        dialog.showing = showing;
        dialog.throwOnDismiss = throwOnDismiss;
        return dialog;
    }

    @BeforeEach
    void setUp() {
        LocketUiKit.resetDialogLifecycleForTest();
    }

    @AfterEach
    void tearDown() {
        LocketUiKit.resetDialogLifecycleForTest();
    }

    @Test
    void dismissTrackedDialogsForActivityDismissesOnlyDestroyedActivityDialogs() throws Exception {
        StubApplication app = newStubApplication();
        StubActivity actA = newStubActivity();
        StubActivity actB = newStubActivity();

        StubDialog dlgA1 = newStubDialog(true, true);
        StubDialog dlgA2 = newStubDialog(true, false);
        StubDialog dlgB = newStubDialog(true, false);

        LocketUiKit.trackDialogForLifecycle(actA, app, dlgA1);
        LocketUiKit.trackDialogForLifecycle(actA, app, dlgA2);
        LocketUiKit.trackDialogForLifecycle(actA, app, dlgA2); // duplicate ignored
        LocketUiKit.trackDialogForLifecycle(actB, app, dlgB);

        assertEquals(1, app.registerCount.get(), "ActivityLifecycleCallbacks must register only once");
        assertNotNull(app.lastCallbacks);
        assertEquals(3, LocketUiKit.getTrackedDialogCountForTest());

        LocketUiKit.dismissTrackedDialogsForActivity(actA);

        assertEquals(1, dlgA1.dismissCount);
        assertEquals(1, dlgA2.dismissCount, "Second dialog must still dismiss even if first throws");
        assertEquals(0, dlgB.dismissCount, "Dialogs for other activities must remain untouched");
        assertTrue(dlgB.isShowing());
        assertEquals(1, LocketUiKit.getTrackedDialogCountForTest());

        // Lifecycle callback onActivityDestroyed dispatches cleanup for actB as well.
        app.lastCallbacks.onActivityDestroyed(actB);
        assertEquals(1, dlgB.dismissCount);
        assertFalse(dlgB.isShowing());
        assertEquals(0, LocketUiKit.getTrackedDialogCountForTest());
    }

    @Test
    void trackDialogForLifecycleToleratesNullApplicationAndPrunesClearedWeakRefs() throws Exception {
        StubActivity nullAppActivity = newStubActivity();
        StubDialog dlgNullApp = newStubDialog(true, false);

        // Public 2-arg entrypoint tolerates unmocked/null getApplication(), and explicit null app does not register.
        assertDoesNotThrow(() -> LocketUiKit.trackDialogForLifecycle(nullAppActivity, dlgNullApp));
        assertDoesNotThrow(() -> LocketUiKit.trackDialogForLifecycle(nullAppActivity, null, dlgNullApp));
        assertDoesNotThrow(() -> LocketUiKit.trackDialogForLifecycle(null, dlgNullApp));
        assertDoesNotThrow(() -> LocketUiKit.trackDialogForLifecycle(nullAppActivity, null));
        assertEquals(1, LocketUiKit.getTrackedDialogCountForTest());

        // A later Activity with a real Application must still register callbacks once.
        StubApplication app = newStubApplication();
        StubActivity realActivity = newStubActivity();
        StubDialog dlgReal = newStubDialog(true, false);
        LocketUiKit.trackDialogForLifecycle(realActivity, app, dlgReal);
        assertEquals(1, app.registerCount.get());
        assertEquals(2, LocketUiKit.getTrackedDialogCountForTest());

        // Simulate GC clearing the WeakReference inside the first tracked entry.
        Field trackedField = LocketUiKit.class.getDeclaredField("TRACKED_DIALOGS");
        trackedField.setAccessible(true);
        List<?> tracked = (List<?>) trackedField.get(null);
        Object firstEntry = tracked.get(0);
        Field dialogRefField = firstEntry.getClass().getDeclaredField("dialogRef");
        dialogRefField.setAccessible(true);
        ((WeakReference<?>) dialogRefField.get(firstEntry)).clear();

        // Dismissing an unrelated activity prunes cleared WeakReferences.
        LocketUiKit.dismissTrackedDialogsForActivity(nullAppActivity);
        assertEquals(0, dlgNullApp.dismissCount);
        assertEquals(1, LocketUiKit.getTrackedDialogCountForTest());

        // Dismissing realActivity cleans up the remaining entry.
        LocketUiKit.dismissTrackedDialogsForActivity(realActivity);
        assertEquals(1, dlgReal.dismissCount);
        assertEquals(0, LocketUiKit.getTrackedDialogCountForTest());
    }

    @Test
    void locketUiKitHoldsNoStrongStaticActivityOrDialogFields() {
        for (Field field : LocketUiKit.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            Class<?> type = field.getType();
            assertFalse(
                    Activity.class.isAssignableFrom(type)
                            || Dialog.class.isAssignableFrom(type)
                            || View.class.isAssignableFrom(type)
                            || Window.class.isAssignableFrom(type),
                    "LocketUiKit." + field.getName() + " must not strongly hold Activity/Dialog/View/Window"
            );
        }
    }

    @Test
    void avatarDialogDoesNotCallCancelAndReleaseInsideOnStop() throws Exception {
        Path path = Paths.get(
                "src/main/java/me/toidicakhia/extension/locket/ui/LocketAvatarDialog.java");
        String src = new String(Files.readAllBytes(path), StandardCharsets.UTF_8)
                .replace("\r\n", "\n");
        int onStopIdx = src.indexOf("void onStop()");
        if (onStopIdx >= 0) {
            int open = src.indexOf('{', onStopIdx);
            int close = src.indexOf('}', open);
            String onStopBody = src.substring(open + 1, close);
            assertFalse(
                    onStopBody.contains("cancelAndRelease"),
                    "LocketAvatarDialog.onStop() must not call cancelAndRelease() (blanks preview across screen lock)"
            );
        }
        assertTrue(
                src.contains("LocketUiKit.trackDialogForLifecycle"),
                "LocketAvatarDialog must register with LocketUiKit.trackDialogForLifecycle"
        );
        assertTrue(
                src.contains("dialog.cancelAndRelease()"),
                "LocketAvatarDialog dismiss listener must still call cancelAndRelease()"
        );
    }

    @Test
    void oledThemeUsesOneShotPostWithoutGlobalLayoutListener() throws Exception {
        Path path = Paths.get(
                "src/main/java/me/toidicakhia/extension/locket/ui/LocketOledTheme.java");
        String src = new String(Files.readAllBytes(path), StandardCharsets.UTF_8)
                .replace("\r\n", "\n");
        assertFalse(
                src.contains("addOnGlobalLayoutListener"),
                "LocketOledTheme must not register a permanent OnGlobalLayoutListener"
        );
        assertFalse(
                src.contains("LISTENERS"),
                "LocketOledTheme must not maintain a global LISTENERS map"
        );
        assertTrue(
                src.contains("decor.post(() -> applyDarkSurfaces(decor))"),
                "LocketOledTheme must perform a one-shot decor.post(() -> applyDarkSurfaces(decor))"
        );
    }
}
