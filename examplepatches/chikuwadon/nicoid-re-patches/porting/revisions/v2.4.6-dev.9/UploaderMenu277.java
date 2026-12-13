package e.e.a;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.UUID;
import org.json.JSONException;
import org.json.JSONObject;

final class UploaderMenu277 implements Runnable {
    static final int ID = 0x46e5;
    private static final int VIDEO_INFORMATION = 6;
    private static final String INFO = "com.sauzask.nicoid.NicoidVideoInfoActivity";
    private static final String TOKEN = "nicoid_re_open_uploader";
    private static String pendingToken, pendingVideo;
    private static long expires;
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

    static void placeAfterDetails(List<ListActions.Action> actions) {
        int information = -1;
        int uploader = -1;
        for (int i = 0; i < actions.size(); i++) {
            int id = actions.get(i).id;
            if (id == VIDEO_INFORMATION) information = i;
            if (id == ID) uploader = i;
        }
        placeAfter(actions, information, uploader);
    }

    static void placeInOrder(List<Integer> ids) {
        placeAfter(ids, ids.indexOf(VIDEO_INFORMATION), ids.indexOf(ID));
    }

    private static <T> void placeAfter(List<T> entries, int information, int uploader) {
        if (information < 0 || uploader < 0 || uploader == information + 1) return;
        T entry = entries.remove(uploader);
        entries.add(uploader < information ? information : information + 1, entry);
    }

    @Override public void run() {
        Activity activity = host.get();
        if (!usable(activity)) return;
        JSONObject latest = Review181.latest();
        if (latest != null && DetailData.matchesWatch(latest, videoId)
                && openMetadata(activity, latest.optJSONObject("channel"), latest.optJSONObject("owner"))) return;

        // Use the same video-information loader as the normal menu entry.
        pendingToken = UUID.randomUUID().toString();
        pendingVideo = videoId;
        expires = SystemClock.elapsedRealtime() + 120000L;
        Intent info = new Intent(Intent.ACTION_VIEW, Uri.parse(watchUrl(videoId)))
                .setClassName(activity, INFO).putExtra(TOKEN, pendingToken);
        try {
            activity.startActivity(info);
        } catch (android.content.ActivityNotFoundException unavailable) {
            pendingToken = null;
            pendingVideo = null;
            unavailable(activity);
        }
    }

    private static String watchUrl(String id) {
        return "https://www.nicovideo.jp/watch/" + id;
    }

    static void onDetails(Object fragment, View root) {
        if (root == null || fragment == null || pendingToken == null
                || SystemClock.elapsedRealtime() > expires) return;
        Object object = readField(fragment, "b0");
        if (!(object instanceof Activity)) return;
        Activity activity = (Activity) object;
        if (!INFO.equals(activity.getClass().getName())) return;
        Intent intent = activity.getIntent();
        if (intent == null || !watchUrl(pendingVideo).equals(intent.getDataString())
                || !pendingToken.equals(intent.getStringExtra(TOKEN))) return;
        Object data = readField(fragment, "i0");
        if (!(data instanceof Bundle)) return;
        pendingToken = null;
        pendingVideo = null;
        intent.removeExtra(TOKEN);
        root.post(new Deliver(activity, (Bundle) data));
    }

    private static Object readField(Object source, String key) {
        try {
            return Review181.field(source, key);
        } catch (Exception unavailable) {
            return null;
        }
    }

    private static boolean usable(Activity host) {
        return host != null && !host.isFinishing()
                && (Build.VERSION.SDK_INT < 17 || !host.isDestroyed());
    }

    private static boolean openMetadata(Activity activity, JSONObject channel, JSONObject owner) {
        String channelId = channel == null ? "" : channel.optString("id");
        if (channelId.matches("(?:ch)?[0-9]+")) return openChannel(activity, channelId, channel);
        return owner != null && openUser(activity, owner.optString("id"));
    }

    private static boolean openChannel(Activity activity, String id, JSONObject data) {
        try {
            JSONObject target = data == null ? new JSONObject() : new JSONObject(data.toString());
            target.put("id", id.startsWith("ch") ? id : "ch" + id);
            ChannelPage.launch(activity, target);
            return true;
        } catch (JSONException invalid) {
            return false;
        }
    }

    private static boolean openUser(Activity activity, String id) {
        if (id == null || !id.matches("[0-9]+")) return false;
        VideoDetails.open(activity, "https://www.nicovideo.jp/user/" + id);
        return true;
    }

    private static JSONObject object(Bundle data, String key) {
        String raw = data.getString(key);
        try {
            return raw == null ? null : new JSONObject(raw);
        } catch (JSONException invalid) {
            return null;
        }
    }

    private static boolean openBundle(Activity host, Bundle data) {
        if (openMetadata(host, object(data, "details_channel"), object(data, "details_owner"))) return true;
        if (openUser(host, data.getString("videoUserId"))) return true;
        String channelUrl = data.getString("channelVideoURL");
        if (channelUrl == null) return false;
        Uri uri = Uri.parse(channelUrl);
        if (!"ch.nicovideo.jp".equals(uri.getHost()) && !"www.nicovideo.jp".equals(uri.getHost())) return false;
        List<String> parts = uri.getPathSegments();
        int index = !parts.isEmpty() && "channel".equals(parts.get(0)) ? 1 : 0;
        if (parts.size() <= index) return false;
        String id = parts.get(index);
        return id.matches("ch[0-9]+") && openChannel(host, id, null);
    }

    private static void unavailable(Activity host) {
        Toast.makeText(host, PanelUi.tr(host, "投稿者情報を取得できませんでした",
                "Unable to load uploader information", "無法取得投稿者資訊"), Toast.LENGTH_SHORT).show();
    }

    private static final class Deliver implements Runnable {
        private final WeakReference<Activity> host;
        private final Bundle data;

        Deliver(Activity host, Bundle data) {
            this.host = new WeakReference<>(host);
            this.data = data;
        }

        @Override public void run() {
            Activity activity = host.get();
            if (!usable(activity)) return;
            if (openBundle(activity, data)) activity.finish();
            else unavailable(activity);
        }
    }
}
