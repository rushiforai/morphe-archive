package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.Executor;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** #427: the gallery button beside the Instants shutter, run on a stand-in for Messenger's camera screen as the patch leaves it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class InstantGalleryButtonTest {
    private Application app;
    private Executor originalWork, originalMain;

    /**
     * 591's ImmersiveCenterRing after the patch: its onLayout hands it to the extension first. Messenger's touch listener
     * on it turns a press and lift into a shutter press, which opens the photo operation and starts the capture.
     */
    static final class Ring extends FrameLayout {
        Ring(Context context, InstantGalleryTest.Controller instants) {
            super(context);
            setOnTouchListener((view, event) -> {
                if (event.getActionMasked() == MotionEvent.ACTION_UP) instants.press();
                return true;
            });
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            InstantGalleryButton.ring(this);
            super.onLayout(changed, left, top, right, bottom);
        }
    }

    @Before public void reset() {
        originalWork = InstantGallery.work;
        originalMain = InstantGallery.main;
        InstantGallery.work = Runnable::run;
        InstantGallery.main = Runnable::run;
        InstantGallery.resetForTests();
        InstantGalleryButton.resetForTests();
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
    }

    @After public void restore() {
        InstantGallery.work = originalWork;
        InstantGallery.main = originalMain;
        InstantGallery.resetForTests();
        InstantGalleryButton.resetForTests();
    }

    private void installGallery() {
        ResolveInfo gallery = new ResolveInfo();
        gallery.activityInfo = new ActivityInfo();
        gallery.activityInfo.packageName = "com.example.gallery";
        gallery.activityInfo.name = "com.example.gallery.Pick";
        shadowOf(app.getPackageManager()).addResolveInfoForIntent(new Intent(Intent.ACTION_PICK).setType("image/*"), gallery);
    }

    private void chooseButton() {
        Settings.preferences.edit().putBoolean(InstantGallery.KEY, true).putBoolean(InstantGalleryButton.KEY, true).commit();
    }

    private static void tap(View view) {
        long down = SystemClock.uptimeMillis();
        float x = view.getWidth() / 2f, y = view.getHeight() / 2f;
        for (int action : new int[] {MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP}) {
            MotionEvent event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0);
            view.dispatchTouchEvent(event);
            event.recycle();
        }
    }

    @Test public void theSpotIsBesideTheShutterAndOffMessengersControls() {
        Rect ring = new Rect(450, 1700, 630, 1880), window = new Rect(0, 0, 1080, 2200);
        int size = 120, gap = 40, edge = 20;
        // The middle of the room on the start side, level with the shutter, and the end side in a right-to-left language.
        assertEquals(new Rect(165, 1730, 285, 1850), InstantGalleryButton.spot(ring, window, Collections.emptyList(), size, gap, edge, false));
        assertEquals(new Rect(795, 1730, 915, 1850), InstantGalleryButton.spot(ring, window, Collections.emptyList(), size, gap, edge, true));
        // A control of Messenger's out at the start side moves it in close beside the shutter.
        Rect flip = new Rect(100, 1700, 250, 1880);
        assertEquals(new Rect(290, 1730, 410, 1850), InstantGalleryButton.spot(ring, window, Collections.singletonList(flip), size, gap, edge, false));
        // Controls on both sides at the shutter's level send it above the shutter.
        Rect wide = new Rect(0, 1690, 440, 1890), label = new Rect(640, 1690, 1080, 1890);
        assertEquals(new Rect(480, 1540, 600, 1660), InstantGalleryButton.spot(ring, window, Arrays.asList(wide, label), size, gap, edge, false));
        // With no clear spot it stays off the screen rather than cover one.
        Rect above = new Rect(0, 1400, 1080, 1690), below = new Rect(0, 1890, 1080, 2200);
        assertNull(InstantGalleryButton.spot(ring, window, Arrays.asList(wide, label, above, below), size, gap, edge, false));
    }

    @Test public void theButtonSitsClearOfTheScreensControlsAndItsTapTakesTheGallerysOwnPath() {
        installGallery();
        chooseButton();
        try (ActivityController<Activity> screen = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = screen.get();
            InstantGalleryTest.Controller instants = new InstantGalleryTest.Controller();
            FrameLayout camera = new FrameLayout(activity);
            Ring ring = new Ring(activity, instants);
            camera.addView(ring, new FrameLayout.LayoutParams(100, 100, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
            // One of Messenger's buttons on the start side, where the gallery button would go first.
            ImageView flip = new ImageView(activity);
            flip.setImageDrawable(new ColorDrawable(0xFFFFFFFF));
            FrameLayout.LayoutParams corner = new FrameLayout.LayoutParams(80, 80, Gravity.BOTTOM | Gravity.LEFT);
            corner.setMargins(10, 10, 10, 10);
            camera.addView(flip, corner);
            activity.setContentView(camera);
            shadowOf(Looper.getMainLooper()).idle();

            View decor = activity.getWindow().getDecorView();
            View button = decor.findViewWithTag(InstantGalleryButton.TAG);
            assertNotNull("No gallery button on the camera", button);
            assertEquals(View.VISIBLE, button.getVisibility());
            Rect placed = InstantGalleryButton.rectIn(decor, button), shutter = InstantGalleryButton.rectIn(decor, ring);
            assertFalse("It covers Messenger's button", Rect.intersects(placed, InstantGalleryButton.rectIn(decor, flip)));
            assertFalse("It covers the shutter", Rect.intersects(placed, shutter));
            assertEquals("It isn't level with the shutter", shutter.centerY(), placed.centerY());
            assertTrue("It isn't beside the shutter on the free side", placed.left >= shutter.right);
            assertEquals("Send an Instant from your gallery", button.getContentDescription().toString());

            // The shutter itself takes the photo again.
            tap(ring);
            assertEquals(1, instants.photographed);
            assertNull(shadowOf(app).getNextStartedActivity());
            assertFalse(InstantGallery.holding());

            // The button's tap presses the shutter once, and that press goes to the gallery the switch alone uses.
            assertTrue(button.performClick());
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(InstantGalleryButton.TAP_MS + 10));
            assertEquals("The camera took a photo for the gallery button", 1, instants.photographed);
            assertTrue(InstantGallery.holding());
            Intent opened = shadowOf(app).getNextStartedActivity();
            assertNotNull("The pick screen didn't open", opened);
            assertEquals(new ComponentName(app.getPackageName(), InstantPickActivity.class.getName()), opened.getComponent());
            assertFalse("The press used up the button's mark", InstantGalleryButton.armed());

            // Backing out of the gallery sends nothing, through Messenger's own drop.
            InstantGallery.canceled();
            assertFalse(InstantGallery.holding());
            assertEquals(1, instants.dropped);
            assertTrue(instants.sent.isEmpty());
            assertTrue(Settings.hookErrors.toString(), Settings.hookErrors.isEmpty());
        }
    }

    // A press the button made never falls through to the camera, even when the gallery can't take it.
    @Test public void theButtonsPressIsDroppedNotPhotographedWhenNoGalleryAnswers() {
        chooseButton();
        InstantGalleryTest.Controller instants = new InstantGalleryTest.Controller();
        InstantGalleryButton.arm();
        instants.press();
        assertEquals(0, instants.photographed);
        assertEquals(1, instants.dropped);
        assertTrue(instants.sent.isEmpty());
        assertFalse(InstantGallery.holding());
        assertNull(shadowOf(app).getNextStartedActivity());
        // The next press of the shutter itself is the camera's.
        instants.press();
        assertEquals(1, instants.photographed);
    }
}
