package app.template.extension.zalo.modernui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.template.extension.zalo.navigation.LiquidGlassNav;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;

/**
 * The material of the floating chat header's blocks and menu: frosted glass with a slight bend at the rim. It is
 * the same whatever the user picked for the navigation bar's liquid glass, or with that bar turned off.
 */
final class HeaderSurface {
    private HeaderSurface() { }

    private static final int BLUR_DP = 12;
    private static final int REFRACT_DP = 6;
    /** Percent. The menu carries more text over the messages, so less of them shows through. */
    private static final int BLOCK_TINT = 80;
    private static final int MENU_TINT = 88;

    /**
     * The blocks lie inside {@code frame}, so they show only the {@code list} on top of the chat background that the
     * frame paints. The menu lies above everything and shows the whole frame, banners included.
     */
    static LiquidGlassView create(Context context, ModernChat.Look look, ViewGroup frame, View list, boolean menu) {
        LiquidGlassView glass = new LiquidGlassView(context);
        glass.setBackdropSource(menu ? frame : list);
        glass.setBackdropBaseColor(look.headerSurface);
        if (!menu) glass.setBackdropUnderlay(canvas -> drawChatBackground(canvas, frame, list));
        glass.setDynamicBackground(true);
        LiquidGlassNav.GlassConfig config = LiquidGlassNav.GlassConfig.defaults();
        config.blurDp = BLUR_DP;
        config.refractDp = REFRACT_DP;
        config.tintLight = config.tintDark = menu ? MENU_TINT : BLOCK_TINT;
        config.dispersion = 0;
        config.press = false;
        LiquidGlassNav.applyLook(glass, context, config, look.dark);
        LiquidGlassNav.applyThemeEdge(glass, look.dark);
        return glass;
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
