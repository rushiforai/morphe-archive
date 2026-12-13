package e.e.a;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONException;
import org.json.JSONObject;

final class UploaderMenu277 implements Runnable {
    static final int ID = 0x46e5;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORK = Executors.newSingleThreadExecutor();
    private static final AtomicBoolean LOADING = new AtomicBoolean();
    private final WeakReference<Activity> host;
    private final String videoId;

    private UploaderMenu277(Activity host, String videoId) {
        this.host = new WeakReference<>(host);
        this.videoId = videoId;
    }

    static String label(Context context) {
        return PanelUi.tr(context, "投稿者情報", "Uploader information", "投稿者資訊");
    }

    static void add(Menu menu, List<ListActions.Action> actions, Activity host, String videoId) {
        if (host == null || videoId == null || !videoId.matches("(?:sm|nm|so|ss)?[0-9]+")) return;
        if (!MenuOptions119.prefs(host).getBoolean(MenuOptions119.key(ID), true)) return;
        for (ListActions.Action action : actions) if (action.id == ID) return;
        MenuItem item = menu.add(0, ID, 0, label(host));
        actions.add(new ListActions.Action(item, new UploaderMenu277(host, videoId)));
    }

    @Override public void run() {
        Activity activity = host.get();
        if (!usable(activity)) return;
        JSONObject latest = Review181.latest();
        if (latest != null && DetailData.matchesWatch(latest, videoId) && hasUploader(latest)) {
            open(activity, latest);
            return;
        }
        if (!LOADING.compareAndSet(false, true)) return;
        VideoDetails.initializeCookies(activity);
        NetworkTask task = new NetworkTask();
        task.start(WORK, new Load(this, task));
    }

    private static boolean usable(Activity host) {
        return host != null && !host.isFinishing()
                && (Build.VERSION.SDK_INT < 17 || !host.isDestroyed());
    }

    private static boolean valid(JSONObject item, String prefix) {
        return item != null && item.optString("id").matches(prefix + "[0-9]+");
    }

    private static boolean hasUploader(JSONObject data) {
        return valid(data.optJSONObject("channel"), "(?:ch)?") || valid(data.optJSONObject("owner"), "");
    }

    private static void open(Activity activity, JSONObject data) {
        JSONObject channel = data == null ? null : data.optJSONObject("channel");
        JSONObject owner = data == null ? null : data.optJSONObject("owner");
        if (valid(channel, "(?:ch)?")) {
            try {
                String id = channel.optString("id");
                JSONObject target = new JSONObject(channel.toString());
                target.put("id", id.startsWith("ch") ? id : "ch" + id);
                ChannelPage.launch(activity, target);
                return;
            } catch (JSONException invalid) {
                // Fall through to the localized error for invalid metadata.
            }
        } else if (valid(owner, "")) {
            VideoDetails.open(activity, "https://www.nicovideo.jp/user/" + owner.optString("id"));
            return;
        }
        Toast.makeText(activity, PanelUi.tr(activity, "投稿者情報を取得できませんでした",
                "Unable to load uploader information", "無法取得投稿者資訊"), Toast.LENGTH_SHORT).show();
    }

    private static final class Load implements Runnable {
        private final UploaderMenu277 action;
        private final NetworkTask task;
        Load(UploaderMenu277 action, NetworkTask task) {
            this.action = action;
            this.task = task;
        }
        @Override public void run() {
            JSONObject data = null;
            try {
                if (usable(action.host.get())) {
                    String url = "https://www.nicovideo.jp/watch/" + action.videoId + "?responseType=json";
                    JSONObject result = VideoDetails.watchData(VideoDetails.request(url, "GET", true, task));
                    if (DetailData.matchesWatch(result, action.videoId)) data = result;
                }
            } catch (Exception ignored) {
                // The existing metadata request owns the connection and its timeouts.
            } finally {
                LOADING.set(false);
            }
            MAIN.post(new Deliver(action.host, data));
        }
    }

    private static final class Deliver implements Runnable {
        private final WeakReference<Activity> host;
        private final JSONObject data;
        Deliver(WeakReference<Activity> host, JSONObject data) {
            this.host = host;
            this.data = data;
        }
        @Override public void run() {
            Activity activity = host.get();
            if (usable(activity)) open(activity, data);
        }
    }
}
