/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.interaction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowPackageManager;

/** Translate beside the play icon of a paused video, and the app the frame goes to. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, qualifiers = "w360dp-h780dp-xxhdpi")
public class PausedVideoButtonsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private ActivityController<Activity> controller;
    private Activity activity;
    private View icon;
    private PictureTranslate.Address address;

    /** A feed cell with PineDrama's 60dp play icon in the middle of it, as a pause leaves it. */
    @Before public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        activity = controller.get();
        FrameLayout cell = new FrameLayout(activity);
        icon = new View(activity);
        cell.addView(icon, new FrameLayout.LayoutParams(180, 180, Gravity.CENTER));
        activity.setContentView(cell);
        address = PictureTranslate.address;
        PictureTranslate.address = (context, file) -> Uri.fromFile(file);
        Settings.PAUSED_TRANSLATE.save(true);
        idle();
    }

    @After public void tearDown() {
        controller.close();
        PictureTranslate.address = address;
        Settings.PAUSED_TRANSLATE.save(false);
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private PausedVideoButtons.Row row() {
        ViewGroup content = activity.findViewById(android.R.id.content);
        PausedVideoButtons.Row found = null;
        for (int i = 0; i < content.getChildCount(); i++) {
            if (content.getChildAt(i) instanceof PausedVideoButtons.Row) {
                assertNull("two rows at once", found);
                found = (PausedVideoButtons.Row) content.getChildAt(i);
            }
        }
        return found;
    }

    private PausedVideoButtons.Row pause() {
        PausedVideoButtons.shown(icon);
        idle();
        PausedVideoButtons.Row row = row();
        if (row != null) row.onPreDraw();
        return row;
    }

    private static int middle(View view) {
        int[] at = new int[2];
        view.getLocationInWindow(at);
        return at[0] + view.getWidth() / 2;
    }

    @Test public void translateStandsRightOfThePlayIconAndTheSwitchOffLeavesNothing() {
        PausedVideoButtons.Row row = pause();
        assertNotNull(row);
        View empty = row.getChildAt(0);
        View translate = row.getChildAt(2);
        assertEquals("Translate", translate.getContentDescription().toString());
        assertEquals("the row is centered on the icon", middle(icon), middle(row), 1);
        int[] iconAt = new int[2];
        int[] at = new int[2];
        icon.getLocationInWindow(iconAt);
        translate.getLocationInWindow(at);
        assertTrue("Translate is right of the icon", at[0] >= iconAt[0] + icon.getWidth());
        assertEquals("the empty side is as wide as Translate", translate.getWidth(), empty.getWidth());
        View chip = ((ViewGroup) translate).getChildAt(0);
        chip.getLocationInWindow(at);
        assertEquals("the round part is level with the icon", iconAt[1] + icon.getHeight() / 2, at[1] + chip.getHeight() / 2, 1);

        row.leave();
        idle();
        Settings.PAUSED_TRANSLATE.save(false);
        assertNull(pause());
    }

    @Test public void googleTranslateGetsTheFrameBeforeTheGoogleApp() throws Exception {
        install(PictureTranslate.GOOGLE_APP);
        assertEquals(PictureTranslate.GOOGLE_APP, send().getPackage());
        install(PictureTranslate.TRANSLATE_APP);
        Intent translate = send();
        assertEquals(PictureTranslate.TRANSLATE_APP, translate.getPackage());
        assertEquals(Intent.ACTION_SEND, translate.getAction());
        assertEquals("image/jpeg", translate.getType());
        assertTrue((translate.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0);
        assertEquals("the grant covers the clip", translate.<Uri>getParcelableExtra(Intent.EXTRA_STREAM),
                translate.getClipData().getItemAt(0).getUri());
    }

    private Intent send() throws Exception {
        Bitmap frame = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888);
        frame.eraseColor(Color.RED);
        PictureTranslate.send(activity, frame);
        Utils.awaitBackgroundTasksForTests();
        idle();
        return Shadows.shadowOf(activity).getNextStartedActivity();
    }

    private void install(String app) throws Exception {
        ComponentName target = new ComponentName(app, app + ".PictureActivity");
        ShadowPackageManager packages = Shadows.shadowOf(activity.getPackageManager());
        packages.addActivityIfNotPresent(target);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SEND);
        try {
            filter.addDataType("image/*");
        } catch (IntentFilter.MalformedMimeTypeException impossible) {
            throw new AssertionError(impossible);
        }
        filter.addCategory(Intent.CATEGORY_DEFAULT);
        packages.addIntentFilterForActivity(target, filter);
    }
}
