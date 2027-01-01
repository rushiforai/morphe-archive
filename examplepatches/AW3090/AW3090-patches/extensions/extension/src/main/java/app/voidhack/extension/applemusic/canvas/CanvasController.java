package app.voidhack.extension.applemusic.canvas;

import app.voidhack.extension.applemusic.library.PatchSettings;
import android.app.Activity;
import android.app.Application;
import android.media.MediaDescription;
import android.media.MediaMetadata;
import android.media.session.PlaybackState;
import java.util.List;
import android.media.session.MediaSession;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class CanvasController implements Application.ActivityLifecycleCallbacks, Runnable {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final CanvasController SELF = new CanvasController();

    private WeakReference<Activity> activity = new WeakReference<>(null);
    private String key = "", url;
    private CanvasStage stage;
    private boolean synced, retried, skippedForSaver;
    private static final ExecutorService ART = Executors.newSingleThreadExecutor();
    private static final ExecutorService PREFETCH = Executors.newSingleThreadExecutor();
    private String title, artist, mediaId;
    private long duration;

    public static void init(Application app) {
        app.registerActivityLifecycleCallbacks(SELF);
    }

    /** Player đang ẩn để xem Canvas. */
    public static boolean isPlayerHidden() {
        return PlayerGestures.stage != null && PlayerGestures.stage.isHidden();
    }

    /** Thay cho mọi lời gọi MediaSession.setMetadata của app. */
    public static void setMetadata(MediaSession session, MediaMetadata m) {
        session.setMetadata(m);
        if (m == null) return;
        PlayerGestures.session = new WeakReference<>(session);
        String title = m.getString(MediaMetadata.METADATA_KEY_TITLE);
        String artist = m.getString(MediaMetadata.METADATA_KEY_ARTIST);
        if (title == null || artist == null) return;
        String mediaId = m.getString("com.apple.android.music.playback.metadata.METADATA_KEY_MEDIA_ID");
        MAIN.post(() -> SELF.onTrack(mediaId, title, artist, m.getLong(MediaMetadata.METADATA_KEY_DURATION)));
    }

    private void onTrack(String mediaId, String title, String artist, long durationMs) {
        this.mediaId = mediaId;
        this.title = title;
        this.artist = artist;
        duration = durationMs;
        String k = title + "\n" + artist;
        if (k.equals(key)) return;
        key = k;
        url = null;
        remove();
        // Only the gestures patch is applied: keep the media session, load nothing from Canvas.
        if (!PatchSettings.hasCanvas()) return;
        Activity a = activity.get();
        if (a == null) { key = ""; return; }
        Lyrics.load(a, mediaId, title, artist, durationMs);
        android.content.Context app = a.getApplicationContext();
        // Animated art của Apple Music được ưu tiên: có thì không tìm Canvas, trình phát không tự ẩn.
        ART.execute(() -> {
            if (!k.equals(key)) return;
            boolean apple = AppleArt.has(app, mediaId, title, artist, durationMs);
            MAIN.post(() -> {
                if (!apple && k.equals(key) && CanvasSettings.preferences(a).getBoolean("enabled", true))
                    findCanvas(k, title, artist, durationMs);
            });
        });
    }

    private boolean foreignMotion;

    /**
     * Album của bài đang phát không có ảnh động, nên ảnh động đang hiện là của playlist.
     * Trong lúc chưa biết thì giữ nguyên quyết định của bài trước để khỏi chớp.
     */
    static boolean blocksForeignMotion(android.content.Context c) {
        if (!PatchSettings.hasCanvas() || SELF.title == null) return false;
        int known = AppleArt.known(c, SELF.title, SELF.artist);
        if (known != 0) SELF.foreignMotion = known < 0;
        return SELF.foreignMotion;
    }

    private void findCanvas(String k, String title, String artist, long durationMs) {
        Activity a = activity.get();
        if (a == null) { key = ""; return; }
        // Đang tiết kiệm pin thì không tra mạng; hết chế độ đó sẽ tra lại.
        skippedForSaver = CanvasSettings.pausedBySaver(a);
        if (skippedForSaver) return;
        // Đã lưu thì phát ngay, không cần mạng hay đăng nhập.
        if (CanvasSettings.preferences(a).getBoolean("enabled", true)) {
            url = CanvasCache.get(a, title, artist);
            if (url != null) {
                showNow();
                return;
            }
        }
        android.content.SharedPreferences p = CanvasSettings.preferences(a);
        if (p.getBoolean("wifi_only", true) && onMeteredNetwork(a)) {
            key = "";
            return;
        }
        SpotifyToken.get(a, false, token -> IO.execute(() -> {
            // Đã chuyển sang bài khác trong lúc chờ thì bỏ qua.
            if (!k.equals(key)) return;
            // Mỗi lần mở app tự tải bù một lượt cho nhạc đã tải, chỉ khi dùng Wi-Fi.
            if (!synced && p.getBoolean("offline", true) && p.getBoolean("auto_sync", true)
                    && !onMeteredNetwork(a)) {
                synced = true;
                CanvasSync.start(a, token, false);
            }
            try {
                String found = SpotifyCanvasClient.find(token, title, artist, durationMs);
                if (found != null && p.getBoolean("offline", true)) saveQuietly(a, title, artist, found);
                MAIN.post(() -> {
                    if (!k.equals(key)) return;
                    url = found;
                    retried = false;
                    showNow();
                    prefetchNext(token);
                    Activity now = activity.get();
                    if (now != null) toast(CanvasText.get(now, found == null ? "missing" : "found"));
                });
            } catch (Exception e) {
                android.util.Log.w("Canvas", "lookup failed", e);
                MAIN.post(() -> {
                    // Token đã lưu bị Spotify từ chối thì lấy token mới, thử lại một lần.
                    if (!retried && String.valueOf(e.getMessage()).contains("HTTP 401")) {
                        retried = true;
                        SpotifyToken.clear();
                        reload();
                        return;
                    }
                    Activity now = activity.get();
                    if (now != null) toast(CanvasText.get(now, "error") + e.getMessage());
                });
            }
        }));
    }

    private void showNow() {
        if (activity.get() == null) return;
        MAIN.removeCallbacks(this);
        MAIN.post(this);
    }

    // Lưu sẵn Canvas của bài kế tiếp nếu Apple Music công bố hàng đợi.
    private void prefetchNext(String token) {
        Activity a = activity.get();
        MediaSession session = PlayerGestures.session.get();
        if (a == null || session == null || CanvasSettings.pausedBySaver(a) || !CanvasSettings.preferences(a).getBoolean("offline", true)
                || onMeteredNetwork(a)) return;
        List<MediaSession.QueueItem> queue = session.getController().getQueue();
        PlaybackState state = session.getController().getPlaybackState();
        if (queue == null || state == null) return;
        for (int i = 0; i + 1 < queue.size(); i++) {
            if (queue.get(i).getQueueId() != state.getActiveQueueItemId()) continue;
            MediaDescription next = queue.get(i + 1).getDescription();
            if (next.getTitle() == null || next.getSubtitle() == null) return;
            android.content.Context app = a.getApplicationContext();
            PREFETCH.execute(() -> {
                try {
                    String name = next.getTitle().toString(), by = next.getSubtitle().toString();
                    if (!AppleArt.has(app, next.getMediaId(), name, by, 0))
                        CanvasCache.fetch(app, token, name, by, 0);
                } catch (Exception e) {
                    android.util.Log.w("Canvas", "prefetch failed", e);
                }
            });
            return;
        }
    }

    // Kiểm tra định kỳ vì màn hình Now Playing được tạo/huỷ liên tục.
    @Override public void run() {
        Activity a = activity.get();
        if (a == null) return;
        // Vừa vuốt chuyển bài: giữ Canvas cũ tới khi bài mới phát, chưa dựng trình giải mã mới.
        if (PlayerGestures.holdCanvas) {
            MAIN.postDelayed(this, 100);
            return;
        }
        int id = Ids.of(a, "artwork_container");
        View host = id == 0 ? null : a.findViewById(id);
        ViewGroup root = playerRoot(a, host);
        boolean saver = CanvasSettings.pausedBySaver(a);
        if (skippedForSaver && !saver) {
            skippedForSaver = false;
            reload();
            return;
        }
        boolean allowed = !CanvasStage.isWide(a)
            || CanvasSettings.preferences(a).getBoolean("wide_canvas", false);
        if (url != null && allowed && !saver && CanvasSettings.preferences(a).getBoolean("enabled", true)) {
            if (root != null && (stage == null || stage.root != root || !stage.url.equals(url))) {
                remove();
                stage = new CanvasStage(a, root, url);
            }
        } else remove();
        MAIN.postDelayed(this, 300);
    }

    /** Tra lại bài hiện tại sau khi đổi cài đặt hoặc tài khoản. */
    static void reload() {
        SELF.key = "";
        SELF.url = null;
        SELF.remove();
        if (SELF.title != null) SELF.onTrack(SELF.mediaId, SELF.title, SELF.artist, SELF.duration);
    }

    private static void saveQuietly(Activity a, String title, String artist, String found) {
        new Thread(() -> {
            try {
                CanvasCache.save(a, title, artist, found);
            } catch (java.io.IOException e) {
                android.util.Log.w("Canvas", "save failed", e);
            }
        }).start();
    }

    private static boolean onMeteredNetwork(Activity a) {
        android.net.ConnectivityManager network =
            (android.net.ConnectivityManager) a.getSystemService(android.content.Context.CONNECTIVITY_SERVICE);
        return network.isActiveNetworkMetered();
    }

    private void toast(String text) {
        Activity a = activity.get();
        if (a != null && CanvasSettings.preferences(a).getBoolean("toasts", false)) android.widget.Toast.makeText(a, text, android.widget.Toast.LENGTH_LONG).show();
    }

    private void remove() {
        if (stage != null) stage.release();
        stage = null;
    }

    private static ViewGroup playerRoot(Activity a, View from) {
        int id = Ids.of(a, "player_root");
        for (Object v = from; id != 0 && v instanceof View; v = ((View) v).getParent())
            if (((View) v).getId() == id && v instanceof ViewGroup) return (ViewGroup) v;
        return null;
    }

    @Override public void onActivityResumed(Activity a) {
        activity = new WeakReference<>(a);
        PlayerGestures.install(a);
        MAIN.removeCallbacks(this);
        MAIN.post(this);
    }
    @Override public void onActivityPaused(Activity a) { MAIN.removeCallbacks(this); remove(); }
    @Override public void onActivityCreated(Activity a, Bundle b) {}
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
    @Override public void onActivityDestroyed(Activity a) {}
}
