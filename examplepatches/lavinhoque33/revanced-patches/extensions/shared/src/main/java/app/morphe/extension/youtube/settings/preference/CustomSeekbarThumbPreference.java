/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3579
 * https://github.com/MorpheApp/morphe-patches/pull/3673
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4494
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-17.
 * Written by lavinhoque33, 2026-11-17 (fork integration).
 */

package app.morphe.extension.youtube.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.preference.Preference;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.CustomSeekbarThumbPatch;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Picks the custom seekbar thumb image and shows the name of the picked file.
 */
@SuppressWarnings({"unused", "deprecation"})
public class CustomSeekbarThumbPreference extends Preference {

    static final int PICK_THUMB_REQUEST_CODE = 0xC002;

    public CustomSeekbarThumbPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initialize();
    }

    public CustomSeekbarThumbPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initialize();
    }

    public CustomSeekbarThumbPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize();
    }

    public CustomSeekbarThumbPreference(Context context) {
        super(context);
        initialize();
    }

    private void initialize() {
        updateSummary();
    }

    void bindPicker(YouTubePreferenceFragment fragment) {
        setOnPreferenceClickListener(preference -> {
            openPicker(fragment);
            return true;
        });
    }

    void resetThumb() {
        CustomSeekbarThumbPatch.resetThumb(getContext());
        updateSummary();
    }

    void updateSummary() {
        String fileName = Settings.CUSTOM_SEEKBAR_THUMB_FILE.get();
        setSummary(fileName.isEmpty()
                ? str("morphe_custom_seekbar_thumb_file_summary")
                : fileName);
    }

    private static void openPicker(YouTubePreferenceFragment fragment) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        try {
            fragment.startActivityForResult(intent, PICK_THUMB_REQUEST_CODE);
        } catch (ActivityNotFoundException ex) {
            Logger.printException(() -> "No file picker found", ex);
        }
    }

    /**
     * Called by the settings fragment with the result of the file picker.
     */
    void handleActivityResult(int resultCode, @Nullable Intent data) {
        try {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                return;
            }

            Context context = getContext();
            Uri uri = data.getData();
            String fileName = getFileName(context, uri);
            if (fileName == null || !CustomSeekbarThumbPatch.importThumbFile(context, uri)) {
                Utils.showToastLong(str("morphe_custom_seekbar_thumb_file_invalid"));
                return;
            }

            Settings.CUSTOM_SEEKBAR_THUMB_FILE.save(fileName);
            updateSummary();

            CustomSeekbarThumbPatch.reloadThumb();
        } catch (Exception ex) {
            Logger.printException(() -> "handleActivityResult failure", ex);
        }
    }

    /** Uses Morphe's file-name query locally because this fork has no CustomFontFilePreference. */
    @Nullable
    private static String getFileName(Context context, Uri uri) {
        try (Cursor cursor = context.getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                if (name != null && !name.isEmpty()) {
                    return name;
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not query file name: " + uri, ex);
        }

        return uri.getLastPathSegment();
    }
}
