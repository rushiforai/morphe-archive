package app.voidhack.extension.applemusic.predictiveback;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.ColorSpace;
import android.graphics.HardwareRenderer;
import android.graphics.RecordingCanvas;
import android.graphics.RenderNode;
import android.hardware.HardwareBuffer;
import android.media.Image;
import android.media.ImageReader;
import android.window.OnBackInvokedCallback;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.Window;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.PathInterpolator;
import android.window.BackEvent;
import android.window.OnBackAnimationCallback;
import android.window.OnBackInvokedDispatcher;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

import app.voidhack.extension.applemusic.appearance.SettingsPage;

/**
 * Predictive back cho trang album/playlist: trang trượt ngang theo ngón tay, trang trước dịch vào
 * từ bên trái và sáng dần (kiểu One UI); thả ra thì đóng, huỷ thì bật về. Chỉ chạy trên Android 14 trở lên.
 */
public final class PredictiveBack implements Application.ActivityLifecycleCallbacks {
    private static final String TAG = "VoidhackBack";

    /** Phía trang mới trượt vào: theo lần chạm gần nhất, -1 là từ trái, 1 là từ phải. */
    private static int openSide = 1;
    private static final long TAP_WINDOW_MS = 1500, MENU_WINDOW_MS = 30_000, COVER_HOLD_MS = 160, COVER_FADE_MS = 180;
    private static final long CLOSE_MS = 280, CANCEL_MS = 220;
    private static final long OPEN_MS = 320, LOADING_POLL_MS = 50, LOADING_LIMIT_MS = 4000, REVEAL_MS = 180;
    /** Chờ trang dựng xong phần nặng rồi mới trượt: chờ nội dung tối đa SOFT, chờ luồng rảnh tối đa HARD. */
    private static final long SETTLE_SOFT_MS = 250, SETTLE_HARD_MS = 450, SMOOTH_FRAME_MS = 34, MAX_STEP_MS = 24;
    private static final long[] RECHECK_MS = {50, 250, 600, 1500};
    /** Trang trước bắt đầu lệch trái bấy nhiêu bề rộng và bị phủ tối bấy nhiêu (0..255). */
    private static final float PARALLAX = 0.25f;
    private static final int DIM = 51;

    private static WeakReference<Activity> current = new WeakReference<>(null);
    private static final Set<Window> wrapped = Collections.newSetFromMap(new WeakHashMap<>());
    // Ảnh màn hình ngay trước lần chạm gần nhất: trang trước, để che chỗ nháy khi app dựng lại nó.
    private static Bitmap lastScreen;
    private static long lastScreenTime;
    private static Runnable dismissCover;
    // Ảnh cả cửa sổ (có mini-player, tab bar) chụp lúc mở menu: nền cho cửa sổ Settings che kín màn hình.
    private static Bitmap lastFull;
    private static long lastFullTime;
    private static WeakReference<Page> active = new WeakReference<>(null);
    private static final WeakHashMap<Dialog, WeakReference<DialogPage>> dialogs = new WeakHashMap<>();

