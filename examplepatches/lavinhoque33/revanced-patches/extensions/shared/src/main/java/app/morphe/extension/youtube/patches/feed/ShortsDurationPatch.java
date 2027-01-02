/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7249
 * Copyright (C) 2026 lavin33
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.feed;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.MediaTime;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.GlassThumbnailBadgesPatch;
import app.morphe.extension.youtube.patches.components.ShortsElements;
import app.morphe.extension.youtube.patches.ghostplay.GhostPlayPatch;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard.Image;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard.ShortsBinding;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard.Text;
import app.morphe.extension.youtube.patches.utils.requests.ChannelSearchVideoDetailsRequest;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar;

/** Shows durations on mounted feed Shorts. No view or network state is created for excluded builds. */
public final class ShortsDurationPatch {
    public static final boolean ENABLED = isPatchIncluded() && Settings.FEED_SHORTS_DURATION.get();

    private static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    private ShortsDurationPatch() {}

    private static final class State {
        static final ShortsElements elements = new ShortsElements();
        static final Map<ViewGroup, LayoutRetry> retries = new WeakHashMap<>();
        static final Map<ViewGroup, ShortsBinding> painted = new WeakHashMap<>();
        static final Handler main = new Handler(Looper.getMainLooper());
        static final Map<ViewGroup, List<Badge>> rows = new WeakHashMap<>();
        static final Map<String, Long> failures = Utils.createSizeRestrictedMap(1000);
        static final Rect visible = new Rect();
        static int failedInRow;
        static long pauseUntil;
        static boolean waitingForNetwork;
    }

    public static ShortsElements elements() {
        return State.elements;
    }

    static final long LAYOUT_RETRY_MS = 500;

    /** Independent of the ordinary video's retry budget: a narrow Short is never shaped like a video. */
    private static final class LayoutRetry implements Runnable {
        final WeakReference<ViewGroup> root;
        int attempts;
        boolean posted;
        @Nullable Map<Text, String> waitingTitles;

        @Nullable final ShortsBinding binding;

        LayoutRetry(ViewGroup root, @Nullable ShortsBinding binding) {
            this.root = new WeakReference<>(root);
            this.binding = binding;
        }

        void schedule() {
            if (posted || attempts >= 3) return;
            attempts++;
            posted = State.main.postDelayed(this, LAYOUT_RETRY_MS);
        }

        @Override
        public void run() {
            posted = false;
            ViewGroup host = root.get();
            if (host == null) return;
            if (host.isAttachedToWindow()) layout(host, true, binding);
            else State.retries.remove(host);
        }
    }

    public static void onRebind(ViewGroup root) {
        State.painted.remove(root);
        LayoutRetry retry = State.retries.remove(root);
        if (retry != null && retry.posted) State.main.removeCallbacks(retry);
    }

    /** Revoke replaced Litho tiles before this traversal can draw or release a queued lookup. */
    public static void onLithoLayout(ViewGroup root) {
        List<Badge> row = State.rows.get(root);
        if (row == null && !ShortsCardLayout.hasLithoRow(root)) return;
        ShortsCardLayout snapshot = null;
        if (root.isAttachedToWindow() && root.isShown() && Settings.FEED_SHORTS_DURATION.get()
                && !FeedVideoCardsPatch.isInDialog(root)) {
            snapshot = new ShortsCardLayout(root, elements(), null, null, false);
            snapshot.noteLithoReloads(root);
        }
        if (row == null) return;
        for (int i = 0; i < row.size(); i++) {
            Badge badge = row.get(i);
            if (badge.id == null || badge.binding != null) continue;
            boolean confirmed = false;
            if (snapshot != null && badge.tile != null) {
                for (int j = 0; j < snapshot.cards.size(); j++) {
                    if (badge.tile.confirms(snapshot.cards.get(j))) {
                        confirmed = true;
                        break;
                    }
                }
            }
            if (!confirmed) badge.reset();
            else if (badge.request != null) badge.checkViewport();
        }
    }

