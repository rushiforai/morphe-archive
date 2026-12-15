package app.streamiocast.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;

import androidx.mediarouter.media.MediaRouteSelector;
import androidx.mediarouter.media.MediaRouter;

import com.google.android.gms.cast.CastMediaControlIntent;
import com.google.android.gms.cast.CastStatusCodes;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadRequestData;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.MediaSeekOptions;
import com.google.android.gms.cast.MediaStatus;
import com.google.android.gms.cast.MediaTrack;
import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.SessionManager;
import com.google.android.gms.cast.framework.SessionManagerListener;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Started instead of an external player (see {@link CastHook}). Lets the user pick a Cast device,
 * loads the stream there and stays open as a small remote control. When it closes, it returns the
 * last position to Stremio like an external player does.
 * <p>
 * Uses only framework views and dialogs: the bundled libraries' layouts, drawables and styles are
 * not in the patched app.
 */
public class CastActivity extends Activity {
    /** Stremio's default seek time for its skip buttons. */
    private static final long SEEK_STEP_MS = 10_000;
    private static final long SUBTITLE_TRACK_ID = 1;
    private static final String MEDIA_NAMESPACE = "urn:x-cast:com.google.cast.media";
    private static final int REQUEST_PHONE_PLAYER = 1;

    /** Shared by all launches, so a launch does not leave a thread behind. */
    private static final Executor BACKGROUND = Executors.newSingleThreadExecutor();

    private final Handler main = new Handler(Looper.getMainLooper());

    private Uri streamUri;
    private long startPositionMs;
    private Intent originalIntent;
    /** Opened by the cast button over Stremio's player. */
    private boolean fromPlayer;
    /** Subtitle that Stremio's player showed, with a link; null for none. */
    private String subtitleUrl;
    private String subtitleLabel;
    private String subtitleLanguage;
    private long subtitleDelayMs;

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
    private long lastPositionMs;
    private long durationMs;

