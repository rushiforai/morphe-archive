package app.morphe.extension.tiktok.interaction;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;
import app.morphe.extension.tiktok.feed.SeeThroughStatusBar;

/** Small per-video color samples painted inside the ORIGINAL tabs, never an Activity overlay. */
public final class NativeVideoAmbient {
    private static final Map<View, State> STATES = new WeakHashMap<>();
    private static final Map<View, Cover> COVERS = new WeakHashMap<>();
    private static long revision;
    private static final long HOLD_MS = 300, FADE_MS = 180;
    private static final class Cover {
        final String aid;
        final Bitmap bitmap;
        final int[] colors;
        Cover(String aid, Bitmap bitmap) {
            this.aid = aid; this.bitmap = bitmap; colors = bitmap == null ? null : sample(bitmap);
        }
    }
    private NativeVideoAmbient() { }
    private static final class State {
        WeakReference<View> cell = new WeakReference<>(null);
        WeakReference<View> source = new WeakReference<>(null);
        int[] colors;
        Bitmap cover;
        Cover cached;
        int width, height;
        final Paint color = new Paint(), shade = new Paint();
        final Paint image = new Paint(Paint.FILTER_BITMAP_FLAG);
        final Rect strip = new Rect();
        final Rect destination = new Rect();
        final Rect picture = new Rect();
        final Rect visible = new Rect();
        final Rect lastVisible = new Rect();
        final int[] rootAt = new int[2], barAt = new int[2];
        boolean dirty = true;
        long version, paintedVersion = -1, fadeStart;
        long geometryChangedAt;
        boolean handoffPending;
        Bitmap current, previous;
        final Paint blend = new Paint(Paint.FILTER_BITMAP_FLAG);
    }
    private static View cell(View source) {
        View cell = SeeThroughStatusBar.findCellRoot(source);
        if (cell != null) {
            try {
                if ("view_rootview".equals(cell.getResources().getResourceEntryName(cell.getId()))) return cell;
            } catch (android.content.res.Resources.NotFoundException ignored) { }
        }
        // Never identify unrelated videos by the shared Activity-content fallback.
        return source;
    }
    public static void cover(View area, Bitmap bitmap) {
        cover(area, bitmap, null);
    }
    /** A cell may be recycled before its previous bitmap callback returns. UI thread only. */
    public static void expect(View area, String aid) {
        View cell = cell(area);
        Cover previous = COVERS.get(cell);
        if (previous == null || !java.util.Objects.equals(previous.aid, aid)) {
            COVERS.put(cell, new Cover(aid, null));
            refresh(cell);
        }
    }
    public static Bitmap cached(View area, String aid) {
        Cover cover = COVERS.get(cell(area));
        return cover != null && java.util.Objects.equals(cover.aid, aid) ? cover.bitmap : null;
    }
    public static boolean cover(View area, Bitmap bitmap, String aid) {
        if (bitmap == null || bitmap.isRecycled()) return false;
        View cell = cell(area);
        Cover previous = COVERS.get(cell);
        if (aid != null && (previous == null || !aid.equals(previous.aid))) return false;
        Cover cover = new Cover(aid, bitmap);
        COVERS.put(cell, cover);
        refresh(cell);
        return true;
    }
    private static void refresh(View cell) {
        for (Map.Entry<View, State> entry : STATES.entrySet()) {
            State state = entry.getValue();
            if (state.cell.get() == cell) {
                apply(state, COVERS.get(cell));
                entry.getKey().invalidate();
            }
        }
    }
    private static void apply(State state, Cover cover) {
        state.cached = cover;
        state.colors = cover == null ? null : cover.colors;
        state.cover = cover == null ? null : cover.bitmap;
        state.dirty = true;
        state.version = ++revision;
    }
    public static void select(View bar, View source) {
        State state = STATES.computeIfAbsent(bar, unused -> new State());
        View cell = cell(source);
        Cover cover = COVERS.get(cell);
        if (state.cell.get() != cell || state.cached != cover) {
            state.cell = new WeakReference<>(cell);
            apply(state, cover);
            bar.invalidate();
        }
        if (state.source.get() != source) {
            state.source = new WeakReference<>(source);
            state.lastVisible.setEmpty();
            state.geometryChangedAt = SystemClock.uptimeMillis();
        }
    }
    public static boolean frame(View bar, View source, Bitmap bitmap) {
        select(bar, source);
        return update(bar, STATES.get(bar), sample(bitmap));
    }
    private static boolean update(View bar, State state, int[] colors) {
        if (Arrays.equals(state.colors, colors)) return false;
        state.colors = colors; state.dirty = true;
        state.version = ++revision;
        bar.invalidate();
        return true;
    }
    public static boolean hasColors(View bar) { State state = STATES.get(bar); return state != null && state.colors != null; }
    /** LIVE surfaces have no adaption-cover callback. Ticket invalidates on source/post changes. */
    public static Object fallbackTicket(View bar, View source) {
        State state = STATES.get(bar);
        return state != null && state.source.get() == source && state.colors == null
                ? (state.cached == null ? state : state.cached) : null;
    }
    /** Use the LIVE cell's already loaded poster, including after it has been hidden. */
    public static Bitmap nativePoster(View source) {
        View root = cell(source);
        if (root == source && source.getParent() instanceof View) root = (View)source.getParent();
        java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>(); queue.add(root);
        ImageView best = null; long area = 0; int visited = 0;
        while (!queue.isEmpty() && visited++ < 800) {
            View view = queue.removeFirst();
            if (view instanceof ImageView) {
                ImageView image = (ImageView)view;
                android.graphics.drawable.Drawable drawable = image.getDrawable();
                if (drawable == null || drawable instanceof android.graphics.drawable.ColorDrawable) continue;
                int width = image.getWidth(), height = image.getHeight();
                if (width <= 0 || height <= 0) continue;
                long size = (long)width*height;
                if (width >= source.getWidth()/2 && height >= source.getHeight()/2 && size > area) {
                    best = image; area = size;
                }
            } else if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup)view;
                for (int i=0;i<group.getChildCount();i++) queue.add(group.getChildAt(i));
            }
        }
        if (best == null) return null;
        android.graphics.drawable.Drawable drawable = best.getDrawable();
        Rect bounds = drawable.copyBounds();
        Bitmap poster = Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(poster);
            canvas.scale(64f/best.getWidth(),64f/best.getHeight());
            drawable.setBounds(0,0,best.getWidth(),best.getHeight()); drawable.draw(canvas);
            for (int y=8;y<64;y+=16) for (int x=8;x<64;x+=16)
                if (Color.alpha(poster.getPixel(x,y)) > 0) return poster;
        } catch (RuntimeException ignored) {
            // A hardware-only drawable can use the bounded Surface fallback instead.
        } finally { drawable.setBounds(bounds); }
        poster.recycle(); return null;
    }
    public static boolean fallback(View bar, View source, Object ticket, Bitmap edge) {
        State state = STATES.get(bar);
        if (ticket == null || state == null || state.source.get() != source
                || state.cell.get() != cell(source) || state.colors != null
                || ticket != (state.cached == null ? state : state.cached)) return false;
        state.cover = NativeVideoBackground.blur(edge);
        state.colors = sample(state.cover); state.dirty = true;
        state.version = ++revision;
        bar.invalidate();
        return true;
    }
    public static void forget(View area) {
        View cell = cell(area); COVERS.remove(cell);
        for (Map.Entry<View, State> entry : STATES.entrySet()) if (entry.getValue().cell.get() == cell) {
            apply(entry.getValue(), null); entry.getKey().invalidate();
        }
    }
    /** At most 96 sampled pixels; no full-frame blur, readback or shader allocation in draw. */
    static int[] sample(Bitmap bitmap) {
        int width = bitmap.getWidth(), height = bitmap.getHeight();
        int[] result = new int[3];
        for (int band = 0; band < 3; band++) {
            long red = 0, green = 0, blue = 0;
            for (int y = 0; y < 4; y++) for (int x = 0; x < 8; x++) {
                int px = Math.min(width-1, (band*width*8 + x*width + width/2)/24);
                int py = Math.min(height-1, height*2/3 + y*Math.max(1, height/12));
                int color = bitmap.getPixel(px, py);
                red += Color.red(color); green += Color.green(color); blue += Color.blue(color);
            }
            result[band] = Color.rgb((int)(red/32), (int)(green/32), (int)(blue/32));
        }
        return result;
    }
    /** Only a picture touching the bar (or within 8dp) may extend its colors below it. */
    public static boolean reachesBar(View bar, View source) {
        if (source == null || !source.isShown() || source.getRootView() != bar.getRootView()) return false;
        State state = STATES.computeIfAbsent(bar, unused -> new State());
        if (!source.getGlobalVisibleRect(state.visible)) return false;
        bar.getLocationOnScreen(state.barAt);
        source.getRootView().getLocationOnScreen(state.rootAt);
        int tolerance = Math.round(8 * bar.getResources().getDisplayMetrics().density);
        return state.visible.top <= state.rootAt[1] + 1
                && state.visible.bottom >= state.barAt[1] - tolerance
                && state.visible.top < state.barAt[1] + bar.getHeight()
                && state.visible.right > state.barAt[0]
                && state.visible.left < state.barAt[0] + bar.getWidth();
    }
    public static void draw(View bar, Canvas canvas) {
        State state = STATES.get(bar);
        View source = state == null ? null : state.source.get();
        if (state == null || state.colors == null || source == null || !source.isShown()
                || source.getRootView() != bar.getRootView() || bar.getWidth() <= 0 || bar.getHeight() <= 0) return;
        if (!reachesBar(bar, source)) return;
        // reachesBar already measured the CLIPPED visible picture in screen coordinates.
        // The larger raw player bounds can extend behind an opaque native footer; using
        // them here wrongly skips ambient fill even though no video pixels are visible.
        state.picture.set(state.visible);
        state.picture.offset(-state.barAt[0], -state.barAt[1]);
        if (state.picture.contains(0, 0, bar.getWidth(), bar.getHeight())) return;
        int save = canvas.save();
        // Leave every pixel already covered by the playing picture untouched.
        if (android.os.Build.VERSION.SDK_INT >= 26) canvas.clipOutRect(state.picture);
        else canvas.clipRect(state.picture, android.graphics.Region.Op.DIFFERENCE);
        drawStrip(bar, canvas, state);
        canvas.restoreToCount(save);
    }
    private static void drawStrip(View bar, Canvas canvas, State state) {
        if (state.dirty || state.width != bar.getWidth() || state.height != bar.getHeight()) {
            state.width = bar.getWidth(); state.height = bar.getHeight();
            state.destination.set(0, 0, state.width, state.height);
            state.color.setShader(new LinearGradient(0, 0, state.width, 0, state.colors, null, Shader.TileMode.CLAMP));
            state.shade.setShader(new LinearGradient(0, 0, 0, state.height, 0x11000000, 0x77000000, Shader.TileMode.CLAMP));
            state.dirty = false;
        }
        if (state.cover != null && !state.cover.isRecycled()) {
            // Extend the already softened lower part of the current native cover.
            // Reuse its tiny bitmap; no screenshot, allocation or CPU blur per draw.
            state.strip.set(0, state.cover.getHeight()*2/3, state.cover.getWidth(), state.cover.getHeight());
            canvas.drawBitmap(state.cover, state.strip, state.destination, state.image);
        } else canvas.drawRect(0, 0, state.width, state.height, state.color);
        canvas.drawRect(0, 0, state.width, state.height, state.shade);
    }
    /** Native content can arrive between two Compose display-list recordings. */
    public static long version(View bar) {
        State state = STATES.get(bar);
        return state == null ? 0 : state.version;
    }
    public static boolean needsFrame(View bar) {
        State state = STATES.get(bar);
        return state != null && (state.previous != null || state.handoffPending);
    }
    private static void blend(State state, Canvas canvas, Rect destination, long now) {
        float progress = Math.min(1f, Math.max(0f, (now - state.fadeStart) / (float) FADE_MS));
        if (state.previous != null) {
            state.blend.setAlpha(255);
            canvas.drawBitmap(state.previous, null, destination, state.blend);
        }
        if (state.current != null) {
            state.blend.setAlpha(state.previous == null ? 255 : Math.round(255 * progress));
            canvas.drawBitmap(state.current, null, destination, state.blend);
        } else if (state.previous != null) {
            // Fade to the actual native black footer, rather than exposing it for one frame.
            state.blend.setColor(Color.BLACK);
            state.blend.setAlpha(Math.round(255 * progress));
            canvas.drawRect(destination, state.blend);
        }
        state.blend.setAlpha(255);
    }
    /** Hold until the next full-height source is ready; clear a confirmed settled gap.
     * No video readback, blur, or bitmap allocation occurs on animation frames.
     */
    public static void drawSmooth(View bar, Canvas canvas) {
        State state = STATES.get(bar);
        if (state == null || bar.getWidth() <= 0 || bar.getHeight() <= 0) return;
        long now = SystemClock.uptimeMillis();
        View source = state.source.get();
        boolean touching = reachesBar(bar, source);
        boolean visible = source != null && source.isShown() && source.getGlobalVisibleRect(state.visible);
        if (!visible) state.visible.setEmpty();
        if (!state.lastVisible.equals(state.visible)) {
            state.lastVisible.set(state.visible);
            state.geometryChangedAt = now;
        }
        boolean ready = state.colors != null && touching;
        // Missing cover != a black background. A delayed callback must never make
        // a full-height new video fade through black. Only a stable, distant picture
        // (or a removed player) confirms an actual empty footer. Moving pager bounds
        // restart this deadline instead of expiring in the middle of a swipe.
        boolean expired = !ready && !touching && now - state.geometryChangedAt >= HOLD_MS;
        state.handoffPending = !ready && !touching && !expired && state.current != null;
        if (ready && (state.paintedVersion != state.version || state.current == null)
                || expired && state.current != null) {
            Bitmap before = null;
            Rect strip = new Rect(0, 0, 96, 24);
            if (state.current != null || state.previous != null) {
                before = Bitmap.createBitmap(96, 24, Bitmap.Config.ARGB_8888);
                blend(state, new Canvas(before), strip, now);
            }
            Bitmap next = null;
            if (ready) {
                next = Bitmap.createBitmap(96, 24, Bitmap.Config.ARGB_8888);
                Canvas target = new Canvas(next);
                target.scale(96f / bar.getWidth(), 24f / bar.getHeight());
                // Cache a complete strip. A transient incoming player's rectangle must
                // not punch transparent holes into the retained presentation buffer.
                drawStrip(bar, target, state);
            }
            // RenderThread may still reference old strips; leave their reclamation to GC.
            state.previous = before; state.current = next;
            state.fadeStart = now; state.paintedVersion = state.version;
        }
        state.destination.set(0, 0, bar.getWidth(), bar.getHeight());
        int save = canvas.save();
        if (ready && source != null && source.getGlobalVisibleRect(state.visible)) {
            bar.getLocationOnScreen(state.barAt);
            state.visible.offset(-state.barAt[0], -state.barAt[1]);
            if (android.os.Build.VERSION.SDK_INT >= 26) canvas.clipOutRect(state.visible);
            else canvas.clipRect(state.visible, android.graphics.Region.Op.DIFFERENCE);
        }
        blend(state, canvas, state.destination, now);
        canvas.restoreToCount(save);
        if (now - state.fadeStart >= FADE_MS) state.previous = null;
    }
    public static void release(View bar) { STATES.remove(bar); }
}
