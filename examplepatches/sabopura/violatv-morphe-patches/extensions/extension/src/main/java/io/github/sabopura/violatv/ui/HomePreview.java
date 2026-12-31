package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import java.text.NumberFormat;
import java.util.Locale;

import io.github.sabopura.violatv.appearance.CustomFonts;
import io.github.sabopura.violatv.appearance.Nocturne;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Settings;

/**
 * The preview of Home and the layout: a stream's card with its viewer count, short as Twitch writes it or in
 * full (G10), on Twitch's background or black (G9), over the bottom bar with or without its labels and its
 * Create button (G7), with Twitch's own icons.
 */
final class HomePreview extends PreviewFrame {
    static final long VIEWERS = 12345;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF card = new RectF();

    private final boolean hasNocturne;

    HomePreview(Context context, Palette palette, TwitchStyle style, boolean japanese, boolean hasNocturne) {
        super(context, palette, style, japanese);
        this.hasNocturne = hasNocturne;
    }

    @Override
    int heightDp() {
        return 188;
    }

    /** The viewer count of the card, as Twitch writes it, or in full. */
    static String viewers(boolean exact, boolean japanese) {
        String count = exact ? NumberFormat.getIntegerInstance(Locale.ROOT).format(VIEWERS) : japanese ? "1.2万" : "12.3K";
        return japanese ? count + "人が視聴中" : count + " viewers";
    }

    /** Whether the bottom bar's part [check] is hidden now. */
    static boolean hidden(int check) {
        return Settings.working(Features.INTERFACE_NAV_BAR) && Settings.checked(check);
    }

    @Override
    void draw(Canvas canvas, RectF box) {
        int text = palette.dark ? 0xFFEFEFF1 : 0xFF0E0E10;
        paint.setShader(null);
        paint.setColor(Settings.working(Features.INTERFACE_AMOLED) && palette.dark ? Color.BLACK : palette.dark ? 0xFF0E0E10 : Color.WHITE);
        canvas.drawRect(box, paint);
        float bar = dp(56);
        card.set(box.left + dp(14), box.top + dp(12), box.right - dp(14), box.bottom - bar - dp(10));
        paint.setShader(new LinearGradient(card.left, card.top, card.right, card.bottom, 0xFF5B2FB8, 0xFF1F6F8B, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(card, dp(6), dp(6), paint);
        paint.setShader(null);
        paint.setTypeface(CustomFonts.displayFace(style.semibold));
        paint.setTextSize(dp(11));
        String live = japanese ? "ライブ" : "LIVE";
        pill(canvas, live, card.left + dp(8), card.top + dp(8), 0xFFE91916);
        pill(canvas, viewers(Settings.working(Features.INTERFACE_EXACT_COUNTS), japanese), card.left + dp(8), card.bottom - dp(26), 0xB3000000);
        drawBar(canvas, box, bar, text);
    }

    /** A label on a coloured pill, its top left at ([x], [y]). */
    private void pill(Canvas canvas, String label, float x, float y, int color) {
        RectF back = new RectF(x, y, x + paint.measureText(label) + dp(12), y + dp(18));
        paint.setColor(color);
        canvas.drawRoundRect(back, dp(4), dp(4), paint);
        paint.setColor(Color.WHITE);
        canvas.drawText(label, x + dp(6), y + dp(13), paint);
    }

    /** The bottom bar: Home (picked), Browse, Create, Activity, Profile, spread evenly as Twitch does. */
    private void drawBar(Canvas canvas, RectF box, float bar, int text) {
        boolean create = !hidden(Features.CHECK_INTERFACE_NAV_BAR_CREATE);
        boolean labels = !hidden(Features.CHECK_INTERFACE_NAV_BAR_LABELS);
        String[] names = japanese ? new String[] {"ホーム", "ブラウズ", "", "アクティビティ", "プロフィール"}
                : new String[] {"Home", "Browse", "", "Activity", "Profile"};
        String[] icons = {"home", "browse", "plus", "activity_feed", "bottom_nav_profile_icon_placeholder"};
        int[] glyphs = {Features.ICON_HOME, Glyph.SEARCH, Features.ICON_APP, Features.ICON_INFO, Features.ICON_PERSON};
        int shown = create ? 5 : 4;
        float slot = box.width() / shown;
        float top = box.bottom - bar;
        if (hasNocturne && Settings.working(Features.INTERFACE_NOCTURNE)) {
            float x = box.left + slot / 2, y = top + dp(labels ? 20 : 28);
            float half = Math.min(dp(27), slot / 2 - dp(2));
            card.set(x - half, y - dp(15), x + half, y + dp(15));
            paint.setColor(palette.dark ? Nocturne.TAB : Nocturne.DAY_TAB);
            canvas.drawRoundRect(card, dp(15), dp(15), paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(palette.dark ? Nocturne.TAB_EDGE : Nocturne.DAY_TAB_EDGE);
            canvas.drawRoundRect(card, dp(15), dp(15), paint);
            paint.setStyle(Paint.Style.FILL);
        }
        paint.setTextSize(dp(10));
        paint.setTypeface(CustomFonts.displayFace(style.regular));
        int at = 0;
        for (int i = 0; i < names.length; i++) {
            boolean show = i != 2 || create;
            float middle = box.left + slot * at + slot / 2;
            int color = i == 0 ? palette.switchOn : text;
            Drawable icon = show ? style.icon(icons[i], glyphs[i], color) : null;
            float iconTop = labels && i != 2 ? top + dp(8) : top + dp(16);
            if (icon != null) icon.setBounds(Math.round(middle - dp(12)), Math.round(iconTop), Math.round(middle + dp(12)), Math.round(iconTop + dp(24)));
            if (icon != null) icon.draw(canvas);
            paint.setColor(color);
            if (show && labels) canvas.drawText(names[i], middle - paint.measureText(names[i]) / 2, top + dp(46), paint);
            at += show ? 1 : 0;
        }
    }
}
