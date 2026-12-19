/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.misc;

import static app.morphe.extension.hushthreads.misc.JpegBytes.APP0;
import static app.morphe.extension.hushthreads.misc.JpegBytes.APP1;
import static app.morphe.extension.hushthreads.misc.JpegBytes.jpeg;
import static app.morphe.extension.hushthreads.misc.PhotoMetadataForTests.photo;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.BaseSettings;

/** What path Threads uploads, and what it reads from a photo, with the switch on and off. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PhotoMetadataTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void start() {
        HookStatus.clear();
        PhotoMetadata.staleCleared = false;
        File[] left = folder().listFiles();
        if (left != null) for (File file : left) assertTrue(file.delete());
    }

    @After
    public void restore() {
        Settings.STRIP_PHOTO_METADATA.resetToDefault();
        HookStatus.clear();
        PhotoMetadata.staleCleared = false;
    }

    private static File folder() {
        return new File(RuntimeEnvironment.getApplication().getCacheDir(), PhotoMetadata.FOLDER);
    }

    private static List<String> inFolder() {
        String[] names = folder().list();
        List<String> sorted = names == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(names));
        Collections.sort(sorted);
        return sorted;
    }

    private static String counts() {
        return String.join("\n", HookStatus.report());
    }

    private static void assertCounted(String label, int times) {
        String report = counts();
        assertTrue(report, report.contains(label + " " + times));
    }

    private static byte[] read(File file) throws IOException {
        return Files.readAllBytes(file.toPath());
    }

    @Test
    public void theSwitchStartsOffAndThreadsGetsEverythingAsItWas() {
        assertFalse(Settings.STRIP_PHOTO_METADATA.get());
        String path = photo("IMG_0001.jpg", JpegBytes.withGpsExif()).getPath();
        Double latitude = 40.7;

        assertSame(path, PhotoMetadata.uploadPath(path));
        assertFalse(PhotoMetadata.skipsCameraData());
        assertSame(latitude, PhotoMetadata.photoLocation(latitude));
        assertFalse("no folder made", folder().exists());
        assertCounted(PhotoMetadata.LEFT_TO_THREADS + "switch off", 3);
    }

    @Test
    public void onAPhotoGoesUpAsACopyWithoutItsLocationAndTheOriginalIsUntouched() throws IOException {
        Settings.STRIP_PHOTO_METADATA.save(true);
        File original = photo("IMG_0001.jpg", JpegBytes.withGpsExif());
        byte[] before = read(original);

        String copy = PhotoMetadata.uploadPath(original.getPath());

        assertNotEquals(original.getPath(), copy);
        File copied = new File(copy);
        assertEquals(folder(), copied.getParentFile());
        assertTrue(copied.getName(), copied.getName().endsWith(".jpg"));
        assertArrayEquals(jpeg().segment(APP0, JpegBytes.jfif()).segment(APP1, JpegBytes.exif(true, 6, false, false))
                .picture().bytes(), read(copied));
        assertArrayEquals(before, read(original));

        // Posting the same photo again replaces its copy, and leaves no unfinished copy beside it.
        assertEquals(copy, PhotoMetadata.uploadPath(original.getPath()));
        assertEquals(Collections.singletonList(copied.getName()), inFolder());
        assertCounted(PhotoMetadata.STRIPPED, 2);
    }

    @Test
    public void aCopyHandedBackIsntCopiedAgain() {
        Settings.STRIP_PHOTO_METADATA.save(true);
        String copy = PhotoMetadata.uploadPath(photo("IMG_0002.jpg", JpegBytes.withGpsExif()).getPath());

        assertSame(copy, PhotoMetadata.uploadPath(copy));
        assertCounted(PhotoMetadata.NOTHING_TO_STRIP, 1);
    }

    /** A video, a photo with nothing to take out, a broken photo and a missing file all go up as they are. */
    @Test
    public void anythingWithoutMetadataToTakeOutGoesUpAsItIs() {
        Settings.STRIP_PHOTO_METADATA.save(true);
        String video = photo("clip.mp4", JpegBytes.join(new byte[]{0, 0, 0, 0x18}, JpegBytes.ascii("ftypmp42"))).getPath();
        String plain = photo("plain.jpg", jpeg().segment(APP1, JpegBytes.exif(true, 6, false, false)).picture().bytes()).getPath();
        String broken = photo("broken.jpg", Arrays.copyOf(JpegBytes.withGpsExif(), 40)).getPath();
        String missing = new File(RuntimeEnvironment.getApplication().getFilesDir(), "gone.jpg").getPath();

        assertSame(video, PhotoMetadata.uploadPath(video));
        assertSame(plain, PhotoMetadata.uploadPath(plain));
        assertSame(broken, PhotoMetadata.uploadPath(broken));
        assertSame(missing, PhotoMetadata.uploadPath(missing));

        assertEquals("no copy, whole or unfinished, left behind", Collections.emptyList(), inFolder());
        assertCounted(PhotoMetadata.NOT_JPEG, 1);
        assertCounted(PhotoMetadata.NOTHING_TO_STRIP, 1);
        assertCounted(PhotoMetadata.UNREADABLE, 1);
        assertCounted(PhotoMetadata.COPY_FAILED, 1);
    }

    /** A photo that can't be read is logged by the failure's kind; its message names the path. */
    @Test
    public void aCopyThatFailsLogsNoPath() {
        Settings.STRIP_PHOTO_METADATA.save(true);
        BaseSettings.DEBUG.save(true);
        try {
            ShadowLog.clear();
            String missing = new File(RuntimeEnvironment.getApplication().getFilesDir(), "private-gone.jpg").getPath();

            assertSame(missing, PhotoMetadata.uploadPath(missing));

            List<ShadowLog.LogItem> lines = ShadowLog.getLogsForTag("morphe: PhotoMetadata");
            boolean found = false;
            for (ShadowLog.LogItem line : lines) {
                assertFalse("the log never carries the photo's path: " + line.msg, line.msg.contains("private-gone"));
                if (line.msg.contains("sending the original")) {
                    found = true;
                    assertTrue(line.msg, line.msg.endsWith("FileNotFoundException"));
                }
            }
            assertTrue(lines.toString(), found);
        } finally {
            BaseSettings.DEBUG.resetToDefault();
        }
    }

    @Test
    public void aCacheFolderThatCantBeMadeLeavesTheOriginal() throws IOException {
        Settings.STRIP_PHOTO_METADATA.save(true);
        assertTrue(folder().createNewFile());
        try {
            String path = photo("IMG_0003.jpg", JpegBytes.withGpsExif()).getPath();
            assertSame(path, PhotoMetadata.uploadPath(path));
            assertCounted(PhotoMetadata.COPY_FAILED, 1);
        } finally {
            assertTrue(folder().delete());
        }
    }

    @Test
    public void beforeTheSettingsAreReadyThePathIsLeftAlone() {
        Settings.STRIP_PHOTO_METADATA.save(true);
        String path = photo("IMG_0004.jpg", JpegBytes.withGpsExif()).getPath();

        SettingsContextRule.withoutContext(() -> assertSame(path, PhotoMetadata.uploadPath(path)));
        assertCounted(PhotoMetadata.LEFT_TO_THREADS + "settings not ready", 1);
    }

    /** A suspended upload comes back through the uploader with no path; that's no upload to count. */
    @Test
    public void noPathAndNoCoordinateAreLeftAsTheyAre() {
        Settings.STRIP_PHOTO_METADATA.save(true);
        assertNull(PhotoMetadata.uploadPath(null));
        assertNull(PhotoMetadata.photoLocation(null));
        assertEquals(Collections.emptyList(), HookStatus.report());
    }

    @Test
    public void onCameraDetailsAndTheLocationAreLeftOutOfAPost() {
        Settings.STRIP_PHOTO_METADATA.save(true);
        assertTrue(PhotoMetadata.skipsCameraData());
        assertNull(PhotoMetadata.photoLocation(40.7));
        assertNull(PhotoMetadata.photoLocation(-74.0));
        assertCounted(PhotoMetadata.CAMERA_DATA_SKIPPED, 1);
        assertCounted(PhotoMetadata.LOCATION_DROPPED, 2);
    }

    /** Copies a day old go the first time an upload comes through after a start, and only then. */
    @Test
    public void oldCopiesAreClearedOnceAStart() throws IOException {
        Settings.STRIP_PHOTO_METADATA.save(true);
        assertTrue(folder().mkdirs());
        long dayAgo = System.currentTimeMillis() - PhotoMetadata.STALE_MS - 60_000;
        File old = new File(folder(), "photo-0000000000000001.jpg");
        File unfinished = new File(folder(), "photo-123.part");
        File recent = new File(folder(), "photo-0000000000000002.jpg");
        for (File file : new File[]{old, unfinished, recent}) assertTrue(file.createNewFile());
        assertTrue(old.setLastModified(dayAgo));
        assertTrue(unfinished.setLastModified(dayAgo));

        PhotoMetadata.uploadPath(photo("IMG_0005.jpg", JpegBytes.withGpsExif()).getPath());
        assertFalse(old.exists());
        assertFalse(unfinished.exists());
        assertTrue(recent.exists());

        File later = new File(folder(), "photo-0000000000000003.jpg");
        assertTrue(later.createNewFile());
        assertTrue(later.setLastModified(dayAgo));
        PhotoMetadata.uploadPath(photo("IMG_0006.jpg", JpegBytes.withGpsExif()).getPath());
        assertTrue("cleared once a start", later.exists());
    }

    @Test
    public void aCopysNameIsFixedForItsPhotoAndKeepsTheExtension() {
        File files = RuntimeEnvironment.getApplication().getFilesDir();
        File photo = new File(files, "IMG_0007.jpeg");

        assertEquals(PhotoMetadata.copyName(photo), PhotoMetadata.copyName(new File(photo.getPath())));
        assertNotEquals(PhotoMetadata.copyName(photo), PhotoMetadata.copyName(new File(files, "IMG_0008.jpeg")));
        assertTrue(PhotoMetadata.copyName(photo).matches("photo-[0-9a-f]{16}\\.jpeg"));
        assertTrue(PhotoMetadata.copyName(new File(files, "upload")).matches("photo-[0-9a-f]{16}"));
    }
}
