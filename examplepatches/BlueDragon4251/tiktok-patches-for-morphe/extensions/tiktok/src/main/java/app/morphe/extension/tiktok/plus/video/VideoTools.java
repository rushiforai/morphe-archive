package app.morphe.extension.tiktok.plus.video;

import android.app.Activity;
import app.morphe.extension.tiktok.plus.ToolDialog;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.tiktok.plus.BlueTools;
import app.morphe.extension.tiktok.settings.preference.SettingsUi;

/** Video-only controls. Opening the transcript is the only route to a track request. */
@SuppressWarnings("unused")
public final class VideoTools {
    private static final SeriesIndex SERIES = new SeriesIndex();
    private static final AtomicInteger SESSION = new AtomicInteger();
    private static volatile WeakReference<Object> panel = new WeakReference<>(null);
    private static volatile WeakReference<Object> current = new WeakReference<>(null);
    private static volatile SeriesIndex.Post selected;
    private static volatile String aid = "";
    private static volatile Transcript transcript;
    private static volatile Thread download;

    private VideoTools() { }

    public static void onPanel(Object value) {
        if (panel.get() != value) panel = new WeakReference<>(value);
    }

    /** Called with the active post, never with an item being prefetched. */
    public static void onVideo(Object aweme) {
        try {
            if (aweme == null) return;
            boolean series = BlueTools.enabled("series");
            if (!series && !BlueTools.enabled("search")) return;
            String next = Model.string(aweme, "aid");
            if (current.get() == aweme && next.equals(aid)) return;
            if (!next.equals(aid)) {
                cancel();
                aid = next;
                transcript = null;
            }
            current = new WeakReference<>(aweme);
            selected = series ? SERIES.remember(aweme) : null;
        } catch (RuntimeException | LinkageError unavailable) {
            selected = null;
        }
    }

    public static void onBatch(Object items) {
        if (!(items instanceof List)) return;
        try {
            if (!BlueTools.enabled("series")) return;
            List<?> list = (List<?>) items;
            for (int i = 0; i < Math.min(list.size(), 128); i++) {
                Object post = list.get(i);
                // Following returns FollowFeed rows, while normal feed batches contain Aweme directly.
                if (post != null && Model.read(post, "aid") == null) {
                    post = Model.read(post, "aweme", "mAweme", "awemeValue");
                }
                if (post != null) SERIES.remember(post);
            }
        } catch (RuntimeException | LinkageError unavailable) {
            // An adapter rebinding its live list must not affect TikTok pagination.
        }
    }

    public static int partNumber() {
        SeriesIndex.Post post = selected;
        return post == null ? 0 : post.number;
    }

    public static int relatedParts() { return SERIES.find(selected).size(); }

    public static void settingsChanged(boolean searchChanged, boolean seriesChanged) {
        if (!BlueTools.enabled("search") && !BlueTools.enabled("series")) {
            clear(null);
            return;
        }
        if (searchChanged) {
            cancel();
            transcript = null;
        }
        if (seriesChanged) {
            SERIES.clear();
            selected = null;
            // Force the next panel sync to index this same post, keeping its caption session.
            if (BlueTools.enabled("series")) current.clear();
        }
    }

    public static void clear(Context ignored) {
        disable();
        SERIES.clear();
    }

    public static void disable() {
        cancel();
        panel = new WeakReference<>(null);
        current = new WeakReference<>(null);
        aid = "";
        transcript = null;
        selected = null;
    }

    private static void cancel() {
        SESSION.incrementAndGet();
        Thread task = download;
        if (task != null) task.interrupt();
        download = null;
    }

