package io.github.luckylunch6727.twitch.extension.danmaku;

import android.app.Activity;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.regex.Pattern;

import io.github.luckylunch6727.twitch.extension.latency.LatencyGuard;
import io.github.luckylunch6727.twitch.extension.shared.Features;
import io.github.luckylunch6727.twitch.extension.shared.Logger;
import io.github.luckylunch6727.twitch.extension.shared.Settings;
import io.github.luckylunch6727.twitch.extension.shared.Utils;

/**
 * Connects the theatre (player screen) of live streams with the chat client and the overlay.
 * <p>
 * Chat is connected only while all of these hold: the setting is on, the screen is landscape
 * (or portrait is allowed in settings), the overlay is shown on screen, the app is not in
 * picture-in-picture, the player is not the mini player, and the channel is known.
 * Otherwise the connection is closed, so leaving the player, switching channels and going to the
 * background all disconnect. Everything runs on the main thread.
 */
public final class DanmakuController implements DanmakuView.WindowStateListener {
    private static final DanmakuController INSTANCE = new DanmakuController();

    private static final long CHANNEL_POLL_MS = 3_000;
    /** Smaller players are the mini player. */
    private static final float MIN_PLAYER_WIDTH_RATIO = 0.5f;
    private static final Pattern CHANNEL_NAME = Pattern.compile("[a-z0-9_]{1,25}");
    private static final String OVERLAY_TAG = "morphe_twitch_danmaku_overlay";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable poll = this::pollTick;

    /** The live theatre fragment currently shown, or null if the theatre shows a VOD, a clip or nothing. */
    private WeakReference<Object> fragmentRef;
    private DanmakuView view;
    private boolean isPortrait;
    private TwitchIrcClient client;
    private boolean polling;
    private boolean listeningToSettings;
    private String lastStopReason;
    private String lastChannelLog;
    private int deliveredCount;
    private boolean disconnectScheduled;
    private final Runnable delayedDisconnect = () -> {
        disconnectScheduled = false;
        disconnect();
    };
    private static final long DISCONNECT_GRACE_MS = 2_000;

    private DanmakuController() {
    }

    public static DanmakuController get() {
        return INSTANCE;
    }

    public void onTheatreViewCreated(Object fragment) {
        boolean live = fragment != null && fragment.getClass().getName().endsWith("$Live");
        Logger.d("Theatre view created: " + (fragment == null ? "null" : fragment.getClass().getName()));
        fragmentRef = live ? new WeakReference<>(fragment) : null;
        if (!live) detachView();
        update();
    }

    public void onTheatreViewDestroyed(Object fragment) {
        Object current = currentFragment();
        if (current != null && current != fragment) return; // A newer theatre already took over.
        fragmentRef = null;
        detachView();
        update();
    }

    public void onTheatreRender(View root, boolean isPortrait) {
        this.isPortrait = isPortrait;
        if (!listeningToSettings) {
            listeningToSettings = true;
            Settings.addChangeListener(this::onSettingsChanged);
        }
        if (currentFragment() == null) {
            update();
            return;
        }
        View pane = Utils.findViewByName(root, "player_pane");
        if (pane instanceof ViewGroup) {
            attachView((ViewGroup) pane);
        } else {
            Logger.w("Danmaku: player_pane not found or not a ViewGroup: " + pane);
        }
        update();
    }

    @Override
    public void onWindowStateChanged() {
        // Called from view callbacks during layout, so do not change the hierarchy right now.
        handler.post(this::update);
    }

    private void onSettingsChanged() {
        if (view != null) view.reloadSettings();
        update();
    }

    private Object currentFragment() {
        WeakReference<Object> ref = fragmentRef;
        return ref == null ? null : ref.get();
    }

