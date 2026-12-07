package io.github.sabopura.violatv.watch;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

import io.github.sabopura.violatv.ads.StitchedAds;

/**
 * Feature H7 (the morning digest of last night). Once a morning (5:00 to 12:00), while the phone charges on Wi-Fi,
 * each listed channel's last night (from 18:00 the day before) is asked of Twitch's public GQL without the account:
 * its streams that ran in that time (when, how long, the games in their order, from Twitch's chapters) and its three
 * most watched clips of the last day. The clips' pictures are fetched once, small (320x180, from Twitch's image host
 * only, without following a redirect, a minute for all of them), into a folder of their own in the app's cache, which
 * takes the last digest's place once the new digest is kept: a run that stops halfway leaves the last card whole.
 * The digest is one card (DigestActivity) and one quiet notification that opens it; with nobody streaming, only the
 * card changes.
 */
public final class Digest {
    static final String QUERY = "query($login:String!){user(login:$login){login displayName stream{createdAt game{displayName}} "
            + "videos(first:5,type:ARCHIVE,sort:TIME){edges{node{createdAt lengthSeconds game{displayName} "
            + "moments(momentRequestType:VIDEO_CHAPTER_MARKERS){edges{node{details{... on GameChangeMomentDetails{game{displayName}}}}}}}}} "
            + "clips(first:3,criteria:{period:LAST_DAY,sort:VIEWS_DESC}){edges{node{slug title viewCount durationSeconds thumbnailURL}}}}}";
    /** About 2.5 kilobytes a channel. */
    static final int MOST_BYTES = 128 * 1024;
    /** A 320x180 picture is about 24 kilobytes. */
    static final int PICTURE_BYTES = 256 * 1024;
    public static final int CLIPS = 3;
    static final int GAMES = 6;
    public static final String KEY = "digest";
    static final String MADE = "digest.made";
    public static final String FOLDER = "violatv_digest";
    /** Where a digest's pictures come before it is kept. */
    static final String COMING = "violatv_digest.new";
    /** How long all of a digest's pictures may take, and one read of one. */
    static final long PICTURES_MILLIS = 60_000;
    static final int READ_MILLIS = 5000;
    static final int FROM_HOUR = 18;
    static final int MORNING = 5;
    static final int NOON = 12;
    static final int NOTE = 0x5654;
    /** Twitch's image host and a picture's size at the end of its name. */
    static final Pattern PICTURE = Pattern.compile("https://static-cdn\\.jtvnw\\.net/[\\w./-]+-\\d+x\\d+\\.jpg");
    static final String SMALL = "-320x180.jpg";
    /** Fetches a picture (a field so tests can serve files). */
    interface Fetch {
        void into(String url, File file, long until) throws IOException;
    }

    static Fetch pictures = Digest::download;

    private Digest() {
    }

    /** When the night before [now] began: 18:00 of the day before. */
    static long from(Calendar now) {
        Calendar from = (Calendar) now.clone();
        from.add(Calendar.DAY_OF_MONTH, -1);
        from.set(Calendar.HOUR_OF_DAY, FROM_HOUR);
        from.set(Calendar.MINUTE, 0);
        from.set(Calendar.SECOND, 0);
        from.set(Calendar.MILLISECOND, 0);
        return from.getTimeInMillis();
    }

    /** The day of [now], as the digest marks the one it made. */
    static String day(Calendar now) {
        return now.get(Calendar.YEAR) + "-" + now.get(Calendar.DAY_OF_YEAR);
    }

    /** Whether [now] is in the morning, when a digest is made. */
    static boolean morning(Calendar now) {
        int hour = now.get(Calendar.HOUR_OF_DAY);
        return hour >= MORNING && hour < NOON;
    }

    /**
     * The digest of [logins] for the night from [from] to [now]: {made, from, channels: [{login, name, start, end,
     * minutes, games, clips: [{slug, title, views, seconds, picture}]}]}. A channel whose ask fails is left out; with no
     * answer at all, or once Android stopped the run ([stopped]), null (the next run tries again, and the last digest
     * stays as it was). The pictures come into COMING; settle() puts them in the last digest's place.
     */
    static JSONObject make(Context app, String[] logins, long from, long now, BooleanSupplier stopped) throws Exception {
        JSONArray channels = new JSONArray();
        for (String login : logins) {
            if (stopped.getAsBoolean()) return null;
            JSONObject channel = ask(login, from, now);
            if (channel != null) channels.put(channel);
        }
        if (channels.length() == 0) return null;
        File folder = new File(app.getCacheDir(), COMING);
        empty(folder);
        folder.mkdirs();
        long until = System.currentTimeMillis() + PICTURES_MILLIS;
        for (int c = 0; c < channels.length(); c++) {
            JSONArray clips = channels.getJSONObject(c).getJSONArray("clips");
            for (int i = 0; i < clips.length(); i++) {
                if (stopped.getAsBoolean()) return null;
                clips.getJSONObject(i).put("picture", picture(clips.getJSONObject(i), folder, until));
            }
        }
        return new JSONObject().put("made", now).put("from", from).put("channels", channels);
    }

