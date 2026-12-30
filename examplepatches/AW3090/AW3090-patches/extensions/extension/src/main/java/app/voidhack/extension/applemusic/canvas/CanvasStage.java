package app.voidhack.extension.applemusic.canvas;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.view.accessibility.AccessibilityManager;
import java.util.LinkedHashMap;
import java.util.Map;

/** Canvas tràn màn hình nằm dưới điều khiển, cộng với việc tự ẩn điều khiển sau 5 giây. */
final class CanvasStage implements ViewTreeObserver.OnPreDrawListener, Runnable {
    private static final long IDLE_MS = 5000;

    final ViewGroup root;
    final String url;
    private final Activity activity;
    private final CanvasView video;
    private final View shade, scrim;
    private final BlurShade blur;
    private boolean layerHardware;
    private final FrameLayout layer;
    private static final float FADE_MS = 420f;
    private boolean full = true;
    private float fade, coverSet = -1f;
    private long lastFrame;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<View, Float> faded = new LinkedHashMap<>();
    private boolean tap;
    private float downX, downY;
    private View cover;
    private float coverAlpha = 1f;
    private boolean hidden, scheduled, swallow, released;
    /** Đang chờ bài mới: Canvas cũ không được tự ẩn player nữa. */
    private boolean waitingNext;

    // Giao diện tablet hoặc ngang: Canvas chỉ nằm trong khung ảnh bìa.
    private final boolean boxed;

    static boolean isWide(Activity a) {
        android.content.res.Configuration screen = a.getResources().getConfiguration();
        return screen.smallestScreenWidthDp >= 600
            || screen.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
    }

