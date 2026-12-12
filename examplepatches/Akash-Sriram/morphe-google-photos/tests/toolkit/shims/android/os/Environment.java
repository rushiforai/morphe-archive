package android.os;

import java.io.File;

public final class Environment {
    public static final String DIRECTORY_PICTURES = "Pictures";
    public static final String MEDIA_MOUNTED = "mounted";
    public static final String MEDIA_MOUNTED_READ_ONLY = "mounted_ro";
    public static volatile File mockPicturesDir = new File(System.getProperty("java.io.tmpdir"), "morphe-test-pictures");

    public static File getExternalStoragePublicDirectory(String type) {
        return mockPicturesDir;
    }

    public static File getExternalStorageDirectory() {
        return mockPicturesDir.getParentFile();
    }

    public static boolean isExternalStorageManager() {
        return false;
    }
}
