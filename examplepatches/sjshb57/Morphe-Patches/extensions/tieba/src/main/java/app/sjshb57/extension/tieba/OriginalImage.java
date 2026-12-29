package app.sjshb57.extension.tieba;

import android.graphics.BitmapFactory;

public final class OriginalImage {
    private OriginalImage() {}

    public static boolean shouldDownload(String url, boolean blocked, int[] size) {
        return !blocked && url != null && (url.startsWith("https://") || url.startsWith("http://"))
                && (size == null || size.length != 2 || size[0] <= 0);
    }

    public static boolean isImage(byte[] data) {
        if (data == null || data.length == 0) return false;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try {
            BitmapFactory.decodeByteArray(data, 0, data.length, options);
            return options.outWidth > 0 && options.outHeight > 0;
        } catch (RuntimeException ignored) {
            return false;
        }
    }
}
