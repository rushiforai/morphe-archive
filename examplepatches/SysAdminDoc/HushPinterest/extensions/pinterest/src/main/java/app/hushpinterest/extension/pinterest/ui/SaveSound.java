/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.Arrays;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * The sounds Custom save sound plays (#41, #48): files picked in Android's file picker, kept by
 * their address along with the lasting read grant the picker hands over. One plays when a pin is
 * saved, and an optional second one when a pin goes into a board picked on the Save to sheet.
 *
 * <p>The files stay out of settings files. The address of a file picked on one phone means nothing
 * on another, and the grant to read it can't travel with it.
 *
 * <p>A picked sound plays on a player of its own, never one Pinterest keeps. Pinterest frees its
 * player when the Save to sheet or the pin page stops, which cut a longer sound off as the sheet
 * closed after a save.
 *
 * <p>One save makes one sound (#63). Pinterest sounds a save at the tap and again when it lands,
 * or at the tap and then at the board pick, so a tap only arms the sound: it plays after
 * {@link #TAP_WAIT_MS} unless a Save to sheet opens first, which moves it to the board pick, or the
 * save lands first, which plays it there. A landing right after the armed sound played stays quiet.
 */
public final class SaveSound {
    private SaveSound() {}

    /** One picked sound: the file's address, or empty for none, and its name as the picker showed it. */
    public static final class Slot {
        public final StringSetting file;
        public final StringSetting name;

        Slot(String key) {
            file = new StringSetting(key, "", false, false);
            name = new StringSetting(key + "_name", "", false, false);
        }

        /** The picked file, or null when there's none or the saved address can't be read. */
        @Nullable
        public Uri picked() {
            try {
                String saved = file.get();
                return saved == null || saved.isEmpty() ? null : Uri.parse(saved);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.CUSTOM_SAVE_SOUND, "picked sound read", failure);
                return null;
            }
        }

        /** The picked file's name, or null when nothing is picked or its app didn't say. */
        @Nullable
        public String name() {
            if (picked() == null) return null;
            try {
                String saved = name.get();
                return saved == null || saved.isEmpty() ? null : saved;
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.CUSTOM_SAVE_SOUND, "picked sound name read", failure);
                return null;
            }
        }
    }

    /** The sound for every save. */
    public static final Slot MAIN = new Slot("hushpinterest_save_sound");

    /** The sound for a save into a board picked on the Save to sheet. With none, {@link #MAIN} plays there. */
    public static final Slot BOARD = new Slot("hushpinterest_board_save_sound");

    public static final StringSetting PICKED = MAIN.file;
    public static final StringSetting NAME = MAIN.name;

    /** How loud a picked sound plays, as a percent of the media volume. */
    public static final StringSetting VOLUME = new StringSetting("hushpinterest_save_sound_volume", "100", false, false);

    /** The volumes Save sound volume offers, loudest first. */
    public static final String[] VOLUMES = {"100", "75", "50", "25"};

    /** Which of the phone's volumes a picked sound follows (#48): media, as before, or notification. */
    public static final StringSetting STREAM = new StringSetting("hushpinterest_save_sound_stream", "media", false, false);

    public static final String MEDIA = "media";
    public static final String NOTIFICATION = "notification";

    /** The volumes Save sound follows offers, the one every earlier version used first. */
    public static final String[] STREAMS = {MEDIA, NOTIFICATION};

    /** How long a tapped save waits for a Save to sheet or its landing before its sound plays. */
    static final long TAP_WAIT_MS = 700;

    /** A tap this soon after a Save to sheet opened belongs to the save the sheet finishes. */
    static final long PICKER_TAP_MS = 1500;

    /** How long a landing after an armed sound played counts as the same save. */
    static final long LANDING_MS = 15_000;

    /** What happened to a save's sound. */
    enum Outcome {
        /** A picked sound started. */
        PLAYED,
        /** This save's sound already played, or the picked volume is off: nothing plays, Pinterest's neither. */
        QUIET,
        /** The picked file didn't open: Pinterest's own sound should play. */
        FAILED
    }

    @Nullable private static MediaPlayer playing;

    @Nullable private static Handler main;
    @Nullable private static Context armedContext;
    private static boolean armedBoard;
    private static int armedFallback;
    private static boolean picking;
    private static long pickerAt = Long.MIN_VALUE / 2;
    private static boolean quiet;
    private static long quietUntil;
    private static int plays;
    private static int lastUsage = -1;
    private static final Runnable FLUSH = SaveSound::flush;

    /** The main sound, or null when there's none or the saved address can't be read. */
    @Nullable
    public static Uri picked() {
        return MAIN.picked();
    }

    /** The main sound's name, or null when nothing is picked. */
    @Nullable
    public static String name() {
        return MAIN.name();
    }

    /** The saved volume in percent, or 100 for anything Save sound volume doesn't offer. */
    public static int volume() {
        String saved = VOLUME.get();
        return Arrays.asList(VOLUMES).contains(saved) ? Integer.parseInt(saved) : 100;
    }

    /** The saved volume to follow, or media for anything Save sound follows doesn't offer. */
    public static String stream() {
        return NOTIFICATION.equals(STREAM.get()) ? NOTIFICATION : MEDIA;
    }

    /** The AudioAttributes usage a picked sound plays with, which picks the volume it follows. */
    static int usage() {
        return NOTIFICATION.equals(stream()) ? AudioAttributes.USAGE_NOTIFICATION : AudioAttributes.USAGE_MEDIA;
    }

    /**
     * Whether the followed volume can make a sound now. Media asks what Pinterest asks before its
     * own sounds: the ringer on or on vibrate, and media volume above zero. Notification asks what
     * the phone's own notifications do: the ringer on, and notification volume above zero. Nothing
     * here changes a volume.
     */
    static boolean streamAllowed(Context context) {
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audio == null) return false;
        int ringer = audio.getRingerMode();
        if (NOTIFICATION.equals(stream())) {
            return ringer == AudioManager.RINGER_MODE_NORMAL && audio.getStreamVolume(AudioManager.STREAM_NOTIFICATION) > 0;
        }
        if (ringer != AudioManager.RINGER_MODE_NORMAL && ringer != AudioManager.RINGER_MODE_VIBRATE) return false;
        return audio.getStreamVolume(AudioManager.STREAM_MUSIC) > 0;
    }

    /**
     * A save was tapped where Pinterest plays its tap sound, or a one-tap save started. Arms this
     * save's sound, the board one when {@code board}, to play after {@link #TAP_WAIT_MS} unless a
     * Save to sheet opens or the save lands first. A tap right after a Save to sheet opened belongs
     * to the save that sheet finishes, so its sound waits for the board pick. {@code fallback} is
     * Pinterest's own raw sound, played if the picked file doesn't open, or 0 for none.
     */
    static void tap(Context context, boolean board, int fallback) {
        Handler handler = handler();
        long now = SystemClock.uptimeMillis();
        synchronized (SaveSound.class) {
            if (now - pickerAt < PICKER_TAP_MS) {
                picking = true;
                return;
            }
            picking = false;
            quiet = false;
            armedBoard = armedContext != null && armedBoard || board;
            if (fallback != 0) armedFallback = fallback;
            Context app = context.getApplicationContext();
            armedContext = app != null ? app : context;
        }
        handler.removeCallbacks(FLUSH);
        handler.postDelayed(FLUSH, TAP_WAIT_MS);
    }

    /**
     * A Save to sheet is opening. The save tapped just before it lands at the board pick, so its
     * armed sound waits for that. If the sound already played, the sheet came up slowly and the
     * pick stays quiet.
     */
    static void pickerOpened() {
        long now = SystemClock.uptimeMillis();
        boolean wasArmed;
        synchronized (SaveSound.class) {
            pickerAt = now;
            wasArmed = armedContext != null;
            if (wasArmed) {
                disarm();
                picking = true;
            } else if (quiet && now < quietUntil) {
                quietUntil = Long.MAX_VALUE;
            }
        }
        if (wasArmed) {
            handler().removeCallbacks(FLUSH);
            HookStatus.counted(FamilyNames.CUSTOM_SAVE_SOUND, "save sound kept for the board pick");
        }
    }

    /** True while a tapped save waits on a Save to sheet for its board. */
    static boolean picking() {
        synchronized (SaveSound.class) {
            return picking;
        }
    }

    /**
     * A save landed, where Pinterest plays its own sound for it: the chime once the save is done,
     * or the board pick. Plays the save's sound now, the board one when {@code board} or when the
     * tap asked for it, unless its armed sound already played. {@code sounding} is true where
     * Pinterest is already making its own sound's player: on the media volume the picked sound then
     * plays wherever Pinterest's would, as it always has, and only the notification volume is asked.
     */
    static Outcome landed(Context context, boolean board, boolean sounding) {
        boolean wasArmed;
        synchronized (SaveSound.class) {
            wasArmed = armedContext != null;
            if (wasArmed) {
                board = board || armedBoard;
                disarm();
            } else if (quiet && SystemClock.uptimeMillis() < quietUntil) {
                quiet = false;
                picking = false;
                HookStatus.counted(FamilyNames.CUSTOM_SAVE_SOUND, "a save's second sound stayed quiet");
                return Outcome.QUIET;
            }
            picking = false;
        }
        if (wasArmed) handler().removeCallbacks(FLUSH);
        return playNow(context, board, sounding);
    }

    /**
     * A save went straight into a board tab's board, which Pinterest never sounds: its sound, the
     * board one when picked, plays now, and anything held or quieted for an earlier save is let go.
     */
    static Outcome saved(Context context) {
        synchronized (SaveSound.class) {
            disarm();
            picking = false;
            quiet = false;
        }
        handler().removeCallbacks(FLUSH);
        return playNow(context, true, false);
    }

    /** The armed sound's wait is over with no Save to sheet and no landing: it plays now. */
    private static void flush() {
        Context context;
        boolean board;
        int fallback;
        synchronized (SaveSound.class) {
            if (armedContext == null) return;
            context = armedContext;
            board = armedBoard;
            fallback = armedFallback;
            disarm();
            quiet = true;
            quietUntil = SystemClock.uptimeMillis() + LANDING_MS;
        }
        try {
            if (playNow(context, board, false) == Outcome.FAILED && fallback != 0) {
                MediaPlayer own = MediaPlayer.create(context, fallback);
                if (own != null) {
                    own.setOnCompletionListener(MediaPlayer::release);
                    own.start();
                }
            }
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.CUSTOM_SAVE_SOUND, "held save sound", failure);
        }
    }

    private static void disarm() {
        armedContext = null;
        armedBoard = false;
        armedFallback = 0;
    }

    private static Handler handler() {
        synchronized (SaveSound.class) {
            if (main == null) main = new Handler(Looper.getMainLooper());
            return main;
        }
    }

    /**
     * Plays the picked sound for a save, the board one when {@code board} and one is picked. With
     * {@code sounding}, Pinterest is making its own sound's player here, so the media volume isn't
     * asked again.
     */
    private static Outcome playNow(Context context, boolean board, boolean sounding) {
        Uri sound = board ? BOARD.picked() : null;
        boolean boardSound = sound != null;
        if (sound == null) sound = MAIN.picked();
        if (sound == null) return Outcome.FAILED;
        if (!(sounding && MEDIA.equals(stream())) && !streamAllowed(context)) {
            HookStatus.counted(FamilyNames.CUSTOM_SAVE_SOUND, "save sound's volume is off");
            return Outcome.QUIET;
        }
        if (play(context, sound)) {
            HookStatus.counted(FamilyNames.CUSTOM_SAVE_SOUND, boardSound ? "board sound played" : "picked sound played");
            return Outcome.PLAYED;
        }
        HookStatus.counted(FamilyNames.CUSTOM_SAVE_SOUND, "picked sound didn't open, Pinterest's played");
        return Outcome.FAILED;
    }

    /**
     * Plays {@code sound} at the picked volume, on the picked volume's stream. A sound still playing
     * from the last save stops first.
     *
     * @return false when the file doesn't open, so Pinterest's own sound can play.
     */
    static boolean play(Context context, Uri sound) {
        MediaPlayer player = new MediaPlayer();
        int usage = usage();
        try {
            synchronized (SaveSound.class) {
                lastUsage = usage;
            }
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(usage)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            player.setDataSource(context, sound);
            player.prepare();
        } catch (IOException | IllegalArgumentException | IllegalStateException | SecurityException failure) {
            player.release();
            return false;
        }
        float level = volume() / 100f;
        player.setVolume(level, level);
        player.setOnCompletionListener(SaveSound::finished);
        player.setOnErrorListener((failed, what, extra) -> {
            finished(failed);
            return true;
        });
        MediaPlayer before;
        synchronized (SaveSound.class) {
            before = playing;
            playing = player;
        }
        if (before != null) before.release();
        try {
            player.start();
            synchronized (SaveSound.class) {
                plays++;
            }
            return true;
        } catch (IllegalStateException failure) {
            finished(player);
            throw failure;
        }
    }

    /** Lets go of a player once its sound has played out or failed. */
    private static void finished(MediaPlayer player) {
        synchronized (SaveSound.class) {
            if (playing == player) playing = null;
        }
        player.release();
    }

    /** The player a picked sound is playing on, or null. */
    @Nullable
    static MediaPlayer playingForTests() {
        synchronized (SaveSound.class) {
            return playing;
        }
    }

    /** The AudioAttributes usage the last picked sound was handed, or -1 before any. */
    static int lastUsageForTests() {
        synchronized (SaveSound.class) {
            return lastUsage;
        }
    }

    /** How many picked sounds have started since the last {@link #stopForTests()}. */
    static int playsForTests() {
        synchronized (SaveSound.class) {
            return plays;
        }
    }

    /** Stops and lets go of a sound a test left playing, and forgets every save in progress. */
    static void stopForTests() {
        MediaPlayer player = playingForTests();
        if (player != null) finished(player);
        handler().removeCallbacks(FLUSH);
        synchronized (SaveSound.class) {
            disarm();
            picking = false;
            pickerAt = Long.MIN_VALUE / 2;
            quiet = false;
            quietUntil = 0;
            plays = 0;
            lastUsage = -1;
        }
    }
}
