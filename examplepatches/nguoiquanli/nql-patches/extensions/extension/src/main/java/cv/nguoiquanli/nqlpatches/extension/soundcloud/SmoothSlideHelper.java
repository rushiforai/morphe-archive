package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Clean, zero-clipBounds optimizations for phone + tablet/landscape player expand/collapse:
 * - Skips LAYER_TYPE_HARDWARE on width-animating tablet sheets (avoids 16 MB texture reallocation per frame).
 * - Merges MiniPlayerLargeScreenSlider.c() + d() into a SINGLE player_root.setLayoutParams() per frame.
 * - Keeps inner children (including recycled ViewPager pages / footer_controls) at MATCH_PARENT (-1)
 *   so there are zero clipping or missing-miniplayer bugs when swiping tracks.
 * - Defers WaveformViewController.a(newWidth) during drag/settle/collapsed and restores playhead state.
 */
@SuppressWarnings("unused")
public final class SmoothSlideHelper {

    private static final int STATE_DRAGGING = 1;
    private static final int STATE_SETTLING = 2;
    private static final int STATE_EXPANDED = 3;
    private static final int STATE_COLLAPSED = 4;
    private static final int STATE_HIDDEN = 5;

    private static final class WfCtrlState {
        int lastAppliedWidth = -1;
        int lastAppliedOri = -1;
        int pendingWidth = -1;
        Object lastPlaybackState;
    }

    private static WeakReference<Window> lastStatusBarWin = new WeakReference<>(null);
    private static int lastStatusBarColor;
    private static boolean hasStatusBarColor;

    private static int slideFrameDepth;
    private static final WeakHashMap<View, int[]> INSET_CACHE_0 = new WeakHashMap<>();
    private static final WeakHashMap<View, int[]> INSET_CACHE_1 = new WeakHashMap<>();

    private static volatile int currentSheetState = STATE_COLLAPSED;
    private static boolean flushingWidth;
    private static boolean reapplyingState;
    private static final WeakHashMap<Object, WfCtrlState> WF_STATES = new WeakHashMap<>();

    // Large-screen slider merge state (no ViewPager page caching!)
    private static WeakReference<View> cachedPlayerRoot = new WeakReference<>(null);
    private static WeakReference<Activity> cachedRootAct = new WeakReference<>(null);
    private static final LinkedHashSet<View> ROOT_ONLY_SET = new LinkedHashSet<>(1);
    private static View rootOnlyView;
    private static int pendingSlideMargin;
    private static boolean hasPendingSlideMargin;
    private static boolean sheetIsWidthAnimating;
    private static int idPlayerRoot;
    private static boolean idPlayerRootResolved;

    private SmoothSlideHelper() {
    }

    private static boolean isSlidingState(int state) {
        return state == STATE_DRAGGING || state == STATE_SETTLING;
    }

    // ------------------------------------------------------------ Sheet / Slide optimizations

