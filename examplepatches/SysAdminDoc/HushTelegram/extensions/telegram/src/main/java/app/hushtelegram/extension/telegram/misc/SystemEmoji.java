/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Use system emoji. Telegram draws emoji from Apple-style pictures it unpacks from its own pack the
 * first time each emoji shows, and every picture comes through {@link #image} on its way into
 * Telegram's store. With the switch on, the emoji is drawn here in the phone's emoji font at the
 * picture's size, and Telegram keeps that instead. Messages, the chat list, the message box, the
 * emoji keyboard and reactions all draw from that store.
 *
 * <p>Everything else stays Telegram's. The spans that place emoji in text are untouched, so a
 * message of only emoji still shows them big, and animated and custom emoji draw from their own
 * files and never come here. An emoji the phone has no picture for keeps Telegram's. Nekogram
 * swaps its emoji in at the same point.
 *
 * <p>Telegram keeps each picture for the rest of the process, so a change shows after a restart.
 */
public final class SystemEmoji {
    /** How much of the picture the emoji may fill, so antialiased edges aren't cut off. */
    private static final float FILL = 0.92f;

    private SystemEmoji() {}

    /**
     * Asked for each emoji picture Telegram unpacks, before it keeps it.
     *
     * @param emoji the emoji the picture shows, with the variation selector Telegram adds for its keyboard
     * @param stock Telegram's picture
     * @return the emoji drawn the phone's way at the same size, or Telegram's picture while the
     *         switch is off or paused, or when the phone can't draw that emoji
     */
    public static Bitmap image(String emoji, Bitmap stock) {
        if (emoji == null || stock == null) return stock;
        HookStatus.invoked(FamilyNames.USE_SYSTEM_FONT);
        try {
            if (!Utils.settingsReady() || !Settings.USE_SYSTEM_EMOJI.get()) return stock;
            Bitmap drawn = drawn(emoji, stock.getWidth(), stock.getHeight());
            if (drawn == null) return stock;
            HookStatus.counted(FamilyNames.USE_SYSTEM_FONT, "system emoji drawn");
            return drawn;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.USE_SYSTEM_FONT, "system emoji", failure);
            return stock;
        }
    }

    /** The emoji in the phone's font, centered and as large as fits, or null when no font the phone has draws it. */
    static Bitmap drawn(String emoji, int width, int height) {
        if (emoji.isEmpty() || width <= 0 || height <= 0) return null;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(height);
        // A sequence the phone's fonts don't join into one picture would come out as pieces.
        if (!paint.hasGlyph(emoji)) return null;
        Rect bounds = new Rect();
        paint.getTextBounds(emoji, 0, emoji.length(), bounds);
        if (bounds.isEmpty()) return null;
        paint.setTextSize(height * Math.min(width * FILL / bounds.width(), height * FILL / bounds.height()));
        paint.getTextBounds(emoji, 0, emoji.length(), bounds);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        new Canvas(bitmap).drawText(emoji, width / 2f - bounds.exactCenterX(), height / 2f - bounds.exactCenterY(), paint);
        return bitmap;
    }
}
