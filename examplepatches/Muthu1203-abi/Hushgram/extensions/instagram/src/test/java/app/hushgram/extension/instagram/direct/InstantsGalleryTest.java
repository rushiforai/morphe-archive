/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.direct;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.diagnostics.HookStatus;

/**
 * Gallery photos in Instants: the shutter sends the camera's own photo unless one was picked, a pick
 * is sent once and only by the camera it was picked in, and the square sent is the one framed.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class InstantsGalleryTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private HookStatus.Snapshot saved;
    private final Bitmap taken = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);

    @Before public void setUp() {
        saved = HookStatus.snapshotAndClear();
        InstantsGallery.resetForTests();
        Settings.GALLERY_INSTANTS.save(true);
    }

    @After public void tearDown() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        InstantsGallery.resetForTests();
        Settings.GALLERY_INSTANTS.resetToDefault();
        HookStatus.restore(saved);
    }

    /** Left half red, right half blue. */
    private static Bitmap photo(int width, int height) {
        Bitmap photo = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        for (int x = 0; x < width; x++) for (int y = 0; y < height; y++) photo.setPixel(x, y, x < width / 2 ? Color.RED : Color.BLUE);
        return photo;
    }

    @Test public void withNothingPickedTheCamerasPhotoGoesOn() {
        InstantsGallery.opened();
        assertSame(taken, InstantsGallery.swap(taken));
        assertNull(InstantsGallery.swap(null));
    }

    @Test public void aPickIsSentOnceInstead() {
        InstantsGallery.opened();
        assertTrue(InstantsGallery.offer(photo(80, 40), InstantsGallery.sessionForTests()));
        Bitmap sent = InstantsGallery.swap(taken);
        assertEquals(40, sent.getWidth());
        assertEquals(40, sent.getHeight());
        assertEquals("the middle of the photo", Color.RED, sent.getPixel(5, 20));
        assertEquals(Color.BLUE, sent.getPixel(34, 20));
        assertSame("the next shot is the camera's", taken, InstantsGallery.swap(taken));
    }

    @Test public void switchedOffTheCamerasPhotoGoesOn() {
        InstantsGallery.opened();
        assertTrue(InstantsGallery.offer(photo(8, 8), InstantsGallery.sessionForTests()));
        Settings.GALLERY_INSTANTS.save(false);
        assertSame(taken, InstantsGallery.swap(taken));
    }

    /** A photo read after its camera closed, or for an earlier one, never reaches the next. */
    @Test public void aPickBelongsToTheCameraItWasMadeIn() {
        int none = InstantsGallery.sessionForTests();
        assertFalse(InstantsGallery.offer(photo(8, 8), none));
        InstantsGallery.opened();
        int first = InstantsGallery.sessionForTests();
        assertTrue(InstantsGallery.offer(photo(8, 8), first));
        InstantsGallery.closed();
        assertNull(InstantsGallery.pickForTests());
        assertFalse(InstantsGallery.offer(photo(8, 8), first));
        InstantsGallery.opened();
        assertFalse(InstantsGallery.offer(photo(8, 8), first));
        assertSame(taken, InstantsGallery.swap(taken));
    }

    /** The next camera can open before the last is let go. */
    @Test public void theLastCameraClosingLateKeepsTheNextOnesPick() {
        InstantsGallery.opened();
        InstantsGallery.opened();
        assertTrue(InstantsGallery.offer(photo(8, 8), InstantsGallery.sessionForTests()));
        InstantsGallery.closed();
        assertNotNull(InstantsGallery.pickForTests());
        InstantsGallery.closed();
        InstantsGallery.closed();
        assertNull(InstantsGallery.pickForTests());
    }

    @Test public void theFrameStaysInsideThePhoto() {
        InstantFrame frame = new InstantFrame(400, 200);
        assertEquals(new Rect(100, 0, 300, 200), frame.square());
        frame.drag(0.5f, 5f);
        assertEquals("a drag right shows more of the left", new Rect(0, 0, 200, 200), frame.square());
        frame.drag(-9f, 0f);
        assertEquals(new Rect(200, 0, 400, 200), frame.square());
        frame.reset();
        frame.pinch(2f, 0f, 0f);
        assertEquals("the corner under the fingers stays", new Rect(100, 0, 200, 100), frame.square());
        frame.pinch(100f, 0.5f, 0.5f);
        assertEquals(200 / InstantFrame.MAX_ZOOM, frame.side(), 0.01f);
        frame.pinch(0.001f, 1f, 1f);
        assertEquals(200, frame.square().width());
        Rect held = frame.square();
        assertTrue(held.toString(), held.left >= 0 && held.right <= 400 && held.top == 0);
    }

    @Test public void alargeSquareIsMadeSmaller() {
        InstantFrame frame = new InstantFrame(2000, 1600);
        assertEquals(InstantFrame.MAX_SIDE, frame.cut(Bitmap.createBitmap(2000, 1600, Bitmap.Config.ARGB_8888)).getWidth());
        assertEquals(1, InstantsGallery.sample(1080, 1920));
        assertEquals(1, InstantsGallery.sample(2000, 1600));
        assertEquals(2, InstantsGallery.sample(4000, 3000));
        assertEquals("a long picture fits in memory", 4, InstantsGallery.sample(1000, 12000));
    }
}
