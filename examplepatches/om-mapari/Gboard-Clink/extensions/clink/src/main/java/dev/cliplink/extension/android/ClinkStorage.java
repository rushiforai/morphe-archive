package dev.cliplink.extension.android;

import android.content.Context;

import dev.cliplink.extension.core.FilePairedStore;
import dev.cliplink.extension.core.PairedStore;

import java.io.File;
import java.io.IOException;

/**
 * File locations of the patch. The identity and the paired computers live in the no-backup
 * folder of the app, so a backup never copies the private key to another device.
 */
public final class ClinkStorage {
    private ClinkStorage() {
    }

    private static Context app(Context context) {
        return context.getApplicationContext() != null ? context.getApplicationContext() : context;
    }

    /** Root folder of the patch data. */
    public static File dataDir(Context context) {
        File dir = new File(app(context).getNoBackupFilesDir(), "clink");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        return dir;
    }

    /** Folder of the long-term key and certificate. */
    public static File identityDir(Context context) {
        File dir = new File(dataDir(context), "identity");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        return dir;
    }

    /** The list of paired computers. */
    public static PairedStore pairedStore(Context context) throws IOException {
        return new FilePairedStore(new File(dataDir(context), "paired.json"));
    }

    /** Folder for received images. The media provider serves files from here only. */
    public static File mediaDir(Context context) {
        File dir = new File(app(context).getCacheDir(), "clink-media");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        return dir;
    }
}
