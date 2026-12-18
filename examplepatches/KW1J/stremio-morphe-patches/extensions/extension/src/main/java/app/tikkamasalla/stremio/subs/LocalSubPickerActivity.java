package app.tikkamasalla.stremio.subs;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

/** Invisible trampoline: opens the system file picker and hands the picked file to LocalSubs. */
public final class LocalSubPickerActivity extends Activity {
    private static final int REQ = 0x5B;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) return; // picker already open (recreated)
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        try {
            startActivityForResult(i, REQ);
        } catch (ActivityNotFoundException e) {
            Intent g = new Intent(Intent.ACTION_GET_CONTENT);
            g.addCategory(Intent.CATEGORY_OPENABLE);
            g.setType("*/*");
            try {
                startActivityForResult(Intent.createChooser(g, null), REQ);
            } catch (Throwable t) {
                Toast.makeText(this, SubI18n.t(SubI18n.NO_FILE_PICKER), Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Uri uri = data == null ? null : data.getData();
        if (requestCode == REQ && resultCode == RESULT_OK && uri != null) {
            LocalSubs.onPicked(this, uri);
        }
        finish();
        overridePendingTransition(0, 0);
    }
}
