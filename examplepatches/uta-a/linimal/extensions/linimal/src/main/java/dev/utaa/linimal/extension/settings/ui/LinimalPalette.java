package dev.utaa.linimal.extension.settings.ui;

import android.content.Context;
import android.content.res.Configuration;

import dev.utaa.linimal.extension.config.LinimalConfig;
import dev.utaa.linimal.extension.config.LinimalConfigHealth;

/**
 * LINE の設定画面に合わせた配色。LINE のテーマ resource は難読化や差し替えの影響を受けるため、
 * 参照せずに端末のダークモードだけで切り替えます。
 */
public final class LinimalPalette {
    /** LINE のブランドカラー。操作可能なスイッチやプライマリボタンの塗りに使います。 */
    private static final int BRAND = 0xFF06C755;
    /** ライト背景で文字・アイコンが 4.5:1 以上のコントラストを保つ深めのブランドグリーン。 */
    private static final int BRAND_TEXT_LIGHT = 0xFF047D36;
    /** ブランドグリーンの塗り上で 8:1 以上のコントラストを保つ濃色インク。 */
    private static final int ON_BRAND_INK = 0xFF071A0E;

    public final int background;
    public final int cardBackground;
    public final int cardBorder;
    public final int primaryText;
    public final int secondaryText;
    public final int disabledText;
    public final int divider;
    public final int accent;
    public final int accentText;
    public final int accentSurface;
    public final int onAccent;
    public final int ripple;
    public final int primaryRipple;
    public final int switchTrackOff;
    public final int statusError;
    public final boolean dark;

    private LinimalPalette(boolean dark, boolean amoled) {
        this.dark = dark;
        if (dark) {
            background = amoled ? 0xFF000000 : 0xFF1B1B1B;
            cardBackground = amoled ? 0xFF121212 : 0xFF252525;
            cardBorder = amoled ? 0xFF262626 : 0xFF343434;
            primaryText = 0xFFE8E8E8;
            secondaryText = 0xFF9E9E9E;
            disabledText = 0xFF5A5A5A;
            divider = amoled ? 0xFF222222 : 0xFF2E2E2E;
            accentText = BRAND;
            accentSurface = 0x2406C755;
            ripple = 0x2EFFFFFF;
            switchTrackOff = 0xFF4A4A4A;
        } else {
            background = 0xFFFFFFFF;
            cardBackground = 0xFFF5F6F7;
            cardBorder = 0xFFE3E6E8;
            primaryText = 0xFF111111;
            secondaryText = 0xFF63686E;
            disabledText = 0xFFC0C0C0;
            divider = 0xFFEAECEF;
            accentText = BRAND_TEXT_LIGHT;
            accentSurface = 0x1606C755;
            ripple = 0x1A000000;
            switchTrackOff = 0xFFD5D5D5;
        }
        accent = BRAND;
        onAccent = ON_BRAND_INK;
        primaryRipple = 0x24000000;
        statusError = 0xFFE5484D;
    }

    public static LinimalPalette of(Context context) {
        return new LinimalPalette(isNightMode(context), isAmoledThemeEnabled());
    }

    /** LINE の画面と同じく、この process の起動時に AMOLED テーマが有効だったかどうかで決めます。 */
    private static boolean isAmoledThemeEnabled() {
        try {
            LinimalConfig config = LinimalConfig.get();
            return config.getRuntimeHealth() == LinimalConfigHealth.OK && config.isAmoledThemeEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isNightMode(Context context) {
        try {
            Configuration configuration = context.getResources().getConfiguration();
            return (configuration.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
        } catch (RuntimeException ignored) {
            return false;
        }
    }
}
