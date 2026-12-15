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
 * Enables tap-and-hold drag-to-reorder on Gboard's clipboard RecyclerView while preserving
 * swipe-to-delete, stationary tap-and-hold menu, section boundaries, and DB persistence.
 */
public final class RamblerClipboardReorderRuntime {
    private static final String TAG = "RamblerClipReorder";
    private static volatile Handler cachedClipboardMainHandler;

    static final int DRAG_DIRS_ALL = 0x0F;
    static final int DRAG_MOVEMENT_BITS = DRAG_DIRS_ALL | (DRAG_DIRS_ALL << 16);
    static final int ACTION_STATE_IDLE = 0;
    static final int ACTION_STATE_SWIPE = 1;
    static final int ACTION_STATE_DRAG = 2;
    private static final long MAIN_SYNC_TIMEOUT_MS = 2_000L;
    private static final Object NOT_FOUND = new Object();

    private static final ExecutorService DB_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Map<Object, DragSession> SESSIONS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, LogicalStamp> LOGICAL_TIMESTAMPS = new WeakHashMap<>();
    private static final AtomicLong PERSIST_GENERATION = new AtomicLong(0L);
    private static final Map<Class<?>, Object> HOLDER_ITEM_VIEW_FIELDS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Object> HOLDER_ADAPTER_POS_METHODS = new ConcurrentHashMap<>();
    private static volatile AdapterReflection cachedReflection;

    private RamblerClipboardReorderRuntime() {
    }

    private static final class LogicalStamp {
        final long millis, generation;

        LogicalStamp(long millis, long generation) {
            this.millis = millis;
            this.generation = generation;
        }
    }

    static final class DragSession {
        WeakReference<Object> activeHolder;
        WeakReference<View> attachedItemView;
        View.OnAttachStateChangeListener detachListener;
        boolean movedDuringDrag, draggedVisually, touchCancelled;
        int lastTargetPosition = -1, cachedTouchSlop = -1;

        Object getActiveHolder() {
            return activeHolder == null ? null : activeHolder.get();
        }

        void setActiveHolder(Object holder) {
            activeHolder = holder == null ? null : new WeakReference<>(holder);
        }

        void detachListeners() {
            View v = attachedItemView == null ? null : attachedItemView.get();
            if (v != null && detachListener != null) {
                try {
                    v.removeOnAttachStateChangeListener(detachListener);
                } catch (Throwable ignored) {
                }
            }
            attachedItemView = null;
            detachListener = null;
        }

        void reset() {
            detachListeners();
            activeHolder = null;
            movedDuringDrag = false;
            draggedVisually = false;
            touchCancelled = false;
            lastTargetPosition = -1;
        }
    }

    static final class ClipTimestampUpdate {
        final Object clip;
        final long originalMillis, targetMillis;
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

    interface MainBooleanAction {
        boolean run() throws Throwable;
    }

    private static final class LiveSectionSnapshot {
        final List<ClipTimestampUpdate> updates;
        final long[] allExistingMillis, unchangedImageMillis;

        LiveSectionSnapshot(List<ClipTimestampUpdate> updates, long[] allExistingMillis, long[] unchangedImageMillis) {
            this.updates = updates;
            this.allExistingMillis = allExistingMillis;
            this.unchangedImageMillis = unchangedImageMillis;
        }
    }