    private void attachView(ViewGroup pane) {
        if (view != null && view.getParent() == pane) {
            keepOnTop(pane);
            return;
        }
        detachView();
        view = new DanmakuView(pane.getContext(), this);
        view.setTag(OVERLAY_TAG);
        pane.addView(view, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // The player may add its own views to the pane later. Keep the overlay above them.
        pane.addOnLayoutChangeListener(paneLayoutListener);
    }

    private final View.OnLayoutChangeListener paneLayoutListener = (v, l, t, r, b, ol, ot, or, ob) -> {
        try {
            keepOnTop((ViewGroup) v);
        } catch (Throwable ignored) {
        }
    };

    private void keepOnTop(ViewGroup pane) {
        DanmakuView overlay = view;
        if (overlay == null || overlay.getParent() != pane) return;
        int count = pane.getChildCount();
        if (count > 1 && pane.getChildAt(count - 1) != overlay) {
            handler.post(() -> {
                if (overlay.getParent() == pane) overlay.bringToFront();
            });
        }
    }

    private void detachView() {
        DanmakuView old = view;
        view = null;
        if (old == null) return;
        old.clear();
        ViewParent parent = old.getParent();
        if (parent instanceof ViewGroup) {
            ((ViewGroup) parent).removeOnLayoutChangeListener(paneLayoutListener);
            ((ViewGroup) parent).removeView(old);
        }
    }

    /** Connects, switches channel or disconnects, depending on the current state. */
    private void update() {
        try {
            String channel = shouldRun() ? channelName(currentFragment()) : null;
            if ("".equals(lastStopReason)) {
                String channelLog = channel == null ? "unknown" : channel;
                if (!channelLog.equals(lastChannelLog)) {
                    lastChannelLog = channelLog;
                    Logger.d("Danmaku channel: " + channelLog);
                }
            }
            if (channel == null) {
                if (client != null) {
                    DanmakuView overlay = view;
                    if (overlay != null) overlay.clear();
                    if (isPermanentStop(lastStopReason)) {
                        disconnect();
                    } else if (!disconnectScheduled) {
                        // Rotating the screen passes through short states (such as a small player)
                        // that would otherwise disconnect and reconnect every time.
                        disconnectScheduled = true;
                        handler.postDelayed(delayedDisconnect, DISCONNECT_GRACE_MS);
                    }
                }
            } else {
                cancelDelayedDisconnect();
                if (client == null || !client.getChannel().equals(channel)) {
                    disconnect();
                    connect(channel);
                }
            }
            setPolling(view != null && currentFragment() != null);
        } catch (Throwable t) {
            Logger.e("Danmaku update failed", t);
            disconnect();
        }
    }

    /** Stops that disconnect right away: leaving the player or turning danmaku off. */
    private static boolean isPermanentStop(String reason) {
        return "no live theatre".equals(reason) || "no overlay view".equals(reason)
                || "disabled in settings".equals(reason);
    }

    private void cancelDelayedDisconnect() {
        if (disconnectScheduled) {
            disconnectScheduled = false;
            handler.removeCallbacks(delayedDisconnect);
        }
    }

    private void pollTick() {
        polling = false;
        update();
    }

    private void setPolling(boolean enabled) {
        if (enabled && !polling) {
            polling = true;
            handler.postDelayed(poll, CHANNEL_POLL_MS);
        } else if (!enabled && polling) {
            polling = false;
            handler.removeCallbacks(poll);
        }
    }

    private boolean shouldRun() {
        String reason = stopReason();
        if (!reason.equals(lastStopReason)) {
            lastStopReason = reason;
            Logger.d("Danmaku state: " + (reason.isEmpty() ? "running" : "stopped (" + reason + ")"));
        }
        return reason.isEmpty();
    }

    /** @return Why danmaku must not run now, or an empty string if it can run. */
    private String stopReason() {
        DanmakuView overlay = view;
        if (currentFragment() == null) return "no live theatre";
        if (overlay == null) return "no overlay view";
        if (!Settings.DANMAKU_ENABLED.get()) return "disabled in settings";
        if (isPortrait && !Settings.DANMAKU_IN_PORTRAIT.get()) return "portrait";
        if (!overlay.isAttachedToWindow()) return "not attached";
        if (overlay.getWindowVisibility() != View.VISIBLE) return "window not visible";
        if (!overlay.isShown()) return "overlay not shown";
        Activity activity = Utils.findActivity(overlay.getContext());
        if (activity == null || activity.isFinishing()) return "no activity";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity.isInPictureInPictureMode()) {
            return "picture-in-picture";
        }
        int screenWidth = overlay.getResources().getDisplayMetrics().widthPixels;
        if (overlay.getWidth() < screenWidth * MIN_PLAYER_WIDTH_RATIO) {
            return "small player " + overlay.getWidth() + "/" + screenWidth;
        }
        return "";
    }

    private void connect(String channel) {
        Logger.d("Danmaku connecting to #" + channel);
        deliveredCount = 0;
        TwitchIrcClient newClient = new TwitchIrcClient(channel, text -> handler.post(() -> deliver(channel, text)));
        client = newClient;
        newClient.start();
    }

    private void deliver(String channel, String text) {
        TwitchIrcClient current = client;
        DanmakuView overlay = view;
        if (current == null || overlay == null || !current.getChannel().equals(channel)) return;
        if (!"".equals(lastStopReason)) return; // Waiting for the delayed disconnect.
        // The video is far behind: new messages would tell what is about to happen.
        if (Features.spoilerProtection() && LatencyGuard.get().shouldPauseDanmaku()) return;
        try {
            if (++deliveredCount == 1) {
                Logger.d("Danmaku first message shown, overlay " + overlay.getWidth() + "x" + overlay.getHeight());
            }
            overlay.addMessage(text);
        } catch (Throwable t) {
            Logger.e("Danmaku draw failed", t);
        }
    }

    private void disconnect() {
        cancelDelayedDisconnect();
        TwitchIrcClient old = client;
        client = null;
        if (old != null) {
            Logger.d("Danmaku disconnected from #" + old.getChannel());
            old.close();
            DanmakuView overlay = view;
            if (overlay != null) overlay.clear();
        }
    }

    // region Channel name, read by reflection because the app classes are obfuscated.

    /**
     * @return The login name of the channel shown by the live theatre fragment, or null.
     * The fragment's playable model is a StreamModel or a ChannelModel (not obfuscated).
     */
    private static String channelName(Object fragment) {
        if (fragment == null) return null;
        Object playable = invoke(fragment, "getPlayableModel");
        if (playable == null) return null;

        String name = asString(invoke(playable, "getChannelName"));
        if (name == null) {
            Object channel = invoke(playable, "getChannel");
            if (channel != null) name = asString(invoke(channel, "getName"));
        }
        if (name == null) name = asString(invoke(playable, "getName"));
        if (name == null) return null;

        name = name.trim().toLowerCase(Locale.ROOT);
        return CHANNEL_NAME.matcher(name).matches() ? name : null;
    }

    private static String asString(Object value) {
        return value instanceof String && !((String) value).isEmpty() ? (String) value : null;
    }

    /** Calls a method without parameters, found in the class or its superclasses. Returns null on any failure. */
    private static Object invoke(Object target, String methodName) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                Method method = type.getDeclaredMethod(methodName);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (NoSuchMethodException ignored) {
                // Try the superclass.
            } catch (Throwable t) {
                return null;
            }
        }
        try {
            return target.getClass().getMethod(methodName).invoke(target); // Interface default methods.
        } catch (Throwable t) {
            return null;
        }
    }

    // endregion
}
