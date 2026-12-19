package io.github.slyakotdev.extension.tunein;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Runtime helper for the TuneIn "Station home shortcuts" patch.
 *
 * Called from the Now Playing overflow menu handler (injected smali). Downloads the
 * station artwork off the main thread, then pins a home-screen shortcut that deep-links
 * into TuneIn's tune handling (tunein://tune/<guideId> on HomeActivity), so tapping it
 * opens the app already playing that station.
 */
@SuppressWarnings("unused")
public class StationShortcutHelper {

    public static void pinShortcut(Activity activity, String guideId, String title, String artworkUrl) {
        if (activity == null || guideId == null || guideId.isEmpty()) {
            return;
        }
        final String label = (title == null || title.trim().isEmpty()) ? guideId : title;
        new Thread(() -> {
            Icon icon = null;
            if (artworkUrl != null && !artworkUrl.isEmpty()) {
                Bitmap bitmap = fetchArtwork(artworkUrl);
                if (bitmap != null) {
                    icon = Icon.createWithAdaptiveBitmap(bitmap);
                }
            }
            final Icon shortcutIcon = icon != null
                    ? icon
                    : Icon.createWithResource(activity, activity.getApplicationInfo().icon);
            final String stationId = guideId;
            activity.runOnUiThread(() -> {
                try {
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                        return;
                    }
                    ShortcutManager manager = activity.getSystemService(ShortcutManager.class);
                    if (manager == null || !manager.isRequestPinShortcutSupported()) {
                        return;
                    }
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("tunein://tune/" + stationId));
                    intent.setClassName(activity.getPackageName(), "tunein.ui.activities.HomeActivity");
                    ShortcutInfo info = new ShortcutInfo.Builder(activity, "tunein_station_" + stationId)
                            .setShortLabel(label)
                            .setLongLabel(label)
                            .setIcon(shortcutIcon)
                            .setIntent(intent)
                            .build();
                    manager.requestPinShortcut(info, null);
                } catch (Exception ignored) {
                    // Best effort: shortcut pinning is a launcher capability, never fatal.
                }
            });
        }).start();
    }

    private static Bitmap fetchArtwork(String artworkUrl) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(artworkUrl).openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            InputStream input = connection.getInputStream();
            Bitmap bitmap = BitmapFactory.decodeStream(input);
            input.close();
            if (bitmap == null) {
                return null;
            }
            int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
            Bitmap cropped = Bitmap.createBitmap(
                    bitmap,
                    (bitmap.getWidth() - size) / 2,
                    (bitmap.getHeight() - size) / 2,
                    size,
                    size);
            return Bitmap.createScaledBitmap(cropped, 192, 192, true);
        } catch (Exception ignored) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
