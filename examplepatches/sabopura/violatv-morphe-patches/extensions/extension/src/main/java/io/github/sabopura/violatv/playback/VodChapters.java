package io.github.sabopura.violatv.playback;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.ScreenDialogs;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D13. Twitch marks in each video where the broadcaster changed game or category (its chapters), which
 * the Android app never shows. While the switch is on, the player's settings of a video get a Chapters row: the
 * chapters with their start times, the one playing checked, and a tap on one jumps there. They are asked for
 * when the row is tapped, so videos only previewed in a feed cost nothing, and a video found to have none
 * gets no row again.
 */
final class VodChapters {
    private static final int FEATURE = Features.PLAYBACK_VOD_CHAPTERS;
    static final String QUERY = "query($id: ID!) { video(id: $id) { moments(first: 100, momentRequestType: VIDEO_CHAPTER_MARKERS) "
            + "{ edges { node { positionMilliseconds description details { ... on GameChangeMomentDetails { game { displayName } } } } } } } }";
    private static final int KEPT = 16;
    /** The chapters of the videos asked for, by video id, the oldest let go first. */
    static final Map<String, List<Chapter>> KNOWN = Collections.synchronizedMap(new LinkedHashMap<String, List<Chapter>>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, List<Chapter>> eldest) {
            return size() > KEPT;
        }
    });

    static final class Chapter {
        final int startMillis;
        final String name;

        Chapter(int startMillis, String name) {
            this.startMillis = startMillis;
            this.name = name;
        }
    }

    private VodChapters() {
    }

    /** Whether the settings sheet gets the row: on, for a video on screen not known to have no chapters. */
    static boolean shown() {
        try {
            if (!on()) return false;
            String id = videoOnScreen();
            List<Chapter> known = id == null ? null : KNOWN.get(id);
            return id != null && (known == null || !known.isEmpty());
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    static String label() {
        return Notice.text("Chapters", "チャプター");
    }

    /** The row's tap: the list of the video's chapters, asked for once. */
    static void choose() {
        try {
            Object player = OnScreen.presenter();
            View shown = OnScreen.view();
            String id = videoOnScreen();
            if (player == null || shown == null || id == null) return;
            Context context = shown.getContext();
            List<Chapter> known = KNOWN.get(id);
            if (known != null) {
                show(context, player, known);
                return;
            }
            Gql.ask(FEATURE, QUERY, "id", id, VodChapters::read, chapters -> {
                KNOWN.put(id, chapters);
                if (waiting(player, id, context)) show(context, player, chapters);
            }, () -> {
                if (waiting(player, id, context)) Notice.show(context, "Couldn't load the chapters", "チャプターを読み込めませんでした");
            });
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Whether the viewer still waits for the chapters of video [id] asked for from [player]: a slow answer, or a failure,
     * may come after the video was closed or another opened, the screen finishing or gone to picture in picture, or the
     * switch turned off. The list or the note shows only over its own video on a screen still there (QA 1.1.0, R1-7 and
     * Q6-V9): a dialog on a finished screen throws, and the throw turned the chapters off.
     */
    static boolean waiting(Object player, String id, Context context) {
        if (!on() || OnScreen.presenter() != player || !id.equals(videoOnScreen())) return false;
        Activity screen = Landscape.activityOf(context);
        return screen != null && !screen.isFinishing() && !screen.isDestroyed() && !screen.isInPictureInPictureMode();
    }

    /** The id of the video on screen, or null: no player on screen, or a live stream's or a clip's. */
    static String videoOnScreen() {
        Object player = OnScreen.presenter();
        if (player == null) return null;
        try {
            Object video = videoOf(player);
            return video == null ? null : plainId(idOf(video));
        } catch (ClassCastException notAVideo) {
            return null;
        }
    }

    /** GQL's id of a video: Twitch's video model may hold it as "v" and the number, which GQL doesn't know. */
    static String plainId(String id) {
        return id != null && id.matches("v\\d+") ? id.substring(1) : id;
    }

    static void show(Context context, Object player, List<Chapter> chapters) {
        if (chapters.isEmpty()) {
            Notice.show(context, "This video has no chapters", "この動画にはチャプターがありません");
            return;
        }
        String[] labels = new String[chapters.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = time(chapters.get(i).startMillis) + "   " + chapters.get(i).name;
        ScreenDialogs.keep(new AlertDialog.Builder(context)
                .setTitle(label())
                .setSingleChoiceItems(labels, playing(chapters, position(player)), (dialog, which) -> {
                    dialog.dismiss();
                    seek(player, chapters.get(which).startMillis);
                })
                .show(), FEATURE);
    }

    /** The chapters in GQL's answer, in order; null when the answer has no video. */
    static List<Chapter> read(JSONObject data) {
        JSONObject video = data.optJSONObject("video");
        if (video == null) return null;
        JSONObject moments = video.optJSONObject("moments");
        JSONArray edges = moments == null ? null : moments.optJSONArray("edges");
        List<Chapter> chapters = new ArrayList<>();
        for (int i = 0; edges != null && i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node == null) continue;
            String name = node.optString("description");
            if (name.isEmpty()) name = game(node);
            if (name.isEmpty()) name = label();
            chapters.add(new Chapter(node.optInt("positionMilliseconds"), name));
        }
        chapters.sort(Comparator.comparingInt(chapter -> chapter.startMillis));
        return chapters;
    }

    private static String game(JSONObject node) {
        JSONObject details = node.optJSONObject("details");
        JSONObject game = details == null ? null : details.optJSONObject("game");
        return game == null ? "" : game.optString("displayName");
    }

    /** The video's position in milliseconds, or -1 while its player can't tell. */
    static long position(Object player) {
        Object media = OnScreen.media(player);
        return media == null ? -1 : positionOf(media);
    }

    /** The chapter [position] is in, or -1 (none checked). */
    static int playing(List<Chapter> chapters, long position) {
        int playing = -1;
        for (int i = 0; position >= 0 && i < chapters.size() && chapters.get(i).startMillis <= position; i++) playing = i;
        return playing;
    }

    /** 1:02:03 for an hour and more, 2:03 below. */
    static String time(int millis) {
        int seconds = Math.max(0, millis / 1000);
        int hours = seconds / 3600;
        int minutes = seconds / 60 % 60;
        return hours > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds % 60)
                : String.format(Locale.ROOT, "%d:%02d", minutes, seconds % 60);
    }

    static void seek(Object player, int millis) {
        try {
            seekTo(player, millis);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of a video presenter's video (a cast that fails for another presenter). */
    static Object videoOf(Object presenter) {
        return null;
    }

    /** A bridge: the patch fills this with VodModel.getId(). */
    static String idOf(Object video) {
        return null;
    }

    /** A bridge: the patch fills this with the video presenter's seekTo(milliseconds). */
    static void seekTo(Object presenter, int millis) {
    }

    /** A bridge: the patch fills this with the IVS player's getPosition(), in milliseconds. */
    static long positionOf(Object media) {
        return 0;
    }
}