    /** The kept digest's pictures take the last one's place: the last folder goes, and the new one is renamed to it. */
    static void settle(Context app) {
        File folder = new File(app.getCacheDir(), FOLDER);
        empty(folder);
        folder.delete();
        new File(app.getCacheDir(), COMING).renameTo(folder);
    }

    /** Deletes the files in [folder]. */
    static void empty(File folder) {
        File[] old = folder.listFiles();
        for (int i = 0; old != null && i < old.length; i++) old[i].delete();
    }

    /** Channel [login]'s night, or null when the network or the answer fails. */
    static JSONObject ask(String login, long from, long now) {
        try {
            JSONObject body = new JSONObject().put("query", QUERY).put("variables", new JSONObject().put("login", login));
            return read(new JSONObject(StitchedAds.fetchText(StitchedAds.GQL, body.toString(), MOST_BYTES)).getJSONObject("data"), from, now);
        } catch (Exception unanswered) {
            return null;
        }
    }

    /**
     * A channel's night in GQL's "data", or null for a channel that is gone: the streams that ran between [from] and
     * [now] (a stream that began before and ran into it counts), and its clips. A stream still live counts up to [now]
     * and marks the channel live (its video, still being recorded, has no length yet, and is left for it). A broken
     * video or clip is skipped.
     */
    static JSONObject read(JSONObject data, long from, long now) throws Exception {
        JSONObject user = data.optJSONObject("user");
        String login = user == null ? "" : Live.cut(user.optString("login"));
        if (login.isEmpty()) return null;
        String name = Live.cut(user.optString("displayName"));
        long start = 0;
        long end = 0;
        int minutes = 0;
        List<String> streams = new ArrayList<>();
        JSONObject stream = user.optJSONObject("stream");
        long live = stream == null ? -1 : Rhythm.time(stream.optString("createdAt"));
        if (live > 0 && live < now) {
            start = live;
            end = now;
            minutes = (int) ((now - live) / 60_000);
            JSONObject game = stream.optJSONObject("game");
            String playing = game == null ? "" : Live.cut(game.optString("displayName"));
            if (!playing.isEmpty()) streams.add(playing);
        }
        JSONObject videos = user.optJSONObject("videos");
        JSONArray edges = videos == null ? null : videos.optJSONArray("edges");
        for (int i = 0; edges != null && i < edges.length(); i++) {
            JSONObject node = node(edges.optJSONObject(i));
            long began = node == null ? -1 : Rhythm.time(node.optString("createdAt"));
            long seconds = node == null ? -1 : node.optLong("lengthSeconds", -1);
            if (began <= 0 || seconds <= 0 || seconds > Rhythm.LONGEST_SECONDS || (live > 0 && began >= live - Rhythm.SAME_STREAM_MILLIS)) continue;
            long ended = began + seconds * 1000;
            if (ended <= from || began >= now) continue;
            start = start == 0 ? began : Math.min(start, began);
            end = Math.max(end, ended);
            minutes += (int) (seconds / 60);
            // Videos come newest first; the night's games go in the order they were played.
            streams.addAll(0, games(node));
        }
        Set<String> games = new LinkedHashSet<>();
        for (String game : streams) if (games.size() < GAMES) games.add(game);
        JSONArray clips = new JSONArray();
        JSONObject clipsFound = user.optJSONObject("clips");
        JSONArray clipEdges = clipsFound == null ? null : clipsFound.optJSONArray("edges");
        for (int i = 0; clipEdges != null && i < clipEdges.length() && clips.length() < CLIPS; i++) {
            JSONObject clip = node(clipEdges.optJSONObject(i));
            String slug = clip == null ? "" : Live.cut(clip.optString("slug"));
            if (slug.isEmpty()) continue;
            clips.put(new JSONObject().put("slug", slug).put("title", Live.cut(clip.optString("title")))
                    .put("views", Math.max(0, clip.optLong("viewCount"))).put("seconds", Math.max(0, clip.optInt("durationSeconds")))
                    .put("url", Live.cut(clip.optString("thumbnailURL"))));
        }
        return new JSONObject().put("login", login).put("name", name.isEmpty() ? login : name).put("start", start).put("end", end)
                .put("live", live > 0 && live < now).put("minutes", minutes).put("games", new JSONArray(new ArrayList<>(games))).put("clips", clips);
    }

