package app.morphe.extension.swiftkey.emoji;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.graphics.fonts.FontFamily;
import android.os.Build;
import android.util.Log;

import java.io.IOException;

public final class IosEmojiFont {
    private static final String FONT = "fonts/AppleColorEmoji.ttf";
    private static volatile Typeface typeface;
    private static boolean attempted;

    private IosEmojiFont() {}

    public static synchronized void load(Context context) {
        if (attempted) return;
        attempted = true;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                Font font = new Font.Builder(context.getAssets(), FONT).build();
                FontFamily family = new FontFamily.Builder(font).build();
                typeface = new Typeface.CustomFallbackBuilder(family).setSystemFallback("sans-serif").build();
            } else {
                typeface = Typeface.createFromAsset(context.getAssets(), FONT);
            }
        } catch (IOException | RuntimeException error) {
            Log.w("SwiftKeyIosEmoji", "Could not load the emoji font", error);
        }
    }

    public static Typeface resolve(Typeface stock) {
        Typeface custom = typeface;
        return custom != null ? custom : stock;
    }
}
