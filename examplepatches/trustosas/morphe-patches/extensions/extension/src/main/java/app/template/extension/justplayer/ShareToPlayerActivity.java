package app.template.extension.justplayer;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;

/**
 * Share-sheet entry "Open in Just Player". Receives ACTION_SEND with a video, then hands the same
 * Uri to Just Player's PlayerActivity as a normal VIEW intent, which it already supports.
 * Invisible (Theme.NoDisplay): it always finishes inside onCreate.
 */
@SuppressWarnings("unused")
public class ShareToPlayerActivity extends Activity {
    // A manifest component, so the name is not obfuscated.
    private static final String PLAYER_ACTIVITY = "com.brouken.player.PlayerActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            forwardToPlayer(getIntent());
        } catch (Throwable ignored) {
            // Nothing sensible to show from an invisible activity.
        } finally {
            finish();
        }
    }

    private void forwardToPlayer(Intent shared) {
        if (shared == null) return;

        Uri uri = streamUri(shared);
        if (uri == null) return;

        String type = shared.getType();
        if (TextUtils.isEmpty(type) || type.endsWith("/*")) {
            String resolved = getContentResolver().getType(uri);
            type = TextUtils.isEmpty(resolved) ? "video/*" : resolved;
        }

        Intent view = new Intent(Intent.ACTION_VIEW);
        view.setClassName(getPackageName(), PLAYER_ACTIVITY);
        view.setDataAndType(uri, type);
        // The sender granted access to this activity only; pass the grant on to the player.
        view.setClipData(ClipData.newRawUri(null, uri));
        view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(view);
    }

    @SuppressWarnings("deprecation")
    private static Uri streamUri(Intent intent) {
        Object stream = intent.getParcelableExtra(Intent.EXTRA_STREAM);
        if (stream instanceof Uri) return (Uri) stream;

        ClipData clip = intent.getClipData();
        if (clip != null && clip.getItemCount() > 0) return clip.getItemAt(0).getUri();
        return null;
    }
}
