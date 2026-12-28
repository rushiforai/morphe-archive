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
import java.util.Objects;
import java.util.WeakHashMap;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.feed.FeedCardLayoutPatch.FeedCardLayout;
import app.morphe.extension.youtube.patches.theme.ThemePatch;
import app.morphe.extension.youtube.patches.FeedVideoActionsPatch;
import app.morphe.extension.youtube.patches.GlassThumbnailBadgesPatch;
import app.morphe.extension.youtube.patches.feed.FeedEngagementCountsPatch;
import app.morphe.extension.youtube.patches.feed.FeedViewCountPatch;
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
        /** The view or the layer that draws the paint unit. A layer is a paint unit of its own owner. */
        @Nullable Object rvxOwner();
        void rvxDraw(Canvas canvas);
    }
    public interface Image {}
    public interface Text { @Nullable CharSequence rvxText(); }
    public record Model(String id, String label, @Nullable String viewCount) {}

    private static final boolean THEME_CARDS = Settings.FEED_CARD_LAYOUT.get() == FeedCardLayout.DEFAULT
            && !ThemePatch.isStockDarkTheme();
    private static final boolean ENABLED = THEME_CARDS || Settings.FEED_LONG_PRESS_MENU.get()
            || Settings.FEED_WATCH_LATER_BUTTON.get() || Settings.MARK_AS_WATCHED_FLYOUT_BUTTON.get()
            || ThumbnailQueuePatch.isEnabled() || FeedEngagementCountsPatch.ENABLED
            || GlassThumbnailBadgesPatch.ENABLED || FeedViewCountPatch.ENABLED;
    private static final Map<Object, Model> models = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, WeakReference<ViewGroup>> roots =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, WeakReference<Object>> processors = new WeakHashMap<>();
    private static final Map<View, NativeFeedCard> cards = new WeakHashMap<>();

    private final Model model;
    public final Rect thumbnail = new Rect();
    public final Rect duration = new Rect();
    private final Rect menu = new Rect();
    @Nullable public String durationText;
    private WeakReference<Unit> photo;
    private WeakReference<Unit> timer;
    private int photoX, photoY, timerX, timerY;

    /**
     * Injection point, before an image paint unit draws.
     * <p>
     * Modern Home draws an image made from the thumbnail below the title of a video. A layer keeps what its
     * paint units drew until the app changes them, and a card is bound after the frame that first draws it.
     * So the image is recognized while it draws, by its place in the card, and not by what was bound.
     *
     * @return If the image is the backdrop of a video card, which is not drawn with a custom dark theme.
     */
    public static boolean hideBackdrop(Object image) {
        if (!THEME_CARDS || !(image instanceof Unit unit) || !BaseThemeUtils.isDarkModeEnabled()) return false;
        Rect bounds = unit.rvxBounds();
        // Thumbnails, avatars and icons are not as flat.
        if (bounds == null || bounds.height() > bounds.width() * .3f) return false;

        // The paint units of a layer are placed in the view that draws the layer, like its own paint units.
        Object owner = unit.rvxOwner();
        while (owner instanceof Unit layer) owner = layer.rvxOwner();
        if (!(owner instanceof View view)) return false;
        int top = bounds.top;
        while (!processors.containsKey(view)) {
            if (!(view.getParent() instanceof View parent) || !(parent instanceof Owner)) return false;
            top += view.getTop();
            view = parent;
        }
        return view instanceof ViewGroup root && model(root) != null
                && bounds.width() >= root.getWidth() * .85f && bounds.height() >= root.getHeight() * .05f
                && top >= root.getWidth() * FeedVideoCardsPatch.THUMBNAIL_RATIO
                && FeedVideoCardsPatch.isVideoShaped(root) && !FeedVideoCardsPatch.hasHorizontalList(root);
    }

    private NativeFeedCard(Model model) {
        this.model = model;
    }

    public static void setParsed(Object processor, Object parsed) {
        if (!ENABLED) return;
        setElement(processor, parsed instanceof Parsed message ? message.rvxEncode() : null);
    }

    /**
     * Injection point.
     * <p>
     * The app also passes the element of a card that is shown, such as the cards of Home when more of the feed
     * loads. A card that keeps its size is not laid out again, so nothing would bind it to what was passed.
     */
    public static void setElement(Object processor, @Nullable byte[] bytes) {
        if (!ENABLED) return;
        Model model = ThumbnailQueuePatch.nativeModel(bytes);
        Model previous = models.get(processor);
        // A card is bound to its model, which must stay the same object while the app passes the same video.
        final boolean changed = !Objects.equals(model, previous);
        if (changed) {
            if (model == null) models.remove(processor);
            else models.put(processor, model);
        }

        WeakReference<ViewGroup> ref = roots.get(processor);
        ViewGroup root = ref == null ? null : ref.get();
        // Not shown yet, so the layout of the view binds it.
        if (root == null || (model == null && previous == null)) return;
        // The app can draw the card with other paint units too, so the card is bound again without a layout.
        Utils.runOnMainThreadNowOrLater(() -> {
            if (!root.isAttachedToWindow()) return;
            if (model != null) Logger.printDebug(() -> "The app passed a shown card its video again: " + model.id
                    + (changed ? " (changed)" : ""));
            FeedVideoCardsPatch.requestUpdate(root);
        });
    }

    /** Injection point. */
    public static void attach(Object processor, View root) {
        if (!ENABLED) return;
        processors.put(root, new WeakReference<>(processor));
        if (root instanceof ViewGroup group) {
            roots.put(processor, new WeakReference<>(group));
            if (group.isAttachedToWindow() && cards.containsKey(group)) FeedVideoCardsPatch.requestUpdate(group);
        }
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
        if (card == null) return null;
        if (card.model == model(view)) return card;
        // The processor of the view changed, or its new model is not bound yet.
        if (view instanceof ViewGroup root) FeedVideoCardsPatch.requestUpdate(root);
        return null;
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
        if (card == null) cards.remove(root);
        else cards.put(root, card);
        String videoId = card == null ? null : card.model.id;
        FeedVideoCardsPatch.bindVideo(root, videoId);
        if (GlassThumbnailBadgesPatch.ENABLED) GlassThumbnailBadgesPatch.bindNative(root, card);
        FeedViewCountPatch.bindNative(root, card, card == null ? null : card.model.viewCount);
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

    /**
     * Writes what the card draws to the debug log, so a report shows why a part of the card was not found.
     */
    public static void log(ViewGroup root, String reason) {
        if (!BaseSettings.DEBUG.get()) return;
        NativeFeedCard card = cards.get(root);
        Model model = model(root);
        // Not a video, such as a post or a shelf.
        if (card == null && model == null) return;
        Logger.printDebug(() -> reason + ": card " + root.getWidth() + "x" + root.getHeight()
                + " model " + (model == null ? null : model.id + (model.label.isEmpty() ? " no label"
                : model.label.charAt(0) == '\u2063' ? " bound label" : " plain label"))
                + (card == null ? " not bound" : (card.model == model ? " bound" : " bound to " + card.model.id)
                + " thumbnail " + card.thumbnail.toShortString() + " menu " + card.menu.toShortString()
                + " duration " + card.duration.toShortString()));
        logView(root, 0, 0, "");
    }

    private static void logView(View view, int x, int y, String indent) {
        Logger.printDebug(() -> indent + view.getClass().getName() + (view instanceof Owner ? " owner " : " view ")
                + x + "," + y + " " + view.getWidth() + "x" + view.getHeight()
                + (view.getVisibility() == View.VISIBLE ? "" : " hidden")
                + (view.isClickable() ? " clickable" : ""));
        if (view instanceof Owner owner) logUnits(owner, x, y, indent + "  ");
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                logView(child, x + child.getLeft(), y + child.getTop(), indent + "  ");
            }
        }
    }

    private static void logUnits(Owner owner, int x, int y, String indent) {
        List<?> units = owner.rvxUnits();
        if (units != null) {
            for (Object unit : units) {
                logUnit(unit, x, y, indent);
                if (unit instanceof Owner layer) logUnits(layer, x, y, indent + "  ");
            }
        }
        if (owner instanceof Single single) logUnit(single.rvxSingle(), x, y, indent);
    }

    private static void logUnit(@Nullable Object item, int x, int y, String indent) {
        if (item == null) return;
        Logger.printDebug(() -> {
            Rect bounds = item instanceof Unit unit ? unit.rvxBounds() : null;
            CharSequence text = item instanceof Text unit ? unit.rvxText() : null;
            return indent + item.getClass().getName()
                    + (item instanceof Owner ? " layer" : item instanceof Image ? " image"
                    : item instanceof Text ? " text" : " unit")
                    + (bounds == null ? "" : " " + (x + bounds.left) + "," + (y + bounds.top)
                    + " " + bounds.width() + "x" + bounds.height())
                    + (text == null ? "" : " \"" + (text.length() > 24 ? text.subSequence(0, 24) + "…" : text) + "\"");
        });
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