    private static boolean active(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private static void notice(Activity activity, String message) {
        if (active(activity)) Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
    }

    private static void show(AlertDialog dialog) {
        dialog.show();
        ToolDialog.style(dialog);
    }

    private static Object activePost() {
        Object host = panel.get();
        if (!BlueTools.ownsPlayer(host)) return null;
        Object post = PlaybackBridge.post(host);
        return BlueTools.currentVideo().equals(Model.string(post, "aid")) ? post : null;
    }

    public static void openSeries(Activity activity) {
        if (!active(activity) || !BlueTools.enabled("series")) return;
        Object aweme = activePost();
        SeriesIndex.Post post = aweme == null ? null : SERIES.remember(aweme);
        if (post == null) {
            notice(activity, "No numbered part or playlist episode found on this public post.");
            return;
        }
        List<SeriesIndex.Post> parts = SERIES.find(post);
        String[] entries = new String[parts.size()];
        for (int i = 0; i < parts.size(); i++) {
            SeriesIndex.Post item = parts.get(i);
            String hint = item.number == post.number - 1 ? "Previous · "
                    : item.number == post.number + 1 ? "Next · " : "";
            entries[i] = hint + "Part " + item.number + "\n" + item.title;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle("@" + post.handle + " · Part " + post.number)
                .setNeutralButton("Open profile", (dialog, which) ->
                        openInApp(activity, "https://www.tiktok.com/@" + post.handle))
                .setNegativeButton(android.R.string.cancel, null);
        if (parts.isEmpty()) {
            builder.setMessage("No matching parts loaded yet. Browse this creator’s posts and check again. "
                    + "Only public posts loaded during this session are compared.");
        } else {
            builder.setItems(entries, (dialog, which) -> openInApp(activity, parts.get(which).link()));
        }
        show(builder.create());
    }

    private static void openInApp(Activity activity, String url) {
        if (!active(activity) || !BlueTools.enabled("series")) return;
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .setPackage(activity.getPackageName()));
        } catch (RuntimeException unavailable) {
            notice(activity, "TikTok could not open this link.");
        }
    }

    public static void openSearch(Activity activity) {
        if (!active(activity) || !BlueTools.enabled("search")) return;
        Object aweme = activePost();
        String id = Model.string(aweme, "aid");
        if (id.isEmpty() || PlaybackBridge.player(panel.get(), id) == null) {
            notice(activity, "Start a video in the feed before searching its captions.");
            return;
        }
        onVideo(aweme);
        cancel();
        Transcript data = transcript;
        if (data == null) data = CaptionTrack.embedded(aweme);
        if (!data.empty()) {
            showSearch(activity, id, data);
            return;
        }
        List<CaptionTrack> tracks = CaptionTrack.tracks(aweme);
        if (tracks.isEmpty()) {
            notice(activity, "This video has no supported timed subtitle track.");
            return;
        }
        String[] choices = new String[tracks.size()];
        for (int i = 0; i < choices.length; i++) choices[i] = tracks.get(i).language;
        show(new AlertDialog.Builder(activity)
                .setTitle("Load subtitles from TikTok")
                .setItems(choices, (dialog, which) -> load(activity, id, tracks.get(which)))
                .setNegativeButton(android.R.string.cancel, null).create());
    }

