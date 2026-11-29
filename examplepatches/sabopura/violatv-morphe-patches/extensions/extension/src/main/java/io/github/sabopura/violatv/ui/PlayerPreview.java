package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Settings;

/**
 * The player's preview: the top right of the player with Twitch's own Clip, Cast, Share and settings icons,
 * without the ones "Hide player buttons" hides now (G6).
 */
final class PlayerPreview extends PreviewFrame {
    /** From the right: settings, Share, Cast, Clip, with the check that hides each (-1: never hidden). */
    static final String[] ICONS = {"settings", "ic_share", "chromecast", "clip"};
    static final int[] CHECKS = {-1, Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE, Features.CHECK_PLAYBACK_HIDE_BUTTONS_CAST,
            Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP};
    private final Paint video = new Paint();

    PlayerPreview(Context context, Palette palette, TwitchStyle style, boolean japanese) {
        super(context, palette, style, japanese);
    }

    @Override
    int heightDp() {
        return 84;
    }

    /** Whether the button with [check] is hidden now. */
    static boolean hidden(int check) {
        return check >= 0 && Settings.working(Features.PLAYBACK_HIDE_BUTTONS) && Settings.checked(check);
    }

    @Override
    void draw(Canvas canvas, RectF box) {
        if (video.getShader() == null) video.setShader(new LinearGradient(box.left, box.top, box.right, box.bottom, 0xFF1F6F8B, 0xFF2B1650, Shader.TileMode.CLAMP));
        canvas.drawRect(box, video);
        float right = box.right - dp(12);
        for (int i = 0; i < ICONS.length; i++) {
            Drawable icon = hidden(CHECKS[i]) ? null : style.icon(ICONS[i], Features.ICON_PLAY, 0xFFFFFFFF);
            if (icon != null) icon.setBounds(Math.round(right - dp(24)), Math.round(box.top + dp(40)), Math.round(right), Math.round(box.top + dp(64)));
            if (icon != null) icon.draw(canvas);
            right -= icon != null ? dp(40) : 0;
        }
    }
}