    /** Called from patched fqi.i()Z (isLongPressDragEnabled). */
    public static boolean isLongPressDragEnabled(Object adapter) {
        try {
            if (adapter == null) return false;
            AdapterReflection ref = reflectionFor(adapter);
            return ref != null && !ref.isEditMode(adapter)
                    && RamblerEnhancementsSettings.readClipboardDragReorderEnabled(ref.context(adapter));
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Called from patched fqi.c(RecyclerView, ViewHolder)I (getMovementFlags). */
    public static int computeMovementFlags(Object adapter, Object viewHolder, int stockFlags) {
        if (stockFlags == 0 || adapter == null || viewHolder == null) return stockFlags;
        try {
            return isLongPressDragEnabled(adapter) ? (stockFlags | DRAG_MOVEMENT_BITS) : stockFlags;
        } catch (Throwable ignored) {
            return stockFlags;
        }
    }

    /** Called from patched fqi.f(ViewHolder, int)V (onSelectedChanged). */
    public static void onSelectedChanged(Object adapter, Object viewHolder, int actionState) {
        if (adapter == null) return;
        try {
            DragSession session = sessionFor(adapter);
            if (actionState == ACTION_STATE_IDLE) {
                Object active = viewHolder != null ? viewHolder : session.getActiveHolder();
                if (active != null) {
                    View itemView = holderItemView(active);
                    resetItemViewVisuals(itemView);
                    if (itemView != null && !isViewActiveForLongClick(itemView)) {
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
                if (prev != null) resetItemViewVisuals(holderItemView(prev));
                session.detachListeners();
                session.touchCancelled = true;
                return;
            }

            Object previousHolder = session.getActiveHolder();
            if (previousHolder != null && previousHolder != viewHolder) {
                resetItemViewVisuals(holderItemView(previousHolder));
            }
            if (previousHolder != null && session.movedDuringDrag) {
                persistSectionOrder(adapter, previousHolder, session.lastTargetPosition);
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
                }
            }
        } catch (Throwable err) {
            logWarn("onSelectedChanged failed", err);
        }
    }

    /** Called from patched fqi.e(...)V when actionState == ACTION_STATE_DRAG. */
    public static void onDragDraw(Object adapter, Object viewHolder, float dX, float dY) {
        if (adapter == null || viewHolder == null) return;
        try {
            View itemView = holderItemView(viewHolder);
            if (itemView == null) return;
            itemView.setAlpha(0.94f);
            DragSession session = sessionFor(adapter);
            if (session.getActiveHolder() == viewHolder && !session.draggedVisually) {
                int slop = session.cachedTouchSlop;
                if (slop <= 0) {
                    slop = 16;
                    try {
                        Context ctx = itemView.getContext();
                        if (ctx != null) slop = Math.max(8, ViewConfiguration.get(ctx).getScaledTouchSlop());
                    } catch (Throwable ignored) {
                    }
                    session.cachedTouchSlop = slop;
                }
                if (Math.abs(dX) > slop || Math.abs(dY) > slop) session.draggedVisually = true;
            }
        } catch (Throwable err) {
            logWarn("onDragDraw failed", err);
        }
    }

    /** Called from patched fqi.j(RecyclerView, ViewHolder, ViewHolder)Z (onMove). */
    public static boolean onMove(Object adapter, Object recyclerView, Object sourceHolder, Object targetHolder) {
        if (adapter == null || sourceHolder == null || targetHolder == null) return false;
        try {
            AdapterReflection ref = reflectionFor(adapter);
            if (ref == null || ref.isEditMode(adapter)
                    || !RamblerEnhancementsSettings.readClipboardDragReorderEnabled(ref.context(adapter))) {
                return false;
            }
            int fromPos = holderAdapterPosition(sourceHolder);
            int toPos = holderAdapterPosition(targetHolder);
            List<Object> items = ref.items(adapter);
            if (items == null || !canMoveWithinSameSection(ref, items, fromPos, toPos)) return false;
            items.add(toPos, items.remove(fromPos));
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
        if (adapter == null) return;
        try {
            DragSession session = sessionFor(adapter);
            if (viewHolder == null || session.getActiveHolder() != viewHolder) return;
            boolean moved = session.movedDuringDrag;
            boolean draggedVisually = session.draggedVisually;
            boolean touchCancelled = session.touchCancelled;
            int targetPos = session.lastTargetPosition;
            session.reset();
            if (moved) {
                persistSectionOrder(adapter, viewHolder, targetPos);
            } else if (!draggedVisually && !touchCancelled && itemView != null) {
                boolean recyclerActive = !(recyclerView instanceof View rv) || isViewActiveForLongClick(rv);
                if (recyclerActive && isViewActiveForLongClick(itemView)) {
                    itemView.post(() -> {
                        try {
                            if (isViewActiveForLongClick(itemView)) itemView.performLongClick();
                        } catch (Throwable ignored) {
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
            View.OnAttachStateChangeListener listener = new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {}
                @Override public void onViewDetachedFromWindow(View v) {
                    resetItemViewVisuals(v);
                    if (session.getActiveHolder() == viewHolder) session.touchCancelled = true;
                    session.detachListeners();
                }
            };
            itemView.addOnAttachStateChangeListener(listener);
            session.attachedItemView = new WeakReference<>(itemView);
            session.detachListener = listener;
        } catch (Throwable ignored) {
        }
    }

    static boolean isViewActiveForLongClick(View view) {
        return view != null && view.isAttachedToWindow()
                && view.getWindowVisibility() == View.VISIBLE && view.isShown();
    }

    private static void resetItemViewVisuals(View itemView) {
        if (itemView == null) return;
        try {
            itemView.setScaleX(1.0f);
            itemView.setScaleY(1.0f);
            itemView.setAlpha(1.0f);
        } catch (Throwable ignored) {
        }
    }

    static long[] computeStrictlyDescendingTimestamps(long[] originalSectionMillis) {
        if (originalSectionMillis == null || originalSectionMillis.length == 0) return new long[0];
        long[] sorted = Arrays.copyOf(originalSectionMillis, originalSectionMillis.length);
        Arrays.sort(sorted);
        long[] desc = new long[sorted.length];
        for (int i = 0; i < sorted.length; i++) desc[i] = sorted[sorted.length - 1 - i];
        for (int i = 1; i < desc.length; i++) {
            if (desc[i] >= desc[i - 1]) desc[i] = desc[i - 1] - 1L;
        }
        return desc;
    }

    static long[] computeNonCollidingTempTimestamps(int count, long[] forbiddenMillis) {
        if (count <= 0) return new long[0];
        Set<Long> forbidden = new HashSet<>(forbiddenMillis == null ? 1 : forbiddenMillis.length * 2 + 1);
        long maxTs = 0L;
        if (forbiddenMillis != null) {
            for (long ts : forbiddenMillis) {
                forbidden.add(ts);
                if (ts > maxTs) maxTs = ts;
            }
        }
        long[] temps = new long[count];
        long candidate = maxTs <= Long.MAX_VALUE - 3_600_000L - count ? maxTs + 3_600_000L : 1L;
        for (int i = 0; i < count; i++) {
            while (candidate <= 0L || forbidden.contains(candidate)) {
                candidate = candidate == Long.MAX_VALUE ? 1L : candidate + 1L;
            }
            temps[i] = candidate;
            forbidden.add(candidate);
            candidate = candidate == Long.MAX_VALUE ? 1L : candidate + 1L;
        }
        return temps;
    }

    static List<Object> executeTwoPhaseUpdates(
            List<ClipTimestampUpdate> updates, long[] allExistingMillis, TimestampRenamer renamer) {
        return executeTwoPhaseUpdates(updates, allExistingMillis, null, renamer);
    }

    static List<Object> executeTwoPhaseUpdates(
            List<ClipTimestampUpdate> updates, long[] allExistingMillis,
            long[] unchangedImageMillis, TimestampRenamer renamer) {
        if (updates == null || updates.isEmpty() || renamer == null) return Collections.emptyList();
        List<ClipTimestampUpdate> imageUpdates = new ArrayList<>();
        List<ClipTimestampUpdate> textUpdates = new ArrayList<>();
        for (ClipTimestampUpdate u : updates) {
            if (u == null || u.clip == null) continue;
            (u.isImage ? imageUpdates : textUpdates).add(u);
        }

        List<Object> updatedClips = new ArrayList<>(updates.size());
        if (!imageUpdates.isEmpty()) {
            int existingLen = allExistingMillis == null ? 0 : allExistingMillis.length;
            int unchangedLen = unchangedImageMillis == null ? 0 : unchangedImageMillis.length;
            long[] forbidden = new long[existingLen + unchangedLen + updates.size() * 2];
            int idx = 0;
            if (allExistingMillis != null) {
                System.arraycopy(allExistingMillis, 0, forbidden, 0, existingLen);
                idx = existingLen;
            }
            if (unchangedImageMillis != null) {
                System.arraycopy(unchangedImageMillis, 0, forbidden, idx, unchangedLen);
                idx += unchangedLen;
            }
            Set<Long> updatedOriginalTs = new HashSet<>(updates.size() * 2 + 1);
            for (ClipTimestampUpdate u : updates) {
                if (u != null) {
                    forbidden[idx++] = u.originalMillis;
                    forbidden[idx++] = u.targetMillis;
                    updatedOriginalTs.add(u.originalMillis);
                }
            }
            long[] tempMillis = computeNonCollidingTempTimestamps(imageUpdates.size(), forbidden);
            Map<Long, Integer> occupied = new HashMap<>((imageUpdates.size() + unchangedLen + existingLen) * 2 + 1);
            if (unchangedImageMillis != null) {
                for (long ts : unchangedImageMillis) incrementOccupancy(occupied, ts);
            } else if (allExistingMillis != null) {
                for (long ts : allExistingMillis) {
                    if (!updatedOriginalTs.contains(ts)) incrementOccupancy(occupied, ts);
                }
            }
            for (ClipTimestampUpdate u : imageUpdates) incrementOccupancy(occupied, u.originalMillis);

            boolean[] movedToTemp = new boolean[imageUpdates.size()];
            for (int i = 0; i < imageUpdates.size(); i++) {
                ClipTimestampUpdate u = imageUpdates.get(i);
                if (renamer.renameImageClip(u.clip, tempMillis[i])) {
                    movedToTemp[i] = true;
                    moveOccupancy(occupied, u.originalMillis, tempMillis[i]);
                }
            }
            long minExistingPos = Long.MAX_VALUE;
            for (int i = 0; i < idx; i++) {
                if (forbidden[i] > 0L && forbidden[i] < minExistingPos) minExistingPos = forbidden[i];
            }
            for (int i = 0; i < imageUpdates.size(); i++) {
                if (!movedToTemp[i]) continue;
                ClipTimestampUpdate u = imageUpdates.get(i);
                if (!isTimestampOccupied(occupied, u.targetMillis) && renamer.renameImageClip(u.clip, u.targetMillis)) {
                    moveOccupancy(occupied, tempMillis[i], u.targetMillis);
                    updatedClips.add(u.clip);
                    continue;
                }
                if (!isTimestampOccupied(occupied, u.originalMillis) && renamer.renameImageClip(u.clip, u.originalMillis)) {
                    moveOccupancy(occupied, tempMillis[i], u.originalMillis);
                    updatedClips.add(u.clip);
                    continue;
                }
                boolean placedFallback = false;
                long searchCeiling = minExistingPos;
                for (int attempt = 0; attempt < 4; attempt++) {
                    long fallbackBelow = findFreeFallbackBelow(searchCeiling, occupied);
                    if (fallbackBelow <= 0L) break;
                    if (renamer.renameImageClip(u.clip, fallbackBelow)) {
                        moveOccupancy(occupied, tempMillis[i], fallbackBelow);
                        placedFallback = true;
                        break;
                    }
                    searchCeiling = fallbackBelow;
                }
                if (placedFallback) updatedClips.add(u.clip);
                else logWarn("Image clip fallback rename failed; skipping DB persist to avoid future-pinning", null);
            }
        }
        for (ClipTimestampUpdate u : textUpdates) {
            renamer.setTextClipTimestamp(u.clip, u.targetMillis);
            updatedClips.add(u.clip);
        }
        return updatedClips;
    }

    private static void moveOccupancy(Map<Long, Integer> map, long fromTs, long toTs) {
        decrementOccupancy(map, fromTs);
        incrementOccupancy(map, toTs);
    }

    private static void incrementOccupancy(Map<Long, Integer> map, long ts) {
        Integer prev = map.get(ts);
        map.put(ts, prev == null ? 1 : prev + 1);
    }

    private static void decrementOccupancy(Map<Long, Integer> map, long ts) {
        Integer prev = map.get(ts);
        if (prev == null || prev <= 1) map.remove(ts);
        else map.put(ts, prev - 1);
    }

    private static boolean isTimestampOccupied(Map<Long, Integer> map, long ts) {
        Integer count = map.get(ts);
        return count != null && count > 0;
    }

    private static long findFreeFallbackBelow(long minPositiveTs, Map<Long, Integer> occupied) {
        if (minPositiveTs == Long.MAX_VALUE || minPositiveTs <= 1L) return -1L;
        for (long candidate = minPositiveTs - 1L, attempts = 0; candidate >= 1L && attempts < 1024; candidate--, attempts++) {
            if (!isTimestampOccupied(occupied, candidate)) return candidate;
        }
        return -1L;
    }

    static boolean canMoveWithinSameSection(int[] sectionKinds, int fromPos, int toPos) {
        if (sectionKinds == null || fromPos < 0 || toPos < 0
                || fromPos >= sectionKinds.length || toPos >= sectionKinds.length || fromPos == toPos) {
            return false;
        }
        int kind = sectionKinds[fromPos];
        if (kind <= 0 || sectionKinds[toPos] != kind) return false;
        for (int i = Math.min(fromPos, toPos), hi = Math.max(fromPos, toPos); i <= hi; i++) {
            if (sectionKinds[i] != kind) return false;
        }
        return true;
    }

    private static boolean canMoveWithinSameSection(
            AdapterReflection ref, List<Object> items, int fromPos, int toPos) throws Throwable {
        if (fromPos < 0 || toPos < 0 || fromPos >= items.size() || toPos >= items.size() || fromPos == toPos) {
            return false;
        }
        int kind = ref.sectionKind(items.get(fromPos));
        if (kind <= 0 || ref.sectionKind(items.get(toPos)) != kind) return false;
        for (int i = Math.min(fromPos, toPos), hi = Math.max(fromPos, toPos); i <= hi; i++) {
            if (ref.sectionKind(items.get(i)) != kind) return false;
        }
        return true;
    }

    private static void persistSectionOrder(Object adapter, Object viewHolder, int fallbackPos) {
        try {
            AdapterReflection ref = reflectionFor(adapter);
            if (ref == null) return;
            Context context = ref.context(adapter);
            List<Object> items = ref.items(adapter);
            if (context == null || items == null || items.isEmpty()) return;
            int pos = holderAdapterPosition(viewHolder);
            if (pos < 0 || pos >= items.size()) pos = fallbackPos;
            if (pos < 0 || pos >= items.size()) return;
            int kind = ref.sectionKind(items.get(pos));
            if (kind <= 0) return;

            int start = pos, end = pos;
            while (start > 0 && ref.sectionKind(items.get(start - 1)) == kind) start--;
            while (end + 1 < items.size() && ref.sectionKind(items.get(end + 1)) == kind) end++;
            int count = end - start + 1;
            if (count < 2) return;

            final List<Object> allClipsSnapshot = new ArrayList<>(items.size());
            for (Object item : items) {
                if (ref.isClipInstance(item)) allClipsSnapshot.add(item);
            }
            final List<Object> sectionClips = new ArrayList<>(count);
            long[] optimisticOrig = new long[count];
            for (int i = 0; i < count; i++) {
                Object clip = items.get(start + i);
                sectionClips.add(clip);
                optimisticOrig[i] = effectiveTimestampMillis(ref, clip);
            }
            long[] optimisticTargets = computeStrictlyDescendingTimestamps(optimisticOrig);
            boolean anyChange = false;
            for (int i = 0; i < count; i++) {
                if (optimisticOrig[i] != optimisticTargets[i]) {
                    anyChange = true;
                    break;
                }
            }
            if (!anyChange) return;

            final Object keyboard = ref.keyboard(adapter);
            final long generation = PERSIST_GENERATION.incrementAndGet();
            synchronized (LOGICAL_TIMESTAMPS) {
                for (int i = 0; i < count; i++) {
                    if (optimisticOrig[i] != optimisticTargets[i]) {
                        LOGICAL_TIMESTAMPS.put(sectionClips.get(i), new LogicalStamp(optimisticTargets[i], generation));
                    }
                }
            }
            final Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            final AdapterReflection finalRef = ref;
            DB_EXECUTOR.execute(() -> {
                try {
                    LiveSectionSnapshot live = readLiveSectionSnapshot(finalRef, allClipsSnapshot, sectionClips);
                    if (live == null || live.updates.isEmpty()) return;
                    List<Object> updatedClips = executeTwoPhaseUpdates(
                            live.updates, live.allExistingMillis, live.unchangedImageMillis,
                            new TimestampRenamer() {
                                @Override public boolean renameImageClip(Object clip, long newMillis) {
                                    return runOnMainSync(() -> finalRef.renameImageClipTimestamp(keyboard, clip, newMillis));
                                }
                                @Override public void setTextClipTimestamp(Object clip, long newMillis) {
                                    runOnMainSync(() -> {
                                        finalRef.setClipTimestampFieldOnly(clip, newMillis);
                                        return true;
                                    });
                                }
                            });
                    if (!updatedClips.isEmpty()) finalRef.persistUpdatedClips(appContext, updatedClips);
                } catch (Throwable err) {
                    logWarn("Failed to persist reordered clipboard items", err);
                } finally {
                    synchronized (LOGICAL_TIMESTAMPS) {
                        for (Object clip : sectionClips) {
                            LogicalStamp cur = LOGICAL_TIMESTAMPS.get(clip);
                            if (cur != null && cur.generation == generation) LOGICAL_TIMESTAMPS.remove(clip);
                        }
                    }
                }
            });
        } catch (Throwable err) {
            logWarn("persistSectionOrder failed", err);
        }
    }

    private static LiveSectionSnapshot readLiveSectionSnapshot(
            AdapterReflection ref, List<Object> allClips, List<Object> sectionClips) {
        final LiveSectionSnapshot[] holder = new LiveSectionSnapshot[1];
        boolean ok = runOnMainSync(() -> {
            int count = sectionClips.size();
            long[] liveMillis = new long[count];
            boolean[] isImages = new boolean[count];
            for (int i = 0; i < count; i++) {
                Object clip = sectionClips.get(i);
                liveMillis[i] = ref.clipTimestampMillis(clip);
                isImages[i] = ref.isImageClip(clip);
            }
            long[] targetMillis = computeStrictlyDescendingTimestamps(liveMillis);
            List<ClipTimestampUpdate> updates = new ArrayList<>(count);
            Set<Object> updatedSet = new HashSet<>(count * 2 + 1);
            for (int i = 0; i < count; i++) {
                if (liveMillis[i] != targetMillis[i]) {
                    Object clip = sectionClips.get(i);
                    updates.add(new ClipTimestampUpdate(clip, liveMillis[i], targetMillis[i], isImages[i]));
                    updatedSet.add(clip);
                }
            }
            long[] allExisting = new long[allClips.size()];
            List<Long> unchangedImages = new ArrayList<>();
            for (int i = 0; i < allClips.size(); i++) {
                Object clip = allClips.get(i);
                long ts = ref.clipTimestampMillis(clip);
                allExisting[i] = ts;
                if (!updatedSet.contains(clip) && ref.isImageClip(clip)) unchangedImages.add(ts);
            }
            long[] unchangedArr = new long[unchangedImages.size()];
            for (int i = 0; i < unchangedImages.size(); i++) unchangedArr[i] = unchangedImages.get(i);
            holder[0] = new LiveSectionSnapshot(updates, allExisting, unchangedArr);
            return true;
        });
        return ok ? holder[0] : null;
    }

    private static boolean runOnMainSync(MainBooleanAction action) {
        return runOnMainSync(action, MAIN_SYNC_TIMEOUT_MS);
    }

    static boolean runOnMainSync(MainBooleanAction action, long timeoutMs) {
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
        final AtomicBoolean timedOut = new AtomicBoolean(false);
        Handler handler = cachedClipboardMainHandler;
        if (handler == null || handler.getLooper() != mainLooper) {
            handler = new Handler(mainLooper);
            cachedClipboardMainHandler = handler;
        }
        final Runnable task = () -> {
            if (!timedOut.compareAndSet(false, true)) return;
            try {
                result.set(action.run());
            } catch (Throwable err) {
                logWarn("Main-thread clipboard mutation failed", err);
                result.set(false);
            } finally {
                latch.countDown();
            }
        };
        if (!handler.post(task)) return false;
        try {
            if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
                if (timedOut.compareAndSet(false, true)) {
                    handler.removeCallbacks(task);
                    logWarn("Timed out waiting for main-thread clipboard mutation", null);
                    return false;
                }
                latch.await(50L, TimeUnit.MILLISECONDS);
                return latch.getCount() == 0 && result.get();
            }
            return result.get();
        } catch (InterruptedException interrupted) {
            if (timedOut.compareAndSet(false, true)) handler.removeCallbacks(task);
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static long effectiveTimestampMillis(AdapterReflection ref, Object clip) throws Throwable {
        LogicalStamp pending;
        synchronized (LOGICAL_TIMESTAMPS) {
            pending = LOGICAL_TIMESTAMPS.get(clip);
        }
        return pending != null ? pending.millis : ref.clipTimestampMillis(clip);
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
        if (viewHolder == null) return -1;
        try {
            Class<?> cls = viewHolder.getClass();
            Object cached = HOLDER_ADAPTER_POS_METHODS.get(cls);
            Method method;
            if (cached == NOT_FOUND) return -1;
            if (cached instanceof Method m) {
                method = m;
            } else {
                try {
                    method = cls.getMethod("b");
                    HOLDER_ADAPTER_POS_METHODS.put(cls, method);
                } catch (NoSuchMethodException missing) {
                    HOLDER_ADAPTER_POS_METHODS.put(cls, NOT_FOUND);
                    return -1;
                }
            }
            return method.invoke(viewHolder) instanceof Integer pos ? pos : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static View holderItemView(Object viewHolder) {
        if (viewHolder == null) return null;
        Class<?> cls = viewHolder.getClass();
        Object cached = HOLDER_ITEM_VIEW_FIELDS.get(cls);
        Field field = null;
        if (cached == NOT_FOUND) return null;
        if (cached instanceof Field f) {
            field = f;
        } else {
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field candidate = c.getDeclaredField("a");
                    if (View.class.isAssignableFrom(candidate.getType())) {
                        candidate.setAccessible(true);
                        field = candidate;
                        break;
                    }
                } catch (NoSuchFieldException ignored) {
                } catch (Throwable ignored) {
                    return null;
                }
            }
            HOLDER_ITEM_VIEW_FIELDS.put(cls, field != null ? field : NOT_FOUND);
        }
        if (field == null) return null;
        try {
            return field.get(viewHolder) instanceof View v ? v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static AdapterReflection reflectionFor(Object adapter) {
        AdapterReflection cached = cachedReflection;
        if (cached != null && cached.adapterClass == adapter.getClass()) return cached;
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
        }
    }

    private static final class AdapterReflection {
        final Class<?> adapterClass, clipClass, queryUtilsClass;
        final Field contextField, editModeField, itemsField, keyboardField, clipIdField, clipTimestampField;
        final Method notifyItemMovedMethod, clipViewTypeMethod, clipIsPinnedMethod, clipIsSpecialMethod,
                clipUriMethod, buildUriMethod, buildUpsertOpMethod;
        private volatile InstantReflection cachedInstantReflection;
        private volatile KeyboardRenameCache cachedKeyboardRename;

        private static final class InstantReflection {
            final Class<?> instantClass;
            final Method toEpochMilli, ofEpochMilli;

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
            return contextField.get(adapter) instanceof Context c ? c : null;
        }

        boolean isEditMode(Object adapter) throws Throwable {
            return editModeField.getBoolean(adapter);
        }

        @SuppressWarnings("unchecked")
        List<Object> items(Object adapter) throws Throwable {
            return itemsField.get(adapter) instanceof List<?> l ? (List<Object>) l : null;
        }

        Object keyboard(Object adapter) throws Throwable { return keyboardField.get(adapter); }

        void notifyItemMoved(Object adapter, int fromPos, int toPos) throws Throwable {
            notifyItemMovedMethod.invoke(adapter, fromPos, toPos);
        }

        int sectionKind(Object clip) throws Throwable {
            if (clip == null || !clipClass.isInstance(clip) || clipIdField.getLong(clip) < 0L) return 0;
            if (!(clipViewTypeMethod.invoke(clip) instanceof Integer vt) || vt != 0) return 0;
            if (Boolean.TRUE.equals(clipIsPinnedMethod.invoke(clip))) return 2;
            return Boolean.TRUE.equals(clipIsSpecialMethod.invoke(clip)) ? 3 : 1;
        }

        private InstantReflection instantReflectionFor(Class<?> instantClass) throws Throwable {
            InstantReflection cur = cachedInstantReflection;
            if (cur != null && cur.instantClass == instantClass) return cur;
            InstantReflection created = new InstantReflection(instantClass,
                    instantClass.getMethod("toEpochMilli"),
                    instantClass.getMethod("ofEpochMilli", long.class));
            cachedInstantReflection = created;
            return created;
        }

        long clipTimestampMillis(Object clip) throws Throwable {
            Object instant = clipTimestampField.get(clip);
            if (instant == null) return 0L;
            Object res = instantReflectionFor(instant.getClass()).toEpochMilli.invoke(instant);
            return res instanceof Number n ? n.longValue() : 0L;
        }

        boolean isClipInstance(Object clip) { return clip != null && clipClass.isInstance(clip); }

        boolean isImageClip(Object clip) {
            if (!isClipInstance(clip)) return false;
            try {
                return clipUriMethod.invoke(clip) instanceof String s && !TextUtils.isEmpty(s);
            } catch (Throwable ignored) {
                return false;
            }
        }

        void setClipTimestampFieldOnly(Object clip, long newMillis) throws Throwable {
            Object existing = clipTimestampField.get(clip);
            if (existing == null) return;
            clipTimestampField.set(clip, instantReflectionFor(existing.getClass()).ofEpochMilli.invoke(null, newMillis));
        }

        boolean renameImageClipTimestamp(Object keyboard, Object clip, long newMillis) throws Throwable {
            Object existing = clipTimestampField.get(clip);
            if (existing == null) return false;
            InstantReflection instRef = instantReflectionFor(existing.getClass());
            Object newInstant = instRef.ofEpochMilli.invoke(null, newMillis);
            if (keyboard != null) {
                Method renameMethod = resolveKeyboardRenameMethod(keyboard.getClass(), instRef.instantClass);
                if (renameMethod != null) {
                    renameMethod.invoke(keyboard, clip, newInstant);
                    return true;
                }
            }
            clipTimestampField.set(clip, newInstant);
            return true;
        }

        private Method resolveKeyboardRenameMethod(Class<?> keyboardClass, Class<?> instantClass) {
            KeyboardRenameCache cur = cachedKeyboardRename;
            if (cur != null && cur.keyboardClass == keyboardClass) return cur.method;
            Method found = null;
            try {
                Method direct = keyboardClass.getDeclaredMethod("ab", clipClass, instantClass);
                direct.setAccessible(true);
                found = direct;
            } catch (NoSuchMethodException ignored) {
                for (Method m : keyboardClass.getDeclaredMethods()) {
                    Class<?>[] params = m.getParameterTypes();
                    if (m.getReturnType() == void.class && params.length == 2
                            && params[0] == clipClass && params[1] == instantClass) {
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
            ArrayList<ContentProviderOperation> ops = new ArrayList<>(clips.size());
            String authority = null;
            for (Object clip : clips) {
                Uri uri = (Uri) buildUriMethod.invoke(null, context, 1, clipIdField.getLong(clip));
                if (uri == null) continue;
                if (authority == null) authority = uri.getAuthority();
                ContentProviderOperation op = (ContentProviderOperation) buildUpsertOpMethod.invoke(null, uri, clip);
                if (op != null) ops.add(op);
            }
            if (!ops.isEmpty() && !TextUtils.isEmpty(authority)) {
                context.getContentResolver().applyBatch(authority, ops);
            }
        }
    }
}
