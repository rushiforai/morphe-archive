package org.ungoogled.ui;

import android.content.Context;

import org.ungoogled.car.CarHubVoiceSettings;

/**
 * The quick mute tile on the map while Carhub is the source: a tap mutes or unmutes the voice alerts, without
 * touching which signs are read. The icon shows the state. It floats on its own, in navigation and out of it,
 * in the corner chosen in settings (CarHubVoiceSettings.mutePosition).
 */
public final class VoiceMute {
    private VoiceMute() {}

    /** Read on every navigation tick: shown whenever Carhub is the source. */
    static boolean button() {
        try {
            return CarHubVoiceSettings.muteButton(Shapes.appContext());
        } catch (Throwable t) {
            return false;
        }
    }

    private static java.lang.ref.WeakReference<android.app.Activity> front;
    private static android.view.View floating;
    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final Runnable TICK = VoiceMute::refresh;
    private static final org.ungoogled.car.OverlayPlacement PLACEMENT = new org.ungoogled.car.OverlayPlacement();

    /** Maps' main screen in front: the tile floats over the map, whether or not a route is being followed. */
    public static void attach(android.app.Activity a) {
        front = new java.lang.ref.WeakReference<>(a);
        refresh();
    }

    public static void detach(android.app.Activity a) {
        android.app.Activity current = front == null ? null : front.get();
        if (current != a) return;
        front = null;
        removeFloating();
        MAIN.removeCallbacks(TICK);
    }

