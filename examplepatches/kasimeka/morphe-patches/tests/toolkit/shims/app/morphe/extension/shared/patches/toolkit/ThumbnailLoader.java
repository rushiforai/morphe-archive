package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import android.graphics.Bitmap;

public final class ThumbnailLoader {
    public static volatile Bitmap mockThumb = null;

    static Bitmap fetch(Context context, String url, StorageScanner.AccountInfo account) {
        return mockThumb;
    }
}
