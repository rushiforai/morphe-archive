package app.template.extension.zalo.modernui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.template.extension.zalo.navigation.LiquidGlassNav;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;

/**
 * The material of the floating chat header's blocks and menu and of the floating composer: frosted glass with a
 * slight bend at the rim. It is the same whatever the user picked for the navigation bar's liquid glass, or with
 * that bar turned off.
 *
 * <p>Over a chat theme or wallpaper the glass has the theme's own surface colour. Over the plain chat background,
 * which has that same colour, it would hardly show: there it gets a tint a step away from it and a clearer edge.
 */
final class HeaderSurface {
    private HeaderSurface() { }

    private static final int BLUR_DP = 12;
    private static final int REFRACT_DP = 6;
    /** Percent. The menu carries more text over the messages, so less of them shows through. */
    private static final int BLOCK_TINT = 80;
    private static final int MENU_TINT = 88;
    /** Over the plain background: a little darker than the page in the light theme, lighter in the dark ones. */
    private static final int PLAIN_LIGHT = 0xE6EAF0;
    private static final int PLAIN_DARK = 0x42454D;
    private static final int PLAIN_EDGE_LIGHT = 0x2B000000;
    /** Dark glass over a dark part of a wallpaper needs it as much as over the plain background. */
    private static final int EDGE_DARK = 0x47FFFFFF;
    /** Below API 31 nothing is blurred, so next to nothing may show through. */
    private static final int FLAT_ALPHA = 0xF2;

    /**
     * The blocks lie inside {@code frame}, so they show only the {@code list} on top of the chat background that the
     * frame paints. The menu lies above everything and shows the whole frame, banners included.
     */
    static LiquidGlassView create(Context context, ModernChat.Look look, ViewGroup frame, View list, boolean themed,
            boolean menu) {
        LiquidGlassView glass = new LiquidGlassView(context);
        glass.setBackdropSource(menu ? frame : list);
        glass.setBackdropBaseColor(look.headerSurface);
        if (!menu) glass.setBackdropUnderlay(canvas -> drawChatBackground(canvas, frame, list));
        glass.setDynamicBackground(true);
        style(glass, context, look, themed, menu);
        return glass;
    }

    /** Also for glass that is in use, when the chat's background changes; {@code themed}: it is not the plain one. */
    static void style(LiquidGlassView glass, Context context, ModernChat.Look look, boolean themed, boolean menu) {
        LiquidGlassNav.GlassConfig config = LiquidGlassNav.GlassConfig.defaults();
        config.blurDp = BLUR_DP;
        config.refractDp = REFRACT_DP;
        config.tintLight = config.tintDark = menu ? MENU_TINT : BLOCK_TINT;
        config.dispersion = 0;
        config.press = false;
        LiquidGlassNav.applyLook(glass, context, config, look.dark);
        glass.setLensHairline(false);
        LiquidGlassNav.applyThemeEdge(glass, look.dark);
        if (look.dark) {
            glass.setHairlineColor(EDGE_DARK);
            glass.setLensHairline(true);
        }
        if (themed) return;
        int colour = look.dark ? PLAIN_DARK : PLAIN_LIGHT;
        int alpha = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            ? Math.round((menu ? MENU_TINT : BLOCK_TINT) * 255 / 100f) : FLAT_ALPHA;
        glass.setTints(alpha << 24 | colour, FLAT_ALPHA << 24 | colour, look.dark ? EDGE_DARK : PLAIN_EDGE_LIGHT);
        glass.setLensHairline(true);
    }

    private static void drawChatBackground(Canvas canvas, ViewGroup frame, View list) {
        Drawable background = ModernChat.chatBackground(frame);
        if (background == null) return;
        int save = canvas.save();
        canvas.translate(-list.getX(), -list.getY());
        background.draw(canvas);
        canvas.restoreToCount(save);
    }
}
