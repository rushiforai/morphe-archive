/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.ui;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import java.util.function.Consumer;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Opens Android's file picker and hands back the chosen file. A headless fragment receives the
 * result, so Locket's own activity-result handling is never involved.
 */
@SuppressWarnings("deprecation")
public final class LocketFilePicker extends Fragment {

    private static final String TAG = "LocketFilePicker";
    private static final int REQUEST = 0x4C50;

    private Consumer<Uri> callback;
    private String mimeType;

    /** Required by the framework when it restores fragments. */
    public LocketFilePicker() {}

    public static void open(Activity activity, String mimeType, Consumer<Uri> callback) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        try {
            LocketFilePicker picker = new LocketFilePicker();
            picker.callback = callback;
            picker.mimeType = mimeType;
            activity.getFragmentManager().beginTransaction().add(picker, TAG).commitAllowingStateLoss();
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Could not open the file picker", error);
        }
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        if (callback == null) {
            // Restored after the process ended: nobody is waiting for the result any more.
            detach();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(mimeType);
        try {
            startActivityForResult(intent, REQUEST);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "No file picker available", error);
            LocketUiKit.toast(getActivity(), LocketStrings.t("locket.no_file_picker"));
            detach();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST) {
            return;
        }
        Consumer<Uri> target = callback;
        callback = null;
        detach();
        if (target != null && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            target.accept(data.getData());
        }
    }

    private void detach() {
        getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
    }

    public static String displayName(Context context, Uri uri) {
        try (Cursor cursor = context.getContentResolver()
                .query(uri, new String[] {OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        } catch (Throwable ignored) {
            // Some providers expose no name; the last path segment is a usable substitute.
        }
        return uri.getLastPathSegment();
    }
}
