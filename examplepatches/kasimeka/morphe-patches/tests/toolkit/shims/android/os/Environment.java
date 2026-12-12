package android.os;

import java.io.File;

public final class Environment {
    public static final String DIRECTORY_PICTURES = "Pictures";
    public static volatile File mockPicturesDir = new File(System.getProperty("java.io.tmpdir"), "morphe-test-pictures");

    public static File getExternalStoragePublicDirectory(String type) {
        return mockPicturesDir;
    }
}
