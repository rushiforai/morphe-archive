package app.southstar21.extension.instagram.liquidglass;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

/**
 * A Galaxy S26 Ultra around {@code content}: its screen as tall for its width as the user's own
 * (so nothing on it is cut), thin even bezels, a flat titanium frame with gently rounded corners
 * and its buttons on the right, and the punch-hole camera at the top of the screen. No status
 * bar: the page under it leaves its own out too (see NavbarPreview#framed).
 */
@SuppressLint("ViewConstructor")
public final class PhoneFrame extends FrameLayout {
    private final boolean dark;
    private final float density;
    /**
     * Room kept around a carousel's phone for its shadow, on every side: the phone is raised
     * 10 dp and the one in the middle 4 dp more, and its shadow spreads about as far as that and
     * falls further down. A faded slot draws into a layer of its own size, and the page clips the
     * carousel to its box: without this room both cut the shadow off in straight lines.
     */
    public static final float SHADOW_ROOM_DP = 32f;

    /**
     * Whether a touch at the slot's ({@code e}'s) point lands on its phone (its first child), not
     * in the room left around it for the shadow: a touch there belongs to the slot behind.
     */
    public static boolean onPhone(ViewGroup slot, MotionEvent e) {
        if (slot.getChildCount() == 0) return true;
        View phone = slot.getChildAt(0);
        float x = e.getX(), y = e.getY();
        return x >= phone.getLeft() && x < phone.getRight() && y >= phone.getTop() && y < phone.getBottom();
    }

    /** Sizes in px: the band, the bezel, the buttons' reach past the band, the corners. */
    private final float band, bezel, reach, bodyRadius;
    private final int bodyW, bodyH;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    /**
     * @param heightPx  the phone's height; its width follows from the user's screen
     * @param virtualPx how wide the page in it is laid out, in px, to place the camera on it
     */
    public PhoneFrame(Context context, View content, boolean dark, int heightPx, float virtualPx) {
        super(context);
        this.dark = dark;
        DisplayMetrics m = context.getResources().getDisplayMetrics();
        density = m.density;
        band = 1.8f * density;
        bezel = 2.8f * density;
        reach = 1.4f * density;
        float ratio = Math.max(m.heightPixels, m.widthPixels) / (float) Math.min(m.heightPixels, m.widthPixels);
        float edge = band + bezel;
        bodyH = heightPx;
        bodyW = Math.round((heightPx - 2 * edge) / ratio + 2 * edge);
        bodyRadius = bodyW * 0.11f;
        setWillNotDraw(false);
        setClipChildren(false);
        setClipToPadding(false);

        // The screen: rounded inside the bezel, the status bar above the app.
        int screenW = Math.round(bodyW - 2 * edge), screenH = Math.round(bodyH - 2 * edge);
        float screenRadius = bodyRadius - edge;
        // The page leaves its top 24 dp for a status bar: the camera sits in the middle of it.
        int statusH = Math.round(24f * density * screenW / virtualPx);
        FrameLayout screen = new FrameLayout(context);
        screen.setBackgroundColor(dark ? 0xFF000000 : 0xFFFFFFFF);
        screen.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), screenRadius);
            }
        });
        screen.setClipToOutline(true);
        screen.addView(content, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        screen.addView(new Chrome(context, statusH), new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        LayoutParams screenLp = new LayoutParams(screenW, screenH);
        screenLp.leftMargin = Math.round(reach + edge);
        screenLp.topMargin = Math.round(edge);
        addView(screen, screenLp);

        // The shadow follows the body, not the buttons.
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(Math.round(reach), 0, Math.round(reach + bodyW), bodyH, bodyRadius);
            }
        });
    }

    /**
     * {@code preview} laid out {@code virtualPx} wide and as tall as its box at that width,
     * scaled to fill the box: a page at a phone's size shown smaller.
     */
    static View scaled(Context context, View preview, int virtualPx) {
        FrameLayout box = new FrameLayout(context) {
            @Override
            protected void onSizeChanged(int w, int h, int oldW, int oldH) {
                super.onSizeChanged(w, h, oldW, oldH);
                if (w == 0) return;
                float s = w / (float) virtualPx;
                preview.setScaleX(s);
                preview.setScaleY(s);
                ViewGroup.LayoutParams lp = preview.getLayoutParams();
                int vh = (int) Math.ceil(h / s);
                if (lp.height != vh) {
                    lp.height = vh;
                    post(() -> preview.setLayoutParams(lp));
                }
            }
        };
        box.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        preview.setPivotX(0);
        preview.setPivotY(0);
        box.addView(preview, new LayoutParams(virtualPx, virtualPx * 2));
        return box;
    }

    /** The whole width, the buttons included. */
    public int fullWidth() {
        return Math.round(bodyW + 2 * reach);
    }

    @Override
    protected void onDraw(Canvas c) {
        float left = reach, right = reach + bodyW;
        int titanium = dark ? 0xFF3A3A3C : 0xFF9A9A9F;
        // The volume key and the side key, both on the right.
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(titanium);
        button(c, right - band, bodyH * 0.23f, bodyH * 0.12f);
        button(c, right - band, bodyH * 0.385f, bodyH * 0.065f);
        // The frame: flat titanium, a faint light along its edge.
        rect.set(left, 0, right, bodyH);
        paint.setShader(new LinearGradient(left, 0, right, 0,
                new int[]{dark ? 0xFF5A5A5E : 0xFFC7C7CC, titanium, titanium, dark ? 0xFF5A5A5E : 0xFFC7C7CC},
                new float[]{0f, 0.08f, 0.92f, 1f}, Shader.TileMode.CLAMP));
        c.drawRoundRect(rect, bodyRadius, bodyRadius, paint);
        paint.setShader(null);
        // The bezel, thin and even.
        rect.inset(band, band);
        paint.setColor(0xFF050505);
        c.drawRoundRect(rect, bodyRadius - band, bodyRadius - band, paint);
    }

    private void button(Canvas c, float x, float top, float length) {
        rect.set(x, top, x + reach + band, top + length);
        c.drawRoundRect(rect, reach, reach, paint);
    }

    /** The punch-hole camera, over the screen. */
    private final class Chrome extends View {
        private final int statusH;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        Chrome(Context context, int statusH) {
            super(context);
            this.statusH = statusH;
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), mid = statusH * 0.55f;
            p.setStyle(Paint.Style.FILL);
            // The punch-hole camera, small, in the middle.
            float hole = statusH * 0.2f;
            p.setColor(0xFF000000);
            c.drawCircle(w / 2f, mid, hole, p);
            p.setColor(0xFF1C1C24);
            c.drawCircle(w / 2f, mid, hole * 0.45f, p);
        }
    }
}
