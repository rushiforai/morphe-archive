/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6375
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.utils;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.youtube.patches.feed.FeedCardLayoutPatch.FeedCardLayout;
import app.morphe.extension.youtube.patches.theme.ThemePatch;
import app.morphe.extension.youtube.patches.FeedVideoActionsPatch;
import app.morphe.extension.youtube.patches.GlassThumbnailBadgesPatch;
import app.morphe.extension.youtube.patches.feed.FeedEngagementCountsPatch;
import app.morphe.extension.youtube.patches.queue.ThumbnailQueuePatch;
import app.morphe.extension.youtube.settings.Settings;

/** The processor owns the model. The view can be recycled, and the paint units belong to its current layout. */
@SuppressWarnings("unused")
public final class NativeFeedCard {
    public interface Parsed { byte[] rvxEncode(); }
    public interface Owner { @Nullable List<?> rvxUnits(); }
    public interface Single { @Nullable Object rvxSingle(); }
    public interface Unit {
        @Nullable Rect rvxBounds();
        void rvxDraw(Canvas canvas);
    }
    public interface Image {}
    public interface Text { @Nullable CharSequence rvxText(); }
    public record Model(String id, String label) {}

    private static final boolean THEME_CARDS = Settings.FEED_CARD_LAYOUT.get() == FeedCardLayout.DEFAULT
            && !ThemePatch.isStockDarkTheme();
    private static final boolean ENABLED = THEME_CARDS || Settings.FEED_LONG_PRESS_MENU.get()
            || Settings.FEED_WATCH_LATER_BUTTON.get() || Settings.MARK_AS_WATCHED_FLYOUT_BUTTON.get()
            || ThumbnailQueuePatch.isEnabled() || FeedEngagementCountsPatch.ENABLED
            || GlassThumbnailBadgesPatch.ENABLED;
    private static final Map<Object, Model> models = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, WeakReference<Object>> processors = new WeakHashMap<>();
    private static final Map<View, NativeFeedCard> cards = new WeakHashMap<>();

    private final Model model;
    public final Rect thumbnail = new Rect();
    public final Rect duration = new Rect();
    private final Rect menu = new Rect();
    @Nullable public String durationText;
    private WeakReference<Unit> photo;
    private WeakReference<Unit> timer;
    private WeakReference<Unit> backdrop;
    private static final Map<Object, WeakReference<View>> backdrops = new WeakHashMap<>();

    /** The image can belong to a nested paint layer, not to the view that bound it. */
    public static boolean hideBackdrop(Object image) {
        if (!THEME_CARDS || backdrops.isEmpty()) return false;
        WeakReference<View> ref = backdrops.get(image);
        View root = ref == null ? null : ref.get();
        if (root == null) return false;
        NativeFeedCard card = get(root);
        return card != null && card.backdrop != null && image == card.backdrop.get()
                && BaseThemeUtils.isDarkModeEnabled();
    }
    private int photoX, photoY, timerX, timerY;

    private NativeFeedCard(Model model) {
        this.model = model;
    }

    public static void setParsed(Object processor, Object parsed) {
        if (!ENABLED) return;
        setElement(processor, parsed instanceof Parsed message ? message.rvxEncode() : null);
    }

    public static void setElement(Object processor, @Nullable byte[] bytes) {
        if (!ENABLED) return;
        Model model = ThumbnailQueuePatch.nativeModel(bytes);
        if (model == null) models.remove(processor);
        else models.put(processor, model);
    }

    public static void attach(Object processor, View root) {
        if (ENABLED) processors.put(root, new WeakReference<>(processor));
    }

    @Nullable
    private static Model model(View view) {
        WeakReference<Object> ref = processors.get(view);
        Object processor = ref == null ? null : ref.get();
        return processor == null ? null : models.get(processor);
    }

    @Nullable
    public static NativeFeedCard get(View view) {
        if (!(view instanceof Owner)) return null;
        NativeFeedCard card = cards.get(view);
        return card != null && card.model == model(view) ? card : null;
    }

    @Nullable
    public static String label(View view) {
        NativeFeedCard card = get(view);
        return card == null ? null : card.model.label;
    }

    @Nullable
    public static String id(View view) {
        NativeFeedCard card = get(view);
        return card == null ? null : card.model.id;
    }

    public static void layout(ViewGroup root) {
        if (!ENABLED || !processors.containsKey(root)) return;
        if (model(root) != null || cards.containsKey(root)) FeedVideoCardsPatch.requestUpdate(root);
    }

    static void bind(ViewGroup root) {
        Model model = model(root);
        NativeFeedCard card = null;
        if (model != null && FeedVideoCardsPatch.isVideoShaped(root) && !FeedVideoCardsPatch.hasHorizontalList(root)) {
            card = new NativeFeedCard(model);
            card.visit(root, root, 0, 0);
            // Native image units can mount a frame later than the video model. Do not leave a recycled
            // view with the old card's controls or require another layout before binding the new ones.
            if (card.thumbnail.isEmpty()) {
                FeedVideoCardsPatch.scheduleRetry(root);
                card = null;
            }
        }
        NativeFeedCard previous = card == null ? cards.remove(root) : cards.put(root, card);
        Unit before = previous == null || previous.backdrop == null ? null : previous.backdrop.get();
        Unit after = card == null || card.backdrop == null ? null : card.backdrop.get();
        if (before != after) {
            if (before != null) backdrops.remove(before);
            if (after != null) backdrops.put(after, new WeakReference<>(root));
            // Binding can complete after the first recorded display list.
            root.invalidate();
        }
        String videoId = card == null ? null : card.model.id;
        FeedVideoCardsPatch.bindVideo(root, videoId);
        if (GlassThumbnailBadgesPatch.ENABLED) GlassThumbnailBadgesPatch.bindNative(root, card);
        FeedEngagementCountsPatch.onCardLaidOut(root, videoId);
        FeedVideoActionsPatch.onCardLaidOut(root, videoId);
    }

