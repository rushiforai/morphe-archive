/*
 * [INPUT]: 全域偏好、播放工作階段、字幕軌與下載回呼
 * [OUTPUT]: 選軌狀態、空清單診斷、主字幕量測與時間軸輪詢
 * [POS]: 協調選單、字幕與播放生命週期
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates lifecycle, polling, hydration, multi-CDN downloads, and track selection
 * for the fullscreen player's secondary subtitle overlay.
 */
final class DualSubsOverlayController {
    private static final long POLL_INTERVAL_MS = 120L;
    private final DualSubsDialogs dialogs = new DualSubsDialogs();

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final SubtitleDownloader downloader = new SubtitleDownloader();
    private final DualSubsOverlayViews views = new DualSubsOverlayViews();

    private WeakReference<FrameLayout> hostRef = new WeakReference<FrameLayout>(null);
    private WeakReference<Object> sessionRef = new WeakReference<Object>(null);
    private DualSubsPrefs prefs;

    private boolean polling = false;
    private long activePlayableId = -1L;
    private boolean autoLoadedForPlayable = false;
    private String diagnostic = "";
    private String activeTrackId = null;
    private SubtitleTimeline activeTimeline = SubtitleTimeline.EMPTY;
    private List<TrackSelector.TrackInfo> cachedTracks = new ArrayList<TrackSelector.TrackInfo>();

    private final View.OnAttachStateChangeListener hostLifecycle = new View.OnAttachStateChangeListener() {
        @Override public void onViewAttachedToWindow(View view) {}

        @Override public void onViewDetachedFromWindow(View view) {
            releaseIfHost(view);
        }
    };

