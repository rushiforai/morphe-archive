package app.voidhack.extension.applemusic.analysis;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.LruCache;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import app.voidhack.extension.applemusic.settings.PatchSettings;
import app.voidhack.extension.applemusic.settings.SettingsSection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Displays the current recording's tempo and key on the active Now Playing page. */
public final class TempoKeyController implements Application.ActivityLifecycleCallbacks,
        ViewTreeObserver.OnPreDrawListener {
    private static final String SHOW = "show_tempo_key";
    private static final String APPLE_METADATA = "com.apple.android.music.playback.metadata.";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final ExecutorService PREFETCH = Executors.newSingleThreadExecutor();
    private static final TempoKeyController SELF = new TempoKeyController();

    private final LruCache<String, String> cache = new LruCache<>(200);
    private final Map<String, Integer> ids = new HashMap<>();
    private final int[] at = new int[2], base = new int[2];
    private final Handler sessionWorker;
    private final List<Observer> sessions = new ArrayList<>();
    private final Runnable selectSession = this::selectSession;
    private final TempoKeyPolicy.Lookup lookup = new TempoKeyPolicy.Lookup();
    private Runnable retry;
    private Context appContext;
    private MediaController controller;
    private MediaMetadata metadata;
    private String key = "";
    private String text = "";
    private volatile Activity activity;
    private View watched, page;
    private TextView label;
    private int pageWidth, pageHeight, controlsHeight;
    private float badgeDrop = -1;

    private TempoKeyController() {
        HandlerThread thread = new HandlerThread("TempoKey sessions");
        thread.start();
        sessionWorker = new Handler(thread.getLooper());
    }

    public static void init(Application app) {
        SELF.appContext = app;
        app.registerActivityLifecycleCallbacks(SELF);
    }

    public static boolean enabled(Context context) {
        return PatchSettings.appearancePreferences(context).getBoolean(SHOW, false);
    }

    public static void setEnabled(Context context, boolean on) {
        PatchSettings.appearancePreferences(context).edit().putBoolean(SHOW, on).apply();
        SELF.updateTrack();
        SELF.updateWindow();
    }

    public static void contributeSettings(SettingsSection section) {
        section.addSwitch(PatchSettings.label(section.activity, "tempo_key"),
                PatchSettings.label(section.activity, "tempo_key_description"),
                enabled(section.activity), checked -> setEnabled(section.activity, checked));
    }

    public static void observe(Context context, MediaSession session) {
        MediaController source = session.getController();
        SELF.sessionWorker.post(() -> SELF.attach(source));
    }

    private void attach(MediaController source) {
        Observer observer = new Observer(source);
        sessions.add(observer);
        source.registerCallback(observer, sessionWorker);
        observer.metadata = source.getMetadata();
        observer.onPlaybackStateChanged(source.getPlaybackState());
    }

    private final class Observer extends MediaController.Callback implements TempoKeyPolicy.Session {
        final MediaController source;
        MediaMetadata metadata;
        int state;

        Observer(MediaController source) { this.source = source; }

        @Override public boolean playing() { return state == PlaybackState.STATE_PLAYING; }

        @Override public boolean eligible() {
            if (metadata == null || (!playing() && state != PlaybackState.STATE_PAUSED)) return false;
            if (AppleAudioAnalysis.isCatalogId(mediaId(metadata))) return true;
            String title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
            String artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
            return title != null && !title.trim().isEmpty() && artist != null && !artist.trim().isEmpty()
                    && metadata.getLong(MediaMetadata.METADATA_KEY_DURATION) > 0;
        }

        @Override public void onMetadataChanged(MediaMetadata value) {
            metadata = value;
            scheduleSelection();
        }

        @Override public void onPlaybackStateChanged(PlaybackState value) {
            state = value == null ? PlaybackState.STATE_NONE : value.getState();
            scheduleSelection();
        }

        @Override public void onSessionDestroyed() {
            sessions.remove(this);
            source.unregisterCallback(this);
            scheduleSelection();
        }
    }

    private void scheduleSelection() {
        sessionWorker.removeCallbacks(selectSession);
        sessionWorker.post(selectSession);
    }

    private void selectSession() {
        Observer selected = TempoKeyPolicy.activeSession(sessions);
        MediaController source = selected == null ? null : selected.source;
        MediaMetadata value = selected == null ? null : selected.metadata;
        MAIN.post(() -> {
            if (controller == source && metadata == value) return;
            if (controller != source) key = "";
            controller = source;
            metadata = value;
            updateTrack();
        });
    }

    private static String mediaId(MediaMetadata metadata) {
        String id = metadata.getString(APPLE_METADATA + "METADATA_KEY_MEDIA_ID");
        // Local tracks can publish their library persistent ID in the media ID field.
        return Long.toString(metadata.getLong(APPLE_METADATA + "PERSISTENT_ID")).equals(id) ? null : id;
    }

    private void cancelRetry() {
        if (retry != null) MAIN.removeCallbacks(retry);
        retry = null;
    }

    private void clearTrack() {
        cancelRetry();
        lookup.start();
        key = "";
        show("");
    }

    private boolean current(long reqGen) {
        return activity != null && lookup.current(reqGen) && enabled(appContext);
    }

    private void updateTrack() {
        if (metadata == null || activity == null || !enabled(appContext)) {
            clearTrack();
            return;
        }
        String title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
        String artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
        String mediaId = mediaId(metadata);
        long duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
        String next = AppleAudioAnalysis.recordingKey(mediaId, title, artist, duration);
        if (next.equals(key)) return;
        cancelRetry();
        long reqGen = lookup.start();
        key = next;
        String cacheKey = AppleAudioAnalysis.isCatalogId(mediaId) ? mediaId : next;
        String cached = cache.get(cacheKey);
        show(cached == null ? "" : cached);
        if (cached != null) {
            prefetchNeighbours(reqGen);
            return;
        }
        request(reqGen, cacheKey, mediaId, title, artist, duration);
    }

    private void request(long reqGen, String cacheKey, String mediaId, String title, String artist, long duration) {
        IO.execute(() -> {
            if (!current(reqGen)) return;
            try {
                String result = TempoKeyText.format(AppleAudioAnalysis.analysis(mediaId, title, artist, duration));
                MAIN.post(() -> {
                    if (!current(reqGen)) return;
                    if (!result.isEmpty()) cache.put(cacheKey, result);
                    show(result);
                    prefetchNeighbours(reqGen);
                });
            } catch (Exception failure) {
                if (!AppleAudioAnalysis.isTransient(failure)) return;
                MAIN.post(() -> {
                    if (!current(reqGen)) return;
                    long delay = lookup.retryDelay(reqGen);
                    if (delay == 0) return;
                    retry = () -> {
                        if (!current(reqGen)) return;
                        retry = null;
                        request(lookup.retry(reqGen), cacheKey, mediaId, title, artist, duration);
                    };
                    MAIN.postDelayed(retry, delay);
                });
            }
        });
    }

    private void show(String value) {
        text = value;
        if (watched != null) watched.invalidate();
    }

    private void prefetchNeighbours(long reqGen) {
        MediaController source = controller;
        if (source == null || !current(reqGen)) return;
        PREFETCH.execute(() -> {
            if (!current(reqGen)) return;
            try {
                List<MediaSession.QueueItem> queue = source.getQueue();
                if (queue == null || !current(reqGen)) return;
                PlaybackState state = source.getPlaybackState();
                if (state == null) return;
                for (int i = 0; i < queue.size(); i++) {
                    if (!current(reqGen)) return;
                    if (queue.get(i).getQueueId() != state.getActiveQueueItemId()) continue;
                    prefetch(queue, i + 1, reqGen);
                    prefetch(queue, i - 1, reqGen);
                    return;
                }
            } catch (RuntimeException ignored) {
                // The remote session may disappear while reading its queue.
            }
        });
    }

    private void prefetch(List<MediaSession.QueueItem> queue, int index, long reqGen) {
        if (index < 0 || index >= queue.size() || !current(reqGen)) return;
        String id = queue.get(index).getDescription().getMediaId();
        if (!AppleAudioAnalysis.isCatalogId(id) || cache.get(id) != null) return;
        try {
            String found = TempoKeyText.format(AppleAudioAnalysis.analysis(id, "", "", 0));
            if (found.isEmpty()) return;
            MAIN.post(() -> {
                if (current(reqGen)) cache.put(id, found);
            });
        } catch (Exception ignored) {
            // The normal lookup can retry when the song becomes active.
        }
    }

    private void updateWindow() {
        View decor = activity != null && enabled(appContext) ? activity.getWindow().getDecorView() : null;
        if (watched == decor) return;
        if (watched != null) {
            ViewTreeObserver observer = watched.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnPreDrawListener(this);
            removeLabel();
            page = null;
        }
        watched = decor;
        if (decor != null) {
            decor.getViewTreeObserver().addOnPreDrawListener(this);
            decor.invalidate();
        }
    }

    private void removeLabel() {
        if (label != null && label.getParent() instanceof ViewGroup parent) parent.removeView(label);
        label = null;
    }

    private View find(View root, String name) {
        if (root == null) return null;
        int id = ids.computeIfAbsent(name, n ->
                appContext.getResources().getIdentifier(n, "id", appContext.getPackageName()));
        return id == 0 ? null : root.findViewById(id);
    }

    private View activePage(View root) {
        View host = find(root, "player_fragments_host");
        if (!(host instanceof ViewGroup pages) || !pages.isShown()) return null;
        View best = null;
        float bestAlpha = 0.01f;
        for (int i = pages.getChildCount() - 1; i >= 0; i--) {
            View child = pages.getChildAt(i);
            if (!(child instanceof ViewGroup) || !child.isShown()) continue;
            float alpha = opacity(find(child, "player_controls"), root);
            if (alpha > bestAlpha) {
                bestAlpha = alpha;
                best = child;
            }
        }
        return best;
    }

    private static float opacity(View view, View root) {
        if (view == null || !view.isShown() || view.getHeight() == 0) return 0;
        float alpha = 1;
        for (Object v = view; v instanceof View child && v != root; v = child.getParent()) {
            alpha *= child.getAlpha();
            if (Build.VERSION.SDK_INT >= 29) alpha *= child.getTransitionAlpha();
        }
        return alpha;
    }

    @Override public boolean onPreDraw() {
        View root = text.isEmpty() ? null : find(watched, "player_root");
        View active = activePage(root);
        View controls = find(active, "player_controls");
        if (!(root instanceof ViewGroup container) || controls == null) {
            if (label != null) label.setVisibility(View.INVISIBLE);
            return true;
        }
        if (page != active || pageWidth != active.getWidth() || pageHeight != active.getHeight()
                || controlsHeight != controls.getHeight()) {
            page = active;
            pageWidth = page.getWidth();
            pageHeight = page.getHeight();
            controlsHeight = controls.getHeight();
            badgeDrop = -1;
        }
        float density = activity.getResources().getDisplayMetrics().density;
        if (label == null || label.getParent() != container) {
            removeLabel();
            label = new TextView(activity);
            label.setTextSize(13);
            label.setTextColor(0xB3FFFFFF);
            label.setShadowLayer(4 * density, 0, density, 0x66000000);
            label.setSingleLine(true);
            label.setIncludeFontPadding(false);
            label.setVisibility(View.INVISIBLE);
            label.setTranslationZ(100 * density);
            container.addView(label, new ViewGroup.LayoutParams(-2, -2));
        }
        TextView view = label;
        TextView source = textIn(find(page, "subtitle"));
        if (source == null) source = textIn(find(page, "mini_player_subtitle"));
        matchFont(view, source);
        if (!text.contentEquals(view.getText())) view.setText(text);
        if (view.getHeight() == 0) {
            view.requestLayout();
            return true;
        }

        View badge = find(page, "audio_badge_with_text");
        if (opacity(badge, root) <= 0.01f) badge = find(page, "audio_badge_no_text");
        if (opacity(badge, root) <= 0.01f) badge = page.findViewWithTag("voidhack_quality_action");
        boolean badged = opacity(badge, root) > 0.01f;
        root.getLocationOnScreen(base);
        controls.getLocationOnScreen(at);
        int controlsTop = at[1];
        if (badged) {
            badge.getLocationOnScreen(at);
            badgeDrop = at[1] + badge.getHeight() - controlsTop;
        }
        // Keep the same baseline when a track has no audio quality badge.
        View anchor = badged ? badge : controls;
        float centerX = at[0] - base[0] + anchor.getWidth() / 2f;
        float top = controlsTop - base[1] + (badgeDrop >= 0 ? badgeDrop : 44 * density);
        float gap = 3 * density;
        View play = find(controls, "play_pause");
        if (play != null && play.isShown() && play.getHeight() > 0) {
            play.getLocationOnScreen(at);
            gap = TempoKeyPolicy.labelGap(at[1] - base[1] - top, view.getHeight(), density);
            if (gap < 0) {
                view.setVisibility(View.INVISIBLE);
                return true;
            }
        }
        view.setTranslationX(centerX - view.getWidth() / 2f - view.getLeft());
        view.setTranslationY(top + gap - view.getTop());
        view.setAlpha(Math.min(opacity(anchor, root), opacity(controls, root)));
        view.setVisibility(View.VISIBLE);
        return true;
    }

    // Match the artist label, including any changes made by the Custom font patch.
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
        if (view instanceof TextView text) return text;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = textIn(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    @Override public void onActivityResumed(Activity resumed) {
        activity = resumed;
        updateTrack();
        updateWindow();
    }

    @Override public void onActivityPaused(Activity paused) {
        if (activity == paused) {
            activity = null;
            clearTrack();
            updateWindow();
        }
    }

    @Override public void onActivityDestroyed(Activity destroyed) {
        onActivityPaused(destroyed);
        if (activity == null) clearTrack();
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
}
