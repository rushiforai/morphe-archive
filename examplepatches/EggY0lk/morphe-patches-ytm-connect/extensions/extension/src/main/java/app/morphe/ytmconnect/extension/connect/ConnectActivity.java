package app.morphe.ytmconnect.extension.connect;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;

import java.util.ArrayList;
import java.util.List;

/**
 * YouTube Music Connect remote control UI.
 * <p>
 * Lists discovered Pear Desktop hosts, connects to one, and forwards playback / queue / volume
 * commands over the shared HTTP api-client. Renders playback state polled from the host.
 * <p>
 * The entire UI is built in Java code so the activity has no dependency on layout resources or
 * the (absent) R class. All strings are hardcoded here.
 */
public class ConnectActivity extends Activity implements ConnectManager.Listener {

    private static final String TAG = "ConnectActivity";

    private ConnectManager manager;
    private List<String> deviceIds = new ArrayList<>();
    private List<String> deviceNames = new ArrayList<>();
    private List<String> deviceHosts = new ArrayList<>();
    private List<Integer> devicePorts = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    private TextView statusView;
    private TextView deviceNameView;
    private TextView nowPlayingView;
    private Button scanButton;
    private Button connectButton;
    private Button forgetButton;
    private Button prevButton, playButton, nextButton, muteButton;
    private SeekBar volumeBar;
    private TextView volumeView;

    private EditText connectHost, connectPort;
    private Button connectManually;

    private ListView devicesList;

    /** MediaController connected to YouTube Music's MediaSession (true sync). */
    private MediaController mediaController;

