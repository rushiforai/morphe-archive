/*
 * Copyright (C) 2026 Melo
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package app.morphe.extension.instagram.patches.instants;

import android.app.Activity;
import android.app.Fragment;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;

// Headless fragment for launching the system picker and receiving its result.
@SuppressWarnings("deprecation")
public final class InstantsGalleryPicker extends Fragment {
    private static final int REQUEST_PICK = 0x4D31;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        // Restored while a pick is pending: stay attached for its result.
        if (state != null) return;
        Activity activity = getActivity();
        try {
            startActivityForResult(pickerIntent(), REQUEST_PICK);

            if (activity != null) {
                activity.overridePendingTransition(
                        InstantsGalleryHelper.animId("melo_slide_up"), 0);
            }
        } catch (Throwable t) {
            InstantsGalleryHelper.logPublic("unable to start picker: " + t);
            detach();
        }
    }

    private static Intent pickerIntent() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return new Intent(MediaStore.ACTION_PICK_IMAGES);
        }
        Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
        pick.setType("*/*");
        pick.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
        pick.addCategory(Intent.CATEGORY_OPENABLE);
        return pick;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_PICK) return;

        Activity activity = getActivity();
        Uri uri = resultCode == Activity.RESULT_OK && data != null ? data.getData() : null;
        if (activity != null) {

            activity.overridePendingTransition(0, InstantsGalleryHelper.animId("melo_slide_down"));
        }
        detach();
        if (uri == null || activity == null) {
            InstantsGalleryHelper.logPublic("picker cancelled");
            return;
        }
        InstantsGalleryHelper.handlePickedUri(activity.getApplicationContext(), uri);
    }

    private void detach() {
        try {
            getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
        } catch (Throwable ignored) {
        }
    }
}