    private CastRemoteView remote;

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
            dismissPicker();
            setStatus("Connecting…");
        }

        @Override
        public void onSessionStarted(CastSession session, String sessionId) {
            Log.i(CastHook.TAG, "Session started, receiver " + appIdOf(session));
            loadOn(session);
        }

        @Override
        public void onSessionStartFailed(CastSession session, int error) {
            Log.w(CastHook.TAG, "Session start failed: " + CastStatusCodes.getStatusCodeString(error));
            // Remembered only when the device says it does not know the receiver app.
            boolean receiverMissing = error == CastStatusCodes.APPLICATION_NOT_FOUND;
            if (error != CastStatusCodes.CANCELED
                    && tryFallback(CastStatusCodes.getStatusCodeString(error), receiverMissing)) return;
            showError("Could not start casting (" + CastStatusCodes.getStatusCodeString(error) + ").");
        }

        @Override
        public void onSessionResuming(CastSession session, String sessionId) {
            dismissPicker();
            setStatus("Reconnecting…");
        }

        @Override
        public void onSessionResumed(CastSession session, boolean wasSuspended) {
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
            if (remote != null) {
                remote.setDevice(null);
                remote.setBuffering(false);
                remote.setPlaying(false);
            }
            setStatus("Casting stopped. Tap the cast icon to cast again.");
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
        if (!playing || totalMs <= 0) return;
        lastPositionMs = progressMs;
        durationMs = totalMs;
        updateProgress();
        updateResult();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(CastRemoteView.BACKGROUND);
        getWindow().setNavigationBarColor(CastRemoteView.BACKGROUND);
        Intent intent = getIntent();
        streamUri = intent.getData();
        startPositionMs = intent.getLongExtra(CastHook.EXTRA_POSITION_MS, 0);
        lastPositionMs = startPositionMs;
        originalIntent = intent.getParcelableExtra(CastHook.EXTRA_ORIGINAL_INTENT);
        fromPlayer = intent.getBooleanExtra(CastHook.EXTRA_FROM_PLAYER, false);
        subtitleUrl = intent.getStringExtra(CastHook.EXTRA_SUBTITLE_URL);
        subtitleLabel = intent.getStringExtra(CastHook.EXTRA_SUBTITLE_LABEL);
        subtitleLanguage = intent.getStringExtra(CastHook.EXTRA_SUBTITLE_LANGUAGE);
        subtitleDelayMs = intent.getLongExtra(CastHook.EXTRA_SUBTITLE_DELAY_MS, 0);

        if (streamUri == null) {
            finish();
            return;
        }

        buildUi();
        updateReceiverButton();
        // However the activity closes (back, gesture, Close), Stremio gets the last position.
        updateResult();
        setStatus("Looking for Cast devices…");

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
                    .addOnFailureListener(main::post, e -> {
                        Log.e(CastHook.TAG, "CastContext failed", e);
                        showError("Casting is not available: Google Play services are missing or out of date.");
                    });
        } catch (Throwable t) {
            Log.e(CastHook.TAG, "CastContext failed", t);
            showError("Casting is not available: " + t);
        }
    }

    private void onCastContext(CastContext context) {
        if (isGone()) return;
        castContext = context;
        SessionManager sessions = context.getSessionManager();
        sessions.addSessionManagerListener(sessionListener, CastSession.class);
        CastSession current = sessions.getCurrentCastSession();
        boolean sessionActive = current != null && (current.isConnected() || current.isConnecting() || current.isResuming());
        // A fallback after a playback error was for that cast only.
        ReceiverChoice.newCast();
        if (!sessionActive) ReceiverChoice.apply(this, context);
        updateReceiverButton();
        if (current != null && current.isConnected()) {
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
        ensureRouter();
        router.addCallback(selector, routerCallback, MediaRouter.CALLBACK_FLAG_PERFORM_ACTIVE_SCAN);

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
            pickerDialog = new Dialog(this);
            pickerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pickerDialog.setContentView(pickerView);
            pickerDialog.setOnCancelListener(dialog -> onPickerCancelled());
            Window window = pickerDialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                int width = Math.min(getResources().getDisplayMetrics().widthPixels - dp(32), dp(400));
                window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
            }
        }
        if (!pickerDialog.isShowing()) {
            pickerTimedOut = false;
            main.removeCallbacks(pickerTimeout);
            main.postDelayed(pickerTimeout, 15_000);
        }
        refreshPicker();
        if (!pickerDialog.isShowing()) pickerDialog.show();
        setStatus("Pick a device.");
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
        if (pickerView == null || router == null) return;
        List<CastDevicesView.Device> devices = new ArrayList<>();
        boolean casting = isCasting();
        for (MediaRouter.RouteInfo route : router.getRoutes()) {
            if (route.isEnabled() && !route.isDefaultOrBluetooth() && route.matchesSelector(selector)) {
                boolean connecting = route.isConnecting();
                boolean connected = !connecting && route.isSelected() && casting;
                devices.add(new CastDevicesView.Device(route.getId(), route.getName(), route.getDescription(),
                        connected, connecting));
            }
        }
        pickerView.setDevices(devices, devices.isEmpty() && !pickerTimedOut);
    }

    private void onPickerItem(String routeId) {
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
        triedFallback = true;
        Log.w(CastHook.TAG, "Stremio's receiver failed (" + reason + "), switching to the Default Media Receiver");
        ReceiverChoice.useFallback(this, remember);
        setStatus("Stremio's receiver did not work (" + reason + "). Trying Google's receiver…");

        ensureRouter();
        String routeId = lastRouteId != null ? lastRouteId : router.getSelectedRoute().getId();
        selector = null;
        loadedSessionId = null;
        CastSession session = castContext.getSessionManager().getCurrentCastSession();
        boolean hadSession = session != null && (session.isConnected() || session.isConnecting() || session.isResuming());
        // Set before the receiver changes: changing it ends the session, and onSessionEnded reconnects.
        if (hadSession) {
            reselectRouteId = routeId;
            main.postDelayed(reselectTimeout, 5000);
        }
        ReceiverChoice.apply(this, castContext);
        updateReceiverButton();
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
    }

    private boolean isCasting() {
        if (castContext == null) return false;
        CastSession session = castContext.getSessionManager().getCurrentCastSession();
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
        loadedSessionId = sessionId;
        playbackErrorShown = false;

        boolean stremioReceiver = !CastConfig.DEFAULT_MEDIA_RECEIVER.equals(appIdOf(session));
        // Stremio's receiver applies the delay itself (sendSubtitle); for Google's the server does.
        String subtitle = MediaUrls.subtitleUrl(subtitleUrl, lanIp, stremioReceiver ? 0 : subtitleDelayMs);

        MediaInfo current = client.getMediaInfo();
        if (current != null && castUrl.equals(current.getContentId())) {
            client.play();
            if (stremioReceiver) sendSubtitle(session, subtitle);
            setStatus("Playing.");
            return;
        }

        MediaMetadata metadata = new MediaMetadata(MediaMetadata.MEDIA_TYPE_MOVIE);
        metadata.putString(MediaMetadata.KEY_TITLE, MediaUrls.titleFrom(streamUri));
        MediaInfo.Builder infoBuilder = new MediaInfo.Builder(castUrl)
                .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
                .setContentType(MediaUrls.guessContentType(castUrl))
                .setMetadata(metadata);
        MediaLoadRequestData.Builder requestBuilder = new MediaLoadRequestData.Builder()
                .setAutoplay(true)
                .setCurrentTime(lastPositionMs);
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
            requestBuilder.setActiveTrackIds(new long[]{SUBTITLE_TRACK_ID});
        }
        MediaLoadRequestData request = requestBuilder.setMediaInfo(infoBuilder.build()).build();

        Log.i(CastHook.TAG, "Loading " + castUrl + " at " + lastPositionMs + " ms");
        setStatus("Loading…");
        client.load(request).setResultCallback(result -> {
            if (result.getStatus().isSuccess()) {
                if (stremioReceiver) sendSubtitle(session, subtitle);
                setStatus("Playing.");
            } else {
                String reason = CastStatusCodes.getStatusCodeString(result.getStatus().getStatusCode());
                Log.w(CastHook.TAG, "Load failed: " + reason);
                loadedSessionId = null;
                if (tryFallback(reason, false)) return;
                showError("The Cast device could not load the stream (" + reason + ").");
            }
        });
    }

    /**
     * Stremio's receiver loads subtitles from a message on the media namespace, as Stremio 1.x sent
     * it: {@code {type: "TEXT", subtype: "SUBTITLES", trackContentId, offset}} (offset in ms).
     */
    private void sendSubtitle(CastSession session, String url) {
        try {
            if (url == null) {
                // The receiver keeps the last stream's subtitles. A message without a link clears
                // them when its offset equals the current one: the first sets offset 0, the second
                // clears.
                String clear = new JSONObject().put("type", "TEXT").put("subtype", "SUBTITLES").put("offset", 0).toString();
                session.sendMessage(MEDIA_NAMESPACE, clear);
                session.sendMessage(MEDIA_NAMESPACE, clear);
                return;
            }
            JSONObject message = new JSONObject()
                    .put("type", "TEXT")
                    .put("subtype", "SUBTITLES")
                    .put("trackContentId", url)
                    .put("offset", subtitleDelayMs);
            Log.i(CastHook.TAG, "Subtitles " + url + " with offset " + subtitleDelayMs + " ms");
            session.sendMessage(MEDIA_NAMESPACE, message.toString()).setResultCallback(status -> {
                if (!status.isSuccess()) Log.w(CastHook.TAG, "Subtitle message failed: " + status);
            });
        } catch (JSONException | RuntimeException e) {
            Log.w(CastHook.TAG, "Subtitle message failed", e);
        }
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
                if (status.getIdleReason() == MediaStatus.IDLE_REASON_ERROR) {
                    if (!playbackErrorShown) {
                        playbackErrorShown = true;
                        if (!tryFallback("playback error", false)) showError("The Cast device could not play the stream.");
                    }
                } else if (status.getIdleReason() == MediaStatus.IDLE_REASON_FINISHED) {
                    setStatus("Finished.");
                }
                break;
            default:
                break;
        }
    }

    private void updateProgress() {
        if (remote != null) remote.setProgress(lastPositionMs, durationMs);
    }

    private void seekBy(long deltaMs) {
        RemoteMediaClient client = client();
        if (client == null) return;
        long target = Math.max(0, client.getApproximateStreamPosition() + deltaMs);
        client.seek(new MediaSeekOptions.Builder().setPosition(target).build());
    }

    private void togglePlayback() {
        RemoteMediaClient client = client();
        if (client != null) client.togglePlayback();
    }

    private void stopCasting() {
        if (castContext != null) castContext.getSessionManager().endCurrentSession(true);
        finishWithResult();
    }

    // endregion

    /** Opens the player Stremio would have opened and passes its result back to Stremio. */
    private void playOnPhone() {
        dismissPicker();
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
        if (remote != null) remote.setReceiverButtonVisible(ReceiverChoice.isRemembered(this));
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
        if (attachedClient != null) {
            attachedClient.unregisterCallback(mediaCallback);
            attachedClient.removeProgressListener(progressListener);
        }
        if (castContext != null) {
            castContext.getSessionManager().removeSessionManagerListener(sessionListener, CastSession.class);
        }
        super.onDestroy();
    }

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
                RemoteMediaClient client = client();
                if (client != null) client.seek(new MediaSeekOptions.Builder().setPosition(positionMs).build());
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
                if (castContext != null && !isCasting()) ReceiverChoice.apply(CastActivity.this, castContext);
                selector = null;
                setStatus("Stremio's receiver is used from the next connection.");
                updateReceiverButton();
            }
        });
        remote.setTitle(MediaUrls.titleFrom(streamUri));
        remote.setDevice(null);
        remote.setProgress(startPositionMs, 0);
        setContentView(remote);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static String appIdOf(CastSession session) {
        return session.getApplicationMetadata() == null ? "?" : session.getApplicationMetadata().getApplicationId();
    }

    private static String deviceName(CastSession session) {
        return session.getCastDevice() == null ? "Cast device" : session.getCastDevice().getFriendlyName();
    }

    // endregion
}
