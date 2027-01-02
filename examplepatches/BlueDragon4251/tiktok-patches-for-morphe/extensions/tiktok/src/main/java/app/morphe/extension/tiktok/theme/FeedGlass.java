package app.morphe.extension.tiktok.theme;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import java.lang.ref.WeakReference;

/** The feed ends above the tabs. Continue its edge colours behind both
 * navigation rows without resizing the video, moving hit targets or blurring glyphs. */
final class FeedGlass {
    final Pane tabs = new Pane(false);
    private final Pane bottom = new Pane(true);
    private final Rect bounds = new Rect();
    private final Rect pageBounds = new Rect();
    private final int[] colours = new int[8];
    private WeakReference<View> inset, player, sampledCell, scheduledBar, feedTab;
    private Bitmap edge;
    private long nextCheck, nextSample;
    private int surface, divider, generation;
    private boolean active, pending;
    private final Runnable tick = () -> {
        View bar = scheduledBar == null ? null : scheduledBar.get();
        scheduledBar = null;
        if (active && bar != null && bar.isAttachedToWindow() && bar.hasWindowFocus()
                && bar.isShown()) bar.invalidate();
    };

    // Surface playback doesn't invalidate the view tree. Keep exactly one
    // wakeup, even when the player attaches late or the first copy fails.
    private void schedule(View bar, long now) {
        if (scheduledBar != null || !bar.hasWindowFocus() || !bar.isAttachedToWindow()) return;
        if (bar.postDelayed(tick, Math.max(500L, nextSample - now))) scheduledBar = new WeakReference<>(bar);
    }

    boolean update(View bar, ThemeNavigation palette) {
        long now = SystemClock.uptimeMillis();
        if (!bar.isShown() || bar.getId() != ThemeNavigation.BOTTOM) {
            stop();
            return false;
        }
        View previous = player == null ? null : player.get();
        if (now < nextCheck && (now < nextSample || !bar.hasWindowFocus())
                && surface == palette.surface && divider == palette.divider
                && active && previous != null && previous.isShown() && previous.getGlobalVisibleRect(bounds)
                && (sampledCell == null || majority(sampledCell.get()))) {
            schedule(bar, now);
            return true;
        }
        nextCheck = now + 200;
        WeakReference<View> previousCell = sampledCell;
        View current = visiblePlayer(bar);
        if (current == null) {
            stop();
            return false;
        }
        // A renderer can be reparented to another page while a copy is pending.
        if (!active || previous != current || previousCell != sampledCell
                || surface != palette.surface || divider != palette.divider) {
            generation++;
            nextSample = 0;
            active = true;
            surface = palette.surface;
            divider = palette.divider;
            player = new WeakReference<>(current);
            shade(null);
        }
        View gap = bar.getRootView().findViewById(0x7f0a23f8); // j4h, no controls
        if (gap != null && (!gap.isShown() || gap.getWidth() != bar.getWidth()
                || gap.getHeight() <= 0 || gap.getHeight() >= bar.getRootView().getHeight() / 8
                || gap.getBottom() != bar.getRootView().getHeight())) gap = null;
        if ((inset == null ? null : inset.get()) != gap) {
            removeInset();
            if (gap != null) {
                inset = new WeakReference<>(gap);
                gap.getOverlay().add(bottom);
            }
        }
        if (gap != null) bottom.setBounds(0, 0, gap.getWidth(), gap.getHeight());
        if (!pending && now >= nextSample && bar.hasWindowFocus() && Build.VERSION.SDK_INT >= 26) {
            nextSample = now + 480;
            if (current instanceof SurfaceView || current instanceof TextureView) sample(current);
        }
        schedule(bar, now);
        return true;
    }

    View feedHost() {
        return active && feedTab != null ? feedTab.get() : null;
    }

    private View wrapper(View tab, View view) {
        if (feedTab == null || feedTab.get() != tab) feedTab = new WeakReference<>(tab);
        return view;
    }

    // Both tabs can stay attached. Check only the visible tab roots, so switching
    // back from Inbox needs neither a timer nor a scan of all retained pages.
    private View feed(ViewGroup host) {
        View container = host.findViewById(0x7f0a800e);
        ViewGroup tabs = container instanceof ViewGroup ? (ViewGroup) container : host;
        for (int i = 0; i < tabs.getChildCount(); i++) {
            View tab = tabs.getChildAt(i);
            if (tab.getVisibility() != View.VISIBLE || tab.getAlpha() == 0f) continue;
            if (tab.getId() == 0x7f0a2ded) return wrapper(tab, tab.findViewById(0x7f0a9a2c));
            if (tab.getId() == 0x7f0a9a2c || tab.getId() == 0x7f0a9a26) return wrapper(tabs, tab);
            if (!(tab instanceof ViewGroup)) continue;
            ViewGroup group = (ViewGroup) tab;
            for (int j = 0; j < group.getChildCount(); j++) {
                View child = group.getChildAt(j);
                if (child.getId() == 0x7f0a9a26) return wrapper(tab, child);
            }
        }
        return null;
    }