    private static void watchTouches(Activity activity) {
        Window window = activity.getWindow();
        if (!wrapped.add(window)) return;
        Window.Callback original = window.getCallback();
        float[] down = new float[2];
        Page[] arrow = new Page[1];
        int slop = android.view.ViewConfiguration.get(activity).getScaledTouchSlop();
        window.setCallback((Window.Callback) Proxy.newProxyInstance(Window.Callback.class.getClassLoader(),
                new Class<?>[] {Window.Callback.class}, (proxy, method, args) -> {
                    if ("dispatchTouchEvent".equals(method.getName())) {
                        MotionEvent event = (MotionEvent) args[0];
                        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                            down[0] = event.getX();
                            openSide = event.getX() < window.getDecorView().getWidth() / 2f ? -1 : 1;
                            down[1] = event.getY();
                            if (dismissCover != null) dismissCover.run();
                            arrow[0] = arrowAt(window, down[0], down[1]);
                        } else if (event.getActionMasked() == MotionEvent.ACTION_UP
                                && Math.hypot(event.getX() - down[0], event.getY() - down[1]) <= slop) {
                            // Chỉ chụp khi là cú chạm: vuốt/cuộn không còn tốn thời gian chụp màn hình.
                            Page page = arrow[0];
                            if (page != null && event.getEventTime() - event.getDownTime() < 500
                                    && arrowAt(window, event.getX(), event.getY()) == page) {
                                // Nút mũi tên: huỷ cú bấm của app rồi đóng trang bằng cùng hiệu ứng vuốt.
                                MotionEvent cancel = MotionEvent.obtain(event);
                                cancel.setAction(MotionEvent.ACTION_CANCEL);
                                try {
                                    method.invoke(original, cancel);
                                } finally {
                                    cancel.recycle();
                                }
                                page.close();
                                return true;
                            }
                            capture(window);
                            // Trang không có cử chỉ riêng: để app tự xử lý cú bấm, trang đóng thật mới trượt.
                            if (inArrowArea(window, down[0], down[1])
                                    && inArrowArea(window, event.getX(), event.getY())) {
                                try {
                                    slideOutIfClosed(window);
                                } catch (RuntimeException error) {
                                    PatchLog.w(TAG, "Could not animate the back arrow", error);
                                }
                            }
                        }
                    }
                    // Mở menu hay activity khác: chụp lại màn hình đang đứng, vì cú chạm chọn mục
                    // trong menu nằm ở cửa sổ khác nên không đi qua đây.
                    if ("onWindowFocusChanged".equals(method.getName()) && Boolean.FALSE.equals(args[0])) {
                        try {
                            capture(window);
                            captureFull(window);
                        } catch (RuntimeException error) {
                            PatchLog.w(TAG, "Could not capture the previous page", error);
                        }
                    }
                    try {
                        return method.invoke(original, args);
                    } catch (InvocationTargetException error) {
                        throw error.getCause();
                    }
                }));
    }

    /**
     * Chụp riêng khung chứa trang (tab_navigation_host). Mini-player và tab bar nằm ngoài khung này
     * nên không lọt vào ảnh. Màn hình không có khung đó thì chụp cả cửa sổ như cũ.
     */
    private static void capture(Window window) {
        View decor = window.getDecorView();
        if (Build.VERSION.SDK_INT < 34 || !enabled(decor.getContext())
                || decor.getWidth() == 0 || decor.getHeight() == 0) return;
        Context context = decor.getContext();
        int id = context.getResources().getIdentifier("tab_navigation_host", "id", context.getPackageName());
        View host = id == 0 ? null : decor.findViewById(id);
        long time = SystemClock.uptimeMillis();
        Activity activity = current.get();
        if (host != null && host.isShown() && activity != null) {
            try {
                Bitmap page = render(decor, host, surfaceColor(activity, host));
                if (page != null) {
                    lastScreen = page;
                    lastScreenTime = time;
                }
            } catch (RuntimeException error) {
                PatchLog.w(TAG, "Could not render the previous page", error);
            }
            // Không lùi về chụp cả màn hình: ảnh đó có mini-player và tab bar.
            return;
        }
        copyWindow(window, screen -> {
            lastScreen = screen;
            lastScreenTime = time;
        });
    }

    private static void captureFull(Window window) {
        View decor = window.getDecorView();
        if (Build.VERSION.SDK_INT < 34 || !enabled(decor.getContext())
                || decor.getWidth() == 0 || decor.getHeight() == 0) return;
        long time = SystemClock.uptimeMillis();
        copyWindow(window, screen -> {
            lastFull = screen;
            lastFullTime = time;
        });
    }

    private static void copyWindow(Window window, java.util.function.Consumer<Bitmap> done) {
        View decor = window.getDecorView();
        Bitmap screen = Bitmap.createBitmap(decor.getWidth(), decor.getHeight(), Bitmap.Config.ARGB_8888);
        PixelCopy.request(window, screen, result -> {
            if (result == PixelCopy.SUCCESS) {
                screen.prepareToDraw();
                done.accept(screen);
            }
        }, new Handler(Looper.getMainLooper()));
    }

    /** Trang đang nhận cử chỉ, nếu điểm chạm nằm trên nút mũi tên của nó. */
    private static Page arrowAt(Window window, float x, float y) {
        Page page = active.get();
        return page != null && page.isArrow(window, x, y) ? page : null;
    }

    /** Vẽ host bằng GPU vào một bitmap cỡ cửa sổ, đúng vị trí của nó. */
    private static Bitmap render(View decor, View host, int background) {
        int width = decor.getWidth(), height = decor.getHeight();
        int[] at = new int[2];
        host.getLocationInWindow(at);
        try (ImageReader reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 1,
                HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE | HardwareBuffer.USAGE_GPU_COLOR_OUTPUT)) {
            RenderNode node = new RenderNode("voidhack-previous-page");
            node.setPosition(0, 0, width, height);
            RecordingCanvas canvas = node.beginRecording();
            try {
                canvas.drawColor(background);
                canvas.translate(at[0], at[1]);
                host.draw(canvas);
            } finally {
                node.endRecording();
            }
            HardwareRenderer renderer = new HardwareRenderer();
            try {
                renderer.setSurface(reader.getSurface());
                renderer.setContentRoot(node);
                renderer.createRenderRequest().setWaitForPresent(true).syncAndDraw();
                try (Image image = reader.acquireNextImage()) {
                    if (image == null) return null;
                    try (HardwareBuffer buffer = image.getHardwareBuffer()) {
                        return buffer == null ? null
                                : Bitmap.wrapHardwareBuffer(buffer, ColorSpace.get(ColorSpace.Named.SRGB));
                    }
                }
            } finally {
                renderer.destroy();
                node.discardDisplayList();
            }
        }
    }

    private static final long ARROW_LIMIT_MS = 700;

    /** Góc trên, phía đầu dòng: chỗ của nút mũi tên. */
    private static boolean inArrowArea(Window window, float x, float y) {
        View decor = window.getDecorView();
        float size = 68f * decor.getResources().getDisplayMetrics().density;
        float fromStart = decor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? decor.getWidth() - x : x;
        android.view.WindowInsets insets = decor.getRootWindowInsets();
        float top = insets == null || Build.VERSION.SDK_INT < 30 ? 0
                : insets.getInsets(android.view.WindowInsets.Type.statusBars()).top;
        return fromStart <= size && y >= top && y <= top + size;
    }

    private static View deepestAt(View view, float x, float y) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            RectF area = new RectF();
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View child = group.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE || child.getAlpha() == 0f) continue;
                bounds(child, area);
                if (area.contains(x, y)) return deepestAt(child, x, y);
            }
        }
        return view;
    }

    /**
     * Theo dõi nội dung giữa màn hình sau cú bấm mũi tên. Nếu nó bị gỡ (trang đã đóng) thì phủ ảnh
     * trang vừa đóng lên trang trước rồi trượt ra. Không có gì đóng thì không làm gì.
     */
    private static void slideOutIfClosed(Window window) {
        View decor = window.getDecorView();
        if (Build.VERSION.SDK_INT < 34 || !enabled(decor.getContext())) return;
        Context context = decor.getContext();
        int id = context.getResources().getIdentifier("tab_navigation_host", "id", context.getPackageName());
        View found = id == 0 ? null : decor.findViewById(id);
        Bitmap page = lastScreen;
        // Activity khác (không có khung trang) đã có hiệu ứng đóng của hệ thống.
        if (!(found instanceof ViewGroup) || !found.isShown() || page == null) return;
        // Ảnh này là trang sắp đóng, không được dùng làm "trang trước" cho trang nào.
        lastScreenTime = 0;
        ViewGroup host = (ViewGroup) found;
        View hit = deepestAt(host, decor.getWidth() / 2f, decor.getHeight() / 2f);
        View target = hit;
        // Dòng trong danh sách có thể bị tái sử dụng, nên theo dõi cả danh sách hay trang Compose.
        for (View v = hit; v != host && v.getParent() instanceof View; v = (View) v.getParent()) {
            String name = v.getClass().getName();
            if (name.endsWith("RecyclerView") || name.endsWith("ComposeView")) target = v;
        }
        if (target == host) return;
        View watched = target;
        View.OnAttachStateChangeListener listener = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {}

            @Override public void onViewDetachedFromWindow(View v) {
                watched.removeOnAttachStateChangeListener(this);
                if (host.isAttachedToWindow()) slideOut(host, page);
            }
        };
        watched.addOnAttachStateChangeListener(listener);
        host.postDelayed(() -> watched.removeOnAttachStateChangeListener(listener), ARROW_LIMIT_MS);
    }

    private static void slideOut(ViewGroup host, Bitmap page) {
        if (dismissCover != null) dismissCover.run();
        int[] at = new int[2];
        host.getLocationInWindow(at);
        int width = host.getWidth(), height = host.getHeight();
        float[] progress = {0f};
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        Drawable cover = new Drawable() {
            @Override public void draw(Canvas canvas) {
                float left = width * progress[0];
                canvas.save();
                // host có thể đang được dịch con, còn lớp phủ thì đứng theo host.
                canvas.clipRect(0, 0, width, height);
                paint.setColor(Color.argb((int) (DIM * (1f - progress[0])), 0, 0, 0));
                canvas.drawRect(0, 0, left, height, paint);
                canvas.clipRect(left, 0, width, height);
                paint.setColor(Color.BLACK);
                canvas.drawBitmap(page, left - at[0], -at[1], paint);
                canvas.restore();
            }

            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(ColorFilter filter) {}
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
        cover.setBounds(0, 0, width, height);
        host.getOverlay().add(cover);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(CLOSE_MS);
        // Cho trang trước một nhịp để dựng xong rồi mới trượt.
        animator.setStartDelay(48);
        animator.setInterpolator(motionCurve());
        animator.addUpdateListener(a -> {
            progress[0] = (Float) a.getAnimatedValue();
            shift(host, -PARALLAX * width * (1f - progress[0]));
            cover.invalidateSelf();
            host.invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) {
                shift(host, 0f);
                host.getOverlay().remove(cover);
                dismissCover = null;
            }
        });
        dismissCover = animator::end;
        animator.start();
    }

    private static void shift(ViewGroup host, float x) {
        for (int i = 0; i < host.getChildCount(); i++) host.getChildAt(i).setTranslationX(x);
    }

    private static final WeakHashMap<Window, PlayerBack> players = new WeakHashMap<>();

    private static void watchPlayer(Activity activity) {
        if (Build.VERSION.SDK_INT < 34) return;
        Window window = activity.getWindow();
        if (players.containsKey(window)) return;
        // Listener nằm trong cây view của chính cửa sổ nên sống đúng bằng cửa sổ đó.
        PlayerBack player = new PlayerBack(activity);
        players.put(window, player);
        window.getDecorView().getViewTreeObserver().addOnPreDrawListener(player);
    }

    /**
     * Trình phát đang mở hết: vuốt back thì hạ nhẹ theo ngón tay, thả ra thì để app thu về mini player
     * và cho trình phát rơi tiếp từ đúng chỗ đang đứng.
     */
    private static final class PlayerBack implements ViewTreeObserver.OnPreDrawListener, OnBackAnimationCallback {
        // Phần chiều cao màn hình hạ xuống khi vuốt hết cỡ.
        private static final float PEEK = 0.12f;
        // Chờ app bắt đầu thu; quá hạn mà chưa nhúc nhích (vd. chỉ đóng tab lời) thì đưa về chỗ cũ.
        private static final long WAIT_MS = 180, DROP_LIMIT_MS = 700;

        private final WeakReference<Activity> activity;
        private WeakReference<View> rootRef = new WeakReference<>(null);
        private long nextSearch;
        private boolean registered, busy;
        private View sheet;

        PlayerBack(Activity activity) {
            this.activity = new WeakReference<>(activity);
        }

        @Override public boolean onPreDraw() {
            Activity owner = activity.get();
            // Đang vuốt hoặc đang rơi thì vị trí trình phát do ta dịch, không xét lại.
            if (owner == null || busy) return true;
            boolean expanded = expanded(owner);
            if (expanded == registered) return true;
            registered = expanded;
            if (expanded) {
                owner.getOnBackInvokedDispatcher()
                        .registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, this);
            } else {
                owner.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(this);
            }
            return true;
        }

        private View root(Activity owner) {
            View root = rootRef.get();
            if (root != null && root.isAttachedToWindow()) return root;
            long now = SystemClock.uptimeMillis();
            if (now < nextSearch) return null;
            nextSearch = now + 300;
            int id = owner.getResources().getIdentifier("player_root", "id", owner.getPackageName());
            root = id == 0 ? null : owner.findViewById(id);
            rootRef = new WeakReference<>(root);
            return root;
        }

        private boolean expanded(Activity owner) {
            View root = root(owner);
            if (root == null || !root.isShown() || root.getHeight() == 0 || !enabled(owner)) return false;
            return Math.abs(top(root)) < 0.02f * root.getHeight();
        }

        private static int top(View view) {
            int[] at = new int[2];
            view.getLocationOnScreen(at);
            return at[1];
        }

        /** View mà app kéo lên xuống: con trực tiếp của CoordinatorLayout chứa trình phát. */
        private static View sheetOf(View root) {
            for (View v = root; v.getParent() instanceof View; v = (View) v.getParent()) {
                if (v.getParent().getClass().getName().contains("CoordinatorLayout")) return v;
            }
            return root;
        }

        @Override public void onBackStarted(BackEvent event) {
            Activity owner = activity.get();
            View root = owner == null ? null : root(owner);
            if (root == null) return;
            busy = true;
            sheet = sheetOf(root);
            sheet.animate().cancel();
        }

        @Override public void onBackProgressed(BackEvent event) {
            if (sheet == null) return;
            float progress = Math.max(0f, Math.min(1f, event.getProgress()));
            // Nhúc nhích rõ ngay từ đầu rồi chậm dần.
            float eased = 1f - (1f - progress) * (1f - progress);
            sheet.setTranslationY(sheet.getHeight() * PEEK * eased);
        }

        @Override public void onBackCancelled() {
            if (sheet == null) {
                busy = false;
                return;
            }
            sheet.animate().translationY(0f).setDuration(CANCEL_MS).withEndAction(() -> busy = false).start();
        }

        @Override public void onBackInvoked() {
            Activity owner = activity.get();
            if (owner == null) return;
            View moving = sheet;
            // Gỡ callback của mình trước để nút back đi vào đúng xử lý của app.
            owner.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(this);
            registered = false;
            busy = true;
            if (moving == null) {
                // Nút back 3 phím: không có cử chỉ, cứ để app thu như thường.
                owner.onBackPressed();
                busy = false;
                return;
            }
            float offset = moving.getTranslationY();
            int start = Math.round(top(moving) - offset);
            long began = SystemClock.uptimeMillis();
            owner.onBackPressed();
            boolean[] moved = {false};
            moving.postOnAnimation(new Runnable() {
                @Override public void run() {
                    int now = Math.round(top(moving) - moving.getTranslationY());
                    long elapsed = SystemClock.uptimeMillis() - began;
                    if (now - start > 2) moved[0] = true;
                    // Đứng yên tại chỗ đã hạ cho tới khi app đuổi kịp, nên không bị nảy ngược lên.
                    float left = Math.max(0f, offset - (now - start));
                    moving.setTranslationY(left);
                    boolean stuck = !moved[0] && elapsed > WAIT_MS;
                    if (left > 0f && !stuck && elapsed < DROP_LIMIT_MS && moving.isAttachedToWindow()) {
                        moving.postOnAnimation(this);
                        return;
                    }
                    sheet = null;
                    moving.animate().translationY(0f).setDuration(left > 0f ? CANCEL_MS : 0)
                            .withEndAction(() -> busy = false).start();
                }
            });
        }
    }

    public static void init(Application app) {
        app.registerActivityLifecycleCallbacks(new PredictiveBack());
    }

    /** Luôn bật từ Android 14, máy cũ hơn thì tắt; không có công tắc trong cài đặt. */
    public static boolean enabled(Context context) {
        return Build.VERSION.SDK_INT >= 34;
    }

    private static final String MUSIC = "com.apple.android.music.";
    private static final java.util.List<String> PAGES = java.util.Arrays.asList(
            MUSIC + "collection2.fragment.AlbumPageFragment",
            MUSIC + "collection.mediaapi.fragment.AlbumFragment",
            MUSIC + "collection.mediaapi.fragment.PlaylistFragment",
            MUSIC + "collection.mediaapi.fragment.PlaylistEditFragment",
            MUSIC + "profiles2.ArtistFragment",
            MUSIC + "profiles2.ArtistInfoFragment",
            MUSIC + "profiles.CuratorLabelFragment",
            MUSIC + "songcredits2.SongCreditsFragment",
            MUSIC + "concerts.ConcertDetailsFragment",
            MUSIC + "social.fragments.SocialProfileFragment",
            MUSIC + "browse.TopChartsFragment",
            MUSIC + "browse.TopChartRoomFragment",
            MUSIC + "groupings.EditorialGroupingViewFragment",
            MUSIC + "room.RoomFragment",
            MUSIC + "room.IdRoomFragment",
            MUSIC + "room.PathRoomFragment",
            MUSIC + "room.PaginatedPathRoomFragment",
            MUSIC + "room.MultiRoomFragment",
            MUSIC + "room2.PathRoomFragment",
            MUSIC + "listennow.ListenNowRoomFragment",
            MUSIC + "social.fragments.SocialProfileRoomFragment",
            MUSIC + "social.fragments.SocialProfileFollowRequestsFragment",
            MUSIC + "replayinapp.ReplayRoomFragment",
            MUSIC + "concerts.ArtistConcertRoomFragment",
            MUSIC + "concerts.ConcertHubFragment",
            MUSIC + "concerts.ConcertHubRoomFragment",
            MUSIC + "concerts.ConcertHubLocationPickerFragment",
            MUSIC + "library.fragments.LibraryDetailsFragment",
            MUSIC + "library.fragments.LibraryRecentlyAddedFragment",
            MUSIC + "library.fragments.LibraryShowsDetailBaseFragment",
            MUSIC + "library.fragments.LibraryShowsDetailFragment",
            MUSIC + "library3.LibraryDownloadsComposeContentFragment",
            MUSIC + "shows.ShowsFragment",
            MUSIC + "radio3.RadioScheduleFragment",
            MUSIC + "video.VideoDetailFragment",
            MUSIC + "lyrics.StaticLyricsFragment",
            MUSIC + "profiles.GenericProfileFragment",
            MUSIC + "collection.mediaapi.fragment.CollaboratorsFragment",
            MUSIC + "collection.mediaapi.fragment.SelectPlaylistFragment",
            MUSIC + "collection.mediaapi.fragment.PlaylistEditCoverFragment",
            MUSIC + "download.fragment.DownloadingFragment",
            MUSIC + "amplify.AmplifyRedeemCodeFragment");
    private static final String SETTINGS = MUSIC + "settings2.fragment.";
    // Trang đã gắn cử chỉ (một trang có thể bị móc từ cả lớp riêng lẫn lớp nền) và ảnh trang trước
    // của từng fragment, vì view bị dựng lại mỗi lần quay về từ back stack.
    private static final WeakHashMap<View, Boolean> seen = new WeakHashMap<>();
    private static final WeakHashMap<Object, Bitmap> previousOf = new WeakHashMap<>();

    private static boolean supported(Object fragment) {
        String name = fragment.getClass().getName();
        return PAGES.contains(name) || name.startsWith(SETTINGS);
    }

    /** Gọi từ onViewCreated của các trang con (album, playlist, nghệ sĩ, cài đặt...). */
    public static void opened(Object fragment, View page) {
        try {
            if (fragment == null || page == null || !supported(fragment) || seen.put(page, true) != null) return;
            Activity activity = current.get();
            if (activity == null && page != null) activity = unwrap(page.getContext());
            if (Build.VERSION.SDK_INT < 34 || activity == null || page == null
                    || !enabled(page.getContext())) {
                Log.i(TAG, "Skipped: sdk=" + Build.VERSION.SDK_INT + " activity=" + (activity != null));
                return;
            }
            Log.i(TAG, "Page opened: " + fragment.getClass().getSimpleName());
            // Trang trước của một fragment không đổi: giữ ảnh chụp lần đầu, để lúc quay về từ trang con
            // không lấy nhầm ảnh trang con đó.
            Bitmap previous = previousOf.get(fragment);
            // Cửa sổ Settings mở từ menu nên ảnh có thể được chụp khá lâu trước đó.
            long window = fragment.getClass().getName().equals(SETTINGS + "SettingsFragment")
                    ? MENU_WINDOW_MS : TAP_WINDOW_MS;
            boolean first = !previousOf.containsKey(fragment);
            // Cửa sổ Settings che cả mini-player và tab bar, nên nền của nó là ảnh cả màn hình.
            boolean settingsRoot = fragment.getClass().getName().equals(SETTINGS + "SettingsFragment");
            if (previous == null && settingsRoot && lastFull != null
                    && SystemClock.uptimeMillis() - lastFullTime <= window) {
                previous = lastFull;
                previousOf.put(fragment, previous);
            }
            if (previous == null && SystemClock.uptimeMillis() - lastScreenTime <= window) {
                previous = lastScreen;
                if (previous != null) previousOf.put(fragment, previous);
            }
            // Chỉ trượt vào khi mở mới; quay về từ back stack thì không.
            new Page(activity, page, previous, first && previous != null);
        } catch (RuntimeException error) {
            PatchLog.w(TAG, "Predictive back unavailable", error);
        }
    }

    private static PathInterpolator motionCurve() {
        return new PathInterpolator(0.25f, 0.1f, 0.2f, 1f);
    }

    /** Vuốt từ cạnh phải thì trang trượt sang trái; còn lại (cạnh trái, nút mũi tên) trượt sang phải. */
    private static int sideOf(BackEvent event) {
        return event != null && event.getSwipeEdge() == BackEvent.EDGE_RIGHT ? -1 : 1;
    }

    /** Ảnh trang trước, tự vẽ độ lệch và lớp tối theo tiến trình vuốt. */
    private static final class Backdrop extends Drawable {
        private final Bitmap bitmap;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private float progress;
        private int side = 1;

        private final int cropLeft, cropTop, width;

        /** Vẽ thẳng từ ảnh chụp, không cắt ra bản sao: sao chép cả màn hình làm khựng khung đầu. */
        Backdrop(Bitmap bitmap, int cropLeft, int cropTop, int width) {
            this.bitmap = bitmap;
            this.cropLeft = cropLeft;
            this.cropTop = cropTop;
            this.width = width;
        }

        void setProgress(float value, int direction) {
            progress = value;
            side = direction;
            invalidateSelf();
        }

        @Override public void draw(Canvas canvas) {
            float left = -side * PARALLAX * width * (1f - progress);
            canvas.save();
            canvas.clipRect(getBounds());
            canvas.drawBitmap(bitmap, left - cropLeft, -cropTop, paint);
            canvas.drawColor(Color.argb((int) (DIM * (1f - progress)), 0, 0, 0));
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter filter) {}
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    /** Màu nền đang thực sự nằm dưới view: nền đặc gần nhất, rồi tới màu nền của app. */
    private static int surfaceColor(Activity activity, View view) {
        for (Object v = view.getParent(); v instanceof View; v = ((View) v).getParent()) {
            Drawable background = ((View) v).getBackground();
            if (background instanceof ColorDrawable
                    && Color.alpha(((ColorDrawable) background).getColor()) == 255) {
                return ((ColorDrawable) background).getColor();
            }
        }
        TypedValue value = new TypedValue();
        boolean night = (activity.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        int fallback = night ? Color.BLACK : Color.WHITE;
        if (activity.getTheme().resolveAttribute(android.R.attr.colorBackground, value, true)
                && value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            fallback = value.data;
        }
        return SettingsPage.resolveColor(activity, "background_color", fallback) | 0xFF000000;
    }

    /**
     * Gọi TRƯỚC dialog.show(): bộ vẽ phần cứng chốt cửa sổ đục hay trong suốt ngay lúc cửa sổ được
     * thêm vào. Đổi sau đó thì khung cũ không được xoá, trang thu nhỏ để lại vệt chồng và nháy.
     */
    public static void prepare(Dialog dialog) {
        Window window = dialog.getWindow();
        if (Build.VERSION.SDK_INT < 34 || window == null || !enabled(dialog.getContext())) return;
        window.setFormat(PixelFormat.TRANSLUCENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }

    /**
     * Predictive back cho trang dạng Dialog (Patches settings và các trang con). Màn hình phía sau là
     * màn hình thật nên không cần ảnh chụp. Gọi sau dialog.show(); content phải tự vẽ nền đặc.
     */
    public static void attach(Dialog dialog, View content) {
        attach(dialog, content, () -> true);
    }

    /** canClose trả false khi trang đang bận (đang quét, đang sửa) và không được đóng. */
    public static void attach(Dialog dialog, View content, BooleanSupplier canClose) {
        if (Build.VERSION.SDK_INT < 34 || !enabled(content.getContext()) || dialog.getWindow() == null) return;
        try {
            DialogPage page = new DialogPage(dialog, content, canClose);
            page.register();
            dialogs.put(dialog, new WeakReference<>(page));
        } catch (RuntimeException error) {
            PatchLog.w(TAG, "Predictive back unavailable for dialog", error);
        }
    }

    /**
     * Bảng trượt từ đáy: bảng hạ dần theo ngón tay, thả ra thì gọi close. Luôn đăng ký (kể cả khi tắt
     * hiệu ứng) vì activity đã bật enableOnBackInvokedCallback nên OnKeyListener không còn nhận nút back.
     */
    public static void attachSheet(Dialog dialog, View sheet, Runnable close) {
        if (Build.VERSION.SDK_INT < 34) {
            // Android 13: không có tiến trình vuốt, nhưng nút back vẫn phải chạy đúng hàm đóng của bảng.
            onBack(dialog, close);
            return;
        }
        boolean follow = sheet != null && enabled(dialog.getContext());
        dialog.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, new OnBackAnimationCallback() {
                    @Override public void onBackProgressed(BackEvent event) {
                        if (follow) sheet.setTranslationY(sheet.getHeight() * 0.2f * event.getProgress());
                    }

                    @Override public void onBackCancelled() {
                        if (follow) sheet.animate().translationY(0f).setDuration(CANCEL_MS).start();
                    }

                    @Override public void onBackInvoked() {
                        close.run();
                    }
                });
    }

    /** Trang tự hỏi trước khi đóng (còn thay đổi chưa lưu): chỉ chuyển nút back về đúng hàm đóng. */
    public static void onBack(Dialog dialog, Runnable action) {
        if (Build.VERSION.SDK_INT < 33) return;
        OnBackInvokedCallback callback = action::run;
        dialog.getOnBackInvokedDispatcher()
                .registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
    }

    /** Cho nút mũi tên của trang Patches: trượt ra như khi vuốt rồi mới chạy action. */
    public static void close(Dialog dialog, Runnable action) {
        WeakReference<DialogPage> reference = dialogs.get(dialog);
        DialogPage page = reference == null ? null : reference.get();
        if (page == null || !page.canClose.getAsBoolean()) {
            action.run();
            return;
        }
        if (page.closing) return;
        page.closing = true;
        page.action = action;
        page.onBackStarted(null);
        page.animateTo(1f, CLOSE_MS, true);
    }

    private static final class DialogPage implements OnBackAnimationCallback {
        private final Dialog dialog;
        private final View view;
        private final BooleanSupplier canClose;
        private final ColorDrawable scrim = new ColorDrawable(Color.TRANSPARENT);
        private ValueAnimator animator;
        private float shown;
        private int side = 1;
        private int navigationColor;
        private boolean closing;
        private Runnable action;

        DialogPage(Dialog dialog, View view, BooleanSupplier canClose) {
            this.dialog = dialog;
            this.view = view;
            this.canClose = canClose;
        }

        void register() {
            Window window = dialog.getWindow();
            // Cửa sổ phải trong suốt thì mới thấy trang phía sau; nền do chính content vẽ.
            window.setBackgroundDrawable(scrim);
            navigationColor = window.getNavigationBarColor();
            dialog.getOnBackInvokedDispatcher()
                    .registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, this);
            // Thay hiệu ứng mở mặc định của Dialog bằng trượt vào từ bên phải.
            window.setWindowAnimations(0);
            view.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override public boolean onPreDraw() {
                    if (view.getWidth() == 0) return true;
                    view.getViewTreeObserver().removeOnPreDrawListener(this);
                    window.setNavigationBarColor(Color.TRANSPARENT);
                    side = openSide;
                    apply(1f);
                    animateTo(0f, OPEN_MS, false);
                    return true;
                }
            });
        }

        @Override public void onBackStarted(BackEvent event) {
            if (animator != null) animator.cancel();
            reset();
            if (!canClose.getAsBoolean()) return;
            side = sideOf(event);
            // Content đã trải xuống dưới thanh điều hướng, nên để thanh này trong suốt khi đang thu nhỏ.
            dialog.getWindow().setNavigationBarColor(Color.TRANSPARENT);
        }

        @Override public void onBackProgressed(BackEvent event) {
            if (canClose.getAsBoolean()) apply(event.getProgress());
        }

        @Override public void onBackCancelled() {
            animateTo(0f, CANCEL_MS, false);
        }

        @Override public void onBackInvoked() {
            if (canClose.getAsBoolean()) animateTo(1f, CLOSE_MS, true);
        }

        private void apply(float progress) {
            shown = progress;
            view.setTranslationX(side * view.getWidth() * progress);
            scrim.setColor(Color.argb(progress <= 0f ? 0 : (int) (DIM * (1f - progress)), 0, 0, 0));
        }

        private void animateTo(float target, long duration, boolean close) {
            if (animator != null) animator.cancel();
            float from = shown;
            animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(duration);
            animator.setInterpolator(motionCurve());
            animator.addUpdateListener(a -> {
                float f = (Float) a.getAnimatedValue();
                apply(from + (target - from) * f);
            });
            animator.addListener(new AnimatorListenerAdapter() {
                private boolean cancelled;
                @Override public void onAnimationCancel(Animator a) { cancelled = true; }
                @Override public void onAnimationEnd(Animator a) {
                    if (cancelled) return;
                    closing = false;
                    Runnable then = action;
                    action = null;
                    if (!close) {
                        reset();
                    } else if (then != null) {
                        then.run();
                        if (dialog.isShowing()) reset();
                    } else if (dialog.isShowing()) {
                        // Giống nút back mặc định của Dialog, để các OnCancelListener vẫn chạy.
                        dialog.cancel();
                    }
                }
            });
            animator.start();
        }

        private void reset() {
            side = 1;
            view.setTranslationX(0f);
            scrim.setColor(Color.TRANSPARENT);
            if (dialog.getWindow() != null) dialog.getWindow().setNavigationBarColor(navigationColor);
            shown = 0f;
        }
    }

    private static Activity unwrap(Context context) {
        while (context instanceof android.content.ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((android.content.ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static void bounds(View view, RectF out) {
        int[] at = new int[2];
        view.getLocationInWindow(at);
        out.set(at[0], at[1], at[0] + view.getWidth(), at[1] + view.getHeight());
    }

    /** View đang vẽ trên cùng tại một điểm của cửa sổ. */
    private static View topAt(View view, float x, float y) {
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() == 0f) return null;
        RectF area = new RectF();
        bounds(view, area);
        if (!area.contains(x, y) || !view.getLocalVisibleRect(new Rect())) return null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View found = topAt(group.getChildAt(i), x, y);
                if (found != null) return found;
            }
            return group.getBackground() != null || group.isClickable() ? group : null;
        }
        return view.willNotDraw() ? null : view;
    }

    /** Đã có nội dung: không còn vòng tải và danh sách có mục (hoặc trang Compose đã dựng). */
    private static boolean loaded(View page) {
        return !has(page, false) && has(page, true);
    }

    private static boolean has(View view, boolean content) {
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() == 0f) return false;
        String name = view.getClass().getName();
        // DancingProgressBar là sóng nhạc ở bài đang phát, thanh có tiến độ là tiến độ tải: đều không phải đang tải trang.
        if (!content && (name.endsWith(".Loader") || view instanceof android.widget.ProgressBar
                && ((android.widget.ProgressBar) view).isIndeterminate()
                && !name.endsWith("DancingProgressBar"))) return true;
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        if (content && (name.endsWith("ComposeView") || name.endsWith("RecyclerView")
                || name.endsWith("ScrollView")) && group.getChildCount() > 0) return true;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (has(group.getChildAt(i), content)) return true;
        }
        return false;
    }

    private static final class Page implements ViewTreeObserver.OnPreDrawListener,
            View.OnAttachStateChangeListener {
        private final Activity activity;
        private final View view;
        private OnBackAnimationCallback callback;
        private ViewGroup container;
        private Drawable oldBackground;
        private Backdrop backdrop;
        private ValueAnimator animator;
        private boolean gesture, leaving, dimmed;

        private final Bitmap previous;

        private boolean enterPending;
        private ColorDrawable loadingCover;
        private Runnable loadingPoll;

        Page(Activity activity, View view, Bitmap previous, boolean enter) {
            this.enterPending = enter;
            this.activity = activity;
            this.view = view;
            this.previous = previous;
            view.addOnAttachStateChangeListener(this);
            if (view.isAttachedToWindow()) onViewAttachedToWindow(view);
        }

        @Override public void onViewAttachedToWindow(View v) {
            view.getViewTreeObserver().addOnPreDrawListener(this);
            view.getViewTreeObserver().addOnWindowFocusChangeListener(focusChanged);
            recheckSoon();
        }

        @Override public void onViewDetachedFromWindow(View v) {
            view.getViewTreeObserver().removeOnPreDrawListener(this);
            view.getViewTreeObserver().removeOnWindowFocusChangeListener(focusChanged);
            for (Runnable recheck : rechecks) if (recheck != null) view.removeCallbacks(recheck);
            unregister();
            stopOpening();
            if (animator != null) animator.cancel();
            removeLoadingCover();
            reset();
        }

        @Override public boolean onPreDraw() {
            if (enterPending && view.getWidth() > 0) {
                if (nested()) enterPending = false;
                else enter();
            }
            update();
            return true;
        }

        // Đặt vị trí ngay trước khung hình đầu tiên, nên trang không loé lên ở giữa màn hình.
        private void enter() {
            enterPending = false;
            solidify();
            showPrevious();
            side = openSide;
            apply(1f);
            if (!loaded(view)) coverWhileLoading();
            slideInWhenSettled();
        }

        private Runnable opening;

        // Trang mới dựng header và danh sách ngay trên luồng vẽ. Trượt cùng lúc thì đứng hình giữa chừng,
        // nên giữ trang ở ngoài màn hình tới khi có hai khung liền nhau chạy mượt.
        private void slideInWhenSettled() {
            long started = SystemClock.uptimeMillis();
            long[] last = {started};
            int[] smooth = {0};
            opening = () -> {
                long now = SystemClock.uptimeMillis();
                smooth[0] = now - last[0] <= SMOOTH_FRAME_MS ? smooth[0] + 1 : 0;
                last[0] = now;
                long waited = now - started;
                if (waited < SETTLE_HARD_MS && (smooth[0] < 2 || waited < SETTLE_SOFT_MS && !loaded(view))) {
                    view.postOnAnimation(opening);
                    return;
                }
                slideIn(now);
            };
            view.postOnAnimation(opening);
        }

        // Mỗi khung chỉ tiến tối đa MAX_STEP_MS: nếu app còn bận một nhịp thì trang chậm lại chứ không nhảy cóc.
        private void slideIn(long start) {
            PathInterpolator curve = motionCurve();
            hold();
            long[] last = {start};
            long[] elapsed = {0};
            opening = () -> {
                long now = SystemClock.uptimeMillis();
                elapsed[0] += Math.min(now - last[0], MAX_STEP_MS);
                last[0] = now;
                float t = Math.min(1f, elapsed[0] / (float) OPEN_MS);
                apply(1f - curve.getInterpolation(t));
                if (t < 1f) {
                    view.postOnAnimation(opening);
                } else {
                    opening = null;
                    release();
                    reset();
                }
            };
            view.postOnAnimation(opening);
        }

        private void stopOpening() {
            if (opening != null) view.removeCallbacks(opening);
            opening = null;
            release();
        }

        private boolean held;

        // Trong lúc trượt: hoãn layout (dữ liệu playlist về giữa chừng không dựng lại danh sách ngay)
        // và giữ trang trên một lớp GPU để mỗi khung chỉ việc dịch ảnh.
        private void hold() {
            if (held) return;
            held = true;
            if (view instanceof ViewGroup) ((ViewGroup) view).suppressLayout(true);
            view.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        }

        private void release() {
            if (!held) return;
            held = false;
            view.setLayerType(View.LAYER_TYPE_NONE, null);
            if (view instanceof ViewGroup) ((ViewGroup) view).suppressLayout(false);
        }

        /** Trang con nằm trong một trang đã gắn cử chỉ (pager) thì để trang ngoài xử lý. */
        private boolean nested() {
            for (Object p = view.getParent(); p instanceof View; p = ((View) p).getParent()) {
                if (seen.containsKey(p)) return true;
            }
            return false;
        }

        /** Phủ màu theo giao diện sáng/tối của hệ thống tới khi nội dung trang hiện ra. */
        private void coverWhileLoading() {
            boolean night = (android.content.res.Resources.getSystem().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                    == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            ColorDrawable cover = new ColorDrawable(night ? Color.BLACK : Color.WHITE);
            cover.setBounds(0, 0, view.getWidth(), view.getHeight());
            view.getOverlay().add(cover);
            loadingCover = cover;
            long started = SystemClock.uptimeMillis();
            loadingPoll = () -> {
                if (opening != null || !loaded(view) && SystemClock.uptimeMillis() - started < LOADING_LIMIT_MS) {
                    cover.setBounds(0, 0, view.getWidth(), view.getHeight());
                    view.postDelayed(loadingPoll, LOADING_POLL_MS);
                    return;
                }
                ValueAnimator reveal = ValueAnimator.ofInt(255, 0);
                reveal.setDuration(REVEAL_MS);
                reveal.addUpdateListener(a -> cover.setAlpha((Integer) a.getAnimatedValue()));
                reveal.addListener(new AnimatorListenerAdapter() {
                    @Override public void onAnimationEnd(Animator a) { removeLoadingCover(); }
                });
                reveal.start();
            };
            view.postDelayed(loadingPoll, LOADING_POLL_MS);
        }

        private void removeLoadingCover() {
            if (loadingPoll != null) view.removeCallbacks(loadingPoll);
            if (loadingCover != null) view.getOverlay().remove(loadingCover);
            loadingPoll = null;
            loadingCover = null;
        }

        private void update() {
            if (gesture || leaving || !view.isAttachedToWindow()) return;
            // Đang trượt thì khỏi dò lại cả cây view ở mỗi khung hình.
            if (opening != null && callback != null) return;
            if (shouldHandle()) register(); else unregister();
        }

        // Trang Compose đứng yên không vẽ lại khi cửa sổ lấy lại focus (menu vừa đóng) hay khi lớp
        // phủ chuyển cảnh mờ đi, nên chỉ dựa vào onPreDraw thì có lúc không bao giờ gắn được cử chỉ.
        private final ViewTreeObserver.OnWindowFocusChangeListener focusChanged = focused -> {
            if (focused) recheckSoon();
        };
        private final Runnable[] rechecks = new Runnable[RECHECK_MS.length];

        private void recheckSoon() {
            for (int i = 0; i < RECHECK_MS.length; i++) {
                if (rechecks[i] == null) {
                    boolean last = i == RECHECK_MS.length - 1;
                    rechecks[i] = () -> {
                        update();
                        if (last && callback == null && view.isAttachedToWindow() && !gesture && !leaving) {
                            Log.i(TAG, "Not registered: shown=" + view.isShown() + " width=" + view.getWidth()
                                    + " focus=" + activity.hasWindowFocus() + " covered=" + covered());
                        }
                    };
                }
                view.removeCallbacks(rechecks[i]);
                view.postDelayed(rechecks[i], RECHECK_MS[i]);
            }
        }

        /** Trang đang nằm trên cùng và nhận được cử chỉ. Trình phát hay bảng khác che lên thì bỏ qua. */
        private boolean shouldHandle() {
            return view.isShown() && view.getWidth() > 0 && activity.hasWindowFocus()
                    && enabled(activity) && !nested() && !covered();
        }

        /**
         * Trang bị che khi có view nằm trên nó (cùng cấp hoặc ở các cấp cha), đủ lớn và thực sự nhận
         * chạm hoặc vẽ nền. Lớp phủ trong suốt (kính mờ, khung chứa rỗng) không được tính.
         */
        private boolean covered() {
            Rect page = new Rect();
            if (!view.getGlobalVisibleRect(page)) return true;
            for (View child = view; child.getParent() instanceof ViewGroup; child = (View) child.getParent()) {
                ViewGroup parent = (ViewGroup) child.getParent();
                for (int i = parent.indexOfChild(child) + 1; i < parent.getChildCount(); i++) {
                    if (blocks(parent.getChildAt(i), page)) return true;
                }
                if (!(parent.getParent() instanceof View)) break;
            }
            return false;
        }

        private boolean blocks(View over, Rect page) {
            if (over.getVisibility() != View.VISIBLE || over.getAlpha() < 0.5f) return false;
            Rect area = new Rect();
            if (!over.getGlobalVisibleRect(area) || !area.intersect(page)) return false;
            // Con không lớn hơn phần nhìn thấy của cha, nên nhánh nhỏ được bỏ qua luôn.
            if ((long) area.width() * area.height() < 0.7f * page.width() * page.height()) return false;
            Drawable background = over.getBackground();
            if (over.isClickable() || (background != null && background.getAlpha() > 127
                    && background.getOpacity() != android.graphics.PixelFormat.TRANSPARENT)) return true;
            if (over instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) over;
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (blocks(group.getChildAt(i), page)) return true;
                }
            }
            return false;
        }

        /**
         * Nút mũi tên được vẽ bằng Compose nên không có view riêng để gắn: nhận theo vị trí ở góc trên,
         * phía đầu dòng, của thanh nổi (album, playlist) hoặc của trang Compose (cài đặt, nghệ sĩ).
         */
        private boolean isArrow(Window window, float x, float y) {
            if (callback == null || gesture || leaving || activity.getWindow() != window
                    || !view.isShown() || !activity.hasWindowFocus()) return false;
            View decor = window.getDecorView();
            float size = 68f * view.getResources().getDisplayMetrics().density;
            float fromStart = view.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? decor.getWidth() - x : x;
            if (fromStart > size) return false;
            android.view.WindowInsets insets = decor.getRootWindowInsets();
            float top = insets == null ? 0
                    : insets.getInsets(android.view.WindowInsets.Type.statusBars()).top;
            Context context = view.getContext();
            int id = context.getResources().getIdentifier("floating_app_bar_container", "id",
                    context.getPackageName());
            View bar = id == 0 ? null : view.findViewById(id);
            if (bar != null && bar.isShown()) {
                int[] at = new int[2];
                bar.getLocationInWindow(at);
                top = Math.max(top, at[1]);
            } else if (!view.getClass().getName().endsWith("ComposeView")
                    && !(topAt(decor, x, y) instanceof android.widget.ImageButton)) {
                return false;
            }
            return y >= top && y <= top + size;
        }

        private void close() {
            stopOpening();
            if (animator != null) animator.cancel();
            reset();
            solidify();
            showPrevious();
            leaving = true;
            animateTo(1f, CLOSE_MS, true);
        }

        private void register() {
            if (callback != null) return;
            Log.i(TAG, "Registering predictive back for " + view.getClass().getSimpleName());
            callback = new OnBackAnimationCallback() {
                @Override public void onBackStarted(BackEvent event) {
                    stopOpening();
                    if (animator != null) animator.cancel();
                    reset();
                    side = sideOf(event);
                    gesture = true;
                    solidify();
                    showPrevious();
                }

                @Override public void onBackProgressed(BackEvent event) {
                    if (gesture) apply(event.getProgress());
                }

                @Override public void onBackCancelled() {
                    gesture = false;
                    animateTo(0f, CANCEL_MS, false);
                }

                @Override public void onBackInvoked() {
                    leaving = true;
                    gesture = false;
                    animateTo(1f, CLOSE_MS, true);
                }
            };
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_OVERLAY, callback);
            active = new WeakReference<>(this);
        }

        private void unregister() {
            if (callback == null) return;
            activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(callback);
            callback = null;
            if (active.get() == this) active.clear();
        }

        private float shown;
        private int side = 1;

        /** Tiến trình 0..1: trang trượt khỏi cạnh đang vuốt, trang trước dịch vào từ phía đó và sáng dần. */
        private void apply(float progress) {
            shown = progress;
            view.setTranslationX(side * view.getWidth() * progress);
            if (backdrop != null) backdrop.setProgress(progress, side);
        }

        private void animateTo(float target, long duration, boolean close) {
            stopOpening();
            if (animator != null) animator.cancel();
            float from = shown;
            animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(duration);
            animator.setInterpolator(motionCurve());
            animator.addUpdateListener(a -> {
                float f = (Float) a.getAnimatedValue();
                apply(from + (target - from) * f);
            });
            animator.addListener(new AnimatorListenerAdapter() {
                private boolean cancelled;
                @Override public void onAnimationCancel(Animator a) { cancelled = true; }
                @Override public void onAnimationEnd(Animator a) {
                    if (cancelled) return;
                    if (close) finish(); else reset();
                }
            });
            animator.start();
        }

        @SuppressWarnings("deprecation")
        private void finish() {
            unregister();
            view.getViewTreeObserver().removeOnPreDrawListener(this);
            coverPreviousPage();
            hidePrevious();
            activity.onBackPressed();
            // App không đóng trang (ví dụ còn bảng khác chặn) thì hiện lại, tránh màn hình trống.
            view.postDelayed(() -> {
                if (!view.isAttachedToWindow()) return;
                leaving = false;
                reset();
                view.getViewTreeObserver().addOnPreDrawListener(this);
            }, 600);
        }

        /** Giữ ảnh trang trước trên màn hình tới khi app dựng lại xong, rồi mờ dần: hết nháy. */
        private void coverPreviousPage() {
            if (previous == null || !(view.getParent() instanceof ViewGroup)) return;
            ViewGroup host = (ViewGroup) view.getParent();
            RectF area = new RectF();
            bounds(host, area);
            BitmapDrawable cover = new BitmapDrawable(view.getResources(), previous);
            cover.setBounds((int) -area.left, (int) -area.top,
                    (int) (previous.getWidth() - area.left), (int) (previous.getHeight() - area.top));
            host.getOverlay().add(cover);
            android.animation.ValueAnimator fade = android.animation.ValueAnimator.ofInt(255, 0);
            fade.setStartDelay(COVER_HOLD_MS);
            fade.setDuration(COVER_FADE_MS);
            fade.addUpdateListener(a -> cover.setAlpha((Integer) a.getAnimatedValue()));
            fade.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator a) {
                    host.getOverlay().remove(cover);
                    dismissCover = null;
                }
            });
            dismissCover = fade::end;
            fade.start();
        }

        private Drawable ownBackground;
        private boolean solid;

        /**
         * Nhiều trang (cài đặt, trang biên tập...) không tự vẽ nền mà dựa vào nền cửa sổ. Khi trang
         * thu nhỏ trên ảnh trang trước, hai trang sẽ chồng chữ lên nhau, nên lót tạm một nền đặc.
         */
        private void solidify() {
            if (solid) return;
            Drawable background = view.getBackground();
            if (background instanceof ColorDrawable
                    && Color.alpha(((ColorDrawable) background).getColor()) == 255) return;
            if (background != null && background.getOpacity() == PixelFormat.OPAQUE) return;
            int left = view.getPaddingLeft(), top = view.getPaddingTop();
            int right = view.getPaddingRight(), bottom = view.getPaddingBottom();
            Drawable fill = new ColorDrawable(surfaceColor(activity, view));
            ownBackground = background;
            solid = true;
            view.setBackground(background == null ? fill : new LayerDrawable(new Drawable[] {fill, background}));
            view.setPadding(left, top, right, bottom);
        }

        private void unsolidify() {
            if (!solid) return;
            int left = view.getPaddingLeft(), top = view.getPaddingTop();
            int right = view.getPaddingRight(), bottom = view.getPaddingBottom();
            view.setBackground(ownBackground);
            view.setPadding(left, top, right, bottom);
            ownBackground = null;
            solid = false;
        }

        /** Đặt ảnh trang trước làm nền khung chứa: vuốt tới đâu thấy trang trước tới đó. */
        private void showPrevious() {
            if (backdrop != null || dimmed || !(view.getParent() instanceof ViewGroup)) return;
            View decor = activity.getWindow().getDecorView();
            if (previous == null || previous.getWidth() != decor.getWidth()
                    || previous.getHeight() != decor.getHeight()) {
                // Không có ảnh trang trước: lót nền sẫm hơn để chuyển động vẫn nhìn thấy được.
                container = (ViewGroup) view.getParent();
                oldBackground = container.getBackground();
                int color = surfaceColor(activity, view);
                container.setBackgroundColor(Color.rgb(Color.red(color) * 3 / 4,
                        Color.green(color) * 3 / 4, Color.blue(color) * 3 / 4));
                dimmed = true;
                return;
            }
            container = (ViewGroup) view.getParent();
            RectF area = new RectF();
            bounds(container, area);
            int left = Math.max(0, (int) area.left), top = Math.max(0, (int) area.top);
            int width = Math.min(container.getWidth(), previous.getWidth() - left);
            int height = Math.min(container.getHeight(), previous.getHeight() - top);
            if (width <= 0 || height <= 0) return;
            oldBackground = container.getBackground();
            backdrop = new Backdrop(previous, left, top, width);
            container.setBackground(backdrop);
        }

        private void hidePrevious() {
            if (backdrop == null && !dimmed) return;
            container.setBackground(oldBackground);
            dimmed = false;
            backdrop = null;
            oldBackground = null;
        }

        private void reset() {
            hidePrevious();
            unsolidify();
            side = 1;
            view.setTranslationX(0f);
            shown = 0f;
        }
    }

    @Override public void onActivityResumed(Activity activity) {
        current = new WeakReference<>(activity);
        watchTouches(activity);
        watchPlayer(activity);
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
    @Override public void onActivityDestroyed(Activity activity) {}
}
