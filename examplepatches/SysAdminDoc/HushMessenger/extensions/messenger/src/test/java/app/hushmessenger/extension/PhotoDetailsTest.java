package app.hushmessenger.extension;

import android.graphics.Bitmap;
import android.media.ExifInterface;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLog;
import static org.junit.Assert.*;

// A real JPEG to read and save EXIF in needs the native graphics stack; the legacy stand-in writes no image data.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class PhotoDetailsTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();
    private Set<String> installed;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        installed = Settings.installed;
        Set<String> with = new HashSet<>(installed);
        with.add(PhotoDetails.KEY);
        Settings.installed = with;
        ShadowLog.clear();
    }

    @After public void restore() {
        Settings.installed = installed;
    }

    private static void switchOn() { Settings.preferences.edit().putBoolean(PhotoDetails.KEY, true).commit(); }

    /** A photo from a phone camera that saves where it was: what Messenger's resizer copies into its smaller copy. */
    private File geotagged() throws IOException {
        File file = folder.newFile();
        Bitmap bitmap = Bitmap.createBitmap(64, 48, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(0xFF3366CC);
        try (FileOutputStream out = new FileOutputStream(file)) {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out));
        }
        ExifInterface exif = new ExifInterface(file.getPath());
        exif.setAttribute(ExifInterface.TAG_GPS_LATITUDE, "27/1,4/1,3000/100");
        exif.setAttribute(ExifInterface.TAG_GPS_LATITUDE_REF, "N");
        exif.setAttribute(ExifInterface.TAG_GPS_LONGITUDE, "82/1,26/1,1500/100");
        exif.setAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF, "W");
        exif.setAttribute(ExifInterface.TAG_MAKE, "samsung");
        exif.setAttribute(ExifInterface.TAG_MODEL, "SM-S901U");
        exif.setAttribute(ExifInterface.TAG_DATETIME, "2026:11:30 10:15:00");
        exif.setAttribute(ExifInterface.TAG_ORIENTATION, String.valueOf(ExifInterface.ORIENTATION_ROTATE_90));
        exif.saveAttributes();
        return file;
    }

    private static final String[] PLANTED = {
        ExifInterface.TAG_GPS_LATITUDE, ExifInterface.TAG_GPS_LATITUDE_REF, ExifInterface.TAG_GPS_LONGITUDE,
        ExifInterface.TAG_GPS_LONGITUDE_REF, ExifInterface.TAG_MAKE, ExifInterface.TAG_MODEL, ExifInterface.TAG_DATETIME
    };

    /** Runs the hook where the patch puts it, right before Messenger saves its copy's tags, and reads the file back. */
    private static ExifInterface resized(File copy) throws IOException {
        ExifInterface exif = new ExifInterface(copy.getPath());
        PhotoDetails.scrub(exif);
        exif.saveAttributes();
        return new ExifInterface(copy.getPath());
    }

    @Test public void messengersResizedCopyKeepsOnlyItsRotation() throws IOException {
        ExifInterface off = resized(geotagged());
        for (String tag : PLANTED) assertNotNull("off, Messenger's copy is left alone: " + tag, off.getAttribute(tag));
        assertEquals(0, Settings.lastActive(PhotoDetails.KEY));

        switchOn();
        ExifInterface on = resized(geotagged());
        for (String tag : PLANTED) assertNull(tag + " goes", on.getAttribute(tag));
        assertFalse("no position left", on.getLatLong(new float[2]));
        assertEquals("it still shows the right way up", ExifInterface.ORIENTATION_ROTATE_90,
            on.getAttributeInt(ExifInterface.TAG_ORIENTATION, 0));
        assertTrue(Settings.lastActive(PhotoDetails.KEY) > 0);
        assertTrue(ShadowLog.getLogsForTag("HushMessenger").stream()
            .anyMatch(item -> item.msg.equals("Photo details: removed " + PLANTED.length + " from Messenger's copy")));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void aPhotoWithNothingToRemoveIsntAUse() throws IOException {
        switchOn();
        File plain = geotagged();
        ExifInterface exif = new ExifInterface(plain.getPath());
        for (String tag : PLANTED) exif.setAttribute(tag, null);
        exif.saveAttributes();
        ExifInterface after = resized(plain);
        assertEquals(ExifInterface.ORIENTATION_ROTATE_90, after.getAttributeInt(ExifInterface.TAG_ORIENTATION, 0));
        assertEquals(0, Settings.lastActive(PhotoDetails.KEY));
        PhotoDetails.scrub(null);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void pausedLeavesTheCopyAsMessengerMadeIt() throws IOException {
        switchOn();
        Settings.preferences.edit().putBoolean("paused", true).commit();
        ExifInterface paused = resized(geotagged());
        for (String tag : PLANTED) assertNotNull(tag, paused.getAttribute(tag));
        assertEquals(0, Settings.lastActive(PhotoDetails.KEY));
    }

    @Test public void aCopyThatWontLetGoIsRecordedNotThrown() throws IOException {
        switchOn();
        File photo = geotagged();
        ExifInterface stubborn = new ExifInterface(photo.getPath()) {
            @Override public void setAttribute(String tag, String value) {
                throw new IllegalStateException("read only");
            }
        };
        PhotoDetails.scrub(stubborn);
        assertTrue(Settings.hookErrors.containsKey(PhotoDetails.KEY));
    }

    @Test public void noPhotoGoesOutAsItsOwnFileWhileItsOn() {
        Map<String, Object> config = new HashMap<>();
        config.put(PhotoDetails.PASSTHROUGH, 500);
        config.put("ENABLE_UIT_TRANSCODING", true);
        PhotoDetails.transcodeConfig(config);
        assertEquals("off, Messenger's own threshold stays", 500, config.get(PhotoDetails.PASSTHROUGH));

        switchOn();
        Settings.preferences.edit().putBoolean("paused", true).commit();
        PhotoDetails.transcodeConfig(config);
        assertEquals(500, config.get(PhotoDetails.PASSTHROUGH));

        Settings.preferences.edit().putBoolean("paused", false).commit();
        PhotoDetails.transcodeConfig(config);
        assertEquals(0, config.get(PhotoDetails.PASSTHROUGH));
        assertEquals("nothing else changes", true, config.get("ENABLE_UIT_TRANSCODING"));
        assertEquals("picking the route isn't a use", 0, Settings.lastActive(PhotoDetails.KEY));

        Map<String, Object> without = new HashMap<>();
        PhotoDetails.transcodeConfig(without);
        assertTrue("a config with no threshold gets none", without.isEmpty());
        PhotoDetails.transcodeConfig(null);
        assertTrue(Settings.hookErrors.isEmpty());

        PhotoDetails.transcodeConfig(Collections.singletonMap(PhotoDetails.PASSTHROUGH, 500));
        assertTrue("a map it can't change is recorded, not thrown", Settings.hookErrors.containsKey(PhotoDetails.KEY));
    }
}
