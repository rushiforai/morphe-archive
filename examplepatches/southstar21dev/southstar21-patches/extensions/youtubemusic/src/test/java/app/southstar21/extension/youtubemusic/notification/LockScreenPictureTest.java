package app.southstar21.extension.youtubemusic.notification;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.file.Files;

public class LockScreenPictureTest {
    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private final Context context = new ContextWrapper(null) {
        @Override
        public File getFilesDir() {
            return folder.getRoot();
        }
    };

    private void pick(byte[] picture) throws Exception {
        Files.write(LockScreenArt.pictureFile(context).toPath(), picture);
    }

    @Test
    public void aRemovedPictureComesBack() throws Exception {
        byte[] picture = {1, 2, 3};
        pick(picture);
        byte[] kept = LockScreenArt.pictureBytes(context);
        LockScreenArt.clearPicture(context);
        assertFalse(LockScreenArt.hasPicture(context));
        LockScreenArt.restorePicture(context, kept);
        assertArrayEquals(picture, LockScreenArt.pictureBytes(context));
    }

    @Test
    public void aPicturePickedSinceStays() throws Exception {
        pick(new byte[]{9});
        LockScreenArt.restorePicture(context, new byte[]{1, 2, 3});
        assertArrayEquals(new byte[]{9}, LockScreenArt.pictureBytes(context));
    }

    @Test
    public void nothingIsKeptWithoutAPicture() {
        assertNull(LockScreenArt.pictureBytes(context));
        LockScreenArt.restorePicture(context, null);
        assertFalse(LockScreenArt.hasPicture(context));
        assertTrue(folder.getRoot().list().length == 0);
    }
}
