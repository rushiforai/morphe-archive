package app.bin0culars.extension.reddit;

import android.content.res.Resources;
import android.util.SparseIntArray;
import app.bin0culars.extension.reddit.VolumeKeyCommentNavPatch.FeedEntry;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.WeakHashMap;

public final class SnapFeedScrollPatch {

    private static final String SETTING_KEY = "snap_feed_scroll";
    private static final float FLICK_MIN_DP_PER_S = 400f;
    private static final float SNAP_DAMPING_RATIO = 1f;
    private static final float SNAP_STIFFNESS = 400f;

    private static final WeakHashMap<Object, SparseIntArray> ITEM_SIZES = new WeakHashMap<>();
    private static final WeakHashMap<Object, Object> SNAP_BEHAVIORS = new WeakHashMap<>();

    private static float pendingSnapPx;
    private static Object snapProvider;

    private SnapFeedScrollPatch() {
    }

    private static Object flingScrollableState(Object flingLambda) {
        return null;
    }

    private static Class<?> snapProviderInterface() {
        return null;
    }

    private static boolean isDefaultFling(Object behavior) {
        return false;
    }

    private static Object newSnapFling(
            Object provider, Object defaultFling, float damping, float stiffness) {
        return null;
    }

    public static Object adjustFlingBehavior(Object flingLambda, Object behavior, float velocity) {
        try {
            if (flingLambda == null || behavior == null || !BinocularsMods.isEnabled(SETTING_KEY)) {
                return behavior;
            }
            if (!isDefaultFling(behavior)) {
                return behavior;
            }
            float density = Resources.getSystem().getDisplayMetrics().density;
            if (density <= 0f || !(Math.abs(velocity) >= FLICK_MIN_DP_PER_S * density)) {
                return behavior;
            }
            FeedEntry entry = VolumeKeyCommentNavPatch.activeFeedEntry();
            if (entry == null) {
                return behavior;
            }
            Object state = entry.stateRef.get();
            if (state == null || state != flingScrollableState(flingLambda)) {
                return behavior;
            }
            List<?> items = VolumeKeyCommentNavPatch.feedVisibleItems(state);
            if (items == null || items.isEmpty()) {
                return behavior;
            }

            int vpStart = VolumeKeyCommentNavPatch.feedViewportStart(state);
            int bar = vpStart + Math.round(entry.offsetTopDp * density);
            int shownLine = bar - Math.round(GlassTopTabs.headerTabsReductionDp() * density);
            // With see-through status bar the feed is drawn under the status bar, so posts stop below it.
            int hiddenLine = vpStart + SeeThroughStatusBarPatch.feedTopInsetPx();
            int spacing = VolumeKeyCommentNavPatch.feedItemSpacing(state);
            SparseIntArray sizeCache = getSizeCache(state);

            boolean hasCur = false;
            int curIndex = 0;
            int curOffset = Integer.MIN_VALUE;
            int curSize = 0;

            for (int i = 0, n = items.size(); i < n; i++) {
                Object item = items.get(i);
                int index = VolumeKeyCommentNavPatch.feedItemIndex(item);
                int offset = VolumeKeyCommentNavPatch.feedItemOffset(item);
                int size = VolumeKeyCommentNavPatch.feedItemSize(item);
                sizeCache.put(index, size);

                if (offset <= shownLine + 1
                        && (!hasCur || offset > curOffset || (offset == curOffset && index > curIndex))) {
                    hasCur = true;
                    curIndex = index;
                    curOffset = offset;
                    curSize = size;
                }
            }

            if (!hasCur) {
                return behavior;
            }

            int d;
            if (velocity > 0f) {
                long nextOffset = findItemOffset(items, curIndex + 1);
                int nextTop = nextOffset != Long.MIN_VALUE
                        ? (int) nextOffset
                        : curOffset + curSize + spacing;
                d = nextTop - hiddenLine;
            } else {
                if (curOffset < hiddenLine - 1) {
                    d = curOffset - shownLine;
                } else if (curIndex == 0) {
                    return behavior;
                } else {
                    int prevIndex = curIndex - 1;
                    long prevOffset = findItemOffset(items, prevIndex);
                    if (prevOffset != Long.MIN_VALUE) {
                        d = (int) prevOffset - shownLine;
                    } else {
                        int cachedIdx = sizeCache.indexOfKey(prevIndex);
                        if (cachedIdx < 0) {
                            VolumeKeyCommentNavPatch.feedScrollToItem(state, prevIndex, -shownLine);
                            d = 0;
                        } else {
                            int prevTop = curOffset - spacing - sizeCache.valueAt(cachedIdx);
                            d = prevTop - shownLine;
                        }
                    }
                }
            }

            if ((velocity > 0f && d <= 0) || (velocity < 0f && d >= 0)) {
                d = 0;
            }

            pendingSnapPx = d;
            Object snapBehavior = SNAP_BEHAVIORS.get(behavior);
            if (snapBehavior == null) {
                Object provider = getSnapProvider();
                if (provider == null) {
                    return behavior;
                }
                snapBehavior = newSnapFling(provider, behavior, SNAP_DAMPING_RATIO, SNAP_STIFFNESS);
                if (snapBehavior == null) {
                    return behavior;
                }
                SNAP_BEHAVIORS.put(behavior, snapBehavior);
            }
            return snapBehavior;
        } catch (Throwable ignored) {
            return behavior;
        }
    }

    private static Object getSnapProvider() {
        if (snapProvider != null) {
            return snapProvider;
        }
        Class<?> iface = snapProviderInterface();
        if (iface == null) {
            return null;
        }
        snapProvider = Proxy.newProxyInstance(
                SnapFeedScrollPatch.class.getClassLoader(),
                new Class<?>[]{iface},
                new SnapProviderHandler());
        return snapProvider;
    }

    private static SparseIntArray getSizeCache(Object state) {
        SparseIntArray sizeCache = ITEM_SIZES.get(state);
        if (sizeCache == null) {
            sizeCache = new SparseIntArray();
            ITEM_SIZES.put(state, sizeCache);
        }
        return sizeCache;
    }

    private static long findItemOffset(List<?> items, int targetIndex) {
        for (int i = 0, n = items.size(); i < n; i++) {
            Object item = items.get(i);
            if (VolumeKeyCommentNavPatch.feedItemIndex(item) == targetIndex) {
                return VolumeKeyCommentNavPatch.feedItemOffset(item);
            }
        }
        return Long.MIN_VALUE;
    }

    private static final class SnapProviderHandler implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("equals".equals(name) && args != null && args.length == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(name) && (args == null || args.length == 0)) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name) && (args == null || args.length == 0)) {
                return "SnapFeedScrollProvider";
            }
            int paramCount = method.getParameterTypes().length;
            if (paramCount == 1) {
                return Float.valueOf(pendingSnapPx);
            }
            if (paramCount == 2) {
                return Float.valueOf(0f);
            }
            return null;
        }
    }
}
