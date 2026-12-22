/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.preference.Preference;
import android.util.AttributeSet;
import android.view.WindowManager;

import java.util.Locale;

import app.morphe.extension.music.patches.lyrics.DownloadLyricsSync;
import app.morphe.extension.music.patches.lyrics.DownloadedLyricsStore;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * The lyrics saved for downloaded songs are not part of the stored lyrics, so Clear stored lyrics leaves them. This
 * row shows how much they take and deletes them. The downloads themselves stay.
 */
@SuppressWarnings({"unused", "deprecation"})
public class LyricsClearDownloadedPreference extends Preference {

    public LyricsClearDownloadedPreference(Context context, AttributeSet attrs, int defStyleAttr,
                                           int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public LyricsClearDownloadedPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public LyricsClearDownloadedPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LyricsClearDownloadedPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        // Nothing is stored under the key of this row.
        setPersistent(false);
        // The row is declared non-selectable; the tap is all it is for.
        setSelectable(true);
        refreshSummary();
    }

    /** The files are counted off the main thread. */
    private void refreshSummary() {
        Utils.runOnBackgroundThread(() -> {
            final String summary = describe("morphe_music_lyrics_clear_downloaded_summary");
            Utils.runOnMainThread(() -> setSummary(summary));
        });
    }

    @Override
    protected void onClick() {
        if (!isEnabled()) {
            return;
        }
        Utils.runOnBackgroundThread(() -> {
            final String message = describe("morphe_music_lyrics_clear_downloaded_confirm");
            Utils.runOnMainThread(() -> confirm(message));
        });
    }

    private void confirm(String message) {
        try {
            CustomDialog.create(getContext(),
                    str("morphe_music_lyrics_clear_downloaded_title"),
                    message,
                    null,
                    null,
                    this::clear,
                    () -> { },
                    null,
                    null,
                    true).first.show();
        } catch (WindowManager.BadTokenException ex) {
            Logger.printException(() -> "Could not show the clear downloaded lyrics dialog", ex);
        }
    }

    private void clear() {
        Utils.runOnBackgroundThread(() -> {
            final String freed = megabytes(DownloadLyricsSync.clearDownloaded());
            Utils.runOnMainThread(() -> {
                Utils.showToastShort(str("morphe_music_lyrics_clear_cache_done", freed));
                refreshSummary();
            });
        });
    }

    /** Fills the size and the number of songs into the text. Counts files: off the main thread. */
    private static String describe(String key) {
        DownloadedLyricsStore.Stats stats = DownloadedLyricsStore.stats();
        return str(key, megabytes(stats.bytes()), stats.songs());
    }

    private static String megabytes(long bytes) {
        return String.format(Locale.getDefault(), "%.1f", bytes / (1024.0 * 1024.0));
    }
}
