package io.github.sabopura.violatv.playback;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.danmaku.DanmakuButton;

/**
 * The player's tools as one list, for the buttons Clear Stage puts by the chat's message box and its sheet. Each tool
 * runs what the player's settings sheet (PlayerMenu) or the player's own button already runs, and shows only while
 * that feature is in, working and has something to act on; nothing here plays or stops anything by itself. Reload
 * and the sleep timer need no switch of their own here (see [available]); the others show while theirs is on. The ids are
 * the values of Clear Stage's pin choices in the registry.
 */
public final class Tools {
    public static final String RELOAD = "reload";
    public static final String SLEEP = "sleep_timer";
    public static final String QUALITY = "quality";
    public static final String AUDIO_ONLY = "audio_only";
    public static final String CAPTIONS = "captions";
    public static final String SPEED = "speed";
    public static final String DANMAKU = "danmaku";
    public static final String MUTE = "mute";
    public static final String LOCK = "lock";
    public static final String CATCH_UP = "catch_up";
    public static final String CHAPTERS = "chapters";
    /** Every tool, in the order the sheet lists them. */
    public static final String[] ALL = {QUALITY, AUDIO_ONLY, CAPTIONS, RELOAD, SLEEP, DANMAKU, SPEED, MUTE, LOCK, CHAPTERS, CATCH_UP};
    /** Twitch's player settings (the gear), where its quality rows are. */
    static final String GEAR = "settings_button";

    private Tools() {
    }

    /** Whether a player sits on the stream screen now (not a feed preview), so the tools have one to act on. */
    public static boolean playerOnScreen() {
        View shown = OnScreen.view();
        return OnScreen.presenter() != null && shown != null && shown.isAttachedToWindow() && OnScreen.inTheatre(shown);
    }

    /** The player on the stream screen (as the player hooks saw it take its view) while it is in the window, or null. */
    public static View player() {
        return playerOnScreen() ? OnScreen.view() : null;
    }

    /** The presenter of the player on the stream screen while its view is in the window, or null. */
    public static Object presenter() {
        return playerOnScreen() ? OnScreen.presenter() : null;
    }

    /** Whether [player] and [presenter] are still the stream screen's active player. */
    public static boolean samePlayer(View player, Object presenter) {
        return player != null && presenter != null && player == player() && presenter == presenter();
    }

    /** Whether [tool] can be used now: its feature is in and on, and the player on screen has what it acts on. */
    public static boolean available(String tool) {
        try {
            if (!playerOnScreen()) return false;
            switch (tool) {
                // Reload and the sleep timer are taps the viewer makes, so they work from Clear Stage with their
                // switches off too (the switches also start a reload on a stall and add the gear's rows).
                case RELOAD:
                    return PlayerEvents.applied(Features.PLAYBACK_RELOAD) && !Guard.failed(Features.PLAYBACK_RELOAD) && Reload.shown();
                case SLEEP:
                    return PlayerEvents.applied(Features.PLAYBACK_SLEEP_TIMER) && !Guard.failed(Features.PLAYBACK_SLEEP_TIMER);
                case AUDIO_ONLY:
                    return PlayerEvents.applied(Features.PLAYBACK_AUDIO_ONLY) && AudioOnly.manualAllowed() && AudioOnly.menuShown();
                case CAPTIONS:
                    return PlayerEvents.applied(Features.PLAYBACK_LIVE_CAPTIONS) && LiveCaptions.on();
                case CATCH_UP:
                    return PlayerEvents.applied(Features.PLAYBACK_SPEED) && Speed.on() && Speed.canCatchUp();
                case SPEED:
                    return PlayerEvents.applied(Features.PLAYBACK_SPEED) && Speed.on();
                case CHAPTERS:
                    return PlayerEvents.applied(Features.PLAYBACK_VOD_CHAPTERS) && VodChapters.shown();
                case MUTE:
                    return PlayerEvents.applied(Features.PLAYBACK_MUTE_LOCK) && TouchLock.muteShown();
                case LOCK:
                    return PlayerEvents.applied(Features.PLAYBACK_MUTE_LOCK) && TouchLock.on();
                case DANMAKU:
                    return PlayerEvents.applied(Features.DANMAKU_CHAT) && !Settings.paused() && !Guard.failed(Features.DANMAKU_CHAT);
                case QUALITY:
                    return gear() != null;
                default:
                    return false;
            }
        } catch (Throwable error) {
            Guard.failed(featureOf(tool), error);
            return false;
        }
    }

