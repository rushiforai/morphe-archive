package samsungcompat;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Transparent activity that opens the system file picker for a font and imports it. Declared by "Note fonts". */
public final class FontPickerActivity extends Activity {
    private static final int PICK = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) {
            try {
                startActivityForResult(NoteFonts.createPickerIntent(), PICK);
            } catch (Exception e) {
                finish();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == PICK && resultCode == RESULT_OK && data != null && data.getData() != null) {
            NoteFonts.onFontPicked(this, data.getData());
        }
        finish();
    }
}