    private final Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            if (!polling) {
                return;
            }
            tick();
            if (polling) {
                mainHandler.postDelayed(this, POLL_INTERVAL_MS);
            }
        }
    };

    void attach(FrameLayout host, Object session) {
        if (session == null) {
            releaseIfHost(host);
            return;
        }
        if (hostRef.get() != host || !views.isReady()) {
            release();
            hostRef = new WeakReference<FrameLayout>(host);
            host.addOnAttachStateChangeListener(hostLifecycle);
            prefs = new DualSubsPrefs(host.getContext());
            views.ensureAttached(host, prefs);
        }
        if (sessionRef.get() != session) {
            stopSessionState();
            sessionRef = new WeakReference<Object>(session);
        }
        startPolling();
    }

    void releaseIfHost(Object view) {
        FrameLayout current = hostRef.get();
        if (current == null || current != view) {
            return;
        }
        release();
    }

    void release() {
        stopSessionState();
        FrameLayout host = hostRef.get();
        if (host != null) {
            host.removeOnAttachStateChangeListener(hostLifecycle);
        }
        views.detach();
        hostRef = new WeakReference<FrameLayout>(null);
        sessionRef = new WeakReference<Object>(null);
    }

    void preparePrimary(View output) {
        boolean enabled = !activeTimeline.isEmpty() && activeTrackId != null && prefs != null && prefs.isEnabled();
        PrimarySubtitleFlattener.prepare(output, hostRef.get(), enabled, views);
    }

    private void setTimeline(SubtitleTimeline timeline) {
        boolean changed = activeTimeline.isEmpty() != timeline.isEmpty();
        activeTimeline = timeline;
        if (changed) PrimarySubtitleFlattener.refresh(!timeline.isEmpty());
    }

    void refreshDefaults() {
        FrameLayout host = hostRef.get();
        Object session = sessionRef.get();
        if (host == null || session == null) {
            return;
        }
        applySettings(host, session);
        if (!prefs.isEnabled()) {
            clearSelection();
            return;
        }
        TrackSelector.TrackInfo match = TrackSelector.selectPreferredTrack(
                cachedTracks, prefs.getPreferredLanguage(), prefs.isPreferSdh());
        if (match == null) {
            clearSelection();
        } else if (!match.newTrackId.equals(activeTrackId)) {
            loadTrack(session, activePlayableId, match, false);
        }
    }

    void attachLanguageMenu(Window window) {
        FrameLayout host = hostRef.get();
        if (host == null ||
                DualSubsRuntime.playerContext(host) != DualSubsRuntime.playerContext(window.getDecorView())) {
            return;
        }
        dialogs.addEntry(window, new View.OnClickListener() {
            @Override public void onClick(View view) {
                FrameLayout current = hostRef.get();
                if (current != null &&
                        DualSubsRuntime.playerContext(current) == DualSubsRuntime.playerContext(view)) {
                    Object bound = NetflixBridge.getCurrentSession(current);
                    if (bound != null && bound != sessionRef.get()) {
                        attach(current, bound);
                    }
                    if (sessionRef.get() != null) {
                        tick();
                    }
                    openPlayerSettings();
                }
            }
        });
    }

    private void stopSessionState() {
        polling = false;
        mainHandler.removeCallbacks(pollRunnable);
        dialogs.dismiss();
        downloader.cancelPending();
        views.resetPrimary();
        activePlayableId = -1L;
        autoLoadedForPlayable = false;
        activeTrackId = null;
        setTimeline(SubtitleTimeline.EMPTY);
        cachedTracks = new ArrayList<TrackSelector.TrackInfo>();
        views.renderText("");
    }

    private void startPolling() {
        if (!polling) {
            polling = true;
            mainHandler.removeCallbacks(pollRunnable);
            mainHandler.post(pollRunnable);
        }
    }

    private void tick() {
        FrameLayout host = hostRef.get();
        Object session = sessionRef.get();
        if (host == null || session == null) {
            release();
            return;
        }

        long playableId = NetflixBridge.getPlayableId(session);
        if (playableId != activePlayableId) {
            resetForNewPlayable(playableId);
        }
        if (!autoLoadedForPlayable) {
            Object manifest = NetflixBridge.getManifest(session, playableId);
            List<TrackSelector.TrackInfo> raw = NetflixBridge.readTracks(manifest);
            cachedTracks = TrackSelector.filterDisplayableTracks(raw);
            if (!cachedTracks.isEmpty()) {
                autoLoadedForPlayable = true;
                tryAutoSelect(session, playableId);
            } else {
                diagnostic = emptyTrackStatus(session, playableId, manifest, raw);
            }
        }
        renderAtPosition(host, session);
    }

    private void applySettings(FrameLayout host, Object session) {
        views.applyStyle(host, prefs);
        renderAtPosition(host, session);
    }

    private void renderAtPosition(FrameLayout host, Object session) {
        if (prefs != null && prefs.isEnabled() && !activeTimeline.isEmpty()) {
            long posMs = NetflixBridge.getPositionMs(host, session);
            views.renderText(activeTimeline.getTextAt(posMs, prefs.getOffsetMs()));
        } else {
            views.renderText("");
        }
    }

    private static String emptyTrackStatus(Object session, long id, Object manifest,
            List<TrackSelector.TrackInfo> raw) {
        String reason;
        if (id <= 0) {
            reason = "播放 ID 尚未就緒";
        } else if (manifest == null) {
            reason = PlaygraphBridge.supports(session) ? "視窗與快取皆無資料" : "播放清單快取無資料";
        } else if (raw.isEmpty()) {
            reason = "字幕集合為空或讀取失敗";
        } else {
            int noId = 0;
            int off = 0;
            for (TrackSelector.TrackInfo track : raw) {
                if (track.newTrackId.isEmpty()) noId++;
                else if (track.isPlaceholder()) off++;
            }
            reason = "關閉軌=" + off + " 缺ID=" + noId + " 無文字來源=" + (raw.size() - off - noId);
        }
        return "狀態：session=" + session.getClass().getSimpleName() + " id=" + id
                + " manifest=" + (manifest == null ? "無" : manifest.getClass().getSimpleName())
                + " rawTracks=" + raw.size() + " · " + reason;
    }

    private void resetForNewPlayable(long newPlayableId) {
        dialogs.dismiss();
        downloader.cancelPending();
        views.resetPrimary();
        activePlayableId = newPlayableId;
        autoLoadedForPlayable = false;
        activeTrackId = null;
        setTimeline(SubtitleTimeline.EMPTY);
        cachedTracks = new ArrayList<TrackSelector.TrackInfo>();
        views.renderText("");
    }

    private void tryAutoSelect(Object session, long playableId) {
        if (prefs == null || !prefs.isEnabled() || prefs.getPreferredLanguage().isEmpty()) {
            return;
        }
        TrackSelector.TrackInfo match = TrackSelector.selectPreferredTrack(
                cachedTracks, prefs.getPreferredLanguage(), prefs.isPreferSdh());
        if (match != null) {
            loadTrack(session, playableId, match, false);
        }
    }

    private void loadTrack(
            final Object session,
            final long playableId,
            final TrackSelector.TrackInfo track,
            final boolean notifyUser) {
        if (track == null || session == null || playableId <= 0L) {
            return;
        }
        final int gen = downloader.nextGeneration();
        activeTrackId = track.newTrackId;
        setTimeline(SubtitleTimeline.EMPTY);
        views.renderText("");

        List<TrackSelector.DownloadCandidate> candidates = TrackSelector.pickDownloadCandidates(track);
        if (!candidates.isEmpty()) {
            startDownload(gen, candidates, notifyUser);
            return;
        }

        NetflixBridge.hydrateTrack(session, playableId, track.newTrackId, new NetflixBridge.HydrationCallback() {
            @Override
            public void onHydrated(List<TrackSelector.TrackInfo> tracks) {
                if (gen != downloader.currentGeneration() || playableId != activePlayableId) {
                    return;
                }
                mergeHydratedTracks(TrackSelector.filterDisplayableTracks(tracks));
                List<TrackSelector.DownloadCandidate> dlCandidates =
                        TrackSelector.pickDownloadCandidates(findTrackById(tracks, track.newTrackId));
                if (!dlCandidates.isEmpty()) {
                    startDownload(gen, dlCandidates, notifyUser);
                } else {
                    handleLoadFailure(gen, notifyUser, "No downloadable text track found");
                }
            }

            @Override
            public void onError(String reason) {
                handleLoadFailure(gen, notifyUser, reason);
            }
        });
    }

    private void startDownload(
            final int gen,
            final List<TrackSelector.DownloadCandidate> candidates,
            final boolean notifyUser) {
        downloader.download(gen, candidates, new SubtitleDownloader.Callback() {
            @Override
            public void onSuccess(final int cbGen, final String profile, final SubtitleTimeline timeline) {
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (cbGen != downloader.currentGeneration()) {
                            return;
                        }
                        setTimeline(timeline);
                    }
                });
            }

            @Override
            public void onError(final int cbGen, final String reason) {
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        handleLoadFailure(cbGen, notifyUser, reason);
                    }
                });
            }
        });
    }

    private void handleLoadFailure(int gen, boolean notifyUser, String reason) {
        if (gen != downloader.currentGeneration()) {
            return;
        }
        DualSubsLog.w("Dual subtitle load failed: " + reason);
        setTimeline(SubtitleTimeline.EMPTY);
        activeTrackId = null;
        if (notifyUser) {
            dialogs.showLoadError();
        }
    }

    private void mergeHydratedTracks(List<TrackSelector.TrackInfo> hydrated) {
        for (TrackSelector.TrackInfo track : hydrated) {
            if (!track.isHydrated) continue;
            TrackSelector.TrackInfo previous = findTrackById(cachedTracks, track.newTrackId);
            if (previous == null) cachedTracks.add(track);
            else cachedTracks.set(cachedTracks.indexOf(previous), track);
        }
        cachedTracks = TrackSelector.filterDisplayableTracks(cachedTracks);
    }

    private static TrackSelector.TrackInfo findTrackById(List<TrackSelector.TrackInfo> tracks, String id) {
        if (tracks == null || id == null) {
            return null;
        }
        for (int i = 0; i < tracks.size(); i++) {
            TrackSelector.TrackInfo t = tracks.get(i);
            if (t != null && id.equals(t.newTrackId)) {
                return t;
            }
        }
        return null;
    }

    private void openPlayerSettings() {
        final FrameLayout host = hostRef.get();
        final Object expectedSession = sessionRef.get();
        final long expectedPlayableId = activePlayableId;
        if (host == null) {
            return;
        }
        dialogs.showSettings(
                DualSubsRuntime.playerContext(host), prefs, () -> applySettings(host, expectedSession),
                new ArrayList<>(cachedTracks),
                activeTrackId == null ? "" : activeTrackId,
                expectedSession == null ? "狀態：session=無 manifest=無 rawTracks=0 · 等待播放" : diagnostic,
                new DualSubsDialogs.TrackPickerListener() {
                    @Override
                    public void onSelect(TrackSelector.TrackInfo track) {
                        if (isStalePickerCallback(expectedSession, expectedPlayableId)) {
                            return;
                        }
                        if (prefs != null) {
                            prefs.setPreferredTrack(track.language, track.isSdh());
                        }
                        loadTrack(expectedSession, expectedPlayableId, track, true);
                    }

                    @Override
                    public void onEnabledChanged() {
                        if (!isStalePickerCallback(expectedSession, expectedPlayableId)) {
                            refreshDefaults();
                        }
                    }
                });
    }

    private boolean isStalePickerCallback(Object expectedSession, long expectedPlayableId) {
        return sessionRef.get() != expectedSession || activePlayableId != expectedPlayableId ||
                NetflixBridge.getPlayableId(expectedSession) != expectedPlayableId;
    }

    private void clearSelection() {
        downloader.cancelPending();
        activeTrackId = null;
        setTimeline(SubtitleTimeline.EMPTY);
        views.renderText("");
    }
}
