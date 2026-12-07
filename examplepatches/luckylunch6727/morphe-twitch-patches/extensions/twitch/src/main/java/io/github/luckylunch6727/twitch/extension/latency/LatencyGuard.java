package io.github.luckylunch6727.twitch.extension.latency;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.amazonaws.ivs.player.Player;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.github.luckylunch6727.twitch.extension.shared.Features;
import io.github.luckylunch6727.twitch.extension.shared.Logger;
import io.github.luckylunch6727.twitch.extension.shared.Settings;
import io.github.luckylunch6727.twitch.extension.shared.Utils;

import static io.github.luckylunch6727.twitch.extension.shared.Utils.str;

/**
 * Spoiler protection. Chat arrives at the moment it is written, so when the video is behind the
 * live point, chat tells what is about to happen. Chat is not delayed; instead:
 * <ul>
 * <li>the video plays a little faster while it is behind, until it is close to live again,</li>
 * <li>a small badge shows how far behind the video is,</li>
 * <li>danmaku shows no new messages while the video is far behind.</li>
 * </ul>
 * Runs only while a live stream is open in the theatre. Never throws to the app.
 */
public final class LatencyGuard {
    private static final LatencyGuard INSTANCE = new LatencyGuard();

    private static final long TICK_MS = 1000;
    /** Start catching up this much above the target... */
    private static final long START_ABOVE_TARGET_MS = 1500;
    /** ...for this many ticks in a row, so short jumps of the delay do not start it. */
    private static final int START_AFTER_TICKS = 5;
    /** Stop catching up this close to the target. */
    private static final long STOP_ABOVE_TARGET_MS = 300;
    /**
     * Video that must be loaded ahead to play faster. Playing faster empties this buffer, and an
     * empty buffer stops the sound and the video for about half a second, so keep a wide margin.
     */
    private static final long MIN_BUFFER_TO_START_MS = 2500;
    private static final long MIN_BUFFER_TO_CONTINUE_MS = 1500;
    /** Wait after the video was about to run out before trying again. */
    private static final long LOW_BUFFER_COOLDOWN_MS = 60_000;
    /** Wait after catching up before trying again, so the speed does not change too often. */
    private static final long CAUGHT_UP_COOLDOWN_MS = 30_000;
    /** Danmaku starts again this much below the pause threshold. */
    private static final long DANMAKU_RESUME_BELOW_MS = 2000;
    /** Values above this are not a live stream (such as a replay). */
    private static final long MAX_SENSIBLE_LATENCY_MS = 10 * 60_000L;
    private static final String BADGE_TAG = "morphe_latency_badge";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<WeakReference<Player>> players = new ArrayList<>();

    private WeakReference<Object> fragmentRef;
    private FrameLayout badgeContainer;
    private TextView badge;
    private boolean ticking;

    private WeakReference<Player> speedingPlayer;
    private long cooldownUntil;
    private int ticksAboveTarget;
    private volatile boolean danmakuPaused;
    private long lastLatencyMs = -1;

    private final Runnable tick = this::tick;

    private LatencyGuard() {
    }

    public static LatencyGuard get() {
        return INSTANCE;
    }

    // region Injection points.

    /** Injection point. Called with every video player the app creates. */
    public static void onPlayerCreated(Object player) {
        try {
            if (!Features.spoilerProtection() || !(player instanceof Player)) return;
            INSTANCE.handler.post(() -> INSTANCE.addPlayer((Player) player));
        } catch (Throwable t) {
            Logger.e("Spoiler protection: onPlayerCreated failed", t);
        }
    }

    // endregion

    // region Called from the theatre hooks.

    public void onTheatreViewCreated(Object fragment) {
        try {
            boolean live = fragment != null && fragment.getClass().getName().endsWith("$Live");
            fragmentRef = live ? new WeakReference<>(fragment) : null;
            if (!live) stop();
            else startTicking();
        } catch (Throwable t) {
            Logger.e("Spoiler protection: onTheatreViewCreated failed", t);
        }
    }