    /** The persistent switch the menu can enable. Other tools are manual actions even with their switch off. */
    public static int prerequisite(String tool) {
        switch (tool) {
            case SPEED:
            case CATCH_UP:
            case CAPTIONS:
            case MUTE:
            case LOCK:
            case CHAPTERS:
                return featureOf(tool);
            default:
                return -1;
        }
    }

    /** Independent of the current stream. A missing or self-disabled feature cannot be enabled here. */
    public static boolean supported(String tool) {
        int feature = featureOf(tool);
        return (QUALITY.equals(tool) || PlayerEvents.applied(feature)) && !Guard.failed(feature);
    }

    /** The tool's short name. */
    public static String title(String tool) {
        switch (tool) {
            case RELOAD:
                return Notice.text("Reload", "再読み込み");
            case SLEEP:
                return Notice.text("Sleep", "スリープ");
            case QUALITY:
                return Notice.text("Quality", "画質");
            case AUDIO_ONLY:
                return Notice.text("Audio", "音声のみ");
            case CAPTIONS:
                return Notice.text("Captions", "字幕");
            case CATCH_UP:
                return Notice.text("Catch up", "追いつく");
            case SPEED:
                return Notice.text("Speed", "速度");
            case DANMAKU:
                return Notice.text("Danmaku", "弾幕");
            case MUTE:
                return Notice.text("Mute", "消音");
            case LOCK:
                return Notice.text("Lock", "ロック");
            case CHAPTERS:
                return Notice.text("Chapters", "チャプター");
            default:
                return tool;
        }
    }

    /** What the tool is set to now, in a word or two (the sheet's second line), or null when it has no state. */
    public static String state(String tool) {
        try {
            switch (tool) {
                case RELOAD:
                    return Notice.text("Now", "今すぐ");
                case SLEEP:
                    return after(Sleep.label());
                case CATCH_UP:
                    long seconds = Math.round(Speed.delay() / 1000.0);
                    return Notice.text(seconds + "s behind", "遅れ" + seconds + "秒");
                case SPEED:
                    return after(Speed.label());
                case AUDIO_ONLY:
                case CAPTIONS:
                case DANMAKU:
                case MUTE:
                    return active(tool) ? Notice.text("On", "オン") : Notice.text("Off", "オフ");
                case LOCK:
                    return Notice.text("Touch off", "タッチ無効");
                case CHAPTERS:
                    return Notice.text("Jump", "移動");
                case QUALITY:
                    return quality();
                default:
                    return null;
            }
        } catch (Throwable error) {
            Guard.failed(featureOf(tool), error);
            return null;
        }
    }

    /** Whether the tool is switched on now (danmaku flying, the player muted): its icon is drawn heavier then. */
    public static boolean active(String tool) {
        try {
            if (AUDIO_ONLY.equals(tool)) return AudioOnly.active();
            if (CAPTIONS.equals(tool)) return LiveCaptions.captionsActive();
            if (DANMAKU.equals(tool)) return DanmakuButton.danmakuOn();
            if (MUTE.equals(tool)) return Boolean.TRUE.equals(TouchLock.muted());
        } catch (Throwable error) {
            Guard.failed(featureOf(tool), error);
        }
        return false;
    }

    /** Same order and units as the speed picker opened by a pin. */
    public static String[] speeds() {
        return Speed.labels();
    }

    /** Recheck the player and presenter at release. A drag must not change the next stream. */
    public static void adjustSpeed(View player, Object presenter, int index) {
        try {
            if (!samePlayer(player, presenter) || !available(SPEED)) return;
            Speed.set(presenter, Speed.RATES[index]);
            PlayerMenu.refresh();
        } catch (Throwable error) {
            Guard.failed(Features.PLAYBACK_SPEED, error);
        }
    }

    /** Whether a tap leaves the sheet open (a switch that flips in place) rather than closing it first. */
    public static boolean flips(String tool) {
        return AUDIO_ONLY.equals(tool) || DANMAKU.equals(tool) || MUTE.equals(tool);
    }

