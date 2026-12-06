/*
 * Rambler Bangla - Tap-and-hold drag-to-reorder runtime for Gboard 18.5.4 Clipboard.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors (GPL-3.0).
 */
package dev.abotmaker.ramblerenhancements;

import android.content.ContentProviderOperation;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Enables tap-and-hold drag-to-reorder on Gboard's clipboard RecyclerView while preserving:
 * <ul>
 *   <li>Swipe left/right to delete with Undo toast</li>
 *   <li>Stationary tap-and-hold (without dragging) to open Gboard's Pin / Delete / Paste menu</li>
 *   <li>Section boundaries (Pinned stays in Pinned, Recent stays in Recent; headers stay locked)</li>
 *   <li>Persistent order across reopens/reboots via ClipboardContentProvider timestamp reassignment</li>
 * </ul>
 */
public final class RamblerClipboardReorderRuntime {
    private static final String TAG = "RamblerClipReorder";

    /** ItemTouchHelper.UP | DOWN | LEFT | RIGHT */
    static final int DRAG_DIRS_ALL = 0x0F;
    /** makeMovementFlags(DRAG_DIRS_ALL, 0) = DRAG_DIRS_ALL | (DRAG_DIRS_ALL << 16) */
    static final int DRAG_MOVEMENT_BITS = DRAG_DIRS_ALL | (DRAG_DIRS_ALL << 16);
    static final int ACTION_STATE_IDLE = 0;
    static final int ACTION_STATE_SWIPE = 1;
    static final int ACTION_STATE_DRAG = 2;
    private static final long MAIN_SYNC_TIMEOUT_MS = 2_000L;
    private static final Object NOT_FOUND = new Object();

    private static final ExecutorService DB_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Map<Object, DragSession> SESSIONS =
            Collections.synchronizedMap(new WeakHashMap<Object, DragSession>());
    private static final Map<Object, LogicalStamp> LOGICAL_TIMESTAMPS =
            new WeakHashMap<Object, LogicalStamp>();
    private static final AtomicLong PERSIST_GENERATION = new AtomicLong(0L);
    private static final Map<Class<?>, Object> HOLDER_ITEM_VIEW_FIELDS =
            new ConcurrentHashMap<Class<?>, Object>();
    private static final Map<Class<?>, Object> HOLDER_ADAPTER_POS_METHODS =
            new ConcurrentHashMap<Class<?>, Object>();
    private static volatile AdapterReflection cachedReflection;

    private RamblerClipboardReorderRuntime() {
    }

    private static final class LogicalStamp {
        final long millis;
        final long generation;

        LogicalStamp(long millis, long generation) {
            this.millis = millis;
            this.generation = generation;
        }
    }

    static final class DragSession {
        WeakReference<Object> activeHolder;
        WeakReference<View> attachedItemView;
        View.OnAttachStateChangeListener detachListener;
        ViewTreeObserver.OnWindowFocusChangeListener focusListener;
        boolean movedDuringDrag;
        boolean draggedVisually;
        boolean touchCancelled;
        int lastTargetPosition = -1;
        int cachedTouchSlop = -1;

        Object getActiveHolder() {
            return activeHolder == null ? null : activeHolder.get();
        }

        void setActiveHolder(Object holder) {
            activeHolder = holder == null ? null : new WeakReference<Object>(holder);
        }

