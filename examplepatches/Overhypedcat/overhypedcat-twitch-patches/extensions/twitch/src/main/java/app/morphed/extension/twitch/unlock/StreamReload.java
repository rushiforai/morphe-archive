package app.morphed.extension.twitch.unlock;

import android.net.Uri;

import com.amazonaws.ivs.player.Player;

import java.net.URLDecoder;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphed.extension.twitch.App;
import app.morphed.extension.twitch.Messages;
import app.morphed.extension.twitch.adblock.AccessTokenClient;
import app.morphed.extension.twitch.adblock.AdBlocker;
import app.morphed.extension.twitch.adblock.BackupStreamFinder;
import app.morphed.extension.twitch.adblock.Http;
import app.morphed.extension.twitch.adblock.UrlConnectionHttp;
import app.morphed.extension.twitch.patches.DebugLog;
import app.morphed.extension.twitch.patches.PlayerRefresher;
import app.morphed.extension.twitch.patches.Watching;
import app.morphed.extension.twitch.settings.PatchSettings;

/**
 * The quality unlock switched on: the stream on screen is loaded again, so its list of qualities is asked for anew
 * and comes through the unlock (otherwise it would only change once the stream is opened again). Its own address is
 * loaded while its token has time left; a token about to run out (they last 20 minutes) is asked anew first, as the
 * same player type with the viewer's login. A stream that goes on in its preview's player (tapped on Home) is asked
 * anew as the app's own player: previews are left alone by the unlock.
 */
final class StreamReload {
    /** Switched on and left on this long: a quick on and off loads nothing, and many switches load once. */
    static final long SETTLE_MS = 700;
    /** A reload that failed is tried again after these waits before it is told (a token ask can fail a moment). */
    static final long[] RETRY_MS = {2_000, 6_000};
    /** A token with less than this left is asked anew. */
    static final long MIN_LEFT_S = 60;
    /** The player type Twitch's app asks for a stream opened to watch. */
    static final String WATCHED_TYPE = "mobile_player@android";

    private static final Pattern TOKEN = Pattern.compile("[?&]token=([^&]+)");
    private static final Pattern EXPIRES = Pattern.compile("\"expires\"\\s*:\\s*(\\d+)");
    private static final Pattern PLAYER_TYPE = Pattern.compile("\"player_type\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern PLATFORM = Pattern.compile("\"platform\"\\s*:\\s*\"([^\"]+)\"");
    /** Each switch counts up: a reload planned before a later switch is dropped. */
    private static final AtomicInteger SWITCHES = new AtomicInteger();

    private StreamReload() {
    }

    static final String TO_UNLOCK = "reopen it to see the unlocked qualities";
    static final String TO_LOCK = "reopen it to go back to the qualities Twitch offers here";

    static void switchedOn(ScheduledExecutorService background) {
        int mine = SWITCHES.incrementAndGet();
        attempt(background, mine, 0, SETTLE_MS, TO_UNLOCK);
    }

    /**
     * Switched off. unlocked: the channel whose stream was playing unlocked, or null; it is loaded again when it is
     * the one on screen, as it plays the VPN's playlist until then.
     */
    static void switchedOff(ScheduledExecutorService background, String unlocked) {
        int mine = SWITCHES.incrementAndGet();
        if (unlocked != null) attempt(background, mine, 0, 0, TO_LOCK, unlocked);
    }

    /**
     * The stream on screen loaded again now, its list of qualities decided afresh (the unlock left a slow VPN, or
     * tries again after one). orElse: what the viewer can do if that fails.
     */
    static void again(ScheduledExecutorService background, String orElse) {
        int mine = SWITCHES.incrementAndGet();
        attempt(background, mine, 0, 0, orElse);
    }

    private static void attempt(ScheduledExecutorService background, int mine, int tries, long afterMs, String orElse) {
        attempt(background, mine, tries, afterMs, orElse, null);
    }

    /** only: when switched off, the channel to load again (another on screen is left alone). */
    private static void attempt(ScheduledExecutorService background, int mine, int tries, long afterMs, String orElse, String only) {
        boolean on = !TO_LOCK.equals(orElse);
        background.schedule(() -> {
            if (!current(mine, on)) return;
            App.onMain(() -> { // (the app uses its players there)
                if (!current(mine, on)) return;
                Player player = PlayerRefresher.shownPlayer();
                if (player == null) { // (the next stream opened goes through the unlock anyway)
                    DebugLog.log("Quality unlock: no stream on screen to load again");
                    return;
                }
                String url = urlOf(player);
                if (url == null) {
                    DebugLog.log("Quality unlock: the player on screen isn't known to have loaded a stream");
                    QualityUnlock.reloadFailed("Couldn't tell which stream is playing, " + orElse);
                    return;
                }
                String channel = QualityUnlock.channelOf(url);
                if (channel == null) {
                    DebugLog.log("Quality unlock: a past broadcast is on screen, not loaded again");
                    return;
                }
                if (!isFor(only, channel)) {
                    DebugLog.log("Quality unlock: " + channel + " on screen wasn't unlocked, not loaded again");
                    return;
                }
                background.execute(() -> {
                    if (!current(mine, on)) return;
                    try {
                        reload(mine, url, channel, orElse);
                    } catch (Throwable t) {
                        DebugLog.log("Quality unlock: reloading the stream failed: " + t);
                        if (tries < RETRY_MS.length) {
                            attempt(background, mine, tries + 1, RETRY_MS[tries], orElse, only);
                        } else if (current(mine, on)) {
                            QualityUnlock.reloadFailed("Couldn't load the stream again (" + Messages.of(t) + "), " + orElse);
                        }
                    }
                });
            });
        }, afterMs, TimeUnit.MILLISECONDS);
    }

