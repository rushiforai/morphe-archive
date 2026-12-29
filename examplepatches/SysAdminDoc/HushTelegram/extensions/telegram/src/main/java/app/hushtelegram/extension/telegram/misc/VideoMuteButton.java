/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * A mute button in the video viewer's top bar, just before the speed and quality button (#185).
 * One tap mutes the video playing, or gives it its sound back, through the player's own mute, so
 * the phone's volume stays where it is. The mute belongs to that video's player: the next video
 * gets a new player and plays the way Telegram, or Start videos without sound, starts it. A volume
 * key gives a muted video its sound back, the same as it does for a video started without sound.
 *
 * <p>The viewer builds its top bar once, so the button goes in then and stays hidden. After each
 * layout it shows only while the speed and quality button does and the switch is on, so photos,
 * the editor and a build with the switch off look like Telegram. All of it runs on the main thread.
 */
public final class VideoMuteButton {
    private VideoMuteButton() {}

    static final String TAG = "hushtelegram_video_mute";
    static final String TOGGLED = "video muted or unmuted from the button";
    static final int SIZE_DP = 48;

    /** Every viewer's button. The bar holds them, so a viewer that's gone takes its button along. */
    private static final List<WeakReference<MuteButton>> ALL = new ArrayList<>();

    /**
     * Called by the viewer right after it adds Loop video to the speed and quality button's menu,
     * with that button already in its top bar.
     *
     * @param viewer Telegram's video viewer
     */
    public static void viewer(Object viewer) {
        HookStatus.invoked(FamilyNames.KEEP_VIDEOS_MUTED);
        try {
            Object item = viewer == null ? null : settingsItem(viewer);
            if (!(item instanceof View)) return;
            View settings = (View) item;
            ViewParent parent = settings.getParent();
            if (!(parent instanceof ViewGroup)) return;
            ViewGroup bar = (ViewGroup) parent;
            if (bar.findViewWithTag(TAG) != null) return;
            MuteButton button = new MuteButton(settings.getContext(), viewer, settings);
            ViewGroup.LayoutParams like = settings.getLayoutParams();
            int width = Math.round(SIZE_DP * settings.getResources().getDisplayMetrics().density);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(like != null && like.width > 0 ? like.width : width,
                    like != null ? like.height : ViewGroup.LayoutParams.MATCH_PARENT);
            bar.addView(button, bar.indexOfChild(settings), params);
            prune();
            ALL.add(new WeakReference<>(button));
            button.getViewTreeObserver().addOnGlobalLayoutListener(button);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "video mute button", failure);
        }
    }

    /** Whether the button should show at all: the switch is on and the settings can be read. */
    static boolean enabled() {
        try {
            return Utils.settingsReady() && Settings.VIDEO_MUTE_BUTTON.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "video mute button", failure);
            return false;
        }
    }

    /** Telegram told [player] whether to be muted, so a button showing it draws the new state. */
    static void told(Object player) {
        for (WeakReference<MuteButton> ref : ALL) {
            MuteButton button = ref.get();
            Object viewer = button == null ? null : button.viewer.get();
            if (viewer != null && button.getVisibility() == View.VISIBLE && player(viewer) == player) button.show(VideoSound.isMuted(player));
        }
    }

    /** A tap: the viewer's player muted or given its sound back, and the button drawn to match. */
    static void tap(MuteButton button) {
        try {
            Object viewer = button.viewer.get();
            Object player = viewer == null ? null : player(viewer);
            if (player == null) {
                Utils.showToastShort(L10n.t("Start the video first"));
                return;
            }
            if (VideoSound.heldByTelegram(player)) {
                Utils.showToastShort(L10n.t("Telegram keeps this video muted right now"));
                button.show(true);
                return;
            }
            button.show(VideoSound.toggle(player));
            HookStatus.counted(FamilyNames.KEEP_VIDEOS_MUTED, TOGGLED);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "video mute button", failure);
            Utils.showToastShort(L10n.t("Couldn't start that. Try again in a moment."));
        }
    }

    private static void prune() {
        for (Iterator<WeakReference<MuteButton>> it = ALL.iterator(); it.hasNext(); ) {
            if (it.next().get() == null) it.remove();
        }
    }

    static void reset() {
        ALL.clear();
    }

    /** The button: a speaker in the bar's white, crossed out while the video is muted. */
    static final class MuteButton extends ImageView implements ViewTreeObserver.OnGlobalLayoutListener {
        final WeakReference<Object> viewer;
        final WeakReference<View> settings;
        final Speaker speaker;

        MuteButton(Context context, Object viewer, View settings) {
            super(context);
            this.viewer = new WeakReference<>(viewer);
            this.settings = new WeakReference<>(settings);
            speaker = new Speaker(context.getResources().getDisplayMetrics().density);
            setTag(TAG);
            setScaleType(ScaleType.CENTER);
            setImageDrawable(speaker);
            setBackground(new RippleDrawable(ColorStateList.valueOf(0x33ffffff), null, null));
            setVisibility(GONE);
            show(false);
            setOnClickListener(view -> tap(this));
        }

        /** Shows while the speed and quality button does, at its alpha and margins, with the player's state. */
        @Override
        public void onGlobalLayout() {
            try {
                View beside = settings.get();
                Object owner = viewer.get();
                boolean show = beside != null && owner != null && beside.getVisibility() == VISIBLE && enabled();
                int wanted = show ? VISIBLE : GONE;
                if (getVisibility() != wanted) setVisibility(wanted);
                if (!show) return;
                if (getAlpha() != beside.getAlpha()) setAlpha(beside.getAlpha());
                copyMargins(beside);
                Object player = player(owner);
                show(player != null && VideoSound.isMuted(player));
            } catch (Throwable failure) {
                setVisibility(GONE);
                HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "video mute button", failure);
            }
        }

        /** In the bar's glass look Telegram pulls its buttons together with side margins; this one follows. */
        private void copyMargins(View beside) {
            if (!(beside.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)
                    || !(getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
            ViewGroup.MarginLayoutParams theirs = (ViewGroup.MarginLayoutParams) beside.getLayoutParams();
            ViewGroup.MarginLayoutParams mine = (ViewGroup.MarginLayoutParams) getLayoutParams();
            if (mine.leftMargin == theirs.leftMargin && mine.rightMargin == theirs.rightMargin) return;
            mine.leftMargin = theirs.leftMargin;
            mine.rightMargin = theirs.rightMargin;
            setLayoutParams(mine);
        }

        void show(boolean muted) {
            if (speaker.muted != muted || getContentDescription() == null) {
                speaker.muted = muted;
                speaker.invalidateSelf();
            }
            // Read out as what a tap does.
            setContentDescription(muted ? L10n.t("Unmute") : L10n.t("Mute"));
        }
    }

    /** A speaker on a 24 grid: sound waves beside it, or a cross while muted. */
    static final class Speaker extends Drawable {
        boolean muted;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int size;

        Speaker(float density) {
            paint.setColor(0xffffffff);
            paint.setStrokeCap(Paint.Cap.ROUND);
            size = Math.round(24 * density);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float unit = Math.min(bounds.width(), bounds.height()) / 24f;
            float left = bounds.exactCenterX() - 12 * unit;
            float top = bounds.exactCenterY() - 12 * unit;
            path.reset();
            path.moveTo(left + 3 * unit, top + 9 * unit);
            path.lineTo(left + 7 * unit, top + 9 * unit);
            path.lineTo(left + 12 * unit, top + 4.5f * unit);
            path.lineTo(left + 12 * unit, top + 19.5f * unit);
            path.lineTo(left + 7 * unit, top + 15 * unit);
            path.lineTo(left + 3 * unit, top + 15 * unit);
            path.close();
            paint.setStyle(Paint.Style.FILL);
            canvas.drawPath(path, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * unit);
            if (muted) {
                canvas.drawLine(left + 15.5f * unit, top + 9 * unit, left + 21.5f * unit, top + 15 * unit, paint);
                canvas.drawLine(left + 21.5f * unit, top + 9 * unit, left + 15.5f * unit, top + 15 * unit, paint);
            } else {
                canvas.drawArc(left + 9 * unit, top + 8 * unit, left + 17 * unit, top + 16 * unit, -50, 100, false, paint);
                canvas.drawArc(left + 8 * unit, top + 5 * unit, left + 22 * unit, top + 19 * unit, -50, 100, false, paint);
            }
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // Each stub below gets the body that reaches this build's piece when patching.

    /** The viewer's speed and quality button in its top bar, the one Loop video's menu belongs to. */
    public static Object settingsItem(Object viewer) { return null; }

    /** The viewer's video player, or null. */
    public static Object player(Object viewer) { return null; }
}