    /** Runs [tool] as the player's settings or button runs it. A tool that fails turns its own feature off alone. */
    public static void tap(String tool, View from) {
        try {
            if (!available(tool)) return;
            switch (tool) {
                case RELOAD:
                    Reload.fromMenu();
                    break;
                case SLEEP:
                    // The timer stops the player only while its switch is on: setting one from here turns it on.
                    if (!Settings.switched(Features.PLAYBACK_SLEEP_TIMER)) Settings.set(from.getContext(), Features.PLAYBACK_SLEEP_TIMER, true);
                    Sleep.choose();
                    break;
                case AUDIO_ONLY:
                    AudioOnly.manualToggle();
                    break;
                case CAPTIONS:
                    CaptionHistorySheet.show();
                    break;
                case CATCH_UP:
                    Speed.catchUp();
                    break;
                case SPEED:
                    Speed.choose();
                    break;
                case CHAPTERS:
                    VodChapters.choose();
                    break;
                case MUTE:
                    TouchLock.toggleMute();
                    break;
                case LOCK:
                    TouchLock.lock();
                    break;
                case DANMAKU:
                    DanmakuButton.toggle(from.getContext());
                    break;
                case QUALITY:
                    if (QuickQuality.show(from)) break;
                    View gear = gear();
                    if (gear != null) gear.performClick();
                    break;
                default:
                    break;
            }
        } catch (Throwable error) {
            Guard.failed(featureOf(tool), error);
        }
    }

    /** The feature a tool belongs to, which its failure turns off. Quality is Twitch's own sheet, opened by Clear Stage. */
    static int featureOf(String tool) {
        switch (tool) {
            case RELOAD:
                return Features.PLAYBACK_RELOAD;
            case SLEEP:
                return Features.PLAYBACK_SLEEP_TIMER;
            case AUDIO_ONLY:
                return Features.PLAYBACK_AUDIO_ONLY;
            case CAPTIONS:
                return Features.PLAYBACK_LIVE_CAPTIONS;
            case CATCH_UP:
            case SPEED:
                return Features.PLAYBACK_SPEED;
            case CHAPTERS:
                return Features.PLAYBACK_VOD_CHAPTERS;
            case MUTE:
            case LOCK:
                return Features.PLAYBACK_MUTE_LOCK;
            case DANMAKU:
                return Features.DANMAKU_CHAT;
            default:
                return Features.INTERFACE_CLEAR_STAGE;
        }
    }

    /** The part of a row's text after its name ("Playback speed: 1.5x" gives "1.5x"), first letter raised. */
    static String after(String label) {
        if (label == null) return null;
        int colon = label.indexOf(": ");
        int wide = label.indexOf('：');
        String rest = colon >= 0 ? label.substring(colon + 2) : wide >= 0 ? label.substring(wide + 1) : label;
        rest = rest.trim();
        return rest.isEmpty() ? null : rest.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + rest.substring(1);
    }

    /** The quality the player on screen plays ("Auto · 1080p60"), read only where the patch made IVS's quality readable. */
    static String quality() {
        if (!PlayerEvents.applied(Features.PLAYBACK_AUDIO_ONLY)) return Notice.text("Player settings", "プレイヤーの設定");
        Object media = OnScreen.media(OnScreen.presenter());
        Object quality = media == null ? null : AudioOnly.quality(media);
        String name = quality == null ? null : AudioOnly.name(quality);
        if (name == null || name.isEmpty() || name.length() > 24) return Notice.text("Player settings", "プレイヤーの設定");
        name = name.replace(" (source)", "");
        return AudioOnly.autoQuality(media) ? Notice.text("Auto", "自動") + " · " + name : name;
    }

    /** Twitch's gear of the player on screen, or null. */
    static View gear() {
        return control(GEAR);
    }

    /**
     * Twitch's player button [name] of the player on screen, or null when the player has none. Only the stream
     * screen's video container (its video and its controls) is looked in, nearest the video first: the home feed's
     * preview keeps buttons of its own in the screen under it, which must never be pressed.
     */
    static View control(String name) {
        View player = OnScreen.view();
        if (player == null || !player.isAttachedToWindow()) return null;
        ViewGroup theatre = OnScreen.theatre(player);
        if (theatre == null) return null;
        int id = Ids.of(player.getContext(), name);
        if (id == 0) return null;
        // [theatre] is one of the player view's parents (that's how it was found), so the walk ends there.
        for (ViewParent parent = player.getParent(); ; parent = parent.getParent()) {
            View found = ((ViewGroup) parent).findViewById(id);
            if (found != null || parent == theatre) return found;
        }
    }
}
