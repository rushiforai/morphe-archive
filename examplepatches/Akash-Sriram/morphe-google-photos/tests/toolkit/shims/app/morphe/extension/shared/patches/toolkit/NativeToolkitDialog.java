package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import android.graphics.Bitmap;

public final class NativeToolkitDialog {
    public static volatile Bitmap mockThumb = null;

    static Bitmap fetchThumbSync(Context context, String urlStr, int accountId) {
        return mockThumb;
    }
}