    public void onTheatreViewDestroyed(Object fragment) {
        try {
            Object current = currentFragment();
            if (current != null && current != fragment) return;
            fragmentRef = null;
            stop();
        } catch (Throwable t) {
            Logger.e("Spoiler protection: onTheatreViewDestroyed failed", t);
        }
    }

    public void onTheatreRender(View root) {
        try {
            if (currentFragment() == null) return;
            View pane = Utils.findViewByName(root, "player_pane");
            if (pane instanceof ViewGroup) attachBadge((ViewGroup) pane);
            startTicking();
        } catch (Throwable t) {
            Logger.e("Spoiler protection: onTheatreRender failed", t);
        }
    }

    // endregion

    /** True while danmaku must not show new messages because the video is far behind. */
    public boolean shouldPauseDanmaku() {
        return danmakuPaused;
    }

    private Object currentFragment() {
        WeakReference<Object> ref = fragmentRef;
        return ref == null ? null : ref.get();
    }

    private void addPlayer(Player player) {
        for (int i = players.size() - 1; i >= 0; i--) {
            Player existing = players.get(i).get();
            if (existing == null || existing == player) players.remove(i);
        }
        players.add(new WeakReference<>(player));
        while (players.size() > 8) players.remove(0);
    }

    /**
     * The player of the stream being watched: the newest one that is playing with sound.
     * The app also keeps muted players playing, such as the next stream it loads in advance,
     * so a muted one is used only when no player has sound.
     */
    private Player activePlayer() {
        Player muted = null;
        for (int i = players.size() - 1; i >= 0; i--) {
            Player player = players.get(i).get();
            if (player == null) continue;
            try {
                if (player.getState() != Player.State.PLAYING) continue;
                if (!player.isMuted()) return player;
                if (muted == null) muted = player;
            } catch (Throwable t) {
                // Released player.
            }
        }
        return muted;
    }

    private void startTicking() {
        if (ticking) return;
        ticking = true;
        handler.postDelayed(tick, TICK_MS);
    }

    private void stop() {
        ticking = false;
        handler.removeCallbacks(tick);
        resetSpeed("left the stream");
        setDanmakuPaused(false, -1);
        lastLatencyMs = -1;
        detachBadge();
    }

    private void tick() {
        if (!ticking) return;
        try {
            if (currentFragment() == null) {
                stop();
                return;
            }
            update();
        } catch (Throwable t) {
            Logger.e("Spoiler protection: tick failed", t);
            resetSpeed("error");
        }
        if (ticking) handler.postDelayed(tick, TICK_MS);
    }

    private void update() {
        Player player = activePlayer();
        long latency = -1;
        long buffered = -1;
        if (player != null) {
            latency = player.getLiveLatency();
            long ahead = player.getBufferedPosition() - player.getPosition();
            buffered = ahead >= 0 ? ahead : -1;
        }
        boolean valid = latency > 0 && latency < MAX_SENSIBLE_LATENCY_MS;
        if (valid && lastLatencyMs < 0) {
            Logger.d("Spoiler protection: latency " + latency + " ms, buffered ahead " + buffered + " ms");
        }
        lastLatencyMs = valid ? latency : -1;

        // A: catch up.
        Player speeding = speedingPlayer == null ? null : speedingPlayer.get();
        if (speeding != null && speeding != player) resetSpeed("player changed");
        if (!valid || !Settings.LATENCY_CATCH_UP.get()) {
            ticksAboveTarget = 0;
            resetSpeed(valid ? "disabled" : "no latency");
        } else {
            long target = Settings.LATENCY_TARGET_SECONDS.get() * 1000L;
            long now = System.currentTimeMillis();
            if (speedingPlayer == null) {
                ticksAboveTarget = latency > target + START_ABOVE_TARGET_MS ? ticksAboveTarget + 1 : 0;
                // An unknown buffer is not enough: playing faster could empty it.
                boolean enoughBuffer = buffered >= MIN_BUFFER_TO_START_MS;
                if (ticksAboveTarget >= START_AFTER_TICKS && enoughBuffer && now >= cooldownUntil) {
                    float rate = Settings.LATENCY_SPEED_PERCENT.get() / 100f;
                    player.setPlaybackRate(rate);
                    speedingPlayer = new WeakReference<>(player);
                    ticksAboveTarget = 0;
                    Logger.d("Spoiler protection: catching up from " + latency + " ms at " + rate + "x"
                            + ", buffered ahead " + buffered + " ms");
                }
            } else if (latency <= target + STOP_ABOVE_TARGET_MS) {
                cooldownUntil = now + CAUGHT_UP_COOLDOWN_MS;
                resetSpeed("caught up at " + latency + " ms");
            } else if (buffered < MIN_BUFFER_TO_CONTINUE_MS) {
                cooldownUntil = now + LOW_BUFFER_COOLDOWN_MS;
                resetSpeed("little video loaded ahead (" + buffered + " ms)");
            }
        }

        // D: pause danmaku.
        if (valid && Features.danmaku() && Settings.DANMAKU_PAUSE_ON_LATENCY.get()) {
            long threshold = Settings.DANMAKU_PAUSE_LATENCY_SECONDS.get() * 1000L;
            if (!danmakuPaused && latency > threshold) setDanmakuPaused(true, latency);
            else if (danmakuPaused && latency < threshold - DANMAKU_RESUME_BELOW_MS) setDanmakuPaused(false, latency);
        } else {
            setDanmakuPaused(false, latency);
        }

        // B: badge.
        updateBadge(valid ? latency : -1);
    }

