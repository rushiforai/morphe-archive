package io.github.slyakotdev.extension.tunein;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.view.Menu;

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


    private static final int ADD_SHORTCUT_ITEM_ID = 0x5348;

    /**
     * Adds the "Add to Home screen" entry to TuneIn's Now Playing overflow popup (43.0.1).
     * The item handles its own click, so the app's click listener needs no hook.
     */
    public static void addMenuItem(Menu menu, Activity activity, String guideId, String title, String artworkUrl) {
        if (menu == null || activity == null || guideId == null || guideId.isEmpty()) {
            return;
        }
        menu.add(Menu.NONE, ADD_SHORTCUT_ITEM_ID, Menu.NONE, "Add to Home screen")
                .setOnMenuItemClickListener(item -> {
                    pinShortcut(activity, guideId, title, artworkUrl);
                    return true;
                });
    }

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

    // Android adaptive icons use a 108dp canvas where only the inner 72dp (66.7%) is
    // visible and the inner 66dp (61.1%) is the circular safe zone. Compositing the
    // station artwork into the center ~64% on a border-matched background prevents wide
    // station logos from being cropped by circular/squircle launcher masks.
    private static final int ADAPTIVE_CANVAS_PX = 216;
    private static final int ADAPTIVE_CONTENT_PX = 138;

    private static Bitmap fetchArtwork(String artworkUrl) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(artworkUrl).openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            Bitmap bitmap;
            try (InputStream input = connection.getInputStream()) {
                bitmap = BitmapFactory.decodeStream(input);
            }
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
            if (cropped != bitmap) {
                bitmap.recycle();
            }
            Bitmap adaptive = buildAdaptiveBitmap(cropped);
            cropped.recycle();
            return adaptive;
        } catch (Exception ignored) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static Bitmap buildAdaptiveBitmap(Bitmap squareArtwork) {
        int bgColor = sampleBorderColor(squareArtwork);
        Bitmap canvasBitmap = Bitmap.createBitmap(
                ADAPTIVE_CANVAS_PX, ADAPTIVE_CANVAS_PX, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(canvasBitmap);
        canvas.drawColor(bgColor);
        int inset = (ADAPTIVE_CANVAS_PX - ADAPTIVE_CONTENT_PX) / 2;
        Rect dst = new Rect(inset, inset, inset + ADAPTIVE_CONTENT_PX, inset + ADAPTIVE_CONTENT_PX);
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        canvas.drawBitmap(squareArtwork, null, dst, paint);
        return canvasBitmap;
    }

    private static int sampleBorderColor(Bitmap bitmap) {
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        if (w <= 0 || h <= 0) {
            return Color.BLACK;
        }
        long rSum = 0;
        long gSum = 0;
        long bSum = 0;
        int count = 0;
        int step = Math.max(1, Math.min(w, h) / 24);
        for (int x = 0; x < w; x += step) {
            int top = bitmap.getPixel(x, 0);
            if (Color.alpha(top) >= 200) {
                rSum += Color.red(top);
                gSum += Color.green(top);
                bSum += Color.blue(top);
                count++;
            }
            int bottom = bitmap.getPixel(x, h - 1);
            if (Color.alpha(bottom) >= 200) {
                rSum += Color.red(bottom);
                gSum += Color.green(bottom);
                bSum += Color.blue(bottom);
                count++;
            }
        }
        for (int y = step; y < h - 1; y += step) {
            int left = bitmap.getPixel(0, y);
            if (Color.alpha(left) >= 200) {
                rSum += Color.red(left);
                gSum += Color.green(left);
                bSum += Color.blue(left);
                count++;
            }
            int right = bitmap.getPixel(w - 1, y);
            if (Color.alpha(right) >= 200) {
                rSum += Color.red(right);
                gSum += Color.green(right);
                bSum += Color.blue(right);
                count++;
            }
        }
        if (count == 0) {
            return Color.BLACK;
        }
        return Color.rgb((int) (rSum / count), (int) (gSum / count), (int) (bSum / count));
    }
}
