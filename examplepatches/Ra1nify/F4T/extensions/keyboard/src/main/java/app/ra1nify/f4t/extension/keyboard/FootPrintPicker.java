package app.ra1nify.f4t.extension.keyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Custom foot-print icon import: the settings page launches the system picker and the
 * patched document activity forwards the result here for copying into the cache.
 */
public final class FootPrintPicker {

    private static final String TAG = "F4TFootPrintPicker";
    static final int REQUEST_CODE = 0x4644;

    private FootPrintPicker() {
    }

    static void pick(Activity activity) {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            activity.startActivityForResult(intent, REQUEST_CODE);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to launch image picker", t);
        }
    }

    /** Called from the patched document activity onActivityResult head. */
    public static void onActivityResult(Object activityObject, int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_CODE || resultCode != Activity.RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        Context context = activityObject instanceof Activity
                ? ((Activity) activityObject).getApplicationContext()
                : KeyboardEntry.context();
        if (context == null) return;
        final Context appContext = context;
        Thread thread = new Thread(() -> {
            InputStream input = null;
            FileOutputStream output = null;
            try {
                input = appContext.getContentResolver().openInputStream(uri);
                if (input == null) return;
                File target = new File(appContext.getCacheDir(), KeyEffects.KEY_CUSTOM_FOOTPRINT_FILE);
                output = new FileOutputStream(target);
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    output.write(buffer, 0, read);
                }
                output.flush();
                android.graphics.Bitmap decoded = KeyEffects.decodeCustomFootPrintFile(target);
                if (decoded != null) KeyEffects.setCustomFootPrintBitmap(decoded);
                Log.i(TAG, "Custom foot-print icon saved (" + target.length() + " bytes)");
            } catch (Throwable t) {
                Log.w(TAG, "Failed to save custom foot-print icon", t);
            } finally {
                try {
                    if (input != null) input.close();
                } catch (Throwable ignored) {
                }
                try {
                    if (output != null) output.close();
                } catch (Throwable ignored) {
                }
            }
        });
        thread.setName("f4t-footprint-import");
        thread.start();
    }
}