    private static void refresh() {
        MAIN.removeCallbacks(TICK);
        android.app.Activity a = front == null ? null : front.get();
        if (a == null) { removeFloating(); return; }
        try {
            boolean show = button();
            android.view.ViewGroup decor = (android.view.ViewGroup) a.getWindow().getDecorView();
            if (!show) removeFloating();
            else {
                if (floating == null || floating.getParent() != decor) {
                    removeFloating();
                    floating = tile(a);
                    android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                            Shapes.tileSide(a), Shapes.tileSide(a));
                    lp.gravity = android.view.Gravity.TOP | android.view.Gravity.START;
                    floating.setVisibility(android.view.View.INVISIBLE);   // until placed beside Maps' buttons
                    decor.addView(floating, lp);
                }
                place(decor, floating);
            }
        } catch (Throwable t) {
            removeFloating();
        }
        MAIN.postDelayed(TICK, 500L);
    }

    /**
     * The chosen corner, 16 dp from the edges like the speed sign. At the bottom: above whatever sits low on
     * that side (the re-center button, the bottom panel, Maps' buttons), on the row of the nearest round button
     * down the right. Worked out again on every tick, so it follows those buttons as they come and go.
     */
    private static void place(android.view.ViewGroup decor, android.view.View tile) {
        int w = decor.getWidth(), h = decor.getHeight();
        if (w <= 0 || h <= 0) return;
        Context ctx = decor.getContext();
        float d = ctx.getResources().getDisplayMetrics().density;
        int side = Shapes.tileSide(ctx), pad = Shapes.tilePad(ctx), face = side - 2 * pad;
        int corner = CarHubVoiceSettings.mutePosition(ctx);
        boolean right = corner == 1 || corner == 3, low = corner >= 2;
        int gap = Math.round(16f * d);
        android.graphics.Rect view = new android.graphics.Rect(0, 0, w, h);
        android.view.WindowInsets insets = decor.getRootWindowInsets();
        if (insets != null) {
            view.left += insets.getSystemWindowInsetLeft();
            view.top += insets.getSystemWindowInsetTop();
            view.right -= insets.getSystemWindowInsetRight();
            view.bottom -= insets.getSystemWindowInsetBottom();
        }
        int top;
        if (low) {
            int[] origin = new int[2];
            decor.getLocationOnScreen(origin);
            int[] limit = {view.bottom};
            java.util.List<Integer> rows = new java.util.ArrayList<>();
            scan(decor, tile, origin, w, h, face, right, limit, rows);
            int bottom = limit[0] - gap;
            int centre = -1;
            for (int row : rows) if (row + face / 2 <= bottom && row > centre) centre = row;
            if (centre < 0) centre = bottom - face / 2;
            top = Math.max(0, centre - side / 2);
        } else {
            top = view.top + gap - pad;
        }
        // Then as the speed sign does: moved clear of Maps' cards (search, a place sheet, a menu) and of the
        // sign itself, hidden when there is no room left for it. The same placement and the same cards.
        int left = right ? view.right - gap + pad - side : view.left + gap - pad;
        android.graphics.Rect wanted = new android.graphics.Rect(left, top, left + side, top + side);
        android.graphics.Rect self = new android.graphics.Rect();
        if (!tile.isShown() || !tile.getGlobalVisibleRect(self)) self.setEmpty();
        java.util.List<android.graphics.Rect> cards = new java.util.ArrayList<>();
        for (android.graphics.Rect card : org.ungoogled.car.MapsViews.cards(decor)) {
            if (card.equals(self)) continue;   // the tile itself
            cards.add(card);
        }
        if (!org.ungoogled.car.PhoneSpeedLimit.SIGN.isEmpty()) cards.add(new android.graphics.Rect(org.ungoogled.car.PhoneSpeedLimit.SIGN));
        org.ungoogled.car.OverlayPlacement.Result fit = PLACEMENT.fit(new android.graphics.Rect(0, 0, w, h), wanted,
                right, 1f, Math.round(6f * d), cards);
        if (fit == null) {
            tile.setVisibility(android.view.View.INVISIBLE);
            return;
        }
        android.widget.FrameLayout.LayoutParams lp = (android.widget.FrameLayout.LayoutParams) tile.getLayoutParams();
        if (lp.leftMargin != fit.bounds.left || lp.topMargin != fit.bounds.top) {
            lp.leftMargin = fit.bounds.left;
            lp.topMargin = fit.bounds.top;
            tile.setLayoutParams(lp);
        }
        tile.setVisibility(android.view.View.VISIBLE);
    }

    /**
     * Collects the top of what sits low on the tile's side (left, or right), and the centres of the round
     * buttons down the right.
     */
    private static void scan(android.view.View v, android.view.View self, int[] origin, int w, int h, int face,
                             boolean right, int[] limit, java.util.List<Integer> rows) {
        if (v == self || !v.isShown() || v.getAlpha() < 0.5f) return;
        int vw = v.getWidth(), vh = v.getHeight();
        if (vw > 0 && vh > 0 && (v.isClickable() || v.getBackground() != null) && vh < h / 2) {
            int[] at = new int[2];
            v.getLocationOnScreen(at);
            int x = at[0] - origin[0], y = at[1] - origin[1];
            boolean lower = y + vh / 2 > h / 2;
            // the re-center button, Maps' buttons, or the panel across the bottom
            boolean side = right ? x + vw > w * 2 / 3 : x < w / 3;
            if (lower && side && (vw <= w * 0.6f || vw >= w * 0.85f) && y < limit[0]) limit[0] = y;
            // a round button in the column down the right: its row is the grid the tile lines up with
            if (v.isClickable() && x > w / 2 && x + vw > w * 0.75f && Math.abs(vw - vh) <= vw / 4
                    && vw >= face * 0.6f && vw <= face * 1.8f) rows.add(y + vh / 2);
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) scan(g.getChildAt(i), self, origin, w, h, face, right, limit, rows);
        }
    }

    private static void removeFloating() {
        android.view.View v = floating;
        floating = null;
        if (v != null && v.getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup) v.getParent()).removeView(v);
    }

    static android.view.View tile(Context ctx) {
        android.view.View t = Shapes.tile(ctx, "", 0f);
        int colour = Shapes.navDarkScheme() ? 0xFFFFFFFF : 0xFF1F1F1F;
        SpeakerIcon icon = new SpeakerIcon(ctx.getResources().getDisplayMetrics().density, colour);
        icon.muted = CarHubVoiceSettings.muted(ctx);
        t.setForeground(icon);
        describe(t, icon.muted);
        t.setOnClickListener(new Toggle(icon));
        return t;
    }

    private static void describe(android.view.View t, boolean muted) {
        t.setContentDescription(Vi.t(muted ? "Unmute voice alerts" : "Mute voice alerts"));
    }

    /** Named class, not anonymous: d8 NPEs on anonymous classes in this build. */
    static final class Toggle implements android.view.View.OnClickListener {
        private final SpeakerIcon icon;

        Toggle(SpeakerIcon icon) {
            this.icon = icon;
        }

        public void onClick(android.view.View v) {
            boolean muted = !CarHubVoiceSettings.muted(v.getContext());
            CarHubVoiceSettings.setMuted(v.getContext(), muted);
            icon.muted = muted;
            icon.invalidateSelf();
            describe(v, muted);
            android.widget.Toast.makeText(v.getContext(), Vi.t(muted ? "Voice alerts muted" : "Voice alerts on"),
                    android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Not Maps' own speaker: a speaker inside a red ring like a sign's, so it reads as the sign voice. Muted, the
     * ring turns grey and a slash crosses it.
     */
    static final class SpeakerIcon extends android.graphics.drawable.Drawable {
        private static final int RED = 0xFFE53935, GREY = 0xFF9AA0A6;
        private final android.graphics.Paint ring = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint fill = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final float d;
        boolean muted;

        SpeakerIcon(float density, int colour) {
            d = density;
            ring.setStyle(android.graphics.Paint.Style.STROKE);
            ring.setStrokeWidth(2.6f * density);
            ring.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            fill.setColor(colour);
            fill.setStyle(android.graphics.Paint.Style.FILL);
        }

        public void draw(android.graphics.Canvas c) {
            android.graphics.Rect b = getBounds();
            float cx = b.exactCenterX(), cy = b.exactCenterY(), r = 13f * d;
            ring.setColor(muted ? GREY : RED);
            c.drawCircle(cx, cy, r, ring);
            // the speaker, a little left of centre so it and its waves sit in the middle
            float sx = cx - 2.5f * d;
            android.graphics.Path speaker = new android.graphics.Path();
            speaker.moveTo(sx - 6f * d, cy - 3f * d);
            speaker.lineTo(sx - 2f * d, cy - 3f * d);
            speaker.lineTo(sx + 3f * d, cy - 7.5f * d);
            speaker.lineTo(sx + 3f * d, cy + 7.5f * d);
            speaker.lineTo(sx - 2f * d, cy + 3f * d);
            speaker.lineTo(sx - 6f * d, cy + 3f * d);
            speaker.close();
            fill.setAlpha(muted ? 0x8A : 0xFF);
            c.drawPath(speaker, fill);
            fill.setAlpha(0xFF);
            if (muted) {
                float k = r * 0.7071f;
                c.drawLine(cx - k, cy - k, cx + k, cy + k, ring);
            } else {
                ring.setColor(fill.getColor());
                ring.setStrokeWidth(2f * d);
                float w = 5f * d;
                c.drawArc(new android.graphics.RectF(sx + 3f * d - w, cy - w, sx + 3f * d + w, cy + w), -50f, 100f, false, ring);
                ring.setStrokeWidth(2.6f * d);
            }
        }

        public void setAlpha(int alpha) { ring.setAlpha(alpha); fill.setAlpha(alpha); }
        public void setColorFilter(android.graphics.ColorFilter cf) { ring.setColorFilter(cf); fill.setColorFilter(cf); }
        public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }
}
