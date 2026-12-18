package app.streamiocast.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;

import androidx.mediarouter.media.MediaRouteSelector;
import androidx.mediarouter.media.MediaRouter;

import com.google.android.gms.cast.Cast;
import com.google.android.gms.cast.CastMediaControlIntent;
import com.google.android.gms.cast.CastStatusCodes;
import com.google.android.gms.cast.MediaError;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadRequestData;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.MediaSeekOptions;
import com.google.android.gms.cast.MediaStatus;
import com.google.android.gms.cast.MediaTrack;
import com.google.android.gms.cast.TextTrackStyle;
import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.SessionManager;
import com.google.android.gms.cast.framework.SessionManagerListener;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;


import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Opened by the cast button in Stremio's player ({@link CastButton}) or instead of an external
 * player ({@link CastHook}). Lets the user pick a Cast device or a DLNA TV ({@link Dlna}), loads the
 * stream there and stays open as the remote control. When it closes, it returns the last position to Stremio like an
 * external player does.
 */
public class CastActivity extends Activity {
    /** Stremio's default seek time for its skip buttons. */
    private static final long SEEK_STEP_MS = 10_000;
    private static final long SUBTITLE_TRACK_ID = 1;
    /**
     * The converter's Matroska stream. Stremio's receiver plays any video/ type in a plain video
     * element, as desktop Stremio casts it. Google's receiver is told MP4, which it plays the same
     * way (the Chromecast reads the container from the data, not the type).
     */
    private static final String CONVERTED_TYPE = "video/x-matroska", CONVERTED_TYPE_GOOGLE = "video/mp4";
    private static final double VOLUME_STEP = 0.05;
    private static final long SUBTITLE_DELAY_STEP_MS = 250;
    private static final long SUBTITLE_DELAY_MAX_MS = 60_000;
    private static final int[] SUBTITLE_SIZES = {50, 75, 100, 125, 150, 175, 200};
    private static final String KEY_SUBTITLE_SIZE = "subtitle_size";
    /** Stremio's receiver's default subtitle size, for 100 %. */
    private static final double RECEIVER_FONT_EM = 3.0;
    private static final int REQUEST_PHONE_PLAYER = 1;

    /** Shared by all launches, so a launch does not leave a thread behind. */
    private static final Executor BACKGROUND = Executors.newSingleThreadExecutor();
    /** The audio converter check, which can take most of a minute: not on BACKGROUND, which starts casts. */
    private static final Executor CONVERTER_CHECK = Executors.newCachedThreadPool();
    /** DLNA commands, one at a time and in order. */
    private static final Executor DLNA_IO = Executors.newSingleThreadExecutor();
    /** Picker ids of DLNA renderers; Cast routes have MediaRouter's ids. */
    private static final String DLNA_PREFIX = "dlna:";
    private static final int DLNA_POLL_MS = 1000;
    /** Polls without the TV starting to play, before saying it may not play the file. */
    private static final int DLNA_START_POLLS = 25;

    /** The TV a stream was sent to, kept while the cast screen is closed so it can reconnect. */
    private static DlnaSession dlnaSession;

    /** A stream sent to a DLNA renderer. Fields are read and written by DLNA_IO and the main thread. */
    private static final class DlnaSession {
        final Dlna.Client client;
        /** The stream as Stremio gave it, to tell whether a launch is for the same video. */
        final String source;
        /** Start position, sent once the TV plays (many refuse a seek before). */
        volatile long pendingSeekMs;
        volatile int seekAttempts;
        volatile boolean playing;
        volatile boolean sawPlaying;
        /** Polls whose position to ignore after a seek: the TV still reports the old one. */
        volatile int skipPositionPolls;
        /** Stopped or finished on the TV, or the TV stopped answering: the next cast shows the picker. */
        boolean ended;
        int pollsWithoutPlaying;
        boolean startWarningShown;

        DlnaSession(Dlna.Client client, String source) {
            this.client = client;
            this.source = source;
        }
    }

    private final Handler main = new Handler(Looper.getMainLooper());

    private Uri streamUri;
    private Intent originalIntent;
    /** Opened by the cast button in Stremio's player. */
    private boolean fromPlayer;
    /** Subtitle that Stremio's player showed, with a link; null for none. */
    private String subtitleUrl;
    private String subtitleLabel;
    private String subtitleLanguage;
    private long subtitleDelayMs;
    /** The delay Stremio's player had, for Reset. */
    private long playerSubtitleDelayMs;
    private int subtitleSizePercent = 100;
    /** Subtitle link the TV got, and whether it went to Stremio's receiver; null for none. */
    private String castSubtitle;
    private boolean castSubtitleToStremio;
    private Dialog subtitlesDialog;
    private CastSubtitlesView subtitlesView;

    private CastContext castContext;
    private MediaRouter router;
    private MediaRouteSelector selector;
    private Dialog pickerDialog;
    private CastDevicesView pickerView;
    /** Whether the picker searched long enough to say no device was found. */
    private boolean pickerTimedOut;
    private final Runnable pickerTimeout = () -> {
        pickerTimedOut = true;
        refreshPicker();
    };
    private AlertDialog errorDialog;

    /** Session the stream was loaded on, so a resumed or second device loads it once. */
    private String loadedSessionId;
    /** Route of the last session, to reconnect with the default receiver. */
    private String lastRouteId;
    /** Route to select once the current session has ended. */
    private String reselectRouteId;
    private boolean triedFallback;
    /** Whether the receiver's error for the current load was shown already. */
    private boolean playbackErrorShown;
    private RemoteMediaClient attachedClient;
    /** Session whose volume the screen shows. */
    private CastSession volumeSession;
    private final Cast.Listener volumeListener = new Cast.Listener() {
        @Override
        public void onVolumeChanged() {
            updateVolume();
        }
    };
    private long lastPositionMs;
    private long durationMs;

    private CastRemoteView remote;

    /** Whether the Chromecast gets the stream through the audio converter ({@link ConvertServer}). */
    private static final int CONVERT_UNKNOWN = 0, CONVERT_CHECKING = 1, CONVERT_ON = 2, CONVERT_OFF = 3;
    private int convertState = CONVERT_UNKNOWN;
    private String convertKey, convertLanIp;
    /** The length of the stream, from the probe: a converted stream has none of its own. */
    private long convertDurationMs;
    /** The start asked of the converter for the loaded stream, and where it really starts (a keyframe). */
    private long convertStartMs = -1, convertOffsetMs;
    /** A converted stream is loading: the old one still reports its own time until it is replaced. */
    private boolean convertLoading;
    /** Whether the converter said where the stream starts; a load for Google's receiver waits for it. */
    private boolean convertOffsetKnown, convertLoadWaiting;
    /** Converted streams that ended early in a row (the source connection lost): loaded again. */
    private int convertEarlyEnds;
    /** Why the converter is not used, for the error dialog; null while it is or before the check. */
    private String convertProblem;
    /** Counts loads, so the result of an older load is ignored. */
    private int loadGeneration;
    /** The address the Chromecast was last given, to tell its status from an older stream's. */
    private String loadingUrl;
    /** Watches whether the converted stream plays: position and since when it has not moved. */
    private long stallPositionMs = -1, stallSinceMs;
    private boolean stallChecking;
    private static final long STALL_MS = 30_000;
    private final Runnable stallWatch = this::checkStall;
    /** After a receiver change on a connected device: the reconnect has not happened in time. */
    private final Runnable reconnectTimeout = () -> {
        if (isGone() || connectedSession() != null || dlnaSession != null) return;
        reselectRouteId = null;
        this.castProblems.add("Google's receiver: the device did not connect again after the switch");
        showCastError("Could not connect to the device again with Google's receiver.");
    };

    /** What went wrong on each receiver in this cast, for the error dialog. */
    private final List<String> castProblems = new ArrayList<>();
    /** The receiver's last media error, described. */
    private String lastMediaError;
    /** The address the Chromecast got, and whether the phone could open it there. */
    private String castUrlShown;
    private String streamCheck;

    private Dlna.Discovery dlnaDiscovery;
    /** Renderers found while this screen is open, by id; main thread. */
    private final Map<String, DlnaXml.Renderer> dlnaRenderers = new LinkedHashMap<>();
    /** Devices that answered the search but cannot play video; main thread. */
    private final Set<String> dlnaOthers = new TreeSet<>();
    private int dlnaVolume = -1;
    private boolean dlnaMute;
    private int dlnaPolls;
    private int dlnaPollFailures;
    private final Runnable dlnaPoll = this::pollDlna;
    /** Google Play services or the Cast framework are not available: DLNA only. */
    private boolean castUnavailable;

    private final MediaRouter.Callback routerCallback = new MediaRouter.Callback() {
        @Override
        public void onRouteAdded(MediaRouter r, MediaRouter.RouteInfo route) {
            refreshPicker();
        }

        @Override
        public void onRouteRemoved(MediaRouter r, MediaRouter.RouteInfo route) {
            refreshPicker();
        }

        @Override
        public void onRouteChanged(MediaRouter r, MediaRouter.RouteInfo route) {
            refreshPicker();
        }
    };

