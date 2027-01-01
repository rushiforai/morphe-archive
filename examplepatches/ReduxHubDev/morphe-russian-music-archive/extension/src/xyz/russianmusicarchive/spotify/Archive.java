package xyz.russianmusicarchive.spotify;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioAttributes;
import android.media.MediaMetadata;
import android.media.MediaPlayer;
import android.media.audiofx.AudioEffect;
import android.media.audiofx.DynamicsProcessing;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONObject;

/**
 * Играет запись из russianmusicarchive.xyz вместо звука Spotify.
 * Песню и позицию берём из системной MediaSession, звук Spotify глушим эффектом на его аудиосессии.
 * Все поля трогает только поток HANDLER.
 */
public final class Archive {
    static final String TAG = "rma";
    private static final String[] HOSTS = {"https://api.russianmusicarchive.xyz/v1", "https://api-g.russianmusicarchive.xyz/v1"};
    private static final long NET_MS = 10000;
    private static final long RETRY_MS = 15000;
    private static final long FRESH_MS = 600000;
    private static final long DRIFT_MS = 700;
    private static final long LAG_MS = 150;
    private static final int ALIGNS = 3;
    private static final long TICK_MS = 500;
    private static final double TARGET_LUFS = -14;
    private static final double USUAL_LUFS = -10;

    /** Ответ архива; id 0 — песни нет. Помним 10 минут: архив пополняется, а Spotify живёт в памяти днями. */
    private static final class Track {
        final long at = SystemClock.elapsedRealtime();
        long id;
        double lufs;
    }

    private static final ConcurrentHashMap<String, Track> CACHE = new ConcurrentHashMap<>();
    private static final ExecutorService NET = Executors.newCachedThreadPool();
    private static final Handler HANDLER;

    static {
        HandlerThread thread = new HandlerThread("rma");
        thread.start();
        HANDLER = new Handler(thread.getLooper());
    }

    private static Context context;
    private static MediaSession session;
    private static PlaybackState state;
    private static String artist, title, key;
    private static long duration;
    private static int spotifyAudio, muted;
    private static DynamicsProcessing mute;
    private static MediaPlayer player;
    private static Song song;
    private static double loudness;
    private static volatile boolean active;
    /** Песня, которую сейчас играет архив, для знака в плеере. */
    static volatile String playing;
    private static boolean seeking;
    private static int run, aligns;
    private static long seekStarted, seekCost;
    private static long failedAt, stalledAt;
    private static boolean tried;
    private static volatile String route;

    private Archive() {}

    static boolean active() {
        return active;
    }

    static void volumeChanged() {
        post(Archive::applyLevel);
    }

    static void settingsChanged() {
        post(() -> {
            CACHE.clear();
            route = null;
            stop();
            tried = false;
            sync();
        });
    }

    // Точки входа. Исключение отсюда уронило бы Spotify, поэтому работа только в своём потоке.

