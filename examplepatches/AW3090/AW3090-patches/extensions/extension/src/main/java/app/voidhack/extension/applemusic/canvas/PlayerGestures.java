package app.voidhack.extension.applemusic.canvas;

import app.voidhack.extension.applemusic.effects.FxSpeed;
import app.voidhack.extension.applemusic.effects.ReverbUi;
import app.voidhack.extension.applemusic.library.PatchSettings;
import android.app.Activity;
import android.view.ViewOutlineProvider;
import android.view.PixelCopy;
import android.os.Looper;
import android.os.Handler;
import android.os.Build;
import android.graphics.Rect;
import android.graphics.Outline;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.MediaMetadata;
import android.media.session.PlaybackState;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import android.content.res.Configuration;
import android.os.SystemClock;
import android.view.ViewGroup;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.WeakHashMap;
import java.util.Objects;

/** Vuốt ngang để chuyển bài, và làm mờ trình phát khi kéo xuống. */
final class PlayerGestures implements ViewTreeObserver.OnPreDrawListener {
    static WeakReference<MediaSession> session = new WeakReference<>(null);
    static CanvasStage stage;
    private static final WeakHashMap<Activity, PlayerGestures> INSTALLED = new WeakHashMap<>();

    private final WeakReference<Activity> activity;
    private float startX, startY, lastAlpha = 1f;
    /** Quãng ngón tay đã đi lúc nhận ra cú vuốt, để chữ không nhảy một đoạn. */
    private float grab;
    private VelocityTracker speed;
    private Runnable pendingSkip;
    private OnBackInvokedCallback plainBack;
    private boolean candidate, swiping;
    private View moving, sheet;
    private final List<View> handles = new ArrayList<>();
    private static final long HOLD_MS = 350, TICK_MS = 350;
    private Window.Callback app;
    private boolean holding;
    private int side, ticks;
    private long target, seekFrom;
    private boolean lyricTap, lyricsButtonTap;
    /** Vuốt lên ở Now Playing: nửa trái mở lời bài hát, nửa phải mở hàng chờ. */
    private boolean upCandidate, openingSheet;
    private static final float OPEN_SHEET_DP = 56f;
    private SeekBadge badge;
    private final Runnable hold = this::startSeek;
    private final Runnable tick = this::seek;
    private final TitleBlock titles = new TitleBlock();
    private final SwipeText words = new SwipeText();
    /** Đang vuốt trên mini player; khác null thì cú vuốt không đụng tới ảnh bìa và Canvas. */
    private View mini;
    private boolean miniCandidate;
    private long nextSearch;
    /** Đang chờ bài mới phát: CanvasController không được thay hay gỡ Canvas cũ. */
    static boolean holdCanvas;
    /** Tên bài còn đang chạy về chỗ: player chờ xong mới hiện lại. */
    static boolean textMoving;
    private static final long ART_TIMEOUT_MS = 8000;
    /** Ảnh bìa cũ đứng yên che ảnh mới cho tới khi bài mới phát. */
    private ImageView frozen;
    private int frozenRequest, frozenCardX, frozenCardY;
    /** Đã nhả tay chuyển bài: bản chụp được phép hiện. */
    private boolean coverWanted;
    static int enterFrom;
    static long enterAt;
    private boolean nextAllowed = true, prevAllowed = true;
    private final Runnable buttonHold = this::fireButtonHold;
    private int heldSide;
    private long nextButtonSearch, downAt;
    /** Dừng việc chờ màn hình đổi sang bài mới. */
    private Runnable pendingEnter;
    private static final long ENTER_TIMEOUT_MS = 1500, ART_GRACE_MS = 80, PREVIOUS_GAP_MS = 40;
    private static final long OUT_MS = 100, IN_MS = 160;
    private static final long RESTART_LIMIT_MS = 2500;

    static void install(Activity a) {
        if (INSTALLED.containsKey(a)) return;
        PlayerGestures g = new PlayerGestures(a);
        INSTALLED.put(a, g);
        a.getWindow().getDecorView().getViewTreeObserver().addOnPreDrawListener(g);
        Window window = a.getWindow();
        Window.Callback original = window.getCallback();
        g.app = original;
        window.setCallback((Window.Callback) Proxy.newProxyInstance(Window.Callback.class.getClassLoader(),
            new Class<?>[] {Window.Callback.class}, (self, method, args) -> {
                if (method.getName().equals("dispatchTouchEvent")) {
                    MotionEvent event = (MotionEvent) args[0];
                    boolean started = !g.swiping && !g.holding && !g.openingSheet;
                    if (g.swipe(event)) {
                        // Báo cho app huỷ thao tác đang dở khi đã nhận ra cú vuốt ngang.
                        if (started) {
                            MotionEvent cancel = MotionEvent.obtain(event);
                            cancel.setAction(MotionEvent.ACTION_CANCEL);
                            original.dispatchTouchEvent(cancel);
                            if (stage != null) stage.touched(cancel);
                            cancel.recycle();
                        }
                        return true;
                    }
                    if (stage != null && stage.touched(event)) return true;
                    // Canvas vừa nhận ra cú kéo xuống: trả lại cú chạm đầu để app kéo được trình phát.
                    MotionEvent held = stage == null ? null : stage.takeHeld();
                    if (held != null) {
                        original.dispatchTouchEvent(held);
                        held.recycle();
                    }
                }
                try {
                    return method.invoke(original, args);
                } catch (InvocationTargetException e) {
                    throw e.getCause();
                }
            }));
    }

