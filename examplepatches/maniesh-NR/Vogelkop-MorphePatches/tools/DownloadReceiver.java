package app.template.extension.downloads;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

/** Receives only the two non-sensitive, locally served fixture URLs. */
public final class DownloadReceiver extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Intent sent = getIntent();
        if (Intent.ACTION_SEND.equals(sent.getAction()) && "text/plain".equals(sent.getType())) {
            for (int i = 1; i <= 2; i++) {
                String file = "probe" + i + ".zip";
                if (("http://files.example.org/" + file).equals(sent.getStringExtra(Intent.EXTRA_TEXT))
                        && file.equals(sent.getStringExtra(Intent.EXTRA_TITLE))) {
                    Log.i("VogelkopReceive", "PASS " + file);
                }
            }
        }
        finish();
    }
}