    /** What the player has loaded; a player whose own address isn't known: the stream opened to watch. */
    private static String urlOf(Player player) {
        String loaded = PlayerRefresher.loadedUrl(player);
        return loaded != null ? loaded : Watching.watchedUrl();
    }

    /** Whether the stream of channel on screen is to be loaded again; only: the one channel meant, or null for any. */
    static boolean isFor(String only, String channel) {
        return only == null || only.equals(channel);
    }

    /** Still the last switch, and the switch as it was then (on, or off). */
    private static boolean current(int switchNumber, boolean on) {
        return switchNumber == SWITCHES.get() && PatchSettings.qualityUnlock() == on;
    }

    private static void reload(int mine, String url, String channel, String orElse) throws java.io.IOException {
        boolean on = !TO_LOCK.equals(orElse);
        String load = url;
        String type = newTokenType(url, System.currentTimeMillis() / 1000);
        if (type != null) {
            AccessTokenClient.Token fresh = new AccessTokenClient(new UrlConnectionHttp(), TwitchLogin::token,
                    DebugLog::log).fetch(channel, type);
            // (refused for now: tried again like a failed ask)
            if (fresh == null) throw new java.io.IOException("Twitch gave no new token for " + channel);
            load = BackupStreamFinder.usherUrl(url, fresh);
            DebugLog.log("Quality unlock: a new token asked for the stream, as " + type);
        }
        if (TO_UNLOCK.equals(orElse)) {
            // Decided first, while it plays on: loading it again only helps when the VPN offers more (a failed or
            // empty decision would bring back the same list), and the load then gets that playlist at once.
            Http.Response direct = new UrlConnectionHttp().get(load, java.util.Collections.emptyMap());
            if (!direct.isOk()) throw new java.io.IOException("Twitch answered " + direct.status + " for " + channel + "'s playlist");
            if (!current(mine, on)) return;
            if (!QualityUnlock.decideAhead(load, direct.body)) {
                DebugLog.log("Quality unlock: " + channel + " not loaded again, the VPN gave it nothing more or failed (the line says which)");
                return;
            }
        }
        String address = load;
        App.onMain(() -> {
            if (!current(mine, on)) return; // (switched again while the token was asked for: that switch decides)
            // (another stream opened while the token was asked for: it isn't this one's to load)
            Player player = PlayerRefresher.shownPlayer();
            if (player == null || !channel.equals(QualityUnlock.channelOf(urlOf(player)))) {
                DebugLog.log("Quality unlock: " + channel + " isn't on screen any more, not loaded again");
                return;
            }
            try {
                Player.State state = player.getState();
                boolean playing = state == Player.State.PLAYING || state == Player.State.BUFFERING;
                // (Player.load(Uri): IVS's own, found by name; the stubs it's compiled against have no Android classes)
                player.getClass().getMethod("load", Uri.class).invoke(player, Uri.parse(address));
                if (playing) player.play(); // (a paused stream stays paused)
                if (!on) QualityUnlock.servedDirect(channel); // (until this load, a later switch-off reloads it too)
                DebugLog.log("Quality unlock: " + channel + " loaded again");
            } catch (Throwable t) {
                if (!current(mine, on)) return;
                if (t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null) t = t.getCause();
                DebugLog.log("Quality unlock: loading the stream again failed: " + t);
                QualityUnlock.reloadFailed("Couldn't load the stream again (" + Messages.of(t) + "), " + orElse);
            }
        });
    }

    /** The type to ask a new token as before url is loaded again at nowS, or null: its own token still serves. */
    static String newTokenType(String url, long nowS) {
        if (AdBlocker.isPreview(url)) return WATCHED_TYPE;
        String token = tokenJson(url);
        return secondsLeft(token, nowS) < MIN_LEFT_S ? tokenType(token) : null;
    }

    /** The token's JSON in an usher address, or "" when it has none. */
    static String tokenJson(String usherUrl) {
        Matcher token = TOKEN.matcher(usherUrl);
        if (!token.find()) return "";
        try {
            return URLDecoder.decode(token.group(1), "UTF-8");
        } catch (java.io.UnsupportedEncodingException | IllegalArgumentException e) {
            return "";
        }
    }

    /** Seconds the token has left at nowS (unix seconds); 0 when it says nothing (asked anew). */
    static long secondsLeft(String tokenJson, long nowS) {
        Matcher expires = EXPIRES.matcher(tokenJson);
        return expires.find() ? Long.parseLong(expires.group(1)) - nowS : 0;
    }

    /** The token's player type and platform, as the token client asks them ("site@android"). */
    static String tokenType(String tokenJson) {
        Matcher type = PLAYER_TYPE.matcher(tokenJson);
        Matcher platform = PLATFORM.matcher(tokenJson);
        return (type.find() ? type.group(1) : "site") + "@" + (platform.find() ? platform.group(1) : "android");
    }
}