    private PlayerGestures(Activity a) {
        activity = new WeakReference<>(a);
    }

    private static View find(Activity a, String name) {
        int id = Ids.of(a, name);
        return id == 0 ? null : a.findViewById(id);
    }

    // 0 là trình phát mở hết, càng lớn là càng kéo xuống sâu.
    private static float pulled(View root) {
        int[] at = new int[2];
        root.getLocationOnScreen(at);
        return at[1] / (float) Math.max(root.getHeight(), 1);
    }

    private static boolean isPhone(Activity a) {
        return a.getResources().getConfiguration().smallestScreenWidthDp < 600;
    }

    private static boolean isPhoneLandscape(Activity a) {
        View decor = a.getWindow().getDecorView();
        return isPhone(a) && decor.getWidth() > decor.getHeight();
    }


    private boolean inArtworkArea(Activity a, MotionEvent e) {
        if (session.get() == null) return false;
        // Canvas đang tràn màn hình và trình phát đã ẩn: cho vuốt ở bất kỳ đâu trên màn hình.
        if (stage != null && stage.isHiddenPlaying()) return true;
        View root = find(a, "player_root"), artwork = find(a, "artwork_container");
        if (root == null || artwork == null || !artwork.isShown() || pulled(root) > 0.02f) return false;
        // id "title" có ở rất nhiều màn hình (playlist, thư viện phía sau trình phát),
        // nên chỉ tìm trong trình phát và chỉ tin khi nó nằm dưới giữa ảnh bìa.
        int[] art = new int[2];
        artwork.getLocationOnScreen(art);
        // Xoay ngang: ảnh bìa chỉ chiếm nửa trái, phần điều khiển bên phải không được chuyển bài.
        if (isPhoneLandscape(a)) {
            return e.getRawX() >= art[0] && e.getRawX() < art[0] + artwork.getWidth()
                    && e.getRawY() >= art[1] && e.getRawY() < art[1] + artwork.getHeight();
        }
        float bottom = art[1] + artwork.getHeight();
        View title = playerView(a, "title");
        if (title != null) {
            int[] at = new int[2];
            title.getLocationOnScreen(at);
            if (at[1] > art[1] + artwork.getHeight() / 2f) bottom = at[1];
        }
        return e.getRawY() > 90 * a.getResources().getDisplayMetrics().density && e.getRawY() < bottom;
    }

    private static View playerView(Activity a, String name) {
        View container = find(a, "player_container");
        return container == null ? null : onScreen(container, id(a, name));
    }

    // Mini player đang hiện (trình phát đã thu nhỏ) và ngón tay đặt trên nó.
    private View miniPlayerAt(Activity a, float x, float y) {
        if (session.get() == null) return null;
        View root = find(a, "player_root");
        if (root == null || pulled(root) < 0.02f) return null;
        View content = onScreen(a.getWindow().getDecorView(), id(a, "mini_player_content"));
        if (content == null) return null;
        float alpha = 1f;
        for (Object v = content; v instanceof View; v = ((View) v).getParent()) alpha *= ((View) v).getAlpha();
        if (alpha < 0.5f) return null;
        int[] at = new int[2];
        content.getLocationOnScreen(at);
        return x >= at[0] && x < at[0] + content.getWidth() && y >= at[1] && y < at[1] + content.getHeight()
                ? content : null;
    }

    private boolean onTitle(Activity a, float x, float y) {
        View root = find(a, "player_root");
        View title = playerView(a, "title"), subtitle = playerView(a, "subtitle");
        if (session.get() == null || root == null || title == null || subtitle == null || pulled(root) > 0.02f)
            return false;
        int[] top = new int[2], bottom = new int[2], buttons = new int[2];
        title.getLocationOnScreen(top);
        subtitle.getLocationOnScreen(bottom);
        float pad = 8 * a.getResources().getDisplayMetrics().density;
        float right = top[0] + title.getWidth();
        View bar = find(a, "player_action_buttons");
        if (bar != null && bar.isShown() && bar.getAlpha() > 0.1f) {
            bar.getLocationOnScreen(buttons);
            if (buttons[0] > top[0]) right = buttons[0];
        }
        return x >= top[0] - pad && x < right && y >= top[1] - pad && y < bottom[1] + subtitle.getHeight() + pad;
    }

    // Tên bài trước/sau lấy từ hàng đợi của phiên phát; không chắc đúng chỗ thì không đoán.
    private void previewNeighbours() {
        MediaSession current = session.get();
        if (current == null) return;
        java.util.List<MediaSession.QueueItem> queue = current.getController().getQueue();
        PlaybackState state = current.getController().getPlaybackState();
        MediaMetadata song = current.getController().getMetadata();
        if (queue == null || state == null || song == null) return;
        for (int i = 0; i < queue.size(); i++) {
            if (queue.get(i).getQueueId() != state.getActiveQueueItemId()) continue;
            String[] here = describe(queue.get(i));
            if (!here[0].equals(song.getString(MediaMetadata.METADATA_KEY_TITLE))) return;
            words.preview(i > 0 ? describe(queue.get(i - 1)) : null,
                    i + 1 < queue.size() ? describe(queue.get(i + 1)) : null);
            return;
        }
    }

