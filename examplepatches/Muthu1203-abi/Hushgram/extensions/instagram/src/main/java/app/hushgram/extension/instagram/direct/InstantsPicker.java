/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * The picker follows Melo's Upload instants from gallery by vippium. See NOTICE.
 * https://github.com/kuntal-devrat/Melo
 */
package app.hushgram.extension.instagram.direct;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;

import app.hushgram.extension.instagram.settings.FamilyNames;
import app.hushgram.extension.shared.Logger;
import app.hushgram.extension.shared.diagnostics.HookStatus;

/**
 * Opens the phone's own photo picker from the Instants camera and hands the photo picked to
 * {@link InstantsGallery}. The picker needs no permission: it lets the app read the one photo you
 * chose. A platform fragment gets the result of the activity it starts in any activity, Instagram's
 * included.
 */
@SuppressWarnings("deprecation") // The platform's fragment, since Instagram's own has another name.
public final class InstantsPicker extends Fragment {
    static final String TAG = "hushgram_instants_picker";
    static final int REQUEST = 0x4849;
    /** Saved with the fragment: the picker was opened and hasn't answered yet. */
    private static final String ASKED = "asked";

    /** Opens the picker over [activity]. */
    static void open(Activity activity) {
        FragmentManager manager = activity.getFragmentManager();
        Fragment old = manager.findFragmentByTag(TAG);
        if (old != null) manager.beginTransaction().remove(old).commitNowAllowingStateLoss();
        manager.beginTransaction().add(new InstantsPicker(), TAG).commitNowAllowingStateLoss();
    }

    /** The phone's photo picker, or any app that offers photos before Android 13. */
    static Intent intent() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return new Intent(MediaStore.ACTION_PICK_IMAGES).setType("image/*");
        }
        return new Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        // Brought back with its activity while the picker was up: that picker answers this fragment.
        if (state != null && state.getBoolean(ASKED)) return;
        try {
            startActivityForResult(intent(), REQUEST);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.GALLERY_INSTANTS, "photo picker", failure);
            InstantsGallery.notOpened();
            leave();
        }
    }

    @Override
    public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean(ASKED, true);
    }

    @Override
    public void onActivityResult(int request, int result, Intent data) {
        if (request != REQUEST) return;
        Activity activity = getActivity();
        Uri photo = result == Activity.RESULT_OK && data != null ? data.getData() : null;
        leave();
        if (activity != null && photo != null) InstantsGallery.picked(activity.getApplicationContext(), photo);
    }

    private void leave() {
        try {
            FragmentManager manager = getFragmentManager();
            if (manager != null) manager.beginTransaction().remove(this).commitAllowingStateLoss();
        } catch (Throwable failure) {
            Logger.printException(() -> "Gallery photos in Instants: could not remove the picker", failure);
        }
    }
}
