package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import kotlin.jvm.functions.Function0;

public final class TrackDownloadHelper {
    private static final String TAG = "TrackDownloadHelper";
    private static final String BTN_TAG = "morphe_download_btn";
    private static final long PAGE_TIMEOUT_MS = 20_000L;
    private static final long ENQUEUE_TIMEOUT_MS = 10_000L;
    private static final long POLL_INTERVAL_MS = 1_500L;
    private static final long POLL_MAX_MS = 10 * 60_000L;
    private static final int MAX_PAGES = 500;

    private static volatile Object trackEngagements;
    private static volatile Object userProfileOperations;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool();
    private static final ConcurrentHashMap<String, ScreenState> STATES = new ConcurrentHashMap<>();

    private static final WeakHashMap<View, Object> USER_TRACKS_VIEW_URNS = new WeakHashMap<>();
    private static final WeakHashMap<View, Object> PROFILE_VIEW_URNS = new WeakHashMap<>();
    private static final ThreadLocal<Object> PENDING_PROFILE_URN = new ThreadLocal<>();

    private enum Mode {
        USER_LIKES,
        USER_REPOSTS,
        USER_TRACKS,
        ARTIST_PROFILE
    }

    private static final class ScreenState {
        volatile String name = "INITIAL";
        volatile Object composeState;
        volatile long runId = 0L;
        volatile boolean cancelled = false;
        final List<Object> activeUrns = new ArrayList<>();
        final List<WeakReference<ImageButton>> xmlButtons = new ArrayList<>();
    }

    private static final class ClickFunction0 implements Function0<Object> {
        private final Runnable runnable;

        ClickFunction0(Runnable runnable) {
            this.runnable = runnable;
        }

        @Override
        public Object invoke() {
            runnable.run();
            return TrackDownloadBridge.kotlinUnit();
        }
    }

    private TrackDownloadHelper() {}

    public static void setTrackEngagements(Object instance) {
        if (instance != null) {
            trackEngagements = instance;
        }
    }

    public static void setUserProfileOperations(Object instance) {
        if (instance != null) {
            userProfileOperations = instance;
        }
    }

    public static void setPendingProfileUrn(Object urn) {
        if (urn != null) {
            PENDING_PROFILE_URN.set(urn);
        }
    }

    public static void tagProfileView(Object viewObj) {
        Object urn = PENDING_PROFILE_URN.get();
        PENDING_PROFILE_URN.remove();
        if (viewObj instanceof View && urn != null) {
            synchronized (PROFILE_VIEW_URNS) {
                PROFILE_VIEW_URNS.put((View) viewObj, urn);
            }
        }
    }

    // -------------------------------------------------------------------------
    // 1. Топ-треки артиста (Compose StartActionsRowScope после "...")
    // -------------------------------------------------------------------------
    public static void renderTopTracksDownloadButton(Object userHeaderItem, Object composer) {
        if (userHeaderItem == null || composer == null) return;
        List<?> tracks = TrackDownloadBridge.userHeaderTracks(userHeaderItem);
        if (tracks == null || tracks.isEmpty()) return;

        Object firstTrackUrn = TrackDownloadBridge.trackUrn(tracks.get(0));
        final String key = "top_tracks:" + firstTrackUrn + ":" + tracks.size();
        final List<Object> snapshotTracks = new ArrayList<>(tracks);

        Object composeState = ensureComposeState(key);
        Object enumVal = TrackDownloadBridge.readMutableState(composeState);

        final View localView = asView(TrackDownloadBridge.composeLocalView(composer));
        Function0<Object> onClick = new ClickFunction0(() -> {
            Context ctx = appContext(localView, null);
            startTopTracksDownload(key, snapshotTracks, ctx);
        });
        TrackDownloadBridge.renderComposeDownloadButton(enumVal, onClick, composer);
    }

