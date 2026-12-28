package app.tubestream.extension.stremio;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

/** Opens an addon's web-page entry. Only http and https are passed on. */
final class ExternalLinks {
    private ExternalLinks() {}

    static void open(Context context, String url) {
        try {
            Uri uri = Uri.parse(url);
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(java.util.Locale.US);
            if (!"http".equals(scheme) && !"https".equals(scheme)) return;
            context.startActivity(new Intent(Intent.ACTION_VIEW, uri)
                .addCategory(Intent.CATEGORY_BROWSABLE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable t) {
            Toast.makeText(context, "No app can open this link.", Toast.LENGTH_SHORT).show();
        }
    }
}