    public static void onCreate(Context c) {
        post(() -> {
            if (context != null || c == null || Build.VERSION.SDK_INT < 28) return;
            context = c.getApplicationContext() != null ? c.getApplicationContext() : c;
            IntentFilter filter = new IntentFilter(AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION);
            filter.addAction(AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION);
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ignored, Intent intent) {
                    onAudioSession(intent);
                }
            };
            if (Build.VERSION.SDK_INT >= 33) context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
            else context.registerReceiver(receiver, filter);
            Settings.install(context);
        });
    }

    public static void onMetadata(MediaSession s, MediaMetadata m) {
        post(() -> {
            if (context == null || m == null) return;
            String t = m.getString(MediaMetadata.METADATA_KEY_TITLE);
            String a = m.getString(MediaMetadata.METADATA_KEY_ARTIST);
            long d = m.getLong(MediaMetadata.METADATA_KEY_DURATION);
            String k = a + "\n" + t + "\n" + d / 1000;
            if (k.equals(key)) return;
            stop();
            session = s;
            key = k;
            title = t;
            artist = a;
            duration = d;
            failedAt = 0;
            tried = false;
            sync();
        });
    }

    public static void onState(MediaSession s, PlaybackState p) {
        post(() -> {
            if (context == null || p == null || (session != null && s != session)) return;
            state = p;
            sync();
        });
    }

    private static void onAudioSession(Intent intent) {
        post(() -> {
            if (!context.getPackageName().equals(intent.getStringExtra(AudioEffect.EXTRA_PACKAGE_NAME))) return;
            int id = intent.getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION, 0);
            Log.i(TAG, "audio session " + id + " " + intent.getAction());
            if (AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION.equals(intent.getAction())) {
                if (id == spotifyAudio) return;
                spotifyAudio = id;
                if (active) mute();
            } else if (id == spotifyAudio) {
                spotifyAudio = 0;
            }
            sync();
        });
    }

    private static void post(Runnable work) {
        HANDLER.post(() -> {
            try {
                work.run();
            } catch (Throwable e) {
                Log.w(TAG, "сбой", e);
                try {
                    giveUp("сбой");
                } catch (Throwable ignored) {
                    Log.w(TAG, "не удалось остановить", ignored);
                }
            }
        });
    }

    private static boolean playing() {
        return state != null && state.getState() == PlaybackState.STATE_PLAYING;
    }

    private static long position() {
        if (state == null) return 0;
        long at = state.getPosition();
        if (playing() && state.getLastPositionUpdateTime() > 0) {
            at += (long) ((SystemClock.elapsedRealtime() - state.getLastPositionUpdateTime()) * state.getPlaybackSpeed());
        }
        return Math.max(0, at);
    }

    /** Звук на колонке или телевизоре: здесь играть нечего. */
    private static boolean remote() {
        MediaController.PlaybackInfo info = session == null ? null : session.getController().getPlaybackInfo();
        return info != null && info.getPlaybackType() == MediaController.PlaybackInfo.PLAYBACK_TYPE_REMOTE;
    }

    private static final Runnable TICK = () -> post(Archive::sync);

    private static void sync() {
        HANDLER.removeCallbacks(TICK);
        if (context == null || !Settings.on(context) || remote()) {
            tried = false;
            stop();
            return;
        }
        if (!playing()) {
            if (active && player.isPlaying()) player.pause();
            return;
        }
        HANDLER.postDelayed(TICK, TICK_MS);
        long now = SystemClock.elapsedRealtime();
        if (!active) {
            if (spotifyAudio != 0 && (!tried || (failedAt > 0 && now - failedAt > RETRY_MS))) start();
            return;
        }
        if (stalledAt > 0) {
            if (now - stalledAt > NET_MS) giveUp("звук не грузится");
            return;
        }
        long at = position();
        if (seeking || at >= player.getDuration()) return;
        if (!player.isPlaying()) player.start();
        if (Math.abs(player.getCurrentPosition() - at) > DRIFT_MS) seek(at);
    }

    private static void seek(long at) {
        seeking = true;
        seekStarted = SystemClock.elapsedRealtime();
        // Пока перематываем, песня уходит вперёд: целимся туда, где она будет.
        player.seekTo(playing() ? at + seekCost : at, MediaPlayer.SEEK_CLOSEST);
    }

    private static void start() {
        stop();
        tried = true;
        failedAt = 0;
        if (artist == null || title == null || artist.isEmpty() || title.isEmpty() || duration <= 0) return;
        int mine = run;
        String k = key;
        String query = "artist=" + encode(artist) + "&title=" + encode(title)
                + "&duration=" + String.format(Locale.ROOT, "%.1f", duration / 1000.0)
                + (Settings.uncensoredOnly(context) ? "&uncensored=1" : "");
        String server = Settings.server(context);
        String[] hosts = "main".equals(server) ? new String[] {HOSTS[0]} : "global".equals(server) ? new String[] {HOSTS[1]} : HOSTS;
        NET.execute(() -> {
            try {
                Track track = CACHE.get(k);
                if (track == null || SystemClock.elapsedRealtime() - track.at > FRESH_MS) {
                    track = find(hosts, query);
                    CACHE.put(k, track);
                }
                Log.i(TAG, track.id == 0 ? "в архиве нет" : "в архиве " + track.id);
                if (track.id == 0) return;
                Song ready = fastest(route != null ? new String[] {route} : hosts, track.id);
                double lufs = track.lufs;
                post(() -> {
                    if (mine == run) open(ready, lufs);
                    else ready.close();
                });
            } catch (Exception e) {
                post(() -> {
                    if (mine == run) giveUp(e.toString());
                });
            }
        });
    }

    private static void open(Song ready, double lufs) {
        song = ready;
        loudness = lufs;
        int mine = run;
        MediaPlayer mp = new MediaPlayer();
        player = mp;
        mp.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
        mp.setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK);
        applyLevel();
        mp.setOnPreparedListener(p -> post(() -> {
            if (mine != run) return;
            Log.i(TAG, "звук открыт");
            seek(position());
        }));
        mp.setOnSeekCompleteListener(p -> post(() -> {
            if (mine != run) return;
            seeking = false;
            seekCost = Math.min(2000, SystemClock.elapsedRealtime() - seekStarted);
            if (playing() && aligns++ < ALIGNS && Math.abs(player.getCurrentPosition() - position()) > LAG_MS) {
                seek(position());
                return;
            }
            aligns = 0;
            if (!active) {
                if (remote()) {
                    stop();
                    return;
                }
                mute();
                active = true;
                playing = title;
                Settings.MAIN.post(Badge.UPDATE);
                Log.i(TAG, "играет архив с " + position());
            }
            sync();
        }));
        mp.setOnInfoListener((p, what, extra) -> {
            post(() -> {
                if (mine != run) return;
                if (what == MediaPlayer.MEDIA_INFO_BUFFERING_START) stalledAt = SystemClock.elapsedRealtime();
                if (what == MediaPlayer.MEDIA_INFO_BUFFERING_END) stalledAt = 0;
            });
            return true;
        });
        mp.setOnErrorListener((p, what, extra) -> {
            post(() -> {
                if (mine == run) giveUp("плеер " + what + "/" + extra);
            });
            return true;
        });
        mp.setDataSource(ready);
        mp.prepareAsync();
        HANDLER.postDelayed(() -> post(() -> {
            if (mine == run && !active) giveUp("звук не начался");
        }), NET_MS);
    }

    private static void applyLevel() {
        if (player == null) return;
        float level = (float) Math.min(1, Math.pow(10, (TARGET_LUFS - loudness + Settings.db(context)) / 20));
        player.setVolume(level, level);
    }

    private static void mute() {
        // Пауза закрывает и открывает ту же сессию: эффект на ней остаётся.
        if (mute != null && muted == spotifyAudio) return;
        unmute();
        if (spotifyAudio == 0) throw new IllegalStateException("нет аудиосессии Spotify");
        muted = spotifyAudio;
        DynamicsProcessing.Config config = new DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION, 2, false, 0, false, 0, false, 0, false).build();
        mute = new DynamicsProcessing(Integer.MAX_VALUE, spotifyAudio, config);
        mute.setInputGainAllChannelsTo(-200f);
        if (mute.setEnabled(true) != AudioEffect.SUCCESS) throw new IllegalStateException("звук Spotify не заглушился");
    }

    private static void unmute() {
        if (mute != null) mute.release();
        mute = null;
    }

    private static void stop() {
        run++;
        aligns = 0;
        seekCost = 0;
        active = false;
        if (playing != null) {
            playing = null;
            Settings.MAIN.post(Badge.UPDATE);
        }
        seeking = false;
        stalledAt = 0;
        unmute();
        if (song != null) song.close();
        song = null;
        if (player != null) player.release();
        player = null;
    }

    private static void giveUp(String why) {
        Log.w(TAG, "играет Spotify: " + why);
        route = null;
        stop();
        failedAt = SystemClock.elapsedRealtime();
        HANDLER.removeCallbacks(TICK);
        HANDLER.postDelayed(TICK, TICK_MS);
    }

    // Сеть. Оба адреса спрашиваем сразу: прямой не виден из-за некоторых VPN, Cloudflare рвёт звук в России.

    private static Track find(String[] hosts, String query) throws Exception {
        List<Callable<Track>> asks = new ArrayList<>();
        for (String host : hosts) {
            asks.add(() -> {
                JSONObject found = new JSONObject(new String(Song.get(host + "/match?" + query, 0, 0, null), StandardCharsets.UTF_8)).optJSONObject("track");
                Track track = new Track();
                if (found == null) return track;
                track.id = found.getLong("id");
                track.lufs = found.optDouble("loudness", USUAL_LUFS);
                return track;
            });
        }
        return NET.invokeAny(asks, NET_MS, TimeUnit.MILLISECONDS);
    }

    private static Song fastest(String[] hosts, long id) throws Exception {
        List<Callable<Song>> asks = new ArrayList<>();
        AtomicBoolean won = new AtomicBoolean();
        for (String host : hosts) {
            asks.add(() -> {
                Song ready = Song.open(host + "/tracks/" + id + "/audio");
                // Опоздавший не должен стать адресом для следующих песен и зря качать.
                if (!won.compareAndSet(false, true)) {
                    ready.close();
                    throw new IllegalStateException("второй");
                }
                route = host;
                ready.warm();
                return ready;
            });
        }
        return NET.invokeAny(asks, NET_MS, TimeUnit.MILLISECONDS);
    }

    private static String encode(String s) {
        try {
            return URLEncoder.encode(s.length() > 300 ? s.substring(0, 300) : s, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }
}