    private final SessionManagerListener<CastSession> sessionListener = new SessionManagerListener<CastSession>() {
        @Override
        public void onSessionStarting(CastSession session) {
            if (dlnaSession != null) stopDlna(true);
            dismissPicker();
            setStatus("Connecting…");
        }

        @Override
        public void onSessionStarted(CastSession session, String sessionId) {
            Log.i(CastHook.TAG, "Session started, receiver " + appIdOf(session));
            main.removeCallbacks(reconnectTimeout);
            loadOn(session);
        }

        @Override
        public void onSessionStartFailed(CastSession session, int error) {
            Log.w(CastHook.TAG, "Session start failed: " + CastStatusCodes.getStatusCodeString(error));
            // Remembered only when the device says it does not know the receiver app.
            boolean receiverMissing = error == CastStatusCodes.APPLICATION_NOT_FOUND;
            castProblems.add(receiverName(ReceiverChoice.current(CastActivity.this)) + ": did not start ("
                    + CastStatusCodes.getStatusCodeString(error) + ")");
            if (error != CastStatusCodes.CANCELED
                    && tryFallback(CastStatusCodes.getStatusCodeString(error), receiverMissing)) return;
            showCastError("Could not start casting (" + CastStatusCodes.getStatusCodeString(error) + ").");
        }

        @Override
        public void onSessionResuming(CastSession session, String sessionId) {
            dismissPicker();
            setStatus("Reconnecting…");
        }

        @Override
        public void onSessionResumed(CastSession session, boolean wasSuspended) {
            if (dlnaSession != null && !dlnaSession.ended) {
                // A saved Cast session came back while a TV plays: the TV was picked, leave the Chromecast.
                if (castContext != null) castContext.getSessionManager().endCurrentSession(true);
                return;
            }
            loadOn(session);
        }

        @Override
        public void onSessionResumeFailed(CastSession session, int error) {
            showPicker();
        }

        @Override
        public void onSessionEnding(CastSession session) {
        }

        @Override
        public void onSessionEnded(CastSession session, int error) {
            loadedSessionId = null;
            if (reselectRouteId != null) {
                main.removeCallbacks(reselectTimeout);
                String routeId = reselectRouteId;
                reselectRouteId = null;
                if (remote != null) {
                    remote.setDevice(null);
                    remote.setBuffering(true);
                }
                // Give MediaRouter a moment to unselect the old route.
                main.postDelayed(() -> selectRoute(routeId), 500);
                return;
            }
            SubtitleFeed.stop();
            if (subtitlesDialog != null) subtitlesDialog.dismiss();
            showStopped();
        }

        @Override
        public void onSessionSuspended(CastSession session, int reason) {
            setStatus("Connection lost, reconnecting…");
        }
    };

    private final RemoteMediaClient.Callback mediaCallback = new RemoteMediaClient.Callback() {
        @Override
        public void onStatusUpdated() {
            updateControls();
        }

        @Override
        public void onMediaError(MediaError error) {
            StringBuilder d = new StringBuilder();
            if (error.getType() != null) d.append(error.getType());
            if (error.getReason() != null) d.append(d.length() > 0 ? ", " : "").append(error.getReason());
            if (error.getDetailedErrorCode() != null) d.append(d.length() > 0 ? ", code " : "code ").append(error.getDetailedErrorCode());
            lastMediaError = d.toString();
            Log.w(CastHook.TAG, "Media error: " + lastMediaError);
        }
    };

    /** Reconnects if the session does not report its end after a receiver change. */
    private final Runnable reselectTimeout = () -> {
        if (reselectRouteId == null) return;
        String routeId = reselectRouteId;
        reselectRouteId = null;
        selectRoute(routeId);
    };

    private final RemoteMediaClient.ProgressListener progressListener = (progressMs, totalMs) -> {
        // While loading, after an error or after the session ended, the position reads 0: keep the
        // last real one, which Stremio saves and a retry starts from.
        RemoteMediaClient client = attachedClient;
        int state = client == null ? MediaStatus.PLAYER_STATE_UNKNOWN : client.getPlayerState();
        boolean playing = state == MediaStatus.PLAYER_STATE_PLAYING || state == MediaStatus.PLAYER_STATE_PAUSED
                || state == MediaStatus.PLAYER_STATE_BUFFERING;
        if (!playing) return;
        if (converting()) {
            // The converted stream starts at convertOffsetMs and has no length of its own.
            if (convertLoading) return;
            lastPositionMs = convertOffsetMs + progressMs;
            if (progressMs > 30_000) convertEarlyEnds = 0;
            if (convertDurationMs > 0) durationMs = convertDurationMs;
        } else {
            if (totalMs <= 0) return;
            lastPositionMs = progressMs;
            durationMs = totalMs;
        }
        updateProgress();
        updateResult();
        SubtitleFeed.tick();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(CastUi.BACKGROUND);
        getWindow().setNavigationBarColor(CastUi.BACKGROUND);
        Intent intent = getIntent();
        streamUri = intent.getData();
        lastPositionMs = intent.getLongExtra(CastHook.EXTRA_POSITION_MS, 0);
        originalIntent = intent.getParcelableExtra(CastHook.EXTRA_ORIGINAL_INTENT);
        fromPlayer = intent.getBooleanExtra(CastHook.EXTRA_FROM_PLAYER, false);
        subtitleUrl = intent.getStringExtra(CastHook.EXTRA_SUBTITLE_URL);
        subtitleLabel = intent.getStringExtra(CastHook.EXTRA_SUBTITLE_LABEL);
        subtitleLanguage = intent.getStringExtra(CastHook.EXTRA_SUBTITLE_LANGUAGE);
        subtitleDelayMs = intent.getLongExtra(CastHook.EXTRA_SUBTITLE_DELAY_MS, 0);
        playerSubtitleDelayMs = subtitleDelayMs;
        subtitleSizePercent = ReceiverChoice.prefs(this).getInt(KEY_SUBTITLE_SIZE, 100);

        if (streamUri == null) {
            finish();
            return;
        }

        buildUi();
        updateReceiverButton();
        // However the activity closes, Stremio gets the last position.
        updateResult();
        setStatus("Looking for devices…");
        if (dlnaSession != null && dlnaSession.ended) dlnaSession = null;
        if (dlnaSession != null) {
            resumeDlna();
        } else {
            // TVs answer in about a second, so the search starts before the Cast framework is ready.
            startDlnaDiscovery();
        }

        // Which receiver to use depends on the audio, so the check runs while devices are found.
        if (dlnaSession == null) startConverterCheck();

        // Remapping walks a few thousand fields, so it runs off the main thread, before any
        // Cast or MediaRouter class reads its resources.
        BACKGROUND.execute(() -> {
            LibraryResources.remap(getApplicationContext());
            main.post(this::startCast);
        });
    }

    private boolean isGone() {
        return isFinishing() || isDestroyed();
    }

    private void startCast() {
        if (isGone()) return;
        try {
            // Not activity-scoped listeners: those are dropped in onStop, and the user may leave
            // the activity before CastContext is ready.
            CastContext.getSharedInstance(this, BACKGROUND)
                    .addOnSuccessListener(main::post, this::onCastContext)
                    .addOnFailureListener(main::post, e -> onCastUnavailable(e));
        } catch (Throwable t) {
            onCastUnavailable(t);
        }
    }

    /** Without the Cast framework, DLNA TVs can still be used. */
    private void onCastUnavailable(Throwable t) {
        Log.e(CastHook.TAG, "CastContext failed, DLNA only", t);
        castUnavailable = true;
        if (isGone() || dlnaSession != null) return;
        showPicker();
        setStatus("Chromecast is not available (Google Play services missing or out of date). TVs can still be used.");
    }

    private void onCastContext(CastContext context) {
        if (isGone()) return;
        castContext = context;
        SessionManager sessions = context.getSessionManager();
        sessions.addSessionManagerListener(sessionListener, CastSession.class);
        CastSession current = sessions.getCurrentCastSession();
        // A fallback after a playback error was for that cast only.
        ReceiverChoice.newCast();
        castProblems.clear();
        if (!isActive(current)) ReceiverChoice.apply(this, context);
        updateReceiverButton();
        if (dlnaSession != null && !dlnaSession.ended) {
            // Playing on a TV: resumeDlna took over, and the TV search is not needed.
            stopDlnaDiscovery();
            return;
        } else if (current != null && current.isConnected()) {
            loadOn(current);
        } else if (current != null && (current.isConnecting() || current.isResuming())) {
            // The listener loads the stream once the session is up, or shows the picker.
            setStatus("Connecting…");
        } else {
            showPicker();
        }
    }

    // region Device picker