    private void visit(ViewGroup root, View view, int x, int y) {
        if (view instanceof Owner owner) inspect(root, view, owner, x, y);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE && child instanceof Owner) {
                    visit(root, child, x + child.getLeft(), y + child.getTop());
                }
            }
        }
    }

    private void inspect(ViewGroup root, View view, Owner owner, int x, int y) {
        List<?> units = owner.rvxUnits();
        if (units != null) {
            for (int i = 0; i < units.size(); i++) {
                Object unit = units.get(i);
                if (unit instanceof Owner layer) inspect(root, view, layer, x, y);
                else measure(root, view, unit, x, y);
            }
        }
        if (owner instanceof Single single) measure(root, view, single.rvxSingle(), x, y);
    }

    private void measure(ViewGroup root, View view, Object item, int x, int y) {
        if (!(item instanceof Unit unit) || (!(item instanceof Text) && !(item instanceof Image))) return;
        Rect r = unit.rvxBounds();
        int left = x + (r == null ? 0 : r.left);
        int top = y + (r == null ? 0 : r.top);
        int width = r == null ? view.getWidth() : r.width();
        int height = r == null ? view.getHeight() : r.height();
        float density = root.getResources().getDisplayMetrics().density;
        if (item instanceof Text text) {
            CharSequence value = text.rvxText();
            if (value == null || !FeedVideoCardsPatch.isDurationText(value.toString().trim())) return;
            timer = new WeakReference<>(unit);
            timerX = x;
            timerY = y;
            durationText = value.toString();
            duration.set(left, top, left + width, top + height);
            duration.inset(-Math.round(7 * density), -Math.round(3 * density));
        } else if (width >= root.getWidth() * .75f && height >= width * .5f && width > thumbnail.width()) {
            thumbnail.set(left, top, left + width, top + height);
            photo = new WeakReference<>(unit);
            photoX = x;
            photoY = y;
        } else if (THEME_CARDS && width >= root.getWidth() * .85f && height <= width * .3f
                && height >= root.getHeight() * .05f && top >= root.getWidth() * FeedVideoCardsPatch.THUMBNAIL_RATIO) {
            backdrop = new WeakReference<>(unit);
        } else if (width >= 16 * density && width <= 72 * density && height >= 16 * density
                && height <= 72 * density
                && top >= root.getWidth() * FeedVideoCardsPatch.THUMBNAIL_RATIO - 8 * density) {
            // The classic overflow can be inset farther than the duration. Action rows can also have
            // a Save icon at the same height: the overflow is the last icon in reading order.
            boolean rtl = root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            int center = left + width / 2;
            boolean atEnd = rtl ? center <= root.getWidth() * .2f : center >= root.getWidth() * .8f;
            boolean farther = rtl ? center < menu.centerX() : center > menu.centerX();
            if (atEnd && (menu.isEmpty() || top < menu.top - 8 * density
                    || (Math.abs(top - menu.top) <= 8 * density && farther))) {
                menu.set(left, top, left + width, top + height);
            }
        }
    }

    public boolean drawImage(Canvas canvas) {
        return draw(canvas, photo, photoX, photoY);
    }

    public boolean hasTimer() {
        return timer != null && timer.get() != null && thumbnail.contains(duration.centerX(), duration.centerY());
    }

    public void drawTimer(Canvas canvas) {
        draw(canvas, timer, timerX, timerY);
    }

    private static boolean draw(Canvas canvas, WeakReference<Unit> reference, int x, int y) {
        Unit unit = reference.get();
        if (unit == null) return false;
        int save = canvas.save();
        try {
            canvas.translate(x, y);
            unit.rvxDraw(canvas);
        } finally {
            canvas.restoreToCount(save);
        }
        return true;
    }

    public boolean hasMenu() {
        return !menu.isEmpty() && menu.centerY() >= thumbnail.bottom;
    }

    public void openMenu(View root) {
        if (!hasMenu()) return;
        long now = SystemClock.uptimeMillis();
        MotionEvent tap = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, menu.centerX(), menu.centerY(), 0);
        try {
            tap.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
            root.dispatchTouchEvent(tap);
            tap.setAction(MotionEvent.ACTION_UP);
            root.dispatchTouchEvent(tap);
        } finally {
            tap.recycle();
        }
    }

    private static WeakReference<View> menuRoot = new WeakReference<>(null);
    private static long menuTime;

    private void rememberMenu(View root) {
        menuRoot = new WeakReference<>(root);
        menuTime = SystemClock.uptimeMillis();
    }

    /** A native menu icon has no sender view of its own. Confirm the same model and a recent overflow tap. */
    @Nullable
    public static View consumeMenu(String videoId) {
        View root = menuRoot.get();
        menuRoot.clear();
        if (root == null || !root.isAttachedToWindow() || SystemClock.uptimeMillis() - menuTime > 1500) return null;
        return videoId.equals(id(root)) ? root : null;
    }

    public static boolean touch(ViewGroup root, MotionEvent event) {
        if (!ENABLED || !cards.containsKey(root)) return false;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) menuRoot.clear();
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            NativeFeedCard card = get(root);
            float radius = 24 * root.getResources().getDisplayMetrics().density;
            if (card != null && card.hasMenu() && Math.abs(event.getX() - card.menu.centerX()) <= radius
                    && Math.abs(event.getY() - card.menu.centerY()) <= radius) card.rememberMenu(root);
        }
        return FeedVideoActionsPatch.onComponentHostTouch(root, event);
    }
}
