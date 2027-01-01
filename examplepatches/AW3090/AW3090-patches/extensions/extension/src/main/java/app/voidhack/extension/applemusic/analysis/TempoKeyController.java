package app.voidhack.extension.applemusic.analysis;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.media.MediaDescription;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.LruCache;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import app.voidhack.extension.applemusic.canvas.CanvasController;
import app.voidhack.extension.applemusic.library.AppleLyricsSource;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Dòng tempo và tông ngay dưới nhãn Lossless ở màn hình Now Playing. */
public final class TempoKeyController
        implements Application.ActivityLifecycleCallbacks, Runnable, ViewTreeObserver.OnPreDrawListener {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final TempoKeyController SELF = new TempoKeyController();
    private static final long RETRY_MS = 30_000;

    private final LruCache<String, String> cache = new LruCache<>(200);
    private WeakReference<Activity> activity = new WeakReference<>(null);
    private WeakReference<TextView> label = new WeakReference<>(null);
    private String key = "", text = "";
    private long retryAt;
    private MediaMetadata metadata;
    private MediaController controller;
    private String songTitle = "";
    private boolean titleMatched;
    private View watched;
    private float visibility = 1f;
    /** Đáy nhãn Lossless so với đỉnh cụm điều khiển. */
    private float badgeDrop = -1f;
    private long lastFrame;

    public static boolean enabled(Context context) {
        return preferences(context).getBoolean("show_tempo_key", false);
    }

    public static void setEnabled(Context context, boolean on) {
        preferences(context).edit().putBoolean("show_tempo_key", on).apply();
    }

    private static android.content.SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("voidhack_appearance", Context.MODE_PRIVATE);
    }

    public static String title() {
        return localized("Show tempo and key", "Hiện tempo và tone", "テンポとキーを表示", "템포와 키 표시", "显示速度和调式", "顯示速度和調性");
    }

    public static String summary() {
        return localized("BPM and key below the Lossless badge", "Dòng BPM và tone dưới nhãn Lossless",
                "Losslessバッジの下にBPMとキー", "Lossless 배지 아래에 BPM과 키", "在无损标识下方显示 BPM 和调式", "在無損標籤下方顯示 BPM 和調性");
    }

    private static String localized(String en, String vi, String ja, String ko, String hans, String hant) {
        java.util.Locale locale = java.util.Locale.getDefault();
        switch (locale.getLanguage()) {
            case "vi": return vi;
            case "ja": return ja;
            case "ko": return ko;
            case "zh":
                return "Hant".equals(locale.getScript()) || "TW".equals(locale.getCountry())
                        || "HK".equals(locale.getCountry()) ? hant : hans;
            default: return en;
        }
    }

    public static void init(Application app) {
        app.registerActivityLifecycleCallbacks(SELF);
    }

    /** Gọi ngay sau khi app tạo MediaSession. */
    public static void observe(Context context, MediaSession session) {
        MediaController controller = session.getController();
        controller.registerCallback(new MediaController.Callback() {
            @Override public void onMetadataChanged(MediaMetadata metadata) {
                SELF.controller = controller;
                SELF.onMetadata(metadata);
            }
        }, MAIN);
        MAIN.post(() -> {
            if (controller.getMetadata() == null) return;
            SELF.controller = controller;
            SELF.onMetadata(controller.getMetadata());
        });
    }

    private void onMetadata(MediaMetadata m) {
        if (m == null) return;
        metadata = m;
        String title = m.getString(MediaMetadata.METADATA_KEY_TITLE);
        String artist = m.getString(MediaMetadata.METADATA_KEY_ARTIST);
        if (title == null || artist == null) return;
        String mediaId = m.getString("com.apple.android.music.playback.metadata.METADATA_KEY_MEDIA_ID");
        long duration = m.getLong(MediaMetadata.METADATA_KEY_DURATION);
        // Thời lượng đến sau thì tra lại, vì tìm bài trong thư viện cần thời lượng.
        String next = mediaId + "\n" + title + "\n" + artist + "\n" + (duration > 0);
        if (next.equals(key) && (retryAt == 0 || SystemClock.elapsedRealtime() < retryAt)) return;
        key = next;
        retryAt = 0;
        songTitle = title;
        titleMatched = false;
        String cached = cache.get(cacheKey(mediaId, title, artist));
        text = cached == null ? "" : cached;
        invalidate();
        if (cached != null) {
            prefetchNeighbours();
            return;
        }
        IO.execute(() -> {
            try {
                String found = TempoKeyText.format(
                        AppleLyricsSource.analysis(mediaId, title, artist, duration));
                MAIN.post(() -> {
                    if (!found.isEmpty()) cache.put(cacheKey(mediaId, title, artist), found);
                    if (next.equals(key)) {
                        text = found;
                        invalidate();
                        prefetchNeighbours();
                    }
                });
            } catch (Exception e) {
                android.util.Log.w("TempoKey", "analysis lookup failed", e);
                MAIN.post(() -> {
                    if (next.equals(key)) retryAt = SystemClock.elapsedRealtime() + RETRY_MS;
                });
            }
        });
    }

    private static boolean isCatalogId(String mediaId) {
        return mediaId != null && mediaId.matches("[1-9][0-9]{0,18}");
    }

    private static String cacheKey(String mediaId, String title, String artist) {
        return isCatalogId(mediaId) ? mediaId : title + "\n" + artist;
    }

    // Tải trước bài trước và bài sau để khi vuốt là có chữ ngay.
    private void prefetchNeighbours() {
        if (controller == null) return;
        List<MediaSession.QueueItem> queue = controller.getQueue();
        PlaybackState state = controller.getPlaybackState();
        if (queue == null || state == null) return;
        for (int i = 0; i < queue.size(); i++) {
            if (queue.get(i).getQueueId() != state.getActiveQueueItemId()) continue;
            for (int j : new int[] {i + 1, i - 1}) {
                if (j < 0 || j >= queue.size()) continue;
                MediaDescription song = queue.get(j).getDescription();
                String mediaId = song.getMediaId();
                if (!isCatalogId(mediaId) || cache.get(mediaId) != null) continue;
                IO.execute(() -> {
                    try {
                        String found = TempoKeyText.format(AppleLyricsSource.analysis(mediaId, "", "", 0));
                        if (!found.isEmpty()) cache.put(mediaId, found);
                    } catch (Exception e) {
                        android.util.Log.w("TempoKey", "prefetch failed", e);
                    }
                });
            }
            return;
        }
    }

    // Màn hình Now Playing được tạo/huỷ liên tục nên kiểm tra định kỳ.
    @Override public void run() {
        Activity a = activity.get();
        if (a == null) return;
        if (retryAt != 0 && SystemClock.elapsedRealtime() >= retryAt) onMetadata(metadata);
        View decor = a.getWindow().getDecorView();
        if (watched != decor) {
            unwatch();
            watched = decor;
            decor.getViewTreeObserver().addOnPreDrawListener(this);
        }
        // A quiet screen may never redraw on its own; without this nudge the label can
        // get stuck invisible until something unrelated happens to invalidate the window.
        decor.invalidate();
        MAIN.postDelayed(this, 300);
    }

    // Chạy ngay trước mỗi khung hình nên chữ đi đúng theo tiêu đề khi vuốt hoặc kéo trình phát.
    @Override public boolean onPreDraw() {
        Activity a = activity.get();
        if (a != null) draw(a);
        return true;
    }

    private void unwatch() {
        if (watched != null) watched.getViewTreeObserver().removeOnPreDrawListener(this);
        watched = null;
    }

    private void invalidate() {
        if (watched != null) watched.invalidate();
    }

    private void draw(Activity a) {
        // Không dựa vào ảnh bìa hay tên bài: ở tab lời và danh sách phát chúng không còn hiện.
        View found = find(a, a.getWindow().getDecorView(), "player_root");
        ViewGroup root = found instanceof ViewGroup ? (ViewGroup) found : null;
        // Lyrics and queue pages can add their own copy, so take the one on screen.
        View controls = root == null ? null : shown(root, id(a, "player_controls"));
        TextView view = label.get();

        if (!enabled(a) || controls == null || !controls.isShown() || text.isEmpty()) {
            if (view != null) view.setVisibility(View.INVISIBLE);
            return;
        }
        float d = a.getResources().getDisplayMetrics().density;
        if (view == null || view.getParent() != root) {
            if (view != null && view.getParent() != null) ((ViewGroup) view.getParent()).removeView(view);
            view = new TextView(a);
            view.setTag("voidhack_tempo_key");
            view.setTextSize(13);
            view.setTextColor(0x99FFFFFF);
            view.setShadowLayer(4 * d, 0, d, 0x66000000);
            view.setSingleLine(true);
            view.setIncludeFontPadding(false);
            view.setVisibility(View.INVISIBLE);
            // Luôn vẽ trên trang lời và danh sách phát được thêm vào sau.
            view.setTranslationZ(100 * d);
            root.addView(view, new ViewGroup.LayoutParams(-2, -2));
            label = new WeakReference<>(view);
        }
        View container = find(a, root, "player_container");
        matchFont(view, textIn(container == null ? null : find(a, container, "subtitle")));
        String shown = TempoKeyText.atSpeed(text,
                app.voidhack.extension.applemusic.effects.FxSpeed.current());
        if (!shown.contentEquals(view.getText())) view.setText(shown);

        // Player ẩn khi đang chạy Canvas thì chữ mờ dần rồi tắt.
        float target = CanvasController.isPlayerHidden() ? 0f : 1f;
        long now = SystemClock.uptimeMillis();
        float step = Math.min(now - lastFrame, 32) / 150f;
        lastFrame = now;
        if (visibility != target) {
            visibility = target > visibility ? Math.min(target, visibility + step)
                    : Math.max(target, visibility - step);
            root.postInvalidateOnAnimation();
        }
        // Nằm ngay dưới nhãn Lossless; bài không có nhãn thì giữ đúng chỗ đó.
        // Nhãn trên trình phát là audio_badge_with_text/no_text (audio_badge_container thuộc trang album).
        View badge = find(a, root, "audio_badge_with_text");
        if (badge == null || !badge.isShown()) badge = find(a, root, "audio_badge_no_text");
        boolean badged = badge != null && badge.isShown() && badge.getHeight() > 0;
        View anchor = badged ? badge : controls;
        // Mờ đúng theo cụm điều khiển: Canvas ẩn player thì dòng này ẩn cùng.
        float alpha = visibility;
        for (Object v = anchor; v instanceof View && v != root; v = ((View) v).getParent())
            alpha *= ((View) v).getAlpha();
        view.setAlpha(alpha);
        view.setVisibility(alpha > 0.01f && view.getHeight() > 0 ? View.VISIBLE : View.INVISIBLE);
        if (view.getHeight() == 0) root.postInvalidateOnAnimation();

        int[] at = new int[2], base = new int[2];
        root.getLocationOnScreen(base);
        controls.getLocationOnScreen(at);
        int controlsTop = at[1] - base[1];
        float centerX = at[0] - base[0] + controls.getWidth() / 2f;
        float top = controlsTop + (badgeDrop >= 0 ? badgeDrop : 44 * d);
        if (badged) {
            badge.getLocationOnScreen(at);
            badgeDrop = at[1] + badge.getHeight() - base[1] - controlsTop;
            centerX = at[0] - base[0] + badge.getWidth() / 2f;
            top = controlsTop + badgeDrop;
        }
        view.setTranslationX(centerX - view.getWidth() / 2f - view.getLeft());
        view.setTranslationY(top + 3 * d - view.getTop());
    }

    // Dùng cùng font với dòng tên nghệ sĩ (kể cả khi đã đổi bằng patch Custom font).
    private static void matchFont(TextView view, TextView source) {
        if (source == null) return;
        if (view.getTypeface() != source.getTypeface()) view.setTypeface(source.getTypeface());
        if (view.getLetterSpacing() != source.getLetterSpacing()) view.setLetterSpacing(source.getLetterSpacing());
        view.getPaint().setFakeBoldText(source.getPaint().isFakeBoldText());
        String settings = source.getFontVariationSettings();
        if (settings != null && !settings.equals(view.getFontVariationSettings()))
            view.setFontVariationSettings(settings);
    }

    private static TextView textIn(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = textIn(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    // getIdentifier chậm nên nhớ lại kết quả.
    private static final java.util.Map<String, Integer> IDS = new java.util.HashMap<>();

    private static int id(Activity a, String name) {
        Integer id = IDS.get(name);
        if (id == null) {
            id = a.getResources().getIdentifier(name, "id", a.getPackageName());
            if (id != 0) IDS.put(name, id);
        }
        return id;
    }

    private static View shown(View view, int id) {
        if (id == 0 || !view.isShown()) return null;
        if (view.getId() == id) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = shown(group.getChildAt(i), id);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static View find(Activity a, View in, String name) {
        int id = id(a, name);
        return id == 0 ? null : in.findViewById(id);
    }

    @Override public void onActivityResumed(Activity a) {
        activity = new WeakReference<>(a);
        MAIN.removeCallbacks(this);
        MAIN.post(this);
    }
    @Override public void onActivityPaused(Activity a) { MAIN.removeCallbacks(this); unwatch(); }
    @Override public void onActivityCreated(Activity a, Bundle b) {}
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
    @Override public void onActivityDestroyed(Activity a) {}
}