    private void showPicker() {
        if (isGone()) return;
        if (castContext != null) {
            ensureRouter();
            router.addCallback(selector, routerCallback, MediaRouter.CALLBACK_FLAG_PERFORM_ACTIVE_SCAN);
        }
        startDlnaDiscovery();

        if (pickerDialog == null) {
            pickerView = new CastDevicesView(this, new CastDevicesView.Listener() {
                @Override
                public void onDevice(CastDevicesView.Device device) {
                    onPickerItem(device.id);
                }

                @Override
                public void onPlayOnPhone() {
                    playOnPhone();
                }

                @Override
                public void onStopCasting() {
                    dismissPicker();
                    stopCasting();
                }

                @Override
                public void onCancel() {
                    pickerDialog.cancel();
                }
            });
            pickerDialog = CastUi.dialog(this, pickerView);
            pickerDialog.setOnCancelListener(dialog -> onPickerCancelled());
        }
        if (!pickerDialog.isShowing()) {
            pickerTimedOut = false;
            main.removeCallbacks(pickerTimeout);
            main.postDelayed(pickerTimeout, 15_000);
        }
        refreshPicker();
        if (!pickerDialog.isShowing()) pickerDialog.show();
        setStatus("Pick a device");
    }

    private void ensureRouter() {
        if (router == null) router = MediaRouter.getInstance(this);
        if (selector == null) {
            selector = new MediaRouteSelector.Builder()
                    .addControlCategory(CastMediaControlIntent.categoryForCast(ReceiverChoice.current(this)))
                    .build();
        }
    }

    private void refreshPicker() {
        if (pickerView == null) return;
        List<CastDevicesView.Device> devices = new ArrayList<>();
        if (router != null && selector != null && castContext != null) {
            boolean casting = isCastSessionActive();
            for (MediaRouter.RouteInfo route : router.getRoutes()) {
                if (route.isEnabled() && !route.isDefaultOrBluetooth() && route.matchesSelector(selector)) {
                    boolean connecting = route.isConnecting();
                    boolean connected = !connecting && route.isSelected() && casting;
                    devices.add(new CastDevicesView.Device(route.getId(), route.getName(), route.getDescription(),
                            connected, connecting));
                }
            }
        }
        DlnaSession dlna = dlnaSession;
        for (DlnaXml.Renderer renderer : dlnaRenderers.values()) {
            boolean connected = dlna != null && dlna.client.renderer.id.equals(renderer.id);
            devices.add(new CastDevicesView.Device(DLNA_PREFIX + renderer.id, renderer.name,
                    connected ? "Playing (DLNA)" : "DLNA", connected, false));
        }
        pickerView.setHint(searchHint());
        pickerView.setDevices(devices, devices.isEmpty() && !pickerTimedOut);
    }

    /** What the TV search saw, to tell why a TV is not listed. */
    private String searchHint() {
        String ip = MediaUrls.lanIpv4(this);
        if (ip == null) return "The phone is not on Wi-Fi.";
        StringBuilder hint = new StringBuilder("Phone on Wi-Fi at ").append(ip).append(". ");
        if (dlnaOthers.isEmpty()) {
            hint.append("No device answered the TV search. On the TV, turn on DLNA or content sharing "
                    + "(on Hisense: Content Sharing). Some routers keep Wi-Fi devices apart (guest network, "
                    + "client or AP isolation).");
        } else {
            hint.append("These answered but cannot play video: ").append(String.join(", ", dlnaOthers)).append('.');
        }
        if (castUnavailable) hint.append(" Chromecast needs Google Play services.");
        return hint.toString();
    }

    private void onPickerItem(String routeId) {
        if (routeId.startsWith(DLNA_PREFIX)) {
            DlnaXml.Renderer renderer = dlnaRenderers.get(routeId.substring(DLNA_PREFIX.length()));
            if (renderer != null) castToDlna(renderer);
            return;
        }
        if (router == null) return;
        if (dlnaSession != null) stopDlna(true);
        castProblems.clear();
        MediaRouter.RouteInfo route = null;
        for (MediaRouter.RouteInfo candidate : router.getRoutes()) {
            if (candidate.getId().equals(routeId)) route = candidate;
        }
        if (route == null) return;
        dismissPicker();
        lastRouteId = route.getId();
        CastSession current = castContext == null ? null : castContext.getSessionManager().getCurrentCastSession();
        if (route.isSelected() && current != null && current.isConnected()) {
            // Selecting the selected route again does nothing: use its session.
            loadOn(current);
            return;
        }
        selectRoute(route.getId());
    }

    private void selectRoute(String routeId) {
        if (isGone()) return;
        ensureRouter();
        for (MediaRouter.RouteInfo route : router.getRoutes()) {
            if (route.getId().equals(routeId)) {
                setStatus("Connecting to " + route.getName() + "…");
                if (route.isSelected()) {
                    // Selecting it again does nothing; unselect first, then select it.
                    router.unselect(MediaRouter.UNSELECT_REASON_STOPPED);
                    main.postDelayed(() -> {
                        if (!isGone()) router.selectRoute(route);
                    }, 500);
                } else {
                    // The Cast framework listens to MediaRouter and starts the session for it,
                    // ending the current one if there is one.
                    router.selectRoute(route);
                }
                return;
            }
        }
        showPicker();
    }

    /**
     * Stremio's receiver did not start or could not play: switch to Google's Default Media
     * Receiver, once. Returns whether it is retrying.
     */
    private boolean tryFallback(String reason, boolean remember) {
        if (triedFallback || castContext == null || !ReceiverChoice.canFallBack(this)) return false;
        Log.w(CastHook.TAG, "Stremio's receiver failed (" + reason + "), switching to the Default Media Receiver");
        // Ends the session and reconnects to the same device with Google's Default Media Receiver.
        triedFallback = true;
        ReceiverChoice.useFallback(this, remember);
        setStatus("Stremio's receiver did not work (" + reason + "). Trying Google's receiver…");

        ensureRouter();
        String routeId = lastRouteId != null ? lastRouteId : router.getSelectedRoute().getId();
        selector = null;
        loadedSessionId = null;
        boolean hadSession = isCastSessionActive();
        // Set before the receiver changes: changing it ends the session, and onSessionEnded reconnects.
        if (hadSession) {
            reselectRouteId = routeId;
            main.postDelayed(reselectTimeout, 5000);
        }
        ReceiverChoice.apply(this, castContext);
        updateReceiverButton();
        main.removeCallbacks(reconnectTimeout);
        main.postDelayed(reconnectTimeout, 20_000);
        if (hadSession) {
            castContext.getSessionManager().endCurrentSession(true);
        } else {
            main.postDelayed(() -> selectRoute(routeId), 500);
        }
        return true;
    }

    /** Cancelling the first picker closes the activity; later ones leave the current session. */
    private void onPickerCancelled() {
        stopDiscovery();
        if (!isCasting()) finishWithResult();
    }

    private void dismissPicker() {
        stopDiscovery();
        if (pickerDialog != null && pickerDialog.isShowing()) pickerDialog.dismiss();
    }

    private void stopDiscovery() {
        main.removeCallbacks(pickerTimeout);
        if (router != null) router.removeCallback(routerCallback);
        stopDlnaDiscovery();
    }

    /** Casting to a Chromecast or a DLNA TV. */
    private boolean isCasting() {
        return dlnaSession != null && !dlnaSession.ended || isCastSessionActive();
    }

    private boolean isCastSessionActive() {
        return castContext != null && isActive(castContext.getSessionManager().getCurrentCastSession());
    }

    private static boolean isActive(CastSession session) {
        return session != null && (session.isConnected() || session.isConnecting() || session.isResuming());
    }

    // endregion

    // region Loading and controls

