package com.spotify.mediabrowserservice.mediabrowserservice;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.MediaMetadata;
import android.media.browse.MediaBrowser;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.SystemClock;
import android.service.media.MediaBrowserService;
import java.util.Collections;
import java.util.List;

/** Plays a synthetic 100 BPM kick with a five second break in it, behind a media session like Spotify's. */
public class SpotifyMediaBrowserService extends MediaBrowserService {
    private static final int RATE = 48_000;
    private static final int SECONDS = 40;
    private MediaSession session;

    @Override
    public void onCreate() {
        super.onCreate();
        session = new MediaSession(this, "harness");
        session.setMetadata(new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, "Harness Beat")
                .putString(MediaMetadata.METADATA_KEY_ARTIST, "Test Artist")
                .putLong(MediaMetadata.METADATA_KEY_DURATION, SECONDS * 1000L)
                .putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, artwork()).build());
        session.setPlaybackState(new PlaybackState.Builder()
                .setState(PlaybackState.STATE_PLAYING, 0, 1, SystemClock.elapsedRealtime()).build());
        session.setActive(true);
        setSessionToken(session.getSessionToken());
        new Thread(this::play).start();
    }

    private void play() {
        short[] samples = new short[RATE * SECONDS];
        for (int i = 0; i < samples.length; i++) {
            double t = i / (double) RATE;
            double value = 0.03 * Math.sin(2 * Math.PI * 660 * t);
            boolean silent = t > 22 && t < 27;
            double age = t % 0.6;
            int beat = (int) (t / 0.6);
            double strength = beat % 8 == 0 ? 0.85 : 0.5;
            if (!silent) value += strength * Math.min(1, age / 0.004) * Math.exp(-age / 0.11) * Math.sin(2 * Math.PI * 55 * age);
            samples[i] = (short) (Math.max(-1, Math.min(1, value)) * 32_000);
        }
        AudioTrack track = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
                .setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(RATE / 2).build();
        track.play();
        while (true) track.write(samples, 0, samples.length);
    }

    private static Bitmap artwork() {
        Bitmap bitmap = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888);
        Paint paint = new Paint();
        paint.setShader(new LinearGradient(0, 0, 512, 512, new int[] {0xFFE0562F, 0xFFC33A8A, 0xFF2F7FE0}, null, Shader.TileMode.CLAMP));
        new Canvas(bitmap).drawRect(0, 0, 512, 512, paint);
        return bitmap;
    }

    @Override public BrowserRoot onGetRoot(String client, int uid, Bundle hints) { return new BrowserRoot("root", null); }
    @Override public void onLoadChildren(String parent, Result<List<MediaBrowser.MediaItem>> result) { result.sendResult(Collections.emptyList()); }
}
