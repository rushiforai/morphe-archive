package app.bin0culars.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class VolumeKeyCommentNavPatch {

    private static final String SETTING_KEY = "volume_key_comment_nav";
    private static final long BACKWARD_WINDOW_MS = 1000L;

    private static final Set<Activity> WRAPPED_ACTIVITIES =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Map<Object, WeakReference<Object>> REQUESTERS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final List<PagerEntry> PAGER_SCREENS = new ArrayList<>();
    private static final List<StateEntry> STATE_POST_IDS = new ArrayList<>();
    private static final List<FeedEntry> FEED_STATES = new ArrayList<>();
    private static final Object FEED_LOCK = new Object();

    private static volatile long backwardUntil;
    private static boolean handlingVolumeUp;
    private static boolean handlingVolumeDown;

    private VolumeKeyCommentNavPatch() {
    }

    private static void requestNextRoot(Object requester) {
    }

    private static String getCurrentPostId(Object screen) {
        return null;
    }

    private static View getPagerView(Object screen) {
        return null;
    }

    static void feedScrollToItem(Object listState, int index, int offset) {
    }

    static List<?> feedVisibleItems(Object listState) {
        return null;
    }

    static int feedViewportStart(Object listState) {
        return 0;
    }

    static int feedItemSpacing(Object listState) {
        return 0;
    }

    static int feedItemIndex(Object item) {
        return 0;
    }

    static int feedItemOffset(Object item) {
        return 0;
    }

    static int feedItemSize(Object item) {
        return 0;
    }

    public static void onActivityResumed(Activity activity) {
        try {
            if (activity == null || WRAPPED_ACTIVITIES.contains(activity)) {
                return;
            }
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            Window.Callback existing = window.getCallback();
            if (existing == null) {
                return;
            }
            if (Proxy.isProxyClass(existing.getClass())
                    && Proxy.getInvocationHandler(existing) instanceof VolumeKeyCallback) {
                WRAPPED_ACTIVITIES.add(activity);
                return;
            }
            Window.Callback wrapped = (Window.Callback) Proxy.newProxyInstance(
                    VolumeKeyCommentNavPatch.class.getClassLoader(),
                    new Class<?>[]{Window.Callback.class},
                    new VolumeKeyCallback(existing, activity));
            window.setCallback(wrapped);
            WRAPPED_ACTIVITIES.add(activity);
        } catch (Throwable ignored) {
        }
    }

    public static void onPagerScreenCreated(Object screen) {
        try {
            if (screen == null) {
                return;
            }
            synchronized (PAGER_SCREENS) {
                PagerEntry existingEntry = null;
                for (int i = PAGER_SCREENS.size() - 1; i >= 0; i--) {
                    PagerEntry entry = PAGER_SCREENS.get(i);
                    Object existing = entry.screenRef.get();
                    if (existing == null) {
                        PAGER_SCREENS.remove(i);
                    } else if (existing == screen) {
                        existingEntry = PAGER_SCREENS.remove(i);
                    }
                }
                PAGER_SCREENS.add(existingEntry != null ? existingEntry : new PagerEntry(screen));
            }
        } catch (Throwable ignored) {
        }
    }

    public static void registerRequester(Object requester, Object state) {
        try {
            if (requester != null && state != null) {
                REQUESTERS.put(state, new WeakReference<>(requester));
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onCommentList(String postId, Object state) {
        try {
            String normalized = normalizePostId(postId);
            if (normalized == null || state == null) {
                return;
            }
            synchronized (STATE_POST_IDS) {
                for (int i = STATE_POST_IDS.size() - 1; i >= 0; i--) {
                    Object existing = STATE_POST_IDS.get(i).stateRef.get();
                    if (existing == null || existing == state) {
                        STATE_POST_IDS.remove(i);
                    }
                }
                STATE_POST_IDS.add(new StateEntry(state, normalized));
            }
            synchronized (PAGER_SCREENS) {
                for (int i = PAGER_SCREENS.size() - 1; i >= 0; i--) {
                    PagerEntry entry = PAGER_SCREENS.get(i);
                    if (entry.screenRef.get() == null) {
                        PAGER_SCREENS.remove(i);
                    } else if (entry.fallbackPostId == null) {
                        entry.fallbackPostId = normalized;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onFeedListState(boolean visible, float contentOffsetTopDp, Object listState) {
        try {
            if (listState == null) {
                return;
            }
            Object ownerScreen = null;
            if (visible) {
                PagerEntry visiblePager = findVisiblePager();
                if (visiblePager != null) {
                    ownerScreen = visiblePager.screenRef.get();
                }
            }
            synchronized (FEED_LOCK) {
                for (int i = FEED_STATES.size() - 1; i >= 0; i--) {
                    Object existing = FEED_STATES.get(i).stateRef.get();
                    if (existing == null || existing == listState) {
                        FEED_STATES.remove(i);
                    }
                }
                if (visible) {
                    FEED_STATES.add(new FeedEntry(listState, contentOffsetTopDp, ownerScreen));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static int adjustPosition(int pos) {
        try {
            if (pos < 0 && isBackwardPending()) {
                backwardUntil = 0L;
                return Integer.MAX_VALUE / 2;
            }
        } catch (Throwable ignored) {
        }
        return pos;
    }

    public static List<?> rootCandidates(List<?> full, List<?> tail) {
        try {
            if (!isBackwardPending()) {
                return tail;
            }
            backwardUntil = 0L;
            if (full == null || tail == null) {
                return tail;
            }
            int current = full.size() - tail.size() - 1;
            int end = Math.min(Math.max(current, 0), full.size());
            if (end == 0) {
                return Collections.emptyList();
            }
            List<Object> reversed = new ArrayList<>(full.subList(0, end));
            Collections.reverse(reversed);
            return reversed;
        } catch (Throwable ignored) {
            return tail;
        }
    }

    private static boolean handleKey(KeyEvent event, Context context) {
        try {
            if (event == null || !BinocularsMods.isEnabled(SETTING_KEY)) {
                return false;
            }
            int keyCode = event.getKeyCode();
            if (keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
                return false;
            }

            int action = event.getAction();
            if (action == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                boolean handle = handleKeyPress(keyCode, context);
                setHandling(keyCode, handle);
                return handle;
            }

            boolean wasHandling = isHandling(keyCode);
            if (action == KeyEvent.ACTION_UP) {
                setHandling(keyCode, false);
            }
            return wasHandling;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean handleKeyPress(int keyCode, Context context) {
        PagerEntry visibleEntry = findVisiblePager();
        if (visibleEntry != null) {
            Object screen = visibleEntry.screenRef.get();
            View pagerView = screen != null ? getPagerView(screen) : null;
            if (pagerView == null || isMediaPlaying(pagerView.getContext())) {
                return false;
            }
            Object requester = resolveTargetRequester(visibleEntry, screen);
            if (requester == null) {
                return false;
            }
            if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
                backwardUntil = 0L;
            } else {
                backwardUntil = SystemClock.uptimeMillis() + BACKWARD_WINDOW_MS;
            }
            requestNextRoot(requester);
            return true;
        }

        return handleFeedKey(keyCode, context);
    }

    static FeedEntry activeFeedEntry() {
        synchronized (FEED_LOCK) {
            for (int i = FEED_STATES.size() - 1; i >= 0; i--) {
                FeedEntry entry = FEED_STATES.get(i);
                Object state = entry.stateRef.get();
                if (state == null) {
                    FEED_STATES.remove(i);
                    continue;
                }
                if (entry.ownerScreenRef != null) {
                    Object owner = entry.ownerScreenRef.get();
                    View ownerView = owner != null ? getPagerView(owner) : null;
                    if (ownerView == null || !ownerView.isAttachedToWindow()) {
                        FEED_STATES.remove(i);
                    }
                    continue;
                }
                return entry;
            }
        }
        return null;
    }

    private static boolean handleFeedKey(int keyCode, Context context) {
        FeedEntry entry = activeFeedEntry();
        Object feedState = entry != null ? entry.stateRef.get() : null;
        if (feedState == null) {
            return false;
        }
        float offsetTopDp = entry.offsetTopDp;
        List<?> items = feedVisibleItems(feedState);
        if (items == null || items.isEmpty()) {
            return false;
        }
        int barPx = context != null
                ? Math.round(offsetTopDp * context.getResources().getDisplayMetrics().density)
                : 0;
        int viewportStart = feedViewportStart(feedState);
        int bar = viewportStart + barPx;
        int scrollOffset = -(viewportStart + barPx);
        int target = keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
                ? findNextFeedTarget(items, bar)
                : findPrevFeedTarget(items, bar);
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || target >= 0) {
            feedScrollToItem(feedState, target, scrollOffset);
        }
        return true;
    }

    private static int findNextFeedTarget(List<?> items, int bar) {
        int smallestAboveBar = Integer.MAX_VALUE;
        int maxVisibleIndex = Integer.MIN_VALUE;
        for (Object item : items) {
            int index = feedItemIndex(item);
            int offset = feedItemOffset(item);
            if (index > maxVisibleIndex) {
                maxVisibleIndex = index;
            }
            if (offset > bar + 1 && index < smallestAboveBar) {
                smallestAboveBar = index;
            }
        }
        return smallestAboveBar != Integer.MAX_VALUE ? smallestAboveBar : maxVisibleIndex + 1;
    }

    private static int findPrevFeedTarget(List<?> items, int bar) {
        int largestBelowBar = -1;
        for (Object item : items) {
            int index = feedItemIndex(item);
            int offset = feedItemOffset(item);
            if (offset < bar - 1 && index > largestBelowBar) {
                largestBelowBar = index;
            }
        }
        return largestBelowBar;
    }

    private static PagerEntry findVisiblePager() {
        synchronized (PAGER_SCREENS) {
            for (int i = PAGER_SCREENS.size() - 1; i >= 0; i--) {
                PagerEntry entry = PAGER_SCREENS.get(i);
                Object screen = entry.screenRef.get();
                if (screen == null) {
                    PAGER_SCREENS.remove(i);
                    continue;
                }
                View pagerView = getPagerView(screen);
                if (pagerView != null && pagerView.isAttachedToWindow() && pagerView.isShown()) {
                    return entry;
                }
            }
        }
        return null;
    }

    private static Object resolveTargetRequester(PagerEntry visibleEntry, Object visibleScreen) {
        String id = normalizePostId(getCurrentPostId(visibleScreen));
        if (id == null) {
            id = visibleEntry.fallbackPostId;
        }

        Object state = findNewestStateForPostId(id);
        if (state == null) {
            return null;
        }
        WeakReference<Object> requesterRef = REQUESTERS.get(state);
        return requesterRef != null ? requesterRef.get() : null;
    }

    private static Object findNewestStateForPostId(String id) {
        if (id == null) {
            return null;
        }
        synchronized (STATE_POST_IDS) {
            for (int i = STATE_POST_IDS.size() - 1; i >= 0; i--) {
                StateEntry entry = STATE_POST_IDS.get(i);
                Object state = entry.stateRef.get();
                if (state == null) {
                    STATE_POST_IDS.remove(i);
                    continue;
                }
                if (id.equals(entry.postId)) {
                    return state;
                }
            }
        }
        return null;
    }

    private static String normalizePostId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        String normalized = id.startsWith("t3_") ? id.substring(3) : id;
        return normalized.isEmpty() ? null : normalized;
    }

    private static boolean isMediaPlaying(Context context) {
        if (context == null) {
            return false;
        }
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        return audioManager != null && audioManager.isMusicActive();
    }

    private static boolean isBackwardPending() {
        long until = backwardUntil;
        return until > 0L && SystemClock.uptimeMillis() <= until;
    }

    private static boolean isHandling(int keyCode) {
        return keyCode == KeyEvent.KEYCODE_VOLUME_UP ? handlingVolumeUp : handlingVolumeDown;
    }

    private static void setHandling(int keyCode, boolean handling) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            handlingVolumeUp = handling;
        } else {
            handlingVolumeDown = handling;
        }
    }

    private static final class PagerEntry {
        final WeakReference<Object> screenRef;
        String fallbackPostId;

        PagerEntry(Object screen) {
            this.screenRef = new WeakReference<>(screen);
        }
    }

    private static final class StateEntry {
        final WeakReference<Object> stateRef;
        final String postId;

        StateEntry(Object state, String postId) {
            this.stateRef = new WeakReference<>(state);
            this.postId = postId;
        }
    }

    static final class FeedEntry {
        final WeakReference<Object> stateRef;
        final float offsetTopDp;
        final WeakReference<Object> ownerScreenRef;

        FeedEntry(Object state, float offsetTopDp, Object ownerScreen) {
            this.stateRef = new WeakReference<>(state);
            this.offsetTopDp = offsetTopDp;
            this.ownerScreenRef = ownerScreen != null ? new WeakReference<>(ownerScreen) : null;
        }
    }

    private static final class VolumeKeyCallback implements InvocationHandler {
        private final Window.Callback delegate;
        private final WeakReference<Context> contextRef;

        VolumeKeyCallback(Window.Callback delegate, Context context) {
            this.delegate = delegate;
            this.contextRef = new WeakReference<>(context);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if ("equals".equals(name) && args != null && args.length == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(name) && (args == null || args.length == 0)) {
                return System.identityHashCode(proxy);
            }
            if ("dispatchKeyEvent".equals(name)
                    && args != null
                    && args.length == 1
                    && args[0] instanceof KeyEvent) {
                if (handleKey((KeyEvent) args[0], contextRef.get())) {
                    return Boolean.TRUE;
                }
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException e) {
                throw e.getCause() != null ? e.getCause() : e;
            }
        }
    }
}
