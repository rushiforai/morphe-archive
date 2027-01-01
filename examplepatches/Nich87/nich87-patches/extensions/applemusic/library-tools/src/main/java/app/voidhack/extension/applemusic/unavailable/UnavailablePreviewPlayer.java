package app.voidhack.extension.applemusic.unavailable;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

final class UnavailablePreviewPlayer {
    enum State { IDLE, LOADING, PLAYING }

    private final Context appContext;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final AudioAttributes audioAttributes = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build();
    private MediaPlayer player;
    private AudioFocusRequest focusRequest;
    private String activeId = "";
    private State state = State.IDLE;
    private Runnable listener;

    UnavailablePreviewPlayer(Context context) {
        this.appContext = context.getApplicationContext();
    }

    void setListener(Runnable listener) {
        this.listener = listener;
    }

    String activeId() { return activeId; }
    State state() { return state; }

    boolean isActive(String catalogId) {
        return catalogId != null && !catalogId.isEmpty() && catalogId.equals(activeId) && state != State.IDLE;
    }

    boolean isLoading(String catalogId) {
        return catalogId != null && catalogId.equals(activeId) && state == State.LOADING;
    }

    void toggle(String catalogId, String url) {
        if (catalogId == null || catalogId.isEmpty()) return;
        if (isActive(catalogId)) {
            stop();
            return;
        }
        play(catalogId, url);
    }

    private void play(String catalogId, String url) {
        stopInternal(false);
        if (!UnavailableCatalog.isAllowedPreviewUrl(url)) {
            notifyChanged();
            Toast.makeText(appContext, UnavailableStrings.text(appContext, "preview_failed"), Toast.LENGTH_SHORT).show();
            return;
        }
        activeId = catalogId;
        state = State.LOADING;
        notifyChanged();

        requestFocus();
        MediaPlayer mp = new MediaPlayer();
        player = mp;
        mp.setAudioAttributes(audioAttributes);
        mp.setOnPreparedListener(prepared -> main.post(() -> {
            if (player != prepared || !catalogId.equals(activeId)) {
                safeRelease(prepared);
                return;
            }
            state = State.PLAYING;
            try {
                prepared.start();
            } catch (IllegalStateException exception) {
                stopInternal(true);
                Toast.makeText(appContext, UnavailableStrings.text(appContext, "preview_failed"), Toast.LENGTH_SHORT).show();
                return;
            }
            notifyChanged();
        }));
        mp.setOnCompletionListener(completed -> main.post(() -> {
            if (player == completed) stopInternal(true);
        }));
        mp.setOnErrorListener((failed, what, extra) -> {
            main.post(() -> {
                if (player == failed) {
                    stopInternal(true);
                    Toast.makeText(appContext, UnavailableStrings.text(appContext, "preview_failed"), Toast.LENGTH_SHORT).show();
                }
            });
            return true;
        });
        try {
            mp.setDataSource(url);
            mp.prepareAsync();
        } catch (Exception exception) {
            stopInternal(true);
            Toast.makeText(appContext, UnavailableStrings.text(appContext, "preview_failed"), Toast.LENGTH_SHORT).show();
        }
    }

    void stop() {
        stopInternal(true);
    }

    private void stopInternal(boolean notify) {
        MediaPlayer current = player;
        player = null;
        activeId = "";
        state = State.IDLE;
        safeRelease(current);
        abandonFocus();
        if (notify) notifyChanged();
    }

    private void requestFocus() {
        AudioManager audioManager = (AudioManager) appContext.getSystemService(Context.AUDIO_SERVICE);
        if (audioManager == null) return;
        abandonFocus();
        focusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(audioAttributes)
                .setOnAudioFocusChangeListener(change -> {
                    if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                        main.post(this::stop);
                    }
                })
                .build();
        audioManager.requestAudioFocus(focusRequest);
    }

    private void abandonFocus() {
        if (focusRequest == null) return;
        AudioManager audioManager = (AudioManager) appContext.getSystemService(Context.AUDIO_SERVICE);
        if (audioManager != null) {
            try { audioManager.abandonAudioFocusRequest(focusRequest); } catch (RuntimeException ignored) {}
        }
        focusRequest = null;
    }

    private static void safeRelease(MediaPlayer mp) {
        if (mp == null) return;
        try { mp.reset(); } catch (RuntimeException ignored) {}
        try { mp.release(); } catch (RuntimeException ignored) {}
    }

    private void notifyChanged() {
        Runnable callback = listener;
        if (callback != null) main.post(callback);
    }
}
