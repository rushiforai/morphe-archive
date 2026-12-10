/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.misc;

import org.robolectric.RuntimeEnvironment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;

/** Photos on disk for the Strip photo location and camera data tests. */
public final class PhotoMetadataForTests {
    private PhotoMetadataForTests() {
    }

    /** Writes [bytes] to a file named [name] in the app's files folder, the way a gallery holds a photo. */
    static File photo(String name, byte[] bytes) {
        File file = new File(RuntimeEnvironment.getApplication().getFilesDir(), name);
        try (OutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
        return file;
    }

    /** For the pause promise: whether Threads would upload a copy of a photo with a GPS position. */
    public static boolean uploadsACopy() {
        String path = photo("located.jpg", JpegBytes.withGpsExif()).getPath();
        return !path.equals(PhotoMetadata.uploadPath(path));
    }
}