    private void loadOn(CastSession session) {
        if (isGone()) return;
        dismissPicker();
        RemoteMediaClient client = session.getRemoteMediaClient();
        if (client == null) {
            showError("The Cast device did not open a media channel.");
            return;
        }
        if (client != attachedClient) {
            if (attachedClient != null) {
                attachedClient.unregisterCallback(mediaCallback);
                attachedClient.removeProgressListener(progressListener);
            }
            client.registerCallback(mediaCallback);
            client.addProgressListener(progressListener, 1000);
            attachedClient = client;
        }
        remote.setDevice(deviceName(session));
        if (session != volumeSession) {
            if (volumeSession != null) volumeSession.removeCastListener(volumeListener);
            session.addCastListener(volumeListener);
            volumeSession = session;
        }
        updateVolume();
        if (router != null && !router.getSelectedRoute().isDefaultOrBluetooth()) lastRouteId = router.getSelectedRoute().getId();

        String sessionId = session.getSessionId();
        if (sessionId != null && sessionId.equals(loadedSessionId)) return;

        String url = streamUri.toString();
        String lanIp = MediaUrls.lanIpv4(this);
        String castUrl = MediaUrls.rewriteLoopback(url, lanIp);
        if (lanIp == null && MediaUrls.isLoopback(url)) {
            showError("Connect the phone to Wi-Fi: the Chromecast cannot reach this stream otherwise.");
            return;
        }
        // Through the audio converter when the Chromecast cannot play the audio (DD+, AC3, DTS):
        // the video is copied, the audio becomes AAC.
        startConverterCheck();
        if (convertState == CONVERT_CHECKING) {
            setStatus("Checking the audio…");
            return;
        }
        boolean stremioReceiver = !CastConfig.DEFAULT_MEDIA_RECEIVER.equals(appIdOf(session));
        boolean converted = converting();
        if (converted) {
            if (convertStartMs != lastPositionMs) startConvertAt(lastPositionMs);
            if (!convertOffsetKnown && !stremioReceiver) {
                // Google's receiver gets its subtitle link only with the load: wait for the real start.
                convertLoadWaiting = true;
                setStatus("Loading…");
                return;
            }
            castUrl = MediaUrls.convertUrl(url, convertLanIp, convertKey, convertStartMs);
        }

        loadedSessionId = sessionId;
        playbackErrorShown = false;
        lastMediaError = null;
        loadingUrl = castUrl;
        int generation = ++loadGeneration;
        // The converter checked its own stream already, and a probe would start another ffmpeg.
        if (!converted) checkStream(castUrl);

        // Casting goes on with Stremio closed: the converter and the subtitles run in this service.
        CastService.start(this, session.getCastDevice() != null ? session.getCastDevice().getFriendlyName() : null);
        String subtitle = stremioReceiver ? MediaUrls.subtitleUrl(subtitleUrl, "127.0.0.1", 0)
                : receiverSubtitleUrl(lanIp);
        castSubtitle = subtitle;
        castSubtitleToStremio = stremioReceiver;
        remote.setSubtitlesVisible(subtitle != null);
        refreshSubtitlesPanel();

        MediaInfo current = client.getMediaInfo();
        // After a seek, the same converted link (back to where it started) has to start again.
        boolean seeking = converted && convertLoading;
        if (current != null && castUrl.equals(current.getContentId()) && !seeking) {
            client.play();
            if (stremioReceiver) sendSubtitle(session, subtitle);
            setStatus("Playing");
            return;
        }

        MediaMetadata metadata = new MediaMetadata(MediaMetadata.MEDIA_TYPE_MOVIE);
        metadata.putString(MediaMetadata.KEY_TITLE, MediaUrls.titleFrom(streamUri));
        if (converted) {
            // Stremio's receiver shows its time bar from these, as desktop Stremio sends them for a
            // converted stream: where it starts (s) and how long the whole video is (ms).
            metadata.putDouble("seekTime", convertOffsetMs / 1000.0);
            if (convertDurationMs > 0) metadata.putDouble("duration", convertDurationMs);
        }
        MediaInfo.Builder infoBuilder = new MediaInfo.Builder(castUrl)
                .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
                .setContentType(converted ? (stremioReceiver ? CONVERTED_TYPE : CONVERTED_TYPE_GOOGLE)
                        : MediaUrls.guessContentType(castUrl))
                .setMetadata(metadata);
        if (converted && convertDurationMs > 0) infoBuilder.setStreamDuration(convertDurationMs);
        MediaLoadRequestData.Builder requestBuilder = new MediaLoadRequestData.Builder()
                .setAutoplay(true)
                // A converted stream starts where it was asked to: its own time starts at 0.
                .setCurrentTime(converted ? 0 : lastPositionMs);
        // Google's receiver shows a standard text track. Stremio's reads subtitles from a message
        // after the load (sendSubtitle): for plain video it ignores the tracks of the load request.
        if (subtitle != null && !stremioReceiver) {
            MediaTrack track = new MediaTrack.Builder(SUBTITLE_TRACK_ID, MediaTrack.TYPE_TEXT)
                    .setSubtype(MediaTrack.SUBTYPE_SUBTITLES)
                    .setContentId(subtitle)
                    .setContentType("text/vtt")
                    .setName(subtitleLabel)
                    .setLanguage(subtitleLanguage)
                    .build();
            List<MediaTrack> tracks = new ArrayList<>();
            tracks.add(track);
            infoBuilder.setMediaTracks(tracks);
            infoBuilder.setTextTrackStyle(textTrackStyle());
            requestBuilder.setActiveTrackIds(new long[]{SUBTITLE_TRACK_ID});
        }
        MediaLoadRequestData request = requestBuilder.setMediaInfo(infoBuilder.build()).build();

        Log.i(CastHook.TAG, "Loading " + castUrl + " at " + lastPositionMs + " ms");
        setStatus("Loading…");
        main.removeCallbacks(stallWatch);
        if (converted) {
            stallPositionMs = -1;
            stallChecking = false;
            main.postDelayed(stallWatch, 5000);
        }
        convertLoading = converted;
        client.load(request).setResultCallback(result -> {
            // A later load (the raw stream after a converter failure, another receiver) replaced it.
            if (generation != loadGeneration || isGone()) return;
            convertLoading = false;
            if (result.getStatus().isSuccess()) {
                // castSubtitle, not the local subtitle: a DLNA cast may have cleared it meanwhile.
                if (stremioReceiver) sendSubtitle(session, castSubtitle);
                // The receiver may be buffering still: show its state, not "Playing".
                setStatus("Playing");
                updateControls();
            } else {
                String reason = CastStatusCodes.getStatusCodeString(result.getStatus().getStatusCode());
                Log.w(CastHook.TAG, "Load failed: " + reason);
                castProblems.add(receiverName(appIdOf(session)) + ": could not load" + (converted ? " the converted stream" : "")
                        + " (" + reason + (lastMediaError != null ? "; " + lastMediaError : "") + ")");
                loadedSessionId = null;
                if (converted) {
                    playOriginal(session, "load failed");
                    return;
                }
                if (tryFallback(reason, false)) return;
                showCastError("The Cast device could not load the stream (" + reason + ").");
            }
        });
    }

    /**
     * Stremio's receiver: the subtitle goes through the Cast connection ({@link SubtitleFeed}), with
     * the delay and size, which the receiver applies itself. {@code url} is the subtitle on the
     * phone (Stremio's server), or null for none.
     */
    private void sendSubtitle(CastSession session, String url) {
        if (url == null) {
            SubtitleFeed.clear(session);
            return;
        }
        // A converted stream's time 0 is convertOffsetMs of the original: the cues move with it.
        SubtitleFeed.show(url, converting() ? convertOffsetMs : 0, subtitleDelayMs, receiverFontSize());
    }

    /**
     * Google's receiver: a subtitle link for the load, with the delay in it (Stremio's server). A
     * converted stream's time 0 is {@link #convertOffsetMs} of the original, so the converter serves
     * its subtitle moved that much earlier.
     */
    private String receiverSubtitleUrl(String lanIp) {
        if (!converting()) return MediaUrls.subtitleUrl(subtitleUrl, lanIp, subtitleDelayMs);
        String onPhone = MediaUrls.subtitleUrl(subtitleUrl, "127.0.0.1", subtitleDelayMs);
        return onPhone == null || lanIp == null ? null
                : MediaUrls.convertSubtitleUrl(onPhone, convertLanIp, convertKey, convertOffsetMs);
    }

    private RemoteMediaClient client() {
        if (castContext == null) return null;
        CastSession session = castContext.getSessionManager().getCurrentCastSession();
        return session == null ? null : session.getRemoteMediaClient();
    }

    private void updateControls() {
        RemoteMediaClient client = client();
        if (client == null) return;
        MediaStatus status = client.getMediaStatus();
        if (status == null) return;
        switch (status.getPlayerState()) {
            case MediaStatus.PLAYER_STATE_PLAYING:
                setStatus("Playing");
                remote.setBuffering(false);
                remote.setPlaying(true);
                break;
            case MediaStatus.PLAYER_STATE_PAUSED:
                setStatus("Paused");
                remote.setBuffering(false);
                remote.setPlaying(false);
                break;
            case MediaStatus.PLAYER_STATE_BUFFERING:
            case MediaStatus.PLAYER_STATE_LOADING:
                setStatus("Buffering…");
                remote.setBuffering(true);
                break;
            case MediaStatus.PLAYER_STATE_IDLE:
                remote.setBuffering(false);
                remote.setPlaying(false);
                MediaInfo idleMedia = status.getMediaInfo();
                // An error of a stream that was replaced already (the converted one, before the retry).
                boolean olderStream = idleMedia != null && loadingUrl != null && !loadingUrl.equals(idleMedia.getContentId());
                if (status.getIdleReason() == MediaStatus.IDLE_REASON_ERROR && !olderStream) {
                    if (!playbackErrorShown) {
                        playbackErrorShown = true;
                        CastSession session = connectedSession();
                        castProblems.add((session == null ? "Receiver" : receiverName(appIdOf(session)))
                                + ": playback error" + (convertState == CONVERT_ON ? " with the converted stream" : "")
                                + (lastMediaError != null ? " (" + lastMediaError + ")" : ""));
                        if (convertState == CONVERT_ON && session != null) {
                            playOriginal(session, "playback error");
                            return;
                        }
                        if (!tryFallback("playback error", false)) showCastError("The Cast device could not play the stream.");
                    }
                } else if (status.getIdleReason() == MediaStatus.IDLE_REASON_FINISHED) {
                    // A converted stream ends early when ffmpeg lost the source: go on from there.
                    CastSession session = connectedSession();
                    if (converting() && !olderStream && session != null && convertDurationMs > 0
                            && lastPositionMs < convertDurationMs - 60_000 && convertEarlyEnds < 3) {
                        convertEarlyEnds++;
                        Log.w(CastHook.TAG, "Converted stream ended at " + lastPositionMs + " of "
                                + convertDurationMs + " ms, loading it again");
                        loadedSessionId = null;
                        convertLoading = true;
                        loadOn(session);
                        return;
                    }
                    setStatus("Finished");
                }
                break;
            default:
                break;
        }
    }