    private static void load(Activity a, String id, CaptionTrack track) {
        if (!active(a) || !BlueTools.enabled("search") || !id.equals(aid)) return;
        cancel();
        int request = SESSION.get();
        AlertDialog progress = new AlertDialog.Builder(a).setMessage("Loading subtitles…")
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> cancel())
                .setOnCancelListener(dialog -> cancel()).create();
        show(progress);
        Thread task = new Thread(() -> {
            Transcript result;
            try {
                result = track.load();
            } catch (IOException | RuntimeException | LinkageError ignored) {
                result = null;
            }
            Transcript loaded = result;
            a.runOnUiThread(() -> {
                if (!active(a) || !progress.isShowing()) return;
                progress.dismiss();
                if (request != SESSION.get() || !BlueTools.enabled("search") || !id.equals(aid)) return;
                download = null;
                if (loaded == null || loaded.empty()) {
                    notice(a, "Timed subtitles unavailable. Try another track.");
                    return;
                }
                transcript = loaded;
                showSearch(a, id, loaded);
            });
        }, "BlueIT caption reader");
        download = task;
        task.start();
    }

    private static void showSearch(Activity activity, String id, Transcript data) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int padding = SettingsUi.dp(activity, 16);
        box.setPadding(padding, 0, padding, 0);
        EditText query = new EditText(activity);
        query.setHint("Search words in subtitles");
        query.setSingleLine(true);
        query.setSaveEnabled(false);
        query.setFilters(new InputFilter[] { new InputFilter.LengthFilter(120) });
        SettingsUi.styleEditText(query);
        box.addView(query);
        CheckBox replay = new CheckBox(activity);
        replay.setText("Replay the matching line once");
        SettingsUi.styleCheckBox(replay);
        box.addView(replay);
        TextView empty = new TextView(activity);
        empty.setText("No matching subtitle lines.");
        box.addView(empty);
        ListView list = new ListView(activity);
        list.setEmptyView(empty);
        List<Transcript.Cue> rows = new ArrayList<>(data.find(""));
        ArrayAdapter<Transcript.Cue> adapter = new ArrayAdapter<Transcript.Cue>(activity,
                android.R.layout.simple_list_item_1, rows) {
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                TextView line = (TextView) super.getView(position, recycled, parent);
                line.setSingleLine(false);
                line.setTextColor(SettingsUi.textPrimary());
                line.setPadding(0, padding / 2, 0, padding / 2);
                return line;
            }
        };
        list.setAdapter(adapter);
        box.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.min(SettingsUi.dp(activity, 350), activity.getResources().getDisplayMetrics().heightPixels / 2)));
        AlertDialog.Builder builder = new AlertDialog.Builder(activity).setTitle("Search in video")
                .setView(box).setNegativeButton(android.R.string.cancel, null);
        if (data == transcript && CaptionTrack.tracks(current.get()).size() > 1) {
            builder.setNeutralButton("Other languages", (d, which) -> {
                if (!id.equals(aid)) return;
                transcript = null;
                openSearch(activity);
            });
        }
        AlertDialog dialog = builder.create();
        query.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                rows.clear();
                rows.addAll(data.find(s.toString()));
                adapter.notifyDataSetChanged();
                list.setSelection(0);
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        list.setOnItemClickListener((parent, view, position, item) -> {
            if (position < 0 || position >= rows.size()) return;
            Transcript.Cue cue = rows.get(position);
            dialog.dismiss();
            jump(activity, id, cue, replay.isChecked());
        });
        show(dialog);
    }

    private static void jump(Activity activity, String id, Transcript.Cue cue, boolean replay) {
        if (!BlueTools.enabled("search")) return;
        cancel();
        Object player = id.equals(BlueTools.currentVideo()) && BlueTools.ownsPlayer(panel.get())
                ? PlaybackBridge.player(panel.get(), id) : null;
        if (player == null || !PlaybackBridge.seek(player, cue.jumpTo())) {
            notice(activity, "The video changed or does not support seeking.");
            return;
        }
        if (!replay) return;
        int session = SESSION.get();
        Handler handler = new Handler(Looper.getMainLooper());
        PlaybackBridge.Replay once = new PlaybackBridge.Replay(cue);
        long started = SystemClock.uptimeMillis();
        long deadline = started + Math.min(60_000L, cue.end - cue.jumpTo() + 15_000L);
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                if (session != SESSION.get() || !active(activity) || !activity.hasWindowFocus()
                        || !BlueTools.enabled("search") || SystemClock.uptimeMillis() >= deadline
                        || !id.equals(BlueTools.currentVideo()) || !BlueTools.ownsPlayer(panel.get())
                        || player != PlaybackBridge.player(panel.get(), id)) return;
                if (once.due(Model.number(player, "currentPosition"), SystemClock.uptimeMillis() - started)) {
                    PlaybackBridge.seek(player, cue.start);
                } else if (!once.finished()) {
                    handler.postDelayed(this, 120L);
                }
            }
        }, 200L);
    }
}
