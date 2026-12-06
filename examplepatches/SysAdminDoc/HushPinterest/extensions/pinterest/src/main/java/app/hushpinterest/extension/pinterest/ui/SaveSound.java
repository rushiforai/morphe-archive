/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;

import androidx.annotation.Nullable;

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

    @Nullable private static MediaPlayer playing;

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

    /**
     * Plays {@code sound} at the picked volume. A sound still playing from the last save stops first.
     *
     * @return false when the file doesn't open, so Pinterest's own sound can play.
     */
    static boolean play(Context context, Uri sound) {
        MediaPlayer player = MediaPlayer.create(context, sound);
        if (player == null) return false;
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

    /** Stops and lets go of a sound a test left playing. */
    static void stopForTests() {
        MediaPlayer player = playingForTests();
        if (player != null) finished(player);
    }
}