    private static String[] describe(MediaSession.QueueItem item) {
        CharSequence title = item.getDescription().getTitle(), artist = item.getDescription().getSubtitle();
        return new String[] {title == null ? "" : title.toString(), artist == null ? "" : artist.toString()};
    }

    // Nền "selector" của app tạo khung trắng quanh tên bài và nghệ sĩ khi nhấn hoặc nhấn giữ.
    private void clearPressHighlight(Activity a) {
        View container = find(a, "player_container");
        if (container == null) return;
        for (String name : new String[] {"title", "subtitle"}) {
            View view = container.findViewById(id(a, name));
            if (view == null) continue;
            if (view.getBackground() != null) view.setBackground(null);
            if (view.getForeground() != null) view.setForeground(null);
            view.setDefaultFocusHighlightEnabled(false);
        }
    }

    private void captureMiniText(Activity a, View content) {
        View limit = content.findViewById(id(a, "mini_player_back_btn"));
        if (limit == null || !limit.isShown()) limit = content.findViewById(id(a, "mini_player_play_btn"));
        words.capture(limit, content.findViewById(id(a, "mini_player_title")),
                content.findViewById(id(a, "mini_player_subtitle")),
                content.findViewById(id(a, "mini_player_artist")));
    }

    private void captureSongText(Activity a) {
        View container = find(a, "player_container");
        if (container == null) return;
        // Trả dòng gốc về trước khi hiệu ứng vuốt ghi nhớ độ hiện của chúng.
        titles.stopRuns();
        words.capture(container.findViewById(id(a, "player_action_buttons")),
                container.findViewById(id(a, "title")), container.findViewById(id(a, "subtitle")));
    }

    /** Trình phát mở hết và đang ở màn hình Now Playing, không phải bảng lời hay hàng chờ. */
    private boolean onNowPlaying(Activity a) {
        View root = find(a, "player_root");
        if (root == null || !root.isShown() || pulled(root) > 0.02f) return false;
        View decor = a.getWindow().getDecorView();
        // Trong bảng lời/hàng chờ, vuốt lên là cuộn danh sách.
        return onScreen(decor, id(a, "lyrics_main_content")) == null
                && onScreen(decor, id(a, "queue_main_content")) == null
                && onScreen(decor, id(a, "player_lyrics")) != null;
    }

    private boolean opensSheet(Activity a, View decor, float dx, float dy) {
        float density = a.getResources().getDisplayMetrics().density;
        if (-dy < OPEN_SHEET_DP * density || -dy < Math.abs(dx) * 1.5f) return false;
        upCandidate = false;
        View button = onScreen(decor, id(a, startX < decor.getWidth() / 2f ? "player_lyrics" : "player_queue"));
        // Nút lời bị tắt khi bài không có lời.
        if (button == null || !button.isEnabled()) return false;
        openingSheet = true;
        candidate = lyricTap = lyricsButtonTap = false;
        decor.removeCallbacks(hold);
        // Bấm sau khi app đã nhận lệnh huỷ cú chạm đang dở.
        decor.post(button::performClick);
        return true;
    }

