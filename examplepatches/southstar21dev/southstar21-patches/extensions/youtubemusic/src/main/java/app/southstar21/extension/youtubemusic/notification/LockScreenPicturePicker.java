package app.southstar21.extension.youtubemusic.notification;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Toast;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Opens the system's photo picker for the picture the album art wallpaper shows when nothing
 * plays, and hands the pick to {@link LockScreenArt#savePicture}. Added to YouTube Music's
 * manifest by the patch: YouTube Music's own activity can't be given the picker's answer.
 * Needs no permission: the picker gives just the one picture.
 */
@SuppressWarnings("unused")
public final class LockScreenPicturePicker extends Activity {
    private static final int PICK = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) return;
        Intent intent;
        if (Build.VERSION.SDK_INT >= 33) {
            intent = new Intent(MediaStore.ACTION_PICK_IMAGES).setType("image/*");
        } else {
            intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
        }
        try {
            startActivityForResult(intent, PICK);
        } catch (Throwable t) {
            Toast.makeText(this, Tr.t("Your phone has no photo picker."), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Uri uri = data == null ? null : data.getData();
        if (requestCode == PICK && resultCode == RESULT_OK && uri != null) {
            LockScreenArt.savePicture(this, uri, this::finish);
        } else {
            finish();
        }
    }
}