    private boolean majority(View cell) {
        return cell != null && cell.isShown() && cell.getAlpha() > 0f && cell.getGlobalVisibleRect(bounds)
                && bounds.intersect(pageBounds)
                && bounds.height() > cell.getHeight() / 2 && bounds.width() >= cell.getWidth() * .95f;
    }

    // A verified vertical feed gets the neutral lens even on LIVE or while
    // swapping players. Sample colours only inside the dominant video cell.
    private View visiblePlayer(View bar) {
        if (!(bar.getParent() instanceof ViewGroup) || !bar.getGlobalVisibleRect(bounds)) return null;
        ViewGroup host = (ViewGroup) bar.getParent();
        if (host.getId() != 0x7f0a4c43) return null;
        int top = bounds.top;
        View wrapper = feed(host);
        if (wrapper == null || !wrapper.isShown() || wrapper.getAlpha() == 0f) return null;
        View pager = wrapper.findViewById(0x7f0a9b0f);
        // The Friends wrapper extends *behind* the tabs. Its pager ends above them.
        if (!(pager instanceof ViewGroup) || !pager.isShown() || pager.getAlpha() == 0f
                || !pager.getGlobalVisibleRect(pageBounds) || Math.abs(pageBounds.bottom - top) > 3
                || pageBounds.width() < bar.getWidth() * .95f) return null;
        ViewGroup pages = (ViewGroup) pager;
        for (int i = 0; i < pages.getChildCount(); i++) {
            View cell = pages.getChildAt(i);
            if (cell.getId() != 0x7f0a9a4f || !majority(cell)
                    || cell.findViewById(0x7f0a8843) == null) continue;
            View slot = cell.findViewById(0x7f0a5c76);
            if (!(slot instanceof ViewGroup) || !slot.isShown() || slot.getAlpha() == 0f
                    || !slot.getGlobalVisibleRect(bounds) || !bounds.intersect(pageBounds)) continue;
            View source = renderer((ViewGroup) slot, 3);
            if (sampledCell == null || sampledCell.get() != cell) sampledCell = new WeakReference<>(cell);
            return source == null ? slot : source;
        }
        sampledCell = null;
        View viewport = wrapper.getId() == 0x7f0a9a26 ? pager : wrapper;
        return viewport.getParent() instanceof View && ((View) viewport.getParent()).getId() == 0x7f0a9b12
                ? pager : null;
    }

    private View renderer(ViewGroup slot, int depth) {
        for (int i = 0; i < slot.getChildCount(); i++) {
            View child = slot.getChildAt(i);
            if (!child.isShown() || child.getAlpha() == 0f || !child.getGlobalVisibleRect(bounds)
                    || (!pageBounds.isEmpty() && !bounds.intersect(pageBounds))) continue;
            if (child instanceof SurfaceView || child instanceof TextureView) return child;
            if (depth > 1 && child instanceof ViewGroup) {
                View source = renderer((ViewGroup) child, depth - 1);
                if (source != null) return source;
            }
        }
        return null;
    }

    // Scale directly to a tiny grid. A crop in view coordinates can fall
    // entirely outside a lower-resolution video buffer. Use only its bottom
    // two rows, then clear the grid. Never sample a Window or any UI layer.
    private void sample(View source) {
        if (source.getRootView().getLayoutParams() instanceof WindowManager.LayoutParams
                && (((WindowManager.LayoutParams) source.getRootView().getLayoutParams()).flags
                    & WindowManager.LayoutParams.FLAG_SECURE) != 0) return;
        try {
            if (edge == null) edge = Bitmap.createBitmap(colours.length, 12, Bitmap.Config.ARGB_8888);
            if (source instanceof TextureView) {
                TextureView texture = (TextureView) source;
                if (texture.isAvailable() && texture.getBitmap(edge) != null) shade(edge);
                return;
            }
            SurfaceView video = (SurfaceView) source;
            if (!video.getHolder().getSurface().isValid() || video.getHandler() == null) return;
            int request = generation;
            pending = true;
            PixelCopy.request(video.getHolder().getSurface(), edge, result -> {
                pending = false;
                try {
                    if (!active || request != generation || !source.isShown()
                            || sampledCell == null || !majority(sampledCell.get())) return;
                    if (result == PixelCopy.SUCCESS) shade(edge);
                    else {
                        shade(null);
                        nextSample = SystemClock.uptimeMillis() + 1500;
                    }
                } catch (RuntimeException | LinkageError unavailable) {
                    nextSample = SystemClock.uptimeMillis() + 1500;
                } finally {
                    edge.eraseColor(Color.TRANSPARENT);
                }
            }, source.getHandler());
        } catch (RuntimeException | LinkageError unavailable) {
            pending = false;
            nextSample = SystemClock.uptimeMillis() + 1500;
        } finally {
            if (!pending && edge != null) edge.eraseColor(Color.TRANSPARENT);
        }
    }

