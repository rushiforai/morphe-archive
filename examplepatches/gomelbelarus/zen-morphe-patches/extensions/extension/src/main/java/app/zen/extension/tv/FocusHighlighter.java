package app.zen.extension.tv;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

/**
 * Рамка вокруг элемента в фокусе. Рисуется в оверлее корневого view окна, поэтому видна поверх
 * любых карточек, даже если у самих элементов нет состояния «в фокусе».
 *
 * Для Compose используется View.getFocusedRect(): AndroidComposeView возвращает в нём границы
 * элемента Compose, который сейчас в фокусе.
 */
final class FocusHighlighter extends Drawable implements
        ViewTreeObserver.OnGlobalFocusChangeListener,
        ViewTreeObserver.OnPreDrawListener,
        ViewTreeObserver.OnTouchModeChangeListener {

    private final View root;
    private final float density;
    private final Paint outer = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint inner = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect target = new Rect();
    private final Rect tmp = new Rect();
    private final Rect visible = new Rect();
    private final RectF draw = new RectF();
    private final int[] loc = new int[2];
    private final int[] rootLoc = new int[2];
    private boolean shown;
    /** Радиус скругления рамки: повторяет форму элемента (у «таблеток» — половина высоты). */
    private float radius;
    private float drawnRadius = -1;
    private final android.graphics.Outline outline = new android.graphics.Outline();

    static void attach(View decor) {
        if (!(decor instanceof ViewGroup)) return;
        FocusHighlighter h = new FocusHighlighter(decor);
        ((ViewGroup) decor).getOverlay().add(h);
        ViewTreeObserver vto = decor.getViewTreeObserver();
        vto.addOnGlobalFocusChangeListener(h);
        vto.addOnPreDrawListener(h);
        vto.addOnTouchModeChangeListener(h);
        h.update();
    }

    private FocusHighlighter(View root) {
        this.root = root;
        density = root.getResources().getDisplayMetrics().density;
        outer.setStyle(Paint.Style.STROKE);
        outer.setStrokeWidth(3.5f * density);
        outer.setColor(0xFF2F7BFF);
        inner.setStyle(Paint.Style.STROKE);
        inner.setStrokeWidth(1.5f * density);
        inner.setColor(0xFFFFFFFF);
    }

    /** Пересчитывает рамку; вызывается перед каждой отрисовкой окна и после нажатий пульта. */
    void update() {
        boolean show = compute();
        if (show != shown || (show && (!target.equals(getBounds()) || radius != drawnRadius))) {
            shown = show;
            drawnRadius = radius;
            if (show) setBounds(target);
            invalidateSelf();
            root.invalidate();
        }
    }

    private boolean compute() {
        if (root.isInTouchMode()) return false;
        // В открытом плеере рамка не нужна: управление — панелью плеера (иначе рамка висит поверх видео).
        if (TvPlayer.isPlayerModeCached(root)) return false;
        if (VirtualFocus.rect(root, tmp)) {
            // Элемент Compose, выбранный «виртуальным фокусом» (строка новостей, рубрика, кнопка в карточке).
            radius = shapeRadius(null, tmp.width(), tmp.height());
            int pad = Math.round(3 * density);
            tmp.inset(-pad, -pad);
            radius += pad;
            target.set(tmp);
            return true;
        }
        View f = root.findFocus();
        if (f == null || f == root || !f.isShown() || f.getWidth() == 0) return false;
        if (f instanceof SideRail) return false; // столбец вкладок рисует рамку сам

        if (f instanceof TextView) f.getDrawingRect(tmp); else f.getFocusedRect(tmp);
        tmp.offset(-f.getScrollX(), -f.getScrollY());
        f.getLocationInWindow(loc);
        root.getLocationInWindow(rootLoc);
        tmp.offset(loc[0] - rootLoc[0], loc[1] - rootLoc[1]);

        // Видимая часть view (без того, что ушло за край списка).
        if (!f.getGlobalVisibleRect(visible)) return false;
        visible.offset(-rootLoc[0], -rootLoc[1]);
        if (!tmp.intersect(visible)) return false;

        // Рамка вокруг всего экрана не нужна, если в фокусе контейнер (список, экран Compose без выбранного
        // элемента, видео). Карточка больше экрана (лента на широком телевизоре) рамку получает.
        if (tmp.width() >= root.getWidth() * 0.95f && tmp.height() >= root.getHeight() * 0.75f && isContainer(f)) return false;

        boolean whole = tmp.width() >= f.getWidth() - 2 && tmp.height() >= f.getHeight() - 2;
        radius = shapeRadius(whole ? f : null, tmp.width(), tmp.height());
        int pad = Math.round(3 * density);
        tmp.inset(-pad, -pad);
        radius += pad;
        target.set(tmp);
        return true;
    }

    /**
     * Скругление элемента: из контура view (Outline) или фона (GradientDrawable); если формы не узнать
     * (Compose, касание-only элементы) — невысокие широкие элементы считаются «таблетками», как кнопки «Дзена».
     */
    private float shapeRadius(View v, int w, int h) {
        float r = -1;
        if (v != null) {
            try {
                android.view.ViewOutlineProvider p = v.getOutlineProvider();
                if (p != null && v.getWidth() > 0) {
                    outline.setEmpty();
                    p.getOutline(v, outline);
                    float or = outline.getRadius();
                    if (or > 0) r = or;
                }
            } catch (Throwable ignored) {
            }
            if (r < 0 && v.getBackground() instanceof android.graphics.drawable.GradientDrawable) {
                try {
                    float gr = ((android.graphics.drawable.GradientDrawable) v.getBackground()).getCornerRadius();
                    if (gr > 0) r = gr;
                } catch (Throwable ignored) {
                }
            }
        }
        if (r < 0) {
            boolean pill = h <= 64 * density && w >= h * 1.6f;
            r = pill ? h / 2f : 10 * density;
        }
        return Math.min(r, Math.min(w, h) / 2f);
    }

    private static final java.util.Map<Class<?>, Boolean> CONTAINERS = new java.util.WeakHashMap<>();

    /** Списки, прокручиваемые контейнеры, видео и корневой view Compose (у него свой getFocusedRect). */
    private static boolean isContainer(View f) {
        if (f instanceof android.view.SurfaceView || f instanceof android.view.TextureView) return true;
        if (f.canScrollVertically(1) || f.canScrollVertically(-1)) return true;
        Class<?> cls = f.getClass();
        Boolean cached = CONTAINERS.get(cls);
        if (cached != null) return cached;
        boolean r = ListFocus.isRecycler(cls) || f instanceof android.widget.AbsListView
                || f instanceof android.widget.ScrollView || f instanceof android.webkit.WebView;
        if (!r) {
            for (Class<?> c = cls; c != null && c != View.class && !r; c = c.getSuperclass()) {
                try {
                    c.getDeclaredMethod("getFocusedRect", Rect.class);
                    r = true;
                } catch (Throwable ignored) {
                }
            }
        }
        CONTAINERS.put(cls, r);
        return r;
    }

    @Override public void draw(Canvas canvas) {
        if (!shown) return;
        float r = Math.max(4 * density, radius);
        float o = outer.getStrokeWidth() / 2;
        draw.set(getBounds());
        draw.inset(o, o);
        canvas.drawRoundRect(draw, r, r, outer);
        float i = outer.getStrokeWidth() + inner.getStrokeWidth() / 2 - o;
        draw.inset(i, i);
        canvas.drawRoundRect(draw, r - i, r - i, inner);
    }

    @Override public void onGlobalFocusChanged(View oldFocus, View newFocus) { update(); }
    @Override public boolean onPreDraw() { update(); return true; }
    @Override public void onTouchModeChanged(boolean isInTouchMode) { update(); }

    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter colorFilter) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