    private boolean swipe(MotionEvent e) {
        Activity a = activity.get();
        if (a == null) return false;
        float dx = e.getRawX() - startX, dy = e.getRawY() - startY;
        View decor = a.getWindow().getDecorView();
        if (holding) {
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) stopSeek();
            return true;
        }
        if (openingSheet) {
            // Đã mở bảng: nuốt phần còn lại của cú chạm.
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) openingSheet = false;
            if (action != MotionEvent.ACTION_DOWN) return true;
            openingSheet = false;
        }
        if (upCandidate && e.getActionMasked() == MotionEvent.ACTION_MOVE && !swiping
                && opensSheet(a, decor, dx, dy)) return true;
        if (e.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN) upCandidate = false;
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
            if (speed != null) speed.recycle();
            speed = VelocityTracker.obtain();
        }
        if (speed != null) speed.addMovement(e);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                startX = e.getRawX();
                startY = e.getRawY();
                downAt = e.getEventTime();
                swiping = false;
                decor.removeCallbacks(hold);
                lyricTap = TitleBlock.onLyric(startX, startY);
                lyricsButtonTap = overLyricsButton(a, startX, startY);
                boolean inside = inArtworkArea(a, e);
                mini = inside ? null : miniPlayerAt(a, startX, startY);
                miniCandidate = mini != null;
                // Vuốt ngay trên tên bài hoặc nghệ sĩ cũng chuyển bài.
                boolean gestures = PatchSettings.hasGestures();
                candidate = gestures && (inside || miniCandidate
                        || !isPhoneLandscape(a) && onTitle(a, startX, startY));
                upCandidate = gestures && !ReverbUi.isOpen(a) && CanvasSettings.swipeUp(a) && onNowPlaying(a);
                side = startX < decor.getWidth() * 0.25f ? -1 : startX > decor.getWidth() * 0.75f ? 1 : 0;
                View cover = find(a, "artwork_container");
                if (inside && isPhoneLandscape(a) && cover != null) {
                    // Mép để tua tính theo hai mép của ảnh bìa.
                    int[] at = new int[2];
                    cover.getLocationOnScreen(at);
                    float share = (startX - at[0]) / Math.max(1, cover.getWidth());
                    side = share < 0.25f ? -1 : share > 0.75f ? 1 : 0;
                }
                MediaSession atDown = session.get();
                PlaybackState stateAtDown = atDown == null ? null : atDown.getController().getPlaybackState();
                long actions = stateAtDown == null ? 0L : stateAtDown.getActions();
                // Phiên phát có lúc chưa công bố quyền chuyển bài (hay gặp với nhạc đã tải),
                // nên nút của app còn bật thì vẫn cho vuốt.
                nextAllowed = actions == 0L || (actions & PlaybackState.ACTION_SKIP_TO_NEXT) != 0
                        || enabled(a, "next_fast_forward");
                prevAllowed = actions == 0L || (actions & PlaybackState.ACTION_SKIP_TO_PREVIOUS) != 0
                        || enabled(a, "previous_rewind");
                if (gestures && inside && side != 0 && CanvasSettings.preferences(a).getBoolean("hold_seek", true)) {
                    decor.postDelayed(hold, HOLD_MS);
                }
                return false;
            case MotionEvent.ACTION_POINTER_DOWN:
                candidate = false;
                decor.removeCallbacks(hold);
                return swiping;
            case MotionEvent.ACTION_MOVE:
                if (Math.hypot(dx, dy) > ViewConfiguration.get(a).getScaledTouchSlop()) decor.removeCallbacks(hold);
                if (candidate && !swiping) {
                    int slop = ViewConfiguration.get(a).getScaledTouchSlop();
                    if (Math.abs(dy) > slop * 1.5f && Math.abs(dy) > Math.abs(dx)) candidate = false;
                    else if (Math.abs(dx) > slop * (miniCandidate ? 1.5f : 2f) && Math.abs(dx) > Math.abs(dy) * 1.5f
                            // Đã ở cuối/đầu playlist (nút chuyển bài tương ứng đã xám) thì không
                            // cho vuốt theo hướng đó nữa, trả cú chạm lại cho app.
                            && (dx < 0 ? nextAllowed : prevAllowed)) {
                        swiping = true;
                        grab = dx;
                        finishTransition();
                        if (miniCandidate) {
                            moving = null;
                            captureMiniText(a, mini);
                        } else {
                            moving = find(a, "fullplayerSongImage");
                            captureSongText(a);
                            freezeArt(a, moving);
                        }
                        previewNeighbours();
                    }
                }
                if (swiping) {
                    words.move(dx - grab);
                }
                return swiping;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                decor.removeCallbacks(hold);
                if (lyricsButtonTap) {
                    lyricsButtonTap = false;
                    if (e.getActionMasked() == MotionEvent.ACTION_UP && e.getEventTime() - e.getDownTime() < 500
                            && Math.hypot(dx, dy) <= ViewConfiguration.get(a).getScaledTouchSlop()) {
                        // Canvas thu nhỏ vào ảnh bìa trước, rồi mới mở tab lời.
                        decor.post(() -> stage.shrinkThen(() -> openLyrics(a)));
                        return true;
                    }
                }
                if (lyricTap) {
                    lyricTap = false;
                    if (e.getActionMasked() == MotionEvent.ACTION_UP && e.getEventTime() - e.getDownTime() < 500
                            && Math.hypot(dx, dy) <= ViewConfiguration.get(a).getScaledTouchSlop()) {
                        // Nuốt cú chạm này (app nhận lệnh huỷ) rồi mới chạm vào nút lời.
                        decor.post(() -> openLyrics(a));
                        return true;
                    }
                }
                if (!swiping) return false;
                MediaSession current = session.get();
                // Mini player nhỏ nên chỉ cần vuốt một quãng ngắn.
                float needed = miniCandidate ? 48 * a.getResources().getDisplayMetrics().density
                        : a.getWindow().getDecorView().getWidth() * 0.2f;
                float density = a.getResources().getDisplayMetrics().density;
                // Cú hất nhanh nhưng ngắn cũng tính là chuyển bài.
                boolean fling = e.getEventTime() - downAt < 250 && Math.abs(dx) > 40 * density;
                if (e.getActionMasked() == MotionEvent.ACTION_UP && current != null
                        && (Math.abs(dx) > needed || fling)) {
                    change(a, current, dx < 0);
                } else {
                    words.settle();
                    dropFrozen();
                }
                moving = null;
                swiping = false;
                return true;
            default:
                return swiping;
        }
    }

    // Chạm đúng nút lời đang nhìn thấy khi Canvas đang tràn màn hình.
    private boolean overLyricsButton(Activity a, float x, float y) {
        if (stage == null || !stage.canShrink()) return false;
        View button = onScreen(a.getWindow().getDecorView(), id(a, "player_lyrics"));
        if (button == null || button.getAlpha() < 0.5f) return false;
        int[] at = new int[2];
        button.getLocationOnScreen(at);
        int pad = Math.round(8 * a.getResources().getDisplayMetrics().density);
        return x >= at[0] - pad && x < at[0] + button.getWidth() + pad
            && y >= at[1] - pad && y < at[1] + button.getHeight() + pad;
    }

    // Bấm nút lời của màn hình Now Playing (player_lyrics, không phải lyrics_button của mini player).
    private void openLyrics(Activity a) {
        View button = onScreen(a.getWindow().getDecorView(), id(a, "player_lyrics"));
        if (button == null) {
            report(a, "no player_lyrics");
            return;
        }
        if (!button.performClick()) report(a, "no click listener");
    }

    private static void report(Activity a, String what) {
        android.util.Log.w("Canvas", "open lyrics failed: " + what);
        android.widget.Toast.makeText(a, "Canvas lyrics: " + what, android.widget.Toast.LENGTH_LONG).show();
    }

    private static int id(Activity a, String name) {
        return Ids.of(a, name);
    }

    // Có thể có nhiều nút cùng id, chỉ lấy nút thật sự nằm trong màn hình.
    private static View onScreen(View view, int id) {
        if (id != 0 && view.getId() == id && view.isShown() && view.getGlobalVisibleRect(new Rect()))
            return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = onScreen(group.getChildAt(i), id);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void startSeek() {
        Activity a = activity.get();
        MediaSession current = session.get();
        if (a == null || current == null || swiping) return;
        PlaybackState state = current.getController().getPlaybackState();
        if (state == null) return;
        target = state.getPosition();
        if (state.getState() == PlaybackState.STATE_PLAYING)
            target += (long) ((SystemClock.elapsedRealtime() - state.getLastPositionUpdateTime()) * state.getPlaybackSpeed() * FxSpeed.current());
        holding = true;
        candidate = false;
        ticks = 0;
        // Huỷ thao tác đang dở của app để không bật menu nhấn giữ.
        long now = SystemClock.uptimeMillis();
        MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, startX, startY, 0);
        app.dispatchTouchEvent(cancel);
        if (stage != null) stage.touched(cancel);
        cancel.recycle();
        seekFrom = target;
        badge = new SeekBadge(a, side > 0);
        float d = a.getResources().getDisplayMetrics().density;
        int size = Math.round(60 * d);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(size, size,
            Gravity.CENTER_VERTICAL | (side < 0 ? Gravity.LEFT : Gravity.RIGHT));
        place.leftMargin = place.rightMargin = Math.round(20 * d);
        ((ViewGroup) a.getWindow().getDecorView()).addView(badge, place);
        badge.setAlpha(0f);
        badge.animate().alpha(1f).setDuration(180);
        a.getWindow().getDecorView().performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        seek();
    }

    // Càng giữ lâu tua càng nhanh: 5 giây mỗi nhịp, sau đó 10 giây.
    private void seek() {
        MediaSession current = session.get();
        if (!holding || current == null || badge == null) return;
        MediaMetadata song = current.getController().getMetadata();
        long length = song == null ? 0 : song.getLong(MediaMetadata.METADATA_KEY_DURATION);
        long before = target;
        target = Math.max(0, target + side * (ticks++ < 6 ? 5000 : 10000));
        if (length > 0) target = Math.min(target, Math.max(0, length - 1000));
        current.getController().getTransportControls().seekTo(target);
        // Rung nhẹ mỗi nhịp; chạm đầu hoặc cuối bài thì thôi.
        if (ticks > 1 && target != before) badge.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
        badge.show(Math.round(Math.abs(target - seekFrom) / 1000.0));
        badge.postDelayed(tick, TICK_MS);
    }

    private void stopSeek() {
        holding = false;
        if (badge == null) return;
        SeekBadge gone = badge;
        badge = null;
        gone.removeCallbacks(tick);
        gone.animate().alpha(0f).setDuration(220).withEndAction(() -> {
            if (gone.getParent() != null) ((ViewGroup) gone.getParent()).removeView(gone);
        });
    }

    // Chỉ chữ trượt ngay; ảnh bìa và Canvas cũ đứng yên tới khi bài mới phát mới trượt.
    private void change(Activity a, MediaSession current, boolean next) {
        View decor = a.getWindow().getDecorView();
        int width = decor.getWidth();
        int out = next ? -width : width;
        View card = moving;
        boolean fromMini = miniCandidate;
        View content = mini;
        float velocity = 0f;
        if (speed != null) {
            speed.computeCurrentVelocity(1000);
            velocity = speed.getXVelocity();
            // Ngón tay đang đi ngược hướng chuyển thì không lấy tốc độ đó.
            if (next ? velocity > 0f : velocity < 0f) velocity = 0f;
        }
        long sliding = words.leave(next, velocity);
        holdCanvas = !fromMini && stage != null && stage.showing();
        // Canvas đang che ảnh bìa thì không cần bản chụp ảnh bìa.
        if (holdCanvas) {
            dropFrozen();
        } else {
            coverWanted = true;
            showFrozen(a);
        }
        MediaMetadata before = current.getController().getMetadata();
        PlaybackState state = current.getController().getPlaybackState();
        boolean wasPlaying = state != null && state.getState() != PlaybackState.STATE_PAUSED
                && state.getState() != PlaybackState.STATE_STOPPED;
        TextView title = songTitle(a, fromMini ? content : null);
        String oldText = textOf(title);
        Drawable oldArt = artOf(card);
        enterFrom = 0;
        // Đổi bài khiến app dựng lại cả màn hình, nên đợi chữ trượt xong rồi mới gửi lệnh.
        pendingSkip = new Runnable() {
            @Override public void run() {
                if (pendingSkip != this) return;
                pendingSkip = null;
                skip(decor, current, next);
                awaitTrackChange(a, current, before, title, oldText, oldArt, card, out, next, fromMini,
                        wasPlaying);
            }
        };
        decor.postDelayed(pendingSkip, sliding);
    }

    /**
     * Chụp đúng phần ảnh đang thấy trước khi app thay bằng ảnh bài mới. Bản chụp chỉ được đặt lên
     * màn hình khi đã nhả tay để chuyển bài, nên trong lúc vuốt ảnh bìa và nền không đổi gì.
     */
    private void freezeArt(Activity a, View card) {
        boolean stale = frozen != null;
        dropFrozen();
        // Khung hình cuối còn lớp cũ, hoặc Canvas đang che: không chụp.
        if (stale || card == null || !card.isShown() || card.getWidth() == 0 || card.getHeight() == 0
                || stage != null && stage.showing() || Build.VERSION.SDK_INT < 26) return;
        // Khung thẻ rộng hơn ảnh và bị thu nhỏ khi tạm dừng, nên đo đúng vùng ảnh sau mọi phép co giãn.
        View art = largestImage(card);
        if (art == null) art = card;
        float scale = 1f, radius = 0f;
        for (View v = art; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            scale *= v.getScaleX();
        }
        for (View v = art; v != null; v = v == card || !(v.getParent() instanceof View) ? null : (View) v.getParent()) {
            Outline outline = new Outline();
            if (v.getOutlineProvider() != null) v.getOutlineProvider().getOutline(v, outline);
            radius = Math.max(radius, outline.getRadius());
        }
        int[] at = new int[2];
        art.getLocationInWindow(at);
        // Lùi vào 1px để không dính viền nền do làm tròn.
        int left = at[0] + 1, top = at[1] + 1;
        int width = (int) (art.getWidth() * scale) - 2, height = (int) (art.getHeight() * scale) - 2;
        if (width <= 0 || height <= 0) return;
        float corner = radius * scale;
        Bitmap copy = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        int request = ++frozenRequest;
        try {
            PixelCopy.request(a.getWindow(), new Rect(left, top, left + width, top + height), copy, result -> {
                if (result != PixelCopy.SUCCESS || request != frozenRequest) return;
                ImageView image = new ImageView(a);
                image.setImageBitmap(copy);
                image.setOutlineProvider(new ViewOutlineProvider() {
                    @Override public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), corner);
                    }
                });
                image.setClipToOutline(true);
                image.setLayoutParams(new FrameLayout.LayoutParams(width, height, Gravity.TOP | Gravity.LEFT));
                image.setX(left);
                image.setY(top);
                frozen = image;
                int[] now = new int[2];
                card.getLocationInWindow(now);
                frozenCardX = now[0];
                frozenCardY = now[1];
                if (coverWanted) showFrozen(a);
            }, new Handler(Looper.getMainLooper()));
        } catch (IllegalArgumentException error) {
            android.util.Log.w("Canvas", "could not copy the cover", error);
        }
    }

    private static View largestImage(View view) {
        if (view instanceof ImageView) return view.isShown() && view.getWidth() > 0 ? view : null;
        View best = null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = largestImage(group.getChildAt(i));
                if (found != null && (best == null
                        || (long) found.getWidth() * found.getHeight() > (long) best.getWidth() * best.getHeight()))
                    best = found;
            }
        }
        return best;
    }

    // Khi Now Playing đang mở, nhận nút/cử chỉ back bằng callback thường nên hệ thống không vẽ hiệu ứng
    // thu nhỏ (predictive back); việc xử lý back vẫn là của app.
    private void updateBack(Activity a, View root) {
        if (Build.VERSION.SDK_INT < 33) return;
        boolean open = root.isShown() && pulled(root) < 0.02f;
        if (open && plainBack == null) {
            plainBack = a::onBackPressed;
            a.getOnBackInvokedDispatcher()
                    .registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, plainBack);
        } else if (!open && plainBack != null) {
            a.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(plainBack);
            plainBack = null;
        }
    }

    private float motionAlpha = -1f;

    // App phủ ảnh động của playlist lên ảnh bìa và Canvas sau khi chuyển bài: ẩn lớp đó đi.
    private void hideForeignMotion(Activity a) {
        View motion = find(a, "motion_switcher");
        if (motion == null) return;
        if (!CanvasController.blocksForeignMotion(a)) {
            if (motionAlpha >= 0f) motion.setAlpha(motionAlpha);
            motionAlpha = -1f;
            return;
        }
        if (motion.getVisibility() != View.VISIBLE || motion.getAlpha() == 0f) return;
        motionAlpha = motion.getAlpha();
        motion.setAlpha(0f);
        // App đã làm mờ ảnh bìa để nhường chỗ; Canvas đang chạy thì để Canvas tự quản.
        if (stage != null && stage.showing()) return;
        for (String name : new String[] {"fullplayerSongImage", "artwork_image"}) {
            View cover = find(a, name);
            if (cover == null) continue;
            cover.setVisibility(View.VISIBLE);
            cover.setAlpha(1f);
        }
    }

    private void showFrozen(Activity a) {
        if (frozen != null && frozen.getParent() == null)
            ((ViewGroup) a.getWindow().getDecorView()).addView(frozen);
    }

    private void dropFrozen() {
        frozenRequest++;
        coverWanted = false;
        if (frozen == null) return;
        frozen.animate().cancel();
        if (frozen.getParent() instanceof ViewGroup) ((ViewGroup) frozen.getParent()).removeView(frozen);
        frozen = null;
    }

    // Trình phát bị thu nhỏ hay ảnh bìa bị ẩn trong lúc chờ thì bỏ lớp đứng yên.
    private void checkFrozen(View card) {
        if (frozen == null) return;
        if (card == null || !card.isShown()) {
            dropFrozen();
            return;
        }
        int[] at = new int[2];
        card.getLocationInWindow(at);
        float limit = 24 * card.getResources().getDisplayMetrics().density;
        if (Math.abs(at[0] - frozenCardX) > limit || Math.abs(at[1] - frozenCardY) > limit) dropFrozen();
    }

    // Ảnh bìa và Canvas không trượt: ảnh cũ đứng yên tới khi ảnh mới sẵn sàng rồi đổi tại chỗ.
    private void enterArt(boolean fromMini) {
        if (fromMini) return;
        dropFrozen();
        holdCanvas = false;
        if (stage != null) stage.resumeTimer();
    }

    // Vuốt ngược là muốn về bài trước, không phải phát lại bài đang nghe: app chỉ lùi bài
    // khi đang ở đầu bài, nên tua về 0 trước rồi mới lùi.
    private void skip(View decor, MediaSession current, boolean next) {
        MediaController.TransportControls controls = current.getController().getTransportControls();
        if (next) {
            controls.skipToNext();
            return;
        }
        PlaybackState state = current.getController().getPlaybackState();
        if (state == null || positionOf(state) <= RESTART_LIMIT_MS) {
            controls.skipToPrevious();
            return;
        }
        controls.seekTo(0);
        decor.postDelayed(controls::skipToPrevious, PREVIOUS_GAP_MS);
    }

    private static long positionOf(PlaybackState state) {
        long position = state.getPosition();
        if (state.getState() == PlaybackState.STATE_PLAYING)
            position += (long) ((SystemClock.elapsedRealtime() - state.getLastPositionUpdateTime())
                    * state.getPlaybackSpeed() * FxSpeed.current());
        return position;
    }

    // Metadata của phiên phát đổi trước màn hình một nhịp (rõ nhất với nhạc đã tải), nên chữ đợi
    // tên bài trên màn hình đổi; ảnh bìa và Canvas đợi thêm tới khi bài mới thật sự phát.
    private void awaitTrackChange(Activity a, MediaSession current, MediaMetadata before, TextView title,
            String oldText, Drawable oldArt, View card, int out, boolean next, boolean fromMini,
            boolean wasPlaying) {
        View decor = a.getWindow().getDecorView();
        long started = SystemClock.uptimeMillis();
        long[] textChangedAt = {0};
        boolean[] textDone = {false};
        Runnable[] poll = new Runnable[1];
        poll[0] = () -> {
            long now = SystemClock.uptimeMillis();
            boolean changed = title == null || !title.isAttachedToWindow()
                    ? trackChanged(before, current.getController().getMetadata())
                    : !textOf(title).equals(oldText);
            if (changed && textChangedAt[0] == 0) textChangedAt[0] = now;
            if (!textDone[0] && now - started >= OUT_MS && (changed || now - started >= ENTER_TIMEOUT_MS)) {
                textDone[0] = true;
                words.enter(next);
                if (holdCanvas && stage != null) stage.revealEarly();
            }
            checkFrozen(card);
            PlaybackState state = current.getController().getPlaybackState();
            boolean playing = !wasPlaying || state != null && state.getState() == PlaybackState.STATE_PLAYING;
            // Hai bài cùng album có thể giữ nguyên ảnh, nên chỉ chờ ảnh thêm một quãng ngắn.
            boolean ready = textChangedAt[0] != 0 && playing
                    && (oldArt == null || artOf(card) != oldArt || now - textChangedAt[0] >= ART_GRACE_MS);
            if (!textDone[0] || !fromMini && !ready && now - started < ART_TIMEOUT_MS) {
                decor.postOnAnimation(poll[0]);
                return;
            }
            pendingEnter = null;
            enterArt(fromMini);
        };
        pendingEnter = () -> {
            decor.removeCallbacks(poll[0]);
            words.release();
            dropFrozen();
            holdCanvas = false;
        };
        decor.postOnAnimation(poll[0]);
    }

    // Vuốt tiếp khi cú trước chưa xong: gửi ngay lệnh đang chờ và dẹp hiệu ứng cũ.
    private void finishTransition() {
        Activity a = activity.get();
        if (a == null) return;
        // Cú vuốt trước chưa gửi lệnh thì gửi ngay, không để mất một bài.
        if (pendingSkip != null) pendingSkip.run();
        if (pendingEnter != null) {
            pendingEnter.run();
            pendingEnter = null;
        }
    }

    private TextView songTitle(Activity a, View miniContent) {
        View view = miniContent != null ? miniContent.findViewById(id(a, "mini_player_title"))
                : playerView(a, "title");
        return view instanceof TextView ? (TextView) view : null;
    }

    private static String textOf(TextView view) {
        return view == null ? "" : String.valueOf(view.getText());
    }

    private static Drawable artOf(View view) {
        if (view instanceof ImageView) return ((ImageView) view).getDrawable();
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                Drawable found = artOf(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean trackChanged(MediaMetadata before, MediaMetadata after) {
        if (before == null || after == null) return before != after;
        return !Objects.equals(before.getString(MediaMetadata.METADATA_KEY_TITLE),
                        after.getString(MediaMetadata.METADATA_KEY_TITLE))
                || !Objects.equals(before.getString(MediaMetadata.METADATA_KEY_ARTIST),
                        after.getString(MediaMetadata.METADATA_KEY_ARTIST));
    }

    // Giữ thanh trắng dưới vùng camera.
    private void placeHandle(Activity a, boolean expanded) {
        if (handles.isEmpty() || !handles.get(0).isAttachedToWindow()) {
            if (!expanded || SystemClock.uptimeMillis() < nextSearch) return;
            nextSearch = SystemClock.uptimeMillis() + 500;
            handles.clear();
            findHandles((ViewGroup) a.getWindow().getDecorView(), handles);
        }
        int id = a.getResources().getIdentifier("status_bar_height", "dimen", "android");
        boolean portrait = a.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT;
        for (View handle : handles) {
            if (!expanded || !portrait || id == 0) continue;
            int[] at = new int[2];
            handle.getLocationOnScreen(at);
            float natural = at[1] - handle.getTranslationY() + handle.getHeight() / 2f;
            float wanted = a.getResources().getDimensionPixelSize(id)
                + 8 * a.getResources().getDisplayMetrics().density;
            float shift = Math.max(0f, wanted - natural);
            if (Math.abs(handle.getTranslationY() - shift) > 0.5f) handle.setTranslationY(shift);
        }
    }

    // Tìm theo hình dạng: nhỏ, dẹt, nằm giữa và sát mép trên. Có thể là View hoặc ảnh trong khung rộng.
    private static void findHandles(ViewGroup group, List<View> found) {
        float d = group.getResources().getDisplayMetrics().density;
        int screen = group.getRootView().getWidth();
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            if (child instanceof ViewGroup) {
                findHandles((ViewGroup) child, found);
                continue;
            }
            float w = child.getWidth(), h = child.getHeight();
            if (child instanceof ImageView && ((ImageView) child).getDrawable() != null) {
                Drawable image = ((ImageView) child).getDrawable();
                if (image.getIntrinsicHeight() <= 12 * d && image.getIntrinsicWidth() > 0) w = image.getIntrinsicWidth();
            }
            int[] at = new int[2];
            child.getLocationOnScreen(at);
            if (!(child instanceof TextView) && w >= 28 * d && w <= 90 * d && h >= 3 * d && h <= 40 * d
                    && Math.abs(at[0] + child.getWidth() / 2f - screen / 2f) < 6 * d
                    && at[1] >= 0 && at[1] < 100 * d) found.add(child);
        }
    }

    @Override public boolean onPreDraw() {
        Activity a = activity.get();
        View root = a == null ? null : find(a, "player_root");
        if (root == null) return true;
        clearPressHighlight(a);
        hideForeignMotion(a);
        updateBack(a, root);
        installButtonHold(a);
        if (sheet == null || !sheet.isAttachedToWindow()) sheet = sheetOf(root);
        float down = pulled(root);
        placeHandle(a, down < 0.01f);
        if (!swiping && words.stale()) words.release();
        // Đang kéo thu nhỏ thì không tính lại vị trí tên bài và lời: chúng đi theo player.
        if (root instanceof ViewGroup && (down < 0.01f || titles.displaced())) {
            titles.swiping = words.busy();
            titles.update(a, (ViewGroup) root);
        }
        textMoving = words.busy() || titles.covering(a.getResources().getDisplayMetrics().density);
        // Mờ dần khi kéo, rồi rõ lại trước khi thu thành mini player.
        float alpha = down <= 0.01f ? 1f : Math.min(1f, Math.max(1f - down, (down - 0.6f) / 0.2f));
        if (alpha != lastAlpha) {
            sheet.setAlpha(alpha);
            lastAlpha = alpha;
        }
        return true;
    }

    // ---- Nhấn giữ nút next/previous để tua; nhấn ngắn vẫn do app xử lý ----

    private static boolean enabled(Activity a, String name) {
        View button = find(a, name);
        return button != null && button.isEnabled();
    }

    private void installButtonHold(Activity a) {
        long now = SystemClock.uptimeMillis();
        if (now < nextButtonSearch) return;
        nextButtonSearch = now + 300;
        View decor = a.getWindow().getDecorView();
        arm(onScreen(decor, id(a, "next_fast_forward")), 1);
        arm(onScreen(decor, id(a, "previous_rewind")), -1);
    }

    // Chỉ gắn OnTouchListener: app gắn lại OnClickListener mỗi lần đổi bài, và nút còn kiêm
    // tua 30 giây với podcast, nên giữ nguyên thao tác bấm của app.
    private void arm(View button, int direction) {
        if (button == null) return;
        button.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    heldSide = direction;
                    v.removeCallbacks(buttonHold);
                    v.postDelayed(buttonHold, HOLD_MS);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.removeCallbacks(buttonHold);
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    // startSeek gửi lệnh huỷ cho app (nút không nhận cú bấm nữa) và bộ lọc cửa sổ
    // sẽ dừng tua khi nhả tay.
    private void fireButtonHold() {
        Activity a = activity.get();
        if (a == null || !CanvasSettings.preferences(a).getBoolean("hold_seek", true)) return;
        side = heldSide;
        startSeek();
    }

    private static View sheetOf(View root) {
        for (View v = root; ; ) {
            ViewParent p = v.getParent();
            if (!(p instanceof View)) return root;
            if (p.getClass().getName().contains("CoordinatorLayout")) return v;
            v = (View) p;
        }
    }
}
