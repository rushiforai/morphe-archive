package semicoloncolonel.mobilestream.extension.tubi;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/**
 * An invisible screen that opens the system file picker and hands the
 * chosen file to {@link LocalSubtitles}. The picker needs no storage
 * permission: it grants access to the one file the user chooses.
 */
@SuppressWarnings("unused")
public final class LocalSubtitlePickerActivity extends Activity {
    private static final int PICK = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) return;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        // File managers report .srt and .vtt files under many types.
        intent.setType("*/*");
        try {
            startActivityForResult(intent, PICK);
        } catch (Throwable t) {
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK && resultCode == RESULT_OK && data != null && data.getData() != null) {
            LocalSubtitles.onPicked(this, data.getData());
        }
        finish();
    }
}