    private void updateProgress() {
        if (remote != null) remote.setProgress(lastPositionMs, durationMs);
    }

    // region Subtitle timing and size

    private void showSubtitles() {
        if (isGone() || castSubtitle == null) return;
        if (subtitlesDialog == null) {
            subtitlesView = new CastSubtitlesView(this, new CastSubtitlesView.Listener() {
                @Override
                public void onDelayStep(int direction) {
                    long delay = subtitleDelayMs + direction * SUBTITLE_DELAY_STEP_MS;
                    subtitleDelayMs = Math.max(-SUBTITLE_DELAY_MAX_MS, Math.min(SUBTITLE_DELAY_MAX_MS, delay));
                    applySubtitleSettings();
                }

                @Override
                public void onSizeStep(int direction) {
                    int index = 0;
                    while (index < SUBTITLE_SIZES.length - 1 && SUBTITLE_SIZES[index] < subtitleSizePercent) index++;
                    index = Math.max(0, Math.min(SUBTITLE_SIZES.length - 1, index + direction));
                    subtitleSizePercent = SUBTITLE_SIZES[index];
                    applySubtitleSettings();
                }

                @Override
                public void onReset() {
                    subtitleDelayMs = playerSubtitleDelayMs;
                    subtitleSizePercent = 100;
                    applySubtitleSettings();
                }

                @Override
                public void onDone() {
                    subtitlesDialog.dismiss();
                }
            });
            subtitlesDialog = CastUi.dialog(this, subtitlesView);
        }
        refreshSubtitlesPanel();
        if (!subtitlesDialog.isShowing()) subtitlesDialog.show();
    }

    private void refreshSubtitlesPanel() {
        if (subtitlesView == null) return;
        String name = subtitleLabel != null ? subtitleLabel : subtitleLanguage;
        subtitlesView.setValues(name, subtitleDelayMs, castSubtitleToStremio, subtitleSizePercent);
    }

    /** Sends the timing and size to the TV: Stremio's receiver takes both live, Google's the size. */
    private void applySubtitleSettings() {
        ReceiverChoice.prefs(this).edit().putInt(KEY_SUBTITLE_SIZE, subtitleSizePercent).apply();
        refreshSubtitlesPanel();
        CastSession session = connectedSession();
        if (session == null || castSubtitle == null) return;
        if (castSubtitleToStremio) {
            sendSubtitle(session, castSubtitle);
        } else {
            RemoteMediaClient client = session.getRemoteMediaClient();
            if (client != null) client.setTextTrackStyle(textTrackStyle());
        }
    }

    private String receiverFontSize() {
        return String.format(Locale.ROOT, "%.2fem", RECEIVER_FONT_EM * subtitleSizePercent / 100.0);
    }

    private TextTrackStyle textTrackStyle() {
        TextTrackStyle style = TextTrackStyle.fromSystemSettings(this);
        style.setFontScale(subtitleSizePercent / 100f);
        return style;
    }

    // endregion

    private CastSession connectedSession() {
        if (castContext == null) return null;
        CastSession session = castContext.getSessionManager().getCurrentCastSession();
        return session != null && session.isConnected() ? session : null;
    }

    private void updateVolume() {
        if (remote == null || dlnaSession != null) return;
        CastSession session = connectedSession();
        if (session == null) {
            remote.setVolume(-1, false);
            return;
        }
        remote.setVolume(session.getVolume(), session.isMute());
    }

    /** @return The level set, 0 to 1, or -1 without a connected device. */
    private double setVolume(double level) {
        if (dlnaSession != null) return setDlnaVolume(level);
        CastSession session = connectedSession();
        if (session == null) return -1;
        level = Math.max(0, Math.min(1, level));
        try {
            if (session.isMute() && level > 0) session.setMute(false);
            session.setVolume(level);
        } catch (Exception e) {
            Log.w(CastHook.TAG, "Volume failed", e);
        }
        return level;
    }

    private void toggleMute() {
        if (dlnaSession != null) {
            toggleDlnaMute();
            return;
        }
        CastSession session = connectedSession();
        if (session == null) return;
        try {
            session.setMute(!session.isMute());
        } catch (Exception e) {
            Log.w(CastHook.TAG, "Mute failed", e);
        }
    }