    /** Post-setter hook: a same-size Glide delivery need not trigger ComponentHost.onLayout. */
    public static void onLithoImageChanged(ImageView image) {
        if (!ENABLED || Looper.myLooper() != Looper.getMainLooper()) return;
        ViewGroup root = ShortsCardLayout.changedLithoImage(image);
        if (root != null) lithoMemberChanged(root, image);
    }

    static void lithoMemberChanged(ViewGroup root, ImageView image) {
        List<Badge> row = State.rows.get(root);
        if (row != null) {
            for (int i = 0; i < row.size(); i++) {
                Badge badge = row.get(i);
                if (badge.tile != null && badge.tile.includes(image)) badge.reset();
            }
        }
        if (State.painted.containsKey(root)) return;
        onRebind(root);
        requestPaintLayout(root, null);
    }

    public static boolean hasBadges(ViewGroup root) {
        return State.rows.containsKey(root);
    }

    /** No image yet is not the same as seeing a previously mounted image leave the host. */
    public static boolean hadMounts(ViewGroup root) {
        return ShortsCardLayout.hadMounts(root);
    }

    public static void forgetMounts(ViewGroup root) {
        ShortsCardLayout.forgetMounts(root);
    }

    /** A complete outgoing row rules out a predecessor for a newly appended column only. */
    public static boolean observeMounted(ViewGroup root, ShortsBinding binding) {
        try {
            if (!binding.current()) return false;
            var items = binding.items();
            if (items.isEmpty() || !binding.current()) return false;
            ShortsCardLayout layout = new ShortsCardLayout(root, elements(), items, binding);
            observeSnapshot(root, binding, layout);
            if (layout.cards.size() != items.size()) return false;
            for (var card : layout.cards) {
                if (card.slot == null || card.overlapping || card.previousThumbnail) return false;
            }
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "Shorts thumbnail snapshot failed", ex);
            return false;
        }
    }

    private static void observeSnapshot(ViewGroup root, ShortsBinding binding, ShortsCardLayout layout) {
        layout.observeThumbnails(root, binding);
        if (!binding.current() || !root.isAttachedToWindow()) return;
        // A snapshot may consume the only changed generation before its own image paints. Recover
        // displaced clock watches and pending mounts through the same coalesced, authoritative bind.
        LayoutRetry retry = State.retries.get(root);
        if (layout.lostTextWatch || (layout.confirmedMount && retry != null && retry.binding == binding)) {
            requestPaintLayout(root, binding);
        }
    }

    /** Snapshot the currently painted pixels, never the pixels of a later frame with a queued model. */
    public static void observePaint(ViewGroup root, ShortsBinding binding, Image photo) {
        try {
            if (!binding.current()) return;
            if (ShortsCardLayout.changedText(root, null) == binding) requestPaintLayout(root, binding);
            ShortsImageProof.observeTransition(root, binding, photo);
            if (ShortsCardLayout.styleArrived(root, binding, photo)) {
                // Check active tokens now, before the posted bind. A newly painted layer may restart
                // while the worker is queued, and its predecessor's snapshot cannot guard that frame.
                List<Badge> row = State.rows.get(root);
                if (row != null) {
                    for (int i = 0; i < row.size(); i++) {
                        Badge badge = row.get(i);
                        if (badge.binding == binding && badge.request != null) badge.checkViewport();
                    }
                }
                requestPaintLayout(root, binding);
            }
            if (ShortsCardLayout.observed(root, binding, photo)) return;
            var items = binding.items();
            if (items.isEmpty() || !binding.current()) return;
            ShortsCardLayout layout = new ShortsCardLayout(root, elements(), items, binding);
            // A recycled layer can paint a unit no longer in this root. Never use it to wake another model.
            for (var card : layout.cards) {
                if (!card.owns(photo)) continue;
                observeSnapshot(root, binding, layout);
                if (!binding.current() || !root.isAttachedToWindow()) return;
                boolean wake = false;
                List<Badge> row = State.rows.get(root);
                if (row != null) {
                    for (Badge badge : row) {
                        if (badge.binding != binding || badge.id == null) continue;
                        if (!badge.imageCurrent(root)) {
                            // Moving the same generation must not restart its dwell on each animation frame.
                            if (card.overlapping || badge.slot == null || !badge.slot.sameGeneration(card.slot)) {
                                badge.cancelFetch();
                            }
                            wake = true;
                        } else if (badge.slot == card.slot) {
                            // Its exact unit may have returned after going missing during a dwell.
                            wake = true;
                        }
                    }
                }
                if (wake) requestPaintLayout(root, binding);
                return;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Shorts thumbnail snapshot failed", ex);
        }
    }

    // A paint is evidence of a change, not permission to bind. Keep the ordinary layout's model,
    // generation and visibility checks, and never restart the retry budget or mutate a drawing overlay.
    static void requestPaintLayout(ViewGroup root, @Nullable ShortsBinding binding) {
        if (State.painted.put(root, binding) == binding && binding != null) return;
        State.main.post(() -> {
            if (State.painted.remove(root, binding) && (binding == null || binding.current())
                    && root.isAttachedToWindow()) {
                layout(root, true, binding);
            }
        });
    }

    public static boolean hasTextObservers() {
        return !State.retries.isEmpty() || ShortsCardLayout.hasNativeHosts();
    }

    public static void observeTextPaint(ViewGroup root, Text text) {
        if (!root.isAttachedToWindow()) return;
        try {
            ShortsBinding changed = ShortsCardLayout.changedText(root, text);
            if (changed != null) {
                requestPaintLayout(root, changed);
                List<Badge> row = State.rows.get(root);
                if (row != null) {
                    for (int i = 0; i < row.size(); i++) {
                        Badge badge = row.get(i);
                        if (badge.binding == changed && (badge.scheduled || badge.request != null)
                                && !badge.imageCurrent(root)) badge.cancelFetch();
                    }
                }
                return;
            }
            LayoutRetry retry = State.retries.get(root);
            if (retry == null || retry.waitingTitles == null || retry.binding == null
                    || !retry.binding.current()) return;
            CharSequence value = text.rvxText();
            if (value == null || value.length() == 0) {
                retry.waitingTitles.remove(text);
                return;
            }
            // A recycled text unit can replace its layout in place. Snapshot just the characters, not
            // a mutable span, and never retain the unit or its owner after the title resolves.
            String previous = retry.waitingTitles.get(text);
            if (previous != null && previous.contentEquals(value)) return;
            String current = value.toString();
            retry.waitingTitles.put(text, current);
            if (ShortsElements.mayMatchTitle(retry.binding.items(), current)) {
                requestPaintLayout(root, retry.binding);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Shorts title observation failed", ex);
        }
    }

    /** Called from the shared feed card layout pass on the main thread, including on host reuse. */
    public static void layout(ViewGroup root, boolean candidate) {
        layout(root, candidate, null);
    }

    public static void layout(ViewGroup root, boolean candidate, @Nullable ShortsBinding binding) {
        State.painted.remove(root);
        LayoutRetry retry = State.retries.get(root);
        if (retry != null && retry.binding != binding) onRebind(root);
        List<Badge> row = State.rows.get(root);
        int used = 0;
        boolean unresolved = false;
        boolean waitingForTitle = false;
        try {
            float density = root.getResources().getDisplayMetrics().density;
            if (!candidate || !Settings.FEED_SHORTS_DURATION.get() || root.getHeight() < 90 * density
                    || root.getWidth() < 72 * density) return;
            if (binding != null && !binding.current()) return;
            var items = binding == null ? null : binding.items();
            ShortsCardLayout layout = new ShortsCardLayout(root, elements(), items, binding, true);
            if (binding != null) layout.observeThumbnails(root, binding);
            if ((items == null && layout.cards.isEmpty()) || FeedVideoCardsPatch.isInDialog(root)) return;
            if (binding == null) layout.observeLitho(root);
            // RenderNext may mount some or all thumbnail units later without laying out this row again.
            // Keep resolved columns visible while the same bounded retry waits for the others.
            unresolved = items != null && layout.cards.size() < items.size();
            for (int index = 0; index < layout.cards.size(); index++) {
                ShortsCardLayout.Card card = layout.cards.get(index);
                if (card.slot != null) card.slot.watch(card);
                if (binding != null && !card.titleMounted && !card.overlapping && card.slot != null
                        && (!card.previousThumbnail || card.slot.awaitingTitle())) waitingForTitle = true;
                if (card.previousThumbnail) {
                    // Empty Litho leaves wake through their setters, including ignored coincident siblings.
                    unresolved |= !card.waitingForImage;
                    continue;
                }
                if (card.blocked) {
                    // A previous clock-shaped title can still be mounted when the new model arrives.
                    unresolved |= binding != null && !card.titleMounted;
                    continue;
                }
                if (card.videoId == null || (!card.titleMounted && card.titleTop == card.image.bottom)
                        || (!card.titleMounted && binding != null && binding.hasTitle(card.videoId))) {
                    unresolved = true;
                    continue;
                }
                if (row == null) {
                    row = new ArrayList<>(layout.cards.size());
                    State.rows.put(root, row);
                }
                if (used < row.size() && row.get(used).binding != binding) {
                    while (row.size() > used) row.remove(row.size() - 1).remove(root);
                }
                // A transition in an earlier column must not steal the unchanged neighbor's badge,
                // cancel an in-flight lookup or restart its dwell. A blocker can itself be a temporary
                // card, so only reserve earlier positions up to the known physical column.
                if (card.tile != null && used < row.size() && row.get(used).tile != card.tile) {
                    // A partial Litho row can reveal a new first column. Keep the original Badge with
                    // its leaf so an unaffected dwell or lookup survives its change of list index.
                    int match = used + 1;
                    while (match < row.size() && row.get(match).tile != card.tile) match++;
                    if (match < row.size()) row.add(used, row.remove(match));
                    else if (row.get(used).tile != null) row.add(used, new Badge(root, YOUTUBE, null));
                }
                int position = card.slot == null ? used : Math.max(used, Math.min(index, card.slot.column()));
                while (row.size() <= position) row.add(new Badge(root, YOUTUBE, binding));
                while (used < position) {
                    Badge withheld = row.get(used++);
                    if (withheld.id != null) withheld.reset();
                    withheld.slot = null;
                }
                Badge badge = row.get(used);
                if (badge.slot != card.slot) {
                    if (badge.slot == null || !badge.slot.sameGeneration(card.slot)) badge.cancelFetch();
                    badge.slot = card.slot;
                }
                badge.bind(root, card.videoId, card.image, card.titleTop, density);
                badge.tile = card.tile;
                used++;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Shorts duration layout failed", ex);
        } finally {
            if (unresolved && root.isAttachedToWindow()) {
                FeedVideoCardsPatch.scheduleScrollCheck(root);
                LayoutRetry pending = State.retries.computeIfAbsent(root, host -> new LayoutRetry(host, binding));
                if (!waitingForTitle) pending.waitingTitles = null;
                else if (pending.waitingTitles == null) pending.waitingTitles = new WeakHashMap<>();
                pending.schedule();
            } else {
                onRebind(root);
            }
            if (row != null) {
                while (row.size() > used) row.remove(row.size() - 1).remove(root);
                if (row.isEmpty()) State.rows.remove(root);
            }
        }
    }

    interface Source {
        @Nullable String duration(String id);
        boolean blocked(String id, boolean fromSearch);
        boolean online();
        void fetch(String id, BooleanSupplier cancelled, Runnable completed);
    }

    private static final Source YOUTUBE = new Source() {
        @Override
        public String duration(String id) {
            String supplied = elements().duration(id);
            if (supplied != null) return supplied;
            long seconds = ChannelSearchVideoDetailsRequest.getLengthSeconds(id);
            return seconds <= 0 || seconds > 180 ? null : MediaTime.format(seconds * 1000);
        }

        @Override
        public boolean blocked(String id, boolean fromSearch) {
            return GhostPlayPatch.shouldBlockStats(id) || (GhostPlayPatch.isEnabled()
                    && (Settings.GHOST_PLAY_AUTO_SHORTS.get()
                    || (Settings.GHOST_PLAY_AUTO_SEARCH.get() && fromSearch)));
        }

        @Override
        public boolean online() {
            return Utils.isInternetReachable();
        }

        @Override
        public void fetch(String id, BooleanSupplier cancelled, Runnable completed) {
            ChannelSearchVideoDetailsRequest.fetch(List.of(id), cancelled, done -> State.main.post(completed));
        }
    };

    static final long RETRY_MS = 3 * 60_000;
    private static final long DWELL_MS = 300;

    private static long retryAt(String id) {
        Long failed = State.failures.get(id);
        return failed == null ? State.pauseUntil : Math.max(State.pauseUntil, failed + RETRY_MS);
    }

    /** Register only while offline, once for all cards. Never reset server throttling on a layout. */
    private static void waitForNetwork() {
        if (State.waitingForNetwork) return;
        ConnectivityManager manager = Utils.getContext().getSystemService(ConnectivityManager.class);
        if (manager == null) return;
        try {
            manager.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback() {
                private boolean finished;

                @Override
                public void onCapabilitiesChanged(@NonNull Network network,
                                                  @NonNull NetworkCapabilities capabilities) {
                    if (finished || !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) return;
                    finished = true;
                    manager.unregisterNetworkCallback(this);
                    State.main.post(() -> {
                        State.waitingForNetwork = false;
                        for (List<Badge> row : State.rows.values()) {
                            for (Badge badge : row) badge.schedule();
                        }
                    });
                }
            });
            State.waitingForNetwork = true;
        } catch (RuntimeException ex) {
            Logger.printDebug(() -> "Could not watch network for Shorts durations", ex);
        }
    }

    public static void playbackChanged() {
        for (List<Badge> row : State.rows.values()) {
            for (Badge badge : row) badge.playbackChanged();
        }
    }

    /** A stopped window can stay attached and deliver no further draw or scroll callbacks. */
    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private static final class WindowVisibility implements ViewTreeObserver.OnWindowVisibilityChangeListener,
            Runnable {
        private final Badge badge;
        private final WeakReference<ViewTreeObserver> observer;

        WindowVisibility(Badge badge, ViewTreeObserver observer) {
            this.badge = badge;
            this.observer = new WeakReference<>(observer);
            observer.addOnWindowVisibilityChangeListener(this);
        }

        @Override
        public void onWindowVisibilityChanged(int visibility) {
            badge.windowVisibility(visibility == View.VISIBLE);
        }

        @Override
        public void run() {
            ViewTreeObserver tree = observer.get();
            if (tree != null && tree.isAlive()) tree.removeOnWindowVisibilityChangeListener(this);
        }
    }

    /** Earlier Android versions have no window visibility listener. Observe only the card's activity. */
    private static final class ActivityVisibility implements Application.ActivityLifecycleCallbacks, Runnable {
        private final Badge badge;
        private final Application application;

        ActivityVisibility(Badge badge, Application application) {
            this.badge = badge;
            this.application = application;
            application.registerActivityLifecycleCallbacks(this);
        }

        private void update(Activity activity, boolean visible) {
            View root = badge.owner.get();
            if (root == null) {
                run();
            } else if (root.getRootView() == activity.getWindow().peekDecorView()) {
                badge.windowVisibility(visible);
            }
        }

        @Override public void onActivityStarted(Activity activity) { update(activity, true); }
        @Override public void onActivityStopped(Activity activity) { update(activity, false); }
        @Override public void onActivityCreated(Activity activity, Bundle state) {}
        @Override public void onActivityResumed(Activity activity) {}
        @Override public void onActivityPaused(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        @Override public void onActivityDestroyed(Activity activity) {}

        @Override
        public void run() {
            application.unregisterActivityLifecycleCallbacks(this);
        }
    }

    static final class Badge extends Drawable implements View.OnAttachStateChangeListener, Runnable,
            ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnScrollChangedListener {
        private final Source source;
        @Nullable private final ShortsBinding binding;
        @Nullable private Runnable unwatchWindow;
        private boolean hidden;
        private final WeakReference<ViewGroup> owner;
        private final Paint background = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF area = new RectF();
        private final float[] corners = new float[8];
        private final GlassThumbnailBadgesPatch.Glass glass = GlassThumbnailBadgesPatch.ENABLED
                ? new GlassThumbnailBadgesPatch.Glass() : null;
        private int alpha = 255;
        @Nullable private ValueAnimator fade;
        @Nullable private String value;
        @Nullable private String id;
        private boolean scheduled;
        private int failures;
        @Nullable private volatile Lookup request;
        @Nullable private ShortsCardLayout.Slot slot;
        @Nullable private ShortsCardLayout.LithoTile tile;

        Badge(ViewGroup root, Source source, @Nullable ShortsBinding binding) {
            this.source = source;
            this.binding = binding;
            owner = new WeakReference<>(root);
            text.setColor(Color.WHITE);
            text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            root.addOnAttachStateChangeListener(this);
            root.getOverlay().add(this);
        }

        void bind(ViewGroup root, String videoId, Rect image, int titleTop, float density) {
            if (!videoId.equals(id)) {
                reset();
                id = videoId;
            }
            int height = Math.round(18 * density);
            int margin = Math.round(6 * density);
            text.setTextSize(FeedViewCountPatch.getBadgeTextSize(root, height));
            boolean pending = value == null;
            if (pending) value = source.duration(videoId);
            int width = Math.round(text.measureText(value == null ? "0:00" : value)
                    + 2 * FeedViewCountPatch.PADDING_DP * density);
            int left = root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL
                    ? image.left + margin : image.right - margin - width;
            int bottom = Math.min(titleTop, image.bottom) - margin;
            Rect old = getBounds();
            if (old.left != left || old.bottom != bottom || old.width() != width || old.height() != height) {
                // Drawable.setBounds invalidates the old rectangle. A paint-only move also needs the new one.
                setBounds(left, bottom - height, left + width, bottom);
                if (!pending) invalidateSelf();
            }
            if (glass != null) glass.onCardRechecked(root);
            if (value == null) {
                watchWindow(root);
                if (request != null) checkViewport();
                else schedule();
            } else if (pending) {
                cancelFetch();
                stopWatchingWindow();
                invalidateSelf();
            }
        }

        private boolean current() {
            return binding == null || binding.current();
        }

        // UI thread only. Worker cancellation uses the volatile request and model tokens instead.
        private boolean imageCurrent(ViewGroup root) {
            if (binding == null) return tile == null || tile.current(root);
            if (slot == null) return false;
            boolean changed = slot.changedText(root, null);
            if (!changed && slot.current(root)) {
                if (slot.stylesChanged && binding.current()) requestPaintLayout(root, binding);
                return true;
            }
            if (binding.current() && (slot.unexpectedTimer || changed)) {
                requestPaintLayout(root, binding);
            }
            return false;
        }

        private void watchWindow(ViewGroup root) {
            if (unwatchWindow != null || !root.isAttachedToWindow()) return;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                unwatchWindow = new WindowVisibility(this, root.getViewTreeObserver());
            } else if (root.getContext().getApplicationContext() instanceof Application app) {
                unwatchWindow = new ActivityVisibility(this, app);
            }
        }

        private void stopWatchingWindow() {
            if (unwatchWindow != null) unwatchWindow.run();
            unwatchWindow = null;
            hidden = false;
        }

        void windowVisibility(boolean visible) {
            hidden = !visible;
            if (hidden) cancelFetch();
            else schedule();
        }

        void schedule() {
            if (hidden || !current() || id == null || value != null || scheduled
                    || request != null || failures >= 2) return;
            long delay = Math.max(DWELL_MS, retryAt(id) - SystemClock.uptimeMillis());
            scheduled = State.main.postDelayed(this, delay);
        }

        private boolean visible(ViewGroup root) {
            return root.isShown() && root.getWindowVisibility() == View.VISIBLE
                    && root.getLocalVisibleRect(State.visible) && Rect.intersects(State.visible, getBounds());
        }

        // The worker cannot read views. Revoke its token as soon as scrolling or clipping hides the badge.
        private void checkViewport() {
            ViewGroup root = owner.get();
            Lookup token = request;
            if (token == null) return;
            if (root != null && imageCurrent(root) && visible(root)) {
                // A resize can retain the bitmap and the queued lookup but replace the slot. Publish
                // only after validating the new mounted geometry, including both search members.
                if (token.requestedSlot != slot) token.requestedSlot = slot;
                return;
            }
            cancelFetch();
            if (root != null) FeedVideoCardsPatch.scheduleScrollCheck(root);
        }

        @Override
        public boolean onPreDraw() {
            checkViewport();
            return true;
        }

        @Override
        public void onScrollChanged() {
            checkViewport();
        }

        private void cancelFetch() {
            if (scheduled) State.main.removeCallbacks(this);
            scheduled = false;
            if (request == null) return;
            request = null;
            ViewGroup root = owner.get();
            if (root == null) return;
            ViewTreeObserver observer = root.getViewTreeObserver();
            if (observer.isAlive()) {
                observer.removeOnPreDrawListener(this);
                observer.removeOnScrollChangedListener(this);
            }
        }

        @Override
        public void run() {
            scheduled = false;
            ViewGroup root = owner.get();
            String videoId = id;
            if (!current() || hidden || videoId == null || root == null || !Settings.FEED_SHORTS_DURATION.get()) {
                return;
            }
            if (!imageCurrent(root) || (slot != null && slot.stylesChanged)) return;
            if (!visible(root)) {
                FeedVideoCardsPatch.scheduleScrollCheck(root);
                return;
            }
            if (value != null) return;
            value = source.duration(videoId);
            if (value != null) {
                stopWatchingWindow();
                invalidateSelf();
                return;
            }
            boolean fromSearch = GhostPlayPatch.isEnabled() && NavigationBar.isSearchBarActive();
            if (source.blocked(videoId, fromSearch) || FeedVideoCardsPatch.isPlayingInline(videoId)) return;
            if (SystemClock.uptimeMillis() < retryAt(videoId)) {
                schedule();
                return;
            }
            if (!source.online()) {
                waitForNetwork();
                return;
            }
            Lookup token = new Lookup(videoId, fromSearch);
            request = token;
            ViewTreeObserver observer = root.getViewTreeObserver();
            observer.addOnScrollChangedListener(this);
            observer.addOnPreDrawListener(this);
            source.fetch(videoId, token, token);
        }

        private final class Lookup implements BooleanSupplier, Runnable {
            final String videoId;
            final boolean fromSearch;
            volatile boolean cancelled;
            volatile boolean leaseCancelled;
            @Nullable volatile ShortsCardLayout.Slot requestedSlot = slot;
            @Nullable final ShortsImageProof lithoProof = tile == null ? null : tile.proof;

            Lookup(String videoId, boolean fromSearch) {
                this.videoId = videoId;
                this.fromSearch = fromSearch;
            }

            @Override
            public boolean getAsBoolean() {
                // The worker can observe Ghost mode even if it is turned off before completion reaches the UI.
                if (request != this || !current() || !Settings.FEED_SHORTS_DURATION.get()) {
                    cancelled = true;
                    return true;
                }
                ShortsCardLayout.Slot snapshot = requestedSlot;
                if (snapshot != null && !snapshot.lookupCurrent()) leaseCancelled = true;
                if (lithoProof != null && !lithoProof.current()) leaseCancelled = true;
                cancelled = leaseCancelled || elements().duration(videoId) != null
                        || source.blocked(videoId, fromSearch) || request != this || !current()
                        || snapshot != requestedSlot;
                return cancelled;
            }

            @Override
            public void run() {
                complete(videoId, this, fromSearch);
            }
        }

        private void complete(String videoId, Lookup token, boolean fromSearch) {
            if (request != token) return;
            cancelFetch();
            if (!current() || value != null || !Settings.FEED_SHORTS_DURATION.get()) return;
            ViewGroup root = owner.get();
            if (root == null || !imageCurrent(root)) return;
            value = source.duration(videoId);
            if (value == null) {
                if (source.blocked(videoId, fromSearch)) return;
                if (token.cancelled) {
                    // Never retry against the same revoked snapshot. Only the UI can distinguish an
                    // expired lease on a departed layer from a still-mounted obstruction.
                    if (token.leaseCancelled && binding != null) requestPaintLayout(root, binding);
                    else schedule();
                    return;
                }
                if (!source.online()) {
                    waitForNetwork();
                    return;
                }
                long now = SystemClock.uptimeMillis();
                if (now >= retryAt(videoId)) {
                    State.failures.put(videoId, now);
                    if (++State.failedInRow >= 5) {
                        State.failedInRow = 0;
                        State.pauseUntil = now + RETRY_MS;
                    }
                }
                // One automatic retry per binding, even if another badge recorded the shared failure first.
                failures++;
                schedule();
                return;
            }
            stopWatchingWindow();
            State.failures.remove(videoId);
            State.failedInRow = 0;
            fade = ValueAnimator.ofInt(0, 255);
            fade.setDuration(FeedVideoCardsPatch.BADGE_FADE_IN_MS);
            fade.addUpdateListener(animation -> setAlpha((int) animation.getAnimatedValue()));
            fade.start();
        }

        void playbackChanged() {
            invalidateSelf();
            schedule();
        }

        private void reset() {
            cancelFetch();
            stopWatchingWindow();
            failures = 0;
            id = null;
            value = null;
            tile = null;
            if (fade != null) fade.end();
            fade = null;
            if (glass != null) glass.release();
            invalidateSelf();
        }

        void remove(ViewGroup root) {
            reset();
            root.removeOnAttachStateChangeListener(this);
            root.getOverlay().remove(this);
        }

        @Override
        public void onViewAttachedToWindow(@NonNull View view) {
            FeedVideoCardsPatch.requestUpdate((ViewGroup) view);
        }

        @Override
        public void onViewDetachedFromWindow(@NonNull View view) {
            reset();
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            ViewGroup root = owner.get();
            if (!current() || value == null || root == null || GlassThumbnailBadgesPatch.isDrawingCopy()
                    || !imageCurrent(root) || FeedVideoCardsPatch.isPlayingInline(id)) return;
            Rect bounds = getBounds();
            area.set(bounds);
            if (glass != null) Arrays.fill(corners, GlassThumbnailBadgesPatch.getCornerRadius(bounds.height()));
            if (glass == null || !glass.draw(canvas, root, area, corners, 0, 0, alpha, false)) {
                background.setAlpha(166 * alpha / 255);
                float radius = area.height() / 2;
                canvas.drawRoundRect(area, radius, radius, background);
            }
            text.setAlpha(alpha);
            float baseline = area.centerY() - (text.ascent() + text.descent()) / 2;
            canvas.drawText(value, area.centerX(), baseline, text);
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = alpha;
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {
            text.setColorFilter(filter);
            background.setColorFilter(filter);
            invalidateSelf();
        }

        @Deprecated
        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