    CanvasStage(Activity activity, ViewGroup root, String url) {
        this.activity = activity;
        this.root = root;
        this.url = url;
        boxed = isWide(activity);
        video = new CanvasView(activity, url);
        blur = new BlurShade(activity, video);
        shade = blur;
        // Cùng lớp mà Immersive Player đặt ảnh nền: ngay dưới motion_switcher.
        int index = Math.max(root.indexOfChild(find("motion_switcher")), 0);
        layer = new FrameLayout(activity);
        layer.addView(video, new FrameLayout.LayoutParams(-1, -1));
        layer.addView(shade, new FrameLayout.LayoutParams(-1, -1));
        scrim = new View(activity);
        scrim.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            // Cách đều từ đỉnh tới đáy: trong suốt tới giữa màn hình, gần đen ở đáy (theo Spotify).
            new int[] {0, 0, 0, 0, 0, 0, 0x14000000, 0x40000000, 0x8C000000, 0xC7000000, 0xEB000000}));
        scrim.setAlpha(0f);
        layer.addView(scrim, new FrameLayout.LayoutParams(-1, -1));
        if (boxed) {
            shade.setVisibility(View.GONE);
            scrim.setVisibility(View.GONE);
            float corner = 12 * activity.getResources().getDisplayMetrics().density;
            video.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override public void getOutline(View view, android.graphics.Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), corner);
                }
            });
            video.setClipToOutline(true);
        }
        root.addView(layer, index, new ViewGroup.LayoutParams(-1, -1));
        root.getViewTreeObserver().addOnPreDrawListener(this);

        PlayerGestures.stage = this;
    }

    private View find(String name) {
        int id = Ids.of(activity, name);
        return id == 0 ? null : root.findViewById(id);
    }

    @Override public boolean onPreDraw() {
        if (released) return true;
        // Không gỡ video khi thu nhỏ: chỉ mờ dần theo vị trí kéo, để mở lại là thấy ngay.
        int[] at = new int[2];
        root.getLocationOnScreen(at);
        float down = at[1] / (float) Math.max(root.getHeight(), 1);
        View artwork = find("artwork_container");
        View framed = tabletArtwork(root);
        if (framed != null) artwork = framed;
        boolean expanded = down < 0.02f;
        // Mở lời bài hát hay danh sách phát thì ảnh bìa lớn biến mất.
        // Đang thu nhỏ hay kéo lên mà tab lời/danh sách phát vẫn đang bật thì Canvas không được hiện,
        // nếu không nó sẽ lóe lên rồi tắt ngay khi tab lộ ra.
        boolean eligible = shrinking
            || (!expanded ? !sideTabOpen() : artwork != null && artwork.isShown());
        float position = Math.max(0f, Math.min(1f, 1f - down / 0.35f));
        if (boxed) fitArtwork(at);

        long now = SystemClock.uptimeMillis();
        float step = Math.min(now - lastFrame, 32) / FADE_MS;
        lastFrame = now;
        // Canvas của bài mới trượt vào ngay khi có khung hình đầu tiên.
        if (video.playing && PlayerGestures.enterFrom != 0) {
            if (now - PlayerGestures.enterAt < 3000 && fade == 0f) {
                layer.setTranslationX(PlayerGestures.enterFrom * root.getWidth());
                layer.animate().translationX(0f).setDuration(180);
                fade = 1f;
                PlayerGestures.enterFrom = 0;
            }
        }
        boolean artworkGone = artwork == null || !artwork.isShown();
        if (closing && (artworkGone || now > closeDeadline)) closing = false;
        float target = eligible && video.playing && !closing ? 1f : 0f;
        if (fade != target) {
            // Đang đóng lại sau khi thu nhỏ thì tắt nhanh gấp ba lần.
            float change = closing ? step * 3f : step;
            fade = target > fade ? Math.min(target, fade + change) : Math.max(target, fade - change);
            root.postInvalidateOnAnimation();
        }
        float eased = fade * fade * (3f - 2f * fade);
        // Đang kéo thu nhỏ hoặc chuyển cảnh: đứng yên lớp mờ (đỡ đọc lại khung hình từ GPU)
        // và đưa lớp video lên bộ nhớ đệm GPU để chỉ đổi độ trong suốt, không vẽ lại.
        boolean moving = position < 1f || shrinking || closing;
        blur.setFrozen(moving);
        if (moving != layerHardware) {
            layerHardware = moving;
            layer.setLayerType(moving ? View.LAYER_TYPE_HARDWARE : View.LAYER_TYPE_NONE, null);
        }
        boolean drawing = position > 0f && (eligible || fade > 0f);
        // Giữ alpha rất nhỏ lúc đang tải để TextureView vẫn tạo được bề mặt.
        layer.setAlpha(Math.max(0.01f, eased * position));
        layer.setVisibility(drawing ? View.VISIBLE : View.INVISIBLE);
        video.setPlaying(drawing);

        full = expanded && eligible;
        if (!full) {
            handler.removeCallbacks(this);
            scheduled = false;
            if (hidden) show();
        }
        if (closing && fade == 0f && pendingAfter != null) {
            // Canvas đã biến mất: chờ thêm một nhịp rồi mới mở tab lời.
            Runnable open = pendingAfter;
            pendingAfter = null;
            handler.postDelayed(open, 90);
        }
        if (restorePending && !shrinking && (fade == 0f || (eligible && now > restoreAfter))) restoreFull();
        // Đang thu nhỏ thì Canvas là thứ duy nhất nhìn thấy; thu xong thì giữ ảnh bìa hiện cho tới khi app chuyển cảnh.
        if (!shrinking && !restorePending) fadeCover(position > 0f ? eased : 0f);
        if (full && !boxed && video.playing && !scheduled && !hidden) restartTimer();
        return true;
    }

    private int cutoutLeft() {
        android.view.Display display = activity.getWindowManager().getDefaultDisplay();
        if (android.os.Build.VERSION.SDK_INT >= 29 && display.getCutout() != null
                && display.getCutout().getSafeInsetLeft() > 0) {
            return display.getCutout().getSafeInsetLeft();
        }
        // Máy không báo vùng khuyết: khi đỉnh máy nằm bên trái thì chừa bằng chiều cao thanh trạng thái.
        if (display.getRotation() != android.view.Surface.ROTATION_90) return 0;
        android.content.res.Resources res = activity.getResources();
        if (res.getConfiguration().smallestScreenWidthDp >= 600) return 0;
        int id = res.getIdentifier("status_bar_height", "dimen", "android");
        return id == 0 ? 0 : res.getDimensionPixelSize(id);
    }

    // Đặt video trùng khít ảnh bìa, cập nhật khi bố cục đổi.
    private void fitArtwork(int[] rootAt) {
        View art = tabletArtwork(root);
        // The split view draws its cover in the first child of SplitArtwork.
        if (art != null) art = ((ViewGroup) art).getChildAt(0);
        if (art == null || art.getWidth() == 0) art = find("fullplayerSongImage");
        if (art == null || !art.isShown() || art.getWidth() == 0) art = find("artwork_container");
        if (art == null || !art.isShown() || art.getWidth() == 0) return;
        int[] at = new int[2];
        art.getLocationOnScreen(at);
        FrameLayout.LayoutParams box = (FrameLayout.LayoutParams) video.getLayoutParams();
        int left = at[0] - rootAt[0], top = at[1] - rootAt[1];
        // Lúc tạm dừng app phóng/thu ảnh bìa bằng scale; getWidth() không tính scale nên khung bị lệch.
        int width = Math.round(art.getWidth() * scaleOf(art, true));
        int height = Math.round(art.getHeight() * scaleOf(art, false));
        if (box.width == width && box.height == height
                && box.leftMargin == left && box.topMargin == top) return;
        box.width = width;
        box.height = height;
        box.leftMargin = left;
        box.topMargin = top;
        box.gravity = android.view.Gravity.TOP | android.view.Gravity.LEFT;
        video.setLayoutParams(box);
    }

    private final java.util.List<View> tabButtons = new java.util.ArrayList<>();

    // Nút lời/danh sách phát ở trạng thái "được chọn" nghĩa là tab đó đang bật, kể cả khi player đang thu nhỏ.
    private boolean sideTabOpen() {
        boolean stale = tabButtons.isEmpty();
        for (View v : tabButtons) if (!v.isAttachedToWindow()) stale = true;
        if (stale) {
            tabButtons.clear();
            collectTabButtons(root, Ids.of(activity, "player_lyrics"), Ids.of(activity, "player_queue"));
        }
        for (View v : tabButtons) if (v.isSelected()) return true;
        return false;
    }

    private void collectTabButtons(View view, int lyricsId, int queueId) {
        int id = view.getId();
        if (id != View.NO_ID && (id == lyricsId || id == queueId)) tabButtons.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectTabButtons(group.getChildAt(i), lyricsId, queueId);
        }
    }

    private float scaleOf(View view, boolean horizontal) {
        float scale = 1f;
        for (Object v = view; v instanceof View && v != root.getParent(); v = ((View) v).getParent())
            scale *= horizontal ? ((View) v).getScaleX() : ((View) v).getScaleY();
        return scale;
    }

    // ---- Thu nhỏ Canvas vào ảnh bìa trước khi mở tab lời ----
    private boolean shrinking, restorePending, closing;
    private Runnable pendingAfter;
    private long closeDeadline;
    private long restoreAfter;
    private float corner;

    /** Canvas đang tràn màn hình và trình phát đã ẩn: cho vuốt chuyển bài toàn màn hình. */
    boolean isHiddenPlaying() {
        return !released && hidden && !boxed && full && video.playing;
    }

    boolean canShrink() {
        return !released && !shrinking && !closing && full && (boxed || !hidden) && video.playing
            && layer.getVisibility() == View.VISIBLE && fade > 0.5f;
    }

    private final android.graphics.Rect frame = new android.graphics.Rect();

    // Làm mờ ảnh bìa hiện dần đúng lúc Canvas tắt đi.
    private void crossfadeCover() {
        View c = cover;
        if (c != null) c.animate().alpha(coverAlpha).setDuration(150);
    }

    /**
     * Canvas thu nhỏ về đúng khung ảnh bìa rồi tắt, sau đó mới chạy `after` (mở tab lời).
     * Lớp video được scale riêng hai chiều cho trùng khung đích, còn hình bên trong được cắt giữa lại
     * ở từng khung hình nên không méo. Không đổi kích thước nên giao diện không phải đo lại.
     */
    void shrinkThen(Runnable after) {
        View art = find("fullplayerSongImage");
        if (art == null || !art.isShown() || art.getWidth() == 0) art = find("artwork_container");
        if (art == null || !art.isShown() || art.getWidth() == 0 || !canShrink()) {
            after.run();
            return;
        }
        restorePending = true;
        restoreAfter = SystemClock.uptimeMillis() + 1500;
        if (boxed) {
            // Ngang/tablet: Canvas đã nằm trong khung ảnh bìa, chỉ cần chuyển sang ảnh bìa rồi mới mở lời.
            beginClosing(after);
            return;
        }
        float d = activity.getResources().getDisplayMetrics().density;
        int[] at = new int[2], rootAt = new int[2];
        art.getLocationOnScreen(at);
        root.getLocationOnScreen(rootAt);
        float toW = art.getWidth() * scaleOf(art, true), toH = art.getHeight() * scaleOf(art, false);
        float toL = at[0] - rootAt[0], toT = at[1] - rootAt[1];
        float fromW = root.getWidth(), fromH = root.getHeight();
        float toCorner = 12 * d;
        float dx = toL + toW / 2f - fromW / 2f, dy = toT + toH / 2f - fromH / 2f;

        shrinking = true;
        corner = 0f;
        frame.set(0, 0, Math.round(fromW), Math.round(fromH));
        video.setPivotX(fromW / 2f);
        video.setPivotY(fromH / 2f);
        // Bo góc ở lớp ngoài (không bị scale) để góc luôn tròn đều.
        layer.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(frame, corner);
            }
        });
        layer.setClipToOutline(true);
        scrim.animate().cancel();

        android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(360);
        animator.setInterpolator(new android.view.animation.PathInterpolator(0.2f, 0f, 0f, 1f));
        animator.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            float sx = 1f + (toW / fromW - 1f) * t, sy = 1f + (toH / fromH - 1f) * t;
            // Khung nhìn thấy đi thẳng từ toàn màn hình tới đúng bốn cạnh của ảnh bìa.
            frame.set(Math.round(toL * t), Math.round(toT * t),
                Math.round(fromW + (toL + toW - fromW) * t), Math.round(fromH + (toT + toH - fromH) * t));
            corner = toCorner * t;
            video.setScaleX(sx);
            video.setScaleY(sy);
            video.setTranslationX(dx * t);
            video.setTranslationY(dy * t);
            video.crop(sx, sy);
            layer.invalidateOutline();
            shade.setAlpha(1f - t);
            scrim.setAlpha(0f);
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                shrinking = false;
                // Stage đã bị gỡ giữa chừng thì không còn onPreDraw để mở tab, nên mở ngay.
                if (released) after.run(); else beginClosing(after);
            }
        });
        animator.start();
    }

    // Ảnh bìa hiện lại đúng chỗ Canvas vừa thu vào. Canvas tắt hẳn trước, rồi tab lời mới được mở
    // (xem onPreDraw) để hai cảnh không chồng lên nhau.
    private void beginClosing(Runnable after) {
        crossfadeCover();
        closing = true;
        closeDeadline = restoreAfter;
        pendingAfter = after;
        root.postInvalidateOnAnimation();
    }

    private void restoreFull() {
        restorePending = false;
        restoreCover();
        if (boxed) return;
        video.setScaleX(1f);
        video.setScaleY(1f);
        video.setTranslationX(0f);
        video.setTranslationY(0f);
        video.crop(1f, 1f);
        layer.setClipToOutline(false);
        layer.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
        shade.setAlpha(1f);
    }

    boolean isHidden() {
        return hidden;
    }

    /** Canvas đang thực sự hiện trên màn hình. */
    boolean showing() {
        return !released && layer.getVisibility() == View.VISIBLE && fade > 0.5f;
    }

    void slide(float dx) {
        layer.animate().cancel();
        layer.setTranslationX(dx);
    }

    void settle() {
        layer.animate().translationX(0f).setDuration(220);
    }

    void leave(float to) {
        layer.animate().translationX(to).setDuration(100);
    }

    // Ảnh bìa mờ đi đúng bằng mức Canvas hiện lên.
    /** The visible SplitArtwork of a tablet page, or null. */
    private static View tabletArtwork(View view) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof app.voidhack.extension.applemusic.tablet.SplitArtwork split) {
            return split.getChildCount() > 0 && split.isShown() ? split : null;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = tabletArtwork(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private void fadeCover(float amount) {
        View found = tabletArtwork(root);
        if (found == null) found = find("fullplayerSongImage");
        if (found != cover) restoreCover();
        if (found == null) return;
        if (amount <= 0f) {
            restoreCover();
            return;
        }
        if (cover == null) coverAlpha = found.getAlpha() > 0f ? found.getAlpha() : 1f;
        else if (found.getAlpha() != coverSet && found.getAlpha() > 0f) coverAlpha = found.getAlpha();
        cover = found;
        coverSet = coverAlpha * (1f - amount);
        found.setAlpha(coverSet);
    }

    // Cú chạm đầu được giữ lại khi điều khiển đang ẩn, chờ xem là chạm hay kéo xuống.
    private MotionEvent held, replay;

    /** Cú chạm đầu cần gửi lại cho app (người gọi phải recycle), hoặc null. */
    MotionEvent takeHeld() {
        MotionEvent event = replay;
        replay = null;
        return event;
    }

    private void dropHeld() {
        if (held != null) held.recycle();
        held = null;
    }

    // Trả về true để nuốt trọn thao tác đầu tiên khi điều khiển đang ẩn.
    /** Vừa đổi bài: hiện player ngay khi chữ xong, trong khi Canvas cũ vẫn chờ nhạc bài mới. */
    void revealEarly() {
        if (released || !hidden) return;
        showAfterTitle();
        // Player ở lại đến khi Canvas bài mới xuất hiện; Canvas đó tự đếm giờ từ lúc chạy.
        waitingNext = true;
        handler.removeCallbacks(this);
        scheduled = false;
    }

    /** Canvas này vẫn còn sau khi đổi bài (bài không đổi): đếm giờ ẩn lại như thường. */
    void resumeTimer() {
        waitingNext = false;
    }

    boolean touched(MotionEvent event) {
        if (released) return false;
        if (held != null) {
            int kind = event.getActionMasked();
            float dx = Math.abs(event.getRawX() - downX), dy = event.getRawY() - downY;
            if (kind == MotionEvent.ACTION_MOVE && dy > slop() && dy > dx) {
                // Kéo xuống: thôi nuốt, để app thu trình phát về mini player.
                replay = held;
                held = null;
                swallow = false;
                tap = false;
                show();
                return false;
            }
            if (kind == MotionEvent.ACTION_UP || kind == MotionEvent.ACTION_CANCEL) {
                dropHeld();
                swallow = false;
                if (kind == MotionEvent.ACTION_UP) show();
                restartTimer();
            }
            return true;
        }
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            downX = event.getRawX();
            downY = event.getRawY();
            tap = !boxed && !hidden && full && video.playing && onVideo(downY);
        } else if (tap && (Math.abs(event.getRawX() - downX) > slop() || Math.abs(event.getRawY() - downY) > slop()
                || event.getActionMasked() == MotionEvent.ACTION_CANCEL)) {
            tap = false;
        }
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            // Chạm vào dòng lời thì mở tab lời ngay, không chỉ gọi điều khiển lên.
            swallow = hidden && !TitleBlock.onLyric(downX, downY);
            if (swallow) {
                held = MotionEvent.obtain(event);
                handler.removeCallbacks(this);
                return true;
            }
        }
        boolean eat = swallow;
        if (action == MotionEvent.ACTION_UP && tap && event.getEventTime() - event.getDownTime() < 300) {
            tap = false;
            swallow = false;
            handler.removeCallbacks(this);
            hide();
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            swallow = false;
            restartTimer();
        } else {
            handler.removeCallbacks(this);
        }
        return eat;
    }

    private void restartTimer() {
        handler.removeCallbacks(this);
        if (waitingNext) return;
        handler.postDelayed(this, IDLE_MS);
        scheduled = true;
    }

    @Override public void run() {
        if (boxed) return;
        AccessibilityManager access = (AccessibilityManager) activity.getSystemService(Activity.ACCESSIBILITY_SERVICE);
        if (!CanvasSettings.preferences(activity).getBoolean("auto_hide", true)
                || access.isTouchExplorationEnabled()) return;
        if (!root.hasWindowFocus()) { restartTimer(); return; }
        hide();
    }

    // Vùng nhìn thấy video: dưới thanh kéo, trên tên bài.
    private boolean onVideo(float y) {
        View title = find("title");
        float bottom = root.getHeight() * 0.6f;
        if (title != null && title.isShown()) {
            int[] at = new int[2];
            title.getLocationOnScreen(at);
            bottom = at[1];
        }
        return y > 90 * root.getResources().getDisplayMetrics().density && y < bottom;
    }

    private int slop() {
        return ViewConfiguration.get(activity).getScaledTouchSlop();
    }

    /** Lượt hiện lại player đang chờ; chạy ngay với true nếu có Canvas khác sắp ẩn player. */
    private static Runnable pendingReveal;
    private static boolean revealNow;
    private static final long REVEAL_MIN_MS = 150, REVEAL_MAX_MS = 1000, REVEAL_REST_MS = 150;

    // Đổi bài khi player đang ẩn: giữ nút ẩn tới khi tên bài đã về chỗ, để không đè lên chữ.
    private void showAfterTitle() {
        hidden = false;
        root.invalidate();
        scrim.animate().alpha(0f).setDuration(220);
        Map<View, Float> waiting = new java.util.LinkedHashMap<>(faded);
        faded.clear();
        for (View view : waiting.keySet()) {
            view.animate().cancel();
            view.setAlpha(0f);
        }
        View host = root;
        long started = android.os.SystemClock.uptimeMillis();
        pendingReveal = new Runnable() {
            /** Lần cuối còn thấy chữ đang chạy. */
            private long movedAt = started;

            private long resting() {
                long now = android.os.SystemClock.uptimeMillis();
                if (PlayerGestures.textMoving) movedAt = now;
                return now - movedAt;
            }

            @Override public void run() {
                long waited = android.os.SystemClock.uptimeMillis() - started;
                if (!revealNow && host.isAttachedToWindow() && waited < REVEAL_MAX_MS
                        && (waited < REVEAL_MIN_MS || resting() < REVEAL_REST_MS)) {
                    host.postOnAnimation(this);
                    return;
                }
                host.removeCallbacks(this);
                pendingReveal = null;
                for (Map.Entry<View, Float> e : waiting.entrySet()) {
                    if (revealNow) e.getKey().setAlpha(e.getValue());
                    else e.getKey().animate().alpha(e.getValue()).setDuration(200);
                }
            }
        };
        host.postOnAnimation(pendingReveal);
    }

    private void hide() {
        if (hidden) return;
        // Trả alpha thật trước, kẻo lần ẩn này ghi nhớ nhầm alpha 0.
        if (pendingReveal != null) {
            revealNow = true;
            pendingReveal.run();
            revealNow = false;
        }
        hidden = true;
        root.invalidate();
        View container = find("player_container");
        View artwork = find("artwork_container");
        if (container instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) container;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (!holds(child, artwork)) fade(child);
            }
        }
        fade(find("player_action_buttons"));
        fade(shade);
        scrim.animate().alpha(1f).setDuration(380);
    }

    private boolean holds(View parent, View child) {
        for (Object v = child; v instanceof View; v = ((View) v).getParent()) if (v == parent) return true;
        return false;
    }

    // Giữ lại tên bài và nghệ sĩ.
    private void fade(View view) {
        if (view == null || faded.containsKey(view) || view == find("title") || view == find("subtitle")) return;
        faded.put(view, view.getAlpha());
        view.animate().alpha(0f).setDuration(380);
    }

    private void show() {
        hidden = false;
        root.invalidate();
        scrim.animate().alpha(0f).setDuration(220);
        for (Map.Entry<View, Float> e : faded.entrySet()) e.getKey().animate().alpha(e.getValue()).setDuration(220);
        faded.clear();
    }

    private void restoreCover() {
        if (cover != null) cover.setAlpha(coverAlpha);
        cover = null;
    }

    void release() {
        released = true;
        dropHeld();
        if (pendingAfter != null) {
            Runnable open = pendingAfter;
            pendingAfter = null;
            open.run();
        }
        handler.removeCallbacks(this);
        if (hidden) showAfterTitle(); else show();
        restoreCover();
        root.getViewTreeObserver().removeOnPreDrawListener(this);
        if (PlayerGestures.stage == this) PlayerGestures.stage = null;
        root.removeView(layer);
    }
}