    private void shade(Bitmap sample) {
        int base = surface | Color.BLACK;
        int last = base;
        boolean changed = false;
        for (int i = 0; i < colours.length; i++) {
            int ambient = base;
            if (sample != null) {
                int y = sample.getHeight() - 1;
                int pair = mix(sample.getPixel(i, y - 1), sample.getPixel(i, y), 128);
                ambient = i == 0 ? pair : mix(last, pair, 155);
                last = pair;
            }
            int width = colours.length - 1;
            int reflection = Math.abs(width - i * 2);
            // Cap brightness shifts from white frames while keeping coloured
            // reflections on dark scenes. Inactive captions use a muted ink.
            int delta = Math.abs(luma(base) - luma(ambient));
            int tinted = mix(base, ambient, Math.min(118, 35 * 255 / Math.max(1, delta)));
            int value = mix(tinted, divider, 6 + reflection * 5);
            if (sample == null) {
                // A protected or not-yet-attached video provides no colours.
                // Let the theme show through frosted, neutral reflections.
                int glint = i == 1 || i == 6 ? 42 : (i == 0 || i == 7 ? 27 : 8);
                value = mix(value, Color.GRAY, glint);
            }
            changed |= colours[i] != value;
            colours[i] = value;
        }
        if (changed) {
            tabs.refresh();
            bottom.refresh();
        }
    }

    private static int luma(int colour) {
        return (54 * Color.red(colour) + 183 * Color.green(colour) + 19 * Color.blue(colour)) >> 8;
    }

    private static int mix(int from, int to, int amount) {
        return ThemeEngine.compositeOver((to & 0x00ffffff) | (amount << 24), from);
    }

    void stop() {
        if (!active) return;
        active = false;
        View bar = scheduledBar == null ? null : scheduledBar.get();
        if (bar != null) bar.removeCallbacks(tick);
        scheduledBar = null;
        generation++;
        nextCheck = 0;
        player = sampledCell = feedTab = null;
        removeInset();
    }

    private void removeInset() {
        View view = inset == null ? null : inset.get();
        if (view != null) view.getOverlay().remove(bottom);
        inset = null;
    }

    final class Pane extends Drawable {
        final boolean lower;
        final Paint paint = new Paint();
        final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF lens = new RectF();
        float radius;
        Pane(boolean lower) { this.lower = lower; }
        @Override protected void onBoundsChange(Rect b) { refresh(); }
        void refresh() {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            paint.setShader(new LinearGradient(0, 0, b.width(), 0, colours, null, Shader.TileMode.CLAMP));
            int base = surface & 0x00ffffff;
            if (lower) {
                light.setShader(new LinearGradient(0, 0, 0, b.height(), base | 0x50000000,
                        base | 0xb0000000, Shader.TileMode.CLAMP));
            } else {
                // The glass is part of the background: do not blur the four
                // glyphs, the create button, text or the video scrubber.
                float h = b.height(), w = b.width();
                lens.set(w * .012f, h * .035f, w * .988f, h * .98f);
                radius = Math.min(h * .42f, w * .055f);
                light.setShader(new LinearGradient(0, lens.top, 0, lens.bottom,
                        new int[]{0x38ffffff, 0x12ffffff, 0x04ffffff, base | 0x40000000, 0x12ffffff},
                        new float[]{0f, .10f, .39f, .82f, 1f}, Shader.TileMode.CLAMP));
                rim.setStyle(Paint.Style.STROKE);
                rim.setStrokeWidth(Math.max(1f, h * .016f));
                rim.setShader(new LinearGradient(0, 0, w, h,
                        new int[]{0x93ffffff, 0x24ffffff, 0x54ffffff, 0x1dffffff, 0x8cffffff},
                        null, Shader.TileMode.CLAMP));
            }
            invalidateSelf();
        }
        @Override public void draw(Canvas canvas) {
            canvas.drawRect(getBounds(), paint);
            if (lower) canvas.drawRect(getBounds(), light);
            else {
                canvas.drawRoundRect(lens, radius, radius, light);
                canvas.drawRoundRect(lens, radius, radius, rim);
            }
        }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); light.setAlpha(alpha); rim.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
