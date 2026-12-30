package app.voidhack.extension.applemusic.appearance;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;

public final class MaterialYouAccent {
    private static int accentId = -1;

    private MaterialYouAccent() {}

    private static int resourceId(Context context) {
        if (accentId == -1) {
            accentId = context.getResources().getIdentifier(
                    "voidhack_custom_accent", "color", context.getPackageName());
            if (accentId == 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                accentId = context.getResources().getIdentifier(
                        "voidhack_material_you_accent", "color", context.getPackageName());
            }
        }
        return accentId;
    }

    public static int forSurface(Context context, boolean dark, int original) {
        // A color picked in the app's own Settings always wins over whatever was baked
        // into the APK when it was patched.
        int custom = AccentPreferences.customArgb(context);
        if (custom != -1) return (custom & 0x00ffffff) | (original & 0xff000000);

        int id = resourceId(context);
        if (id == 0) return original;
        int night = dark ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO;
        if ((context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) != night) {
            Configuration override = new Configuration();
            override.uiMode = night;
            context = context.createConfigurationContext(override);
        }
        return (context.getColor(id) & 0x00ffffff) | (original & 0xff000000);
    }

    /** Màu nhấn cho giao diện do bản vá tự vẽ: màu chọn trong Cài đặt, nếu có, thay màu gốc. */
    public static int custom(Context context, int original) {
        // Không so với -1: màu trắng cũng có giá trị -1.
        return AccentPreferences.hasCustomColor(context) ? AccentPreferences.customArgb(context) : original;
    }

    public static int foregroundOnAccent(Context context, int background) {
        if (resourceId(context) == 0 && !AccentPreferences.hasCustomColor(context)) return Color.WHITE;
        // Black and white have equal contrast at a relative luminance of about 0.179.
        return Color.luminance(background) > 0.179f ? Color.BLACK : Color.WHITE;
    }
}
