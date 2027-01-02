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
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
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
import app.morphe.extension.youtube.patches.components.ShortsElements;
import app.morphe.extension.youtube.patches.feed.ShortsDurationPatch;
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
    public interface Image { @Nullable Drawable rvxDrawable(); }
    public interface Text { @Nullable CharSequence rvxText(); }
    public record Model(String id, String label, @Nullable String viewCount) {}

    private static final boolean THEME_CARDS = Settings.FEED_CARD_LAYOUT.get() == FeedCardLayout.DEFAULT
            && !ThemePatch.isStockDarkTheme();
    private static final boolean ENABLED = THEME_CARDS || Settings.FEED_LONG_PRESS_MENU.get()
            || Settings.FEED_WATCH_LATER_BUTTON.get() || Settings.MARK_AS_WATCHED_FLYOUT_BUTTON.get()
            || ThumbnailQueuePatch.isEnabled() || FeedEngagementCountsPatch.ENABLED
            || GlassThumbnailBadgesPatch.ENABLED || FeedViewCountPatch.ENABLED || ShortsDurationPatch.ENABLED;
    private static final Map<Object, State> states = Collections.synchronizedMap(new WeakHashMap<>());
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

    /** Implemented on NodeTreeProcessorImpl. Each overload forwards to exactly one original JNI method. */
    public interface Processor {
        void rvxSetElement(byte[] bytes, long retained, boolean reset);
        void rvxSetElement(byte[] bytes, long retained, boolean reset, int width, int height, boolean flag);
        void rvxSetElement(long message, long arena, long retained, boolean reset);
        void rvxSetElement(long message, long arena, long retained, boolean reset, int width, int height, boolean flag);
    }

    // UI-owned root association. The contents are folded in successful commit order without retaining
    // processor/view references, models, or a chain of earlier bindings. Workers never look up a View.
    private static final Map<ViewGroup, Owners> rootOwners = new WeakHashMap<>();

    private static final class Owners {
        private final List<String> ids = new ArrayList<>();
        @Nullable private BitSet uncertain;
        private int queued;
        @Nullable private long[] revisions;
        @Nullable private ShortsBinding latest;

        synchronized void record(@Nullable ShortsBinding next, boolean completeRow) {
            latest = next;
            if (!mayHaveShorts(next)) return;
            if (queued == 0 && next.analysis.items != null) {
                fold(next, completeRow);
                return;
            }
            // The serial analysis queue has already received this element. Append its ownership decision
            // after parsing instead of waiting under the native commit lock or linking pending bindings.
            queued++;
            next.ownershipPending = true;
            FeedVideoCardsPatch.addAnalysis(() -> {
                synchronized (this) {
                    fold(next, completeRow);
                    queued--;
                    next.ownershipPending = false;
                }
            });
        }

        private void fold(ShortsBinding next, boolean completeRow) {
            var row = next.analysis.items;
            int width = ids.size();
            if (row.isEmpty()) return;
            long[] previous = revisions;
            // A missing column is not evidence of removal. Keep its last possible owner until the UI
            // actually observes the renderer empty. Compare IDs, not labels, durations or byte identity.
            for (int i = 0; i < row.size(); i++) {
                String id = row.get(i).id();
                if (i < width) {
                    if (id.equals(ids.get(i))) continue;
                    ids.set(i, id);
                } else {
                    ids.add(id);
                }
                // Published bindings share immutable snapshots. Only a changed column needs a new
                // revision; skipped updates to its neighbor cannot invalidate its own predecessor.
                if (revisions == null) revisions = new long[row.size()];
                else if (revisions == previous) revisions = Arrays.copyOf(previous, Math.max(width, row.size()));
                revisions[i]++;
                // The UI and worker paths have the same rule for every changed column. Only its own
                // recorded slot (or each Search member) can establish a replacement. A complete snapshot
                // only lets a newly appended column start cold; it cannot authorize an existing one.
                if (width != 0 && (i < width || !completeRow)) {
                    if (uncertain == null) uncertain = new BitSet();
                    uncertain.set(i);
                } else if (uncertain != null) {
                    uncertain.clear(i);
                }
            }
            next.revisions = revisions;
            if (uncertain != null && !uncertain.isEmpty()) next.uncertain = (BitSet) uncertain.clone();
        }

        synchronized boolean hasHistory() {
            return queued != 0 || !ids.isEmpty();
        }

        synchronized boolean clearIfCurrent(@Nullable ShortsBinding binding) {
            if (latest != binding) return false;
            // An earlier parse may still be queued when a null model has already replaced it.
            if (queued != 0) {
                queued++;
                FeedVideoCardsPatch.addAnalysis(() -> {
                    synchronized (this) {
                        clear();
                        queued--;
                    }
                });
            } else {
                clear();
            }
            return true;
        }

        private void clear() {
            ids.clear();
            revisions = null;
            uncertain = null;
        }
    }

    // Stock's atomic lifetime counter admits concurrent writers; it is not a mutex. Do not lock an app
    // object or share a lock between processors. The weak map's values must not refer back to their keys.
    static final class State {
        @Nullable volatile ShortsBinding binding;
        @Nullable volatile Model model;
        private final Object committing = new Object();
        private long commits;
        @Nullable private Owners owners;

        // Never wait for JNI during attachment. Only the short publication step shares this monitor.
        synchronized void link(@Nullable Owners next) {
            if (owners == next) return;
            owners = next;
            ShortsBinding previous = binding;
            if (previous != null) previous.current = false;
            ShortsBinding fresh = previous == null ? null : new ShortsBinding(previous.analysis);
            if (next != null) next.record(fresh, false);
            binding = fresh;
        }

        @Nullable
        ShortsBinding observe(@Nullable ViewGroup root, @Nullable FeedVideoCardsPatch.ShortsAnalysis analysis) {
            if (root == null || !Utils.isCurrentlyOnMainThread()) return null;
            ShortsBinding mounted = binding;
            if (mounted != null && mounted.analysis == analysis) return null;
            // Before JNI only: the incoming units may already be mounted by the time it returns. An
            // incomplete scan is not proof of removal; verify the actual owner tree independently.
            if (mayHaveShorts(mounted) && ShortsDurationPatch.observeMounted(root, mounted)) return mounted;
            if (!mayHaveShorts(mounted) || ShortsDurationPatch.hadMounts(root)) observeRemoval(root, mounted);
            return null;
        }

        synchronized boolean replaceShorts(@Nullable FeedVideoCardsPatch.ShortsAnalysis analysis,
                                           @Nullable ShortsBinding observed) {
            ShortsBinding previous = binding;
            if (previous != null && previous.analysis == analysis) return mayHaveShorts(previous);
            if (previous != null) previous.current = false;
            ShortsBinding fresh = analysis == null ? null : new ShortsBinding(analysis);
            if (owners != null) owners.record(fresh, observed != null && previous == observed);
            binding = fresh;
            return mayHaveShorts(previous) || mayHaveShorts(fresh) || (owners != null && owners.hasHistory());
        }
    }

    static State state(Object processor) {
        return states.computeIfAbsent(processor, key -> new State());
    }

    @Nullable
    private static ViewGroup root(Object processor) {
        WeakReference<ViewGroup> ref = roots.get(processor);
        return ref == null ? null : ref.get();
    }

    // Injection points: never called by an enqueue, rejected worker, duplicate or dimensions-only update.
    public static void setElement(Processor processor, byte[] bytes, long retained, boolean reset) {
        apply(processor, bytes, false, 0, 0, retained, reset, false, 0, 0, false);
    }

    public static void setElement(Processor processor, byte[] bytes, long retained, boolean reset,
                                  int width, int height, boolean flag) {
        apply(processor, bytes, false, 0, 0, retained, reset, true, width, height, flag);
    }

    public static void setParsed(Processor processor, Object parsed, long message, long arena, long retained,
                                 boolean reset) {
        apply(processor, parsed, true, message, arena, retained, reset, false, 0, 0, false);
    }

    public static void setParsed(Processor processor, Object parsed, long message, long arena, long retained,
                                 boolean reset, int width, int height, boolean flag) {
        apply(processor, parsed, true, message, arena, retained, reset, true, width, height, flag);
    }

    private static void apply(Processor processor, Object element, boolean parsed, long message, long arena,
                              long retained, boolean reset, boolean measured, int width, int height, boolean flag) {
        State state = state(processor);
        FeedVideoCardsPatch.ShortsAnalysis analysis = null;
        Model incoming = null;
        ShortsBinding observed = null;
        if (ENABLED) {
            try {
                byte[] bytes = parsed ? ((Parsed) element).rvxEncode() : (byte[]) element;
                incoming = ThumbnailQueuePatch.nativeModel(bytes);
                if (ShortsDurationPatch.ENABLED) {
                    analysis = FeedVideoCardsPatch.analyzeCard(bytes, true);
                    observed = state.observe(root(processor), analysis);
                }
            } catch (RuntimeException ex) {
                // An unreadable model must not prevent stock from accepting or rejecting the original call.
                Logger.printException(() -> "Could not read native feed card", ex);
            }
        }
        ViewGroup root;
        synchronized (state.committing) {
            long before = state.commits;
            // Keep stock exceptions in the original caller's try region. Do not publish on exceptional return.
            if (parsed) {
                if (measured) processor.rvxSetElement(message, arena, retained, reset, width, height, flag);
                else processor.rvxSetElement(message, arena, retained, reset);
            } else {
                if (measured) processor.rvxSetElement((byte[]) element, retained, reset, width, height, flag);
                else processor.rvxSetElement((byte[]) element, retained, reset);
            }
            // A synchronous callback may already have committed a newer element on the same processor.
            if (!ENABLED || before != state.commits) return;
            state.commits++;
            root = root(processor);
            boolean update = ShortsDurationPatch.ENABLED && state.replaceShorts(analysis, observed);
            Model previous = state.model;
            // A repeated ordinary video must retain its model identity for the queue and rating bindings.
            if (!Objects.equals(previous, incoming)) state.model = incoming;
            if (root == null || (!update && incoming == null && previous == null)) return;
        }
        // Shown cards can keep their dimensions. Request a fresh bind even when no layout follows.
        Utils.runOnMainThreadNowOrLater(() -> {
            if (root.isAttachedToWindow() && root(processor) == root) FeedVideoCardsPatch.requestUpdate(root);
        });
    }

    /** Injection point. */
    public static void attach(Object processor, View root) {
        if (!ENABLED) return;
        WeakReference<Object> previous = processors.get(root);
        if (previous != null && previous.get() != processor && root instanceof ViewGroup group) {
            Object old = previous.get();
            if (ShortsDurationPatch.ENABLED) {
                ShortsBinding binding = currentShorts(old);
                if (mayHaveShorts(binding)) ShortsDurationPatch.observeMounted(group, binding);
                ShortsDurationPatch.layout(group, false);
            }
            WeakReference<ViewGroup> oldRoot = roots.get(old);
            if (oldRoot != null && oldRoot.get() == root && roots.remove(old, oldRoot)
                    && ShortsDurationPatch.ENABLED && old != null) state(old).link(null);
        }
        processors.put(root, new WeakReference<>(processor));
        if (root instanceof ViewGroup group) {
            WeakReference<ViewGroup> former = roots.put(processor, new WeakReference<>(group));
            ViewGroup prior = former == null ? null : former.get();
            if (prior != null && prior != group) {
                WeakReference<Object> source = processors.get(prior);
                if (source != null && source.get() == processor) {
                    processors.remove(prior);
                    if (ShortsDurationPatch.ENABLED) ShortsDurationPatch.layout(prior, false);
                }
            }
            if (ShortsDurationPatch.ENABLED) {
                state(processor).link(rootOwners.computeIfAbsent(group, k -> new Owners()));
            }
            if (group.isAttachedToWindow() && (cards.containsKey(group) || needsShortsLayout(group))) {
                FeedVideoCardsPatch.requestUpdate(group);
            }
        }
    }

    @Nullable
    private static Model model(View view) {
        WeakReference<Object> ref = processors.get(view);
        Object processor = ref == null ? null : ref.get();
        State state = processor == null ? null : states.get(processor);
        return state == null ? null : state.model;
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

    /** Injection point. A worker can replace the model before the first posted layout of a visible Short. */
    public static void onShortsImageDraw(Object image) {
        if (!ShortsDurationPatch.ENABLED || !(image instanceof Image photo) || !(image instanceof Unit unit)
                || !Utils.isCurrentlyOnMainThread() || GlassThumbnailBadgesPatch.isDrawingCopy()) return;
        Rect bounds = unit.rvxBounds();
        if (bounds != null && bounds.height() <= bounds.width()) return;
        Object owner = unit.rvxOwner();
        while (owner instanceof Unit layer) owner = layer.rvxOwner();
        if (!(owner instanceof View view)) return;
        int width = bounds == null ? view.getWidth() : bounds.width();
        int height = bounds == null ? view.getHeight() : bounds.height();
        if (width < 72 * view.getResources().getDisplayMetrics().density
                || height < width * 1.15f || height > width * 2.3f) return;
        ViewGroup root = paintRoot(view);
        if (root == null) return;
        ShortsBinding binding = shortsAnalysis(root);
        if (mayHaveShorts(binding)) ShortsDurationPatch.observePaint(root, binding, photo);
    }

    /** Injection point. A new text layout can invalidate only its own recording layer. */
    public static void onShortsTextDraw(Object label) {
        if (!ShortsDurationPatch.ENABLED || !(label instanceof Text text) || !(label instanceof Unit unit)
                || !Utils.isCurrentlyOnMainThread() || !ShortsDurationPatch.hasTextObservers()
                || GlassThumbnailBadgesPatch.isDrawingCopy()) return;
        Object owner = unit.rvxOwner();
        while (owner instanceof Unit layer) owner = layer.rvxOwner();
        if (!(owner instanceof View view)) return;
        ViewGroup root = paintRoot(view);
        if (root != null) ShortsDurationPatch.observeTextPaint(root, text);
    }

    @Nullable
    private static ViewGroup paintRoot(View view) {
        while (!processors.containsKey(view)) {
            if (!(view.getParent() instanceof View parent)) return null;
            view = parent;
        }
        return view instanceof ViewGroup root ? root : null;
    }

    public static void layout(ViewGroup root) {
        if (!ENABLED || !processors.containsKey(root)) return;
        // Capture a completed layout even if the next worker update beats both paint and the posted bind.
        ShortsBinding binding = ShortsDurationPatch.ENABLED ? shortsAnalysis(root) : null;
        if (mayHaveShorts(binding)) ShortsDurationPatch.observeMounted(root, binding);
        if (ShortsDurationPatch.ENABLED && !mayHaveShorts(binding)) observeRemoval(root, binding);
        if (model(root) != null || cards.containsKey(root) || mayHaveShorts(binding)
                || (ShortsDurationPatch.ENABLED && ShortsDurationPatch.hasBadges(root))) {
            FeedVideoCardsPatch.requestUpdate(root);
        }
    }

    private static boolean needsShortsLayout(ViewGroup root) {
        return ShortsDurationPatch.ENABLED && (mayHaveShorts(shortsAnalysis(root))
                || ShortsDurationPatch.hasBadges(root));
    }

    @Nullable
    private static ShortsBinding shortsAnalysis(ViewGroup root) {
        WeakReference<Object> processor = processors.get(root);
        return processor == null ? null : currentShorts(processor.get());
    }

    @Nullable
    static ShortsBinding currentShorts(@Nullable Object processor) {
        State state = processor == null ? null : states.get(processor);
        return state == null ? null : state.binding;
    }

    /** A processor can be rebound before its old paint units are replaced or its posted layout runs. */
    public static final class ShortsBinding {
        private final FeedVideoCardsPatch.ShortsAnalysis analysis;
        private volatile boolean current = true;

        private volatile boolean ownershipPending;
        @Nullable private long[] revisions;
        @Nullable private BitSet uncertain;

        /** After items(): distinguish skipped owners from repeated metadata for the same physical column. */
        public long columnRevision(int column) {
            return revisions == null ? 0 : revisions[column];
        }

        ShortsBinding(FeedVideoCardsPatch.ShortsAnalysis analysis) {
            this.analysis = analysis;
        }

        /** Called after items() resolves the model. A partial row cannot identify a column by its index. */
        public boolean needsPredecessor(int column, @Nullable String id) {
            if (uncertain == null) return false;
            if (column >= 0) return uncertain.get(column);
            if (id == null) return true;
            int count = analysis.items.size();
            for (int i = uncertain.nextSetBit(0); i >= 0 && i < count; i = uncertain.nextSetBit(i + 1)) {
                if (id.equals(analysis.items.get(i).id())) return true;
            }
            return false;
        }

        public boolean current() {
            return current;
        }

        public List<ShortsElements.Item> items() {
            if (analysis.items == null || ownershipPending) FeedVideoCardsPatch.awaitElementAnalyses();
            return analysis.items;
        }

        public boolean hasTitle(String id) {
            for (ShortsElements.Item item : items()) {
                if (item.id().equals(id)) return !item.title().isEmpty();
            }
            return false;
        }
    }

    private static boolean mayHaveShorts(@Nullable ShortsBinding binding) {
        return binding != null && (binding.analysis.items == null || !binding.analysis.items.isEmpty());
    }


    // Removal requires an empty mount tree, not merely a layout with no badge candidates. A hidden,
    // clipped or resized unit can show the same pixels again, even after a temporary null drawable.
    // Only invoked on incomplete transitions with ownership history. Stop at the first image, without
    // inspecting drawables, geometry, labels or constructing a card layout.
    private static boolean hasMountedImage(@Nullable Object item) {
        if (item instanceof Image || item instanceof ImageView) return true;
        if (item instanceof Single single && hasMountedImage(single.rvxSingle())) return true;
        if (item instanceof Owner owner) {
            List<?> units = owner.rvxUnits();
            if (units != null) {
                for (int i = 0; i < units.size(); i++) {
                    if (hasMountedImage(units.get(i))) return true;
                }
            }
        }
        if (item instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasMountedImage(group.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static void observeRemoval(ViewGroup root, @Nullable ShortsBinding binding) {
        Owners owners = rootOwners.get(root);
        if (owners != null && owners.hasHistory() && !hasMountedImage(root)
                && owners.clearIfCurrent(binding)) ShortsDurationPatch.forgetMounts(root);
    }

    static void bindShorts(ViewGroup root, @Nullable ShortsBinding binding) {
        boolean candidate = binding != null && binding.current() && !binding.items().isEmpty();
        if (!candidate && !mayHaveShorts(binding)) observeRemoval(root, binding);
        ShortsDurationPatch.layout(root, candidate, binding);
    }

    static void bind(ViewGroup root) {
        if (ShortsDurationPatch.ENABLED) bindShorts(root, shortsAnalysis(root));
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
