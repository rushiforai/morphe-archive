/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3673
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Ported to RVX by lavinhoque33, 2026-12-19.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.provider.OpenableColumns;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.patches.font.CustomFontFile;
import app.morphe.extension.shared.patches.font.CustomFontPatch;
import app.morphe.extension.shared.patches.font.CustomFontPatch.FontSource;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Picks the custom font file and shows the name of the picked file.
 * <p>
 * The settings fragment calls {@link #bind} when it is created, and passes the result of the file
 * picker to {@link #handleActivityResult}.
 */
@SuppressWarnings({"unused", "deprecation"})
public class CustomFontFilePreference extends Preference {

    public static final int PICK_FONT_REQUEST_CODE = 0xC003;

    private static final String RESET_PREFERENCE_KEY = "revanced_custom_font_reset";

    private static WeakReference<CustomFontFilePreference> shownPreference = new WeakReference<>(null);

    public CustomFontFilePreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initialize();
    }

    public CustomFontFilePreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initialize();
    }

    public CustomFontFilePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize();
    }

    public CustomFontFilePreference(Context context) {
        super(context);
        initialize();
    }

    private void initialize() {
        shownPreference = new WeakReference<>(this);
        updateSummary();
    }

    private void updateSummary() {
        String fileName = SharedYouTubeSettings.CUSTOM_FONT_FILE.get();
        setSummary(fileName.isEmpty()
                ? str("revanced_custom_font_file_summary")
                : fileName);
    }

    /**
     * Connects the font preferences of the fragment, if the patch added them.
     */
    public static void bind(PreferenceFragment fragment) {
        Preference filePreference = fragment.findPreference(SharedYouTubeSettings.CUSTOM_FONT_FILE.key);
        if (!(filePreference instanceof CustomFontFilePreference file)) {
            return;
        }

        file.setOnPreferenceClickListener(preference -> {
            openPicker(fragment);
            return true;
        });

        Preference source = fragment.findPreference(SharedYouTubeSettings.FONT_SOURCE.key);
        if (source != null) {
            source.setOnPreferenceChangeListener((preference, newValue) -> {
                if (FontSource.CUSTOM.name().equals(newValue) && !hasStoredFont(preference.getContext())) {
                    // The custom font is selected after a font file is picked.
                    openPicker(fragment);
                    return false;
                }
                return true;
            });
        }

        Preference reset = fragment.findPreference(RESET_PREFERENCE_KEY);
        if (reset != null) {
            reset.setOnPreferenceClickListener(preference -> {
                resetFont(preference.getContext(), file);
                return true;
            });
        }
    }

    private static boolean hasStoredFont(Context context) {
        return CustomFontFile.getStoredFile(context.getFilesDir()).isFile();
    }

    private static void resetFont(Context context, CustomFontFilePreference file) {
        final boolean fontWasReplaced = SharedYouTubeSettings.FONT_SOURCE.get() != FontSource.DEFAULT;

        CustomFontPatch.resetFont(context);
        file.updateSummary();

        if (fontWasReplaced) {
            AbstractPreferenceFragment.setRestartNeeded();
        }
    }

    private static void openPicker(PreferenceFragment fragment) {
        // Not all document providers report a font MIME type for font files,
        // so any file can be picked and the content of the file is checked after.
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try {
            fragment.startActivityForResult(intent, PICK_FONT_REQUEST_CODE);
        } catch (ActivityNotFoundException ex) {
            Logger.printException(() -> "No file picker found", ex);
        }
    }

    /**
     * Called by the settings fragment with the result of an activity.
     *
     * @return If the result belonged to the font picker.
     */
    public static boolean handleActivityResult(Context context, int requestCode, int resultCode,
                                               @Nullable Intent data) {
        if (requestCode != PICK_FONT_REQUEST_CODE) {
            return false;
        }

        try {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                return true;
            }

            Uri uri = data.getData();
            if (!CustomFontPatch.importFontFile(context, uri)) {
                // The font and the font source that were chosen before stay as they were.
                Utils.showToastLong(str("revanced_custom_font_file_invalid"));
                return true;
            }

            String fileName = getFileName(context, uri);
            SharedYouTubeSettings.CUSTOM_FONT_FILE.save(fileName == null ? "" : fileName);
            SharedYouTubeSettings.FONT_SOURCE.save(FontSource.CUSTOM);

            CustomFontFilePreference preference = shownPreference.get();
            if (preference != null) {
                preference.updateSummary();
            }

            // A new file for the same font source does not change a setting, so the restart is asked for here.
            AbstractPreferenceFragment.setRestartNeeded();
        } catch (Exception ex) {
            Logger.printException(() -> "handleActivityResult failure", ex);
        }
        return true;
    }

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
