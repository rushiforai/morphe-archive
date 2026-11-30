/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.shared.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.widget.Button;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class DialogButtonPressEffectTest {
    private float originalDurationScale;

    @Before
    public void setUp() throws Exception {
        Utils.setContext(RuntimeEnvironment.getApplication());
        originalDurationScale = (float) animatorMethod("getDurationScale").invoke(null);
    }

    @After
    public void restoreAnimatorScale() throws Exception {
        setDurationScale(originalDurationScale);
    }

    @Test
    public void customDialogButtonsPressInWhileHeld() {
        Button button = CustomDialog.createButton(RuntimeEnvironment.getApplication(), null, "OK", null, true, true);

        assertNotNull(button.getStateListAnimator());
    }

    @Test
    public void customDialogButtonsStayPlainWhenAnimatorsAreOff() throws Exception {
        setDurationScale(0f);

        Button button = CustomDialog.createButton(RuntimeEnvironment.getApplication(), null, "OK", null, true, true);

        assertNull(button.getStateListAnimator());
    }

    @Test
    public void pressEffectDoesNotDelayOrSwallowTheClick() {
        AtomicInteger clicks = new AtomicInteger();
        Button button = CustomDialog.createButton(
                RuntimeEnvironment.getApplication(), null, "OK", clicks::incrementAndGet, true, false);

        assertTrue(button.performClick());

        assertEquals(1, clicks.get());
    }

    @Test
    public void utilsAddButtonPressesIn() {
        Dialog dialog = new Dialog(RuntimeEnvironment.getApplication());

        Button button = Utils.addButton(RuntimeEnvironment.getApplication(), "OK", null, true, true, dialog);

        assertNotNull(button.getStateListAnimator());
    }

    @Test
    public void rvxAlertDialogButtonsPressInOnceShown() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        AlertDialog dialog = Utils.getDialogBuilder(activity)
                .setTitle("Title")
                .setPositiveButton("OK", null)
                .setNegativeButton("Cancel", null)
                .setNeutralButton("More", null)
                .show();
        ShadowLooper.idleMainLooper();

        assertNotNull(dialog.getButton(AlertDialog.BUTTON_POSITIVE).getStateListAnimator());
        assertNotNull(dialog.getButton(AlertDialog.BUTTON_NEGATIVE).getStateListAnimator());
        assertNotNull(dialog.getButton(AlertDialog.BUTTON_NEUTRAL).getStateListAnimator());
    }

    @Test
    public void stockAlertDialogButtonsAreUntouched() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setPositiveButton("OK", null)
                .show();
        ShadowLooper.idleMainLooper();

        assertNull(dialog.getButton(AlertDialog.BUTTON_POSITIVE).getStateListAnimator());
    }

    @Test
    public void rvxAlertDialogButtonsStayPlainWhenAnimatorsAreOff() throws Exception {
        setDurationScale(0f);
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        AlertDialog dialog = Utils.getDialogBuilder(activity)
                .setPositiveButton("OK", null)
                .show();
        ShadowLooper.idleMainLooper();

        assertNull(dialog.getButton(AlertDialog.BUTTON_POSITIVE).getStateListAnimator());
    }

    /** ValueAnimator keeps the system animator duration scale in hidden static accessors. */
    private static Method animatorMethod(String name) throws Exception {
        for (Method method : ValueAnimator.class.getMethods()) {
            if (method.getName().equals(name)) return method;
        }
        throw new NoSuchMethodException(name);
    }

    private static void setDurationScale(float scale) throws Exception {
        animatorMethod("setDurationScale").invoke(null, scale);
    }
}
