/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** The path a file send ends up with, for a photo with details in it and for everything else. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SentPhotosTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    @Before public void setUp() {
        Settings.CLEAN_SENT_PHOTOS.save(true);
        HookStatus.clear();
        ShadowToast.reset();
    }

    @After public void tearDown() {
        Settings.CLEAN_SENT_PHOTOS.resetToDefault();
        HookStatus.clear();
    }

    @Test public void offSendsTheFileItself() throws Exception {
        Settings.CLEAN_SENT_PHOTOS.resetToDefault();
        assertFalse(Settings.CLEAN_SENT_PHOTOS.get());
        String photo = photo("IMG_1.jpg", PhotoDetailsTest.jpegWithDetails());
        assertEquals(photo, SentPhotos.clean(photo));
        String broken = photo("IMG_2.jpg", PhotoDetailsTest.brokenJpeg());
        assertEquals(broken, SentPhotos.clean(broken));
        assertFalse("nothing is made", copies().exists());
    }

    @Test public void aPhotoGoesOutAsACopyWithItsNameAndWithoutItsDetails() throws Exception {
        byte[] original = PhotoDetailsTest.jpegWithDetails();
        String photo = photo("IMG_1.jpg", original);
        File sent = new File(SentPhotos.clean(photo));
        assertNotEquals(photo, sent.getPath());
        assertEquals("the receiver sees the photo's own name", "IMG_1.jpg", sent.getName());
        assertEquals("a folder of its own in the shared cache", copies(), sent.getParentFile().getParentFile());
        assertFalse(new String(Files.readAllBytes(sent.toPath()), StandardCharsets.ISO_8859_1).contains(PhotoDetailsTest.SECRET));
        assertArrayEquals("the photo on the phone stays as it was", original, Files.readAllBytes(new File(photo).toPath()));
        assertNull(toast());
        // Forwarding or resending the copy finds nothing left to clean.
        assertEquals(sent.getPath(), SentPhotos.clean(sent.getPath()));
    }

    @Test public void twoPhotosWithOneNameDoNotMeet() throws Exception {
        String one = SentPhotos.clean(photo("IMG_1.jpg", PhotoDetailsTest.jpegWithDetails()));
        File other = new File(folder.newFolder(), "IMG_1.jpg");
        Files.write(other.toPath(), PhotoDetailsTest.jpegWithDetails());
        assertNotEquals(one, SentPhotos.clean(other.getPath()));
        assertTrue(new File(one).isFile());
    }

    @Test public void filesWithNothingToTakeOutGoAsTheyAre() throws Exception {
        for (String path : new String[]{photo("clean.jpg", PhotoDetailsTest.jpegWithout()),
                photo("notes.pdf", "%PDF-1.7".getBytes(StandardCharsets.US_ASCII)), new File(folder.getRoot(), "gone.jpg").getPath(),
                folder.getRoot().getPath()}) {
            assertEquals(path, SentPhotos.clean(path));
        }
        assertNull(SentPhotos.clean(null));
        assertNull(toast());
        assertFalse(copies().exists());
    }

    /** Telegram answers a file that isn't there by not sending anything. */
    @Test public void aPhotoThatCannotBeCleanedIsNotSent() throws Exception {
        String sent = SentPhotos.clean(photo("IMG_1.jpg", PhotoDetailsTest.brokenJpeg()));
        assertFalse(new File(sent).exists());
        assertEquals("Couldn't clean this photo, so it wasn't sent.", toast());
    }

    @Test public void aPhotoThatCannotBeCopiedIsNotSent() throws Exception {
        // A file where the folder for the copies should be.
        assertTrue(copies().createNewFile());
        String sent = SentPhotos.clean(photo("IMG_1.jpg", PhotoDetailsTest.jpegWithDetails()));
        assertFalse(new File(sent).exists());
        assertEquals("Couldn't clean this photo, so it wasn't sent.", toast());
    }

    @Test public void copiesGoAfterAWeek() throws Exception {
        File old = new File(SentPhotos.clean(photo("old.jpg", PhotoDetailsTest.jpegWithDetails())));
        File recent = new File(SentPhotos.clean(photo("recent.jpg", PhotoDetailsTest.jpegWithDetails())));
        long now = recent.getParentFile().lastModified();
        assertTrue(old.getParentFile().setLastModified(now - SentPhotos.KEEP_MS - 60_000));
        assertTrue(recent.getParentFile().setLastModified(now - SentPhotos.KEEP_MS + 60 * 60_000));
        SentPhotos.clean(photo("new.jpg", PhotoDetailsTest.jpegWithDetails()));
        assertFalse(old.getParentFile().exists());
        assertTrue(recent.isFile());
    }

    @Test public void aBrokenSwitchReadSendsTheFileItself() throws Exception {
        String photo = photo("IMG_1.jpg", PhotoDetailsTest.jpegWithDetails());
        SettingReadsForTests.breakReads(Settings.CLEAN_SENT_PHOTOS);
        try {
            assertEquals(photo, SentPhotos.clean(photo));
        } finally {
            SettingReadsForTests.mend(Settings.CLEAN_SENT_PHOTOS);
        }
    }

    private String photo(String name, byte[] bytes) throws IOException {
        File file = new File(folder.getRoot(), name);
        Files.write(file.toPath(), bytes);
        return file.getPath();
    }

    private static File copies() {
        return new File(Utils.getContext().getExternalCacheDir(), SentPhotos.FOLDER);
    }

    private static String toast() {
        ShadowLooper.idleMainLooper();
        return ShadowToast.getTextOfLatestToast();
    }
}
