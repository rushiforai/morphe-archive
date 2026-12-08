package app.lostprc.extension;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public final class GoogleTranslate {
    private GoogleTranslate() {}

    public static void open(Context context, String text) {
        if (text == null || text.isEmpty()) {
            Toast.makeText(context, "No text to translate.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_PROCESS_TEXT)
                .setPackage("com.google.android.apps.translate")
                .setType("text/plain")
                .putExtra(Intent.EXTRA_PROCESS_TEXT, text)
                .putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true);
        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            Toast.makeText(context, "Google Translate is unavailable. Check that it is installed and enabled.",
                    Toast.LENGTH_LONG).show();
        }
    }
}
