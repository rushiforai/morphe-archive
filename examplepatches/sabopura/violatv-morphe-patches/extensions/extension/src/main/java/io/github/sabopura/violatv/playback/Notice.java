package io.github.sabopura.violatv.playback;

import android.content.Context;
import android.widget.Toast;

import java.util.Locale;

/** A short note for the viewer, in Japanese or English as the phone is set. */
final class Notice {
    private Notice() {
    }

    static boolean japanese() {
        return "ja".equals(Locale.getDefault().getLanguage());
    }

    static String text(String english, String japanese) {
        return japanese() ? japanese : english;
    }

    static void show(Context context, String english, String japanese) {
        Toast.makeText(context.getApplicationContext(), text(english, japanese), Toast.LENGTH_SHORT).show();
    }
}
