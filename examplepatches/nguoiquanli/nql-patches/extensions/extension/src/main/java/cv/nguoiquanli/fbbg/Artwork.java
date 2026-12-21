// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.ExecutorService;

/** Only the selected GraphQL image belongs to this media ID. */
final class Artwork {
  private static final int MAX_BYTES = 2 * 1024 * 1024, EDGE = 720;
  private final Handler main = new Handler(Looper.getMainLooper());
  private final ExecutorService worker =
      new ThreadPoolExecutor(
          1,
          1,
          0L,
          TimeUnit.MILLISECONDS,
          new ArrayBlockingQueue<>(1),
          r -> {
            Thread t = new Thread(r, "FBBg-artwork");
            t.setDaemon(true);
            return t;
          },
          new ThreadPoolExecutor.DiscardOldestPolicy());
  private final Runnable changed;
  private long retryAfter;
  private String id, attemptedUrl;
  private Bitmap bitmap;
  private int bitmapRank = -1;
  private long bitmapArea = -1;

  Artwork(Runnable changed) {
    this.changed = changed;
  }

  private volatile long generation;

  void reset() {
    generation++;
    id = null;
    bitmap = null;
    attemptedUrl = null;
  }

  Bitmap get(String mediaId, String url, long area, int getter) {
    if (mediaId == null) return null;
    if (!mediaId.equals(id)) {
      generation++;
      id = mediaId;
      retryAfter = 0;
      bitmap = null;
      attemptedUrl = null;
      bitmapRank = -1;
      bitmapArea = -1;
    }
    if (url != null
        && (!url.equals(attemptedUrl) || android.os.SystemClock.elapsedRealtime() >= retryAfter)
        && trusted(url)) {
      long ticket = ++generation;
      attemptedUrl = url;
      retryAfter = Long.MAX_VALUE;
      final String expected = id;
      final long quality = area;
      final int path = getter;
      worker.execute(
          () -> {
            if (ticket != generation) return;
            Bitmap found = fetch(url);
            main.post(
                () -> {
                  if (ticket != generation || !expected.equals(id) || !url.equals(attemptedUrl))
                    return;
                  if (found == null) retryAfter = android.os.SystemClock.elapsedRealtime() + 15000;
                  if (found != null
                      && (bitmap == null
                          || Metadata.artRank(path) > bitmapRank
                          || (Metadata.artRank(path) == bitmapRank && quality > bitmapArea))) {
                    bitmap = found;
                    bitmapRank = Metadata.artRank(path);
                    bitmapArea = quality;
                    try {
                      changed.run();
                    } catch (RuntimeException ignored) {
                    }
                  }
                });
          });
    }
    return bitmap;
  }

  private static boolean trusted(String value) {
    try {
      URL url = new URL(value);
      String host = url.getHost().toLowerCase(Locale.ROOT);
      return "https".equals(url.getProtocol())
          && (host.equals("fbcdn.net")
              || host.endsWith(".fbcdn.net")
              || host.equals("facebook.com")
              || host.endsWith(".facebook.com"));
    } catch (Exception ignored) {
      return false;
    }
  }

  private static Bitmap fetch(String value) {
    HttpURLConnection c = null;
    try {
      c = (HttpURLConnection) new URL(value).openConnection();
      c.setConnectTimeout(4000);
      c.setReadTimeout(4000);
      c.setInstanceFollowRedirects(false);
      if (c.getResponseCode() != 200 || c.getContentLengthLong() > MAX_BYTES) return null;
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      try (InputStream in = c.getInputStream()) {
        byte[] b = new byte[16384];
        for (int n; (n = in.read(b)) != -1; ) {
          if (out.size() + n > MAX_BYTES) return null;
          out.write(b, 0, n);
        }
      }
      byte[] bytes = out.toByteArray();
      BitmapFactory.Options options = new BitmapFactory.Options();
      options.inJustDecodeBounds = true;
      BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
      if (options.outWidth <= 0 || options.outHeight <= 0) return null;
      options.inJustDecodeBounds = false;
      options.inSampleSize = 1;
      while (options.outWidth / options.inSampleSize > EDGE * 2
          || options.outHeight / options.inSampleSize > EDGE * 2) options.inSampleSize *= 2;
      Bitmap decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
      if (decoded == null) return null;
      if (decoded.getWidth() <= EDGE && decoded.getHeight() <= EDGE) return decoded;
      float scale = Math.min((float) EDGE / decoded.getWidth(), (float) EDGE / decoded.getHeight());
      Bitmap small =
          Bitmap.createScaledBitmap(
              decoded,
              Math.max(1, (int) (decoded.getWidth() * scale)),
              Math.max(1, (int) (decoded.getHeight() * scale)),
              true);
      if (small != decoded) decoded.recycle();
      return small;
    } catch (Exception | OutOfMemoryError ignored) {
      return null;
    } finally {
      if (c != null) c.disconnect();
    }
  }
}