    /** While casting, the phone's volume buttons change the TV's volume, as in other Cast apps. */
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        if ((key == KeyEvent.KEYCODE_VOLUME_UP || key == KeyEvent.KEYCODE_VOLUME_DOWN)
                && dlnaSession != null && dlnaSession.client.hasVolume() && dlnaVolume >= 0) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                double step = key == KeyEvent.KEYCODE_VOLUME_UP ? VOLUME_STEP : -VOLUME_STEP;
                setDlnaVolume(dlnaVolume / 100.0 + step);
            }
            return true;
        }
        CastSession session = connectedSession();
        if ((key == KeyEvent.KEYCODE_VOLUME_UP || key == KeyEvent.KEYCODE_VOLUME_DOWN) && session != null) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                double step = key == KeyEvent.KEYCODE_VOLUME_UP ? VOLUME_STEP : -VOLUME_STEP;
                double level = setVolume(session.getVolume() + step);
                if (remote != null && level >= 0) remote.setVolume(level, false);
            }
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private void seekBy(long deltaMs) {
        if (dlnaSession != null || converting()) {
            seekTo(lastPositionMs + deltaMs);
            return;
        }
        RemoteMediaClient client = client();
        if (client != null) seekTo(client.getApproximateStreamPosition() + deltaMs);
    }

    private void seekTo(long positionMs) {
        if (dlnaSession != null) {
            seekDlna(positionMs);
            return;
        }
        if (converting()) {
            seekConverted(positionMs);
            return;
        }
        RemoteMediaClient client = client();
        if (client != null) client.seek(new MediaSeekOptions.Builder().setPosition(Math.max(0, positionMs)).build());
    }

    private void togglePlayback() {
        if (dlnaSession != null) {
            toggleDlnaPlayback();
            return;
        }
        RemoteMediaClient client = client();
        if (client != null) client.togglePlayback();
    }

    private void stopCasting() {
        if (dlnaSession != null) stopDlna(true);
        if (castContext != null) castContext.getSessionManager().endCurrentSession(true);
        SubtitleFeed.stop();
        CastService.stop(this);
        finishWithResult();
    }

    // endregion

    /** Opens the player Stremio would have opened and passes its result back to Stremio. */
    private void playOnPhone() {
        dismissPicker();
        if (dlnaSession != null) stopDlna(true);
        if (castContext != null) castContext.getSessionManager().endCurrentSession(true);
        if (originalIntent == null) {
            // From the cast button: Stremio's player is behind this activity, at the position.
            finishWithResult();
            return;
        }
        try {
            startActivityForResult(originalIntent, REQUEST_PHONE_PLAYER);
            setStatus("Playing on this phone…");
        } catch (ActivityNotFoundException e) {
            Log.w(CastHook.TAG, "No external player", e);
            showError("No video player is installed on this phone.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_PHONE_PLAYER) {
            setResult(resultCode, data);
            finish();
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    /**
     * Whether the Chromecast gets the stream through the patch's audio converter ({@link ConvertServer}):
     * Chromecasts cannot decode the DD+, AC3, DTS or TrueHD audio of most releases. As desktop Stremio
     * does, ffmpeg copies the video and converts the audio to stereo AAC, in one Matroska stream that
     * Stremio's receiver plays like any video. Runs once per cast screen, from its start.
     */
    private void startConverterCheck() {
        if (convertState != CONVERT_UNKNOWN) return;
        String url = streamUri.toString();
        String lanIp = MediaUrls.lanIpv4(this);
        String missing = Ffmpeg.missing(this);
        if (missing != null) {
            convertState = CONVERT_OFF;
            convertProblem = missing;
        } else if (MediaUrls.isPlaylist(url)) {
            convertState = CONVERT_OFF;
            convertProblem = "the stream is a playlist";
        } else if (lanIp == null) {
            convertState = CONVERT_OFF;
            convertProblem = "the phone has no Wi-Fi address";
        } else {
            convertState = CONVERT_CHECKING;
            Context app = getApplicationContext();
            long at = lastPositionMs;
            CONVERTER_CHECK.execute(() -> {
                // Only when the Chromecast cannot play the audio: otherwise the stream goes as it is,
                // with its byte ranges, so the TV seeks in it by itself.
                Ffmpeg.Codecs codecs = Ffmpeg.checkCodecs(url);
                String problem = codecs.whyNot;
                String key = null;
                if (problem == null) {
                    // The converter runs in CastService, which keeps it going with Stremio closed.
                    CastService.start(app, null);
                    boolean up = false;
                    for (int i = 0; i < 25 && !(up = Ffmpeg.ping()); i++) {
                        try {
                            Thread.sleep(200);
                        } catch (InterruptedException e) {
                            break;
                        }
                    }
                    // Android may refuse the service (an app in the background, some phones): then
                    // here, for as long as Android lets the app run.
                    if (!up && !Ffmpeg.startServer(app)) problem = "the converter did not start";
                    key = Ffmpeg.key(app);
                    if (problem == null && key == null) problem = "no converter key";
                }
                if (problem == null) problem = Ffmpeg.checkConverted(app, MediaUrls.convertUrl(url, lanIp, key, at));
                Log.i(CastHook.TAG, "Audio converter: " + (problem == null ? "ok" : problem));
                String result = problem;
                String convertKey = key;
                main.post(() -> onConverterChecked(convertKey, lanIp, codecs.durationMs, result));
            });
        }
    }

    /** The converter check is done: load on the device if it connected meanwhile. */
    private void onConverterChecked(String key, String lanIp, long durationMs, String problem) {
        if (isGone() || convertState != CONVERT_CHECKING) return;
        convertKey = key;
        convertLanIp = lanIp;
        convertDurationMs = durationMs;
        if (durationMs > 0) this.durationMs = durationMs;
        convertProblem = problem;
        convertState = problem == null ? CONVERT_ON : CONVERT_OFF;
        CastSession connected = connectedSession();
        if (connected != null) loadOn(connected);
    }

    /**
     * A converted stream starts at the keyframe before the asked position (the video is copied, so
     * ffmpeg cannot cut elsewhere). Until the converter says which, the asked position stands in;
     * the lookup runs next to the load, as it reads the same part of the stream.
     */
    private void startConvertAt(long positionMs) {
        convertStartMs = positionMs;
        convertOffsetMs = positionMs;
        convertOffsetKnown = positionMs <= 0;
        if (convertOffsetKnown) return;
        String url = streamUri.toString();
        String key = convertKey;
        CONVERTER_CHECK.execute(() -> {
            long start = Ffmpeg.convertStartMs(url, key, positionMs);
            main.post(() -> {
                if (isGone() || !converting() || convertStartMs != positionMs) return;
                convertOffsetKnown = true;
                CastSession session = connectedSession();
                if (convertLoadWaiting) {
                    convertLoadWaiting = false;
                    if (start >= 0) convertOffsetMs = start;
                    if (session != null) loadOn(session);
                    return;
                }
                if (start < 0) {
                    Log.w(CastHook.TAG, "The converter did not say where the stream starts; using " + positionMs + " ms");
                    return;
                }
                convertOffsetMs = start;
                // Google's receiver has its subtitle link from the load; Stremio's gets the cues moved.
                if (castSubtitle != null && castSubtitleToStremio) SubtitleFeed.setShift(start);
            });
        });
    }

    /** Whether the stream goes through the converter: its time 0 is {@link #convertOffsetMs} of the original. */
    private boolean converting() {
        return convertState == CONVERT_ON && dlnaSession == null;
    }

    /**
     * A converted stream has no byte ranges, so the TV cannot seek in it: it is loaded again from
     * the new position, as desktop Stremio does.
     */
    private void seekConverted(long positionMs) {
        CastSession session = connectedSession();
        if (session == null) return;
        long max = convertDurationMs > 0 ? convertDurationMs - 5000 : Long.MAX_VALUE;
        lastPositionMs = Math.max(0, Math.min(positionMs, max));
        updateProgress();
        updateResult();
        // The old stream plays on until the new one loads: its time is not the position any more.
        convertLoading = true;
        setStatus("Seeking…");
        // Several taps on skip make one load, from where they end.
        main.removeCallbacks(convertSeek);
        main.postDelayed(convertSeek, 800);
    }

    private final Runnable convertSeek = () -> {
        CastSession session = connectedSession();
        if (isGone() || session == null || !converting()) {
            convertLoading = false;
            return;
        }
        loadedSessionId = null;
        loadOn(session);
    };

    /**
     * Every 5 s while the converted stream is cast: if the TV has not moved on for {@link #STALL_MS}
     * (still loading, or buffering), check the converter again and say what happened.
     */
    private void checkStall() {
        if (isGone() || !converting() || stallChecking) return;
        RemoteMediaClient client = client();
        MediaStatus status = client != null ? client.getMediaStatus() : null;
        long now = SystemClock.uptimeMillis();
        long position = client != null ? client.getApproximateStreamPosition() : 0;
        boolean waiting = status == null || status.getPlayerState() == MediaStatus.PLAYER_STATE_BUFFERING
                || status.getPlayerState() == MediaStatus.PLAYER_STATE_LOADING
                || status.getPlayerState() == MediaStatus.PLAYER_STATE_PLAYING;
        if (!waiting || stallPositionMs < 0 || Math.abs(position - stallPositionMs) > 1000) {
            stallPositionMs = position;
            stallSinceMs = now;
        } else if (now - stallSinceMs >= STALL_MS) {
            stallChecking = true;
            String url = MediaUrls.convertUrl(streamUri.toString(), convertLanIp, convertKey, lastPositionMs);
            setStatus("The TV is still loading. Checking the converter…");
            Context app = getApplicationContext();
            CONVERTER_CHECK.execute(() -> {
                String problem = Ffmpeg.checkConverted(app, url);
                String report = problem == null ? "The converter on the phone streams (video copied, audio as AAC)."
                        : "The converter on the phone: " + problem;
                Log.w(CastHook.TAG, "Converted stream stuck: " + report);
                main.post(() -> showStall(report));
            });
            return;
        }
        main.postDelayed(stallWatch, 5000);
    }

    private void showStall(String report) {
        if (isGone() || convertState != CONVERT_ON) return;
        StringBuilder message = new StringBuilder("The TV has not played the stream with the converted audio for "
                + STALL_MS / 1000 + " s.\n\n").append(report);
        if (lastMediaError != null) message.append("\nTV: ").append(lastMediaError);
        RemoteMediaClient client = client();
        MediaStatus status = client != null ? client.getMediaStatus() : null;
        if (status != null) message.append("\nTV state: ").append(playerStateName(status.getPlayerState()));
        Log.w(CastHook.TAG, message.toString());
        new AlertDialog.Builder(this)
                .setTitle("Cast")
                .setMessage(message.toString())
                .setPositiveButton("Play the original stream", (d, w) -> {
                    CastSession session = connectedSession();
                    if (session != null) playOriginal(session, "the TV did not play it");
                })
                .setNegativeButton("Keep waiting", (d, w) -> {
                    stallChecking = false;
                    stallPositionMs = -1;
                    main.postDelayed(stallWatch, 5000);
                })
                .setCancelable(false)
                .show();
    }

    private static String playerStateName(int state) {
        switch (state) {
            case MediaStatus.PLAYER_STATE_PLAYING: return "playing";
            case MediaStatus.PLAYER_STATE_PAUSED: return "paused";
            case MediaStatus.PLAYER_STATE_BUFFERING: return "buffering";
            case MediaStatus.PLAYER_STATE_LOADING: return "loading";
            case MediaStatus.PLAYER_STATE_IDLE: return "idle";
            default: return "unknown (" + state + ")";
        }
    }

    /** The converted stream failed on the Chromecast: send the stream as it is, as before. */
    private void playOriginal(CastSession session, String reason) {
        // Already retrying: the load callback and the status update can both report the failure.
        if (convertState != CONVERT_ON) return;
        Log.w(CastHook.TAG, "Converted stream failed (" + reason + "), sending the stream as it is");
        convertState = CONVERT_OFF;
        convertStartMs = -1;
        convertOffsetMs = 0;
        convertLoading = false;
        main.removeCallbacks(convertSeek);
        convertProblem = "the Chromecast did not play the converted stream (" + reason + ")";
        String log = Ffmpeg.logTail(this, 300);
        if (log != null) convertProblem += "; converter: " + log;
        loadedSessionId = null;
        main.post(() -> {
            if (!isGone() && session.isConnected()) loadOn(session);
        });
    }

    /** A Chromecast error, with what each receiver reported and whether the stream opens. */
    private void showCastError(String message) {
        StringBuilder details = new StringBuilder(message).append("\n\nDetails:");
        for (String problem : castProblems) details.append("\n• ").append(problem);
        details.append("\n• Audio conversion: ").append(convertState == CONVERT_ON ? "on"
                : "off" + (convertProblem != null ? " (" + convertProblem + ")" : ""));
        if (castUrlShown != null) {
            String url = castUrlShown.length() > 90 ? castUrlShown.substring(0, 90) + "…" : castUrlShown;
            details.append("\n• Stream: ").append(url);
            details.append("\n• From the phone at that address: ")
                    .append(streamCheck == null ? "still checking" : streamCheck);
        }
        Log.w(CastHook.TAG, details.toString());
        showError(details.toString());
    }

    /** Opens the stream from the phone at the address the Chromecast got, for the error details. */
    private void checkStream(String url) {
        castUrlShown = url;
        streamCheck = null;
        BACKGROUND.execute(() -> {
            String result = Dlna.probe(getApplicationContext(), url);
            Log.i(CastHook.TAG, "Stream check " + url + ": " + result);
            main.post(() -> {
                if (url.equals(castUrlShown)) streamCheck = result;
            });
        });
    }

    private static String receiverName(String appId) {
        if (CastConfig.DEFAULT_MEDIA_RECEIVER.equals(appId)) return "Google's receiver";
        if (CastConfig.STREMIO_RECEIVER.equals(appId)) return "Stremio's receiver";
        return "Receiver " + appId;
    }

    /** One error dialog at a time; a newer error replaces the text. */
    private void showError(String message) {
        if (isGone()) return;
        setStatus(message);
        if (errorDialog == null) {
            errorDialog = new AlertDialog.Builder(this)
                    .setTitle("Cast")
                    .setMessage(message)
                    .setPositiveButton("Play on this phone", (d, w) -> playOnPhone())
                    .setNeutralButton("Devices", (d, w) -> showPicker())
                    .setNegativeButton(android.R.string.cancel, null)
                    .create();
        } else {
            errorDialog.setMessage(message);
        }
        if (!errorDialog.isShowing()) errorDialog.show();
    }

    private void updateReceiverButton() {
        if (remote != null) remote.setReceiverButtonVisible(dlnaSession == null && ReceiverChoice.isRemembered(this));
    }

    private void setStatus(String text) {
        if (remote != null) remote.setStatus(text);
    }

    /** Sets the result like external players do, so Stremio can resume from the position. */
    private void updateResult() {
        Intent result = new Intent();
        result.putExtra("position", (int) lastPositionMs);
        if (durationMs > 0) result.putExtra("duration", (int) durationMs);
        setResult(RESULT_OK, result);
    }

    private void finishWithResult() {
        updateResult();
        finish();
    }

    @Override
    public void finish() {
        if (fromPlayer && !isFinishing()) CastButton.onCastClosed(lastPositionMs, isCasting());
        super.finish();
    }

    @Override
    protected void onDestroy() {
        stopDiscovery();
        main.removeCallbacksAndMessages(null);
        if (pickerDialog != null) pickerDialog.dismiss();
        if (errorDialog != null) errorDialog.dismiss();
        if (subtitlesDialog != null) subtitlesDialog.dismiss();
        if (attachedClient != null) {
            attachedClient.unregisterCallback(mediaCallback);
            attachedClient.removeProgressListener(progressListener);
        }
        if (volumeSession != null) volumeSession.removeCastListener(volumeListener);
        if (castContext != null) {
            castContext.getSessionManager().removeSessionManagerListener(sessionListener, CastSession.class);
        }
        super.onDestroy();
    }

    // region DLNA

    private void startDlnaDiscovery() {
        if (dlnaDiscovery != null || isGone()) return;
        dlnaDiscovery = new Dlna.Discovery(this, new Dlna.Discovery.Listener() {
            @Override
            public void onRenderer(DlnaXml.Renderer renderer) {
                main.post(() -> onDlnaRenderer(renderer));
            }

            @Override
            public void onOther(String what) {
                main.post(() -> {
                    if (dlnaOthers.add(what)) {
                        Log.i(CastHook.TAG, "DLNA: " + what + " answered, but cannot play video");
                        refreshPicker();
                    }
                });
            }
        });
        dlnaDiscovery.start();
    }

    private void stopDlnaDiscovery() {
        if (dlnaDiscovery != null) dlnaDiscovery.stop();
        dlnaDiscovery = null;
    }

    private void onDlnaRenderer(DlnaXml.Renderer renderer) {
        if (isGone()) return;
        if (!dlnaRenderers.containsKey(renderer.id)) {
            Log.i(CastHook.TAG, "DLNA renderer " + renderer.name + " at " + renderer.host);
        }
        dlnaRenderers.put(renderer.id, renderer);
        refreshPicker();
    }

    /** A TV is playing from an earlier launch: control it, loading this stream if it is another. */
    private void resumeDlna() {
        DlnaSession session = dlnaSession;
        if (session.source.equals(streamUri.toString())) {
            remote.setDevice(session.client.renderer.name);
            remote.setSubtitlesVisible(false);
            remote.setReceiverButtonVisible(false);
            setStatus("Reconnecting…");
            startDlnaPolling();
        } else {
            loadOnDlna(session.client.renderer);
        }
    }

    private void castToDlna(DlnaXml.Renderer renderer) {
        dismissPicker();
        if (isCastSessionActive()) castContext.getSessionManager().endCurrentSession(true);
        DlnaSession current = dlnaSession;
        if (current != null && !current.ended && current.client.renderer.id.equals(renderer.id)
                && current.source.equals(streamUri.toString())) {
            // Already playing this stream there.
            startDlnaPolling();
            return;
        }
        if (current != null && !current.client.renderer.id.equals(renderer.id)) stopDlna(true);
        loadOnDlna(renderer);
    }

    private void loadOnDlna(DlnaXml.Renderer renderer) {
        String url = streamUri.toString();
        String lanIp = MediaUrls.lanIpv4(this);
        if (lanIp == null && MediaUrls.isLoopback(url)) {
            stopDlna(true);
            showError("Connect the phone to Wi-Fi: the TV cannot reach this stream otherwise.");
            return;
        }
        String castUrl = MediaUrls.rewriteLoopback(url, lanIp);
        String title = MediaUrls.titleFrom(streamUri);
        DlnaSession session = new DlnaSession(new Dlna.Client(this, renderer), url);
        session.pendingSeekMs = lastPositionMs;
        dlnaSession = session;
        dlnaVolume = -1;
        dlnaPolls = 0;
        main.removeCallbacks(dlnaPoll);

        // Subtitles are not sent to DLNA renderers (each brand does them differently).
        castSubtitle = null;
        if (subtitlesDialog != null) subtitlesDialog.dismiss();
        remote.setSubtitlesVisible(false);
        remote.setReceiverButtonVisible(false);
        remote.setDevice(renderer.name);
        remote.setVolume(-1, false);
        remote.setPlaying(false);
        remote.setBuffering(true);
        setStatus("Loading on " + renderer.name + "…");

        DLNA_IO.execute(() -> {
            try {
                String mimeType = DlnaXml.mimeType(Dlna.contentType(url), castUrl);
                Log.i(CastHook.TAG, "DLNA: loading " + castUrl + " (" + mimeType + ") on " + renderer.name
                        + " at " + session.pendingSeekMs + " ms");
                try {
                    // Some TVs refuse a new URI while they play another.
                    session.client.stop();
                } catch (IOException ignored) {
                    // Nothing was playing.
                }
                session.client.load(castUrl, title, mimeType);
                session.client.play();
                main.post(() -> {
                    if (dlnaSession == session) startDlnaPolling();
                });
            } catch (IOException | RuntimeException e) {
                Log.w(CastHook.TAG, "DLNA: load failed on " + renderer.name, e);
                main.post(() -> {
                    if (dlnaSession != session) return;
                    stopDlna(false);
                    showError(dlnaError(renderer, e));
                });
            }
        });
    }

    private static String dlnaError(DlnaXml.Renderer renderer, Exception e) {
        if (e instanceof Dlna.SoapFault) {
            int code = ((Dlna.SoapFault) e).code;
            if (code == 714) return renderer.name + " does not accept this type of video.";
            if (code == 716) return renderer.name + " could not open the stream.";
            return renderer.name + " refused the video (" + e.getMessage() + ").";
        }
        if (e instanceof ConnectException || e instanceof SocketTimeoutException) {
            return renderer.name + " did not answer. Check that it is on and on the same Wi-Fi.";
        }
        return "Could not play on " + renderer.name + " (" + e.getMessage() + ").";
    }

    private void startDlnaPolling() {
        dlnaPollFailures = 0;
        main.removeCallbacks(dlnaPoll);
        main.post(dlnaPoll);
    }

    private void pollDlna() {
        DlnaSession session = dlnaSession;
        if (session == null || isGone()) return;
        boolean readVolume = session.client.hasVolume() && dlnaPolls++ % 3 == 0;
        DLNA_IO.execute(() -> {
            String state = null;
            long[] position = null;
            int volume = -1;
            boolean mute = false;
            IOException error = null;
            try {
                state = session.client.transportState();
                if ("PLAYING".equals(state) && session.pendingSeekMs > 0) startPosition(session);
                position = session.client.position();
                if (session.skipPositionPolls > 0) {
                    session.skipPositionPolls--;
                    position = null;
                }
            } catch (IOException e) {
                error = e;
            }
            if (error == null && readVolume) {
                try {
                    volume = session.client.volume();
                    mute = session.client.mute();
                } catch (IOException e) {
                    // Volume is optional.
                }
            }
            String s = state;
            long[] p = position;
            int v = volume;
            boolean m = mute;
            IOException err = error;
            main.post(() -> onDlnaStatus(session, s, p, v, m, err));
        });
    }

    /** On DLNA_IO: seeks to the start position once the TV plays; retries a few polls if refused. */
    private static void startPosition(DlnaSession session) {
        long target = session.pendingSeekMs;
        if (target < 2000) {
            session.pendingSeekMs = 0;
            return;
        }
        try {
            session.client.seek(target);
            session.skipPositionPolls = 2;
            session.pendingSeekMs = 0;
        } catch (IOException e) {
            Log.w(CastHook.TAG, "DLNA: start position refused", e);
            if (++session.seekAttempts >= 3) session.pendingSeekMs = 0;
        }
    }

    private void onDlnaStatus(DlnaSession session, String state, long[] position, int volume, boolean mute,
                              IOException error) {
        if (dlnaSession != session || isGone()) return;
        main.removeCallbacks(dlnaPoll);
        main.postDelayed(dlnaPoll, DLNA_POLL_MS);
        String name = session.client.renderer.name;
        if (error != null) {
            if (++dlnaPollFailures == 5) {
                Log.w(CastHook.TAG, "DLNA: " + name + " does not answer", error);
                session.ended = true;
                setStatus(name + " does not answer.");
            }
            return;
        }
        dlnaPollFailures = 0;
        remote.setDevice(name);
        if (volume >= 0) {
            dlnaVolume = volume;
            dlnaMute = mute;
            remote.setVolume(volume / 100.0, mute);
        }
        boolean active = "PLAYING".equals(state) || "PAUSED_PLAYBACK".equals(state);
        // Until the start position is set, the TV reports 0: keep Stremio's position.
        if (active && position != null && position[0] >= 0 && session.pendingSeekMs == 0) {
            lastPositionMs = position[0];
            if (position[1] > 0) durationMs = position[1];
            updateProgress();
            updateResult();
        }
        if (state == null) return;
        switch (state) {
            case "PLAYING":
                session.playing = true;
                session.sawPlaying = true;
                session.ended = false;
                setStatus("Playing");
                remote.setBuffering(false);
                remote.setPlaying(true);
                break;
            case "PAUSED_PLAYBACK":
                session.playing = false;
                session.sawPlaying = true;
                session.ended = false;
                setStatus("Paused");
                remote.setBuffering(false);
                remote.setPlaying(false);
                break;
            case "TRANSITIONING":
                setStatus("Buffering…");
                remote.setBuffering(true);
                break;
            case "STOPPED":
            case "NO_MEDIA_PRESENT":
                session.playing = false;
                remote.setPlaying(false);
                if (session.sawPlaying) {
                    session.ended = true;
                    remote.setBuffering(false);
                    boolean finished = durationMs > 0 && lastPositionMs >= durationMs - 30_000;
                    setStatus(finished ? "Finished" : "Stopped on " + name + ".");
                } else if (++session.pollsWithoutPlaying >= DLNA_START_POLLS && !session.startWarningShown) {
                    session.startWarningShown = true;
                    remote.setBuffering(false);
                    showError(name + " did not start the video. It may not play this file "
                            + "(format, codec or HTTPS link).");
                }
                break;
            default:
                break;
        }
    }

    private void toggleDlnaPlayback() {
        DlnaSession session = dlnaSession;
        boolean pause = session.playing;
        session.playing = !pause;
        remote.setPlaying(!pause);
        DLNA_IO.execute(() -> {
            try {
                if (pause) session.client.pause();
                else session.client.play();
            } catch (IOException e) {
                Log.w(CastHook.TAG, "DLNA: play/pause failed", e);
            }
        });
    }

    private void seekDlna(long positionMs) {
        DlnaSession session = dlnaSession;
        long target = Math.max(0, durationMs > 0 ? Math.min(positionMs, durationMs - 1000) : positionMs);
        session.pendingSeekMs = 0;
        lastPositionMs = target;
        updateProgress();
        DLNA_IO.execute(() -> {
            try {
                session.client.seek(target);
                session.skipPositionPolls = 2;
            } catch (IOException e) {
                Log.w(CastHook.TAG, "DLNA: seek failed", e);
                main.post(() -> {
                    if (dlnaSession == session) setStatus(session.client.renderer.name + " did not seek.");
                });
            }
        });
    }

    /** @return The level set, 0 to 1, or -1 if the TV has no volume control. */
    private double setDlnaVolume(double level) {
        DlnaSession session = dlnaSession;
        if (!session.client.hasVolume()) return -1;
        level = Math.max(0, Math.min(1, level));
        int volume = (int) Math.round(level * 100);
        boolean unmute = dlnaMute && volume > 0;
        dlnaVolume = volume;
        if (unmute) dlnaMute = false;
        remote.setVolume(level, dlnaMute);
        DLNA_IO.execute(() -> {
            try {
                if (unmute) session.client.setMute(false);
                session.client.setVolume(volume);
            } catch (IOException e) {
                Log.w(CastHook.TAG, "DLNA: volume failed", e);
            }
        });
        return level;
    }

    private void toggleDlnaMute() {
        DlnaSession session = dlnaSession;
        if (!session.client.hasVolume()) return;
        boolean mute = !dlnaMute;
        dlnaMute = mute;
        remote.setVolume(Math.max(0, dlnaVolume) / 100.0, mute);
        DLNA_IO.execute(() -> {
            try {
                session.client.setMute(mute);
            } catch (IOException e) {
                Log.w(CastHook.TAG, "DLNA: mute failed", e);
            }
        });
    }

    /** Leaves the TV; {@code stopTv} also stops the video there. */
    private void stopDlna(boolean stopTv) {
        DlnaSession session = dlnaSession;
        if (session == null) return;
        dlnaSession = null;
        main.removeCallbacks(dlnaPoll);
        updateReceiverButton();
        if (stopTv) {
            DLNA_IO.execute(() -> {
                try {
                    session.client.stop();
                } catch (IOException e) {
                    Log.w(CastHook.TAG, "DLNA: stop failed", e);
                }
            });
        }
        showStopped();
    }

    /** The cast screen after a cast ended, by the TV or from the phone. */
    private void showStopped() {
        if (remote != null) {
            remote.setDevice(null);
            remote.setVolume(-1, false);
            remote.setSubtitlesVisible(false);
            remote.setBuffering(false);
            remote.setPlaying(false);
        }
        setStatus("Casting stopped. Tap the cast icon to cast again.");
    }

    // endregion

    // region UI

    private void buildUi() {
        remote = new CastRemoteView(this, SEEK_STEP_MS, new CastRemoteView.Listener() {
            @Override
            public void onBack() {
                finishWithResult();
            }

            @Override
            public void onDevices() {
                showPicker();
            }

            @Override
            public void onPlayPause() {
                togglePlayback();
            }

            @Override
            public void onSkip(long deltaMs) {
                seekBy(deltaMs);
            }

            @Override
            public void onSeekTo(long positionMs) {
                seekTo(positionMs);
            }

            @Override
            public void onStopCasting() {
                stopCasting();
            }

            @Override
            public void onPlayOnPhone() {
                playOnPhone();
            }

            @Override
            public void onUseStremioReceiver() {
                // Shown while the default receiver is remembered, to try Stremio's again (for subtitles).
                ReceiverChoice.forget(CastActivity.this);
                if (castContext != null && !isCastSessionActive()) ReceiverChoice.apply(CastActivity.this, castContext);
                selector = null;
                setStatus("Stremio's receiver is used from the next connection.");
                updateReceiverButton();
            }

            @Override
            public void onVolume(double level) {
                setVolume(level);
            }

            @Override
            public void onSubtitles() {
                showSubtitles();
            }

            @Override
            public void onToggleMute() {
                toggleMute();
            }
        });
        remote.setTitle(MediaUrls.titleFrom(streamUri));
        remote.setDevice(null);
        remote.setProgress(lastPositionMs, 0);
        setContentView(remote);
    }

    private static String appIdOf(CastSession session) {
        return session.getApplicationMetadata() == null ? "?" : session.getApplicationMetadata().getApplicationId();
    }

    private static String deviceName(CastSession session) {
        return session.getCastDevice() == null ? "Cast device" : session.getCastDevice().getFriendlyName();
    }

    // endregion
}
