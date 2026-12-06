/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.fonts;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Picks a font file, checks it loads, and asks what to call it in the typeface lists. */
public final class FontPickerActivity extends Activity {
    private static final String TAG = "MixFonts";
    private static final int PICK = 1;

    private File picked;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) return;
        // Font files rarely carry a font type, so any file can be picked and is checked once copied.
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
        startActivityForResult(pick, PICK);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK || result != RESULT_OK || data == null || data.getData() == null) {
            finish();
            return;
        }
        Uri uri = data.getData();
        String name = displayName(uri);
        picked = copy(uri, name);
        if (picked == null || CustomFonts.read(picked) == null) {
            if (picked != null) //noinspection ResultOfMethodCallIgnored
                picked.delete();
            Toast.makeText(this, "Not a usable font", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        // Named on the Fonts screen, in Sync's own input sheet.
        FontSettingsUi.picked(picked, name == null ? "" : name.replaceFirst("\\.[^.]+$", ""));
        finish();
    }

    private String displayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME},
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) return cursor.getString(0);
        } catch (RuntimeException e) {
            Log.w(TAG, "font name unreadable: " + e.getClass().getSimpleName());
        }
        return null;
    }

    /** [uri] copied into the fonts folder, keeping its extension, or null when it can't be read. */
    private File copy(Uri uri, String name) {
        String extension = name != null && name.matches(".*\\.[A-Za-z0-9]{2,5}") ? name.substring(name.lastIndexOf('.')) : ".ttf";
        File file = new File(CustomFonts.folder(), System.currentTimeMillis() + extension.toLowerCase(java.util.Locale.ROOT));
        try (InputStream in = getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(file)) {
            if (in == null) return null;
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            return file;
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "font not copied: " + e.getClass().getSimpleName());
            //noinspection ResultOfMethodCallIgnored
            file.delete();
            return null;
        }
    }
}
