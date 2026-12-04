package app.czyeru.extension.tiktok.playlists;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.preference.Preference;
import android.provider.MediaStore;
import android.view.View;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.privacy.FavoritesLibrary;
import app.czyeru.extension.tiktok.settings.preference.SettingsUi;

/** Writes the last scan to a CSV or JSON file in Downloads. */
@SuppressWarnings("deprecation")
public final class ExportFavoritesPreference extends Preference {
    public ExportFavoritesPreference(Context context) {
        super(context);
        setKey("action_export_favorites");
        setPersistent(false);
        setTitle("Export favorites");
        setSummary("Save the last favorites scan to Downloads as a CSV or JSON file.");
    }

    @Override
    protected void onClick() {
        Context app = getContext().getApplicationContext();
        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setTitle("Export favorites")
                .setItems(new String[]{"CSV", "JSON"}, (ignored, which) ->
                        Utils.runOnBackgroundThread(() -> export(app, which == 1)))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
        SettingsUi.styleStandardAlertDialog(dialog);
    }

    private static void export(Context context, boolean json) {
        try {
            FavoritesLibrary.Index index = FavoritesLibrary.load(context);
            if (index == null) {
                Utils.showToastLong("Tap Scan favorites first");
                return;
            }
            String text = json ? FavoritesData.toJson(index) : FavoritesData.toCsv(index);
            String name = "tiktok-favorites-" + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date())
                    + (json ? ".json" : ".csv");
            String where = write(context, name, json ? "application/json" : "text/csv",
                    text.getBytes(StandardCharsets.UTF_8));
            Utils.showToastLong("Exported " + index.videos.size() + " videos to " + where);
        } catch (Throwable failure) {
            Logger.printException(() -> "Favorites export failed", failure);
            Utils.showToastLong("The export failed. Nothing was saved.");
        }
    }

    /** Before Android 10 the shared Downloads folder needs a permission, so the app's own folder is used. */
    private static String write(Context context, String name, String mime, byte[] bytes) throws IOException {
        if (Build.VERSION.SDK_INT < 29) {
            File file = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), name);
            try (OutputStream output = new FileOutputStream(file)) {
                output.write(bytes);
            }
            return file.getAbsolutePath();
        }
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (uri == null) throw new IOException("Could not create the file");
        try {
            try (OutputStream output = context.getContentResolver().openOutputStream(uri, "w")) {
                if (output == null) throw new IOException("Could not open the file");
                output.write(bytes);
            }
            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            if (context.getContentResolver().update(uri, values, null, null) != 1) {
                throw new IOException("Could not publish the file");
            }
        } catch (IOException | RuntimeException failure) {
            try {
                context.getContentResolver().delete(uri, null, null);
            } catch (RuntimeException cleanup) {
                failure.addSuppressed(cleanup);
            }
            throw failure;
        }
        return "Downloads/" + name;
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        app.czyeru.extension.tiktok.Utils.setTitleAndSummaryColor(view);
    }
}