    // -------------------------------------------------------------------------
    // 4. Профиль артиста (Compose TopAppBar ActionRowScope)
    // -------------------------------------------------------------------------
    public static void renderProfileDownloadButton(Object composer) {
        if (composer == null) return;
        final View localView = asView(TrackDownloadBridge.composeLocalView(composer));
        final Object userUrn = findUrnInParents(localView, PROFILE_VIEW_URNS);
        if (userUrn == null) return;

        final String key = "profile:" + userUrn;
        Object composeState = ensureComposeState(key);
        Object enumVal = TrackDownloadBridge.readMutableState(composeState);

        Function0<Object> onClick = new ClickFunction0(() -> {
            Context ctx = appContext(localView, null);
            startPagedDownload(key, Mode.ARTIST_PROFILE, userUrn, ctx);
        });
        TrackDownloadBridge.renderComposeDownloadButton(enumVal, onClick, composer);
    }

    // -------------------------------------------------------------------------
    // 2. Лайки и репосты другого пользователя (правый край Toolbar)
    // -------------------------------------------------------------------------
    public static void onPlayableFragmentViewCreated(Object fragment, Object rootViewObj) {
        if (fragment == null || !(rootViewObj instanceof View)) return;
        String cls = fragment.getClass().getName();
        final Mode mode;
        final String prefix;
        if ("com.soundcloud.android.profile.UserLikesFragment".equals(cls)) {
            mode = Mode.USER_LIKES;
            prefix = "likes:";
        } else if ("com.soundcloud.android.profile.UserRepostsFragment".equals(cls)) {
            mode = Mode.USER_REPOSTS;
            prefix = "reposts:";
        } else {
            return;
        }

        final Object userUrn = TrackDownloadBridge.userUrnFromArgs(fragment);
        if (userUrn == null) return;

        View rootView = (View) rootViewObj;
        ViewGroup toolbar = findToolbar(rootView);
        if (toolbar == null) return;
        if (toolbar.findViewWithTag(BTN_TAG) != null) return;

        final String key = prefix + userUrn;
        Context ctx = toolbar.getContext();
        int sizePx = dp(ctx, 48);
        int padPx = dp(ctx, 12);

        ImageButton btn = createXmlDownloadButton(ctx, padPx, key);
        btn.setOnClickListener(v -> startPagedDownload(key, mode, userUrn, appContext(v, fragment)));
        TrackDownloadBridge.addToolbarEndButton(toolbar, btn, sizePx, dp(ctx, 4));
        registerXmlButton(key, btn);
    }

    // -------------------------------------------------------------------------
    // 3. Все треки артиста (UserTracksFragment + UserHeaderRenderer)
    // -------------------------------------------------------------------------
    public static void onUserTracksFragmentViewCreated(Object fragment, Object rootViewObj) {
        if (fragment == null || !(rootViewObj instanceof View)) return;
        Object userUrn = TrackDownloadBridge.userUrnFromArgs(fragment);
        if (userUrn == null) return;
        synchronized (USER_TRACKS_VIEW_URNS) {
            USER_TRACKS_VIEW_URNS.put((View) rootViewObj, userUrn);
        }
    }