        void detachListeners() {
            View v = attachedItemView == null ? null : attachedItemView.get();
            if (v != null) {
                if (detachListener != null) {
                    try {
                        v.removeOnAttachStateChangeListener(detachListener);
                    } catch (Throwable ignored) {
                    }
                }
                if (focusListener != null) {
                    try {
                        ViewTreeObserver vto = v.getViewTreeObserver();
                        if (vto != null && vto.isAlive()) {
                            vto.removeOnWindowFocusChangeListener(focusListener);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            attachedItemView = null;
            detachListener = null;
            focusListener = null;
        }
    }

    static final class ClipTimestampUpdate {
        final Object clip;
        final long originalMillis;
        final long targetMillis;
        final boolean isImage;

        ClipTimestampUpdate(Object clip, long originalMillis, long targetMillis, boolean isImage) {
            this.clip = clip;
            this.originalMillis = originalMillis;
            this.targetMillis = targetMillis;
            this.isImage = isImage;
        }
    }

    interface TimestampRenamer {
        boolean renameImageClip(Object clip, long newMillis);

        void setTextClipTimestamp(Object clip, long newMillis);
    }

    /** Called from patched fqi.i()Z (isLongPressDragEnabled). */
    public static boolean isLongPressDragEnabled(Object adapter) {
        try {
            if (adapter == null) {
                return false;
            }
            AdapterReflection ref = reflectionFor(adapter);
            if (ref == null || ref.isEditMode(adapter)) {
                return false;
            }
            Context context = ref.context(adapter);
            return RamblerEnhancementsSettings.readClipboardDragReorderEnabled(context);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Called from patched fqi.c(RecyclerView, ViewHolder)I (getMovementFlags). */
    public static int computeMovementFlags(Object adapter, Object viewHolder, int stockFlags) {
        if (stockFlags == 0 || adapter == null || viewHolder == null) {
            return stockFlags;
        }
        try {
            if (!isLongPressDragEnabled(adapter)) {
                return stockFlags;
            }
            return stockFlags | DRAG_MOVEMENT_BITS;
        } catch (Throwable ignored) {
            return stockFlags;
        }
    }

    /** Called from patched fqi.f(ViewHolder, int)V (onSelectedChanged). */
    public static void onSelectedChanged(Object adapter, Object viewHolder, int actionState) {
        if (adapter == null) {
            return;
        }
        try {
            DragSession session = sessionFor(adapter);
            if (actionState == ACTION_STATE_IDLE) {
                Object active = viewHolder != null ? viewHolder : session.getActiveHolder();
                if (active != null) {
                    View itemView = holderItemView(active);
                    resetItemViewVisuals(itemView);
                    if (itemView != null
                            && (!itemView.isAttachedToWindow()
                                    || !itemView.hasWindowFocus()
                                    || itemView.getWindowVisibility() != View.VISIBLE
                                    || !itemView.isShown())) {
                        session.touchCancelled = true;
                    }
                }
                if (viewHolder != null && viewHolder != active) {
                    resetItemViewVisuals(holderItemView(viewHolder));
                }
                return;
            }
            if (actionState != ACTION_STATE_DRAG || viewHolder == null) {
                Object prev = session.getActiveHolder();
                if (prev != null) {
                    resetItemViewVisuals(holderItemView(prev));
                }
                session.detachListeners();
                session.touchCancelled = true;
                return;
            }

            Object previousHolder = session.getActiveHolder();
            if (previousHolder != null && previousHolder != viewHolder) {
                resetItemViewVisuals(holderItemView(previousHolder));
            }
            session.detachListeners();

            session.setActiveHolder(viewHolder);
            session.movedDuringDrag = false;
            session.draggedVisually = false;
            session.touchCancelled = false;
            session.lastTargetPosition = holderAdapterPosition(viewHolder);
            final View itemView = holderItemView(viewHolder);
            if (itemView != null) {
                itemView.setScaleX(1.03f);
                itemView.setScaleY(1.03f);
                itemView.setAlpha(0.94f);
                attachDragCleanupListeners(session, viewHolder, itemView);
                try {
                    itemView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                } catch (Throwable ignored) {
                    // Best-effort haptic lift.
                }
            }
        } catch (Throwable err) {
            logWarn("onSelectedChanged failed", err);
        }
    }

    /** Called from patched fqi.e(...)V when actionState == ACTION_STATE_DRAG. */
    public static void onDragDraw(Object adapter, Object viewHolder, float dX, float dY) {
        if (adapter == null || viewHolder == null) {
            return;
        }
        try {
            View itemView = holderItemView(viewHolder);
            if (itemView != null) {
                itemView.setAlpha(0.94f);
                DragSession session = sessionFor(adapter);
                if (session.getActiveHolder() == viewHolder && !session.draggedVisually) {
                    int slop = session.cachedTouchSlop;
                    if (slop <= 0) {
                        slop = 16;
                        try {
                            Context ctx = itemView.getContext();
                            if (ctx != null) {
                                slop = Math.max(8, ViewConfiguration.get(ctx).getScaledTouchSlop());
                            }
                        } catch (Throwable ignored) {
                            // Use fallback slop.
                        }
                        session.cachedTouchSlop = slop;
                    }
                    if (Math.abs(dX) > slop || Math.abs(dY) > slop) {
                        session.draggedVisually = true;
                    }
                }
            }
        } catch (Throwable err) {
            logWarn("onDragDraw failed", err);
        }
    }

    /** Called from patched fqi.j(RecyclerView, ViewHolder, ViewHolder)Z (onMove). */
    @SuppressWarnings("unchecked")
    public static boolean onMove(Object adapter, Object recyclerView, Object sourceHolder, Object targetHolder) {
        if (adapter == null || sourceHolder == null || targetHolder == null) {
            return false;
        }
        try {
            AdapterReflection ref = reflectionFor(adapter);
            if (ref == null || ref.isEditMode(adapter)) {
                return false;
            }
            Context context = ref.context(adapter);
            if (!RamblerEnhancementsSettings.readClipboardDragReorderEnabled(context)) {
                return false;
            }
            int fromPos = holderAdapterPosition(sourceHolder);
            int toPos = holderAdapterPosition(targetHolder);
            List<Object> items = ref.items(adapter);
            if (items == null || !canMoveWithinSameSection(ref, items, fromPos, toPos)) {
                return false;
            }
            Object moved = items.remove(fromPos);
            items.add(toPos, moved);
            ref.notifyItemMoved(adapter, fromPos, toPos);

            DragSession session = sessionFor(adapter);
            session.movedDuringDrag = true;
            session.draggedVisually = true;
            session.lastTargetPosition = toPos;
            return true;
        } catch (Throwable err) {
            logWarn("onMove failed", err);
            return false;
        }
    }

    /** Called from patched fqi.d(RecyclerView, ViewHolder)V (clearView). */
    public static void onClearView(Object adapter, Object recyclerView, Object viewHolder) {
        final View itemView = viewHolder != null ? holderItemView(viewHolder) : null;
        resetItemViewVisuals(itemView);
        if (adapter == null) {
            return;
        }
        try {
            DragSession session = sessionFor(adapter);
            boolean wasThisDrag = viewHolder != null && session.getActiveHolder() == viewHolder;
            boolean moved = session.movedDuringDrag;
            boolean draggedVisually = session.draggedVisually;
            boolean touchCancelled = session.touchCancelled;
            int targetPos = session.lastTargetPosition;
            if (wasThisDrag) {
                session.detachListeners();
                session.setActiveHolder(null);
                session.movedDuringDrag = false;
                session.draggedVisually = false;
                session.touchCancelled = false;
                session.lastTargetPosition = -1;
            }
            if (!wasThisDrag) {
                return;
            }
            if (moved) {
                persistSectionOrder(adapter, viewHolder, targetPos);
            } else if (!draggedVisually && !touchCancelled && itemView != null) {
                boolean recyclerActive = !(recyclerView instanceof View)
                        || isViewActiveForLongClick((View) recyclerView);
                if (recyclerActive && isViewActiveForLongClick(itemView)) {
                    // Stationary tap-and-hold: preserve Gboard's stock Pin / Paste / Delete popup,
                    // never firing on cancelled, detached, or unfocused touches.
                    itemView.post(() -> {
                        try {
                            if (isViewActiveForLongClick(itemView)) {
                                itemView.performLongClick();
                            }
                        } catch (Throwable ignored) {
                            // Never disrupt clipboard UI.
                        }
                    });
                }
            }
        } catch (Throwable err) {
            logWarn("onClearView failed", err);
        }
    }

    private static void attachDragCleanupListeners(
            final DragSession session, final Object viewHolder, final View itemView) {
        try {
            View.OnAttachStateChangeListener attachListener =
                    new View.OnAttachStateChangeListener() {
                        @Override
                        public void onViewAttachedToWindow(View v) {
                        }

                        @Override
                        public void onViewDetachedFromWindow(View v) {
                            resetItemViewVisuals(v);
                            if (session.getActiveHolder() == viewHolder) {
                                session.touchCancelled = true;
                            }
                            session.detachListeners();
                        }
                    };
            itemView.addOnAttachStateChangeListener(attachListener);
            session.attachedItemView = new WeakReference<View>(itemView);
            session.detachListener = attachListener;

            ViewTreeObserver vto = itemView.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                ViewTreeObserver.OnWindowFocusChangeListener focusListener = hasFocus -> {
                    if (!hasFocus && session.getActiveHolder() == viewHolder) {
                        session.touchCancelled = true;
                        resetItemViewVisuals(itemView);
                    }
                };
                vto.addOnWindowFocusChangeListener(focusListener);
                session.focusListener = focusListener;
            }
        } catch (Throwable ignored) {
            // Best-effort detach/focus guard.
        }
    }

    private static boolean isViewActiveForLongClick(View view) {
        return view != null
                && view.isAttachedToWindow()
                && view.hasWindowFocus()
                && view.getWindowVisibility() == View.VISIBLE
                && view.isShown();
    }

    private static void resetItemViewVisuals(View itemView) {
        if (itemView == null) {
            return;
        }
        try {
            itemView.setScaleX(1.0f);
            itemView.setScaleY(1.0f);
            itemView.setAlpha(1.0f);
        } catch (Throwable ignored) {
            // Best-effort visual reset.
        }
    }

    /**
     * Pure helper (unit-tested): assigns strictly descending timestamps from the existing
     * section timestamps so reordered items persist in exact drag order without altering
     * recent-item TTL windows.
     */
    static long[] computeStrictlyDescendingTimestamps(long[] originalSectionMillis) {
        if (originalSectionMillis == null || originalSectionMillis.length == 0) {
            return new long[0];
        }
        long[] sorted = Arrays.copyOf(originalSectionMillis, originalSectionMillis.length);
        Arrays.sort(sorted);
        long[] desc = new long[sorted.length];
        for (int i = 0; i < sorted.length; i++) {
            desc[i] = sorted[sorted.length - 1 - i];
        }
        for (int i = 1; i < desc.length; i++) {
            if (desc[i] >= desc[i - 1]) {
                desc[i] = desc[i - 1] - 1L;
            }
        }
        return desc;
    }

    /**
     * Pure helper (unit-tested): computes pairwise-distinct temporary timestamps guaranteed not
     * to collide with any timestamp in {@code forbiddenMillis}, used to stage image clip renames
     * without clip A ever overwriting clip B's backing file.
     */
    static long[] computeNonCollidingTempTimestamps(int count, long[] forbiddenMillis) {
        if (count <= 0) {
            return new long[0];
        }
        Set<Long> forbidden = new HashSet<Long>(
                forbiddenMillis == null ? 1 : (forbiddenMillis.length * 2 + 1));
        long maxTs = 0L;
        if (forbiddenMillis != null) {
            for (long ts : forbiddenMillis) {
                forbidden.add(Long.valueOf(ts));
                if (ts > maxTs) {
                    maxTs = ts;
                }
            }
        }
        long[] temps = new long[count];
        long candidate = maxTs <= Long.MAX_VALUE - 3_600_000L - count
                ? (maxTs + 3_600_000L)
                : 1L;
        for (int i = 0; i < count; i++) {
            while (candidate <= 0L || forbidden.contains(Long.valueOf(candidate))) {
                candidate = (candidate == Long.MAX_VALUE) ? 1L : (candidate + 1L);
            }
            temps[i] = candidate;
            forbidden.add(Long.valueOf(candidate));
            candidate = (candidate == Long.MAX_VALUE) ? 1L : (candidate + 1L);
        }
        return temps;
    }

    /**
     * Pure helper (unit-tested): executes two-phase timestamp updates for image clips (staging to
     * non-colliding temp timestamps first, then to final target timestamps) and single-phase
     * updates for text clips, returning the clips that were updated and should be persisted.
     */
    static List<Object> executeTwoPhaseUpdates(
            List<ClipTimestampUpdate> updates,
            long[] allExistingMillis,
            TimestampRenamer renamer) {
        return executeTwoPhaseUpdates(updates, allExistingMillis, null, renamer);
    }

    static List<Object> executeTwoPhaseUpdates(
            List<ClipTimestampUpdate> updates,
            long[] allExistingMillis,
            long[] unchangedImageMillis,
            TimestampRenamer renamer) {
        if (updates == null || updates.isEmpty() || renamer == null) {
            return Collections.emptyList();
        }
        List<ClipTimestampUpdate> imageUpdates = new ArrayList<ClipTimestampUpdate>();
        List<ClipTimestampUpdate> textUpdates = new ArrayList<ClipTimestampUpdate>();
        for (ClipTimestampUpdate u : updates) {
            if (u == null || u.clip == null) {
                continue;
            }
            if (u.isImage) {
                imageUpdates.add(u);
            } else {
                textUpdates.add(u);
            }
        }

        List<Object> updatedClips = new ArrayList<Object>(updates.size());
        if (!imageUpdates.isEmpty()) {
            int existingLen = allExistingMillis == null ? 0 : allExistingMillis.length;
            int unchangedImgLen = unchangedImageMillis == null ? 0 : unchangedImageMillis.length;
            long[] forbidden = new long[existingLen + unchangedImgLen + updates.size() * 2];
            int idx = 0;
            if (allExistingMillis != null) {
                System.arraycopy(allExistingMillis, 0, forbidden, 0, existingLen);
                idx = existingLen;
            }
            if (unchangedImageMillis != null) {
                System.arraycopy(unchangedImageMillis, 0, forbidden, idx, unchangedImgLen);
                idx += unchangedImgLen;
            }
            Set<Long> updatedOriginalTimestamps = new HashSet<Long>(updates.size() * 2 + 1);
            for (ClipTimestampUpdate u : updates) {
                if (u != null) {
                    forbidden[idx++] = u.originalMillis;
                    forbidden[idx++] = u.targetMillis;
                    updatedOriginalTimestamps.add(Long.valueOf(u.originalMillis));
                }
            }
            long[] tempMillis = computeNonCollidingTempTimestamps(imageUpdates.size(), forbidden);
            // Reference-counted occupancy map so duplicate originalMillis values are never
            // prematurely freed when only the first duplicate image clip moves to its temp slot.
            Map<Long, Integer> occupiedImageCounts = new HashMap<Long, Integer>(
                    (imageUpdates.size() + unchangedImgLen + existingLen) * 2 + 1);
            if (unchangedImageMillis != null) {
                for (long ts : unchangedImageMillis) {
                    incrementOccupancy(occupiedImageCounts, ts);
                }
            } else if (allExistingMillis != null) {
                // When caller did not separate unchanged images from text, conservatively protect
                // every existing timestamp that does not belong to a clip being updated here.
                for (long ts : allExistingMillis) {
                    if (!updatedOriginalTimestamps.contains(Long.valueOf(ts))) {
                        incrementOccupancy(occupiedImageCounts, ts);
                    }
                }
            }
            for (ClipTimestampUpdate u : imageUpdates) {
                incrementOccupancy(occupiedImageCounts, u.originalMillis);
            }
            boolean[] movedToTemp = new boolean[imageUpdates.size()];
            // Phase 1: move every changed image clip to a unique non-colliding temporary timestamp.
            for (int i = 0; i < imageUpdates.size(); i++) {
                ClipTimestampUpdate u = imageUpdates.get(i);
                if (renamer.renameImageClip(u.clip, tempMillis[i])) {
                    movedToTemp[i] = true;
                    decrementOccupancy(occupiedImageCounts, u.originalMillis);
                    incrementOccupancy(occupiedImageCounts, tempMillis[i]);
                }
            }
            // Compute minimum positive timestamp across existing/target slots for safe rollback
            // fallback (never leaving a partially failed clip pinned +1h in the future).
            long minExistingPos = Long.MAX_VALUE;
            for (int i = 0; i < idx; i++) {
                if (forbidden[i] > 0L && forbidden[i] < minExistingPos) {
                    minExistingPos = forbidden[i];
                }
            }
            // Phase 2: move staged image clips to their final target timestamps without overwriting.
            for (int i = 0; i < imageUpdates.size(); i++) {
                if (!movedToTemp[i]) {
                    continue;
                }
                ClipTimestampUpdate u = imageUpdates.get(i);
                boolean placedFinal = !isTimestampOccupied(occupiedImageCounts, u.targetMillis)
                        && renamer.renameImageClip(u.clip, u.targetMillis);
                if (placedFinal) {
                    decrementOccupancy(occupiedImageCounts, tempMillis[i]);
                    incrementOccupancy(occupiedImageCounts, u.targetMillis);
                    updatedClips.add(u.clip);
                    continue;
                }
                // Roll back to original timestamp if free so clip never stays pinned +1h in future.
                if (!isTimestampOccupied(occupiedImageCounts, u.originalMillis)
                        && renamer.renameImageClip(u.clip, u.originalMillis)) {
                    decrementOccupancy(occupiedImageCounts, tempMillis[i]);
                    incrementOccupancy(occupiedImageCounts, u.originalMillis);
                    updatedClips.add(u.clip);
                    continue;
                }
                // Last-resort safe fallback below section minimum (never future-pinned).
                boolean placedFallback = false;
                long searchCeiling = minExistingPos;
                for (int attempt = 0; attempt < 4; attempt++) {
                    long fallbackBelow = findFreeFallbackBelow(searchCeiling, occupiedImageCounts);
                    if (fallbackBelow <= 0L) {
                        break;
                    }
                    if (renamer.renameImageClip(u.clip, fallbackBelow)) {
                        decrementOccupancy(occupiedImageCounts, tempMillis[i]);
                        incrementOccupancy(occupiedImageCounts, fallbackBelow);
                        placedFallback = true;
                        break;
                    }
                    searchCeiling = fallbackBelow;
                }
                if (placedFallback) {
                    updatedClips.add(u.clip);
                } else {
                    // Never persist a +1h tempMillis timestamp into the clipboard DB on failure.
                    logWarn("Image clip fallback rename failed; skipping DB persist to avoid future-pinning", null);
                }
            }
        }
        for (ClipTimestampUpdate u : textUpdates) {
            renamer.setTextClipTimestamp(u.clip, u.targetMillis);
            updatedClips.add(u.clip);
        }
        return updatedClips;
    }

    private static void incrementOccupancy(Map<Long, Integer> map, long ts) {
        Long key = Long.valueOf(ts);
        Integer prev = map.get(key);
        map.put(key, Integer.valueOf(prev == null ? 1 : (prev.intValue() + 1)));
    }

    private static void decrementOccupancy(Map<Long, Integer> map, long ts) {
        Long key = Long.valueOf(ts);
        Integer prev = map.get(key);
        if (prev == null || prev.intValue() <= 1) {
            map.remove(key);
        } else {
            map.put(key, Integer.valueOf(prev.intValue() - 1));
        }
    }

    private static boolean isTimestampOccupied(Map<Long, Integer> map, long ts) {
        Integer count = map.get(Long.valueOf(ts));
        return count != null && count.intValue() > 0;
    }

    private static long findFreeFallbackBelow(long minPositiveTs, Map<Long, Integer> occupied) {
        if (minPositiveTs == Long.MAX_VALUE || minPositiveTs <= 1L) {
            return -1L;
        }
        long candidate = minPositiveTs - 1L;
        int attempts = 0;
        while (candidate >= 1L && attempts < 1024) {
            if (!isTimestampOccupied(occupied, candidate)) {
                return candidate;
            }
            candidate--;
            attempts++;
        }
        return -1L;
    }

    /**
     * Pure helper (unit-tested): validates that {@code fromPos} and {@code toPos} belong to the
     * same contiguous non-header section (Recent ↔ Recent or Pinned ↔ Pinned).
     */
    static boolean canMoveWithinSameSection(int[] sectionKinds, int fromPos, int toPos) {
        if (sectionKinds == null || fromPos < 0 || toPos < 0
                || fromPos >= sectionKinds.length || toPos >= sectionKinds.length
                || fromPos == toPos) {
            return false;
        }
        int kind = sectionKinds[fromPos];
        if (kind <= 0 || sectionKinds[toPos] != kind) {
            return false;
        }
        int lo = Math.min(fromPos, toPos);
        int hi = Math.max(fromPos, toPos);
        for (int i = lo; i <= hi; i++) {
            if (sectionKinds[i] != kind) {
                return false;
            }
        }
        return true;
    }

    private static boolean canMoveWithinSameSection(
            AdapterReflection ref, List<Object> items, int fromPos, int toPos) throws Throwable {
        if (fromPos < 0 || toPos < 0 || fromPos >= items.size() || toPos >= items.size() || fromPos == toPos) {
            return false;
        }
        int kind = ref.sectionKind(items.get(fromPos));
        if (kind <= 0 || ref.sectionKind(items.get(toPos)) != kind) {
            return false;
        }
        int lo = Math.min(fromPos, toPos);
        int hi = Math.max(fromPos, toPos);
        for (int i = lo; i <= hi; i++) {
            if (ref.sectionKind(items.get(i)) != kind) {
                return false;
            }
        }
        return true;
    }

    private static void persistSectionOrder(Object adapter, Object viewHolder, int fallbackPos) {
        try {
            AdapterReflection ref = reflectionFor(adapter);
            if (ref == null) {
                return;
            }
            Context context = ref.context(adapter);
            List<Object> items = ref.items(adapter);
            if (context == null || items == null || items.isEmpty()) {
                return;
            }
            int pos = holderAdapterPosition(viewHolder);
            if (pos < 0 || pos >= items.size()) {
                pos = fallbackPos;
            }
            if (pos < 0 || pos >= items.size()) {
                return;
            }
            int kind = ref.sectionKind(items.get(pos));
            if (kind <= 0) {
                return;
            }
            int start = pos;
            while (start > 0 && ref.sectionKind(items.get(start - 1)) == kind) {
                start--;
            }
            int end = pos;
            while (end + 1 < items.size() && ref.sectionKind(items.get(end + 1)) == kind) {
                end++;
            }
            int count = end - start + 1;
            if (count < 2) {
                return;
            }
            final List<Object> allClipsSnapshot = new ArrayList<Object>(items.size());
            for (int i = 0; i < items.size(); i++) {
                Object item = items.get(i);
                if (ref.isClipInstance(item)) {
                    allClipsSnapshot.add(item);
                }
            }

            final List<Object> sectionClips = new ArrayList<Object>(count);
            long[] optimisticOriginalMillis = new long[count];
            for (int i = 0; i < count; i++) {
                Object clip = items.get(start + i);
                sectionClips.add(clip);
                optimisticOriginalMillis[i] = effectiveTimestampMillis(ref, clip);
            }
            long[] optimisticTargets = computeStrictlyDescendingTimestamps(optimisticOriginalMillis);
            boolean anyChange = false;
            for (int i = 0; i < count; i++) {
                if (optimisticOriginalMillis[i] != optimisticTargets[i]) {
                    anyChange = true;
                    break;
                }
            }
            if (!anyChange) {
                return;
            }
            final Object keyboard = ref.keyboard(adapter);
            final long generation = PERSIST_GENERATION.incrementAndGet();
            synchronized (LOGICAL_TIMESTAMPS) {
                for (int i = 0; i < count; i++) {
                    if (optimisticOriginalMillis[i] != optimisticTargets[i]) {
                        LOGICAL_TIMESTAMPS.put(
                                sectionClips.get(i),
                                new LogicalStamp(optimisticTargets[i], generation));
                    }
                }
            }
            final Context appContext = context.getApplicationContext() != null
                    ? context.getApplicationContext()
                    : context;
            final AdapterReflection finalRef = ref;
            DB_EXECUTOR.execute(() -> {
                try {
                    // Re-read live clip timestamps on the main thread inside serialized DB_EXECUTOR
                    // so queued drags never act on stale optimistic state after an earlier rollback.
                    final LiveSectionSnapshot live = readLiveSectionSnapshot(
                            finalRef, allClipsSnapshot, sectionClips);
                    if (live == null || live.updates.isEmpty()) {
                        return;
                    }
                    List<Object> updatedClips = executeTwoPhaseUpdates(
                            live.updates,
                            live.allExistingMillis,
                            live.unchangedImageMillis,
                            new TimestampRenamer() {
                                @Override
                                public boolean renameImageClip(Object clip, long newMillis) {
                                    return runOnMainSync(() ->
                                            finalRef.renameImageClipTimestamp(
                                                    keyboard, clip, newMillis));
                                }

                                @Override
                                public void setTextClipTimestamp(Object clip, long newMillis) {
                                    runOnMainSync(() -> {
                                        finalRef.setClipTimestampFieldOnly(clip, newMillis);
                                        return true;
                                    });
                                }
                            });
                    if (!updatedClips.isEmpty()) {
                        finalRef.persistUpdatedClips(appContext, updatedClips);
                    }
                } catch (Throwable err) {
                    logWarn("Failed to persist reordered clipboard items", err);
                } finally {
                    synchronized (LOGICAL_TIMESTAMPS) {
                        for (int i = 0; i < sectionClips.size(); i++) {
                            Object clip = sectionClips.get(i);
                            LogicalStamp current = LOGICAL_TIMESTAMPS.get(clip);
                            if (current != null && current.generation == generation) {
                                LOGICAL_TIMESTAMPS.remove(clip);
                            }
                        }
                    }
                }
            });
        } catch (Throwable err) {
            logWarn("persistSectionOrder failed", err);
        }
    }

    private interface MainBooleanAction {
        boolean run() throws Throwable;
    }

    private static final class LiveSectionSnapshot {
        final List<ClipTimestampUpdate> updates;
        final long[] allExistingMillis;
        final long[] unchangedImageMillis;

        LiveSectionSnapshot(
                List<ClipTimestampUpdate> updates,
                long[] allExistingMillis,
                long[] unchangedImageMillis) {
            this.updates = updates;
            this.allExistingMillis = allExistingMillis;
            this.unchangedImageMillis = unchangedImageMillis;
        }
    }

    private static LiveSectionSnapshot readLiveSectionSnapshot(
            AdapterReflection ref,
            List<Object> allClips,
            List<Object> sectionClips) {
        final LiveSectionSnapshot[] holder = new LiveSectionSnapshot[1];
        boolean ok = runOnMainSync(() -> {
            int count = sectionClips.size();
            long[] liveSectionMillis = new long[count];
            boolean[] isImages = new boolean[count];
            for (int i = 0; i < count; i++) {
                Object clip = sectionClips.get(i);
                liveSectionMillis[i] = ref.clipTimestampMillis(clip);
                isImages[i] = ref.isImageClip(clip);
            }
            long[] targetMillis = computeStrictlyDescendingTimestamps(liveSectionMillis);
            List<ClipTimestampUpdate> updates = new ArrayList<ClipTimestampUpdate>(count);
            Set<Object> updatedSet = new HashSet<Object>(count * 2 + 1);
            for (int i = 0; i < count; i++) {
                if (liveSectionMillis[i] != targetMillis[i]) {
                    Object clip = sectionClips.get(i);
                    updates.add(new ClipTimestampUpdate(
                            clip, liveSectionMillis[i], targetMillis[i], isImages[i]));
                    updatedSet.add(clip);
                }
            }
            long[] allExisting = new long[allClips.size()];
            List<Long> unchangedImages = new ArrayList<Long>();
            for (int i = 0; i < allClips.size(); i++) {
                Object clip = allClips.get(i);
                long ts = ref.clipTimestampMillis(clip);
                allExisting[i] = ts;
                if (!updatedSet.contains(clip) && ref.isImageClip(clip)) {
                    unchangedImages.add(Long.valueOf(ts));
                }
            }
            long[] unchangedArr = new long[unchangedImages.size()];
            for (int i = 0; i < unchangedImages.size(); i++) {
                unchangedArr[i] = unchangedImages.get(i).longValue();
            }
            holder[0] = new LiveSectionSnapshot(updates, allExisting, unchangedArr);
            return true;
        });
        return ok ? holder[0] : null;
    }

    private static boolean runOnMainSync(MainBooleanAction action) {
        Looper mainLooper = null;
        try {
            mainLooper = Looper.getMainLooper();
        } catch (Throwable ignored) {
        }
        if (mainLooper == null || Looper.myLooper() == mainLooper) {
            try {
                return action.run();
            } catch (Throwable err) {
                logWarn("Main-thread clipboard mutation failed", err);
                return false;
            }
        }
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicBoolean result = new AtomicBoolean(false);
        boolean posted = new Handler(mainLooper).post(() -> {
            try {
                result.set(action.run());
            } catch (Throwable err) {
                logWarn("Main-thread clipboard mutation failed", err);
                result.set(false);
            } finally {
                latch.countDown();
            }
        });
        if (!posted) {
            return false;
        }
        try {
            if (!latch.await(MAIN_SYNC_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                logWarn("Timed out waiting for main-thread clipboard mutation", null);
                return false;
            }
            return result.get();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static long effectiveTimestampMillis(AdapterReflection ref, Object clip) throws Throwable {
        LogicalStamp pending;
        synchronized (LOGICAL_TIMESTAMPS) {
            pending = LOGICAL_TIMESTAMPS.get(clip);
        }
        if (pending != null) {
            return pending.millis;
        }
        return ref.clipTimestampMillis(clip);
    }

    private static DragSession sessionFor(Object adapter) {
        synchronized (SESSIONS) {
            DragSession existing = SESSIONS.get(adapter);
            if (existing == null) {
                existing = new DragSession();
                SESSIONS.put(adapter, existing);
            }
            return existing;
        }
    }

    private static int holderAdapterPosition(Object viewHolder) {
        if (viewHolder == null) {
            return -1;
        }
        try {
            Class<?> cls = viewHolder.getClass();
            Object cached = HOLDER_ADAPTER_POS_METHODS.get(cls);
            Method method;
            if (cached == NOT_FOUND) {
                return -1;
            } else if (cached instanceof Method) {
                method = (Method) cached;
            } else {
                try {
                    method = cls.getMethod("b");
                    HOLDER_ADAPTER_POS_METHODS.put(cls, method);
                } catch (NoSuchMethodException missing) {
                    HOLDER_ADAPTER_POS_METHODS.put(cls, NOT_FOUND);
                    return -1;
                }
            }
            Object res = method.invoke(viewHolder);
            return res instanceof Integer ? ((Integer) res).intValue() : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static View holderItemView(Object viewHolder) {
        if (viewHolder == null) {
            return null;
        }
        Class<?> cls = viewHolder.getClass();
        Object cached = HOLDER_ITEM_VIEW_FIELDS.get(cls);
        Field field = null;
        if (cached == NOT_FOUND) {
            return null;
        } else if (cached instanceof Field) {
            field = (Field) cached;
        } else {
            Class<?> cursor = cls;
            while (cursor != null && cursor != Object.class) {
                try {
                    Field candidate = cursor.getDeclaredField("a");
                    if (View.class.isAssignableFrom(candidate.getType())) {
                        candidate.setAccessible(true);
                        field = candidate;
                        break;
                    }
                } catch (NoSuchFieldException ignored) {
                    // Walk superclass (kr).
                } catch (Throwable ignored) {
                    return null;
                }
                cursor = cursor.getSuperclass();
            }
            HOLDER_ITEM_VIEW_FIELDS.put(cls, field != null ? field : NOT_FOUND);
        }
        if (field == null) {
            return null;
        }
        try {
            Object v = field.get(viewHolder);
            return v instanceof View ? (View) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static AdapterReflection reflectionFor(Object adapter) {
        AdapterReflection cached = cachedReflection;
        if (cached != null && cached.adapterClass == adapter.getClass()) {
            return cached;
        }
        try {
            AdapterReflection created = new AdapterReflection(adapter.getClass());
            cachedReflection = created;
            return created;
        } catch (Throwable err) {
            logWarn("Failed to bind clipboard adapter reflection", err);
            return null;
        }
    }

    private static void logWarn(String message, Throwable err) {
        try {
            Log.w(TAG, message, err);
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    private static final class AdapterReflection {
        final Class<?> adapterClass;
        final Field contextField;
        final Field editModeField;
        final Field itemsField;
        final Field keyboardField;
        final Method notifyItemMovedMethod;

        final Class<?> clipClass;
        final Field clipIdField;
        final Field clipTimestampField;
        final Method clipViewTypeMethod;
        final Method clipIsPinnedMethod;
        final Method clipIsSpecialMethod;
        final Method clipUriMethod;

        final Class<?> queryUtilsClass;
        final Method buildUriMethod;
        final Method buildUpsertOpMethod;
        private volatile InstantReflection cachedInstantReflection;
        private volatile KeyboardRenameCache cachedKeyboardRename;

        private static final class InstantReflection {
            final Class<?> instantClass;
            final Method toEpochMilli;
            final Method ofEpochMilli;

            InstantReflection(Class<?> instantClass, Method toEpochMilli, Method ofEpochMilli) {
                this.instantClass = instantClass;
                this.toEpochMilli = toEpochMilli;
                this.ofEpochMilli = ofEpochMilli;
            }
        }

        private static final class KeyboardRenameCache {
            final Class<?> keyboardClass;
            final Method method;

            KeyboardRenameCache(Class<?> keyboardClass, Method method) {
                this.keyboardClass = keyboardClass;
                this.method = method;
            }
        }

        AdapterReflection(Class<?> adapterClass) throws Throwable {
            this.adapterClass = adapterClass;
            ClassLoader loader = adapterClass.getClassLoader();
            this.contextField = declaredField(adapterClass, "e");
            this.editModeField = declaredField(adapterClass, "f");
            this.itemsField = declaredField(adapterClass, "n");
            this.keyboardField = declaredField(adapterClass, "w");
            this.notifyItemMovedMethod = adapterClass.getMethod("gG", int.class, int.class);

            this.clipClass = Class.forName("fpk", false, loader);
            this.clipIdField = declaredField(clipClass, "d");
            this.clipTimestampField = declaredField(clipClass, "e");
            this.clipViewTypeMethod = clipClass.getMethod("g");
            this.clipIsPinnedMethod = clipClass.getMethod("n");
            this.clipIsSpecialMethod = clipClass.getMethod("o");
            this.clipUriMethod = clipClass.getMethod("j");

            this.queryUtilsClass = Class.forName("fqr", false, loader);
            this.buildUriMethod = queryUtilsClass.getMethod("d", Context.class, int.class, long.class);
            this.buildUpsertOpMethod = queryUtilsClass.getMethod("b", Uri.class, clipClass);
        }

        private static Field declaredField(Class<?> cls, String name) throws NoSuchFieldException {
            Field f = cls.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        }

        Context context(Object adapter) throws Throwable {
            Object v = contextField.get(adapter);
            return v instanceof Context ? (Context) v : null;
        }

        boolean isEditMode(Object adapter) throws Throwable {
            return editModeField.getBoolean(adapter);
        }

        @SuppressWarnings("unchecked")
        List<Object> items(Object adapter) throws Throwable {
            Object v = itemsField.get(adapter);
            return v instanceof List ? (List<Object>) v : null;
        }

        Object keyboard(Object adapter) throws Throwable {
            return keyboardField.get(adapter);
        }

        void notifyItemMoved(Object adapter, int fromPos, int toPos) throws Throwable {
            notifyItemMovedMethod.invoke(adapter, Integer.valueOf(fromPos), Integer.valueOf(toPos));
        }

        /**
         * Returns 0 for headers / invalid items, 1 for Recent, 2 for Pinned, 3 for Special.
         */
        int sectionKind(Object clip) throws Throwable {
            if (clip == null || !clipClass.isInstance(clip)) {
                return 0;
            }
            long id = clipIdField.getLong(clip);
            if (id < 0L) {
                return 0;
            }
            Object viewType = clipViewTypeMethod.invoke(clip);
            if (!(viewType instanceof Integer) || ((Integer) viewType).intValue() != 0) {
                return 0;
            }
            if (Boolean.TRUE.equals(clipIsPinnedMethod.invoke(clip))) {
                return 2;
            }
            if (Boolean.TRUE.equals(clipIsSpecialMethod.invoke(clip))) {
                return 3;
            }
            return 1;
        }

        private InstantReflection instantReflectionFor(Class<?> instantClass) throws Throwable {
            InstantReflection current = cachedInstantReflection;
            if (current != null && current.instantClass == instantClass) {
                return current;
            }
            InstantReflection created = new InstantReflection(
                    instantClass,
                    instantClass.getMethod("toEpochMilli"),
                    instantClass.getMethod("ofEpochMilli", long.class));
            cachedInstantReflection = created;
            return created;
        }

        long clipTimestampMillis(Object clip) throws Throwable {
            Object instant = clipTimestampField.get(clip);
            if (instant == null) {
                return 0L;
            }
            InstantReflection instRef = instantReflectionFor(instant.getClass());
            Object res = instRef.toEpochMilli.invoke(instant);
            return res instanceof Number ? ((Number) res).longValue() : 0L;
        }

        boolean isClipInstance(Object clip) {
            return clip != null && clipClass.isInstance(clip);
        }

        boolean isImageClip(Object clip) {
            if (!isClipInstance(clip)) {
                return false;
            }
            try {
                Object uriObj = clipUriMethod.invoke(clip);
                return uriObj instanceof String && !TextUtils.isEmpty((String) uriObj);
            } catch (Throwable ignored) {
                return false;
            }
        }

        void setClipTimestampFieldOnly(Object clip, long newMillis) throws Throwable {
            Object existingInstant = clipTimestampField.get(clip);
            if (existingInstant == null) {
                return;
            }
            InstantReflection instRef = instantReflectionFor(existingInstant.getClass());
            Object newInstant = instRef.ofEpochMilli.invoke(null, Long.valueOf(newMillis));
            clipTimestampField.set(clip, newInstant);
        }

        boolean renameImageClipTimestamp(Object keyboard, Object clip, long newMillis) throws Throwable {
            Object existingInstant = clipTimestampField.get(clip);
            if (existingInstant == null) {
                return false;
            }
            InstantReflection instRef = instantReflectionFor(existingInstant.getClass());
            Object newInstant = instRef.ofEpochMilli.invoke(null, Long.valueOf(newMillis));

            // Use ClipboardKeyboard.ab(fpk, Instant) on the main thread so backing image rename
            // and live clip/UI state stay consistent.
            if (keyboard != null) {
                Method renameMethod = resolveKeyboardRenameMethod(
                        keyboard.getClass(), instRef.instantClass);
                if (renameMethod != null) {
                    renameMethod.invoke(keyboard, clip, newInstant);
                    return true;
                }
            }
            clipTimestampField.set(clip, newInstant);
            return true;
        }

        private Method resolveKeyboardRenameMethod(Class<?> keyboardClass, Class<?> instantClass) {
            KeyboardRenameCache current = cachedKeyboardRename;
            if (current != null && current.keyboardClass == keyboardClass) {
                return current.method;
            }
            Method found = null;
            try {
                Method direct = keyboardClass.getDeclaredMethod("ab", clipClass, instantClass);
                direct.setAccessible(true);
                found = direct;
            } catch (NoSuchMethodException ignored) {
                for (Method m : keyboardClass.getDeclaredMethods()) {
                    Class<?>[] params = m.getParameterTypes();
                    if (m.getReturnType() == void.class
                            && params.length == 2
                            && params[0] == clipClass
                            && params[1] == instantClass) {
                        m.setAccessible(true);
                        found = m;
                        break;
                    }
                }
            }
            cachedKeyboardRename = new KeyboardRenameCache(keyboardClass, found);
            return found;
        }

        void persistUpdatedClips(Context context, List<Object> clips) throws Throwable {
            ArrayList<ContentProviderOperation> ops = new ArrayList<ContentProviderOperation>(clips.size());
            String authority = null;
            for (Object clip : clips) {
                long id = clipIdField.getLong(clip);
                Uri uri = (Uri) buildUriMethod.invoke(null, context, Integer.valueOf(1), Long.valueOf(id));
                if (uri == null) {
                    continue;
                }
                if (authority == null) {
                    authority = uri.getAuthority();
                }
                ContentProviderOperation op = (ContentProviderOperation) buildUpsertOpMethod.invoke(null, uri, clip);
                if (op != null) {
                    ops.add(op);
                }
            }
            if (!ops.isEmpty() && !TextUtils.isEmpty(authority)) {
                context.getContentResolver().applyBatch(authority, ops);
            }
        }
    }
}
