/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import android.view.KeyEvent;
import java.lang.ref.WeakReference;

/**
 * Telegram's video viewer tells its player whether to be muted each time a video starts, buffers,
 * shows its first frame or stops casting, and only mutes a video that's about to be sent without
 * sound or one playing on a cast device (#61). Its volume calls give a video full sound on a tap in
 * the editor and none when the editor starts one. Its window's volume keys give full sound only to
 * a video in the editor, so the window hands every key to {@link #volumeKey} first.
 *
 * <p>With the switch on, every video the viewer opens plays without sound until a volume key, a
 * full volume call or the editor's own sound button gives that player its sound. The next video
 * gets a new player and starts silent again. Round videos and the videos playing in a chat never
 * reach the viewer and stay Telegram's.
 *
 * <p>The viewer's mute button ({@link VideoMuteButton}, #185) mutes one player the same way, and
 * Telegram telling that player about its sound again keeps it muted until the button or a volume
 * key gives the sound back. All of it runs on the main thread.
 */
public final class VideoSound {
    private VideoSound() {}

    static final String STARTED_SILENT = "video kept without sound";
    static final String GIVEN_SOUND = "video given its sound";

    /** The player a volume key, a tap or the sound button gave its sound to. */
    private static WeakReference<Object> heard = new WeakReference<>(null);
    /** The last player Telegram itself muted, so its sound coming back counts as asked for. */
    private static WeakReference<Object> mutedByTelegram = new WeakReference<>(null);
    /** The player the switch last kept silent: the one a volume key gives its sound to. */
    private static WeakReference<Object> silenced = new WeakReference<>(null);
    /** The player the mute button muted. */
    private static WeakReference<Object> buttonMuted = new WeakReference<>(null);
    /** The last player told about its sound, and whether it was muted. */
    private static WeakReference<Object> told = new WeakReference<>(null);
    private static boolean toldMuted;

    /**
     * Called in place of the viewer telling its player whether to be muted.
     *
     * @param player the viewer's video player
     * @param mute 1 when Telegram mutes it anyway: a video sent without sound, or one on a cast device
     */
    public static void setMute(Object player, int mute) {
        boolean muted = muted(player, mute != 0);
        stockSetMute(player, muted);
        tell(player, muted);
    }

    /**
     * Called in place of the viewer setting its player's volume.
     *
     * @param player the viewer's video player
     * @param volume 1 for full sound, 0 for none
     */
    public static void setVolume(Object player, float volume) {
        if (volume > 0f) given(player);
        stockSetVolume(player, volume);
        tell(player, volume <= 0f);
    }

    /**
     * Called first in the viewer window's key dispatch, before Telegram handles the key as usual. A
     * press of either volume key gives the video the switch kept silent, or the mute button muted,
     * its sound.
     *
     * @param player the viewer's video player, or null with no video open
     * @param event the key the window got
     */
    public static void volumeKey(Object player, KeyEvent event) {
        if (player == null || event == null || (silenced.get() != player && buttonMuted.get() != player)) return;
        if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() != 0) return;
        int key = event.getKeyCode();
        if (key != KeyEvent.KEYCODE_VOLUME_UP && key != KeyEvent.KEYCODE_VOLUME_DOWN) return;
        silenced = new WeakReference<>(null);
        buttonMuted = new WeakReference<>(null);
        given(player);
        stockSetMute(player, false);
        tell(player, false);
    }

    /** What the player is told: Telegram's own mute, the button's, or none until this player was given its sound. */
    static boolean muted(Object player, boolean telegramMutes) {
        if (telegramMutes) {
            mutedByTelegram = new WeakReference<>(player);
            // Telegram's own mute, a cast or a video sent without sound, is never the key's to lift.
            if (silenced.get() == player) silenced = new WeakReference<>(null);
            return true;
        }
        // Telegram unmuting a player it had muted is the editor's sound button, or casting ending.
        if (mutedByTelegram.get() == player) {
            mutedByTelegram = new WeakReference<>(null);
            given(player);
        }
        if (buttonMuted.get() == player) return true;
        boolean silent = heard.get() != player && startsSilent();
        silenced = new WeakReference<>(silent ? player : null);
        return silent;
    }

    /**
     * The mute button's tap: mutes the player, or gives a muted one its sound.
     *
     * @return whether the player is muted now
     */
    static boolean toggle(Object player) {
        boolean mute = !isMuted(player);
        if (mute) {
            buttonMuted = new WeakReference<>(player);
        } else {
            buttonMuted = new WeakReference<>(null);
            if (silenced.get() == player) silenced = new WeakReference<>(null);
            given(player);
        }
        stockSetMute(player, mute);
        tell(player, mute);
        return mute;
    }

    /** Whether the player was last told to be muted, or given no volume. */
    static boolean isMuted(Object player) {
        return player != null && told.get() == player && toldMuted;
    }

    /** Whether Telegram's own mute, a cast or a video sent without sound, holds the player. */
    static boolean heldByTelegram(Object player) {
        return player != null && mutedByTelegram.get() == player;
    }

    private static void tell(Object player, boolean muted) {
        told = new WeakReference<>(player);
        toldMuted = muted;
        VideoMuteButton.told(player);
    }

    private static void given(Object player) {
        if (heard.get() == player) return;
        heard = new WeakReference<>(player);
        HookStatus.counted(FamilyNames.KEEP_VIDEOS_MUTED, GIVEN_SOUND);
    }

    private static boolean startsSilent() {
        HookStatus.invoked(FamilyNames.KEEP_VIDEOS_MUTED);
        try {
            if (!Utils.settingsReady() || !Settings.VIDEO_STARTS_SILENT.get()) return false;
            HookStatus.counted(FamilyNames.KEEP_VIDEOS_MUTED, STARTED_SILENT);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "video sound", failure);
            return false;
        }
    }

    static void reset() {
        heard = new WeakReference<>(null);
        mutedByTelegram = new WeakReference<>(null);
        silenced = new WeakReference<>(null);
        buttonMuted = new WeakReference<>(null);
        told = new WeakReference<>(null);
        toldMuted = false;
    }

    /** The player's own mute. Replaced with the player's method when patching. */
    public static void stockSetMute(Object player, boolean mute) {}

    /** The player's own volume. Replaced with the player's method when patching. */
    public static void stockSetVolume(Object player, float volume) {}
}
