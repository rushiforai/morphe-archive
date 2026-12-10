package oto.sources;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

public final class CanvasPicker extends Activity {
    private static final int PICK_VIDEO = 1;
    static final String TRACK = "oto.sources.track";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) return;
        try {
            Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("video/mp4")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(picker, PICK_VIDEO);
        } catch (ActivityNotFoundException error) {
            finish();
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == PICK_VIDEO && result == RESULT_OK && data != null && data.getData() != null) {
            String track = getIntent().getStringExtra(TRACK);
            if (track != null) {
                try {
                    getContentResolver().takePersistableUriPermission(data.getData(), Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    TrackSources.saveVideo(this, track, data.getData());
                } catch (SecurityException error) {
                    Toast.makeText(this, "Impossibile conservare l’accesso alla clip", Toast.LENGTH_SHORT).show();
                }
            }
        }
        finish();
    }
}
