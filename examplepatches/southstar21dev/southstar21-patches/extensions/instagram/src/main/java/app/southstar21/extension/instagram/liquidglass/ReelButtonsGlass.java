package app.southstar21.extension.instagram.liquidglass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Glass on one reel's play and mute buttons (see {@link ReelCenterButtons}): the header's glass
 * circles, over the reel's own video. Only the piece of the video around the buttons is recorded,
 * and only on frames they draw. Android 13 and newer; before that Instagram's circles stay.
 */
final class ReelButtonsGlass {
    /** Video recorded around the buttons, for the blur and the bend at their edges. */
    private static final float ROOM_DP = 32f;
    /** Less of the glass' own color than in the header: the video should show, and still leave a white icon readable. */
    private static final float TINT = 0.55f;

    private final ReelCenterButtons buttons;
    private final ArrayList<GlassButtonDrawable> drops = new ArrayList<>();
    private final HeaderGlass glass;
    private final float density;
    private final View[] shown = new View[ReelCenterButtons.COUNT];
    private final ArrayList<View> dressed = new ArrayList<>();
    private final int[] pageAt = new int[2], at = new int[2];
    private WeakReference<View> video;
    /** The video's place in what is recorded. */
    private float videoX, videoY;

    static boolean supported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
    }

    ReelButtonsGlass(View root, float density, String pkg) {
        this.density = density;
        buttons = new ReelCenterButtons(root.getResources(), pkg);
        glass = new HeaderGlass(density, this::drawVideo, drops, GlassLook.REELS, TINT, "reel buttons");
    }

    /** Once a frame while the reel's page is on screen, before it draws. */
    void update(View page, View video) {
        try {
            if (buttons.find(page, shown)) dress(page, video);
            else release();
        } finally {
            // Kept per page, weakly: nothing here may hold on to a view inside it.
            Arrays.fill(shown, null);
            dressed.clear();
        }
    }

    private void dress(View page, View video) {
        if (this.video == null || this.video.get() != video) this.video = new WeakReference<>(video);
        drops.clear();
        page.getLocationInWindow(pageAt);
        float left = Float.MAX_VALUE, top = Float.MAX_VALUE, right = -Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        for (int i = 0; i < shown.length; i++) {
            View v = shown[i];
            if (v == null) continue;
            Drawable d = buttons.dress(v, i, this::make);
            if (!(d instanceof GlassButtonDrawable)) continue;
            GlassButtonDrawable drop = (GlassButtonDrawable) d;
            drop.setDiameter(Math.min(v.getWidth(), v.getHeight()));
            dressed.add(v);
            drops.add(drop);
            v.getLocationInWindow(at);
            left = Math.min(left, at[0]);
            top = Math.min(top, at[1]);
            right = Math.max(right, at[0] + v.getWidth());
            bottom = Math.max(bottom, at[1] + v.getHeight());
        }
        buttons.undress(dressed);
        if (drops.isEmpty()) return;
        float room = ROOM_DP * density;
        left -= room;
        top -= room;
        video.getLocationInWindow(at);
        boolean moved = videoX != at[0] - left || videoY != at[1] - top;
        videoX = at[0] - left;
        videoY = at[1] - top;
        for (int i = 0; i < drops.size(); i++) {
            View v = dressed.get(i);
            v.getLocationInWindow(at);
            float x = at[0] - left + v.getWidth() / 2f, y = at[1] - top + v.getHeight() / 2f;
            GlassButtonDrawable drop = drops.get(i);
            moved |= !drop.placed || drop.pageX != x || drop.pageY != y;
            drop.setPlacement(x, y);
        }
        glass.beginFrame(Math.round(right + room - left), Math.round(bottom + room - top));
        if (!moved && !video.isDirty()) return;
        for (int i = 0; i < drops.size(); i++) drops.get(i).invalidateSelf();
    }

    private Drawable make(int which, View button) {
        GlassButtonDrawable drop = new GlassButtonDrawable(density, glass);
        // The icons on them are white in both themes.
        drop.setDark(true);
        drop.setReveal(1f);
        return drop;
    }

    private void drawVideo(Canvas canvas) {
        canvas.drawColor(Color.BLACK);
        View v = video == null ? null : video.get();
        if (v == null) return;
        canvas.translate(videoX, videoY);
        ReelsBlur.drawVideoLayers(canvas, v);
    }

    /** Gives the buttons Instagram's circles back. */
    void release() {
        buttons.undress(null);
        drops.clear();
        video = null;
    }
}