    public static void setWidthIfChanged(View v, int targetWidth) {
        if (v == null) return;
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp != null && lp.width != targetWidth) {
            lp.width = targetWidth;
            v.setLayoutParams(lp);
        }
    }

    private static void setMarginStartIfChanged(View v, int marginStart) {
        if (v == null) return;
        ViewGroup.LayoutParams raw = v.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) raw;
            if (mlp.getMarginStart() != marginStart) {
                mlp.setMarginStart(marginStart);
                v.setLayoutParams(mlp);
            }
        }
    }

    private static void setMarginStartAndWidthIfChanged(View v, int marginStart, int width) {
        if (v == null) return;
        ViewGroup.LayoutParams raw = v.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) raw;
            boolean changed = false;
            if (mlp.getMarginStart() != marginStart) {
                mlp.setMarginStart(marginStart);
                changed = true;
            }
            if (mlp.width != width) {
                mlp.width = width;
                changed = true;
            }
            if (changed) {
                v.setLayoutParams(mlp);
            }
        } else if (raw != null && raw.width != width) {
            raw.width = width;
            v.setLayoutParams(raw);
        }
    }

    public static void setStatusBarColorIfChanged(Window win, int color) {
        if (win == null) return;
        if (hasStatusBarColor && lastStatusBarWin.get() == win && lastStatusBarColor == color) {
            return;
        }
        hasStatusBarColor = true;
        lastStatusBarWin = new WeakReference<>(win);
        lastStatusBarColor = color;
        win.setStatusBarColor(color);
    }

    public static void onSheetStateChanged(int state, View sheet) {
        currentSheetState = state;
        if (sheet == null) return;
        cachedPlayerRoot = new WeakReference<>(sheet);

        if (isSlidingState(state)) {
            // Only use a GPU hardware layer when sheet width stays constant (phones).
            // On width-animating tablets (sw600dp / MiniPlayerLargeScreenSlider), HARDWARE layers
            // re-allocate and re-rasterize the full tablet texture on every single pixel of drag!
            boolean isTabletLayout = sheet.getResources().getConfiguration().smallestScreenWidthDp >= 600;
            if (!isTabletLayout && !sheetIsWidthAnimating
                    && sheet.isHardwareAccelerated()
                    && sheet.getLayerType() != View.LAYER_TYPE_HARDWARE) {
                sheet.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            }
        } else {
            if (hasPendingSlideMargin) {
                hasPendingSlideMargin = false;
                setMarginStartIfChanged(sheet, pendingSlideMargin);
            }
            if (sheet.getLayerType() == View.LAYER_TYPE_HARDWARE) {
                sheet.setLayerType(View.LAYER_TYPE_NONE, null);
            }
            if (state == STATE_EXPANDED) {
                flushPendingWaveformWidths();
            }
        }
    }

    public static void beginSlideFrame() {
        slideFrameDepth++;
    }

    public static void endSlideFrame() {
        if (slideFrameDepth > 0) slideFrameDepth--;
    }

    public static boolean shouldSkipInset0(View v, int px) {
        return checkAndRecordInset(INSET_CACHE_0, v, px);
    }

    public static boolean shouldSkipInset1(View v, int px) {
        return checkAndRecordInset(INSET_CACHE_1, v, px);
    }

    private static boolean checkAndRecordInset(WeakHashMap<View, int[]> cache, View v, int px) {
        if (v == null) return false;
        int ori = v.getResources().getConfiguration().orientation;
        int[] entry = cache.get(v);
        if (entry == null) {
            cache.put(v, new int[]{ori, px});
            return false;
        }
        boolean unchanged = (entry[0] == ori && entry[1] == px);
        entry[0] = ori;
        entry[1] = px;
        return slideFrameDepth > 0 && unchanged;
    }

    // ------------------------------------------------------------ MiniPlayerLargeScreenSlider merge

    public static boolean handleSliderMargin(Activity act, int marginStart) {
        if (act == null) return false;
        if (marginStart > 0) {
            sheetIsWidthAnimating = true;
        }
        View root = resolvePlayerRoot(act);
        if (root == null) return false;

        if (sheetIsWidthAnimating && root.getLayerType() == View.LAYER_TYPE_HARDWARE) {
            root.setLayerType(View.LAYER_TYPE_NONE, null);
        }

        if (isSlidingState(currentSheetState)) {
            // Defer applying marginStart until d() arrives in the same onSlide frame -> 1 layout pass instead of 7!
            pendingSlideMargin = marginStart;
            hasPendingSlideMargin = true;
            return true;
        }
        hasPendingSlideMargin = false;
        setMarginStartIfChanged(root, marginStart);
        return true;
    }

    public static LinkedHashSet<?> getSliderRootSetIfSliding(Activity act) {
        if (act == null || !isSlidingState(currentSheetState)) return null;
        View root = resolvePlayerRoot(act);
        if (root == null) return null;
        if (rootOnlyView != root) {
            ROOT_ONLY_SET.clear();
            ROOT_ONLY_SET.add(root);
            rootOnlyView = root;
        }
        return ROOT_ONLY_SET;
    }

    public static boolean applySliderWidthsMerged(LinkedHashSet<?> views, int width) {
        if (views == null) return false;

        View root = cachedPlayerRoot.get();
        int rootId = ensurePlayerRootId(root, views);
        if (rootId == 0) return false;

        int fullW = root != null ? root.getResources().getDisplayMetrics().widthPixels : 0;
        if (fullW > 0 && width < fullW - 4) {
            sheetIsWidthAnimating = true;
            if (root != null && root.getLayerType() == View.LAYER_TYPE_HARDWARE) {
                root.setLayerType(View.LAYER_TYPE_NONE, null);
            }
        }

        View foundRoot = null;
        for (Object o : views) {
            if (!(o instanceof View)) continue;
            View v = (View) o;
            if (v.getId() == rootId) {
                foundRoot = v;
                cachedPlayerRoot = new WeakReference<>(v);
            } else {
                // Keep all inner children MATCH_PARENT (-1) once so only player_root triggers layout
                // and recycled ViewPager pages / footer_controls never get stuck at a stale miniW.
                setWidthIfChanged(v, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        }
        if (foundRoot == null) foundRoot = root;

        if (foundRoot != null) {
            if (hasPendingSlideMargin) {
                hasPendingSlideMargin = false;
                setMarginStartAndWidthIfChanged(foundRoot, pendingSlideMargin, width);
            } else {
                setWidthIfChanged(foundRoot, width);
            }
        }
        return true;
    }

    private static int ensurePlayerRootId(View root, LinkedHashSet<?> views) {
        if (idPlayerRootResolved) return idPlayerRoot;
        View sample = root;
        if (sample == null) {
            for (Object o : views) {
                if (o instanceof View) {
                    sample = (View) o;
                    break;
                }
            }
        }
        if (sample == null) return 0;
        idPlayerRoot = sample.getResources().getIdentifier("player_root", "id", sample.getContext().getPackageName());
        idPlayerRootResolved = true;
        return idPlayerRoot;
    }

    private static View resolvePlayerRoot(Activity act) {
        View cached = cachedPlayerRoot.get();
        if (cached != null && cachedRootAct.get() == act && cached.isAttachedToWindow()) {
            return cached;
        }
        if (!idPlayerRootResolved) {
            idPlayerRoot = act.getResources().getIdentifier("player_root", "id", act.getPackageName());
            idPlayerRootResolved = true;
        }
        if (idPlayerRoot == 0) return null;
        View found = act.findViewById(idPlayerRoot);
        if (found != null) {
            cachedPlayerRoot = new WeakReference<>(found);
            cachedRootAct = new WeakReference<>(act);
        }
        return found;
    }

    // ------------------------------------------------------------ WaveformViewController guards

    public static void recordWaveformState(Object ctrl, Object state) {
        if (ctrl == null || state == null) return;
        WfCtrlState st = getOrCreate(ctrl);
        st.lastPlaybackState = state;
    }

    public static boolean shouldDeferWaveformWidth(Object ctrl, int newWidth) {
        if (ctrl == null || newWidth <= 0 || flushingWidth) return false;

        View wf = getControllerWaveformView(ctrl);
        if (wf == null) return false;

        int ori = wf.getResources().getConfiguration().orientation;
        WfCtrlState st = getOrCreate(ctrl);

        if (st.lastAppliedWidth == newWidth && st.lastAppliedOri == ori) {
            st.pendingWidth = -1;
            return true;
        }

        boolean appliedOnce = st.lastAppliedWidth > 0;
        if (appliedOnce) {
            int sheetState = currentSheetState;
            if (sheetState == STATE_DRAGGING
                    || sheetState == STATE_SETTLING
                    || sheetState == STATE_COLLAPSED
                    || sheetState == STATE_HIDDEN) {
                st.pendingWidth = newWidth;
                return true;
            }
        }

        st.lastAppliedWidth = newWidth;
        st.lastAppliedOri = ori;
        st.pendingWidth = -1;
        return false;
    }

    public static void onWaveformWidthApplied(Object ctrl) {
        if (ctrl == null || reapplyingState) return;
        WfCtrlState st = WF_STATES.get(ctrl);
        if (st == null || st.lastPlaybackState == null) return;

        reapplyingState = true;
        try {
            applyControllerState(ctrl, st.lastPlaybackState);
        } catch (Throwable ignored) {
        } finally {
            reapplyingState = false;
        }
    }

    private static void flushPendingWaveformWidths() {
        ArrayList<Map.Entry<Object, WfCtrlState>> entries = new ArrayList<>(WF_STATES.entrySet());
        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<Object, WfCtrlState> e = entries.get(i);
            Object ctrl = e.getKey();
            WfCtrlState st = e.getValue();
            if (ctrl == null || st == null || st.pendingWidth <= 0) continue;

            View wf = getControllerWaveformView(ctrl);
            if (wf == null || !wf.isAttachedToWindow()) continue;

            int ori = wf.getResources().getConfiguration().orientation;
            int targetW = st.pendingWidth;
            st.pendingWidth = -1;

            if (st.lastAppliedWidth == targetW && st.lastAppliedOri == ori) {
                continue;
            }

            st.lastAppliedWidth = targetW;
            st.lastAppliedOri = ori;
            flushingWidth = true;
            try {
                applyControllerWidth(ctrl, targetW);
            } catch (Throwable ignored) {
            } finally {
                flushingWidth = false;
            }
        }
    }

    private static WfCtrlState getOrCreate(Object ctrl) {
        WfCtrlState st = WF_STATES.get(ctrl);
        if (st == null) {
            st = new WfCtrlState();
            WF_STATES.put(ctrl, st);
        }
        return st;
    }

    // ------------------------------------------------------------ Patch-filled stubs

    public static View getControllerWaveformView(Object ctrl) {
        return (ctrl == null || System.nanoTime() == 0L) ? null : null;
    }

    public static void applyControllerWidth(Object ctrl, int width) {
        if (ctrl != null && width == Integer.MIN_VALUE) System.identityHashCode(ctrl);
    }

    public static void applyControllerState(Object ctrl, Object state) {
        if (ctrl != null && state != null && ctrl == state) System.identityHashCode(ctrl);
    }
}