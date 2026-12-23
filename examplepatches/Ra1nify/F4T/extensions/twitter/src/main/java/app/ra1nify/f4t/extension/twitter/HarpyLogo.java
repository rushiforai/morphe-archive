package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.InputStream;

/** Cached loader for the staged Harpy feather logo asset (assets/harpy_icon.png). */
final class HarpyLogo {

    private static Bitmap cached;
    private static boolean tried;
    private static Bitmap avatarCached;
    private static boolean avatarTried;

    private HarpyLogo() {
    }

    static synchronized Bitmap bitmap(Context context) {
        if (cached != null) return cached;
        if (tried) return null;
        tried = true;
        InputStream stream = null;
        try {
            stream = context.getAssets().open("harpy_icon.png");
            cached = BitmapFactory.decodeStream(stream);
        } catch (Throwable ignored) {
            cached = null;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return cached;
    }

    /** Staged preview-card avatar (assets/hsi_avatar.png); tinting is left to the caller. */
    static synchronized Bitmap avatarBitmap(Context context) {
        if (avatarCached != null) return avatarCached;
        if (avatarTried) return null;
        avatarTried = true;
        InputStream stream = null;
        try {
            stream = context.getAssets().open("hsi_avatar.png");
            avatarCached = BitmapFactory.decodeStream(stream);
        } catch (Throwable ignored) {
            avatarCached = null;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return avatarCached;
    }
}