    private final Handler main = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ---- Build the UI entirely in code (no layout resource, no R class) ----
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 16);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root);
        setContentView(scroll);

        TextView titleView = new TextView(this);
        titleView.setText("YT Music Connect");
        titleView.setTextSize(20f);
        titleView.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(titleView);

        statusView = new TextView(this);
        statusView.setText("Disconnected");
        root.addView(statusView);

        deviceNameView = new TextView(this);
        deviceNameView.setVisibility(View.GONE);
        root.addView(deviceNameView);

        nowPlayingView = new TextView(this);
        nowPlayingView.setText("No song");
        root.addView(nowPlayingView);

        scanButton = new Button(this);
        scanButton.setText("Discover players");
        root.addView(scanButton);

        devicesList = new ListView(this);
        devicesList.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, deviceNames) {
            @Override
            public View getView(int position, View convert, ViewGroup parent) {
                TextView row = (TextView) super.getView(position, convert, parent);
                row.setText(deviceNames.get(position) + "\n" + deviceHosts.get(position));
                row.setTextColor(0xFFFFFFFF);
                return row;
            }
        };
        devicesList.setAdapter(adapter);
        devicesList.setOnItemClickListener((parent, view, position, id) -> select(position));
        root.addView(devicesList);

        connectButton = new Button(this);
        connectButton.setText("Connect");
        root.addView(connectButton);

        forgetButton = new Button(this);
        forgetButton.setText("Forget device");
        forgetButton.setVisibility(View.GONE);
        root.addView(forgetButton);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        prevButton = new Button(this);
        prevButton.setText("Prev");
        playButton = new Button(this);
        playButton.setText("Play");
        nextButton = new Button(this);
        nextButton.setText("Next");
        muteButton = new Button(this);
        muteButton.setText("Mute");
        controls.addView(prevButton);
        controls.addView(playButton);
        controls.addView(nextButton);
        controls.addView(muteButton);
        root.addView(controls);

        volumeBar = new SeekBar(this);
        volumeBar.setMax(100);
        volumeView = new TextView(this);
        volumeView.setText("0");
        LinearLayout volRow = new LinearLayout(this);
        volRow.setOrientation(LinearLayout.HORIZONTAL);
        volRow.addView(volumeBar, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        volRow.addView(volumeView);
        root.addView(volRow);

        connectHost = new EditText(this);
        connectHost.setHint("Host");
        connectPort = new EditText(this);
        connectPort.setHint("Port");
        connectManually = new Button(this);
        connectManually.setText("Connect manually");
        LinearLayout manualRow = new LinearLayout(this);
        manualRow.setOrientation(LinearLayout.HORIZONTAL);
        manualRow.addView(connectHost, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        manualRow.addView(connectPort, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        manualRow.addView(connectManually);
        root.addView(manualRow);

        // ---- Styling ----
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        scroll.setBackgroundColor(0xFF181818);
        titleView.setPadding(0, 0, 0, dp(8));
        devicesList.getLayoutParams().height = dp(144);
        devicesList.setOnTouchListener((v, e) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);
            return false;
        });
        manualRow.setVisibility(View.GONE);
        Button advanced = new Button(this);
        advanced.setText("Manual connection");
        advanced.setOnClickListener(v -> manualRow.setVisibility(
                manualRow.getVisibility() == View.GONE ? View.VISIBLE : View.GONE));
        root.addView(advanced, root.indexOfChild(manualRow));

        manager = ConnectManagerHolder.get(getApplication());
        manager.addListener(this);

        Button toPhone = new Button(this);
        toPhone.setText("Play on this phone");
        toPhone.setOnClickListener(v -> playOnPhone());
        root.addView(toPhone);
        Button toPc = new Button(this);
        toPc.setText("Play on PC");
        toPc.setOnClickListener(v -> playOnPc());
        root.addView(toPc);

        style(root);

        connectHost.setText(manager.getSavedHost() != null ? manager.getSavedHost() : "");
        connectPort.setText(String.valueOf(manager.getSavedPort()));

        connectManually.setOnClickListener(v -> {
            String host = connectHost.getText().toString().trim();
            int port;
            try {
                port = Integer.parseInt(connectPort.getText().toString().trim());
            } catch (NumberFormatException e) {
                port = manager.getSavedPort(); // DEFAULT_PORT (26538) when nothing saved
            }
            manager.setHostPort(host, port);
            manager.connect(host, port);
        });

        scanButton.setOnClickListener(v -> {
            deviceIds.clear();
            deviceNames.clear();
            deviceHosts.clear();
            devicePorts.clear();
            adapter.notifyDataSetChanged();
            statusView.setText("Discovering players…");
            manager.startDiscovery();
        });

        connectButton.setOnClickListener(v -> {
            if (manager.connectedHost() != null) {
                manager.disconnect();
                try {
                    ConnectForegroundService.stop(this);
                } catch (Exception e) {
                    // ignore: service may not be running
                }
            } else {
                int pos = devicesList.getCheckedItemPosition();
                if (pos >= 0) connect(pos);
            }
        });

        prevButton.setOnClickListener(v -> {
            manager.sendPrevious();
            if (mediaController != null) mediaController.getTransportControls().skipToPrevious();
        });
        playButton.setOnClickListener(v -> {
            manager.sendTogglePlay();
            if (mediaController != null) mediaController.getTransportControls().play();
        });
        nextButton.setOnClickListener(v -> {
            manager.sendNext();
            if (mediaController != null) mediaController.getTransportControls().skipToNext();
        });
        muteButton.setOnClickListener(v -> manager.sendMuteUnmute());

        volumeBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                volumeView.setText(String.valueOf(progress));
                            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                manager.sendVolume(bar.getProgress());
            }
        });

        // Auto-connect to the saved device and keep the socket alive via the foreground service.
        if (manager.hasLastDevice()) {
            manager.connectLastDevice();
            try {
                ConnectForegroundService.start(this);
            } catch (Exception e) {
                // Android 12+: starting a foreground service may be restricted here.
            }
        }

        refreshUI();
    }

    @Override
    protected void onStart() {
        super.onStart();
        refreshUI();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (manager != null) manager.removeListener(this);
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        // Notification permission: granted or denied, nothing to change here.
    }

    private void select(int position) {
        devicesList.setItemChecked(position, true);
        connectButton.setEnabled(true);
        connectButton.setText(position >= 0 ? "Connecting…" : "Connect");
    }

    private void connect(int position) {
        manager.connect(
                deviceIds.get(position),
                deviceHosts.get(position),
                devicePorts.get(position));
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    /** White text everywhere, rounded buttons with even spacing. */
    private void style(View view) {
        if (view instanceof Button) {
            Button b = (Button) view;
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setColor(0xFF303030);
            bg.setCornerRadius(dp(24));
            b.setBackground(bg);
            b.setAllCaps(false);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(dp(14), 0, dp(14), 0);
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) b.getLayoutParams();
            lp.setMargins(dp(3), dp(4), dp(3), dp(4));
        }
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(0xFFFFFFFF);
            ((TextView) view).setHintTextColor(0xFF9E9E9E);
        }
        if (view instanceof ViewGroup && !(view instanceof ListView)) {
            ViewGroup group = (ViewGroup) view;
            for (int n = 0; n < group.getChildCount(); n++) style(group.getChildAt(n));
        }
    }

    private void refreshUI() {
        boolean connected = manager.connectedHost() != null;
        connectButton.setText(connected ? "Disconnect" : "Connect");
        playButton.setEnabled(connected);
        prevButton.setEnabled(connected);
        nextButton.setEnabled(connected);
        muteButton.setEnabled(connected);
        volumeBar.setEnabled(connected);
        if (!connected && !manager.isReconnecting()) statusView.setText("Disconnected");
        refreshSavedDeviceUI();
    }

    /** Show/hide the saved device name and the "Forget device" button. */
    private void refreshSavedDeviceUI() {
        ConnectManager.LastDevice ld = manager.getLastDevice();
        boolean have = ld != null;
        forgetButton.setVisibility(have ? View.VISIBLE : View.GONE);
        if (have && ld.name != null && !ld.name.isEmpty()) {
            deviceNameView.setText("Device: " + ld.name);
            deviceNameView.setVisibility(View.VISIBLE);
        } else {
            deviceNameView.setVisibility(View.GONE);
        }
    }

    // ---- ConnectManager.Listener ----

    @Override
    public void onDeviceFound(String deviceId, String name, String host, int port) {
        int idx = deviceIds.indexOf(deviceId);
        if (idx >= 0) {
            // Pear Desktop re-announces every few seconds: update the existing entry
            // (host/port/name may have changed) instead of adding a duplicate.
            deviceNames.set(idx, name);
            deviceHosts.set(idx, host);
            devicePorts.set(idx, port);
        } else {
            deviceIds.add(deviceId);
            deviceNames.add(name);
            deviceHosts.add(host);
            devicePorts.add(port);
        }
        adapter.notifyDataSetChanged();
        statusView.setText("Found " + deviceNames.size() + " player(s)");
    }

    @Override
    public void onDeviceLost(String deviceId) {
        int idx = deviceIds.indexOf(deviceId);
        if (idx >= 0) {
            deviceIds.remove(idx);
            deviceNames.remove(idx);
            deviceHosts.remove(idx);
            devicePorts.remove(idx);
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onConnecting(String host) {
        statusView.setText("Connecting to " + host + "…");
        connectButton.setEnabled(false);
    }

    @Override
    public void onConnected(String deviceId) {
        statusView.setText("Connected");
        refreshUI();
        // Connect to YouTube Music's MediaSession for true sync
        connectToYtMusicSession();
    }

    @Override
    public void onDisconnected() {
        statusView.setText("Disconnected");
        refreshUI();
        // Release MediaController
        if (mediaController != null) {
            mediaController.unregisterCallback(callback);
            mediaController = null;
        }
    }

    @Override
    public void onReconnecting(int secondsRemaining) {
        statusView.setText("Reconnecting in " + secondsRemaining + "s");
    }

    @Override
    public void onError(String message) {
        statusView.setText(message);
    }

    @Override
    public void onState(ConnectManager.PlayerState state) {
        main.post(() -> {
            StringBuilder sb = new StringBuilder();
            if (state.song != null && state.song.title != null) {
                sb.append(state.song.title);
                if (state.song.artist != null) sb.append(" — ").append(state.song.artist);
            } else {
                sb.append("No song");
            }
            nowPlayingView.setText(sb);
            statusView.setText(state.isPlaying ? "Playing" : "Paused");
            if (!volumeBar.isPressed()) volumeBar.setProgress(state.volume);
            volumeView.setText(String.valueOf(state.volume));
            playButton.setText(state.isPlaying ? "Pause" : "Play");
            refreshUI();
        });
    }

    @Override
    public void onPositionChanged(int position) {
        // optional: update a progress seekbar
    }

    @Override
    public void onVolumeChanged(int volume, boolean muted) {
        if (!volumeBar.isPressed()) volumeBar.setProgress(volume);
        volumeView.setText(String.valueOf(volume));
        muteButton.setText(muted ? "Unmute" : "Mute");
    }

    @Override
    public void onRepeatChanged(String mode) {
    }

    @Override
    public void onShuffleChanged(boolean enabled) {
    }

    @Override
    public void onVideoChanged(ConnectManager.PlayerState.Song song) {
    }

    private void playOnPhone() {
        ConnectManager.PlayerState st = manager.lastState();
        if (st == null || st.song == null || st.song.videoId == null) return;
        android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_VIEW,
                android.net.Uri.parse("https://music.youtube.com/watch?v=" + st.song.videoId
                        + "&t=" + st.position));
        i.setPackage(getPackageName());
        manager.pauseThen(() -> {
            startActivity(i);
            finish();
        });
    }

    private void playOnPc() {
        if (manager.connectedHost() == null) return;
        connectToYtMusicSession();
        if (mediaController == null) return;
        android.media.MediaMetadata md = mediaController.getMetadata();
        PlaybackState ps = mediaController.getPlaybackState();
        if (md == null || ps == null) return;
        String title = md.getString(android.media.MediaMetadata.METADATA_KEY_TITLE);
        if (title == null) return;
        String artist = md.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST);
        mediaController.getTransportControls().pause();
        manager.sendTransfer(artist == null ? title : title + " " + artist,
                (int) (ps.getPosition() / 1000));
    }

    /** Holds a single ConnectManager instance bound to the application context. */
    public static class ConnectManagerHolder {
        private static ConnectManager instance;

        public static ConnectManager get(Context c) {
            if (instance == null) instance = new ConnectManager(c.getApplicationContext());
            return instance;
        }
    }

    /** Entry point called from the patched MusicActivity.onCreate. Starts LAN discovery. */
    public static void install(android.app.Activity activity) {
        ConnectManager manager = ConnectManagerHolder.get(activity.getApplicationContext());
        {
            if (manager.hasLastDevice()) {
                manager.connectLastDevice();
                try {
                    ConnectForegroundService.start(activity);
                } catch (Exception e) {
                    // Android 12+: starting a foreground service may be restricted here.
                }
            }
            manager.startDiscovery();
        }
        // Show floating button overlay on top of YouTube Music
        ConnectFloatingButtonService.start(activity);
    }

    private final MediaController.Callback callback = new MediaController.Callback() {
        @Override
        public void onPlaybackStateChanged(PlaybackState state) {
            if (state == null) return;
            main.post(() -> {
                playButton.setText(state.getState() == PlaybackState.STATE_PLAYING ? "Pause" : "Play");
                statusView.setText(state.getState() == PlaybackState.STATE_PLAYING ? "Playing" : "Paused");
            });
        }
    };

    /** Holds the patched ez instance from YouTube Music (set via registerEzInstance hook). */
    private static Object ezInstance = null;

    /** Called from patched ez.g(Context, String) to register YT Music's ez instance. */
    public static void registerEzInstance(Object ez) {
        ezInstance = ez;
    }

    /** Connect to YouTube Music's MediaSession via the patched ez class. True sync — same player instance. */
    private void connectToYtMusicSession() {
        try {
            if (ezInstance == null) return;
            MediaSession session = null;
            for (Class<?> c = ezInstance.getClass(); c != null && session == null; c = c.getSuperclass()) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (f.getType() == MediaSession.class) {
                        f.setAccessible(true);
                        session = (MediaSession) f.get(ezInstance);
                        break;
                    }
                }
            }
            if (session == null) return;
            mediaController = new MediaController(this, session.getSessionToken());
            mediaController.registerCallback(callback, main);
            PlaybackState ps = mediaController.getPlaybackState();
            if (ps != null) {
                main.post(() -> {
                    playButton.setText(ps.getState() == PlaybackState.STATE_PLAYING ? "Pause" : "Play");
                    statusView.setText(ps.getState() == PlaybackState.STATE_PLAYING ? "Playing" : "Paused");
                });
            }
            android.util.Log.d(TAG, "Connected to YT Music MediaSession via ez.g() hook");
        } catch (Exception e) {
            android.util.Log.w(TAG, "Failed to connect to YT Music MediaSession via ez", e);
        }
    }
}
