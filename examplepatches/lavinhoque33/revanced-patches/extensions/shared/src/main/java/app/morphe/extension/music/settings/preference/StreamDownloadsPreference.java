/*
 * Modified by lavin33, 2026-12-04.
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavinhoque33, 2026-11-26.
 * Written by lavinhoque33, 2026-11-07.
 * Modified by lavinhoque33, 2026-11-09.
 */

package app.morphe.extension.music.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.preference.Preference;
import android.util.AttributeSet;
import android.view.WindowManager;

import java.util.Locale;

import app.morphe.extension.music.patches.downloads.StreamDownloads;
import app.morphe.extension.music.patches.downloads.StreamSheet;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.StringRef;
import app.morphe.extension.shared.utils.Utils;

/**
 * The stream copies of Play downloads locally are private to the app, so Device files cannot show or delete them.
 * The summary shows how many there are and what they take; a tap, after a confirmation, deletes all of them.
 * When nothing is saved yet but a Stream download runs or waits to resume, the tap offers to cancel it instead.
 * It never touches songs saved as files by Download in app.
 */
@SuppressWarnings({"unused", "deprecation"})
public class StreamDownloadsPreference extends Preference {
    private final Runnable copyListener = this::refreshSummary;
    private int summaryRevision;

    public StreamDownloadsPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public StreamDownloadsPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public StreamDownloadsPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public StreamDownloadsPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        // Nothing is stored here, so a persisted value would only leave a key nothing reads.
        setPersistent(false);
        // The tap is the whole feature and the row is declared non-selectable, so this is what lets it through.
        setSelectable(true);
        refreshSummary();
        StreamDownloads.addCopyListener(copyListener);
    }

    /** The copies are counted, and the Stream work looked at, off the main thread. */
    private void refreshSummary() {
        int revision = ++summaryRevision;
        Utils.runOnBackgroundThread(() -> {
            final StreamDownloads.Summary copies = StreamDownloads.summary();
            final String summary = summaryText(copies, StreamDownloads.deleteAllOf(copies,
                    StreamDownloads.hasStreamWork()));
            Utils.runOnMainThread(() -> {
                if (revision == summaryRevision) setSummary(summary);
            });
        });
    }

    @Override
    protected void onPrepareForRemoval() {
        StreamDownloads.removeCopyListener(copyListener);
        super.onPrepareForRemoval();
    }

    @Override
    protected void onClick() {
        if (!isEnabled()) return;

        Utils.runOnBackgroundThread(() -> {
            final StreamDownloads.Summary summary = StreamDownloads.summary();
            final StreamDownloads.DeleteAll offer = StreamDownloads.deleteAllOf(summary,
                    StreamDownloads.hasStreamWork());
            StreamSheet.manage(getContext(), summary, () -> confirm(summary, offer));
        });
    }

    private void confirm(StreamDownloads.Summary summary, StreamDownloads.DeleteAll offer) {
        if (offer == StreamDownloads.DeleteAll.NOTHING) {
            Utils.showToastShort(str("morphe_music_stream_downloads_none"));
            return;
        }
        boolean cancel = offer == StreamDownloads.DeleteAll.CANCEL;
        try {
            CustomDialog.create(getContext(),
                    str(StreamDownloads.confirmTitleKey(offer)),
                    StreamDownloads.confirmMessage(summary, offer, StringRef::str, Locale.getDefault()),
                    null,
                    cancel ? str("morphe_music_stream_downloads_cancel_confirm") : null,
                    () -> deleteAll(offer),
                    () -> { },
                    null,
                    null,
                    true).first.show();
        } catch (WindowManager.BadTokenException ex) {
            Logger.printException(() -> "Could not show the delete stream downloads dialog", ex);
        }
    }

    /** Deletes the copies and cancels the Stream work, whichever of the two was offered. */
    private void deleteAll(StreamDownloads.DeleteAll offer) {
        Utils.runOnBackgroundThread(() -> {
            final int deleted = StreamDownloads.deleteAll();
            Utils.runOnMainThread(() -> Utils.showToastShort(
                    StreamDownloads.doneText(offer, deleted, StringRef::str)));
        });
    }

    private static String summaryText(StreamDownloads.Summary summary, StreamDownloads.DeleteAll offer) {
        return StreamDownloads.summaryText(summary, offer, StringRef::str, Locale.getDefault());
    }
}
