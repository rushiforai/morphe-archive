package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Looper;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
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
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** #161 and #375: Send Instants from your gallery, run through a stand-in for Messenger's Instants screen as the patch leaves it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class InstantGalleryTest {
    private Application app;
    private Executor originalWork, originalMain;

    /** Messenger's photo operation, opened before the shutter's capture starts (591's LX/XZP). */
    static final class Operation {}

    /**
     * 591's Instants screen controller (LX/Xuk) after the patch. A09 is the shutter's capture: it asks
     * [InstantGallery.shutter] first, then has the camera take a photo. A0A is the sender Messenger answers a waiting photo
     * with: it asks [InstantGallery.answer] first, then reads the photo through [InstantGallery.frame] inside its own
     * catch and sends it. A failed read is its own drop of a capture it couldn't use.
     */
    static final class Controller {
        int photographed, dropped;
        final List<Bitmap> sent = new ArrayList<>();
        final List<Operation> open = new ArrayList<>();

        private void A09(Object settings, Operation operation, boolean retry) {
            if (InstantGallery.shutter(this, operation) != 0) return;
            photographed++;
        }

        @SuppressWarnings("unused") // Run by its shape through reflection, like the patched sender.
        private boolean A0A(Bitmap photo, Operation operation) {
            if (InstantGallery.answer(operation) != 0) return false;
            if (!open.remove(operation)) return false;
            try {
                sent.add(InstantGallery.frame(photo));
                return true;
            } catch (Exception failed) {
                dropped++;
                return false;
            }
        }

        /** A shutter press: Messenger opens the operation, then starts the capture. */
        Operation press() {
            Operation operation = new Operation();
            open.add(operation);
            A09(new Object(), operation, false);
            return operation;
        }

        /** The camera closing: Messenger answers every photo still waiting with a frame of its preview. */
        void cameraClosed(Bitmap preview) {
            for (Operation operation : new ArrayList<>(open)) A0A(preview, operation);
        }
    }

    @Before public void reset() {
        originalWork = InstantGallery.work;
        originalMain = InstantGallery.main;
        InstantGallery.work = Runnable::run;
        InstantGallery.main = Runnable::run;
        InstantGallery.resetForTests();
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
    }

    private void installGallery() {
        ResolveInfo gallery = new ResolveInfo();
        gallery.activityInfo = new ActivityInfo();
        gallery.activityInfo.packageName = "com.example.gallery";
        gallery.activityInfo.name = "com.example.gallery.Pick";
        shadowOf(app.getPackageManager()).addResolveInfoForIntent(new Intent(Intent.ACTION_PICK).setType("image/*"), gallery);
    }

    private void switchOn() { Settings.preferences.edit().putBoolean(InstantGallery.KEY, true).commit(); }

    private static Bitmap preview() { return Bitmap.createBitmap(120, 160, Bitmap.Config.ARGB_8888); }

    /** A 300 by 100 photo in three bands, blue, red and green, so a middle cut is all red. */
    private static Bitmap bands() {
        Bitmap bands = Bitmap.createBitmap(300, 100, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bands);
        int[] colors = {Color.BLUE, Color.RED, Color.GREEN};
        for (int i = 0; i < 3; i++) {
            Paint paint = new Paint();
            paint.setColor(colors[i]);
            canvas.drawRect(i * 100, 0, i * 100 + 100, 100, paint);
        }
        return bands;
    }

    private Uri savedBands() throws IOException {
        File file = new File(app.getCacheDir(), "instant-pick.png");
        Bitmap bands = bands();
        try (FileOutputStream output = new FileOutputStream(file)) {
            assertTrue(bands.compress(Bitmap.CompressFormat.PNG, 100, output));
        }
        bands.recycle();
        return Uri.fromFile(file);
    }

    private static void assertRed(String what, int pixel) {
        assertTrue(what + " " + Integer.toHexString(pixel), Color.red(pixel) > 200 && Color.green(pixel) < 60 && Color.blue(pixel) < 60);
    }

    private Intent startedScreen() {
        Intent started = shadowOf(app).getNextStartedActivity();
        assertNotNull("The pick screen didn't open", started);
        return started;
    }

    @Test public void offTheCameraTakesThePhoto() {
        installGallery();
        Controller instants = new Controller();
        instants.press();
        assertNull(shadowOf(app).getNextStartedActivity());
        assertEquals(1, instants.photographed);
        assertFalse(InstantGallery.holding());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void onThePressIsHeldBeforeTheCaptureAndThePickScreenOpens() {
        installGallery();
        switchOn();
        Controller instants = new Controller();
        instants.press();
        assertEquals("#375: the camera took a photo before the gallery opened", 0, instants.photographed);
        assertTrue(InstantGallery.holding());
        Intent screen = startedScreen();
        assertEquals(new ComponentName(app.getPackageName(), InstantPickActivity.class.getName()), screen.getComponent());
        assertTrue("Started without an activity", (screen.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        assertTrue(Settings.lastActive(InstantGallery.KEY) > 0);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test @Config(sdk = 36) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void theCameraClosingForTheGalleryLeavesTheHeldPressForThePick() throws IOException {
        installGallery();
        switchOn();
        Controller instants = new Controller();
        Operation held = instants.press();
        // #375: opening the gallery closes the camera, and Messenger answered the held photo with its preview.
        instants.cameraClosed(preview());
        assertTrue("Nothing went out while the gallery was open", instants.sent.isEmpty());
        assertTrue(instants.open.contains(held));
        assertEquals("Every other photo still gets Messenger's own answer", 0, InstantGallery.answer(new Operation()));

        boolean[] done = {false};
        InstantGallery.picked(app, savedBands(), () -> done[0] = true);
        assertEquals(1, instants.sent.size());
        Bitmap sent = instants.sent.get(0);
        assertRed("middle", sent.getPixel(sent.getWidth() / 2, sent.getHeight() / 2));
        assertTrue("Cut to the screen's upright shape", sent.getHeight() >= sent.getWidth());
        assertEquals(0, instants.photographed);
        assertEquals(0, instants.dropped);
        assertFalse(InstantGallery.holding());
        assertTrue("The pick screen closes once the photo is read", done[0]);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void withNoGalleryAppTheShutterSaysSoAndTheCameraTakesThePhoto() {
        switchOn();
        assertNull(InstantGallery.screenIntent(app));
        assertFalse(Settings.available(InstantGallery.KEY));
        Controller instants = new Controller();
        instants.press();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(new SettingsText(app).get("gallery_missing"), ShadowToast.getTextOfLatestToast());
        assertEquals(1, instants.photographed);
        assertFalse(InstantGallery.holding());

        installGallery();
        assertTrue(Settings.available(InstantGallery.KEY));
        // A Root Mount install keeps the stock manifest, so Android doesn't know the pick screen.
        android.content.Context stock = new android.content.ContextWrapper(app) {
            @Override public String getPackageName() { return "com.example.without.pick.screen"; }
        };
        assertNull(InstantGallery.screenIntent(stock));
        assertNotNull(InstantGallery.screenIntent(app));
    }

    @Test public void aBackOutDropsThePressThroughTheSendersOwnCatch() {
        installGallery();
        switchOn();
        Controller instants = new Controller();
        Operation held = instants.press();
        InstantGallery.canceled();
        assertEquals(1, instants.dropped);
        assertFalse("Messenger let go of the operation", instants.open.contains(held));
        assertTrue(instants.sent.isEmpty());
        assertEquals(0, instants.photographed);
        assertFalse(InstantGallery.holding());
        assertTrue(Settings.hookErrors.isEmpty());

        // The shutter is free again: the next press opens the gallery.
        instants.press();
        assertTrue(InstantGallery.holding());
    }

    @Test public void aPressTheGalleryNeverAnsweredIsDroppedByTheNext() {
        installGallery();
        switchOn();
        Controller instants = new Controller();
        instants.press();
        startedScreen();
        instants.press();
        assertEquals(1, instants.dropped);
        assertEquals(0, instants.photographed);
        assertTrue(InstantGallery.holding());
        startedScreen();
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test @Config(sdk = 36) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void switchingOffOrPausingDropsWhatWaits() throws IOException {
        installGallery();
        switchOn();
        Controller instants = new Controller();
        instants.press();
        // Pause came on while the gallery was open: the pick is let go and the held press dropped.
        Settings.preferences.edit().putBoolean("paused", true).commit();
        InstantGallery.picked(app, savedBands(), () -> {});
        assertEquals(1, instants.dropped);
        assertTrue(instants.sent.isEmpty());
        assertFalse(InstantGallery.holding());

        // A held press, then the switch goes off: the next press drops it and the camera takes the photo.
        Settings.preferences.edit().putBoolean("paused", false).commit();
        instants.press();
        assertTrue(InstantGallery.holding());
        Settings.preferences.edit().putBoolean(InstantGallery.KEY, false).commit();
        instants.press();
        assertEquals(2, instants.dropped);
        assertEquals(1, instants.photographed);
        assertFalse(InstantGallery.holding());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test @Config(sdk = 36) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void aPickIsCutFromItsMiddleAndNeverOverTheLimit() {
        Bitmap pick = bands();
        Bitmap wide = InstantGallery.fitted(pick, 160, 120);
        assertTrue(pick.isRecycled());
        assertEquals(160, wide.getWidth());
        assertEquals(120, wide.getHeight());
        // A 4:3 cut of the 3:1 bands reaches into the blue and green ones.
        int left = wide.getPixel(2, 60), right = wide.getPixel(157, 60);
        assertTrue(Integer.toHexString(left), Color.blue(left) > 200 && Color.red(left) < 60);
        assertTrue(Integer.toHexString(right), Color.green(right) > 200 && Color.red(right) < 60);
        assertRed("middle", wide.getPixel(80, 60));

        Bitmap big = InstantGallery.fitted(bands(), 4000, 3000);
        assertEquals(InstantGallery.MAX_EDGE, big.getWidth());
        assertEquals(1536, big.getHeight());

        // Without a usable shape the pick keeps its own.
        Bitmap own = InstantGallery.fitted(bands(), 0, 0);
        assertEquals(300, own.getWidth());
        assertEquals(100, own.getHeight());
        assertEquals(Bitmap.Config.ARGB_8888, own.getConfig());
    }

    @Test public void aScreenWithoutMessengersSenderLeavesTheCameraAlone() {
        installGallery();
        switchOn();
        Object changed = new Object() {
            @SuppressWarnings("unused") private void A09(Object settings, Operation operation, boolean retry) {}
        };
        assertEquals(0, InstantGallery.shutter(changed, new Operation()));
        assertFalse(InstantGallery.holding());
        assertNull("Nothing opened", shadowOf(app).getNextStartedActivity());
        assertTrue(Settings.hookErrors.containsKey(InstantGallery.KEY));
    }

    @Test @Config(sdk = 36) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void thePickScreenHandsThePhotoOverAndClosesOnceItsRead() throws IOException {
        installGallery();
        switchOn();
        Controller instants = new Controller();
        instants.press();
        try (ActivityController<InstantPickActivity> controller = Robolectric.buildActivity(InstantPickActivity.class).setup()) {
            ShadowActivity screen = shadowOf(controller.get());
            ShadowActivity.IntentForResult started = screen.getNextStartedActivityForResult();
            assertNotNull(started);
            assertEquals(Intent.ACTION_PICK, started.intent.getAction());
            assertEquals("One photo, never a video", "image/*", started.intent.getType());
            // A gallery that answers in ClipData.
            Intent picked = new Intent();
            picked.setClipData(ClipData.newRawUri("", savedBands()));
            screen.receiveResult(started.intent, Activity.RESULT_OK, picked);
            assertEquals(1, instants.sent.size());
            assertTrue(controller.get().isFinishing());
        }
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void closingThePickScreenWithNothingPickedFreesTheShutter() {
        installGallery();
        switchOn();
        Controller instants = new Controller();
        instants.press();
        try (ActivityController<InstantPickActivity> controller = Robolectric.buildActivity(InstantPickActivity.class).setup()) {
            ShadowActivity screen = shadowOf(controller.get());
            screen.receiveResult(screen.getNextStartedActivityForResult().intent, Activity.RESULT_CANCELED, null);
            assertTrue(controller.get().isFinishing());
        }
        assertEquals(1, instants.dropped);

        // A gallery that says OK but hands nothing back is a back-out too.
        instants.press();
        try (ActivityController<InstantPickActivity> controller = Robolectric.buildActivity(InstantPickActivity.class).setup()) {
            ShadowActivity screen = shadowOf(controller.get());
            screen.receiveResult(screen.getNextStartedActivityForResult().intent, Activity.RESULT_OK, new Intent());
            assertTrue(controller.get().isFinishing());
        }
        assertEquals(2, instants.dropped);

        // Closed some other way before the gallery answered.
        instants.press();
        ActivityController<InstantPickActivity> closed = Robolectric.buildActivity(InstantPickActivity.class).setup();
        closed.get().finish();
        closed.pause().stop().destroy();
        assertEquals(3, instants.dropped);
        assertFalse(InstantGallery.holding());
        assertTrue(instants.sent.isEmpty());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void withTheGalleryAppGoneThePickScreenSaysSoAndFreesTheShutter() {
        installGallery();
        switchOn();
        Controller instants = new Controller();
        instants.press();
        shadowOf(app.getPackageManager()).removeResolveInfosForIntent(new Intent(Intent.ACTION_PICK).setType("image/*"), "com.example.gallery");
        // The shutter's own start of the pick screen comes off the shared queue first.
        Intent opened = shadowOf(app).getNextStartedActivity();
        assertEquals(InstantPickActivity.class.getName(), opened.getComponent().getClassName());
        try (ActivityController<InstantPickActivity> controller = Robolectric.buildActivity(InstantPickActivity.class).setup()) {
            assertNull("The pick screen opened something with no gallery app", shadowOf(app).getNextStartedActivity());
            assertTrue(controller.get().isFinishing());
            assertEquals(new SettingsText(app).get("gallery_missing"), ShadowToast.getTextOfLatestToast());
        }
        assertEquals(1, instants.dropped);
        assertFalse(InstantGallery.holding());
    }

    @Test public void aPictureThatCantBeReadSaysSoAndFreesTheShutter() {
        installGallery();
        switchOn();
        Controller instants = new Controller();
        instants.press();
        InstantGallery.picked(app, Uri.fromFile(new File(app.getCacheDir(), "no-such-photo.png")), () -> {});
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(new SettingsText(app).get("gallery_failed"), ShadowToast.getTextOfLatestToast());
        assertEquals(1, instants.dropped);
        assertFalse(InstantGallery.holding());
        assertTrue("A missing file isn't a failure of the control", Settings.hookErrors.isEmpty());
    }
}
