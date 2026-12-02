package app.pvlang.extension.primevideo;

import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MotionEvent;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

/**
 * Two buttons on a tile: "To watch" (bookmark) and "Hide" (crossed-out eye).
 * <p>
 * Placement: top-right corner of the tile; when the tile is too narrow for the language strip and the buttons
 * in one row (posters), the buttons go to a second row. Drawing ({@link #paint}) and hit testing
 * ({@link TouchHandler}) use the same geometry and the size remembered at the last draw.
 */
final class TileButtons {

    private static final String TAG = "PVLang";

    // Geometry in dp, shared with the language strip on tiles (TileIcons.Painter.paint) – all chips the same size.
    static final float MARGIN = 6;
    static final float CHIP = 20;
    static final float PAD = 3;
    static final float GAP = 3;
    /** Widest language strip: 3 chips. */
    private static final float LANG_STRIP_W = PAD * 2 + CHIP * 3 + GAP * 2;
    private static final float STRIP_W = PAD * 2 + CHIP * 2 + GAP;
    private static final float STRIP_H = PAD * 2 + CHIP;
    /** Space between the language strip and the button strip. */
    private static final float SEPARATOR = 4;
    /** One row: [language strip (3 chips)] [buttons], with margins on both sides. */
    private static final float ONE_ROW = MARGIN + LANG_STRIP_W + SEPARATOR + STRIP_W + MARGIN;
    /** Extra touch area around the button strip. */
    private static final float TOUCH_SLACK = 8;
    /** Movement after which a press on a button is treated as a scroll and ignored. */
    private static final float MOVE_SLOP = 10;

    static final int NONE = -1;
    static final int WATCH = 0;
    static final int HIDE = 1;

    private TileButtons() {
    }

    /**
     * Left / top of the button strip in px, or null when the tile is too small. Always full size:
     * one row right after the (widest) language strip – a fixed position, no jump when data arrives;
     * on narrow tiles a second row, aligned left with the language strip.
     */
    private static float[] origin(float width, float height, float d) {
        if (width <= 0 || height <= 0 || d <= 0) return null;
        float left;
        float top;
        if (width >= ONE_ROW * d) {
            left = (MARGIN + LANG_STRIP_W + SEPARATOR) * d;
            top = MARGIN * d;
        } else {
            left = MARGIN * d;
            top = (MARGIN + STRIP_H + SEPARATOR) * d;
        }
        if (left + STRIP_W * d > width || top + STRIP_H * d > height) return null;
        return new float[]{left, top};
    }

    static void paint(Canvas c, TileIcons.TileState state, boolean watch, boolean hidden) {
        float d = state.density;
        float[] o = origin(state.width, state.height, d);
        if (o == null) return;
        float left = o[0];
        float top = o[1];
        float chip = CHIP * d;
        float pad = PAD * d;

        TileIcons.Painter.FILL.setColor(TileIcons.Painter.STRIP_COLOR);
        TileIcons.Painter.RECT.set(left, top, left + STRIP_W * d, top + STRIP_H * d);
        c.drawRoundRect(TileIcons.Painter.RECT, 0.3f * chip, 0.3f * chip, TileIcons.Painter.FILL);

        float x = left + pad;
        float y = top + pad;
        TileIcons.Painter.chip(c, x, y, chip, watch ? TileIcons.Painter.WATCH_COLOR : TileIcons.Painter.OFF_COLOR);
        TileIcons.Painter.bookmark(c, x, y, chip, TileIcons.Painter.ON_ICON, watch);

        x += chip + GAP * d;
        TileIcons.Painter.chip(c, x, y, chip, hidden ? TileIcons.Painter.HIDDEN_COLOR : TileIcons.Painter.OFF_COLOR);
        TileIcons.Painter.eyeSlash(c, x, y, chip, hidden ? TileIcons.Painter.ON_ICON : TileIcons.Painter.OFF_ICON);
    }

    /** Which button is at (x, y) in tile-local px. */
    static int hit(TileIcons.TileState state, float x, float y) {
        if (!Settings.tileButtons()) return NONE;
        float d = state.density;
        float[] o = origin(state.width, state.height, d);
        if (o == null) return NONE;
        float slack = TOUCH_SLACK * d;
        float left = o[0];
        float top = o[1];
        float right = left + STRIP_W * d;
        float bottom = top + STRIP_H * d;
        if (x < left - slack || x > right + slack || y < top - slack || y > bottom + slack) return NONE;
        return x < (left + right) / 2f ? WATCH : HIDE;
    }

    /**
     * kotlin.jvm.functions.Function1<MotionEvent, Boolean> for PointerInteropFilter.onTouchEvent.
     * ACTION_DOWN on a button claims the gesture; ACTION_UP on the same button (without scrolling) toggles the list.
     */
    static final class TouchHandler implements InvocationHandler {
        private final TileIcons.TileState state;
        private int pressed = NONE;
        private float downX;
        private float downY;
        private boolean moved;

        TouchHandler(TileIcons.TileState state) {
            this.state = state;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("invoke".equals(name) && args != null && args.length == 1) {
                return onTouch(args[0]);
            }
            if ("equals".equals(name)) return args != null && proxy == args[0];
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("toString".equals(name)) return "PVLangTileButtons(" + state.titleId + ")";
            return null;
        }

        private Boolean onTouch(Object arg) {
            try {
                if (!(arg instanceof MotionEvent)) return Boolean.FALSE;
                MotionEvent event = (MotionEvent) arg;
                float x = event.getX();
                float y = event.getY();
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        pressed = hit(state, x, y);
                        downX = x;
                        downY = y;
                        moved = false;
                        return pressed != NONE;
                    case MotionEvent.ACTION_MOVE:
                        float slop = MOVE_SLOP * state.density;
                        if (Math.abs(x - downX) > slop || Math.abs(y - downY) > slop) moved = true;
                        return pressed != NONE;
                    case MotionEvent.ACTION_UP:
                        int button = pressed;
                        pressed = NONE;
                        if (button != NONE && !moved && hit(state, x, y) == button) {
                            click(button);
                        }
                        return button != NONE;
                    case MotionEvent.ACTION_CANCEL:
                        boolean was = pressed != NONE;
                        pressed = NONE;
                        return was;
                    default:
                        return pressed != NONE;
                }
            } catch (Throwable t) {
                Log.e(TAG, "tile touch", t);
                pressed = NONE;
                return Boolean.FALSE;
            }
        }

        private void click(int button) {
            final String list = button == WATCH ? UserLists.WATCH : UserLists.HIDDEN;
            final String id = state.titleId;
            // Outside the pointer event dispatch – the change triggers a redraw.
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    UserLists.toggleWithToast(list, id, null);
                } catch (Throwable t) {
                    Log.e(TAG, "tile button", t);
                }
            });
        }
    }
}
