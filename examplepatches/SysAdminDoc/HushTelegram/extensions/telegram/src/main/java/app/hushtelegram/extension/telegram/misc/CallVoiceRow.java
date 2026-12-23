/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.HushTelegramPreferenceFragment;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * The voice changer's row in the voice chat and live stream menu (#132): it names the voice the
 * others hear, and a tap turns it off for this call or back on. Telegram builds the menu once, as
 * the screen opens, so the row is put there while the switch is on. It's one of Telegram's own
 * rows, in the colors of the row beside it, and Telegram closes the menu after a tap as it does
 * for its other rows.
 */
public final class CallVoiceRow {
    private CallVoiceRow() {}

    static final int MENU_ID = 0x48544810;

    /** What this needs from Telegram. */
    interface Telegram {
        @Nullable
        Object addRow(Object menu, int id, int icon, String text);
    }

    // Swapped by tests.
    static Telegram telegram = CallVoiceRow::addRow;

    /** Called as Telegram fills the voice chat's menu, right before it adds the invite link row with [icon]. */
    public static void menu(@Nullable Object menu, int icon) {
        HookStatus.invoked(CallVoice.FAMILY);
        try {
            if (menu == null || !CallVoice.on() || !PatchFamily.Capability.CALL_VOICE_CHANGER.installed()) return;
            Object made = telegram.addRow(menu, MENU_ID, icon, label());
            if (!(made instanceof ViewGroup)) return;
            ViewGroup row = (ViewGroup) made;
            ImageView picture = first(row, ImageView.class);
            if (picture != null) picture.setImageDrawable(new Wave(row.getContext()));
            row.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(@NonNull View view) { shown(row); }
                @Override public void onViewDetachedFromWindow(@NonNull View view) {}
            });
        } catch (Throwable failure) {
            HookStatus.threw(CallVoice.FAMILY, "voice chat voice row", failure);
        }
    }

    /** Called with every tap in the voice chat's menu and on its action bar, before Telegram acts on it. */
    public static void tapped(int id) {
        if (id != MENU_ID) return;
        try {
            if (!CallVoice.on()) return;
            boolean change = !CallVoice.onThisCall();
            CallVoice.changeThisCall(change);
            Utils.showToastShort(change ? L10n.t("Others in this call hear your changed voice") : L10n.t("Others in this call hear your own voice"));
        } catch (Throwable failure) {
            HookStatus.threw(CallVoice.FAMILY, "voice chat voice row tap", failure);
        }
    }

    /** Each time the menu opens: the voice as it is now, in the colors its neighbor has now. */
    static void shown(ViewGroup row) {
        try {
            int visibility = CallVoice.on() ? View.VISIBLE : View.GONE;
            if (row.getVisibility() != visibility) row.setVisibility(visibility);
            TextView text = first(row, TextView.class);
            if (text != null) text.setText(label());
            ViewGroup like = neighbor(row);
            if (like == null) return;
            TextView likeText = first(like, TextView.class);
            if (text != null && likeText != null) text.setTextColor(likeText.getTextColors());
            ImageView picture = first(row, ImageView.class);
            ImageView likePicture = first(like, ImageView.class);
            if (picture != null && likePicture != null) picture.setColorFilter(likePicture.getColorFilter());
        } catch (Throwable failure) {
            HookStatus.threw(CallVoice.FAMILY, "voice chat voice row colors", failure);
        }
    }

    static String label() {
        if (!CallVoice.onThisCall()) return L10n.t("Voice changer: off");
        return L10n.f("Voice changer: %1$s", HushTelegramPreferenceFragment.callVoiceLabel(Settings.CALL_VOICE.get()));
    }

    /** Another of the menu's rows of the same kind, the closest one after [row] first. */
    @Nullable
    private static ViewGroup neighbor(ViewGroup row) {
        if (!(row.getParent() instanceof ViewGroup)) return null;
        ViewGroup menu = (ViewGroup) row.getParent();
        int at = menu.indexOfChild(row);
        for (int step = 1; step < menu.getChildCount(); step++) {
            View other = menu.getChildAt((at + step) % menu.getChildCount());
            if (other.getClass() == row.getClass()) return (ViewGroup) other;
        }
        return null;
    }

    /** The first [type] inside [parent], or null. */
    @Nullable
    private static <T extends View> T first(ViewGroup parent, Class<T> type) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (type.isInstance(child)) return type.cast(child);
            if (child instanceof ViewGroup) {
                T inside = first((ViewGroup) child, type);
                if (inside != null) return inside;
            }
        }
        return null;
    }

    /**
     * {@code menu.addSubItem(id, icon, text)}, the voice chat menu's new row. Empty here, and
     * filled in by the patch with this build's own names.
     */
    @Nullable
    public static Object addRow(Object menu, int id, int icon, String text) { return null; }

    /** Five bars of a sound wave, white so Telegram's own color filter tints them. */
    static final class Wave extends Drawable {
        private static final float[] HEIGHTS = {0.3f, 0.65f, 1f, 0.55f, 0.25f};
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size;

        Wave(Context context) {
            float density = context.getResources().getDisplayMetrics().density;
            size = Math.round(24 * density);
            paint.setColor(Color.WHITE);
            paint.setStrokeWidth(1.8f * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            float x = getBounds().exactCenterX();
            float y = getBounds().exactCenterY();
            float gap = size * 0.155f;
            for (int i = 0; i < HEIGHTS.length; i++) {
                float half = size * 0.36f * HEIGHTS[i];
                float at = x + (i - HEIGHTS.length / 2) * gap;
                canvas.drawLine(at, y - half, at, y + half, paint);
            }
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