    public static void attachToUserTracksActionBar(Object actionBarObj) {
        if (!(actionBarObj instanceof ViewGroup)) return;
        final ViewGroup actionBar = (ViewGroup) actionBarObj;
        if (isComposeView(actionBar)) return;

        if (actionBar.isAttachedToWindow()) {
            tryInstallActionBarButton(actionBar);
        }
        actionBar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                tryInstallActionBarButton(actionBar);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {}
        });
    }

    private static void tryInstallActionBarButton(final ViewGroup actionBar) {
        if (actionBar.findViewWithTag(BTN_TAG) != null) return;
        final Object userUrn = findUrnInParents(actionBar, USER_TRACKS_VIEW_URNS);
        if (userUrn == null) return;

        final String key = "tracks:" + userUrn;
        Context ctx = actionBar.getContext();
        final int sizePx = dp(ctx, 44);
        int padPx = dp(ctx, 10);

        final ImageButton btn = createXmlDownloadButton(ctx, padPx, key);
        btn.setOnClickListener(v -> startPagedDownload(key, Mode.USER_TRACKS, userUrn, appContext(v, null)));

        if (actionBar instanceof LinearLayout) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(sizePx, sizePx);
            lp.gravity = Gravity.CENTER_VERTICAL;
            lp.setMarginStart(dp(ctx, 12));
            actionBar.addView(btn, 0, lp);
        } else if (actionBar instanceof FrameLayout) {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(sizePx, sizePx, Gravity.START | Gravity.CENTER_VERTICAL);
            lp.setMarginStart(dp(ctx, 12));
            actionBar.addView(btn, lp);
        } else {
            ViewGroup.MarginLayoutParams lp = new ViewGroup.MarginLayoutParams(sizePx, sizePx);
            lp.setMarginStart(dp(ctx, 12));
            actionBar.addView(btn, lp);
            actionBar.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                int h = b - t;
                int top = Math.max(0, (h - sizePx) / 2);
                ViewGroup.MarginLayoutParams cur = (ViewGroup.MarginLayoutParams) btn.getLayoutParams();
                if (cur != null && cur.topMargin != top) {
                    cur.topMargin = top;
                    btn.requestLayout();
                }
            });
            btn.bringToFront();
        }
        registerXmlButton(key, btn);
    }

    // -------------------------------------------------------------------------
    // Логика скачивания, пагинации и отмены
    // -------------------------------------------------------------------------
    private static void startTopTracksDownload(final String key, final List<Object> trackItems, final Context ctx) {
        final long myRunId = beginOrCancelDownload(key, ctx);
        if (myRunId < 0) return;

        EXECUTOR.execute(() -> {
            try {
                LinkedHashSet<Object> urns = new LinkedHashSet<>();
                for (Object item : trackItems) {
                    if (isCancelled(key, myRunId)) return;
                    if (item != null && TrackDownloadBridge.isTrackPlayable(item)) {
                        Object urn = TrackDownloadBridge.trackUrn(item);
                        if (urn != null) urns.add(urn);
                    }
                }
                enqueueUrns(key, myRunId, urns, ctx);
            } catch (Throwable t) {
                Log.e(TAG, "Top tracks download failed", t);
                if (!isCancelled(key, myRunId)) {
                    updateState(key, "INITIAL");
                    toast(ctx, str("Lỗi tải xuống: ", "Download failed: ") + errText(t));
                }
            }
        });
    }

    private static void startPagedDownload(final String key, final Mode mode, final Object userUrn, final Context ctx) {
        final long myRunId = beginOrCancelDownload(key, ctx);
        if (myRunId < 0) return;

        EXECUTOR.execute(() -> {
            Object profileOps = userProfileOperations;
            if (profileOps == null) {
                updateState(key, "INITIAL");
                toast(ctx, str("Dịch vụ hồ sơ chưa sẵn sàng", "Profile service not ready"));
                return;
            }
            try {
                LinkedHashSet<Object> urns = new LinkedHashSet<>();
                Set<String> visitedLinks = new HashSet<>();
                String nextLink = null;

                for (int page = 0; page < MAX_PAGES; page++) {
                    if (isCancelled(key, myRunId)) return;

                    Object observable = fetchPageObservable(profileOps, mode, userUrn, nextLink);
                    if (observable == null) break;

                    RxFirstEmissionObserver observer = new RxFirstEmissionObserver();
                    TrackDownloadBridge.subscribeObservable(observable, observer);
                    Object apiCollection = observer.awaitFirst(PAGE_TIMEOUT_MS);
                    if (apiCollection == null) break;

                    List<?> items = TrackDownloadBridge.apiCollectionItems(apiCollection);
                    if (items != null) {
                        for (Object playable : items) {
                            Object track = TrackDownloadBridge.playableToTrack(playable);
                            if (track != null && TrackDownloadBridge.isTrackPlayable(track)) {
                                Object urn = TrackDownloadBridge.trackUrn(track);
                                if (urn != null) urns.add(urn);
                            }
                        }
                    }

                    nextLink = TrackDownloadBridge.apiCollectionNextPage(apiCollection);
                    if (nextLink == null || nextLink.isEmpty() || !visitedLinks.add(nextLink)) {
                        break;
                    }
                }

                enqueueUrns(key, myRunId, urns, ctx);
            } catch (Throwable t) {
                Log.e(TAG, "Paged download failed for " + mode, t);
                if (!isCancelled(key, myRunId)) {
                    updateState(key, "INITIAL");
                    toast(ctx, str("Lỗi tải: ", "Load failed: ") + errText(t));
                }
            }
        });
    }

    private static Object fetchPageObservable(Object ops, Mode mode, Object userUrn, String nextLink) {
        switch (mode) {
            case USER_LIKES:
                return nextLink == null
                    ? TrackDownloadBridge.userLikesFirst(ops, userUrn)
                    : TrackDownloadBridge.userLikesNext(ops, nextLink);
            case USER_REPOSTS:
                return nextLink == null
                    ? TrackDownloadBridge.userRepostsFirst(ops, userUrn)
                    : TrackDownloadBridge.userRepostsNext(ops, nextLink);
            case USER_TRACKS:
            case ARTIST_PROFILE:
                return nextLink == null
                    ? TrackDownloadBridge.userTracksLargePage(ops, userUrn)
                    : TrackDownloadBridge.userTracksNext(ops, nextLink);
        }
        return null;
    }

    private static void enqueueUrns(String key, long myRunId, Set<Object> urns, Context ctx) {
        if (isCancelled(key, myRunId)) return;
        Object engagements = trackEngagements;
        if (engagements == null) {
            updateState(key, "INITIAL");
            toast(ctx, str("Dịch vụ ngoại tuyến chưa sẵn sàng", "Offline service not ready"));
            return;
        }
        Object offlineOps = TrackDownloadBridge.getOfflineContentOperations(engagements);
        if (offlineOps == null) {
            updateState(key, "INITIAL");
            return;
        }
        if (urns.isEmpty()) {
            updateState(key, "INITIAL");
            toast(ctx, str("Không có bài hát có thể tải xuống", "No downloadable tracks found"));
            return;
        }

        ScreenState st = getOrCreateState(key);
        synchronized (st) {
            st.activeUrns.clear();
            st.activeUrns.addAll(urns);
        }

        updateState(key, "DOWNLOADING");
        toast(ctx, str("Đang tải bài hát: " + urns.size(), "Downloading tracks: " + urns.size()));

        int queued = 0;
        for (Object urn : urns) {
            if (isCancelled(key, myRunId)) return;
            try {
                Object completable = TrackDownloadBridge.makeTrackAvailableOffline(offlineOps, urn);
                if (completable != null) {
                    RxCompletableWaitObserver wait = new RxCompletableWaitObserver();
                    TrackDownloadBridge.subscribeCompletable(completable, wait);
                    if (wait.await(ENQUEUE_TIMEOUT_MS)) {
                        queued++;
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "Failed to enqueue track: " + urn, t);
            }
        }

        if (isCancelled(key, myRunId)) return;

        if (queued == 0) {
            updateState(key, "INITIAL");
            toast(ctx, str("Không thể thêm bài hát vào hàng đợi", "Failed to queue tracks"));
            return;
        }

        // Ждём фактического завершения фоновой загрузки файлов, чтобы кнопка оставалась в DOWNLOADING
        // (её можно нажать для остановки) и перешла в DOWNLOADED только после скачивания.
        waitUntilOfflineDownloadsFinish(key, myRunId, offlineOps, urns);

        if (!isCancelled(key, myRunId)) {
            updateState(key, "DOWNLOADED");
            toast(ctx, str("Đã lưu ngoại tuyến: " + queued, "Downloaded offline: " + queued));
        }
    }

    private static void waitUntilOfflineDownloadsFinish(String key, long myRunId, Object offlineOps, Set<Object> urns) {
        long deadline = System.currentTimeMillis() + POLL_MAX_MS;
        while (!isCancelled(key, myRunId) && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(POLL_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            if (isCancelled(key, myRunId)) return;

            Map<?, ?> stateMap = queryDownloadsMap(offlineOps);
            if (stateMap == null || stateMap.isEmpty()) {
                return;
            }
            boolean anyInProgress = false;
            boolean recognizedAnyState = false;
            for (Object urn : urns) {
                Object val = stateMap.get(urn);
                if (val == null) continue;
                String s = val.toString().toUpperCase(Locale.US);
                if (s.contains("REQUESTED") || s.contains("DOWNLOADING") || s.contains("QUEUED") || s.contains("PENDING")) {
                    anyInProgress = true;
                    recognizedAnyState = true;
                    break;
                }
                if (s.contains("DOWNLOADED") || s.contains("COMPLETED") || s.contains("OFFLINE")) {
                    recognizedAnyState = true;
                }
            }
            if (!recognizedAnyState || !anyInProgress) {
                return;
            }
        }
    }

    private static Map<?, ?> queryDownloadsMap(Object offlineOps) {
        try {
            Object single = TrackDownloadBridge.queryTrackDownloadsMapSingle(offlineOps);
            if (single == null) return null;
            RxSingleWaitObserver observer = new RxSingleWaitObserver();
            TrackDownloadBridge.subscribeSingle(single, observer);
            Object result = observer.await(5_000L);
            return result instanceof Map ? (Map<?, ?>) result : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static long beginOrCancelDownload(final String key, final Context ctx) {
        final ScreenState st = getOrCreateState(key);
        final List<Object> urnsToCancel;
        final long newRunId;

        synchronized (st) {
            if ("PREPARING".equals(st.name) || "DOWNLOADING".equals(st.name)) {
                st.cancelled = true;
                st.runId++;
                urnsToCancel = new ArrayList<>(st.activeUrns);
                st.activeUrns.clear();
                updateState(key, "INITIAL");
                toast(ctx, str("Đã dừng tải", "Download stopped"));
                if (!urnsToCancel.isEmpty()) {
                    EXECUTOR.execute(() -> cancelOfflineUrns(urnsToCancel));
                }
                return -1L;
            }
            st.cancelled = false;
            st.activeUrns.clear();
            newRunId = ++st.runId;
        }
        updateState(key, "PREPARING");
        return newRunId;
    }

    private static void cancelOfflineUrns(List<Object> urns) {
        Object engagements = trackEngagements;
        if (engagements == null) return;
        Object offlineOps = TrackDownloadBridge.getOfflineContentOperations(engagements);
        if (offlineOps == null) return;
        for (Object urn : urns) {
            try {
                Object completable = TrackDownloadBridge.makeTrackNotAvailableOffline(offlineOps, urn);
                if (completable != null) {
                    RxCompletableWaitObserver wait = new RxCompletableWaitObserver();
                    TrackDownloadBridge.subscribeCompletable(completable, wait);
                    wait.await(ENQUEUE_TIMEOUT_MS);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static boolean isCancelled(String key, long myRunId) {
        ScreenState st = STATES.get(key);
        return st == null || st.cancelled || st.runId != myRunId;
    }

    // -------------------------------------------------------------------------
    // Управление состоянием кнопок и UI-утилиты
    // -------------------------------------------------------------------------
    private static ScreenState getOrCreateState(String key) {
        ScreenState st = STATES.get(key);
        if (st == null) {
            st = new ScreenState();
            ScreenState prev = STATES.putIfAbsent(key, st);
            if (prev != null) st = prev;
        }
        return st;
    }

    private static Object ensureComposeState(String key) {
        ScreenState st = getOrCreateState(key);
        if (st.composeState == null) {
            synchronized (st) {
                if (st.composeState == null) {
                    st.composeState = TrackDownloadBridge.createMutableState(
                        TrackDownloadBridge.downloadStateEnum(st.name)
                    );
                }
            }
        }
        return st.composeState;
    }

    private static void registerXmlButton(String key, ImageButton btn) {
        ScreenState st = getOrCreateState(key);
        synchronized (st.xmlButtons) {
            st.xmlButtons.add(new WeakReference<>(btn));
        }
        applyStateToXmlButton(btn, st.name);
    }

    private static void updateState(final String key, final String stateName) {
        final ScreenState st = getOrCreateState(key);
        st.name = stateName;
        MAIN.post(() -> {
            Object composeState = st.composeState;
            if (composeState != null) {
                TrackDownloadBridge.writeMutableState(
                    composeState,
                    TrackDownloadBridge.downloadStateEnum(stateName)
                );
            }
            synchronized (st.xmlButtons) {
                Iterator<WeakReference<ImageButton>> it = st.xmlButtons.iterator();
                while (it.hasNext()) {
                    ImageButton btn = it.next().get();
                    if (btn == null) {
                        it.remove();
                    } else {
                        applyStateToXmlButton(btn, stateName);
                    }
                }
            }
        });
    }

    private static void applyStateToXmlButton(ImageButton btn, String stateName) {
        Object enumVal = TrackDownloadBridge.downloadStateEnum(stateName);
        if (enumVal == null) return;
        int iconRes = TrackDownloadBridge.downloadStateIconRes(enumVal);
        int descRes = TrackDownloadBridge.downloadStateDescRes(enumVal);
        if (iconRes != 0) btn.setImageResource(iconRes);
        if (descRes != 0) btn.setContentDescription(btn.getContext().getString(descRes));
    }

    private static ImageButton createXmlDownloadButton(Context ctx, int padPx, String key) {
        ImageButton btn = new ImageButton(ctx);
        btn.setTag(BTN_TAG);
        btn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        btn.setPadding(padPx, padPx, padPx, padPx);

        TypedValue bg = new TypedValue();
        if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, bg, true)
            && bg.resourceId != 0) {
            btn.setBackgroundResource(bg.resourceId);
        } else {
            btn.setBackgroundColor(Color.TRANSPARENT);
        }

        int tintColor = resolvePrimaryTextColor(ctx);
        btn.setImageTintList(ColorStateList.valueOf(tintColor));
        applyStateToXmlButton(btn, getOrCreateState(key).name);
        return btn;
    }

    private static int resolvePrimaryTextColor(Context ctx) {
        TypedValue tv = new TypedValue();
        if (ctx.getTheme().resolveAttribute(android.R.attr.textColorPrimary, tv, true)) {
            if (tv.resourceId != 0) {
                return ctx.getColor(tv.resourceId);
            }
            return tv.data;
        }
        return Color.WHITE;
    }

    private static ViewGroup findToolbar(View root) {
        int id = TrackDownloadBridge.toolbarId();
        if (id != 0) {
            View found = root.findViewById(id);
            if (TrackDownloadBridge.isToolbar(found) && found instanceof ViewGroup) {
                return (ViewGroup) found;
            }
        }
        return findToolbarRecursive(root);
    }

    private static ViewGroup findToolbarRecursive(View view) {
        if (TrackDownloadBridge.isToolbar(view) && view instanceof ViewGroup) {
            return (ViewGroup) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ViewGroup found = findToolbarRecursive(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Object findUrnInParents(View start, WeakHashMap<View, Object> map) {
        if (start == null) return null;
        synchronized (map) {
            Object urn = map.get(start);
            if (urn != null) return urn;
            ViewParent parent = start.getParent();
            while (parent instanceof View) {
                View v = (View) parent;
                urn = map.get(v);
                if (urn != null) return urn;
                parent = v.getParent();
            }
        }
        return null;
    }

    private static boolean isComposeView(View view) {
        for (Class<?> c = view.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().contains("ComposeView")) return true;
        }
        return false;
    }

    private static View asView(Object obj) {
        return obj instanceof View ? (View) obj : null;
    }

    private static Context appContext(View view, Object fragment) {
        if (view != null && view.getContext() != null) {
            return view.getContext().getApplicationContext();
        }
        if (fragment != null) {
            Context c = TrackDownloadBridge.fragmentContext(fragment);
            if (c != null) return c.getApplicationContext();
        }
        return null;
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    private static String errText(Throwable t) {
        String msg = t.getMessage();
        return msg != null && !msg.isEmpty() ? t.getClass().getSimpleName() + ": " + msg : t.getClass().getSimpleName();
    }

    private static String str(String vi, String en) {
        return "vi".equalsIgnoreCase(Locale.getDefault().getLanguage()) ? vi : en;
    }

    private static void toast(final Context ctx, final String text) {
        if (ctx == null) return;
        MAIN.post(() -> Toast.makeText(ctx, text, Toast.LENGTH_SHORT).show());
    }
}