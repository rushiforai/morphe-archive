package app.tubestream.extension.stremio;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/**
 * Invisible, single-purpose trampoline activity for the YouTube long-press app shortcut.
 * Accepts and forwards NO external extras, URLs, or parameters — it always opens
 * TubeStream Home directly and finishes immediately so YouTube playback is unaffected.
 */
public final class TubeStreamShortcutActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            boolean hostDark = StremioExtension.isDarkMode(this);
            Intent launch = new Intent(this, StremioActivity.class);
            launch.putExtra("host_dark_mode", hostDark);
            launch.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );
            startActivity(launch);
        } catch (Throwable ignored) {
            // Never crash if the launcher invokes the shortcut in an unusual state.
        } finally {
            finish();
            try {
                overridePendingTransition(0, 0);
            } catch (Throwable ignored) {}
        }
    }
}
