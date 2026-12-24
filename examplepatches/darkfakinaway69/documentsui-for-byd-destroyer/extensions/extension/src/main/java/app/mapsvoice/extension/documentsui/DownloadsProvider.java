package app.mapsvoice.extension.documentsui;

import android.os.Environment;

import java.io.File;
import java.util.Collections;
import java.util.List;

/** The Download folder as "Downloads", the place the app opens on. Android's own is closed to ordinary apps. */
public final class DownloadsProvider extends StorageProvider {
    /** The root the app opens on (its default_root_uri). */
    private static final String ROOT = "downloads";

    @Override
    protected List<Volume> volumes() {
        File folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (Android10.hasStorage(getContext())) folder.mkdirs();
        int name = getContext().getResources().getIdentifier("downloads_label", "string",
                "com.google.android.documentsui");
        return Collections.singletonList(new Volume(ROOT,
                name != 0 ? getContext().getString(name) : "Downloads", folder, 0));
    }
}
