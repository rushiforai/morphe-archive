// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudWaveformColor.java
// Java / Android API 26+ / Custom played audio waveform bar accent color recoloring
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.ui;

import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

import java.lang.reflect.Field;

import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudWaveformColor {

    public static final int[] PRESET_COLORS = {
            0xFFFF5500, // SoundCloud Orange
            0xFFFF2E54, // Neon Crimson
            0xFF00D2FF, // Cyber Cyan
            0xFFA855F7, // Vapor Violet
            0xFF10B981, // Emerald Mint
            0xFFF59E0B, // Amber Gold
            0xFFF472B6, // Sakura Pink
            0xFFFFFFFF, // Pure White
    };

    public static final String[] PRESET_NAMES_EN = {
            "SoundCloud Orange", "Neon Crimson", "Cyber Cyan", "Vapor Violet",
            "Emerald Mint", "Amber Gold", "Sakura Pink", "Pure White"
    };

    public static final String[] PRESET_NAMES_VI = {
            "Cam SoundCloud", "Đỏ Neon", "Xanh Cyber", "Tím Vapor",
            "Xanh Ngọc Mint", "Vàng Hổ Phách", "Hồng Sakura", "Trắng Tinh Khôi"
    };

    private SoundCloudWaveformColor() {
    }

    /** Injection point at WaveformView.onSizeChanged. */
    public static void recolour(View waveform) {
        if (waveform == null || !SoundCloudSettings.isActive("custom_waveform_color")) return;
        int accent = SoundCloudSettings.getWaveformAccentColor();
        int reflection = (accent == 0xFFFF5500) ? 0xFFFFBF99 : blend(accent, 0xFFFFFFFF, 0.55f);
        try {
            // SoundCloud 2026.12 shrunk field names x/y for played above/below waveform paints,
            // with fallback scan by Paint color #FF5500 / #FFBF99 across releases.
            boolean updated = tryPaintField(waveform, "x", accent) & tryPaintField(waveform, "y", reflection);
            if (!updated) {
                for (Field f : waveform.getClass().getDeclaredFields()) {
                    if (f.getType() != Paint.class) continue;
                    f.setAccessible(true);
                    Paint p = (Paint) f.get(waveform);
                    if (p == null) continue;
                    int c = p.getColor();
                    if ((c & 0x00FFFFFF) == 0x00FF5500) p.setColor(accent);
                    else if ((c & 0x00FFFFFF) == 0x00FFBF99) p.setColor(reflection);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean tryPaintField(View waveform, String name, int color) {
        try {
            Field f = waveform.getClass().getDeclaredField(name);
            if (f.getType() != Paint.class) return false;
            f.setAccessible(true);
            Paint p = (Paint) f.get(waveform);
            if (p == null) return false;
            p.setColor(color);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static int blend(int c1, int c2, float ratio) {
        float inv = 1f - ratio;
        int a = Math.round(Color.alpha(c1) * inv + Color.alpha(c2) * ratio);
        int r = Math.round(Color.red(c1) * inv + Color.red(c2) * ratio);
        int g = Math.round(Color.green(c1) * inv + Color.green(c2) * ratio);
        int b = Math.round(Color.blue(c1) * inv + Color.blue(c2) * ratio);
        return Color.argb(a, r, g, b);
    }
}