    private void resetSpeed(String reason) {
        WeakReference<Player> ref = speedingPlayer;
        speedingPlayer = null;
        Player player = ref == null ? null : ref.get();
        if (player == null) return;
        try {
            player.setPlaybackRate(1f);
            Logger.d("Spoiler protection: normal speed (" + reason + ")");
        } catch (Throwable t) {
            // Released player.
        }
    }

    private void setDanmakuPaused(boolean paused, long latency) {
        if (danmakuPaused == paused) return;
        danmakuPaused = paused;
        Logger.d("Spoiler protection: danmaku " + (paused ? "paused" : "resumed") + " at " + latency + " ms");
    }

    // region Badge.

    private void attachBadge(ViewGroup pane) {
        if (badgeContainer != null && badgeContainer.getParent() == pane) return;
        detachBadge();
        android.content.Context context = pane.getContext();

        // Full size and without a background, so it takes no touches and casts no shadow.
        // A high Z draws it above the player views without changing their order.
        FrameLayout container = new FrameLayout(context);
        container.setTag(BADGE_TAG);
        container.setClickable(false);
        container.setFocusable(false);
        container.setTranslationZ(Utils.dp(context, 100));

        TextView text = new TextView(context);
        text.setTextColor(Color.WHITE);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        int horizontal = Utils.dp(context, 6);
        int vertical = Utils.dp(context, 2);
        text.setPadding(horizontal, vertical, horizontal, vertical);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0x99000000);
        background.setCornerRadius(Utils.dp(context, 4));
        text.setBackground(background);
        text.setVisibility(View.GONE);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        int margin = Utils.dp(context, 8);
        params.setMargins(margin, margin, margin, margin);
        container.addView(text, params);

        pane.addView(container, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        badgeContainer = container;
        badge = text;
    }

    private void detachBadge() {
        FrameLayout old = badgeContainer;
        badgeContainer = null;
        badge = null;
        if (old == null) return;
        ViewParent parent = old.getParent();
        if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(old);
    }

    private void updateBadge(long latency) {
        TextView text = badge;
        if (text == null) return;
        if (latency < 0 || !Settings.LATENCY_BADGE.get()) {
            text.setVisibility(View.GONE);
            return;
        }
        StringBuilder label = new StringBuilder();
        label.append(str("遅延 ", "Delay ")).append(String.format(Locale.ROOT, "%.1fs", latency / 1000f));
        if (speedingPlayer != null) label.append(str(" ・追いつき中", " · catching up"));
        if (danmakuPaused) label.append(str(" ・弾幕停止", " · danmaku paused"));
        text.setText(label);
        text.setVisibility(View.VISIBLE);
    }

    // endregion
}