    /** A video's games in order: its chapters, or its one game when it has none. */
    static List<String> games(JSONObject video) {
        List<String> games = new ArrayList<>();
        JSONObject moments = video.optJSONObject("moments");
        JSONArray chapters = moments == null ? null : moments.optJSONArray("edges");
        for (int i = 0; chapters != null && i < chapters.length(); i++) {
            JSONObject chapter = node(chapters.optJSONObject(i));
            JSONObject details = chapter == null ? null : chapter.optJSONObject("details");
            JSONObject game = details == null ? null : details.optJSONObject("game");
            String name = game == null ? "" : Live.cut(game.optString("displayName"));
            if (!name.isEmpty()) games.add(name);
        }
        JSONObject game = video.optJSONObject("game");
        String name = game == null ? "" : Live.cut(game.optString("displayName"));
        if (games.isEmpty() && !name.isEmpty()) games.add(name);
        return games;
    }

    private static JSONObject node(JSONObject edge) {
        return edge == null ? null : edge.optJSONObject("node");
    }

    /** Fetches [clip]'s picture, small, into [folder] before [until]: the file's name, or "" for none (another host, a failure, or too late). */
    static String picture(JSONObject clip, File folder, long until) {
        String url = clip.optString("url");
        if (!PICTURE.matcher(url).matches() || System.currentTimeMillis() >= until) return "";
        String small = url.replaceFirst("-\\d+x\\d+\\.jpg$", SMALL);
        String name = clip.optString("slug").replaceAll("[^\\w-]", "_") + ".jpg";
        File file = new File(folder, name);
        try {
            pictures.into(small, file, until);
            return name;
        } catch (IOException failed) {
            file.delete();
            return "";
        }
    }

    /**
     * Fetches [url] into [file], from that host only (a redirect is a failure) and only a picture it serves (200),
     * stopping at PICTURE_BYTES or at [until].
     */
    static void download(String url, File file, long until) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(READ_MILLIS);
            connection.setReadTimeout(READ_MILLIS);
            int answer = connection.getResponseCode();
            if (answer != HttpURLConnection.HTTP_OK) throw new IOException("answered " + answer);
            try (InputStream in = connection.getInputStream(); FileOutputStream out = new FileOutputStream(file)) {
                byte[] buffer = new byte[8192];
                int total = 0;
                for (int read; (read = in.read(buffer)) > 0; ) {
                    total += read;
                    if (total > PICTURE_BYTES) throw new IOException("a picture larger than " + PICTURE_BYTES + " bytes");
                    if (System.currentTimeMillis() >= until) throw new IOException("the pictures took too long");
                    out.write(buffer, 0, read);
                }
            }
        } finally {
            connection.disconnect();
        }
    }

    /** The notification's line: who streamed, how long and what, up to three, then how many more. Null with nobody. */
    static String summary(JSONObject card, boolean japanese) throws Exception {
        JSONArray channels = card.getJSONArray("channels");
        List<String> parts = new ArrayList<>();
        int streamed = 0;
        for (int i = 0; i < channels.length(); i++) {
            JSONObject channel = channels.getJSONObject(i);
            if (channel.getInt("minutes") == 0) continue;
            streamed++;
            if (parts.size() == 3) continue;
            JSONArray games = channel.getJSONArray("games");
            String what = games.length() == 0 ? "" : (japanese ? "（" : " (") + games.getString(0) + (japanese ? "）" : ")");
            parts.add(channel.getString("name") + " " + Rhythm.span(channel.getInt("minutes"), japanese) + what);
        }
        if (streamed == 0) return null;
        String text = String.join(japanese ? "、" : ", ", parts);
        int more = streamed - parts.size();
        return more == 0 ? text : text + (japanese ? "、ほか " + more + " 人" : " and " + more + " more");
    }

    /** The quiet notification that opens the card; none when nobody streamed. Nothing while Android blocks it. */
    @SuppressLint("NotificationPermission")
    static boolean post(Context app, JSONObject card) throws Exception {
        NotificationManager manager = app.getSystemService(NotificationManager.class);
        boolean japanese = "ja".equals(Locale.getDefault().getLanguage());
        String text = summary(card, japanese);
        if (text == null || !manager.areNotificationsEnabled()) return false;
        Notes.channels(manager, japanese);
        Intent open = new Intent();
        open.setClassName(app, "io.github.sabopura.violatv.ui.DigestActivity");
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Notification.Builder made = new Notification.Builder(app, Notes.QUIET);
        made.setSmallIcon(Notes.icon(app));
        made.setContentTitle(japanese ? "昨夜の配信のまとめ" : "Last night's streams");
        made.setContentText(text);
        made.setStyle(new Notification.BigTextStyle().bigText(text));
        made.setAutoCancel(true);
        made.setContentIntent(PendingIntent.getActivity(app, NOTE, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        manager.notify(Notes.TAG, NOTE, made.build());
        return true;
    }
}
